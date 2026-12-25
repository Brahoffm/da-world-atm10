package com.daworld.hollowvoid.client.menu;

import com.daworld.hollowvoid.ModRegistry;
import com.daworld.hollowvoid.menu.MenuNet;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static com.daworld.hollowvoid.client.menu.DwGui.*;

/**
 * The Event Horizon Menu (; or /dw). Left: a map of the spawn island; hover a dome to read about it, click to travel there
 * (the server runs the warm-up). Right: today (the Hollow Merchant, this week's Rift boss), you, and the server pages.
 * The server sends the state (DwMenu.state) and does the travelling; this only draws it and sends the clicks.
 */
public class DwMenuScreen extends Screen {
    static final int W = 402, H = 220;
    static final int LX0 = 8, LX1 = 208, MAP_Y0 = 40, MAP_Y1 = 164, RX0 = 216, RX1 = 394;
    static final float K = 1.12f;
    /** name, x, z from spawn, radius, colour, shine, line (the server's DwMenu.PLACES order; 6 is the Rift) */
    record Dome(String name, float dx, float dz, float r, int col, int shine, String line) {}
    static final Dome[] DOMES = {
            new Dome("Spawn", 0, 0, 15, 0xFF82B4F0, 0xFFE1F0FF, "The main dome, with the portal to the wild."),
            new Dome("Frost Hub", 0, -29, 10, 0xFF96DCF0, 0xFFEBFAFF, "The north dome. Ice and snow."),
            new Dome("Mushroom Hub", 29, 0, 10, 0xFFC83C3C, 0xFFF0C8BE, "The east dome. Giant mushrooms."),
            new Dome("End Hub", 0, 29, 10, 0xFFDCD7A0, 0xFFBE96DC, "The south dome. End stone and chorus."),
            new Dome("Nether Hub", -29, 0, 10, 0xFF961E28, 0xFF3CAA96, "The west dome. Nylium and a lava pool."),
            new Dome("The Vault", 26, -26, 7, 0xFFD6A846, 0xFF282628, "The bank: your bank and your faction's vault.")};
    static final String[] HUB_NAMES = {"Frost Hub", "Mushroom Hub", "End Hub", "Nether Hub"};
    static final String[] JOBS = {"Give an unemployed villager", "a workstation:", "", "Engineer - Create Depot", "Network Tech - AE2 Inscriber",
            "Technician - Metallurgic", "  Infuser (Mekanism)", "", "Each one offers new quests", "every day: 5 easy, 5 medium,", "5 hard and 1 legendary."};

    CompoundTag st;
    long gotAt = Util.getMillis();
    final long opened = Util.getMillis();
    String page = "home";
    public int x0, y0;
    final Buttons buttons = new Buttons();
    int hover = -1;
    final float[][] speck = new float[150][3];
    final float[] edge = new float[48];

    public DwMenuScreen(CompoundTag state) {
        super(Component.literal("Event Horizon Menu"));
        st = state;
        Random r = new Random(2);
        for (float[] s : speck) { s[0] = r.nextFloat() * Mth.TWO_PI; s[1] = (float) Math.sqrt(r.nextFloat()) * 50; s[2] = r.nextFloat(); }
        for (int i = 0; i < edge.length; i++) edge[i] = 55 + r.nextFloat() * 6 - 3;
    }

    /** a state from the server: open the menu, refresh it, or close it (travel started) */
    public static void show(CompoundTag tag) {
        Minecraft mc = Minecraft.getInstance();
        switch (tag.getString("for")) {
            case "menu" -> { if (mc.screen instanceof DwMenuScreen s) { s.st = tag; s.gotAt = Util.getMillis(); } else mc.setScreen(new DwMenuScreen(tag)); }
            case "pause" -> { if (mc.screen instanceof DwPauseScreen p) p.setState(tag); }
            case "close" -> { if (mc.screen instanceof DwMenuScreen) mc.setScreen(null); }
            default -> {}
        }
    }

    static void send(String a, String b) { PacketDistributor.sendToServer(new MenuNet.Act(a, b)); }
    float ticks(float pt) { return (Util.getMillis() - opened) / 50f; }
    long since() { return Util.getMillis() - gotAt; }

