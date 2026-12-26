package com.daworld.steady;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.LevelEvent;

/** When the game has loaded, and each time once the player is back in the menu and the world's server has stopped, lets go of that world. Twice, because some mods only finish a moment later. */
final class Menu {
    private static int wait = 0; static Runnable later;
    static void init() {
        NeoForge.EVENT_BUS.addListener((LevelEvent.Unload e) -> wait = 0);
        NeoForge.EVENT_BUS.addListener((LevelEvent.Load e) -> { if (e.getLevel() instanceof ClientLevel l) Release.manual(l); });
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post e) -> {
            if (later != null) later.run(); Minecraft mc = Minecraft.getInstance(); if (wait < 0 || mc.level != null || mc.player != null || mc.getSingleplayerServer() != null || mc.getOverlay() != null) return;      // not under the loading screen: models are still being read then
            if (++wait != 5 && wait != 40) return; if (wait == 40) wait = -1;
            long t = System.nanoTime(); Release.models(); Release.manual(null); int n = Release.run(); if (n > 0) SteadyStar.LOG.info("Steady Star: let go of closed worlds in {} places, in {} ms", n, (System.nanoTime() - t) / 1_000_000);
        });
    }
}
