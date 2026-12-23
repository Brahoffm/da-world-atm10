package com.daworld.ironstar.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/** Carries what lies or stands on it. It takes items out of a machine or chest behind it and puts them into the one in front. Redstone stops it. */
public class ConveyorBlock extends Block {
    static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 4, 16); static final double SPEED = .11;
    public ConveyorBlock(Properties p) { super(p); registerDefaultState(defaultBlockState().setValue(HeatBlock.FACING, Direction.NORTH)); }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(HeatBlock.FACING); }
    @Override public BlockState getStateForPlacement(BlockPlaceContext c) { return defaultBlockState().setValue(HeatBlock.FACING, c.getHorizontalDirection()); }
    @Override protected BlockState rotate(BlockState s, Rotation r) { return s.setValue(HeatBlock.FACING, r.rotate(s.getValue(HeatBlock.FACING))); }
    @Override protected BlockState mirror(BlockState s, Mirror m) { return s.rotate(m.getRotation(s.getValue(HeatBlock.FACING))); }
    @Override protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return SHAPE; }
    @Override public void stepOn(Level l, BlockPos p, BlockState s, Entity e) { carry(s, l, p, e); super.stepOn(l, p, s, e); }
    private void carry(BlockState s, Level l, BlockPos p, Entity e) {
        if (e.isShiftKeyDown() || l.hasNeighborSignal(p)) return; Direction d = s.getValue(HeatBlock.FACING); var v = e.getDeltaMovement(); boolean x = d.getAxis() == Direction.Axis.X, item = e instanceof ItemEntity;
        double side = item ? ((x ? p.getZ() - e.getZ() : p.getX() - e.getX()) + .5) * .2 : x ? v.z : v.x, on = (x ? d.getStepX() : d.getStepZ()) * SPEED, along = x ? v.x : v.z; if (!item) on = Math.abs(along) > SPEED && along * on > 0 ? along : on + along * .5;
        e.setDeltaMovement(x ? on : side, v.y, x ? side : on);
        if (item && !l.isClientSide) { ItemEntity i = (ItemEntity) e; if (i.getAge() > 200) i.setExtendedLifetime(); double past = x ? (e.getX() - p.getX() - .5) * d.getStepX() : (e.getZ() - p.getZ() - .5) * d.getStepZ(); if (past > .3) drop(l, p.relative(d), d.getOpposite(), i); }
    }
    /** into the machine at the end of the belt. What doesn't fit waits on the belt */
    private static void drop(Level l, BlockPos to, Direction side, ItemEntity e) {
        var h = l.getCapability(Capabilities.ItemHandler.BLOCK, to, side); if (h == null) return;
        ItemStack left = ItemHandlerHelper.insertItemStacked(h, e.getItem(), false); if (left.isEmpty()) e.discard(); else { e.setItem(left); e.setDeltaMovement(0, 0, 0); }
    }
    private static boolean source(Level l, BlockPos p, Direction d) { return l.getCapability(Capabilities.ItemHandler.BLOCK, p.relative(d.getOpposite()), d) != null; }
    @Override protected void onPlace(BlockState s, Level l, BlockPos p, BlockState was, boolean moved) { wake(s, l, p); }
    @Override protected void neighborChanged(BlockState s, Level l, BlockPos p, Block b, BlockPos from, boolean moved) { wake(s, l, p); }
    private void wake(BlockState s, Level l, BlockPos p) { if (!l.isClientSide && source(l, p, s.getValue(HeatBlock.FACING)) && !l.getBlockTicks().hasScheduledTick(p, this)) l.scheduleTick(p, this, 8); }
    @Override protected void tick(BlockState s, ServerLevel l, BlockPos p, RandomSource r) {
        Direction d = s.getValue(HeatBlock.FACING); var h = l.getCapability(Capabilities.ItemHandler.BLOCK, p.relative(d.getOpposite()), d); if (h == null) return; l.scheduleTick(p, this, 8);
        if (l.hasNeighborSignal(p) || l.getEntitiesOfClass(ItemEntity.class, new net.minecraft.world.phys.AABB(p)).size() > 3) return;
        for (int k = 0; k < h.getSlots(); k++) { ItemStack t = h.extractItem(k, 8, false); if (!t.isEmpty()) { ItemEntity e = new ItemEntity(l, p.getX() + .5 - d.getStepX() * .35, p.getY() + .3, p.getZ() + .5 - d.getStepZ() * .35, t, d.getStepX() * SPEED, 0, d.getStepZ() * SPEED); e.setDefaultPickUpDelay(); l.addFreshEntity(e); return; } }
    }
}
