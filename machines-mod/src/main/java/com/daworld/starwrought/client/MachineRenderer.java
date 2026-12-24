package com.daworld.starwrought.client;

import com.daworld.starwrought.Starwrought;
import com.daworld.starwrought.machine.*;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.AABB;

/** The moving half of the machines: turning spell circles, floating runes and crystals, the drill, what grows in the dome, and the building hologram. */
public final class MachineRenderer<T extends MachineBE> implements BlockEntityRenderer<T> {
    interface Art<T> { void draw(T m, Pen pen, float time, boolean on); }
    private final Art<T> art;
    MachineRenderer(Art<T> art) { this.art = art; }

    static ResourceLocation fx(String n) { return Starwrought.rl("textures/fx/" + n + ".png"); }
    static final ResourceLocation SIGIL = fx("sigil"), CRYSTAL = fx("crystal"), STEEL = fx("steel"), TRIM = fx("trim"), STAR = fx("star"), PORT = fx("port"), GLOW = fx("glow");
    private static ResourceLocation[] tiers(String n) { return new ResourceLocation[]{null, fx(n), fx(n + "2"), fx(n + "3")}; }
    /** the same picture in each stage's colours; the first is for stage 1 */
    static final ResourceLocation[] SIGILS = tiers("sigil"), CRYSTALS = tiers("crystal"), TRIMS = tiers("trim"), GLOWS = tiers("glow"), CASES = tiers("case"), COILS = tiers("coil");
    static final ResourceLocation MOLTEN = fx("molten"), SOUL = fx("soul"), PORTAL = fx("portal"), VOID = fx("void"), GRID = fx("grid"), LUMP = fx("lump"), WHITE = fx("white"), WAVE = fx("wave"), DISC = fx("disc");
    static final ResourceLocation[][] RUNES = {null, new ResourceLocation[6], new ResourceLocation[6], new ResourceLocation[6]};
    static { for (int t = 1; t < 4; t++) for (int i = 0; i < 6; i++) RUNES[t][i] = fx((t == 1 ? "rune" : "rune" + t + "_") + i); }
    static final ResourceLocation[] RUNE = {fx("rune0"), fx("rune1"), fx("rune2"), fx("rune3"), fx("rune4"), fx("rune5")};

