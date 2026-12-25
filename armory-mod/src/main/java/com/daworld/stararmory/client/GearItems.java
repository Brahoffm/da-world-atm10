package com.daworld.stararmory.client;

import com.daworld.stararmory.Line;
import com.daworld.stararmory.gear.*;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;

/** Everything of ours as an item: filling its slot in a window, and held by the grip in a hand. The turn for each view is in the item's model file. */
final class GearItems extends BlockEntityWithoutLevelRenderer {
    static final GearItems IT = new GearItems();
    private GearItems() { super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels()); }
    /** where the hand holds it, in the model, and how large it is there */
    private record Grip(float x, float y, float size) { }
    /** along the shaft, before the model was leaned over by 45 degrees */
    private static Grip along(float y, float size) { float s = .70711f; return new Grip(y * s, y * s, size); }
    private static Grip grip(Line l, String mesh) {
        return switch (mesh) { case "weapon" -> switch (l) { case TIDE -> along(-1, .72f); case BELT -> along(-3, .72f); case FAULT -> along(-1.6f, .92f); case OMNI -> along(-5, .8f); }; case "mace" -> along(-8, .72f); case "tool" -> along(-8, .72f); default -> null; };
    }
    /** how far a bow is drawn by whoever holds this very stack: 0, 1 or 2 */
    private static int drawn(ItemStack s, ItemDisplayContext c) {
        Minecraft mc = Minecraft.getInstance(); if (mc.level == null || c == ItemDisplayContext.GUI) return 0;
        for (Player p : mc.level.players()) if (p.isUsingItem() && (p.getUseItem() == s || p == mc.player && c.firstPerson() && ItemStack.isSameItemSameComponents(p.getUseItem(), s))) { int t = p.getTicksUsingItem(); return t < 2 ? 0 : t < 14 ? 1 : 2; }
        return 0;
    }
    @Override public void renderByItem(ItemStack s, ItemDisplayContext c, PoseStack p, MultiBufferSource b, int light, int over) {
        if (!(s.getItem() instanceof Kinded k)) return; Line l = k.line(); String name = k.mesh(); boolean hand = c.firstPerson() || c == ItemDisplayContext.THIRD_PERSON_LEFT_HAND || c == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND; Gear3D.Mesh m;
        if (s.getItem() instanceof Piece g) { int slot = g.getType().ordinal() + 1; m = Gear3D.cut(l, name, "/item" + slot, q -> q.slot == slot && q.bone < Gear3D.CAPE); } else m = Gear3D.mesh(l, name.equals("bow") ? "bow" + drawn(s, c) : name);
        if (m.quads.isEmpty()) return; float x = (m.x0 + m.x1) / 2, y = (m.y0 + m.y1) / 2, z = (m.z0 + m.z1) / 2, size = 15.6f / m.size(); p.pushPose();
        if (hand && name.equals("shield")) { p.translate(0, 0, 1.4f / 16); x = y = z = 0; size = .92f; }                                // the same place as the game's own shield
        else if (hand && name.equals("bow")) { p.translate(4.6f / 16, 11.4f / 16, .5f); float q = -6 * .70711f; x = q; y = -q; z = 0; size = .62f; }
        else { Grip g = hand ? grip(l, name) : null; if (g != null) { p.translate(3.8f / 16, 3.8f / 16, .5f); x = g.x; y = g.y; z = 0; size = g.size; } else { p.translate(.5f, .5f, .5f); if (hand) size *= .8f; } }
        p.scale(size, size, size);
        Gear3D.draw(m, -1, false, p, Gear3D.pixels(b, l, s.hasFoil()), light, over, x, y, z); Gear3D.draw(m, -1, true, p, Gear3D.light(b, l), light, OverlayTexture.NO_OVERLAY, x, y, z); p.popPose();
    }
}
