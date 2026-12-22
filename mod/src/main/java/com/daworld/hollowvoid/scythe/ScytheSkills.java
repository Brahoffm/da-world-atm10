package com.daworld.hollowvoid.scythe;

import com.daworld.hollowvoid.util.Fx;
import com.daworld.hollowvoid.util.Scheduler;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.npc.Npc;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * The Void Scythe's skills, ported from server_scripts/dw_voidscythe.js (same numbers, same look):
 *   Reap (passive): a melee hit also cleaves every other mob in a 160 degree arc within 4.5 blocks for 60% of the hit
 *   Void Harvest (right-click, 20 s): 14 spikes rise in a ring and drag mobs in; a scythe of blocks sweeps a full circle for 300%
 *   Rift Step (sneak + right-click, 10 s): a dash that leaves a trail of void blocks; it collapses for 200%
 * Skills never hurt players, pets, villagers, armor stands or the Hollow Rift's entities, and never break blocks.
 */
public final class ScytheSkills {
    public static final int HARVEST_CD = 400, RIFT_CD = 200;
    static final double REAP_MULT = 0.6, REAP_RANGE = 4.5, REAP_ARC = 80;
    static final double HARVEST_MULT = 3.0, RING_R = 5.5, PULL_R = 9, SWEEP_R = 6.5;
    static final int NSPIKES = 14, STEPS = 12;
    static final double RIFT_MULT = 2.0, RIFT_SPEED = 2.4, RIFT_HIT_R = 1.9;
    public static final float[] DARK = {0.06f, 0, 0.12f}, BLACK = {0, 0, 0}, VIOLET = {0.62f, 0.2f, 0.95f}, HOT = {0.95f, 0.75f, 1.0f};

    /** Players whose skill or Reap is dealing damage right now, so it doesn't set off Reap again. */
    static final Set<UUID> BUSY = new HashSet<>();

    // ---- small helpers ----
    static double rnd() { return Math.random(); }
    static Quaternionf qy(double a) { return new Quaternionf().rotationY((float) a); }
    static Quaternionf qx(double a) { return new Quaternionf().rotationX((float) a); }
    static Quaternionf qmul(Quaternionf a, Quaternionf b) { return new Quaternionf(a).mul(b); }
    static Vector3f v(double x, double y, double z) { return new Vector3f((float) x, (float) y, (float) z); }

    public static Vec3 horiz(Player p) {
        Vec3 lk = p.getLookAngle(), h = new Vec3(lk.x, 0, lk.z);
        return h.length() < 1e-3 ? new Vec3(0, 0, 1) : h.normalize();
    }

    public static boolean canHit(Player p, LivingEntity e) {
        if (e == p || !e.isAlive() || e.isRemoved()) return false;
        if (e instanceof Player || e instanceof Npc || e instanceof ArmorStand) return false;
        if (e instanceof OwnableEntity o && o.getOwnerUUID() != null) return false;
        if (e.isInvulnerable()) return false;
        return !(e.getTags().contains("dw_hollow") || e.getTags().contains("dw_npc"));
    }

    static List<LivingEntity> mobsNear(Player p, Vec3 c, double r) {
        AABB box = new AABB(c.x - r, c.y - 3, c.z - r, c.x + r, c.y + 4, c.z + r);
        List<LivingEntity> out = new ArrayList<>();
        for (LivingEntity m : p.level().getEntitiesOfClass(LivingEntity.class, box)) if (canHit(p, m)) out.add(m);
        return out;
    }

    static void strike(Player p, LivingEntity m, float amount, boolean big) {
        ServerLevel lvl = (ServerLevel) p.level();
        Vec3 mc = new Vec3(m.getX(), m.getY() + m.getBbHeight() * 0.55, m.getZ());
        for (int n = 0; n < (big ? 14 : 6); n++)
            Fx.dust(lvl, HOT, VIOLET, 0.7 + rnd() * 0.6, mc.x + (rnd() - 0.5) * 0.8, mc.y + (rnd() - 0.5), mc.z + (rnd() - 0.5) * 0.8);
        if (big) { Fx.motes(lvl, mc.x, mc.y, mc.z, 8, 1.0); Fx.sound(lvl, "minecraft:entity.evoker_fangs.attack", mc, 0.7f, 0.7f); }
        BUSY.add(p.getUUID());
        try {
            m.invulnerableTime = 0;
            m.hurt(p.damageSources().playerAttack(p), amount);
        } finally { BUSY.remove(p.getUUID()); }
    }