    /** draws in sixteenths of a block, with the machine's front towards +z and 0,0,0 at its lower back left corner */
    static final class Pen {
        final PoseStack p; final MultiBufferSource b; int light, tier = 1;
        Pen(PoseStack p, MultiBufferSource b, int light) { this.p = p; this.b = b; this.light = light; }
        void at(float x, float y, float z, Runnable r) { p.pushPose(); p.translate(x / 16, y / 16, z / 16); r.run(); p.popPose(); }
        private void quad(VertexConsumer v, float[][] c, float nx, float ny, float nz, int l, int argb) {
            var m = p.last(); float[][] uv = {{0, 0}, {1, 0}, {1, 1}, {0, 1}};
            for (int i = 0; i < 4; i++) v.addVertex(m, c[i][0] / 16, c[i][1] / 16, c[i][2] / 16).setColor(argb).setUv(uv[i][0], uv[i][1]).setOverlay(OverlayTexture.NO_OVERLAY).setLight(l).setNormal(m, nx, ny, nz);
        }
        /** a box around the current point */
        void box(ResourceLocation tex, float w, float h, float d, boolean glow) {
            if (glow) { lit(tex, w / 2, h / 2, d / 2); return; }
            VertexConsumer v = b.getBuffer(RenderType.entityCutoutNoCull(tex)); int l = glow ? LightTexture.FULL_BRIGHT : light;
            float x = w / 2, y = h / 2, z = d / 2;
            quad(v, new float[][]{{-x, y, z}, {x, y, z}, {x, -y, z}, {-x, -y, z}}, 0, glow ? 1 : 0, glow ? 0 : 1, l, -1);
            quad(v, new float[][]{{x, y, -z}, {-x, y, -z}, {-x, -y, -z}, {x, -y, -z}}, 0, glow ? 1 : 0, glow ? 0 : -1, l, -1);
            quad(v, new float[][]{{x, y, z}, {x, y, -z}, {x, -y, -z}, {x, -y, z}}, glow ? 0 : 1, glow ? 1 : 0, 0, l, -1);
            quad(v, new float[][]{{-x, y, -z}, {-x, y, z}, {-x, -y, z}, {-x, -y, -z}}, glow ? 0 : -1, glow ? 1 : 0, 0, l, -1);
            quad(v, new float[][]{{-x, y, -z}, {x, y, -z}, {x, y, z}, {-x, y, z}}, 0, 1, 0, l, -1);
            quad(v, new float[][]{{-x, -y, z}, {x, -y, z}, {x, -y, -z}, {-x, -y, -z}}, 0, glow ? 1 : -1, 0, l, -1);
        }
        /** a box that shines: no shading, the same from every side whichever way it's turned */
        private void lit(ResourceLocation tex, float x, float y, float z) { lit(tex, x, y, z, -1); }
        private void lit(ResourceLocation tex, float x, float y, float z, int c) {
            VertexConsumer v = b.getBuffer(RenderType.beaconBeam(tex, c >>> 24 < 255)); int l = LightTexture.FULL_BRIGHT;
            quad(v, new float[][]{{-x, -y, z}, {x, -y, z}, {x, y, z}, {-x, y, z}}, 0, 1, 0, l, c); quad(v, new float[][]{{x, -y, -z}, {-x, -y, -z}, {-x, y, -z}, {x, y, -z}}, 0, 1, 0, l, c);
            quad(v, new float[][]{{x, -y, z}, {x, -y, -z}, {x, y, -z}, {x, y, z}}, 0, 1, 0, l, c); quad(v, new float[][]{{-x, -y, -z}, {-x, -y, z}, {-x, y, z}, {-x, y, -z}}, 0, 1, 0, l, c);
            quad(v, new float[][]{{-x, y, z}, {x, y, z}, {x, y, -z}, {-x, y, -z}}, 0, 1, 0, l, c); quad(v, new float[][]{{-x, -y, -z}, {x, -y, -z}, {x, -y, z}, {-x, -y, z}}, 0, 1, 0, l, c == -1 ? 0xFFD8D8D8 : c);
        }
        /** something round that shines in a colour, see-through if that has alpha */
        void shine(ResourceLocation tex, float x, float y, float z, float s, int cubes, float turn, int argb) {
            for (int i = 0; i < cubes; i++) { int k = i; at(x, y, z, () -> { p.mulPose(Axis.YP.rotationDegrees(turn + k * 31)); p.mulPose(Axis.XP.rotationDegrees(turn * .7f + k * 47)); p.mulPose(Axis.ZP.rotationDegrees(k * 29)); lit(tex, s / 2, s / 2, s / 2, argb); }); }
        }
        /** a ray along x */
        void beam(float len, float w, int argb) { lit(WHITE, len / 2, w / 2, w / 2, argb); }
        /** a ring of light, lying flat */
        void shock(float x, float y, float z, float r, float turn, int hue, float a) {
            at(x, y, z, () -> { p.mulPose(Axis.YP.rotationDegrees(turn)); VertexConsumer v = b.getBuffer(RenderType.beaconBeam(WAVE, true)); int c = (int) (Mth.clamp(a, 0, 1) * 255) << 24 | hue & 0xFFFFFF;
                quad(v, new float[][]{{-r, 0, -r}, {r, 0, -r}, {r, 0, r}, {-r, 0, r}}, 0, 1, 0, LightTexture.FULL_BRIGHT, c); quad(v, new float[][]{{-r, 0, r}, {r, 0, r}, {r, 0, -r}, {-r, 0, -r}}, 0, 1, 0, LightTexture.FULL_BRIGHT, c); });
        }
        /** a coloured plate on the base, showing what a side is set to */
        void port(Port.Side s, int color) {
            at(8, 1.6f, 8, () -> { p.mulPose(Axis.YP.rotationDegrees(switch (s) { case BACK -> 180; case LEFT -> -90; case RIGHT -> 90; default -> 0; }));
                quad(b.getBuffer(RenderType.entityCutoutNoCull(PORT)), new float[][]{{-2, 1.5f, 8.1f}, {2, 1.5f, 8.1f}, {2, -1.5f, 8.1f}, {-2, -1.5f, 8.1f}}, 0, 1, 0, LightTexture.FULL_BRIGHT, color); });
        }
        /** a spell circle lying flat */
        void sigil(float x, float y, float z, float r, float turn, float a) {
            at(x, y, z, () -> { p.mulPose(Axis.YP.rotationDegrees(turn)); quad(b.getBuffer(RenderType.entityTranslucentEmissive(SIGILS[tier])), new float[][]{{-r, 0, -r}, {r, 0, -r}, {r, 0, r}, {-r, 0, r}}, 0, 1, 0, LightTexture.FULL_BRIGHT, (int) (a * 255) << 24 | 0xFFFFFF); });
        }
        /** runes in a ring, facing out */
        void runes(float x, float y, float z, float r, int n, float s, float turn, float a) {
            for (int i = 0; i < n; i++) {
                int k = i; float ang = turn + i * 360f / n;
                at(x, y + Mth.sin((turn * 3 + i * 70) * Mth.DEG_TO_RAD) * s * .25f, z, () -> {
                    p.mulPose(Axis.YP.rotationDegrees(ang)); p.translate(0, 0, r / 16);
                    quad(b.getBuffer(RenderType.entityTranslucentEmissive(RUNES[tier][k % 6])), new float[][]{{-s / 2, s / 2, 0}, {s / 2, s / 2, 0}, {s / 2, -s / 2, 0}, {-s / 2, -s / 2, 0}}, 0, 1, 0, LightTexture.FULL_BRIGHT, (int) (a * 255) << 24 | 0xFFFFFF);
                });
            }
        }
        void crystal(float x, float y, float z, float s, float time) {
            at(x, y + Mth.sin(time * .08f) * s * .3f, z, () -> { p.mulPose(Axis.YP.rotationDegrees(time * 2)); box(CRYSTALS[tier], s, 2 * s, s, true); box(CRYSTALS[tier], s * .62f, 3 * s, s * .62f, true); });
        }
        /** blocks in a ring, lying flat or (upright) facing the front; every fourth one glows */
        void ring(ResourceLocation tex, ResourceLocation alt, boolean upright, float x, float y, float z, float r, int n, float w, float h, float d, float turn) {
            for (int i = 0; i < n; i++) { int k = i; at(x, y, z, () -> {
                p.mulPose((upright ? Axis.ZP : Axis.YP).rotationDegrees(turn + k * 360f / n)); p.translate(r / 16, 0, 0);
                boolean a = alt != null && k % 4 == 0; box(a ? alt : tex, w, h, d, a || tex == GLOWS[tier]);
            }); }
        }
        /** a glowing picture, lying flat or upright, seen from both sides */
        void sheet(ResourceLocation tex, boolean upright, float x, float y, float z, float r, float turn, float a) {
            at(x, y, z, () -> { if (upright) p.mulPose(Axis.XP.rotationDegrees(90)); p.mulPose(Axis.YP.rotationDegrees(turn));
                VertexConsumer v = b.getBuffer(RenderType.beaconBeam(tex, true)); int c = (int) (a * 255) << 24 | 0xFFFFFF;
                quad(v, new float[][]{{-r, 0, -r}, {r, 0, -r}, {r, 0, r}, {-r, 0, r}}, 0, 1, 0, LightTexture.FULL_BRIGHT, c); quad(v, new float[][]{{-r, 0, r}, {r, 0, r}, {r, 0, -r}, {-r, 0, -r}}, 0, 1, 0, LightTexture.FULL_BRIGHT, c); });
        }
        /** something round, out of a few turned cubes */
        void ball(ResourceLocation tex, float x, float y, float z, float s, int cubes, float turn, boolean glow) {
            for (int i = 0; i < cubes; i++) { int k = i; at(x, y, z, () -> { p.mulPose(Axis.YP.rotationDegrees(turn + k * 31)); p.mulPose(Axis.XP.rotationDegrees(turn * .7f + k * 47)); p.mulPose(Axis.ZP.rotationDegrees(k * 29)); box(tex, s, s, s, glow); }); }
        }
        void block(BlockState s, float x, float y, float z, float size, int l) {
            at(x, y, z, () -> { float k = size / 16; p.scale(k, k, k); p.translate(-.5f, 0, -.5f); Minecraft.getInstance().getBlockRenderer().renderSingleBlock(s, p, b, l, OverlayTexture.NO_OVERLAY); });
        }
    }

