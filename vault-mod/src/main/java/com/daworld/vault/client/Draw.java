package com.daworld.vault.client;

import com.daworld.vault.DaVault;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** Small drawing helpers for the bank window. */
final class Draw {
    static final ResourceLocation NEBULA = DaVault.rl("textures/gui/nebula.png");
    static final int WHITE = 0xFFFFFFFF;

    static int argb(int a, int r, int g, int b) { return (Mth.clamp(a, 0, 255) << 24) | (Mth.clamp(r, 0, 255) << 16) | (Mth.clamp(g, 0, 255) << 8) | Mth.clamp(b, 0, 255); }
    static int mix(int c0, int c1, float k) {
        k = Mth.clamp(k, 0, 1);
        return argb((int) Mth.lerp(k, c0 >>> 24, c1 >>> 24), (int) Mth.lerp(k, c0 >> 16 & 255, c1 >> 16 & 255), (int) Mth.lerp(k, c0 >> 8 & 255, c1 >> 8 & 255), (int) Mth.lerp(k, c0 & 255, c1 & 255));
    }
    static int dim(int c, float k) { return argb(c >>> 24, (int) ((c >> 16 & 255) * k), (int) ((c >> 8 & 255) * k), (int) ((c & 255) * k)); }
    static void dot(GuiGraphics g, float x, float y, int c) { int ix = Mth.floor(x), iy = Mth.floor(y); g.fill(ix, iy, ix + 1, iy + 1, c); }
    static void seg(GuiGraphics g, float ax, float ay, float bx, float by, int w, int c) {
        float dx = bx - ax, dy = by - ay;
        int n = Math.max(1, Mth.ceil(Math.max(Math.abs(dx), Math.abs(dy))));
        for (int i = 0; i <= n; i++) {
            float u = (float) i / n;
            int x = Mth.floor(ax + dx * u - w / 2f), y = Mth.floor(ay + dy * u - w / 2f);
            g.fill(x, y, x + w, y + w, c);
        }
    }
    static void disc(GuiGraphics g, float cx, float cy, float r, int c) {
        for (int dy = -Mth.floor(r); dy <= Mth.floor(r); dy++) {
            float h = (float) Math.sqrt(Math.max(0, r * r - dy * dy));
            g.fill(Mth.floor(cx - h), Mth.floor(cy + dy), Mth.ceil(cx + h), Mth.floor(cy + dy) + 1, c);
        }
    }
    static float ease(float t) { t = Mth.clamp(t, 0, 1); return t * t * (3 - 2 * t); }
    static void panel(GuiGraphics g, int ax, int ay, int bx, int by, int fill, int edge) {
        g.fill(ax, ay, bx + 1, by + 1, edge);
        g.fill(ax + 1, ay + 1, bx, by, fill);
        g.fill(ax + 1, ay + 1, bx, ay + 2, mix(edge, WHITE, 0.08f));
    }
}
