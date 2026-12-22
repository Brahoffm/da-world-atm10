package com.daworld.hollowvoid.client.rift;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.model.GeoModel;

/**
 * A boss model whose bones are posed in code (from the same maths the server uses), on top of any keyframed animations.
 * Rotations are given the mock's way (degrees, x then y then z); {@link #rot} converts them to GeckoLib's.
 */
public abstract class BossModel<T extends GeoAnimatable> extends GeoModel<T> {
    final ResourceLocation geo, tex, anim;

    static ResourceLocation rl(String p) { return ResourceLocation.fromNamespaceAndPath("dwquests", p); }

    protected BossModel(String name) {
        geo = rl("geo/entity/" + name + ".geo.json");
        tex = rl("textures/entity/" + name + ".png");
        anim = rl("animations/entity/" + name + ".animation.json");
    }

    @Override public ResourceLocation getModelResource(T a) { return geo; }
    @Override public ResourceLocation getTextureResource(T a) { return tex; }
    @Override public ResourceLocation getAnimationResource(T a) { return anim; }
    @Override public RenderType getRenderType(T a, ResourceLocation t) { return RenderType.entityTranslucent(t); }

    @Override
    public void setCustomAnimations(T a, long id, AnimationState<T> state) { pose(a, state.getPartialTick()); }

    protected abstract void pose(T a, float pt);

    protected GeoBone bone(String name) { return getAnimationProcessor().getBone(name); }

    /** set a bone to its rest rotation plus (rx, ry, rz) degrees in the mock's convention */
    protected void rot(String name, float rx, float ry, float rz) {
        GeoBone b = bone(name);
        if (b == null) return;
        var r = b.getInitialSnapshot();
        b.setRotX(r.getRotX() + rx * Mth.DEG_TO_RAD);
        b.setRotY(r.getRotY() - ry * Mth.DEG_TO_RAD);
        b.setRotZ(r.getRotZ() - rz * Mth.DEG_TO_RAD);
    }

    /** move a bone by (x, y, z) texels in the mock's frame */
    protected void pos(String name, float x, float y, float z) {
        GeoBone b = bone(name);
        if (b == null) return;
        b.setPosX(x); b.setPosY(y); b.setPosZ(z);
    }

    protected void scale(String name, float s) {
        GeoBone b = bone(name);
        if (b != null) { b.setScaleX(s); b.setScaleY(s); b.setScaleZ(s); }
    }

    protected void hide(String name, boolean hidden) { GeoBone b = bone(name); if (b != null) b.setHidden(hidden); }

    /** a chain's segments `prefix_s0..` from per-segment rotations */
    protected void chain(String prefix, float[] rx, float[] ry, float[] rz) {
        for (int i = 0; i < rx.length; i++) rot(prefix + "_s" + i, rx[i], ry == null ? 0 : ry[i], rz[i]);
    }

    /** a small tentacle's idle sway (the Unmade's crown, beard and the mass round its base) */
    protected void sway(String prefix, int n, float w, float ph, float baseX, float ampX, float ampZ, boolean hook) {
        for (int i = 0; i < n; i++)
            rot(prefix + "_s" + i, baseX + ampX * Mth.sin(2 * w + ph + 0.6f * i), 0, ampZ * Mth.sin(w + ph + 0.5f * i));
        if (hook) { rot(prefix + "_hook", -10 * Mth.sin(2 * w + ph), 0, 0); rot(prefix + "_hook2", -10 * Mth.sin(2 * w + ph + 1), 0, 0); }
    }
}
