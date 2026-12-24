package com.daworld.hollowvoid.client;

import com.daworld.hollowvoid.HollowVoid;
import com.daworld.hollowvoid.ModRegistry;
import com.daworld.hollowvoid.merchant.MerchantData;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.level.ItemLike;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/** The Hollow Void Guide, laid out like the Starwrought Guide: chapters on the left in the order you meet them, and on the right their text, who it is about, and recipes. */
public final class HollowGuideScreen extends Screen {
    /** One chapter. Its text is dwquests.guide.(id).1, .2 and so on. who: shown above the first page, its height in blocks in tall, and how far its middle is above the middle of its hitbox in up. */
    record Chapter(int stage, String id, ItemLike icon, int texts, Supplier<? extends EntityType<? extends LivingEntity>> who, float tall, float up, Craft... crafts) { }
    /** a recipe of ours, and how wide its pattern is; old: the crafting table's, used without Starwrought */
    record Craft(String forge, int wide, String old) { }
    private static final boolean FORGE = MerchantData.STARWROUGHT;
    private static final Craft INGOT = new Craft("forging/void_ingot", 5, "void_ingot");
    /** the page with his wares, after the text of this chapter */
    private static final String WARES = "wares";
    private static List<Chapter> chapters;
    /** the list on the left: a chapter's number, or minus the stage for the heading above its chapters */
    private static final List<Integer> rows = new ArrayList<>();
    static List<Chapter> chapters() {
        if (chapters == null) {
            chapters = List.of(
                    new Chapter(1, "start", ModRegistry.HOLLOW_GUIDE, 2, null, 0, 0),
                    new Chapter(1, "merchant", Items.ENDER_EYE, 1, ModRegistry.HOLLOW_MERCHANT, 2.9f, .1f),
                    new Chapter(1, "sigils", ModRegistry.HOLLOW_MARK, 1, null, 0, 0),
                    new Chapter(1, WARES, Items.CHEST, 1, null, 0, 0),
                    new Chapter(2, "rift", Items.CRYING_OBSIDIAN, 2, null, 0, 0),
                    new Chapter(2, "unmade", Items.ENDER_PEARL, 2, ModRegistry.UNMADE_CORE, 21, 0),
                    new Chapter(2, "devourer", Items.DRAGON_HEAD, 2, ModRegistry.DEVOURER, 9, 0),
                    new Chapter(2, "echo", Items.ECHO_SHARD, 2, ModRegistry.ECHO, 6.4f, .7f),
                    new Chapter(2, "calls", ModRegistry.CALLS.get(com.daworld.hollowvoid.rift.HollowRift.Boss.UNMADE), 2, null, 0, 0),
                    new Chapter(3, "voidrend", Items.ENCHANTED_BOOK, 2, null, 0, 0),
                    new Chapter(3, "metal", ModRegistry.VOID_INGOT, 1, null, 0, 0, INGOT));
            int stage = 0; for (int i = 0; i < chapters.size(); i++) { if (chapters.get(i).stage != stage) rows.add(-(stage = chapters.get(i).stage)); rows.add(i); }
        }
        return chapters;
    }

    static final int W = 340, H = 208, NAV = 104, ROWS = 9;
    private static final int TEXT = 0xFFDCD2EB, DIM = 0xFF968CAA;
    private static final int[] STAGE = {MerchantScreen.GOLD_L, MerchantScreen.GLOW, 0xFFFF8CD2};
    private static int chapter, page, top;                              // the book opens where it was closed
    private final long opened = net.minecraft.Util.getMillis();
    private LivingEntity shown; private int shownFor = -1;
    int x0, y0;
    private record Spot(int x, int y, ItemStack stack) { }
    private final List<Spot> spots = new ArrayList<>();

