package com.daworld.ironstar.block;

import com.daworld.ironstar.machine.CrucibleBE;
import com.daworld.ironstar.machine.KilnBE;
import com.daworld.ironstar.machine.PowerBE;
import com.daworld.ironstar.machine.HeatBE;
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
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.fluids.FluidUtil;

import java.util.function.BiFunction;

/** the block of a machine that works on its own */
public class HeatBlock extends Block implements EntityBlock {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    private final BiFunction<BlockPos, BlockState, ? extends HeatBE> make;
    private final VoxelShape shape;
    public HeatBlock(Properties p, BiFunction<BlockPos, BlockState, ? extends HeatBE> make, VoxelShape shape) {
        super(p); this.make = make; this.shape = shape; registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(LIT, false));
    }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(FACING, LIT); }
    @Override public BlockState getStateForPlacement(BlockPlaceContext c) { return defaultBlockState().setValue(FACING, c.getHorizontalDirection().getOpposite()); }
    @Override protected BlockState rotate(BlockState s, Rotation r) { return s.setValue(FACING, r.rotate(s.getValue(FACING))); }
    @Override protected BlockState mirror(BlockState s, Mirror m) { return s.rotate(m.getRotation(s.getValue(FACING))); }
    @Override protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return shape; }
    @Override public BlockEntity newBlockEntity(BlockPos p, BlockState s) { return make.apply(p, s); }
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level l, BlockState s, BlockEntityType<T> t) { return l.isClientSide ? null : (lv, p, st, be) -> { if (be instanceof HeatBE m) m.serverTick(); }; }

    /** buckets and flasks pour in and take out without opening the window */
    @Override protected ItemInteractionResult useItemOn(ItemStack st, BlockState s, Level l, BlockPos p, Player pl, InteractionHand h, BlockHitResult hit) {
        if (!(l.getBlockEntity(p) instanceof HeatBE m) || m.in.getCapacity() == 0 || FluidUtil.getFluidHandler(st.copyWithCount(1)).isEmpty()) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!l.isClientSide) FluidUtil.interactWithFluidHandler(pl, h, m.byHand);
        return ItemInteractionResult.sidedSuccess(l.isClientSide);
    }
    @Override protected InteractionResult useWithoutItem(BlockState s, Level l, BlockPos p, Player pl, BlockHitResult hit) {
        if (!(l.getBlockEntity(p) instanceof HeatBE m)) return InteractionResult.PASS;
        if (pl instanceof ServerPlayer sp) sp.openMenu(m, p);
        return InteractionResult.sidedSuccess(l.isClientSide);
    }
    @Override protected void onRemove(BlockState s, Level l, BlockPos p, BlockState now, boolean moved) {
        if (!s.is(now.getBlock()) && l.getBlockEntity(p) instanceof HeatBE m) { m.dropAll(); l.updateNeighbourForOutputSignal(p, this); }
        super.onRemove(s, l, p, now, moved);
    }
    @Override protected boolean hasAnalogOutputSignal(BlockState s) { return true; }
    @Override protected int getAnalogOutputSignal(BlockState s, Level l, BlockPos p) { return l.getBlockEntity(p) instanceof HeatBE m ? m.signal() : 0; }
    @Override public void animateTick(BlockState s, Level l, BlockPos p, RandomSource r) {
        if (!s.getValue(LIT)) return;
        if (l.getBlockEntity(p) instanceof PowerBE) { if (r.nextInt(6) == 0) l.playLocalSound(p.getX() + .5, p.getY() + .5, p.getZ() + .5, SoundEvents.MINECART_INSIDE, SoundSource.BLOCKS, .12f, 1.5f, false); return; }
        Direction f = s.getValue(FACING); double x = p.getX() + .5, y = p.getY(), z = p.getZ() + .5;
        if (r.nextInt(12) == 0) l.playLocalSound(x, y, z, SoundEvents.CAMPFIRE_CRACKLE, SoundSource.BLOCKS, .7f, .8f, false);
        l.addParticle(ParticleTypes.SMALL_FLAME, x + f.getStepX() * .52 + (f.getStepX() == 0 ? r.nextDouble() * .4 - .2 : 0), y + .15 + r.nextDouble() * .15, z + f.getStepZ() * .52 + (f.getStepZ() == 0 ? r.nextDouble() * .4 - .2 : 0), 0, 0, 0);
        if (l.getBlockEntity(p) instanceof CrucibleBE) l.addParticle(ParticleTypes.SMOKE, x + r.nextDouble() * .4 - .2, y + 1, z + r.nextDouble() * .4 - .2, 0, .03, 0);
        else if (l.getBlockEntity(p) instanceof KilnBE) l.addParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, x - f.getStepX(), y + 3, z - f.getStepZ(), 0, .05, 0);              // out of the kiln's open top
    }
}
