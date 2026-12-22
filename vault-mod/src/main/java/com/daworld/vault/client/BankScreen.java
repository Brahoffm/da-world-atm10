package com.daworld.vault.client;

import com.daworld.vault.ModRegistry;
import com.daworld.vault.bank.BankMenu;
import com.daworld.vault.bank.BankNet;
import com.daworld.vault.bank.Banker;
import com.daworld.vault.bank.Banks;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;

import static com.daworld.vault.client.Draw.argb;
import static com.daworld.vault.client.Draw.dim;
import static com.daworld.vault.client.Draw.disc;
import static com.daworld.vault.client.Draw.dot;
import static com.daworld.vault.client.Draw.ease;
import static com.daworld.vault.client.Draw.mix;
import static com.daworld.vault.client.Draw.panel;
import static com.daworld.vault.client.Draw.seg;

/**
 * The bank window (design: tools/bank_screen_mock.py). The banker stands in an airlock on the left, the selected tab and
 * the inventory are real slots in the middle, the six tabs are on the right. A locked tab shows a round vault door:
 * hold the button, the ring fills, the wheel spins and the door swings open.
 */
public class BankScreen extends AbstractContainerScreen<BankMenu> {
    record Theme(int bg, int panel, int hi, int edge, int acc, int accl, int trim, int trimd, int arch, float r, float g, float b, String name, String title) {}
    static final Theme NYX = new Theme(0xFF080A1A, 0xFF0F132C, 0xFF1A224A, 0xFF304282, 0xFF5AE1FF, 0xFFCDF8FF, 0xFFE8BE50, 0xFF826224, 0xFF102450, .35f, .75f, 1f, "Nyx", "Personal Banking"),
            ORION = new Theme(0xFF120D10, 0xFF201A1E, 0xFF382A2A, 0xFF6E4C34, 0xFFFFA63C, 0xFFFFE4A0, 0xFFD29C52, 0xFF7E562A, 0xFF401A16, 1f, .5f, .25f, "Orion", "Faction Vaults");
    static final int W = 380, H = 232, GX = BankMenu.GX, GY = BankMenu.GY, IY = BankMenu.IY, TX = 284, WHITE = 0xFFFFFFFF, GRAY = 0xFF9296B0, GREEN = 0xFF78FFA0, RED = 0xFFFF605A;
    static final int HOLD = 24, OPENING = 30;
    static final String[] ACCESS = {"No access", "View only", "Deposit", "Limited", "Full access"};
    enum Over { NONE, LOG, RULES, NAME }

    final Theme th;
    final long opened = Util.getMillis();
    final float[][] stars = new float[170][4];
    Banker dummy;
    EditBox search, name;
    Over over = Over.NONE;
    String speech = "";
    int realX, realY;
    float speechAt, unlockAt = -99, shakeAt = -99, tabAt = -99, holdStart;
    boolean hold, pending;
    /** what was under the mouse this frame, drawn last */
    private List<Component> tip = List.of();

    public BankScreen(BankMenu m, Inventory inv, Component title) {
        super(m, inv, title);
        imageWidth = W; imageHeight = H; th = m.personal ? NYX : ORION;
        Random r = new Random(3);
        for (float[] s : stars) { s[0] = r.nextFloat() * W; s[1] = r.nextFloat() * H; s[2] = r.nextInt(3) == 0 ? 2 : 1; s[3] = r.nextFloat(); }
    }

    public static void show(CompoundTag s) { if (Minecraft.getInstance().screen instanceof BankScreen b) b.update(s); }

    void update(CompoundTag s) {
        pending = false;
        String ev = s.getString("event"), say = s.getString("say");
        if (!say.isEmpty()) { speech = say; speechAt = now(); }
        switch (ev) {
            case "unlocked" -> { unlockAt = now(); sound(SoundEvents.VAULT_OPEN_SHUTTER, 0.8f); sound(SoundEvents.PLAYER_LEVELUP, 0.7f); }
            case "error" -> { shakeAt = now(); sound(SoundEvents.VAULT_REJECT_REWARDED_PLAYER, 1f); }
            case "tab" -> { tabAt = now(); if (over != Over.LOG) over(Over.NONE); }
            case "open" -> sound(SoundEvents.VAULT_ACTIVATE, 1f);
            default -> {}
        }
    }

