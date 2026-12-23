package com.daworld.ironstar.item;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.Tags;

import java.util.*;

/** The Resonator: held against an ore, it shakes the whole vein loose. What drops is what an iron pickaxe would have got. */
public class ResonatorItem extends Item {
    public static final int VEIN = 24;
    public ResonatorItem(Properties p) { super(p); }
    @Override public InteractionResult useOn(UseOnContext c) {
        Level l = c.getLevel(); BlockPos at = c.getClickedPos(); BlockState s = l.getBlockState(at); if (!s.is(Tags.Blocks.ORES) || s.is(Tags.Blocks.NEEDS_NETHERITE_TOOL) || c.getPlayer() == null || c.getPlayer().getCooldowns().isOnCooldown(this)) return InteractionResult.PASS;
        if (!(c.getPlayer() instanceof ServerPlayer p)) return InteractionResult.SUCCESS; Block kind = s.getBlock(); ItemStack st = c.getItemInHand(); ItemStack as = new ItemStack(net.minecraft.world.item.Items.DIAMOND_PICKAXE); if (s.requiresCorrectToolForDrops() && !as.isCorrectToolForDrops(s)) return InteractionResult.PASS;
        List<BlockPos> vein = new ArrayList<>(); ArrayDeque<BlockPos> todo = new ArrayDeque<>(List.of(at)); Set<BlockPos> seen = new HashSet<>(todo);
        while (!todo.isEmpty() && vein.size() < VEIN) { BlockPos q = todo.poll(); vein.add(q); for (BlockPos n : BlockPos.betweenClosed(q.offset(-1, -1, -1), q.offset(1, 1, 1))) if (l.getBlockState(n).is(kind) && seen.add(n.immutable())) todo.add(n.immutable()); }
        for (BlockPos q : vein) { if (st.isEmpty() || !l.mayInteract(p, q) || !p.mayBuild() || net.neoforged.neoforge.common.CommonHooks.fireBlockBreak(l, p.gameMode.getGameModeForPlayer(), p, q, l.getBlockState(q)).isCanceled()) break; BlockState b = l.getBlockState(q); Block.dropResources(b, l, q, l.getBlockEntity(q), p, as); l.levelEvent(2001, q, Block.getId(b)); l.removeBlock(q, false); st.hurtAndBreak(1, p, LivingEntity.getSlotForHand(c.getHand())); }
        l.playSound(null, at, SoundEvents.BELL_RESONATE, SoundSource.PLAYERS, .8f, 1.3f); p.getCooldowns().addCooldown(this, 40); return InteractionResult.CONSUME;
    }
}
