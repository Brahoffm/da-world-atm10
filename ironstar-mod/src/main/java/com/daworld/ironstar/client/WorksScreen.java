package com.daworld.ironstar.client;

import com.daworld.ironstar.machine.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.List;
import java.util.Locale;

/** the window of the works with slots, tanks and upgrades, and of the Survey Station */
public class WorksScreen extends AbstractContainerScreen<WorksMenu> {
    private static final int TY = 26, TH = 60, PX = 236;
    public WorksScreen(WorksMenu m, Inventory inv, Component t) { super(m, inv, t); imageWidth = 250; imageHeight = 202; }
    private boolean plant() { return menu.be instanceof PlantBE; }
    private boolean shown(int k) { return !plant() || (k < 3 ? k < menu.be.works.wets : k - 3 < menu.be.works.pours); }
    private int tx(int k) { return !plant() ? 9 + k * 30 : k < 3 ? 9 + k * 19 : 196 + (k - 3) * 19; }
    private int tw() { return plant() ? 17 : 24; }
    @Override protected void renderBg(GuiGraphics g, float pt, int mx, int my) {
        int x = leftPos, y = topPos; Ui.window(g, x, y, imageWidth, imageHeight); Ui.slots(g, x, y, menu.slots); var tanks = menu.tanks(); boolean on = menu.status() == HeatBE.Status.WORKING;
        for (int k = 0; k < tanks.size(); k++) if (shown(k)) { Ui.tank(g, x + tx(k), y + TY, tw(), TH, tanks.get(k).getFluid(), tanks.get(k).getCapacity()); if (k > 2) g.fill(x + tx(k), y + TY + TH + 2, x + tx(k) + 17, y + TY + TH + 5, k == 3 ? Ui.AMBER : 0xFF5FB4C9); }
        Ui.power(g, x + PX, y + TY, 7, TH, menu.energy(), menu.be.cell.getMaxEnergyStored());
        if (plant()) { int ax = x + 128, ay = y + 45; HeatScreen.arrow(g, ax, ay, 18, 0xFF343E47); HeatScreen.arrow(g, ax, ay, Math.round(18 * menu.progress()), Ui.AMBER); Ui.bolt(g, x + 132, y + 66, on ? Ui.AMBER : 0xFF343E47); }
        else if (menu.be instanceof EngineBE || menu.be instanceof ClashBE) { Ui.bolt(g, x + 118, y + 38, on ? Ui.AMBER : 0xFF343E47); g.drawCenteredString(font, String.format("%,d FE/t", on ? menu.makes() : 0), x + 124, y + 54, Ui.TEXT); }
        else if (menu.be instanceof BeaconBE b) { g.drawCenteredString(font, Ui.tr("beacon.reach", b.reach()), x + 118, y + 44, on ? Ui.GREEN : Ui.DIM); g.drawCenteredString(font, Ui.tr("beacon.what"), x + 118, y + 56, Ui.DIM); }
        else if (menu.be instanceof GateBE) { boolean ok = menu.status() == HeatBE.Status.READY, open = menu.status() == HeatBE.Status.OPEN, o = Ui.in(mx, my, x + 70, y + 58, 110, 18); g.drawCenteredString(font, open ? Ui.tr("gate.is_open") : Ui.tr("gate.filled", Math.round(100 * menu.progress())), x + 125, y + 38, open ? Ui.GREEN : Ui.TEXT); if (!open) { Ui.box(g, x + 70, y + 58, 110, 18, ok ? o ? 0xFF4A3A20 : 0xFF33291A : Ui.DARK, ok ? Ui.AMBER : 0xFF3E4A54); g.drawCenteredString(font, Ui.tr("gate.open"), x + 125, y + 63, ok ? Ui.TEXT : Ui.DIM); } }
        else if (menu.be instanceof StationBE s) { boolean o = Ui.in(mx, my, x + 70, y + 50, 110, 18); Ui.box(g, x + 70, y + 50, 110, 18, o ? 0xFF4A3A20 : 0xFF33291A, Ui.AMBER); g.drawCenteredString(font, Ui.tr("station.open"), x + 125, y + 55, Ui.TEXT); int n = s.reach() * 2 + 1; g.drawCenteredString(font, Ui.tr("station.size", n, n), x + 125, y + 34, Ui.DIM); }
        if (Upgrade.OVERCLOCK.in(menu.be.ups) > 0) Ui.tank(g, x + 178, y + 91, 12, 18, new FluidStack(com.daworld.ironstar.Reg4.DUSKWATER.still().get(), Math.max(1, menu.chill())), 4000);
        Ui.mode(g, x + 156, y + 92, menu.mode(), Ui.in(mx, my, x + 156, y + 92, 16, 16)); g.fill(x + 8, y + 114, x + imageWidth - 8, y + 115, 0xFF3E4A54);
    }
    @Override protected void renderLabels(GuiGraphics g, int mx, int my) {
        g.drawString(font, title, 9, 5, Ui.AMBER, false); HeatBE.Status s = menu.status(); Component t = Ui.tr("status." + s.name().toLowerCase(Locale.ROOT)); g.drawString(font, t, imageWidth - 9 - font.width(t), 5, s == HeatBE.Status.WORKING || s == HeatBE.Status.OPEN || s == HeatBE.Status.READY ? Ui.GREEN : s == HeatBE.Status.IDLE || s == HeatBE.Status.PAUSED || s == HeatBE.Status.RAISING ? Ui.DIM : Ui.RED, false);
    }
    @Override public boolean mouseClicked(double mx, double my, int b) {
        for (int k = 0; k < menu.tanks().size(); k++) if (shown(k) && Ui.in(mx, my, leftPos + tx(k), topPos + TY, tw(), TH)) { minecraft.gameMode.handleInventoryButtonClick(menu.containerId, k); return true; }
        if (Ui.in(mx, my, leftPos + 156, topPos + 92, 16, 16)) { Ui.click(1.2f); minecraft.gameMode.handleInventoryButtonClick(menu.containerId, WorksMenu.MODE); return true; }
        if (menu.be instanceof GateBE && menu.status() == HeatBE.Status.READY && Ui.in(mx, my, leftPos + 70, topPos + 58, 110, 18)) { Ui.click(.8f); minecraft.gameMode.handleInventoryButtonClick(menu.containerId, WorksMenu.OPEN); return true; }
        if (menu.be instanceof StationBE s && Ui.in(mx, my, leftPos + 70, topPos + 50, 110, 18)) { Ui.click(1); map(s); return true; } return super.mouseClicked(mx, my, b);
    }
    static void map(StationBE s) { var mc = net.minecraft.client.Minecraft.getInstance(); mc.player.closeContainer(); ScannerScreen.station(s); }
    @Override public void render(GuiGraphics g, int mx, int my, float pt) {
        super.render(g, mx, my, pt); renderTooltip(g, mx, my); if (Ui.in(mx, my, leftPos + PX, topPos + TY, 7, TH)) g.renderTooltip(font, Component.translatable("ironstar.energy", String.format("%,d", menu.energy()), String.format("%,d", menu.be.cell.getMaxEnergyStored())), mx, my);
        if (Ui.in(mx, my, leftPos + 156, topPos + 92, 16, 16)) g.renderTooltip(font, Ui.tr("mode." + menu.mode()), mx, my); if (Upgrade.OVERCLOCK.in(menu.be.ups) > 0 && Ui.in(mx, my, leftPos + 178, topPos + 91, 12, 18)) g.renderComponentTooltip(font, List.of(Ui.tr("slot.chill"), Ui.tr("tank.amount", String.format("%,d", menu.chill()), "4,000").withColor(Ui.DIM)), mx, my); var tanks = menu.tanks();
        for (int k = 0; k < tanks.size(); k++) if (shown(k) && Ui.in(mx, my, leftPos + tx(k), topPos + TY, tw(), TH)) { FluidStack f = tanks.get(k).getFluid(); g.renderComponentTooltip(font, List.of(f.isEmpty() ? Ui.tr("tank.empty") : f.getHoverName(), Ui.tr("tank.amount", String.format("%,d", f.getAmount()), String.format("%,d", tanks.get(k).getCapacity())).withColor(Ui.DIM), Ui.tr(k < 3 ? "tank.in" : k == 3 ? "port.a" : "port.b").withColor(Ui.DIM)), mx, my); }
        if (menu.getCarried().isEmpty() && hoveredSlot != null && !hoveredSlot.hasItem()) { int own = menu.slots.size() - 36, i = hoveredSlot.index; if (i >= own - 4 && i < own) g.renderTooltip(font, Ui.tr("slot.upgrade"), mx, my); else if (plant() && menu.be.works.special && i == menu.be.works.ins) g.renderTooltip(font, Ui.tr(menu.be.works == Works.ARC_KILN ? "slot.pinch" : "slot.filter"), mx, my); }
    }
}