    static float attackOf(Player p) { return (float) p.getAttributeValue(Attributes.ATTACK_DAMAGE); }

    static void setVel(LivingEntity e, double x, double y, double z) { e.setDeltaMovement(x, y, z); e.hurtMarked = true; }

    // ---- Reap ----
    static void reapArc(Player p, Vec3 h) {
        ServerLevel lvl = (ServerLevel) p.level();
        Vec3 c = new Vec3(p.getX(), p.getY() + 1.0, p.getZ()), right = new Vec3(-h.z, 0, h.x);
        for (int i = 0; i <= 16; i++) {
            double a = Math.toRadians(-REAP_ARC + i * REAP_ARC / 8), r = 2.6;
            Vec3 dir = h.scale(Math.cos(a)).add(right.scale(Math.sin(a))), q = c.add(dir.scale(r));
            Fx.dust(lvl, DARK, BLACK, 1.0, q.x, q.y + (8 - i) * 0.03, q.z);
            if (i % 2 == 0) Fx.dust(lvl, HOT, VIOLET, 0.6, q.x, q.y + 0.08, q.z);
        }
        Fx.sound(lvl, "minecraft:entity.player.attack.sweep", c, 0.8f, 0.6f);
    }

    static void reap(Player p, LivingEntity victim, float hit, boolean showArc) {
        Vec3 h = horiz(p), c = p.position();
        if (showArc) reapArc(p, h);
        double cosArc = Math.cos(Math.toRadians(REAP_ARC));
        for (LivingEntity m : mobsNear(p, c, REAP_RANGE + 1)) {
            if (m == victim) continue;
            Vec3 rel = new Vec3(m.getX() - c.x, 0, m.getZ() - c.z);
            double d = rel.length();
            if (d > REAP_RANGE + m.getBbWidth() / 2 || (d > 0.5 && rel.normalize().dot(h) < cosArc)) continue;
            strike(p, m, (float) (hit * REAP_MULT), false);
        }
    }

    // ---- Void Harvest ----
    private record Spike(Vec3 at, Quaternionf q, int base, int top, double h) {}
    private record Part(Vector3f c, Vector3f s, BlockState b, Quaternionf q) {}

    static com.mojang.math.Transformation spikeFrame(Quaternionf q, double h, int part) {
        if (part == 0) return Fx.tf(v(0, h * 0.5 * 0.55, 0), q, v(0.9, Math.max(0.01, h * 0.55), 0.9));
        return Fx.tf(v(0, h * 0.55 + h * 0.45 * 0.5, 0), q, v(0.55, Math.max(0.01, h * 0.45), 0.55));
    }

