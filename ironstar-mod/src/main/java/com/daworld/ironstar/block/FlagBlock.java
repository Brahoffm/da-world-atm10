package com.daworld.ironstar.block;

import com.daworld.ironstar.world.Flags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Marks its chunk on everyone's scanner. A flag renamed on an anvil shows that name. */
public class FlagBlock extends Block {
    static final VoxelShape SHAPE = Block.box(5, 0, 5, 11, 16, 11);
    public FlagBlock(Properties p) { super(p); registerDefaultState(defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH)); }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(HorizontalDirectionalBlock.FACING); }
    @Override public BlockState getStateForPlacement(BlockPlaceContext c) { BlockState s = defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, c.getHorizontalDirection()); return s.canSurvive(c.getLevel(), c.getClickedPos()) ? s : null; }
    @Override protected BlockState rotate(BlockState s, net.minecraft.world.level.block.Rotation r) { return s.setValue(HorizontalDirectionalBlock.FACING, r.rotate(s.getValue(HorizontalDirectionalBlock.FACING))); }
    @Override protected BlockState mirror(BlockState s, net.minecraft.world.level.block.Mirror m) { return s.rotate(m.getRotation(s.getValue(HorizontalDirectionalBlock.FACING))); }
    @Override protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return SHAPE; }
    @Override protected boolean canSurvive(BlockState s, LevelReader l, BlockPos p) { return l.getBlockState(p.below()).isFaceSturdy(l, p.below(), Direction.UP); }
    @Override protected BlockState updateShape(BlockState s, Direction d, BlockState n, LevelAccessor l, BlockPos p, BlockPos np) { return s.canSurvive(l, p) ? s : Blocks.AIR.defaultBlockState(); }
    @Override public void setPlacedBy(Level l, BlockPos p, BlockState s, LivingEntity by, ItemStack st) {
        if (!(l instanceof ServerLevel sl)) return;
        var n = st.get(net.minecraft.core.component.DataComponents.CUSTOM_NAME);
        Flags.of(sl).put(p, n != null ? n.getString() : by == null ? "" : by.getName().getString());
    }
    @Override protected void onRemove(BlockState s, Level l, BlockPos p, BlockState now, boolean moved) { if (!now.is(this) && l instanceof ServerLevel sl) Flags.of(sl).remove(p); super.onRemove(s, l, p, now, moved); }
}
