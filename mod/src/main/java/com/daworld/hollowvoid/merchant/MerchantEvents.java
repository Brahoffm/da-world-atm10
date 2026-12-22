package com.daworld.hollowvoid.merchant;

import com.daworld.hollowvoid.ModRegistry;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/** Right-clicking him: he bows and his window opens (MerchantShop.talk). */
public final class MerchantEvents {
    @SubscribeEvent(priority = EventPriority.HIGHEST, receiveCanceled = true)
    public static void interact(PlayerInteractEvent.EntityInteract e) {
        if (!(e.getTarget() instanceof HollowMerchant m)) return;
        e.setCanceled(true);
        e.setCancellationResult(InteractionResult.SUCCESS);
        if (e.getHand() == InteractionHand.MAIN_HAND && e.getEntity() instanceof ServerPlayer p) MerchantShop.talk(p, m);
    }

    /** mod bus */
    public static void attributes(EntityAttributeCreationEvent e) { e.put(ModRegistry.HOLLOW_MERCHANT.get(), HollowMerchant.attributes().build()); }
}
