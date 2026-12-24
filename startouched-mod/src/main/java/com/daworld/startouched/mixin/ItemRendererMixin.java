package com.daworld.startouched.mixin;

import com.daworld.startouched.client.Shimmer;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.item.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** lays the light of its singularities over a weapon that has stars, wherever it is drawn */
@Mixin(ItemRenderer.class)
public abstract class ItemRendererMixin {
    @Shadow public abstract void renderModelLists(BakedModel m, ItemStack s, int light, int overlay, PoseStack p, VertexConsumer v);
    @Inject(method = "render", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;popPose()V"))
    private void startouched$shimmer(ItemStack s, ItemDisplayContext c, boolean left, PoseStack p, MultiBufferSource b, int light, int overlay, BakedModel m, CallbackInfo ci) {
        var t = Shimmer.of(s); if (t == null || m.isCustomRenderer()) return; for (BakedModel pass : m.getRenderPasses(s, true)) renderModelLists(pass, s, light, overlay, p, b.getBuffer(t));
    }
}