    public static void harvest(Player p) {
        ServerLevel lvl = (ServerLevel) p.level();
        Vec3 c = new Vec3(p.getX(), Math.floor(p.getY() + 0.01), p.getZ());
        Fx fx = new Fx(lvl, c);
        float dmg = (float) (attackOf(p) * HARVEST_MULT);
        BlockState crying = Blocks.CRYING_OBSIDIAN.defaultBlockState(), voidStone = Fx.block("cataclysm:void_stone", Blocks.OBSIDIAN);
        List<Spike> spikes = new ArrayList<>();
        for (int i = 0; i < NSPIKES; i++) {
            double a = (double) i / NSPIKES * Math.PI * 2;
            Vec3 at = new Vec3(c.x + Math.cos(a) * RING_R, c.y, c.z + Math.sin(a) * RING_R);
            Quaternionf tw = qmul(qy(rnd() * Math.PI), qx((rnd() - 0.5) * 0.25));
            spikes.add(new Spike(at, tw, fx.spawn(crying, spikeFrame(tw, 0, 0), at), fx.spawn(voidStone, spikeFrame(tw, 0, 1), at), 1.1 + rnd() * 0.5));
        }
        java.util.function.BiConsumer<double[], Boolean> growTo = (hd, k) -> {
            for (Spike s : spikes) {
                double hh = hd[0] * (k ? s.h : 1);
                fx.move(s.base, spikeFrame(s.q, hh, 0), (int) hd[1]);
                fx.move(s.top, spikeFrame(s.q, hh, 1), (int) hd[1]);
            }
        };
        Fx.sound(lvl, "minecraft:block.respawn_anchor.deplete", c, 1.0f, 0.6f);
        Fx.sound(lvl, "minecraft:entity.warden.emerge", c, 0.5f, 1.4f);
        for (int d = 0; d < 30; d++) {
            double ra = rnd() * Math.PI * 2;
            Fx.dust(lvl, HOT, VIOLET, 1.0, c.x + Math.cos(ra) * RING_R, c.y + 0.2, c.z + Math.sin(ra) * RING_R);
        }
        Scheduler.later(1, "harvest", () -> growTo.accept(new double[]{1.0, 3}, false));
        Scheduler.later(4, "harvest", () -> { growTo.accept(new double[]{2.4, 6}, true); Fx.sound(lvl, "minecraft:block.amethyst_block.resonate", c, 1.0f, 0.5f); });
        // the pull
        for (int t = 4; t <= 13; t++) Scheduler.later(t, "pull", () -> {
            for (LivingEntity m : mobsNear(p, c, PULL_R)) {
                Vec3 rel = new Vec3(c.x - m.getX(), 0, c.z - m.getZ());
                double d = rel.length();
                if (d < 1.6 || d > PULL_R) continue;
                Vec3 vv = rel.normalize().scale(Math.min(0.55, 0.18 + d * 0.05));
                setVel(m, vv.x, Math.max(0.05, m.getDeltaMovement().y), vv.z);
                if (rnd() < 0.5) Fx.dust(lvl, DARK, BLACK, 0.8, m.getX(), m.getY() + 0.3, m.getZ());
            }
            for (int k = 0; k < spikes.size(); k += 2) { Vec3 s = spikes.get(k).at; Fx.dust(lvl, HOT, VIOLET, 0.5, s.x, s.y + 2.2 + rnd() * 0.5, s.z); }
        });
        // the sweep: a scythe of blocks around the player, turning a full circle in 12 ticks
        double y = 1.1;
        Vec3 hz = horiz(p);
        double a0 = Math.atan2(hz.z, hz.x);
        List<Part> parts = new ArrayList<>();
        parts.add(new Part(v(3.0, y, 0), v(4.4, 0.22, 0.22), voidStone, new Quaternionf()));
        parts.add(new Part(v(5.2, y, 0), v(0.85, 0.85, 0.85), Blocks.BLACK_CONCRETE.defaultBlockState(), qmul(qy(Math.PI / 4), qx(Math.PI / 4))));
        double[] prev = {5.2, 0};
        for (int k = 1; k <= 5; k++) {           // the blade curves from the snath's tip toward the leading side
            double ph = k / 5.0 * Math.PI * 0.5;
            double[] pt = {5.2 - 1.9 * (1 - Math.cos(ph)), 3.0 * Math.sin(ph)};
            double[] mid = {(pt[0] + prev[0]) / 2, (pt[1] + prev[1]) / 2}, dv = {pt[0] - prev[0], pt[1] - prev[1]};
            double L = Math.sqrt(dv[0] * dv[0] + dv[1] * dv[1]) * 1.12, ang = -Math.atan2(dv[1], dv[0]), wdt = 0.75 * (1 - k / 7.0);
            parts.add(new Part(v(mid[0], y, mid[1]), v(L, 0.18, wdt), Blocks.CRYING_OBSIDIAN.defaultBlockState(), qy(ang)));
            double[] out = {Math.cos(-ang + Math.PI / 2), Math.sin(-ang + Math.PI / 2)};
            parts.add(new Part(v(mid[0] + out[0] * wdt * 0.55, y, mid[1] + out[1] * wdt * 0.55), v(L, 0.2, 0.12), Blocks.AMETHYST_BLOCK.defaultBlockState(), qy(ang)));
            prev = pt;
        }
        java.util.function.BiFunction<Part, double[], com.mojang.math.Transformation> bladeFrame = (pt, thk) -> {
            Quaternionf q = qy(-thk[0]);
            Vector3f cc = q.transform(new Vector3f(pt.c));
            return Fx.tf(cc, qmul(q, pt.q), new Vector3f(pt.s).mul((float) thk[1]));
        };
        List<Integer> ids = new ArrayList<>();
        Set<UUID> hit = new HashSet<>();
        Scheduler.later(14, "sweep", () -> {
            for (Part pt : parts) ids.add(fx.spawn(pt.b, bladeFrame.apply(pt, new double[]{a0, 1})));
            Fx.sound(lvl, "minecraft:entity.warden.sonic_boom", c, 0.5f, 1.2f);
            Fx.sound(lvl, "minecraft:entity.player.attack.sweep", c, 1.0f, 0.4f);
        });
        for (int st = 1; st <= STEPS; st++) {
            final int s = st;
            Scheduler.later(14 + st, "sweep", () -> {
                double th = a0 + (double) s / STEPS * Math.PI * 2, thPrev = a0 + (double) (s - 1) / STEPS * Math.PI * 2;
                for (int j = 0; j < parts.size() && j < ids.size(); j++) fx.move(ids.get(j), bladeFrame.apply(parts.get(j), new double[]{th, 1}), 1);
                for (LivingEntity mob : mobsNear(p, c, SWEEP_R + 1)) {         // every mob in the slice the blade just passed
                    if (hit.contains(mob.getUUID())) continue;
                    double rx = mob.getX() - c.x, rz = mob.getZ() - c.z, d = Math.sqrt(rx * rx + rz * rz);
                    if (d > SWEEP_R + mob.getBbWidth() / 2) continue;
                    double rel = Math.atan2(rz, rx) - thPrev;
                    while (rel < 0) rel += Math.PI * 2;
                    while (rel >= Math.PI * 2) rel -= Math.PI * 2;
                    if (rel <= Math.PI * 2 / STEPS + 0.05 || d < 1.2) { hit.add(mob.getUUID()); strike(p, mob, dmg, true); }
                }
                for (int e = 0; e < 6; e++) {        // the edge's wake
                    double rr = 2 + rnd() * 4.5, aa = th - rnd() * 0.4;
                    Fx.dust(lvl, HOT, VIOLET, 0.8, c.x + Math.cos(aa) * rr, c.y + y + (rnd() - 0.5) * 0.4, c.z + Math.sin(aa) * rr);
                    Fx.dust(lvl, DARK, BLACK, 1.1, c.x + Math.cos(aa - 0.3) * rr, c.y + y, c.z + Math.sin(aa - 0.3) * rr);
                }
            });
        }
        // the blade fades, the spikes crumble
        Scheduler.later(15 + STEPS, "end", () -> {
            for (int j = 0; j < parts.size() && j < ids.size(); j++) fx.move(ids.get(j), bladeFrame.apply(parts.get(j), new double[]{a0 + Math.PI * 2 + 0.3, 0.01}), 3);
            growTo.accept(new double[]{0, 5}, false);
            for (Spike sp : spikes)
                for (int n = 0; n < 5; n++)
                    Fx.dust(lvl, rnd() < 0.5 ? VIOLET : DARK, BLACK, 0.9, sp.at.x + (rnd() - 0.5) * 0.9, sp.at.y + rnd() * 2.2, sp.at.z + (rnd() - 0.5) * 0.9);
            Fx.sound(lvl, "minecraft:block.amethyst_block.break", c, 1.0f, 0.5f);
        });
        Scheduler.later(22 + STEPS, "end", fx::killAll);
    }

