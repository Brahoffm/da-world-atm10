package com.daworld.ironstar.block;

import com.daworld.ironstar.machine.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.function.BiFunction;

/** The one-block helpers of stage 3: Battery Bank, Pipeline Pump, Flare Stack, Hologram Projector, Lift Pad and Hover Crate */
public class SmallBlock extends Block implements EntityBlock {
    private final BiFunction<BlockPos, BlockState, ? extends SmallBE> make; private final VoxelShape shape;
    public SmallBlock(Properties p, BiFunction<BlockPos, BlockState, ? extends SmallBE> make, VoxelShape shape) { super(p); this.make = make; this.shape = shape; registerDefaultState(defaultBlockState().setValue(HeatBlock.FACING, Direction.NORTH).setValue(HeatBlock.LIT, false)); }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(HeatBlock.FACING, HeatBlock.LIT); }
    @Override public BlockState getStateForPlacement(BlockPlaceContext c) { return defaultBlockState().setValue(HeatBlock.FACING, c.getHorizontalDirection().getOpposite()); }
    @Override protected BlockState rotate(BlockState s, Rotation r) { return s.setValue(HeatBlock.FACING, r.rotate(s.getValue(HeatBlock.FACING))); }
    @Override protected BlockState mirror(BlockState s, Mirror m) { return s.rotate(m.getRotation(s.getValue(HeatBlock.FACING))); }
    @Override protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return shape; }
    @Override public BlockEntity newBlockEntity(BlockPos p, BlockState s) { return make.apply(p, s); }
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level l, BlockState s, BlockEntityType<T> t) { return (lv, p, st, be) -> { if (be instanceof SmallBE b) b.tick(); }; }
    @Override protected ItemInteractionResult useItemOn(ItemStack st, BlockState s, Level l, BlockPos p, Player pl, InteractionHand h, BlockHitResult hit) { return l.getBlockEntity(p) instanceof BatteryBE b && (!b.gloam && st.is(com.daworld.ironstar.Reg3.item("dense_cell")) || st.getCapability(net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage.ITEM) != null) ? b.click(pl, st) ? ItemInteractionResult.sidedSuccess(l.isClientSide) : ItemInteractionResult.FAIL : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION; }
    @Override protected InteractionResult useWithoutItem(BlockState s, Level l, BlockPos p, Player pl, BlockHitResult hit) {
        if (l.getBlockEntity(p) instanceof CrateBE c) { if (pl.isSecondaryUseActive()) push(l, p, pl); else if (pl instanceof ServerPlayer sp) sp.openMenu(c); return InteractionResult.sidedSuccess(l.isClientSide); }
        if (l.getBlockEntity(p) instanceof LockerBE c) { if (pl instanceof ServerPlayer sp) sp.openMenu(c); return InteractionResult.sidedSuccess(l.isClientSide); }
        return l.getBlockEntity(p) instanceof SmallBE b && b.click(pl, ItemStack.EMPTY) ? InteractionResult.sidedSuccess(l.isClientSide) : InteractionResult.PASS;
    }
    /** a Hover Crate floats one block on, with everything in it: the way you look, up and down as well */
    public static boolean push(Level l, BlockPos p, Player pl) {
        Direction d = pl.getXRot() > 55 ? Direction.DOWN : pl.getXRot() < -35 ? Direction.UP : pl.getDirection(); BlockPos to = p.relative(d); BlockState s = l.getBlockState(p);
        if (!(l.getBlockEntity(p) instanceof CrateBE c) || !l.getBlockState(to).canBeReplaced() || !l.getFluidState(to).isEmpty() || !l.isInWorldBounds(to) || !l.isUnobstructed(s, to, CollisionContext.empty()) || !l.mayInteract(pl, to) || !l.mayInteract(pl, p)) return false; if (l.isClientSide) return true;
        var in = c.saveWithoutMetadata(l.registryAccess()); c.items.clearContent(); l.setBlock(p, Blocks.AIR.defaultBlockState(), UPDATE_ALL); l.setBlock(to, s, UPDATE_ALL); if (l.getBlockEntity(to) instanceof CrateBE n) { n.loadWithComponents(in, l.registryAccess()); n.setChanged(); }
        l.playSound(null, to, SoundEvents.BREEZE_SLIDE, SoundSource.BLOCKS, .3f, 1.5f); return true;
    }
    @Override protected void onRemove(BlockState s, Level l, BlockPos p, BlockState now, boolean moved) { if (!s.is(now.getBlock()) && !l.isClientSide && l.getBlockEntity(p) instanceof SmallBE b) b.gone(); super.onRemove(s, l, p, now, moved); }
    @Override protected boolean hasAnalogOutputSignal(BlockState s) { return true; }
    @Override protected int getAnalogOutputSignal(BlockState s, Level l, BlockPos p) { return l.getBlockEntity(p) instanceof SmallBE b ? b.signal() : 0; }
    @Override public void animateTick(BlockState s, Level l, BlockPos p, RandomSource r) {
        if (!s.getValue(HeatBlock.LIT)) return; BlockEntity b = l.getBlockEntity(p); double x = p.getX() + .5, z = p.getZ() + .5;
        if (b instanceof FlareBE) { for (int k = 0; k < 4; k++) l.addParticle(ParticleTypes.FLAME, x + (r.nextDouble() - .5) * .3, p.getY() + 2.05 + r.nextDouble() * .3, z + (r.nextDouble() - .5) * .3, 0, .06 + r.nextDouble() * .05, 0); l.addParticle(ParticleTypes.LARGE_SMOKE, x, p.getY() + 2.7, z, 0, .05, 0); if (r.nextInt(10) == 0) l.playLocalSound(x, p.getY() + 2, z, SoundEvents.FIRE_AMBIENT, SoundSource.BLOCKS, .8f, .7f, false); }
        else if (b instanceof LiftBE t) { for (int k = 0; k < 3; k++) l.addParticle(ParticleTypes.END_ROD, x + (r.nextDouble() - .5) * .8, p.getY() + .5 + r.nextDouble() * Math.max(1, t.high()), z + (r.nextDouble() - .5) * .8, 0, .04, 0); }
        else if (b instanceof PumpBE && r.nextInt(8) == 0) l.playLocalSound(x, p.getY(), z, SoundEvents.PISTON_CONTRACT, SoundSource.BLOCKS, .15f, .6f, false);
    }
}
