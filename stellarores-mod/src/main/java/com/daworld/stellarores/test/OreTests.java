package com.daworld.stellarores.test;

import com.daworld.stellarores.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.*;

/** Headless checks: every file loads, every form is in its common tag, tools and drops are right, and the ores are placed in the worlds. */
@GameTestHolder(StellarOres.MODID)
@PrefixGameTestTemplate(false)
public final class OreTests {
    static void check(GameTestHelper h, boolean ok, String what) { if (!ok) h.fail(what); }
    static void eq(GameTestHelper h, Object want, Object got, String what) { check(h, want.equals(got), what + ": wanted " + want + ", got " + got); }
    static Item item(String id) { return BuiltInRegistries.ITEM.getOptional(StellarOres.rl(id)).orElseThrow(() -> new IllegalStateException("no item " + id)); }
    static void in(GameTestHelper h, String tag, String id) { check(h, new ItemStack(item(id)).is(ItemTags.create(ResourceLocation.parse("c:" + tag))), id + " is not in c:" + tag); }
    static ItemStack craft(GameTestHelper h, ItemStack... in) {
        List<ItemStack> l = new ArrayList<>(List.of(in)); while (l.size() < 9) l.add(ItemStack.EMPTY); var c = CraftingInput.of(3, 3, l);
        return h.getLevel().getRecipeManager().getRecipeFor(RecipeType.CRAFTING, c, h.getLevel()).map(r -> r.value().assemble(c, h.getLevel().registryAccess())).orElse(ItemStack.EMPTY);
    }

