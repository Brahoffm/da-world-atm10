package com.daworld.starwrought.client;

import com.daworld.starwrought.Reg;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;

import static com.daworld.starwrought.client.MachineRenderer.*;

/** The Voidwalker's Crown on a head: a golden band with twelve points, a gem for each kind of singularity, and a black hole over it. */
final class CrownLayer<T extends LivingEntity, M extends EntityModel<T>> extends RenderLayer<T, M> {
    private static final int[] GEMS = {0xFFE8A070, 0xFF4CC4FF, 0xFFFFE070, 0xFF6CE85A, 0xFFFF5868};
    CrownLayer(RenderLayerParent<T, M> on) { super(on); }
    @Override public void render(PoseStack p, MultiBufferSource b, int light, T e, float swing, float amount, float pt, float age, float yaw, float pitch) {
        if (e.isInvisible() || !e.getItemBySlot(EquipmentSlot.HEAD).is(Reg.CROWN.get()) || !(getParentModel() instanceof HumanoidModel<?> m)) return;
        p.pushPose(); m.head.translateAndRotate(p); p.mulPose(Axis.XP.rotationDegrees(180));            // now up is up, and the face looks to +z
        Pen n = new Pen(p, b, light); n.tier = 3; float t = e.tickCount % 72000 + pt;
        for (int s = 0; s < 4; s++) { int side = s; n.at(0, 0, 0, () -> {
            n.p.mulPose(Axis.YP.rotationDegrees(side * 90));
            n.at(0, 6.5f, 4.75f, () -> n.box(TRIMS[3], 10.3f, 1.5f, .8f, false)); n.at(0, 6.5f, 5.05f, () -> n.box(GLOWS[3], 9.4f, .4f, .4f, true));
            point(n, -4.75f, 4.75f, 4.6f, 1.5f, 45, t, side * 3); point(n, 0, 4.75f, 3.6f, 1.6f, 0, t, side * 3 + 1);
            point(n, -2.4f, 4.75f, 1.9f, 1.1f, 0, t, side * 3 + 2); point(n, 2.4f, 4.75f, 1.9f, 1.1f, 0, t, side * 3 + 3);
            float pulse = 1.3f + Mth.sin(t * .1f + side * 1.6f) * .15f; n.shine(WHITE, 0, 7.6f, 5.4f, pulse, 1, 45, GEMS[side]);
        }); }
        n.runes(0, 9.4f, 0, 8.2f, 10, 1.7f, t * 1.2f, .85f);
        WonderRenderer.hole(n, 0, 14.4f + Mth.sin(t * .07f) * .4f, 0, 2.1f, t);
        for (int k = 0; k < 5; k++) { float a = k * 1.2566f + t * .04f, r = 4.4f; n.shine(WHITE, Mth.cos(a) * r, 13.6f + Mth.sin(t * .09f + k * 1.3f) * .7f, Mth.sin(a) * r, .9f, 1, t * 5 + k * 40, GEMS[k]); }
        p.popPose();
    }
    /** one point of the crown, narrower towards its tip and leaning out a little, with a spark on top */
    private static void point(Pen n, float x, float z, float h, float w, float turn, float t, int k) {
        n.at(x, 7.2f, z, () -> {
            n.p.mulPose(Axis.YP.rotationDegrees(x < -4 ? -turn : 0)); n.p.mulPose(Axis.XP.rotationDegrees(9));
            n.at(0, h * .28f, 0, () -> n.box(TRIMS[3], w, h * .56f, .7f, false)); n.at(0, h * .7f, 0, () -> n.box(TRIMS[3], w * .62f, h * .4f, .6f, false)); n.at(0, h * .98f, 0, () -> n.box(TRIMS[3], w * .3f, h * .3f, .45f, false));
            if (h > 3) n.shine(WHITE, 0, h * 1.2f, 0, .75f + Mth.sin(t * .15f + k) * .15f, 2, t * 4 + k * 30, 0xFFC48CFF);
        });
    }
}
