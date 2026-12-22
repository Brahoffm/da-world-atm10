package com.daworld.hollowvoid.client.rift;

import software.bernie.geckolib.cache.object.GeoBone;
import com.daworld.hollowvoid.rift.Chain;
import com.daworld.hollowvoid.rift.unmade.UnmadeArm;
import com.daworld.hollowvoid.rift.unmade.UnmadeCore;
import com.daworld.hollowvoid.rift.unmade.UnmadeTentacle;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.util.Mth;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

/** The Unmade's three models: the edge tentacles, the arms and the body, all posed in code. */
public final class UnmadeRenderers {
    static final float W = (float) (2 * Math.PI / 120.0);      // idle sway: one cycle every 6 s

    public static class Tentacle extends GeoEntityRenderer<UnmadeTentacle> {
        public Tentacle(EntityRendererProvider.Context ctx) {
            super(ctx, new BossModel<>("unmade_tentacle") {
                @Override protected void pose(UnmadeTentacle a, float pt) {
                    float[][] p = a.pose(pt);
                    chain("t", p[0], null, p[1]);
                    float w = (a.level().getGameTime() + pt) * W, ph = a.seed();
                    rot("t_hook", -10 * Mth.sin(2 * w + ph), 0, 0);
                    rot("t_hook2", -10 * Mth.sin(2 * w + ph + 1), 0, 0);
                }
            });
            addRenderLayer(new AutoGlowingGeoLayer<>(this));
            shadowRadius = 0;
        }
        @Override protected float getDeathMaxRotation(UnmadeTentacle a) { return 0; }
    }

    public static class Arm extends GeoEntityRenderer<UnmadeArm> {
        public Arm(EntityRendererProvider.Context ctx) {
            super(ctx, new BossModel<>("unmade_arm") {
                @Override protected void pose(UnmadeArm a, float pt) {
                    float[][] p = a.pose(pt);
                    chain("a", p[0], p[1], p[2]);
                    float w = (a.level().getGameTime() + pt) * W;
                    rot("a_hook", -12 * Mth.sin(2 * w + a.side()), 0, 0);
                    rot("a_hook2", -12 * Mth.sin(2 * w + a.side() + 1), 0, 0);
                }
            });
            addRenderLayer(new AutoGlowingGeoLayer<>(this));
            withScale(UnmadeArm.SCALE);
            shadowRadius = 0;
        }
        @Override protected float getDeathMaxRotation(UnmadeArm a) { return 0; }
    }

    public static class Core extends GeoEntityRenderer<UnmadeCore> {
        public Core(EntityRendererProvider.Context ctx) {
            super(ctx, new BossModel<>("unmade_body") {
                @Override protected void pose(UnmadeCore a, float pt) {
                    float time = a.level().getGameTime() + pt, w = time * W;
                    for (int i = 0; i < 7; i++) rot("m_s" + i, 2.5f * Mth.sin(w + 0.5f * i), 0, 2f * Mth.sin(w + 0.4f * i + 1));
                    rot("head", -4 + 4 * Mth.sin(w), 5 * Mth.sin(w), 3 * Mth.sin(2 * w));
                    // the great eye wanders, and swells while it charges its gaze
                    boolean charging = a.state() == UnmadeCore.GAZE_CHARGE, firing = a.state() == UnmadeCore.GAZE_FIRE;
                    float swell = charging ? 1 + 0.35f * Chain.ease(a.stateTime(pt) / 40f) : firing ? 1.35f : 1;
                    if (charging || firing) pos("eye", 0, 0, 0); else pos("eye", 4 * Mth.sin(2 * w), 2 * Mth.sin(3 * w), 0);
                    scale("eye", swell);
                    float blink = (time % 160) / 160f;
                    pos("lid", 0, blink > 0.95f && !charging && !firing ? -16 : 0, 0);
                    boolean spitting = a.state() == UnmadeCore.MAW;
                    pos("maw", 0, 0, -0.6f * (0.5f + 0.5f * Mth.sin(2 * w)));
                    GeoMaw.open(bone("maw"), spitting ? 1 + 0.4f * Mth.sin(Math.min(1, a.stateTime(pt) / 8f) * Mth.PI) : 1);
                    // the smaller eyes wander and blink, each on its own beat
                    for (int k = 0; k < 8; k++) {
                        pos("leye" + k, 0.6f * Mth.sin(3 * w + k), 0.4f * Mth.sin(2 * w + k), 0);
                        float beat = ((time + k * 37) % (90 + k * 11)) / (90f + k * 11);
                        GeoBone le = bone("leye" + k);
                        if (le != null) le.setScaleY(beat > 0.93f ? 0.1f : 1f);
                    }
                    // it breathes: the head swells and settles
                    float breath = 1 + 0.03f * Mth.sin(time * 0.06f);
                    GeoBone hd = bone("head");
                    if (hd != null) { hd.setScaleX(breath); hd.setScaleZ(breath); hd.setScaleY(1 + 0.015f * Mth.sin(time * 0.06f)); }
                    for (int k = 0; k < 6; k++) sway("b" + k, 7, w, k * 1.1f, 0, 8, 10, false);
                    for (int k = 0; k < 7; k++) sway("c" + k, 7, w, k * 0.9f, 10, 10, 8, true);
                    for (int k = 0; k < 7; k++) sway("w" + k, 7, w, k * 1.3f, 10, 12, 10, true);
                }
            });
            addRenderLayer(new AutoGlowingGeoLayer<>(this));
            withScale(UnmadeCore.SCALE);
            shadowRadius = 0;
        }
        @Override protected float getDeathMaxRotation(UnmadeCore a) { return 0; }
    }

    /** the maw stretches open when it spits */
    static final class GeoMaw {
        static void open(software.bernie.geckolib.cache.object.GeoBone b, float k) { if (b != null) b.setScaleY(k); }
    }
}
