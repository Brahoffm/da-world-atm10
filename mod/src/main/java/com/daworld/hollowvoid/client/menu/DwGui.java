package com.daworld.hollowvoid.client.menu;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** The Event Horizon look shared by the menu and the Esc screen: night navy, ice blue and gold (tools/dw_menus_mock.py). */
public final class DwGui {
    public static final int NIGHT = 0xFF080C1C, NAVY = 0xFF0E162E, NAVY2 = 0xFF162244, NAVY3 = 0xFF243460,
            ICE = 0xFF96C4F5, ICEL = 0xFFDEEEFF, ICED = 0xFF466496,
            GOLD = 0xFFD6A846, GOLD_D = 0xFF78561E, GOLD_L = 0xFFFAD778,
            WHITE = 0xFFFFFFFF, GRAY = 0xFFA0AABE, DIM = 0xFF646E87, RED = 0xFFFF5F5F, GREEN = 0xFF78F096, VIOL = 0xFFBE8CFF, PINK = 0xFFFFAAE6;

    static final float[][] STARS = new float[220][3];
    static { Random r = new Random(7); for (float[] s : STARS) { s[0] = r.nextFloat(); s[1] = r.nextFloat(); s[2] = r.nextFloat(); } }

    static Font font() { return Minecraft.getInstance().font; }
    static void click() { Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1f)); }

    static int mix(int a, int b, float k) {
        int r = (int) Mth.lerp(k, a >> 16 & 255, b >> 16 & 255), gg = (int) Mth.lerp(k, a >> 8 & 255, b >> 8 & 255), bb = (int) Mth.lerp(k, a & 255, b & 255);
        return 0xFF000000 | r << 16 | gg << 8 | bb;
    }

    static void text(GuiGraphics g, String s, int x, int y, int c) { g.drawString(font(), s, x, y, c, true); }
    static void flat(GuiGraphics g, String s, int x, int y, int c) { g.drawString(font(), s, x, y, c, false); }
    static int tw(String s) { return font().width(s); }

    /** the window: shadow, star field, triple gold/ice border and gold corner studs */
    static void window(GuiGraphics g, int x0, int y0, int x1, int y1, float t) {
        g.fill(x0 + 2, y0 + 2, x1 + 3, y1 + 3, 0xC0000000);
        g.fillGradient(x0, y0, x1 + 1, y1 + 1, NIGHT, NAVY);
        for (float[] s : STARS) {
            float tw = 0.5f + 0.5f * Mth.sin(t * 0.1f + s[2] * 20);
            int v = (int) (60 + 140 * s[2] * tw);
            int px = x0 + (int) (s[0] * (x1 - x0)), py = y0 + (int) (s[1] * (y1 - y0));
            g.fill(px, py, px + 1, py + 1, 0xFF000000 | v << 16 | (v + 10) << 8 | Math.min(255, v + 40));
        }
        outline(g, x0, y0, x1, y1, GOLD_D);
        outline(g, x0 + 1, y0 + 1, x1 - 1, y1 - 1, GOLD);
        outline(g, x0 + 2, y0 + 2, x1 - 2, y1 - 2, ICED);
        for (int[] c : new int[][]{{x0, y0}, {x1, y0}, {x0, y1}, {x1, y1}}) stud(g, c[0], c[1]);
    }

    static void stud(GuiGraphics g, int cx, int cy) {
        for (int i = -3; i <= 3; i++) { int w = 3 - Math.abs(i); g.fill(cx - w, cy + i, cx + w + 1, cy + i + 1, i == -3 || i == 3 ? GOLD_D : GOLD_L); }
        g.fill(cx - 3, cy, cx - 2, cy + 1, GOLD_D); g.fill(cx + 3, cy, cx + 4, cy + 1, GOLD_D);
    }

    static void outline(GuiGraphics g, int x0, int y0, int x1, int y1, int c) {
        g.fill(x0, y0, x1 + 1, y0 + 1, c); g.fill(x0, y1, x1 + 1, y1 + 1, c);
        g.fill(x0, y0, x0 + 1, y1 + 1, c); g.fill(x1, y0, x1 + 1, y1 + 1, c);
    }

    static void panel(GuiGraphics g, int x0, int y0, int x1, int y1, int fill, int edge) {
        g.fill(x0, y0, x1 + 1, y1 + 1, fill); outline(g, x0, y0, x1, y1, edge);
    }

    /** a gold section label with a rule after it */
    static void header(GuiGraphics g, int x, int y, int w, String label, int c) {
        text(g, label, x, y, c);
        int a = x + tw(label) + 4;
        if (a < x + w) { g.fill(a, y + 3, x + w, y + 4, mix(c, 0xFF000000, 0.3f)); g.fill(a, y + 4, x + w, y + 5, GOLD_D); }
    }

    // ---------- buttons ----------
    public enum Kind { NAVY, GOLD, RED }
    record Btn(int x, int y, int w, int h, String label, ItemStack icon, Kind kind, boolean on, Runnable run) {
        boolean over(double mx, double my) { return mx >= x && mx < x + w && my >= y && my < y + h; }
    }

    static final class Buttons {
        final List<Btn> list = new ArrayList<>();
        void clear() { list.clear(); }
        Btn add(int x, int y, int w, int h, String label, ItemStack icon, Kind kind, Runnable run) { return add(x, y, w, h, label, icon, kind, false, run); }
        Btn add(int x, int y, int w, int h, String label, ItemStack icon, Kind kind, boolean on, Runnable run) {
            Btn b = new Btn(x, y, w, h, label, icon, kind, on, run); list.add(b); return b;
        }
        void render(GuiGraphics g, int mx, int my) { for (Btn b : list) button(g, b, b.over(mx, my) || b.on); }
        boolean click(double mx, double my) {
            for (Btn b : list) if (b.over(mx, my) && b.run != null) { click(); b.run.run(); return true; }
            return false;
        }
        private static void click() { DwGui.click(); }
    }

    static void button(GuiGraphics g, Btn b, boolean hover) {
        int top, bot, edge, tc;
        boolean shadow = true;
        switch (b.kind) {
            case GOLD -> { top = hover ? 0xFFFFDE82 : 0xFFECC464; bot = hover ? 0xFFC49234 : 0xFFAA7A28; edge = hover ? 0xFFFFF0B4 : GOLD_L; tc = 0xFF3C2408; shadow = false; }
            case RED -> { top = 0xFF601E24; bot = 0xFF3C1218; edge = hover ? 0xFFFF7878 : 0xFFA03C3C; tc = 0xFFFFBEBE; }
            default -> { top = hover ? 0xFF283E70 : NAVY3; bot = hover ? 0xFF18264A : NAVY2; edge = hover ? ICEL : ICED; tc = hover ? WHITE : ICEL; }
        }
        if (b.run == null) { top = 0xFF24262E; bot = 0xFF1C1E24; edge = 0xFF3C404C; tc = DIM; }
        g.fill(b.x + 1, b.y + b.h, b.x + b.w + 1, b.y + b.h + 1, 0xFF000000);
        g.fill(b.x + b.w, b.y + 1, b.x + b.w + 1, b.y + b.h + 1, 0xFF000000);
        g.fillGradient(b.x, b.y, b.x + b.w, b.y + b.h, top, bot);
        outline(g, b.x, b.y, b.x + b.w - 1, b.y + b.h - 1, edge);
        int ty = b.y + (b.h - 8) / 2;
        if (b.icon != null && !b.icon.isEmpty()) {
            g.renderItem(b.icon, b.x + 3, b.y + (b.h - 16) / 2);
            g.drawString(font(), b.label, b.x + 22, ty, tc, shadow);
        } else g.drawString(font(), b.label, b.x + (b.w - tw(b.label)) / 2, ty, tc, shadow);
    }

    /** "1h 40m", "3d 4h", "12m", "40s" */
    static String span(long ms) {
        long s = Math.max(0, ms / 1000), m = s / 60, h = m / 60, d = h / 24;
        if (d > 0) return d + "d " + (h % 24) + "h";
        if (h > 0) return h + "h " + (m % 60) + "m";
        if (m > 0) return m + "m";
        return s + "s";
    }

    /** a filled disc (map domes) */
    static void disc(GuiGraphics g, float cx, float cy, float r, int c) {
        for (int y = (int) Math.floor(-r); y <= Math.ceil(r); y++) {
            float w = (float) Math.sqrt(Math.max(0, r * r - y * y));
            if (w <= 0) continue;
            g.fill(Math.round(cx - w), Math.round(cy + y), Math.round(cx + w), Math.round(cy + y) + 1, c);
        }
    }

    static void ring(GuiGraphics g, float cx, float cy, float r, int c) {
        int n = Math.max(12, (int) (r * 7));
        for (int i = 0; i < n; i++) {
            float a = i * Mth.TWO_PI / n;
            int x = Math.round(cx + Mth.cos(a) * r), y = Math.round(cy + Mth.sin(a) * r);
            g.fill(x, y, x + 1, y + 1, c);
        }
    }
}