    @Override public void render(T m, float pt, PoseStack p, MultiBufferSource b, int light, int overlay) {
        if (m.getLevel() == null) return;
        float time = (m.getLevel().getGameTime() % 72000) + pt;
        if (m instanceof MultiBE multi) {
            if (!whole(multi)) { if (m.getLevel().getGameTime() < multi.showUntil) hologram(multi, p, b, time); return; }
            light = LevelRenderer.getLightColor(m.getLevel(), m.getBlockPos().above(2));
        }
        p.pushPose();
        p.translate(.5, 0, .5);
        p.mulPose(Axis.YP.rotationDegrees(-m.getBlockState().getValue(MachineBlock.FACING).toYRot()));
        p.translate(-.5, 0, -.5);
        if (!(m instanceof MultiBE)) for (Port.Side s : Port.Side.values()) if (s.ordinal() < 4 && m.side(s) != Port.ANY) new Pen(p, b, light).port(s, m.side(s).color);
        art.draw(m, new Pen(p, b, light), time, m.getBlockState().getValue(MachineBlock.LIT));
        p.popPose();
    }
    /** checks the shape a few times a second, not every frame */
    private static final java.util.WeakHashMap<MultiBE, long[]> SEEN = new java.util.WeakHashMap<>();
    static boolean whole(MultiBE m) {
        long now = m.getLevel().getGameTime(); long[] s = SEEN.computeIfAbsent(m, k -> new long[]{-100, 0});
        if (now - s[0] >= 10 || now < s[0]) { s[0] = now; s[1] = m.missing().isEmpty() ? 1 : 0; }
        return s[1] == 1;
    }
    static void hologram(MultiBE m, PoseStack p, MultiBufferSource b, float time) {
        Pen pen = new Pen(p, b, LightTexture.FULL_BRIGHT); float s = 8 + Mth.sin(time * .15f) * .8f; BlockPos o = m.getBlockPos();
        for (MultiBE.Part q : m.missing()) {
            BlockPos d = q.pos().subtract(o);
            if (q.block() == Blocks.AIR) pen.at(d.getX() * 16 + 8, d.getY() * 16 + 8, d.getZ() * 16 + 8, () -> pen.box(GLOW, 3, 3, 3, true));
            else pen.block(q.block().defaultBlockState(), d.getX() * 16 + 8, d.getY() * 16 + 8 - s / 2, d.getZ() * 16 + 8, s, LightTexture.FULL_BRIGHT);
        }
    }

