package com.daworld.vault.client;

import com.daworld.vault.ModRegistry;
import com.daworld.vault.bank.BankNet;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;

import java.util.List;

public final class ClientSetup {
    public static void init(IEventBus modBus) {
        BankNet.clientShow = BankScreen::show;
        modBus.addListener((EntityRenderersEvent.RegisterRenderers e) -> {
            e.registerEntityRenderer(ModRegistry.NYX.get(), c -> new BankerRenderer(c, "nyx"));
            e.registerEntityRenderer(ModRegistry.ORION.get(), c -> new BankerRenderer(c, "orion"));
        });
        modBus.addListener((RegisterMenuScreensEvent e) -> e.register(ModRegistry.BANK_MENU.get(), BankScreen::new));
        // Inventory Tweaks puts its sort button on every container window, where it covers the tabs and Orion's text; the bank has its own Sort
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, (ScreenEvent.Init.Post e) -> {
            if (e.getScreen() instanceof BankScreen)
                List.copyOf(e.getListenersList()).stream().filter(l -> l.getClass().getName().startsWith("invtweaks.")).forEach(e::removeListener);
        });
    }
}