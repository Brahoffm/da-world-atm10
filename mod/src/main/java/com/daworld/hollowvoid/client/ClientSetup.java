package com.daworld.hollowvoid.client;

import com.daworld.hollowvoid.ModRegistry;
import com.daworld.hollowvoid.scythe.ScytheCooldowns;
import com.daworld.hollowvoid.scythe.VoidScytheItem;
import net.minecraft.client.Minecraft;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterItemDecorationsEvent;

/** Client-only setup: the scythe's two cooldowns drawn over its slot (Void Harvest as a violet sweep, Rift Step as a bar). */
public final class ClientSetup {
    public static void init(IEventBus modBus) { modBus.addListener(ClientSetup::decorations); modBus.addListener(ScytheHand::register); ScytheSwingFx.init(); com.daworld.hollowvoid.client.menu.DwKeys.init(modBus);
        com.daworld.hollowvoid.merchant.MerchantNet.clientShow = MerchantScreen::show; com.daworld.hollowvoid.HollowGuideItem.open = HollowGuideScreen::open;
        modBus.addListener((net.neoforged.neoforge.client.event.EntityRenderersEvent.RegisterRenderers e) -> e.registerEntityRenderer(ModRegistry.HOLLOW_MERCHANT.get(), HollowMerchantRenderer::new));
        modBus.addListener(com.daworld.hollowvoid.client.rift.RiftRenderers::register); }

    static void decorations(RegisterItemDecorationsEvent event) {
        event.register(ModRegistry.VOID_SCYTHE.get(), (g, font, stack, x, y) -> {
            var level = Minecraft.getInstance().level;
            if (level == null) return false;
            long now = level.getGameTime();
            ScytheCooldowns cd = VoidScytheItem.cooldowns(stack);
            float h = ScytheCooldowns.left(cd.harvestStart(), cd.harvestReady(), now), r = ScytheCooldowns.left(cd.riftStart(), cd.riftReady(), now);
            if (h > 0) {
                int top = y + (int) Math.floor(16 * (1 - h));
                g.fill(net.minecraft.client.renderer.RenderType.guiOverlay(), x, top, x + 16, y + 16, 0x9A5A1E96);
            }
            if (r > 0) {
                int w = Math.max(1, Math.round(16 * r));
                g.fill(net.minecraft.client.renderer.RenderType.guiOverlay(), x, y, x + 16, y + 2, 0xFF1A0A26);
                g.fill(net.minecraft.client.renderer.RenderType.guiOverlay(), x, y, x + w, y + 2, 0xFFE0A0FF);
            }
            return false;
        });
    }
}
