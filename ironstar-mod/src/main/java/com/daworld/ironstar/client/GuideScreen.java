package com.daworld.ironstar.client;

import com.daworld.ironstar.IronStar;
import com.daworld.ironstar.Reg;
import com.daworld.ironstar.machine.*;
import com.google.gson.*;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.math.Axis;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.*;
import java.util.function.BiConsumer;

/**
 * The Event Horizon Guide, one book for all our mods: a bookmark for each mod on its left edge, a tab for each part, chapters on the left and their pages on the right.
 * What it says comes from the files in BOOKS, which guide.py writes, and the language files. A mod that isn't there has no bookmark.
 * Parts lists and recipes are read from the game itself, so they are always what the server really asks for.
 */
public final class GuideScreen extends Screen {
    static final org.slf4j.Logger LOG = com.mojang.logging.LogUtils.getLogger();
    /** a text, a list of a plan's parts, a stage of a giant, or, at the end of a chapter, recipes */
    record Page(String text, String pic, String model, String plan, String giant, int stage, List<ItemStack> items, List<String> make, JsonObject more) {
        /** what the other mods' pages have more: a machine of Starwrought (scene, layers), blocks that stand together (build), a parts list (need), somebody (who) or the Merchant's wares */
        String more(String k) { return str(more, k); }
        boolean turns() { return model != null || more.has("scene") || more.has("layers") || more.has("build"); }
    }
    record Chapter(String id, String name, int book, int tab, ItemStack icon, List<Page> pages, List<String> make) { Component title() { return Component.translatable(name); } }
    private record Tab(Component name, ItemStack icon) { }
    private record Book(Component name, ItemStack icon, List<Tab> tabs) { }
    private record Spot(int x, int y, int w, ItemStack stack, List<Component> more) { }

    /** set by the JEI plugin when JEI is there: opens how an item is made (true) or what it is used for (false) */
    public static BiConsumer<ItemStack, Boolean> jei;
    static final int W = 352, H = 250, NAV = 116, ROW = 16, ROWS = 11, TOP = 42, CW = W - NAV - 18, ROOM = 186;
    /** whose chapters, in this order, and where they are written down */
    private static final Map<String, ResourceLocation> BOOKS = new LinkedHashMap<>(); static { BOOKS.put(IronStar.MODID, IronStar.rl("guide.json")); BOOKS.put("stellarores", ResourceLocation.parse("stellarores:guide.json")); BOOKS.put("starhold", ResourceLocation.parse("starhold:guide.json")); BOOKS.put("starwrought", IronStar.rl("guide_starwrought.json")); BOOKS.put("dwquests", IronStar.rl("guide_hollow.json")); BOOKS.put("startouched", ResourceLocation.parse("startouched:guide.json")); BOOKS.put("stararmory", ResourceLocation.parse("stararmory:guide.json")); }
    private static List<Chapter> chapters; private static final List<Book> books = new ArrayList<>(); private static final Map<String, Integer> BLOCKS = new HashMap<>();
    private static int chapter, page, scroll;                            // the book opens where it was closed
    private final List<Spot> spots = new ArrayList<>(); private List<Page> pages = List.of(); private EditBox search; private int x0, y0; private float yaw = -28, pitch = 22; private boolean turned; private int layers;

    private GuideScreen() { super(Component.translatable("item.ironstar.guide")); }

