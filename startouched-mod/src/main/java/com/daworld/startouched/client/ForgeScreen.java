package com.daworld.startouched.client;

import com.daworld.startouched.StarTouched;
import com.daworld.startouched.forge.*;
import com.daworld.startouched.power.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.*;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import java.util.*;

/** Weapon and singularity left and right of the rift, what they become beside it. The window takes the colour of the singularity. */
final class ForgeScreen extends AbstractContainerScreen<ForgeMenu> {
    private static final int RX = 184, RY = 57, BX = 158, BY = 93, BW = 66, BH = 18, PX = 14, PY = 132, PW = 212, CX = 9, CYY = 69, CW = 62, CH = 11;
    ForgeScreen(ForgeMenu m, Inventory i, Component t) { super(m, i, t); imageWidth = 240; imageHeight = 238; }
    private int light() { Power p = menu.busy() && menu.forge() != null ? menu.forge().look() : menu.chosen(); Touch t = Touch.of(menu.weapon()); return p != null ? p.color : t != null && t.count() > 0 ? Shimmer.tint(t, Shimmer.time() * .8) : Renderers.RIFT; }
    /** the powers to pick from, one row for each */
    private int row(double mx, double my) { var s = menu.source(); if (menu.busy() || s == null || s.powers().size() < 2) return -1; for (int k = 0; k < s.powers().size(); k++) if (Ui.in(mx, my, leftPos + CX, topPos + CYY + k * CH, CW, CH - 1)) return k; return -1; }
    private void rows(GuiGraphics g, int x, int y, int over) {
        var s = menu.source(); if (menu.busy() || s == null || s.powers().size() < 2) return; Power now = menu.chosen();
        for (int k = 0; k < s.powers().size(); k++) { Power p = s.powers().get(k); int a = x + CX, b = y + CYY + k * CH; boolean on = p == now; Ui.box(g, a, b, CW, CH - 1, 0xFF000000 | Shimmer.mix(0x070410, p.color, on ? .42 : k == over ? .22 : .06), on ? 0xFF000000 | p.color : Ui.EDGE);
            Component t = p.title(); float z = Math.min(.8f, (CW - 6f) / font.width(t)); g.pose().pushPose(); g.pose().translate(a + CW / 2f - font.width(t) * z / 2, b + (CH - 1 - 7 * z) / 2, 0); g.pose().scale(z, z, 1); g.drawString(font, t, 0, 0, 0xFF000000 | (on ? 0xFFFFFF : p.color), false); g.pose().popPose(); }
    }
    private boolean over(double mx, double my) { return Ui.in(mx, my, leftPos + BX, topPos + BY, BW, BH); }

