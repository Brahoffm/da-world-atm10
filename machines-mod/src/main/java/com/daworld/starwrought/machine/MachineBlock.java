package com.daworld.starwrought.machine;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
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

import java.util.function.BiFunction;

/** The block of every machine, single or multiblock controller. */
public class MachineBlock extends Block implements EntityBlock {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    private final BiFunction<BlockPos, BlockState, ? extends MachineBE> make;
    private final VoxelShape shape;
    /** 1 early, 2 mid, 3 late: which blocks it is built from, and the colours of its window */
    public final int tier;

    public MachineBlock(Properties p, BiFunction<BlockPos, BlockState, ? extends MachineBE> make, VoxelShape shape) { this(p, make, shape, 1); }
    public MachineBlock(Properties p, BiFunction<BlockPos, BlockState, ? extends MachineBE> make, VoxelShape shape, int tier) {
        super(p); this.make = make; this.shape = shape; this.tier = tier;
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH).setValue(LIT, false));
    }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(FACING, LIT); }
    @Override public BlockState getStateForPlacement(BlockPlaceContext c) { return defaultBlockState().setValue(FACING, c.getHorizontalDirection().getOpposite()); }
    @Override protected BlockState rotate(BlockState s, Rotation r) { return s.setValue(FACING, r.rotate(s.getValue(FACING))); }
    @Override protected BlockState mirror(BlockState s, Mirror m) { return s.rotate(m.getRotation(s.getValue(FACING))); }
    @Override protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return shape; }
    @Override public BlockEntity newBlockEntity(BlockPos p, BlockState s) { return make.apply(p, s); }
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level l, BlockState s, BlockEntityType<T> t) {
        return l.isClientSide ? (lv, p, st, be) -> { if (be instanceof MultiBE m) m.clientTick(); } : (lv, p, st, be) -> { if (be instanceof MachineBE m) m.serverTick(); };
    }

    /** a bucket or tank in the hand is emptied into the press */
    @Override protected net.minecraft.world.ItemInteractionResult useItemOn(net.minecraft.world.item.ItemStack st, BlockState s, Level l, BlockPos p, Player pl, net.minecraft.world.InteractionHand h, BlockHitResult hit) {
        if (l.getBlockEntity(p) instanceof PressBE m && m.built() && net.neoforged.neoforge.fluids.FluidUtil.getFluidContained(st).isPresent() && (l.isClientSide || net.neoforged.neoforge.fluids.FluidUtil.interactWithFluidHandler(pl, h, m.liquid()))) return net.minecraft.world.ItemInteractionResult.sidedSuccess(l.isClientSide);
        return super.useItemOn(st, s, l, p, pl, h, hit);
    }
    @Override protected InteractionResult useWithoutItem(BlockState s, Level l, BlockPos p, Player pl, BlockHitResult hit) {
        if (!(l.getBlockEntity(p) instanceof MachineBE m)) return InteractionResult.PASS;
        if (m instanceof MultiBE multi && !multi.look()) {                    // not finished: show what's missing, or build it from the inventory
            if (l.isClientSide) multi.showUntil = l.getGameTime() + 1200;
            else if (pl instanceof ServerPlayer sp) { if (pl.isSecondaryUseActive()) multi.build(sp); multi.explain(sp); }
            return InteractionResult.sidedSuccess(l.isClientSide);
        }
        if (pl instanceof ServerPlayer sp) sp.openMenu(m, p);
        return InteractionResult.sidedSuccess(l.isClientSide);
    }
    @Override protected void onRemove(BlockState s, Level l, BlockPos p, BlockState now, boolean moved) {
        if (!s.is(now.getBlock()) && l.getBlockEntity(p) instanceof MachineBE m) { m.dropAll(); if (m instanceof MultiBE multi) multi.unlink(); l.updateNeighbourForOutputSignal(p, this); }
        super.onRemove(s, l, p, now, moved);
    }
    /** a Star Cell keeps its power and a Singularity Press what it holds when they are picked up */
    @Override public void appendHoverText(net.minecraft.world.item.ItemStack s, net.minecraft.world.item.Item.TooltipContext c, java.util.List<net.minecraft.network.chat.Component> out, net.minecraft.world.item.TooltipFlag f) {
        Integer e = s.get(com.daworld.starwrought.Reg.STORED.get()); PressBE.Mix m = s.get(com.daworld.starwrought.Reg.MIX.get());
        if (e != null) out.add(net.minecraft.network.chat.Component.translatable("starwrought.stored", String.format("%,d", e)).withColor(0x5AE4FF));
        if (m != null) out.add(net.minecraft.network.chat.Component.translatable("starwrought.holds", String.format("%,d", m.total())).withColor(0xBA68FF));
    }
    /** passes on what a machine shows to everyone near it */
    @Override protected boolean triggerEvent(BlockState s, Level l, BlockPos p, int id, int n) { return l.getBlockEntity(p) instanceof MachineBE m && m.triggerEvent(id, n); }
    @Override protected boolean hasAnalogOutputSignal(BlockState s) { return true; }
    @Override protected int getAnalogOutputSignal(BlockState s, Level l, BlockPos p) { return l.getBlockEntity(p) instanceof MachineBE m ? m.signal() : 0; }
}
