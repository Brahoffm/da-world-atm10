package com.daworld.starwrought.client;

import com.daworld.starwrought.Starwrought;
import com.daworld.starwrought.Reg;
import com.daworld.starwrought.recipe.ForgeRecipe;
import com.daworld.starwrought.recipe.MakeRecipe;
import com.daworld.starwrought.machine.MachineBlock;
import com.daworld.starwrought.machine.MultiBE;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;

/** The Machine Guide. Chapters on the left; on the right their text, a machine that can be turned and taken apart layer by layer, and how to craft the parts. */
public final class GuideScreen extends Screen {
    /** One chapter. Its text is starwrought.guide.(id).1, .2 and so on, one page each. A new machine needs one more line here. */
    record Chapter(String id, ItemLike icon, MachineBlock machine, int texts, ItemStack[] shown, String... crafts) { }
    private static List<Chapter> chapters;
    /** the list on the left, top to bottom: a chapter's number, or minus the stage for the heading above its chapters */
    private static List<Integer> rows;
    private static final int[] STAGE = {MachineScreen.AMBER, 0xFF5AE4FF, 0xFFC886FF};
    private static void stage(int n, Chapter... c) { rows.add(-n); for (Chapter x : c) { rows.add(chapters.size()); chapters.add(x); } }
    private static int stageOf(int c) { int n = 1; for (int r : rows) { if (r < 0) n = -r; else if (r == c) break; } return n; }
    static List<Chapter> chapters() {
        if (chapters == null) {
            chapters = new ArrayList<>(); rows = new ArrayList<>();
            stage(1,
                    new Chapter("start", Reg.GUIDE, null, 2, none(), "star_sieve", "star_alloy", "sun_crystal", "stardust_block"),
                    new Chapter("star_sieve", Reg.SIEVE, Reg.SIEVE.get(), 1, some(Items.COBBLESTONE), "star_sieve"),
                    new Chapter("solar_kiln", Reg.KILN, Reg.KILN.get(), 1, none(), "solar_kiln", "sun_crystal"),
                    new Chapter("compressed", Reg.COMPRESSED.get("iron").get(0), null, 1, none(), "compressed_iron_1", "compressed_iron_2", "compressed_stardust_1"),
                    new Chapter("multiblocks", Reg.CASING, null, 2, none(), "copper_casing", "copper_frame", "copper_lamp", "copper_vent", "copper_pillar", "dome_glass", "rune_hatch"),
                    new Chapter("sides", Reg.HATCH, null, 2, none(), "rune_hatch"),
                    new Chapter("meteor_drill", Reg.DRILL, Reg.DRILL.get(), 1, none(), "meteor_drill"),
                    new Chapter("biodome", Reg.DOME, Reg.DOME.get(), 1, some(Items.WHEAT_SEEDS, Items.OAK_SAPLING, Items.CARROT, Items.CHERRY_SAPLING), "biodome"),
                    new Chapter("runes", Reg.SPEED, null, 1, none(), "speed_rune", "thrift_rune", "fortune_rune"));
            stage(2,
                    new Chapter("stellar", Reg.STELLAR, null, 1, none(), "fusing/stellar_alloy", "fusing/rune_circuit", "fusing/star_core", "stellar_casing"),
                    new Chapter("alloy_fuser", Reg.FUSER, Reg.FUSER.get(), 1, some(Items.GOLD_INGOT, Items.DIAMOND, Reg.ALLOY), "alloy_fuser", "fusing/stellar_alloy"),
                    new Chapter("star_cell", Reg.CELL, Reg.CELL.get(), 1, none(), "star_cell", "star_glass"),
                    new Chapter("salvage_beacon", Reg.SALVAGE, Reg.SALVAGE.get(), 1, none(), "salvage_beacon", "sky_crystal"),
                    new Chapter("star_foundry", Reg.FOUNDRY, Reg.FOUNDRY.get(), 1, none(), "star_foundry", "stellar_pillar"));
            stage(3,
                    new Chapter("beyond", Reg.VOID_ALLOY, null, 1, none(), "fusing/void_alloy", "void_casing"),
                    new Chapter("void_collector", Reg.COLLECTOR, Reg.COLLECTOR.get(), 1, none(), "void_collector", "void_crystal"),
                    new Chapter("singularity_press", Reg.PRESS, Reg.PRESS.get(), 1, some(Items.IRON_BLOCK), "singularity_press"),
                    new Chapter("soul_lantern", Reg.LANTERN, Reg.LANTERN.get(), 1, none(), "soul_lantern"),
                    new Chapter("singularities", Reg.KINDS.get(com.daworld.starwrought.singularity.Kind.LIGHT).get(2), null, 3, none(), "forging/black_hole_singularity", "forging/black_hole_singularity_1", "forging/cosmic_black_hole"),
                    new Chapter("rift_extractor", Reg.RIFT, Reg.RIFT.get(), 1, some(Reg.HEART), "rift_extractor", "void_pillar"),
                    new Chapter("star_forge", Reg.FORGE, Reg.FORGE.get(), 1, pattern(), "star_forge"),
                    new Chapter("hollow_reactor", Reg.REACTOR, Reg.REACTOR.get(), 1, some(Reg.MATTER_ITEM), "hollow_reactor"),
                    new Chapter("cosmic", Reg.BLADE, null, 1, none(), "forging/starfall_blade", "forging/worldbreaker", "forging/cosmic_helmet", "forging/cosmic_chestplate", "forging/cosmic_leggings", "forging/cosmic_boots"),
                    new Chapter("wonders", Reg.COSMIC_HOLE, null, 4, none(), "forging/endless_cell", "forging/endless_drum", "forging/boundless_crate", "forging/timeless_rune", "forging/perfect_singularity", "forging/voidwalker_crown", "forging/the_unmaker", "forging/horizon_key"));
            // the Hollow Void mod's ingot, when it is there: its recipe is in that mod
            var ingot = net.minecraft.core.registries.BuiltInRegistries.ITEM.getOptional(net.minecraft.resources.ResourceLocation.parse("dwquests:void_ingot"));
            if (ingot.isPresent()) { rows.add(chapters.size()); chapters.add(new Chapter("void_ingot", ingot.get(), null, 1, none(), "dwquests:forging/void_ingot")); }
        }
        return chapters;
    }
    /** the blade's pattern, laid out on the forge */
    private static ItemStack[] pattern() {
        ItemStack[] out = none(); var h = Minecraft.getInstance().level.getRecipeManager().byKey(Starwrought.rl("forging/starfall_blade")).orElse(null);
        if (h != null && h.value() instanceof ForgeRecipe f) { out = new ItemStack[81]; for (int k = 0; k < 81; k++) { ItemStack[] i = f.at(k).getItems(); out[k] = i.length > 0 ? i[0] : ItemStack.EMPTY; } }
        return out;
    }
    private static ItemStack[] none() { return new ItemStack[0]; }
    private static ItemStack[] some(ItemLike... i) { return java.util.Arrays.stream(i).map(ItemStack::new).toArray(ItemStack[]::new); }

