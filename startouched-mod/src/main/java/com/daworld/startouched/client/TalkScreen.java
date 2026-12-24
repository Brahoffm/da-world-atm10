package com.daworld.startouched.client;

import com.daworld.startouched.*;
import com.daworld.startouched.oru.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.*;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.*;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import org.joml.*;

import java.lang.Math;
import java.util.*;

/** Talking with Oru: they stand on the left, the words come one by one, and what you can answer is below. */
final class TalkScreen extends Screen {
    private record Choice(Component text, Runnable then, boolean can, Component tip) { }
    private static final int W = 380, H = 196, TX = 128, LINE = 11;
    private final Talk.Says says; private final List<String> pages = new ArrayList<>(); private int page; private double since; private boolean asked; private int heard;
    TalkScreen(Talk.Says s) { super(StarTouched.tr("talk.name")); says = s; if (s.step() == 0) { pages.addAll(List.of("0.1", "0.2", "0.3")); pages.add("1"); } else { if (s.thanks() > 0) pages.add("thanks." + s.thanks()); pages.add(String.valueOf(s.step())); } since = Shimmer.time(); }
    @Override public boolean isPauseScreen() { return false; }
    @Override public void renderBackground(GuiGraphics g, int mx, int my, float pt) { g.fillGradient(0, 0, width, height, 0x30080414, 0xB0080414); }
    private int left() { return (width - W) / 2; } private int top() { return Math.max(4, Math.min(height - H - 12, height / 2 - H / 2 + 20)); }
    private String key() { return pages.get(page); }
    private String words() { return StarTouched.tr("say." + key(), says.count(), Story.KILLS).getString(); }
    private int shown() { return (int) ((Shimmer.time() - since) * 55); }
    private void turn(int p) { page = p; since = Shimmer.time(); heard = 0; }
    private void ask(String k) { pages.clear(); pages.add("ask." + k); asked = true; turn(0); }
    private void send(int what) { PacketDistributor.sendToServer(new Talk.Answer(says.who(), what)); onClose(); }

    private List<Choice> choices() {
        List<Choice> l = new ArrayList<>(); if (page < pages.size() - 1) { l.add(new Choice(Ui.tr("talk.next"), () -> turn(page + 1), true, null)); return l; }
        if (says.rite() != Talk.Rite.NOT_YET && !asked) { boolean r = says.rite() == Talk.Rite.READY; l.add(new Choice(Ui.tr("talk.awaken"), () -> send(Talk.AWAKEN), r, Ui.tr("rite." + says.rite().name().toLowerCase(Locale.ROOT)))); }
        if (says.star() != Talk.Star.NOT_YET && !asked) l.add(new Choice(Ui.tr("talk.star"), () -> send(Talk.STAR), says.star() == Talk.Star.READY, Ui.tr("star." + says.star().name().toLowerCase(Locale.ROOT))));
        if (asked) l.add(new Choice(Ui.tr("talk.back"), () -> { asked = false; pages.clear(); pages.add(String.valueOf(Math.max(1, says.step()))); turn(0); }, true, null)); else l.add(new Choice(Ui.tr("talk.show"), () -> send(Talk.SHOW), true, null));
        for (String k : List.of("ship", "forge", "powers", "way")) if (!key().equals("ask." + k)) l.add(new Choice(Ui.tr("talk.ask." + k), () -> ask(k), true, null)); l.add(new Choice(Ui.tr("talk.bye"), this::onClose, true, null)); return l;
    }
    /** two to a row, from the bottom up */
    private int[] spot(int i, int n) { int cw = (W - TX - 14) / 2, rows = (n + 1) / 2, y = top() + H - 10 - rows * 17 + i / 2 * 17; return new int[]{left() + TX + i % 2 * (cw + 4), y, n == 1 ? cw * 2 + 4 : cw, 15}; }

