package com.daworld.ironstar.client;

import com.daworld.ironstar.machine.HeatBE;
import com.daworld.ironstar.machine.Rig;
import com.daworld.ironstar.machine.RigBE;
import com.daworld.ironstar.machine.RigMenu;
import com.daworld.ironstar.machine.WorksMenu;
import com.daworld.ironstar.net.Net;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;
import java.util.Locale;

/** The Field Controller: two plans to pick from, and later the rig's slots, tanks and what lies below it. */
public class RigScreen extends AbstractContainerScreen<RigMenu> {
    private static final int TY = 34, TH = 60, PX = 180; private static final Rig[] PLANS = {Rig.CORE_DRILL, Rig.PUMPJACK};
    private Component tip;
    public RigScreen(RigMenu m, Inventory inv, Component t) { super(m, inv, t); imageWidth = m.kind == null ? 258 : 194; imageHeight = m.kind == null ? 214 : 194; }
    /** number of the tank, or -1 */
    private int[] tanks() { return menu.kind == Rig.PUMPJACK ? new int[]{RigBE.FEED, RigBE.OIL, RigBE.GAS, RigBE.BRINE, RigBE.SEEP} : new int[]{RigBE.FEED}; }
    private int tx(int k) { return menu.kind == Rig.PUMPJACK && k > 0 ? 46 + (k - 1) * 26 : 14; }
    private int modeX() { return menu.kind == Rig.CORE_DRILL ? 84 : 154; }
    private int modeY() { return menu.kind == Rig.CORE_DRILL ? 66 : 76; }
    private int px(int k) { return leftPos + 9 + k * 121; }
    private boolean has(Rig r) { if (minecraft.player.hasInfiniteMaterials()) return true; for (ItemStack s : r.parts()) if (RigBE.count(minecraft.player.getInventory(), s) < s.getCount()) return false; return true; }

