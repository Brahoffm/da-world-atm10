package com.daworld.ironstar.client;

import com.daworld.ironstar.*;
import com.daworld.ironstar.block.HeatBlock;
import com.daworld.ironstar.machine.*;
import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/** What moves on the Faultbreaker: the rods of the eight pumps, and the light that climbs in the tower with the pressure. Before it is built: how much room it takes. */
final class FaultArt implements BlockEntityRenderer<FaultBE> {
    @Override public void render(FaultBE b, float pt, PoseStack p, MultiBufferSource buf, int light, int over) {
        Direction f = b.getBlockState().getValue(HeatBlock.FACING); Blueprint plan = b.print; float a = Mth.lerp(pt, b.before, b.angle), time = b.getLevel().getGameTime() % 72_000 + pt, pulse = .6f + .4f * Mth.sin(time * .1f);
        p.pushPose(); p.translate(.5, 0, .5); p.mulPose(Axis.YP.rotationDegrees(180 - f.toYRot()));                                       // now the blueprint's own directions, from the middle of the controller
        double[] w = plan.mark("well");
        if (b.stage() == 0 && !b.building() && !b.folding()) { VertexConsumer v = buf.getBuffer(RenderType.lines()); double z = w[2]; PlatformArt.box(v, p, -15.5, 0, z - 15.5, 15.5, 1, z + 15.5, pulse, pulse * .64f, pulse * .23f); PlatformArt.box(v, p, -5.5, 1, z - 5.5, 5.5, 39, z + 5.5, pulse, pulse * .64f, pulse * .23f); PlatformArt.box(v, p, -20.5, 0, z - 9.5, 20.5, 5, z + 20.5, .4f, .8f, 1); }
        if (b.chosen() >= 0 && b.gathering()) { double[] q = plan.bounds(b.stages + b.chosen()); PlatformArt.box(buf.getBuffer(RenderType.lines()), p, q[0] - .52, Math.max(0, q[1]) - .02, q[2] - .52, q[3] - .48, q[4] + .02, q[5] - .48, pulse, pulse * .64f, pulse * .23f); }      // where the chosen room will go
        if (b.stage() >= 3) {
            BlockState rod = Reg5.block("rig_pipe").defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y), cap = Reg5.block("steel_hull").defaultBlockState();
            for (int k = 0; k < 8; k++) {                                                                                                    // each pump a little behind the one before it
                double[] m = plan.mark("pump" + k); float up = .55f + .5f * Mth.sin(a * .35f + k * .785f) * Math.min(1, b.speed * 1.2f); int lit = PlatformArt.light(b, PlatformArt.at(b, m[0], m[1] + 1, m[2]));
                p.pushPose(); p.translate(m[0], m[1] - .1, m[2]); p.pushPose(); p.translate(-.3, 0, -.3); p.scale(.6f, 1 + up, .6f); PlatformArt.block(rod, p, buf, lit); p.popPose(); p.translate(-.55, .8 + up, -.55); p.scale(1.1f, .35f, 1.1f); PlatformArt.block(cap, p, buf, lit); p.popPose();
            }
            // the light in the tower: as high as the pressure, brighter and thicker while the rock lets go
            float high = 33 * Mth.clamp(b.glow, 0, 1); boolean surge = b.surging() > 0; if (surge) high = 34; if (high > .5f) {
                float wide = (surge ? 2.3f + .25f * Mth.sin(time * .9f) : 1.3f + .06f * Mth.sin(time * .25f)); BlockState g = Reg7.LAMP.get().defaultBlockState(); int bright = LightTexture.FULL_BRIGHT; p.pushPose(); p.translate(w[0], w[1] - .5, w[2]); p.mulPose(Axis.YP.rotationDegrees(time * (surge ? 8 : 1.5f) % 360));
                for (float y = 0; y < high; y += 1.5f) { float s = wide * (.8f + .2f * Mth.sin(y * .7f - time * (surge ? .8f : .2f))); p.pushPose(); p.translate(-s / 2, y, -s / 2); p.scale(s, Math.min(1.2f, high - y), s); PlatformArt.block(g, p, buf, bright); p.popPose(); } p.popPose();
            }
        }
        if (b.stage() >= 3 && b.surging() > 0) {                                                                                            // and out of the top into the sky
            double[] c = plan.mark("crown"); float thin = Math.min(1, b.surging() / 60f); p.pushPose(); p.translate(c[0] - .5, c[1] + 4, c[2] - .5); net.minecraft.client.renderer.blockentity.BeaconRenderer.renderBeaconBeam(p, buf, net.minecraft.client.renderer.blockentity.BeaconRenderer.BEAM_LOCATION, pt, 3, b.getLevel().getGameTime(), 0, 90, 0xFF6CF09C, (.7f + .12f * Mth.sin(time * .9f)) * thin, 1.5f * thin); p.popPose();
        }
        p.popPose();
    }
    @Override public boolean shouldRenderOffScreen(FaultBE b) { return true; }
    @Override public AABB getRenderBoundingBox(FaultBE b) { return new AABB(b.getBlockPos()).inflate(48).expandTowards(0, 90, 0); }
    @Override public int getViewDistance() { return 256; }
}
