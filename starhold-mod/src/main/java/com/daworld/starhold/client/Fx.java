package com.daworld.starhold.client;

import com.daworld.starhold.Starhold;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.texture.OverlayTexture;

/** light that is added to what is behind it: a turning ring as round a black hole, and a soft glow */
final class Fx {
    static final RenderType RING = RenderType.eyes(Starhold.rl("textures/fx/ring.png")), GLOW = RenderType.eyes(Starhold.rl("textures/fx/glow.png"));
    /** a flat square of 2r across in the xy plane, turned by so many radians, seen from both sides */
    static void disc(PoseStack p, MultiBufferSource b, RenderType t, float r, float turn, float strength) {
        var v = b.getBuffer(t); var e = p.last(); int s = Math.clamp((int) (strength * 255), 0, 255), c = 0xFF000000 | s << 16 | s << 8 | s; float cos = (float) Math.cos(turn) * r, sin = (float) Math.sin(turn) * r;
        for (int side = 0; side < 2; side++) for (int i = 0; i < 4; i++) { int k = side == 0 ? i : 3 - i; float x = k == 0 || k == 3 ? -1 : 1, y = k < 2 ? -1 : 1; v.addVertex(e, x * cos - y * sin, x * sin + y * cos, 0).setColor(c).setUv((x + 1) / 2, (y + 1) / 2).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(e, 0, 0, side == 0 ? 1 : -1); }
    }
}
