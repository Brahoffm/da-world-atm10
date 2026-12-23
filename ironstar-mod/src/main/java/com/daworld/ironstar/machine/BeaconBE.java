package com.daworld.ironstar.machine;

import com.daworld.ironstar.Reg4;
import com.daworld.ironstar.world.Fleet;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent;

/** The Dusk Beacon: while it has power no monster appears by itself for 96 blocks around. Spawners and spawn eggs still work. */
public class BeaconBE extends WorksBE {
    public static final int COST = 200, REACH = 96;
    public BeaconBE(BlockPos p, BlockState s) { super(Reg4.BEACON_BE.get(), p, s, 1_000_000, 100_000, 0); }
    public int reach() { return REACH + 32 * Math.min(2, Upgrade.REACH.in(ups)); }
    @Override protected HeatBE.Status work() { return cell.use(Math.round(COST * Upgrade.cost(ups))) ? HeatBE.Status.WORKING : HeatBE.Status.NO_POWER; }
    /** sideways only: it reaches all the way down */
    public boolean covers(double x, double z) { double a = x - worldPosition.getX() - .5, b = z - worldPosition.getZ() - .5; return status == HeatBE.Status.WORKING && a * a + b * b < reach() * reach(); }
    public static void spawn(FinalizeSpawnEvent e) {
        var t = e.getSpawnType(); if (t != MobSpawnType.NATURAL && t != MobSpawnType.PATROL && t != MobSpawnType.REINFORCEMENT || !(e.getEntity() instanceof Enemy)) return;
        for (BeaconBE b : Fleet.kind(e.getLevel().getLevel(), BeaconBE.class)) if (b.covers(e.getX(), e.getZ())) { e.setSpawnCancelled(true); e.setCanceled(true); return; }
    }
}
