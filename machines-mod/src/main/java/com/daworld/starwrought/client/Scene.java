package com.daworld.starwrought.client;

import com.daworld.starwrought.machine.*;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.HashMap;
import java.util.Map;

/** Draws a whole running machine, moving parts and all, inside a window: for the guide book and the JEI pages. */
public final class Scene {
    private static final Map<MachineBlock, MachineBE> MODELS = new HashMap<>();
    /** a stand-in that is never placed in the world, facing south like the renderer's own space */
    static MachineBE model(MachineBlock b) {
        MachineBE m = MODELS.computeIfAbsent(b, k -> (MachineBE) k.newBlockEntity(BlockPos.ZERO, k.defaultBlockState().setValue(MachineBlock.FACING, Direction.SOUTH).setValue(MachineBlock.LIT, true)));
        m.setLevel(Minecraft.getInstance().level); return m;
    }
    static int height(MachineBlock b) { return model(b) instanceof MultiBE u ? u.layout().length : 1; }

    /** @param layers how many layers to show from the ground up, or 0 for the whole machine running */
    public static void draw(GuiGraphics g, MachineBlock b, int x, int y, int w, int h, float yaw, float pitch, int layers, ItemStack... contents) {
        MachineBE m = model(b); Minecraft mc = Minecraft.getInstance();
        for (int k = 0; k < m.ins; k++) { ItemStack s = k < contents.length ? contents[k] : ItemStack.EMPTY; if (!ItemStack.matches(s, m.items.getStackInSlot(k))) m.items.setStackInSlot(k, s.copy()); }
        int n = m instanceof MultiBE u ? u.span() : 1, deep = m instanceof MultiBE u ? u.layout()[0].length : 1, tall = height(b); float top = tall + (tall == 5 && n == 3 ? 1.6f : n > 1 ? .9f : .45f), wide = n * 1.42f, tilt = (float) Math.toRadians(pitch);
        float s = Math.min(w / wide, h / (float) (top * Math.cos(tilt) + wide * Math.sin(tilt)));
        g.flush();
        PoseStack p = g.pose(); p.pushPose();
        p.translate(x + w / 2f, y + h / 2f, 150); p.scale(s, -s, s);
        p.mulPose(Axis.XP.rotationDegrees(pitch)); p.mulPose(Axis.YP.rotationDegrees(yaw));
        p.translate(-.5f, -top / 2, -.5f + (deep - 1) / 2f);
        Lighting.setupFor3DItems();
        var buf = g.bufferSource();
        block(p, buf, m.getBlockState(), BlockPos.ZERO);
        if (m instanceof MultiBE u) for (MultiBE.Part q : u.parts()) if (q.what() != '.' && (layers == 0 || q.pos().getY() < layers)) block(p, buf, q.what() == 'S' ? Blocks.GRASS_BLOCK.defaultBlockState() : q.block().defaultBlockState(), q.pos());
        buf.endBatch();
        if (layers == 0) { MachineRenderer.art(m, new MachineRenderer.Pen(p, buf, LightTexture.FULL_BRIGHT), mc.level.getGameTime() % 72000 + mc.getTimer().getGameTimeDeltaPartialTick(false)); buf.endBatch(); }
        p.popPose();
    }
    private static void block(PoseStack p, net.minecraft.client.renderer.MultiBufferSource b, BlockState s, BlockPos at) {
        p.pushPose(); p.translate(at.getX(), at.getY(), at.getZ());
        Minecraft.getInstance().getBlockRenderer().renderSingleBlock(s, p, b, LightTexture.FULL_BRIGHT, net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY); p.popPose();
    }
    /** a slow turn, for pictures nobody is holding */
    public static float spin() { return -30 + (float) Math.sin(net.minecraft.Util.getMillis() / 2500.0) * 25; }
}
