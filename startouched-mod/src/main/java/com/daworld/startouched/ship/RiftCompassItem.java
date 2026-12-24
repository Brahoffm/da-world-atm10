package com.daworld.startouched.ship;

import com.daworld.startouched.*;
import net.minecraft.core.*;
import net.minecraft.network.chat.*;
import net.minecraft.server.level.*;
import net.minecraft.sounds.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;

import java.util.List;

/** Points to the nearest ship, and close to one takes its owner aboard and back. */
public final class RiftCompassItem extends Item {
    public RiftCompassItem(Properties p) { super(p); }
    @Override public InteractionResultHolder<ItemStack> use(Level l, Player who, InteractionHand h) {
        ItemStack s = who.getItemInHand(h); if (!(who instanceof ServerPlayer p)) return InteractionResultHolder.success(s); ServerLevel w = p.serverLevel(); p.getCooldowns().addCooldown(this, 30);
        if (Aboard.on(p) != null && Aboard.leave(p)) return InteractionResultHolder.success(s);
        GlobalPos g = s.get(Reg.SHIP); BlockPos to = g != null && g.dimension() == w.dimension() && flat(g.pos(), p) < Aboard.STEP ? g.pos() : Aboard.find(w, p.blockPosition());
        if (to == null) { s.remove(Reg.SHIP); say(p, "compass.none"); return InteractionResultHolder.success(s); }
        s.set(Reg.SHIP, GlobalPos.of(w.dimension(), to)); int d = (int) flat(to, p); if (d < Aboard.STEP) { if (!Aboard.board(p, to)) { s.remove(Reg.SHIP); say(p, "compass.gone"); } return InteractionResultHolder.success(s); }
        l.playSound(null, p.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1, .6f); say(p, "compass.far", d, StarTouched.tr("way." + Math.floorMod(Math.round(Math.atan2(to.getZ() - p.getZ(), to.getX() - p.getX()) / (Math.PI / 4)), 8))); return InteractionResultHolder.success(s);
    }
    private static double flat(BlockPos a, Player p) { return Math.hypot(a.getX() + .5 - p.getX(), a.getZ() + .5 - p.getZ()); }
    private static void say(ServerPlayer p, String k, Object... a) { p.displayClientMessage(StarTouched.tr(k, a).withColor(0xB79AE0), true); }
    @Override public boolean isFoil(ItemStack s) { return s.has(Reg.SHIP) || super.isFoil(s); }
    @Override public void appendHoverText(ItemStack s, TooltipContext c, List<Component> out, TooltipFlag f) { out.add(StarTouched.tr("compass.tip").withStyle(net.minecraft.ChatFormatting.GRAY)); out.add(StarTouched.tr("compass.tip2", Aboard.STEP).withStyle(net.minecraft.ChatFormatting.GRAY)); }
}
