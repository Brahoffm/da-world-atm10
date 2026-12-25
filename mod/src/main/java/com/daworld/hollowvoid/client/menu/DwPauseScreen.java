package com.daworld.hollowvoid.client.menu;

import com.daworld.hollowvoid.ModRegistry;
import com.mojang.realmsclient.RealmsMainScreen;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.gui.screens.GenericMessageScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.ShareToLanScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.achievement.StatsScreen;
import net.minecraft.client.gui.screens.advancements.AdvancementsScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.social.SocialInteractionsScreen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import static com.daworld.hollowvoid.client.menu.DwGui.*;

/**
 * The Esc menu (replaces the FancyMenu layout): the logo, the usual buttons with the gold Event Horizon Menu button, and a
 * "Right now" card the server fills (who's online, where the Merchant is, this week's Rift boss, your sigils).
 */
public class DwPauseScreen extends Screen {
    static final ResourceLocation LOGO = ResourceLocation.fromNamespaceAndPath("dwquests", "textures/gui/dw_logo.png");
    static final int LOGO_W = 552, LOGO_H = 222, BW = 170, CARD_W = 120;
    final Buttons buttons = new Buttons();
    final long opened = Util.getMillis();
    CompoundTag st;

    public DwPauseScreen() { super(Component.translatable("menu.game")); }

    void setState(CompoundTag t) { st = t; }

    @Override
    protected void init() {
        if (minecraft != null && minecraft.getConnection() != null) DwMenuScreen.send("status", "");
    }

    int left() { return (width - (BW + 12 + CARD_W)) / 2; }
    int top() { return Math.max(60, height / 2 - 44); }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        renderBackground(g, mx, my, pt);
        float t = (Util.getMillis() - opened) / 50f;
        int lw = 150, lh = LOGO_H * lw / LOGO_W, lx = (width - lw) / 2, ly = Math.max(4, top() - lh - 6);
        g.blit(LOGO, lx, ly, lw, lh, 0, 0, LOGO_W, LOGO_H, LOGO_W, LOGO_H);
        int bx = left(), by = top();
        Minecraft mc = minecraft;
        boolean local = mc.hasSingleplayerServer() && mc.getSingleplayerServer() != null && !mc.getSingleplayerServer().isPublished();
        buttons.clear();
        buttons.add(bx, by, BW, 20, "Back to Game", null, Kind.NAVY, () -> mc.setScreen(null));
        buttons.add(bx, by + 24, BW, 22, "Event Horizon Menu   [ " + DwKeys.MENU.getTranslatedKeyMessage().getString() + " ]", null, Kind.GOLD, () -> DwMenuScreen.send("open", ""));
        buttons.add(bx, by + 50, 83, 20, "Advancements", null, Kind.NAVY, () -> mc.setScreen(new AdvancementsScreen(mc.player.connection.getAdvancements(), this)));
        buttons.add(bx + 87, by + 50, 83, 20, "Statistics", null, Kind.NAVY, () -> mc.setScreen(new StatsScreen(this, mc.player.getStats())));
        buttons.add(bx, by + 74, 83, 20, "Options...", null, Kind.NAVY, () -> mc.setScreen(new OptionsScreen(this, mc.options)));
        if (local) buttons.add(bx + 87, by + 74, 83, 20, "Open to LAN", null, Kind.NAVY, () -> mc.setScreen(new ShareToLanScreen(this)));
        else buttons.add(bx + 87, by + 74, 83, 20, "Reporting", null, Kind.NAVY, () -> mc.setScreen(new SocialInteractionsScreen(this)));
        if (PackUpdates.ON) {
            buttons.add(bx, by + 98, 83, 20, PackUpdates.outdated() ? "Update!" : "Updates", null, PackUpdates.outdated() ? Kind.GOLD : Kind.NAVY, () -> mc.setScreen(new UpdatesScreen(this)));
            buttons.add(bx + 87, by + 98, 83, 20, "Guide", null, Kind.NAVY, () -> link("guideUrl", "https://github.com/Brahoffm/da-world-atm10#readme"));
        } else buttons.add(bx, by + 98, BW, 20, "Mods", null, Kind.NAVY, () -> mc.setScreen(new net.neoforged.neoforge.client.gui.ModListScreen(this)));
        buttons.add(bx, by + 126, BW, 20, mc.isLocalServer() ? "Save and Quit to Title" : "Disconnect", null, Kind.RED, this::disconnect);
        buttons.render(g, mx, my);
        card(g, bx + BW + 12, by, t);
        flat(g, !PackUpdates.ON ? "Event Horizon" : "Event Horizon  -  pack v" + PackUpdates.installed() + (PackUpdates.outdated() ? "  (v" + PackUpdates.latest() + " is out)" : ""), 4, height - 10, PackUpdates.outdated() ? GOLD_L : DIM);
    }

    void card(GuiGraphics g, int x, int y, float t) {
        int x1 = x + CARD_W, y1 = y + 146;
        window(g, x, y, x1, y1, t);
        text(g, "Right now", x + 7, y + 7, ICEL);
        g.fill(x + 4, y + 18, x1 - 4, y + 19, GOLD_D);
        if (st == null) { text(g, "...", x + 7, y + 26, DIM); return; }
        text(g, "Online " + st.getInt("onlineCount") + "/" + st.getInt("maxPlayers"), x + 7, y + 24, GOLD);
        ListTag on = st.getList("online", Tag.TAG_STRING);
        var conn = minecraft.getConnection();
        for (int i = 0; i < Math.min(3, on.size()); i++) {
            String n = on.getString(i);
            var info = conn != null ? conn.getPlayerInfo(n) : null;
            if (info != null) net.minecraft.client.gui.components.PlayerFaceRenderer.draw(g, info.getSkin(), x + 7, y + 35 + i * 10, 8);
            text(g, font().plainSubstrByWidth(n, CARD_W - 22), x + 18, y + 35 + i * 10, WHITE);
        }
        if (on.size() > 3) text(g, "+" + (st.getInt("onlineCount") - 3) + " more", x + 18, y + 65, DIM);
        int hub = st.getInt("merchant");
        text(g, "Merchant", x + 7, y + 76, VIOL);
        text(g, hub >= 0 ? DwMenuScreen.HUB_NAMES[hub] : "Away today", x + 7, y + 86, hub >= 0 ? ICEL : GRAY);
        text(g, "Rift boss", x + 7, y + 100, PINK);
        text(g, st.getString("boss"), x + 7, y + 110, ICEL);
        g.renderItem(new ItemStack(ModRegistry.HOLLOW_MARK.get()), x + 5, y + 124);
        text(g, st.getInt("sigils") + " Sigils", x + 23, y + 128, GOLD_L);
    }

    void link(String key, String fallback) {
        String url = st != null && !st.getString(key).isEmpty() ? st.getString(key) : fallback;
        ConfirmLinkScreen.confirmLinkNow(this, url);
    }

    /** the same steps as vanilla's pause screen */
    void disconnect() {
        Minecraft mc = minecraft;
        boolean local = mc.isLocalServer();
        ServerData server = mc.getCurrentServer();
        mc.level.disconnect();
        if (local) mc.disconnect(new GenericMessageScreen(Component.translatable("menu.savingLevel")));
        else mc.disconnect();
        TitleScreen title = new TitleScreen();
        if (local) mc.setScreen(title);
        else if (server != null && server.isRealm()) mc.setScreen(new RealmsMainScreen(title));
        else mc.setScreen(new JoinMultiplayerScreen(title));
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button == 0 && buttons.click(mx, my)) return true;
        return super.mouseClicked(mx, my, button);
    }
}
