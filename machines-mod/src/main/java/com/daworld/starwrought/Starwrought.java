package com.daworld.starwrought;

import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import org.slf4j.Logger;

/**
 * Starwrought, an original mod of the Event Horizon pack. All rights reserved.
 * <p>
 * Single blocks and multiblocks on one shared base; it stands alone, like the Vault.
 * <p>
 * The code, the pictures, the models and the recipes were made for this mod; none of it is taken from another mod.
 */
@Mod(Starwrought.MODID)
public final class Starwrought {
    @SuppressWarnings("unused") private static final String MARK = "Made for Event Horizon and exclusive to it. (c) 2026 Event Horizon (Brahoffm). All rights reserved: not to be copied, reuploaded or put in other packs.";
    public static final String MODID = "starwrought";
    public static final Logger LOG = LogUtils.getLogger();
    public static ResourceLocation rl(String path) { return ResourceLocation.fromNamespaceAndPath(MODID, path); }

    public Starwrought(IEventBus modBus, net.neoforged.fml.ModContainer mod) {
        Reg.register(modBus); mod.registerConfig(net.neoforged.fml.config.ModConfig.Type.SERVER, Config.SPEC);
        com.daworld.starwrought.singularity.Worth.init(modBus); com.daworld.starwrought.singularity.Souls.init();
        net.minecraft.world.item.crafting.ShapedRecipePattern.setCraftingSize(9, 9);        // lets recipe files hold the Star Forge's big patterns
        com.daworld.starwrought.gear.Relics.init(); com.daworld.starwrought.creative.Crown.init(); com.daworld.starwrought.creative.Unmaker.init();
        modBus.addListener(com.daworld.starwrought.creative.HorizonKey::register);
        if (FMLEnvironment.dist.isClient()) com.daworld.starwrought.client.ClientSetup.init(modBus);
    }
}