    // ---- Rift Step ----
    private record Trail(Vec3 at, Quaternionf q, int i) {}

    public static void rift(Player p) {
        ServerLevel lvl = (ServerLevel) p.level();
        Vec3 h = horiz(p);
        Fx fx = new Fx(lvl, p.position());
        float dmg = (float) (attackOf(p) * RIFT_MULT);
        p.setDeltaMovement(h.x * RIFT_SPEED, 0.22, h.z * RIFT_SPEED);
        p.hurtMarked = true;
        p.fallDistance = 0;
        Fx.sound(lvl, "minecraft:entity.enderman.teleport", p.position(), 0.8f, 0.6f);
        Fx.sound(lvl, "minecraft:entity.breeze.wind_burst", p.position(), 0.7f, 0.7f);
        BlockState crying = Blocks.CRYING_OBSIDIAN.defaultBlockState(), voidStone = Fx.block("cataclysm:void_stone", Blocks.OBSIDIAN);
        List<Trail> trail = new ArrayList<>();
        Vec3[] last = {null};
        Runnable drop = () -> {
            Vec3 at = new Vec3(p.getX(), Math.floor(p.getY() + 0.01), p.getZ());
            if (last[0] != null && at.distanceTo(last[0]) < 0.7) return;
            last[0] = at;
            Quaternionf q = qmul(qy(rnd() * Math.PI), qx((rnd() - 0.5) * 0.6));
            float sz = (float) (0.7 + rnd() * 0.3);
            trail.add(new Trail(at, q, fx.spawn(trail.size() % 2 == 1 ? crying : voidStone, Fx.tf(v(0, 0.45, 0), q, v(sz, sz, sz)), at)));
            for (int n = 0; n < 5; n++) Fx.dust(lvl, HOT, VIOLET, 0.7, at.x + (rnd() - 0.5), at.y + 0.4 + rnd(), at.z + (rnd() - 0.5));
            p.fallDistance = 0;
        };
        drop.run();
        for (int t = 1; t <= 6; t++) Scheduler.later(t, "rift", drop);
        Scheduler.later(14, "collapse", () -> {
            Set<UUID> hit = new HashSet<>();
            for (Trail s : trail) {
                fx.move(s.i, Fx.tf(v(0, 0.45, 0), qmul(qy(1.2), s.q), v(0.01, 0.01, 0.01)), 4);
                for (int n = 0; n < 6; n++)
                    Fx.dust(lvl, VIOLET, DARK, 0.8, s.at.x + (rnd() - 0.5) * 2.4, s.at.y + rnd() * 1.6, s.at.z + (rnd() - 0.5) * 2.4);
                for (LivingEntity mob : mobsNear(p, s.at, RIFT_HIT_R + 1)) {
                    if (hit.contains(mob.getUUID())) continue;
                    double rx = mob.getX() - s.at.x, rz = mob.getZ() - s.at.z;
                    if (Math.sqrt(rx * rx + rz * rz) > RIFT_HIT_R + mob.getBbWidth() / 2) continue;
                    hit.add(mob.getUUID());
                    strike(p, mob, dmg, true);
                }
            }
            if (!trail.isEmpty()) Fx.sound(lvl, "minecraft:block.respawn_anchor.deplete", trail.get(trail.size() / 2).at, 1.0f, 1.2f);
        });
        Scheduler.later(19, "collapse", () -> {
            for (Trail s : trail) Fx.motes(lvl, s.at.x, s.at.y + 0.45, s.at.z, 6, 0.8);
            fx.killAll();
        });
    }

