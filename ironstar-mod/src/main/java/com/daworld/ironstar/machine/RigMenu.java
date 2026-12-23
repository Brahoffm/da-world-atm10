package com.daworld.ironstar.machine;

import com.daworld.ironstar.Reg;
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

/** The Field Controller's window: the plans while nothing is built, then the rig itself. */
public class RigMenu extends AbstractContainerMenu {
    public final RigBE rig; public final ContainerData data; public final Rig kind; private final int own;
    public RigMenu(int id, Inventory inv, RigBE r) {
        super(Reg.RIG_MENU.get(), id); rig = r; kind = r.rig(); data = r.getLevel().isClientSide ? new SimpleContainerData(10) : r.data;
        if (kind == Rig.CORE_DRILL) { addSlot(new MachineSlot(this, r.items, 0, 48, 43)); for (int k = 0; k < RigBE.CORES; k++) addSlot(new MachineSlot(this, r.items, 1 + k, 105 + k % 4 * 18, 35 + k / 4 * 18)); }
        if (kind != null) for (int k = 0; k < 2; k++) addSlot(new MachineSlot(this, r.ups, k, kind == Rig.CORE_DRILL ? 48 + k * 18 : 154, kind == Rig.CORE_DRILL ? 66 : 36 + k * 20));
        own = slots.size(); int x = kind == null ? 48 : 16, y = kind == null ? 132 : 112;
        for (int q = 0; q < 3; q++) for (int c = 0; c < 9; c++) addSlot(new Slot(inv, 9 + q * 9 + c, x + c * 18, y + q * 18));
        for (int c = 0; c < 9; c++) addSlot(new Slot(inv, c, x + c * 18, y + 58));
        addDataSlots(data);
    }
    private int two(int i) { return data.get(i) & 0x7FFF | data.get(i + 1) << 15; }
    public float progress() { return data.get(0) / 1000f; }
    public HeatBE.Status status() { return HeatBE.Status.values()[Math.floorMod(data.get(1), HeatBE.Status.values().length)]; }
    public int energy() { return two(2); }
    public int left() { return two(4); }
    public int was() { return two(6); }
    public boolean opened() { return data.get(8) != 0; }
    public int mode() { return data.get(9); }

    /** a click on a tank with a bucket or flask */
    @Override public boolean clickMenuButton(Player p, int id) {
        if (id == WorksMenu.MODE && kind != null && rig.near(p)) { rig.mode(rig.mode() + 1); return true; }
        if (id < 0 || id >= 5 || kind == null || !rig.near(p)) return false; ItemStack held = getCarried(); if (held.isEmpty()) return false; var t = rig.tanks[id];
        FluidActionResult r = id == RigBE.FEED ? FluidUtil.tryEmptyContainer(held, t, RigBE.ROOM, p, true) : FluidActionResult.FAILURE; if (!r.isSuccess()) r = FluidUtil.tryFillContainer(held, t, RigBE.ROOM, p, true); if (!r.isSuccess()) return false;
        if (held.getCount() == 1) setCarried(r.getResult()); else { held.shrink(1); setCarried(held); ItemHandlerHelper.giveItemToPlayer(p, r.getResult()); } return true;
    }
    @Override public boolean stillValid(Player p) { return rig.near(p) && rig.rig() == kind; }
    @Override public ItemStack quickMoveStack(Player p, int i) {
        Slot s = slots.get(i); if (!s.hasItem()) return ItemStack.EMPTY; ItemStack mv = s.getItem().copy(), was = mv.copy();
        if (i < own) { if (!moveItemStackTo(mv, own, own + 36, true)) return ItemStack.EMPTY; }
        else if (!(own > 0 && (mv.getItem() instanceof Upgrade.Card ? moveItemStackTo(mv, own - 2, own, false) : kind == Rig.CORE_DRILL && moveItemStackTo(mv, 0, 1, false))) && !(i < own + 27 ? moveItemStackTo(mv, own + 27, own + 36, false) : moveItemStackTo(mv, own, own + 27, false))) return ItemStack.EMPTY;
        s.setByPlayer(mv.isEmpty() ? ItemStack.EMPTY : mv); return was;
    }
}
