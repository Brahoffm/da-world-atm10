package com.daworld.ironstar.machine;

import com.daworld.ironstar.Reg3;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidActionResult;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.ItemHandlerHelper;

import java.util.List;

/** the window of the works that have slots, tanks and upgrades */
public class WorksMenu extends AbstractContainerMenu {
    public static final int MODE = 100, OPEN = 101;
    public final WorksBE be; public final ContainerData data; private final int own;
    public WorksMenu(int id, Inventory inv, WorksBE b) {
        super(Reg3.WORKS_MENU.get(), id); be = b; data = b.getLevel().isClientSide ? new SimpleContainerData(8) : b.data;
        if (b instanceof PlantBE p) {
            int n = p.works.ins; for (int k = 0; k < n; k++) addSlot(new MachineSlot(this, p.items, k, 97 - (n - 1) * 9 + k * 18, 30)); if (p.works.special) addSlot(new MachineSlot(this, p.items, PlantBE.SPECIAL, 97, 62));
            for (int k = 0; k < 4; k++) addSlot(new MachineSlot(this, p.items, PlantBE.OUT + k, 156 + k % 2 * 18, 34 + k / 2 * 18));
        }
        for (int k = 0; k < 4; k++) addSlot(new MachineSlot(this, b.ups, k, 76 + k * 18, 92)); own = slots.size();
        for (int q = 0; q < 3; q++) for (int c = 0; c < 9; c++) addSlot(new Slot(inv, 9 + q * 9 + c, 44 + c * 18, 120 + q * 18));
        for (int c = 0; c < 9; c++) addSlot(new Slot(inv, c, 44 + c * 18, 178)); addDataSlots(data);
    }
    private int two(int i) { return data.get(i) & 0x7FFF | data.get(i + 1) << 15; }
    public float progress() { return data.get(0) / 1000f; }
    public HeatBE.Status status() { return HeatBE.Status.values()[Math.floorMod(data.get(1), HeatBE.Status.values().length)]; }
    public int energy() { return two(2); }
    public int mode() { return data.get(4); }
    public int makes() { return two(5); }
    /** its tanks, in the order the window shows them: filled ones first, then those it fills itself */
    public List<FluidTank> tanks() { return be instanceof PlantBE p ? List.of(p.tanks) : be instanceof EngineBE e ? List.of(e.tank) : be instanceof ClashBE c ? List.of(c.hot, c.cold) : be instanceof GateBE g ? List.of(g.tank) : List.of(); }
    /** Duskwater for an Overclock Upgrade */
    public int chill() { return data.get(7); }
    @Override public boolean clickMenuButton(Player p, int id) {
        if (!be.near(p)) return false; if (id == MODE) { be.mode(be.mode() + 1); return true; } if (id == OPEN) return be instanceof GateBE g && p instanceof net.minecraft.server.level.ServerPlayer sp && g.open(sp); if (id < 0 || id >= tanks().size()) return false; ItemStack held = getCarried(); if (held.isEmpty()) return false; FluidTank t = tanks().get(id);
        FluidActionResult r = id < 3 ? FluidUtil.tryEmptyContainer(held, be.inlet(), t.getCapacity(), p, true) : FluidActionResult.FAILURE; if (!r.isSuccess()) r = FluidUtil.tryFillContainer(held, t, t.getCapacity(), p, true); if (!r.isSuccess()) return false;
        if (held.getCount() == 1) setCarried(r.getResult()); else { held.shrink(1); setCarried(held); ItemHandlerHelper.giveItemToPlayer(p, r.getResult()); } return true;
    }
    @Override public boolean stillValid(Player p) { return be.near(p); }
    @Override public ItemStack quickMoveStack(Player p, int i) {
        Slot s = slots.get(i); if (!s.hasItem()) return ItemStack.EMPTY; ItemStack mv = s.getItem().copy(), was = mv.copy();
        if (i < own) { if (!moveItemStackTo(mv, own, own + 36, true)) return ItemStack.EMPTY; }
        else { boolean up = mv.getItem() instanceof Upgrade.Card; boolean moved = up ? moveItemStackTo(mv, own - 4, own, false) : own > 4 && moveItemStackTo(mv, 0, own - 4, false); if (!moved && !(i < own + 27 ? moveItemStackTo(mv, own + 27, own + 36, false) : moveItemStackTo(mv, own, own + 27, false))) return ItemStack.EMPTY; }
        s.setByPlayer(mv.isEmpty() ? ItemStack.EMPTY : mv); return was;
    }
}
