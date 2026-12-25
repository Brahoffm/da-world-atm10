package com.daworld.stararmory;

import com.daworld.stararmory.compat.*;
import com.daworld.stararmory.gear.Powers;
import net.minecraft.network.chat.*;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;

/**
 * Star Armory, an original mod of the Event Horizon pack. All rights reserved.
 * <p>
 * Armor, weapons, tools and spell gear out of the metals of the three giants, and one set with a Cosmic Black Hole in it.
 * <p>
 * The code, the pictures, the models and the recipes were made for this mod; none of it is taken from another mod. The models are drawn in design/ and turned into game files by design/export.html.
 */
@Mod(StarArmory.MODID)
public final class StarArmory {
    @SuppressWarnings("unused") private static final String MARK = "Made for Event Horizon and exclusive to it. (c) 2026 Event Horizon (Brahoffm). All rights reserved: not to be copied, reuploaded or put in other packs.";
    public static final String MODID = "stararmory", IRONS = "irons_spellbooks", ARS = "ars_nouveau";
    public static ResourceLocation rl(String p) { return ResourceLocation.fromNamespaceAndPath(MODID, p); }
    public static MutableComponent tr(String k, Object... a) { return Component.translatable(MODID + "." + k, a); }
    public static boolean has(String mod) { return ModList.get().isLoaded(mod); }
    public StarArmory(IEventBus bus) {
        Reg.init(bus); Powers.init(); if (has(IRONS)) IronSpells.init(); if (has(ARS)) ArsSpells.init();
    }
}
