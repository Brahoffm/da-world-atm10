package com.daworld.ironstar.client;

import com.daworld.ironstar.net.Net;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

/** What a core sample brought up: a drawn core on the left, exact numbers on the right. */
public class CoreScreen extends Screen {
    static final int W = 250, H = 204, ROW = 20, ROWS = 8;
    private final Net.Core core; private int left, top, from;
    CoreScreen(Net.Core c) { super(Component.translatable("item.ironstar.core_sampler")); core = c; }
    public static void open(Net.Core c) { Minecraft.getInstance().setScreen(new CoreScreen(c)); }
    @Override protected void init() { left = (width - W) / 2; top = (height - H) / 2; }
    @Override public boolean isPauseScreen() { return false; }
    @Override public boolean mouseScrolled(double mx, double my, double dx, double dy) { from = Mth.clamp(from - (int) Math.signum(dy), 0, Math.max(0, core.lines().size() - ROWS)); return true; }
    @Override public boolean keyPressed(int k, int sc, int mod) { if (minecraft.options.keyInventory.matches(k, sc)) { onClose(); return true; } return super.keyPressed(k, sc, mod); }
    @Override public void renderBackground(GuiGraphics g, int mx, int my, float pt) { super.renderBackground(g, mx, my, pt); Ui.window(g, left, top, W, H); }
    @Override public void render(GuiGraphics g, int mx, int my, float pt) {
        super.render(g, mx, my, pt);
        g.drawString(font, title, left + 8, top + 5, Ui.AMBER, false);
        Component at = Ui.tr("scan.chunk", core.x() * 16, core.z() * 16); g.drawString(font, at, left + W - 8 - font.width(at), top + 5, Ui.DIM, false);
        // the core: height up the side, a band for the ore under the mouse
        int x = left + 12, y = top + 26, h = 164, lo = minecraft.level.getMinBuildHeight(), hi = Math.min(minecraft.level.getMaxBuildHeight(), 192); int over = -1;
        for (int k = 0; k < ROWS && k + from < core.lines().size(); k++) if (Ui.in(mx, my, left + 58, top + 24 + k * ROW, W - 66, ROW)) over = k + from;
        Ui.box(g, x - 1, y - 1, 20, h + 2, Ui.DARK, Ui.EDGE);
        for (int k = 0; k < h; k++) { int wy = hi - (hi - lo) * k / h, n = (wy * 7919 ^ k * 31) & 7; int c = wy > 60 ? 0xFF6E5A40 : wy > 0 ? 0xFF7A7A7A : 0xFF4A4A50; g.fill(x, y + k, x + 18, y + k + 1, c + n * 0x010101); }
        g.fillGradient(x, y, x + 5, y + h, 0x50FFFFFF, 0x20FFFFFF); g.fill(x + 13, y, x + 18, y + h, 0x50000000);
        for (int wy = lo; wy <= hi; wy += 64) { int yy = y + h * (hi - wy) / (hi - lo); g.fill(x + 19, yy, x + 22, yy + 1, Ui.EDGE); g.drawString(font, String.valueOf(wy), x + 23, Math.max(y, yy - 4), Ui.DIM, false); }
        if (over >= 0) { Net.Line n = core.lines().get(over); int a = y + h * (hi - Math.min(hi, n.high())) / (hi - lo), b = y + h * (hi - n.low()) / (hi - lo); g.fill(x - 1, a, x + 19, Math.max(a + 2, b), 0xB0F2A33A); }
        if (core.lines().isEmpty()) { g.drawWordWrap(font, Ui.tr("core.none"), left + 62, top + 40, W - 74, Ui.TEXT); return; }
        for (int k = 0; k < ROWS && k + from < core.lines().size(); k++) {
            Net.Line n = core.lines().get(k + from); int yy = top + 24 + k * ROW; Ui.box(g, left + 58, yy, W - 66, ROW - 2, k + from == over ? 0xFF38444E : Ui.PLATE, k + from == over ? Ui.AMBER : 0xFF3E4A54);
            g.renderItem(n.icon(), left + 60, yy + 1); String c = String.format("%,d", n.count()); int room = W - 12 - font.width(c) - 79 - 5; g.drawString(font, font.width(n.name()) <= room ? n.name().getString() : font.substrByWidth(n.name(), room - font.width("...")).getString() + "...", left + 79, yy + 5, Ui.TEXT, false);
            g.drawString(font, c, left + W - 12 - font.width(c), yy + 5, Ui.GREEN, false);
        }
        Component foot = over >= 0 ? Ui.tr("core.depth", core.lines().get(over).low(), core.lines().get(over).high()) : core.lines().size() > ROWS ? Ui.tr("core.scroll", from + 1, Math.min(core.lines().size(), from + ROWS), core.lines().size()) : Ui.tr("core.hover");
        g.drawString(font, foot, left + 60, top + H - 14, Ui.DIM, false);
    }
}
