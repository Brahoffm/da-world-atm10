package com.daworld.ironstar.client;

import com.daworld.ironstar.machine.*;
import com.daworld.ironstar.block.GiantBlocks.Room;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.Locale;

/** The Leviathan's window: tanks on the left, the stage it is at and what the next one needs on the right */
public class PlatformScreen extends AbstractContainerScreen<PlatformMenu> {
    private static final int TY = 22, TH = 92, A = 104, BX = 104, BY = 97; private Component tip; private boolean info;
    public PlatformScreen(PlatformMenu m, Inventory inv, Component t) { super(m, inv, t); imageWidth = 292; imageHeight = 238; }
    private boolean gathering() { return !menu.building() && !menu.folding() && menu.be.gathering() && !(info && menu.be.picked() == null); }
    private static Component name(Room r) { return Ui.tr("room." + r.getSerializedName()); }
    /** the room at this circuit slot, if it is not built yet */
    private Room missing(double mx, double my) { for (Room r : Room.values()) { var s = menu.slots.get(PlatformMenu.ROOMS + r.ordinal()); if (!s.isActive() && Ui.in(mx, my, leftPos + s.x, topPos + s.y, 16, 16)) return r; } return null; }
    private static final int[] ORDER = {0, 1, 2, 3};
    @Override protected void renderBg(GuiGraphics g, float pt, int mx, int my) {
        int x = leftPos, y = topPos, n = menu.stage(); tip = null; Ui.window(g, x, y, imageWidth, imageHeight); for (var s : menu.slots) { Ui.slot(g, x + s.x, y + s.y); if (!s.isActive()) { g.fill(x + s.x, y + s.y, x + s.x + 16, y + s.y + 16, 0xFF1E252B); if (s.index < PlatformMenu.SUPPLIES) { Room r = Room.values()[s.index - PlatformMenu.ROOMS]; boolean on = menu.be.picked() == r, may = menu.be.lacks(r) == null; if (on || may) Ui.box(g, x + s.x - 1, y + s.y - 1, 18, 18, 0xFF1E252B, on ? Ui.AMBER : 0xFF62727F); g.drawCenteredString(font, "+", x + s.x + 8, y + s.y + 4, on ? Ui.AMBER : may ? Ui.TEXT : 0xFF3E4A54); } } else if (s.index >= PlatformMenu.ROOMS && s.index < PlatformMenu.OWN) { int k = (s.index - PlatformMenu.ROOMS) % 7; if (!s.hasItem()) { if (s.index < PlatformMenu.SUPPLIES) g.drawCenteredString(font, Ui.tr("room." + Room.values()[k].getSerializedName()).getString(1), x + s.x + 8, y + s.y + 4, 0xFF62727F); else { g.setColor(1, 1, 1, .3f); com.mojang.blaze3d.systems.RenderSystem.enableBlend(); g.renderFakeItem(new ItemStack(com.daworld.ironstar.Reg5.SUPPLY.get(Room.values()[k]).get()), x + s.x, y + s.y); g.setColor(1, 1, 1, 1); g.pose().pushPose(); g.pose().translate(0, 0, 160); g.fill(x + s.x, y + s.y, x + s.x + 16, y + s.y + 16, 0xA01E252B); g.pose().popPose(); } } if (s.index >= PlatformMenu.SUPPLIES && menu.left(k) > 0) g.fill(x + s.x, y + s.y + 17, x + s.x + Math.max(1, 16 * menu.left(k) / 1000), y + s.y + 18, Ui.GREEN); } } Ui.catalyst(g, x, y, menu.slots.getLast(), menu.be, menu.burn.get()); var in = minecraft.player.getInventory();
        for (int k : ORDER) Ui.tank(g, x + 9 + k * 19, y + TY, 16, TH, menu.be.tanks[k].getFluid(), menu.be.tanks[k].getCapacity()); Ui.power(g, x + 87, y + TY, 7, TH, menu.energy(), PlatformBE.POWER);
        // the four stages as steps going up
        for (int k = 0; k < 4; k++) { int sx = x + A + k * 45, c = k < n ? Ui.GREEN : k == n && menu.building() ? Ui.AMBER : 0xFF3E4A54; Ui.box(g, sx, y + 22, 43, 13, k < n ? 0xFF1C3324 : Ui.DARK, c); g.drawCenteredString(font, Ui.tr("leviathan.stage." + (k + 1)), sx + 22, y + 25, k < n ? Ui.GREEN : k == n ? Ui.TEXT : Ui.DIM); if (Ui.in(mx, my, sx, y + 22, 43, 13)) tip = Ui.tr("leviathan.what." + (k + 1)); }
        Room pick = menu.be.picked();
        if (menu.building() || menu.folding()) {
            g.drawCenteredString(font, Ui.tr(menu.folding() ? "leviathan.folding" : "leviathan.building"), x + A + 89, y + 52, Ui.AMBER); Ui.box(g, x + A, y + 66, 178, 11, Ui.DARK, Ui.EDGE); g.fillGradient(x + A + 1, y + 67, x + A + 1 + 176 * menu.done() / 1000, y + 76, 0xFFFFD27A, 0xFFD8781E); g.drawCenteredString(font, menu.done() / 10 + "%", x + A + 89, y + 68, Ui.TEXT);
        } else if (gathering()) {
            List<ItemStack> need = menu.be.needs(); boolean any = minecraft.player.hasInfiniteMaterials(), all = true;
            for (int k = 0; k < need.size(); k++) {
                ItemStack i = need.get(k); int got = menu.be.given(k), have = RigBE.count(in, i), left = i.getCount() - got; any |= have > 0 && left > 0; all &= left <= have; int ix = x + A + k % 4 * 45, iy = y + 39 + k / 4 * 28; Ui.box(g, ix, iy, 43, 26, Ui.DARK, left <= 0 ? Ui.GREEN : have >= left ? Ui.AMBER : 0xFF3E4A54);
                g.renderItem(i, ix + 13, iy + 1); g.pose().pushPose(); g.pose().translate(0, 0, 200); g.drawCenteredString(font, got + "/" + i.getCount(), ix + 22, iy + 17, left <= 0 ? Ui.GREEN : have >= left ? Ui.TEXT : Ui.RED); g.pose().popPose(); if (Ui.in(mx, my, ix, iy, 43, 26)) tip = left <= 0 ? Ui.tr("leviathan.got", i.getHoverName()) : Ui.tr("rig.have", i.getHoverName(), have, left);
            }
            Component no = pick == null ? null : menu.be.lacks(pick); any &= no == null; boolean o = Ui.in(mx, my, x + BX, y + BY, 133, 17); Ui.box(g, x + BX, y + BY, 133, 17, any ? o ? 0xFF4A3A20 : 0xFF33291A : Ui.DARK, any ? Ui.AMBER : 0xFF3E4A54); g.drawCenteredString(font, no != null ? Ui.tr("room.later", no) : all || minecraft.player.hasInfiniteMaterials() ? Ui.tr("leviathan.raise", pick != null ? name(pick) : Ui.tr("leviathan.stage." + (n + 1))) : pick != null ? Ui.tr("room.load", name(pick)) : Ui.tr("leviathan.load"), x + BX + 66, y + BY + 5, any ? Ui.TEXT : Ui.DIM);
        } else {
            int b = y + 42; row(g, b, "leviathan.oil_left", Component.literal(String.format("%,d", menu.oil())), Ui.AMBER); row(g, b + 12, "leviathan.string", Component.literal(menu.done() / 10 + "%"), Ui.TEXT); row(g, b + 24, "leviathan.makes", Component.literal(String.format("%,d FE/t", menu.makes())), Ui.TEXT); row(g, b + 36, "leviathan.reach", Component.literal((menu.be.reach() * 2 + 1) + " x " + (menu.be.reach() * 2 + 1)), Ui.TEXT);
        }
        Ui.mode(g, x + 245, y + 98, menu.mode(), Ui.in(mx, my, x + 245, y + 98, 16, 16)); boolean o = Ui.in(mx, my, x + 266, y + 98, 16, 16); Ui.box(g, x + 266, y + 98, 16, 16, menu.export() ? 0xFF33291A : Ui.DARK, menu.export() ? Ui.AMBER : o ? 0xFFFFFFFF : 0xFF3E4A54); Ui.bolt(g, x + 268, y + 100, menu.export() ? Ui.AMBER : 0xFF62727F);
        g.fill(x + 8, y + 147, x + imageWidth - 8, y + 148, 0xFF3E4A54);
        // under a stage's parts: how far the string is
        if (n >= 3) { Ui.box(g, x + 237, y + 124, 45, 16, Ui.DARK, 0xFF3E4A54); int d = !menu.building() && !menu.folding() ? menu.done() : 0; g.fill(x + 238, y + 138, x + 238 + 43 * d / 1000, y + 139, Ui.AMBER); g.drawCenteredString(font, d / 10 + "%", x + 260, y + 128, d == 1000 ? Ui.GREEN : Ui.AMBER); if (Ui.in(mx, my, x + 237, y + 124, 45, 16)) tip = Ui.tr("leviathan.string"); }
    }
    private void row(GuiGraphics g, int y, String k, Component v, int c) { g.drawString(font, Ui.tr(k), leftPos + A, y, Ui.DIM, false); g.drawString(font, v, leftPos + A + 178 - font.width(v), y, c, false); }
    @Override protected void renderLabels(GuiGraphics g, int mx, int my) {
        g.drawString(font, title, 9, 5, Ui.AMBER, false); HeatBE.Status s = menu.status(); Component t = Ui.tr("status." + s.name().toLowerCase(Locale.ROOT)); g.drawString(font, t, imageWidth - 9 - font.width(t), 5, s == HeatBE.Status.WORKING ? Ui.GREEN : s == HeatBE.Status.PAUSED || s == HeatBE.Status.RAISING || s == HeatBE.Status.NO_PARTS ? Ui.DIM : Ui.RED, false);
    }
    @Override public boolean mouseClicked(double mx, double my, int b) {
        int id = -1; for (int k = 0; k < 4; k++) if (Ui.in(mx, my, leftPos + 9 + k * 19, topPos + TY, 16, TH)) id = k; for (int k = 0; k < 4; k++) if (Ui.in(mx, my, leftPos + A + k * 45, topPos + 22, 43, 13)) { info = k < menu.stage(); id = PlatformMenu.PLATFORM; } Room m = missing(mx, my); if (m != null) { info = false; id = PlatformMenu.ROOM + m.ordinal(); } if (gathering() && Ui.in(mx, my, leftPos + BX, topPos + BY, 133, 17)) id = PlatformMenu.LOAD; if (Ui.in(mx, my, leftPos + 245, topPos + 98, 16, 16)) id = PlatformMenu.MODE; if (Ui.in(mx, my, leftPos + 266, topPos + 98, 16, 16)) id = PlatformMenu.EXPORT;
        if (id < 0) return super.mouseClicked(mx, my, b); if (id > 3) Ui.click(id == PlatformMenu.LOAD ? 1 : 1.2f); minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id); return true;
    }
    @Override public void render(GuiGraphics g, int mx, int my, float pt) {
        super.render(g, mx, my, pt); int x = leftPos, y = topPos; if (menu.getCarried().isEmpty() && Ui.catalystTip(g, font, x, y, mx, my, menu.slots.getLast(), menu.be, menu.burn.get(), "leviathan")) return; for (Room r : Room.values()) { var s = menu.slots.get(PlatformMenu.SUPPLIES + r.ordinal()); if (menu.getCarried().isEmpty() && s.isActive() && Ui.in(mx, my, x + s.x, y + s.y, 16, 18)) { int k = menu.left(r.ordinal()); g.renderComponentTooltip(font, List.of(new ItemStack(com.daworld.ironstar.Reg5.SUPPLY.get(r).get()).getHoverName().copy().withColor(Ui.AMBER), Ui.tr("room." + r.getSerializedName()), k > 0 ? Ui.tr("room.left", (k * 60 + 999) / 1000).withColor(Ui.GREEN) : Ui.tr("room.none").withColor(Ui.DIM), Ui.tr("room.hour").withColor(Ui.DIM)), mx, my); return; } } for (Room r : Room.values()) { var s = menu.slots.get(PlatformMenu.ROOMS + r.ordinal()); if (menu.getCarried().isEmpty() && Ui.in(mx, my, x + s.x, y + s.y, 16, 16)) { java.util.List<Component> l = new java.util.ArrayList<>(); l.add(Ui.tr("room." + r.getSerializedName()).withColor(Ui.AMBER)); if (!s.isActive()) { l.add(PlatformBE.about(r, 4).copy().withColor(Ui.DIM)); Component no = menu.be.lacks(r); l.add(no != null ? Ui.tr("room.later", no).withColor(Ui.RED) : Ui.tr("room.pick").withColor(Ui.GREEN)); } else { if (s.hasItem()) l.add(s.getItem().getHoverName()); l.add(PlatformBE.about(r, s.hasItem() ? PlatformBE.tier(s.getItem()) + (menu.left(r.ordinal()) > 0 ? 2 : 0) : 0).copy().withColor(s.hasItem() ? Ui.GREEN : Ui.DIM)); if (!s.hasItem()) { l.add(Ui.tr("room.would").withColor(Ui.DIM)); l.add(PlatformBE.about(r, 4).copy().withColor(Ui.DIM)); } l.add(Ui.tr("room.keeps").withColor(Ui.DIM)); } g.renderComponentTooltip(font, l, mx, my); return; } } renderTooltip(g, mx, my); if (tip != null) { g.renderTooltip(font, font.split(tip, 200), mx, my); return; }
        if (Ui.in(mx, my, x + 87, y + TY, 7, TH)) g.renderTooltip(font, Component.translatable("ironstar.energy", String.format("%,d", menu.energy()), String.format("%,d", PlatformBE.POWER)), mx, my); if (Ui.in(mx, my, x + 245, y + 98, 16, 16)) g.renderTooltip(font, Ui.tr("mode." + menu.mode()), mx, my); if (Ui.in(mx, my, x + 266, y + 98, 16, 16)) g.renderTooltip(font, Ui.tr(menu.export() ? "leviathan.export.on" : "leviathan.export.off"), mx, my);
        for (int k = 0; k < 4; k++) if (Ui.in(mx, my, x + 9 + k * 19, y + TY, 16, TH)) { var f = menu.be.tanks[k].getFluid(); g.renderComponentTooltip(font, List.of(f.isEmpty() ? Ui.tr("tank.empty") : f.getHoverName(), Ui.tr("tank.amount", String.format("%,d", f.getAmount()), String.format("%,d", menu.be.tanks[k].getCapacity())).withColor(Ui.DIM), Ui.tr("leviathan.tank." + k).withColor(Ui.DIM)), mx, my); }
        if (menu.getCarried().isEmpty() && hoveredSlot != null && !hoveredSlot.hasItem() && hoveredSlot.index < PlatformMenu.ROOMS) g.renderTooltip(font, Ui.tr(hoveredSlot.index == 0 ? "leviathan.head" : hoveredSlot.index < 7 ? "leviathan.store" : "slot.upgrade"), mx, my);
    }
}
