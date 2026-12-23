package com.daworld.ironstar.client;

import com.daworld.ironstar.Reg;
import com.daworld.ironstar.IronStar;
import com.daworld.ironstar.net.Net;
import com.daworld.ironstar.world.Flags;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.*;
import java.util.function.Supplier;

/** The scanners' map: the ground from above, five or nine chunks across, with the chunks that hold what you look for lit up. The last scan stays when you close it. */
public class ScannerScreen extends Screen {
    static final int W = 296, H = 208, MX = 10, MY = 24, RX = 184;
    private static int N = 5, CELL = 32, REACH = 2, RES = 16; private static BlockPos station; private static com.daworld.ironstar.item.ScannerItem with;
    record Preset(String id, Supplier<ItemStack> icon) { }
    static List<Preset> presets() { return station != null ? STATION : with != null && with.wide() ? WIDE : PRESETS; }
    static final List<Preset> PRESETS = List.of(new Preset("seep", () -> new ItemStack(Reg.SEEP.bucket().get())), new Preset("oil", () -> new ItemStack(Reg.STONE.get("tarstone"))), new Preset("lava", () -> new ItemStack(Items.LAVA_BUCKET)),
            new Preset("coal", () -> new ItemStack(Items.COAL)), new Preset("copper", () -> new ItemStack(Items.RAW_COPPER)), new Preset("iron", () -> new ItemStack(Items.RAW_IRON)), new Preset("gold", () -> new ItemStack(Items.RAW_GOLD)));
    static final List<Preset> WIDE = new ArrayList<>(PRESETS);
    static { WIDE.add(new Preset("gas", () -> new ItemStack(Reg.GAS.bucket().get()))); WIDE.add(new Preset("pressium", () -> new ItemStack(Reg.PRESSIUM_ORE.get()))); WIDE.add(new Preset("redstone", () -> new ItemStack(Items.REDSTONE))); WIDE.add(new Preset("lapis", () -> new ItemStack(Items.LAPIS_LAZULI))); WIDE.add(new Preset("diamond", () -> new ItemStack(Items.DIAMOND))); WIDE.add(new Preset("duskium", () -> new ItemStack(com.daworld.ironstar.Reg3.DUSKIUM_ORE.get()))); }
    static final List<Preset> STATION = new ArrayList<>(WIDE);
    static { STATION.add(new Preset("offshore", () -> new ItemStack(Reg.CRUDE.bucket().get()))); STATION.add(new Preset("debris", () -> new ItemStack(Items.ANCIENT_DEBRIS))); }
    private static final int[] SHADE = {0x700B0E11, 0xA82F6FB0, 0xB02FB56A, 0xB8F0C62E, 0xC8FF5A1E};
    private static final ResourceLocation MAP = IronStar.rl("scanner_map");

    // ---- what the last scan said
    private static String target = ""; private static ItemStack picked = ItemStack.EMPTY; private static ChunkPos mid; private static ResourceLocation where;
    private static final Map<ChunkPos, Net.Heard> HEARD = new HashMap<>(); private static final Map<ChunkPos, Long> WHEN = new HashMap<>();
    private static List<Flags.Flag> flags = List.of(); private static Component trouble = Component.empty();

    private DynamicTexture map; private ChunkPos drawn; private boolean plain; private int left, top;
    public ScannerScreen() { super(station != null ? Component.translatable("block.ironstar.survey_station") : with.getDescription()); }
    public static void open(com.daworld.ironstar.item.ScannerItem s) { if (s != with || station != null) { station = null; with = s; REACH = s.reach; N = REACH * 2 + 1; CELL = 160 / N; RES = 16; mid = null; target = ""; } Minecraft.getInstance().setScreen(new ScannerScreen()); }
    /** the Survey Station's map: always round the station, however far away its owner stands */
    public static void station(com.daworld.ironstar.machine.StationBE s) { if (!s.getBlockPos().equals(station) || REACH != s.reach()) { station = s.getBlockPos(); REACH = s.reach(); N = REACH * 2 + 1; CELL = Math.max(3, 165 / N); RES = 4; mid = null; target = ""; HEARD.clear(); WHEN.clear(); } Minecraft.getInstance().setScreen(new ScannerScreen()); }
    public static void began(Net.Began m) { mid = new ChunkPos(m.x(), m.z()); HEARD.clear(); WHEN.clear(); flags = m.flags(); trouble = m.ok() ? Component.empty() : m.why(); where = Minecraft.getInstance().level.dimension().location(); }
    public static void heard(Net.Heard m) { ChunkPos c = new ChunkPos(m.x(), m.z()); HEARD.put(c, m); WHEN.put(c, System.currentTimeMillis()); }

