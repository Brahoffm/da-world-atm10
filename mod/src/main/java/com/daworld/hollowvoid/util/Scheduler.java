package com.daworld.hollowvoid.util;

import com.daworld.hollowvoid.HollowVoid;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.ArrayList;
import java.util.List;

/** Runs code a number of server ticks from now (the skills' timelines). */
public final class Scheduler {
    private record Job(long due, String name, Runnable run) {}
    private static final List<Job> JOBS = new ArrayList<>();
    private static long tick;

    public static void later(int ticks, String name, Runnable run) { JOBS.add(new Job(tick + Math.max(1, ticks), name, run)); }

    @SubscribeEvent
    public static void onTick(ServerTickEvent.Post event) {
        tick++;
        if (JOBS.isEmpty()) return;
        List<Job> due = new ArrayList<>();
        JOBS.removeIf(j -> { if (j.due <= tick) { due.add(j); return true; } return false; });
        for (Job j : due) {
            try { j.run.run(); } catch (Exception e) { HollowVoid.LOG.error("[hollowvoid] {} failed", j.name, e); }
        }
    }

    @SubscribeEvent
    public static void onStopped(ServerStoppedEvent event) { JOBS.clear(); }
}
