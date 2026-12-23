package com.daworld.ironstar.machine;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandlerModifiable;

/**
 * A slot where the place matters: rods, circuits, parts, upgrades. It counts as part of a crafting grid with no room of its own, so mods that sort chests
 * leave it alone and draw no sorting button for it. Real storage, such as the Depot, uses the normal slot.
 */
public class MachineSlot extends Slot {
    private final IItemHandlerModifiable items; private final int at;
    public MachineSlot(AbstractContainerMenu menu, IItemHandlerModifiable items, int at, int x, int y) { super(new TransientCraftingContainer(menu, 0, 0), at, x, y); this.items = items; this.at = at; }
    @Override public boolean mayPlace(ItemStack s) { return !s.isEmpty() && items.isItemValid(at, s); }
    @Override public ItemStack getItem() { return items.getStackInSlot(at); }
    @Override public void set(ItemStack s) { items.setStackInSlot(at, s); setChanged(); }
    @Override public void onQuickCraft(ItemStack was, ItemStack now) { }
    @Override public int getMaxStackSize() { return items.getSlotLimit(at); }
    @Override public int getMaxStackSize(ItemStack s) { return Math.min(s.getMaxStackSize(), items.getSlotLimit(at)); }
    @Override public boolean mayPickup(Player p) { return !items.extractItem(at, 1, true).isEmpty(); }
    @Override public ItemStack remove(int n) { return items.extractItem(at, n, false); }
}
