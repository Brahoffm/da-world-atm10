package com.daworld.ironstar.block;

import com.daworld.ironstar.Reg;
import com.daworld.ironstar.machine.Rig;
import com.daworld.ironstar.machine.RigBE;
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
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** One cell of a raised Core Drill or Pumpjack. Everything it does is done by the controller at the front. */
public class RigShell extends Block {
    public static final IntegerProperty PART = IntegerProperty.create("part", 0, Rig.CELLS - 1);
    public RigShell(Properties p) { super(p); registerDefaultState(defaultBlockState().setValue(HeatBlock.FACING, Direction.NORTH).setValue(PART, 0)); }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(HeatBlock.FACING, PART); }
    @Override protected BlockState rotate(BlockState s, Rotation r) { return s.setValue(HeatBlock.FACING, r.rotate(s.getValue(HeatBlock.FACING))); }
    @Override protected BlockState mirror(BlockState s, Mirror m) { return m == Mirror.NONE ? s : s.rotate(m.getRotation(s.getValue(HeatBlock.FACING))); }
    public static Rig rig(BlockState s) { return Rig.of(s.getValue(PART)); }
    public static int cell(BlockState s) { return s.getValue(PART) - rig(s).first; }
    public static BlockPos front(BlockPos at, BlockState s) { return rig(s).front(at, s.getValue(HeatBlock.FACING), cell(s)); }
    @Override protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return rig(s).shape(cell(s), s.getValue(HeatBlock.FACING)); }
    private static RigBE be(Level l, BlockPos p, BlockState s) { return l.getBlockEntity(front(p, s)) instanceof RigBE r && r.rig() == rig(s) ? r : null; }
    @Override protected void onRemove(BlockState s, Level l, BlockPos p, BlockState now, boolean moved) { if (!s.is(now.getBlock()) && !l.isClientSide) { RigBE r = be(l, p, s); if (r != null) r.broken(); } super.onRemove(s, l, p, now, moved); }
    @Override protected ItemInteractionResult useItemOn(ItemStack st, BlockState s, Level l, BlockPos p, Player pl, InteractionHand h, BlockHitResult hit) { RigBE r = be(l, p, s); return r == null ? ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION : RigBlock.pour(st, l, pl, h, r); }
    @Override protected InteractionResult useWithoutItem(BlockState s, Level l, BlockPos p, Player pl, BlockHitResult hit) { RigBE r = be(l, p, s); return r == null ? InteractionResult.PASS : RigBlock.open(l, pl, r); }
    @Override public ItemStack getCloneItemStack(LevelReader l, BlockPos p, BlockState s) { return new ItemStack(Reg.CONTROLLER.get()); }
    @Override protected float getShadeBrightness(BlockState s, BlockGetter l, BlockPos p) { return 1; }
    @Override protected boolean propagatesSkylightDown(BlockState s, BlockGetter l, BlockPos p) { return true; }
}
