package com.daworld.stellarores;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Beats metal into parts on a crafting table. It stays in the table and wears down a little each time. */
public class HammerItem extends Item {
    public HammerItem(Properties p) { super(p); }
    @Override public boolean hasCraftingRemainingItem(ItemStack s) { return true; }
    @Override public ItemStack getCraftingRemainingItem(ItemStack s) {
        ItemStack left = s.copyWithCount(1); left.setDamageValue(s.getDamageValue() + 1);
        return left.getDamageValue() >= left.getMaxDamage() ? ItemStack.EMPTY : left;
    }
    @Override public boolean isValidRepairItem(ItemStack s, ItemStack with) { return with.is(Items.IRON_INGOT); }
}
