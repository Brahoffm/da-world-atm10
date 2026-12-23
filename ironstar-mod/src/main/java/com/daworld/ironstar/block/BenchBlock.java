package com.daworld.ironstar.block;

import com.daworld.ironstar.machine.BenchMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** a workbench without slots: see {@link BenchMenu} */
public class BenchBlock extends Block {
    static final VoxelShape SHAPE = Shapes.or(Block.box(0, 11, 0, 16, 16, 16), Block.box(1, 0, 1, 15, 11, 15));
    public BenchBlock(Properties p) { super(p); registerDefaultState(defaultBlockState().setValue(HeatBlock.FACING, Direction.NORTH)); }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(HeatBlock.FACING); }
    @Override public BlockState getStateForPlacement(BlockPlaceContext c) { return defaultBlockState().setValue(HeatBlock.FACING, c.getHorizontalDirection().getOpposite()); }
    @Override protected BlockState rotate(BlockState s, Rotation r) { return s.setValue(HeatBlock.FACING, r.rotate(s.getValue(HeatBlock.FACING))); }
    @Override protected BlockState mirror(BlockState s, Mirror m) { return s.rotate(m.getRotation(s.getValue(HeatBlock.FACING))); }
    @Override protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return SHAPE; }
    @Override protected InteractionResult useWithoutItem(BlockState s, Level l, BlockPos p, Player pl, BlockHitResult hit) {
        if (pl instanceof ServerPlayer sp) sp.openMenu(new SimpleMenuProvider((id, inv, q) -> new BenchMenu(id, inv, p), getName()), p);
        return InteractionResult.sidedSuccess(l.isClientSide);
    }
}