    HollowGuideScreen() { super(Component.translatable("item.dwquests.hollow_guide")); }
    public static void open() { Minecraft.getInstance().setScreen(new HollowGuideScreen()); }
    /** for the dev pictures: that page */
    static void open(int c, int p) { chapters(); chapter = c; page = p; int r = rows.indexOf(c); top = Math.clamp(top, Math.max(0, r - ROWS + 1), rows.get(r - 1) < 0 ? r - 1 : r); open(); }
    static int pages(int c) { Chapter h = chapters().get(c); return h.texts + (h.id.equals(WARES) ? 1 : 0) + h.crafts.length; }

    private Chapter now() { return chapters().get(chapter); }
    @Override protected void init() { x0 = (width - W) / 2; y0 = (height - H) / 2; }
    @Override public boolean isPauseScreen() { return false; }
    @Override public void tick() { if (shown != null) shown.tickCount++; }
    private float time() { return (net.minecraft.Util.getMillis() - opened) / 50f; }
    private void go(int c, int p) { chapter = c; page = Math.floorMod(p, pages(c)); minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 0.8f)); }

    @Override public void renderBackground(GuiGraphics g, int mx, int my, float pt) {
        super.renderBackground(g, mx, my, pt);
        g.fill(x0, y0, x0 + W, y0 + H, MerchantScreen.VOID);
        RenderSystem.enableBlend(); int u = (int) (time() * 0.3f) % 512, w = Math.min(W, 512 - u);
        g.setColor(.6f, .6f, .6f, 1); g.blit(MerchantScreen.NEBULA, x0, y0, w, H, u, 0, w, H, 512, 256); if (w < W) g.blit(MerchantScreen.NEBULA, x0 + w, y0, W - w, H, 0, 0, W - w, H, 512, 256); g.setColor(1, 1, 1, 1);
        g.renderOutline(x0, y0, W, H, MerchantScreen.GOLD_D); g.renderOutline(x0 + 1, y0 + 1, W - 2, H - 2, MerchantScreen.GOLD);
        g.fill(x0 + NAV, y0 + 6, x0 + NAV + 1, y0 + H - 6, MerchantScreen.PURP);
        for (int cx : new int[]{x0, x0 + W - 1}) for (int cy : new int[]{y0, y0 + H - 1}) { g.fill(cx - 3, cy - 1, cx + 4, cy + 2, MerchantScreen.VIOL); g.fill(cx - 1, cy - 3, cx + 2, cy + 4, MerchantScreen.VIOL); g.fill(cx - 1, cy - 1, cx + 2, cy + 2, MerchantScreen.WHITE); }
    }

    @Override public void render(GuiGraphics g, int mx, int my, float pt) {
        super.render(g, mx, my, pt);
        spots.clear();
        List<Chapter> all = chapters();
        for (int r = top; r < Math.min(rows.size(), top + ROWS); r++) {
            int i = rows.get(r), y = y0 + 9 + (r - top) * 21;
            if (i < 0) { int c = STAGE[-i - 1]; g.drawString(font, Component.translatable("dwquests.guide.stage." + -i), x0 + 8, y + 6, c); g.fill(x0 + 7, y + 17, x0 + NAV - 8, y + 18, c); continue; }
            boolean on = i == chapter, over = mx >= x0 + 5 && mx < x0 + NAV - 4 && my >= y && my < y + 20;
            if (on || over) g.fill(x0 + 5, y, x0 + NAV - 4, y + 20, on ? 0x70783CC8 : 0x30FFFFFF);
            g.renderItem(new ItemStack(all.get(i).icon), x0 + 7, y + 2);
            var line = font.split(name(all.get(i)), NAV - 34);
            for (int l = 0; l < Math.min(2, line.size()); l++) g.drawString(font, line.get(l), x0 + 26, y + (line.size() > 1 ? 1 : 6) + l * 9, on ? MerchantScreen.GOLD_L : TEXT);
        }
        int track = ROWS * 21 - 2, bar = track * ROWS / rows.size(), off = (track - bar) * top / Math.max(1, rows.size() - ROWS);
        g.fill(x0 + NAV - 1, y0 + 9, x0 + NAV + 2, y0 + 9 + track, 0xFF120A1E); g.fill(x0 + NAV - 1, y0 + 9 + off, x0 + NAV + 2, y0 + 9 + off + bar, MerchantScreen.VIOL);

        Chapter c = now(); int x = x0 + NAV + 11, y = y0 + 10, w = W - NAV - 22, col = STAGE[c.stage - 1];
        g.drawString(font, name(c), x, y, col); g.fill(x, y + 11, x + w, y + 12, col);
        Component part = Component.translatable("dwquests.guide.stage." + c.stage); g.drawString(font, part, x + w - font.width(part), y, DIM);
        int k = page - c.texts;
        if (k < 0) {
            int ty = y + 18;
            if (page == 0 && c.who != null) { portrait(g, c, x, y + 15, w, 84, mx, my); ty = y + 104; }
            for (var line : font.split(text(c), w)) { g.drawString(font, line, x, ty, TEXT); ty += 10; }
        } else if (c.id.equals(WARES)) wares(g, x, y + 18, w);
        else craft(g, c.crafts[k], x, y + 17, w);

        String n = page + 1 + " / " + pages(chapter); int cy = y0 + H - 16; g.drawString(font, n, x + (w - font.width(n)) / 2, cy, DIM);
        arrow(g, "<", x + w / 2 - 34, cy, mx, my); arrow(g, ">", x + w / 2 + 26, cy, mx, my);
        for (Spot s : spots) if (mx >= s.x && mx < s.x + 16 && my >= s.y && my < s.y + 16) g.renderTooltip(font, s.stack, mx, my);
    }
    private Component name(Chapter c) { return Component.translatable("dwquests.guide." + c.id); }
    /** without Starwrought the metal is made the old way, and its first page says so */
    private Component text(Chapter c) { return Component.translatable("dwquests.guide." + c.id + "." + (page + 1) + (!FORGE && page == 0 && c.crafts.length > 0 ? ".table" : "")); }

    private void portrait(GuiGraphics g, Chapter c, int x, int y, int w, int h, int mx, int my) {
        MerchantScreen.panel(g, x, y, x + w - 1, y + h, 0xFF08050E, MerchantScreen.PURP);
        float t = time();
        for (int k = 0; k < 110; k++) {                       // a slow swirl behind them
            float r = (k * 0.9f + t * 0.5f) % 99, a = k * 2.4f + t * 0.04f + r * 0.05f, px = x + w / 2f + net.minecraft.util.Mth.cos(a) * r, py = y + h / 2f + net.minecraft.util.Mth.sin(a) * r * .42f;
            if (px > x + 1 && px < x + w - 2 && py > y + 2 && py < y + h - 1) MerchantScreen.dot(g, px, py, MerchantScreen.dim(0xFF8C50DC, 1 - r / 100));
        }
        if (shownFor != chapter) { shownFor = chapter; shown = c.who.get().create(minecraft.level); if (shown instanceof com.daworld.hollowvoid.rift.unmade.UnmadeCore u) u.pose(); if (shown instanceof com.daworld.hollowvoid.rift.devourer.Devourer d) d.pose(); }
        if (shown != null) InventoryScreen.renderEntityInInventoryFollowsMouse(g, x + 2, y + 2, x + w - 3, y + h - 1, Math.max(3, (int) ((h - 6) / c.tall)), c.up, mx, my, shown);
    }

    /** what he sells, from the same list his window uses */
    private void wares(GuiGraphics g, int x, int y, int w) {
        int step = Math.min(18, 156 / MerchantData.SHOP.size());
        for (var s : MerchantData.SHOP) {
            ItemStack i = com.daworld.hollowvoid.merchant.MerchantShop.wareIcon(s.id()); g.renderItem(i, x, y);
            String cost = s.id().equals("voidrend") ? "20 / 35 / 50" : String.valueOf(s.cost()), name = s.id().equals("voidrend") ? "Voidrend I-III" : s.name();
            g.drawString(font, font.plainSubstrByWidth(name, w - 34 - font.width(cost)), x + 20, y + 4, TEXT); g.drawString(font, cost, x + w - 11 - font.width(cost), y + 4, MerchantScreen.GOLD_L); MerchantScreen.sigilPip(g, x + w - 9, y + 4);
            y += step;
        }
    }

    private void craft(GuiGraphics g, Craft c, int x, int y, int w) {
        var rm = minecraft.level.getRecipeManager(); var at = ResourceLocation.fromNamespaceAndPath(HollowVoid.MODID, FORGE ? c.forge : c.old); var r = rm.byKey(at).or(() -> rm.byKey(at.withSuffix("_alone"))).orElse(null);
        if (r == null) return;
        int wide = r.value() instanceof ShapedRecipe s ? s.getWidth() : c.wide; var in = r.value().getIngredients(); int high = in.size() / wide;
        ItemStack out = r.value().getResultItem(minecraft.level.registryAccess()); g.drawString(font, out.getHoverName(), x, y, TEXT);
        Component where = FORGE ? Component.translatable("block.starwrought.star_forge") : Component.translatable("block.minecraft.crafting_table"); g.drawString(font, where, x + w - font.width(where), y, DIM);
        int gx = x + 8, gy = y + 16; long tick = net.minecraft.Util.getMillis() / 1200;
        for (int k = 0; k < in.size(); k++) {
            int sx = gx + k % wide * 20, sy = gy + k / wide * 20; Ingredient i = in.get(k); ItemStack[] st = i.getItems();
            MerchantScreen.panel(g, sx, sy, sx + 18, sy + 18, 0xE0100A1A, st.length > 0 ? MerchantScreen.PURP : 0xFF241638);
            if (st.length > 0) { ItemStack s = st[(int) (tick % st.length)]; g.renderItem(s, sx + 1, sy + 1); spots.add(new Spot(sx + 1, sy + 1, s)); }
        }
        int ax = gx + wide * 20 + 8, ay = gy + high * 10; g.drawString(font, "=>", ax, ay - 5, MerchantScreen.GOLD_L); MerchantScreen.panel(g, ax + 18, ay - 14, ax + 44, ay + 12, 0xE0100A1A, MerchantScreen.GOLD); g.renderItem(out, ax + 23, ay - 9); spots.add(new Spot(ax + 23, ay - 9, out));
    }

    private void arrow(GuiGraphics g, String s, int x, int y, int mx, int my) { MerchantScreen.panel(g, x - 5, y - 4, x + 9, y + 9, hit(mx, my, x, y) ? 0xFF2C1842 : 0xFF120A1E, MerchantScreen.GOLD); g.drawString(font, s, x, y, MerchantScreen.GOLD_L); }
    private static boolean hit(double mx, double my, int x, int y) { return mx >= x - 5 && mx < x + 10 && my >= y - 4 && my < y + 10; }
    @Override public boolean mouseClicked(double mx, double my, int b) {
        int x = x0 + NAV + 11, w = W - NAV - 22, cy = y0 + H - 16;
        if (mx >= x0 + 5 && mx < x0 + NAV - 4) for (int i = 0; i < ROWS && top + i < rows.size(); i++) if (rows.get(top + i) >= 0 && my >= y0 + 9 + i * 21 && my < y0 + 29 + i * 21) { go(rows.get(top + i), 0); return true; }
        if (hit(mx, my, x + w / 2 - 34, cy)) { go(chapter, page - 1); return true; }
        if (hit(mx, my, x + w / 2 + 26, cy)) { go(chapter, page + 1); return true; }
        return super.mouseClicked(mx, my, b);
    }
    @Override public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        if (sy == 0) return false;
        if (mx < x0 + NAV) top = Math.clamp(top - (int) (Math.signum(sy) * Math.max(1, Math.round(Math.abs(sy)))), 0, Math.max(0, rows.size() - ROWS));
        else go(chapter, page - (int) Math.signum(sy));
        return true;
    }
}
