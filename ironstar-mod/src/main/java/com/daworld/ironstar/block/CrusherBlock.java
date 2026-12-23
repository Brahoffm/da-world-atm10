package com.daworld.ironstar.block;

import com.daworld.ironstar.machine.CrusherBE;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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

/** right-click with something to crush to put it in, hold right-click with an empty hand to turn the crank, sneak to take things out */
public class CrusherBlock extends Block implements EntityBlock {
    static final VoxelShape SHAPE = Block.box(2, 0, 2, 14, 14, 14);
    public CrusherBlock(Properties p) { super(p); registerDefaultState(defaultBlockState().setValue(HeatBlock.FACING, Direction.NORTH)); }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(HeatBlock.FACING); }
    @Override public BlockState getStateForPlacement(BlockPlaceContext c) { return defaultBlockState().setValue(HeatBlock.FACING, c.getHorizontalDirection().getOpposite()); }
    @Override protected BlockState rotate(BlockState s, Rotation r) { return s.setValue(HeatBlock.FACING, r.rotate(s.getValue(HeatBlock.FACING))); }
    @Override protected BlockState mirror(BlockState s, Mirror m) { return s.rotate(m.getRotation(s.getValue(HeatBlock.FACING))); }
    @Override protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return SHAPE; }
    @Override public BlockEntity newBlockEntity(BlockPos p, BlockState s) { return new CrusherBE(p, s); }
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level l, BlockState s, BlockEntityType<T> t) { return !l.isClientSide ? null : (lv, p, st, be) -> { if (be instanceof CrusherBE c) { c.was = c.angle; float to = c.turns * 45f; if (to < c.angle - 1) c.was = c.angle -= 360 * (float) Math.ceil((c.angle - to) / 360); c.angle += (to - c.angle) * .45f; } }; }
    @Override protected ItemInteractionResult useItemOn(ItemStack st, BlockState s, Level l, BlockPos p, Player pl, InteractionHand h, BlockHitResult hit) {
        if (st.isEmpty() || !(l.getBlockEntity(p) instanceof CrusherBE c)) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (l.isClientSide) return c.items.isItemValid(0, st) ? ItemInteractionResult.SUCCESS : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        return c.put(pl, st) ? ItemInteractionResult.CONSUME : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }
    @Override protected InteractionResult useWithoutItem(BlockState s, Level l, BlockPos p, Player pl, BlockHitResult hit) {
        if (!pl.getMainHandItem().isEmpty() || !(l.getBlockEntity(p) instanceof CrusherBE c)) return InteractionResult.PASS;
        if (!l.isClientSide) { if (pl.isSecondaryUseActive()) c.take(pl); else c.crank(pl); }
        return InteractionResult.sidedSuccess(l.isClientSide);
    }
    @Override protected void onRemove(BlockState s, Level l, BlockPos p, BlockState now, boolean moved) { if (!s.is(now.getBlock()) && l.getBlockEntity(p) instanceof CrusherBE c) c.dropAll(); super.onRemove(s, l, p, now, moved); }
}