    @Override public void render(GuiGraphics g, int mx, int my, float pt) {
        super.render(g, mx, my, pt); int x = left(), y = top(), c = Shimmer.mix(0x3CFFD6, 0xFF50D6, .5 + .5 * Math.sin(Shimmer.time() * .5)); Ui.window(g, x, y, W, H, c);
        // Oru, larger than the window
        ForgeScreen.swirl(g, x + 62, y + 92, 46, Shimmer.time() * .5, 0x7A54D0);
        if (minecraft.level.getEntity(says.who()) instanceof Keeper k) { float a = k.yBodyRot, b = k.getYRot(), d = k.getXRot(), e = k.yHeadRot, f = k.yHeadRotO, h = k.yBodyRotO, i = k.xRotO; float look = (float) Math.atan((x + 62 - mx) / 60.) * 20, up = (float) Math.atan((y + 40 - my) / 60.) * 16; k.yBodyRot = k.yBodyRotO = 180 + 14; k.yHeadRot = k.yHeadRotO = 180 + 14 + look; k.setXRot(-up); k.xRotO = -up; g.enableScissor(x + 2, Math.max(0, y - 44), x + TX - 6, y + H - 3); InventoryScreen.renderEntityInInventory(g, x + 62, y + H - 14, 40, new Vector3f(), new Quaternionf().rotateZ((float) Math.PI), null, k); g.disableScissor(); k.yBodyRot = a; k.setYRot(b); k.setXRot(d); k.yHeadRot = e; k.yHeadRotO = f; k.yBodyRotO = h; k.xRotO = i; }
        g.pose().pushPose(); g.pose().translate(0, 0, 200); var name = Ui.tr("talk.name"); g.drawString(font, name, x + TX, y + 11, 0xFF000000 | Shimmer.mix(c, 0xFFFFFF, .4), false); g.drawString(font, Ui.tr("talk.race"), x + TX + font.width(name) + 6, y + 11, Ui.DIM, false); Ui.line(g, x + TX, y + 22, W - TX - 12, c);
        int n = shown(), ty = y + 28; String all = words(); if (n < all.length() && n / 4 > heard) { heard = n / 4; minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.AMETHYST_BLOCK_STEP, .5f + (all.charAt(n) % 7) * .05f, .35f)); }
        for (String para : all.split("\n")) { if (para.isEmpty()) { ty += 5; n--; continue; } for (FormattedText line : font.getSplitter().splitLines(para, W - TX - 14, Style.EMPTY)) { String s = line.getString(); if (n > 0) g.drawString(font, s.substring(0, Math.min(n, s.length())), x + TX, ty, Ui.TEXT, false); n -= s.length() + 1; ty += LINE; } }
        List<Choice> l = choices(); int rows = (l.size() + 1) / 2;
        if (page == 0 && says.thanks() > 0 && !asked) { int ry = y + H - 10 - rows * 17 - 23; g.drawString(font, Ui.tr("talk.reward"), x + TX, ry + 5, Ui.DIM, false); int rx = x + TX + font.width(Ui.tr("talk.reward")) + 8; for (ItemStack s : Story.reward(says.thanks())) { g.renderFakeItem(s, rx, ry); g.renderItemDecorations(font, s, rx, ry); if (Ui.in(mx, my, rx, ry, 16, 16)) g.renderTooltip(font, s, mx, my); rx += 20; } }
        for (int i = 0; i < l.size(); i++) { int[] q = spot(i, l.size()); Choice o = l.get(i); boolean over = Ui.in(mx, my, q[0], q[1], q[2], q[3]); Ui.button(g, q[0], q[1], q[2], q[3], o.text, o.can, over, c); if (over && o.tip != null) g.renderTooltip(font, o.tip, mx, my); } g.pose().popPose();
    }
    @Override public boolean mouseClicked(double mx, double my, int b) {
        if (b != 0) return super.mouseClicked(mx, my, b); List<Choice> l = choices(); for (int i = 0; i < l.size(); i++) { int[] q = spot(i, l.size()); if (Ui.in(mx, my, q[0], q[1], q[2], q[3])) { if (l.get(i).can) { Ui.click(); l.get(i).then.run(); } return true; } }
        if (shown() < words().length()) since = -1000; return true;
    }
    @Override public boolean keyPressed(int k, int s, int m) { if (minecraft.options.keyInventory.matches(k, s)) { onClose(); return true; } return super.keyPressed(k, s, m); }
}
