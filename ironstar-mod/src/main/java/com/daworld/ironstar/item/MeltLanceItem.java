package com.daworld.ironstar.item;

import com.daworld.ironstar.Reg;
import com.daworld.ironstar.Reg3;
import com.daworld.ironstar.Reg4;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.templates.FluidHandlerItemStack;

import java.util.List;

/** The Melt Lance: one shot of Coremelt or Sunmelt melts a tunnel of 3x3, six blocks long. Ores come out smelted, plain rock is gone, and the walls are left smooth and dry. */
public class MeltLanceItem extends Item {
    public static final int HOLDS = 4000, SHOT = 250, LONG = 6;
    public MeltLanceItem(Properties p) { super(p); }
    public static final class Holds extends FluidHandlerItemStack {
        public Holds(ItemStack s) { super(Reg.HELD, s, HOLDS); }
        @Override public boolean canFillFluidType(FluidStack f) { return f.is(Reg3.COREMELT.still().get()) || f.is(com.daworld.ironstar.Reg6.SUNMELT.still().get()); }
        @Override public boolean isFluidValid(int t, FluidStack f) { return canFillFluidType(f); }
    }
    /** Sunmelt is so hot that half as much will do */
    public static int shot(FluidStack f) { return f.is(com.daworld.ironstar.Reg6.SUNMELT.still().get()) ? SHOT / 2 : SHOT; }
    private static boolean may(ServerPlayer p, BlockPos q, BlockState s) { return p.level().mayInteract(p, q) && p.mayBuild() && !CommonHooks.fireBlockBreak(p.level(), p.gameMode.getGameModeForPlayer(), p, q, s).isCanceled(); }
    private static boolean melts(ServerLevel l, BlockPos q, BlockState s) { float h = s.getDestroySpeed(l, q); return !s.isAir() && h >= 0 && h <= 60 && l.getBlockEntity(q) == null && (s.is(BlockTags.MINEABLE_WITH_PICKAXE) || s.is(BlockTags.MINEABLE_WITH_SHOVEL)) && !s.is(Reg4.LANCE_SPARES); }
    /** what a wall turns into, or null when it stays as it is */
    static BlockState wall(BlockState s) {
        if (!s.getFluidState().isEmpty() && s.getBlock() instanceof net.minecraft.world.level.block.LiquidBlock || s.is(BlockTags.DIRT) || s.is(BlockTags.SAND) || s.is(net.neoforged.neoforge.common.Tags.Blocks.GRAVELS)) return Blocks.SMOOTH_BASALT.defaultBlockState();
        return s.is(Blocks.DEEPSLATE) || s.is(Blocks.TUFF) ? Blocks.POLISHED_DEEPSLATE.defaultBlockState() : s.is(BlockTags.BASE_STONE_OVERWORLD) ? Blocks.SMOOTH_STONE.defaultBlockState() : s.is(BlockTags.BASE_STONE_NETHER) ? Blocks.POLISHED_BLACKSTONE.defaultBlockState() : null;
    }
    @Override public InteractionResult useOn(UseOnContext c) {
        if (c.getPlayer() == null || c.getPlayer().getCooldowns().isOnCooldown(this)) return InteractionResult.PASS; if (!(c.getPlayer() instanceof ServerPlayer p)) return InteractionResult.SUCCESS;
        ItemStack st = c.getItemInHand(); FluidStack f = FlaskItem.held(st); boolean free = p.hasInfiniteMaterials(); if (!free && f.getAmount() < shot(f)) { p.displayClientMessage(Component.translatable("ironstar.lance.empty"), true); return InteractionResult.CONSUME; }
        ServerLevel l = p.serverLevel(); BlockPos at = c.getClickedPos(); Direction d = c.getClickedFace().getOpposite(); int n = 0; ItemStack as = new ItemStack(Items.NETHERITE_PICKAXE);
        for (int k = 0; k < LONG; k++) for (int u = -2; u <= 2; u++) for (int v = -2; v <= 2; v++) {
            BlockPos q = switch (d.getAxis()) { case X -> at.offset(0, u, v); case Y -> at.offset(u, 0, v); case Z -> at.offset(u, v, 0); }; q = q.relative(d, k); BlockState s = l.getBlockState(q); if (s.isAir()) continue; boolean in = Math.abs(u) < 2 && Math.abs(v) < 2;
            if (!in) { BlockState w = wall(s); if (w != null && may(p, q, s)) l.setBlock(q, w, Block.UPDATE_ALL); continue; }
            if (s.getBlock() instanceof net.minecraft.world.level.block.LiquidBlock) { if (may(p, q, s)) l.setBlock(q, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL); continue; }
            if (!melts(l, q, s) || !may(p, q, s)) continue; n++;
            for (ItemStack o : Block.getDrops(s, l, q, null, p, as)) { if (o.is(Reg4.MELTS_AWAY)) continue; var r = l.getRecipeManager().getRecipeFor(RecipeType.SMELTING, new SingleRecipeInput(o), l); if (r.isPresent()) { ItemStack m = r.get().value().assemble(new SingleRecipeInput(o), l.registryAccess()); o = m.copyWithCount(m.getCount() * o.getCount()); } Block.popResource(l, at.relative(d.getOpposite()), o); }
            l.setBlock(q, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL); if (l.random.nextInt(3) == 0) l.sendParticles(ParticleTypes.LAVA, q.getX() + .5, q.getY() + .5, q.getZ() + .5, 2, .3, .3, .3, 0);
        }
        if (n == 0) return InteractionResult.CONSUME; if (!free) { f.shrink(shot(f)); if (f.isEmpty()) st.remove(Reg.HELD.get()); else st.set(Reg.HELD.get(), SimpleFluidContent.copyOf(f)); }
        l.playSound(null, at, SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 1, .5f); l.playSound(null, at, SoundEvents.LAVA_EXTINGUISH, SoundSource.PLAYERS, .8f, .6f); p.getCooldowns().addCooldown(this, 20); return InteractionResult.CONSUME;
    }
    @Override public boolean isBarVisible(ItemStack s) { return !FlaskItem.held(s).isEmpty(); }
    @Override public int getBarWidth(ItemStack s) { return Math.clamp(Math.round(13f * FlaskItem.held(s).getAmount() / HOLDS), 1, 13); }
    @Override public int getBarColor(ItemStack s) { return 0xFFDE78; }
    @Override public void appendHoverText(ItemStack s, TooltipContext c, List<Component> out, TooltipFlag f) { out.add(Component.translatable("ironstar.lance.shots", FlaskItem.held(s).getAmount() / shot(FlaskItem.held(s)), HOLDS / shot(FlaskItem.held(s))).withColor(0xFFDE78)); }
}
