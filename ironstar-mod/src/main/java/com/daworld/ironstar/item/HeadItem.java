package com.daworld.ironstar.item;

import com.daworld.ironstar.IronStar;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/** Drill heads: a tip on a body. The tip says how deep it reaches, the body what it stands. */
public class HeadItem extends Item {
    public enum Tip { FERROTITE, PRESSIUM, SEEP_DIAMOND, SHADESTEEL, ABYSSITE, COREGLASS }
    public enum Body { RIGSTEEL, SALTSTEEL, BELLSTEEL }
    public final Tip tip; public final Body body;
    public HeadItem(Properties p, Tip t, Body b) { super(p); tip = t; body = b; }
    /** other mods' heads in our tag count as plain ones */
    public static Tip tip(ItemStack s) { return s.getItem() instanceof HeadItem h ? h.tip : Tip.FERROTITE; }
    public static Body body(ItemStack s) { return s.getItem() instanceof HeadItem h ? h.body : Body.RIGSTEEL; }
    @Override public void appendHoverText(ItemStack s, TooltipContext c, List<Component> out, TooltipFlag f) {
        out.add(Component.translatable("ironstar.head." + tip.name().toLowerCase(java.util.Locale.ROOT)).withColor(0x9AA7B0)); if (body != Body.RIGSTEEL) out.add(Component.translatable("ironstar.head." + body.name().toLowerCase(java.util.Locale.ROOT)).withColor(0x9AA7B0));
    }
}
