package com.daworld.ironstar.client;

import com.google.gson.JsonObject;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;

import java.util.*;

/**
 * What the guide shows of Starwrought and Hollow Void: their machines, bosses, wares and own kinds of recipe. This mod is built without them, so it asks for their parts by name.
 * If one of those names ever changes, that part of the page stays empty and the log says so once; the book still opens.
 */
final class Others {
    private static final Set<String> SAID = new HashSet<>();
    private static <T> T oops(String what, Throwable e, T or) { if (SAID.add(what)) GuideScreen.LOG.error("the guide can't show {}", what, e); return or; }
    /** calls a method without arguments */
    @SuppressWarnings("unchecked") private static <T> T ask(Object o, String name) throws ReflectiveOperationException { return (T) o.getClass().getMethod(name).invoke(o); }
    private static Block block(String id) { return BuiltInRegistries.BLOCK.get(ResourceLocation.parse(id)); }
    private static String type(Recipe<?> r) { return String.valueOf(BuiltInRegistries.RECIPE_TYPE.getKey(r.getType())); }

    // ---- Starwrought's recipes
    static boolean forged(Recipe<?> r) { return type(r).equals("starwrought:forging"); }
    static boolean fused(Recipe<?> r) { return type(r).equals("starwrought:fusing"); }
    static Ingredient at(Recipe<?> r, int slot) { try { return (Ingredient) r.getClass().getMethod("at", int.class).invoke(r, slot); } catch (Exception e) { return oops("a pattern", e, Ingredient.EMPTY); } }
    static List<Map.Entry<Ingredient, Integer>> parts(Recipe<?> r) {
        try { List<Map.Entry<Ingredient, Integer>> l = new ArrayList<>(); for (Object p : Others.<List<?>>ask(r, "in")) l.add(Map.entry(ask(p, "item"), ask(p, "n"))); return l; } catch (Exception e) { return oops("an alloy", e, List.of()); }
    }

    // ---- its machines
    private static java.lang.reflect.Method draw; private static final Map<String, ItemStack[]> INSIDE = new HashMap<>(); private record Bit(Block block, int y) { } private static final Map<String, List<Bit>> BITS = new HashMap<>();
    /** a whole running machine, or its lowest layers */
    static void scene(GuiGraphics g, JsonObject o, String key, int x, int y, int w, int h, float yaw, float pitch, int layers) {
        String id = o.get(key).getAsString(); if (SAID.contains(id)) return; g.enableScissor(x, y, x + w, y + h);
        try {
            if (draw == null) for (var m : Class.forName("com.daworld.starwrought.client.Scene").getMethods()) if (m.getName().equals("draw")) draw = m;
            draw.invoke(null, g, block(id), x, y, w, h, yaw, pitch, layers, INSIDE.computeIfAbsent(id, k -> inside(o)));
        } catch (Exception e) { oops(id, e, null); } g.disableScissor();
    }
    private static ItemStack[] inside(JsonObject o) {
        if (o.has("pattern")) { var r = Minecraft.getInstance().level.getRecipeManager().byKey(ResourceLocation.parse(o.get("pattern").getAsString())).orElse(null); ItemStack[] l = new ItemStack[81]; for (int k = 0; k < 81; k++) { ItemStack[] i = r == null ? new ItemStack[0] : at(r.value(), k).getItems(); l[k] = i.length > 0 ? i[0] : ItemStack.EMPTY; } return l; }
        if (!o.has("show")) return new ItemStack[0]; var a = o.getAsJsonArray("show"); ItemStack[] l = new ItemStack[a.size()]; for (int k = 0; k < l.length; k++) l[k] = new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse(a.get(k).getAsString()))); return l;
    }
    private static List<Bit> bits(String id) {
        return BITS.computeIfAbsent(id, k -> { List<Bit> l = new ArrayList<>(); Block b = block(id); l.add(new Bit(b, 0));
            try { for (Object p : Others.<List<?>>ask(((EntityBlock) b).newBlockEntity(BlockPos.ZERO, b.defaultBlockState()), "parts")) if (Others.<Character>ask(p, "what") != '.') l.add(new Bit(ask(p, "block"), Others.<BlockPos>ask(p, "pos").getY())); } catch (Exception e) { oops("the blocks of " + id, e, null); } return l; });
    }
    static int tall(String id) { return bits(id).stream().mapToInt(b -> b.y + 1).max().orElse(1); }
    /** the blocks of one layer, counted from 1, or of all */
    static List<ItemStack> need(String id, int layer) { Map<Block, Integer> n = new LinkedHashMap<>(); for (Bit b : bits(id)) if (layer == 0 || b.y == layer - 1) n.merge(b.block, 1, Integer::sum); return n.entrySet().stream().map(e -> new ItemStack(e.getKey(), e.getValue())).toList(); }

    // ---- Hollow Void
    private static LivingEntity shown; private static String who = "";
    static void tick() { if (shown != null) shown.tickCount++; }
    static void somebody(GuiGraphics g, JsonObject o, int x, int y, int w, int h, int mx, int my) {
        String id = o.get("who").getAsString(); var level = Minecraft.getInstance().level;
        if (!id.equals(who) || shown == null || shown.level() != level) { who = id; shown = BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.parse(id)).create(level) instanceof LivingEntity e ? e : null; if (shown != null && o.has("pose")) try { ask(shown, "pose"); } catch (Exception e) { oops(id, e, null); } }
        if (shown != null) InventoryScreen.renderEntityInInventoryFollowsMouse(g, x, y, x + w, y + h, Math.max(3, (int) ((h - 12) / o.get("tall").getAsFloat())), o.has("up") ? o.get("up").getAsFloat() : 0, mx, my, shown);
    }
    /** what the Hollow Merchant sells, from the list his own window uses. Says how far down it got */
    static int wares(GuiGraphics g, Font font, int x, int y, int w) {
        try {
            var shop = Class.forName("com.daworld.hollowvoid.merchant.MerchantShop").getMethod("wareIcon", String.class); List<?> all = (List<?>) Class.forName("com.daworld.hollowvoid.merchant.MerchantData").getField("SHOP").get(null); int step = Math.min(18, 160 / all.size());
            for (Object s : all) {
                String id = ask(s, "id"), name = ask(s, "name"), cost = String.valueOf(Others.<Integer>ask(s, "cost")); if (id.equals("voidrend")) { name = "Voidrend I-III"; cost = "20 / 35 / 50"; }
                g.renderItem((ItemStack) shop.invoke(null, id), x, y); g.drawString(font, font.plainSubstrByWidth(name, w - 34 - font.width(cost)), x + 20, y + 4, Ui.TEXT, false); g.drawString(font, cost, x + w - 11 - font.width(cost), y + 4, Ui.AMBER, false);
                for (int k = -2; k < 3; k++) g.fill(x + w - 6 - (2 - Math.abs(k)), y + 7 + k, x + w - 5 + 2 - Math.abs(k), y + 8 + k, Ui.VIOLET); y += step;
            }
        } catch (Exception e) { oops("the Merchant's wares", e, null); } return y;
    }
}
