package com.daworld.ironstar.client;

import com.daworld.ironstar.IronStar;
import com.daworld.ironstar.block.HeatBlock;
import com.daworld.ironstar.machine.Rig;
import com.daworld.ironstar.machine.RigBE;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** The moving parts of the Core Drill and the Pumpjack. The numbers are the same as in gen.py, in sixteenths, from the rig's front left corner. */
final class RigArt implements BlockEntityRenderer<RigBE> {
    /** a part may be too long for one model: then it comes in pieces */
    private record Piece(ModelResourceLocation model, int x, int y, int z) { }
    private static final Map<String, List<Piece>> PARTS = new HashMap<>();
    static {
        try (var in = new InputStreamReader(Objects.requireNonNull(Rig.class.getResourceAsStream("/rigs.json")), StandardCharsets.UTF_8)) {
            for (var e : JsonParser.parseReader(in).getAsJsonObject().getAsJsonObject("moving").entrySet()) { List<Piece> l = new ArrayList<>(); for (var q : e.getValue().getAsJsonArray()) { var a = q.getAsJsonArray(); l.add(new Piece(ModelResourceLocation.standalone(IronStar.rl("block/" + a.get(0).getAsString())), a.get(1).getAsInt(), a.get(2).getAsInt(), a.get(3).getAsInt())); } PARTS.put(e.getKey(), l); }
        } catch (java.io.IOException e) { throw new java.io.UncheckedIOException(e); }
    }
    static List<ModelResourceLocation> models() { return PARTS.values().stream().flatMap(List::stream).map(Piece::model).toList(); }
    private static void at(PoseStack p, double x, double y, double z) { p.translate(x / 16, y / 16, z / 16); }
    private static void draw(String part, RigBE r, PoseStack p, MultiBufferSource b, int light, int over) {
        var mc = Minecraft.getInstance(); for (Piece q : PARTS.get(part)) { p.pushPose(); at(p, q.x, q.y, q.z); mc.getBlockRenderer().getModelRenderer().renderModel(p.last(), b.getBuffer(RenderType.cutout()), r.getBlockState(), mc.getModelManager().getModel(q.model), 1, 1, 1, light, over); p.popPose(); }
    }
    @Override public void render(RigBE r, float pt, PoseStack p, MultiBufferSource b, int light, int over) {
        Rig k = r.rig(); if (k == null || !r.ready()) return; float a = Mth.lerp(pt, r.before, r.angle); light = LevelRenderer.getLightColor(r.getLevel(), r.getBlockPos().above(k.tall).relative(r.getBlockState().getValue(HeatBlock.FACING).getOpposite()));
        p.pushPose(); p.translate(.5, 0, .5); p.mulPose(Axis.YP.rotationDegrees(180 - r.getBlockState().getValue(HeatBlock.FACING).toYRot())); p.translate(-.5, 0, -.5); p.translate(-1, 0, 0);               // now at the rig's front left corner
        if (k == Rig.CORE_DRILL) {
            float t = a / 2160, down = 22 * (t < .85f ? t / .85f : (1 - t) / .15f); p.pushPose(); at(p, 0, -down, 0); draw("drill_drive", r, p, b, light, over); at(p, 24, 0, 24); p.mulPose(Axis.YP.rotationDegrees(-a * 2)); at(p, -24, 0, -24); draw("drill_rod", r, p, b, light, over); p.popPose();
        } else {
            double w = Math.toRadians(a), rise = 10 * Math.sin(w), tilt = Math.asin(rise / 36), py = 28 + rise, pz = 94 + 10 * Math.cos(w), ty = 62 + rise, tz = 58 + 36 * Math.cos(tilt);
            p.pushPose(); at(p, 0, 62, 58); p.mulPose(Axis.XP.rotation((float) -tilt)); at(p, 0, -62, -58); draw("jack_beam", r, p, b, light, over); p.popPose();
            p.pushPose(); at(p, 0, 28, 94); p.mulPose(Axis.XP.rotation((float) -w)); at(p, 0, -28, -94); draw("jack_crank", r, p, b, light, over); p.popPose();
            p.pushPose(); at(p, 0, py, pz); p.mulPose(Axis.XP.rotation((float) Math.atan2(tz - pz, ty - py))); p.scale(1, (float) (Math.hypot(tz - pz, ty - py) / 34), 1); draw("jack_arms", r, p, b, light, over); p.popPose();
            p.pushPose(); at(p, 0, 52 - 34 * Math.sin(tilt) - 40, 0); draw("jack_rod", r, p, b, light, over); p.popPose();
        }
        p.popPose();
    }
    @Override public AABB getRenderBoundingBox(RigBE r) { return new AABB(r.getBlockPos()).inflate(8); }
    @Override public int getViewDistance() { return 128; }
}
