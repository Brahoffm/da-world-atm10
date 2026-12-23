package com.daworld.ironstar.item;

import com.daworld.ironstar.machine.PlatformBE;
import com.daworld.ironstar.world.Deposits;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.sounds.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.levelgen.Heightmap;

/** The Depth Sounder: use it over water. Tells how deep it is, how much oil lies below, and whether a Leviathan would stand here, facing you. */
public class SounderItem extends Item {
    public SounderItem(Properties p) { super(p); }
    @Override public InteractionResultHolder<ItemStack> use(Level l, Player p, InteractionHand h) {
        ItemStack s = p.getItemInHand(h); if (!(l instanceof ServerLevel sl)) return InteractionResultHolder.success(s); p.getCooldowns().addCooldown(this, 30); BlockPos at = sl.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, p.blockPosition());
        if (!sl.getFluidState(at.below()).is(net.minecraft.tags.FluidTags.WATER)) { p.displayClientMessage(Component.translatable("ironstar.sounder.dry"), true); return InteractionResultHolder.consume(s); }
        l.playSound(null, at, SoundEvents.NOTE_BLOCK_PLING.value(), SoundSource.PLAYERS, 1, .6f); int deep = at.getY() - sl.getHeight(Heightmap.Types.OCEAN_FLOOR, at.getX(), at.getZ()); long oil = ChunkPos.rangeClosed(new ChunkPos(at), 2).mapToLong(c -> Deposits.left(sl, c, Deposits.OFFSHORE)).sum();
        p.sendSystemMessage(Component.translatable("ironstar.sounder.depth", deep).withColor(0x8FD8F0)); p.sendSystemMessage(oil > 0 ? Component.translatable("ironstar.leviathan.oil", String.format("%,d", oil)).withColor(0xF2A33A) : Component.translatable("ironstar.leviathan.no_oil").withColor(0x93A0AA));
        Component no = PlatformBE.unfit(sl, at, p.getDirection().getOpposite(), p); p.sendSystemMessage(no == null ? Component.translatable("ironstar.leviathan.fits").withColor(0x7CE08A) : no.copy().withColor(0xFF7460)); return InteractionResultHolder.consume(s);
    }
}
