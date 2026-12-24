package com.daworld.startouched.client;

import com.daworld.startouched.*;
import com.daworld.startouched.power.*;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.datafixers.util.Either;
import net.minecraft.client.gui.*;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.network.chat.*;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.RenderTooltipEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

import java.util.*;

/** How a weapon with stars looks in a window: its name, its tooltip and the light behind its icon. */
final class Look {
    record Row(Touch touch) implements TooltipComponent { }
    private static int bx, by, bw, bh;

    static MutableComponent name(Touch t, String was) {
        String s = t.awakened() ? StarTouched.tr("awakened", was).getString() : StarTouched.tr("touched", StarTouched.tr("kind." + t.look().sort().id()), was).getString(); MutableComponent c = Component.empty(); double at = Shimmer.time() * .9; int n = 0;
        for (int cp : s.codePoints().toArray()) c.append(Component.literal(Character.toString(cp)).withColor(Shimmer.tint(t, at - n++ * .09))); return c;
    }
    /** whole levels as Roman numbers, those in between as they are: 2.4 */
    static String roman(double n) { String[] r = {"I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X", "XI"}; int w = (int) Math.rint(n); return Math.abs(n - w) < 1e-6 && w >= 1 && w <= r.length ? r[w - 1] : String.format(java.util.Locale.ROOT, "%.1f", n); }
    private static String pct(double d) { return String.valueOf(Math.round(d * 100)); }
    /** a bow has no attack speed of its own to add to */
    static List<Component> stats(Touch t, boolean far) { return far ? List.of(stats(t, false).get(0), stats(t, false).get(2)) : List.of(StarTouched.tr("stat.damage", pct(StarTouched.damage(t.count(), t.awakened()))), StarTouched.tr("stat.speed", pct(StarTouched.speed(t.count()))), StarTouched.tr("stat.crit", pct(StarTouched.crit(t.count())))); }

    /** the lines of text: also what a search through your items finds */
    static void lines(ItemTooltipEvent e) {
        ItemStack s = e.getItemStack(); List<Component> l = e.getToolTip(); Power.Source q = Power.of(s); if (l.isEmpty()) return;
        if (q != null) { boolean all = Screen.hasShiftDown() || q.powers().size() == 1; l.add(StarTouched.tr(q.powers().size() == 1 ? "sing.tip.one" : "sing.tip").withColor(0x9A92B4)); for (Power p : q.powers()) { l.add(Component.literal("\u2726 ").withColor(p.color).append(p.title())); if (all) l.add(Component.literal("  ").append(p.text(1 + q.step() / 5.)).withColor(0x9A92B4)); } if (!all) l.add(StarTouched.tr("hold").withColor(0x7A7296)); return; } if (Power.cosmic(s)) { l.add(StarTouched.tr("sing.cosmic").withColor(0x9A92B4)); return; }
        Touch t = Touch.of(s); if (t == null || t.count() == 0) return; List<Component> add = new ArrayList<>(); boolean more = Screen.hasShiftDown() || t.kinds().size() == 1; for (Component c : stats(t, Touch.ranged(s))) add.add(c.copy().withColor(0xC9C2DE));
        for (Power p : t.kinds()) { add.add(Component.literal("\u2726 ").withColor(p.color).append(StarTouched.tr("level", p.title(), roman(t.level(p))).withColor(p.color))); if (more) add.add(Component.literal("  ").append(p.text(t.level(p), Touch.ranged(s))).withColor(0x9A92B4)); }
        if (t.awakened()) { add.add(Component.literal("\u2726 ").append(StarTouched.tr("horizon")).withColor(0xE2C8FF)); if (more) add.add(Component.literal("  ").append(StarTouched.tr(Touch.ranged(s) ? "horizon.tip.far" : "horizon.tip")).withColor(0x9A92B4)); } else add.add(StarTouched.tr(Touch.ready(s) ? "star.sleeps" : "star.next").withColor(0x7A7296));
        if (!more) add.add(StarTouched.tr("hold").withColor(0x7A7296)); l.addAll(1, add);
    }
    static void gather(RenderTooltipEvent.GatherComponents e) {
        Touch t = Touch.of(e.getItemStack()); var l = e.getTooltipElements(); if (t == null || t.count() == 0 || l.isEmpty()) return; l.getFirst().left().ifPresent(n -> l.set(0, Either.left(name(t, n.getString())))); l.add(1, Either.right(new Row(t)));
    }
    static void color(RenderTooltipEvent.Color e) {
        Touch t = Touch.of(e.getItemStack()); if (t == null || t.count() == 0) return; bx = e.getX(); by = e.getY(); bw = 0; bh = e.getComponents().size() == 1 ? -2 : 0; for (var c : e.getComponents()) { bw = Math.max(bw, c.getWidth(e.getFont())); bh += c.getHeight(); }
        double at = Shimmer.time() * .8; int a = Shimmer.tint(t, at), b = Shimmer.tint(t, at + 1.3); e.setBackgroundStart(0xF4000000 | Shimmer.mix(0x080512, a, .16)); e.setBackgroundEnd(0xF4000000 | Shimmer.mix(0x05030C, b, .05)); e.setBorderStart(0xFF000000 | a); e.setBorderEnd(0xFF000000 | Shimmer.mix(b, 0x05030C, .45));
    }

