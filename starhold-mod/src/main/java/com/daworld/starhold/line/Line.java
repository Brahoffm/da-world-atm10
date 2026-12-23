package com.daworld.starhold.line;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

import java.util.*;

/**
 * All docks that are linked. The line itself holds nothing: goods leave one machine only when another has room, so breaking a dock never loses any.
 * The shuttles one sees are only shown, see {@link Glide}.
 */
public final class Line {
    public static final int MOST = 16384;
    /** a head one can reach from another, and the way there */
    public record Stop(Head head, List<BlockPos> way) { }
    final List<PipeBE> pipes = new ArrayList<>(); final List<Head> heads = new ArrayList<>(); boolean dead, busy; private final Map<Head, List<Stop>> ways = new HashMap<>();

    static Line of(PipeBE from) {
        if (from.line != null && !from.line.dead) return from.line; Line n = new Line(); Deque<PipeBE> todo = new ArrayDeque<>(); todo.add(from); Set<PipeBE> been = new HashSet<>(); been.add(from);
        while (!todo.isEmpty() && n.pipes.size() < MOST) {
            PipeBE p = todo.poll(); if (p.line != null) p.line.dead = true; p.line = n; n.pipes.add(p);
            for (Direction d : Direction.values()) if (p.end(d) == PipeBlock.End.HEAD) n.heads.add(p.head(d)); for (PipeBE q : p.next()) if (been.add(q)) todo.add(q);
        }
        return n;
    }
    /** settings changed: the order in which heads are served may have too */
    void sort() { ways.clear(); }
    public int size() { return pipes.size(); } public int heads() { return heads.size(); }

    /** the other heads, the most important first and then the nearest */
    public List<Stop> from(Head h) {
        return ways.computeIfAbsent(h, k -> {
            Map<PipeBE, PipeBE> back = new HashMap<>(); Map<PipeBE, Integer> far = new HashMap<>(); Deque<PipeBE> todo = new ArrayDeque<>(); todo.add(h.pipe); back.put(h.pipe, null); far.put(h.pipe, 0);
            while (!todo.isEmpty()) { PipeBE p = todo.poll(); for (PipeBE q : p.next()) if (q.line == this && !back.containsKey(q)) { back.put(q, p); far.put(q, far.get(p) + 1); todo.add(q); } }
            List<Head> all = new ArrayList<>(heads); all.removeIf(o -> o == h || !far.containsKey(o.pipe) || o.pipe.getBlockPos().relative(o.side).equals(h.pipe.getBlockPos().relative(h.side)));
            all.sort(Comparator.<Head>comparingInt(o -> -o.priority()).thenComparingInt(o -> far.get(o.pipe)).thenComparingDouble(o -> o.pipe.getBlockPos().distSqr(h.pipe.getBlockPos()))); List<Stop> out = new ArrayList<>();
            for (Head o : all) { LinkedList<BlockPos> w = new LinkedList<>(); w.add(o.pipe.getBlockPos().relative(o.side)); for (PipeBE p = o.pipe; p != null; p = back.get(p)) w.addFirst(p.getBlockPos()); w.addFirst(h.pipe.getBlockPos().relative(h.side)); out.add(new Stop(o, List.copyOf(w))); }
            return out;
        });
    }
    /** with a Share Card every head of the same importance gets its turn, otherwise the nearest is filled first */
    private List<Stop> order(Head h, boolean sim) {
        List<Stop> all = from(h); if (!h.has(Card.SHARE) || all.size() < 2) return all; List<Stop> out = new ArrayList<>(all.size()); if (!sim) h.turn = (h.turn + 1) & 0xFFFFFF;
        for (int a = 0; a < all.size(); ) { int b = a; while (b < all.size() && all.get(b).head.priority() == all.get(a).head.priority()) b++; for (int k = 0; k < b - a; k++) out.add(all.get(a + (k + h.turn) % (b - a))); a = b; }
        return out;
    }
    static <T> T there(Head h, net.neoforged.neoforge.capabilities.BlockCapability<T, Direction> c) { BlockPos p = h.pipe.getBlockPos().relative(h.side); Level l = h.pipe.getLevel(); return l.isLoaded(p) ? l.getCapability(c, p, h.side.getOpposite()) : null; }

