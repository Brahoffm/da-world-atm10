package com.daworld.starhold.client;

import com.daworld.starhold.Starhold;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.inventory.Slot;

/** the same riveted steel with an amber edge that IronStar's windows have */
final class Ui {
    static final int BACK = 0xFF1E252B, PLATE = 0xFF2A333B, DARK = 0xFF11161A, EDGE = 0xFF62727F, AMBER = 0xFFF2A33A, WARM = 0xFF5A4222, TEXT = 0xFFEDE7D8, DIM = 0xFF93A0AA, GREEN = 0xFF7CE08A, RED = 0xFFFF7460, OFF = 0xFF59656E;
    static void box(GuiGraphics g, int x, int y, int w, int h, int fill, int edge) { g.fill(x, y, x + w, y + h, edge); g.fill(x + 1, y + 1, x + w - 1, y + h - 1, fill); }
    static void window(GuiGraphics g, int x, int y, int w, int h) {
        g.fill(x, y, x + w, y + h, 0xFF0B0E11); box(g, x + 1, y + 1, w - 2, h - 2, BACK, EDGE); g.fillGradient(x + 2, y + 2, x + w - 2, y + 16, PLATE, BACK); g.enableScissor(x + 2, y + 15, x + w - 2, y + 17);
        for (int k = -4; k < w; k += 8) { g.fill(x + k, y + 15, x + k + 4, y + 16, AMBER); g.fill(x + k - 1, y + 16, x + k + 3, y + 17, AMBER); } g.disableScissor();
        for (int[] c : new int[][]{{4, 4}, {w - 6, 4}, {4, h - 6}, {w - 6, h - 6}}) { g.fill(x + c[0], y + c[1], x + c[0] + 2, y + c[1] + 2, EDGE); g.fill(x + c[0], y + c[1], x + c[0] + 1, y + c[1] + 1, 0xFFB4C2CC); }
    }
    static void slots(GuiGraphics g, int x, int y, Iterable<Slot> all) { for (Slot s : all) box(g, x + s.x - 1, y + s.y - 1, 18, 18, DARK, 0xFF3E4A54); }
    /** a button: lit when it is on, grey when it can't be used */
    static void button(GuiGraphics g, int x, int y, int w, int h, MutableComponent t, boolean on, boolean can, boolean over) { box(g, x, y, w, h, on && can ? WARM : DARK, over && can ? 0xFFFFFFFF : on && can ? AMBER : 0xFF3E4A54); var f = Minecraft.getInstance().font; g.drawString(f, t, x + (w - f.width(t)) / 2, y + (h - 7) / 2, !can ? OFF : on ? AMBER : TEXT, false); }
    static boolean in(double mx, double my, int x, int y, int w, int h) { return mx >= x && mx < x + w && my >= y && my < y + h; }
    static void click() { Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1)); }
    static MutableComponent tr(String k, Object... a) { return Starhold.tr(k, a); }
}
