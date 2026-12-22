package com.daworld.starwrought.client;

import com.daworld.starwrought.Starwrought;
import com.daworld.starwrought.machine.*;
import com.mojang.math.Axis;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.inventory.Slot;

import java.util.ArrayList;
import java.util.List;

/** The window of every machine: power on the left, inputs, a spell circle that lights up as the work gets done, results, and runes on the right. */
public class MachineScreen extends AbstractContainerScreen<MachineMenu> {
    static final ResourceLocation NEBULA = Starwrought.rl("textures/gui/nebula.png");
    static final int COPPER = 0xFFD67E40, AMBER = 0xFFFFB240, DARK = 0xFF14162A, TEXT = 0xFFF0EEFA, DIM = 0xFF9AA0BC;
    static final int BX = 8, BY = 26, BW = 9, BH = 66, CY = MachineMenu.MID_Y;
    /** the frame and the light of each stage's windows */
    private static final int[] EDGE = {COPPER, 0xFFD8B04A, 0xFFB08848}, LIT = {AMBER, 0xFF5AE4FF, 0xFFC886FF};
    private final int edge, lit, bx, cx; private final boolean big;

    // ---- the Sides panel, hanging off the left edge
    static final int PW = 94, PH = 140, CLX = 66, CLY = 80;
    private static boolean open;                                  // stays open from one machine to the next
    private record Cell(int x, int y, int size, Port port, int button, Component name) { boolean at(double mx, double my) { return mx >= x && mx < x + size && my >= y && my < y + size; } }
    private int px() { return leftPos - PW; }
    public List<net.minecraft.client.renderer.Rect2i> extraAreas() { return List.of(open ? new net.minecraft.client.renderer.Rect2i(px(), topPos + 8, PW, PH) : new net.minecraft.client.renderer.Rect2i(leftPos - 17, topPos + 8, 17, 18)); }
    public static void showSides(boolean on) { open = on; }
    /** the window makes room for the open panel when the game window is small */
    private void place() { leftPos = (width - imageWidth) / 2; if (open) leftPos = Math.max(leftPos, Math.min(PW + 2, width - imageWidth)); }
    @Override protected void init() { super.init(); place(); }
    private List<Cell> cells() {
        List<Cell> out = new ArrayList<>(); int x = px(), y = topPos + 26;
        if (menu.machine instanceof MultiBE m) {                                    // each layer that can hold a hatch, seen from above with the front at the bottom
            var c = m.casings(); String[][] sh = m.layout(); int n = m.span(), size = n > 5 ? 6 : n > 3 ? 8 : 12, col = 0, k = 0;
            for (int l = 0; l < sh.length; l++) {
                boolean any = false;
                for (int z = 0; z < sh[l].length; z++) for (int q = 0; q < sh[l][z].length(); q++) { char w = sh[l][z].charAt(q); if (w == 'N') out.add(new Cell(x + 5 + col * (n * size + 4) + (n - 1 - q) * size, y + (n - 1 - z) * size, size - 1, null, -1, title)); if (w != 'C' && w != 'L') continue; any = true;
                    var s = minecraft.level.getBlockState(c.get(k).pos());
                    out.add(new Cell(x + 5 + col * (n * size + 4) + (n - 1 - q) * size, y + (n - 1 - z) * size, size - 1, s.getBlock() instanceof HatchBlock ? s.getValue(HatchBlock.PORT) : null, 16 + 2 * k, Component.translatable("block.starwrought.rune_hatch"))); k++; }
                if (any) col++;
            }
        } else {
            int[][] at = {{1, 1}, {2, 2}, {0, 1}, {2, 1}, {1, 0}, {1, 2}};
            for (Port.Side s : Port.Side.values()) out.add(new Cell(x + 17 + at[s.ordinal()][0] * 20, y + at[s.ordinal()][1] * 20, 18, menu.machine.side(s), s.ordinal() * 2, Component.translatable("starwrought.side." + s.name().toLowerCase(java.util.Locale.ROOT))));
        }
        return out;
    }
    private void panel(GuiGraphics g, int mx, int my) {
        if (!open) { int x = leftPos - 17, y = topPos + 8; frame(g, x, y, 18, 18, DARK, edge); int i = 0; for (Port p : new Port[]{Port.INPUT, Port.OUTPUT, Port.POWER, Port.ANY}) { g.fill(x + 4 + i % 2 * 5, y + 4 + i / 2 * 5, x + 8 + i % 2 * 5, y + 8 + i / 2 * 5, p.color); i++; } return; }
        int x = px(), y = topPos + 8;
        frame(g, x, y, PW + 1, PH, DARK, edge);
        g.drawString(font, Component.translatable("starwrought.sides"), x + 6, y + 5, lit); g.drawString(font, "x", x + PW - 10, y + 4, DIM);
        boolean multi = menu.machine instanceof MultiBE, hatch = false;
        for (Cell c : cells()) {
            if (c.port == null) { g.fill(c.x, c.y, c.x + c.size, c.y + c.size, 0xFF23263C); if (c.button < 0) g.fill(c.x + 1, c.y + c.size / 2 - 1, c.x + c.size - 1, c.y + c.size / 2 + 2, lit); continue; }
            hatch = true; frame(g, c.x, c.y, c.size, c.size, c.port.color, c.at(mx, my) ? 0xFFFFFFFF : 0xFF0A0C1C);
            if (c.size > 6) g.drawString(font, String.valueOf(c.port.letter), c.x + (c.size - font.width(String.valueOf(c.port.letter)) + 1) / 2, c.y + (c.size - 7) / 2, c.port == Port.OFF ? DIM : 0xFF10121E, false);
        }
        if (multi && !hatch) { int l = 0; for (var line : font.split(Component.translatable("starwrought.sides.no_hatch"), PW - 10)) g.drawString(font, line, x + 6, y + 84 + 10 * l++, DIM); return; }
        int k = 0; for (Port p : Port.values()) { if (menu.machine instanceof CellBE && p == Port.POWER) continue; int yy = y + 84 + 11 * k++; g.fill(x + 6, yy, x + 14, yy + 8, p.color); g.drawString(font, p.label(), x + 18, yy, 0xFFFFFFFF); }
    }
    @Override public boolean mouseClicked(double mx, double my, int b) {
        if (menu.machine instanceof PressBE p && p.matter() != null && b == 0 && mx >= leftPos + CLX && mx < leftPos + CLX + 11 && my >= topPos + CLY && my < topPos + CLY + 11) { minecraft.gameMode.handleInventoryButtonClick(menu.containerId, MachineMenu.CLEAR); return true; }
        int y = topPos + 8;
        if (!open && mx >= leftPos - 17 && mx < leftPos && my >= y && my < y + 18) { open = true; place(); return true; }
        if (open && mx >= px() && mx < leftPos && my >= y && my < y + PH) {
            if (mx >= leftPos - 14 && my < y + 14) { open = false; place(); return true; }
            for (Cell c : cells()) if (c.port != null && c.at(mx, my) && b < 2) { minecraft.gameMode.handleInventoryButtonClick(menu.containerId, c.button + b); minecraft.getSoundManager().play(net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK, 1)); }
            return true;
        }
        return super.mouseClicked(mx, my, b);
    }
    /** a click on the panel must not throw the held item on the ground */
    @Override protected boolean hasClickedOutside(double mx, double my, int l, int t, int b) { return super.hasClickedOutside(mx, my, l, t, b) && !(mx >= (open ? px() : l - 17) && mx < l && my >= t + 8 && my < t + 8 + (open ? PH : 18)); }

    public MachineScreen(MachineMenu m, Inventory inv, Component title) { super(m, inv, title); imageWidth = m.w; imageHeight = m.h; edge = EDGE[m.machine.tier() - 1]; lit = LIT[m.machine.tier() - 1]; big = m.machine instanceof ForgeBE; bx = big ? 188 : BX; cx = big ? 240 : m.machine.outs == 0 ? 113 : 98; }

    static void frame(GuiGraphics g, int x, int y, int w, int h, int fill, int edge) { g.fill(x, y, x + w, y + h, edge); g.fill(x + 1, y + 1, x + w - 1, y + h - 1, fill); }
    @Override protected void renderBg(GuiGraphics g, float pt, int mx, int my) {
        int x = leftPos, y = topPos;
        frame(g, x, y, imageWidth, imageHeight, DARK, edge);
        panel(g, mx, my);
        RenderSystem.enableBlend();
        int t = menu.machine.tier(); g.setColor(t == 1 ? 1 : t == 2 ? .7f : .85f, t == 1 ? .82f : t == 2 ? .88f : .65f, t == 1 ? .7f : 1, .55f); g.blit(NEBULA, x + 2, y + 2, 0, 0, imageWidth - 4, imageHeight - 4, 512, 256); g.setColor(1, 1, 1, 1);
        g.fill(x + 4, y + 18, x + imageWidth - 4, y + 19, edge);
        if (big) { g.fill(x + 180, y + 22, x + 181, y + imageHeight - 4, edge); g.fill(x + 184, y + 107, x + imageWidth - 4, y + 108, edge); } else g.fill(x + 4, y + 106, x + imageWidth - 4, y + 107, 0xFF7A4A2A);
        for (int[] c : new int[][]{{0, 0}, {imageWidth - 5, 0}, {0, imageHeight - 5}, {imageWidth - 5, imageHeight - 5}}) { g.fill(x + c[0], y + c[1], x + c[0] + 5, y + c[1] + 5, edge); g.fill(x + c[0] + 1, y + c[1] + 1, x + c[0] + 4, y + c[1] + 4, lit); }
        int own = menu.machine.items.getSlots();
        for (int i = 0; i < menu.slots.size(); i++) {
            Slot s = menu.slots.get(i); boolean rune = i < own && i >= own - menu.machine.runeSlots();
            frame(g, x + s.x - 1, y + s.y - 1, 18, 18, 0xC00A0C1C, i >= own ? 0xFF3A3F60 : rune ? lit : t == 1 ? 0xFF8A5A3A : t == 2 ? 0xFF6A6A8A : 0xFF6A4A8A);
            if (rune && !s.hasItem()) { RenderSystem.enableBlend(); g.setColor(1, 1, 1, .3f); g.blit(MachineRenderer.RUNE[i - own + menu.machine.runeSlots()], x + s.x + 3, y + s.y + 3, 10, 10, 0, 0, 16, 16, 16, 16); g.setColor(1, 1, 1, 1); }
        }
        // power
        frame(g, x + bx, y + BY, BW, BH, 0xFF0A0C1C, edge);
        int full = (int) ((long) (BH - 2) * menu.energy() / menu.most());
        g.fillGradient(x + bx + 1, y + BY + BH - 1 - full, x + bx + BW - 1, y + BY + BH - 1, t == 1 ? 0xFFFFE08A : lit, t == 1 ? 0xFFE07020 : t == 2 ? 0xFF2A62D8 : 0xFF5A20B0);
        for (int k = 4; k < BH - 2; k += 4) g.fill(x + bx + 1, y + BY + k, x + bx + BW - 1, y + BY + k + 1, 0x50000000);
        // the spell circle: dim, with the finished part lit from the bottom up
        boolean on = menu.status() == MachineBE.Status.WORKING || menu.status() == MachineBE.Status.SLOW;
        int r = 22; float turn = on ? (minecraft.level.getGameTime() % 7200 + pt) * 1.5f : 0;
        circle(g, menu.machine.tier(), x + cx, y + CY, r, turn, .28f);
        int h = Math.round(2 * r * menu.progress());
        if (h > 0) { g.enableScissor(x + cx - r, y + CY + r - h, x + cx + r, y + CY + r); circle(g, menu.machine.tier(), x + cx, y + CY, r, turn, 1); g.disableScissor(); }
    }
    static void circle(GuiGraphics g, int tier, int cx, int cy, int r, float turn, float a) {
        var p = g.pose(); p.pushPose(); p.translate(cx, cy, 0); p.mulPose(Axis.ZP.rotationDegrees(turn));
        RenderSystem.enableBlend(); g.setColor(1, 1, 1, a); g.blit(MachineRenderer.SIGILS[tier], -r, -r, 2 * r, 2 * r, 0, 0, 96, 96, 96, 96); g.setColor(1, 1, 1, 1); p.popPose();
    }
    @Override protected void renderLabels(GuiGraphics g, int mx, int my) {
        g.drawString(font, title, 9, 7, lit);
        String key = menu.status().name().toLowerCase(java.util.Locale.ROOT);
        Component s = Component.translatable("starwrought.status." + (menu.machine instanceof CellBE ? "cell_" + key : menu.machine instanceof ReactorBE && (key.equals("full") || key.equals("idle")) ? "reactor_" + key : menu.machine instanceof ForgeBE && key.equals("idle") ? "forge_idle" : key));
        int c = switch (menu.status()) { case WORKING -> 0xFF7CE08A; case SLOW, IDLE -> DIM; case FULL -> lit; default -> 0xFFFF7060; };
        g.drawString(font, s, big ? 202 : 22, 95, c);
        // what each machine has to say for itself
        Component more = switch (menu.machine) {
            case CellBE b -> Component.translatable("starwrought.cells", menu.extra());
            case PressBE p when p.matter() != null -> { var r = p.pressing(ItemStack.EMPTY); yield Component.literal(String.format("%,d / %,d", menu.extra(), r == null ? 0 : r.amount())); }
            case ReactorBE b -> Component.translatable("starwrought.makes", String.format("%,d", menu.extra()));
            default -> null;
        };
        if (more != null) g.drawString(font, more, imageWidth - 9 - font.width(more), 95, lit);
        if (menu.machine instanceof PressBE p && p.matter() != null) {
            g.renderItem(new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(p.matter().result())), cx - 8, CY - 8);
            frame(g, CLX, CLY, 11, 11, 0xFF2A1430, edge); g.drawString(font, "x", CLX + 3, CLY + 1, 0xFFFF7060);
        }
    }
    @Override public void render(GuiGraphics g, int mx, int my, float pt) {
        super.render(g, mx, my, pt);
        renderTooltip(g, mx, my);
        int x = mx - leftPos, y = my - topPos;
        List<Component> tip = new ArrayList<>();
        if (open) for (Cell c : cells()) if (c.button < 0 && c.at(mx, my)) tip.add(Component.translatable("starwrought.side.front_of", c.name)); else if (c.port != null && c.at(mx, my)) { tip.add(Component.translatable("starwrought.side.is", c.name, c.port.label())); tip.add(Component.translatable("starwrought.port." + c.port.id + (menu.machine instanceof CellBE ? ".cell" : menu.machine instanceof ReactorBE ? ".reactor" : ".tip")).withColor(DIM)); }
        if (!open && x >= -17 && x < 0 && y >= 8 && y < 26) tip.add(Component.translatable("starwrought.sides"));
        if (x >= bx && x < bx + BW && y >= BY && y < BY + BH) {
            tip.add(Component.translatable("starwrought.energy", String.format("%,d", menu.energy()), String.format("%,d", menu.most())));
            if (menu.machine.runeSlots() > 0) tip.add(Component.translatable("starwrought.cost", String.format("%,d", menu.cost())).withColor(DIM));
            if (menu.machine instanceof KilnBE) tip.add(Component.translatable("starwrought.sun", KilnBE.SUN).withColor(lit));
        } else if (Math.hypot(x - cx, y - CY) < 22) tip.add(Component.literal(Math.round(menu.progress() * 100) + "%"));
        else if (menu.machine instanceof PressBE p && p.matter() != null && x >= CLX && x < CLX + 11 && y >= CLY && y < CLY + 11) tip.add(Component.translatable("starwrought.clear"));
        else if (hoveredSlot != null && !hoveredSlot.hasItem() && menu.getCarried().isEmpty()) {
            int i = hoveredSlot.index, own = menu.machine.items.getSlots();
            if (i >= own - menu.machine.runeSlots() && i < own) tip.add(Component.translatable(menu.machine.takesFortune() ? "starwrought.runes" : "starwrought.runes_kiln"));
            else if (i < menu.machine.ins) tip.add(Component.translatable(menu.machine.getBlockState().getBlock().getDescriptionId() + ".input"));
        }
        if (!tip.isEmpty()) g.renderComponentTooltip(font, tip, mx, my);
    }
}