    float now() { return (Util.getMillis() - opened) / 50f; }
    void send(String a, String b) { PacketDistributor.sendToServer(new BankNet.Act(menu.containerId, a, b)); }
    static void sound(SoundEvent s, float pitch) { Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(s, pitch)); }
    CompoundTag st() { return menu.state; }
    CompoundTag tab(int i) { return st().getList("tabs", Tag.TAG_COMPOUND).getCompound(i); }
    String tabName(int i) { String n = tab(i).getString("name"); return n.isEmpty() ? "Tab " + (i + 1) : n; }
    boolean ready() { return st().contains("owned"); }
    boolean opening() { return now() - unlockAt < OPENING; }
    boolean locked() { return ready() && !st().getBoolean("none") && menu.sel >= menu.owned; }
    boolean covered() { return over != Over.NONE || opening(); }

    @Override protected void init() {
        super.init();
        String had = search == null ? "" : search.getValue();
        search = new EditBox(font, leftPos + GX + 5, topPos + 119, 150, 10, Component.literal("Search your bank"));
        search.setBordered(false); search.setMaxLength(32); search.setValue(had); search.setResponder(s -> send("find", s));
        name = new EditBox(font, leftPos + GX + 28, topPos + 88, 106, 12, Component.literal("Tab name"));
        name.setMaxLength(14);
        if (menu.personal) addWidget(search);
        addWidget(name);
        name.visible = over == Over.NAME;
        if (dummy == null && minecraft.level != null) dummy = new Banker((menu.personal ? ModRegistry.NYX : ModRegistry.ORION).get(), minecraft.level);
    }
    @Override protected void containerTick() { if (dummy != null) dummy.tickCount++; search.visible = menu.personal && menu.size() > 0 && !covered(); }

    void over(Over o) {
        over = o; name.visible = o == Over.NAME;
        if (o == Over.NAME) { name.setValue(tab(menu.sel).getString("name")); setFocused(name); } else if (getFocused() == name) setFocused(null);
    }

    // ---------- drawing ----------
    @Override public void render(GuiGraphics g, int mx, int my, float pt) {
        tip = List.of();
        float t = now();
        g.pose().pushPose();
        if (t - shakeAt < 8) g.pose().translate((float) Math.sin((t - shakeAt) * 3) * 2 * (1 - (t - shakeAt) / 8), 0, 0);
        boolean c = covered();
        realX = mx; realY = my;
        super.render(g, c ? -999 : mx, c ? -999 : my, pt);
        if (search.visible) {
            g.pose().pushPose(); g.pose().translate(0, 0, 10);
            search.render(g, mx, my, pt);
            if (search.getValue().isEmpty() && !search.isFocused()) g.drawString(font, "Search your bank...", leftPos + GX + 5, topPos + 119, dim(GRAY, .7f), false);
            g.pose().popPose();
        }
        if (c) {
            g.flush(); g.pose().pushPose(); g.pose().translate(0, 0, 400);
            if (opening()) door(g, t, true); else overlay(g, t, mx, my, pt);
            g.pose().popPose();
        }
        g.pose().popPose();
        if (hold) {
            if (!in(mx, my, GX + 29, 184, GX + 133, 204) || !locked()) hold = false;
            else if (t - holdStart >= HOLD) { hold = false; pending = true; send("unlock", ""); }
        }
        if (!tip.isEmpty()) g.renderComponentTooltip(font, tip, mx, my); else if (!c) renderTooltip(g, mx, my);
    }

    boolean in(double mx, double my, int ax, int ay, int bx, int by) { return mx >= leftPos + ax && mx < leftPos + bx && my >= topPos + ay && my < topPos + by; }
    void text(GuiGraphics g, String s, int x, int y, int c) { g.drawString(font, s, leftPos + x, topPos + y, c, true); }
    void mid(GuiGraphics g, String s, int x, int y, int c) { text(g, s, x - font.width(s) / 2, y, c); }
    String fit(String s, int w) { return font.width(s) <= w ? s : font.plainSubstrByWidth(s, w - 6).trim() + ".."; }

    boolean button(GuiGraphics g, int mx, int my, int ax, int ay, int bx, int by, String s, boolean on, String... help) {
        boolean hv = on && in(mx, my, ax, ay, bx + 1, by + 1);
        panel(g, leftPos + ax, topPos + ay, leftPos + bx, topPos + by, hv ? th.hi : th.panel, on ? hv ? th.accl : th.trim : th.trimd);
        mid(g, s, (ax + bx + 1) / 2, ay + (by - ay) / 2 - 3, !on ? GRAY : hv ? th.accl : WHITE);
        if (hv && help.length > 0) { tip = new ArrayList<>(); for (String h : help) tip.add(Component.literal(h).withColor(tip.isEmpty() ? th.acc : GRAY)); }
        return hv;
    }

    @Override protected void renderBg(GuiGraphics g, float pt, int mx, int my) {
        float t = now();
        g.fill(leftPos, topPos, leftPos + W, topPos + H, th.bg);
        g.setColor(th.r, th.g, th.b, 1);
        int u = Mth.floor(t * .5f) % 512, w1 = Math.min(W, 512 - u);
        com.mojang.blaze3d.systems.RenderSystem.enableBlend();
        g.blit(Draw.NEBULA, leftPos, topPos, w1, H, u, 0, w1, H, 512, 256);
        if (w1 < W) g.blit(Draw.NEBULA, leftPos + w1, topPos, W - w1, H, 0, 0, W - w1, H, 512, 256);
        g.setColor(1, 1, 1, 1);
        for (float[] s : stars) dot(g, leftPos + ((s[0] - t * .15f * s[2]) % W + W) % W, topPos + s[1], mix(th.bg, s[2] == 2 ? th.accl : th.edge, .35f + .5f * Mth.abs(Mth.sin(t * .2f + s[3] * 20))));
        airlock(g, t, mx, my);
        text(g, th.name, 18, 8, th.acc); text(g, "- " + th.title, 22 + font.width(th.name), 8, th.trim);
        String r = menu.personal ? menu.owned + " of 6 tabs" : fit(st().getString("faction"), 130);
        if (ready()) text(g, r, W - 24 - font.width(r), 8, th.accl);
        text(g, "x", W - 17, 7, in(mx, my, W - 21, 4, W - 8, 17) ? RED : th.trim);
        frame(g, t);
        if (!ready()) return;
        if (st().getBoolean("none")) { nobody(g); return; }
        tabs(g, t, mx, my);
        if (locked()) { door(g, t, false); return; }
        grid(g, t, mx, my);
    }
    @Override protected void renderLabels(GuiGraphics g, int mx, int my) {
        String q = search.getValue().toLowerCase(Locale.ROOT);
        if (q.isEmpty() || menu.size() == 0) return;
        g.pose().pushPose(); g.pose().translate(0, 0, 320);         // over the items: dims what doesn't match
        for (int i = 0; i < menu.size(); i++) {
            Slot s = menu.slots.get(i);
            if (!s.getItem().getHoverName().getString().toLowerCase(Locale.ROOT).contains(q)) g.fill(s.x, s.y, s.x + 16, s.y + 16, 0xC0000000 | th.bg & 0xFFFFFF);
        }
        g.pose().popPose();
    }

    void frame(GuiGraphics g, float t) {
        int x = leftPos, y = topPos, x1 = x + W - 1, y1 = y + H - 1;
        g.renderOutline(x, y, W, H, th.trimd); g.renderOutline(x + 1, y + 1, W - 2, H - 2, th.trim); g.renderOutline(x + 2, y + 2, W - 4, H - 4, dim(th.trimd, .3f));
        for (int i = 0; i < 34; i++) {                                // status lamps chase along the frame
            int c = mix(th.trimd, th.accl, (float) Math.pow(Math.max(0, Math.cos((i / 34f - t / 36f) * Mth.TWO_PI)), 8)), lx = x + 14 + i * (W - 28) / 33;
            g.fill(lx - 1, y - 1, lx + 2, y + 2, c); g.fill(lx - 1, y1 - 1, lx + 2, y1 + 2, c);
        }
        for (int sx = -1; sx <= 1; sx += 2) for (int sy = -1; sy <= 1; sy += 2) {      // bolted corner plates
            int cx = sx > 0 ? x : x1, cy = sy > 0 ? y : y1;
            for (int k = -3; k < 15; k++) {
                int len = 15 - k - 3, a = cx - sx * 3, b = a + sx * len, yy = cy + sy * k;
                g.fill(Math.min(a, b), yy, Math.max(a, b) + 1, yy + 1, k == -3 ? th.trim : th.trimd);
                g.fill(b, yy, b + 1, yy + 1, th.trim); g.fill(a, yy, a + 1, yy + 1, th.trim);
            }
            g.fill(cx + sx - 1, cy + sy - 1, cx + sx + 2, cy + sy + 2, th.accl);
        }
    }

    void airlock(GuiGraphics g, float t, int mx, int my) {
        int ax = leftPos + 9, ay = topPos + 23, bx = leftPos + 97, by = topPos + 152;
        for (int y = ay; y <= by; y++) {                              // a rounded pane
            int d = Math.min(y - ay, by - y), in = d >= 12 ? 0 : 12 - (int) Math.sqrt(144 - (12 - d) * (12 - d));
            g.fill(ax + in, y, bx + 1 - in, y + 1, th.trim);
            if (d > 0) g.fill(ax + Math.max(1, in + (d < 5 ? 2 : 1)), y, bx + 1 - Math.max(1, in + (d < 5 ? 2 : 1)), y + 1, th.arch);
        }
        float cx = (ax + bx) / 2f, cy = (ay + by) / 2f;
        for (int k = 0; k < 110; k++) {
            float a = k * 2.399f, r = (k * 1.3f + t * .8f) % 72, x = cx + Mth.cos(a) * r * .6f, y = cy + Mth.sin(a) * r * .85f;
            if (x > ax + 4 && x < bx - 4 && y > ay + 4 && y < by - 4) dot(g, x, y, mix(th.arch, th.acc, r / 90));
        }
        for (int y : new int[]{30, 64, 98}) for (int x : new int[]{ax, bx}) g.fill(x - 1, ay + y - 3, x + 2, ay + y + 4, th.acc);
        if (dummy != null) InventoryScreen.renderEntityInInventoryFollowsMouse(g, ax + 2, ay + 4, bx - 2, by - 2, menu.personal ? 41 : 38, .0625f, Mth.clamp(realX, cx - 45, cx + 45), Mth.clamp(realY, cy - 40, cy + 25), dummy);   // a glance, not a lean
        panel(g, leftPos + 7, topPos + 158, leftPos + 99, topPos + 223, th.panel, th.edge);
        text(g, th.name, 12, 162, th.acc);
        var lines = font.split(Component.literal(speech.substring(0, Mth.clamp((int) ((t - speechAt) * 1.4f), 0, speech.length()))), 84);
        for (int i = 0; i < Math.min(5, lines.size()); i++) g.drawString(font, lines.get(i), leftPos + 12, topPos + 174 + i * 9, mix(WHITE, th.acc, .25f), true);
    }

    int tabAtMouse(double mx, double my) { for (int i = 0; i < 6; i++) if (in(mx, my, TX - 4, 36 + i * 22, W - 9, 56 + i * 22)) return i; return -1; }

    void tabs(GuiGraphics g, float t, int mx, int my) {
        text(g, "TABS", TX + 2, 23, th.trim);
        int hov = covered() ? -1 : tabAtMouse(mx, my);
        boolean find = !search.getValue().isEmpty();
        for (int i = 0; i < 6; i++) {
            CompoundTag c = tab(i);
            boolean on = i == menu.sel, own = i < menu.owned, next = i == menu.owned;
            int x = leftPos + TX - (on ? 4 : i == hov && (own || next) ? 2 : 0), y = topPos + 36 + i * 22;
            boolean hit = find && c.getBoolean("hit");
            panel(g, x, y, leftPos + W - 10, y + 19, on || i == hov ? th.hi : th.panel, hit ? GREEN : on ? th.acc : own ? th.edge : dim(th.edge, .6f));
            ItemStack ic = BankMenu.icon(c.getString("icon"));
            if (own && !ic.isEmpty()) g.renderItem(ic, x + 3, y + 2);
            else {
                disc(g, x + 11, y + 10, 7, own ? th.trim : th.trimd); disc(g, x + 11, y + 10, 6, dim(th.bg, .6f));
                for (int k = 0; k < 3; k++) { float a = (own ? t * .1f + i : 0) + k * 2.094f; seg(g, x + 11, y + 10, x + 11 + Mth.cos(a) * 5, y + 10 + Mth.sin(a) * 5, 1, own ? th.acc : dim(th.trimd, .8f)); }
            }
            int w = leftPos + W - 12 - (x + 22);
            g.drawString(font, fit(own ? tabName(i) : "Tab " + (i + 1), w), x + 22, y + 2, own ? WHITE : GRAY, true);
            g.drawString(font, fit(own ? menu.personal ? "27 slots" : ACCESS[c.getInt("mine")] : c.getString("cost"), w), x + 22, y + 11, own ? th.acc : dim(GRAY, .8f), true);
            if (i == hov && (own || !on)) tip = own ? List.of(Component.literal(tabName(i)).withColor(th.acc), Component.literal(menu.personal ? "Only yours. Holds anything." : "Your access: " + ACCESS[c.getInt("mine")]).withColor(GRAY))
                    : List.of(Component.literal("Tab " + (i + 1) + " - locked").withColor(th.trim), Component.literal(next ? "Click to see its door." : "Unlock the tabs before it first.").withColor(GRAY));
        }
        boolean lead = st().getBoolean("lead"), own = menu.sel < menu.owned, c = covered();
        int hx = c ? -999 : mx;
        if (menu.personal) {
            button(g, hx, my, TX, 172, W - 10, 188, "Rename tab", own, "Give this tab a name", "It's only a label: any item fits.");
            button(g, hx, my, TX, 192, W - 10, 208, "Tab icon", own, "Pick up an item and click here", "It shows on the tab; you keep the item.", "Empty-handed: back to the dial.");
        } else {
            button(g, hx, my, TX, 172, TX + 41, 188, "Log", own, "Who put in and took what");
            if (st().getBoolean("owner")) button(g, hx, my, TX + 45, 172, W - 10, 188, "Rules", menu.owned > 0, "What members may do with each tab");
            button(g, hx, my, TX, 192, TX + 41, 208, "Name", own && lead, "Rename this tab"); button(g, hx, my, TX + 45, 192, W - 10, 208, "Icon", own && lead, "Pick up an item and click here");
        }
    }

    /** x range of the Deposit / Restock / Sort buttons */
    static final int[][] TOOLS = {{0, 51}, {55, 106}, {110, 161}};
    int toolY() { return menu.personal ? 96 : 128; }

    void grid(GuiGraphics g, float t, int mx, int my) {
        int n = menu.size(), used = 0;
        for (int i = 0; i < n; i++) {
            Slot s = menu.slots.get(i);
            if (s.hasItem()) used++;
            int x = leftPos + s.x - 1, y = topPos + s.y - 1;
            float wave = Mth.clamp(1 - Math.abs((t - tabAt) * 1.6f - (i % 9 + i / 9)) / 3, 0, 1);           // a ripple when the tab changes
            g.fill(x, y, x + 18, y + 18, mix(th.edge, th.bg, .35f)); g.fill(x + 1, y + 1, x + 17, y + 17, mix(th.panel, th.acc, .04f + .4f * wave));
        }
        for (int i = BankMenu.SLOTS; i < BankMenu.SLOTS + 36; i++) {
            Slot s = menu.slots.get(i);
            int x = leftPos + s.x - 1, y = topPos + s.y - 1;
            g.fill(x, y, x + 18, y + 18, mix(th.edge, th.bg, .6f)); g.fill(x + 1, y + 1, x + 17, y + 17, dim(th.bg, .75f));
        }
        text(g, tabName(menu.sel), GX + 1, 24, th.accl);
        String r = menu.access == Banks.LIMITED ? "Taken " + st().getInt("taken") + " of " + st().getInt("limit") + " today" : menu.access < Banks.FULL ? ACCESS[menu.access] : used + " / " + n;
        text(g, r, GX + 161 - font.width(r), 24, menu.access < Banks.FULL ? th.acc : GRAY);
        if (menu.access == Banks.NONE) mid(g, "Your leader keeps this tab closed.", GX + 81, 76, GRAY);
        int hx = covered() ? -999 : mx, y = toolY(), h = menu.personal ? 15 : 13;
        button(g, hx, my, GX, y, GX + 51, y + h, "Deposit", menu.access >= Banks.DEPOSIT, "Puts in items this tab already has", "Shift-click: everything but your hotbar");
        button(g, hx, my, GX + 55, y, GX + 106, y + h, "Restock", menu.access == Banks.FULL, "Tops up the stacks you carry");
        button(g, hx, my, GX + 110, y, GX + 161, y + h, "Sort", menu.access == Banks.FULL, "Stacks and sorts this tab");
        if (menu.personal) { panel(g, leftPos + GX, topPos + 115, leftPos + GX + 161, topPos + 129, dim(th.bg, .6f), search.isFocused() ? th.acc : th.edge); text(g, "Inventory", GX + 1, 133, GRAY); }
    }

    void nobody(GuiGraphics g) {
        mid(g, "You have no faction yet", 238, 70, th.accl);
        String[] l = {"Start one, and it gets its own vault:", "/ftbteams party create <name>", "", "Then bring in your crew:", "/ftbteams party invite <player>"};
        for (int i = 0; i < l.length; i++) mid(g, l[i], 238, 92 + i * 12, l[i].startsWith("/") ? th.acc : GRAY);
    }

    static void ell(GuiGraphics g, float cx, float cy, float r, float sx, int c) {
        for (int dy = -Mth.floor(r); dy <= Mth.floor(r); dy++) { float h = (float) Math.sqrt(Math.max(0, r * r - dy * dy)) * sx; g.fill(Mth.floor(cx - h), Mth.floor(cy + dy), Mth.ceil(cx + h), Mth.floor(cy + dy) + 1, c); }
    }

    /** the vault door of the next tab; when open is true it plays the unlocking over the window */
    void door(GuiGraphics g, float t, boolean open) {
        int mx = leftPos + GX + 81; float cx = mx, cy = topPos + 92, R = 50, k = open ? t - unlockAt : 0, swing = open ? ease((k - 8) / 14f) : 0, held = hold ? Mth.clamp((t - holdStart) / HOLD, 0, 1) : 0;
        if (open) g.fill(leftPos + 104, topPos + 20, leftPos + 278, topPos + 226, argb((int) (255 * Mth.clamp((OPENING - k) / 6, 0, 1)), th.bg >> 16 & 255, th.bg >> 8 & 255, th.bg & 255));
        float fill = open || pending ? 1 : held, turn = open ? 2 + k * .25f : held * 2;
        disc(g, cx, cy, R + 7, th.trim); disc(g, cx, cy, R + 6, th.trimd); disc(g, cx, cy, R + 3, 0xFF030208);
        for (int i = 0; i < 120; i++) { float a = i * 2.399f + t * .06f, r = (i * .9f + t) % R; dot(g, cx + Mth.cos(a + r * .05f) * r, cy + Mth.sin(a + r * .05f) * r, mix(0xFF030208, th.accl, 1 - r / R)); }
        for (int i = 0; i < 72; i++) {
            float a = -Mth.HALF_PI + i / 72f * Mth.TWO_PI; int x = Mth.floor(cx + Mth.cos(a) * (R + 5)), y = Mth.floor(cy + Mth.sin(a) * (R + 5)); boolean on = i / 72f < fill;
            g.fill(x - 1, y - 1, x + (on ? 1 : 0), y + (on ? 1 : 0), on ? mix(th.acc, WHITE, .4f * Mth.abs(Mth.sin(t * .3f - i * .2f))) : dim(th.trimd, .5f));
        }
        float sx = Mth.cos(swing * Mth.HALF_PI);
        if (sx > .06f) {
            float x = cx - (1 - sx) * R; int steel = mix(th.panel, 0xFF969CAC, .42f);
            ell(g, x, cy, R, sx, th.trim); ell(g, x, cy, R - 1, sx, steel); ell(g, x, cy, R * .82f, sx, th.trimd); ell(g, x, cy, R * .82f - 1, sx, dim(steel, .75f)); ell(g, x, cy, R * .6f, sx, th.trim); ell(g, x, cy, R * .6f - 1, sx, dim(steel, .92f));
            float r1 = R * (.96f - .14f * Math.min(1, turn / 2));
            for (int i = 0; i < 8; i++) { float a = i * Mth.PI / 4; seg(g, x + Mth.cos(a) * R * .66f * sx, cy + Mth.sin(a) * R * .66f, x + Mth.cos(a) * r1 * sx, cy + Mth.sin(a) * r1, 4, th.trim); }
            for (int i = 0; i < 6; i++) { float a = i * Mth.PI / 3 + turn * 2.4f; seg(g, x, cy, x + Mth.cos(a) * R * .5f * sx, cy + Mth.sin(a) * R * .5f, 3, th.trimd); seg(g, x, cy, x + Mth.cos(a) * R * .48f * sx, cy + Mth.sin(a) * R * .48f, 2, th.trim); }
            for (int i = 0; i < 80; i++) { float a = i / 80f * Mth.TWO_PI; g.fill(Mth.floor(x + Mth.cos(a) * R * .4f * sx), Mth.floor(cy + Mth.sin(a) * R * .4f), Mth.floor(x + Mth.cos(a) * R * .4f * sx) + 2, Mth.floor(cy + Mth.sin(a) * R * .4f) + 2, th.trim); }
            ell(g, x, cy, R * .16f, sx, th.accl); ell(g, x, cy, R * .16f - 1, sx, th.acc);
        }
        if (open) { if (swing > .9f) mid(g, "UNLOCKED", GX + 81, 88, th.accl); return; }
        mid(g, (menu.personal ? "PERSONAL TAB " : "FACTION TAB ") + (menu.sel + 1), GX + 81, 24, th.trim);
        int need = st().getInt("need"), have = st().getInt("held");
        boolean can = have >= need && st().getBoolean("lead");
        mid(g, fit(need + "x " + st().getString("needName"), 172), GX + 81, 157, WHITE);
        mid(g, "You carry " + have, GX + 81, 168, have >= need ? GREEN : RED);
        panel(g, leftPos + GX + 29, topPos + 184, leftPos + GX + 133, topPos + 204, can ? th.hi : th.panel, can ? th.trim : th.trimd);
        if (held > 0) g.fill(leftPos + GX + 30, topPos + 185, leftPos + GX + 30 + (int) (103 * held), topPos + 204, mix(th.acc, th.bg, .4f));
        mid(g, held > 0 ? "Hold..." : pending ? "..." : "Hold to unlock", GX + 81, 190, can ? th.accl : GRAY);
        mid(g, st().getBoolean("lead") ? "Taken from your inventory" : "A leader or co-leader unlocks it", GX + 81, 211, GRAY);
    }

    void overlay(GuiGraphics g, float t, int mx, int my, float pt) {
        g.fill(leftPos + 104, topPos + 20, leftPos + 278, topPos + 226, 0xF0000000 | th.bg & 0xFFFFFF);
        g.renderOutline(leftPos + 104, topPos + 20, 174, 206, th.edge);
        mid(g, over == Over.LOG ? tabName(menu.sel) + " - log" : over == Over.RULES ? "What members may do" : "Name this tab", 191, 26, th.trim);
        if (over == Over.NAME) { name.render(g, mx, my, pt); button(g, mx, my, 150, 110, 188, 126, "Save", true); button(g, mx, my, 194, 110, 232, 126, "Cancel", true); return; }
        if (over == Over.LOG) {
            ListTag l = st().getList("log", Tag.TAG_STRING);
            if (l.isEmpty()) mid(g, "Nothing yet.", 191, 100, GRAY);
            for (int i = 0; i < l.size(); i++) {
                String[] p = l.getString(i).split("\\|", 5); if (p.length < 5) continue;
                boolean took = p[2].equals("took"); int y = 40 + i * 10;
                text(g, fit(p[1] + (took ? " -" : " +") + p[3] + " " + p[4], 164), 109, y, took ? RED : GREEN);
                if (in(mx, my, 106, y, 276, y + 10)) tip = List.of(Component.literal(p[1] + (took ? " took " : " put in ") + p[3] + " " + p[4]).withColor(took ? RED : GREEN), Component.literal(p[0]).withColor(GRAY));
            }
        } else {
            text(g, "per day", 230, 40, GRAY);
            for (int i = 0; i < menu.owned; i++) {
                int y = 52 + i * 22, a = tab(i).getInt("access");
                text(g, fit(tabName(i), 46), 109, y + 4, WHITE);
                button(g, mx, my, 157, y, 219, y + 15, ACCESS[a], true, ACCESS[a], new String[]{"Members can't open this tab.", "Members can look, not take.", "Members can put items in.", "Members put in, and take a few stacks a day.", "Members use it freely."}[a], "Click: next. Right-click: back.");
                if (a == Banks.LIMITED) { button(g, mx, my, 223, y, 234, y + 15, "-", true); mid(g, String.valueOf(tab(i).getInt("limit")), 246, y + 4, th.accl); button(g, mx, my, 257, y, 268, y + 15, "+", true); }
            }
            mid(g, "Co-leaders have full access.", 191, 190, GRAY);
        }
        button(g, mx, my, 170, 206, 212, 220, "Back", true);
    }

    // ---------- input ----------
    boolean hit(double mx, double my, int ax, int ay, int bx, int by) { if (!in(mx, my, ax, ay, bx + 1, by + 1)) return false; sound(SoundEvents.UI_BUTTON_CLICK.value(), 1f); return true; }

    @Override public boolean mouseClicked(double mx, double my, int b) {
        if (in(mx, my, W - 21, 4, W - 8, 17)) { onClose(); return true; }
        if (!ready() || opening() || pending) return true;
        if (over != Over.NONE) { overlayClick(mx, my, b); return true; }
        if (st().getBoolean("none")) return super.mouseClicked(mx, my, b);
        if (getFocused() == search && !in(mx, my, GX, 115, GX + 162, 130)) setFocused(null);
        boolean lead = st().getBoolean("lead"), own = menu.sel < menu.owned;
        int i = tabAtMouse(mx, my);
        if (i >= 0) { if (i != menu.sel && i <= menu.owned) { sound(SoundEvents.UI_BUTTON_CLICK.value(), 1.2f); send("tab", String.valueOf(i)); } return true; }
        if (locked()) {
            if (in(mx, my, GX + 29, 184, GX + 133, 204)) {
                if (st().getInt("held") >= st().getInt("need") && lead) { hold = true; holdStart = now(); sound(SoundEvents.VAULT_INSERT_ITEM, .8f); }
                else send("unlock", "");                                  // the server says what is missing
            }
            return true;
        }
        if (own) {
            int y = toolY(), h = menu.personal ? 15 : 13;
            if (menu.access >= Banks.DEPOSIT && hit(mx, my, GX, y, GX + 51, y + h)) { send("deposit", hasShiftDown() ? "all" : ""); return true; }
            if (menu.access == Banks.FULL && hit(mx, my, GX + 55, y, GX + 106, y + h)) { send("restock", ""); return true; }
            if (menu.access == Banks.FULL && hit(mx, my, GX + 110, y, GX + 161, y + h)) { send("sort", ""); return true; }
            if (menu.personal) {
                if (hit(mx, my, TX, 172, W - 10, 188)) { over(Over.NAME); return true; }
                if (hit(mx, my, TX, 192, W - 10, 208)) { send("icon", ""); return true; }
            } else {
                if (hit(mx, my, TX, 172, TX + 41, 188)) { over(Over.LOG); return true; }
                if (lead && hit(mx, my, TX, 192, TX + 41, 208)) { over(Over.NAME); return true; }
                if (lead && hit(mx, my, TX + 45, 192, W - 10, 208)) { send("icon", ""); return true; }
            }
        }
        if (!menu.personal && st().getBoolean("owner") && menu.owned > 0 && hit(mx, my, TX + 45, 172, W - 10, 188)) { over(Over.RULES); return true; }
        return super.mouseClicked(mx, my, b);
    }

    void overlayClick(double mx, double my, int b) {
        if (over == Over.NAME) {
            name.mouseClicked(mx, my, b); setFocused(name);
            if (hit(mx, my, 150, 110, 188, 126)) save(); else if (hit(mx, my, 194, 110, 232, 126)) over(Over.NONE);
            return;
        }
        if (hit(mx, my, 170, 206, 212, 220)) { over(Over.NONE); return; }
        if (over == Over.RULES) for (int i = 0; i < menu.owned; i++) {
            int y = 52 + i * 22, a = tab(i).getInt("access"), l = tab(i).getInt("limit"), step = hasShiftDown() ? 10 : 1;
            if (hit(mx, my, 157, y, 219, y + 15)) send("access", i + ":" + (a + (b == 1 ? 4 : 1)) % 5);
            else if (a == Banks.LIMITED && hit(mx, my, 223, y, 234, y + 15)) send("limit", i + ":" + Math.max(1, l - step));
            else if (a == Banks.LIMITED && hit(mx, my, 257, y, 268, y + 15)) send("limit", i + ":" + Math.min(64, l + step));
        }
    }
    void save() { send("name", name.getValue()); over(Over.NONE); }

    @Override public boolean mouseReleased(double mx, double my, int b) { hold = false; return covered() || super.mouseReleased(mx, my, b); }
    @Override protected boolean hasClickedOutside(double mx, double my, int l, int t, int b) { return super.hasClickedOutside(mx, my, l, t, b); }

    @Override public boolean keyPressed(int key, int scan, int mods) {
        if (key == 256) { if (over != Over.NONE) { over(Over.NONE); return true; } if (search.isFocused()) { setFocused(null); return true; } return super.keyPressed(key, scan, mods); }
        if (over == Over.NAME) { if (key == 257 || key == 335) save(); else name.keyPressed(key, scan, mods); return true; }
        if (search.isFocused()) { search.keyPressed(key, scan, mods); return true; }        // so typing an "e" doesn't close the bank
        if (covered() && !minecraft.options.keyInventory.matches(key, scan)) return true;
        return super.keyPressed(key, scan, mods);
    }
}
