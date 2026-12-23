package com.daworld.starhold.client;

import com.daworld.starhold.*;
import com.daworld.starhold.silo.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.*;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.*;

/** Before it stands: which silo, and what it still needs. After that: how much is in it */
public class SiloScreen extends AbstractContainerScreen<SiloMenu> {
    private record Button(int id, int x, int y, int w, MutableComponent text, boolean on, boolean can, Component tip) { }
    private long sure;
    public SiloScreen(SiloMenu m, Inventory inv, Component t) { super(m, inv, t); imageWidth = 200; imageHeight = 214; }
    private static String n(long v) { return String.format("%,d", v); }
    private List<Button> buttons() {
        List<Button> l = new ArrayList<>(); SiloBE b = menu.silo; if (b == null) return l;
        if (!b.begun()) { for (Silo s : Silo.values()) l.add(new Button(s.ordinal(), 10 + 46 * s.ordinal(), 20, 43, Ui.tr("silo.short." + s.getSerializedName()), b.kind == s, b.refusal(s) == null, b.refusal(s) == null ? Ui.tr("silo.for." + s.getSerializedName(), n(s.buckets)) : b.refusal(s))); l.add(new Button(SiloMenu.LOAD, 10, 107, 100, Ui.tr("silo.load"), true, true, Ui.tr("silo.load.tip"))); }
        else if (b.stands()) { boolean lock = !b.tank.lock().isEmpty(), now = System.currentTimeMillis() - sure < 4000; l.add(new Button(SiloMenu.LOCK, 44, 84, 70, Ui.tr(lock ? "silo.locked" : "silo.lock"), lock, lock || !b.tank.isEmpty(), Ui.tr("silo.lock.tip"))); l.add(new Button(SiloMenu.FOLD, 118, 84, 72, Ui.tr(now ? "silo.sure" : "silo.fold"), now, true, Ui.tr("silo.fold.tip"))); }
        return l;
    }
    @Override protected void renderBg(GuiGraphics g, float pt, int mx, int my) {
        int x = leftPos, y = topPos; Ui.window(g, x, y, imageWidth, imageHeight); Ui.slots(g, x, y, menu.slots); for (Button b : buttons()) Ui.button(g, x + b.x, y + b.y, b.w, 14, b.text, b.on, b.can, Ui.in(mx, my, x + b.x, y + b.y, b.w, 14)); SiloBE b = menu.silo; if (b == null) return;
        if (!b.begun()) { List<ItemStack> need = b.kind.parts(); for (int k = 0; k < need.size(); k++) { int q = x + 10 + 37 * k; boolean ok = b.given(k) >= need.get(k).getCount(); Ui.box(g, q, y + 64, 33, 34, Ui.DARK, ok ? Ui.GREEN : 0xFF3E4A54); g.renderFakeItem(need.get(k), q + 8, y + 67); } return; }
        if (!b.stands()) { Ui.box(g, x + 10, y + 60, 180, 12, Ui.DARK, Ui.EDGE); g.fill(x + 12, y + 62, x + 12 + (int) (176 * b.progress()), y + 70, Ui.AMBER); return; }
        // the gauge, with a mark at every quarter
        Ui.box(g, x + 10, y + 22, 26, 100, Ui.DARK, Ui.EDGE); FluidStack f = b.tank.getFluid(); int h = f.isEmpty() ? 0 : Math.clamp((int) (98L * b.tank.getFluidAmount() / Math.max(1, b.tank.getCapacity())), 1, 98);
        if (h > 0) { var s = Renderers.sprite(f); int c = Renderers.color(f); g.enableScissor(x + 11, y + 121 - h, x + 35, y + 121); for (int q = 0; q < 7; q++) for (int k = 0; k < 2; k++) g.blit(x + 11 + 16 * k, y + 105 - 16 * q, 0, 16, 16, s, (c >> 16 & 255) / 255f, (c >> 8 & 255) / 255f, (c & 255) / 255f, 1); g.disableScissor(); }
        for (int q = 1; q < 4; q++) g.fill(x + 11, y + 22 + 25 * q, x + (q == 2 ? 23 : 18), y + 23 + 25 * q, 0xC0B4C2CC);
    }
    @Override protected void renderLabels(GuiGraphics g, int mx, int my) {
        SiloBE b = menu.silo; if (b == null) return; g.drawString(font, b.begun() ? b.kind.title() : title, 8, 5, Ui.AMBER, false);
        if (!b.begun()) {
            int y = 39; for (var s : font.split(Ui.tr("silo.for." + b.kind.getSerializedName(), n(b.kind.buckets)), 180)) { g.drawString(font, s, 10, y, Ui.TEXT, false); y += 10; }
            List<ItemStack> need = b.kind.parts(); g.pose().pushPose(); g.pose().scale(.75f, .75f, 1); for (int k = 0; k < need.size(); k++) { String s = b.given(k) + "/" + need.get(k).getCount(); boolean ok = b.given(k) >= need.get(k).getCount(); g.drawString(font, s, (int) ((26.5f + 37 * k) / .75f) - font.width(s) / 2, (int) (87 / .75f), ok ? Ui.GREEN : Ui.TEXT, false); } g.pose().popPose();
        } else if (!b.stands()) g.drawString(font, Ui.tr(b.phase == SiloBE.Phase.BUILDING ? "silo.building" : "silo.folding", Math.round(b.progress() * 100)), 10, 46, Ui.TEXT, false);
        else { FluidStack f = b.tank.getFluid(); g.drawString(font, font.plainSubstrByWidth((f.isEmpty() ? Ui.tr("silo.empty") : f.getHoverName()).getString(), 146), 44, 24, f.isEmpty() ? Ui.DIM : Ui.TEXT, false); g.drawString(font, Ui.tr("silo.amount", n(b.tank.getFluidAmount() / 1000)), 44, 38, Ui.AMBER, false); g.drawString(font, Ui.tr("silo.room", n(b.tank.getCapacity() / 1000)), 44, 50, Ui.DIM, false); if (!f.isEmpty()) g.drawString(font, Ui.tr("silo.full", String.format("%.1f", 100. * b.tank.getFluidAmount() / b.tank.getCapacity())), 44, 62, Ui.DIM, false); }
        var kit = Ui.tr(b.begun() ? "silo.kit" : "silo.kit.short"); g.drawString(font, kit, 170 - font.width(kit), 110, b.boosted() ? Ui.GREEN : Ui.DIM, false);
    }
    @Override public void render(GuiGraphics g, int mx, int my, float pt) {
        super.render(g, mx, my, pt); renderTooltip(g, mx, my); SiloBE b = menu.silo; if (b == null || !menu.getCarried().isEmpty()) return;
        for (Button q : buttons()) if (Ui.in(mx, my, leftPos + q.x, topPos + q.y, q.w, 14)) { g.renderTooltip(font, font.split(q.tip.copy().withColor(q.can ? Ui.TEXT : Ui.RED), 190), mx, my); return; }
        if (!b.begun()) { List<ItemStack> need = b.kind.parts(); for (int k = 0; k < need.size(); k++) if (Ui.in(mx, my, leftPos + 10 + 37 * k, topPos + 64, 33, 34)) g.renderTooltip(font, need.get(k), mx, my); }
        if (hoveredSlot != null && hoveredSlot.index == 0) { boolean stuck = b.boosted() && b.tank.getFluidAmount() > b.kind.room(false); if (stuck || !hoveredSlot.hasItem()) g.renderTooltip(font, font.split(Ui.tr(stuck ? "silo.kit.stuck" : "silo.kit.tip").withColor(stuck ? Ui.RED : Ui.TEXT), 190), mx, my + (stuck ? 34 : 0)); }
    }
    @Override public boolean mouseClicked(double mx, double my, int k) {
        for (Button b : buttons()) if (Ui.in(mx, my, leftPos + b.x, topPos + b.y, b.w, 14)) { if (b.can) { Ui.click(); if (b.id == SiloMenu.FOLD && System.currentTimeMillis() - sure >= 4000) sure = System.currentTimeMillis(); else { sure = 0; minecraft.gameMode.handleInventoryButtonClick(menu.containerId, b.id); } } return true; }
        return super.mouseClicked(mx, my, k);
    }
}
