package com.daworld.ironstar.machine;

import com.daworld.ironstar.Reg3;
import com.daworld.ironstar.IronStar;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.*;

/** The Recycler: gives back three quarters of what a IronStar item was made from, by its cheapest recipe, so that nothing can be gained by going round. */
public class RecyclerBE extends HeatBE {
    public static final float BACK = .75f;
    /** what one batch was made from, and how many that made */
    public record Cost(List<ItemStack> from, int makes) { int sum() { return from.stream().mapToInt(ItemStack::getCount).sum(); } }
    private static final Map<RecipeManager, Map<Item, Cost>> COSTS = new WeakHashMap<>();
    public RecyclerBE(BlockPos p, BlockState s) { super(Reg3.RECYCLER_BE.get(), p, s, 60, 1, 6, 0, 1); }
    private static boolean plain(Item i) { return i.builtInRegistryHolder().tags().anyMatch(t -> t.location().getNamespace().equals("c") && List.of("ingots", "nuggets", "dusts", "gems", "raw_materials").contains(t.location().getPath())); }
    private static ItemStack one(Ingredient i, int n) { ItemStack[] l = i.getItems(); if (l.length == 0) return ItemStack.EMPTY; for (ItemStack s : l) if (BuiltInRegistries.ITEM.getKey(s.getItem()).getNamespace().equals(IronStar.MODID)) return s.copyWithCount(n); for (ItemStack s : l) if (BuiltInRegistries.ITEM.getKey(s.getItem()).getNamespace().equals("minecraft")) return s.copyWithCount(n); return l[0].copyWithCount(n); }
    private static void offer(Map<Item, Cost> all, ItemStack out, List<ItemStack> in) {
        if (out.isEmpty() || !BuiltInRegistries.ITEM.getKey(out.getItem()).getNamespace().equals(IronStar.MODID) || plain(out.getItem())) return; Map<Item, Integer> sum = new LinkedHashMap<>(); for (ItemStack s : in) if (!s.isEmpty() && !s.hasCraftingRemainingItem()) sum.merge(s.getItem(), s.getCount(), Integer::sum); if (sum.isEmpty() || sum.containsKey(out.getItem())) return;
        Cost c = new Cost(sum.entrySet().stream().map(e -> new ItemStack(e.getKey(), e.getValue())).toList(), out.getCount()), was = all.get(out.getItem()); if (was == null || (float) c.sum() / c.makes < (float) was.sum() / was.makes) all.put(out.getItem(), c);
    }
    /** worked out once for each set of recipes */
    public static Map<Item, Cost> costs(Level l) {
        return COSTS.computeIfAbsent(l.getRecipeManager(), m -> { Map<Item, Cost> all = new HashMap<>();
            for (Making.Kind k : new Making.Kind[]{Making.Kind.BENCH, Making.Kind.PRESS, Making.Kind.WIRE, Making.Kind.COMPRESSOR}) for (var h : Making.all(l, k)) if (!h.id().getPath().endsWith("_faultsteel")) offer(all, h.value().result(), h.value().in().stream().map(i -> one(i.ingredient(), i.count())).toList());
            for (var h : m.getAllRecipesFor(RecipeType.CRAFTING)) if (h.id().getNamespace().equals(IronStar.MODID)) offer(all, h.value().getResultItem(l.registryAccess()), h.value().getIngredients().stream().map(i -> one(i, 1)).toList());
            for (var h : m.getAllRecipesFor(RecipeType.STONECUTTING)) if (h.id().getNamespace().equals(IronStar.MODID)) offer(all, h.value().getResultItem(l.registryAccess()), h.value().getIngredients().stream().map(i -> one(i, 1)).toList());
            for (Making.Kind k : Making.Kind.values()) if (k != Making.Kind.BENCH && k != Making.Kind.PRESS && k != Making.Kind.WIRE && k != Making.Kind.COMPRESSOR) for (var h : Making.all(l, k)) all.remove(h.value().result().getItem());          // there may be a cheaper way
            return all; });
    }
    @Override protected Job find() {
        ItemStack s = items.getStackInSlot(0); Cost c = s.isEmpty() ? null : costs(level).get(s.getItem()); if (c == null || s.getCount() < c.makes || c.from.size() > outs) return null;
        return new Job(s.getItem(), new int[]{c.makes}, List.of(), c.from, ItemStack.EMPTY, 0, FluidStack.EMPTY, 100);
    }
    @Override protected void finish(Job j) {
        ItemStack s = items.getStackInSlot(0); float left = BACK * (s.isDamageableItem() ? 1 - (float) s.getDamageValue() / s.getMaxDamage() : 1); List<ItemStack> back = new ArrayList<>();
        for (ItemStack g : j.gives()) { float f = g.getCount() * left; int n = (int) f; if (level.random.nextFloat() < f - n) n++; if (n > 0) back.add(g.copyWithCount(n)); }
        super.finish(new Job(j.key(), j.take(), j.uses(), back, j.extra(), 0, j.pours(), j.time()));
    }
}