    @Override public boolean isPauseScreen() { return false; }
    @Override protected void init() { x0 = (width - W) / 2; y0 = (height - H) / 2; }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        renderBackground(g, mx, my, pt);
        float t = ticks(pt);
        float open = Mth.clamp(t / 6f, 0, 1);
        int cy = y0 + H / 2, half = (int) (H * (open * open * (3 - 2 * open)) / 2) + 1;
        if (open < 1) g.enableScissor(x0 - 4, cy - half, x0 + W + 5, cy + half);
        window(g, x0, y0, x0 + W, y0 + H, t);
        buttons.clear();
        top(g);
        travel(g, mx, my, t);
        switch (page) {
            case "rules" -> pageList(g, "SERVER RULES", st.getList("rules", Tag.TAG_STRING), true);
            case "jobs" -> pageJobs(g);
            default -> today(g, t);
        }
        footer(g);
        buttons.render(g, mx, my);
        if (open < 1) {
            g.disableScissor();
            g.fill(x0, cy - half - 1, x0 + W + 1, cy - half + 1, GOLD_L);
            g.fill(x0, cy + half - 1, x0 + W + 1, cy + half + 1, GOLD_L);
        }
    }

    void top(GuiGraphics g) {
        int x = x0, y = y0;
        // the dome glyph
        for (int i = 0; i < 7; i++) { int w = (int) Math.round(Math.sqrt(49 - (6 - i) * (6 - i))); g.fill(x + 15 - w, y + 7 + i, x + 15 + w, y + 8 + i, ICE); }
        for (int i = 10; i < 21; i += 3) g.fill(x + i, y + 8, x + i + 1, y + 13, ICED);
        g.fill(x + 7, y + 13, x + 24, y + 15, ICEL);
        text(g, "Event Horizon Menu", x + 28, y + 9, ICEL);
        if (PackUpdates.outdated()) { int bx = x + 32 + tw("Event Horizon Menu"); g.fill(bx, y + 7, bx + tw("Pack out of date") + 6, y + 18, 0xFF6A1A1A); outline(g, bx, y + 7, bx + tw("Pack out of date") + 5, y + 17, RED); flat(g, "Pack out of date", bx + 3, y + 9, 0xFFFFD0C8); }
        int rx = x + W - 8;
        String pts = String.valueOf(st.getInt("points")), sig = String.valueOf(st.getInt("sigils")), name = st.getString("name");
        rx -= tw(pts); text(g, pts, rx, y + 9, GREEN); rx -= 18; g.renderItem(new ItemStack(Items.EXPERIENCE_BOTTLE), rx, y + 5);
        rx -= tw(sig) + 6; text(g, sig, rx, y + 9, GOLD_L); rx -= 18; g.renderItem(new ItemStack(ModRegistry.HOLLOW_MARK.get()), rx, y + 5);
        rx -= tw(name) + 8; text(g, name, rx, y + 9, WHITE);
        var mc = Minecraft.getInstance();
        if (mc.player != null) net.minecraft.client.gui.components.PlayerFaceRenderer.draw(g, mc.player.getSkin(), rx - 11, y + 9, 8);
        g.fill(x + 4, y + 22, x + W - 4, y + 23, GOLD_D);
    }

    // ---------- the map ----------
    float mapCx() { return x0 + (LX0 + LX1) / 2f + 6; }
    float mapCy() { return y0 + (MAP_Y0 + MAP_Y1) / 2f - 9; }
    float[] riftAt() {
        float rx = Mth.clamp(st.getInt("riftX") * K, -66, 66), rz = Mth.clamp(st.getInt("riftZ") * K, -18, 18);
        if (Math.abs(rx) < 60 && Math.abs(rz) < 60) rx = -63;           // keep the gate on the island's edge
        return new float[]{mapCx() + rx, mapCy() + rz};
    }

    void travel(GuiGraphics g, int mx, int my, float t) {
        int x = x0, y = y0;
        header(g, x + LX0, y + 28, LX1 - LX0, "TRAVEL", GOLD);
        panel(g, x + LX0, y + MAP_Y0, x + LX1, y + MAP_Y1, 0xFF060914, NAVY3);
        g.enableScissor(x + LX0 + 1, y + MAP_Y0 + 1, x + LX1, y + MAP_Y1);
        float cx = mapCx(), cy = mapCy();
        island(g, cx, cy + 5, 0xFF46424A, 0xFF46424A);
        island(g, cx, cy, 0xFF386834, 0xFF548C46);
        for (float[] s : speck) {
            int px = Math.round(cx + Mth.cos(s[0]) * s[1]), py = Math.round(cy + Mth.sin(s[0]) * s[1] * 0.88f);
            g.fill(px, py, px + 1, py + 1, s[2] > 0.5f ? 0xFF42783C : 0xFF305C2E);
        }
        for (int i = 1; i <= 4; i++) {                                     // paths
            Dome d = DOMES[i];
            int ax = Math.round(Math.min(cx, cx + d.dx * K)), bx = Math.round(Math.max(cx, cx + d.dx * K)), ay = Math.round(Math.min(cy, cy + d.dz * K)), by = Math.round(Math.max(cy, cy + d.dz * K));
            if (d.dx == 0) g.fill(Math.round(cx) - 1, ay, Math.round(cx) + 2, by, 0xFF969696); else g.fill(ax, Math.round(cy) - 1, bx, Math.round(cy) + 2, 0xFF969696);
        }
        for (int i = 0; i < 30; i++) { float k = i / 30f; int px = Math.round(cx + 26 * K * k), py = Math.round(cy - 26 * K * k); g.fill(px - 1, py - 1, px + 1, py + 1, 0xFF969696); }
        // what the mouse is over
        hover = -1;
        if (mx >= x + LX0 && mx <= x + LX1 && my >= y + MAP_Y0 && my <= y + MAP_Y1) {
            float best = 1e9f;
            for (int i = 0; i < DOMES.length; i++) {
                float dx = mx - (cx + DOMES[i].dx * K), dy = my - (cy + DOMES[i].dz * K), dd = dx * dx + dy * dy;
                if (dd < (DOMES[i].r + 3) * (DOMES[i].r + 3) && dd < best) { best = dd; hover = i; }
            }
            float[] ra = riftAt();
            if (hover < 0 && Math.abs(mx - ra[0]) < 9 && Math.abs(my - ra[1]) < 11) hover = 6;
        }
        // the Hollow Rift gate
        float[] ra = riftAt();
        for (int i = 0; i < 3; i++) {
            float a0 = t * 0.15f + i * 2.1f;
            for (int j = 0; j < 14; j++) {
                float a = a0 + j * 0.25f;
                int px = Math.round(ra[0] + Mth.cos(a) * 6), py = Math.round(ra[1] + Mth.sin(a) * 8);
                g.fill(px, py, px + 1, py + 1, mix(0xFF965CE6, 0xFFE6C8FF, i / 3f));
            }
        }
        if (hover == 6) ring(g, ra[0], ra[1], 11, GOLD_L);
        flat(g, "Rift", Math.round(ra[0]) - 10, Math.round(ra[1]) + 11, VIOL);
        // the domes
        for (int i = 0; i < DOMES.length; i++) {
            Dome d = DOMES[i];
            float px = cx + d.dx * K, py = cy + d.dz * K;
            if (hover == i) { ring(g, px, py, d.r + 4, GOLD_L); ring(g, px, py, d.r + 3, GOLD); }
            disc(g, px, py + 2, d.r, 0xFF1E1E24);
            disc(g, px, py, d.r, d.col);
            ring(g, px, py, d.r, mix(d.col, 0xFFFFFFFF, 0.3f));
            disc(g, px - d.r * 0.2f, py - d.r * 0.3f, d.r * 0.3f, d.shine);
        }
        // the Merchant's eye on today's hub
        int hub = st.getInt("merchant");
        if (hub >= 0) { Dome d = DOMES[hub + 1]; eye(g, cx + d.dx * K + 10, cy + d.dz * K - 10, t); }
        // you
        var mc = Minecraft.getInstance();
        if (mc.player != null && mc.level != null && mc.level.dimension() == net.minecraft.world.level.Level.OVERWORLD) {
            BlockPos sp = mc.level.getSharedSpawnPos();
            float px = cx + (float) (mc.player.getX() - sp.getX()) * K, py = cy + (float) (mc.player.getZ() - sp.getZ()) * K;
            if (px > x + LX0 + 3 && px < x + LX1 - 3 && py > y + MAP_Y0 + 3 && py < y + MAP_Y1 - 3) {
                float yaw = mc.player.getYRot() * Mth.DEG_TO_RAD;
                float fx = -Mth.sin(yaw), fz = Mth.cos(yaw);
                for (int i = 0; i < 5; i++) { int ax = Math.round(px + fx * i), ay = Math.round(py + fz * i); g.fill(ax - (i < 2 ? 1 : 0), ay - (i < 2 ? 1 : 0), ax + 1, ay + 1, i == 4 ? 0xFF000000 : WHITE); }
                g.fill(Math.round(px) - 1, Math.round(py) - 1, Math.round(px) + 2, Math.round(py) + 2, WHITE);
                outline(g, Math.round(px) - 2, Math.round(py) - 2, Math.round(px) + 2, Math.round(py) + 2, 0xFF000000);
            }
        }
        flat(g, "N", x + LX0 + 4, y + MAP_Y1 - 11, DIM);
        g.fill(x + LX0 + 6, y + MAP_Y1 - 19, x + LX0 + 7, y + MAP_Y1 - 13, DIM);
        g.disableScissor();
        // the caption: the place under the mouse
        if (hover >= 0) {
            String name = hover == 6 ? "The Hollow Rift" : DOMES[hover].name, line = hover == 6 ? "The void gate on the west ledge. This week: " + st.getString("boss") + "." : DOMES[hover].line;
            if (hover >= 1 && hover <= 4 && st.getInt("merchant") == hover - 1) line = "The Hollow Merchant waits here today.";
            panel(g, x + LX0 + 1, y + 141, x + LX1 - 1, y + 163, 0xF00A1024, GOLD_D);
            text(g, name, x + LX0 + 5, y + 144, GOLD_L);
            text(g, "- click to travel", x + LX0 + 9 + tw(name), y + 144, GREEN);
            text(g, font().plainSubstrByWidth(line, LX1 - LX0 - 9), x + LX0 + 5, y + 153, GRAY);
        }
        // home, the wild, the cooldown
        buttons.add(x + LX0, y + 169, 64, 20, "Home", new ItemStack(Items.OAK_DOOR), Kind.NAVY, () -> send("home", ""));
        buttons.add(x + LX0 + 68, y + 169, 72, 20, "The Wild", new ItemStack(Items.ENDER_PEARL), Kind.NAVY, () -> send("wild", ""));
        long cd = st.getLong("cooldown") - since();
        if (st.getBoolean("travelling")) { text(g, "Travelling...", x + LX0 + 146, y + 172, ICE); text(g, "hold still", x + LX0 + 146, y + 181, DIM); }
        else if (cd > 0) { text(g, "Ready in " + (cd + 999) / 1000 + "s", x + LX0 + 146, y + 172, RED); text(g, "travel cooldown", x + LX0 + 146, y + 181, DIM); }
        else { text(g, "Ready", x + LX0 + 146, y + 172, GREEN); text(g, "to travel", x + LX0 + 146, y + 181, DIM); }
    }

    /** the island: a wobbly ellipse, filled row by row */
    void island(GuiGraphics g, float cx, float cy, int fill, int rim) {
        int n = edge.length;
        float[] xs = new float[n], ys = new float[n];
        for (int i = 0; i < n; i++) { float a = i * Mth.TWO_PI / n; xs[i] = cx + Mth.cos(a) * edge[i] * 1.05f; ys[i] = cy + Mth.sin(a) * edge[i] * 0.92f; }
        int top = (int) Math.floor(cy - 60), rows = 122;
        float[] lo = new float[rows], hi = new float[rows];
        java.util.Arrays.fill(lo, 1e9f); java.util.Arrays.fill(hi, -1e9f);
        for (int i = 0; i < n; i++) {
            float ax = xs[i], ay = ys[i], bx = xs[(i + 1) % n], by = ys[(i + 1) % n];
            int steps = (int) (Math.max(Math.abs(bx - ax), Math.abs(by - ay)) * 2) + 1;
            for (int s = 0; s <= steps; s++) {
                float k = s / (float) steps, px = ax + (bx - ax) * k; int row = Math.round(ay + (by - ay) * k) - top;
                if (row >= 0 && row < rows) { lo[row] = Math.min(lo[row], px); hi[row] = Math.max(hi[row], px); }
            }
        }
        for (int r = 0; r < rows; r++) if (hi[r] >= lo[r]) {
            g.fill(Math.round(lo[r]), top + r, Math.round(hi[r]) + 1, top + r + 1, fill);
            g.fill(Math.round(lo[r]), top + r, Math.round(lo[r]) + 1, top + r + 1, rim);
            g.fill(Math.round(hi[r]), top + r, Math.round(hi[r]) + 1, top + r + 1, rim);
        }
    }

    static void eye(GuiGraphics g, float x, float y, float t) {
        ring(g, x, y, 6 + 1.5f * Mth.sin(t * 0.2f), 0xFF965CE6);
        g.fill(Math.round(x) - 3, Math.round(y) - 2, Math.round(x) + 4, Math.round(y) + 3, 0xFF140A22);
        outline(g, Math.round(x) - 3, Math.round(y) - 2, Math.round(x) + 3, Math.round(y) + 2, VIOL);
        g.fill(Math.round(x), Math.round(y), Math.round(x) + 1, Math.round(y) + 1, 0xFFF0DCFF);
    }

    // ---------- the right side ----------
    void today(GuiGraphics g, float t) {
        int x = x0, y = y0;
        header(g, x + RX0, y + 28, RX1 - RX0, "TODAY", GOLD);
        panel(g, x + RX0, y + 40, x + RX1, y + 72, 0xE60E162E, NAVY3);
        eye(g, x + RX0 + 11, y + 51, t);
        text(g, "The Hollow Merchant", x + RX0 + 22, y + 44, VIOL);
        int hub = st.getInt("merchant");
        long ms = st.getLong("merchantMs") - since();
        if (hub >= 0) {
            text(g, "At the " + HUB_NAMES[hub], x + RX0 + 22, y + 54, ICEL);
            text(g, "Leaves in " + span(ms), x + RX0 + 22, y + 63, DIM);
            buttons.add(x + RX1 - 30, y + 52, 26, 14, "Go", null, Kind.NAVY, () -> send("travel", String.valueOf(hub + 1)));
        } else {
            text(g, "Away today", x + RX0 + 22, y + 54, GRAY);
            text(g, "Arrives in " + span(ms), x + RX0 + 22, y + 63, DIM);
        }
        panel(g, x + RX0, y + 76, x + RX1, y + 108, 0xE60E162E, NAVY3);
        g.renderItem(new ItemStack(Items.ECHO_SHARD), x + RX0 + 3, y + 84);
        text(g, font().plainSubstrByWidth("Hollow Rift: " + st.getString("boss"), RX1 - RX0 - 26), x + RX0 + 22, y + 80, PINK);
        text(g, "Rotates in " + span(st.getLong("rotateMs") - since()), x + RX0 + 22, y + 90, ICEL);
        text(g, st.getBoolean("cleared") ? "Sigils taken this week" : "Not cleared this week", x + RX0 + 22, y + 99, st.getBoolean("cleared") ? GREEN : GOLD_L);
        header(g, x + RX0, y + 114, RX1 - RX0, "YOU", GOLD);
        int mantle = st.getInt("mantle");
        chip(g, x + RX0, new ItemStack(ModRegistry.HOLLOW_MARK.get()), st.getInt("sigils") + " Sigils", GOLD_L, 57);
        chip(g, x + RX0 + 60, new ItemStack(Items.EXPERIENCE_BOTTLE), "Skills " + st.getInt("points"), GREEN, 57);
        chip(g, x + RX0 + 120, new ItemStack(Items.ECHO_SHARD), mantle == 2 ? "Mantle" : mantle == 1 ? "Hidden" : "Mantle", mantle > 0 ? VIOL : DIM, 58);
        serverButtons(g);
    }

    void chip(GuiGraphics g, int x, ItemStack ic, String s, int c, int w) {
        int y = y0 + 126;
        panel(g, x, y, x + w, y + 20, 0xE60E162E, NAVY3);
        g.renderItem(ic, x + 2, y + 2);
        text(g, s, x + 20, y + 6, c);
    }

    void serverButtons(GuiGraphics g) {
        int x = x0, y = y0;
        if (page.equals("home")) header(g, x + RX0, y + 152, RX1 - RX0, "SERVER", GOLD);
        buttons.add(x + RX0, y + 164, 54, 20, "Rules", new ItemStack(Items.WRITABLE_BOOK), Kind.NAVY, page.equals("rules"), () -> page = "rules");
        if (PackUpdates.ON) buttons.add(x + RX0 + 57, y + 164, 66, 20, PackUpdates.outdated() ? "Update!" : "Updates", new ItemStack(Items.PAPER), PackUpdates.outdated() ? Kind.GOLD : Kind.NAVY, () -> minecraft.setScreen(new UpdatesScreen(this)));
        buttons.add(x + RX0 + (PackUpdates.ON ? 126 : 57), y + 164, RX1 - RX0 - (PackUpdates.ON ? 126 : 57), 20, "Jobs", new ItemStack(Items.EMERALD), Kind.NAVY, page.equals("jobs"), () -> page = "jobs");
    }

    void pageHead(GuiGraphics g, String title) {
        header(g, x0 + RX0, y0 + 28, RX1 - RX0 - 50, title, GOLD);
        buttons.add(x0 + RX1 - 46, y0 + 25, 46, 13, "< Today", null, Kind.NAVY, () -> page = "home");
        panel(g, x0 + RX0, y0 + 40, x0 + RX1, y0 + 160, 0xE60E162E, NAVY3);
    }

    void pageList(GuiGraphics g, String title, ListTag lines, boolean numbered) {
        pageHead(g, title);
        int y = y0 + 45, w = RX1 - RX0 - 22;
        for (int i = 0; i < lines.size(); i++) {
            String mark = numbered ? (i + 1) + "." : "-";
            text(g, mark, x0 + RX0 + 5, y, GOLD);
            for (var part : font().split(Component.literal(lines.getString(i)), w)) {
                if (y > y0 + 150) break;
                g.drawString(font(), part, x0 + RX0 + 17, y, ICEL, true);
                y += 11;
            }
        }
        serverButtons(g);
    }

    void pageJobs(GuiGraphics g) {
        pageHead(g, "QUEST VILLAGERS");
        for (int i = 0; i < JOBS.length; i++) text(g, JOBS[i], x0 + RX0 + 5, y0 + 45 + i * 10, i >= 3 && i <= 6 ? GREEN : ICEL);
        serverButtons(g);
    }

    void footer(GuiGraphics g) {
        int x = x0, y = y0;
        g.fill(x + 4, y + H - 30, x + W - 4, y + H - 29, GOLD_D);
        if (!st.getString("packUrl").isEmpty()) buttons.add(x + 8, y + H - 24, 92, 18, "Player Pack", new ItemStack(Items.FILLED_MAP), Kind.NAVY, () -> link(st.getString("packUrl")));
        if (!st.getString("guideUrl").isEmpty()) buttons.add(x + 104, y + H - 24, 70, 18, "Guide", new ItemStack(Items.KNOWLEDGE_BOOK), Kind.NAVY, () -> link(st.getString("guideUrl")));
        text(g, "Press ; to open, Esc to close", x + 184, y + H - 19, DIM);
        buttons.add(x + W - 66, y + H - 24, 58, 18, "Close", null, Kind.RED, this::onClose);
    }

    void link(String url) { if (!url.isEmpty()) ConfirmLinkScreen.confirmLinkNow(this, url); }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button == 0 && ticks(0) > 4) {
            if (buttons.click(mx, my)) return true;
            if (hover >= 0) { DwGui.click(); send("travel", String.valueOf(hover)); return true; }
            int cx = x0 + RX0 + 120, cy = y0 + 126;                       // the Mantle chip shows or hides it
            if (page.equals("home") && st.getInt("mantle") > 0 && mx >= cx && mx <= cx + 58 && my >= cy && my <= cy + 20) { DwGui.click(); send("mantle", ""); return true; }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (DwKeys.MENU.matches(key, scan) && ticks(0) > 4) { onClose(); return true; }
        return super.keyPressed(key, scan, mods);
    }
}