    /** the row of stars, and everything that moves on the frame of the window */
    record Stars(Touch t) implements ClientTooltipComponent {
        @Override public int getHeight() { return 13; }
        @Override public int getWidth(Font f) { return StarTouched.STARS * 13 + (t.awakened() ? 13 : 0); }
        @Override public void renderImage(Font f, int x, int y, GuiGraphics g) {
            double now = Shimmer.time(); for (int k = 0; k < StarTouched.STARS; k++) star(g, x + 6 + k * 13, y + 5, k < t.count() ? 0xFF000000 | t.stars().get(k).color : 0xFF3A3450, k < t.count() ? .5 + .5 * Math.sin(now * 3 - k * .8) : 0); if (t.awakened()) hole(g, x + 6 + StarTouched.STARS * 13, y + 5, now, Shimmer.tint(t, now));
            frame(g, t, bx - 4, by - 4, bw + 8, bh + 8, now);
        }
    }
    static void star(GuiGraphics g, int x, int y, int c, double lit) {
        g.fill(x - 1, y - 1, x + 2, y + 2, c); g.fill(x, y - 4, x + 1, y + 5, c); g.fill(x - 4, y, x + 5, y + 1, c); if (lit <= 0) return; int w = 0xFF000000 | Shimmer.mix(c, 0xFFFFFF, .4 + .6 * lit); g.fill(x, y - 2, x + 1, y + 3, w); g.fill(x - 2, y, x + 3, y + 1, w); int a = (int) (lit * 90) << 24 | c & 0xFFFFFF; g.fill(x - 2, y - 2, x + 3, y + 3, a);
    }
    static void hole(GuiGraphics g, int x, int y, double t, int c) { g.fill(x - 2, y - 2, x + 3, y + 3, 0xFF000000); for (int k = 0; k < 10; k++) { double a = t * 3 + k * Math.PI / 5; int px = (int) Math.round(x + Math.cos(a) * 4.4), py = (int) Math.round(y + Math.sin(a) * 3.4); g.fill(px, py, px + 1, py + 1, (k * 25 + 30) << 24 | c & 0xFFFFFF); } }
    /** corners, a light that runs round the edge, and specks that move the way that singularity does */
    static void frame(GuiGraphics g, Touch t, int x, int y, int w, int h, double now) {
        int c = Shimmer.tint(t, now * .8), hi = 0xFF000000 | Shimmer.mix(c, 0xFFFFFF, .5), lo = 0xFF000000 | c; Power.Motif m = t.look().motif;
        for (int k = 0; k < 4; k++) { boolean r = k % 2 == 1, d = k > 1; int cx = r ? x + w : x, cy = d ? y + h : y, sx = r ? -1 : 1, sy = d ? -1 : 1; for (int i = 0; i < 9; i++) px(g, cx + (r ? -1 : 0) + sx * i, cy + (d ? -1 : 0), i < 4 ? hi : lo); for (int i = 0; i < 7; i++) px(g, cx + (r ? -1 : 0), cy + (d ? -1 : 0) + sy * i, i < 4 ? hi : lo); if (t.count() >= 3) { px(g, cx + (r ? -1 : 0) - sx * 2, cy + (d ? -1 : 0) - sy * 2, hi); px(g, cx + (r ? -1 : 0) - sx, cy + (d ? -1 : 0) - sy, lo); } }
        int round = 2 * (w + h); for (int n = 0; n < (t.awakened() ? 3 : t.count() >= 5 ? 2 : 1); n++) for (int i = 0; i < 16; i++) { int at = Math.floorMod((int) (now * 46) - i + n * round / 3, round), a = 255 - i * 15; int[] q = at < w ? new int[]{x + at, y} : at < w + h ? new int[]{x + w - 1, y + at - w} : at < 2 * w + h ? new int[]{x + w - 1 - (at - w - h), y + h - 1} : new int[]{x, y + h - 1 - (at - 2 * w - h)}; px(g, q[0], q[1], a << 24 | hi & 0xFFFFFF); }
        if (t.count() >= 3) star(g, x + w / 2, y, lo, .5 + .5 * Math.sin(now * 2.4));
        int specks = 5 + t.count() * 2 + (t.awakened() ? 6 : 0);
        for (int k = 0; k < specks; k++) {
            double s = (k * .6180339) % 1, u = (k * .7548776 + .13) % 1, v = (now * (.12 + .1 * s) + s) % 1; int a = (int) (150 * Math.sin(v * Math.PI)), px, py;
            switch (m) {
                case RISE -> { px = (int) (x + u * w + Math.sin(now * 2 + k) * 3); py = (int) (y + h - v * h); }
                case FALL -> { px = (int) (x + u * w); py = (int) (y + v * h); }
                case ZAP -> { double j = Math.floor(now * 5 + k * 3.7); px = (int) (x + Math.abs(Math.sin(j * 12.9898 + k * 78.2)) * w); py = (int) (y + Math.abs(Math.sin(j * 39.35 + k * 11.1)) * h); a = 130; if (px + 4 < x + w && py + 2 < y + h) { px(g, px + 1, py + 1, a << 24 | c); px(g, px + 2, py, a << 24 | c); px(g, px + 3, py + 1, a << 24 | c); } }
                case FACET -> { px = (int) (x + u * w); py = (int) (y + (s * 3.3 % 1) * h); a = (int) (170 * Math.pow(Math.max(0, Math.sin(now * 1.7 + k * 2.1)), 6)); if (a > 90) { px(g, px - 1, py, a / 2 << 24 | c); px(g, px + 1, py, a / 2 << 24 | c); px(g, px, py - 1, a / 2 << 24 | c); px(g, px, py + 1, a / 2 << 24 | c); } }
                default -> { double q = now * (.5 + .4 * s) + k; px = (int) (x + w / 2. + Math.cos(q) * w * .5 * (.55 + .43 * u)); py = (int) (y + h / 2. + Math.sin(q) * h * .5 * (.55 + .43 * u)); a = 110; }
            }
            if (a > 8 && px >= x && px < x + w && py >= y && py < y + h) px(g, px, py, a << 24 | (k % 3 == 0 ? hi & 0xFFFFFF : c));
        }
    }
    private static void px(GuiGraphics g, int x, int y, int c) { g.fill(x, y, x + 1, y + 1, c); }

