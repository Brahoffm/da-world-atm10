package com.daworld.ironstar.item;

import com.daworld.ironstar.Reg;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

import java.util.List;

/** The Powered Drill: pickaxe and shovel on power. Sneak and right-click for 3x3. */
public class DrillItem extends Item {
    public static final int HOLDS = 200_000, COST = 80;
    public final int holds, cost;
    protected DrillItem(Properties p, Tool t, int holds, int cost) { super(p.component(net.minecraft.core.component.DataComponents.TOOL, t)); this.holds = holds; this.cost = cost; }
    public DrillItem(Properties p) { this(p, new Tool(List.of(Tool.Rule.deniesDrops(BlockTags.INCORRECT_FOR_DIAMOND_TOOL), Tool.Rule.minesAndDrops(BlockTags.MINEABLE_WITH_PICKAXE, 11f), Tool.Rule.minesAndDrops(BlockTags.MINEABLE_WITH_SHOVEL, 11f)), 1f, 0), HOLDS, COST); }
    public static int charge(ItemStack s) { return s.getOrDefault(Reg.CHARGE.get(), 0); }
    protected static boolean wide(ItemStack s) { return s.getOrDefault(Reg.WIDE.get(), false); }
    @Override public float getDestroySpeed(ItemStack s, BlockState b) { return charge(s) < cost ? .5f : super.getDestroySpeed(s, b) * (wide(s) ? .5f : 1); }
    @Override public boolean isCorrectToolForDrops(ItemStack s, BlockState b) { return charge(s) >= cost && super.isCorrectToolForDrops(s, b); }
    protected static boolean busy;
    @Override public boolean mineBlock(ItemStack s, Level l, BlockState b, BlockPos p, LivingEntity by) {
        if (l.isClientSide || b.getDestroySpeed(l, p) == 0 || !use(s, by)) return true;
        if (busy || !wide(s) || !(by instanceof ServerPlayer pl) || !super.isCorrectToolForDrops(s, b)) return true;
        Direction.Axis a = pl.pick(pl.blockInteractionRange() + 1, 0, false) instanceof BlockHitResult h ? h.getDirection().getAxis() : pl.getDirection().getAxis(); float hard = b.getDestroySpeed(l, p); busy = true;
        try {
            for (int u = -1; u <= 1; u++) for (int v = -1; v <= 1; v++) {
                BlockPos q = a == Direction.Axis.Y ? p.offset(u, 0, v) : a == Direction.Axis.X ? p.offset(0, u, v) : p.offset(u, v, 0); BlockState o = l.getBlockState(q); float k = o.getDestroySpeed(l, q);
                if (q.equals(p) || o.isAir() || k < 0 || k > hard + 2 || charge(s) < cost || !super.isCorrectToolForDrops(s, o) || l.getBlockEntity(q) != null) continue; pl.gameMode.destroyBlock(q);
            }
        } finally { busy = false; }
        return true;
    }
    protected boolean use(ItemStack s, LivingEntity by) { if (by.hasInfiniteMaterials()) return true; int c = charge(s); if (c < cost) return false; s.set(Reg.CHARGE.get(), c - cost); return true; }
    @Override public InteractionResultHolder<ItemStack> use(Level l, Player p, InteractionHand h) {
        ItemStack s = p.getItemInHand(h); if (!p.isSecondaryUseActive()) return InteractionResultHolder.pass(s);
        if (!l.isClientSide) { boolean w = !wide(s); s.set(Reg.WIDE.get(), w); p.displayClientMessage(Component.translatable(w ? "ironstar.drill.wide" : "ironstar.drill.one"), true); } return InteractionResultHolder.sidedSuccess(s, l.isClientSide);
    }
    /** its charge changes with every block; the hand shouldn't bob for that */
    @Override public boolean shouldCauseReequipAnimation(ItemStack a, ItemStack b, boolean slot) { return slot || !a.is(b.getItem()); }
    @Override public boolean shouldCauseBlockBreakReset(ItemStack a, ItemStack b) { return !a.is(b.getItem()); }
    @Override public boolean isBarVisible(ItemStack s) { return true; }
    @Override public int getBarWidth(ItemStack s) { return Math.round(13f * charge(s) / holds); }
    @Override public int getBarColor(ItemStack s) { return 0xF2A33A; }
    @Override public void appendHoverText(ItemStack s, TooltipContext c, List<Component> out, TooltipFlag f) { out.add(Component.translatable("ironstar.energy", String.format("%,d", charge(s)), String.format("%,d", holds)).withColor(0xF2A33A)); }
}
