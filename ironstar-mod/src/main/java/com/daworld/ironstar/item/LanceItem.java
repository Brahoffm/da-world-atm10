package com.daworld.ironstar.item;

import com.daworld.ironstar.Reg;
import com.daworld.ironstar.Reg3;
import com.daworld.ironstar.Reg4;
import com.daworld.ironstar.machine.ReactorBE;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.item.context.UseOnContext;

import java.util.List;

/** The Thermal Lance: a Cutting Torch that also thaws a frozen reactor and goes through obsidian. */
public class LanceItem extends TorchItem {
    public LanceItem(Properties p) { super(p, new Tool(List.of(Tool.Rule.minesAndDrops(Reg4.LANCE_MELTS, 160f), Tool.Rule.minesAndDrops(Reg.Tags.TORCH_CUTS, 60f)), 1f, 1)); }
    /** before the block gets the click, which would only open the window */
    @Override public InteractionResult onItemUseFirst(net.minecraft.world.item.ItemStack s, UseOnContext c) {
        var l = c.getLevel(); if (!(Reg3.big(l, c.getClickedPos()) instanceof ReactorBE r) || !r.iced()) return InteractionResult.PASS;
        if (!l.isClientSide && c.getPlayer() != null) { r.thaw(); c.getItemInHand().hurtAndBreak(20, c.getPlayer(), LivingEntity.getSlotForHand(c.getHand())); l.playSound(null, c.getClickedPos(), SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 1.4f, .6f); l.playSound(null, c.getClickedPos(), SoundEvents.BLAZE_SHOOT, SoundSource.BLOCKS, .8f, .6f); }
        return InteractionResult.sidedSuccess(l.isClientSide);
    }
    @Override public boolean isValidRepairItem(ItemStack s, ItemStack with) { return with.is(Reg.part("nightsteel_ingot")); }
}
