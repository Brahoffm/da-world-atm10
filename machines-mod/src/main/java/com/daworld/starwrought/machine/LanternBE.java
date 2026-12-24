package com.daworld.starwrought.machine;

import com.daworld.starwrought.Reg;
import com.daworld.starwrought.singularity.Souls;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/** Soul Lantern: catches the souls of what dies near it and hands them on as items. It needs no power, and its sides push from the start, so it can simply stand on a press or a chest. */
public class LanternBE extends MachineBE {
    private static final int ROOM = 100_000;
    /** caught, but not yet in a slot; and all it ever caught */
    private int waiting, caught, glow;
    public LanternBE(BlockPos p, BlockState s) { super(Reg.LANTERN_BE.get(), p, s, 0, 3, 0, 0); for (Port.Side d : Port.Side.values()) setSide(d, Port.OUTPUT); }
    @Override protected boolean accepts(int slot, ItemStack s) { return false; }
    @Override protected Status check() { return Status.IDLE; }
    @Override protected int time() { return 1; }
    @Override protected int power() { return 0; }
    @Override protected void finish() { }
    @Override public int runeSlots() { return 0; }
    @Override public Port nextPort(Port p, boolean back) { Port n = p.next(back); return n == Port.INPUT || n == Port.POWER ? nextPort(n, back) : n; }
    @Override public net.neoforged.neoforge.energy.IEnergyStorage powerAt(net.minecraft.core.Direction d) { return null; }
    @Override protected int extra() { return caught; }
    public int room() { return ROOM - waiting; }
    /** @return how many it had room for */
    public int take(int n) { n = Math.min(n, room()); waiting += n; caught = (int) Math.min(Integer.MAX_VALUE, (long) caught + n); glow = 60; spread(); setChanged(); return n; }
    private void spread() {
        while (waiting > 0) { int n = Math.min(waiting, 64), left = put(new ItemStack(Reg.SOUL.get(), n), 0, outs).getCount(); waiting -= n - left; if (left > 0) return; }
    }
    @Override public void serverTick() {
        if (waiting > 0) { int was = waiting; spread(); if (was != waiting) setChanged(); }
        pushOut(); if (glow > 0) glow--; status = waiting > 0 ? Status.FULL : glow > 0 ? Status.WORKING : Status.IDLE; light(glow > 0);
    }
    @Override public void onLoad() { super.onLoad(); Souls.add(this); }
    @Override public void setRemoved() { Souls.remove(this); super.setRemoved(); }
    @Override public void onChunkUnloaded() { Souls.remove(this); super.onChunkUnloaded(); }
    @Override public void dropAll() { super.dropAll(); while (waiting > 0) { int n = Math.min(64, waiting); waiting -= n; net.minecraft.world.Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), new ItemStack(Reg.SOUL.get(), n)); } }
    @Override protected void saveAdditional(CompoundTag t, HolderLookup.Provider r) { super.saveAdditional(t, r); t.putInt("waiting", waiting); t.putInt("caught", caught); }
    @Override protected void loadAdditional(CompoundTag t, HolderLookup.Provider r) { super.loadAdditional(t, r); waiting = t.getInt("waiting"); caught = t.getInt("caught"); }
}
