package com.daworld.starhold.store;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/** One liquid. Locked, it takes only that one, even once it has run dry. */
public class DrumTank extends FluidTank {
    private final Runnable changed; private FluidStack lock = FluidStack.EMPTY;
    public DrumTank(int cap, Runnable changed) { super(cap); this.changed = changed; }
    @Override public boolean isFluidValid(FluidStack s) { return lock.isEmpty() || FluidStack.isSameFluidSameComponents(lock, s); }
    @Override protected void onContentsChanged() { changed.run(); }
    public FluidStack lock() { return lock; }
    public void lock(FluidStack f) { lock = f.isEmpty() ? FluidStack.EMPTY : f.copyWithAmount(1); changed.run(); }
    /** true when something changed: an empty drum has nothing to lock to */
    public boolean toggle() { if (lock.isEmpty() && fluid.isEmpty()) return false; lock(lock.isEmpty() ? fluid : FluidStack.EMPTY); return true; }
    public void put(FluidStack f, FluidStack l) { fluid = f.copyWithAmount(Math.min(f.getAmount(), capacity)); lock = l; }
    public CompoundTag save(HolderLookup.Provider r) { CompoundTag t = new CompoundTag(); if (!fluid.isEmpty()) t.put("fluid", fluid.save(r)); if (!lock.isEmpty()) t.put("lock", lock.save(r)); return t; }
    public void load(HolderLookup.Provider r, CompoundTag t) { fluid = FluidStack.parseOptional(r, t.getCompound("fluid")); lock = FluidStack.parseOptional(r, t.getCompound("lock")); }
}
