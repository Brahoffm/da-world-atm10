package com.daworld.hollowvoid.client.rift;

import com.daworld.hollowvoid.ModRegistry;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Renderers for the Hollow's bosses (their orbs and pools are particles only). */
public final class RiftRenderers {
    public static void register(EntityRenderersEvent.RegisterRenderers e) {
        e.registerEntityRenderer(ModRegistry.UNMADE_TENTACLE.get(), UnmadeRenderers.Tentacle::new);
        e.registerEntityRenderer(ModRegistry.UNMADE_ARM.get(), UnmadeRenderers.Arm::new);
        e.registerEntityRenderer(ModRegistry.UNMADE_CORE.get(), UnmadeRenderers.Core::new);
        e.registerEntityRenderer(ModRegistry.DEVOURER.get(), DevourerEchoRenderers.Wyrm::new);
        e.registerEntityRenderer(ModRegistry.ECHO.get(), DevourerEchoRenderers.Knight::new);
        e.registerEntityRenderer(ModRegistry.ECHO_CLONE.get(), DevourerEchoRenderers.Mirror::new);
        e.registerEntityRenderer(ModRegistry.VOID_ORB.get(), NoopRenderer::new);
        e.registerEntityRenderer(ModRegistry.VOID_POOL.get(), NoopRenderer::new);
    }
}
