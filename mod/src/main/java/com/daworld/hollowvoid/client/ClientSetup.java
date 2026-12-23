package com.daworld.hollowvoid.client;

import com.daworld.hollowvoid.ModRegistry;
import net.neoforged.bus.api.IEventBus;

/** Client-only setup: keys, windows and renderers. */
public final class ClientSetup {
    public static void init(IEventBus modBus) { com.daworld.hollowvoid.client.menu.DwKeys.init(modBus);
        com.daworld.hollowvoid.merchant.MerchantNet.clientShow = MerchantScreen::show; com.daworld.hollowvoid.HollowGuideItem.open = HollowGuideScreen::open;
        modBus.addListener((net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterRenderers e) -> e.registerEntityRenderer(ModRegistry.HOLLOW_MERCHANT.get(), HollowMerchantRenderer::new));
        modBus.addListener(com.daworld.hollowvoid.client.rift.RiftRenderers::register); }
}
