package com.daworld.ironstar.client;

import com.daworld.ironstar.IronStar;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.fluids.FluidStack;

/** the look every IronStar window shares: riveted steel with an amber edge */
final class Ui {
    static final int BACK = 0xFF1E252B, PLATE = 0xFF2A333B, DARK = 0xFF11161A, EDGE = 0xFF62727F, AMBER = 0xFFF2A33A, TEXT = 0xFFEDE7D8, DIM = 0xFF93A0AA, GREEN = 0xFF7CE08A, RED = 0xFFFF7460;

    static void box(GuiGraphics g, int x, int y, int w, int h, int fill, int edge) { g.fill(x, y, x + w, y + h, edge); g.fill(x + 1, y + 1, x + w - 1, y + h - 1, fill); }
    static void window(GuiGraphics g, int x, int y, int w, int h) {
        g.fill(x, y, x + w, y + h, 0xFF0B0E11); box(g, x + 1, y + 1, w - 2, h - 2, BACK, EDGE);
        g.fillGradient(x + 2, y + 2, x + w - 2, y + 16, PLATE, BACK);
        g.enableScissor(x + 2, y + 15, x + w - 2, y + 17);
        for (int k = -4; k < w; k += 8) { g.fill(x + k, y + 15, x + k + 4, y + 16, AMBER); g.fill(x + k - 1, y + 16, x + k + 3, y + 17, AMBER); }
        g.disableScissor();
        for (int[] c : new int[][]{{4, 4}, {w - 6, 4}, {4, h - 6}, {w - 6, h - 6}}) { g.fill(x + c[0], y + c[1], x + c[0] + 2, y + c[1] + 2, EDGE); g.fill(x + c[0], y + c[1], x + c[0] + 1, y + c[1] + 1, 0xFFB4C2CC); }
    }
    static void slot(GuiGraphics g, int x, int y) { box(g, x - 1, y - 1, 18, 18, DARK, 0xFF3E4A54); }
    static void slots(GuiGraphics g, int x, int y, Iterable<Slot> all) { for (Slot s : all) slot(g, x + s.x, y + s.y); }