    @Override protected void renderBg(GuiGraphics g, float pt, int mx, int my) {
        int x = leftPos, y = topPos; tip = null; Ui.window(g, x, y, imageWidth, imageHeight); Ui.slots(g, x, y, menu.slots);
        if (menu.kind == null) {
            for (int k = 0; k < 2; k++) {
                Rig r = PLANS[k]; int a = px(k), b = y + 22; Ui.box(g, a, b, 118, 102, Ui.PLATE, Ui.EDGE); g.drawString(font, Ui.tr("rig." + r.getSerializedName()), a + 6, b + 6, Ui.AMBER, false); g.drawString(font, r.wide + " x " + r.deep + " x " + r.tall, a + 6, b + 17, Ui.DIM, false);
                List<ItemStack> need = r.parts(); for (int i = 0; i < need.size(); i++) { ItemStack s = need.get(i); int sx = a + 6 + i % 3 * 36, sy = b + 30 + i / 3 * 21; g.renderItem(s, sx, sy); int have = RigBE.count(minecraft.player.getInventory(), s); g.drawString(font, "x" + s.getCount(), sx + 18, sy + 5, have >= s.getCount() || minecraft.player.hasInfiniteMaterials() ? Ui.GREEN : Ui.RED, false); if (Ui.in(mx, my, sx, sy, 34, 18)) tip = Ui.tr("rig.have", s.getHoverName(), have, s.getCount()); }
                boolean ok = has(r), over = Ui.in(mx, my, a + 6, b + 80, 106, 16); Ui.box(g, a + 6, b + 80, 106, 16, ok ? over ? 0xFF4A3A20 : 0xFF33291A : Ui.DARK, ok ? Ui.AMBER : 0xFF3E4A54); g.drawCenteredString(font, Ui.tr("rig.build"), a + 59, b + 84, ok ? Ui.TEXT : Ui.DIM);
            }
            return;
        }
        int[] t = tanks(); for (int k = 0; k < t.length; k++) { Ui.tank(g, x + tx(k), y + TY, 20, TH, menu.rig.tanks[t[k]].getFluid(), RigBE.ROOM); if (menu.kind == Rig.PUMPJACK && k > 0) g.fill(x + tx(k), y + TY + TH + 2, x + tx(k) + 20, y + TY + TH + 5, PORT[k]); }
        Ui.power(g, x + PX, y + TY, 7, TH, menu.energy(), menu.rig.cell.getMaxEnergyStored());
        int bx = menu.kind == Rig.PUMPJACK ? 46 : 14, bw = 162 - (bx - 14); Ui.box(g, x + (menu.kind == Rig.CORE_DRILL ? 70 : bx), y + (menu.kind == Rig.CORE_DRILL ? 49 : 27), menu.kind == Rig.CORE_DRILL ? 32 : 98, 5, Ui.DARK, 0xFF3E4A54);
        int w = menu.kind == Rig.CORE_DRILL ? 30 : 96, q = Math.round(w * menu.progress()); g.fill(x + (menu.kind == Rig.CORE_DRILL ? 71 : bx + 1), y + (menu.kind == Rig.CORE_DRILL ? 50 : 28), x + (menu.kind == Rig.CORE_DRILL ? 71 : bx + 1) + q, y + (menu.kind == Rig.CORE_DRILL ? 53 : 31), Ui.AMBER);
        Ui.mode(g, x + modeX(), y + modeY(), menu.mode(), Ui.in(mx, my, x + modeX(), y + modeY(), 16, 16)); if (Ui.in(mx, my, x + modeX(), y + modeY(), 16, 16)) tip = Ui.tr("mode." + menu.mode());
        g.fill(x + 8, y + 108, x + imageWidth - 8, y + 109, 0xFF3E4A54);
        for (int k = 0; k < t.length; k++) if (Ui.in(mx, my, x + tx(k), y + TY, 20, TH)) { FluidStack f = menu.rig.tanks[t[k]].getFluid(); lines = List.of(f.isEmpty() ? Ui.tr("rig.tank." + k) : f.getHoverName(), Ui.tr("tank.amount", String.format("%,d", f.getAmount()), String.format("%,d", RigBE.ROOM)).withColor(Ui.DIM), Ui.tr(k == 0 ? menu.kind == Rig.PUMPJACK ? menu.opened() ? "rig.opened" : "rig.feed.pump" : "rig.feed.drill" : "rig.port." + k).withColor(Ui.DIM)); }
        if (Ui.in(mx, my, x + PX, y + TY, 7, TH)) tip = Component.translatable("ironstar.energy", String.format("%,d", menu.energy()), String.format("%,d", menu.rig.cell.getMaxEnergyStored()));
    }
    /** the coloured rings on the ports */
    static final int[] PORT = {0, 0xFF2B211C, 0xFFD8E2E4, 0xFF5FB4C9, 0xFF6FD36A};
    private List<Component> lines = List.of();
    @Override protected void renderLabels(GuiGraphics g, int mx, int my) {
        g.drawString(font, title, 9, 5, Ui.AMBER, false); if (menu.kind == null) { return; }
        HeatBE.Status s = menu.status(); Component t = Ui.tr("status." + s.name().toLowerCase(Locale.ROOT)); g.drawString(font, t, imageWidth - 9 - font.width(t), 5, s == HeatBE.Status.WORKING ? Ui.GREEN : s == HeatBE.Status.RAISING || s == HeatBE.Status.PAUSED ? Ui.DIM : Ui.RED, false);
        Component below = menu.kind == Rig.CORE_DRILL ? menu.was() == 0 ? Ui.tr("rig.no_pressium") : Ui.tr("rig.pressium", String.format("%,d", menu.left())) : menu.was() == 0 ? Ui.tr("rig.no_oil") : Ui.tr("rig.oil", String.format("%,d", menu.left()), 100L * menu.left() / menu.was());
        g.drawString(font, font.substrByWidth(below, 170).getString(), 14, menu.kind == Rig.CORE_DRILL ? 97 : 18, Ui.TEXT, false);
    }
    @Override public boolean mouseClicked(double mx, double my, int b) {
        if (menu.kind == null) { for (int k = 0; k < 2; k++) if (Ui.in(mx, my, px(k) + 6, topPos + 102, 106, 16) && has(PLANS[k])) { minecraft.getSoundManager().play(net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK, 1)); PacketDistributor.sendToServer(new Net.Build(menu.rig.getBlockPos(), PLANS[k].getSerializedName())); return true; } }
        else { if (Ui.in(mx, my, leftPos + modeX(), topPos + modeY(), 16, 16)) { Ui.click(1.2f); minecraft.gameMode.handleInventoryButtonClick(menu.containerId, WorksMenu.MODE); return true; } int[] t = tanks(); for (int k = 0; k < t.length; k++) if (Ui.in(mx, my, leftPos + tx(k), topPos + TY, 20, TH)) { minecraft.gameMode.handleInventoryButtonClick(menu.containerId, t[k]); return true; } }
        return super.mouseClicked(mx, my, b);
    }
    @Override public void render(GuiGraphics g, int mx, int my, float pt) {
        lines = List.of(); super.render(g, mx, my, pt); renderTooltip(g, mx, my); if (tip != null) g.renderTooltip(font, tip, mx, my); else if (!lines.isEmpty()) g.renderComponentTooltip(font, lines, mx, my);
        if (menu.kind == Rig.CORE_DRILL && menu.getCarried().isEmpty() && hoveredSlot != null && hoveredSlot.index == 0 && !hoveredSlot.hasItem()) g.renderTooltip(font, Ui.tr("rig.head"), mx, my);
        if (menu.kind != null && menu.getCarried().isEmpty() && hoveredSlot != null && !hoveredSlot.hasItem() && hoveredSlot.index < menu.slots.size() - 36 && hoveredSlot.index >= menu.slots.size() - 38) g.renderTooltip(font, Ui.tr("slot.upgrade"), mx, my);
    }
}
