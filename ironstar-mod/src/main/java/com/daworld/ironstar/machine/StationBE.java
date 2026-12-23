package com.daworld.ironstar.machine;

import com.daworld.ironstar.Reg3;
import com.daworld.ironstar.net.Net;
import com.daworld.ironstar.world.Scans;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;

/** The Survey Station: the scanners' map, 33 chunks across, and it hears what lies too deep for them. */
public class StationBE extends WorksBE {
    public static final int COST = 40_000; private int busy;
    public StationBE(BlockPos p, BlockState s) { super(Reg3.STATION_BE.get(), p, s, 400_000, 8_000, 0); }
    /** chunks each way */
    public int reach() { return 16 + 4 * Math.min(2, Upgrade.REACH.in(ups)); }
    @Override protected HeatBE.Status work() { if (busy > 0) { busy--; return HeatBE.Status.WORKING; } return cell.getEnergyStored() < Math.round(COST * Upgrade.cost(ups)) ? HeatBE.Status.NO_POWER : HeatBE.Status.IDLE; }
    public void survey(ServerPlayer p, String target) {
        ChunkPos c = new ChunkPos(worldPosition); if (busy > 0 || !ready()) return;
        if (Big.halted(this, level.hasNeighborSignal(worldPosition)) || !cell.use(Math.round(COST * Upgrade.cost(ups)))) { PacketDistributor.sendToPlayer(p, new Net.Began(c.x, c.z, false, Component.translatable(cell.getEnergyStored() < COST ? "ironstar.status.no_power" : "ironstar.status.paused"), List.of())); return; }
        int each = Math.round(6 * Upgrade.speed(ups)), n = reach() * 2 + 1; if (Scans.begin(p, target, c, reach(), 2, each)) busy = n * n / each; else cell.make(Math.round(COST * Upgrade.cost(ups))); setChanged();
    }
}
