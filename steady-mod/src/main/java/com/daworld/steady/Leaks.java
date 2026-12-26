package com.daworld.steady;

import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.LevelEvent;

import java.lang.ref.WeakReference;
import java.util.*;

/** Remembers, without holding on to them, the worlds that were closed, to see whether something else still does. */
public final class Leaks {
    private record Gone(String name, WeakReference<Object> what) {}
    private static final List<Gone> GONE = Collections.synchronizedList(new ArrayList<>());
    static void init() { NeoForge.EVENT_BUS.addListener((LevelEvent.Unload e) -> { if (e.getLevel() instanceof Level l) GONE.add(new Gone((l.isClientSide ? "client " : "server ") + l.dimension().location(), new WeakReference<>(l))); }); }
    static boolean closed(Level l) { synchronized (GONE) { for (Gone g : GONE) if (g.what.get() == l) return true; } return false; }
    static int count() { return GONE.size(); }
    /** the closed worlds that are still in memory */
    public static List<String> held() { synchronized (GONE) { GONE.removeIf(g -> g.what.get() == null); return GONE.stream().map(Gone::name).sorted().toList(); } }
}
