package com.daworld.ironstar.item;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.ItemAbility;

import java.util.*;

/** The Shadesteel tools: better than netherite as long as they hold a charge. Sneak and right-click for 3x3; the axe then takes the whole tree. The sword freezes. */
public class ShadeTool extends DrillItem {
    public enum Kind {
        PICKAXE(BlockTags.MINEABLE_WITH_PICKAXE, Items.NETHERITE_PICKAXE, 1.5f, -2.8f), AXE(BlockTags.MINEABLE_WITH_AXE, Items.NETHERITE_AXE, 6, -3), SHOVEL(BlockTags.MINEABLE_WITH_SHOVEL, Items.NETHERITE_SHOVEL, 2, -3), HOE(BlockTags.MINEABLE_WITH_HOE, Items.NETHERITE_HOE, -3, 0), SWORD(BlockTags.SWORD_EFFICIENT, Items.NETHERITE_SWORD, 4, -2.4f);
        final TagKey<Block> digs; final Item like; final float hit, pace;
        Kind(TagKey<Block> digs, Item like, float hit, float pace) { this.digs = digs; this.like = like; this.hit = hit; this.pace = pace; }
        public String id() { return "shadesteel_" + name().toLowerCase(Locale.ROOT); }
    }
    public static final int ROOM = 1_000_000, USE = 200, TREE = 200; public final Kind kind;
    private static Tool digs(Kind k) { return k == Kind.SWORD ? SwordItem.createToolProperties() : new Tool(List.of(Tool.Rule.deniesDrops(BlockTags.INCORRECT_FOR_NETHERITE_TOOL), Tool.Rule.minesAndDrops(k.digs, 15f)), 1f, 0); }
    public ShadeTool(Properties p, Kind k) { super(p.stacksTo(1).attributes(k == Kind.SWORD ? SwordItem.createAttributes(Tiers.NETHERITE, (int) k.hit, k.pace) : DiggerItem.createAttributes(Tiers.NETHERITE, k.hit, k.pace)), digs(k), ROOM, USE); kind = k; }
    @Override public boolean mineBlock(ItemStack s, Level l, BlockState b, BlockPos p, LivingEntity by) {
        if (kind == Kind.SWORD) return true; if (kind != Kind.AXE || !wide(s) || !b.is(BlockTags.LOGS)) return super.mineBlock(s, l, b, p, by); if (l.isClientSide || !use(s, by) || busy || !(by instanceof ServerPlayer pl)) return true;
        ArrayDeque<BlockPos> todo = new ArrayDeque<>(List.of(p.immutable())); Set<BlockPos> seen = new HashSet<>(todo); int n = 0; busy = true;
        try { while (!todo.isEmpty() && n < TREE && charge(s) >= cost) { BlockPos q = todo.poll(); if (!q.equals(p)) { if (!pl.gameMode.destroyBlock(q)) continue; n++; } for (BlockPos o : BlockPos.betweenClosed(q.offset(-1, 0, -1), q.offset(1, 1, 1))) if (!seen.contains(o) && l.getBlockState(o).is(BlockTags.LOGS)) { seen.add(o.immutable()); todo.add(o.immutable()); } } } finally { busy = false; } return true;
    }
    @Override public InteractionResultHolder<ItemStack> use(Level l, Player p, InteractionHand h) { return kind == Kind.SWORD ? InteractionResultHolder.pass(p.getItemInHand(h)) : super.use(l, p, h); }
    /** strips, flattens and tills like the netherite ones */
    @Override public InteractionResult useOn(UseOnContext c) { if (kind == Kind.SWORD || c.getPlayer() == null || !c.getPlayer().hasInfiniteMaterials() && charge(c.getItemInHand()) < cost) return InteractionResult.PASS; InteractionResult r = kind.like.useOn(c); if (r.consumesAction() && !c.getLevel().isClientSide) use(c.getItemInHand(), c.getPlayer()); return r; }
    @Override public boolean canPerformAction(ItemStack s, ItemAbility a) { return kind.like.canPerformAction(new ItemStack(kind.like), a); }
    @Override public float getAttackDamageBonus(Entity to, float base, DamageSource by) { return by.getWeaponItem() != null && charge(by.getWeaponItem()) >= cost && kind == Kind.SWORD ? 4 : 0; }
    @Override public boolean hurtEnemy(ItemStack s, LivingEntity to, LivingEntity by) { if (kind == Kind.SWORD && use(s, by) && to.canFreeze()) { to.setTicksFrozen(Math.max(to.getTicksFrozen(), 240)); } else if (kind != Kind.SWORD) use(s, by); return true; }
    @Override public boolean canAttackBlock(BlockState s, Level l, BlockPos p, Player pl) { return kind != Kind.SWORD || !pl.isCreative(); }
    @Override public boolean isEnchantable(ItemStack s) { return true; }
    @Override public int getEnchantmentValue(ItemStack s) { return 18; }
}
