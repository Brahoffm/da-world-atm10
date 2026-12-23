package com.daworld.ironstar.machine;

import com.daworld.ironstar.Reg4;
import com.daworld.ironstar.item.RodItem;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidActionResult;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/** a Cold Reactor's window: its rods from above, its two tanks, how cold it is and how cold it should be */
public class ReactorMenu extends AbstractContainerMenu {
    public static final int MODE = 100, COLDER = 101, WARMER = 102, GRID = 62;
    public final ReactorBE be; public final ContainerData data, more; private final int own;
    public ReactorMenu(int id, Inventory inv, ReactorBE b) {
        super(Reg4.REACTOR_MENU.get(), id); be = b; boolean far = b.getLevel().isClientSide; data = far ? new SimpleContainerData(8) : b.data; more = far ? new SimpleContainerData(5) : b.more; int o = (7 - b.n) * 9;
        for (int k = 0; k < b.n * b.n; k++) addSlot(new MachineSlot(this, b.rods, k, GRID + 1 + o + k % b.n * 18, 21 + o + k / b.n * 18));
        for (int k = 0; k < 4; k++) addSlot(new MachineSlot(this, b.ups, k, 197 + k * 18, 129)); own = slots.size();
        for (int q = 0; q < 3; q++) for (int c = 0; c < 9; c++) addSlot(new Slot(inv, 9 + q * 9 + c, 45 + c * 18, 156 + q * 18));
        for (int c = 0; c < 9; c++) addSlot(new Slot(inv, c, 45 + c * 18, 214)); addDataSlots(data); addDataSlots(more);
    }
    private int two(int i) { return data.get(i) & 0x7FFF | data.get(i + 1) << 15; }
    public HeatBE.Status status() { return HeatBE.Status.values()[Math.floorMod(data.get(1), HeatBE.Status.values().length)]; }
    public int energy() { return two(2); }
    public int mode() { return data.get(4); }
    public int makes() { return two(5); }
    public int chill() { return more.get(0); }
    public int target() { return more.get(1); }
    public boolean frozen() { return more.get(2) == 1; }
    public float rate() { return more.get(3) / 100f; }
    public float water() { return more.get(4) / 100f; }
    @Override public boolean clickMenuButton(Player p, int id) {
        if (!be.near(p)) return false; switch (id) { case MODE -> { be.mode(be.mode() + 1); return true; } case COLDER -> { be.target(be.target() + 50); return true; } case WARMER -> { be.target(be.target() - 50); return true; } default -> { } }
        ItemStack held = getCarried(); if (id < 0 || id > 1 || held.isEmpty()) return false; var t = id == 0 ? be.warm : be.cold;
        FluidActionResult r = id == 0 ? FluidUtil.tryEmptyContainer(held, t, t.getCapacity(), p, true) : FluidActionResult.FAILURE; if (!r.isSuccess()) r = FluidUtil.tryFillContainer(held, t, t.getCapacity(), p, true); if (!r.isSuccess()) return false;
        if (held.getCount() == 1) setCarried(r.getResult()); else { held.shrink(1); setCarried(held); ItemHandlerHelper.giveItemToPlayer(p, r.getResult()); } return true;
    }
    @Override public boolean stillValid(Player p) { return be.near(p); }
    @Override public ItemStack quickMoveStack(Player p, int i) {
        Slot s = slots.get(i); if (!s.hasItem()) return ItemStack.EMPTY; ItemStack mv = s.getItem().copy(), was = mv.copy();
        if (i < own) { if (!moveItemStackTo(mv, own, own + 36, true)) return ItemStack.EMPTY; }
        else { boolean moved = mv.getItem() instanceof Upgrade.Card ? moveItemStackTo(mv, own - 4, own, false) : RodItem.of(mv) != null && moveItemStackTo(mv, 0, own - 4, false); if (!moved && !(i < own + 27 ? moveItemStackTo(mv, own + 27, own + 36, false) : moveItemStackTo(mv, own, own + 27, false))) return ItemStack.EMPTY; }
        s.setByPlayer(mv.isEmpty() ? ItemStack.EMPTY : mv); return was;
    }
}
