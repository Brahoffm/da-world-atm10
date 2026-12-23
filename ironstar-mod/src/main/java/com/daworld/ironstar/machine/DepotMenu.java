package com.daworld.ironstar.machine;

import com.daworld.ironstar.Reg3;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidActionResult;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.SlotItemHandler;

/** the Depot's window: four pages of 54 slots and its tanks */
public class DepotMenu extends AbstractContainerMenu {
    public final DepotBE be; private int page; private final DataSlot shown;
    public DepotMenu(int id, Inventory inv, DepotBE b) {
        super(Reg3.DEPOT_MENU.get(), id); be = b; shown = addDataSlot(DataSlot.standalone()); IItemHandlerModifiable h = b.getLevel().isClientSide ? new ItemStackHandler(DepotBE.PAGE) : new Page();
        for (int k = 0; k < DepotBE.PAGE; k++) addSlot(new SlotItemHandler(h, k, 10 + k % 9 * 18, 38 + k / 9 * 18));
        for (int q = 0; q < 3; q++) for (int c = 0; c < 9; c++) addSlot(new Slot(inv, 9 + q * 9 + c, 10 + c * 18, 154 + q * 18));
        for (int c = 0; c < 9; c++) addSlot(new Slot(inv, c, 10 + c * 18, 212));
    }
    private final class Page implements IItemHandlerModifiable {
        private int at(int s) { return page * DepotBE.PAGE + s; }
        @Override public int getSlots() { return DepotBE.PAGE; }
        @Override public ItemStack getStackInSlot(int s) { return be.items.getStackInSlot(at(s)); }
        @Override public ItemStack insertItem(int s, ItemStack st, boolean sim) { return be.items.insertItem(at(s), st, sim); }
        @Override public ItemStack extractItem(int s, int n, boolean sim) { return be.items.extractItem(at(s), n, sim); }
        @Override public int getSlotLimit(int s) { return 64; }
        @Override public boolean isItemValid(int s, ItemStack st) { return true; }
        @Override public void setStackInSlot(int s, ItemStack st) { be.items.setStackInSlot(at(s), st); }
    }
    public int page() { return shown.get(); }
    /** 0 to 3 a page, 10 to 13 a tank */
    @Override public boolean clickMenuButton(Player p, int id) {
        if (!be.near(p)) return false; if (id >= 0 && id < DepotBE.PAGES) { page = id; shown.set(id); broadcastChanges(); return true; } if (id < 10 || id > 13) return false; ItemStack held = getCarried(); if (held.isEmpty()) return false; var t = be.tanks[id - 10];
        FluidActionResult r = FluidUtil.tryEmptyContainer(held, t, DepotBE.ROOM, p, true); if (!r.isSuccess()) r = FluidUtil.tryFillContainer(held, t, DepotBE.ROOM, p, true); if (!r.isSuccess()) return false;
        if (held.getCount() == 1) setCarried(r.getResult()); else { held.shrink(1); setCarried(held); ItemHandlerHelper.giveItemToPlayer(p, r.getResult()); } return true;
    }
    @Override public boolean stillValid(Player p) { return be.near(p); }
    @Override public ItemStack quickMoveStack(Player p, int i) {
        Slot s = slots.get(i); if (!s.hasItem()) return ItemStack.EMPTY; ItemStack mv = s.getItem().copy(), was = mv.copy();
        if (i < 54) { if (!moveItemStackTo(mv, 54, 90, true)) return ItemStack.EMPTY; } else { if (p.level().isClientSide) return ItemStack.EMPTY; mv = ItemHandlerHelper.insertItemStacked(be.items, mv, false); if (mv.getCount() == was.getCount()) return ItemStack.EMPTY; }          // any page
        s.setByPlayer(mv.isEmpty() ? ItemStack.EMPTY : mv); return i < 54 ? was : ItemStack.EMPTY;
    }
}
