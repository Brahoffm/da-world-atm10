package com.daworld.ironstar.machine;

import com.daworld.ironstar.Reg3;
import com.daworld.ironstar.net.Net;
import com.daworld.ironstar.world.Fleet;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

/** the Control Room's screen: the server sends the list again every half second */
public class RoomMenu extends AbstractContainerMenu {
    public final RoomBE be; private final Player who; private long sent = -100;
    public RoomMenu(int id, Inventory inv, RoomBE b) { super(Reg3.ROOM_MENU.get(), id); be = b; who = inv.player; }
    @Override public void broadcastChanges() { super.broadcastChanges(); if (who instanceof ServerPlayer p && p.level().getGameTime() - sent >= 10) { sent = p.level().getGameTime(); PacketDistributor.sendToPlayer(p, new Net.Rows(Fleet.of(p.serverLevel(), be).stream().map(Net.Row::of).toList())); } }
    /** a press on a row: on or off, or the next redstone setting */
    public void press(ServerPlayer p, BlockPos at, boolean mode) { for (Big b : Fleet.of((ServerLevel) be.getLevel(), be)) if (b.at().equals(at)) { if (mode) b.mode((b.mode() + 1) % 3); else b.off(!b.off()); sent = -100; } }
    @Override public boolean stillValid(Player p) { return be.near(p); }
    @Override public ItemStack quickMoveStack(Player p, int i) { return ItemStack.EMPTY; }
}
