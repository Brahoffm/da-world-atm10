package com.daworld.ironstar.compat;

import com.daworld.ironstar.*;
import com.daworld.ironstar.machine.Making;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.*;

/** Where each of our liquids can be had by the bucket: one entry for each liquid and each thing it comes out of. JEI shows them as pages. */
public record Fills(Reg.Liquid liquid, ItemStack from, Component how) {
    public FluidStack bucketful() { return new FluidStack(liquid.still().get(), 1000); }
    public ItemStack full() { return new ItemStack(liquid.bucket().get()); }
    /** Coremelt and Sunmelt melt an ordinary bucket */
    public ItemStack empty() { return full().getCraftingRemainingItem(); }

    public static List<Fills> all(Level l) {
        List<Fills> out = new ArrayList<>(); Set<String> seen = new HashSet<>();
        out.add(new Fills(Reg.SEEP, new ItemStack((ItemLike) Reg.SPRING), Component.translatable("ironstar.fill.pool")));
        for (Reg.Liquid q : List.of(Reg.CRUDE, Reg.GAS, Reg.BRINE, Reg.SEEP)) out.add(new Fills(q, new ItemStack((ItemLike) Reg.CONTROLLER), Component.translatable("ironstar.fill.window", Component.translatable("ironstar.guide.pumpjack"))));
        for (Reg.Liquid q : List.of(Reg.CRUDE, Reg.GAS, Reg.BRINE)) out.add(new Fills(q, new ItemStack((ItemLike) Reg5.CONTROLLER_ITEM), giant("leviathan", "")));
        for (Reg.Liquid q : List.of(Reg7.SHALE, Reg.GAS, Reg7.LITHIUM, Reg7.FAULTLIGHT)) out.add(new Fills(q, new ItemStack((ItemLike) Reg7.CONTROLLER_ITEM), giant("faultbreaker", "")));
        for (Reg.Liquid q : List.of(Reg6.SUNMELT, Reg7.NEBULA, Reg4.DUSKWATER)) out.add(new Fills(q, new ItemStack((ItemLike) Reg7.CONTROLLER_ITEM), giant("faultbreaker", ".belt")));
        // and everything a machine makes: read from the recipes, so that new ones are there by themselves
        for (Making.Kind k : Making.Kind.values()) for (var r : Making.all(l, k)) for (FluidStack f : List.of(r.value().pours(), r.value().also())) for (Reg.Liquid q : Reg.LIQUIDS.values())
            if (!f.isEmpty() && f.is(q.still().get()) && seen.add(q.id() + k.id)) out.add(new Fills(q, new ItemStack((ItemLike) JeiMachines.of(k)), Component.translatable("ironstar.fill.window", Component.translatable("ironstar.jei." + k.id))));
        out.sort(Comparator.comparing(f -> new ArrayList<>(Reg.LIQUIDS.keySet()).indexOf(f.liquid.id()))); return out;
    }
    private static Component giant(String id, String where) { return Component.translatable("ironstar.fill.port" + where, Component.translatable("block.ironstar." + id)); }
}
