package com.daworld.ironstar.machine;

import com.daworld.ironstar.Reg;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidActionResult;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/** the window of every machine but the bench and the rigs */
public class HeatMenu extends AbstractContainerMenu {
    public final HeatBE machine;
    public final ContainerData data;
    public HeatMenu(int id, Inventory inv, HeatBE m) {
        super(Reg.HEAT_MENU.get(), id); machine = m; data = m.getLevel().isClientSide ? new SimpleContainerData(5) : m.data;
        int x0 = 60 - (m.ins - 2) * 9;
        for (int k = 0; k < m.ins; k++) addSlot(new MachineSlot(this, m.items, k, x0 + k * 18, 24));
        addSlot(new MachineSlot(this, m.items, m.ins, 69, 62));
        for (int k = 0; k < m.outs; k++) addSlot(new MachineSlot(this, m.items, m.ins + 1 + k, 134 + k % 2 * 18 - (Math.min(m.outs, 2) - 1) * 9, 43 + k / 2 * 18 - (m.outs - 1) / 2 * 9));
        for (int r = 0; r < 3; r++) for (int c = 0; c < 9; c++) addSlot(new Slot(inv, 9 + r * 9 + c, 16 + c * 18, 98 + r * 18));
        for (int c = 0; c < 9; c++) addSlot(new Slot(inv, c, 16 + c * 18, 156));
        addDataSlots(data);
    }
    public float progress() { return data.get(0) / 1000f; }
    public int energy() { return data.get(3) & 0x7FFF | data.get(4) << 15; }
    public float burn() { return data.get(1) / 1000f; }
    public HeatBE.Status status() { return HeatBE.Status.values()[Math.floorMod(data.get(2), HeatBE.Status.values().length)]; }

    /** a click on a tank with a bucket or a flask on the cursor: 0 and 2 the ones to fill, 1 the one the machine fills */
    @Override public boolean clickMenuButton(Player p, int id) {
        if (id < 0 || id > 2 || !machine.near(p) || machine.in.getCapacity() == 0) return false;
        ItemStack held = getCarried(); if (held.isEmpty()) return false;
        var tank = id == 0 ? machine.in : id == 1 ? machine.out : machine.in2;
        FluidActionResult r = id != 1 ? FluidUtil.tryEmptyContainer(held, machine.byHand, tank.getCapacity(), p, true) : FluidActionResult.FAILURE;
        if (!r.isSuccess()) r = FluidUtil.tryFillContainer(held, tank, tank.getCapacity(), p, true);
        if (!r.isSuccess()) return false;
        if (held.getCount() == 1) setCarried(r.getResult()); else { held.shrink(1); setCarried(held); ItemHandlerHelper.giveItemToPlayer(p, r.getResult()); }
        return true;
    }
    @Override public boolean stillValid(Player p) { return machine.near(p); }
    @Override public ItemStack quickMoveStack(Player p, int i) {
        Slot s = slots.get(i); if (!s.hasItem()) return ItemStack.EMPTY;
        ItemStack mv = s.getItem().copy(), was = mv.copy(); int own = machine.items.getSlots();
        if (i < own) { if (!moveItemStackTo(mv, own, own + 36, true)) return ItemStack.EMPTY; s.set(mv); return was; }
        // fuel goes in the fire first, unless a recipe wants it: then it goes in both, one click each
        boolean fuel = machine.items.isItemValid(machine.ins, mv), room = slots.get(machine.ins).getItem().getCount() < 8;
        boolean moved = fuel && room && moveItemStackTo(mv, machine.ins, machine.ins + 1, false) || moveItemStackTo(mv, 0, machine.ins, false) || fuel && moveItemStackTo(mv, machine.ins, machine.ins + 1, false);
        if (!moved) moved = i < own + 27 ? moveItemStackTo(mv, own + 27, own + 36, false) : moveItemStackTo(mv, own, own + 27, false);
        if (!moved) return ItemStack.EMPTY;
        s.setByPlayer(mv.isEmpty() ? ItemStack.EMPTY : mv); return was;
    }
}
