package com.daworld.ironstar.item;

import com.daworld.ironstar.machine.EaterBE;
import com.daworld.ironstar.world.Deposits;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;

/** The Seam Finder: how much ore lies in reach, which way the richest seam is, and whether a Worldeater would stand here, facing you. */
public class SeamItem extends Item {
    public SeamItem(Properties p) { super(p); }
    @Override public InteractionResultHolder<ItemStack> use(Level l, Player p, InteractionHand h) {
        ItemStack s = p.getItemInHand(h); if (!(l instanceof ServerLevel sl)) return InteractionResultHolder.success(s); p.getCooldowns().addCooldown(this, 30); BlockPos at = sl.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, p.blockPosition()); l.playSound(null, at, SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.PLAYERS, 1, .7f);
        if (!l.getBiome(at).is(EaterBE.DIGS)) { p.displayClientMessage(Component.translatable("ironstar.worldeater.no.belt").withColor(0xFF7460), true); return InteractionResultHolder.consume(s); }
        ChunkPos c = new ChunkPos(at), best = c; int most = -1; for (int x = -12; x <= 12; x++) for (int z = -12; z <= 12; z++) { int n = Deposits.left(sl, new ChunkPos(c.x + x, c.z + z), Deposits.BELT); if (n > most) { most = n; best = new ChunkPos(c.x + x, c.z + z); } }
        p.sendSystemMessage(Component.translatable("ironstar.seam.kind", Component.translatable("ironstar.seam.kind." + EaterBE.seamKind(l, at))).withColor(0xB8A8F0)); long here = ChunkPos.rangeClosed(c, 2).mapToLong(q -> Deposits.left(sl, q, Deposits.BELT)).sum(); p.sendSystemMessage(here > 0 ? Component.translatable("ironstar.worldeater.ore", String.format("%,d", here)).withColor(0xF2A33A) : Component.translatable("ironstar.worldeater.no_ore").withColor(0x93A0AA));
        if (most > 0) { double dx = best.getMiddleBlockX() - p.getX(), dz = best.getMiddleBlockZ() - p.getZ(); int far = (int) Math.hypot(dx, dz); if (far > 24) p.sendSystemMessage(Component.translatable("ironstar.seam.best", far, Component.translatable("ironstar.seam." + net.minecraft.core.Direction.getNearest(dx, 0, dz).getName())).withColor(0x8FD8F0)); }
        Component no = EaterBE.unfit(sl, at, p.getDirection().getOpposite(), p); p.sendSystemMessage(no == null ? Component.translatable("ironstar.worldeater.fits").withColor(0x7CE08A) : no.copy().withColor(0xFF7460)); return InteractionResultHolder.consume(s);
    }
}
