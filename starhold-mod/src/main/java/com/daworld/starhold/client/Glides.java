package com.daworld.starhold.client;

import com.daworld.starhold.Starhold;
import com.daworld.starhold.line.Glide;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.*;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.common.NeoForge;

import java.util.*;

/** The shuttles: out of the bay of one dock, up, over whatever stands between, and down into the bay of the other. */
final class Glides {
    static final ModelResourceLocation SHIP = ModelResourceLocation.standalone(Starhold.rl("block/shuttle"));
    private static final float STEP = .1f;
    /** one flight. The whole way is worked out when it starts: a point and a heading every tenth of a block */
    static final class One {
        final Glide g; final Vec3[] at; final float[] yaw, roll; final float ticks; int age;
        One(Glide g, Level l) {
            this.g = g; List<Vec3> p = plan(l, g.way()); at = round(p); int n = at.length; yaw = new float[n]; roll = new float[n]; ticks = Math.min(240, 16 + n * STEP / (g.speed() * 1.7f) * 20);
            // the heading comes from where it goes sideways; while it only climbs or sinks it turns from one heading to the next
            int last = -1; float was = 0; for (int k = 0; k < n; k++) { Vec3 d = at[Math.min(n - 1, k + 1)].subtract(at[Math.max(0, k - 1)]); if (Math.hypot(d.x, d.z) < STEP * .5) continue; float y = (float) Math.toDegrees(Math.atan2(d.x, d.z)); if (last < 0) Arrays.fill(yaw, 0, k, y); else { y = was + Mth.wrapDegrees(y - was); for (int j = last + 1; j < k; j++) yaw[j] = Mth.lerp((float) (j - last) / (k - last), was, y); } yaw[k] = y; was = y; last = k; }
            if (last >= 0) Arrays.fill(yaw, last, n, was); float[] soft = new float[n]; for (int k = 0; k < n; k++) { float sum = 0; int m = 0; for (int j = Math.max(0, k - 6); j <= Math.min(n - 1, k + 6); j++) { sum += yaw[j]; m++; } soft[k] = sum / m; } System.arraycopy(soft, 0, yaw, 0, n);
            for (int k = 0; k < n; k++) roll[k] = Mth.clamp((yaw[Math.min(n - 1, k + 5)] - yaw[Math.max(0, k - 5)]) * -.35f, -28, 28);
        }
        /** how far along it is, from 0 to 1: slow out of the bay, slow into the other */
        float done(float pt) { float t = Mth.clamp((age + pt) / ticks, 0, 1); return t * t * (3 - 2 * t) * .75f + t * .25f; }
    }
    private static final List<One> ALL = new ArrayList<>(); private static Object level; static int flown;

