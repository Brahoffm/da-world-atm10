package com.daworld.ironstar.item;

import com.daworld.ironstar.Reg4;
import com.daworld.ironstar.machine.ReactorBE;
import com.daworld.ironstar.world.Deposits;
import com.daworld.ironstar.world.Fleet;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;

import java.util.Map;
import java.util.WeakHashMap;

/** The Radiation Meter: in the hand it clicks, the faster the more there is near by. Right-click reads it out and says whether Duskium lies below. */
public class MeterItem extends Item {
    private static final Map<Player, Float> LAST = new WeakHashMap<>(); private static final int FAR = 8;
    public MeterItem(Properties p) { super(p); }
    /** 0 to 10 */
    public static float read(ServerLevel l, Player p) {
        float n = 0; BlockPos c = p.blockPosition(); for (BlockPos q : BlockPos.betweenClosed(c.offset(-FAR, -FAR, -FAR), c.offset(FAR, FAR, FAR))) if (l.isLoaded(q) && l.getBlockState(q).is(Reg4.RADIATES)) n += 6 / (4 + (float) q.distSqr(c));
        for (int k = 0; k < p.getInventory().getContainerSize(); k++) if (p.getInventory().getItem(k).is(Reg4.RADIATES_ITEM)) n += 1; if (below(l, p)) n += 2; for (ReactorBE r : Fleet.kind(l, ReactorBE.class)) if (r.makes() > 0 && r.getBlockPos().closerThan(c, 24)) n += 3; return Math.min(10, n);
    }
    private static boolean below(ServerLevel l, Player p) { return Deposits.left(l, new ChunkPos(p.blockPosition()), Deposits.DUSKIUM) > 0; }
    @Override public void inventoryTick(ItemStack s, Level l, Entity e, int slot, boolean held) {
        if (!(l instanceof ServerLevel sl) || !(e instanceof ServerPlayer p) || !held && p.getOffhandItem() != s) return; if (p.tickCount % 20 == 0 || !LAST.containsKey(p)) LAST.put(p, read(sl, p));
        if (p.tickCount % 2 == 0 && l.random.nextFloat() * 11 < LAST.get(p)) l.playSound(null, p.getX(), p.getY() + 1, p.getZ(), SoundEvents.DISPENSER_FAIL, SoundSource.PLAYERS, .25f, 1.9f);
    }
    @Override public InteractionResultHolder<ItemStack> use(Level l, Player p, InteractionHand h) {
        if (l instanceof ServerLevel sl) p.displayClientMessage(Component.translatable("ironstar.meter", String.format("%.1f", read(sl, p))).withColor(0xD4FA68).append(below(sl, p) ? Component.translatable("ironstar.meter.below").withColor(0xAC9EE8) : Component.empty()), true); return InteractionResultHolder.sidedSuccess(p.getItemInHand(h), l.isClientSide);
    }
}
