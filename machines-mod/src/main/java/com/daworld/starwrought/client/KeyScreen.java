package com.daworld.starwrought.client;

import com.daworld.starwrought.creative.HorizonKey;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;

/** The window of a Horizon Key: its places, and a line to name a new one. */
final class KeyScreen extends Screen {
    private static final int W = 260, ROW = 18;
    private final InteractionHand hand; private EditBox name; private int seen = -1; private String typed = "";
    KeyScreen(InteractionHand h) { super(Component.translatable("item.starwrought.horizon_key")); hand = h; }
    private List<HorizonKey.Mark> marks() { return HorizonKey.marks(minecraft.player.getItemInHand(hand)); }
    private int left() { return (width - W) / 2; } private int tall() { return 62 + Math.max(1, marks().size()) * ROW; } private int top() { return Math.max(4, (height - tall()) / 2); }
    private static Component tr(String k) { return Component.translatable("starwrought.key." + k); }
    private void ask(int what, int which) { PacketDistributor.sendToServer(new HorizonKey.Ask(hand == InteractionHand.MAIN_HAND, what, which, name.getValue())); }
    @Override protected void init() {
        List<HorizonKey.Mark> l = marks(); seen = l.size(); int x = left(), y = top() + 26;
        for (int k = 0; k < l.size(); k++) { int i = k; addRenderableWidget(Button.builder(tr("go"), b -> { ask(HorizonKey.GO, i); onClose(); }).bounds(x + W - 70, y + k * ROW, 40, 16).build()); addRenderableWidget(Button.builder(Component.literal("\u00D7"), b -> ask(HorizonKey.FORGET, i)).bounds(x + W - 27, y + k * ROW, 16, 16).tooltip(net.minecraft.client.gui.components.Tooltip.create(tr("forget"))).build()); }
        int by = y + Math.max(1, l.size()) * ROW + 6; name = new EditBox(font, x + 11, by, W - 96, 18, tr("name")); name.setMaxLength(HorizonKey.LONG); name.setHint(tr("name")); name.setValue(typed); name.setResponder(v -> typed = v); addRenderableWidget(name);
        Button b = Button.builder(tr("mark"), q -> { ask(HorizonKey.MARK, 0); typed = ""; }).bounds(x + W - 79, by - 1, 68, 20).build(); b.active = l.size() < HorizonKey.MOST; addRenderableWidget(b);
    }
    @Override public void tick() { if (!(minecraft.player.getItemInHand(hand).getItem() instanceof HorizonKey)) { onClose(); return; } if (seen != marks().size()) rebuildWidgets(); }
    @Override public boolean isPauseScreen() { return false; }
    @Override public void renderBackground(GuiGraphics g, int mx, int my, float pt) {
        g.fillGradient(0, 0, width, height, 0x60080414, 0xC0080414); int x = left(), y = top(), h = tall(); float t = (System.currentTimeMillis() % 6000) / 6000f; int c = 0xFF000000 | net.minecraft.util.Mth.hsvToRgb(t, .55f, 1);
        g.fill(x, y, x + W, y + h, 0xF0100A20); g.renderOutline(x, y, W, h, c); g.renderOutline(x + 2, y + 2, W - 4, h - 4, 0xFF4A2A78);
    }
    @Override public void render(GuiGraphics g, int mx, int my, float pt) {
        super.render(g, mx, my, pt); int x = left(), y = top(); g.drawCenteredString(font, title, width / 2, y + 9, 0xFFE8D8FF); List<HorizonKey.Mark> l = marks(); if (l.isEmpty()) g.drawString(font, tr("none"), x + 12, y + 30, 0xFF9AA0BC);
        for (int k = 0; k < l.size(); k++) { var m = l.get(k); String w = m.at().dimension().location().getPath().replace('_', ' '); g.drawString(font, m.name(), x + 12, y + 30 + k * ROW, 0xFFFFFFFF); int n = font.width(m.name()); if (n < W - 130) g.drawString(font, font.plainSubstrByWidth(w, W - 96 - n), x + 18 + n, y + 30 + k * ROW, 0xFF7A80A0); }
    }
}