    // ---- a kill: the soul goes into a void block that implodes ----
    public static void soul(LivingEntity m) {
        ServerLevel lvl = (ServerLevel) m.level();
        Vec3 from = new Vec3(m.getX(), m.getY() + m.getBbHeight() * 0.5, m.getZ()), to = new Vec3(m.getX(), m.getY() + m.getBbHeight() + 1.2, m.getZ());
        Fx fx = new Fx(lvl, to);
        Quaternionf q = qmul(qy(Math.PI / 4), qx(Math.PI / 5));
        for (int t = 0; t < 4; t++) {
            final int tt = t;
            Runnable r = () -> {
                for (int n = 0; n < 4; n++) {
                    double f = (tt + n / 4.0) / 4;
                    Vec3 pt = from.add(to.subtract(from).scale(f));
                    Fx.dust(lvl, new float[]{0.6f, 0.9f, 1.0f}, VIOLET, 0.7, pt.x + Math.sin(f * 9) * 0.25, pt.y, pt.z + Math.cos(f * 9) * 0.25);
                }
            };
            if (t == 0) r.run(); else Scheduler.later(t, "soul", r);
        }
        int b = fx.spawn(Fx.block("cataclysm:void_stone", Blocks.OBSIDIAN), Fx.tf(v(0, 0, 0), q, v(0.6, 0.6, 0.6)));
        Scheduler.later(4, "soul", () -> fx.move(b, Fx.tf(v(0, 0, 0), qmul(qy(2.4), q), v(0.02, 0.02, 0.02)), 5));
        Scheduler.later(9, "soul", () -> {
            for (int i = 0; i < 16; i++) Fx.dust(lvl, HOT, VIOLET, 0.7 + rnd() * 0.5, to.x + (rnd() - 0.5) * 0.6, to.y + (rnd() - 0.5) * 0.6, to.z + (rnd() - 0.5) * 0.6);
            Fx.dust(lvl, DARK, BLACK, 2.5, to.x, to.y, to.z);
            Fx.motes(lvl, to.x, to.y, to.z, 12, 1.2);
            Fx.sound(lvl, "minecraft:entity.enderman.teleport", to, 0.6f, 0.5f);
            fx.killAll();
        });
    }

