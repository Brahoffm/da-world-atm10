package com.daworld.ironstar.block;

import com.daworld.ironstar.Reg;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A climbable line. It hangs from a ceiling, from more line, or against a wall. */
public class LineBlock extends Block {
    static final VoxelShape SHAPE = Block.box(6, 0, 6, 10, 16, 10);
    /** let down by an Electric Winch: belongs to it, and drops nothing */
    public static final net.minecraft.world.level.block.state.properties.BooleanProperty WINCH = net.minecraft.world.level.block.state.properties.BooleanProperty.create("winch");
    public LineBlock(Properties p) { super(p); registerDefaultState(defaultBlockState().setValue(WINCH, false)); }
    @Override protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<Block, BlockState> b) { b.add(WINCH); }
    @Override protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return SHAPE; }
    @Override protected boolean canSurvive(BlockState s, LevelReader l, BlockPos p) {
        BlockState up = l.getBlockState(p.above());
        if (up.is(this) || up.isFaceSturdy(l, p.above(), Direction.DOWN)) return true;
        for (Direction d : Direction.Plane.HORIZONTAL) if (l.getBlockState(p.relative(d)).isFaceSturdy(l, p.relative(d), d.getOpposite())) return true;
        return false;
    }
    @Override protected BlockState updateShape(BlockState s, Direction d, BlockState n, LevelAccessor l, BlockPos p, BlockPos np) { return canSurvive(s, l, p) ? s : Blocks.AIR.defaultBlockState(); }
    @Override public ItemStack getCloneItemStack(LevelReader l, BlockPos p, BlockState s) { return new ItemStack(Reg.LINE_ITEM.get()); }
}
