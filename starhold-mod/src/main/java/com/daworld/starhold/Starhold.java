package com.daworld.starhold;

import com.daworld.starhold.belt.BeltBE;
import com.daworld.starhold.line.Glide;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/**
 * Starhold, an original mod of the Event Horizon pack. All rights reserved.
 * <p>
 * Storage and transport for the big machines: drums, silos, docks, pipes and conveyors.
 * <p>
 * The code, the pictures, the models and the recipes were made for this mod; none of it is taken from another mod.
 */
@Mod(Starhold.MODID)
public final class Starhold {
    @SuppressWarnings("unused") private static final String MARK = "Made for Event Horizon and exclusive to it. (c) 2026 Event Horizon (Brahoffm). All rights reserved: not to be copied, reuploaded or put in other packs.";
    public static final String MODID = "starhold";
    public static ResourceLocation rl(String p) { return ResourceLocation.fromNamespaceAndPath(MODID, p); }
    public static net.minecraft.network.chat.MutableComponent tr(String k, Object... a) { return net.minecraft.network.chat.Component.translatable(MODID + "." + k, a); }
    public Starhold(IEventBus bus) { com.daworld.starhold.test.ServerCheck.init();
        Reg.init(bus); bus.addListener(Starhold::caps);
        bus.addListener((RegisterPayloadHandlersEvent e) -> e.registrar("1").playToClient(Glide.TYPE, Glide.CODEC, (m, c) -> c.enqueueWork(() -> Glide.show.accept(m))));
    }
    private static void caps(RegisterCapabilitiesEvent e) {
        e.registerBlockEntity(Capabilities.FluidHandler.BLOCK, Reg.DRUM_BE.get(), (b, d) -> b.tank);
        e.registerBlockEntity(Capabilities.FluidHandler.BLOCK, Reg.RACK_BE.get(), (b, d) -> b.all);
        e.registerBlockEntity(Capabilities.ItemHandler.BLOCK, Reg.PIPE_BE.get(), (b, d) -> d == null ? null : b.side(d));
        e.registerBlockEntity(Capabilities.FluidHandler.BLOCK, Reg.PIPE_BE.get(), (b, d) -> d == null ? null : b.side(d));
        e.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, Reg.PIPE_BE.get(), (b, d) -> d == null ? null : b.side(d));
        e.registerBlockEntity(Capabilities.ItemHandler.BLOCK, Reg.BELT_BE.get(), BeltBE::handler);
        // all over a silo, wherever a dock or pipe touches it
        e.registerBlock(Capabilities.FluidHandler.BLOCK, (l, p, s, b, d) -> { var o = com.daworld.starhold.silo.SiloBE.at(l, p); return o != null && o.stands() ? o.tank : null; }, Reg.SILO.get(), Reg.SILO_SHELL.get(), Reg.SILO_FRAME.get(), Reg.SILO_LADDER.get());
        e.registerBlockEntity(Capabilities.ItemHandler.BLOCK, Reg.SILO_BE.get(), (b, d) -> b.begun() ? null : b.parts);
        Reg.DRUMS.forEach((t, b) -> e.registerItem(Capabilities.FluidHandler.ITEM, (s, c) -> new com.daworld.starhold.store.DrumItem.Inside(s, t), b.get()));
    }
}
