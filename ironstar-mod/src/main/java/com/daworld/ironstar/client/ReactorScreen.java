package com.daworld.ironstar.client;

import com.daworld.ironstar.item.RodItem;
import com.daworld.ironstar.machine.HeatBE;
import com.daworld.ironstar.machine.ReactorBE;
import com.daworld.ironstar.machine.ReactorMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** The rods from above with what each one gives, a thermometer with the target on it, and the two tanks */
public class ReactorScreen extends AbstractContainerScreen<ReactorMenu> {
    private static final int TY = 22, TH = 122, WARM = 9, COLD = 28, TEMP = 48, SIDE = 196, PX = 276; private static final int ICE = 0xFF8FD8F0;
    public ReactorScreen(ReactorMenu m, Inventory inv, Component t) { super(m, inv, t); imageWidth = 292; imageHeight = 238; }
    /** the scale: 0 warm at the bottom, frozen at the top */
    private int mark(int chill) { return TY + TH - 1 - (TH - 2) * chill / ReactorBE.FREEZE; }
    static String degrees(int chill) { return "-" + chill / 5 + "\u00B0"; }
    @Override protected void renderBg(GuiGraphics g, float pt, int mx, int my) {
        int x = leftPos, y = topPos; Ui.window(g, x, y, imageWidth, imageHeight); int s = menu.be.n * 18, o = (7 - menu.be.n) * 9; Ui.box(g, x + ReactorMenu.GRID - 1 + o, y + 19 + o, s + 2, s + 2, Ui.DARK, menu.frozen() ? ICE : Ui.EDGE); Ui.slots(g, x, y, menu.slots);
        Ui.tank(g, x + WARM, y + TY, 16, TH, menu.be.warm.getFluid(), ReactorBE.ROOM); Ui.tank(g, x + COLD, y + TY, 16, TH, menu.be.cold.getFluid(), ReactorBE.ROOM); Ui.power(g, x + PX, y + TY, 7, TH, menu.energy(), menu.be.cell.getMaxEnergyStored());
        // the thermometer: grey where it gives little, blue where it runs well, white where it will freeze
        Ui.box(g, x + TEMP, y + TY, 9, TH, Ui.DARK, Ui.EDGE); int c = menu.chill(); g.fill(x + TEMP + 1, y + mark(ReactorBE.FREEZE), x + TEMP + 3, y + mark(900), 0xFFFFFFFF); g.fill(x + TEMP + 1, y + mark(900), x + TEMP + 3, y + mark(600), 0xFF3FA0D8); g.fill(x + TEMP + 1, y + mark(600), x + TEMP + 3, y + mark(0), 0xFF4A545C);
        g.fillGradient(x + TEMP + 4, y + mark(c), x + TEMP + 8, y + mark(0), c > 900 ? 0xFFFFFFFF : ICE, 0xFF2A5A8A); int t = y + mark(menu.target()); g.fill(x + TEMP - 2, t, x + TEMP + 11, t + 1, Ui.AMBER); g.fill(x + TEMP - 2, t - 1, x + TEMP, t + 2, Ui.AMBER);
        int a = x + SIDE; g.drawString(font, Ui.tr("reactor.makes"), a, y + 22, Ui.DIM, false); g.drawString(font, String.format("%,d FE/t", menu.makes()), a, y + 32, Ui.AMBER, false); g.drawString(font, Ui.tr("reactor.cold"), a, y + 45, Ui.DIM, false); g.drawString(font, degrees(c), a, y + 55, c > 900 ? Ui.RED : ICE, false);
        g.drawString(font, Ui.tr("reactor.water"), a, y + 68, Ui.DIM, false); g.drawString(font, String.format(Locale.ROOT, "%.1f mB/t", menu.water()), a, y + 78, Ui.TEXT, false); g.drawString(font, Ui.tr("reactor.target"), a, y + 92, Ui.DIM, false);
        for (int k = 0; k < 2; k++) { int b = a + k * 46; boolean over = Ui.in(mx, my, b, y + 103, 14, 14); Ui.box(g, b, y + 103, 14, 14, over ? 0xFF4A3A20 : 0xFF33291A, Ui.AMBER); g.drawCenteredString(font, k == 0 ? "-" : "+", b + 7, y + 106, Ui.TEXT); } g.drawCenteredString(font, degrees(menu.target()), a + 30, y + 106, Ui.AMBER);
        Ui.mode(g, x + 257, y + 102, menu.mode(), Ui.in(mx, my, x + 257, y + 102, 16, 16)); g.fill(x + 8, y + 150, x + imageWidth - 8, y + 151, 0xFF3E4A54);
        if (menu.frozen()) { g.pose().pushPose(); g.pose().translate(0, 0, 350); int mid = x + ReactorMenu.GRID + 63; Ui.box(g, mid - 60, y + 72, 120, 22, 0xF011161A, ICE); g.drawCenteredString(font, Ui.tr("status.frozen"), mid, y + 74, ICE); g.drawCenteredString(font, Ui.tr("reactor.thaw"), mid, y + 84, Ui.TEXT); g.pose().popPose(); }
    }
    @Override protected void renderLabels(GuiGraphics g, int mx, int my) {
        g.drawString(font, title, 9, 5, Ui.AMBER, false); HeatBE.Status s = menu.status(); Component t = Ui.tr("status." + s.name().toLowerCase(Locale.ROOT)); g.drawString(font, t, imageWidth - 9 - font.width(t), 5, s == HeatBE.Status.WORKING ? Ui.GREEN : s == HeatBE.Status.PAUSED || s == HeatBE.Status.RAISING ? Ui.DIM : s == HeatBE.Status.FROZEN ? ICE : Ui.RED, false);
    }
    @Override public boolean mouseClicked(double mx, double my, int b) {
        int id = Ui.in(mx, my, leftPos + WARM, topPos + TY, 16, TH) ? 0 : Ui.in(mx, my, leftPos + COLD, topPos + TY, 16, TH) ? 1 : Ui.in(mx, my, leftPos + SIDE, topPos + 103, 14, 14) ? ReactorMenu.COLDER : Ui.in(mx, my, leftPos + SIDE + 46, topPos + 103, 14, 14) ? ReactorMenu.WARMER : Ui.in(mx, my, leftPos + 257, topPos + 102, 16, 16) ? ReactorMenu.MODE : -1;
        if (id < 0) return super.mouseClicked(mx, my, b); if (id > 1) Ui.click(1.2f); minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id); return true;
    }
    /** under a rod's own lines: what it gives right here */
    @Override protected List<Component> getTooltipFromContainerItem(net.minecraft.world.item.ItemStack s) {
        List<Component> l = new ArrayList<>(super.getTooltipFromContainerItem(s)); if (hoveredSlot != null && hoveredSlot.index < menu.be.n * menu.be.n && RodItem.of(s) != null) { var v = RodItem.at(ReactorBE.kinds(menu.be.rods), menu.be.n, hoveredSlot.index, false); l.add(Ui.tr("rod.here", Math.round(v.power()), String.format(Locale.ROOT, "%.2f", v.cold())).withColor(0xF2A33A)); if (v.water() > 0) l.add(Ui.tr("rod.water", String.format(Locale.ROOT, "%.1f", v.water())).withColor(0xF2A33A)); } return l;
    }
    @Override public void render(GuiGraphics g, int mx, int my, float pt) {
        super.render(g, mx, my, pt); renderTooltip(g, mx, my); int x = leftPos, y = topPos;
        if (Ui.in(mx, my, x + PX, y + TY, 7, TH)) g.renderTooltip(font, Component.translatable("ironstar.energy", String.format("%,d", menu.energy()), String.format("%,d", menu.be.cell.getMaxEnergyStored())), mx, my); if (Ui.in(mx, my, x + 257, y + 102, 16, 16)) g.renderTooltip(font, Ui.tr("mode." + menu.mode()), mx, my);
        for (int k = 0; k < 2; k++) if (Ui.in(mx, my, x + (k == 0 ? WARM : COLD), y + TY, 16, TH)) { var f = (k == 0 ? menu.be.warm : menu.be.cold).getFluid(); g.renderComponentTooltip(font, List.of(f.isEmpty() ? Ui.tr("tank.empty") : f.getHoverName(), Ui.tr("tank.amount", String.format("%,d", f.getAmount()), String.format("%,d", ReactorBE.ROOM)).withColor(Ui.DIM), (k == 0 ? Ui.tr("reactor.warm") : Ui.tr("port.b")).withColor(Ui.DIM)), mx, my); }
        if (Ui.in(mx, my, x + TEMP - 2, y + TY, 13, TH)) g.renderComponentTooltip(font, List.of(Ui.tr("reactor.now", degrees(menu.chill())), Ui.tr("reactor.share", Math.round(100 * ReactorBE.share(menu.chill()))).withColor(Ui.DIM), Ui.tr("reactor.freezes", degrees(ReactorBE.FREEZE)).withColor(Ui.DIM)), mx, my);
        if (menu.getCarried().isEmpty() && hoveredSlot != null && !hoveredSlot.hasItem()) { int r = menu.be.n * menu.be.n, i = hoveredSlot.index; if (i < r) g.renderTooltip(font, Ui.tr("slot.rod"), mx, my); else if (i < r + 4) g.renderTooltip(font, Ui.tr("slot.upgrade"), mx, my); }
    }
}
