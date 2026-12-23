package com.daworld.ironstar.client;

import com.daworld.ironstar.machine.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import java.util.List;

public class DepotScreen extends AbstractContainerScreen<DepotMenu> {
    public DepotScreen(DepotMenu m, Inventory inv, Component t) { super(m, inv, t); imageWidth = 228; imageHeight = 236; }
    private int tx(int k) { return 178 + k % 2 * 22; }
    private int ty(int k) { return 36 + k / 2 * 58; }
    @Override protected void renderBg(GuiGraphics g, float pt, int mx, int my) {
        int x = leftPos, y = topPos; Ui.window(g, x, y, imageWidth, imageHeight); Ui.slots(g, x, y, menu.slots); for (int k = 0; k < 4; k++) Ui.tank(g, x + tx(k), y + ty(k), 20, 54, menu.be.tanks[k].getFluid(), DepotBE.ROOM);
        for (int k = 0; k < DepotBE.PAGES; k++) { boolean o = k == menu.page(); Ui.box(g, x + 9 + k * 22, y + 20, 20, 14, o ? 0xFF33291A : Ui.DARK, o ? Ui.AMBER : Ui.in(mx, my, x + 9 + k * 22, y + 20, 20, 14) ? 0xFFFFFFFF : 0xFF3E4A54); g.drawCenteredString(font, "" + (k + 1), x + 19 + k * 22, y + 23, o ? Ui.TEXT : Ui.DIM); }
    }
    @Override protected void renderLabels(GuiGraphics g, int mx, int my) { g.drawString(font, title, 9, 5, Ui.AMBER, false); }
    @Override public boolean mouseClicked(double mx, double my, int b) {
        for (int k = 0; k < 4; k++) { if (Ui.in(mx, my, leftPos + 9 + k * 22, topPos + 20, 20, 14)) { Ui.click(1.3f); minecraft.gameMode.handleInventoryButtonClick(menu.containerId, k); return true; } if (Ui.in(mx, my, leftPos + tx(k), topPos + ty(k), 20, 54)) { minecraft.gameMode.handleInventoryButtonClick(menu.containerId, 10 + k); return true; } } return super.mouseClicked(mx, my, b);
    }
    @Override public void render(GuiGraphics g, int mx, int my, float pt) {
        super.render(g, mx, my, pt); renderTooltip(g, mx, my); for (int k = 0; k < 4; k++) if (Ui.in(mx, my, leftPos + tx(k), topPos + ty(k), 20, 54)) { var f = menu.be.tanks[k].getFluid(); g.renderComponentTooltip(font, List.of(f.isEmpty() ? Ui.tr("tank.empty") : f.getHoverName(), Ui.tr("tank.amount", String.format("%,d", f.getAmount()), String.format("%,d", DepotBE.ROOM)).withColor(Ui.DIM)), mx, my); }
    }
}
