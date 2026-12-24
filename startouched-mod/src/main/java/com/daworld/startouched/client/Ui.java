package com.daworld.startouched.client;

import com.daworld.startouched.StarTouched;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;

/** the windows of the ship: dark shell with stars in it, edged in bone and in light */
final class Ui {
    static final int BACK = 0xF20C0918, DARK = 0xFF070410, SHELL = 0xFF1B1530, EDGE = 0xFF4A3E74, BONE = 0xFFCFC6E2, TEXT = 0xFFE9E2F6, DIM = 0xFF948BB0, CYAN = 0xFF3CFFD6, PINK = 0xFFFF50D6, OFF = 0xFF5A5274;
    static void box(GuiGraphics g, int x, int y, int w, int h, int fill, int edge) { g.fill(x + 1, y, x + w - 1, y + h, edge); g.fill(x, y + 1, x + w, y + h - 1, edge); g.fill(x + 1, y + 1, x + w - 1, y + h - 1, fill); }
    static void window(GuiGraphics g, int x, int y, int w, int h, int light) {
        double t = Shimmer.time(); box(g, x - 1, y - 1, w + 2, h + 2, DARK, DARK); box(g, x, y, w, h, BACK, EDGE); g.fillGradient(x + 1, y + 1, x + w - 1, y + h / 3, 0x60000000 | light & 0xFFFFFF & 0x7F7F7F, 0);
        for (int k = 0; k < 46; k++) { double u = k * .6180339 % 1, v = (k * .7548776 + t * .006 * (1 + k % 3)) % 1; int a = (int) (70 + 60 * Math.sin(t * 1.3 + k * 1.7)); g.fill(x + 3 + (int) (u * (w - 6)), y + 3 + (int) (v * (h - 6)), x + 4 + (int) (u * (w - 6)), y + 4 + (int) (v * (h - 6)), a << 24 | (k % 5 == 0 ? 0x3CFFD6 : 0xC8BEF0)); }
        for (int k = 0; k < 4; k++) { boolean r = k % 2 == 1, d = k > 1; for (int i = 0; i < 3; i++) { int cx = r ? x + w - 1 + i - 1 : x - i + 1, cy = d ? y + h - 1 + i - 1 : y - i + 1, l = 16 - i * 5; g.fill(r ? cx - l + 1 : cx, cy, r ? cx + 1 : cx + l, cy + 1, i == 2 ? 0xFF000000 | light : BONE); g.fill(cx, d ? cy - l + 1 : cy, cx + 1, d ? cy + 1 : cy + l, i == 2 ? 0xFF000000 | light : BONE); } }
    }
    static void line(GuiGraphics g, int x, int y, int w, int light) { for (int k = 0; k < w; k++) { double a = Math.sin(Math.PI * k / w); g.fill(x + k, y, x + k + 1, y + 1, (int) (a * (150 + 80 * Math.sin(Shimmer.time() * 2 - k * .06))) << 24 | light & 0xFFFFFF); } }
    static void button(GuiGraphics g, int x, int y, int w, int h, Component t, boolean can, boolean over, int light) { box(g, x, y, w, h, can ? over ? 0xFF000000 | Shimmer.mix(0x1B1530, light, .3) : SHELL : DARK, can ? 0xFF000000 | (over ? Shimmer.mix(light, 0xFFFFFF, .5) : light) : EDGE); var f = Minecraft.getInstance().font; g.drawString(f, t, x + (w - f.width(t)) / 2, y + (h - 7) / 2, can ? TEXT : OFF, false); }
    static boolean in(double mx, double my, int x, int y, int w, int h) { return mx >= x && mx < x + w && my >= y && my < y + h; }
    static void click() { Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.AMETHYST_BLOCK_CHIME, .8f)); }
    static Component tr(String k, Object... a) { return StarTouched.tr(k, a); }
}
