package com.daworld.ironstar.client;

import com.daworld.ironstar.machine.*;
import com.daworld.ironstar.net.Net;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;
import java.util.Locale;

/** The Control Room: a row for every rig, with its state, power, store, switch and redstone setting */
public class RoomScreen extends AbstractContainerScreen<RoomMenu> {
    private static final int ROWS = 8, H = 20; private static List<Net.Row> all = List.of(); private int from; private Component tip;
    public RoomScreen(RoomMenu m, Inventory inv, Component t) { super(m, inv, t); imageWidth = 316; imageHeight = 40 + ROWS * H; all = List.of(); }
    public static void rows(List<Net.Row> r) { all = r; }
    @Override protected void renderBg(GuiGraphics g, float pt, int mx, int my) {
        int x = leftPos, y = topPos; tip = null; from = Math.clamp(from, 0, Math.max(0, all.size() - ROWS)); Ui.window(g, x, y, imageWidth, imageHeight); if (all.isEmpty()) { g.drawCenteredString(font, Ui.tr("room.none"), x + imageWidth / 2, y + 90, Ui.DIM); return; }
        for (int k = 0; k < Math.min(ROWS, all.size() - from); k++) {
            Net.Row r = all.get(from + k); int b = y + 22 + k * H; Ui.box(g, x + 8, b, imageWidth - 20, H - 2, Ui.DARK, 0xFF3E4A54); HeatBE.Status s = HeatBE.Status.values()[Math.floorMod(r.status(), HeatBE.Status.values().length)]; boolean off = r.flags() >= 4;
            g.fill(x + 12, b + 6, x + 18, b + 12, off ? 0xFF50585F : s == HeatBE.Status.WORKING ? Ui.GREEN : s == HeatBE.Status.IDLE || s == HeatBE.Status.PAUSED || s == HeatBE.Status.RAISING ? Ui.AMBER : Ui.RED); g.drawString(font, Component.translatable(r.id()), x + 23, b + 5, Ui.TEXT, false);
            Component t = off ? Ui.tr("room.off") : Ui.tr("status." + s.name().toLowerCase(Locale.ROOT)); g.drawString(font, font.substrByWidth(t, 92).getString(), x + 122, b + 5, off || s != HeatBE.Status.WORKING ? Ui.DIM : Ui.GREEN, false);
            if (r.room() > 0) bar(g, x + 218, b + 4, (float) r.power() / r.room(), Ui.AMBER); if (r.fill() >= 0) bar(g, x + 218, b + 10, r.fill() / 100f, 0xFF5FB4C9);
            Ui.box(g, x + 262, b + 1, 22, 16, off ? Ui.DARK : 0xFF2A4A32, off ? 0xFF3E4A54 : Ui.GREEN); g.fill(x + (off ? 264 : 273), b + 3, x + (off ? 273 : 282), b + 15, off ? 0xFF50585F : Ui.GREEN); Ui.mode(g, x + 286, b + 1, r.flags() & 3, Ui.in(mx, my, x + 286, b + 1, 16, 16));
            if (Ui.in(mx, my, x + 286, b + 1, 16, 16)) tip = Ui.tr("mode." + (r.flags() & 3)); else if (Ui.in(mx, my, x + 262, b + 1, 22, 16)) tip = Ui.tr(off ? "room.turn_on" : "room.turn_off"); else if (Ui.in(mx, my, x + 214, b, 46, 18)) tip = Ui.tr("room.bars", String.format("%,d", r.power()), Math.max(0, r.fill())); else if (Ui.in(mx, my, x + 8, b, 206, 18)) tip = Ui.tr("room.at", r.at().getX(), r.at().getY(), r.at().getZ());
        }
        if (all.size() > ROWS) { int h = ROWS * H - 2, n = h * ROWS / all.size(), o = (h - n) * from / (all.size() - ROWS); g.fill(x + imageWidth - 9, y + 22, x + imageWidth - 6, y + 22 + h, Ui.DARK); g.fill(x + imageWidth - 9, y + 22 + o, x + imageWidth - 6, y + 22 + o + n, Ui.EDGE); }
    }
    private static void bar(GuiGraphics g, int x, int y, float f, int c) { g.fill(x, y, x + 40, y + 4, 0xFF343E47); g.fill(x, y, x + Math.round(40 * Math.min(1, f)), y + 4, c); }
    @Override protected void renderLabels(GuiGraphics g, int mx, int my) { g.drawString(font, title, 9, 5, Ui.AMBER, false); Component t = Ui.tr("room.count", all.size()); g.drawString(font, t, imageWidth - 9 - font.width(t), 5, Ui.DIM, false); }
    @Override public boolean mouseScrolled(double mx, double my, double dx, double dy) { from -= (int) Math.signum(dy); return true; }
    @Override public boolean mouseClicked(double mx, double my, int b) {
        for (int k = 0; k < Math.min(ROWS, all.size() - from); k++) { int y = topPos + 22 + k * H; boolean sw = Ui.in(mx, my, leftPos + 262, y + 1, 22, 16), md = Ui.in(mx, my, leftPos + 286, y + 1, 16, 16); if (sw || md) { Ui.click(1.2f); PacketDistributor.sendToServer(new Net.Press(all.get(from + k).at(), md)); return true; } } return super.mouseClicked(mx, my, b);
    }
    @Override public void render(GuiGraphics g, int mx, int my, float pt) { super.render(g, mx, my, pt); if (tip != null) g.renderTooltip(font, tip, mx, my); }
}
