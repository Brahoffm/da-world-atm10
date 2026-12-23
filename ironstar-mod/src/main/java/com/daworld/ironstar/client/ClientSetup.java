package com.daworld.ironstar.client;

import com.daworld.ironstar.Reg;
import com.daworld.ironstar.Reg3;
import com.daworld.ironstar.IronStar;
import com.daworld.ironstar.block.MufflerBlock;
import com.mojang.blaze3d.shaders.FogShape;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import org.joml.Vector3f;

import java.util.List;

public final class ClientSetup {
    public static void init(IEventBus bus) {
        DevTour.init(); com.daworld.ironstar.compat.JeiOrder.mend();
        bus.addListener((net.neoforged.neoforge.client.event.RegisterDimensionSpecialEffectsEvent e) -> e.register(IronStar.rl("shattered_belt"), new BeltSky()));
        bus.addListener((RegisterMenuScreensEvent e) -> { e.register(Reg.HEAT_MENU.get(), HeatScreen::new); e.register(Reg.BENCH_MENU.get(), BenchScreen::new); e.register(Reg.RIG_MENU.get(), RigScreen::new); e.register(Reg3.WORKS_MENU.get(), WorksScreen::new); e.register(Reg3.DEPOT_MENU.get(), DepotScreen::new); e.register(Reg3.ROOM_MENU.get(), RoomScreen::new); e.register(Reg3.PLAN_MENU.get(), PlanScreen::new); e.register(com.daworld.ironstar.Reg4.REACTOR_MENU.get(), ReactorScreen::new); e.register(com.daworld.ironstar.Reg5.PLATFORM_MENU.get(), PlatformScreen::new); e.register(com.daworld.ironstar.Reg6.EATER_MENU.get(), EaterScreen::new); e.register(com.daworld.ironstar.Reg7.FAULT_MENU.get(), FaultScreen::new); });
        bus.addListener((EntityRenderersEvent.RegisterRenderers e) -> { e.registerBlockEntityRenderer(Reg.CRUSHER_BE.get(), c -> new Renderers.Crusher()); e.registerBlockEntityRenderer(Reg.CRUCIBLE_BE.get(), c -> new Renderers.Crucible()); e.registerBlockEntityRenderer(Reg.TANK_BE.get(), c -> new Renderers.Tank()); e.registerBlockEntityRenderer(Reg.RIG_BE.get(), c -> new RigArt());
            for (var t : List.of(com.daworld.ironstar.Reg4.REACTOR_BE, com.daworld.ironstar.Reg4.CLASH_BE, com.daworld.ironstar.Reg4.BEACON_BE, com.daworld.ironstar.Reg4.GATE_BE)) e.registerBlockEntityRenderer(t.get(), c -> art());
            e.registerBlockEntityRenderer(Reg3.PLANT_BE.get(), c -> art()); e.registerBlockEntityRenderer(Reg3.ENGINE_BE.get(), c -> art()); e.registerBlockEntityRenderer(Reg3.STATION_BE.get(), c -> art()); e.registerBlockEntityRenderer(Reg3.ROOM_BE.get(), c -> art()); e.registerBlockEntityRenderer(Reg3.DEPOT_BE.get(), c -> art()); e.registerBlockEntityRenderer(Reg3.HOLO_BE.get(), c -> new WorksArt.Holo()); e.registerBlockEntityRenderer(Reg3.BATTERY_BE.get(), c -> new WorksArt.Bars()); e.registerBlockEntityRenderer(com.daworld.ironstar.Reg5.PLATFORM_BE.get(), c -> new PlatformArt()); e.registerBlockEntityRenderer(com.daworld.ironstar.Reg6.EATER_BE.get(), c -> new EaterArt()); e.registerBlockEntityRenderer(com.daworld.ironstar.Reg7.FAULT_BE.get(), c -> new FaultArt()); });
        bus.addListener((ModelEvent.RegisterAdditional e) -> { e.register(Renderers.CRANK); RigArt.models().forEach(e::register); WorksArt.models().forEach(e::register); });
        bus.addListener((RegisterClientExtensionsEvent e) -> { liquid(e, Reg.SEEP, new Vector3f(.05f, .16f, .08f), 6); liquid(e, Reg.TAR, new Vector3f(.03f, .025f, .02f), 1.6f); liquid(e, Reg.BITE, new Vector3f(.55f, .6f, .12f), 5); liquid(e, Reg.MUD, new Vector3f(.2f, .15f, .1f), 1.6f); liquid(e, Reg.CRUDE, new Vector3f(.05f, .03f, .02f), 2);
            liquid(e, Reg.GAS, new Vector3f(.6f, .7f, .7f), 12); liquid(e, Reg.BRINE, new Vector3f(.3f, .45f, .5f), 12); liquid(e, Reg.VARNISH, new Vector3f(.6f, .32f, .05f), 3); liquid(e, Reg.TARFIRE, new Vector3f(1f, .55f, .12f), 1.5f);
            liquid(e, Reg3.LIFT_GAS, new Vector3f(.75f, .8f, .95f), 14); liquid(e, Reg3.COMPRESSED, new Vector3f(.55f, .75f, .85f), 8); liquid(e, Reg3.CONDENSATE, new Vector3f(.75f, .7f, .4f), 10); liquid(e, Reg3.RIG_FUEL, new Vector3f(.65f, .3f, .08f), 6); liquid(e, Reg3.BOOSTED, new Vector3f(.75f, .2f, .5f), 6); liquid(e, Reg3.HEAVY_TAR, new Vector3f(.02f, .02f, .02f), 1.2f);
            liquid(e, Reg3.CLEARSEEP, new Vector3f(.4f, .8f, .55f), 14); liquid(e, Reg3.HEAVY_MUD, new Vector3f(.12f, .1f, .12f), 1.4f); liquid(e, Reg3.BITE_MUD, new Vector3f(.4f, .38f, .1f), 1.6f); liquid(e, Reg3.COREMELT, new Vector3f(1f, .92f, .75f), 1.2f); liquid(e, com.daworld.ironstar.Reg6.SUNMELT, new Vector3f(.95f, .75f, 1f), 1.2f); liquid(e, com.daworld.ironstar.Reg7.SHALE, new Vector3f(.16f, .1f, .05f), 2); liquid(e, com.daworld.ironstar.Reg7.LITHIUM, new Vector3f(.75f, .45f, .55f), 12); liquid(e, com.daworld.ironstar.Reg7.NEBULA, new Vector3f(.5f, .25f, .75f), 10); liquid(e, com.daworld.ironstar.Reg7.FAULTLIGHT, new Vector3f(.45f, 1f, .6f), 3); liquid(e, com.daworld.ironstar.Reg7.FAULT_FUEL, new Vector3f(.5f, .8f, .25f), 6);
            liquid(e, com.daworld.ironstar.Reg4.DUSKWATER, new Vector3f(.06f, .03f, .14f), 5); });
        bus.addListener((FMLClientSetupEvent e) -> e.enqueueWork(() -> { for (Reg.Liquid l : List.of(Reg.SEEP, Reg.BITE, Reg.BRINE, Reg.VARNISH, Reg.GAS, Reg3.LIFT_GAS, Reg3.COMPRESSED, Reg3.CONDENSATE, Reg3.RIG_FUEL, Reg3.BOOSTED, Reg3.CLEARSEEP, com.daworld.ironstar.Reg4.DUSKWATER, com.daworld.ironstar.Reg7.LITHIUM, com.daworld.ironstar.Reg7.NEBULA, com.daworld.ironstar.Reg7.FAULTLIGHT, com.daworld.ironstar.Reg7.FAULT_FUEL)) { ItemBlockRenderTypes.setRenderLayer(l.still().get(), RenderType.translucent()); ItemBlockRenderTypes.setRenderLayer(l.flowing().get(), RenderType.translucent()); } }));
        // a Muffler near by swallows the sounds of blocks
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.client.event.sound.PlaySoundEvent e) -> { var s = e.getSound(); if (s != null && s.getSource() == net.minecraft.sounds.SoundSource.BLOCKS && !s.isRelative() && MufflerBlock.quiet(s.getX(), s.getY(), s.getZ())) e.setSound(null); });
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent.LoggingOut e) -> { MufflerBlock.NEAR.clear(); com.daworld.ironstar.block.LampBlock.NEAR.clear(); }); Sight.init();
        // the books that Starwrought and Hollow Void had of their own open the one about everything
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickItem e) -> {
            if (!e.getLevel().isClientSide) return; String id = BuiltInRegistries.ITEM.getKey(e.getItemStack().getItem()).toString(); String mod = id.equals("starwrought:machine_guide") ? "starwrought" : id.equals("dwquests:hollow_guide") ? "dwquests" : null;
            if (mod != null && GuideScreen.openBook(mod)) { e.setCancellationResult(net.minecraft.world.InteractionResult.SUCCESS); e.setCanceled(true); }
        });
        // one line of help under every item that has one, "tip.ironstar.<id>" in the language file
        NeoForge.EVENT_BUS.addListener((ItemTooltipEvent e) -> {
            if (com.daworld.ironstar.machine.Catalyst.of(e.getItemStack()) != null) e.getToolTip().add(Component.translatable("ironstar.catalyst.item").withColor(Ui.VIOLET));
            ResourceLocation id = BuiltInRegistries.ITEM.getKey(e.getItemStack().getItem()); if (!id.getNamespace().equals(IronStar.MODID)) return;
            String k = "tip.ironstar." + id.getPath(); if (net.minecraft.client.resources.language.I18n.exists(k)) e.getToolTip().add(1, Component.translatable(k).withColor(0x9AA7B0));
        });
    }
    @SuppressWarnings({"unchecked", "rawtypes"}) private static <T extends net.minecraft.world.level.block.entity.BlockEntity> net.minecraft.client.renderer.blockentity.BlockEntityRenderer<T> art() { return (net.minecraft.client.renderer.blockentity.BlockEntityRenderer) new WorksArt(); }
    private static void liquid(RegisterClientExtensionsEvent e, Reg.Liquid l, Vector3f fog, float far) {
        ResourceLocation still = IronStar.rl("block/" + l.id() + "_still"), flow = IronStar.rl("block/" + l.id() + "_flow");
        e.registerFluidType(new IClientFluidTypeExtensions() {
            @Override public ResourceLocation getStillTexture() { return still; }
            @Override public ResourceLocation getFlowingTexture() { return flow; }
            @Override public Vector3f modifyFogColor(Camera c, float pt, ClientLevel lv, int d, float dark, Vector3f was) { return fog; }
            @Override public void modifyFogRender(Camera c, FogRenderer.FogMode m, float d, float pt, float near, float f, FogShape s) { RenderSystem.setShaderFogStart(0); RenderSystem.setShaderFogEnd(far); }
        }, l.type().get());
    }
}
