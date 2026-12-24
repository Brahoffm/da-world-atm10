package com.daworld.starwrought.singularity;

import com.daworld.starwrought.Config;
import com.daworld.starwrought.machine.LanternBE;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;

import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/** Takes the souls of what dies to the nearest Soul Lantern, whoever or whatever killed it. */
public final class Souls {
    private static final Map<Level, Set<LanternBE>> LIT = new WeakHashMap<>();
    private static final String TAKEN = "starwrought:soul_taken";
    public static void add(LanternBE b) { if (b.getLevel() instanceof ServerLevel l) LIT.computeIfAbsent(l, k -> new java.util.HashSet<>()).add(b); }
    public static void remove(LanternBE b) { Set<LanternBE> s = LIT.get(b.getLevel()); if (s != null) s.remove(b); }

    public static void init() {
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, (LivingDeathEvent e) -> { if (e.getEntity() instanceof Mob m && m.level() instanceof ServerLevel l) died(l, m); });
    }
    /** @return how many souls a lantern caught */
    public static int died(ServerLevel l, Mob m) {
        Set<LanternBE> all = LIT.get(l); if (all == null || all.isEmpty() || m.getPersistentData().getBoolean(TAKEN)) return 0;
        Vec3 at = m.getBoundingBox().getCenter(); double near = Config.lanternRange(); near *= near; LanternBE best = null;
        for (LanternBE b : all) { double d = b.getBlockPos().getCenter().distanceToSqr(at); if (d <= near && !b.isRemoved() && b.room() > 0) { near = d; best = b; } }
        int n = best == null ? 0 : Worth.souls(m); if (n <= 0) return 0;
        m.getPersistentData().putBoolean(TAKEN, true);                                        // some mobs die more than once
        n = best.take(n); Vec3 to = best.getBlockPos().getCenter().subtract(at);
        for (int k = 0; k < 6; k++) l.sendParticles(ParticleTypes.SOUL, at.x, at.y, at.z, 0, to.x * .05, to.y * .05 + .02, to.z * .05, .4 + k * .12);
        return n;
    }
}
