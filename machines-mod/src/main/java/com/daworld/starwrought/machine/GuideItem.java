package com.daworld.starwrought.machine;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/** The Machine Guide: a book that shows how every machine is built and used. */
public final class GuideItem extends Item {
    public GuideItem(Properties p) { super(p.stacksTo(1)); }
    @Override public InteractionResultHolder<ItemStack> use(Level l, Player p, InteractionHand h) {
        if (l.isClientSide) com.daworld.starwrought.client.GuideScreen.open();
        return InteractionResultHolder.sidedSuccess(p.getItemInHand(h), l.isClientSide);
    }
    @Override public void appendHoverText(ItemStack s, TooltipContext c, List<Component> out, TooltipFlag f) { out.add(Component.translatable(getDescriptionId() + ".tip").withStyle(ChatFormatting.GRAY)); }
}
