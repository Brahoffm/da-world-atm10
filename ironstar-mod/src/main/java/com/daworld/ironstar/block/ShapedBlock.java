package com.daworld.ironstar.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** a plain block with its own outline */
public class ShapedBlock extends Block {
    private final VoxelShape shape;
    public ShapedBlock(Properties p, VoxelShape shape) { super(p); this.shape = shape; }
    @Override protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return shape; }
}
