package com.daworld.starwrought.machine;

import com.daworld.starwrought.Reg;
import com.daworld.starwrought.singularity.Kind;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.SlotItemHandler;

/** One window for every machine: the slots lay themselves out from how many inputs and outputs it has. */
public class MachineMenu extends AbstractContainerMenu {
    public static final int MID_Y = 54;
    /** the Star Forge has its big grid on the left and everything else beside it; all others share one layout */
    public final int w, h, invX, invY;
    public static final int STEP_UP = 12, STEP_DOWN = 13, CLEAR = 14, FEED = 15;
    public final MachineBE machine;
    public final ContainerData data;

    public MachineMenu(int id, Inventory inv, MachineBE m) {
        super(Reg.MENU.get(), id);
        machine = m; data = m.getLevel().isClientSide ? new SimpleContainerData(MachineBE.DATA) : m.data;
        boolean big = m instanceof ForgeBE; w = big ? 358 : 226; h = big ? 196 : m instanceof PressBE ? 254 : 198; invX = big ? 186 : 33; invY = big ? 112 : m instanceof PressBE ? 170 : 114;
        if (big) { for (int k = 0; k < 81; k++) addSlot(new SlotItemHandler(m.items, k, 11 + k % 9 * 18, 27 + k / 9 * 18)); addSlot(new SlotItemHandler(m.items, 81, 291, MID_Y - 7)); addSlot(new SlotItemHandler(m.items, 82, 291, MID_Y + 13)); }
        else { grid(0, m.ins, m.ins > 4 ? 3 : m.ins > 1 && m.ins != 3 ? 2 : 1, 48); grid(m.ins, m.outs, m.outs > 9 ? 4 : m.outs > 4 ? 3 : m.outs > 2 ? 2 : 1, 157); }
        for (int k = 0; k < m.runeSlots(); k++) addSlot(new SlotItemHandler(m.items, m.ins + m.outs + k, big ? 331 : 202, 28 + k * 19));
        for (int r = 0; r < 3; r++) for (int c = 0; c < 9; c++) addSlot(new Slot(inv, 9 + r * 9 + c, invX + c * 18, invY + r * 18));
        for (int c = 0; c < 9; c++) addSlot(new Slot(inv, c, invX + c * 18, invY + 58));
        addDataSlots(data);
    }
    private void grid(int from, int n, int cols, int midX) {
        int rows = (n + cols - 1) / cols;
        for (int i = 0; i < n; i++) addSlot(new SlotItemHandler(machine.items, from + i, midX - cols * 9 + 1 + i % cols * 18, MID_Y - rows * 9 + (rows > 3 ? 3 : 1) + i / cols * 18));
    }
    public int cost() { return number(4); }
    public int extra() { return number(6); }
    /** the press's own numbers, see PressBE.more */
    public float share(Kind k) { return more(k.ordinal()) / 10_000f; }
    public long points() { long n = 0; for (int k = 0; k < 4; k++) n |= (long) more(5 + k) << 16 * k; return n; }
    /** how far a big machine is with its next relic */
    public float relic() { return more(machine instanceof PressBE ? PressBE.MORE - 1 : 0) / 1000f; }
    public int step() { return more(9); }
    public boolean feeds() { return more(10) != 0; }
    public int tank() { return more(12) << 16 | more(11); }
    public net.minecraft.world.level.material.Fluid liquid() { return net.minecraft.core.registries.BuiltInRegistries.FLUID.byId(more(14) << 16 | more(13)); }
    public int waits() { return more(16) << 16 | more(15); }
    private int more(int i) { return data.get(8 + i) & 0xFFFF; }
    private int number(int i) { return (data.get(i + 1) & 0xFFFF) << 16 | data.get(i) & 0xFFFF; }
    /** Star Cells side by side fill one bar */
    public int most() { return machine instanceof CellBE ? Math.max(1, extra()) * CellBE.CAP : Math.max(1, machine.energy.getMaxEnergyStored()); }
    public float progress() { return data.get(0) / 1000f; }
    public int energy() { return number(1); }
    public MachineBE.Status status() { return MachineBE.Status.values()[Math.floorMod(data.get(3), MachineBE.Status.values().length)]; }

    /** Sides panel clicks. Below 16: a side of a single block; from 16: a Rune Hatch, by its place in the shape. Odd numbers step back. */
    @Override public boolean clickMenuButton(Player p, int id) {
        if (id < 0 || !machine.near(p)) return false;
        boolean back = id % 2 == 1;
        if (id >= STEP_UP && id <= FEED && machine instanceof PressBE press) {
            switch (id) { case STEP_UP -> press.setStep(press.step() + 1); case STEP_DOWN -> press.setStep(press.step() - 1); case CLEAR -> press.clear(); case FEED -> press.setFeed(!press.feeds()); default -> { return false; } }
            return true;
        }
        if (machine instanceof MultiBE m) {
            var c = m.casings(); int k = (id - 16) / 2;
            if (id < 16 || k >= c.size() || !(p.level().getBlockEntity(c.get(k).pos()) instanceof HatchBE h)) return false;
            h.setPort(h.port().next(back)); return true;
        }
        if (id >= 12) return false;
        Port.Side s = Port.Side.values()[id / 2]; machine.setSide(s, machine.nextPort(machine.side(s), back)); return true;
    }
    @Override public boolean stillValid(Player p) { return machine.near(p); }
    @Override public ItemStack quickMoveStack(Player p, int i) {
        Slot s = slots.get(i);
        if (!s.hasItem()) return ItemStack.EMPTY;
        ItemStack st = s.getItem(), was = st.copy(); int own = machine.items.getSlots();
        if (i < own) { ItemStack mv = st.copy(); if (!moveItemStackTo(mv, own, own + 36, true)) return ItemStack.EMPTY; s.set(mv); return was; }
        ItemStack mv = st.copy();
        boolean moved = moveItemStackTo(mv, own - machine.runeSlots(), own, false) || moveItemStackTo(mv, 0, machine.ins, false);
        if (!moved) moved = i < own + 27 ? moveItemStackTo(mv, own + 27, own + 36, false) : moveItemStackTo(mv, own, own + 27, false);
        if (!moved) return ItemStack.EMPTY;
        s.setByPlayer(mv.isEmpty() ? ItemStack.EMPTY : mv);
        return was;
    }
}
