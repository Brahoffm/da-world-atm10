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
    private static void step(net.neoforged.neoforge.client.event.RegisterItemDecorationsEvent e, net.minecraft.world.level.ItemLike i, int k) {
        String s = k + "x"; e.register(i, (g, f, st, x, y) -> { var p = g.pose(); p.pushPose(); p.translate(x, y, 200); p.scale(.62f, .62f, 1); g.drawString(f, s, 0, 0, 0xFFFFFFFF, true); p.popPose(); return true; });
    }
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
            e.registerBlockEntityRenderer(Reg.LANTERN_BE.get(), c -> new MachineRenderer<>(MachineRenderer::lantern));
            e.registerBlockEntityRenderer(Reg.RIFT_BE.get(), c -> new MachineRenderer<>(MachineRenderer::rift));
            e.registerBlockEntityRenderer(Reg.FORGE_BE.get(), c -> new MachineRenderer<>(MachineRenderer::forge));
            e.registerBlockEntityRenderer(Reg.REACTOR_BE.get(), c -> new MachineRenderer<>(MachineRenderer::reactor));
            e.registerBlockEntityRenderer(Reg.WONDER_BE.get(), c -> new WonderRenderer());
            e.registerBlockEntityRenderer(Reg.DOME_BE.get(), c -> new MachineRenderer<>(MachineRenderer::dome));
        });
        modBus.addListener((EntityRenderersEvent.AddLayers e) -> {
            for (var s : e.getSkins()) if (e.getSkin(s) instanceof net.minecraft.client.renderer.entity.player.PlayerRenderer r) r.addLayer(new CrownLayer<>(r));
            if (e.getRenderer(net.minecraft.world.entity.EntityType.ARMOR_STAND) instanceof net.minecraft.client.renderer.entity.ArmorStandRenderer r) r.addLayer(new CrownLayer<>(r));
        });
        com.daworld.starwrought.creative.HorizonKey.open = h -> net.minecraft.client.Minecraft.getInstance().setScreen(new KeyScreen(h));
        modBus.addListener((RegisterMenuScreensEvent e) -> e.register(Reg.MENU.get(), MachineScreen::new));
        // which step it is, small in the corner of the icon
        modBus.addListener((net.neoforged.neoforge.client.event.RegisterItemDecorationsEvent e) -> { for (var l : Reg.KINDS.values()) for (int k = 1; k < l.size(); k++) step(e, l.get(k), k); step(e, Reg.BLACK_HOLE_1, 1); });
        // Inventory Tweaks puts its sort button on every container window; it would cover the runes
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, (ScreenEvent.Init.Post e) -> {
            if (e.getScreen() instanceof MachineScreen) List.copyOf(e.getListenersList()).stream().filter(l -> l.getClass().getName().startsWith("invtweaks.")).forEach(e::removeListener);
        });
        DevShowcase.init();
    }
}
