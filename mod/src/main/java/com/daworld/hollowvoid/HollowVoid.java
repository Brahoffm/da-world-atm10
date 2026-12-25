package com.daworld.hollowvoid;

import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;

/**
 * Hollow Void, an original mod of the Event Horizon pack. All rights reserved.
 * <p>
 * Hollow Void. Its ID is dwquests, the namespace the KubeJS scripts already use, so existing items carry over.
 * <p>
 * The code, the pictures, the models and the recipes were made for this mod; none of it is taken from another mod. The animations run on GeckoLib, a separate library by its own makers.
 */
@Mod(HollowVoid.MODID)
public final class HollowVoid {
    @SuppressWarnings("unused") private static final String MARK = "Made for Event Horizon and exclusive to it. (c) 2026 Event Horizon (Brahoffm). All rights reserved: not to be copied, reuploaded or put in other packs.";
    public static final String MODID = "dwquests";
    public static final Logger LOG = LogUtils.getLogger();

    public static net.minecraft.resources.ResourceLocation id(String path) { return net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(MODID, path); }

    public HollowVoid(IEventBus modBus, ModContainer container) {
        ModRegistry.register(modBus);
        container.registerConfig(net.neoforged.fml.config.ModConfig.Type.SERVER, com.daworld.hollowvoid.rift.RiftConfig.SPEC);
        container.registerConfig(net.neoforged.fml.config.ModConfig.Type.SERVER, com.daworld.hollowvoid.menu.MenuConfig.SPEC, "dwquests-menu.toml");
        NeoForge.EVENT_BUS.register(com.daworld.hollowvoid.merchant.MerchantEvents.class);
        NeoForge.EVENT_BUS.register(com.daworld.hollowvoid.merchant.MerchantVisits.class);
        NeoForge.EVENT_BUS.register(com.daworld.hollowvoid.merchant.MerchantCommands.class);
        modBus.addListener(com.daworld.hollowvoid.merchant.MerchantNet::register);
        modBus.addListener(com.daworld.hollowvoid.menu.MenuNet::register);
        NeoForge.EVENT_BUS.register(com.daworld.hollowvoid.menu.DwMenu.class);
        NeoForge.EVENT_BUS.register(com.daworld.hollowvoid.util.Scheduler.class);
        NeoForge.EVENT_BUS.register(com.daworld.hollowvoid.rift.HollowRift.class);
        if (FMLEnvironment.dist.isClient()) { com.daworld.hollowvoid.client.ClientSetup.init(modBus); com.daworld.hollowvoid.client.DevShowcase.init(); }
        com.daworld.hollowvoid.util.DevWorldGen.init();
    }
}
