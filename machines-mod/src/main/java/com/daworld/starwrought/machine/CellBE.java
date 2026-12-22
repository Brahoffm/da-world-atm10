package com.daworld.starwrought.machine;

import com.daworld.starwrought.Reg;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;

import java.util.ArrayList;
import java.util.List;

/** Star Cell: stores power. Cells that touch act as one: a cable on any of them reaches all of it. Each still holds its own share, so taking one away loses nothing. */
public class CellBE extends MachineBE {
    public static final int CAP = 5_000_000, MOST = 64;
    /** the cells that act as one. Thrown away and made again when a cell comes or goes */
    static final class Bank {
        final List<CellBE> cells = new ArrayList<>(); boolean valid = true; private long evened = -1;
        int stored() { int n = 0; for (CellBE c : cells) n += c.energy.getEnergyStored(); return n; }
        int room() { return cells.size() * CAP - stored(); }
        /** adds (or takes, when negative) and shares the total out evenly */
        void change(int by) { spread(stored() + by); }
        void spread(int all) {
            int n = cells.size(), each = all / n, more = all % n;
            for (int i = 0; i < n; i++) { CellBE c = cells.get(i); int v = each + (i < more ? 1 : 0); if (v != c.energy.getEnergyStored()) { c.energy.set(v); c.setChanged(); } }
        }
    }
    private Bank bank;
    private int shown = -1;
    public CellBE(BlockPos p, BlockState s) { super(Reg.CELL_BE.get(), p, s, 1, 0, CAP, CAP); }
    Bank bank() {
        if (bank != null && bank.valid) return bank;
        Bank b = new Bank(); b.cells.add(this); bank = b;
        for (int i = 0; i < b.cells.size(); i++) for (Direction d : Direction.values()) {
            BlockPos at = b.cells.get(i).worldPosition.relative(d);
            if (b.cells.size() >= MOST || !level.isLoaded(at) || !(level.getBlockEntity(at) instanceof CellBE c) || c.isRemoved() || b.cells.contains(c)) continue;
            if (c.bank != null && c.bank.valid && c.bank != b) { if (c.bank.cells.size() >= MOST) continue; c.bank.valid = false; }
            c.bank = b; b.cells.add(c);
        }
        return b;
    }
    private void split() { if (bank != null) bank.valid = false; }
    @Override public void onLoad() {
        super.onLoad();
        if (!level.isClientSide) for (Direction d : Direction.values()) { BlockPos at = worldPosition.relative(d); if (level.isLoaded(at) && level.getBlockEntity(at) instanceof CellBE c) c.split(); }
    }
    @Override public void setRemoved() { split(); super.setRemoved(); }
    @Override public void onChunkUnloaded() { split(); super.onChunkUnloaded(); }
    public int cells() { return level.isClientSide ? 1 : bank().cells.size(); }

    @Override protected boolean accepts(int slot, ItemStack s) { var e = s.getCapability(Capabilities.EnergyStorage.ITEM); return e != null && e.canReceive(); }
    @Override protected Status check() { return Status.IDLE; }
    @Override protected int time() { return 1; }
    @Override protected int power() { return 1; }
    @Override protected void finish() { }
    @Override public int runeSlots() { return 0; }
    @Override protected int maxOut() { return CAP; }
    @Override protected int extra() { return cells(); }
    @Override protected int shownEnergy() { return bank().stored(); }
    @Override protected int shownProgress() { return (int) (bank().stored() * 1000L / (cells() * (long) CAP)); }
    @Override public int signal() { return level.isClientSide ? 0 : (int) Math.ceil(bank().stored() * 15.0 / (cells() * (double) CAP)); }
    /** Everything, Input, Output, Off: Power would be the same as Input */
    @Override public Port nextPort(Port p, boolean back) { Port n = p.next(back); return n == Port.POWER ? n.next(back) : n; }
    /** in through Everything, Input and Power, out through Everything and Output */
    @Override public IEnergyStorage powerAt(Direction d) {
        Port p = port(d);
        return p == Port.OFF ? null : new IEnergyStorage() {
            @Override public int receiveEnergy(int n, boolean sim) { if (!canReceive() || n <= 0) return 0; Bank b = bank(); n = Math.min(n, b.room()); if (!sim && n > 0) b.change(n); return n; }
            @Override public int extractEnergy(int n, boolean sim) { if (!canExtract() || n <= 0) return 0; Bank b = bank(); n = Math.min(n, b.stored()); if (!sim && n > 0) b.change(-n); return n; }
            @Override public int getEnergyStored() { return bank().stored(); }
            @Override public int getMaxEnergyStored() { return bank().cells.size() * CAP; }
            @Override public boolean canExtract() { return p.out; }
            @Override public boolean canReceive() { return p.in || p.power; }
        };
    }
    @Override public void serverTick() {
        Bank b = bank(); long now = level.getGameTime();
        if (b.evened != now) { b.evened = now; b.spread(b.stored()); }
        ItemStack s = in(0); var e = s.isEmpty() ? null : s.getCapability(Capabilities.EnergyStorage.ITEM);
        if (e != null) { int n = e.receiveEnergy(b.stored(), true); if (n > 0) { b.change(-e.receiveEnergy(n, false)); setChanged(); } }
        for (Direction d : Direction.values()) if (port(d) == Port.OUTPUT && !(level.getBlockEntity(worldPosition.relative(d)) instanceof CellBE)) Port.pushPower(powerAt(d), level, worldPosition.relative(d), d);
        boolean any = energy.getEnergyStored() > 0; status = any ? Status.WORKING : Status.IDLE; light(any);
        int step = (int) (energy.getEnergyStored() * 24L / CAP);
        if (step != shown && now % 5 == 0) { shown = step; level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS); level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock()); }
    }
    // ---- picked up, it keeps its power
    @Override protected void applyImplicitComponents(DataComponentInput in) { super.applyImplicitComponents(in); energy.set(in.getOrDefault(Reg.STORED.get(), 0)); }
    @Override protected void collectImplicitComponents(DataComponentMap.Builder b) { super.collectImplicitComponents(b); if (energy.getEnergyStored() > 0) b.set(Reg.STORED.get(), energy.getEnergyStored()); }
    @SuppressWarnings("deprecation") @Override public void removeComponentsFromTag(CompoundTag t) { t.remove("energy"); }
}
