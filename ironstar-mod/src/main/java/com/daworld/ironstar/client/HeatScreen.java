package com.daworld.ironstar.client;

import com.daworld.ironstar.machine.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.List;

/** every machine that has slots and tanks */
public class HeatScreen extends AbstractContainerScreen<HeatMenu> {
    static final int TH = 60, TY = 22, PX = 184;
    /** one tank in the picture: its number for the menu, the tank, where it is */
    private record Pic(int id, net.neoforged.neoforge.fluids.capability.templates.FluidTank tank, int x, int w) { }
    private final List<Pic> tanks = new java.util.ArrayList<>(); private final boolean makes;
    public HeatScreen(HeatMenu m, Inventory inv, Component t) { super(m, inv, t); imageWidth = 194; imageHeight = 180; HeatBE b = m.machine; makes = b instanceof GeneratorBE; boolean pours = false; for (Making.Kind k : b.kinds) pours |= k == Making.Kind.CRUCIBLE || k == Making.Kind.KILN || k == Making.Kind.COMPRESSOR;
        if (b.in.getCapacity() > 0) { boolean two = b.in2.getCapacity() > 0; tanks.add(new Pic(0, b.in, two ? 9 : 14, two ? 16 : 20)); if (two) tanks.add(new Pic(2, b.in2, 27, 16)); if (pours) tanks.add(new Pic(1, b.out, two ? 165 : 160, two ? 16 : 20)); }
    }
    private boolean power() { return menu.machine.watts > 0 || makes || menu.energy() > 0 || menu.machine.coil(); }
    private boolean overPower(double mx, double my) { return power() && Ui.in(mx, my, leftPos + PX, topPos + TY, 7, TH); }
    @Override protected void renderBg(GuiGraphics g, float pt, int mx, int my) {
        int x = leftPos, y = topPos; Ui.window(g, x, y, imageWidth, imageHeight); Ui.slots(g, x, y, menu.slots);
        for (Pic p : tanks) Ui.tank(g, x + p.x, y + TY, p.w, TH, p.tank.getFluid(), p.tank.getCapacity());
        if (power()) Ui.power(g, x + PX, y + TY, 7, TH, menu.energy(), menu.machine.cell.getMaxEnergyStored());
        // the fire, burning down
        if (menu.machine.watts > 0) { Ui.bolt(g, x + 71, y + 45, menu.status() == HeatBE.Status.WORKING ? Ui.AMBER : 0xFF343E47); } else { int fx = x + 70, fy = y + 44, n = Math.round(14 * menu.burn()); flame(g, fx, fy, 0, 0xFF343E47, 0xFF343E47);
        if (n > 0) flame(g, fx, fy, 14 - n, 0xFFFF8A2A, 0xFFFFE08A); }
        // what the Auto Bench waits for, faint in its empty slots
        if (menu.machine instanceof AutoBenchBE a && a.recipe() instanceof Making r) for (int k = 0; k < r.in().size(); k++) if (!menu.slots.get(k).hasItem()) { var i = r.in().get(k).getItems(); if (i.length == 0) continue; int sx = x + menu.slots.get(k).x, sy = y + menu.slots.get(k).y; g.renderFakeItem(i[0], sx, sy); g.fill(net.minecraft.client.renderer.RenderType.guiOverlay(), sx, sy, sx + 16, sy + 16, 0xB011161A); }
        // the arrow, filling up
        if (makes) { String s = menu.status() == HeatBE.Status.WORKING ? GeneratorBE.MAKES + " FE/t" : "0 FE/t"; g.drawString(font, s, x + 107, y + 47, Ui.TEXT, false); g.fill(x + 8, y + 91, x + imageWidth - 8, y + 92, 0xFF3E4A54); return; }
        int ax = x + 107, ay = y + 44; arrow(g, ax, ay, 18, 0xFF343E47); arrow(g, ax, ay, Math.round(18 * menu.progress()), Ui.AMBER);
        g.fill(x + 8, y + 91, x + imageWidth - 8, y + 92, 0xFF3E4A54);
    }
    private static void flame(GuiGraphics g, int x, int y, int skip, int c, int core) {
        int[][] w = {{7, 1}, {6, 2}, {6, 3}, {5, 4}, {4, 5}, {4, 6}, {3, 8}, {2, 10}, {2, 11}, {1, 12}, {1, 12}, {2, 11}, {3, 9}, {4, 7}};
        for (int k = skip; k < 14; k++) { g.fill(x + w[k][0], y + k, x + w[k][0] + w[k][1], y + k + 1, c); if (k > 6) g.fill(x + 5, y + k, x + 9, y + k + 1, core); }
    }
    static void arrow(GuiGraphics g, int x, int y, int n, int c) { for (int k = 0; k < n; k++) { int h = k < 10 ? 2 : 7 - (k - 10); if (h > 0) g.fill(x + k, y + 7 - h, x + k + 1, y + 7 + h, c); } }
    @Override protected void renderLabels(GuiGraphics g, int mx, int my) {
        g.drawString(font, title, 9, 5, Ui.AMBER, false);
        HeatBE.Status s = menu.status(); Component t = Ui.tr("status." + s.name().toLowerCase(java.util.Locale.ROOT)); int c = switch (s) { case WORKING -> Ui.GREEN; case IDLE -> Ui.DIM; default -> Ui.RED; };
        g.drawString(font, t, imageWidth - 9 - font.width(t), 5, c, false);
    }
    @Override public boolean mouseClicked(double mx, double my, int b) {
        for (Pic p : tanks) if (Ui.in(mx, my, leftPos + p.x, topPos + TY, p.w, TH)) { minecraft.gameMode.handleInventoryButtonClick(menu.containerId, p.id); return true; }
        return super.mouseClicked(mx, my, b);
    }
    @Override public void render(GuiGraphics g, int mx, int my, float pt) {
        super.render(g, mx, my, pt); renderTooltip(g, mx, my);
        if (overPower(mx, my)) g.renderTooltip(font, Component.translatable("ironstar.energy", String.format("%,d", menu.energy()), String.format("%,d", menu.machine.cell.getMaxEnergyStored())), mx, my);
        for (Pic p : tanks) if (Ui.in(mx, my, leftPos + p.x, topPos + TY, p.w, TH)) {
            var tank = p.tank; FluidStack f = tank.getFluid();
            g.renderComponentTooltip(font, List.of(f.isEmpty() ? Ui.tr("tank.empty") : f.getHoverName(), Ui.tr("tank.amount", String.format("%,d", f.getAmount()), String.format("%,d", tank.getCapacity())).withColor(Ui.DIM), Ui.tr(p.id != 1 ? "tank.in" : "tank.out").withColor(Ui.DIM)), mx, my);
        }
        if (menu.getCarried().isEmpty() && hoveredSlot != null && !hoveredSlot.hasItem() && hoveredSlot.index <= menu.machine.ins) {
            HeatBE b = menu.machine; boolean mid = hoveredSlot.index == b.ins; Component c = mid ? b instanceof PowerBE p ? Ui.tr(p.model == PowerBE.Model.WASHER ? "slot.filter" : "slot.boost") : b instanceof AutoBenchBE ? Ui.tr("slot.pattern") : b instanceof RecyclerBE ? Ui.tr("slot.boost") : makes ? Ui.tr("slot.burn") : Ui.tr("slot.fuel") : makes ? Ui.tr("slot.charge") : b instanceof AutoBenchBE a && a.recipe() instanceof Making r && hoveredSlot.index < r.in().size() && r.in().get(hoveredSlot.index).getItems().length > 0 ? Component.literal(r.in().get(hoveredSlot.index).count() + " ").append(r.in().get(hoveredSlot.index).getItems()[0].getHoverName()) : null;
            if (c != null) g.renderTooltip(font, c, mx, my);
        }
    }
}
