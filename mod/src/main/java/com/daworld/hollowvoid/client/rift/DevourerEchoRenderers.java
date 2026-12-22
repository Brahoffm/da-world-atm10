package com.daworld.hollowvoid.client.rift;

import com.daworld.hollowvoid.rift.devourer.Devourer;
import com.daworld.hollowvoid.rift.echo.Echo;
import com.daworld.hollowvoid.rift.echo.EchoClone;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;
import software.bernie.geckolib.util.Color;

/** The Devourer (its body laid along the head's path) and the Echo with its see-through clones. */
public final class DevourerEchoRenderers {

    /**
     * turn a bone (front -z) to look along world direction `w` (the Devourer's renderer keeps the model unturned).
     * Pitch is held under `maxPitch`; where the path runs almost straight up or down its heading is taken from
     * `lastYaw`, so a bone never whips round. Returns the heading used.
     */
    static float aim(GeoBone b, Vec3 w, float maxPitch, float lastYaw) {
        if (b == null || w.lengthSqr() < 1e-6) return lastYaw;
        Vec3 m = new Vec3(-w.x, w.y, -w.z).normalize();                    // world -> model space (the model is drawn turned 180 and mirrored in x)
        double flat = Math.sqrt(m.x * m.x + m.z * m.z);
        float yaw = flat > 0.25 || Float.isNaN(lastYaw) ? (float) Math.atan2(-m.x, -m.z) : lastYaw;
        float pitch = (float) Mth.clamp(Math.atan2(m.y, flat), -maxPitch, maxPitch);
        b.setRotX(pitch);
        b.setRotY(yaw);
        b.setRotZ(0);
        return yaw;
    }

    public static class Wyrm extends GeoEntityRenderer<Devourer> {
        public Wyrm(EntityRendererProvider.Context ctx) {
            super(ctx, new BossModel<>("devourer") {
                @Override protected void pose(Devourer d, float pt) {
                    float s = Devourer.SCALE;
                    Vec3 head = d.getPosition(pt);
                    Vec3 prev = head;
                    // the head looks along its path; each segment sits on the path and faces the point ahead of it
                    Vec3 look = d.look != null ? d.look : head.subtract(Devourer.along(head, d.trail, 3.0));
                    float yaw = aim(bone("d_head"), look, 60 * Mth.DEG_TO_RAD, Float.NaN);
                    float t = d.level().getGameTime() + pt;
                    boolean maw = d.mode() == Devourer.MAW || d.mode() == Devourer.MAW_GO && d.modeTime(pt) > 40;
                    rot("d_jaw", maw ? -(40 + 4 * Mth.sin(t * 0.5f)) : -(5 + 3 * Mth.sin(t * 0.08f)), 0, 0);     // negative drops the jaw open
                    scale("d_maw", maw ? 1.25f + 0.1f * Mth.sin(t * 0.7f) : 1f);
                    for (int i = 1; i <= Devourer.SEGMENTS; i++) {
                        Vec3 p = Devourer.along(head, d.trail, Devourer.segmentAt(i));
                        Vec3 local = p.subtract(head);
                        pos("d_seg" + i, (float) (local.x * 16 / s), (float) (local.y * 16 / s), (float) (-local.z * 16 / s));
                        yaw = aim(bone("d_seg" + i), prev.subtract(p), 85 * Mth.DEG_TO_RAD, yaw);
                        GeoBone sb = bone("d_seg" + i);                                 // a slithering roll runs down the body
                        if (sb != null) sb.setRotZ(0.14f * Mth.sin(t * 0.18f - i * 0.55f));
                        prev = p;
                    }
                }
            });
            addRenderLayer(new AutoGlowingGeoLayer<>(this));
            withScale(Devourer.SCALE);
            shadowRadius = 0;
        }
        // the body is placed in world terms, so the model itself never turns with the entity
        @Override protected void applyRotations(Devourer d, PoseStack ps, float age, float yaw, float pt, float nativeScale) { super.applyRotations(d, ps, age, 0, pt, nativeScale); }
        @Override protected void applyRotations(Devourer d, PoseStack ps, float age, float yaw, float pt) { super.applyRotations(d, ps, age, 0, pt); }
        @Override protected float getDeathMaxRotation(Devourer a) { return 0; }
    }

    public static class Knight extends GeoEntityRenderer<Echo> {
        public Knight(EntityRendererProvider.Context ctx) { this(ctx, Echo.SCALE); }
        protected Knight(EntityRendererProvider.Context ctx, float scale) {
            super(ctx, new BossModel<Echo>("echo") {
                @Override protected void pose(Echo e, float pt) {
                    // its head turns to follow whoever is nearest, within what a neck can do
                    GeoBone h = bone("k_head");
                    net.minecraft.world.entity.LivingEntity p = null; double best = 400;
                    for (var o : e.level().getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class, e.getBoundingBox().inflate(20),
                            o -> !(o instanceof com.daworld.hollowvoid.rift.RiftBoss) && !o.isSpectator() && o.isAlive())) {
                        double d2 = o.distanceToSqr(e);
                        if (d2 < best) { best = d2; p = o; }
                    }
                    if (h == null || p == null || e.isDeadOrDying()) return;
                    float body = Mth.rotLerp(pt, e.yBodyRotO, e.yBodyRot);
                    float to = com.daworld.hollowvoid.rift.Chain.yawTo(e.getPosition(pt), p.getPosition(pt));
                    float d = Mth.clamp(Mth.wrapDegrees(to - body), -55, 55);
                    h.setRotY(h.getInitialSnapshot().getRotY() - d * Mth.DEG_TO_RAD);     // set fresh each frame, never added up
                }
            });
            addRenderLayer(new AutoGlowingGeoLayer<>(this));
            withScale(scale);
            shadowRadius = 0.6f * scale;
        }
        @Override protected float getDeathMaxRotation(Echo a) { return 0; }
    }

    public static class Mirror extends Knight {
        public Mirror(EntityRendererProvider.Context ctx) { super(ctx, EchoClone.SCALE); }
        @Override public Color getRenderColor(Echo e, float pt, int light) { return Color.ofARGB(115, 200, 170, 255); }
    }
}
