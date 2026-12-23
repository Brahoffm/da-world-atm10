package com.daworld.starhold.line;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.SlotItemHandler;

/** a slot that only remembers what was shown to it */
public final class Ghost extends SlotItemHandler {
    public Ghost(IItemHandler h, int k, int x, int y) { super(h, k, x, y); }
    @Override public boolean mayPlace(ItemStack s) { return false; } @Override public boolean mayPickup(Player p) { return false; }
    /** true when the click was on one of these and is dealt with */
    public static boolean click(AbstractContainerMenu m, int slot, ClickType t) { if (slot < 0 || slot >= m.slots.size() || !(m.slots.get(slot) instanceof Ghost g)) return false; if (t == ClickType.PICKUP || t == ClickType.QUICK_MOVE) g.set(m.getCarried().isEmpty() ? ItemStack.EMPTY : m.getCarried().copyWithCount(1)); return true; }
    /** remembers it in the first free place, unless it is there already */
    public static void add(AbstractContainerMenu m, ItemStack s, int from, int to) { for (int k = from; k < to; k++) if (ItemStack.isSameItem(m.slots.get(k).getItem(), s)) return; for (int k = from; k < to; k++) if (!m.slots.get(k).hasItem()) { m.slots.get(k).set(s.copyWithCount(1)); return; } }
}
