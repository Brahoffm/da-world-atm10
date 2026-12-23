package com.daworld.hollowvoid.client;

import com.daworld.hollowvoid.ModRegistry;
import com.daworld.hollowvoid.merchant.HollowMerchant;
import com.daworld.hollowvoid.merchant.MerchantNet;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * The Hollow Merchant's window. It opens as a rift; he stands in a portal arch (his real model, following the mouse);
 * his request floats in a black hole in the middle; his wares are cards on the right. Offering and buying are held
 * (hold the button or card until it fills). After an offering, his skill point is placed from an overlay.
 * The server sends the state (MerchantShop.state) and does the work; this only draws it and sends what was done.
 */
public class MerchantScreen extends Screen {
    static final int W = 360, H = 200;
    static final int VOID = 0xFF0C0814, VOID2 = 0xFF140D1F, PURP = 0xFF4A2A6E, VIOL = 0xFF965CE6, GLOW = 0xFFCDA0FF,
            GOLD = 0xFFD6A846, GOLD_D = 0xFF78561E, GOLD_L = 0xFFFAD778, WHITE = 0xFFFFFFFF, GRAY = 0xFF968CAA, RED = 0xFFFF5A5A, GREEN = 0xFF96FFB4;
    static final ResourceLocation NEBULA = com.daworld.hollowvoid.HollowVoid.id("textures/gui/merchant_nebula.png");
    static final int HOLD_OFFER = 20, HOLD_BUY = 16;
    static final String[] TREE_NAMES = {"combat", "mining", "movement", "energy", "farming"};
    static final ItemStack[] TREE_ICONS = {new ItemStack(Items.IRON_SWORD), new ItemStack(Items.IRON_PICKAXE), new ItemStack(Items.FEATHER),
            new ItemStack(Items.REDSTONE), new ItemStack(Items.WHEAT)};
    static final String[] TREE_LINES = {"Then let it settle in your hands.", "Dig. Something is always buried.", "Go further than I ever could.",
            "Power, at least, you can make.", "Grow something. It helps."};

    CompoundTag st;
    final long opened = Util.getMillis();
    HollowMerchant dummy;
    int x0, y0;
    final float[][] stars = new float[150][4];
    // what is shown and animating
    int shownSigils, sigilsTarget;
    float sigilsAt = -1, bumpAt = -99, suckAt = -99, shakeAt = -99, flashAt = -99, treeFlashAt = -99;
    int flashCard = -1;
    ItemStack reqIcon = ItemStack.EMPTY, suckIcon = ItemStack.EMPTY;
    String speech = "";
    float speechAt;
    // input
    boolean holdOffer, pending;
    int holdCard = -1;
    float holdStart;

    public MerchantScreen(CompoundTag state) {
        super(Component.literal("The Hollow Merchant"));
        Random r = new Random(3);
        for (float[] s : stars) { s[0] = r.nextFloat() * W; s[1] = r.nextFloat() * H; s[2] = r.nextInt(4) == 0 ? 2 : 1; s[3] = r.nextFloat(); }
        st = state;
        shownSigils = sigilsTarget = state.getInt("sigils");
        reqIcon = stack(state.getCompound("reqIcon"));
        say(state.getString("say"));
    }

