package com.daworld.ironstar.client;

import com.daworld.ironstar.IronStar;
import com.daworld.ironstar.block.HeatBlock;
import com.daworld.ironstar.machine.*;
import com.google.gson.JsonArray;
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
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.client.model.data.ModelData;

import java.util.*;

/** The moving parts of the works, as works.json lists them, and see-through pictures of whole plans. */
final class WorksArt implements BlockEntityRenderer<WorksBE> {
    private record Piece(ModelResourceLocation model, int x, int y, int z) { }
    /** how: "spin" turns, "sway" swings to and fro, "bob" goes up and down, "lit" only shows while it works. Pivots are in sixteenths from the front left corner */
    private record Part(List<Piece> pieces, String how, char axis, double px, double py, double pz, float speed) { }
    private static final Map<Works, List<Part>> PARTS = new EnumMap<>(Works.class);
    static {
        var all = Works.file();
        for (Works w : Works.values()) {
            List<Part> l = new ArrayList<>(); for (var e : all.getAsJsonObject(w.id()).getAsJsonArray("moving")) {
                var o = e.getAsJsonObject(); List<Piece> q = new ArrayList<>(); for (var p : o.getAsJsonArray("pieces")) { JsonArray a = p.getAsJsonArray(); q.add(new Piece(ModelResourceLocation.standalone(IronStar.rl("block/" + a.get(0).getAsString())), a.get(1).getAsInt(), a.get(2).getAsInt(), a.get(3).getAsInt())); }
                JsonArray v = o.getAsJsonArray("pivot"); l.add(new Part(q, o.get("how").getAsString(), o.get("axis").getAsString().charAt(0), v.get(0).getAsDouble() / 16, v.get(1).getAsDouble() / 16, v.get(2).getAsDouble() / 16, o.get("speed").getAsFloat()));
            }
            PARTS.put(w, l);
        }
    }
    static List<ModelResourceLocation> models() { return PARTS.values().stream().flatMap(List::stream).flatMap(p -> p.pieces.stream()).map(Piece::model).distinct().toList(); }
    private static void turn(PoseStack p, char a, float deg) { p.mulPose((a == 'x' ? Axis.XP : a == 'y' ? Axis.YP : Axis.ZP).rotationDegrees(deg)); }
    /** at the front left corner of the plan */
    private static void parts(Works w, BlockState s, float a, boolean on, boolean ice, PoseStack p, VertexConsumer v, int light) {
        var mc = Minecraft.getInstance();
        for (Part t : PARTS.get(w)) {
            if (t.how.equals("lit") && !on || t.how.equals("ice") && !ice) continue; p.pushPose(); float d = a * t.speed;
            switch (t.how) { case "spin" -> { p.translate(t.px, t.py, t.pz); turn(p, t.axis, d % 360); p.translate(-t.px, -t.py, -t.pz); } case "sway" -> { p.translate(t.px, t.py, t.pz); turn(p, t.axis, 28 * Mth.sin(d * Mth.DEG_TO_RAD)); p.translate(-t.px, -t.py, -t.pz); } case "bob" -> p.translate(0, .22 * Mth.sin(d * Mth.DEG_TO_RAD), 0); default -> { } }
            for (Piece q : t.pieces) { p.pushPose(); p.translate(q.x / 16f, q.y / 16f, q.z / 16f); mc.getBlockRenderer().getModelRenderer().renderModel(p.last(), v, s, mc.getModelManager().getModel(q.model), 1, 1, 1, t.how.equals("lit") ? LightTexture.FULL_BRIGHT : light, OverlayTexture.NO_OVERLAY); p.popPose(); } p.popPose();
        }
    }
    @Override public void render(WorksBE b, float pt, PoseStack p, MultiBufferSource buf, int light, int over) {
        Works w = b.works; if (!b.ready() || PARTS.get(w).isEmpty()) return; Direction f = b.getBlockState().getValue(HeatBlock.FACING); light = LevelRenderer.getLightColor(b.getLevel(), b.getBlockPos().above(w.tall).relative(f.getOpposite(), w.deep / 2));
        p.pushPose(); p.translate(.5, 0, .5); p.mulPose(Axis.YP.rotationDegrees(180 - f.toYRot())); p.translate(-.5, 0, -.5); p.translate(-w.core(), 0, 0);
        parts(w, b.getBlockState(), Mth.lerp(pt, b.before, b.angle), b.getBlockState().getValue(HeatBlock.LIT), b.iced(), p, buf.getBuffer(RenderType.cutout()), light); p.popPose();
    }
    @Override public AABB getRenderBoundingBox(WorksBE b) { return new AABB(b.getBlockPos()).inflate(12); }
    @Override public int getViewDistance() { return 128; }