    /** behind the icon a glow, before it a few specks: seen in every window and in the hotbar */
    static boolean icon(GuiGraphics g, Font f, ItemStack s, int x, int y) {
        Touch t = Touch.of(s); if (t == null || t.count() == 0) return false; double now = Shimmer.time(); int c = Shimmer.tint(t, now * .8); float k = (float) (.45 + .09 * t.count() + .08 * Math.sin(now * 2.2)); g.pose().pushPose(); g.pose().translate(0, 0, 1);
        RenderSystem.blendFunc(com.mojang.blaze3d.platform.GlStateManager.SourceFactor.ONE, com.mojang.blaze3d.platform.GlStateManager.DestFactor.ONE); RenderSystem.enableBlend(); g.setColor((c >> 16 & 255) / 255f * k, (c >> 8 & 255) / 255f * k, (c & 255) / 255f * k, 1); g.blit(StarTouched.rl("textures/fx/glow.png"), x - 1, y - 1, 18, 18, 0, 0, 96, 96, 96, 96); if (t.count() >= StarTouched.STARS) g.blit(StarTouched.rl("textures/fx/ring.png"), x - 1, y - 1, 18, 18, 0, 0, 96, 96, 96, 96); g.setColor(1, 1, 1, 1); RenderSystem.defaultBlendFunc();
        g.pose().translate(0, 0, 189); for (int i = 0; i < t.count(); i++) { double a = now * 1.4 + i * Math.PI * 2 / t.count(); int px = (int) Math.round(x + 7.5 + Math.cos(a) * 7.4), py = (int) Math.round(y + 7.5 + Math.sin(a) * 7.4); px(g, px, py, (int) (150 + 100 * Math.sin(now * 5 + i)) << 24 | Shimmer.mix(t.stars().get(i).color, 0xFFFFFF, .35)); }
        g.pose().popPose(); return true;
    }
}
