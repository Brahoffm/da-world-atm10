package com.daworld.starwrought.singularity;

import com.daworld.starwrought.Config;
import com.daworld.starwrought.Reg;
import com.daworld.starwrought.Starwrought;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.TagsUpdatedEvent;
import net.neoforged.neoforge.registries.datamaps.DataMapType;
import net.neoforged.neoforge.registries.datamaps.RegisterDataMapTypesEvent;

import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/**
 * What a thing counts for in a Singularity Press: a kind, and points.
 * Everything that stacks counts, from any mod. The lists that say otherwise are data maps, so a datapack or KubeJS can change any value or add its own:
 * data/starwrought/data_maps/item/worth.json (each), .../fluid/worth.json (a bucket) and .../entity_type/souls.json (a kill).
 */
public record Worth(Kind kind, double points) {
    public static final Codec<Worth> CODEC = RecordCodecBuilder.create(i -> i.group(Kind.CODEC.fieldOf("kind").forGetter(Worth::kind), Codec.doubleRange(0, 1e12).fieldOf("points").forGetter(Worth::points)).apply(i, Worth::new));
    public static final DataMapType<Item, Worth> ITEM = DataMapType.builder(Starwrought.rl("worth"), Registries.ITEM, CODEC).synced(CODEC, false).build();
    public static final DataMapType<Fluid, Worth> FLUID = DataMapType.builder(Starwrought.rl("worth"), Registries.FLUID, CODEC).synced(CODEC, false).build();
    public static final DataMapType<EntityType<?>, Integer> SOULS = DataMapType.builder(Starwrought.rl("souls"), Registries.ENTITY_TYPE, Codec.intRange(0, 1_000_000)).build();
    public static final TagKey<Item> LIVING = tag("living"), NEVER = tag("never_pressed");
    private static TagKey<Item> tag(String n) { return TagKey.create(Registries.ITEM, Starwrought.rl(n)); }

    /** points are counted in thousandths, so that half and tenth points add up exactly */
    public static final long ONE = 1000;
    public long exact() { return Math.max(0, Math.round(points * ONE)); }

    public static void init(IEventBus bus) {
        bus.addListener((RegisterDataMapTypesEvent e) -> { e.register(ITEM); e.register(FLUID); e.register(SOULS); });
        NeoForge.EVENT_BUS.addListener((TagsUpdatedEvent e) -> forget());
    }

    /** what one of these counts for, or null when it can't go in */
    public static Worth of(Level l, ItemStack s) {
        if (s.isEmpty() || l == null || s.is(NEVER)) return null;
        if (s.getItem() instanceof SingularityItem i) return i.kind == null ? new Worth(Kind.MATTER, Kind.PLAIN) : new Worth(i.kind, Kind.points(i.step));
        Worth w = s.getItemHolder().getData(ITEM);
        if (w == null) { if (s.getMaxStackSize() < 2) return null; w = packed(l).getOrDefault(s.getItem(), loose(s.getItem())); }          // tools, armour and bags are safe
        return w.exact() > 0 ? w : null;
    }
    /** a bucket of it */
    public static Worth of(Fluid f) { Worth w = f.builtInRegistryHolder().getData(FLUID); return w != null ? w : new Worth(Kind.TIDAL, 1); }

    @SuppressWarnings("deprecation") private static Worth loose(Item i) {
        Worth w = i.builtInRegistryHolder().getData(ITEM);
        return w != null ? w : i.builtInRegistryHolder().is(LIVING) || i.components().has(DataComponents.FOOD) ? new Worth(Kind.LIVING, .5) : new Worth(Kind.MATTER, 1);
    }

    /** the souls in a mob. One out of a spawner has only a part of them */
    @SuppressWarnings("deprecation") public static int souls(Mob m) {
        Integer own = m.getType().builtInRegistryHolder().getData(SOULS); int n = own != null ? own : 4;
        return n > 0 && (m.getSpawnType() == MobSpawnType.SPAWNER || m.getSpawnType() == MobSpawnType.TRIAL_SPAWNER) ? (int) Math.max(1, Math.round(n * Config.spawnerShare())) : n;
    }

    // ---- packed blocks, of any mod: when some of one thing are crafted into a block, and that block gives the same number back, it counts for all of them
    private static final Map<RecipeManager, Map<Item, Worth>> PACKED = new java.util.WeakHashMap<>();
    public static synchronized void forget() { PACKED.clear(); }
    private static synchronized Map<Item, Worth> packed(Level l) { return PACKED.computeIfAbsent(l.getRecipeManager(), r -> pack(r, l)); }
    private record Pack(Item in, int n) { }
    private static Map<Item, Worth> pack(RecipeManager rm, Level l) {
        Map<Item, Map<Item, Integer>> open = new IdentityHashMap<>();                        // block -> what it unpacks into, and how many
        var all = rm.getAllRecipesFor(RecipeType.CRAFTING); Map<Item, Pack> packs = new IdentityHashMap<>();
        for (var h : all) {
            CraftingRecipe r = h.value(); if (r.isSpecial()) continue; ItemStack out = r.getResultItem(l.registryAccess()); if (out.isEmpty() || out.getCount() < 4 || !out.getComponentsPatch().isEmpty()) continue;
            Ingredient one = null; int n = 0; for (Ingredient i : r.getIngredients()) if (!i.isEmpty()) { one = i; n++; }
            if (n == 1) for (ItemStack b : one.getItems()) if (b.getItem() != Items.BARRIER) open.computeIfAbsent(b.getItem(), k -> new IdentityHashMap<>()).put(out.getItem(), out.getCount());
        }
        for (var h : all) {
            CraftingRecipe r = h.value(); if (r.isSpecial()) continue; ItemStack out = r.getResultItem(l.registryAccess()); Map<Item, Integer> back = out.getCount() == 1 ? open.get(out.getItem()) : null; if (back == null) continue;
            List<Ingredient> in = r.getIngredients().stream().filter(i -> !i.isEmpty()).toList();
            for (var b : back.entrySet()) if (in.size() == b.getValue() && b.getKey() != out.getItem()) { ItemStack x = new ItemStack(b.getKey()); if (in.stream().allMatch(i -> i.test(x))) packs.put(out.getItem(), new Pack(b.getKey(), b.getValue())); }
        }
        Map<Item, Worth> worth = new HashMap<>();
        for (Item i : packs.keySet()) { double n = 1; Item at = i; int deep = 0; while (packs.get(at) != null && data(at) == null && deep++ < 24) { n *= packs.get(at).n; at = packs.get(at).in; } if (deep < 24) { Worth w = loose(at); worth.put(i, new Worth(w.kind, Math.min(1e12, w.points * n))); } }
        return worth;
    }
    @SuppressWarnings("deprecation") private static Worth data(Item i) { return i.builtInRegistryHolder().getData(ITEM); }
}
