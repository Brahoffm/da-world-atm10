package com.daworld.startouched.client;

import com.daworld.startouched.*;
import com.daworld.startouched.oru.Talk;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.item.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.*;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

@Mod(value = StarTouched.MODID, dist = Dist.CLIENT)
public final class ClientSetup {
    @SuppressWarnings("unused") private static final String MARK = "Made for Event Horizon and exclusive to it. (c) 2026 Event Horizon (Brahoffm). All rights reserved: not to be copied, reuploaded or put in other packs.";
    public ClientSetup(IEventBus bus) {
        DevTour.init(); Talk.show = s -> Minecraft.getInstance().setScreen(new TalkScreen(s));
        bus.addListener((RegisterMenuScreensEvent e) -> e.register(Reg.FORGE_MENU.get(), ForgeScreen::new));
        bus.addListener((EntityRenderersEvent.RegisterRenderers e) -> { e.registerBlockEntityRenderer(Reg.FORGE_BE.get(), c -> new Renderers.Forge()); e.registerEntityRenderer(Reg.KEEPER.get(), Renderers.Oru::new); e.registerEntityRenderer(Reg.HORIZON.get(), Renderers.Hole::new); });
        bus.addListener(Shimmer::register); bus.addListener((RegisterClientTooltipComponentFactoriesEvent e) -> e.register(Look.Row.class, r -> new Look.Stars(r.touch())));
        // any mod's weapon may get stars, so everything that doesn't stack is looked at; without stars it costs one look into the item
        bus.addListener((RegisterItemDecorationsEvent e) -> { for (Item i : BuiltInRegistries.ITEM) if (i.getDefaultMaxStackSize() == 1) e.register(i, Look::icon); });
        bus.addListener((FMLClientSetupEvent e) -> e.enqueueWork(() -> ItemProperties.register(Reg.COMPASS.get(), ResourceLocation.withDefaultNamespace("angle"), new CompassItemPropertyFunction((l, s, p) -> s.get(Reg.SHIP)))));
        NeoForge.EVENT_BUS.addListener(EventPriority.LOW, Look::lines); NeoForge.EVENT_BUS.addListener(EventPriority.LOW, Look::gather); NeoForge.EVENT_BUS.addListener(EventPriority.LOW, Look::color);
    }
}
