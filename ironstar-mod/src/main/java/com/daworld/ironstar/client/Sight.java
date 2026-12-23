package com.daworld.ironstar.client;

import com.daworld.ironstar.block.LampBlock;
import com.daworld.ironstar.item.Suits;
import com.mojang.blaze3d.shaders.FogShape;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.world.level.material.FogType;
import net.neoforged.neoforge.client.event.RenderBlockScreenEffectEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.common.NeoForge;

/** What the eye makes of it: the dark round a Gloam Lamp, and the clear view of Night Goggles and the Ember Suit inside liquids */
final class Sight {
    static void init() {
        NeoForge.EVENT_BUS.addListener((ViewportEvent.RenderFog e) -> {
            var p = Minecraft.getInstance().player; if (p == null) return; var at = e.getCamera().getPosition(); boolean goggles = Suits.sees(p), wet = e.getType() != FogType.NONE || !p.level().getFluidState(e.getCamera().getBlockPosition()).isEmpty();
            if (wet) { float far = goggles ? 48 : Suits.ember(p) && Suits.molten(p) ? 20 : 0; if (far > e.getFarPlaneDistance() || far > 0 && e.getType() != FogType.WATER) { e.setNearPlaneDistance(0); e.setFarPlaneDistance(far); e.setFogShape(FogShape.SPHERE); e.setCanceled(true); } return; }
            float g = goggles ? 0 : LampBlock.gloom(p.level(), at.x, at.y, at.z); if (g <= 0) return; float far = Math.max(7, e.getFarPlaneDistance() * (1 - g) * (1 - g)); if (far >= e.getFarPlaneDistance()) return; e.setNearPlaneDistance(e.getMode() == FogRenderer.FogMode.FOG_SKY ? 0 : far * .15f); e.setFarPlaneDistance(far); e.setFogShape(FogShape.SPHERE); e.setCanceled(true);
        });
        NeoForge.EVENT_BUS.addListener((ViewportEvent.ComputeFogColor e) -> { var p = Minecraft.getInstance().player; if (p == null || Suits.sees(p)) return; var at = e.getCamera().getPosition(); float k = 1 - .97f * LampBlock.gloom(p.level(), at.x, at.y, at.z); if (k < 1) { e.setRed(e.getRed() * k); e.setGreen(e.getGreen() * k); e.setBlue(e.getBlue() * k); } });
        NeoForge.EVENT_BUS.addListener((RenderBlockScreenEffectEvent e) -> { if (e.getOverlayType() == RenderBlockScreenEffectEvent.OverlayType.FIRE && Suits.ember(e.getPlayer())) e.setCanceled(true); });
    }
}
