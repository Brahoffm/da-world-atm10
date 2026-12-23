package com.daworld.ironstar.machine;

import com.daworld.ironstar.Reg5;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.*;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.*;

/** The Leviathan's window: what the next stage needs, its tanks, its drill head and what it brought up */
public class PlatformMenu extends AbstractContainerMenu {
    public static final int LOAD = 100, MODE = 101, EXPORT = 102, PLATFORM = 199, ROOM = 200, OWN = 25, ROOMS = 11, SUPPLIES = 18;
    public final PlatformBE be; public final ContainerData data; public final DataSlot burn;
    public PlatformMenu(int id, Inventory inv, PlatformBE b) {
        super(Reg5.PLATFORM_MENU.get(), id); be = b; data = b.getLevel().isClientSide ? new SimpleContainerData(16) : b.data;
        addSlot(new MachineSlot(this, b.head, 0, 10, 124)); for (int k = 0; k < 6; k++) addSlot(new MachineSlot(this, b.store, k, 38 + k * 18, 124) { @Override public boolean mayPlace(ItemStack s) { return false; } }); for (int k = 0; k < 4; k++) addSlot(new MachineSlot(this, b.ups, k, 156 + k * 18, 124));
        for (var r : com.daworld.ironstar.block.GiantBlocks.Room.values()) { int k = r.ordinal(); addSlot(new MachineSlot(this, b.circuits, k, 11 + k % 2 * 22, 156 + k / 2 * 20) { @Override public boolean isActive() { return be.has(r); } @Override public boolean mayPlace(ItemStack s) { return isActive() && super.mayPlace(s); } }); }
        for (var r : com.daworld.ironstar.block.GiantBlocks.Room.values()) { int k = r.ordinal(); addSlot(new MachineSlot(this, b.supplies, k, 240 + k % 2 * 22, 156 + k / 2 * 20) { @Override public boolean isActive() { return be.has(r); } @Override public boolean mayPlace(ItemStack s) { return isActive() && super.mayPlace(s); } }); }
        for (int q = 0; q < 3; q++) for (int c = 0; c < 9; c++) addSlot(new Slot(inv, 9 + q * 9 + c, 60 + c * 18, 156 + q * 18)); for (int c = 0; c < 9; c++) addSlot(new Slot(inv, c, 60 + c * 18, 214)); addDataSlots(data); addSlot(new Catalyst.Place(this, b, 262, 216)); burn = addDataSlot(b.burning());
    }
    private int two(int i) { return data.get(i) & 0x7FFF | data.get(i + 1) << 15; }
    public HeatBE.Status status() { return HeatBE.Status.values()[Math.floorMod(data.get(0), HeatBE.Status.values().length)]; }
    public int stage() { return data.get(1) & 7; }
    public boolean building() { return (data.get(1) & 8) > 0; }
    public boolean folding() { return (data.get(1) & 16) > 0; }
    public int energy() { return two(2); }
    public int mode() { return data.get(4) & 3; }
    public boolean export() { return data.get(4) > 3; }
    /** how far the building has got, or how far down the string is, in thousandths */
    public int done() { return data.get(5); }
    /** how much of a room's supply is left, in thousandths */
    public int left(int room) { return data.get(9 + room); }
    public int makes() { return data.get(6); }
    public int oil() { return two(7); }
    @Override public void broadcastChanges() { if (be.getLevel() != null && be.getLevel().getGameTime() % 40 == 0) be.ask(); super.broadcastChanges(); }
    @Override public boolean clickMenuButton(Player p, int id) {
        if (!be.near(p)) return false; if (id == LOAD) return p instanceof ServerPlayer sp && be.load(sp); if (id == MODE) { be.mode(be.mode() + 1); return true; } if (id >= PLATFORM && id < ROOM + 7) { be.pick(id < ROOM ? null : com.daworld.ironstar.block.GiantBlocks.Room.values()[id - ROOM]); return true; } if (id == EXPORT) { be.export(!be.export()); return true; }
        ItemStack held = getCarried(); if (id < 0 || id > 3 || held.isEmpty() || be.stage() < 1) return false; FluidTank t = be.tanks[id]; FluidActionResult r = id == PlatformBE.FUEL ? FluidUtil.tryEmptyContainer(held, t, t.getCapacity(), p, true) : FluidActionResult.FAILURE; if (!r.isSuccess()) r = FluidUtil.tryFillContainer(held, t, t.getCapacity(), p, true); if (!r.isSuccess()) return false;
        if (held.getCount() == 1) setCarried(r.getResult()); else { held.shrink(1); setCarried(held); ItemHandlerHelper.giveItemToPlayer(p, r.getResult()); } return true;
    }
    @Override public boolean stillValid(Player p) { return be.near(p); }
    @Override public ItemStack quickMoveStack(Player p, int i) {
        Slot s = slots.get(i); if (!s.hasItem()) return ItemStack.EMPTY; ItemStack mv = s.getItem().copy(), was = mv.copy();
        if (i < OWN || i >= OWN + 36) { if (!moveItemStackTo(mv, OWN, OWN + 36, true)) return ItemStack.EMPTY; }
        else if (!moveItemStackTo(mv, 0, 1, false) && !moveItemStackTo(mv, SUPPLIES, OWN, false) && !moveItemStackTo(mv, 7, SUPPLIES, false) && !moveItemStackTo(mv, OWN + 36, OWN + 37, false) && !(i < OWN + 27 ? moveItemStackTo(mv, OWN + 27, OWN + 36, false) : moveItemStackTo(mv, OWN, OWN + 27, false))) return ItemStack.EMPTY;
        s.setByPlayer(mv.isEmpty() ? ItemStack.EMPTY : mv); return was;
    }
}
