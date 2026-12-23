package com.daworld.ironstar.item;

import com.daworld.ironstar.Reg;
import com.daworld.ironstar.world.Scans;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;

/** driven into the ground: exact numbers for the chunk it stands in */
public class SamplerItem extends Item {
    public SamplerItem(Properties p) { super(p); }
    @Override public InteractionResult useOn(UseOnContext c) {
        if (c.getPlayer() instanceof ServerPlayer p) {
            Scans.sample(p, c.getClickedPos()); p.getCooldowns().addCooldown(this, 40); c.getItemInHand().hurtAndBreak(1, p, LivingEntity.getSlotForHand(c.getHand()));
            p.level().playSound(null, c.getClickedPos(), net.minecraft.sounds.SoundEvents.ANVIL_LAND, net.minecraft.sounds.SoundSource.PLAYERS, .4f, .6f);
        }
        return InteractionResult.sidedSuccess(c.getLevel().isClientSide);
    }
    @Override public boolean isValidRepairItem(ItemStack s, ItemStack with) { return with.is(Reg.part("ferrotite_ingot")); }
}