    /** the same vertices, tinted and see-through */
    private record Ghost(VertexConsumer to, int r, int g, int b, int a) implements VertexConsumer {
        @Override public VertexConsumer addVertex(float x, float y, float z) { to.addVertex(x, y, z); return this; }
        @Override public VertexConsumer setColor(int cr, int cg, int cb, int ca) { to.setColor(cr * r / 255, cg * g / 255, cb * b / 255, ca * a / 255); return this; }
        @Override public VertexConsumer setUv(float u, float v) { to.setUv(u, v); return this; }
        @Override public VertexConsumer setUv1(int u, int v) { to.setUv1(u, v); return this; }
        @Override public VertexConsumer setUv2(int u, int v) { to.setUv2(u, v); return this; }
        @Override public VertexConsumer setNormal(float x, float y, float z) { to.setNormal(x, y, z); return this; }
    }
    /** a whole plan with its controller at the origin of the pose, facing f; alpha 255 is solid */
    static void plan(Plan k, Direction f, PoseStack p, MultiBufferSource buf, int light, int rgb, int alpha, float angle) {
        var mc = Minecraft.getInstance(); VertexConsumer v = buf.getBuffer(alpha < 255 ? RenderType.translucent() : RenderType.cutout()); if (alpha < 255 || rgb != 0xFFFFFF) v = new Ghost(v, rgb >> 16 & 255, rgb >> 8 & 255, rgb & 255, alpha);
        for (int n = 0; n < k.cells(); n++) {
            if (n != k.core() && !k.solid(n)) continue; BlockState s = n == k.core() ? k.coreState(f) : k.shell(f, n); BlockPos at = k.cell(BlockPos.ZERO, f, n); p.pushPose(); p.translate(at.getX(), at.getY(), at.getZ());
            mc.getBlockRenderer().getModelRenderer().renderModel(p.last(), v, s, mc.getBlockRenderer().getBlockModel(s), 1, 1, 1, light, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, null); p.popPose();
        }
        if (k instanceof Works w) { p.pushPose(); p.translate(.5, 0, .5); p.mulPose(Axis.YP.rotationDegrees(180 - f.toYRot())); p.translate(-.5, 0, -.5); p.translate(-w.core(), 0, 0); parts(w, w.coreState(f), angle, true, false, p, v, light); p.popPose(); }
    }

    /** the Hologram Projector's picture: blue where there is room, red when something is in the way */
    static final class Holo implements BlockEntityRenderer<HoloBE> {
        @Override public void render(HoloBE h, float pt, PoseStack p, MultiBufferSource buf, int light, int over) {
            if (!h.getBlockState().getValue(HeatBlock.LIT)) return; Direction f = h.getBlockState().getValue(HeatBlock.FACING); float t = h.getLevel().getGameTime() % 24000 + pt; boolean bad = !WorksBE.blocked(h.getLevel(), h.front(), f, h.plan()).isEmpty();
            p.pushPose(); p.translate(-f.getStepX(), 0, -f.getStepZ()); plan(h.plan(), f, p, buf, LightTexture.FULL_BRIGHT, bad ? 0xFF8070 : 0x80D8FF, 105 + (int) (25 * Mth.sin(t * .12f)), t); p.popPose();
        }
        @Override public AABB getRenderBoundingBox(HoloBE h) { return new AABB(h.getBlockPos()).inflate(13); }
        @Override public boolean shouldRenderOffScreen(HoloBE h) { return true; }
        @Override public int getViewDistance() { return 64; }
    }
    /** how full a Battery Bank is, on its front */
    static final class Bars implements BlockEntityRenderer<BatteryBE> {
        @Override public void render(BatteryBE b, float pt, PoseStack p, MultiBufferSource buf, int light, int over) {
            int n = b.bars(); if (n == 0) return; var v = buf.getBuffer(RenderType.debugQuads()); p.pushPose(); p.translate(.5, 0, .5); p.mulPose(Axis.YP.rotationDegrees(180 - b.getBlockState().getValue(HeatBlock.FACING).toYRot())); p.translate(-.5, 0, -.5); var e = p.last();
            for (int k = 0; k < n; k++) { float y = (3.5f + k * 2) / 16, x0 = 5 / 16f, x1 = 11 / 16f, z = -.002f; int c = n == 1 ? 0xFFFF7460 : 0xFFF2A33A; v.addVertex(e, x1, y, z).setColor(c); v.addVertex(e, x0, y, z).setColor(c); v.addVertex(e, x0, y + 1.3f / 16, z).setColor(c); v.addVertex(e, x1, y + 1.3f / 16, z).setColor(c); } p.popPose();
        }
    }
}
