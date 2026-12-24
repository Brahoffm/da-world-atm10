package com.daworld.starwrought.client;

import com.daworld.starwrought.creative.WonderBE;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.InventoryMenu;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.fluids.FluidStack;

import static com.daworld.starwrought.client.MachineRenderer.*;

/** The moving half of the four blocks without end: a small black hole whose light runs through every colour, and what each block does around it. */
final class WonderRenderer implements BlockEntityRenderer<WonderBE> {
    private static int hue(float t) { return Mth.hsvToRgb(Mth.positiveModulo(t, 1), .5f, 1) & 0xFFFFFF; }
    /** the black hole: dark in the middle, a bright rim, two tilted discs */
    static void hole(Pen n, float y, float r, float t) { hole(n, 8, y, 8, r, t); }
    static void hole(Pen n, float x, float y, float z, float r, float t) {
        n.shine(WHITE, x, y, z, r, 5, t * 1.5f, 0xFF050209);
        for (int k = 0; k < 2; k++) { int i = k; n.at(x, y, z, () -> { n.p.mulPose(Axis.YP.rotationDegrees(t * (i == 0 ? .7f : -.5f))); n.p.mulPose(Axis.ZP.rotationDegrees(i == 0 ? 24 : -32)); n.sheet(DISC, false, 0, 0, 0, r * (1.9f + Mth.sin(t * .08f + i) * .1f), t * (i == 0 ? 5 : -4), 1); n.shock(0, .1f, 0, r * 2.1f, -t * 3, hue(t * .006f + i * .5f), .8f); }); }
    }
    @Override public void render(WonderBE m, float pt, PoseStack p, MultiBufferSource b, int light, int overlay) {
        if (m.getLevel() == null) return;
        float t = m.getLevel().getGameTime() % 72000 + pt; Pen n = new Pen(p, b, light); n.tier = 3;
        switch (m.kind()) {
            case CELL -> {
                hole(n, 8.6f, 2.6f + Mth.sin(t * .15f) * .2f, t); n.sigil(8, 16.2f, 8, 6.6f, t, .95f); n.runes(8, 8.6f, 8, 8.2f, 8, 2.4f, t * 1.5f, .9f);
                for (int k = 0; k < 4; k++) { float a = (k * 90 + 45) * Mth.DEG_TO_RAD, q = (t * .05f + k * .25f) % 1; n.shine(WHITE, 8 + Mth.cos(a) * 6 * (1 - q), 4.5f + q * 4, 8 + Mth.sin(a) * 6 * (1 - q), .9f, 1, t * 9, 0xFF000000 | hue(t * .01f + k * .25f)); }
                n.crystal(8, 19.6f, 8, 1.3f, t);
            }
            case DRUM -> {
                if (!m.fluid().isEmpty()) fluid(m.fluid(), p, b, 2.2f, 3, 13.8f, 11.5f + Mth.sin(t * .08f) * .5f);
                hole(n, m.fluid().isEmpty() ? 8.6f : 15.5f, 2.3f, t); n.runes(8, 8.6f, 8, 8.1f, 6, 2.2f, -t, .8f);
            }
            case CRATE -> {
                hole(n, 11.8f, 2.4f, t); n.runes(8, 5, 8, 8.5f, 8, 2.2f, t, .85f);
                if (!m.item().isEmpty()) { item(n, m.item(), 8, 19 + Mth.sin(t * .08f), 8, 8, t * 2.4f); for (int k = 0; k < 3; k++) { float q = (t * .03f + k / 3f) % 1, a = t * .12f + k * 2.1f; item(n, m.item(), 8 + Mth.cos(a) * 6 * q, 12 + q * 9, 8 + Mth.sin(a) * 6 * q, 3.2f * (1 - q) + .4f, t * 7); } }
            }
            case RUNE -> {
                hole(n, 11.5f, 2.3f, t); n.crystal(8, 5.6f, 8, 1.1f, t);
                for (int k = 0; k < 3; k++) { int i = k; n.at(8, 11.5f, 8, () -> { n.p.mulPose(Axis.YP.rotationDegrees(t * (1 + i * .6f) * (i % 2 == 0 ? 1 : -1))); n.p.mulPose(Axis.XP.rotationDegrees(t * (.8f + i * .5f) + i * 60)); n.p.translate(-.5, 0, -.5); n.ring(TRIMS[3], GLOWS[3], false, 8, 0, 8, 4.8f + i * 1.2f, 20, .7f, .7f, 1.5f + i * .3f, t * 3); }); }
                n.runes(8, 11.5f, 8, 9.2f, 12, 2.2f, t * .5f, .95f); float w = (t * .02f) % 1; n.shock(8, 2.6f, 8, 6 + w * 40, 0, hue(t * .004f), .55f * (1 - w));
            }
        }
    }
    /** a body of liquid between two corners, in its own look */
    private static void fluid(FluidStack f, PoseStack p, MultiBufferSource b, float lo, float y0, float hi, float y1) {
        var x = IClientFluidTypeExtensions.of(f.getFluid()); var s = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(x.getStillTexture(f)); int c = x.getTintColor(f); if (c >>> 24 == 0) c |= 0xFF000000;
        var v = b.getBuffer(RenderType.entityTranslucentCull(InventoryMenu.BLOCK_ATLAS)); var m = p.last();
        float[][][] q = {{{lo, y1, lo}, {lo, y1, hi}, {hi, y1, hi}, {hi, y1, lo}}, {{lo, y1, hi}, {lo, y0, hi}, {hi, y0, hi}, {hi, y1, hi}}, {{hi, y1, lo}, {hi, y0, lo}, {lo, y0, lo}, {lo, y1, lo}}, {{hi, y1, hi}, {hi, y0, hi}, {hi, y0, lo}, {hi, y1, lo}}, {{lo, y1, lo}, {lo, y0, lo}, {lo, y0, hi}, {lo, y1, hi}}};
        float[] us = {0, 0, .75f, .75f}, vs = {0, .75f, .75f, 0};
        for (float[][] k : q) for (int i = 0; i < 4; i++) v.addVertex(m, k[i][0] / 16, k[i][1] / 16, k[i][2] / 16).setColor(c).setUv(s.getU(us[i]), s.getV(vs[i])).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(m, 0, 1, 0);
    }
    @Override public net.minecraft.world.phys.AABB getRenderBoundingBox(WonderBE m) { return new net.minecraft.world.phys.AABB(m.getBlockPos()).inflate(3); }
}
