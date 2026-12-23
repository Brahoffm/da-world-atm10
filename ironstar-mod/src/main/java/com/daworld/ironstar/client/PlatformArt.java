package com.daworld.ironstar.client;

import com.daworld.ironstar.Reg5;
import com.daworld.ironstar.block.HeatBlock;
import com.daworld.ironstar.machine.*;
import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.texture.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.*;

/** What moves on the Leviathan: the string and its travelling block in the derrick, the crane, and the flare. Before it is built: how much room it takes. */
final class PlatformArt implements BlockEntityRenderer<PlatformBE> {
    static int light(GiantBE b, BlockPos p) { var l = b.getLevel(); return l.isLoaded(p) ? LightTexture.pack(l.getBrightness(LightLayer.BLOCK, p), l.getBrightness(LightLayer.SKY, p)) : LightTexture.pack(0, 15); }
    static BlockPos at(GiantBE b, double x, double y, double z) { double[] q = b.turned(new double[]{x, y, z}); return BlockPos.containing(q[0], q[1], q[2]); }
    static void block(BlockState s, PoseStack p, MultiBufferSource b, int light) { Minecraft.getInstance().getBlockRenderer().renderSingleBlock(s, p, b, light, OverlayTexture.NO_OVERLAY, net.neoforged.neoforge.client.model.data.ModelData.EMPTY, RenderType.cutout()); }
    static void box(VertexConsumer v, PoseStack p, double x0, double y0, double z0, double x1, double y1, double z1, float r, float g, float bl) { LevelRenderer.renderLineBox(p, v, x0, y0, z0, x1, y1, z1, r, g, bl, .9f); }
    @Override public void render(PlatformBE b, float pt, PoseStack p, MultiBufferSource buf, int light, int over) {
        Direction f = b.getBlockState().getValue(HeatBlock.FACING); Blueprint plan = Blueprint.LEVIATHAN; float a = Mth.lerp(pt, b.before, b.angle), time = b.getLevel().getGameTime() % 72_000 + pt;
        p.pushPose(); p.translate(.5, 0, .5); p.mulPose(Axis.YP.rotationDegrees(180 - f.toYRot()));                                       // now the blueprint's own directions, from the middle of the controller
        if (b.stage() == 0 && !b.building() && !b.folding()) {
            float glow = .6f + .4f * Mth.sin(time * .1f); VertexConsumer v = buf.getBuffer(RenderType.lines()); box(v, p, -15.5, 8, .5, 15.5, 27, 31.5, glow, glow * .64f, glow * .23f); box(v, p, -3, 27, 12, 3, 50, 18, glow, glow * .64f, glow * .23f); for (int q = 0; q < 4; q++) { double x = q % 2 * 24 - 12, z = q / 2 * 24 + 4; box(v, p, x - 2.5, -30, z - 2.5, x + 2.5, 8, z + 2.5, .4f, .8f, 1); }
        }
        if (b.picked() != null && b.gathering()) { double[] q = plan.bounds(PlatformBE.STAGES + b.picked().ordinal()); float glow = .6f + .4f * Mth.sin(time * .1f); box(buf.getBuffer(RenderType.lines()), p, q[0] - .52, q[1] - .02, q[2] - .52, q[3] - .48, q[4] + .02, q[5] - .48, glow, glow * .64f, glow * .23f); }      // where the chosen room will go
        if (b.stage() >= 3) {
            // the travelling block goes down with the string, lets go, and comes up for the next length
            double[] s = plan.string; float t = a % 240 / 240, y = t < .8f ? 14 * (1 - t / .8f) : 14 * (t - .8f) / .2f; int lit = light(b, at(b, s[0], s[1] + 12, s[2])); BlockState rod = Reg5.block("drill_string").defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y), yellow = Reg5.block("yellow_hull").defaultBlockState(), dark = Reg5.block("dark_hull").defaultBlockState();
            p.pushPose(); p.translate(s[0], s[1], s[2]);
            p.pushPose(); p.mulPose(Axis.YP.rotationDegrees(-a * 9 % 360)); for (int k = 0; k < 5 + (int) y; k++) { p.pushPose(); p.translate(-.5, y + 4 - k, -.5); if (y + 4 - k > -1) block(rod, p, buf, lit); p.popPose(); } p.popPose();
            p.pushPose(); p.translate(-1, y + 5, -.5); block(yellow, p, buf, lit); p.translate(1, 0, 0); block(yellow, p, buf, lit); p.translate(-.5, 1, 0); block(dark, p, buf, lit); p.popPose();
            BlockState rope = Reg5.block("rig_pipe").defaultBlockState(); float up = 28 - (y + 7); for (int q = 0; q < 2; q++) { p.pushPose(); p.translate(q == 0 ? -.45 : .3, y + 7, -.07); p.scale(.14f, up, .14f); block(rope, p, buf, lit); p.popPose(); }
            p.popPose();
        }
        if (b.stage() >= 4) {
            double[] c = plan.crane; int lit = light(b, at(b, c[0], c[1] + 5, c[2])); float turn = 32 * Mth.sin(a * .008f) + 18;                                       // it only swings over the water, never into the derrick
            p.pushPose(); p.translate(c[0], c[1], c[2]); p.mulPose(Axis.YP.rotationDegrees(turn)); for (Blueprint.Spot s : plan.jib) { p.pushPose(); p.translate(s.at().getX() - .5, s.at().getY(), s.at().getZ() - .5); block(s.state(), p, buf, lit); p.popPose(); }
            double[] h = plan.hook; float drop = 12 + 6 * Mth.sin(a * .013f); p.translate(h[0], h[1], h[2] - 9); p.pushPose(); p.translate(-.06, -drop, -.06); p.scale(.12f, drop, .12f); block(Reg5.block("rig_pipe").defaultBlockState(), p, buf, lit); p.popPose();
            p.mulPose(Axis.YP.rotationDegrees(12 * Mth.sin(a * .02f))); for (int k = 0; k < 4; k++) { p.pushPose(); p.translate(-1 + k % 2, -drop - 1, -1 + k / 2); block(Reg5.block("orange_hull").defaultBlockState(), p, buf, lit); p.popPose(); } p.popPose();
            // the flare: four sheets of fire, taller while it burns more
            if (b.speed > .05f) {
                double[] q = plan.flame; float size = b.flareSize() * (.9f + .1f * Mth.sin(time * .7f)); TextureAtlasSprite s = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(net.minecraft.resources.ResourceLocation.withDefaultNamespace("block/fire_0")); VertexConsumer v = buf.getBuffer(RenderType.cutout());
                p.pushPose(); p.translate(q[0], q[1] - .1, q[2]); for (int k = 0; k < 4; k++) { p.pushPose(); p.mulPose(Axis.YP.rotationDegrees(45 * k + time * 2)); PoseStack.Pose m = p.last(); float w = 1.6f * size, t = 4.5f * size; for (int side = 0; side < 2; side++) { float[][] xy = {{-w, 0}, {w, 0}, {w, t}, {-w, t}}; for (int e = 0; e < 4; e++) { float[] o = xy[side == 0 ? e : 3 - e]; v.addVertex(m, o[0], o[1], 0).setColor(255, 255, 255, 255).setUv(s.getU(o[0] < 0 ? 0 : 1), s.getV(o[1] > 0 ? 0 : 1)).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(m, 0, 1, 0); } } p.popPose(); } p.popPose();
            }
        }
        p.popPose();
    }
    @Override public boolean shouldRenderOffScreen(PlatformBE b) { return true; }
    @Override public AABB getRenderBoundingBox(PlatformBE b) { return new AABB(b.getBlockPos()).inflate(64); }
    @Override public int getViewDistance() { return 256; }
}