    /** set by the JEI plugin when JEI is there: opens an item's recipes (true) or uses (false) */
    public static BiConsumer<ItemStack, Boolean> jei;
    static final int W = 324, H = 208, NAV = 96, PER = 2, ROWS = 9;
    private static int chapter, page, top;                              // the book opens where it was closed
    private float yaw = -30, pitch = 25; private boolean turned; private int layers, x0, y0;
    private record Spot(int x, int y, ItemStack stack) { }
    private final List<Spot> spots = new ArrayList<>();

    GuideScreen() { super(Component.translatable("item.starwrought.machine_guide")); }
    public static void open() { Minecraft.getInstance().setScreen(new GuideScreen()); }
    static void open(int c, int p) { chapter = c; page = p; show(); open(); }
    static void open(String id, int p) { for (int i = 0; i < chapters().size(); i++) if (chapters().get(i).id.equals(id)) open(i, p); }
    /** scrolls the list so the open chapter is in it */
    private static void show() { chapters(); int r = rows.indexOf(chapter); top = Math.clamp(top, Math.max(0, r - ROWS + 1), rows.get(r - 1) < 0 ? r - 1 : r); }
    /** the crafts on each page: two to a page, but a Star Forge pattern needs one for itself */
    private List<List<String>> crafts() {
        List<List<String>> out = new ArrayList<>(); List<String> now = new ArrayList<>();
        for (String c : now().crafts) {
            boolean big = c.contains("forging/");
            if (!now.isEmpty() && (big || now.size() >= PER)) { out.add(now); now = new ArrayList<>(); }
            now.add(c); if (big) { out.add(now); now = new ArrayList<>(); }
        }
        if (!now.isEmpty()) out.add(now);
        return out;
    }
    @Override protected void init() { x0 = (width - W) / 2; y0 = (height - H) / 2; }
    @Override public boolean isPauseScreen() { return false; }

