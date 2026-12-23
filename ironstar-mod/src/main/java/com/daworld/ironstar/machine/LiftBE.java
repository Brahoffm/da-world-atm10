package com.daworld.ironstar.machine;

import com.daworld.ironstar.Reg3;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/** The Lift Pad: whoever steps into the column above it floats up; sneaking lets you down softly. Redstone turns it off. */
public class LiftBE extends SmallBE {
    public static final int TALL = 24; private int high, look;
    public LiftBE(BlockPos p, BlockState s) { super(Reg3.LIFT_BE.get(), p, s); }
    public int high() { return high; }
    @Override public void tick() {
        if (look-- <= 0) { look = 10; high = 0; while (high < TALL && level.getBlockState(worldPosition.above(high + 1)).getCollisionShape(level, worldPosition.above(high + 1)).isEmpty()) high++; if (!level.isClientSide) lit(!level.hasNeighborSignal(worldPosition)); }
        if (high == 0 || !getBlockState().getValue(com.daworld.ironstar.block.HeatBlock.LIT)) return; double top = worldPosition.getY() + 1 + high;
        for (Entity e : level.getEntitiesOfClass(Entity.class, new AABB(worldPosition).move(0, 1, 0).expandTowards(0, high - 1 + .9, 0).deflate(.05, 0, .05))) {
            if (e.isSpectator() || e instanceof Player p && p.getAbilities().flying) continue; e.resetFallDistance(); if (level.isClientSide ? !(e instanceof Player p && p.isLocalPlayer()) : e instanceof Player) continue;           // players move themselves
            // it stops short of the top, so that one can step off there
            var v = e.getDeltaMovement(); double up = e.isShiftKeyDown() ? -.28 : Math.min(.42, (top - (high == TALL ? 1 : e.getBbHeight() + .1) - e.getY()) * .25 + .08); if (up > v.y || e.isShiftKeyDown()) e.setDeltaMovement(v.x, up, v.z); e.hasImpulse = true;
        }
    }
}
