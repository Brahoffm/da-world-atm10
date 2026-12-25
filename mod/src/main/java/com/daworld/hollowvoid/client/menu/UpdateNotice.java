package com.daworld.hollowvoid.client.menu;

import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.Style;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;

import static com.daworld.hollowvoid.client.menu.DwGui.*;

/**
 * The update notice on the title screen (top right, drawn over FancyMenu's layout): a gold card when the pack is out
 * of date, a small "up to date" tag otherwise; both open What's new. Out of date players also get a chat line when
 * they join.
 */
public final class UpdateNotice {
    static final Buttons buttons = new Buttons();
    static final long born = Util.getMillis();
    static boolean toldInChat;

    public static void init() {
        PackUpdates.start();
        NeoForge.EVENT_BUS.addListener((ScreenEvent.Render.Post e) -> { if (e.getScreen() instanceof TitleScreen) draw(e.getScreen(), e.getGuiGraphics(), e.getMouseX(), e.getMouseY()); });
        NeoForge.EVENT_BUS.addListener((ScreenEvent.MouseButtonPressed.Pre e) -> {
            if (PackUpdates.ON && e.getScreen() instanceof TitleScreen && e.getButton() == 0 && buttons.click(e.getMouseX(), e.getMouseY())) e.setCanceled(true);
        });
        NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingIn e) -> {
            if (!PackUpdates.outdated() || toldInChat) return;
            toldInChat = true;
            var link = Component.literal("[Download]").withStyle(Style.EMPTY.withColor(ChatFormatting.AQUA).withUnderlined(true)
                    .withClickEvent(new ClickEvent(ClickEvent.Action.OPEN_URL, PackUpdates.downloadUrl()))
                    .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.literal("Open the player pack releases"))));
            e.getPlayer().displayClientMessage(Component.literal("[Event Horizon] ").withStyle(ChatFormatting.GOLD)
                    .append(Component.literal("Your player pack is out of date (v" + PackUpdates.installed() + ", newest v" + PackUpdates.latest() + "). ").withStyle(ChatFormatting.YELLOW))
                    .append(link), false);
        });
    }

    static void draw(Screen s, GuiGraphics g, int mx, int my) {
        if (!PackUpdates.ON) return;
        float t = (Util.getMillis() - born) / 50f;
        buttons.clear();
        g.pose().pushPose();
        g.pose().translate(0, 0, 400);
        if (PackUpdates.outdated()) {
            int w = 168, h = 58, x = s.width - w - 6, y = 6;
            window(g, x, y, x + w, y + h, t);
            float pulse = 0.5f + 0.5f * Mth.sin(t * 0.25f);
            text(g, "Update available!", x + 8, y + 7, mix(GOLD, GOLD_L, pulse));
            text(g, "v" + PackUpdates.latest() + " is out. You have v" + PackUpdates.installed() + ".", x + 8, y + 18, ICEL);
            buttons.add(x + 7, y + h - 24, 76, 17, "What's new", null, Kind.NAVY, () -> Minecraft.getInstance().setScreen(new UpdatesScreen(s)));
            buttons.add(x + 87, y + h - 24, w - 94, 17, "Download", null, Kind.GOLD, () -> ConfirmLinkScreen.confirmLinkNow(s, PackUpdates.downloadUrl()));
        } else {
            String tag = PackUpdates.latest() == null ? "Pack v" + PackUpdates.installed() : "Pack v" + PackUpdates.installed() + "  up to date";
            int w = Math.max(tw(tag) + 12, 90), x = s.width - w - 6, y = 6;
            text(g, tag, x + w - 6 - tw(tag), y + 4, PackUpdates.latest() == null ? DIM : GREEN);
            buttons.add(x + w - 76, y + 15, 76, 15, "What's new", null, Kind.NAVY, () -> Minecraft.getInstance().setScreen(new UpdatesScreen(s)));
        }
        buttons.render(g, mx, my);
        g.pose().popPose();
    }
}
