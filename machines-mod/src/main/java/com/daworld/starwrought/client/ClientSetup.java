package com.daworld.starwrought.client;

import com.daworld.starwrought.Reg;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;

import java.util.List;

public final class ClientSetup {
    public static void init(IEventBus modBus) {
        modBus.addListener((EntityRenderersEvent.RegisterRenderers e) -> {
            e.registerBlockEntityRenderer(Reg.SIEVE_BE.get(), c -> new MachineRenderer<>(MachineRenderer::sieve));
            e.registerBlockEntityRenderer(Reg.KILN_BE.get(), c -> new MachineRenderer<>(MachineRenderer::kiln));
            e.registerBlockEntityRenderer(Reg.DRILL_BE.get(), c -> new MachineRenderer<>(MachineRenderer::drill));
            e.registerBlockEntityRenderer(Reg.CELL_BE.get(), c -> new MachineRenderer<>(MachineRenderer::cell));
            e.registerBlockEntityRenderer(Reg.FUSER_BE.get(), c -> new MachineRenderer<>(MachineRenderer::fuser));
            e.registerBlockEntityRenderer(Reg.SALVAGE_BE.get(), c -> new MachineRenderer<>(MachineRenderer::salvage));
            e.registerBlockEntityRenderer(Reg.FOUNDRY_BE.get(), c -> new MachineRenderer<>(MachineRenderer::foundry));
            e.registerBlockEntityRenderer(Reg.COLLECTOR_BE.get(), c -> new MachineRenderer<>(MachineRenderer::collector));
            e.registerBlockEntityRenderer(Reg.PRESS_BE.get(), c -> new MachineRenderer<>(MachineRenderer::press));
            e.registerBlockEntityRenderer(Reg.RIFT_BE.get(), c -> new MachineRenderer<>(MachineRenderer::rift));
            e.registerBlockEntityRenderer(Reg.FORGE_BE.get(), c -> new MachineRenderer<>(MachineRenderer::forge));
            e.registerBlockEntityRenderer(Reg.REACTOR_BE.get(), c -> new MachineRenderer<>(MachineRenderer::reactor));
            e.registerBlockEntityRenderer(Reg.DOME_BE.get(), c -> new MachineRenderer<>(MachineRenderer::dome));
        });
        modBus.addListener((RegisterMenuScreensEvent e) -> e.register(Reg.MENU.get(), MachineScreen::new));
        // Inventory Tweaks puts its sort button on every container window; it would cover the runes
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, (ScreenEvent.Init.Post e) -> {
            if (e.getScreen() instanceof MachineScreen) List.copyOf(e.getListenersList()).stream().filter(l -> l.getClass().getName().startsWith("invtweaks.")).forEach(e::removeListener);
        });
        DevShowcase.init();
    }
}
