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
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/** What moves on the Worldeater: the bucket wheel and the ore on its belts. Before it is built: how much room it takes. */
final class EaterArt implements BlockEntityRenderer<EaterBE> {
    private static final String[] LUMPS = {"beltium_ore", "beltrock", "beltium_ore", "hot_crust", "coreglass_block"};
    private static BlockState of(String n) { return n.equals("beltrock") ? Reg.STONE.get(n).get().defaultBlockState() : n.equals("beltium_ore") ? Reg6.ORE.get().defaultBlockState() : n.equals("hot_crust") ? Reg6.CRUST.get().defaultBlockState() : Reg5.block(n).defaultBlockState(); }
    @Override public void render(EaterBE b, float pt, PoseStack p, MultiBufferSource buf, int light, int over) {
        Direction f = b.getBlockState().getValue(HeatBlock.FACING); Blueprint plan = b.print; float a = Mth.lerp(pt, b.before, b.angle), time = b.getLevel().getGameTime() % 72_000 + pt, glow = .6f + .4f * Mth.sin(time * .1f);
        p.pushPose(); p.translate(.5, 0, .5); p.mulPose(Axis.YP.rotationDegrees(180 - f.toYRot()));                                       // now the blueprint's own directions, from the middle of the controller
        double[] w = plan.mark("wheel");
        if (b.stage() == 0 && !b.building() && !b.folding()) {
            VertexConsumer v = buf.getBuffer(RenderType.lines()); PlatformArt.box(v, p, -12.5, 8, 6.5, 15.5, 22, 23.5, glow, glow * .64f, glow * .23f); PlatformArt.box(v, p, w[0] - 8.5, 0, w[2] - 4.5, w[0] + 8.5, 16, w[2] + 4.5, 1, .8f, .2f); PlatformArt.box(v, p, 19.5, 18, w[2] - 4.5, 26.5, 25, w[2] + 4.5, glow, glow * .64f, glow * .23f);
            for (int q = 0; q < 4; q++) { double x = q % 2 * 21 - 9, z = q / 2 * 24 + 3; PlatformArt.box(v, p, x - 2.5, -24, z - 2.5, x + 3.5, 8, z + 2.5, .7f, .4f, 1); }
        }
        if (b.chosen() >= 0 && b.gathering()) { double[] q = plan.bounds(b.stages + b.chosen()); PlatformArt.box(buf.getBuffer(RenderType.lines()), p, q[0] - .52, q[1] - .02, q[2] - .52, q[3] - .48, q[4] + .02, q[5] - .48, glow, glow * .64f, glow * .23f); }      // where the chosen room will go
        if (b.stage() >= 3) {
            int lit = PlatformArt.light(b, PlatformArt.at(b, w[0], w[1] + 9.5, w[2])); p.pushPose(); p.translate(w[0], w[1] + .5, w[2]); p.mulPose(Axis.ZP.rotationDegrees(-a * 1.6f % 360)); for (Blueprint.Spot s : plan.jib) { p.pushPose(); p.translate(s.at().getX() - .5, s.at().getY() - .5, s.at().getZ() - .5); PlatformArt.block(s.state(), p, buf, lit); p.popPose(); } p.popPose();
            if (b.speed > .02f) {
                double[] m = plan.mark("belt"), c = plan.mark("chute"); int in = PlatformArt.light(b, PlatformArt.at(b, m[0] + 3, m[1] + 1, m[2])); for (int k = 0; k < 14; k++) { double x = (k * 2.2 + a * .06) % 30.8; lump(p, buf, m[0] + x, m[1], m[2] + .35 * Math.sin(k * 2.3), k, in); }
                if (b.stage() >= 4) { int out = PlatformArt.light(b, PlatformArt.at(b, c[0] + 5, c[1] + 2, c[2])); for (int k = 0; k < 8; k++) { double t = (k / 8.0 + a * .004) % 1; lump(p, buf, c[0] + 15 * t, c[1] - 8 * t + .1, c[2] - 6 * t, k + 3, out); } }
            }
        }
        p.popPose();
    }
    /** a piece of ore on a belt */
    private static void lump(PoseStack p, MultiBufferSource buf, double x, double y, double z, int k, int light) { p.pushPose(); p.translate(x, y, z); p.mulPose(Axis.YP.rotationDegrees(k * 47)); float s = .45f + .12f * (k % 3); p.scale(s, s, s); p.translate(-.5, 0, -.5); PlatformArt.block(of(LUMPS[k % LUMPS.length]), p, buf, light); p.popPose(); }
    @Override public boolean shouldRenderOffScreen(EaterBE b) { return true; }
    @Override public AABB getRenderBoundingBox(EaterBE b) { return new AABB(b.getBlockPos()).inflate(48); }
    @Override public int getViewDistance() { return 256; }
}
