package com.daworld.ironstar.client;

import com.daworld.ironstar.machine.*;
import com.daworld.ironstar.net.Net;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.math.Axis;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

/** The Works Controller: the plans it knows, what each needs, and a model of it that turns */
public class PlanScreen extends AbstractContainerScreen<PlanMenu> {
    private static int pick; private float spin; private Component tip;
    public PlanScreen(PlanMenu m, Inventory inv, Component t) { super(m, inv, t); imageWidth = 330; imageHeight = 196; }
    static void pick(int n) { pick = n; }
    private Works now() { var all = PlanMenu.plans(minecraft.level, menu.at); Works w = Works.values()[pick]; if (!all.isEmpty() && !all.contains(w)) pick = (w = all.get(0)).ordinal(); return w; }
    private boolean has() { if (minecraft.player.hasInfiniteMaterials()) return true; for (ItemStack s : now().parts()) if (RigBE.count(minecraft.player.getInventory(), s) < s.getCount()) return false; return true; }
    @Override protected void renderBg(GuiGraphics g, float pt, int mx, int my) {
        int x = leftPos, y = topPos; tip = null; spin += .6f * pt; Ui.window(g, x, y, imageWidth, imageHeight);
        Works w = now(); int row = 0; for (Works v : PlanMenu.plans(minecraft.level, menu.at)) { int k = v.ordinal(), b = y + 22 + row++ * 12; boolean o = Ui.in(mx, my, x + 8, b, 102, 11); Ui.box(g, x + 8, b, 102, 11, k == pick ? 0xFF33291A : Ui.DARK, k == pick ? Ui.AMBER : o ? 0xFFFFFFFF : 0xFF3E4A54); g.drawString(font, Component.translatable("block.ironstar." + v.id()), x + 12, b + 2, k == pick ? Ui.TEXT : Ui.DIM, false); }
        int a = x + 116; Ui.box(g, a, y + 22, 112, 166, Ui.DARK, Ui.EDGE);
        // the model
        g.enableScissor(a + 1, y + 23, a + 111, y + 187); var p = g.pose(); p.pushPose(); p.translate(a + 56, y + 108, 200); float s = 92f / (float) Math.max(w.tall * 1.15, Math.hypot(w.wide, w.deep)); p.scale(s, -s, s); p.mulPose(Axis.XP.rotationDegrees(24)); p.mulPose(Axis.YP.rotationDegrees(spin + 200)); p.translate(-.5, -w.tall / 2f, -w.deep / 2f);
        Lighting.setupFor3DItems(); WorksArt.plan(w, Direction.NORTH, p, g.bufferSource(), LightTexture.FULL_BRIGHT, 0xFFFFFF, 255, spin * 2); g.flush(); p.popPose(); g.disableScissor();
        g.drawString(font, w.wide + " x " + w.deep + " x " + w.tall, a + 5, y + 26, Ui.DIM, false);
        int c = x + 234; g.drawWordWrap(font, Ui.tr("works." + w.id()), c, y + 22, 90, Ui.TEXT); int sy = y + 98;
        var need = w.parts(); for (int k = 0; k < need.size(); k++) { ItemStack i = need.get(k); int have = RigBE.count(minecraft.player.getInventory(), i); boolean ok = have >= i.getCount() || minecraft.player.hasInfiniteMaterials(); int ix = c + k % 2 * 45, iy = sy + k / 2 * 19; g.renderItem(i, ix, iy); g.drawString(font, "x" + i.getCount(), ix + 18, iy + 5, ok ? Ui.GREEN : Ui.RED, false); if (Ui.in(mx, my, ix, iy, 44, 18)) tip = Ui.tr("rig.have", i.getHoverName(), have, i.getCount()); }
        boolean ok = has(), over = Ui.in(mx, my, c, y + 170, 88, 17); Ui.box(g, c, y + 170, 88, 17, ok ? over ? 0xFF4A3A20 : 0xFF33291A : Ui.DARK, ok ? Ui.AMBER : 0xFF3E4A54); g.drawCenteredString(font, Ui.tr("rig.build"), c + 44, y + 175, ok ? Ui.TEXT : Ui.DIM);
    }
    @Override protected void renderLabels(GuiGraphics g, int mx, int my) { g.drawString(font, title, 9, 5, Ui.AMBER, false); }
    @Override public void render(GuiGraphics g, int mx, int my, float pt) { super.render(g, mx, my, pt); if (tip != null) g.renderTooltip(font, tip, mx, my); }
    @Override public boolean mouseClicked(double mx, double my, int b) {
        var all = PlanMenu.plans(minecraft.level, menu.at); for (int k = 0; k < all.size(); k++) if (Ui.in(mx, my, leftPos + 8, topPos + 22 + k * 12, 102, 11)) { pick = all.get(k).ordinal(); Ui.click(1.3f); return true; }
        if (has() && Ui.in(mx, my, leftPos + 234, topPos + 170, 88, 17)) { Ui.click(1); PacketDistributor.sendToServer(new Net.Raise(menu.at, now().id())); return true; } return super.mouseClicked(mx, my, b);
    }
}
