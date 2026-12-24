package com.daworld.startouched.ship;

import net.minecraft.core.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.*;

import java.util.function.Supplier;

/** A hull block with some of its eight corners missing, so that the ship can be round. Bit x*4+y*2+z of its shape is the corner at x, y, z. Only grown by the ship; it breaks into the whole block. */
public final class CarvedBlock extends Block {
    public static final IntegerProperty SHAPE = IntegerProperty.create("shape", 1, 254);
    private static final VoxelShape[] SHAPES = new VoxelShape[256];
    private final Supplier<? extends Block> whole;
    public CarvedBlock(Supplier<? extends Block> whole, Properties p) { super(p); this.whole = whole; registerDefaultState(defaultBlockState().setValue(SHAPE, 0b00110011)); }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(SHAPE); }
    private static synchronized VoxelShape shape(int s) {
        if (SHAPES[s] == null) { VoxelShape v = Shapes.empty(); for (int i = 0; i < 8; i++) if ((s >> i & 1) != 0) { double x = (i >> 2) * .5, y = (i >> 1 & 1) * .5, z = (i & 1) * .5; v = Shapes.or(v, Shapes.box(x, y, z, x + .5, y + .5, z + .5)); } SHAPES[s] = v; } return SHAPES[s];
    }
    @Override protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return shape(s.getValue(SHAPE)); }
    @Override protected boolean useShapeForLightOcclusion(BlockState s) { return true; }
    /** the corners after a move of each */
    private static int move(int s, java.util.function.IntUnaryOperator to) { int o = 0; for (int i = 0; i < 8; i++) if ((s >> i & 1) != 0) o |= 1 << to.applyAsInt(i); return o; }
    public static int turn(int s, Rotation r) { return move(s, i -> { int x = i >> 2, y = i & 2, z = i & 1; return switch (r) { case NONE -> i; case CLOCKWISE_90 -> (1 - z) * 4 + y + x; case CLOCKWISE_180 -> (1 - x) * 4 + y + 1 - z; case COUNTERCLOCKWISE_90 -> z * 4 + y + 1 - x; }; }); }
    @Override protected BlockState rotate(BlockState s, Rotation r) { return s.setValue(SHAPE, turn(s.getValue(SHAPE), r)); }
    @Override protected BlockState mirror(BlockState s, Mirror m) { return m == Mirror.NONE ? s : s.setValue(SHAPE, move(s.getValue(SHAPE), i -> m == Mirror.FRONT_BACK ? i ^ 4 : i ^ 1)); }
    @Override public ItemStack getCloneItemStack(LevelReader l, BlockPos p, BlockState s) { return new ItemStack(whole.get()); }
    @Override public String getDescriptionId() { return whole.get().getDescriptionId(); }
}
