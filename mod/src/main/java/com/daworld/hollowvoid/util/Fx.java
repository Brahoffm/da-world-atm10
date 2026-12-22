package com.daworld.hollowvoid.util;

import com.mojang.math.Transformation;
import net.minecraft.core.particles.DustColorTransitionOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Brightness;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * A set of block displays animated together, plus the particle and sound helpers the effects share.
 * Same look as the KubeJS version, but the entities are made and moved directly instead of through commands.
 */
public final class Fx {
    public static final String TAG = "dw_vsfx";       // every effect piece; cleared if the server stopped mid-skill
    private final ServerLevel level;
    private final Vec3 origin;
    private final List<Display.BlockDisplay> pieces = new ArrayList<>();

    public Fx(ServerLevel level, Vec3 origin) { this.level = level; this.origin = origin; }

    /** A box of size `scale`, centred on `centre` (relative to the entity) and turned by q. */
    public static Transformation tf(Vector3f centre, Quaternionf q, Vector3f scale) {
        Vector3f half = new Vector3f(scale).mul(0.5f);
        Vector3f tr = new Vector3f(centre).sub(q.transform(half, new Vector3f()));
        return new Transformation(tr, new Quaternionf(q), new Vector3f(scale), new Quaternionf());
    }

    public int spawn(BlockState block, Transformation frame) { return spawn(block, frame, origin); }
    public int spawn(BlockState block, Transformation frame, Vec3 at) {
        Display.BlockDisplay d = EntityType.BLOCK_DISPLAY.create(level);
        if (d == null) return -1;
        d.setPos(at.x, at.y, at.z);
        d.setBlockState(block);
        d.setTransformation(frame);
        d.setBrightnessOverride(new Brightness(15, 15));
        d.setViewRange(3f);
        d.addTag(TAG);
        level.addFreshEntity(d);
        pieces.add(d);
        return pieces.size() - 1;
    }

    public void move(int i, Transformation frame, int duration) {
        if (i < 0 || i >= pieces.size()) return;
        Display.BlockDisplay d = pieces.get(i);
        if (d.isRemoved()) return;
        d.setTransformation(frame);
        d.setTransformationInterpolationDuration(duration);
        d.setTransformationInterpolationDelay(0);
    }

    public void killAll() { for (Display.BlockDisplay d : pieces) d.discard(); pieces.clear(); }

    // ---- blocks, particles, sounds ----
    public static BlockState block(String id, Block fallback) {
        Block b = BuiltInRegistries.BLOCK.get(ResourceLocation.parse(id));
        return (b == Blocks.AIR ? fallback : b).defaultBlockState();
    }

    private static final Map<String, DustColorTransitionOptions> DUST = new HashMap<>();
    public static void dust(ServerLevel lvl, float[] c0, float[] c1, double scale, double x, double y, double z) {
        float sc = (float) Math.max(0.2, Math.min(4, Math.round(scale * 10) / 10.0));
        String key = c0[0] + "," + c0[1] + "," + c0[2] + "|" + c1[0] + "," + c1[1] + "," + c1[2] + "|" + sc;
        DustColorTransitionOptions o = DUST.computeIfAbsent(key, k ->
                new DustColorTransitionOptions(new Vector3f(c0[0], c0[1], c0[2]), new Vector3f(c1[0], c1[1], c1[2]), sc));
        lvl.sendParticles(o, x, y, z, 1, 0, 0, 0, 0);
    }
    public static void motes(ServerLevel lvl, double x, double y, double z, int n, double speed) {
        lvl.sendParticles(ParticleTypes.PORTAL, x, y, z, n, 0, 0, 0, speed);
    }
    public static void sound(ServerLevel lvl, String id, Vec3 at, float vol, float pitch) {
        SoundEvent s = BuiltInRegistries.SOUND_EVENT.get(ResourceLocation.parse(id));
        if (s != null) lvl.playSound(null, at.x, at.y, at.z, s, SoundSource.PLAYERS, vol, pitch);
    }
}
