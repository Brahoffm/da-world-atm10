package com.daworld.startouched.ship;

import net.minecraft.core.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;

/** the open rift: seen from both sides, walked through like air */
public final class VeilBlock extends Block {
    public VeilBlock(Properties p) { super(p); }
    @Override protected boolean skipRendering(BlockState s, BlockState next, Direction d) { return next.is(this) || super.skipRendering(s, next, d); }
    @Override protected float getShadeBrightness(BlockState s, BlockGetter l, BlockPos p) { return 1; }
}
