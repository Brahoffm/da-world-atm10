package com.daworld.starwrought.machine;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/** an upgrade for the three rune slots of a machine */
public final class RuneItem extends Item {
    public RuneItem(Properties p) { super(p); }
    @Override public void appendHoverText(ItemStack s, TooltipContext c, List<Component> out, TooltipFlag f) { out.add(Component.translatable(getDescriptionId() + ".tip").withStyle(ChatFormatting.GRAY)); }
}
