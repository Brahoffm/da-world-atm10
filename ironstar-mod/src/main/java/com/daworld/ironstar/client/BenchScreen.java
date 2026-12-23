package com.daworld.ironstar.client;

import com.daworld.ironstar.Reg;
import com.daworld.ironstar.machine.BenchMenu;
import com.daworld.ironstar.machine.Making;
import com.daworld.ironstar.net.Net;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;
import java.util.Locale;

/** The parts list on the left, what the chosen part needs on the right. Bright parts can be made now. */
public class BenchScreen extends AbstractContainerScreen<BenchMenu> {
    static final int GX = 9, GY = 38, COLS = 7, ROWS = 5, RX = 146, BY = 112;
    private static ResourceLocation chosen; private static String typed = "";
    private EditBox search; private int from; private List<RecipeHolder<Making>> all = List.of(), shown = List.of(); private int[] can = {}; private int age = 99;
    public BenchScreen(BenchMenu m, Inventory inv, Component t) { super(m, inv, t); imageWidth = 250; imageHeight = 220; }

    @Override protected void init() {
        super.init(); all = Making.all(minecraft.level, Making.Kind.BENCH);
        search = new EditBox(font, leftPos + GX + 3, topPos + 23, COLS * 18 - 6, 10, Component.empty()); search.setBordered(false); search.setHint(Ui.tr("bench.search").withColor(0xFF66727C)); search.setValue(typed); search.setResponder(s -> { typed = s; from = 0; filter(); }); addRenderableWidget(search);
        filter(); if (chosen == null && !shown.isEmpty()) chosen = shown.get(0).id();
    }
    private void filter() { String q = typed.toLowerCase(Locale.ROOT).strip(); shown = all.stream().filter(h -> q.isEmpty() || h.value().result().getHoverName().getString().toLowerCase(Locale.ROOT).contains(q)).toList(); from = Mth.clamp(from, 0, last()); age = 99; }
    private int last() { return Math.max(0, (shown.size() + COLS - 1) / COLS - ROWS); }
    private Making pick() { return all.stream().filter(h -> h.id().equals(chosen)).findFirst().map(RecipeHolder::value).orElse(null); }
    @Override protected void containerTick() { if (++age < 5) return; age = 0; can = new int[shown.size()]; for (int k = 0; k < can.length; k++) can[k] = BenchMenu.most(minecraft.player.getInventory(), shown.get(k).value(), 1); }

