package com.daworld.ironstar.item;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;

/** clogs up in the Ore Washer; right-click on water washes it clean */
public class FilterItem extends Item {
    public FilterItem(Properties p) { super(p); }
    @Override public InteractionResultHolder<ItemStack> use(Level l, Player p, InteractionHand h) {
        ItemStack s = p.getItemInHand(h); if (!s.isDamaged()) return InteractionResultHolder.pass(s); var hit = getPlayerPOVHitResult(l, p, ClipContext.Fluid.ANY);
        if (hit.getType() != HitResult.Type.BLOCK || !l.getFluidState(hit.getBlockPos()).is(FluidTags.WATER)) return InteractionResultHolder.pass(s);
        if (!l.isClientSide) { s.setDamageValue(0); l.playSound(null, p.blockPosition(), SoundEvents.GENERIC_SPLASH, SoundSource.PLAYERS, .5f, 1.4f); } return InteractionResultHolder.sidedSuccess(s, l.isClientSide);
    }
}
