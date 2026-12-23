package com.daworld.ironstar.machine;

import com.daworld.ironstar.Reg;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

/** The first machine: one block, burns coal, and cooks things in Seep or Tar. */
public class CrucibleBE extends HeatBE {
    public static final int TANK = 8000;
    public CrucibleBE(BlockPos p, BlockState s) { super(Reg.CRUCIBLE_BE.get(), p, s, 0, 3, 1, TANK, 1, Making.Kind.CRUCIBLE); }
}
