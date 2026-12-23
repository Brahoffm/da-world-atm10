package com.daworld.ironstar.world;

import com.daworld.ironstar.block.DuctBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

import java.util.*;

/** Lines of wire or pipe. A line is only looked up when something flows, and remembered until a piece of any line changes. */
public final class Ducts {
    private static final int LONGEST = 4096;
    private record Out(BlockPos at, Direction side, BlockPos from, boolean pulls) { }
    private static final class Line { final List<Out> outs = new ArrayList<>(); int next; long made, used = -100; boolean cut, weak; }
    private static final Map<Level, Map<BlockPos, Line>> LINES = new WeakHashMap<>();
    /** something is flowing already: two lines that feed each other must not go round for ever */
    private static boolean busy;

    public static void changed(Level l) { if (!l.isClientSide) LINES.remove(l); }
    public static boolean takes(Level l, BlockPos p, Direction side, boolean power) { return power ? l.getCapability(Capabilities.EnergyStorage.BLOCK, p, side) != null : l.getCapability(Capabilities.FluidHandler.BLOCK, p, side) != null; }

    private static Line line(ServerLevel l, BlockPos start) {
        Map<BlockPos, Line> all = LINES.computeIfAbsent(l, k -> new HashMap<>()); Line n = all.get(start); if (n != null && !(n.cut && l.getGameTime() - n.made > 100)) return n;
        n = new Line(); n.made = l.getGameTime(); ArrayDeque<BlockPos> todo = new ArrayDeque<>(List.of(start)); Set<BlockPos> seen = new HashSet<>(todo);
        while (!todo.isEmpty()) {
            BlockPos p = todo.poll(); BlockState s = l.getBlockState(p); if (!(s.getBlock() instanceof DuctBlock d)) continue; all.put(p, n); if (!d.strong) n.weak = true;
            for (Direction f : Direction.values()) {
                DuctBlock.End e = s.getValue(DuctBlock.END.get(f)); if (e == DuctBlock.End.NONE) continue; BlockPos q = p.relative(f);
                if (!l.isLoaded(q)) { n.cut = true; continue; }                                          // its other half isn't loaded: look again later
                if (d.kin(l.getBlockState(q))) { if (seen.size() < LONGEST && seen.add(q)) todo.add(q); } else n.outs.add(new Out(q, f.getOpposite(), p, e == DuctBlock.End.PULL));
            }
        }
        return n;
    }
    private static List<Out> turn(ServerLevel l, Line n, BlockPos at, Direction side) {
        List<Out> r = new ArrayList<>(); int k = n.outs.size(); if (k > 0) n.next = (n.next + 1) % k;
        for (int i = 0; i < k; i++) { Out o = n.outs.get((n.next + i) % k); if (!o.pulls && !(o.from.equals(at) && o.side.getOpposite() == side) && l.isLoaded(o.at)) r.add(o); }
        return r;
    }
    /** whether power went through this wire in the last second */
    public static boolean live(ServerLevel l, BlockPos p) { var m = LINES.get(l); Line n = m == null ? null : m.get(p); return n != null && l.getGameTime() - n.used < 20; }

    static int push(ServerLevel l, BlockPos at, Direction side, int most, boolean sim) {
        if (busy || most <= 0) return 0; busy = true;
        try {
            Line n = line(l, at); List<IEnergyStorage> to = new ArrayList<>(); for (Out o : turn(l, n, at, side)) { var c = l.getCapability(Capabilities.EnergyStorage.BLOCK, o.at, o.side); if (c != null && c.canReceive()) to.add(c); }
            int left = most; for (int k = 0; k < to.size() && left > 0; k++) left -= to.get(k).receiveEnergy(Math.max(1, left / (to.size() - k)), sim);            // shared out evenly; the later ones get what the earlier ones didn't want
            if (left < most && !sim) n.used = l.getGameTime(); return most - left;
        } finally { busy = false; }
    }
    static int push(ServerLevel l, BlockPos at, Direction side, FluidStack what, IFluidHandler.FluidAction a) {
        if (busy || what.isEmpty()) return 0; busy = true;
        try {
            Line n = line(l, at); if (n.weak && com.daworld.ironstar.Reg3.hot(what)) return 0;                              // one ordinary pipe in the line and Coremelt stays out of it
            int left = what.getAmount(); for (Out o : turn(l, n, at, side)) { if (left <= 0) break; var c = l.getCapability(Capabilities.FluidHandler.BLOCK, o.at, o.side); if (c != null) left -= c.fill(what.copyWithAmount(left), a); }
            return what.getAmount() - left;
        } finally { busy = false; }
    }
    /** ten ticks' worth, from whatever stands at this end */
    public static void pull(ServerLevel l, BlockPos at, Direction side, DuctBlock d) {
        BlockPos q = at.relative(side); if (!l.isLoaded(q)) return;
        if (d.power) { var c = l.getCapability(Capabilities.EnergyStorage.BLOCK, q, side.getOpposite()); if (c == null) return; int n = push(l, at, side, c.extractEnergy(d.flow * 10, true), true); if (n > 0) { n = c.extractEnergy(n, false); push(l, at, side, n, false); } return; }
        var c = l.getCapability(Capabilities.FluidHandler.BLOCK, q, side.getOpposite()); if (c == null) return;
        // each liquid in turn, so that one that nobody wants doesn't hold up the rest
        for (int t = 0; t < c.getTanks(); t++) { FluidStack f = c.getFluidInTank(t); if (f.isEmpty()) continue; FluidStack can = c.drain(f.copyWithAmount(Math.min(f.getAmount(), d.flow * 10)), IFluidHandler.FluidAction.SIMULATE); int n = push(l, at, side, can, IFluidHandler.FluidAction.SIMULATE); if (n > 0) { push(l, at, side, c.drain(can.copyWithAmount(n), IFluidHandler.FluidAction.EXECUTE), IFluidHandler.FluidAction.EXECUTE); return; } }
    }

    /** what a machine beside a wire sees */
    public static IEnergyStorage power(Level l, BlockPos p, Direction side, DuctBlock d) {
        return side == null ? null : new IEnergyStorage() {
            @Override public int receiveEnergy(int n, boolean sim) { return l instanceof ServerLevel s && s.getBlockState(p).getValue(DuctBlock.END.get(side)) != DuctBlock.End.PULL ? push(s, p, side, Math.min(n, d.flow), sim) : 0; }
            @Override public int extractEnergy(int n, boolean sim) { return 0; }
            @Override public int getEnergyStored() { return 0; }
            @Override public int getMaxEnergyStored() { return d.flow; }
            @Override public boolean canExtract() { return false; }
            @Override public boolean canReceive() { return true; }
        };
    }
    public static IFluidHandler fluid(Level l, BlockPos p, Direction side, DuctBlock d) {
        return side == null ? null : new IFluidHandler() {
            @Override public int getTanks() { return 1; }
            @Override public FluidStack getFluidInTank(int t) { return FluidStack.EMPTY; }
            @Override public int getTankCapacity(int t) { return d.flow; }
            @Override public boolean isFluidValid(int t, FluidStack f) { return true; }
            @Override public int fill(FluidStack f, FluidAction a) { return l instanceof ServerLevel s && s.getBlockState(p).getValue(DuctBlock.END.get(side)) != DuctBlock.End.PULL ? push(s, p, side, f.copyWithAmount(Math.min(f.getAmount(), d.flow)), a) : 0; }
            @Override public FluidStack drain(FluidStack f, FluidAction a) { return FluidStack.EMPTY; }
            @Override public FluidStack drain(int n, FluidAction a) { return FluidStack.EMPTY; }
        };
    }
}
