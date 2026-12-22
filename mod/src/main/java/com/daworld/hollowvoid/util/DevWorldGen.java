package com.daworld.hollowvoid.util;

import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/** Development only (-Ddwquests.genworld=true): the dev server makes its world and stops, so the test client can load it. */
public final class DevWorldGen {
    public static void init() {
        if (!Boolean.getBoolean("dwquests.genworld")) return;
        NeoForge.EVENT_BUS.addListener((ServerStartedEvent e) -> e.getServer().halt(false));
    }
}
