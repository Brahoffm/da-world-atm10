package com.daworld.stellarores.client;

import com.daworld.stellarores.*;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BeaconRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = StellarOres.MODID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class ClientSetup {
    @SubscribeEvent static void renderers(EntityRenderersEvent.RegisterRenderers e) { e.registerBlockEntityRenderer(Reg.BEAM.get(), c -> new Beam()); }

    /** after dark a fallen star sends up a thin golden light that can be seen from far off */
    private static final class Beam implements BlockEntityRenderer<StarHeartBlock.Beam> {
        @Override public void render(StarHeartBlock.Beam b, float pt, PoseStack pose, MultiBufferSource buf, int light, int overlay) {
            if (!(b.getLevel() instanceof net.minecraft.client.multiplayer.ClientLevel l)) return; float dark = (1 - l.getSkyDarken(pt)) * 1.25f; if (!l.dimensionType().hasSkyLight() || dark < .15f) return;
            int a = (int) (Math.min(1, dark) * 255); BeaconRenderer.renderBeaconBeam(pose, buf, BeaconRenderer.BEAM_LOCATION, pt, 1, l.getGameTime(), 1, 96, a << 24 | 0xFFD98A, .09f, .17f);
        }
        @Override public boolean shouldRenderOffScreen(StarHeartBlock.Beam b) { return true; }
        @Override public int getViewDistance() { return 192; }
        @Override public boolean shouldRender(StarHeartBlock.Beam b, Vec3 cam) { return Vec3.atCenterOf(b.getBlockPos()).multiply(1, 0, 1).closerThan(cam.multiply(1, 0, 1), getViewDistance()); }
        @Override public AABB getRenderBoundingBox(StarHeartBlock.Beam b) { return new AABB(b.getBlockPos()).expandTowards(0, 96, 0); }
    }
}