    // ---- each machine
    static void art(MachineBE m, Pen n, float t) {
        switch (m) { case SieveBE s -> sieve(s, n, t, true); case KilnBE k -> kiln(k, n, t, true); case DrillBE d -> drill(d, n, t, true); case DomeBE d -> dome(d, n, t, true);
            case CellBE c -> cell(c, n, t, true); case FuserBE f -> fuser(f, n, t, true); case SalvageBE s -> salvage(s, n, t, true); case FoundryBE f -> foundry(f, n, t, true); case CollectorBE c -> collector(c, n, t, true);
            case PressBE r -> press(r, n, t, true); case LanternBE l -> lantern(l, n, t, true); case RiftBE r -> rift(r, n, t, true); case ForgeBE f -> forge(f, n, t, true); case ReactorBE r -> reactor(r, n, t, true); default -> { } }
    }
    static void sieve(SieveBE m, Pen n, float t, boolean on) {
        n.sigil(8, 13.7f, 8, 5.2f, on ? t * 3 : 0, on ? .95f : .35f);
        float[][] at = {{4.6f, 5.4f}, {10.6f, 4.8f}, {7.4f, 10}, {11.6f, 10.8f}};
        BlockState st = Block.byItem(m.items.getStackInSlot(0).getItem()).defaultBlockState();
        for (int i = 0; i < 4; i++) {
            float hop = on ? Math.abs(Mth.sin(t * .35f + i * 1.7f)) * 2.4f : 0;
            if (i % 2 == 0) { if (!st.isAir()) n.block(st, at[i][0], 13.5f + hop, at[i][1], 2.6f, n.light); }
            else if (on) n.at(at[i][0], 14.4f + hop, at[i][1], () -> { n.p.mulPose(Axis.YP.rotationDegrees(t * 6)); n.box(STAR, 1.3f, 1.3f, 1.3f, true); });
        }
    }
    static void kiln(KilnBE m, Pen n, float t, boolean on) {
        n.sigil(8, 14.5f, 8, 3.9f, on ? t * 2 : t * .4f, on ? 1 : .5f);
        n.crystal(8, 18.5f, 8, 1.7f, on ? t : t * .4f);
        if (on) n.runes(8, 17.5f, 8, 5.5f, 6, 2.2f, t * 3, .9f);
    }
    /** the drill's middle is one block behind its front */
    static void drill(DrillBE m, Pen n, float t, boolean on) {
        float spin = on ? t * 14 : 0, dip = on ? Mth.sin(t * .12f) * 1.5f : 0; float cz = -8;
        n.sigil(8, 16.4f, cz, 21, on ? -t * 2 : 0, on ? .95f : .4f);
        n.at(8, dip, cz, () -> {
            n.p.mulPose(Axis.YP.rotationDegrees(spin));
            n.at(0, 34, 0, () -> n.box(STEEL, 6, 30, 6, false));
            for (int i = 0; i < 8; i++) { int k = i; n.at(0, 19 - i * 2.2f, 0, () -> { n.p.mulPose(Axis.YP.rotationDegrees(k * 24)); float w = 14 - k * 1.65f; n.box(k % 2 == 0 ? TRIM : STEEL, w, 2.2f, w, false); }); }
        });
        n.runes(8, 36, cz, 13, 8, 6, on ? t * 2 : t * .3f, on ? 1 : .4f);
        n.crystal(8, 103, cz, 3.2f, on ? t : t * .3f);
    }
    static void dome(DomeBE m, Pen n, float t, boolean on) {
        float cz = -24;
        n.sigil(8, 17.2f, cz, 23, on ? t : 0, on ? .7f : .25f);
        n.runes(8, 58, cz, 34, 10, 6, on ? t : t * .3f, on ? .95f : .4f);
        n.crystal(8, 90, cz, 3, on ? t : t * .3f);
        float grow = on ? (t % 200) / 200f : .5f;
        for (int bed = 0; bed < 4; bed++) {
            Block pl = m.plant(bed);
            if (pl == Blocks.AIR) continue;
            for (int k = 0; k < 9; k++) {
                if (k % 4 != bed && !(k == 8 && bed == 0)) continue;
                n.block(age(pl, grow), 8 + (k % 3 - 1) * 16, 16, cz + (k / 3 - 1) * 16, pl instanceof CropBlock ? 16 : 6 + 9 * grow, n.light);
            }
        }
    }
    // ---- mid
    static void cell(CellBE m, Pen n, float t, boolean on) {
        n.tier = 2; float full = m.getLevel() != null && m.getBlockPos().equals(BlockPos.ZERO) && on ? .8f : m.energy.getEnergyStored() / (float) CellBE.CAP;
        n.sigil(8, 15.6f, 8, 6.5f, on ? t : 0, on ? .9f : .35f); n.crystal(8, 19.2f, 8, 1.5f, on ? t : t * .3f);
        if (full > .01f) { float h = Math.max(.5f, 8.8f * full); n.at(8, 4.5f + h / 2, 8, () -> n.box(GLOWS[2], 7.6f, h, 7.6f, true)); }
        if (on) n.runes(8, 9.2f, 8, 7.4f, 8, 2.4f, t * 1.5f, .85f);
    }
    static void item(Pen n, net.minecraft.world.item.ItemStack s, float x, float y, float z, float size, float turn) {
        if (s.isEmpty()) return;
        n.at(x, y, z, () -> { n.p.mulPose(Axis.YP.rotationDegrees(turn)); float k = size / 16; n.p.scale(k, k, k); Minecraft mc = Minecraft.getInstance(); mc.getItemRenderer().renderStatic(s, net.minecraft.world.item.ItemDisplayContext.FIXED, n.light, OverlayTexture.NO_OVERLAY, n.p, n.b, mc.level, 0); });
    }
    static void fuser(FuserBE m, Pen n, float t, boolean on) {
        n.tier = 2; n.sigil(8, 15.3f, 8, 7.4f, on ? t * 2 : 0, on ? .95f : .35f); n.crystal(8, 19, 8, 1.5f, on ? t : t * .3f);
        if (on) { n.at(8, 8, 8, () -> n.box(MOLTEN, 10.5f, 1.6f, 10.5f, true)); n.ball(STAR, 8, 10.6f, 8, 2 + Mth.sin(t * .3f) * .3f, 2, t * 5, true); }
        for (int i = 0; i < m.ins; i++) { float a = t * (on ? 4 : .6f) + i * 120; item(n, m.items.getStackInSlot(i), 8 + Mth.cos(a * Mth.DEG_TO_RAD) * 3.6f, 10.4f, 8 + Mth.sin(a * Mth.DEG_TO_RAD) * 3.6f, 3.4f, a * 2); }
    }
    static void salvage(SalvageBE m, Pen n, float t, boolean on) {
        n.tier = 2; float cz = -8, spin = on ? t : t * .15f, lift = Mth.sin(t * .05f) * 1.5f;
        n.sigil(8, 17.2f, cz, 23, on ? spin : 0, on ? .95f : .4f);
        n.at(8, 36, cz, () -> n.box(TRIMS[2], 17, 4, 17, false));
        n.ring(TRIMS[2], GLOWS[2], false, 8, 46 + lift, cz, 26, 40, 3, 3, 4.2f, spin); n.ring(CASES[2], GLOWS[2], false, 8, 68 - lift, cz, 17, 28, 3, 2, 3.8f, -spin * 1.6f);
        n.runes(8, 34, cz, 19, 8, 6, on ? t * 1.5f : t * .3f, on ? .95f : .4f); n.ball(GLOWS[2], 8, 84, cz, 5, 2, t * 2, true); n.crystal(8, 98, cz, 2.6f, t);
        if (on) for (int i = 0; i < 5; i++) {                               // what it's pulling in
            float a = t * 2.4f + i * 72, q = 34 - (t * .35f + i * 6.4f) % 32; var s = m.items.getStackInSlot(m.ins + i); if (s.isEmpty()) s = new net.minecraft.world.item.ItemStack(switch (i) { case 0 -> net.minecraft.world.item.Items.BONE; case 1 -> net.minecraft.world.item.Items.IRON_INGOT; case 2 -> net.minecraft.world.item.Items.GUNPOWDER; case 3 -> net.minecraft.world.item.Items.STRING; default -> net.minecraft.world.item.Items.ENDER_PEARL; });
            item(n, s, 8 + Mth.cos(a * Mth.DEG_TO_RAD) * q, 24 + (34 - q) * 1.2f, cz + Mth.sin(a * Mth.DEG_TO_RAD) * q, 7, a * 2);
        }
    }
    static void foundry(FoundryBE m, Pen n, float t, boolean on) {
        n.tier = 2; float cz = -24, beat = on ? 1 + Mth.sin(t * .15f) * .04f : .8f;
        n.at(8, 24, cz, () -> n.box(CASES[2], 47, 15, 47, false)); n.at(8, 31.6f, cz, () -> n.box(on ? MOLTEN : CASES[2], 47, 1, 47, on));
        for (int i = 0; i < 4; i++) { int k = i; n.at(8, 33.4f, cz, () -> { n.p.mulPose(Axis.YP.rotationDegrees(k * 90)); n.at(0, 0, 32, () -> n.box(TRIMS[2], 47, 2.6f, 15, false)); }); }
        n.sigil(8, 33, cz, 20, on ? -t : 0, on ? .8f : .3f);
        n.ball(STAR, 8, 50, cz, 19 * beat, 3, on ? t : t * .2f, true);
        n.ring(TRIMS[2], GLOWS[2], false, 8, 50, cz, 24, 36, 3, 3, 4.4f, on ? t * 1.2f : t * .2f); n.runes(8, 68, cz, 25, 9, 7, on ? -t : -t * .2f, on ? .95f : .4f);
    }
    // ---- late
    static void collector(CollectorBE m, Pen n, float t, boolean on) {
        n.tier = 3; n.sigil(8, 6.3f, 8, 7, on ? -t * 2 : 0, on ? .95f : .35f);
        n.ball(VOID, 8, 10.6f, 8, 4.2f + (on ? Mth.sin(t * .1f) * .3f : 0), 3, on ? t * 2 : t * .3f, false);
        n.ring(GLOWS[3], STAR, false, 8, 10.6f, 8, 5.6f, 18, .7f, .7f, 1.5f, on ? t * 5 : t * .5f); n.runes(8, 10, 8, 8.4f, 7, 2.2f, on ? t * 2 : t * .3f, on ? .9f : .35f);
    }
    /**
     * Its middle is three blocks behind its front. One blow of the ram: what goes in flies up from the hatches and spirals into the middle, the ram winds up, trembles, and crushes it all into one glowing lump.
     * The lump grows and heats up as the press fills. When it's enough, one last blow makes it collapse, and it bursts: the singularity is thrown out over the front and drops into the controller.
     */
    static void press(PressBE m, Pen n, float t, boolean on) {
        n.tier = 3; float cz = -40, by, c = on ? t % PressBE.BLOW / PressBE.BLOW : 0, b = m.burstAge(t - Mth.floor(t)); boolean pop = b < PressBE.LAST, shut = b < PressBE.POP; float e = b - PressBE.POP, hit = PressBE.HIT;
        // how far down the ram is: 0 up, 1 on the plate, a little below 0 when it winds up
        float down = !on ? 0 : c < hit - .16f ? 0 : c < hit - .04f ? -.1f * ease((c - hit + .16f) / .12f) : c < hit ? Mth.lerp(sq((c - hit + .04f) / .04f), -.1f, 1) : c < hit + .1f ? 1 : 1 - ease((c - hit - .1f) / (.9f - hit)), shake = on && c > hit - .16f && c < hit ? .5f : 0;
        if (pop) { float back = Mth.clamp((b - 45) / 15, 0, 1); down = b < 0 ? 0 : b < 5 ? -.1f * ease(b / 5) : b < 8 ? Mth.lerp(sq((b - 5) / 3), -.1f, 1) : shut ? 1 : e < 3 ? Mth.lerp(e / 3, 1, -.12f) : Mth.lerp(back, -.12f * Mth.cos((e - 3) * .5f) * (float) Math.exp(-(e - 3) * .12f), down); shake = shut && b > 8 ? .9f : b > 0 && b < 5 ? .4f : e >= 0 && e < 8 ? .8f * (1 - e / 8) : 0; }
        float press = Math.max(0, down), ram = 71 - down * 27, sx = shake * Mth.sin(t * 7.3f), sz = shake * Mth.sin(t * 9.1f + 1); by = 46 - press * 8;
        var most = m.most(); boolean scene = m.getLevel() == null || on && m.show().isEmpty() && m.shownDrops() == 0; float full = scene && m.empty() ? .6f : m.fullness(); if (shut) { full = Mth.lerp(ease((b + 8) / 14), full, 1); most = m.burstKind(); }
        int hue = most == null ? 0xBA68FF : most.color;
        n.sigil(8, 16.4f, cz, 37, on ? t : 0, on ? .95f : .4f); n.sigil(8, 32.4f, cz, 22 + press * 3, on ? -t * 2 : 0, on ? 1 : .5f);
        for (int i = 0; i < 4; i++) { int k = i; n.at(8, 0, cz, () -> { n.p.mulPose(Axis.YP.rotationDegrees(45 + k * 90));
            n.at(26, 56, 0, () -> n.box(STEEL, 3.4f, 48, 3.4f, false)); n.at(26, 33.5f, 0, () -> n.box(TRIMS[3], 6.4f, 3, 6.4f, false)); n.at(44, 77, 0, () -> n.box(TRIMS[3], 46, 6, 5, false)); }); }
        n.at(8 + sx, (ram + 80) / 2, cz + sz, () -> n.box(STEEL, 12, 80 - ram, 12, false)); n.at(8, 77.5f, cz, () -> n.box(TRIMS[3], 20, 5, 20, false));
        n.at(8 + sx, ram, cz + sz, () -> { n.box(CASES[3], 46, 5, 46, false); n.at(0, -3.4f, 0, () -> n.box(TRIMS[3], 30, 2, 30, false)); n.at(0, -4.8f, 0, () -> n.box(GLOWS[3], 22, 1, 22, true)); });
        // the lump: dark at first, then the colour of what there is most of, white hot right after a blow and when it collapses
        float since = on && c >= hit ? (c - hit) / (1 - hit) : on ? 1 : 1, hot = shut && b >= 0 ? Mth.clamp(b / 10, .4f, 1) : 1 - since, size = 5 + 11 * (float) Math.cbrt(full), shrink = shut && b > 8 ? Math.max(.12f, 1 - (b - 8) / 6) : pop && !shut ? Mth.clamp((e - 20) / 20, 0, 1) : 1;
        int glow = mix(mix(0x3A2A54, hue, .25f + full * .75f), 0xFFFFFF, hot * .85f); float s = size * shrink;
        if ((full > 0 || on || shut) && s > .1f) n.at(8, by, cz, () -> {
            n.p.scale(1 + press * .55f, 1 - press * .62f, 1 + press * .55f); n.shine(LUMP, 0, 0, 0, s, 4, t * (on ? 2.5f : .5f), 0xFF000000 | glow); if (hot > .3f) n.shine(WHITE, 0, 0, 0, s * 1.02f, 4, t * (on ? 2.5f : .5f), (int) ((hot - .3f) * 300) << 24 | glow); n.shine(WHITE, 0, 0, 0, s * (1.22f + .05f * Mth.sin(t * .4f)), 3, -t, (int) (40 + hot * 80) << 24 | glow);
        });
        if (full > .5f && !pop || shut) n.at(8, by, cz, () -> { n.p.mulPose(Axis.ZP.rotationDegrees(14)); float a = shut ? 1 : (m.fullness() - .5f) * 2; n.sheet(DISC, false, 0, 0, 0, (14 + a * 14) * (.3f + .7f * shrink), t * (2 + a * 6), a); });
        if (on && !pop) {
            var in = scene ? DEMO : m.show(); int drops = scene ? 3 : m.shownDrops(), k = 0, all = in.size() + Integer.bitCount(drops), turns = Math.max(1, 9 / Math.max(1, all));
            for (int r = 0; r < turns; r++) { for (var i : in) fly(n, i, 0, c, t, k++, all * turns, cz, by, press); if ((drops & 1) != 0) fly(n, null, com.daworld.starwrought.singularity.Kind.TIDAL.color, c, t, k++, all * turns, cz, by, press); if ((drops & 2) != 0) fly(n, null, com.daworld.starwrought.singularity.Kind.LIGHT.color, c, t, k++, all * turns, cz, by, press); }
            float f = (c - hit) * PressBE.BLOW;
            if (f >= 0 && f < 16) { n.shock(8, 34, cz, 14 + f * 4.4f, t * 3, hue, 1 - f / 16); sparks(n, 8, 36, cz, f, 14, 2.9f, 2.4f, 1.7f, mix(hue, 0xFFFFFF, .5f), 1 - f / 16); }
        }
        if (pop) burst(m, n, t, b, e, cz, by);
        for (var k : com.daworld.starwrought.singularity.Kind.ALL) { float a = (t * (on ? 2.2f : .4f) + k.ordinal() * 72) * Mth.DEG_TO_RAD, q = shut && b > 8 ? 38 - (b - 8) * 1.2f : e >= 0 && e < 12 ? 31 + 7 * ease(e / 12) + 9 * Mth.sin(e / 12 * Mth.PI) : 38; item(n, KIND[k.ordinal()], 8 + q * Mth.cos(a), 58 + Mth.sin(t * .07f + k.ordinal() * 1.3f) * 3, cz + q * Mth.sin(a), k == most ? 17 : 11, t * 2); }
        n.runes(8, 88, cz, 40, 12, 7, on ? -t : -t * .2f, on ? .95f : .4f); for (int i = 0; i < 4; i++) n.crystal(8 + (i % 2 == 0 ? -16 : 16), 102, cz + (i < 2 ? -16 : 16), 1.8f, on ? t + i * 9 : t * .3f + i * 9);
    }
    /** one of the things on their way in: out of the floor's edge, up and around, and into the middle, where the ram flattens it */
    private static void fly(Pen n, net.minecraft.world.item.ItemStack s, int hue, float c, float t, int i, int all, float cz, float by, float press) {
        float u = Mth.clamp((c - i * .22f / all) / .42f, 0, 1), gone = Mth.clamp((c - PressBE.HIT - .02f) / .05f, 0, 1); if (u <= 0 || gone >= 1) return;
        float k = u * u * (3 - 2 * u), a = (i * 360f / all + k * 250 + t * 1.5f) * Mth.DEG_TO_RAD, q = Mth.lerp(k, 48, 11 + i % 3 * 2) * (1 + press * .5f), y = Mth.lerp(k, 18, by + (i % 5 - 2) * 2.4f * (1 - press)) + 22 * Mth.sin(u * Mth.PI), z = Math.min(1, u * 6) * Mth.lerp(k, 20, 15) * (1 - gone);
        n.at(8 + q * Mth.cos(a), y, cz + q * Mth.sin(a), () -> { n.p.scale(1 + press * .4f, 1 - press * .8f, 1 + press * .4f); if (s != null) item(n, s, 0, 0, 0, z, t * 9 + i * 50); else n.shine(WHITE, 0, 0, 0, z * .42f, 3, t * 8 + i * 40, 0xFF000000 | hue); });
    }
    /** the last blow: everything is drawn in, then thrown out */
    private static void burst(PressBE m, Pen n, float t, float b, float e, float cz, float by) {
        int hue = m.burstKind().color, pale = mix(hue, 0xFFFFFF, .6f), step = m.burstStep();
        if (b < 8 && m.folds() && step > 0) { var one = new net.minecraft.world.item.ItemStack(com.daworld.starwrought.Reg.KINDS.get(m.burstKind()).get(step - 1).get()); float u = Mth.clamp((b + 20) / 22, 0, 1), k = u * u;
            for (int i = 0; i < 5; i++) { float a = (i * 72 + k * 420) * Mth.DEG_TO_RAD, q = Mth.lerp(k, 44, 5); item(n, one, 8 + q * Mth.cos(a), Mth.lerp(k, 24, by) + 16 * Mth.sin(u * Mth.PI), cz + q * Mth.sin(a), 16 * Math.min(1, u * 5) * (b > 6 ? (8 - b) / 2 : 1), t * 8); } }
        if (b >= 0 && e < 0) for (int i = 0; i < 3; i++) { float u = (b / PressBE.POP * 2 + i / 3f) % 1; n.shock(8, by, cz, 58 * (1 - u) + 4, -t * 6, hue, u); }          // drawn in
        if (e < 0) return;
        if (e < 7) { float a = 1 - e / 7; n.shine(WHITE, 8, 46, cz, 8 + e * 6, 4, t * 4, (int) (a * 235) << 24 | mix(0xFFFFFF, hue, e / 9)); n.shine(WHITE, 8, 46, cz, 11 + e * 6, 6, -t * 3, (int) (a * 60) << 24 | hue); }
        if (e < 16) { float a = 1 - e / 16; n.shock(8, 34, cz, 10 + e * 7, t * 3, pale, a); for (int i = 0; i < 2; i++) { int k = i; n.at(8, 46, cz, () -> { n.p.mulPose(Axis.ZP.rotationDegrees(k == 0 ? 38 : -38)); n.shock(0, 0, 0, 8 + e * 5.4f, -t * 4, hue, a * .85f); }); } }
        if (e < 11) for (int i = 0; i < 12; i++) { int k = i; float a = 1 - e / 11; n.at(8, 46, cz, () -> { n.p.mulPose(Axis.YP.rotationDegrees(k * 30 + e * 2)); n.p.mulPose(Axis.ZP.rotationDegrees((k * 53) % 70 - 28)); n.at(12 + e * 3.4f, 0, 0, () -> n.beam(16 + e * 2, 1.7f * a + .2f, (int) (a * 220) << 24 | pale)); }); }
        if (e < 24) sparks(n, 8, 46, cz, e, 26, 3.1f, 3.4f, 2.6f, pale, 1 - e / 24);
        // the singularity: over the front, a moment in the air, then down into the controller
        if (e < 46) { float z = e < 22 ? 0 : e < 34 ? 1 : 1 - ease((e - 34) / 12); var made = new net.minecraft.world.item.ItemStack(com.daworld.starwrought.Reg.KINDS.get(m.burstKind()).get(step).get());
            for (int i = 6; i >= 0; i--) { float w = e - i * .9f; if (w < 0) continue; float u = Math.min(1, w / 20), fly = 1 - (1 - u) * (1 - u) * .35f - .65f * (1 - u), drop = ease((w - 34) / 12), x = 8, y = Mth.lerp(fly, 46, 40) + 78 * u * (1 - u) + (w > 20 && w < 34 ? Mth.sin((w - 20) * .45f) * 1.5f : 0), at = Mth.lerp(fly, cz, 30); y = Mth.lerp(drop, y, 9); at = Mth.lerp(drop, at, 10); float big = Mth.lerp(Math.min(1, w / 7), 10, 38) * (1 - drop * .9f);
                if (i == 0) { item(n, made, x, y, at, big, t * 11); n.shock(x, y, at, big * .75f, t * 7, hue, .7f * (1 - drop)); }
                else if (w < 24) n.shine(WHITE, x, y, at, big * (.34f - i * .035f), 2, t * 6 + i * 30, (150 - i * 20) << 24 | hue); }
        }
    }
    /** bits thrown out in all directions, falling again */
    private static void sparks(Pen n, float x, float y, float z, float f, int many, float out, float up, float s, int hue, float a) {
        for (int i = 0; i < many; i++) { float g = i * 137.5f * Mth.DEG_TO_RAD, v = .55f + (i * 37 % 10) * .05f, h = y + f * up * (.4f + (i * 53 % 10) * .07f) - f * f * .13f; if (h > 17) n.shine(WHITE, x + Mth.cos(g) * (12 + f * out * v), h, z + Mth.sin(g) * (12 + f * out * v), s * (.4f + a * .6f), 1, f * 23 + i * 40, 0xFF000000 | hue); }
    }
    private static float ease(float u) { u = Mth.clamp(u, 0, 1); return u * u * (3 - 2 * u); }
    private static float sq(float u) { return u * u; }
    /** a colour between two, without alpha */
    private static int mix(int a, int b, float u) { return net.minecraft.util.FastColor.ARGB32.lerp(Mth.clamp(u, 0, 1), 0xFF000000 | a, 0xFF000000 | b) & 0xFFFFFF; }
    /** for JEI and the guide, where nothing is really in it */
    private static final java.util.List<net.minecraft.world.item.ItemStack> DEMO = java.util.stream.Stream.of(Blocks.COBBLESTONE, Blocks.IRON_BLOCK, Blocks.OAK_LOG, Blocks.DIAMOND_BLOCK).map(net.minecraft.world.item.ItemStack::new).toList();
    private static final net.minecraft.world.item.ItemStack[] KIND = java.util.Arrays.stream(com.daworld.starwrought.singularity.Kind.ALL).map(k -> new net.minecraft.world.item.ItemStack(com.daworld.starwrought.Reg.KINDS.get(k).get(0).get())).toArray(net.minecraft.world.item.ItemStack[]::new);
    static void lantern(LanternBE m, Pen n, float t, boolean on) {
        n.tier = 3; float up = Mth.sin(t * .07f) * .5f; n.sigil(8, 4.3f, 8, 4.6f, on ? -t * 4 : -t * .4f, on ? .9f : .35f);
        n.ball(SOUL, 8, 8.4f + up, 8, on ? 3.2f + Mth.sin(t * .6f) * .4f : 2.4f, 3, t * (on ? 6 : 1.2f), true); n.ring(SOUL, null, false, 8, 8.4f + up, 8, 3.7f, 5, .5f, .5f, .5f, -t * (on ? 7 : 1.5f));
    }
    /** the ring stands one block behind the front */
    static void rift(RiftBE m, Pen n, float t, boolean on) {
        n.tier = 3; float cz = -8, cy = 53;
        n.ring(CASES[3], TRIMS[3], true, 8, cy, cz, 33, 30, 7.4f, 7.2f, 12, 0); n.ring(GLOWS[3], null, true, 8, cy, cz, 31.6f, 30, 3, 4.6f, 13.6f, on ? t * .8f : 0);
        n.sheet(PORTAL, true, 8, cy, cz, 30, on ? t * 1.5f : t * .1f, on ? .95f : .25f);
        if (on) { n.sheet(PORTAL, true, 8, cy, cz + 1.5f, 22, -t * 2.6f, .7f); n.sheet(PORTAL, true, 8, cy, cz - 1.5f, 22, -t * 2.6f, .7f); }
        n.ball(VOID, 8, cy, cz, on ? 7 : 3, 3, t * 2, false);
        for (int i = 0; i < 12; i++) { float a = (i * 30 + (on ? t * .5f : 0)) * Mth.DEG_TO_RAD; int k = i; n.at(8 + 42 * Mth.cos(a), cy + 42 * Mth.sin(a), cz, () -> n.quad(n.b.getBuffer(RenderType.entityTranslucentEmissive(RUNES[3][k % 6])), new float[][]{{-3.5f, 3.5f, 0}, {3.5f, 3.5f, 0}, {3.5f, -3.5f, 0}, {-3.5f, -3.5f, 0}}, 0, 1, 0, LightTexture.FULL_BRIGHT, on ? 0xF0FFFFFF : 0x60FFFFFF)); }
        if (on && !m.items.getStackInSlot(0).isEmpty()) item(n, m.items.getStackInSlot(0), 8, cy + Mth.sin(t * .1f), cz + 9, 12, t * 3);
    }
    static void forge(ForgeBE m, Pen n, float t, boolean on) {
        n.tier = 3; float cz = -24;
        n.sigil(8, 16.4f, cz, 38, on ? t : 0, on ? .95f : .5f);
        n.at(8, 33.2f, cz, () -> n.box(TRIMS[3], 48, 2.4f, 48, false)); n.sheet(GRID, false, 8, 34.6f, cz, 22, 0, 1);
        for (int k = 0; k < Math.min(81, m.ins); k++) { var s = m.items.getStackInSlot(k); if (!s.isEmpty()) item(n, s, 8 + (k % 9 - 4) * 4.8f, 37 + Mth.sin(t * .1f + k) * .4f, cz + (k / 9 - 4) * 4.8f, 4.4f, t * 2 + k * 20); }
        n.ball(STAR, 8, 62, cz, on ? 14 + Mth.sin(t * .2f) : 9, 3, on ? t * 2 : t * .3f, true); n.ring(TRIMS[3], GLOWS[3], false, 8, 62, cz, 17, 28, 2, 2, 3.6f, on ? t * 2 : t * .2f);
        n.runes(8, 46, cz, 30, 12, 6, on ? t : t * .3f, on ? .95f : .45f);
        for (int i = 0; i < 4; i++) { float a = i * 90 * Mth.DEG_TO_RAD; n.crystal(8 + 25 * Mth.cos(a), 72, cz + 25 * Mth.sin(a), 2.4f, on ? t + i * 9 : t * .3f + i * 9); }
        if (on) for (int i = 0; i < 4; i++) { float a = (45 + i * 90) * Mth.DEG_TO_RAD, q = 45 - (t * 1.4f + i * 11) % 34; n.ball(GLOWS[3], 8 + q * Mth.cos(a), 58 + (45 - q) * .1f, cz + q * Mth.sin(a), 1.6f, 1, t * 9, true); }
    }
    static void reactor(ReactorBE m, Pen n, float t, boolean on) {
        n.tier = 3; float cz = -40, cy = 56; int s = on ? 1 : 0;
        n.sigil(8, 16.4f, cz, 37, on ? t : 0, on ? .95f : .4f);
        for (int i = 0; i < 4; i++) { int k = i; n.at(8, cy, cz, () -> { n.p.mulPose(Axis.YP.rotationDegrees(k * 90)); n.at(0, 0, 47, () -> n.box(COILS[3], 10, 10, 17, false)); n.at(0, 0, 37, () -> n.box(GLOWS[3], 6, 6, 6, true)); if (on) n.at(0, 0, 25, () -> n.box(GLOWS[3], 1.4f, 1.4f, 20, true)); }); }
        n.ball(VOID, 8, cy, cz, on ? 24 : 12, 4, on ? t : t * .2f, false);
        n.at(8, cy, cz, () -> { n.p.mulPose(Axis.ZP.rotationDegrees(12)); n.sheet(DISC, false, 0, 0, 0, on ? 42 : 20, t * (1 + 3 * s), on ? 1 : .4f); if (on) { n.sheet(DISC, false, 0, .8f, 0, 34, t * 6, .8f); n.sheet(DISC, false, 0, -.8f, 0, 34, t * 6, .8f); } });
        n.runes(8, cy, cz, 47, 14, 8, on ? t : t * .2f, on ? .95f : .4f);
        for (int i = 0; i < 4; i++) n.crystal(i % 2 == 0 ? -40 : 56, 122, i < 2 ? 8 : -88, 5, on ? t + i * 11 : t * .3f);
    }
    static BlockState age(Block b, float grow) {
        BlockState s = b.defaultBlockState();
        for (IntegerProperty a : new IntegerProperty[]{BlockStateProperties.AGE_7, BlockStateProperties.AGE_3})
            if (s.hasProperty(a) && (b instanceof CropBlock || a == BlockStateProperties.AGE_3)) { int max = a == BlockStateProperties.AGE_7 ? 7 : 3; return s.setValue(a, Math.min(max, (int) (grow * (max + 1)))); }
        return s;
    }

    @Override public boolean shouldRenderOffScreen(T m) { return m instanceof MultiBE; }
    @Override public int getViewDistance() { return 96; }
    @Override public AABB getRenderBoundingBox(T m) { return m instanceof MultiBE ? new AABB(m.getBlockPos()).inflate(9) : new AABB(m.getBlockPos()).inflate(.5).expandTowards(0, 1, 0); }
}
