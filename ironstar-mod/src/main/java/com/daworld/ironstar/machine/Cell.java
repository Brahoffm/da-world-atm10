package com.daworld.ironstar.machine;

import net.neoforged.neoforge.energy.EnergyStorage;

/** a machine's own store of power */
public class Cell extends EnergyStorage {
    private final Runnable changed;
    public Cell(int room, int in, int out, Runnable changed) { super(room, in, out); this.changed = changed; }
    @Override public int receiveEnergy(int n, boolean sim) { int r = super.receiveEnergy(n, sim); if (r > 0 && !sim) changed.run(); return r; }
    @Override public int extractEnergy(int n, boolean sim) { int r = super.extractEnergy(n, sim); if (r > 0 && !sim) changed.run(); return r; }
    public void set(int n) { energy = Math.clamp(n, 0, capacity); }
    /** the machine itself: all of it or nothing */
    public boolean use(int n) { if (energy < n) return false; energy -= n; return true; }
    /** the machine itself: what fits */
    public void make(int n) { energy = Math.min(capacity, energy + n); }
}
