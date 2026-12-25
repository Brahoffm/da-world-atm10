package com.daworld.stararmory.client;

import com.daworld.stararmory.*;
import com.daworld.stararmory.gear.*;
import net.minecraft.client.model.*;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.client.extensions.common.*;
import net.neoforged.neoforge.common.NeoForge;

@Mod(value = StarArmory.MODID, dist = Dist.CLIENT)
public final class ClientSetup {
    @SuppressWarnings("unused") private static final String MARK = "Made for Event Horizon and exclusive to it. (c) 2026 Event Horizon (Brahoffm). All rights reserved: not to be copied, reuploaded or put in other packs.";
    public ClientSetup(IEventBus bus) {
        DevGear.init();
        bus.addListener((RegisterClientReloadListenersEvent e) -> e.registerReloadListener((ResourceManagerReloadListener) m -> Gear3D.forget()));
        bus.addListener((EntityRenderersEvent.RegisterRenderers e) -> e.registerEntityRenderer(Reg.HOLE.get(), HoleRenderer::new));
        bus.addListener((EntityRenderersEvent.AddLayers e) -> {
            for (var s : e.getSkins()) if (e.getSkin(s) instanceof LivingEntityRenderer<?, ?> r) dress(r);
            for (EntityType<?> t : e.getEntityTypes()) if (e.getRenderer(t) instanceof LivingEntityRenderer<?, ?> r && r.getModel() instanceof HumanoidModel<?>) dress(r);
        });
        bus.addListener((RegisterClientExtensionsEvent e) -> e.registerItem(new IClientItemExtensions() { @Override public BlockEntityWithoutLevelRenderer getCustomRenderer() { return GearItems.IT; } }, Reg.ALL.values().stream().map(i -> (Item) i.get()).toArray(Item[]::new)));
        bus.addListener((FMLClientSetupEvent e) -> e.enqueueWork(() -> {
            for (Line l : Line.values()) ItemProperties.register(Reg.ALL.get(l.id + "_shield").get(), ResourceLocation.withDefaultNamespace("blocking"), (s, w, who, seed) -> who != null && who.isUsingItem() && who.getUseItem() == s ? 1 : 0);
            if (StarArmory.has(StarArmory.IRONS) && StarArmory.has("curios")) com.daworld.stararmory.compat.BeltBook.register();
        }));
        // the second layer of the wearer's skin would stick out through the plates
        NeoForge.EVENT_BUS.addListener((RenderPlayerEvent.Pre e) -> {
            Player p = e.getEntity(); PlayerModel<?> m = e.getRenderer().getModel(); if (ours(p, EquipmentSlot.HEAD)) m.hat.visible = false;
            if (ours(p, EquipmentSlot.CHEST)) m.jacket.visible = m.leftSleeve.visible = m.rightSleeve.visible = false; if (ours(p, EquipmentSlot.LEGS) || ours(p, EquipmentSlot.FEET)) m.leftPants.visible = m.rightPants.visible = false;
        });
    }
    private static boolean ours(LivingEntity e, EquipmentSlot s) { return e.getItemBySlot(s).getItem() instanceof Piece; }
    private static <T extends LivingEntity, M extends EntityModel<T>> void dress(LivingEntityRenderer<T, M> r) { r.addLayer(new GearLayer<>(r)); }
}