    /** a state from the server: open the window, or update the open one and play what happened */
    public static void show(CompoundTag tag) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen instanceof MerchantScreen s) s.update(tag);
        else mc.setScreen(new MerchantScreen(tag));
    }

    void update(CompoundTag tag) {
        float t = now();
        String ev = tag.getString("event");
        pending = false;
        if (ev.equals("offered")) {
            suckAt = t; suckIcon = reqIcon;
            sigilsAt = t + 14;
        } else if (ev.startsWith("bought:")) {
            ListTag w = tag.getList("wares", Tag.TAG_COMPOUND);
            for (int i = 0; i < w.size(); i++) if (("bought:" + w.getCompound(i).getString("id")).equals(ev)) flashCard = i;
            flashAt = t; sigilsAt = t;
        } else if (ev.startsWith("tree:")) treeFlashAt = t;
        else if (ev.equals("error")) shakeAt = t;
        sigilsTarget = tag.getInt("sigils");
        if (sigilsAt < 0) shownSigils = sigilsTarget;
        reqIcon = stack(tag.getCompound("reqIcon"));
        st = tag;
        if (!tag.getString("say").isEmpty()) say(tag.getString("say"));
    }

    void say(String s) { if (s != null && !s.isEmpty()) { speech = s; speechAt = now(); } }
    float now() { return (Util.getMillis() - opened) / 50f; }
    ItemStack stack(CompoundTag t) {
        if (t.isEmpty() || minecraft == null && Minecraft.getInstance().level == null) return ItemStack.EMPTY;
        return ItemStack.parseOptional(Minecraft.getInstance().level.registryAccess(), t);
    }
    static void send(String a, String b) { PacketDistributor.sendToServer(new MerchantNet.Act(a, b)); }
    static void click() { Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1f)); }

    @Override protected void init() {
        x0 = (width - W) / 2; y0 = (height - H) / 2;
        if (dummy == null && minecraft.level != null) dummy = new HollowMerchant(ModRegistry.HOLLOW_MERCHANT.get(), minecraft.level);
    }
    @Override public void tick() { if (dummy != null) dummy.tickCount++; }
    @Override public boolean isPauseScreen() { return false; }

    // ---------- drawing helpers ----------
    static int argb(int a, int r, int g, int b) { return (Mth.clamp(a, 0, 255) << 24) | (Mth.clamp(r, 0, 255) << 16) | (Mth.clamp(g, 0, 255) << 8) | Mth.clamp(b, 0, 255); }
    static int mix(int c0, int c1, float k) {
        k = Mth.clamp(k, 0, 1);
        return argb((int) Mth.lerp(k, c0 >>> 24, c1 >>> 24), (int) Mth.lerp(k, c0 >> 16 & 255, c1 >> 16 & 255), (int) Mth.lerp(k, c0 >> 8 & 255, c1 >> 8 & 255), (int) Mth.lerp(k, c0 & 255, c1 & 255));
    }
    static int dim(int c, float k) { return argb(c >>> 24, (int) ((c >> 16 & 255) * k), (int) ((c >> 8 & 255) * k), (int) ((c & 255) * k)); }
    static void dot(GuiGraphics g, float x, float y, int c) { int ix = Mth.floor(x), iy = Mth.floor(y); g.fill(ix, iy, ix + 1, iy + 1, c); }
    static void seg(GuiGraphics g, float ax, float ay, float bx, float by, int w, int c) {
        float dx = bx - ax, dy = by - ay;
        int n = Math.max(1, Mth.ceil(Math.max(Math.abs(dx), Math.abs(dy))));
        for (int i = 0; i <= n; i++) {
            float u = (float) i / n;
            int x = Mth.floor(ax + dx * u - w / 2f), y = Mth.floor(ay + dy * u - w / 2f);
            g.fill(x, y, x + w, y + w, c);
        }
    }
    static void disc(GuiGraphics g, float cx, float cy, float r, int c) {
        for (int dy = -Mth.floor(r); dy <= Mth.floor(r); dy++) {
            float h = (float) Math.sqrt(Math.max(0, r * r - dy * dy));
            g.fill(Mth.floor(cx - h), Mth.floor(cy + dy), Mth.ceil(cx + h), Mth.floor(cy + dy) + 1, c);
        }
    }
    void text(GuiGraphics g, String s, int x, int y, int c) { g.drawString(font, s, x, y, c, true); }
    void centred(GuiGraphics g, String s, int cx, int y, int c) { g.drawString(font, s, cx - font.width(s) / 2, y, c, true); }
    static float ease(float t) { t = Mth.clamp(t, 0, 1); return t * t * (3 - 2 * t); }
    boolean in(double mx, double my, int ax, int ay, int bx, int by) { return mx >= x0 + ax && mx < x0 + bx && my >= y0 + ay && my < y0 + by; }

    // ---------- the window ----------
    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        super.render(g, mx, my, pt);
        float t = now();
        float open = ease(t / 10f);
        int cy = y0 + H / 2, half = Math.max(1, (int) (H / 2f * open));
        g.enableScissor(x0 - 20, cy - half, x0 + W + 20, cy + half);
        g.pose().pushPose();
        if (t - shakeAt < 8) g.pose().translate((float) Math.sin((t - shakeAt) * 3) * 2 * (1 - (t - shakeAt) / 8), 0, 0);
        background(g, t);
        wisps(g, t);
        arch(g, t, mx, my);
        speechBox(g, t);
        rift(g, t, 102, 1); rift(g, t, 210, 2);
        boolean tree = st.getInt("points") > 0 && t - suckAt > 18;
        blackHole(g, t);
        request(g, t, mx, my, tree);
        wares(g, t, mx, my, tree);
        titleBar(g, t, mx, my);
        frame(g, t);
        if (tree) {                                           // drawn on top of everything, item icons included
            g.flush();
            g.pose().pushPose();
            g.pose().translate(0, 0, 400);
            treeOverlay(g, t, mx, my);
            g.pose().popPose();
        }
        g.pose().popPose();
        g.disableScissor();
        if (open < 1) {                                       // the rift's bright edges while it opens
            int c = argb((int) (255 * (1 - open * 0.6f)), 230, 200, 255);
            g.fill(x0 - 10, cy - half - 1, x0 + W + 10, cy - half + 1, c);
            g.fill(x0 - 10, cy + half - 1, x0 + W + 10, cy + half + 1, c);
        }
        holdTick(t, mx, my);
        if (open >= 1) tooltips(g, t, mx, my, tree);
    }

    void background(GuiGraphics g, float t) {
        g.fill(x0, y0, x0 + W, y0 + H, VOID);
        RenderSystem.enableBlend();
        int u = Mth.floor(t * 0.5f) % 512, w1 = Math.min(W, 512 - u);
        g.blit(NEBULA, x0, y0, w1, H, u, 0, w1, H, 512, 256);
        if (w1 < W) g.blit(NEBULA, x0 + w1, y0, W - w1, H, 0, 0, W - w1, H, 512, 256);
        for (float[] s : stars) {
            float x = ((s[0] - t * 0.15f * s[2]) % W + W) % W;
            float tw = 0.5f + 0.5f * Mth.sin(t * 0.4f + s[3] * 20);
            int c = s[2] == 2 ? 0xFFC8AAFF : 0xFF7864AA;
            dot(g, x0 + x, y0 + s[1], dim(c, 0.35f + 0.65f * tw));
        }
    }

    void wisps(GuiGraphics g, float t) {
        Random r = new Random(9);
        for (int k = 0; k < 34; k++) {
            float ph = (t * 0.02f + r.nextFloat()) % 1;
            float x = 6 + r.nextFloat() * (W - 12) + Mth.sin(ph * 6 + k) * 3, y = H - 4 - ph * 26;
            int a = (int) (200 * (1 - ph));
            int sz = k % 3 == 0 ? 2 : 1;
            g.fill(x0 + (int) x, y0 + (int) y, x0 + (int) x + sz, y0 + (int) y + sz, k % 4 == 0 ? argb(a, 120, 60, 200) : argb(a, 10, 4, 18));
        }
    }

    static final int AX0 = 8, AY0 = 22, AX1 = 96, AY1 = 150;

    void arch(GuiGraphics g, float t, int mx, int my) {
        int ax0 = x0 + AX0, ay0 = y0 + AY0, ax1 = x0 + AX1, ay1 = y0 + AY1;
        float cx = (ax0 + ax1) / 2f, rx = (ax1 - ax0) / 2f;
        g.fill(ax0, ay0 + 14, ax1, ay1, 0xFF08050E);
        for (int dy = 0; dy < 15; dy++) {                     // the rounded top
            float h = rx * (float) Math.sqrt(1 - Math.pow((15 - dy) / 15f, 2));
            g.fill(Mth.floor(cx - h), ay0 + dy, Mth.ceil(cx + h), ay0 + dy + 1, 0xFF08050E);
        }
        float ccx = cx, ccy = (ay0 + ay1) / 2f + 6;
        for (int k = 0; k < 90; k++) {                       // a slow swirl behind him
            float r = (k * 0.9f + t * 0.6f) % 70, a = k * 2.4f + t * 0.05f + r * 0.06f;
            float x = ccx + Mth.cos(a) * r * 0.62f, y = ccy + Mth.sin(a) * r;
            if (x > ax0 && x < ax1 && y > ay0 + 6 && y < ay1) dot(g, x, y, dim(0xFF6E3CBE, (1 - r / 70) * 0.8f));
        }
        for (int i = 0; i <= 40; i++) {                       // gold rim
            float a = (float) Math.PI * (1 + i / 40f);
            dot(g, cx + Mth.cos(a) * rx, ay0 + 15 + Mth.sin(a) * 15, GOLD);
        }
        g.fill(ax0, ay0 + 15, ax0 + 1, ay1, GOLD); g.fill(ax1 - 1, ay0 + 15, ax1, ay1, GOLD);
        g.fill(ax0 - 2, ay1, ax1 + 2, ay1 + 1, GOLD_L); g.fill(ax0 - 2, ay1 + 1, ax1 + 2, ay1 + 2, GOLD_D);
        if (dummy != null)
            InventoryScreen.renderEntityInInventoryFollowsMouse(g, ax0 + 2, ay0 + 4, ax1 - 2, ay1 - 2, 44, 0.0625f, mx, my, dummy);
    }

    void speechBox(GuiGraphics g, float t) {
        int bx0 = x0 + 6, by0 = y0 + 156, bx1 = x0 + 98, by1 = y0 + 192;
        panel(g, bx0, by0, bx1, by1, VOID2, PURP);
        int shown = Math.min(speech.length(), (int) ((t - speechAt) * 1.2f));
        String s = speech.substring(0, Math.max(0, shown));
        var lines = font.split(Component.literal(s), 84);
        for (int i = 0; i < Math.min(3, lines.size()); i++) g.drawString(font, lines.get(i), bx0 + 4, by0 + 4 + i * 10, 0xFFC8B9E1, true);
    }

    static void panel(GuiGraphics g, int ax, int ay, int bx, int by, int fill, int edge) {
        g.fill(ax, ay, bx + 1, by + 1, edge);
        g.fill(ax + 1, ay + 1, bx, by, fill);
        g.fill(ax + 1, ay + 1, bx, ay + 2, mix(edge, WHITE, 0.08f));
    }

    void rift(GuiGraphics g, float t, int x, int seed) {
        Random r = new Random(seed);
        List<int[]> pts = new ArrayList<>();
        int y = 20;
        while (y < 194) { pts.add(new int[]{x + r.nextInt(5) - 2, y}); y += 3 + r.nextInt(5); }
        pts.add(new int[]{x, 194});
        for (int i = 0; i < pts.size() - 1; i++) {
            float u = (float) i / pts.size();
            float k = (float) Math.pow(Math.max(0, Math.cos((u - ((t * 0.02f + seed * 0.3f) % 1)) * 2 * Math.PI)), 12);
            int[] a = pts.get(i), b = pts.get(i + 1);
            seg(g, x0 + a[0], y0 + a[1], x0 + b[0], y0 + b[1], 3, 0xFF040208);
            seg(g, x0 + a[0], y0 + a[1], x0 + b[0], y0 + b[1], 1, mix(0xFF46286E, 0xFFEBD2FF, k));
        }
    }

    static final int BHX = 156, BHY = 70;

    void blackHole(GuiGraphics g, float t) {
        float cx = x0 + BHX, cy = y0 + BHY;
        for (int r = 30; r > 12; r -= 2) {                   // the accretion halo
            int a = (int) (70 * Math.pow(1 - (r - 12) / 18f, 1.5) * (0.85f + 0.15f * Mth.sin(t * 0.2f)));
            for (int dy = -(int) (r * 0.55f); dy <= (int) (r * 0.55f); dy++) {
                float h = r * 1.5f * (float) Math.sqrt(Math.max(0, 1 - Math.pow(dy / (r * 0.55f), 2)));
                g.fill(Mth.floor(cx - h), Mth.floor(cy + dy), Mth.ceil(cx + h), Mth.floor(cy + dy) + 1, argb(a / 3, 150, 70, 255));
            }
        }
        float[][] rings = {{44, 12, 0.35f, 0.05f}, {36, 20, -0.95f, -0.07f}, {48, 8, 1.25f, 0.04f}};
        List<float[]> front = new ArrayList<>();
        for (int ri = 0; ri < 3; ri++) {
            float a = rings[ri][0], b = rings[ri][1], tilt = rings[ri][2], spd = rings[ri][3];
            for (int k = 0; k < 80; k++) {
                float th = k / 80f * Mth.TWO_PI + t * spd;
                float x = a * Mth.cos(th), y = b * Mth.sin(th);
                float xr = x * Mth.cos(tilt) - y * Mth.sin(tilt), yr = x * Mth.sin(tilt) + y * Mth.cos(tilt);
                float br = 0.5f + 0.5f * Mth.sin(th * 3 + t * 0.3f + ri);
                if (Mth.sin(th) > 0) front.add(new float[]{cx + xr, cy + yr, br, ri});
                else dot(g, cx + xr, cy + yr, ringColour(ri, br * 0.6f));
            }
        }
        for (int k = 0; k < 5; k++) {                         // tendrils lash out and snap back
            float ph = ((t + k * 17) % 60) / 60f;
            if (ph > 0.45f) continue;
            float reach = Mth.sin(ph / 0.45f * Mth.PI) * (26 + 8 * (k % 2)), a0 = k * 1.26f + 0.3f;
            float[] px = new float[14], py = new float[14];
            for (int s = 0; s < 14; s++) {
                float u = s / 13f, a = a0 + 0.6f * Mth.sin(u * 5 + t * 0.4f + k) * u;
                px[s] = cx + Mth.cos(a) * (12 + reach * u); py[s] = cy + Mth.sin(a) * (12 + reach * u) * 0.8f;
            }
            for (int s = 0; s < 13; s++) seg(g, px[s], py[s], px[s + 1], py[s + 1], Math.max(1, 3 - s / 5) + 1, 0xFFAA64FF);
            for (int s = 0; s < 13; s++) seg(g, px[s], py[s], px[s + 1], py[s + 1], Math.max(1, 3 - s / 5), 0xFF040208);
        }
        float pr = 15 + Mth.sin(t * 0.25f);
        disc(g, cx, cy, pr + 2, 0xFF3C1E6E); disc(g, cx, cy, pr + 1, 0xFF8250DC); disc(g, cx, cy, pr, 0xFFE1C3FF);
        disc(g, cx, cy, pr - 1, 0xFF7846C8); disc(g, cx, cy, pr - 2, 0xFF0A0510); disc(g, cx, cy, pr - 3, 0xFF000000);
        for (float[] f : front) dot(g, f[0], f[1], ringColour((int) f[3], f[2]));
        for (int k = 0; k < 40; k++) {                        // specks spiralling in
            float ph = (t * 0.025f + k / 40f) % 1, r = 52 * (1 - ph) + 14, a = k * 2.399f + ph * 6;
            dot(g, cx + Mth.cos(a) * r, cy + Mth.sin(a) * r * 0.7f, dim(0xFFD2A0FF, 0.25f + 0.75f * ph));
        }
        float burst = t - suckAt - 10;                        // the shockwave when he takes your offering
        if (burst > 0 && burst < 8) {
            float r = 16 + burst * 6;
            for (int i = 0; i < 90; i++) { float a = i / 90f * Mth.TWO_PI; dot(g, cx + Mth.cos(a) * r, cy + Mth.sin(a) * r * 0.8f, dim(0xFFE6C8FF, 1 - burst / 8)); }
        }
    }
    static int ringColour(int ri, float br) { return ri == 0 ? argb(255, (int) (240 * br), (int) (215 * br), (int) (255 * br)) : argb(255, (int) (180 * br), (int) (110 * br), (int) (255 * br)); }

    void request(GuiGraphics g, float t, int mx, int my, boolean tree) {
        int cx = x0 + BHX, cy = y0 + BHY;
        centred(g, "HE SEEKS", cx, y0 + 22, GOLD);
        boolean done = st.getBoolean("done");
        int held = st.getInt("held"), need = Math.max(1, st.getInt("need"));
        float frac = done ? 1 : Math.min(1, held / (float) need);
        boolean full = frac >= 1;
        for (int k = 0; k < 96; k++) {                        // how much of it you carry
            float a = -Mth.HALF_PI + k / 96f * Mth.TWO_PI;
            float pulse = 0.7f + 0.3f * Mth.sin(t * 0.25f - k * 0.2f);
            dot(g, cx + Mth.cos(a) * 20, cy + Mth.sin(a) * 20, k / 96f < frac ? dim(full ? 0xFF96FFBE : GOLD_L, pulse) : 0xFF322246);
        }
        float sk = t - suckAt;
        if (sk >= 0 && sk < 10) {                             // pulled into the hole, spinning
            float k = 1 - sk / 10f;
            g.pose().pushPose();
            g.pose().translate(cx, cy, 100);
            g.pose().mulPose(com.mojang.math.Axis.ZP.rotationDegrees(sk * 72));
            g.pose().scale(k, k, 1);
            g.renderItem(suckIcon, -8, -8);
            g.pose().popPose();
        } else if (!done && !reqIcon.isEmpty()) {
            int bob = Math.round(Mth.sin(t * 0.2f));
            g.renderItem(reqIcon, cx - 8, cy - 8 + bob);
            g.renderItemDecorations(font, reqIcon, cx - 8, cy - 8 + bob);
        }
        if (done) {
            centred(g, "He is satisfied.", cx, y0 + 134, GREEN);
            centred(g, "Return " + st.getString("next") + ",", cx, y0 + 144, GRAY);
            centred(g, "somewhere new.", cx, y0 + 154, GRAY);
        } else {
            centred(g, "You carry " + held, cx, y0 + 112, full ? GREEN : RED);
            String name = need + "x " + st.getString("reqName");
            centred(g, font.plainSubstrByWidth(name, 104), cx, y0 + 134, WHITE);
            centred(g, st.getString("tier"), cx, y0 + 144, GRAY);
            int rw = st.getInt("reward");
            centred(g, rw + " Sigil" + (rw > 1 ? "s" : "") + " + 1 skill point", cx, y0 + 154, GOLD);
        }
        // the Offer button: hold it until it fills
        int bx0 = cx - 40, by0 = y0 + 172, bx1 = cx + 40, by1 = y0 + 190;
        boolean hover = !tree && !done && mx >= bx0 && mx <= bx1 && my >= by0 && my <= by1;
        panel(g, bx0, by0, bx1, by1, hover ? 0xFF2C1842 : 0xFF1C102A, done ? GOLD_D : GOLD);
        float hold = holdOffer ? Mth.clamp((t - holdStart) / HOLD_OFFER, 0, 1) : 0;
        if (hold > 0) {
            g.fill(bx0 + 1, by0 + 1, bx0 + 1 + (int) ((bx1 - bx0 - 1) * hold), by1, 0xFF783CC8);
            int sw = (int) (t * 6) % (bx1 - bx0);
            seg(g, bx0 + sw, by0 + 1, bx0 + sw - 4, by1 - 1, 1, 0xFFDCBEFF);
        }
        String s = done ? "Fulfilled" : pending ? "..." : hold > 0 ? "Hold..." : "Offer";
        centred(g, s, cx, by0 + 5, done ? GRAY : hover ? GOLD_L : WHITE);
        if (hover) for (int k = 0; k < 4; k++) { float a = t * 0.3f + k * Mth.HALF_PI; dot(g, cx + Mth.cos(a) * 44, by0 + 9 + Mth.sin(a) * 12, GLOW); }
    }

    static final int CX = 216, CY = 33, CW = 136, CH = 17;

    int cardAt(double mx, double my) {
        for (int i = 0; i < wareList().size(); i++) if (in(mx, my, CX - 3, CY + i * (CH + 1), CX + CW + 1, CY + i * (CH + 1) + CH - 1)) return i;
        return -1;
    }
    ListTag wareList() { return st.getList("wares", Tag.TAG_COMPOUND); }

    void wares(GuiGraphics g, float t, int mx, int my, boolean tree) {
        text(g, "WARES", x0 + CX + 2, y0 + 22, GOLD);
        ListTag w = wareList();
        int hov = tree ? -1 : cardAt(mx, my);
        int sigils = shownSigils;
        for (int i = 0; i < w.size(); i++) {
            CompoundTag c = w.getCompound(i);
            boolean hv = i == hov, ok = c.getBoolean("ok"), owned = c.getBoolean("owned");
            int x = x0 + CX - (hv ? 3 : 0), y = y0 + CY + i * (CH + 1);
            panel(g, x, y, x + CW, y + CH - 1, hv ? 0xFF221434 : VOID2, hv ? VIOL : 0xFF362250);
            if (hv) {                                         // a shimmer sweeps across
                int sx = (int) (t * 7) % (CW + 30) - 15;
                for (int k = 0; k < 6; k++) if (sx + k > 0 && sx + k < CW) seg(g, x + sx + k, y + 1, x + sx + k - 5, y + CH - 2, 1, argb(255, 90 - k * 10, 60 - k * 6, 140 - k * 12));
            }
            float hold = holdCard == i ? Mth.clamp((t - holdStart) / HOLD_BUY, 0, 1) : 0;
            if (hold > 0) g.fill(x + 1, y + 1, x + 1 + (int) ((CW - 1) * hold), y + CH - 1, 0x88783CC8);
            if (i == flashCard && t - flashAt < 12) g.fill(x + 1, y + 1, x + CW, y + CH - 1, argb((int) (180 * (1 - (t - flashAt) / 12)), 220, 190, 255));
            g.renderItem(stack(c.getCompound("icon")), x + 2, y);
            boolean can = ok || owned;
            String cost = owned ? "owned" : String.valueOf(c.getInt("cost"));
            int cw = font.width(cost);
            String name = c.getString("name"), fit = font.plainSubstrByWidth(name, CW - 21 - cw - (owned ? 10 : 20));
            if (!fit.equals(name)) fit = font.plainSubstrByWidth(name, CW - 21 - cw - (owned ? 10 : 20) - font.width("..")).trim() + "..";
            text(g, fit, x + 21, y + 5, owned ? GRAY : can ? WHITE : 0xFFAAA0B9);
            text(g, cost, x + CW - (owned ? 4 : 14) - cw, y + 5, owned ? 0xFF8C7AAA : sigils >= c.getInt("cost") ? GOLD_L : RED);
            if (!owned) sigilPip(g, x + CW - 11, y + 4);
        }
    }

    static void sigilPip(GuiGraphics g, int x, int y) {
        g.fill(x + 2, y, x + 6, y + 8, GOLD_D); g.fill(x, y + 2, x + 8, y + 6, GOLD_D);
        g.fill(x + 2, y + 1, x + 6, y + 7, GOLD); g.fill(x + 1, y + 2, x + 7, y + 6, GOLD);
        g.fill(x + 3, y + 3, x + 5, y + 5, VIOL);
    }

    void titleBar(GuiGraphics g, float t, int mx, int my) {
        text(g, "The Hollow Merchant", x0 + 24, y0 + 6, GLOW);
        g.renderItem(new ItemStack(Items.WRITTEN_BOOK), x0 + 144, y0 + 2);
        g.renderItem(new ItemStack(Items.ENDER_EYE), x0 + 164, y0 + 2);
        // the sigil coin spins; the count jumps when it changes
        if (sigilsAt >= 0 && t >= sigilsAt) { shownSigils = sigilsTarget; bumpAt = t; sigilsAt = -1; }
        float k = Math.abs(Mth.cos(t * 0.12f));
        int cx = x0 + W - 64;
        g.pose().pushPose();
        g.pose().translate(cx + 4, y0 + 9, 0);
        g.pose().scale(Math.max(0.15f, k), 1, 1);
        sigilPip(g, -4, -4);
        g.pose().popPose();
        float b = Mth.clamp(1 - (t - bumpAt) / 8, 0, 1);
        text(g, String.valueOf(shownSigils), cx + 11, y0 + 6 - (int) (3 * b), b > 0 ? GREEN : GOLD_L);
        text(g, "Sigils", cx - 4 - font.width("Sigils"), y0 + 6, GOLD);
        boolean xh = in(mx, my, W - 16, 3, W - 5, 14);        // leave
        text(g, "x", x0 + W - 13, y0 + 5, xh ? RED : 0xFFB48CDC);
    }

    void frame(GuiGraphics g, float t) {
        int ax = x0, ay = y0, bx = x0 + W - 1, by = y0 + H - 1;
        g.renderOutline(ax, ay, W, H, GOLD_D);
        g.renderOutline(ax + 1, ay + 1, W - 2, H - 2, GOLD);
        g.renderOutline(ax + 2, ay + 2, W - 4, H - 4, 0xFF281A0E);
        int n = 26;                                           // runes light up in a wave along the bottom
        for (int i = 0; i < n; i++) {
            float x = ax + 12 + i * (W - 24) / (float) (n - 1);
            float k = (float) Math.pow(Math.max(0, Math.cos((i / (float) n - t / 40f) * Mth.TWO_PI)), 6);
            int c = mix(GOLD_D, GLOW, k);
            g.fill((int) x, by - 1, (int) x + 1, by + 2, c); g.fill((int) x - 1, by, (int) x + 2, by + 1, c);
        }
        int[][] corners = {{ax, ay, 1, 1}, {bx, ay, -1, 1}, {ax, by, 1, -1}, {bx, by, -1, -1}};
        for (int[] cr : corners) {                            // void tendrils creeping over each corner
            for (int k = 0; k < 3; k++) {
                float a0 = (float) Math.toRadians(14 + 30 * k), len = 14 + 4 * Mth.sin(t * 0.12f + k * 2 + cr[0] * 0.01f);
                float[] px = new float[18], py = new float[18];
                for (int s = 0; s < 18; s++) {
                    float u = s / 17f, a = a0 + 0.9f * Mth.sin(t * 0.15f + u * 4 + k) * u;
                    px[s] = cr[0] + cr[2] * Mth.cos(a) * len * u * 1.4f; py[s] = cr[1] + cr[3] * Mth.sin(a) * len * u;
                }
                for (int s = 0; s < 17; s++) seg(g, px[s], py[s], px[s + 1], py[s + 1], Math.max(1, (int) (4 * (1 - s / 18f)) + 1) + 2, 0xFFAA64FF);
                for (int s = 0; s < 17; s++) seg(g, px[s], py[s], px[s + 1], py[s + 1], Math.max(1, (int) (4 * (1 - s / 18f)) + 1), 0xFF040208);
            }
            g.fill(cr[0] - 3, cr[1] - 1, cr[0] + 4, cr[1] + 2, VIOL); g.fill(cr[0] - 1, cr[1] - 3, cr[0] + 2, cr[1] + 4, VIOL);
            g.fill(cr[0], cr[1], cr[0] + 1, cr[1] + 1, WHITE);
        }
    }

    int treeAt(double mx, double my) {
        for (int i = 0; i < 5; i++) {
            int cx = x0 + 60 + i * 60, cy = y0 + 100;
            if (Math.abs(mx - cx) <= 16 && Math.abs(my - cy) <= 16) return i;
        }
        return -1;
    }

    void treeOverlay(GuiGraphics g, float t, int mx, int my) {
        g.fill(x0 + 3, y0 + 3, x0 + W - 3, y0 + H - 3, 0xD8080410);
        centred(g, "Where should his gift settle?", x0 + W / 2, y0 + 40, GLOW);
        int left = st.getInt("points");
        if (left > 1) centred(g, left + " points to place", x0 + W / 2, y0 + 52, GRAY);
        int hov = treeAt(mx, my);
        for (int i = 0; i < 5; i++) {
            int cx = x0 + 60 + i * 60, cy = y0 + 100;
            boolean hv = i == hov;
            float r = hv ? 17 : 15;
            for (int k = 0; k < 48; k++) {                    // each path is a small orbit of light
                float a = k / 48f * Mth.TWO_PI + t * (0.05f + i * 0.01f) * (i % 2 == 0 ? 1 : -1);
                float br = 0.4f + 0.6f * Mth.sin(a * 3 + t * 0.2f);
                dot(g, cx + Mth.cos(a) * r, cy + Mth.sin(a) * r * 0.85f, dim(hv ? GLOW : VIOL, Math.max(0.2f, br)));
            }
            disc(g, cx, cy, 11, hv ? 0xFF2A1640 : 0xFF140A20);
            g.renderItem(TREE_ICONS[i], cx - 8, cy - 8);
            String name = Character.toUpperCase(TREE_NAMES[i].charAt(0)) + TREE_NAMES[i].substring(1);
            centred(g, name, cx, cy + 22, hv ? GOLD_L : WHITE);
        }
        if (t - treeFlashAt < 10) g.fill(x0 + 3, y0 + 3, x0 + W - 3, y0 + H - 3, argb((int) (120 * (1 - (t - treeFlashAt) / 10)), 200, 160, 255));
    }

    void tooltips(GuiGraphics g, float t, int mx, int my, boolean tree) {
        List<Component> tip = new ArrayList<>();
        if (tree) {
            int i = treeAt(mx, my);
            if (i >= 0) {
                tip.add(Component.literal("\"" + TREE_LINES[i] + "\"").withStyle(ChatFormatting.DARK_PURPLE));
                tip.add(Component.literal("Click: +1 skill point here").withStyle(ChatFormatting.GOLD));
            }
        } else if (in(mx, my, 144, 2, 160, 18)) {
            tip.add(Component.literal("Whispers of the Hollow").withStyle(ChatFormatting.DARK_PURPLE));
            ListTag l = st.getList("lore", Tag.TAG_STRING);
            for (int i = 0; i < l.size(); i++) tip.add(Component.literal(l.getString(i)).withStyle(i == l.size() - 1 ? ChatFormatting.DARK_PURPLE : ChatFormatting.GRAY));
        } else if (in(mx, my, 164, 2, 180, 18)) {
            tip.add(Component.literal("His visits").withStyle(ChatFormatting.AQUA));
            tip.add(Component.literal("Today he waits in the " + st.getString("hub") + " hub.").withStyle(ChatFormatting.GRAY));
            tip.add(Component.literal("He leaves at midnight.").withStyle(ChatFormatting.GRAY));
            tip.add(Component.literal("He returns " + st.getString("next") + ", somewhere new.").withStyle(ChatFormatting.GRAY));
        } else if (in(mx, my, BHX - 20, BHY - 20, BHX + 20, BHY + 20) && !st.getBoolean("done")) {
            tip.add(Component.literal(st.getString("reqName") + " x" + st.getInt("need")).withStyle(ChatFormatting.LIGHT_PURPLE));
            tip.add(Component.literal("He seeks this today. (" + st.getString("tier") + ")").withStyle(ChatFormatting.GRAY));
            int held = st.getInt("held"), need = st.getInt("need");
            tip.add(held >= need ? Component.literal("You carry " + held + ". Hold Offer to hand them over.").withStyle(ChatFormatting.GREEN)
                    : Component.literal("You carry " + held + " - bring " + (need - held) + " more.").withStyle(ChatFormatting.RED));
        } else {
            int i = cardAt(mx, my);
            if (i >= 0) {
                CompoundTag c = wareList().getCompound(i);
                tip.add(Component.literal(c.getString("name")).withStyle(ChatFormatting.LIGHT_PURPLE));
                tip.add(Component.literal(c.getInt("cost") + " sigils").withStyle(ChatFormatting.GOLD));
                ListTag d = c.getList("desc", Tag.TAG_STRING);
                for (int k = 0; k < d.size(); k++) tip.add(Component.literal(d.getString(k)).withStyle(ChatFormatting.GRAY));
                tip.add(Component.literal("\"" + c.getString("quote") + "\"").withStyle(ChatFormatting.DARK_PURPLE));
                tip.add(Component.literal(c.getString("status")).withStyle(c.getBoolean("ok") ? ChatFormatting.GREEN : c.getBoolean("owned") ? ChatFormatting.DARK_PURPLE : ChatFormatting.RED));
            }
        }
        if (tip.isEmpty()) return;
        g.flush();
        g.pose().pushPose();
        g.pose().translate(0, 0, 500);                        // above the skill-tree icons
        g.renderComponentTooltip(font, tip, mx, my);
        g.pose().popPose();
    }

    // ---------- input ----------
    void holdTick(float t, int mx, int my) {
        if (holdOffer && t - holdStart >= HOLD_OFFER) {
            holdOffer = false; pending = true;
            send("offer", "");
        }
        if (holdCard >= 0) {
            if (cardAt(mx, my) != holdCard) holdCard = -1;
            else if (t - holdStart >= HOLD_BUY) {
                String id = wareList().getCompound(holdCard).getString("id");
                holdCard = -1; pending = true;
                send("buy", id);
            }
        }
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button != 0 || now() < 10) return super.mouseClicked(mx, my, button);
        float t = now();
        if (in(mx, my, W - 16, 3, W - 5, 14)) { click(); onClose(); return true; }
        if (pending) return true;
        if (st.getInt("points") > 0 && t - suckAt > 18) {
            int i = treeAt(mx, my);
            if (i >= 0) { click(); pending = true; send("tree", TREE_NAMES[i]); }
            return true;
        }
        int cx = BHX;
        if (in(mx, my, cx - 40, 172, cx + 41, 191) && !st.getBoolean("done")) {
            if (st.getInt("held") >= st.getInt("need")) { holdOffer = true; holdStart = t; click(); }
            else { shakeAt = t; say("Bring me " + (st.getInt("need") - st.getInt("held")) + " more " + st.getString("reqName") + "."); }
            return true;
        }
        int i = cardAt(mx, my);
        if (i >= 0) {
            CompoundTag c = wareList().getCompound(i);
            if (c.getBoolean("ok")) { holdCard = i; holdStart = t; click(); }
            else { shakeAt = t; say(c.getString("status")); }
            return true;
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        holdOffer = false; holdCard = -1;
        return super.mouseReleased(mx, my, button);
    }
}
