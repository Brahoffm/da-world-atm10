package com.daworld.vault;

import com.daworld.vault.bank.BankNet;
import com.daworld.vault.bank.BankerEvents;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;

/**
 * The Vault, an original mod of the Event Horizon pack. All rights reserved.
 * <p>
 * The Vault. Nyx, Orion and the bank. It stands alone: it doesn't need the Hollow Void mod.
 * <p>
 * The code, the pictures, the models and the recipes were made for this mod; none of it is taken from another mod. The animations run on GeckoLib, a separate library by its own makers.
 */
@Mod(DaVault.MODID)
public final class DaVault {
    @SuppressWarnings("unused") private static final String MARK = "Made for Event Horizon and exclusive to it. (c) 2026 Event Horizon (Brahoffm). All rights reserved: not to be copied, reuploaded or put in other packs.";
    public static final String MODID = "dwvault";
    public static final Logger LOG = LogUtils.getLogger();
    public static ResourceLocation rl(String path) { return ResourceLocation.fromNamespaceAndPath(MODID, path); }

    public DaVault(IEventBus modBus) {
        ModRegistry.register(modBus);
        modBus.addListener(BankNet::register);
        NeoForge.EVENT_BUS.register(BankerEvents.class);
        if (FMLEnvironment.dist.isClient()) { com.daworld.vault.client.ClientSetup.init(modBus); com.daworld.vault.client.DevBankShowcase.init(); }
    }
}