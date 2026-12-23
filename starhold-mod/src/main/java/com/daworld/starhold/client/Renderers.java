package com.daworld.starhold.client;

import com.daworld.starhold.Reg;
import com.daworld.starhold.belt.*;
import com.daworld.starhold.store.*;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.fluids.FluidStack;

final class Renderers {
    static TextureAtlasSprite sprite(FluidStack f) { return Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(IClientFluidTypeExtensions.of(f.getFluid()).getStillTexture(f)); }
    static int color(FluidStack f) { return IClientFluidTypeExtensions.of(f.getFluid()).getTintColor(f) | 0xFF000000; }
    static int glow(FluidStack f, int light) { return f.getFluidType().getLightLevel(f) > 0 ? LightTexture.FULL_BRIGHT : light; }
    private static void face(PoseStack p, Direction d) { p.translate(.5, 0, .5); p.mulPose(Axis.YP.rotationDegrees(180 - d.toYRot())); p.translate(-.5, 0, -.5); }

    /** the liquid behind a drum's window, in the drum's own space with the window to the north */
    static void window(PoseStack p, MultiBufferSource b, DrumTank t, int light, int over) {
        FluidStack f = t.getFluid(); if (f.isEmpty() || t.getCapacity() <= 0) return; TextureAtlasSprite s = sprite(f); int c = color(f); light = glow(f, light); float x0 = 6 / 16f, x1 = 10 / 16f, y0 = 3 / 16f, y1 = y0 + 10 / 16f * Math.max(.05f, (float) t.getFluidAmount() / t.getCapacity()), z = .2f / 16; VertexConsumer v = b.getBuffer(RenderType.cutout()); var e = p.last();
        for (float[] q : new float[][]{{x0, y1}, {x1, y1}, {x1, y0}, {x0, y0}}) v.addVertex(e, q[0], q[1], z).setColor(c).setUv(s.getU(q[0]), s.getV(1 - q[1])).setOverlay(over).setLight(light).setNormal(e, 0, 0, -1);
    }
    static final class Drum implements BlockEntityRenderer<DrumBE> {
        @Override public void render(DrumBE d, float pt, PoseStack p, MultiBufferSource b, int light, int over) { p.pushPose(); face(p, d.getBlockState().getValue(DrumBlock.FACING)); Direction f = d.getBlockState().getValue(DrumBlock.FACING); window(p, b, d.tank, d.getLevel() == null ? light : LevelRenderer.getLightColor(d.getLevel(), d.getBlockPos().relative(f)), over); p.popPose(); }
    }
    static final class Rack implements BlockEntityRenderer<RackBE> {
        @Override public void render(RackBE r, float pt, PoseStack p, MultiBufferSource b, int light, int over) {
            if (r.drum() == null) return; Direction f = r.getBlockState().getValue(RackBlock.FACING); if (r.getLevel() != null) light = LevelRenderer.getLightColor(r.getLevel(), r.getBlockPos().relative(f)); p.pushPose(); face(p, f); p.translate(.5, 1.5 / 16, .5); p.scale(.8f, .8f, .8f); p.translate(-.5, 0, -.5);
            Minecraft.getInstance().getBlockRenderer().renderSingleBlock(Reg.DRUMS.get(r.drum()).get().defaultBlockState(), p, b, light, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, null); window(p, b, r.tank, light, over); p.popPose();
        }
    }
    static final class Stand implements BlockEntityRenderer<StandBE> {
        @Override public void render(StandBE s, float pt, PoseStack p, MultiBufferSource b, int light, int over) {
            if (s.item().isEmpty()) return; float t = s.getLevel() == null ? 0 : (s.getLevel().getGameTime() % 72000 + pt); p.pushPose(); p.translate(.5, 1.12 + Mth.sin(t * .06f) * .04, .5); p.mulPose(Minecraft.getInstance().getEntityRenderDispatcher().cameraOrientation()); p.mulPose(Axis.ZP.rotationDegrees(Mth.sin(t * .03f) * 8)); p.scale(.95f, .95f, .95f);
            Minecraft.getInstance().getItemRenderer().renderStatic(s.item(), ItemDisplayContext.FIXED, LightTexture.FULL_BRIGHT, over, p, b, s.getLevel(), 0); p.popPose();
        }
        @Override public AABB getRenderBoundingBox(StandBE s) { return new AABB(s.getBlockPos()).expandTowards(0, 1, 0); }
    }
    static final class Belt implements BlockEntityRenderer<BeltBE> {
        @Override public void render(BeltBE e, float pt, PoseStack p, MultiBufferSource b, int light, int over) {
            if (e.block().kind != BeltBlock.Kind.BELT) return; Direction d = e.facing(), r = d.getClockWise(); var items = Minecraft.getInstance().getItemRenderer(); if (e.getLevel() != null && e.slope() != BeltBlock.Slope.FLAT) light = LevelRenderer.getLightColor(e.getLevel(), e.getBlockPos().above());
            for (Cargo c : e.load) {
                float at = Mth.lerp(pt, c.was, c.at), off = Mth.lerp(pt, c.wasSide, c.side), up = switch (e.slope()) { case FLAT -> 0; case UP -> at; case DOWN -> 1 - at; }; p.pushPose(); p.translate(.5 + d.getStepX() * (at - .5) + r.getStepX() * off, .26 + up, .5 + d.getStepZ() * (at - .5) + r.getStepZ() * off);
                p.mulPose(Axis.YP.rotationDegrees(-d.toYRot())); if (e.slope() != BeltBlock.Slope.FLAT) p.mulPose(Axis.XP.rotationDegrees(e.slope() == BeltBlock.Slope.UP ? -45 : 45)); float time = (e.getLevel() == null ? 0 : e.getLevel().getGameTime() % 72000) + pt; p.pushPose(); p.translate(0, .025, 0); p.mulPose(Axis.XP.rotationDegrees(90)); Fx.disc(p, b, Fx.GLOW, .3f, 0, .55f); p.translate(0, 0, -.012); Fx.disc(p, b, Fx.RING, .29f, time * .12f, .8f); p.popPose();
                p.translate(0, .075 + .018 * Mth.sin(time * .15f + (e.getBlockPos().getX() + e.getBlockPos().getZ() + at) * 1.6f), 0); lay(p, b, c.stack, LightTexture.pack(Math.max(9, LightTexture.block(light)), LightTexture.sky(light)), over, e); p.popPose();
            }
        }
        /** a block stands on the belt, anything flat lies on it */
        private static void lay(PoseStack p, MultiBufferSource b, ItemStack s, int light, int over, BeltBE e) {
            var r = Minecraft.getInstance().getItemRenderer(); boolean solid = r.getModel(s, e.getLevel(), null, 0).isGui3d(); float k = solid ? .62f : .42f; if (solid) p.translate(0, .155, 0); else { p.translate(0, .02, 0); p.mulPose(Axis.XP.rotationDegrees(90)); } p.scale(k, k, k); r.renderStatic(s, ItemDisplayContext.FIXED, light, OverlayTexture.NO_OVERLAY, p, b, e.getLevel(), 0);
        }
        @Override public AABB getRenderBoundingBox(BeltBE e) { return new AABB(e.getBlockPos()).expandTowards(0, 1, 0); }
    }
}