    @Override protected void renderBg(GuiGraphics g, float pt, int mx, int my) {
        int x = leftPos, y = topPos, c = light(); double t = Shimmer.time(); boolean busy = menu.busy(); Ui.window(g, x, y, imageWidth, imageHeight, c); Ui.line(g, x + 10, y + 20, imageWidth - 20, c); Ui.line(g, x + 10, y + 148, imageWidth - 20, c);
        double work = busy ? Math.sin(Math.min(1, menu.at() / (double) ForgeBE.WORK) * Math.PI) : 0; swirl(g, x + 74, y + 57, 15 + work * 7, t * (1 + 2 * work), c);
        for (int k = 0; k < 26; k++) { double q = (k / 26. + t * .4) % 1; int sx = (int) (x + 58 + q * 0), a = (int) (200 * Math.sin(q * Math.PI)); g.fill(sx + (int) (q * 5), y + 56 + (int) (Math.sin(q * 9 + t) * 2), sx + 1 + (int) (q * 5), y + 57 + (int) (Math.sin(q * 9 + t) * 2), a << 24 | c); g.fill(x + 91 - (int) (q * 5), y + 56 + (int) (Math.cos(q * 9 + t) * 2), x + 92 - (int) (q * 5), y + 57 + (int) (Math.cos(q * 9 + t) * 2), a << 24 | c); }
        for (Slot s : menu.slots) Ui.box(g, x + s.x - 1, y + s.y - 1, 18, 18, 0xE0070410, s.index < 2 ? 0xFF000000 | Shimmer.mix(0x4A3E74, c, .7) : Ui.EDGE);
        // what comes out
        Ui.box(g, x + RX - 17, y + RY - 17, 34, 34, 0xE0070410, 0xFF000000 | c); ItemStack out = busy && menu.forge() != null ? menu.forge().shown() : menu.preview(); if (!out.isEmpty()) { g.pose().pushPose(); g.pose().translate(x + RX - 16, y + RY - 16, 0); g.pose().scale(2, 2, 1); g.renderFakeItem(out, 0, 0); Look.icon(g, font, out, 0, 0); g.pose().popPose(); }
        for (int k = 0; k < 9; k++) { int a = (int) (90 + 90 * Math.sin(t * 6 - k)); g.fill(x + 118 + k * 5, y + 56, x + 121 + k * 5, y + 58, a << 24 | c); }
        // the parts this star asks for, faint until they are there
        StarRecipe r = menu.next(); boolean ask = !menu.weapon().isEmpty() && menu.stars() < StarTouched.STARS && r != null;
        if (ask) for (int k = 0; k < r.parts().size(); k++) if (menu.slots.get(ForgeMenu.PARTS + k).getItem().isEmpty() && menu.have(r, k) < r.parts().get(k).count()) { ItemStack[] all = r.parts().get(k).getItems(); if (all.length == 0) continue; int sx = x + 74 + 18 * k, sy = y + 89; ItemStack s = all[(int) (t / 1.2) % all.length].copyWithCount(r.parts().get(k).count()); g.renderFakeItem(s, sx, sy); g.renderItemDecorations(font, s, sx, sy); g.pose().pushPose(); g.pose().translate(0, 0, 260); g.fill(sx, sy, sx + 16, sy + 16, 0xA0070410); g.pose().popPose(); }
        rows(g, x, y, row(mx, my));
        // power
        Ui.box(g, x + PX, y + PY, PW, 9, Ui.DARK, Ui.EDGE); int full = (int) ((PW - 2) * (long) menu.power() / ForgeBE.ROOM); for (int k = 0; k < full; k++) g.fill(x + PX + 1 + k, y + PY + 1, x + PX + 2 + k, y + PY + 8, 0xFF000000 | Shimmer.mix(Shimmer.mix(0x5A30B0, 0x3CFFD6, k / (double) PW), 0xFFFFFF, .22 + .22 * Math.sin(k * .16 - t * 4)));
        if (ask) { int m = PX + 1 + (int) ((PW - 2) * (long) r.power() / ForgeBE.ROOM); g.fill(x + m, y + PY - 2, x + m + 1, y + PY + 11, Ui.BONE); }
        ForgeMenu.Say say = menu.say(); Ui.button(g, x + BX, y + BY, BW, BH, Ui.tr("forge.go"), say == ForgeMenu.Say.READY, over(mx, my), c);
    }
    /** a small black hole, drawn from dots */
    static void swirl(GuiGraphics g, int cx, int cy, double r, double t, int c) {
        for (int k = 0; k < 150; k++) { double q = (k * .6180339 + t * .11) % 1, d = r * (1.25 - q * .8), a = k * 2.399 + t * 1.6 + q * 5; int x = (int) Math.round(cx + Math.cos(a) * d), y = (int) Math.round(cy + Math.sin(a) * d * .8); g.fill(x, y, x + 1, y + 1, (int) (230 * Math.sin(q * Math.PI)) << 24 | (k % 7 == 0 ? 0xFFFFFF : k % 5 == 0 ? 0xFF50D6 : c & 0xFFFFFF)); }
        int n = (int) Math.round(r * .46); for (int y = -n; y <= n; y++) { int w = (int) Math.round(Math.sqrt(n * n - y * y)); g.fill(cx - w, cy + y, cx + w + 1, cy + y + 1, 0xFF000000); }
    }
    @Override protected void renderLabels(GuiGraphics g, int mx, int my) {
        int c = 0xFF000000 | Shimmer.mix(light(), 0xFFFFFF, .35); g.drawString(font, title, (imageWidth - font.width(title)) / 2, 8, c, false); mid(g, Ui.tr("forge.weapon"), 48, 30, Ui.DIM); mid(g, Ui.tr("forge.star"), 100, 30, Ui.DIM); mid(g, Ui.tr("forge.result"), RX, 30, Ui.DIM);
        StarRecipe r = menu.next(); if (!menu.weapon().isEmpty() && menu.stars() < StarTouched.STARS && r != null) { mid(g, Ui.tr("forge.parts", menu.stars() + 1), 108, 78, Ui.DIM); Power q = menu.chosen(); if (q != null) { Touch t = Touch.of(Touch.add(menu.weapon(), q, menu.source().step())); mid(g, Ui.tr("level", q.title(), Look.roman(t.level(q))), RX, 80, 0xFF000000 | q.color); } }
        ForgeMenu.Say s = menu.say(); mid(g, Ui.tr("forge.say." + s.name().toLowerCase(Locale.ROOT)), imageWidth / 2, 118, s == ForgeMenu.Say.READY || s == ForgeMenu.Say.BUSY ? Ui.CYAN : Ui.TEXT);
    }
    private void mid(GuiGraphics g, Component t, int x, int y, int c) { g.drawString(font, t, x - font.width(t) / 2, y, c, false); }
    @Override public void render(GuiGraphics g, int mx, int my, float pt) { super.render(g, mx, my, pt); renderTooltip(g, mx, my); }
    @Override protected void renderTooltip(GuiGraphics g, int mx, int my) {
        super.renderTooltip(g, mx, my); if (!menu.getCarried().isEmpty()) return; int x = mx - leftPos, y = my - topPos; ItemStack out = menu.preview(); StarRecipe r = menu.next();
        int over = row(mx, my); if (over >= 0) { Power p = menu.source().powers().get(over); double n = Touch.of(Touch.add(menu.weapon().isEmpty() ? new ItemStack(net.minecraft.world.item.Items.STICK) : menu.weapon(), p, menu.source().step())).level(p); List<Component> l = List.of(Ui.tr("level", p.title(), Look.roman(n)), p.text(n, Touch.ranged(menu.weapon())).withColor(0x9A92B4)); g.renderComponentTooltip(font, l, mx, my); return; }
        if (Ui.in(x, y, RX - 17, RY - 17, 34, 34) && !out.isEmpty()) g.renderTooltip(font, out, mx, my);
        else if (Ui.in(x, y, PX, PY - 2, PW, 13)) { List<Component> l = new ArrayList<>(List.of(Ui.tr("forge.power", num(menu.power()), num(ForgeBE.ROOM)))); if (r != null && !menu.weapon().isEmpty() && menu.stars() < StarTouched.STARS) l.add(Ui.tr("forge.need.power", num(r.power()))); l.add(StarTouched.tr("forge.fills").withColor(0x948BB0)); g.renderComponentTooltip(font, l, mx, my); }
        else if (hoveredSlot != null && !hoveredSlot.hasItem()) {
            int k = hoveredSlot.index; if (k == 0 || k == 1) g.renderTooltip(font, font.split(Ui.tr(k == 0 ? "forge.tip.weapon" : "forge.tip.star"), 190), mx, my);
            else if (k < ForgeMenu.OWN && r != null && !menu.weapon().isEmpty() && menu.stars() < StarTouched.STARS && k - 2 < r.parts().size()) { ItemStack[] all = r.parts().get(k - 2).getItems(); if (all.length > 0) g.renderTooltip(font, all[(int) (Shimmer.time() / 1.2) % all.length], mx, my); }
        }
    }
    private static String num(int n) { return String.format(Locale.ROOT, "%,d", n); }
    @Override public boolean mouseClicked(double mx, double my, int b) { int k = b == 0 ? row(mx, my) : -1; if (k >= 0) { minecraft.gameMode.handleInventoryButtonClick(menu.containerId, k + 1); Ui.click(); return true; } if (b == 0 && over(mx, my) && menu.say() == ForgeMenu.Say.READY) { minecraft.gameMode.handleInventoryButtonClick(menu.containerId, 0); Ui.click(); return true; } return super.mouseClicked(mx, my, b); }
}
