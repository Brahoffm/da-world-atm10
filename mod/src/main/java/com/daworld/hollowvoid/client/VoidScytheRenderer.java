package com.daworld.hollowvoid.client;

import com.daworld.hollowvoid.HollowVoid;
import com.daworld.hollowvoid.ModRegistry;
import com.daworld.hollowvoid.scythe.ScytheCooldowns;
import com.daworld.hollowvoid.scythe.VoidScytheItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.world.item.ItemStack;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoItemRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

/**
 * The 3D scythe: geo/item/void_scythe.geo.json, its animated atlas, and a glowmask for the full-bright parts.
 * The black hole's photon ring and particle rings glow with Harvest's charge: dim right after it is used,
 * sharp and bright once it is ready.
 */
public class VoidScytheRenderer extends GeoItemRenderer<VoidScytheItem> {
    static ResourceLocation rl(String path) { return ResourceLocation.fromNamespaceAndPath(HollowVoid.MODID, path); }
    static final ResourceLocation GEO = rl("geo/item/void_scythe.geo.json"), TEX = rl("textures/item/void_scythe_geo.png"),
            ANIM = rl("animations/item/void_scythe.animation.json");

    public VoidScytheRenderer() {
        super(new GeoModel<VoidScytheItem>() {
            @Override public ResourceLocation getModelResource(VoidScytheItem a) { return GEO; }
            @Override public ResourceLocation getTextureResource(VoidScytheItem a) { return TEX; }
            @Override public ResourceLocation getAnimationResource(VoidScytheItem a) { return ANIM; }
            @Override public RenderType getRenderType(VoidScytheItem a, ResourceLocation tex) { return RenderType.entityTranslucent(tex); }
        });
        addRenderLayer(new AutoGlowingGeoLayer<>(this));
    }

    /** Harvest's charge on this stack: 0 just used .. 1 ready. */
    public static float charge(ItemStack stack) {
        var mc = Minecraft.getInstance();
        if (mc.level == null || stack == null) return 1f;
        ScytheCooldowns cd = stack.getOrDefault(ModRegistry.SCYTHE_COOLDOWNS.get(), ScytheCooldowns.NONE);
        return 1f - ScytheCooldowns.left(cd.harvestStart(), cd.harvestReady(), mc.level.getGameTime());
    }

    @Override
    public void renderRecursively(PoseStack pose, VoidScytheItem animatable, GeoBone bone, RenderType renderType, MultiBufferSource buffers,
                                  VertexConsumer buffer, boolean isReRender, float partialTick, int light, int overlay, int colour) {
        String n = bone.getName();
        if (n.equals("ring") || n.startsWith("gyro")) {
            float c = charge(getCurrentItemStack());
            float k = 0.3f + 0.7f * (float) Math.pow(c, 1.5);
            colour = FastColor.ARGB32.color(FastColor.ARGB32.alpha(colour),
                    (int) (FastColor.ARGB32.red(colour) * k), (int) (FastColor.ARGB32.green(colour) * k), (int) (FastColor.ARGB32.blue(colour) * k));
        }
        super.renderRecursively(pose, animatable, bone, renderType, buffers, buffer, isReRender, partialTick, light, overlay, colour);
    }
}
