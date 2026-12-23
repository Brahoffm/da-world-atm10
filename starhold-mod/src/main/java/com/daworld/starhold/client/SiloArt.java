package com.daworld.starhold.client;

import com.daworld.starhold.silo.*;
import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.fluids.FluidStack;

/** What changes on a silo: the level behind its window, the lamp on top, the flare of a hot one, and the ring round one with a kit. Before it is built: how much room it takes. */
final class SiloArt implements BlockEntityRenderer<SiloBE> {
    @Override public void render(SiloBE b, float pt, PoseStack p, MultiBufferSource buf, int light, int over) {
        Direction f = b.facing(); Silo k = b.kind; float time = b.getLevel().getGameTime() % 72_000 + pt; p.pushPose(); p.translate(.5, 0, .5); p.mulPose(Axis.YP.rotationDegrees(-f.toYRot())); p.translate(0, 0, -5);     // the silo's own directions, from the middle of its foot
        if (!b.begun()) { float g = .6f + .4f * Mth.sin(time * .1f); LevelRenderer.renderLineBox(p, buf.getBuffer(RenderType.lines()), -5.5, 0, -5.5, 5.5, k.tall, 5.5, g, g * .64f, g * .23f, .9f); p.popPose(); return; }
        if (!b.stands()) { p.popPose(); return; }
        FluidStack s = b.tank.getFluid(); if (!s.isEmpty()) level(b, k, s, p, buf.getBuffer(RenderType.cutout()), Renderers.glow(s, LevelRenderer.getLightColor(b.getLevel(), b.getBlockPos().relative(f).above(2))));
        float[] l = k.lamp; float beat = k == Silo.COLD ? .7f + .3f * Mth.sin(time * .08f) : Mth.clamp(Mth.sin(time * .12f) * 3, 0, 1); if (k == Silo.HOT) { if (!s.isEmpty()) flame(p, buf, l, time); }
        else { p.pushPose(); p.translate(l[0], l[1], l[2]); p.mulPose(Axis.YP.rotationDegrees(f.toYRot())); p.mulPose(Minecraft.getInstance().getEntityRenderDispatcher().cameraOrientation()); if (k == Silo.COLD) Fx.disc(p, buf, Fx.RING, 1.5f, time * .05f, .9f); Fx.disc(p, buf, Fx.GLOW, k == Silo.COLD ? 1.4f : 1, 0, beat); p.popPose(); }
        if (b.boosted()) { p.pushPose(); p.translate(0, k == Silo.PLAIN ? 11.3 : k == Silo.GAS ? 9.6 : k == Silo.HOT ? 13.4 : 9.4, 0); p.mulPose(Axis.XP.rotationDegrees(90 + 6 * Mth.sin(time * .02f))); Fx.disc(p, buf, Fx.RING, 7.5f, time * .03f, .5f); p.popPose(); }
        p.popPose();
    }
    private static void level(SiloBE b, Silo k, FluidStack s, PoseStack p, VertexConsumer v, int light) {
        TextureAtlasSprite t = Renderers.sprite(s); int c = Renderers.color(s); float[] w = k.view; float full = Math.max(.02f, (float) b.tank.getFluidAmount() / b.tank.getCapacity()), top = w[1] + (w[2] - w[1]) * Math.min(1, full), z = w[3]; float step = k == Silo.GAS ? 1 / 6f : 1; var e = p.last();
        for (float y = w[1]; y < top - 1e-4f; y += step) {
            float y1 = Math.min(top, y + step), mid = y + step / 2 - (w[1] + w[2]) / 2, half = k == Silo.GAS ? Mth.sqrt(Math.max(0, w[4] * w[4] - mid * mid)) : w[0];
            for (float x = -half; x < half - 1e-4f; ) { float x1 = Math.min(half, Mth.floor(x + 1e-4f) + 1), u0 = x - Mth.floor(x + 1e-4f), u1 = u0 + x1 - x, v0 = Mth.positiveModulo(y, 1), v1 = Math.min(1, v0 + y1 - y); for (float[] q : new float[][]{{x, y, u0, v0}, {x1, y, u1, v0}, {x1, y1, u1, v1}, {x, y1, u0, v1}}) v.addVertex(e, q[0], q[1], z).setColor(c).setUv(t.getU(Mth.clamp(q[2], 0, 1)), t.getV(1 - q[3])).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(e, 0, 0, 1); x = x1; }
        }
    }
    /** four sheets of fire that turn slowly */
    private static void flame(PoseStack p, MultiBufferSource buf, float[] l, float time) {
        TextureAtlasSprite s = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(ResourceLocation.withDefaultNamespace("block/fire_0")); VertexConsumer v = buf.getBuffer(RenderType.cutout()); float size = .9f + .1f * Mth.sin(time * .7f); p.pushPose(); p.translate(l[0], l[1] - .1, l[2]);
        for (int k = 0; k < 4; k++) { p.pushPose(); p.mulPose(Axis.YP.rotationDegrees(45 * k + time * 2)); var m = p.last(); float w = .95f * size, t = 2.9f * size; for (int side = 0; side < 2; side++) { float[][] xy = {{-w, 0}, {w, 0}, {w, t}, {-w, t}}; for (int e = 0; e < 4; e++) { float[] o = xy[side == 0 ? e : 3 - e]; v.addVertex(m, o[0], o[1], 0).setColor(-1).setUv(s.getU(o[0] < 0 ? 0 : 1), s.getV(o[1] > 0 ? 0 : 1)).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(m, 0, 1, 0); } } p.popPose(); } p.popPose();
    }
    @Override public boolean shouldRenderOffScreen(SiloBE b) { return true; }
    @Override public AABB getRenderBoundingBox(SiloBE b) { return new AABB(b.getBlockPos()).inflate(20); }
    @Override public int getViewDistance() { return 160; }
}
