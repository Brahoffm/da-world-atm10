package com.daworld.stellarores.test;

import com.daworld.stellarores.*;
import com.google.gson.*;
import net.minecraft.core.registries.*;
import net.minecraft.resources.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

import java.util.*;
import java.util.regex.*;

/** Development only, -PdwPack=folder: in a whole pack, looks for recipes that lost their metals and counts whose ores are in the ground; then stops. */
public final class PackCheck {
    private static final org.slf4j.Logger LOG = com.mojang.logging.LogUtils.getLogger();
    public static void init() { if (Boolean.getBoolean("stellarores.packcheck")) NeoForge.EVENT_BUS.addListener((ServerStartedEvent e) -> { try { run(e.getServer()); } catch (Exception x) { LOG.error("PACK failed", x); } LOG.info("PACK DONE"); e.getServer().halt(false); }); }
    private static void run(MinecraftServer s) throws Exception {
        Set<String> ours = new HashSet<>(); for (Mat m : Mat.values()) ours.add(m.id()); Pattern tag = Pattern.compile("c:([a-z_]+)/(?:raw_)?([a-z]+)"), dead = Pattern.compile("\"(alltheores|allthemodium|allthetweaks|allthecompressed|potionsmaster):[a-z0-9_/]+\"");
        var res = s.getResourceManager().listResources("recipe", r -> r.getPath().endsWith(".json")); Map<String, List<String>> empty = new TreeMap<>(), gone = new TreeMap<>(); int live = 0;
        for (var e : res.entrySet()) {
            var id = ResourceLocation.fromNamespaceAndPath(e.getKey().getNamespace(), e.getKey().getPath().substring(7, e.getKey().getPath().length() - 5)); if (s.getRecipeManager().byKey(id).isEmpty()) continue; live++;
            String t; try (var in = e.getValue().openAsReader()) { var j = JsonParser.parseReader(in); if (j.isJsonObject()) j.getAsJsonObject().remove("neoforge:conditions"); t = j.toString(); } catch (Exception x) { continue; }
            Matcher m = tag.matcher(t); while (m.find()) if (ours.contains(m.group(2))) { var k = TagKey.create(Registries.ITEM, ResourceLocation.parse(m.group())); if (BuiltInRegistries.ITEM.getTag(k).map(h -> h.size() == 0).orElse(true) && !m.group(1).startsWith("molten")) empty.computeIfAbsent(m.group(), q -> new ArrayList<>()).add(id.toString()); }
            m = dead.matcher(t); while (m.find()) gone.computeIfAbsent(m.group(1), q -> new ArrayList<>()).add(id.toString());
        }
        LOG.info("PACK {} mods, {} recipes, {} of them ours, {} from files", ModList.get().size(), s.getRecipeManager().getRecipes().size(), s.getRecipeManager().getRecipes().stream().filter(r -> r.id().getNamespace().equals(StellarOres.MODID)).count(), live);
        LOG.info("PACK empty tags of our materials: {}", empty.isEmpty() ? "none" : ""); empty.forEach((k, v) -> LOG.info("PACK   {} x{} {}", k, v.size(), v.subList(0, Math.min(4, v.size()))));
        LOG.info("PACK recipes naming ATM items: {}", gone.isEmpty() ? "none" : ""); gone.forEach((k, v) -> LOG.info("PACK   {} x{} {}", k, v.size(), v.subList(0, Math.min(8, v.size()))));
        // every loaded recipe, written out again as it is after unification: does it still name another mod's version of something of ours?
        Map<String, String> other = new HashMap<>(); String[] forms = {"ingots", "nuggets", "dusts", "plates", "gears", "rods", "gems", "raw_materials", "storage_blocks", "storage_blocks/raw_"};
        for (Mat m : Mat.values()) for (String f : forms) for (var h : BuiltInRegistries.ITEM.getTagOrEmpty(TagKey.create(Registries.ITEM, ResourceLocation.parse("c:" + (f.endsWith("_") && f.contains("/") ? f : f + "/") + m.id())))) { var id = BuiltInRegistries.ITEM.getKey(h.value()); if (!id.getNamespace().equals(StellarOres.MODID) && !id.getNamespace().equals("minecraft")) other.put(id.toString(), f + "/" + m.id()); }
        var ops = s.registryAccess().createSerializationContext(com.mojang.serialization.JsonOps.INSTANCE); Map<String, List<String>> gives = new TreeMap<>(), wants = new TreeMap<>(); Map<String, Integer> steel = new TreeMap<>(); int bad = 0, seen = 0;
        for (var r : s.getRecipeManager().getRecipes()) {
            JsonElement j; try { j = net.minecraft.world.item.crafting.Recipe.CODEC.encodeStart(ops, r.value()).result().orElse(null); } catch (Throwable x) { j = null; } if (j == null || !j.isJsonObject()) { bad++; continue; } seen++;
            for (var f : j.getAsJsonObject().entrySet()) { boolean out = f.getKey().matches(".*(result|output|secondar|slag|product).*"); Set<String> ids = new TreeSet<>(); ids(f.getValue(), ids); for (String id : ids) { if (out && id.contains("steel_ingot") || out && id.contains("ingot_steel")) steel.merge(id, 1, Integer::sum); if (other.containsKey(id)) (out ? gives : wants).computeIfAbsent(j.getAsJsonObject().get("type").getAsString(), q -> new ArrayList<>()).add(r.id() + " -> " + id); } }
        }
        JsonObject swap = new JsonObject(), files = new JsonObject(), texts = new JsonObject(); for (var w : other.entrySet()) { String id = w.getKey(), where = w.getValue(); int k = where.lastIndexOf('/'); String f = where.substring(0, k), t = (f.endsWith("raw_") ? "c:" + f : "c:" + f + "/").replace("raw_/", "raw_") + where.substring(k + 1); for (var h : BuiltInRegistries.ITEM.getTagOrEmpty(TagKey.create(Registries.ITEM, ResourceLocation.parse(t)))) { var o = BuiltInRegistries.ITEM.getKey(h.value()); if (o.getNamespace().equals("minecraft") || o.getNamespace().equals(StellarOres.MODID) && !swap.has(id)) swap.addProperty(id, o.toString()); } }
        for (var e : res.entrySet()) { var id = ResourceLocation.fromNamespaceAndPath(e.getKey().getNamespace(), e.getKey().getPath().substring(7, e.getKey().getPath().length() - 5)); var r = s.getRecipeManager().byKey(id); if (r.isEmpty()) continue; JsonElement j; try { j = net.minecraft.world.item.crafting.Recipe.CODEC.encodeStart(ops, r.get().value()).result().orElse(null); if (j == null) try (var in = e.getValue().openAsReader()) { j = JsonParser.parseReader(in); } } catch (Throwable x) { try (var in = e.getValue().openAsReader()) { j = JsonParser.parseReader(in); } } Set<String> all = new TreeSet<>(); ids(j, all); all.retainAll(swap.keySet()); if (!all.isEmpty()) { files.addProperty(id.toString(), String.join(" ", all)); try (var in = e.getValue().openAsReader()) { texts.add(id.toString(), JsonParser.parseReader(in)); } } }
        JsonObject o = new JsonObject(); o.add("swap", swap); o.add("recipes", files); o.add("texts", texts); java.nio.file.Files.writeString(java.nio.file.Path.of("leftovers.json"), new GsonBuilder().setPrettyPrinting().create().toJson(o)); LOG.info("PACK {} recipe files name another version, written to leftovers.json", files.size());
        LOG.info("PACK {} recipes looked through, {} could not be written out; {} items of other mods have one of ours", seen, bad, other.size()); LOG.info("PACK steel ingots made, by which: {}", steel);
        for (var w : Map.of("STILL GIVES another version", gives, "asks for another version by name", wants).entrySet()) { LOG.info("PACK {}: {} recipes", w.getKey(), w.getValue().values().stream().mapToInt(List::size).sum()); w.getValue().forEach((k, v) -> LOG.info("PACK   {} x{} {}", k, v.size(), v.subList(0, Math.min(5, v.size())))); }
        if (ModList.get().isLoaded("bigreactors")) { var fuel = Class.forName("it.zerono.mods.extremereactors.api.reactor.ReactantMappingsRegistry").getMethod("getFromSolid", net.minecraft.world.item.ItemStack.class); var map = Class.forName("it.zerono.mods.extremereactors.api.IMapping");
            for (String i : List.of("uranium_ingot", "uranium_block", "raw_uranium", "tin_ingot")) { var q = (Optional<?>) fuel.invoke(null, new net.minecraft.world.item.ItemStack(Reg.I.containsKey(i) ? Reg.I.get(i).get() : Reg.B.get(i).get())); LOG.info("PACK reactor fuel {}: {}", i, q.isEmpty() ? "no" : map.getMethod("getProductAmount").invoke(q.get()) + " mB of " + map.getMethod("getProduct").invoke(q.get())); }
            for (var r : s.getRecipeManager().getRecipes()) if (r.id().getNamespace().equals("bigreactors") && r.id().getPath().matches("(fluidizer|reactor/.*_yellorium|.*yellorium).*")) { var j = net.minecraft.world.item.crafting.Recipe.CODEC.encodeStart(ops, r.value()).result().orElse(null); LOG.info("PACK reactor recipe {} {}", r.id(), j); } }
        for (String d : new String[]{"minecraft:overworld", "minecraft:the_nether", "minecraft:the_end"}) {
            var l = s.getLevel(ResourceKey.create(Registries.DIMENSION, ResourceLocation.parse(d))); if (l == null) continue; Map<String, Integer> n = new TreeMap<>(); int at = d.endsWith("end") ? 80 : 40; long t0 = System.nanoTime();
            for (int x = 0; x < 6; x++) for (int z = 0; z < 6; z++) for (var q : l.getChunk(at + x, at + z).getSections()) if (!q.hasOnlyAir()) for (int k = 0; k < 4096; k++) { var b = q.getBlockState(k & 15, k >> 4 & 15, k >> 8); if (b.is(net.neoforged.neoforge.common.Tags.Blocks.ORES)) for (Mat m : Mat.values()) if (b.is(net.minecraft.tags.BlockTags.create(ResourceLocation.parse("c:ores/" + m.id())))) n.merge(m.id() + " " + BuiltInRegistries.BLOCK.getKey(b.getBlock()).getNamespace(), 1, Integer::sum); }
            LOG.info("PACK {} ores in 36 chunks ({} s): {}", d, (System.nanoTime() - t0) / 1_000_000_000, n);
        }
    }
    private static void ids(JsonElement e, Set<String> to) { if (e.isJsonObject()) e.getAsJsonObject().entrySet().forEach(x -> ids(x.getValue(), to)); else if (e.isJsonArray()) e.getAsJsonArray().forEach(x -> ids(x, to)); else if (e.isJsonPrimitive() && e.getAsJsonPrimitive().isString()) to.add(e.getAsString()); }
}
