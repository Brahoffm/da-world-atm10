package com.daworld.stararmory.client;

import com.daworld.stararmory.*;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

import java.io.*;
import java.util.*;
import java.util.function.Predicate;

/** The models of the four sets, as design/export.js wrote them: turned blocks as quads, in Minecraft pixels, feet at y 0, front to +z. Two layers: the pixels, and the light that shines by itself. */
final class Gear3D {
    static final int BODY = 0, HEAD = 1, ARM_L = 2, ARM_R = 3, LEG_L = 4, LEG_R = 5, CAPE = 6, HALO = 7, ORBIT = 8, FRAMES = 32;
    private static final int LIT = 1, RAIN = 2, HOLE = 4;
    /** one quad: four corners, how it faces, its place in the picture, and where around the middle each corner is, for the running rainbow */
    static final class Quad { final float[] p = new float[12], hue = new float[4]; float nx, ny, nz, u0, v0, u1, v1; int bone, slot, flags; boolean both; }
    /** the quads of one model, and how much room it takes */
    static final class Mesh { final List<Quad> quads = new ArrayList<>(); float x0 = 99, y0 = 99, z0 = 99, x1 = -99, y1 = -99, z1 = -99;
        void grow(Quad q) { for (int k = 0; k < 12; k += 3) { x0 = Math.min(x0, q.p[k]); x1 = Math.max(x1, q.p[k]); y0 = Math.min(y0, q.p[k + 1]); y1 = Math.max(y1, q.p[k + 1]); z0 = Math.min(z0, q.p[k + 2]); z1 = Math.max(z1, q.p[k + 2]); } }
        float size() { return Math.max(x1 - x0, Math.max(y1 - y0, (z1 - z0) * .6f)); }
        Mesh only(Predicate<Quad> w) { Mesh m = new Mesh(); for (Quad q : quads) if (w.test(q)) { m.quads.add(q); m.grow(q); } return m; } }
    private static final Map<Line, Map<String, Mesh>> SETS = new EnumMap<>(Line.class); private static final Map<String, Mesh> CUT = new HashMap<>(); private static final Mesh NONE = new Mesh();
    private static final int[] HUES = new int[256];
    static { for (int k = 0; k < 256; k++) { float a = k / 256f; int c = 0; for (int i = 0; i < 3; i++) { float v = Mth.clamp(Math.abs(Mth.positiveModulo(a * 6 + new int[]{0, 4, 2}[i], 6) - 3) - 1, 0, 1); c = c << 8 | (int) (255 * (.28f + .72f * v)); } HUES[k] = 0xFF000000 | c; } }

    static void forget() { SETS.clear(); CUT.clear(); }
    static Mesh mesh(Line l, String name) { return SETS.computeIfAbsent(l, Gear3D::load).getOrDefault(name, NONE); }
    /** a part of a model, kept once it was cut out */
    static Mesh cut(Line l, String name, String key, Predicate<Quad> w) { return CUT.computeIfAbsent(l.id + name + key, k -> mesh(l, name).only(w)); }
    private static short s16(DataInputStream in) throws IOException { return Short.reverseBytes(in.readShort()); }
    private static Map<String, Mesh> load(Line l) {
        Map<String, Mesh> out = new HashMap<>();
        try (var in = new DataInputStream(new BufferedInputStream(Minecraft.getInstance().getResourceManager().open(StarArmory.rl("gear/" + l.id + ".bin"))))) {
            float w = s16(in), h = s16(in);
            for (int n = in.readByte(); n > 0; n--) {
                String name = new String(in.readNBytes(in.readByte()), java.nio.charset.StandardCharsets.US_ASCII); Mesh m = new Mesh(); boolean worn = name.equals("armor") || name.equals("robe");
                for (int c = s16(in); c > 0; c--) {
                    Quad q = new Quad(); for (int k = 0; k < 12; k++) q.p[k] = s16(in) / 256f; q.nx = in.readByte() / 127f; q.ny = in.readByte() / 127f; q.nz = in.readByte() / 127f;
                    q.u0 = s16(in) / w; q.v0 = s16(in) / h; q.u1 = s16(in) / w; q.v1 = s16(in) / h; q.bone = in.readByte(); q.slot = in.readByte(); q.flags = in.readByte(); q.both = q.bone == HALO || name.equals("hole"); m.quads.add(q); m.grow(q);
                    for (int k = 0; k < 4; k++) q.hue[k] = (float) (Math.atan2(q.p[k * 3 + 1] - (worn ? 20 : 0), q.p[k * 3]) / (Math.PI * 2)) + .19f;
                }
                out.put(name, m);
            }
        } catch (IOException e) { throw new UncheckedIOException("Star Armory: a model is missing: " + l.id, e); }
        return out;
    }
    private static final Map<Line, ResourceLocation[]> SKINS = new EnumMap<>(Line.class);
    private static ResourceLocation skin(Line l, boolean light) { return SKINS.computeIfAbsent(l, k -> new ResourceLocation[]{StarArmory.rl("textures/gear/" + k.id + ".png"), StarArmory.rl("textures/gear/" + k.id + "_glow.png")})[light ? 1 : 0]; }
    static VertexConsumer pixels(MultiBufferSource b, Line l, boolean foil) { return ItemRenderer.getFoilBufferDirect(b, RenderType.entityCutoutNoCull(skin(l, false)), true, foil); }
    static VertexConsumer light(MultiBufferSource b, Line l) { return b.getBuffer(RenderType.eyes(skin(l, true))); }
    /** seconds that start over every hour, so that nothing gets coarse in a long game */
    static float clock() { return net.minecraft.Util.getMillis() % 3_600_000L / 1000f; }

    /** draws the quads of one bone (or all: -1) with the pose as it is; (x, y, z) of the model comes to lie at the pose's middle */
    static void draw(Mesh m, int bone, boolean lit, PoseStack p, VertexConsumer v, int light, int overlay, float x, float y, float z) {
        PoseStack.Pose e = p.last(); float t = clock(); int f = (int) (t * 4) % FRAMES; float run = t * .05f;
        for (Quad q : m.quads) {
            if (bone >= 0 && q.bone != bone || lit && (q.flags & LIT) == 0) continue;
            float u0 = q.u0, v0 = q.v0, u1 = q.u1, v1 = q.v1; if ((q.flags & HOLE) != 0) { float du = Math.abs(u1 - u0) * (f % 8), dv = (v1 - v0) * (f / 8); u0 += du; u1 += du; v0 += dv; v1 += dv; }
            boolean rain = lit && (q.flags & RAIN) != 0;
            // the game draws light from one side only; what turns freely gets it on the other side too
            for (int n = 0; n < (lit && q.both ? 8 : 4); n++) { int k = n < 4 ? n : 7 - n; v.addVertex(e, (q.p[k * 3] - x) / 16, (q.p[k * 3 + 1] - y) / 16, (q.p[k * 3 + 2] - z) / 16).setColor(rain ? HUES[(int) ((q.hue[k] + run) * 256) & 255] : 0xFFFFFFFF)
                    .setUv(k < 2 ? u0 : u1, k == 0 || k == 3 ? v0 : v1).setOverlay(overlay).setLight(lit ? LightTexture.FULL_BRIGHT : light).setNormal(e, q.nx, q.ny, q.nz); }
        }
    }
    private Gear3D() { }
}
