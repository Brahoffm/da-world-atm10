package com.daworld.starhold.silo;

import com.daworld.starhold.Reg;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.SlotItemHandler;

/** the window of a silo. What it shows comes from the controller, which tells the client everything anyway */
public class SiloMenu extends AbstractContainerMenu {
    public static final int LOAD = 4, LOCK = 5, FOLD = 6; public final SiloBE silo;
    public static SiloMenu client(int id, Inventory inv, RegistryFriendlyByteBuf b) { return new SiloMenu(id, inv, inv.player.level().getBlockEntity(b.readBlockPos()) instanceof SiloBE s ? s : null); }
    public SiloMenu(int id, Inventory inv, SiloBE b) {
        super(Reg.SILO_MENU.get(), id); silo = b; addSlot(new SlotItemHandler(b == null ? new ItemStackHandler(1) : b.kit, 0, 174, 106));
        for (int q = 0; q < 3; q++) for (int c = 0; c < 9; c++) addSlot(new Slot(inv, 9 + q * 9 + c, 20 + c * 18, 132 + q * 18)); for (int c = 0; c < 9; c++) addSlot(new Slot(inv, c, 20 + c * 18, 190));
    }
    @Override public boolean clickMenuButton(Player p, int id) {
        if (silo == null || !stillValid(p) || !(p instanceof ServerPlayer s)) return false; if (id >= 0 && id < 4) silo.pick(s, Silo.values()[id]); else if (id == LOAD) silo.load(s); else if (id == LOCK) silo.tank.toggle(); else if (id == FOLD) silo.fold(s); else return false; return true;
    }
    /** from anywhere on the silo, not only at its controller */
    @Override public boolean stillValid(Player p) { return silo != null && !silo.isRemoved() && silo.getLevel() == p.level() && (p.distanceToSqr(silo.getBlockPos().getCenter()) < 64 || silo.begun() && silo.bounds().inflate(6).contains(p.position())); }
    @Override public ItemStack quickMoveStack(Player p, int i) { Slot s = slots.get(i); if (!s.hasItem()) return ItemStack.EMPTY; ItemStack mv = s.getItem(), was = mv.copy(); if (i == 0 ? !s.mayPickup(p) || !moveItemStackTo(mv, 1, 37, true) : !moveItemStackTo(mv, 0, 1, false)) return ItemStack.EMPTY; if (mv.isEmpty()) s.setByPlayer(ItemStack.EMPTY); else s.setChanged(); return was; }
}
