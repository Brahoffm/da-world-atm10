package com.daworld.ironstar.client;

import com.daworld.ironstar.IronStar;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Axis;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

/** The sky of the Shattered Belt: stars and clouds of gas that turn slowly, and the broken planet with its rings and its beating core. */
final class BeltSky extends DimensionSpecialEffects {
    private static final ResourceLocation STARS = IronStar.rl("textures/environment/belt_sky.png"), PLANET = IronStar.rl("textures/environment/belt_planet.png"), GLOW = IronStar.rl("textures/environment/belt_glow.png");
    /** north, east, south, west, up, down: the middle of a face, its right and its down */
    private static final int[][] FACES = {{0, 0, -1, 1, 0, 0, 0, -1, 0}, {1, 0, 0, 0, 0, 1, 0, -1, 0}, {0, 0, 1, -1, 0, 0, 0, -1, 0}, {-1, 0, 0, 0, 0, -1, 0, -1, 0}, {0, 1, 0, 1, 0, 0, 0, 0, -1}, {0, -1, 0, 1, 0, 0, 0, 0, 1}};
    BeltSky() { super(Float.NaN, false, SkyType.NONE, false, false); }
    @Override public Vec3 getBrightnessDependentFogColor(Vec3 c, float light) { return c; }
    @Override public boolean isFoggyAt(int x, int z) { return false; }
    @Override public boolean renderClouds(ClientLevel l, int t, float pt, PoseStack p, double x, double y, double z, Matrix4f m, Matrix4f q) { return true; }
    @Override public boolean renderSnowAndRain(ClientLevel l, int t, float pt, LightTexture lt, double x, double y, double z) { return true; }
    private static void quad(BufferBuilder b, Matrix4f m, float x0, float z0, float s, float y, float u0, float v0, float u1, float v1, int c) { b.addVertex(m, x0 - s, y, z0 - s).setUv(u0, v0).setColor(c); b.addVertex(m, x0 + s, y, z0 - s).setUv(u1, v0).setColor(c); b.addVertex(m, x0 + s, y, z0 + s).setUv(u1, v1).setColor(c); b.addVertex(m, x0 - s, y, z0 + s).setUv(u0, v1).setColor(c); }
    @Override public boolean renderSky(ClientLevel l, int ticks, float pt, Matrix4f view, Camera cam, Matrix4f proj, boolean foggy, Runnable fog) {
        float t = (l.getGameTime() % 2_400_000) + pt; PoseStack p = new PoseStack(); p.mulPose(view); RenderSystem.depthMask(false); RenderSystem.disableCull(); RenderSystem.setShader(GameRenderer::getPositionTexColorShader); RenderSystem.setShaderColor(1, 1, 1, 1);
        p.pushPose(); p.mulPose(Axis.of(new org.joml.Vector3f(.3f, .9f, .2f).normalize()).rotationDegrees(t * .0015f % 360)); RenderSystem.disableBlend(); RenderSystem.setShaderTexture(0, STARS); Matrix4f m = p.last().pose(); BufferBuilder b = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        for (int k = 0; k < 6; k++) { int[] f = FACES[k]; float e = .001f, u = k % 3 / 3f, v = k / 3 / 2f; for (int[] q : new int[][]{{-1, -1}, {1, -1}, {1, 1}, {-1, 1}}) b.addVertex(m, 100 * (f[0] + f[3] * q[0] + f[6] * q[1]), 100 * (f[1] + f[4] * q[0] + f[7] * q[1]), 100 * (f[2] + f[5] * q[0] + f[8] * q[1])).setUv(q[0] < 0 ? u + e : u + 1 / 3f - e, q[1] < 0 ? v + e : v + .5f - e).setColor(-1); }
        BufferUploader.drawWithShader(b.buildOrThrow()); p.popPose();
        // the planet hangs in the north-west, a third of the way up, and nods a little
        p.pushPose(); p.mulPose(Axis.YP.rotationDegrees(38)); p.mulPose(Axis.XP.rotationDegrees(-62)); p.mulPose(Axis.YP.rotationDegrees(4 * Mth.sin(t * .0006f))); m = p.last().pose(); float beat = .55f + .25f * Mth.sin(t * .035f) + .12f * Mth.sin(t * .11f);
        RenderSystem.enableBlend(); RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE); RenderSystem.setShaderTexture(0, GLOW); b = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR); quad(b, m, 0, 0, 58, 100, 0, 0, 1, 1, (int) (beat * 130) << 24 | 0xFFFFFF); BufferUploader.drawWithShader(b.buildOrThrow());
        RenderSystem.defaultBlendFunc(); RenderSystem.setShaderTexture(0, PLANET); b = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR); quad(b, m, 0, 0, 46, 99, 0, 0, 1, 1, -1); BufferUploader.drawWithShader(b.buildOrThrow());
        RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE); RenderSystem.setShaderTexture(0, GLOW); b = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR); quad(b, m, 6, -1, 17, 98, 0, 0, 1, 1, (int) (beat * 255) << 24 | 0xFFFFFF); BufferUploader.drawWithShader(b.buildOrThrow()); p.popPose();
        RenderSystem.defaultBlendFunc(); RenderSystem.disableBlend(); RenderSystem.enableCull(); RenderSystem.depthMask(true); return true;
    }
}
