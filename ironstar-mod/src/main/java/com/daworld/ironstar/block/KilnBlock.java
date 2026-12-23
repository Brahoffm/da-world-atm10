package com.daworld.ironstar.block;

import com.daworld.ironstar.machine.KilnBE;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.Shapes;

/** the Field Kiln's own block. BUILT while its walls are whole: then the walls are {@link KilnShell} and all of it is drawn as one shape */
public class KilnBlock extends HeatBlock {
    public static final BooleanProperty BUILT = BooleanProperty.create("built");
    public KilnBlock(Properties p) { super(p, KilnBE::new, Shapes.block()); registerDefaultState(defaultBlockState().setValue(BUILT, false)); }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { super.createBlockStateDefinition(b); b.add(BUILT); }
    @Override protected void onRemove(BlockState s, Level l, BlockPos p, BlockState now, boolean moved) {
        if (s.getValue(BUILT) && (!s.is(now.getBlock()) || s.getValue(FACING) != now.getValue(FACING))) KilnBE.open(l, p, s.getValue(FACING));
        super.onRemove(s, l, p, now, moved);
    }
}
