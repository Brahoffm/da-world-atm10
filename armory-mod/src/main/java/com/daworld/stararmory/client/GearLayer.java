package com.daworld.stararmory.client;

import com.daworld.stararmory.*;
import com.daworld.stararmory.gear.Piece;
import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Axis;
import net.minecraft.client.model.*;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.ArmorItem;

/** Our armor and robes on a body: every plate moves with the limb it sits on. */
final class GearLayer<T extends LivingEntity, M extends EntityModel<T>> extends RenderLayer<T, M> {
    private static final EquipmentSlot[] SLOTS = {null, EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    GearLayer(RenderLayerParent<T, M> on) { super(on); }
    @Override public void render(PoseStack p, MultiBufferSource b, int light, T e, float swing, float amount, float pt, float age, float yaw, float pitch) {
        if (e.isInvisible() || !(getParentModel() instanceof HumanoidModel<?> m)) return; int over = LivingEntityRenderer.getOverlayCoords(e, 0);
        for (ArmorItem.Type t : Reg.TYPES) if (e.getItemBySlot(t.getSlot()).getItem() instanceof Piece g) {
            int slot = java.util.Arrays.asList(SLOTS).indexOf(t.getSlot()); Gear3D.Mesh all = Gear3D.cut(g.line, g.mesh(), "/" + slot, q -> q.slot == slot);
            worn(all, false, p, Gear3D.pixels(b, g.line, e.getItemBySlot(t.getSlot()).hasFoil()), light, over, m, amount, age, e.isCrouching()); worn(all, true, p, Gear3D.light(b, g.line), light, OverlayTexture.NO_OVERLAY, m, amount, age, e.isCrouching());
        }
    }
    private static void worn(Gear3D.Mesh g, boolean lit, PoseStack p, VertexConsumer v, int light, int over, HumanoidModel<?> m, float amount, float age, boolean low) {
        part(g, lit, Gear3D.BODY, m.body, 0, 24, 0, p, v, light, over); part(g, lit, Gear3D.HALO, m.body, 0, 24, 0, p, v, light, over); part(g, lit, Gear3D.HEAD, m.head, 0, 24, 0, p, v, light, over);
        part(g, lit, Gear3D.ARM_L, m.leftArm, 5, 22, 0, p, v, light, over); part(g, lit, Gear3D.ARM_R, m.rightArm, -5, 22, 0, p, v, light, over); part(g, lit, Gear3D.LEG_L, m.leftLeg, 1.9f, 12, 0, p, v, light, over); part(g, lit, Gear3D.LEG_R, m.rightLeg, -1.9f, 12, 0, p, v, light, over);
        // the cape hangs from the shoulders and lifts while running; what drifts around them turns slowly
        p.pushPose(); m.body.translateAndRotate(p); p.translate(0, .2f / 16, 3.5f / 16); p.mulPose(Axis.XP.rotation(.06f + Math.min(1, amount) * .75f + Mth.sin(age * .09f) * .03f + (low ? .25f : 0))); p.mulPose(Axis.XP.rotationDegrees(180)); Gear3D.draw(g, Gear3D.CAPE, lit, p, v, light, over, 0, 23.8f, -3.5f); p.popPose();
        p.pushPose(); p.mulPose(Axis.YP.rotationDegrees(age * 1.2f % 360)); p.mulPose(Axis.XP.rotationDegrees(180)); Gear3D.draw(g, Gear3D.ORBIT, lit, p, v, light, over, 0, 24 + Mth.sin(age * .05f), 0); p.popPose();
    }
    /** the game's models hang upside down and face -z; ours stand and face +z */
    private static void part(Gear3D.Mesh g, boolean lit, int bone, ModelPart on, float x, float y, float z, PoseStack p, VertexConsumer v, int light, int over) {
        if (!on.visible) return; p.pushPose(); on.translateAndRotate(p); p.mulPose(Axis.XP.rotationDegrees(180)); Gear3D.draw(g, bone, lit, p, v, light, over, x, y, z); p.popPose();
    }
}
