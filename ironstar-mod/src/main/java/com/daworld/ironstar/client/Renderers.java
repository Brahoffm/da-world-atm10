package com.daworld.ironstar.client;

import com.daworld.ironstar.IronStar;
import com.daworld.ironstar.block.HeatBlock;
import com.daworld.ironstar.machine.CrucibleBE;
import com.daworld.ironstar.machine.CrusherBE;
import com.daworld.ironstar.machine.TankBE;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemDisplayContext;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.fluids.FluidStack;

/** the parts of the machines that move or fill up */
final class Renderers {
    static final ModelResourceLocation CRANK = ModelResourceLocation.standalone(IronStar.rl("block/hand_crusher_crank"));

    static final class Crusher implements BlockEntityRenderer<CrusherBE> {
        @Override public void render(CrusherBE c, float pt, PoseStack p, MultiBufferSource b, int light, int over) {
            var mc = Minecraft.getInstance(); p.pushPose(); p.translate(.5, 0, .5); p.mulPose(Axis.YP.rotationDegrees(180 - c.getBlockState().getValue(HeatBlock.FACING).toYRot())); p.translate(-.5, 0, -.5);
            p.pushPose(); p.translate(0, 9 / 16f, .5); p.mulPose(Axis.XP.rotationDegrees(Mth.lerp(pt, c.was, c.angle))); p.translate(0, -9 / 16f, -.5);        // about its axle, which sticks out of the side
            mc.getBlockRenderer().getModelRenderer().renderModel(p.last(), b.getBuffer(RenderType.cutout()), c.getBlockState(), mc.getModelManager().getModel(CRANK), 1, 1, 1, light, over); p.popPose();
            var s = c.items.getStackInSlot(0);
            if (!s.isEmpty()) { p.translate(.5, 13 / 16f, .5); p.mulPose(Axis.XP.rotationDegrees(90)); p.scale(.45f, .45f, .45f); mc.getItemRenderer().renderStatic(s, ItemDisplayContext.FIXED, light, over, p, b, c.getLevel(), 0); }
            p.popPose();
        }
    }
    static final class Crucible implements BlockEntityRenderer<CrucibleBE> {
        @Override public void render(CrucibleBE c, float pt, PoseStack p, MultiBufferSource b, int light, int over) {
            FluidStack f = c.out.getFluidAmount() > c.in.getFluidAmount() ? c.out.getFluid() : c.in.getFluid(); if (f.isEmpty()) return;
            var ext = IClientFluidTypeExtensions.of(f.getFluid()); var s = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(ext.getStillTexture(f)); int col = ext.getTintColor(f) | 0xFF000000;
            float y = (6 + 6.5f * f.getAmount() / CrucibleBE.TANK) / 16f, lo = 3 / 16f, hi = 13 / 16f; if (f.getFluid().getFluidType().getLightLevel(f) > 0) light = LightTexture.FULL_BRIGHT;
            var v = b.getBuffer(RenderType.translucent()); var e = p.last(); float[][] q = {{lo, lo}, {lo, hi}, {hi, hi}, {hi, lo}};
            for (float[] a : q) v.addVertex(e, a[0], y, a[1]).setColor(col).setUv(s.getU(a[0]), s.getV(a[1])).setOverlay(over).setLight(light).setNormal(e, 0, 1, 0);
        }
    }
    /** what a Fluid Tank holds, as one body of liquid across all of its blocks */
    static final class Tank implements BlockEntityRenderer<TankBE> {
        @Override public void render(TankBE t, float pt, PoseStack p, MultiBufferSource b, int light, int over) {
            FluidStack f = t.tank.getFluid(); if (!t.isHead() || f.isEmpty()) return; float fill = (float) f.getAmount() / t.tank.getCapacity(), in = .03f; boolean gas = f.getFluid().getFluidType().isLighterThanAir();
            float y0 = in, y1 = gas ? t.sy - in : in + (t.sy - 2 * in) * fill, x1 = t.sx - in, z1 = t.sz - in; int a = gas ? (int) (40 + 200 * fill) : 255; if (f.getFluid().getFluidType().getLightLevel(f) > 0) light = LightTexture.FULL_BRIGHT;
            var ext = IClientFluidTypeExtensions.of(f.getFluid()); var s = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(ext.getStillTexture(f)); int col = ext.getTintColor(f) & 0xFFFFFF | a << 24; var v = b.getBuffer(RenderType.translucent()); var e = p.last();
            for (int i = 0; i < t.sx; i++) for (int k = 0; k < t.sz; k++) { float[] q = {Math.max(in, i), Math.min(x1, i + 1), Math.max(in, k), Math.min(z1, k + 1)}; face(v, e, s, col, light, over, new float[][]{{q[0], y1, q[2]}, {q[0], y1, q[3]}, {q[1], y1, q[3]}, {q[1], y1, q[2]}}, 0, 1, 0, 0, 2); face(v, e, s, col, light, over, new float[][]{{q[0], y0, q[2]}, {q[1], y0, q[2]}, {q[1], y0, q[3]}, {q[0], y0, q[3]}}, 0, -1, 0, 0, 2); }
            for (int j = 0; j < Math.ceil(y1); j++) {
                float lo = Math.max(y0, j), hi = Math.min(y1, j + 1); if (hi <= lo) continue;
                for (int i = 0; i < t.sx; i++) { float q0 = Math.max(in, i), q1 = Math.min(x1, i + 1); face(v, e, s, col, light, over, new float[][]{{q0, hi, in}, {q1, hi, in}, {q1, lo, in}, {q0, lo, in}}, 0, 0, -1, 0, 1); face(v, e, s, col, light, over, new float[][]{{q0, lo, z1}, {q1, lo, z1}, {q1, hi, z1}, {q0, hi, z1}}, 0, 0, 1, 0, 1); }
                for (int k = 0; k < t.sz; k++) { float q0 = Math.max(in, k), q1 = Math.min(z1, k + 1); face(v, e, s, col, light, over, new float[][]{{in, lo, q0}, {in, lo, q1}, {in, hi, q1}, {in, hi, q0}}, -1, 0, 0, 2, 1); face(v, e, s, col, light, over, new float[][]{{x1, hi, q0}, {x1, hi, q1}, {x1, lo, q1}, {x1, lo, q0}}, 1, 0, 0, 2, 1); }
            }
        }
        /** four corners inside one block; u and w say which coordinates run along the texture */
        private static void face(com.mojang.blaze3d.vertex.VertexConsumer v, PoseStack.Pose e, net.minecraft.client.renderer.texture.TextureAtlasSprite s, int col, int light, int over, float[][] q, float nx, float ny, float nz, int u, int w) {
            float bu = (float) Math.floor(Math.min(q[0][u], q[2][u]) + 1e-4), bw = (float) Math.floor(Math.min(q[0][w], q[2][w]) + 1e-4);
            for (float[] c : q) v.addVertex(e, c[0], c[1], c[2]).setColor(col).setUv(s.getU(c[u] - bu), s.getV(c[w] - bw)).setOverlay(over).setLight(light).setNormal(e, nx, ny, nz);
        }
        @Override public net.minecraft.world.phys.AABB getRenderBoundingBox(TankBE t) { return net.minecraft.world.phys.AABB.encapsulatingFullBlocks(t.getBlockPos(), t.getBlockPos().offset(t.sx - 1, t.sy - 1, t.sz - 1)); }
        @Override public boolean shouldRenderOffScreen(TankBE t) { return false; }
    }
}
