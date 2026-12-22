package com.daworld.hollowvoid.client;

import com.daworld.hollowvoid.ModRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.DustColorTransitionOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.joml.Vector3f;

/**
 * Client-side flourish for the scythe's swings (purely visual): a trail of void dust that follows the blade's arc
 * through the cut, sparks at its leading edge, and a deep whoosh. It also decides which swing comes next, so the
 * first-person hand (ScytheHand) and the trail always agree.
 */
public final class ScytheSwingFx {
    static boolean vertical = true;
    private static Vec3 eye, look, right;
    private static float lastP = -1;
    private static final DustColorTransitionOptions VOID =
            new DustColorTransitionOptions(new Vector3f(0.72f, 0.35f, 1f), new Vector3f(0.08f, 0f, 0.15f), 0.55f);
    private static final DustColorTransitionOptions EDGE =
            new DustColorTransitionOptions(new Vector3f(0.95f, 0.85f, 1f), new Vector3f(0.45f, 0.1f, 0.8f), 0.45f);

    static void init() { NeoForge.EVENT_BUS.addListener(ScytheSwingFx::tick); }

    // the blade's angle (degrees) at swing progress p: the same curves the first-person hand follows
    static float sweepYaw(float p) {
        if (p < 0.1f) return 45 * ScytheHand.smooth(p / 0.1f);
        if (p < 0.38f) return 45 - 150 * ScytheHand.backOut((p - 0.1f) / 0.28f);
        return -105 * (1 - ScytheHand.smooth((p - 0.38f) / 0.62f));
    }
    static float chopPitch(float p) {
        if (p < 0.12f) return 55 * ScytheHand.smooth(p / 0.12f);
        if (p < 0.4f) return 55 - 150 * ScytheHand.backOut((p - 0.12f) / 0.28f);
        return -95 * (1 - ScytheHand.smooth((p - 0.4f) / 0.6f));
    }

    private static void tick(ClientTickEvent.Post e) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer pl = mc.player;
        if (pl == null || mc.level == null || mc.isPaused()) return;
        inflow(mc);
        if (!pl.getMainHandItem().is(ModRegistry.VOID_SCYTHE.get())) { lastP = -1; return; }
        if (pl.swinging && pl.swingTime == 0) {                  // a swing just began
            vertical = !vertical;
            eye = pl.getEyePosition();
            float yaw = pl.getYRot() * Mth.DEG_TO_RAD;
            look = new Vec3(-Mth.sin(yaw), 0, Mth.cos(yaw));
            right = new Vec3(-Mth.cos(yaw), 0, -Mth.sin(yaw));
            lastP = 0;
            mc.level.playLocalSound(pl.getX(), pl.getY(), pl.getZ(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 0.7f, vertical ? 0.55f : 0.7f, false);
            mc.level.playLocalSound(pl.getX(), pl.getY(), pl.getZ(), SoundEvents.ENDER_EYE_DEATH, SoundSource.PLAYERS, 0.35f, 1.6f, false);
        }
        if (lastP < 0 || eye == null) return;
        float p = pl.swinging ? (pl.swingTime + 1) / 6f : 1f;
        float from = lastP, to = Math.min(p, 0.55f);
        lastP = p >= 1 ? -1 : p;
        if (to <= from) return;
        // sample the arc densely between last tick's blade angle and this tick's
        int n = 30;
        for (int i = 0; i <= n; i++) {
            float q = Mth.lerp(i / (float) n, from, to);
            Vec3 tip = point(q, 2.4), inner = point(q, 2.15);
            mc.level.addParticle(VOID, inner.x, inner.y, inner.z, 0, 0, 0);
            mc.level.addParticle(EDGE, tip.x, tip.y, tip.z, 0, 0, 0);
            if (i % 8 == 0) mc.level.addParticle(ParticleTypes.REVERSE_PORTAL, tip.x, tip.y, tip.z, 0, -0.02, 0);
        }
        Vec3 lead = point(to, 2.4);
        for (int k = 0; k < 2; k++)
            mc.level.addParticle(ParticleTypes.END_ROD, lead.x, lead.y, lead.z,
                    (pl.getRandom().nextFloat() - 0.5) * 0.08, (pl.getRandom().nextFloat() - 0.5) * 0.08, (pl.getRandom().nextFloat() - 0.5) * 0.08);
    }

    /**
     * Specks drawn in from around every nearby scythe and swallowed by its black hole: portal particles fly to the
     * point they were spawned at, so each is spawned at the hole with an offset to start from. More of them, the
     * more Harvest has charged.
     */
    private static void inflow(Minecraft mc) {
        for (var p : mc.level.players()) {
            ItemStack held = p.getMainHandItem();
            if (!held.is(ModRegistry.VOID_SCYTHE.get()) || p.distanceToSqr(mc.player) > 48 * 48) continue;
            float ch = VoidScytheRenderer.charge(held);
            Vec3 hole = holeOf(mc, p);
            int n = (int) (1 + 3 * ch) + (p.getRandom().nextFloat() < ch ? 1 : 0);
            for (int i = 0; i < n; i++) {
                var r = p.getRandom();
                double dx = (r.nextDouble() - 0.5) * 2.4, dy = (r.nextDouble() - 0.5) * 2.0, dz = (r.nextDouble() - 0.5) * 2.4;
                mc.level.addParticle(ParticleTypes.PORTAL, hole.x, hole.y, hole.z, dx, dy, dz);
            }
            if (ch >= 1 && p.getRandom().nextFloat() < 0.35)
                mc.level.addParticle(ParticleTypes.REVERSE_PORTAL, hole.x, hole.y, hole.z, 0, 0.01, 0);
        }
    }

    /** Roughly where the scythe's black hole is: in your own first-person view, or at the top of the snath otherwise. */
    static Vec3 holeOf(Minecraft mc, net.minecraft.world.entity.player.Player p) {
        float yaw = (p == mc.player && mc.options.getCameraType().isFirstPerson() ? p.getYRot() : p.yBodyRot) * Mth.DEG_TO_RAD;
        Vec3 fwd = new Vec3(-Mth.sin(yaw), 0, Mth.cos(yaw)), right = new Vec3(-Mth.cos(yaw), 0, -Mth.sin(yaw));
        if (p == mc.player && mc.options.getCameraType().isFirstPerson())
            return p.getEyePosition().add(p.getLookAngle().scale(1.1)).add(right.scale(0.45)).add(0, 0.05, 0);
        return p.position().add(0, 2.35, 0).add(right.scale(0.55)).add(fwd.scale(0.25));
    }

    private static Vec3 point(float q, double r) {
        if (!vertical) {
            double a = -sweepYaw(q) * Mth.DEG_TO_RAD;            // positive = to the player's right
            return eye.add(0, -0.6, 0).add(look.scale(Math.cos(a) * r)).add(right.scale(-Math.sin(a) * r));
        }
        double a = Math.max(chopPitch(q), -70) * Mth.DEG_TO_RAD;  // positive = above
        return eye.add(right.scale(0.4)).add(0, -0.1, 0).add(look.scale(Math.cos(a) * r)).add(0, Math.sin(a) * r, 0);
    }
}