    @Override protected void init() {
        left = (width - W) / 2; top = (height - H) / 2;
        if (station != null) { if (mid == null) { mid = new ChunkPos(station); where = minecraft.level.dimension().location(); flags = List.of(); } }
        else if (mid == null || !minecraft.level.dimension().location().equals(where) || mid.getChessboardDistance(minecraft.player.chunkPosition()) > 4) { mid = minecraft.player.chunkPosition(); where = minecraft.level.dimension().location(); HEARD.clear(); WHEN.clear(); flags = List.of(); }
    }
    @Override public boolean isPauseScreen() { return false; }
    @Override public void removed() { if (map != null) { minecraft.getTextureManager().release(MAP); map = null; } }

    /** the ground as a map would show it, from the chunks this client has */
    private void draw() {
        plain = !HEARD.isEmpty();                                              // in greys under a scan, so that its colours read the same over water and grass
        if (map == null) { map = new DynamicTexture(N * RES, N * RES, false); minecraft.getTextureManager().register(MAP, map); }
        NativeImage im = map.getPixels(); var l = minecraft.level; BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int x = 0; x < N * RES; x++) {
            int before = Integer.MIN_VALUE;
            for (int z = -1; z < N * RES; z++) {
                int wx = (mid.x - REACH) * 16 + x * 16 / RES, wz = (mid.z - REACH) * 16 + z * 16 / RES; if (!l.hasChunk(wx >> 4, wz >> 4)) { if (z >= 0) im.setPixelRGBA(x, z, 0xFF1A1512); before = Integer.MIN_VALUE; continue; }
                int y = l.getHeight(Heightmap.Types.WORLD_SURFACE, wx, wz) - 1; var s = l.getBlockState(p.set(wx, y, wz)); MapColor c = s.getMapColor(l, p);
                for (int k = 0; c == MapColor.NONE && k < 24 && p.getY() > l.getMinBuildHeight(); k++) { p.move(0, -1, 0); s = l.getBlockState(p); c = s.getMapColor(l, p); }
                if (z >= 0) im.setPixelRGBA(x, z, c == MapColor.NONE ? 0xFF1A1512 : c.calculateRGBColor(before == Integer.MIN_VALUE || y == before ? MapColor.Brightness.NORMAL : y > before ? MapColor.Brightness.HIGH : MapColor.Brightness.LOW));
                before = y;
            }
        }
        if (plain) for (int x = 0; x < N * RES; x++) for (int z = 0; z < N * RES; z++) { int c = im.getPixelRGBA(x, z), v = ((c & 255) * 3 + (c >> 8 & 255) * 5 + (c >> 16 & 255) * 2) / 10; im.setPixelRGBA(x, z, 0xFF000000 | v * 0x010101); }
        map.upload(); drawn = mid;
    }

    private void ask(String t, ItemStack icon) {
        if (station != null ? !HEARD.isEmpty() && HEARD.size() < N * N : minecraft.player.getCooldowns().isOnCooldown(with)) return;                  // still listening
        HEARD.clear(); WHEN.clear(); target = t; picked = icon.copyWithCount(1); trouble = Component.empty(); PacketDistributor.sendToServer(station != null ? new Net.Survey(station, t) : new Net.Scan(t));
        minecraft.getSoundManager().play(net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK, 1.4f));
    }
    private List<ItemStack> carried() {
        List<ItemStack> l = new ArrayList<>(); Set<Item> seen = new HashSet<>();
        for (ItemStack s : minecraft.player.getInventory().items) if (!s.isEmpty() && seen.add(s.getItem())) l.add(s); return low() > 0 && l.size() > 30 ? l.subList(0, 30) : l;
    }
    private int[] at(int k, int cols) { return new int[]{left + RX + k % cols * 17, k / cols * 17}; }
    private int low() { return presets().size() > 12 ? 17 : 0; }
    private Component name(String t) { return t.startsWith("item/") ? picked.getHoverName() : Ui.tr("target." + t); }

    @Override public boolean mouseClicked(double mx, double my, int b) {
        for (int k = 0; k < presets().size(); k++) { int[] a = at(k, 6); if (Ui.in(mx, my, a[0], top + 36 + a[1], 16, 16)) { ask(presets().get(k).id, presets().get(k).icon.get()); return true; } }
        List<ItemStack> l = carried();
        for (int k = 0; k < l.size(); k++) { int[] a = at(k, 6); if (Ui.in(mx, my, a[0], top + 86 + low() + a[1], 16, 16)) { ask("item/" + BuiltInRegistries.ITEM.getKey(l.get(k).getItem()), l.get(k)); return true; } }
        return super.mouseClicked(mx, my, b);
    }
    @Override public boolean keyPressed(int k, int sc, int mod) { if (minecraft.options.keyInventory.matches(k, sc)) { onClose(); return true; } return super.keyPressed(k, sc, mod); }

    @Override public void renderBackground(GuiGraphics g, int mx, int my, float pt) { super.renderBackground(g, mx, my, pt); Ui.window(g, left, top, W, H); }
    @Override public void render(GuiGraphics g, int mx, int my, float pt) {
        super.render(g, mx, my, pt);
        if (!mid.equals(drawn) || plain == HEARD.isEmpty() || minecraft.level.getGameTime() % (station != null ? 400 : 40) == 0 && map != null) draw();
        Component tip = null; List<Component> tips = new ArrayList<>();
        g.drawString(font, title, left + 8, top + 5, Ui.AMBER, false);
        int x0 = left + MX, y0 = top + MY; Ui.box(g, x0 - 2, y0 - 2, N * CELL + 4, N * CELL + 4, Ui.DARK, Ui.EDGE);
        g.blit(MAP, x0, y0, N * CELL, N * CELL, 0, 0, N * RES, N * RES, N * RES, N * RES);
        long now = System.currentTimeMillis();
        for (int cx = 0; cx < N; cx++) for (int cz = 0; cz < N; cz++) {
            ChunkPos c = new ChunkPos(mid.x - REACH + cx, mid.z - REACH + cz); int x = x0 + cx * CELL, y = y0 + cz * CELL; Net.Heard h = HEARD.get(c); boolean over = Ui.in(mx, my, x, y, CELL, CELL);
            if (h != null) {
                float age = Math.min(1, (now - WHEN.get(c)) / 250f);
                if (h.rich() < 0) for (int k = 0; k < CELL * 2; k += 6) for (int i = Math.max(0, k - CELL + 1); i <= Math.min(CELL - 1, k); i++) g.fill(x + i, y + k - i, x + i + 1, y + k - i + 1, 0x90000000);
                else { int s = SHADE[h.rich()]; g.fill(x, y, x + CELL, y + CELL, (int) ((s >>> 24) * age) << 24 | s & 0xFFFFFF); if (h.rich() > 0 && CELL > 8) for (int k = 0; k < h.rich(); k++) { int in = CELL > 20 ? 3 : 1; g.fill(x + in + k * 4, y + CELL - in - 3, x + in + 3 + k * 4, y + CELL - in, 0xFFFFFFFF); }; }
                if (age < 1) g.renderOutline(x, y, CELL, CELL, (int) (255 * (1 - age)) << 24 | 0xFFFFFF);
            }
            if (CELL > 8) { g.fill(x, y, x + CELL, y + 1, 0x40000000); g.fill(x, y, x + 1, y + CELL, 0x40000000); }
            if (over) {
                g.renderOutline(x, y, CELL, CELL, Ui.AMBER); tips.add(Ui.tr("scan.chunk", c.getMinBlockX(), c.getMinBlockZ()).withColor(Ui.DIM));
                if (h != null) { tips.add(Ui.tr("scan.rich." + h.rich()).withColor(h.rich() > 0 ? Ui.GREEN : Ui.DIM)); if (h.rich() > 0) tips.add(Ui.tr("scan.depth", h.depth())); if (h.size() > 0) tips.add(Ui.tr("scan.size", String.format("%,d", h.size())).withColor(Ui.AMBER)); }
            }
        }
        // the Survey Station points out the best spot
        if (station != null && HEARD.size() == N * N) HEARD.values().stream().filter(h -> h.rich() > 0).max(java.util.Comparator.<Net.Heard>comparingInt(Net.Heard::rich).thenComparingInt(Net.Heard::size)).ifPresent(h -> { int x = x0 + (h.x() - mid.x + REACH) * CELL, y = y0 + (h.z() - mid.z + REACH) * CELL; g.renderOutline(x - 2, y - 2, CELL + 4, CELL + 4, 0xFFFFFFFF); g.renderOutline(x - 3, y - 3, CELL + 6, CELL + 6, Ui.AMBER); });
        for (Flags.Flag f : flags) {
            int x = x0 + (f.at().getX() - (mid.x - REACH) * 16) * CELL / 16, y = y0 + (f.at().getZ() - (mid.z - REACH) * 16) * CELL / 16; g.fill(x, y - 9, x + 1, y + 1, 0xFF2A2018); g.fill(x + 1, y - 9, x + 7, y - 4, 0xFFFF8A2A); g.fill(x + 1, y - 7, x + 7, y - 6, 0xFFFFFFFF);
            if (Ui.in(mx, my, x - 2, y - 10, 10, 12)) tips.add(Component.literal(f.name()).withColor(Ui.AMBER));
        }
        int px = x0 + (int) ((minecraft.player.getX() - (mid.x - REACH) * 16) * CELL / 16), py = y0 + (int) ((minecraft.player.getZ() - (mid.z - REACH) * 16) * CELL / 16);
        if (Ui.in(px, py, x0, y0, N * CELL, N * CELL)) { g.fill(px - 2, py - 2, px + 3, py + 3, 0xFF000000); g.fill(px - 1, py - 1, px + 2, py + 2, 0xFFFFFFFF); }
        g.drawCenteredString(font, "N", x0 + N * CELL / 2, y0 + 1, 0xFFFFFFFF);

        g.drawString(font, Ui.tr("scan.pick"), left + RX, top + 24, Ui.TEXT, false);
        for (int k = 0; k < presets().size(); k++) { int[] a = at(k, 6); int y = top + 36 + a[1]; Preset p = presets().get(k); boolean o = Ui.in(mx, my, a[0], y, 16, 16); Ui.box(g, a[0] - 1, y - 1, 18, 18, Ui.DARK, p.id.equals(target) ? Ui.AMBER : o ? 0xFFFFFFFF : 0xFF3E4A54); g.renderItem(p.icon.get(), a[0], y); if (o) tip = Ui.tr("target." + p.id); }
        g.drawString(font, Ui.tr("scan.carried"), left + RX, top + 75 + low(), Ui.TEXT, false);
        List<ItemStack> l = carried();
        for (int k = 0; k < l.size(); k++) { int[] a = at(k, 6); int y = top + 86 + low() + a[1]; ItemStack s = l.get(k); boolean o = Ui.in(mx, my, a[0], y, 16, 16); Ui.box(g, a[0] - 1, y - 1, 18, 18, Ui.DARK, target.equals("item/" + BuiltInRegistries.ITEM.getKey(s.getItem())) ? Ui.AMBER : o ? 0xFFFFFFFF : 0xFF3E4A54); g.renderItem(s, a[0], y); if (o) tip = s.getHoverName(); }

        Component say = !trouble.getString().isEmpty() ? trouble : target.isEmpty() ? Ui.tr("scan.start") : HEARD.size() < N * N ? Ui.tr("scan.busy", name(target))  : HEARD.values().stream().anyMatch(h -> h.rich() > 0) ? Ui.tr("scan.done", name(target)) : Ui.tr("scan.none", name(target));
        g.drawString(font, font.substrByWidth(say, W - 20).getString(), left + 10, top + H - 14, trouble.getString().isEmpty() ? Ui.TEXT : Ui.RED, false);
        if (tip != null) g.renderTooltip(font, tip, mx, my); else if (!tips.isEmpty()) g.renderComponentTooltip(font, tips, mx, my);
    }
}