    @Override protected void renderBg(GuiGraphics g, float pt, int mx, int my) {
        int x = leftPos, y = topPos; Ui.window(g, x, y, imageWidth, imageHeight); Ui.slots(g, x, y, menu.slots);
        Ui.box(g, x + GX - 1, y + 20, COLS * 18 + 2, 14, Ui.DARK, search.isFocused() ? Ui.AMBER : 0xFF3E4A54);
        for (int k = 0; k < COLS * ROWS; k++) {
            int i = k + from * COLS, sx = x + GX + k % COLS * 18, sy = y + GY + k / COLS * 18; boolean is = i < shown.size(), on = is && shown.get(i).id().equals(chosen);
            Ui.box(g, sx, sy, 18, 18, is && i < can.length && can[i] > 0 ? 0xFF33424C : Ui.DARK, on ? Ui.AMBER : is && Ui.in(mx, my, sx, sy, 18, 18) ? 0xFFFFFFFF : 0xFF3E4A54);
            if (is) { g.renderItem(shown.get(i).value().result(), sx + 1, sy + 1); if (i >= can.length || can[i] == 0) { g.pose().pushPose(); g.pose().translate(0, 0, 200); g.fill(sx + 1, sy + 1, sx + 17, sy + 17, 0x901A2026); g.pose().popPose(); } }
        }
        if (last() > 0) { int h = ROWS * 18, t = Math.max(10, h * ROWS / (ROWS + last())); g.fill(x + GX + COLS * 18 + 2, y + GY, x + GX + COLS * 18 + 5, y + GY + h, Ui.DARK); int b = y + GY + (h - t) * from / last(); g.fill(x + GX + COLS * 18 + 2, b, x + GX + COLS * 18 + 5, b + t, Ui.AMBER); }
        Ui.box(g, x + RX, y + 20, 96, 110, Ui.PLATE, 0xFF3E4A54);
        Making r = pick(); if (r == null) return;
        Ui.slot(g, x + RX + 5, y + 25); g.renderItem(r.result(), x + RX + 5, y + 25); g.renderItemDecorations(font, r.result(), x + RX + 5, y + 25);
        int l = 0; for (var line : font.split(r.result().getHoverName(), 68)) if (l < 2) g.drawString(font, line, x + RX + 25, y + 25 + 9 * l++, Ui.TEXT, false);
        Inventory inv = minecraft.player.getInventory(); int yy = y + 47;
        for (SizedIngredient i : r.in()) {
            ItemStack[] of = i.ingredient().getItems(); if (of.length == 0) continue; ItemStack s = of[(int) (minecraft.level.getGameTime() / 30 % of.length)];
            int have = 0; for (int k = 0; k < Inventory.INVENTORY_SIZE; k++) if (i.ingredient().test(inv.getItem(k))) have += inv.getItem(k).getCount();
            g.renderItem(s, x + RX + 4, yy - 4); g.drawString(font, Math.min(have, 999) + "/" + i.count(), x + RX + 23, yy, have >= i.count() ? Ui.GREEN : Ui.RED, false); yy += 15;
        }
        if (r.hammer()) { boolean has = BenchMenu.hammer(inv) >= 0; g.renderItem(new ItemStack(Reg.HAMMER.get()), x + RX + 4, yy - 4); g.drawString(font, Ui.tr("bench.tool"), x + RX + 23, yy, has ? Ui.GREEN : Ui.RED, false); }
        boolean ok = BenchMenu.most(inv, r, 1) > 0;
        for (int k = 0; k < 3; k++) { int bx = x + RX + 4 + k * 30; boolean o = Ui.in(mx, my, bx, y + BY, 28, 14); Ui.box(g, bx, y + BY, 28, 14, ok ? o ? 0xFF8A5A1C : 0xFF5E4118 : Ui.DARK, ok ? Ui.AMBER : 0xFF3E4A54); g.drawCenteredString(font, k == 2 ? Ui.tr("bench.all") : Component.literal(k == 0 ? "1" : "8"), bx + 14, y + BY + 3, ok ? 0xFFFFFFFF : Ui.DIM); }
    }
    @Override protected void renderLabels(GuiGraphics g, int mx, int my) { g.drawString(font, title, 9, 5, Ui.AMBER, false); }
    @Override public boolean mouseClicked(double mx, double my, int b) {
        for (int k = 0; k < COLS * ROWS; k++) { int i = k + from * COLS; if (i < shown.size() && Ui.in(mx, my, leftPos + GX + k % COLS * 18, topPos + GY + k / COLS * 18, 18, 18)) { boolean again = shown.get(i).id().equals(chosen) && hasShiftDown(); chosen = shown.get(i).id(); search.setFocused(false); click(); if (again) make(64); return true; } }
        if (pick() != null) for (int k = 0; k < 3; k++) if (Ui.in(mx, my, leftPos + RX + 4 + k * 30, topPos + BY, 28, 14)) { click(); make(k == 0 ? 1 : k == 1 ? 8 : 64); return true; }
        if (!Ui.in(mx, my, leftPos + GX, topPos + 20, COLS * 18, 14)) { search.setFocused(false); setFocused(null); }
        return super.mouseClicked(mx, my, b);
    }
    private void click() { minecraft.getSoundManager().play(net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK, 1)); }
    private void make(int n) { PacketDistributor.sendToServer(new Net.Craft(chosen, n)); age = 0; }
    @Override public boolean mouseScrolled(double mx, double my, double dx, double dy) { if (Ui.in(mx, my, leftPos + GX, topPos + GY, COLS * 18 + 6, ROWS * 18)) { from = Mth.clamp(from - (int) Math.signum(dy), 0, last()); return true; } return super.mouseScrolled(mx, my, dx, dy); }
    @Override public boolean keyPressed(int k, int sc, int mod) { if (search.isFocused() && k != 256) { search.keyPressed(k, sc, mod); return true; } return super.keyPressed(k, sc, mod); }
    @Override public void render(GuiGraphics g, int mx, int my, float pt) {
        super.render(g, mx, my, pt); renderTooltip(g, mx, my);
        for (int k = 0; k < COLS * ROWS; k++) { int i = k + from * COLS; if (i < shown.size() && Ui.in(mx, my, leftPos + GX + k % COLS * 18, topPos + GY + k / COLS * 18, 18, 18)) g.renderTooltip(font, shown.get(i).value().result(), mx, my); }
        Making r = pick(); if (r == null) return; int yy = topPos + 43;
        for (SizedIngredient i : r.in()) { ItemStack[] of = i.ingredient().getItems(); if (of.length == 0) continue; if (Ui.in(mx, my, leftPos + RX + 4, yy, 88, 15)) g.renderTooltip(font, of[(int) (minecraft.level.getGameTime() / 30 % of.length)], mx, my); yy += 15; }
        if (r.hammer() && Ui.in(mx, my, leftPos + RX + 4, yy, 88, 15)) g.renderTooltip(font, new ItemStack(Reg.HAMMER.get()), mx, my);
    }
}
