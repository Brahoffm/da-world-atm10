package com.daworld.hollowvoid.client;

import com.daworld.hollowvoid.ModRegistry;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import software.bernie.geckolib.animatable.client.GeoRenderProvider;

/**
 * The scythe in first person: GeckoLib draws it, and instead of the vanilla chop it swings like a reaper:
 * a short wind-up to the outside, a wide sweep across the view with the blade flattened, then a recovery.
 */
public final class ScytheHand implements IClientItemExtensions {
    static void register(RegisterClientExtensionsEvent event) {
        event.registerItem(new ScytheHand(), ModRegistry.VOID_SCYTHE.get());
    }

    @Override
    public BlockEntityWithoutLevelRenderer getCustomRenderer() {
        return GeoRenderProvider.of(ModRegistry.VOID_SCYTHE.get()).getGeoItemRenderer();
    }

    static float smooth(float t) { t = Mth.clamp(t, 0, 1); return t * t * (3 - 2 * t); }
    // eases out past the target and back: the cut overshoots a little, then settles
    static float backOut(float t) { t = Mth.clamp(t, 0, 1) - 1; return 1 + 2.4f * t * t * t + 1.4f * t * t; }

    @Override
    public boolean applyForgeHandTransform(PoseStack pose, LocalPlayer player, HumanoidArm arm, ItemStack stack,
                                           float partialTick, float equipProcess, float swing) {
        int side = arm == HumanoidArm.RIGHT ? 1 : -1;
        pose.translate(side * 0.56f, -0.52f + equipProcess * -0.6f, -0.72f);     // vanilla's resting hand position
        if (swing <= 0) return true;
        float lift = Mth.sin(swing * Mth.PI);
        if (!ScytheSwingFx.vertical) {
            // 0..0.1 wind-up to the right, 0.1..0.38 a fast flat sweep right to left across the screen, then recover
            float yaw = ScytheSwingFx.sweepYaw(swing);
            pose.translate(side * -0.2f * lift, 0.1f * lift, -0.5f * lift);
            pose.mulPose(Axis.YP.rotationDegrees(side * -yaw));
            pose.mulPose(Axis.XP.rotationDegrees(-32 * lift));                   // blade down level
            pose.mulPose(Axis.ZP.rotationDegrees(side * (22 * lift + 0.15f * (45 - yaw) * lift)));
        } else {
            // 0..0.12 raise it high overhead, 0.12..0.4 chop straight down through the middle, then recover
            float pitch = ScytheSwingFx.chopPitch(swing);
            pose.translate(side * -0.38f * lift, 0.1f * lift, -0.35f * lift);    // bring it to the centre of the view
            pose.mulPose(Axis.YP.rotationDegrees(side * 20 * lift));               // blade faces forward
            pose.mulPose(Axis.XP.rotationDegrees(pitch));
            pose.mulPose(Axis.ZP.rotationDegrees(side * -12 * lift));
        }
        return true;
    }
}
