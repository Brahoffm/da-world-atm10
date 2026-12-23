package com.daworld.ironstar;

import com.daworld.ironstar.item.Wearables;
import com.daworld.ironstar.net.Net;
import com.daworld.ironstar.world.Scans;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;

/** Resource generation: find it, reach it, bring it up. Stage 1 is the prospector's kit. */
@Mod(IronStar.MODID)
public final class IronStar {
    public static final String MODID = "ironstar";
    public static ResourceLocation rl(String p) { return ResourceLocation.fromNamespaceAndPath(MODID, p); }

    public IronStar(IEventBus bus) {
        Reg.register(bus);
        bus.addListener(Net::register);
        bus.addListener((net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent e) -> e.enqueueWork(() -> { Reg.meet(); Reg3.meet(); Reg4.meet(); }));
        NeoForge.EVENT_BUS.addListener(Scans::tick);
        NeoForge.EVENT_BUS.addListener(Scans::left);
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.server.ServerStoppedEvent e) -> { com.daworld.ironstar.world.Fleet.clear(); com.daworld.ironstar.world.Belt.clear(); });
        com.daworld.ironstar.world.Belt.init();
        NeoForge.EVENT_BUS.addListener(Wearables::tick); com.daworld.ironstar.item.Suits.init(); NeoForge.EVENT_BUS.addListener(com.daworld.ironstar.machine.BeaconBE::spawn);
        if (FMLEnvironment.dist == Dist.CLIENT) com.daworld.ironstar.client.ClientSetup.init(bus);
    }
}
