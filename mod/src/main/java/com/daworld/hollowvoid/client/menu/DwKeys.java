package com.daworld.hollowvoid.client.menu;

import com.daworld.hollowvoid.menu.MenuNet;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.PauseScreen;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.common.NeoForge;
import org.lwjgl.glfw.GLFW;

/**
 * The menus' client hooks: the ; key (Options > Controls > Da World Inc.; was the player pack's kubejs dw_keys.js),
 * the server's menu messages, and the Esc menu swapped for DwPauseScreen.
 */
public final class DwKeys {
    public static final KeyMapping MENU = new KeyMapping("key.dwquests.menu", KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_SEMICOLON, "key.categories.daworld");

    public static void init(IEventBus modBus) {
        modBus.addListener((RegisterKeyMappingsEvent e) -> e.register(MENU));
        MenuNet.clientShow = DwMenuScreen::show;
        UpdateNotice.init();
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post e) -> {
            Minecraft mc = Minecraft.getInstance();
            while (MENU.consumeClick()) if (mc.screen == null && mc.getConnection() != null) DwMenuScreen.send("open", "");
        });
        NeoForge.EVENT_BUS.addListener((ScreenEvent.Opening e) -> {
            if (e.getNewScreen() instanceof PauseScreen p && p.showsPauseMenu() && !Boolean.getBoolean("dwquests.vanillaPause"))
                e.setNewScreen(new DwPauseScreen());
        });
    }
}
