package com.daworld.ironstar.block;

import com.daworld.ironstar.Reg3;
import com.daworld.ironstar.machine.Works;
import com.daworld.ironstar.machine.WorksBE;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.fluids.FluidUtil;

import java.util.function.BiFunction;

/** What a Works Controller becomes once a plan is picked */
public class WorksCore extends Block implements EntityBlock {
    public final Works works; private final BiFunction<BlockPos, BlockState, WorksBE> make;
    public WorksCore(Works w, Properties p, BiFunction<BlockPos, BlockState, WorksBE> make) { super(p); works = w; this.make = make; registerDefaultState(defaultBlockState().setValue(HeatBlock.FACING, Direction.NORTH).setValue(HeatBlock.LIT, false)); }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(HeatBlock.FACING, HeatBlock.LIT); }
    @Override protected BlockState rotate(BlockState s, Rotation r) { return s.setValue(HeatBlock.FACING, r.rotate(s.getValue(HeatBlock.FACING))); }
    @Override protected BlockState mirror(BlockState s, Mirror m) { return s.rotate(m.getRotation(s.getValue(HeatBlock.FACING))); }
    @Override protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return works.shape(works.core(), s.getValue(HeatBlock.FACING)); }
    @Override public BlockEntity newBlockEntity(BlockPos p, BlockState s) { return make.apply(p, s); }
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level l, BlockState s, BlockEntityType<T> t) { return (lv, p, st, be) -> { if (be instanceof WorksBE w) { if (lv.isClientSide) w.clientTick(); else w.serverTick(); } }; }
    static ItemInteractionResult pour(ItemStack st, Level l, Player pl, InteractionHand h, WorksBE b) {
        var f = b.inlet(); if (f == null || FluidUtil.getFluidHandler(st.copyWithCount(1)).isEmpty()) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!l.isClientSide) FluidUtil.interactWithFluidHandler(pl, h, f); return ItemInteractionResult.sidedSuccess(l.isClientSide);
    }
    static InteractionResult open(Level l, Player pl, WorksBE b) { if (pl instanceof ServerPlayer sp) sp.openMenu(b, b.getBlockPos()); return InteractionResult.sidedSuccess(l.isClientSide); }
    @Override protected ItemInteractionResult useItemOn(ItemStack st, BlockState s, Level l, BlockPos p, Player pl, InteractionHand h, BlockHitResult hit) { return l.getBlockEntity(p) instanceof WorksBE b ? pour(st, l, pl, h, b) : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION; }
    @Override protected InteractionResult useWithoutItem(BlockState s, Level l, BlockPos p, Player pl, BlockHitResult hit) { return l.getBlockEntity(p) instanceof WorksBE b ? open(l, pl, b) : InteractionResult.PASS; }
    @Override protected void onRemove(BlockState s, Level l, BlockPos p, BlockState now, boolean moved) { if (!s.is(now.getBlock()) && !l.isClientSide && l.getBlockEntity(p) instanceof WorksBE b) { b.broken(); b.dropAll(); } super.onRemove(s, l, p, now, moved); }
    @Override public ItemStack getCloneItemStack(LevelReader l, BlockPos p, BlockState s) { return new ItemStack(works.base()); }
    @Override protected boolean hasAnalogOutputSignal(BlockState s) { return true; }
    @Override protected int getAnalogOutputSignal(BlockState s, Level l, BlockPos p) { return l.getBlockEntity(p) instanceof WorksBE b ? b.signal() : 0; }
    @Override public void animateTick(BlockState s, Level l, BlockPos p, RandomSource r) {
        if (!s.getValue(HeatBlock.LIT) || works == Works.CONTROL_ROOM || works == Works.DEPOT || r.nextInt(6) != 0 || l.getBlockEntity(p) instanceof WorksBE b && com.daworld.ironstar.machine.Upgrade.SILENT.in(b.ups) > 0) return;
        var e = switch (works) { case GAS_TURBINE, DUSKIUM_SEPARATOR -> SoundEvents.MINECART_INSIDE; case ARC_KILN, MELT_FORGE, MELT_GENERATOR -> SoundEvents.LAVA_AMBIENT; case SURVEY_STATION, DUSK_BEACON -> SoundEvents.SCULK_CLICKING; case COLD_REACTOR, LARGE_REACTOR, GRAND_REACTOR, LAUNCH_GATE -> SoundEvents.BEACON_AMBIENT; case CLASH_GENERATOR -> SoundEvents.LAVA_EXTINGUISH; case ROD_ASSEMBLER -> SoundEvents.PISTON_CONTRACT; default -> SoundEvents.BREWING_STAND_BREW; };
        l.playLocalSound(p.getX() + .5, p.getY() + 1.5, p.getZ() + .5, e, SoundSource.BLOCKS, works == Works.GAS_TURBINE ? .25f : .35f, works == Works.GAS_TURBINE ? 1.8f : .8f, false);
    }
}