    /** a tank with marks at every bucket */
    static void tank(GuiGraphics g, int x, int y, int w, int h, FluidStack f, int cap) {
        box(g, x, y, w, h, DARK, EDGE);
        if (!f.isEmpty()) liquid(g, f, x + 1, y + h - 1 - Math.max(1, (h - 2) * f.getAmount() / cap), w - 2, Math.max(1, (h - 2) * f.getAmount() / cap));
        int step = 1000; while (cap / step > 64) step *= cap / step > 640 ? 10 : 2;                // big tanks get a coarser scale
        for (int k = step; k < cap; k += step) { int ly = y + h - 1 - (h - 2) * k / cap; g.fill(x + 1, ly, x + (k % (4 * step) == 0 ? w - 1 : 5), ly + 1, 0x90000000); }
    }
    static void liquid(GuiGraphics g, FluidStack f, int x, int y, int w, int h) {
        var ext = IClientFluidTypeExtensions.of(f.getFluid()); TextureAtlasSprite s = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(ext.getStillTexture(f)); int c = ext.getTintColor(f);
        RenderSystem.enableBlend(); g.enableScissor(x, y, x + w, y + h);
        for (int yy = y + h - 16; yy > y - 16; yy -= 16) for (int xx = x; xx < x + w; xx += 16) g.blit(xx, yy, 0, 16, 16, s, (c >> 16 & 255) / 255f, (c >> 8 & 255) / 255f, (c & 255) / 255f, 1);
        g.disableScissor();
    }
    /** a charge bar with a mark at every quarter */
    static void power(GuiGraphics g, int x, int y, int w, int h, int n, int cap) {
        box(g, x, y, w, h, DARK, EDGE); int k = (int) ((h - 2L) * n / Math.max(1, cap)); if (n > 0) g.fillGradient(x + 1, y + h - 1 - Math.max(1, k), x + w - 1, y + h - 1, 0xFFFFD27A, 0xFFD8781E);
        for (int q = 1; q < 4; q++) g.fill(x + 1, y + h * q / 4, x + w - 1, y + h * q / 4 + 1, 0x90000000);
    }
    static void click(float pitch) { Minecraft.getInstance().getSoundManager().play(net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK, pitch)); }
    /** the redstone button: 0 a signal stops it, 1 it only runs with one, 2 it doesn't care */
    static void mode(GuiGraphics g, int x, int y, int m, boolean over) { box(g, x, y, 16, 16, DARK, over ? 0xFFFFFFFF : m == 2 ? 0xFF3E4A54 : 0xFFB03A2A); g.renderItem(new net.minecraft.world.item.ItemStack(m == 0 ? net.minecraft.world.item.Items.REDSTONE_TORCH : m == 1 ? net.minecraft.world.item.Items.REDSTONE : net.minecraft.world.item.Items.GUNPOWDER), x, y); }
    static void bolt(GuiGraphics g, int x, int y, int c) { int[][] w = {{6, 4}, {5, 4}, {4, 4}, {3, 4}, {2, 8}, {2, 7}, {5, 3}, {4, 3}, {3, 3}, {3, 2}, {2, 2}}; for (int k = 0; k < w.length; k++) g.fill(x + w[k][0], y + k, x + w[k][0] + w[k][1], y + k + 1, c); }
    static boolean in(double mx, double my, int x, int y, int w, int h) { return mx >= x && mx < x + w && my >= y && my < y + h; }
    static net.minecraft.network.chat.MutableComponent tr(String k, Object... a) { return net.minecraft.network.chat.Component.translatable(IronStar.MODID + "." + k, a); }
    // ---- the catalyst's place in every giant's window
    static final int VIOLET = 0xFFB48CFF;
    static void catalyst(GuiGraphics g, int x, int y, Slot s, com.daworld.ironstar.machine.GiantBE be, int left) {
        x += s.x; y += s.y; box(g, x - 1, y - 1, 18, 18, DARK, VIOLET); var now = be.active(); if (!s.hasItem() && left > 0 && !now.isEmpty()) { g.renderFakeItem(now, x, y); g.pose().pushPose(); g.pose().translate(0, 0, 160); g.fill(x, y, x + 16, y + 16, 0x801E252B); g.pose().popPose(); }
        else if (!s.hasItem()) for (int[] q : new int[][]{{7, 2, 2, 12}, {2, 7, 12, 2}, {6, 5, 4, 6}, {5, 6, 6, 4}}) g.fill(x + q[0], y + q[1], x + q[0] + q[2], y + q[1] + q[3], 0xFF4A3F66);
        if (left > 0) g.fill(x, y + 17, x + Math.max(1, 16 * left / 1000), y + 18, VIOLET);
    }
    /** what it can find and how likely that is; true when the mouse is on it */
    static boolean catalystTip(GuiGraphics g, net.minecraft.client.gui.Font font, int x, int y, int mx, int my, Slot s, com.daworld.ironstar.machine.GiantBE be, int left, String giant) {
        if (!in(mx, my, x + s.x - 1, y + s.y - 1, 18, 19)) return false; java.util.List<net.minecraft.network.chat.Component> l = new java.util.ArrayList<>(); var st = s.hasItem() ? s.getItem() : be.active(); var c = com.daworld.ironstar.machine.Catalyst.of(st);
        l.add(tr("catalyst").withColor(VIOLET)); if (left > 0 && !be.active().isEmpty()) l.add(tr("catalyst.left", be.active().getHoverName(), Math.max(1, (left * 10 + 999) / 1000)).withColor(GREEN)); if (c == null) { l.add(tr("catalyst.what").withColor(TEXT)); l.add(tr("catalyst.ten").withColor(DIM)); }
        else { l.add(tr("catalyst.finds", st.getHoverName()).withColor(AMBER)); for (var f : c.in(giant)) l.add(net.minecraft.network.chat.Component.literal(" ").append(new net.minecraft.world.item.ItemStack(f.item()).getHoverName()).append(net.minecraft.network.chat.Component.literal("  " + odds(f.each())).withColor(AMBER)).withColor(TEXT)); l.add(tr("catalyst.ten").withColor(DIM)); }
        g.renderTooltip(font, l.stream().flatMap(t -> font.split(t, 210).stream()).toList(), mx, my); return true;
    }
    private static String odds(float n) { return n >= 1 ? String.format(java.util.Locale.ROOT, "x%.1f", n).replace(".0", "") : n >= .095f ? Math.round(n * 100) + "%" : String.format(java.util.Locale.ROOT, "%.1f%%", n * 100).replace(".0%", "%"); }
}
