package com.daworld.stararmory.client;

import com.daworld.stararmory.Line;
import com.daworld.stararmory.gear.Hole;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** An open black hole: the Cosmic Black Hole's own picture, always facing whoever looks, with a tilted twin that turns through it. */
final class HoleRenderer extends EntityRenderer<Hole> {
    HoleRenderer(EntityRendererProvider.Context c) { super(c); }
    @Override public void render(Hole h, float yaw, float pt, PoseStack p, MultiBufferSource b, int light) {
        float t = h.tickCount + pt, end = h.life() - t, grow = Mth.clamp(Math.min(t / 12, end / 8), 0, 1); if (grow <= 0) return; grow = grow * grow * (3 - 2 * grow) * h.reach() * (.32f + .012f * Mth.sin(t * .4f)); Gear3D.Mesh m = Gear3D.mesh(Line.OMNI, "hole");
        for (int k = 0; k < 2; k++) {
            p.pushPose(); if (k == 0) { p.mulPose(entityRenderDispatcher.cameraOrientation()); p.scale(grow, grow, grow); p.mulPose(Axis.ZP.rotationDegrees(t * 2)); } else { p.mulPose(Axis.YP.rotationDegrees(t * 3)); p.mulPose(Axis.XP.rotationDegrees(78)); p.scale(grow * 1.25f, grow * 1.25f, grow * 1.25f); }
            Gear3D.draw(m, -1, false, p, Gear3D.pixels(b, Line.OMNI, false), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0, 0, 0); Gear3D.draw(m, -1, true, p, Gear3D.light(b, Line.OMNI), light, OverlayTexture.NO_OVERLAY, 0, 0, 0); p.popPose();
        }
    }
    @Override public boolean shouldRender(Hole h, Frustum f, double x, double y, double z) { return f.isVisible(h.getBoundingBox().inflate(h.reach())); }
    @Override public ResourceLocation getTextureLocation(Hole h) { return com.daworld.stararmory.StarArmory.rl("textures/gear/omni.png"); }
}
