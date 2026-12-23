package com.daworld.ironstar.block;

import com.daworld.ironstar.Reg3;
import com.daworld.ironstar.machine.Works;
import com.daworld.ironstar.machine.WorksBE;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** One cell of a raised works; every kind has its own. Everything it does is done by the block at the front. */
public class WorksShell extends Block {
    private static Works now; public final Works works;
    private static Properties with(Works w, Properties p) { now = w; return p; }                                       // the states are made before the constructor gets to run
    public WorksShell(Works w, Properties p) { super(with(w, p)); works = w; registerDefaultState(defaultBlockState().setValue(HeatBlock.FACING, Direction.NORTH).setValue(w.part, 0)); }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(HeatBlock.FACING, now.part); }
    @Override protected BlockState rotate(BlockState s, Rotation r) { return s.setValue(HeatBlock.FACING, r.rotate(s.getValue(HeatBlock.FACING))); }
    @Override protected BlockState mirror(BlockState s, Mirror m) { return m == Mirror.NONE ? s : s.rotate(m.getRotation(s.getValue(HeatBlock.FACING))); }
    public int cell(BlockState s) { return s.getValue(works.part); }
    public BlockPos front(BlockPos p, BlockState s) { return works.front(p, s.getValue(HeatBlock.FACING), cell(s)); }
    public WorksBE be(BlockGetter l, BlockPos p, BlockState s) { return l.getBlockEntity(front(p, s)) instanceof WorksBE b && b.works == works ? b : null; }
    @Override protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return works.shape(cell(s), s.getValue(HeatBlock.FACING)); }
    @Override protected void onRemove(BlockState s, Level l, BlockPos p, BlockState now, boolean moved) { if (!s.is(now.getBlock()) && !l.isClientSide) { WorksBE b = be(l, p, s); if (b != null) b.broken(); } super.onRemove(s, l, p, now, moved); }
    @Override protected ItemInteractionResult useItemOn(ItemStack st, BlockState s, Level l, BlockPos p, Player pl, InteractionHand h, BlockHitResult hit) { WorksBE b = be(l, p, s); return b == null ? ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION : WorksCore.pour(st, l, pl, h, b); }
    @Override protected InteractionResult useWithoutItem(BlockState s, Level l, BlockPos p, Player pl, BlockHitResult hit) { WorksBE b = be(l, p, s); return b == null ? InteractionResult.PASS : WorksCore.open(l, pl, b); }
    @Override public ItemStack getCloneItemStack(LevelReader l, BlockPos p, BlockState s) { return new ItemStack(works.base()); }
    @Override protected float getShadeBrightness(BlockState s, BlockGetter l, BlockPos p) { return 1; }
    @Override protected boolean propagatesSkylightDown(BlockState s, BlockGetter l, BlockPos p) { return true; }
}
