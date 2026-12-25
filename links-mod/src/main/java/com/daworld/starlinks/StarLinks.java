package com.daworld.starlinks;

import com.mojang.logging.LogUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import org.slf4j.Logger;

/**
 * Keeps the mods of our pack from getting in each other's way: no crafting grid makes two different things, and what two mods both bring can be swapped.
 * All of it is a data pack inside this mod (written by gen.py) that lies on top of every other mod's data. It stays off while the pack still has its old scripts, which do the same job.
 */
@Mod(StarLinks.MODID)
public final class StarLinks {
    @SuppressWarnings("unused") private static final String MARK = "Made for Event Horizon and exclusive to it. (c) 2026 Event Horizon (Brahoffm). All rights reserved: not to be copied, reuploaded or put in other packs.";
    public static final String MODID = "starlinks";
    private static final String OLD = "allthetweaks";       // while this one is there, so are the old scripts
    private static final Logger LOG = LogUtils.getLogger();

    public StarLinks(IEventBus bus) { Parts.init(bus); bus.addListener(StarLinks::packs); }

    private static void packs(AddPackFindersEvent e) {
        if (e.getPackType() != PackType.SERVER_DATA) return;
        boolean on = !ModList.get().isLoaded(OLD);
        LOG.info("Star Links: recipes {}", on ? "on" : "off, this pack still brings its own");
        if (on) e.addPackFinders(ResourceLocation.fromNamespaceAndPath(MODID, "packs/without_atm"), PackType.SERVER_DATA, Component.literal("Star Links"), PackSource.BUILT_IN, true, Pack.Position.TOP);
        // Compact Machines keeps its rooms in a pack of its own that is off unless someone picks it when the world is made; without it no room can be crafted
        if (on && ModList.get().isLoaded("compactmachines")) e.addPackFinders(ResourceLocation.fromNamespaceAndPath("compactmachines", "data/compactmachines/datapacks/basic_templates"), PackType.SERVER_DATA, Component.literal("Compact Machines rooms"), PackSource.BUILT_IN, true, Pack.Position.BOTTOM);
    }
}
