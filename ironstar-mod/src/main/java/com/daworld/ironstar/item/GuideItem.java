package com.daworld.ironstar.item;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

/** The Event Horizon Guide, the book about all our mods. Right-click opens it where it was closed; sneaking on one of our machines opens the page about that. */
public final class GuideItem extends Item {
    private static final java.util.Set<String> OURS = java.util.Set.of(com.daworld.ironstar.IronStar.MODID, "starhold", "starwrought", "dwquests", "startouched", "stararmory");
    public GuideItem(Properties p) { super(p.stacksTo(1)); }
    @Override public InteractionResult useOn(UseOnContext c) {
        var id = BuiltInRegistries.BLOCK.getKey(c.getLevel().getBlockState(c.getClickedPos()).getBlock()); if (!OURS.contains(id.getNamespace())) return InteractionResult.PASS;
        if (!c.getLevel().isClientSide) return InteractionResult.CONSUME;
        return com.daworld.ironstar.client.GuideScreen.open(id) ? InteractionResult.SUCCESS : InteractionResult.PASS;
    }
    @Override public InteractionResultHolder<ItemStack> use(Level l, Player p, InteractionHand h) {
        if (l.isClientSide) com.daworld.ironstar.client.GuideScreen.open();
        return InteractionResultHolder.sidedSuccess(p.getItemInHand(h), l.isClientSide);
    }
}
