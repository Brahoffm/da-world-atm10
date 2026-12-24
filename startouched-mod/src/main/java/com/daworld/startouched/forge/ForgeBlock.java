package com.daworld.startouched.forge;

import com.daworld.startouched.*;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.*;

/** The Rift Forge. The one on the ship is bound to it and can't be broken. */
public final class ForgeBlock extends BaseEntityBlock {
    public static final BooleanProperty BOUND = BooleanProperty.create("bound"); public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    private static final VoxelShape SHAPE = Shapes.or(Block.box(0, 0, 0, 16, 5, 16), Block.box(2, 5, 2, 14, 10, 14));
    public ForgeBlock(Properties p) { super(p); registerDefaultState(defaultBlockState().setValue(BOUND, false).setValue(FACING, Direction.SOUTH)); }
    @Override protected MapCodec<? extends BaseEntityBlock> codec() { return simpleCodec(ForgeBlock::new); }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(BOUND, FACING); }
    @Override public BlockState getStateForPlacement(BlockPlaceContext c) { return defaultBlockState().setValue(FACING, c.getHorizontalDirection().getOpposite()); }
    @Override protected BlockState rotate(BlockState s, Rotation r) { return s.setValue(FACING, r.rotate(s.getValue(FACING))); }
    @Override protected RenderShape getRenderShape(BlockState s) { return RenderShape.MODEL; }
    @Override protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return SHAPE; }
    @Override protected float getDestroyProgress(BlockState s, Player p, BlockGetter l, BlockPos at) { return s.getValue(BOUND) ? 0 : super.getDestroyProgress(s, p, l, at); }
    @Override public float getExplosionResistance(BlockState s, BlockGetter l, BlockPos p, Explosion e) { return s.getValue(BOUND) ? 3_600_000 : super.getExplosionResistance(s, l, p, e); }
    @Override public boolean canEntityDestroy(BlockState s, BlockGetter l, BlockPos p, net.minecraft.world.entity.Entity e) { return !s.getValue(BOUND) && super.canEntityDestroy(s, l, p, e); }
    @Override public PushReaction getPistonPushReaction(BlockState s) { return PushReaction.BLOCK; }
    @Override public BlockEntity newBlockEntity(BlockPos p, BlockState s) { return new ForgeBE(p, s); }
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level l, BlockState s, BlockEntityType<T> t) { return createTickerHelper(t, Reg.FORGE_BE.get(), l.isClientSide ? (w, p, q, b) -> b.clientTick() : (w, p, q, b) -> b.serverTick()); }
    @Override protected InteractionResult useWithoutItem(BlockState s, Level l, BlockPos p, Player who, BlockHitResult hit) { if (l.isClientSide) return InteractionResult.SUCCESS; if (l.getBlockEntity(p) instanceof ForgeBE b) who.openMenu(new SimpleMenuProvider((id, inv, q) -> new ForgeMenu(id, inv, b), getName()), p); return InteractionResult.CONSUME; }
    @Override protected void onRemove(BlockState s, Level l, BlockPos p, BlockState now, boolean moved) { if (!s.is(now.getBlock()) && l.getBlockEntity(p) instanceof ForgeBE b) b.finish(); super.onRemove(s, l, p, now, moved); }
}