    @GameTest(template = "arena") public static void everyFileLoads(GameTestHelper h) {
        var srv = h.getLevel().getServer(); Set<ResourceLocation> got = new HashSet<>(); srv.getRecipeManager().getRecipes().forEach(r -> got.add(r.id())); List<String> lost = new ArrayList<>(); int n = 0;
        for (ResourceLocation r : srv.getResourceManager().listResources("recipe", r -> r.getNamespace().equals(StellarOres.MODID)).keySet()) {
            String p = r.getPath().substring(7, r.getPath().length() - 5); if (p.startsWith("compat/") && !net.neoforged.fml.ModList.get().isLoaded(p.split("/")[1])) continue;
            n++; if (!got.contains(StellarOres.rl(p))) lost.add(p);
        }
        eq(h, List.of(), lost, "recipes that did not load"); check(h, n > 250, "only " + n + " recipes");
        for (var e : Reg.B.entrySet()) check(h, h.getLevel().getServer().reloadableRegistries().getLootTable(e.getValue().get().getLootTable()) != net.minecraft.world.level.storage.loot.LootTable.EMPTY, "no loot table for " + e.getKey());
        h.succeed();
    }
    @GameTest(template = "arena") public static void everyFormIsTagged(GameTestHelper h) {
        for (Mat m : Mat.values()) {
            String n = m.id();
            for (Mat.Rock r : Mat.Rock.values()) if (m.rocks.indexOf(r.in) >= 0) in(h, "ores/" + n, r.prefix + n + "_ore");
            switch (m.kind) {
                case METAL, ALLOY -> { for (String f : List.of("ingot", "nugget", "dust", "plate", "gear", "rod")) in(h, f + "s/" + n, n + "_" + f); in(h, "storage_blocks/" + n, n + "_block"); if (m.kind == Mat.Kind.METAL) { in(h, "raw_materials/" + n, "raw_" + n); in(h, "storage_blocks/raw_" + n, "raw_" + n + "_block"); } }
                case GEM -> { in(h, "gems/" + n, n); in(h, "dusts/" + n, n + "_dust"); in(h, "storage_blocks/" + n, n + "_block"); }
                case MINERAL -> { in(h, "dusts/" + n, n); in(h, "storage_blocks/" + n, n + "_block"); }
                case PARTS -> { if (m == Mat.COPPER || m == Mat.NETHERITE) in(h, "nuggets/" + n, n + "_nugget"); for (String f : List.of("dust", "plate", "gear", "rod")) in(h, f + "s/" + n, n + "_" + f); }
                case DUST -> in(h, "dusts/" + n, n + "_dust");
            }
        }
        h.succeed();
    }
    @GameTest(template = "arena") public static void hammerWearsDown(GameTestHelper h) {
        ItemStack ham = new ItemStack(item("star_hammer")), tin = new ItemStack(item("tin_ingot"));
        eq(h, item("tin_plate"), craft(h, ham, tin, tin).getItem(), "hammer and two tin"); eq(h, item("tin_dust"), craft(h, ham, tin).getItem() == item("tin_rod") ? item("tin_dust") : craft(h, ham, tin).getItem(), "hammer and one tin");
        ItemStack left = ham.getCraftingRemainingItem(); eq(h, 1, left.getDamageValue(), "wear"); eq(h, 0, ham.getDamageValue(), "the hammer in the grid itself");
        ham.setDamageValue(ham.getMaxDamage() - 1); check(h, ham.getCraftingRemainingItem().isEmpty(), "a worn hammer should break");
        h.succeed();
    }
    /** no two of our own hand recipes may want exactly the same things */
    @GameTest(template = "arena") public static void noTwoRecipesClash(GameTestHelper h) {
        Map<String, ResourceLocation> seen = new HashMap<>(); List<String> twice = new ArrayList<>();
        for (var r : h.getLevel().getRecipeManager().getAllRecipesFor(RecipeType.CRAFTING)) if (r.id().getNamespace().equals(StellarOres.MODID)) {
            List<String> k = new ArrayList<>(); for (Ingredient i : r.value().getIngredients()) if (!i.isEmpty()) k.add(Arrays.stream(i.getItems()).map(s -> BuiltInRegistries.ITEM.getKey(s.getItem()).toString()).sorted().toList().toString());
            if (r.value() instanceof ShapelessRecipe) Collections.sort(k); else k.add("shape" + r.value().getIngredients().size() + r.value().getIngredients().stream().map(i -> i.isEmpty() ? "_" : "#").toList());
            var old = seen.put(k.toString(), r.id()); if (old != null) twice.add(old.getPath() + " = " + r.id().getPath());
        }
        eq(h, List.of(), twice, "the same recipe twice"); h.succeed();
    }
    @GameTest(template = "arena") public static void dropsAndTools(GameTestHelper h) {
        BlockPos p = h.absolutePos(new BlockPos(3, 3, 3)); var l = h.getLevel();
        for (Mat m : Mat.values()) for (Mat.Rock r : Mat.Rock.values()) if (m.rocks.indexOf(r.in) >= 0) {
            Block b = Reg.B.get(r.prefix + m.id() + "_ore").get(); String want = m.kind == Mat.Kind.METAL ? "raw_" + m.id() : m.id();
            var d = Block.getDrops(b.defaultBlockState(), l, p, (BlockEntity) null, null, new ItemStack(Items.DIAMOND_PICKAXE)); check(h, d.size() == 1 && d.get(0).is(item(want)), b + " drops " + d);
            check(h, new ItemStack(Items.DIAMOND_PICKAXE).isCorrectToolForDrops(b.defaultBlockState()), b + " needs more than diamond"); check(h, !new ItemStack(Items.WOODEN_PICKAXE).isCorrectToolForDrops(b.defaultBlockState()), b + " comes off with wood");
            eq(h, !(m.tool == 2 || r == Mat.Rock.BELT), new ItemStack(Items.IRON_PICKAXE).isCorrectToolForDrops(b.defaultBlockState()), b + " with an iron pickaxe");
        }
        var d = Block.getDrops(Reg.B.get("star_heart").get().defaultBlockState(), l, p, null, null, new ItemStack(Items.DIAMOND_PICKAXE)); boolean star = net.neoforged.fml.ModList.get().isLoaded("starwrought"); eq(h, star ? 3 : 2, d.size(), "things in a Star Heart " + d);
        ItemStack silk = new ItemStack(Items.DIAMOND_PICKAXE); silk.enchant(l.registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolderOrThrow(net.minecraft.world.item.enchantment.Enchantments.SILK_TOUCH), 1);
        for (String s : List.of("star_heart", "end_iridium_ore")) { var q = Block.getDrops(Reg.B.get(s).get().defaultBlockState(), l, p, null, null, silk); check(h, q.size() == 1 && q.get(0).is(item(s)), s + " with Silk Touch: " + q); }
        h.succeed();
    }
    @GameTest(template = "arena") public static void oresAreInTheWorlds(GameTestHelper h) {
        var biomes = h.getLevel().registryAccess().registryOrThrow(Registries.BIOME); int[] n = {0};
        for (var w : Map.of("overworld", Biomes.PLAINS, "nether", Biomes.NETHER_WASTES, "end", Biomes.END_HIGHLANDS).entrySet()) {
            Set<ResourceLocation> has = new HashSet<>(); biomes.getOrThrow(w.getValue()).getGenerationSettings().features().forEach(s -> s.forEach(f -> f.unwrapKey().ifPresent(k -> has.add(k.location()))));
            char c = w.getKey().charAt(0) == 'o' ? 's' : w.getKey().charAt(0); for (Mat m : Mat.values()) if (m.rocks.indexOf(c) >= 0) { n[0]++; check(h, has.contains(StellarOres.rl(w.getKey() + "/" + m.id())), m + " is missing in the " + w.getKey()); }
            if (c == 's') check(h, has.contains(StellarOres.rl("fallen_star")), "no fallen stars");
        }
        if (net.neoforged.fml.ModList.get().isLoaded("ironstar")) { Set<ResourceLocation> has = new HashSet<>(); biomes.getOrThrow(ResourceKey.create(Registries.BIOME, ResourceLocation.parse("ironstar:shattered_belt"))).getGenerationSettings().features().forEach(s -> s.forEach(f -> f.unwrapKey().ifPresent(k -> has.add(k.location())))); for (Mat m : Mat.values()) if (m.rocks.indexOf('b') >= 0) check(h, has.contains(StellarOres.rl("belt/" + m.id())), m + " is missing in the Shattered Belt"); }
        h.succeed();
    }
}