    // ---- the book
    private static ItemStack stack(String id) { return BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse(id)).map(ItemStack::new).orElse(ItemStack.EMPTY); }
    private static String str(JsonObject o, String k) { return o.has(k) ? o.get(k).getAsString() : null; }
    static List<Chapter> chapters() {
        if (chapters != null) return chapters; List<Chapter> l = new ArrayList<>(); books.clear(); BLOCKS.clear();
        for (var f : BOOKS.entrySet()) {
            var file = Minecraft.getInstance().getResourceManager().getResource(f.getValue()); if (file.isEmpty() || !net.neoforged.fml.ModList.get().isLoaded(f.getKey())) continue;
            try (var in = file.get().openAsReader()) { read(JsonParser.parseReader(in).getAsJsonObject(), l); } catch (Exception e) { LOG.error("the guide can't read {}", f.getValue(), e); }
        }
        for (int n = 0; n < l.size(); n++) BLOCKS.putIfAbsent(BuiltInRegistries.ITEM.getKey(l.get(n).icon.getItem()).toString(), n);
        for (int n = 0; n < l.size(); n++) for (String m : l.get(n).make) BLOCKS.putIfAbsent(m.replaceFirst(":.*/", ":"), n);
        return chapters = l;
    }
    private static void read(JsonObject o, List<Chapter> l) {
        List<Tab> tabs = new ArrayList<>(); o.getAsJsonArray("tabs").forEach(t -> tabs.add(new Tab(Component.translatable(str(t.getAsJsonObject(), "name")), stack(str(t.getAsJsonObject(), "icon"))))); int book = books.size(); books.add(new Book(Component.translatable(str(o, "name")), stack(str(o, "icon")), tabs));
        for (JsonElement e : o.getAsJsonArray("chapters")) {
            JsonObject c = e.getAsJsonObject(); List<Page> ps = new ArrayList<>(); List<String> make = new ArrayList<>(); c.getAsJsonArray("make").forEach(m -> make.add(m.getAsString())); int n = l.size();
            for (JsonElement f : c.getAsJsonArray("pages")) {
                JsonObject p = f.getAsJsonObject(); List<ItemStack> items = new ArrayList<>(); if (p.has("items")) p.getAsJsonArray("items").forEach(i -> { ItemStack s = stack(i.getAsString()); if (!s.isEmpty()) items.add(s); });   // things of other mods only where there are any
                JsonArray g = p.has("stage") ? p.getAsJsonArray("stage") : null; ps.add(new Page(str(p, "text"), str(p, "pic"), str(p, "model"), str(p, "plan"), g == null ? null : g.get(0).getAsString(), g == null ? 0 : g.get(1).getAsInt(), items, List.of(), p));
                for (String k : new String[]{"model", "plan"}) if (p.has(k)) BLOCKS.putIfAbsent(IronStar.MODID + ":" + p.get(k).getAsString(), n); if (g != null) BLOCKS.putIfAbsent(IronStar.MODID + ":" + g.get(0).getAsString(), n + 1);
            }
            if (c.has("blocks")) c.getAsJsonArray("blocks").forEach(q -> BLOCKS.putIfAbsent(q.getAsString(), n));
            l.add(new Chapter(str(c, "id"), str(c, "name"), book, c.get("tab").getAsInt(), stack(str(c, "icon")), ps, make));
        }
    }
    private static Optional<RecipeHolder<?>> recipe(String id) { var m = Minecraft.getInstance().level.getRecipeManager(); return m.byKey(ResourceLocation.parse(id)).or(() -> m.byKey(ResourceLocation.parse(id + "_alone"))); }      // "_alone" is the same thing for a pack without our other mods
    private static int tall(String id) { return recipe(id).map(r -> r.value() instanceof CraftingRecipe ? 72 : Others.forged(r.value()) ? 160 : 42).orElse(0); }
    /** a chapter's own pages and then its recipes, as many to a page as fit */
    static List<Page> pages(Chapter c) {
        List<Page> l = new ArrayList<>(c.pages); List<String> now = new ArrayList<>(); int h = 0;
        for (String m : c.make) { int t = tall(m); if (t == 0) continue; if (h + t > ROOM - 15) { l.add(recipes(now)); now = new ArrayList<>(); h = 0; } now.add(m); h += t; }
        if (!now.isEmpty()) l.add(recipes(now)); return l;
    }
    private static Page recipes(List<String> m) { return new Page(null, null, null, null, null, 0, List.of(), m, new JsonObject()); }

    public static void open() { Minecraft.getInstance().setScreen(new GuideScreen()); }
    static void open(int c, int p) { chapter = c; page = p; scroll = 0; open(); }
    static int find(String id) { if (id.indexOf(':') < 0) id = IronStar.MODID + ":" + id; for (int n = 0; n < chapters().size(); n++) if (chapters().get(n).id.equals(id)) return n; return 0; }
    /** at the page about a block; false when there is none */
    public static boolean open(ResourceLocation block) {
        chapters(); boolean own = block.getNamespace().equals(IronStar.MODID); String b = own ? block.getPath().replace("_shell", "") : block.getPath(); Integer n = BLOCKS.get(block.getNamespace() + ":" + b);
        if (n == null && own) for (var g : Map.of("leviathan", "run5", "worldeater", "run6", "faultbreaker", "run7").entrySet()) if (b.startsWith(g.getKey())) n = find(g.getValue());
        if (n == null) return false; open(n, 0); return true;
    }
    /** what the other mods' own books do now: they open this one at their mod, or where it was closed if that was there. False when there is nothing about it here */
    public static boolean openBook(String mod) {
        String own = mod + ":"; var all = chapters(); int c = Math.min(chapter, all.size() - 1); if (all.get(c).id.startsWith(own)) { open(); return true; }
        for (int n = 0; n < all.size(); n++) if (all.get(n).id.startsWith(own)) { open(n, 0); return true; } return false;
    }

    // ---- the window
    private Chapter now() { return chapters().get(chapter); }
    @Override protected void init() {
        x0 = (width - W) / 2; y0 = (height - H) / 2; String was = search == null ? "" : search.getValue(); chapters(); chapter = Math.min(chapter, chapters().size() - 1);
        search = new EditBox(font, x0 + 12, y0 + H - 17, NAV - 16, 10, Ui.tr("guide.search")); search.setBordered(false); search.setHint(Ui.tr("guide.search").withColor(0x5C6872)); search.setTextColor(Ui.TEXT); search.setMaxLength(24); search.setValue(was); search.setResponder(s -> scroll = 0); addRenderableWidget(search);
        go(chapter, page, false); show();
    }
    /** scrolls the list so that the open chapter is in it */
    private void show() { int r = list().indexOf(chapter); if (r >= 0) scroll = Math.clamp(scroll, Math.max(0, r - ROWS + 1), r); }
    @Override public boolean isPauseScreen() { return false; }
    private void go(int c, int p, boolean sound) {
        chapter = c; pages = pages(now()); page = Math.clamp(p, 0, pages.size() - 1); turned = false; pitch = 22; layers = 0; if (sound) minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 1));
    }
    /** one page on or back, into the next chapter where this one ends */
    private void turn(int d) {
        int p = page + d; if (p >= 0 && p < pages.size()) { go(chapter, p, true); return; }
        int c = chapter + d; if (c < 0 || c >= chapters().size()) return; go(c, d > 0 ? 0 : 99, true); search.setValue(""); show();
    }
    /** what the list shows: this tab's chapters, or whatever holds the word that is looked for */
    private List<Integer> list() {
        List<Integer> l = new ArrayList<>(); String q = search.getValue().trim().toLowerCase(Locale.ROOT); var all = chapters();
        if (q.isEmpty()) { for (int n = 0; n < all.size(); n++) if (all.get(n).tab == now().tab && all.get(n).book == now().book) l.add(n); return l; }
        List<Integer> later = new ArrayList<>(); for (int n = 0; n < all.size(); n++) { Chapter c = all.get(n); if (c.title().getString().toLowerCase(Locale.ROOT).contains(q)) l.add(n); else if (words(c).contains(q)) later.add(n); } l.addAll(later); return l;
    }
    private static final Map<String, String> WORDS = new HashMap<>();
    private static String words(Chapter c) {
        return WORDS.computeIfAbsent(c.id, k -> { StringBuilder b = new StringBuilder(); for (Page p : c.pages) { if (p.text != null) b.append(Component.translatable(p.text).getString().replace("*", "")).append('\n'); for (ItemStack s : p.items) b.append(s.getHoverName().getString()).append('\n'); }
            for (String m : c.make) recipe(m).ifPresent(r -> b.append(out(r.value()).getHoverName().getString()).append('\n')); return b.toString().toLowerCase(Locale.ROOT); });
    }
    private static ItemStack out(Recipe<?> r) { if (r instanceof Making m && m.result().isEmpty()) return new ItemStack(m.pours().getFluid().getBucket()); return r.getResultItem(Minecraft.getInstance().level.registryAccess()); }

    @Override public void renderBackground(GuiGraphics g, int mx, int my, float pt) {
        super.renderBackground(g, mx, my, pt); Ui.window(g, x0, y0, W, H); g.fill(x0 + NAV, y0 + TOP - 2, x0 + NAV + 1, y0 + H - 6, 0xFF3E4A54);
        Ui.box(g, x0 + 7, y0 + H - 21, NAV - 11, 15, Ui.DARK, search != null && search.isFocused() ? Ui.AMBER : 0xFF3E4A54);
    }
    @Override public void render(GuiGraphics g, int mx, int my, float pt) {
        super.render(g, mx, my, pt); mouseX = mx; mouseY = my; spots.clear(); Component tip = null; Component head = title.copy().withColor(Ui.AMBER).append(Component.literal("  " + books.get(now().book).name.getString()).withColor(Ui.DIM)); g.drawString(font, head, x0 + 9, y0 + 5, Ui.AMBER, false); List<Tab> tabs = books.get(now().book).tabs;
        // the bookmarks, one for each mod
        if (books.size() > 1) for (int n = 0; n < books.size(); n++) { int y = y0 + TOP + n * 25; boolean on = now().book == n, over = Ui.in(mx, my, x0 - 22, y, 24, 22); Ui.box(g, x0 - (on ? 24 : 20), y, on ? 26 : 21, 22, on ? 0xFF33291A : Ui.DARK, on ? Ui.AMBER : over ? 0xFFFFFFFF : 0xFF3E4A54); g.renderItem(books.get(n).icon, x0 - (on ? 20 : 18), y + 3); if (over) tip = books.get(n).name; }
        // the tabs
        for (int n = 0; n < tabs.size(); n++) { int x = x0 + 8 + n * 21; boolean on = now().tab == n, over = Ui.in(mx, my, x, y0 + 19, 20, 19); Ui.box(g, x, y0 + 19, 20, 19, on ? 0xFF33291A : Ui.DARK, on ? Ui.AMBER : over ? 0xFFFFFFFF : 0xFF3E4A54); g.renderItem(tabs.get(n).icon, x + 2, y0 + 20); if (over) tip = tabs.get(n).name; }
        g.drawString(font, tabs.get(now().tab).name, x0 + 8 + tabs.size() * 21 + 6, y0 + 25, Ui.TEXT, false);
        // the chapters
        List<Integer> l = list(); for (int r = scroll; r < Math.min(l.size(), scroll + ROWS); r++) {
            int n = l.get(r), y = y0 + TOP + (r - scroll) * ROW; boolean on = n == chapter, over = Ui.in(mx, my, x0 + 6, y, NAV - 9, ROW); if (on || over) g.fill(x0 + 6, y, x0 + NAV - 3, y + ROW, on ? 0x50F2A33A : 0x28FFFFFF);
            g.pose().pushPose(); g.pose().translate(x0 + 8, y + 1.5f, 0); g.pose().scale(.8f, .8f, 1); g.renderItem(chapters().get(n).icon, 0, 0); g.pose().popPose(); Component t = chapters().get(n).title(); int w = font.width(t), room = NAV - 30; float s = Math.min(1, room / (float) w);
            g.pose().pushPose(); g.pose().translate(x0 + 24, y + 4.5f + (1 - s) * 4, 0); g.pose().scale(s, s, 1); g.drawString(font, t, 0, 0, on ? Ui.AMBER : Ui.TEXT, false); g.pose().popPose();
        }
        if (l.isEmpty()) g.drawString(font, Ui.tr("guide.none"), x0 + 10, y0 + TOP + 5, Ui.DIM, false);
        if (l.size() > ROWS) { int track = ROWS * ROW, bar = track * ROWS / l.size(), off = (track - bar) * scroll / (l.size() - ROWS); g.fill(x0 + NAV - 1, y0 + TOP + off, x0 + NAV + 2, y0 + TOP + off + bar, Ui.AMBER); }
        // the page
        Page p = pages.get(page); int x = x0 + NAV + 9, y = y0 + TOP; draw(g, p, x, y);
        String n = page + 1 + " / " + pages.size(); int cy = y0 + H - 16; g.drawString(font, n, x + (CW - font.width(n)) / 2, cy, Ui.DIM, false); arrow(g, "<", x + CW / 2 - 40, cy, mx, my, chapter > 0 || page > 0); arrow(g, ">", x + CW / 2 + 30, cy, mx, my, chapter < chapters().size() - 1 || page < pages.size() - 1);
        for (Spot s : spots) if (Ui.in(mx, my, s.x, s.y, s.w, 16)) { List<Component> t = new ArrayList<>(s.stack.isEmpty() ? List.of() : s.more.isEmpty() ? getTooltipFromItem(minecraft, s.stack) : List.of()); t.addAll(s.more); if (jei != null && !s.stack.isEmpty()) t.add(Ui.tr("guide.jei").withColor(0x93A0AA)); g.renderComponentTooltip(font, t, mx, my); return; }
        if (tip != null) g.renderTooltip(font, tip, mx, my);
    }
    private static boolean hit(double mx, double my, int x, int y) { return Ui.in(mx, my, x - 4, y - 3, 14, 13); }
    private void arrow(GuiGraphics g, String s, int x, int y, int mx, int my, boolean on) { if (!on) return; Ui.box(g, x - 4, y - 3, 14, 13, hit(mx, my, x, y) ? 0xFF4A3A20 : 0xFF33291A, Ui.AMBER); g.drawString(font, s, x + 1, y, Ui.AMBER, false); }
    private void item(GuiGraphics g, ItemStack s, int x, int y) { if (s.isEmpty()) return; g.renderItem(s, x, y); g.renderItemDecorations(font, s, x, y); spots.add(new Spot(x, y, 16, s, List.of())); }

    /** draws a page and says how tall it came out */
    private int draw(GuiGraphics g, Page p, int x, int y) {
        int y1 = y; if (page == 0 || p.text == null) { Component t = p.giant != null ? Ui.tr("guide.stage", p.stage, Ui.tr(p.giant + ".stage." + p.stage)) : !p.make.isEmpty() ? Ui.tr("guide.make") : p.plan != null || p.more.has("need") ? Ui.tr("guide.parts") : p.more.has("layers") ? Ui.tr("guide.layers") : now().title(); g.drawString(font, t, x, y, Ui.AMBER, false); g.fill(x, y + 10, x + CW, y + 11, 0xFF7A5420); y += 15; }
        if (p.pic != null || p.giant != null) { picture(g, p.pic != null ? p.pic : Map.of("leviathan", "lev", "worldeater", "eat", "faultbreaker", "fau").get(p.giant) + p.stage, x, y); y += 94; }
        if (p.model != null) { model(g, p.model, x, y); y += 102; }
        if (p.more.has("scene")) { Ui.box(g, x, y, CW, 99, Ui.DARK, Ui.EDGE); Others.scene(g, p.more, "scene", x + 1, y + 1, CW - 2, 97, angle(), pitch, 0); y += 102; }
        if (p.more.has("build")) { build(g, p.more, x, y); y += 102; }
        if (p.more.has("who")) { Ui.box(g, x, y, CW, 99, 0xFF08050E, Ui.VIOLET); Others.somebody(g, p.more, x + 1, y + 1, CW - 2, 97, mouseX, mouseY); y += 102; }
        if (p.more.has("layers")) return layers(g, p, x, y) - y1; if (p.more.has("wares")) return Others.wares(g, font, x, y, CW) - y1;
        if (p.more.has("need")) { for (JsonElement e : p.more.getAsJsonArray("need")) { ItemStack s = stack(e.getAsJsonArray().get(0).getAsString()); row(g, s, e.getAsJsonArray().get(1).getAsInt(), x, y); y += 20; } if (p.text != null) y += 4; }
        if (p.giant != null) { y = words(g, Ui.tr(p.giant + ".what." + p.stage), x, y); parts(g, switch (p.giant) { case "leviathan" -> Blueprint.LEVIATHAN; case "worldeater" -> Blueprint.worldeater(); default -> Blueprint.faultbreaker(); }, p.stage - 1, x, y + 3); return y + 3 + 38 - y1; }
        if (p.plan != null) return plan(g, p.plan, x, y) - y1;
        if (p.text != null) y = words(g, amber(Component.translatable(p.text).getString()), x, y);
        if (!p.items.isEmpty()) { y += 3; int k = 0; for (ItemStack s : p.items) { int ix = x + 1 + k++ * 20; Ui.slot(g, ix, y + 1); item(g, s, ix, y + 1); } y += 18; }
        for (String m : p.make) { recipe(g, m, x, y); y += tall(m); }
        return y - y1;
    }
    /** *a word between stars* in amber */
    private static Component amber(String s) { var c = Component.empty(); String[] l = s.split("\\*", -1); for (int k = 0; k < l.length; k++) if (!l[k].isEmpty()) c.append(k % 2 == 1 ? Component.literal(l[k]).withColor(Ui.AMBER) : Component.literal(l[k])); return c; }
    private int words(GuiGraphics g, Component t, int x, int y) { for (var line : font.split(t, CW)) { boolean gap = font.width(line) == 0; if (!gap) g.drawString(font, line, x, y, Ui.TEXT, false); y += gap ? 5 : 10; } return y; }
    private void picture(GuiGraphics g, String n, int x, int y) { Ui.box(g, x, y, CW, 91, Ui.DARK, Ui.EDGE); g.blit(ResourceLocation.parse(n.indexOf(':') < 0 ? IronStar.MODID + ":textures/gui/guide/" + n + ".png" : n.replace(":", ":textures/gui/guide/") + ".png"), x + 1, y + 1, CW - 2, 89, 0, 0, 448, 184, 448, 184); }
    private static Plan plan(String id) { return Plan.all().stream().filter(q -> q.id().equals(id)).findFirst().orElseThrow(() -> new IllegalStateException("no plan " + id)); }
    private void model(GuiGraphics g, String id, int x, int y) {
        Ui.box(g, x, y, CW, 99, Ui.DARK, Ui.EDGE); if (!(plan(id) instanceof Works w)) return; float t = Util.getMillis() / 50f; g.enableScissor(x + 1, y + 1, x + CW - 1, y + 98); var p = g.pose(); p.pushPose(); p.translate(x + CW / 2f, y + 49, 200);
        float s = 86f / (float) Math.max(w.tall * 1.15, Math.hypot(w.wide, w.deep)); p.scale(s, -s, s); p.mulPose(Axis.XP.rotationDegrees(pitch)); p.mulPose(Axis.YP.rotationDegrees(turned ? yaw : (yaw = t * .6f % 360))); p.translate(-.5, -w.tall / 2f, -w.deep / 2f);
        Lighting.setupFor3DItems(); WorksArt.plan(w, Direction.NORTH, p, g.bufferSource(), LightTexture.FULL_BRIGHT, 0xFFFFFF, 255, t * 2); g.flush(); p.popPose(); g.disableScissor();
        p.pushPose(); p.translate(0, 0, 400); String z = w.wide + " x " + w.deep + " x " + w.tall; g.drawString(font, z, x + CW - 5 - font.width(z), y + 5, Ui.DIM, false); p.popPose();
    }
    /** what a rig or works takes, one line each */
    private int plan(GuiGraphics g, String id, int x, int y) {
        Plan q = plan(id); var all = new ArrayList<>(q.parts()); all.add(0, new ItemStack(q instanceof Rig ? Reg.CONTROLLER.get() : ((Works) q).name().endsWith("_REACTOR") ? com.daworld.ironstar.Reg4.REACTOR_CONTROLLER.get() : com.daworld.ironstar.Reg3.CONTROLLER.get()));
        for (ItemStack s : all) { row(g, s, s.getCount(), x, y); y += 20; } return y;
    }
    private void row(GuiGraphics g, ItemStack s, int n, int x, int y) { Ui.slot(g, x + 1, y + 1); item(g, s.copyWithCount(1), x + 1, y + 1); g.drawString(font, n + " x", x + 24, y + 5, Ui.AMBER, false); g.drawString(font, s.getHoverName(), x + 58, y + 5, Ui.TEXT, false); }

    // ---- what the other mods show
    private float angle() { return turned ? yaw : (yaw = Util.getMillis() / 50f * .6f % 360); }
    /** blocks that stand together, each as [x, y, z, state], where one block's model may be larger than the block */
    private void build(GuiGraphics g, JsonObject o, int x, int y) {
        Ui.box(g, x, y, CW, 99, Ui.DARK, Ui.EDGE); JsonArray z = o.getAsJsonArray("size"); float w = z.get(0).getAsFloat(), h = z.get(1).getAsFloat(), d = z.get(2).getAsFloat(), s = 88f / Math.max(h * 1.12f, (float) Math.hypot(w, d)); g.enableScissor(x + 1, y + 1, x + CW - 1, y + 98); var p = g.pose(); p.pushPose(); p.translate(x + CW / 2f, y + 49, 200);
        p.scale(s, -s, s); p.mulPose(Axis.XP.rotationDegrees(pitch)); p.mulPose(Axis.YP.rotationDegrees(angle())); p.translate(-w / 2, -h / 2, -d / 2); Lighting.setupFor3DItems();
        for (JsonElement e : o.getAsJsonArray("build")) { JsonArray q = e.getAsJsonArray(); p.pushPose(); p.translate(q.get(0).getAsInt(), q.get(1).getAsInt(), q.get(2).getAsInt()); minecraft.getBlockRenderer().renderSingleBlock(state(q.get(3).getAsString()), p, g.bufferSource(), LightTexture.FULL_BRIGHT, net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY); p.popPose(); }
        g.flush(); p.popPose(); g.disableScissor();
    }
    private static final Map<String, net.minecraft.world.level.block.state.BlockState> STATES = new HashMap<>();
    private static net.minecraft.world.level.block.state.BlockState state(String s) { return STATES.computeIfAbsent(s, k -> { try { return net.minecraft.commands.arguments.blocks.BlockStateParser.parseForBlock(BuiltInRegistries.BLOCK.asLookup(), k, false).blockState(); } catch (com.mojang.brigadier.exceptions.CommandSyntaxException e) { LOG.error("the guide knows no block {}", k); return net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(); } }); }
    /** a machine of blocks, whole or up to one layer, with what that takes */
    private int layers(GuiGraphics g, Page p, int x, int y) {
        int tall = Others.tall(p.more("layers")); Ui.box(g, x, y, 122, 140, Ui.DARK, Ui.EDGE); Others.scene(g, p.more, "layers", x + 1, y + 1, 120, 138, angle(), pitch, layers); Component t = layers == 0 ? Ui.tr("guide.whole") : Ui.tr("guide.layer", layers, tall); int cy = y + 147;
        g.drawString(font, t, x + 61 - font.width(t) / 2, cy, Ui.TEXT, false); arrow(g, "<", x + 6, cy, mouseX, mouseY, true); arrow(g, ">", x + 110, cy, mouseX, mouseY, true); int ty = y; layerY = cy;
        for (ItemStack s : Others.need(p.more("layers"), layers)) { Ui.slot(g, x + 129, ty + 1); item(g, s.copyWithCount(1), x + 129, ty + 1); g.drawString(font, "x" + s.getCount(), x + 151, ty + 5, Ui.AMBER, false); ty += 19; } return Math.max(cy + 10, ty);
    }
    private int mouseX, mouseY, layerY;
    private void parts(GuiGraphics g, Blueprint b, int stage, int x, int y) {
        int k = 0; for (ItemStack s : b.parts(stage)) { int ix = x + 1 + k % 4 * 54, iy = y + 1 + k / 4 * 19; k++; item(g, s.copyWithCount(1), ix, iy); g.drawString(font, "x" + s.getCount(), ix + 19, iy + 5, Ui.AMBER, false); }
    }

    // ---- recipes
    private static ItemStack turn(ItemStack[] l) { return l.length == 0 ? ItemStack.EMPTY : l[(int) (Util.getMillis() / 1200 % l.length)]; }
    private void recipe(GuiGraphics g, String id, int x, int y) {
        var r = recipe(id).orElse(null); if (r == null) return; g.drawString(font, out(r.value()).getHoverName(), x, y, Ui.TEXT, false); y += 11;
        if (r.value() instanceof Making m) { making(g, m, x + 1, y + 1); return; } if (Others.forged(r.value())) { forged(g, r.value(), x, y); return; } if (Others.fused(r.value())) { fused(g, r.value(), x + 1, y + 1); return; } if (!(r.value() instanceof CraftingRecipe c)) return;
        var in = c.getIngredients(); int cols = c instanceof ShapedRecipe s ? s.getWidth() : 3; for (int k = 0; k < 9; k++) Ui.slot(g, x + 1 + k % 3 * 18, y + 1 + k / 3 * 18);
        for (int k = 0; k < in.size(); k++) item(g, turn(in.get(k).getItems()), x + 1 + k % cols * 18, y + 1 + k / cols * 18);
        g.drawString(font, "=>", x + 62, y + 23, Ui.AMBER, false); Ui.slot(g, x + 82, y + 19); item(g, out(c), x + 82, y + 19); g.drawString(font, Ui.tr("guide.table"), x + 106, y + 23, Ui.DIM, false);
    }
    /** a whole pattern of the Star Forge, a little smaller than life */
    private void forged(GuiGraphics g, Recipe<?> r, int x, int y) {
        for (int k = 0; k < 81; k++) { int sx = x + k % 9 * 16, sy = y + k / 9 * 16; Ui.box(g, sx, sy, 16, 16, Ui.DARK, 0xFF4A3F66); ItemStack s = turn(Others.at(r, k).getItems()); if (s.isEmpty()) continue; g.pose().pushPose(); g.pose().translate(sx + 1, sy + 1, 0); g.pose().scale(.875f, .875f, 1); g.renderItem(s, 0, 0); g.pose().popPose(); spots.add(new Spot(sx, sy, 16, s, List.of())); }
        g.drawString(font, "=>", x + 152, y + 68, Ui.AMBER, false); Ui.box(g, x + 171, y + 63, 18, 18, Ui.DARK, Ui.VIOLET); item(g, out(r), x + 172, y + 64); Component t = Component.translatable("block.starwrought.star_forge"); g.drawString(font, t, x + CW - font.width(t), y - 11, Ui.DIM, false);
    }
    private void fused(GuiGraphics g, Recipe<?> r, int x, int y) {
        int k = x; for (var e : Others.parts(r)) { Ui.slot(g, k, y); item(g, turn(e.getKey().getItems()).copyWithCount(e.getValue()), k, y); k += 19; } g.drawString(font, "=>", k + 2, y + 5, Ui.AMBER, false); k += 18; Ui.box(g, k - 1, y - 1, 18, 18, Ui.DARK, Ui.AMBER); item(g, out(r), k, y); g.drawString(font, Component.translatable("block.starwrought.alloy_fuser"), x - 1, y + 19, Ui.DIM, false);
    }
    private void making(GuiGraphics g, Making m, int x, int y) {
        int k = x; for (var i : m.in()) { Ui.slot(g, k, y); item(g, turn(i.getItems()), k, y); k += 19; } for (var f : m.liquids()) { liquid(g, f.getFluids().length == 0 ? FluidStack.EMPTY : f.getFluids()[0], k, y); k += 19; } if (m.hammer()) { Ui.slot(g, k, y); item(g, new ItemStack(Reg.HAMMER.get()), k, y); k += 19; }
        g.drawString(font, "=>", k + 2, y + 5, Ui.AMBER, false); k += 18; for (ItemStack s : List.of(m.result(), m.extra())) if (!s.isEmpty()) { Ui.box(g, k - 1, y - 1, 18, 18, Ui.DARK, Ui.AMBER); item(g, s, k, y); k += 20; } for (FluidStack f : List.of(m.pours(), m.also())) if (!f.isEmpty()) { liquid(g, f, k, y); k += 20; }
        var t = Ui.tr("jei." + m.kind().id); if (m.kind() == Making.Kind.CRUSHER) t.append(", ").append(Ui.tr("jei.turns", m.time())); else if (m.kind() != Making.Kind.BENCH) t.append(", ").append(Ui.tr("jei.seconds", m.time() / 20)); g.drawString(font, t, x - 1, y + 19, Ui.DIM, false);
    }
    private void liquid(GuiGraphics g, FluidStack f, int x, int y) { Ui.slot(g, x, y); if (f.isEmpty()) return; Ui.liquid(g, f, x, y, 16, 16); spots.add(new Spot(x, y, 16, new ItemStack(f.getFluid().getBucket()), List.of(f.getHoverName(), Component.literal(String.format(Locale.ROOT, "%,d mB", f.getAmount())).withColor(Ui.AMBER)))); }

    @Override public void tick() { super.tick(); Others.tick(); }

    // ---- hands
    @Override public boolean mouseClicked(double mx, double my, int b) {
        if (books.size() > 1) for (int n = 0; n < books.size(); n++) if (Ui.in(mx, my, x0 - 22, y0 + TOP + n * 25, 22, 22)) { for (int c = 0; c < chapters().size(); c++) if (chapters().get(c).book == n) { search.setValue(""); go(c, 0, true); scroll = 0; return true; } }
        for (int n = 0, own = now().book; n < books.get(own).tabs.size(); n++) if (Ui.in(mx, my, x0 + 8 + n * 21, y0 + 19, 20, 19)) { for (int c = 0; c < chapters().size(); c++) if (chapters().get(c).tab == n && chapters().get(c).book == own) { search.setValue(""); go(c, 0, true); scroll = 0; return true; } }
        List<Integer> l = list(); for (int r = scroll; r < Math.min(l.size(), scroll + ROWS); r++) if (Ui.in(mx, my, x0 + 6, y0 + TOP + (r - scroll) * ROW, NAV - 9, ROW)) { go(l.get(r), 0, true); return true; }
        int x = x0 + NAV + 9, cy = y0 + H - 16; if (hit(mx, my, x + CW / 2 - 40, cy)) { turn(-1); return true; } if (hit(mx, my, x + CW / 2 + 30, cy)) { turn(1); return true; }
        if (pages.get(page).more.has("layers")) { int n = Others.tall(pages.get(page).more("layers")) + 1, d = hit(mx, my, x + 6, layerY) ? -1 : hit(mx, my, x + 110, layerY) ? 1 : 0; if (d != 0) { layers = Math.floorMod(layers + d, n); return true; } }
        if (jei != null && b < 2) for (Spot s : spots) if (!s.stack.isEmpty() && Ui.in(mx, my, s.x, s.y, s.w, 16)) { jei.accept(s.stack, b == 0); return true; }
        boolean typed = super.mouseClicked(mx, my, b); if (!typed) { search.setFocused(false); setFocused(null); } return typed;
    }
    @Override public boolean mouseDragged(double mx, double my, int b, double dx, double dy) {
        if (!pages.get(page).turns() || mx < x0 + NAV) return super.mouseDragged(mx, my, b, dx, dy); turned = true; yaw += (float) dx * 1.5f; pitch = Math.clamp(pitch + (float) dy, -10, 80); return true;
    }
    @Override public boolean mouseScrolled(double mx, double my, double sx, double sy) { if (sy == 0) return false; int d = (int) -Math.signum(sy); if (mx < x0 + NAV) scroll = Math.clamp(scroll + d, 0, Math.max(0, list().size() - ROWS)); else turn(d); return true; }
    @Override public boolean keyPressed(int k, int scan, int mod) {
        if (!search.isFocused()) { if (minecraft.options.keyInventory.matches(k, scan)) { onClose(); return true; } if (k == 262 || k == 263) { turn(k == 262 ? 1 : -1); return true; } }
        return super.keyPressed(k, scan, mod);
    }

    // ---- for the tour
    static String about(String block) { int c = chapter, p = page; String is = open(ResourceLocation.parse(block)) ? chapters().get(chapter).id : "none"; chapter = c; page = p; return is; }
    static int book(int c) { return chapters().get(c).book; } void layer(int n) { layers = n; }
    static int count(int c) { return pages(chapters().get(c)).size(); }
    /** pages that don't fit and recipes that are missing */
    static void check(BiConsumer<String, Object[]> log) {
        GuideScreen s = new GuideScreen(); s.init(Minecraft.getInstance(), 640, 360); int bad = 0, n = 0; GuiGraphics g = new GuiGraphics(Minecraft.getInstance(), Minecraft.getInstance().renderBuffers().bufferSource());
        for (int c = 0; c < chapters().size(); c++) { s.go(c, 0, false); for (String m : s.now().make) if (tall(m) == 0) { bad++; log.accept("GUIDE no recipe {} in {}", new Object[]{m, s.now().id}); }
            for (int p = 0; p < s.pages.size(); p++) { s.page = p; s.spots.clear(); n++; int h = s.draw(g, s.pages.get(p), 0, 0), wide = s.spots.stream().mapToInt(q -> q.x + 16).max().orElse(0); if (h > ROOM || wide > CW + 1) { bad++; log.accept("GUIDE too big: {} page {}: {} tall, {} wide", new Object[]{s.now().id, p + 1, h, wide}); } } }
        log.accept("GUIDE {} books, {} chapters, {} pages, {} problems", new Object[]{books.size(), chapters().size(), n, bad}); chapter = page = scroll = 0;
    }
}
