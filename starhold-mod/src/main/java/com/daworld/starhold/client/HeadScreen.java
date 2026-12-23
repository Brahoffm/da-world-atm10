package com.daworld.starhold.client;

import com.daworld.starhold.line.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.*;
import net.minecraft.world.entity.player.Inventory;

import java.util.*;

/** which way, what, and what the cards add. What needs a card that isn't in is grey and says so */
public class HeadScreen extends AbstractContainerScreen<HeadMenu> {
    private record Button(int id, int x, int y, int w, MutableComponent text, boolean on, Card needs, String tip) { }
    public HeadScreen(HeadMenu m, Inventory inv, Component t) { super(m, inv, t); imageWidth = 200; imageHeight = 236; }
    private List<Button> buttons() {
        List<Button> l = new ArrayList<>(); for (Head.Mode m : Head.Mode.values()) { String n = m.name().toLowerCase(Locale.ROOT); l.add(new Button(m.ordinal(), 10 + 46 * m.ordinal(), 19, 43, Ui.tr("mode." + n), menu.mode() == m, null, "mode." + n + ".long")); }
        String[] kinds = {"items", "liquids", "power"}; for (int k = 0; k < 3; k++) l.add(new Button(HeadMenu.ITEMS + k, 10 + 61 * k, 36, 58, Ui.tr("head." + kinds[k]), menu.flag(k), null, "head." + kinds[k] + ".tip"));
        l.add(new Button(HeadMenu.DENY, 110, 74, 80, Ui.tr(menu.flag(3) ? "head.deny" : "head.allow"), menu.has(Card.FILTER), Card.FILTER, "card.filter"));
        l.add(new Button(HeadMenu.SIGNAL, 110, 140, 80, Ui.tr(menu.flag(4) ? "head.signal" : "head.no_signal"), menu.has(Card.REDSTONE), Card.REDSTONE, "card.redstone"));
        for (int r = 0; r < 2; r++) for (int k = 0; k < 2; k++) l.add(new Button((r == 0 ? HeadMenu.PRIORITY : HeadMenu.KEEP) + 2 + k, k == 0 ? 110 : 176, 108 + 16 * r, 14, Component.literal(k == 0 ? "-" : "+"), false, r == 0 ? Card.PRIORITY : Card.KEEP, r == 0 ? "card.priority" : "card.keep"));
        return l;
    }
    private boolean can(Button b) { return b.needs == null || menu.has(b.needs); }
    @Override protected void renderBg(GuiGraphics g, float pt, int mx, int my) {
        int x = leftPos, y = topPos; Ui.window(g, x, y, imageWidth, imageHeight); Ui.slots(g, x, y, menu.slots);
        for (Button b : buttons()) Ui.button(g, x + b.x, y + b.y, b.w, 14, b.text, b.on, can(b), Ui.in(mx, my, x + b.x, y + b.y, b.w, 14));
        g.fill(x + 8, y + 53, x + 192, y + 54, 0xFF3E4A54); if (!menu.has(Card.FILTER)) for (int k = 4; k < 13; k++) { var s = menu.slots.get(k); g.fill(x + s.x, y + s.y, x + s.x + 16, y + s.y + 16, 0xFF1A2026); }
        for (int r = 0; r < 2; r++) { boolean on = menu.has(r == 0 ? Card.PRIORITY : Card.KEEP); Ui.box(g, x + 126, y + 108 + 16 * r, 48, 14, Ui.DARK, 0xFF3E4A54); String n = String.valueOf(r == 0 ? menu.priority() : menu.keep()); g.drawString(font, n, x + 150 - font.width(n) / 2, y + 111 + 16 * r, on ? Ui.TEXT : Ui.OFF, false); }
    }
    @Override protected void renderLabels(GuiGraphics g, int mx, int my) {
        g.drawString(font, title, 8, 5, Ui.AMBER, false); var st = Ui.tr("status." + menu.status().name().toLowerCase(Locale.ROOT)); int c = switch (menu.status()) { case WORKING -> Ui.GREEN; case NO_ROOM, TOO_HOT, NO_LINK -> Ui.RED; default -> Ui.DIM; }; if (font.width(title) + font.width(st) < 178) g.drawString(font, st, 192 - font.width(st), 5, c, false);
        g.drawString(font, Ui.tr("head.chip"), 10, 61, Ui.TEXT, false); g.drawString(font, Ui.tr("head.cards"), 80, 61, Ui.TEXT, false); g.drawString(font, Ui.tr("head.filter"), 10, 77, menu.has(Card.FILTER) ? Ui.TEXT : Ui.OFF, false);
        g.drawString(font, Ui.tr("head.priority"), 10, 111, menu.has(Card.PRIORITY) ? Ui.TEXT : Ui.OFF, false); g.drawString(font, Ui.tr("head.keep"), 10, 127, menu.has(Card.KEEP) ? Ui.TEXT : Ui.OFF, false); g.drawString(font, Ui.tr("head.runs"), 10, 143, menu.has(Card.REDSTONE) ? Ui.TEXT : Ui.OFF, false);
    }
    @Override public void render(GuiGraphics g, int mx, int my, float pt) {
        super.render(g, mx, my, pt); renderTooltip(g, mx, my); if (!menu.getCarried().isEmpty()) return;
        for (Button b : buttons()) if (Ui.in(mx, my, leftPos + b.x, topPos + b.y, b.w, 14)) { List<Component> l = new ArrayList<>(); if (!can(b)) l.add(Ui.tr("head.needs", Component.translatable("item.starhold." + b.needs.id() + "_card")).withColor(Ui.RED)); l.add(Ui.tr(b.tip).withColor(Ui.TEXT)); if (b.id >= HeadMenu.PRIORITY) l.add(Ui.tr("head.steps").withColor(Ui.DIM)); g.renderTooltip(font, l.stream().flatMap(t -> font.split(t, 190).stream()).toList(), mx, my); return; }
        if (hoveredSlot != null && hoveredSlot.index == HeadMenu.CHIP && !hoveredSlot.hasItem()) g.renderTooltip(font, font.split(Ui.tr("head.chip.tip", menu.reach()).withColor(Ui.TEXT), 190), mx, my);
        if (hoveredSlot instanceof Ghost s && !s.hasItem()) g.renderTooltip(font, font.split(Ui.tr("head.ghost").withColor(Ui.TEXT), 190), mx, my);
    }
    @Override public boolean mouseClicked(double mx, double my, int k) {
        for (Button b : buttons()) if (Ui.in(mx, my, leftPos + b.x, topPos + b.y, b.w, 14)) { if (can(b)) { int id = b.id; if (id >= HeadMenu.PRIORITY) { int far = hasControlDown() ? 2 : hasShiftDown() ? 1 : 0; id += b.text.getString().equals("-") ? -far : far; } minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id); Ui.click(); } return true; }
        return super.mouseClicked(mx, my, k);
    }
}
