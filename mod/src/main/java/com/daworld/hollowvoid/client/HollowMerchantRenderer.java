package com.daworld.hollowvoid.client;

import com.daworld.hollowvoid.merchant.HollowMerchant;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

/** geo/entity/hollow_merchant.geo.json with a glowmask for his eyes, sigils, vials and the lantern ring. */
public class HollowMerchantRenderer extends GeoEntityRenderer<HollowMerchant> {
    static final ResourceLocation GEO = com.daworld.hollowvoid.HollowVoid.id("geo/entity/hollow_merchant.geo.json"),
            TEX = com.daworld.hollowvoid.HollowVoid.id("textures/entity/hollow_merchant.png"),
            ANIM = com.daworld.hollowvoid.HollowVoid.id("animations/entity/hollow_merchant.animation.json");

    public HollowMerchantRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new GeoModel<HollowMerchant>() {
            @Override public ResourceLocation getModelResource(HollowMerchant a) { return GEO; }
            @Override public ResourceLocation getTextureResource(HollowMerchant a) { return TEX; }
            @Override public ResourceLocation getAnimationResource(HollowMerchant a) { return ANIM; }
            @Override public RenderType getRenderType(HollowMerchant a, ResourceLocation tex) { return RenderType.entityTranslucent(tex); }

            @Override public void setCustomAnimations(HollowMerchant a, long id, AnimationState<HollowMerchant> state) {
                GeoBone head = getAnimationProcessor().getBone("head");
                var data = state.getData(DataTickets.ENTITY_MODEL_DATA);
                if (head == null || data == null || a.departing() || a.arriving()) return;
                // wrapped and clamped: the head turns at most 70 degrees either way and never takes the long way round
                float yaw = Mth.clamp(Mth.wrapDegrees(data.netHeadYaw()), -70, 70), pitch = Mth.clamp(data.headPitch(), -30, 30);
                head.setRotX(head.getRotX() + pitch * Mth.DEG_TO_RAD);
                head.setRotY(head.getRotY() + yaw * Mth.DEG_TO_RAD);
            }
        });
        addRenderLayer(new AutoGlowingGeoLayer<>(this));
        shadowRadius = 0.45f;
    }
}
