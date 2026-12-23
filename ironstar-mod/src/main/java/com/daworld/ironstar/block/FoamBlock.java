package com.daworld.ironstar.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** Tarfoam: a soft landing from any height */
public class FoamBlock extends Block {
    public FoamBlock(Properties p) { super(p); }
    @Override public void fallOn(Level l, BlockState s, BlockPos p, Entity e, float far) { e.causeFallDamage(far, 0, l.damageSources().fall()); }
}
