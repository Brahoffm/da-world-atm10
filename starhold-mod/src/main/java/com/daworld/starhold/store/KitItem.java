package com.daworld.starhold.store;

import com.daworld.starhold.Reg;
import com.daworld.starhold.Starhold;
import com.daworld.starhold.Tier;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.List;

/** Lifts a drum one step, where it stands and with everything in it. */
public class KitItem extends Item {
    public final Tier to;
    public KitItem(Properties p, Tier t) { super(p); to = t; }
    private boolean fits(Tier now) { return now != null && now.ordinal() == to.ordinal() - 1; }
    @Override public InteractionResult onItemUseFirst(ItemStack s, UseOnContext c) {
        Level l = c.getLevel(); BlockPos p = c.getClickedPos(); Player who = c.getPlayer(); var be = l.getBlockEntity(p); Tier now = be instanceof DrumBE ? ((DrumBlock) be.getBlockState().getBlock()).tier : be instanceof RackBE r ? r.drum() : null; if (now == null) return InteractionResult.PASS;
        if (l.isClientSide) return InteractionResult.SUCCESS; if (!fits(now)) { if (who != null) who.displayClientMessage(Starhold.tr("kit.no", Component.translatable("block.starhold." + Tier.values()[to.ordinal() - 1].id() + "_drum")), true); return InteractionResult.CONSUME; }
        if (be instanceof RackBE r) r.upgrade(to);
        else { DrumBE d = (DrumBE) be; FluidStack f = d.tank.getFluid().copy(), k = d.tank.lock().copy(); l.setBlockAndUpdate(p, Reg.DRUMS.get(to).get().defaultBlockState().setValue(DrumBlock.FACING, d.getBlockState().getValue(DrumBlock.FACING))); if (l.getBlockEntity(p) instanceof DrumBE n) { n.tank.put(f, k); n.tank.lock(k); } }
        l.playSound(null, p, SoundEvents.SMITHING_TABLE_USE, SoundSource.BLOCKS, 1, 1); if (who == null || !who.hasInfiniteMaterials()) s.shrink(1); return InteractionResult.CONSUME;
    }
    @Override public void appendHoverText(ItemStack s, TooltipContext c, List<Component> l, TooltipFlag f) { l.add(Starhold.tr("kit.tip", Component.translatable("block.starhold." + Tier.values()[to.ordinal() - 1].id() + "_drum"), Component.translatable("block.starhold." + to.id() + "_drum")).withColor(0x93A0AA)); }
}
