package com.daworld.starhold.client;

import com.daworld.starhold.belt.SorterMenu;
import com.daworld.starhold.line.Ghost;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class SorterScreen extends AbstractContainerScreen<SorterMenu> {
    public SorterScreen(SorterMenu m, Inventory inv, Component t) { super(m, inv, t); imageWidth = 180; imageHeight = 172; }
    @Override protected void renderBg(GuiGraphics g, float pt, int mx, int my) { Ui.window(g, leftPos, topPos, imageWidth, imageHeight); Ui.slots(g, leftPos, topPos, menu.slots); }
    @Override protected void renderLabels(GuiGraphics g, int mx, int my) { g.drawString(font, title, 8, 5, Ui.AMBER, false); g.drawString(font, Ui.tr("sorter.left"), 10, 28, Ui.TEXT, false); g.drawString(font, Ui.tr("sorter.right"), 10, 50, Ui.TEXT, false); g.drawString(font, Ui.tr("sorter.rest"), 10, 72, Ui.DIM, false); }
    @Override public void render(GuiGraphics g, int mx, int my, float pt) { super.render(g, mx, my, pt); renderTooltip(g, mx, my); if (menu.getCarried().isEmpty() && hoveredSlot instanceof Ghost s && !s.hasItem()) g.renderTooltip(font, font.split(Ui.tr("head.ghost").withColor(Ui.TEXT), 190), mx, my); }
}