    private static boolean free(Level l, Vec3 a, Vec3 b) { return l.clip(new ClipContext(a, b, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, CollisionContext.empty())).getType() == HitResult.Type.MISS; }
    /** corners of the way: bay, over the pad, up, across, down, and so on for every dock on the way */
    private static List<Vec3> plan(Level l, List<BlockPos> w) {
        int n = w.size(); List<Vec3> p = new ArrayList<>(); p.add(w.get(0).getCenter().lerp(w.get(1).getCenter(), .5)); p.add(w.get(1).getCenter());
        for (int k = 1; k < n - 2; k++) {
            Vec3 a = w.get(k).getCenter(), b = w.get(k + 1).getCenter(); boolean there = w.get(k).compareTo(w.get(k + 1)) < 0; double high = Math.max(a.y, b.y) + (there ? 0 : .7); Vec3 up = null, over = null;
            for (double h : new double[]{1.3, 2.3, 3.3, 5.3, 8.3, 12.3, 18.3, 26.3, 40.3}) { Vec3 q = new Vec3(a.x, high + h, a.z), r = new Vec3(b.x, high + h, b.z); if (free(l, a.add(0, .55, 0), q) && free(l, b.add(0, .55, 0), r) && free(l, q, r) && free(l, q.subtract(0, .5, 0), r.subtract(0, .5, 0))) { up = q; over = r; break; } }
            if (up == null) { up = new Vec3(a.x, high + 1.3, a.z); over = new Vec3(b.x, high + 1.3, b.z); }     // closed in on all sides: straight through
            p.add(up); p.add(over); p.add(b);
        }
        p.add(w.get(n - 2).getCenter().lerp(w.get(n - 1).getCenter(), .5)); return p;
    }
    /** the same way with round corners, a point every tenth of a block */
    private static Vec3[] round(List<Vec3> p) {
        List<Vec3> f = new ArrayList<>(); f.add(p.getFirst());
        for (int k = 1; k < p.size() - 1; k++) { Vec3 a = p.get(k - 1), c = p.get(k), b = p.get(k + 1); double la = a.distanceTo(c), lb = b.distanceTo(c), r = Math.min(1.6, Math.min(la, lb) * .5); if (la < .01 || lb < .01) continue; Vec3 s = c.lerp(a, r / la), e = c.lerp(b, r / lb); for (int j = 0; j <= 12; j++) { double t = j / 12.; f.add(s.lerp(c, t).lerp(c.lerp(e, t), t)); } }
        f.add(p.getLast()); List<Vec3> out = new ArrayList<>(); double left = 0; for (int k = 1; k < f.size(); k++) { Vec3 a = f.get(k - 1), b = f.get(k); double d = a.distanceTo(b); while (left <= d && d > 1e-6) { out.add(a.lerp(b, left / d)); left += STEP; } left -= d; } out.add(p.getLast()); return out.toArray(Vec3[]::new);
    }
    static void init() {
        Glide.show = g -> { var l = Minecraft.getInstance().level; if (l != null && ALL.size() < 300 && g.way().size() > 3) { ALL.add(new One(g, l)); flown++; } };
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post e) -> { var mc = Minecraft.getInstance(); if (mc.level != level) { level = mc.level; ALL.clear(); } if (!mc.isPaused()) ALL.removeIf(o -> ++o.age >= o.ticks); });
        NeoForge.EVENT_BUS.addListener(Glides::draw);
    }
    static int count() { return ALL.size(); }
    /** the highest any shuttle in the air right now will go */
    static double top() { return ALL.stream().flatMap(o -> Arrays.stream(o.at)).mapToDouble(v -> v.y).max().orElse(0); }
    private static void draw(RenderLevelStageEvent e) {
        if (e.getStage() != RenderLevelStageEvent.Stage.AFTER_BLOCK_ENTITIES || ALL.isEmpty()) return; var mc = Minecraft.getInstance(); PoseStack p = e.getPoseStack(); var b = mc.renderBuffers().bufferSource(); Vec3 eye = e.getCamera().getPosition(); float pt = e.getPartialTick().getGameTimeDeltaPartialTick(false); var ship = mc.getModelManager().getModel(SHIP);
        for (One o : ALL) {
            int n = o.at.length; float s = o.done(pt) * (n - 1), f = s - (int) s; int k = Math.min((int) s, n - 1), m = Math.min(k + 1, n - 1); float time = o.age + pt; Vec3 at = o.at[k].lerp(o.at[m], f).add(0, Math.sin(time * .12) * .035, 0); if (at.distanceToSqr(eye) > 96 * 96 || !e.getFrustum().isVisible(AABB.ofSize(at, 2, 2, 2))) continue;
            int light = LevelRenderer.getLightColor(mc.level, BlockPos.containing(at)); light = LightTexture.pack(Math.max(11, LightTexture.block(light)), LightTexture.sky(light)); float speed = Mth.clamp((o.done(pt + 1) - o.done(pt)) * (n - 1) * STEP / .35f, .15f, 1), climb = (float) (o.at[m].y - o.at[k].y) / STEP;
            p.pushPose(); p.translate(at.x - eye.x, at.y - eye.y, at.z - eye.z); p.mulPose(Axis.YP.rotationDegrees(Mth.lerp(f, o.yaw[k], o.yaw[m]))); p.mulPose(Axis.XP.rotationDegrees(-climb * 14)); p.mulPose(Axis.ZP.rotationDegrees(Mth.lerp(f, o.roll[k], o.roll[m])));
            // the black hole at the back of the bay has hold of it: small and long
            float free = Mth.clamp(Math.min(s, n - 1 - s) * STEP / .75f, 0, 1), wide = .1f + .82f * free; p.scale(wide, wide, wide * (1 + 1.2f * (1 - free) * (1 - free)));
            p.pushPose(); p.translate(-.5, -.42, -.5); mc.getBlockRenderer().getModelRenderer().renderModel(p.last(), b.getBuffer(RenderType.cutout()), null, ship, 1, 1, 1, light, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, RenderType.cutout()); p.popPose();
            p.pushPose(); p.translate(0, .155, -.15);
            if (!o.g.item().isEmpty()) { boolean solid = mc.getItemRenderer().getModel(o.g.item(), mc.level, null, 0).isGui3d(); float c = solid ? .56f : .4f; if (!solid) { p.translate(0, -.09, 0); p.mulPose(Axis.XP.rotationDegrees(90)); } p.scale(c, c, c); mc.getItemRenderer().renderStatic(o.g.item(), ItemDisplayContext.FIXED, light, OverlayTexture.NO_OVERLAY, p, b, mc.level, 0); }
            else { p.scale(.25f, .22f, .38f); cube(p, b, o.g, Renderers.glow(o.g.fluid(), light)); } p.popPose();
            // two flames behind, and a glow underneath while it climbs or sinks
            for (int side = -1; side < 2; side += 2) { p.pushPose(); p.translate(side * .265, -.05, -.47); Fx.disc(p, b, Fx.GLOW, .15f, 0, 1); float len = (.18f + .55f * speed) * (.9f + .1f * Mth.sin(time * 2.3f + side)); p.translate(0, 0, -len * .75); p.scale(1, 1, len / .13f); p.mulPose(Axis.YP.rotationDegrees(90)); Fx.disc(p, b, Fx.GLOW, .13f, 0, 1); p.mulPose(Axis.XP.rotationDegrees(90)); Fx.disc(p, b, Fx.GLOW, .13f, 0, 1); p.popPose(); }
            if (Math.abs(climb) > .2f) { p.pushPose(); p.translate(0, -.2, -.05); p.mulPose(Axis.XP.rotationDegrees(90)); Fx.disc(p, b, Fx.RING, .34f, time * .3f, Math.abs(climb) * .9f); Fx.disc(p, b, Fx.GLOW, .4f, 0, Math.abs(climb) * .6f); p.popPose(); } p.popPose();
        }
        b.endBatch();
    }
    private static void cube(PoseStack p, MultiBufferSource b, Glide g, int light) {
        var s = Renderers.sprite(g.fluid()); int c = Renderers.color(g.fluid()); var v = b.getBuffer(RenderType.cutout()); var e = p.last(); float a = .5f;
        float[][][] q = {{{-a, a, -a}, {-a, a, a}, {a, a, a}, {a, a, -a}}, {{-a, -a, a}, {-a, -a, -a}, {a, -a, -a}, {a, -a, a}}, {{a, a, -a}, {a, -a, -a}, {-a, -a, -a}, {-a, a, -a}}, {{-a, a, a}, {-a, -a, a}, {a, -a, a}, {a, a, a}}, {{-a, a, -a}, {-a, -a, -a}, {-a, -a, a}, {-a, a, a}}, {{a, a, a}, {a, -a, a}, {a, -a, -a}, {a, a, -a}}}; int[][] n = {{0, 1, 0}, {0, -1, 0}, {0, 0, -1}, {0, 0, 1}, {-1, 0, 0}, {1, 0, 0}}; float[][] uv = {{.2f, .2f}, {.2f, .8f}, {.8f, .8f}, {.8f, .2f}};
        for (int i = 0; i < 6; i++) for (int k = 0; k < 4; k++) v.addVertex(e, q[i][k][0], q[i][k][1], q[i][k][2]).setColor(c).setUv(s.getU(uv[k][0]), s.getV(uv[k][1])).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(e, n[i][0], n[i][1], n[i][2]);
    }
}