    private Chapter now() { return chapters().get(chapter); }
    private boolean multi() { return now().machine != null && Scene.model(now().machine) instanceof MultiBE; }
    private int craftsFrom() { return now().texts + (multi() ? 1 : 0); }
    private int pages() { return craftsFrom() + crafts().size(); }
    private void go(int c, int p) { chapter = c; page = Math.floorMod(p, pages()); layers = 0; turned = false; pitch = 25; minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 1)); }

    @Override public void renderBackground(GuiGraphics g, int mx, int my, float pt) {
        super.renderBackground(g, mx, my, pt);
        MachineScreen.frame(g, x0, y0, W, H, MachineScreen.DARK, MachineScreen.COPPER);
        RenderSystem.enableBlend(); g.setColor(1, .82f, .7f, .5f); g.blit(MachineScreen.NEBULA, x0 + 2, y0 + 2, 0, 0, W - 4, H - 4, 512, 256); g.setColor(1, 1, 1, 1);
        g.fill(x0 + NAV, y0 + 4, x0 + NAV + 1, y0 + H - 4, 0xFF7A4A2A);
        for (int[] c : new int[][]{{0, 0}, {W - 5, 0}, {0, H - 5}, {W - 5, H - 5}}) { g.fill(x0 + c[0], y0 + c[1], x0 + c[0] + 5, y0 + c[1] + 5, MachineScreen.COPPER); g.fill(x0 + c[0] + 1, y0 + c[1] + 1, x0 + c[0] + 4, y0 + c[1] + 4, MachineScreen.AMBER); }
    }
    @Override public void render(GuiGraphics g, int mx, int my, float pt) {
        super.render(g, mx, my, pt);
        spots.clear();
        List<Chapter> all = chapters();
        for (int r = top; r < Math.min(rows.size(), top + ROWS); r++) {
            int i = rows.get(r), y = y0 + 8 + (r - top) * 21;
            if (i < 0) { int c = STAGE[-i - 1]; g.drawString(font, Component.translatable("starwrought.guide.stage." + -i), x0 + 7, y + 6, c); g.fill(x0 + 6, y + 17, x0 + NAV - 6, y + 18, c); continue; }
            boolean on = i == chapter, over = mx >= x0 + 4 && mx < x0 + NAV - 2 && my >= y && my < y + 20;
            if (on || over) g.fill(x0 + 4, y, x0 + NAV - 2, y + 20, on ? 0x60D67E40 : 0x30FFFFFF);
            g.renderItem(new ItemStack(all.get(i).icon), x0 + 6, y + 2);
            var line = font.split(Component.translatable("starwrought.guide." + all.get(i).id), NAV - 28);
            for (int l = 0; l < Math.min(2, line.size()); l++) g.drawString(font, line.get(l), x0 + 25, y + (line.size() > 1 ? 1 : 6) + l * 9, on ? MachineScreen.AMBER : MachineScreen.TEXT);
        }
        int track = ROWS * 21 - 2, bar = track * ROWS / rows.size(), off = (track - bar) * top / Math.max(1, rows.size() - ROWS);
        g.fill(x0 + NAV - 1, y0 + 8, x0 + NAV + 2, y0 + 8 + track, 0xFF0A0C1C); g.fill(x0 + NAV - 1, y0 + 8 + off, x0 + NAV + 2, y0 + 8 + off + bar, MachineScreen.AMBER);
        Chapter c = now(); int x = x0 + NAV + 10, y = y0 + 9, w = W - NAV - 20;
        g.drawString(font, Component.translatable("starwrought.guide." + c.id), x, y, STAGE[stageOf(chapter) - 1]); g.fill(x, y + 11, x + w, y + 12, STAGE[stageOf(chapter) - 1]);
        Component part = Component.translatable("starwrought.guide.stage." + stageOf(chapter)); g.drawString(font, part, x + w - font.width(part), y, MachineScreen.DIM);
        if (page < c.texts) {
            int ty = y + 18;
            if (c.machine != null) { Scene.draw(g, c.machine, x, y + 14, w, 82, angle(), pitch, 0, c.shown); ty = y + 100; }
            for (var line : font.split(Component.translatable("starwrought.guide." + c.id + "." + (page + 1)), w)) { g.drawString(font, line, x, ty, MachineScreen.TEXT); ty += 10; }
        } else if (page < craftsFrom()) structure(g, x, y + 16, w);
        else { List<String> l = crafts().get(Math.min(page - craftsFrom(), crafts().size() - 1)); for (int k = 0; k < l.size(); k++) craft(g, l.get(k), x + 14, y + 20 + k * 76); }
        // page turner
        String n = page + 1 + " / " + pages(); int cy = y0 + H - 15; g.drawString(font, n, x + (w - font.width(n)) / 2, cy, MachineScreen.DIM);
        arrow(g, "<", x + w / 2 - 34, cy, mx, my); arrow(g, ">", x + w / 2 + 26, cy, mx, my);
        for (Spot s : spots) if (mx >= s.x && mx < s.x + 16 && my >= s.y && my < s.y + 16) {
            List<Component> tip = new ArrayList<>(getTooltipFromItem(minecraft, s.stack)); if (jei != null) tip.add(Component.translatable("starwrought.guide.jei").withColor(0x9AA0BC));
            g.renderComponentTooltip(font, tip, mx, my);
        }
    }
    private float angle() { return turned ? yaw : Scene.spin(); }
    private void arrow(GuiGraphics g, String s, int x, int y, int mx, int my) { boolean over = mx >= x - 4 && mx < x + 11 && my >= y - 4 && my < y + 12; MachineScreen.frame(g, x - 4, y - 3, 14, 13, over ? 0xFF3A2A28 : 0xFF0A0C1C, MachineScreen.COPPER); g.drawString(font, s, x, y, MachineScreen.AMBER); }
    private void item(GuiGraphics g, ItemStack s, int x, int y) { if (s.isEmpty()) return; g.renderItem(s, x, y); g.renderItemDecorations(font, s, x, y); spots.add(new Spot(x, y, s)); }

    /** the machine, whole or up to one layer, with what that takes */
    private void structure(GuiGraphics g, int x, int y, int w) {
        MachineBlock b = now().machine; MultiBE m = (MultiBE) Scene.model(b); int tall = Scene.height(b);
        Scene.draw(g, b, x, y, 126, 138, angle(), pitch, layers, now().shown);
        String s = layers == 0 ? Component.translatable("starwrought.guide.whole").getString() : Component.translatable("starwrought.guide.layer", layers, tall).getString();
        g.drawString(font, s, x + 63 - font.width(s) / 2, y + 144, MachineScreen.TEXT);
        arrow(g, "<", x + 8, y + 144, -1, -1); arrow(g, ">", x + 114, y + 144, -1, -1);
        Map<Block, Integer> need = new LinkedHashMap<>(); need.put(b, layers < 2 ? 1 : 0);
        for (MultiBE.Part q : m.parts()) if (q.what() != '.' && (layers == 0 || q.pos().getY() == layers - 1)) need.merge(q.block(), 1, Integer::sum);
        int ty = y; g.drawString(font, Component.translatable(layers == 0 ? "starwrought.guide.needs" : "starwrought.guide.needs_layer"), x + 134, ty, MachineScreen.DIM); ty += 12;
        for (var e : need.entrySet()) { if (e.getValue() == 0) continue; item(g, new ItemStack(e.getKey()), x + 134, ty); g.drawString(font, "x" + e.getValue(), x + 154, ty + 5, MachineScreen.TEXT); ty += 18; }
    }
    private void craft(GuiGraphics g, String id, int x, int y) {
        var rm = minecraft.level.getRecipeManager(); var at = id.contains(":") ? net.minecraft.resources.ResourceLocation.parse(id) : Starwrought.rl(id); var r = rm.byKey(at).or(() -> rm.byKey(at.withSuffix("_alone"))).orElse(null);
        if (r == null) return;
        if (r.value() instanceof ForgeRecipe f) { forge(g, f, x - 14, y - 3); return; }
        if (r.value() instanceof MakeRecipe m) { fuse(g, m, x, y); return; }
        if (!(r.value() instanceof CraftingRecipe c)) return;
        ItemStack out = c.getResultItem(minecraft.level.registryAccess()); g.drawString(font, out.getHoverName(), x, y, MachineScreen.TEXT); y += 12;
        var in = c.getIngredients(); int cols = c instanceof ShapedRecipe s ? s.getWidth() : 3; long tick = net.minecraft.Util.getMillis() / 1200;
        for (int k = 0; k < 9; k++) MachineScreen.frame(g, x + k % 3 * 18, y + k / 3 * 18, 18, 18, 0xC00A0C1C, 0xFF8A5A3A);
        for (int k = 0; k < in.size(); k++) { Ingredient i = in.get(k); ItemStack[] st = i.getItems(); if (st.length > 0) item(g, st[(int) (tick % st.length)], x + k % cols * 18 + 1, y + k / cols * 18 + 1); }
        g.drawString(font, "=>", x + 64, y + 23, MachineScreen.AMBER); MachineScreen.frame(g, x + 84, y + 14, 26, 26, 0xC00A0C1C, MachineScreen.AMBER); item(g, out, x + 89, y + 19);
    }

    private void fuse(GuiGraphics g, MakeRecipe m, int x, int y) {
        ItemStack out = m.out(); g.drawString(font, out.getHoverName(), x, y, MachineScreen.TEXT); y += 12; long tick = net.minecraft.Util.getMillis() / 1200;
        for (int k = 0; k < 3; k++) { MachineScreen.frame(g, x + k * 18, y + 18, 18, 18, 0xC00A0C1C, 0xFF6A6A8A); if (k < m.in().size()) { var p = m.in().get(k); ItemStack[] st = p.item().getItems(); if (st.length > 0) item(g, st[(int) (tick % st.length)].copyWithCount(p.n()), x + k * 18 + 1, y + 19); } }
        g.drawString(font, "=>", x + 64, y + 23, MachineScreen.AMBER); MachineScreen.frame(g, x + 84, y + 14, 26, 26, 0xC00A0C1C, 0xFF5AE4FF); item(g, out, x + 89, y + 19);
        g.drawString(font, Component.translatable("block.starwrought.alloy_fuser"), x, y + 42, MachineScreen.DIM);
    }
    /** a whole 9 by 9 pattern, a little smaller than life */
    private void forge(GuiGraphics g, ForgeRecipe f, int x, int y) {
        ItemStack out = f.result(); g.drawString(font, out.getHoverName(), x, y, MachineScreen.TEXT); y += 12; long tick = net.minecraft.Util.getMillis() / 1200; int s = 16;
        for (int k = 0; k < 81; k++) {
            int sx = x + k % 9 * s, sy = y + k / 9 * s; MachineScreen.frame(g, sx, sy, s, s, 0xC00A0C1C, 0xFF4A3470); ItemStack[] st = f.at(k).getItems();
            if (st.length > 0) { ItemStack i = st[(int) (tick % st.length)]; g.pose().pushPose(); g.pose().translate(sx + 1, sy + 1, 0); g.pose().scale(.875f, .875f, 1); g.renderItem(i, 0, 0); g.pose().popPose(); spots.add(new Spot(sx, sy, i)); }
        }
        g.drawString(font, "=>", x + 150, y + 68, MachineScreen.AMBER); MachineScreen.frame(g, x + 166, y + 59, 26, 26, 0xC00A0C1C, 0xFFC886FF); item(g, out, x + 171, y + 64);
    }
    @Override public boolean mouseClicked(double mx, double my, int b) {
        int x = x0 + NAV + 10, w = W - NAV - 20, cy = y0 + H - 15;
        if (mx >= x0 + 4 && mx < x0 + NAV - 2) for (int i = 0; i < ROWS && top + i < rows.size(); i++) if (rows.get(top + i) >= 0 && my >= y0 + 8 + i * 21 && my < y0 + 28 + i * 21) { go(rows.get(top + i), 0); return true; }
        if (hit(mx, my, x + w / 2 - 34, cy)) { go(chapter, page - 1); return true; }
        if (hit(mx, my, x + w / 2 + 26, cy)) { go(chapter, page + 1); return true; }
        if (multi() && page == now().texts) {
            int n = Scene.height(now().machine) + 1, ly = y0 + 25 + 144;
            if (hit(mx, my, x + 8, ly)) { layers = Math.floorMod(layers - 1, n); return true; }
            if (hit(mx, my, x + 114, ly)) { layers = Math.floorMod(layers + 1, n); return true; }
        }
        if (jei != null && b < 2) for (Spot s : spots) if (mx >= s.x && mx < s.x + 16 && my >= s.y && my < s.y + 16) { jei.accept(s.stack, b == 0); return true; }
        return super.mouseClicked(mx, my, b);
    }
    private static boolean hit(double mx, double my, int x, int y) { return mx >= x - 4 && mx < x + 10 && my >= y - 3 && my < y + 10; }
    @Override public boolean mouseDragged(double mx, double my, int b, double dx, double dy) {
        if (now().machine == null || mx < x0 + NAV) return super.mouseDragged(mx, my, b, dx, dy);
        if (!turned) { yaw = Scene.spin(); turned = true; }
        yaw += (float) dx * 1.5f; pitch = Math.clamp(pitch + (float) dy, -10, 80); return true;
    }
    @Override public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        if (sy != 0 && mx < x0 + NAV) top = Math.clamp(top - (int) (Math.signum(sy) * Math.max(1, Math.round(Math.abs(sy)))), 0, Math.max(0, rows.size() - ROWS)); else if (sy != 0) go(chapter, page - (int) Math.signum(sy));
        return true;
    }
    @Override public boolean keyPressed(int k, int scan, int mod) {
        if (minecraft.options.keyInventory.matches(k, scan)) { onClose(); return true; }
        return super.keyPressed(k, scan, mod);
    }
    void layer(int l) { layers = l; }
}