    // ---- items
    /** brings as much of this as the others take, and says what is left. Nothing may be sent back into the machine it came from */
    ItemStack send(Head from, ItemStack s, boolean sim) {
        if (busy) return s; busy = true; try {
            List<Stop> all = order(from, sim); int share = from.has(Card.SHARE) ? Math.max(1, (int) Math.ceil(s.getCount() / (double) Math.max(1, all.stream().filter(t -> t.head.out() && t.head.passes(s)).count()))) : Integer.MAX_VALUE; ItemStack left = s.copy();
            for (int turn = 0; turn < (share < s.getCount() ? 2 : 1) && !left.isEmpty(); turn++) for (Stop t : all) {
                if (left.isEmpty()) break; Head o = t.head; if (!o.out() || !o.passes(left)) continue; IItemHandler h = there(o, Capabilities.ItemHandler.BLOCK); if (h == null) continue; int n = Math.min(left.getCount(), turn == 0 ? share : Integer.MAX_VALUE); if (sim && turn == 1) break; if (o.keep() > 0) n = Math.min(n, o.keep() - count(h, left)); if (n <= 0) continue;
                int took = n - ItemHandlerHelper.insertItemStacked(h, left.copyWithCount(n), sim).getCount(); if (took > 0) { if (!sim) Glide.item(from, t, left.copyWithCount(1)); left.shrink(took); }
            }
            return left;
        } finally { busy = false; }
    }
    static int count(IItemHandler h, ItemStack s) { int n = 0; for (int k = 0; k < h.getSlots(); k++) if (ItemStack.isSameItemSameComponents(h.getStackInSlot(k), s)) n += h.getStackInSlot(k).getCount(); return n; }
    /** out of the machine at this head and into the others; true when something moved */
    boolean pullItems(Head h) {
        IItemHandler m = there(h, Capabilities.ItemHandler.BLOCK); if (m == null) return false; boolean any = false; int full = 0;
        for (int k = 0; k < m.getSlots(); k++) {
            int n = h.itemsLeft(); if (n <= 0) break; ItemStack s = m.extractItem(k, n, true); if (s.isEmpty() || !h.passes(s)) continue; if (h.keep() > 0) { n = Math.min(s.getCount(), count(m, s) - h.keep()); if (n <= 0) continue; s = s.copyWithCount(n); }
            int fits = s.getCount() - send(h, s, true).getCount(); if (fits <= 0) { if (++full >= 27) break; continue; }
            ItemStack real = m.extractItem(k, fits, false); if (real.isEmpty()) continue; ItemStack left = send(h, real, false); int went = real.getCount() - left.getCount(); if (went > 0) { h.usedItems(went); any = true; }
            if (!left.isEmpty()) { left = ItemHandlerHelper.insertItemStacked(m, left, false); if (!left.isEmpty()) Block.popResource(h.pipe.getLevel(), h.pipe.getBlockPos(), left); }
        }
        if (!any && full > 0) h.status = Head.Status.NO_ROOM; return any;
    }

    // ---- liquids and gas
    static boolean hot(Head h, FluidStack f) { return !h.pipe.tier.heatproof() && f.getFluidType().getTemperature(f) > com.daworld.starhold.Tier.HOT; }
    int send(Head from, FluidStack f, FluidAction a) {
        if (busy || f.isEmpty()) return 0; busy = true; try {
            List<Stop> all = order(from, a.simulate()); int left = f.getAmount(), share = from.has(Card.SHARE) ? Math.max(1, (int) Math.ceil(left / (double) Math.max(1, all.stream().filter(t -> t.head.out() && t.head.passes(f)).count()))) : Integer.MAX_VALUE;
            for (int turn = 0; turn < (share < f.getAmount() ? 2 : 1) && left > 0; turn++) for (Stop t : all) {
                if (left <= 0) break; Head o = t.head; if (!o.out() || !o.passes(f)) continue; IFluidHandler h = there(o, Capabilities.FluidHandler.BLOCK); if (h == null) continue; int n = Math.min(left, turn == 0 ? share : Integer.MAX_VALUE); if (a.simulate() && turn == 1) break; if (o.keep() > 0) n = Math.min(n, (int) Math.min(Integer.MAX_VALUE, o.keep() * 1000L - count(h, f))); if (n <= 0) continue;
                int took = h.fill(f.copyWithAmount(n), a); if (took > 0) { if (a.execute()) Glide.fluid(from, t, f); left -= took; }
            }
            return f.getAmount() - left;
        } finally { busy = false; }
    }
    static long count(IFluidHandler h, FluidStack f) { long n = 0; for (int k = 0; k < h.getTanks(); k++) if (FluidStack.isSameFluidSameComponents(h.getFluidInTank(k), f)) n += h.getFluidInTank(k).getAmount(); return n; }
    boolean pullFluids(Head h) {
        IFluidHandler m = there(h, Capabilities.FluidHandler.BLOCK); if (m == null) return false; boolean any = false; List<FluidStack> been = new ArrayList<>();
        for (int k = 0; k < m.getTanks(); k++) {
            int n = h.fluidLeft(); if (n <= 0) break; FluidStack f = m.getFluidInTank(k).copy(); if (f.isEmpty() || !h.passes(f) || been.stream().anyMatch(q -> FluidStack.isSameFluidSameComponents(q, f))) continue; been.add(f); if (hot(h, f)) { h.status = Head.Status.TOO_HOT; continue; }
            if (h.keep() > 0) n = (int) Math.min(n, count(m, f) - h.keep() * 1000L); if (n <= 0) continue; FluidStack can = m.drain(f.copyWithAmount(n), FluidAction.SIMULATE); if (can.isEmpty()) continue; int fits = send(h, can, FluidAction.SIMULATE); if (fits <= 0) { h.status = Head.Status.NO_ROOM; continue; }
            FluidStack real = m.drain(can.copyWithAmount(fits), FluidAction.EXECUTE); int went = send(h, real, FluidAction.EXECUTE); if (went > 0) { h.usedFluid(went); any = true; } if (went < real.getAmount()) m.fill(real.copyWithAmount(real.getAmount() - went), FluidAction.EXECUTE);
        }
        return any;
    }

    // ---- power
    int send(Head from, int n, boolean sim) {
        if (busy || n <= 0) return 0; busy = true; try { int left = n; for (Stop t : order(from, sim)) { if (left <= 0) break; Head o = t.head; if (!o.out() || !o.power) continue; IEnergyStorage h = there(o, Capabilities.EnergyStorage.BLOCK); if (h != null && h.canReceive()) left -= h.receiveEnergy(left, sim); } return n - left; } finally { busy = false; }
    }
    boolean pullPower(Head h) {
        IEnergyStorage m = there(h, Capabilities.EnergyStorage.BLOCK); if (m == null || !m.canExtract()) return false; int n = m.extractEnergy(h.power(), true); if (n <= 0) return false; n = send(h, n, true); if (n <= 0) return false;
        n = m.extractEnergy(n, false); int went = send(h, n, false); if (went < n) m.receiveEnergy(n - went, false); return went > 0;
    }
}
