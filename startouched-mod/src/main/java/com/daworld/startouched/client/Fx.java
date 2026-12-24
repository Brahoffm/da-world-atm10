package com.daworld.startouched.client;

import com.daworld.startouched.StarTouched;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.texture.OverlayTexture;

/** Black holes: a disc of nothing with a rim of light, inside a tilted ring that turns. */
final class Fx {
    static final RenderType RING = RenderType.eyes(StarTouched.rl("textures/fx/ring.png")), GLOW = RenderType.eyes(StarTouched.rl("textures/fx/glow.png")), RIM = RenderType.eyes(StarTouched.rl("textures/fx/rim.png")), HOLE = RenderType.entityCutoutNoCull(StarTouched.rl("textures/fx/hole.png"));
    /** a flat square of 2r across, turned by so many radians, seen from both sides */
    static void disc(PoseStack p, MultiBufferSource b, RenderType t, float r, double turn, int rgb, double strength) { disc(p, b, t, r, 0, turn, rgb, strength); }
    /** z: how far towards the viewer. Two discs at the same depth would fight over which one shows */
    private static void disc(PoseStack p, MultiBufferSource b, RenderType t, float r, float z, double turn, int rgb, double strength) {
        var v = b.getBuffer(t); var e = p.last(); int c = t == HOLE ? -1 : 0xFF000000 | Shimmer.mix(0, rgb, strength); float cos = (float) Math.cos(turn) * r, sin = (float) Math.sin(turn) * r;
        for (int side = 0; side < (t == HOLE ? 1 : 2); side++) for (int i = 0; i < 4; i++) { int k = side == 0 ? i : 3 - i; float x = k == 0 || k == 3 ? -1 : 1, y = k < 2 ? -1 : 1; v.addVertex(e, x * cos - y * sin, x * sin + y * cos, z).setColor(c).setUv((x + 1) / 2, (y + 1) / 2).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(e, 0, 0, side == 0 ? 1 : -1); }
    }
    /** a black hole around the middle of the pose. work: 0 at rest, 1 when it is at its wildest */
    static void hole(PoseStack p, MultiBufferSource b, float r, double t, int rgb, double work) {
        if (r < .01f) return; p.pushPose(); p.mulPose(Minecraft.getInstance().getEntityRenderDispatcher().cameraOrientation()); disc(p, b, HOLE, r, 0, -1, 1); disc(p, b, GLOW, r * 3.2f, -.15f * r, 0, rgb, .35 + .3 * work); disc(p, b, RIM, r * 1.02f, .05f * r, t, Shimmer.mix(rgb, 0xFFFFFF, .45), .9); p.popPose();
        for (int k = 0; k < 3; k++) { p.pushPose(); p.mulPose(Axis.YP.rotationDegrees((float) (t * 9 + k * 7))); p.mulPose(Axis.XP.rotationDegrees(72 + k * 5)); p.mulPose(Axis.YP.rotationDegrees((float) Math.sin(t * .6 + k) * 7)); disc(p, b, RING, r * (2.5f + k * .55f), t * (1.7 - k * .45) * (1 + work), k == 1 ? Shimmer.mix(rgb, 0xFF50D6, .5) : k == 2 ? Shimmer.mix(rgb, 0x3CFFD6, .5) : Shimmer.mix(rgb, 0xFFFFFF, .3), .95 - k * .25); p.popPose(); }
    }
}
