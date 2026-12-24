package com.daworld.startouched.client;

import com.daworld.startouched.*;
import com.daworld.startouched.power.*;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;

import java.util.*;

/** The moving light on a weapon with stars, one pattern for each kind of singularity, and the colours that go with it. */
public final class Shimmer extends RenderStateShard {
    private Shimmer() { super("", () -> { }, () -> { }); }
    private static final Map<Power, RenderType> OF = new EnumMap<>(Power.class); private static final RenderType AWAKE; private static boolean ready;
    static { for (Power p : Power.values()) OF.put(p, type(p.getSerializedName(), p.motif)); AWAKE = type("awakened", Power.Motif.SWIRL); }
    private static RenderType type(String n, Power.Motif m) {
        return RenderType.create("startouched_" + n, DefaultVertexFormat.POSITION_TEX, VertexFormat.Mode.QUADS, 1536, false, false, RenderType.CompositeState.builder().setShaderState(RENDERTYPE_GLINT_SHADER).setTextureState(new TextureStateShard(StarTouched.rl("textures/fx/shimmer/" + n + ".png"), true, false)).setWriteMaskState(COLOR_WRITE).setCullState(NO_CULL)
                .setDepthTestState(EQUAL_DEPTH_TEST).setTransparencyState(ADDITIVE_TRANSPARENCY).setTexturingState(new TexturingStateShard("startouched_" + n, () -> com.mojang.blaze3d.systems.RenderSystem.setTextureMatrix(flow(m)), com.mojang.blaze3d.systems.RenderSystem::resetTextureMatrix)).createCompositeState(false));
    }
    /** how much of the pattern lies on a weapon of 16 pixels. Measured with a texture of that size, since the sheet that all textures share grows with each mod */
    private static final float SHOWN = .7f;
    /** lightning jumps, embers rise, gold falls, facets glint, and the rest turns */
    private static Matrix4f flow(Power.Motif m) {
        double t = Util.getMillis() / 1000.; Matrix4f x = new Matrix4f(); var one = Minecraft.getInstance().getModelManager().getAtlas(InventoryMenu.BLOCK_ATLAS).getSprite(MissingTextureAtlasSprite.getLocation()); float sx = SHOWN / (one.getU1() - one.getU0()), sy = SHOWN / (one.getV1() - one.getV0());
        return switch (m) { case ZAP -> x.translation((float) (Math.floor(t * 3) * .37 % 1), (float) (Math.floor(t * 3) * .61 % 1), 0).scale(sx, sy, 1); case RISE -> x.translation((float) (Math.sin(t) * .06), (float) (t * .3 % 1), 0).scale(sx, sy, 1); case FALL -> x.translation(0, (float) (1 - t * .25 % 1), 0).scale(sx, sy, 1); case FACET -> x.translation((float) (t * .16 % 1), (float) (t * .07 % 1), 0).rotateZ(.5f).scale(sx, sy, 1); case SWIRL -> x.translation((float) (t * .12 % 1), (float) (t * .09 % 1), 0).rotateZ((float) (Math.sin(t * .4) * .5)).scale(sx, sy, 1); };
    }
    static void register(net.neoforged.neoforge.client.event.RegisterRenderBuffersEvent e) { OF.values().forEach(e::registerRenderBuffer); e.registerRenderBuffer(AWAKE); ready = true; }
    /** null when there is nothing to draw */
    public static RenderType of(ItemStack s) { if (!ready) return null; Touch t = Touch.of(s); return t == null || t.count() == 0 ? null : t.awakened() ? AWAKE : OF.get(t.look()); }

    // ---- colours
    static double time() { return Util.getMillis() / 1000.; }
    static int mix(int a, int b, double f) { f = Mth.clamp(f, 0, 1); int o = 0; for (int s = 0; s < 24; s += 8) o |= (int) ((a >> s & 255) * (1 - f) + (b >> s & 255) * f) << s; return o; }
    /** the colour of a weapon's light at that moment: through all its kinds, brighter in between; an awakened one runs through the rainbow too */
    static int tint(Touch t, double at) {
        List<Power> k = t.kinds(); int n = k.size() * 2; double x = ((at % n) + n) % n; int i = (int) x; double f = x - i; f = f * f * (3 - 2 * f); int a = at(k, i % n), b = at(k, (i + 1) % n), c = mix(a, b, f);
        return t.awakened() ? mix(c, Mth.hsvToRgb((float) (((at * .13) % 1 + 1) % 1), .55f, 1), .5) : c;
    }
    private static int at(List<Power> k, int i) { int c = k.get(i / 2).color; return i % 2 == 0 ? c : mix(c, 0xFFFFFF, .55); }
}