    // ---- while held: motes spiral into the black hole, purple pixels stream off the blade ----
    static final float[][] STREAM = {{0.85f, 0.55f, 1.0f}, {0.6f, 0.27f, 0.95f}, {0.45f, 0.15f, 0.8f}, {0.93f, 0.82f, 1.0f}};

    static Vec3 holeOf(Player p) {               // roughly where the blade meets the snath of a scythe held in the right hand
        Vec3 h = horiz(p), right = new Vec3(-h.z, 0, h.x);
        double crouch = p.isCrouching() ? -0.3 : 0;
        return p.position().add(0, 1.85 + crouch, 0).add(right.scale(0.45)).add(h.scale(0.35));
    }

    static void heldEffects(Player p, long tc) {
        ServerLevel lvl = (ServerLevel) p.level();
        Vec3 hc = holeOf(p), h = horiz(p);
        double a = tc * 0.35;
        for (int k = 0; k < 2; k++) {
            double aa = a + k * Math.PI, r = 0.55 - ((tc / 2) % 6) * 0.08;
            Fx.dust(lvl, k == 1 ? HOT : VIOLET, DARK, 0.35, hc.x + Math.cos(aa) * r, hc.y + Math.sin(aa * 0.5) * 0.08, hc.z + Math.sin(aa) * r);
        }
        if (tc % 6 == 0) Fx.dust(lvl, DARK, BLACK, 0.6, hc.x, hc.y, hc.z);
        for (int k = 0; k < 3; k++) {
            double ang = rnd() * Math.PI * 0.75;
            Vec3 q = hc.add(h.scale(-Math.sin(ang) * 0.8)).add(0, (1 - Math.cos(ang)) * 0.35 + 0.1, 0);
            float[] col = STREAM[(int) (rnd() * STREAM.length)];
            Fx.dust(lvl, col, DARK, 0.45 + rnd() * 0.45, q.x + (rnd() - 0.5) * 0.15, q.y + rnd() * 0.35, q.z + (rnd() - 0.5) * 0.15);
        }
        if (rnd() < 0.35) Fx.motes(lvl, hc.x, hc.y + 0.3, hc.z, 1, 0.15);
    }
}
