package com.daworld.startouched.client;

import com.daworld.startouched.StarTouched;
import com.daworld.startouched.forge.*;
import com.daworld.startouched.oru.Keeper;
import com.daworld.startouched.power.Horizon;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.*;
import net.minecraft.world.phys.*;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

final class Renderers {
    static final int RIFT = 0xB07CFF;
    static void weapon(ItemStack s, PoseStack p, MultiBufferSource b, net.minecraft.world.level.Level l, float size, float turn) { if (s.isEmpty() || size < .02f) return; p.pushPose(); p.mulPose(Axis.YP.rotationDegrees(turn)); p.scale(size, size, size); Minecraft.getInstance().getItemRenderer().renderStatic(s, ItemDisplayContext.FIXED, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, p, b, l, 0); p.popPose(); }

    static final class Forge implements BlockEntityRenderer<ForgeBE> {
        @Override public void render(ForgeBE f, float pt, PoseStack p, MultiBufferSource b, int light, int overlay) {
            double t = (f.getLevel().getGameTime() % 72000 + pt) / 20, h = f.height(); boolean on = f.working(); float k = on ? Mth.clamp((f.at() + pt) / ForgeBE.WORK, 0, 1) : 0, s = f.bound() ? 1 : .3f; double work = on ? Math.sin(k * Math.PI) : 0;
            p.pushPose(); p.translate(.5, h + Math.sin(t) * .06 * s, .5); Fx.hole(p, b, (float) (.95 * s * (1 + .35 * work + .03 * Math.sin(t * 2.3))), t, on ? Shimmer.mix(RIFT, f.look().color, Math.min(1, k * 4)) : RIFT, work); p.popPose();
            if (!on) return; double low = 1.45, top = h, y; float size = f.bound() ? 1.7f : .8f;      // up into the hole, and out of it again as something else
            if (k < .4f) { double q = ease(k / .4f); y = Mth.lerp(q, low, top); size *= (float) (1 - .95 * q * q * q); } else if (k < .6f) return; else { double q = ease((k - .6f) / .4f); y = Mth.lerp(q, top, low); size *= (float) (1 - Math.pow(1 - q, 3)); }
            p.pushPose(); p.translate(.5, y, .5); weapon(f.shown(), p, b, f.getLevel(), size, (float) (t * 90 + 900 * work)); p.popPose();
        }
        private static double ease(double q) { return q * q * (3 - 2 * q); }
        @Override public AABB getRenderBoundingBox(ForgeBE f) { return new AABB(f.getBlockPos()).inflate(4, 9, 4); }
        @Override public boolean shouldRenderOffScreen(ForgeBE f) { return f.bound(); }
        @Override public int getViewDistance() { return 128; }
    }

    static final class Hole extends EntityRenderer<Horizon> {
        Hole(EntityRendererProvider.Context c) { super(c); }
        @Override public void render(Horizon e, float yaw, float pt, PoseStack p, MultiBufferSource b, int light) { float a = e.tickCount + pt, r = 1.1f * Math.min(1, a / 9) * (a > Horizon.LIFE - 8 ? Math.max(0, (Horizon.LIFE - a) / 8) : 1); p.pushPose(); p.translate(0, .5, 0); Fx.hole(p, b, r, a / 20, e.color(), 1); p.popPose(); }
        @Override public ResourceLocation getTextureLocation(Horizon e) { return StarTouched.rl("textures/fx/hole.png"); }
        @Override public boolean shouldRender(Horizon e, net.minecraft.client.renderer.culling.Frustum f, double x, double y, double z) { return f.isVisible(e.getBoundingBox().inflate(4)); }
    }

    static final class Oru extends GeoEntityRenderer<Keeper> {
        private static final ResourceLocation GEO = StarTouched.rl("geo/entity/keeper.geo.json"), TEX = StarTouched.rl("textures/entity/keeper.png"), ANIM = StarTouched.rl("animations/entity/keeper.animation.json");
        Oru(EntityRendererProvider.Context c) {
            super(c, new GeoModel<Keeper>() {
                @Override public ResourceLocation getModelResource(Keeper a) { return GEO; }
                @Override public ResourceLocation getTextureResource(Keeper a) { return TEX; }
                @Override public ResourceLocation getAnimationResource(Keeper a) { return ANIM; }
                /** the head follows you, and never goes the long way round. It is set anew each time: what is added to a bone stays there for the next picture */
                @Override public void setCustomAnimations(Keeper a, long id, AnimationState<Keeper> s) { var head = getAnimationProcessor().getBone("head"); var d = s.getData(DataTickets.ENTITY_MODEL_DATA); if (head == null || d == null) return; var still = head.getInitialSnapshot(); head.setRotX(still.getRotX() + Mth.clamp(d.headPitch(), -25, 35) * Mth.DEG_TO_RAD); head.setRotY(still.getRotY() + Mth.clamp(Mth.wrapDegrees(d.netHeadYaw()), -60, 60) * Mth.DEG_TO_RAD); }
            });
            addRenderLayer(new AutoGlowingGeoLayer<>(this)); shadowRadius = .7f;
        }
        @Override public void render(Keeper e, float yaw, float pt, PoseStack p, MultiBufferSource b, int light) {
            super.render(e, yaw, pt, p, b, Math.max(light, LightTexture.pack(9, 0))); if (!e.busy()) return; float a = e.at() + pt, k = Mth.clamp(a / Keeper.RITE, 0, 1); Vec3 h = e.hands().subtract(e.position()); p.pushPose(); p.translate(h.x, h.y + Math.sin(a * .1) * .08, h.z);
            weapon(e.held(), p, b, e.level(), 1.1f + .5f * k, a * (4 + 14 * k)); p.pushPose(); p.translate(0, 1.1, 0); Fx.hole(p, b, .42f * (float) Math.sin(k * Math.PI), a / 20, Mth.hsvToRgb(a * .02f % 1, .55f, 1), 1); p.popPose(); p.popPose();
        }
        @Override public boolean shouldRender(Keeper e, net.minecraft.client.renderer.culling.Frustum f, double x, double y, double z) { return f.isVisible(e.getBoundingBox().inflate(1.5)); }
    }
}
