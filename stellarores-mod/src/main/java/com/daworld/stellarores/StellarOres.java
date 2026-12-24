package com.daworld.stellarores;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(StellarOres.MODID)
public final class StellarOres {
    public static final String MODID = "stellarores";
    public static ResourceLocation rl(String p) { return ResourceLocation.fromNamespaceAndPath(MODID, p); }
    public StellarOres(IEventBus bus) { Reg.init(bus); com.daworld.stellarores.test.PackCheck.init(); }
}
