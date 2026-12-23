package com.daworld.ironstar.block;

import com.daworld.ironstar.Reg;
import com.daworld.ironstar.machine.KilnBE;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** One cell of a finished Field Kiln. It was a Bog Brick (the chimney was air) and becomes one again when the kiln is broken. */
public class KilnShell extends Block {
    /** across + 3 * back + 9 * up, seen from the front. 1 would be the kiln itself, 22 is the chimney */
    public static final IntegerProperty PART = IntegerProperty.create("part", 0, 26);
    public static final int CHIMNEY = 22;
    /** from, to, half width, corner cut: the same rings gen.py draws */
    private static final int[][] RINGS = {{0, 3, 24, 4}, {3, 14, 22, 8}, {14, 17, 23, 8}, {17, 27, 20, 8}, {27, 29, 21, 8}, {29, 35, 16, 7}, {35, 38, 12, 5}, {38, 40, 9, 3}, {40, 46, 6, 2}, {46, 48, 8, 0}};
    private static final VoxelShape[] SHAPES = new VoxelShape[27 * 4];
    static {
        for (int n = 0; n < 27; n++) for (int f = 0; f < 4; f++) {
            int x = n % 3 - 1, z = n / 3 % 3 - 1, y = n / 9; for (int k = 0; k < f; k++) { int was = x; x = -z; z = was; }
            VoxelShape s = Shapes.empty(); for (int[] r : RINGS) { s = Shapes.or(s, cut(x, y, z, r, r[2], r[2] - r[3])); if (r[3] > 0) s = Shapes.or(s, cut(x, y, z, r, r[2] - r[3], r[2])); }
            SHAPES[n + 27 * f] = s.optimize();
        }
    }
    private static VoxelShape cut(int x, int y, int z, int[] r, int w, int d) {
        double x0 = Math.max(0, 8 - w - x * 16), x1 = Math.min(16, 8 + w - x * 16), z0 = Math.max(0, 8 - d - z * 16), z1 = Math.min(16, 8 + d - z * 16), y0 = Math.max(0, r[0] - y * 16), y1 = Math.min(16, r[1] - y * 16);
        return x0 < x1 && y0 < y1 && z0 < z1 ? Block.box(x0, y0, z0, x1, y1, z1) : Shapes.empty();
    }

    public KilnShell(Properties p) { super(p); registerDefaultState(defaultBlockState().setValue(HeatBlock.FACING, Direction.NORTH).setValue(PART, 0)); }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(HeatBlock.FACING, PART); }
    @Override protected BlockState rotate(BlockState s, Rotation r) { return s.setValue(HeatBlock.FACING, r.rotate(s.getValue(HeatBlock.FACING))); }
    @Override protected BlockState mirror(BlockState s, Mirror m) {
        int n = s.getValue(PART); return s.setValue(HeatBlock.FACING, m.mirror(s.getValue(HeatBlock.FACING))).setValue(PART, m == Mirror.NONE ? n : n - n % 3 + 2 - n % 3);
    }
    @Override protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return SHAPES[s.getValue(PART) + 27 * ((s.getValue(HeatBlock.FACING).get2DDataValue() + 2) % 4)]; }

    public static BlockPos cell(BlockPos front, Direction f, int n) { return front.relative(f.getClockWise(), n % 3 - 1).relative(f.getOpposite(), n / 3 % 3).above(n / 9); }
    public static BlockPos front(BlockPos at, BlockState s) { Direction f = s.getValue(HeatBlock.FACING); int n = s.getValue(PART); return at.below(n / 9).relative(f, n / 3 % 3).relative(f.getClockWise(), 1 - n % 3); }

    @Override protected void onRemove(BlockState s, Level l, BlockPos p, BlockState now, boolean moved) { if (!s.is(now.getBlock())) KilnBE.open(l, front(p, s), s.getValue(HeatBlock.FACING)); super.onRemove(s, l, p, now, moved); }
    /** any side of it opens the kiln's window */
    @Override protected InteractionResult useWithoutItem(BlockState s, Level l, BlockPos p, Player pl, BlockHitResult hit) {
        if (!(l.getBlockEntity(front(p, s)) instanceof KilnBE k)) return InteractionResult.PASS;
        if (pl instanceof ServerPlayer sp) sp.openMenu(k, k.getBlockPos());
        return InteractionResult.sidedSuccess(l.isClientSide);
    }
    @Override protected net.minecraft.world.ItemInteractionResult useItemOn(ItemStack st, BlockState s, Level l, BlockPos p, Player pl, net.minecraft.world.InteractionHand h, BlockHitResult hit) {
        if (!(l.getBlockEntity(front(p, s)) instanceof KilnBE k) || net.neoforged.neoforge.fluids.FluidUtil.getFluidHandler(st.copyWithCount(1)).isEmpty()) return net.minecraft.world.ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!l.isClientSide) net.neoforged.neoforge.fluids.FluidUtil.interactWithFluidHandler(pl, h, k.byHand);
        return net.minecraft.world.ItemInteractionResult.sidedSuccess(l.isClientSide);
    }
    @Override public ItemStack getCloneItemStack(LevelReader l, BlockPos p, BlockState s) { return new ItemStack(Reg.STONE.get("bog_bricks")); }
}
