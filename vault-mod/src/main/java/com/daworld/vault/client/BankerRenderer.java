package com.daworld.vault.client;

import com.daworld.vault.DaVault;
import com.daworld.vault.bank.Banker;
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

/** Nyx and Orion: geo/entity/<name>.geo.json (from tools/make_banker_geo.py) with a glowmask for lights, eyes and flames. */
public class BankerRenderer extends GeoEntityRenderer<Banker> {
    public BankerRenderer(EntityRendererProvider.Context ctx, String name) {
        super(ctx, new GeoModel<Banker>() {
            final ResourceLocation geo = DaVault.rl("geo/entity/" + name + ".geo.json"), tex = DaVault.rl("textures/entity/" + name + ".png"),
                    anim = DaVault.rl("animations/entity/" + name + ".animation.json");
            @Override public ResourceLocation getModelResource(Banker a) { return geo; }
            @Override public ResourceLocation getTextureResource(Banker a) { return tex; }
            @Override public ResourceLocation getAnimationResource(Banker a) { return anim; }
            @Override public RenderType getRenderType(Banker a, ResourceLocation t) { return RenderType.entityTranslucent(t); }
            @Override public void setCustomAnimations(Banker a, long id, AnimationState<Banker> state) {
                GeoBone head = getAnimationProcessor().getBone("head");
                var data = state.getData(DataTickets.ENTITY_MODEL_DATA);
                if (head == null || data == null) return;
                head.setRotX(head.getRotX() + Mth.clamp(data.headPitch(), -25, 25) * Mth.DEG_TO_RAD);
                head.setRotY(head.getRotY() + Mth.clamp(Mth.wrapDegrees(data.netHeadYaw()), -65, 65) * Mth.DEG_TO_RAD);
            }
        });
        addRenderLayer(new AutoGlowingGeoLayer<>(this));
        shadowRadius = 0.45f;
    }
}
