package com.daworld.starhold.client;

import com.daworld.starhold.Reg;
import com.daworld.starhold.Starhold;
import com.daworld.starhold.line.PipeBE;
import net.minecraft.core.Direction;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.*;

@Mod(value = Starhold.MODID, dist = Dist.CLIENT)
public final class ClientSetup {
    @SuppressWarnings("unused") private static final String MARK = "Made for Event Horizon and exclusive to it. (c) 2026 Event Horizon (Brahoffm). All rights reserved: not to be copied, reuploaded or put in other packs.";
    /** a head's colour says which way it is set */
    static final int[] MODE = {0xF2A33A, 0x4FC3F7, 0x7CE08A, 0x59656E};
    public ClientSetup(IEventBus bus) {
        DevTour.init(); Glides.init();
        bus.addListener((RegisterMenuScreensEvent e) -> { e.register(Reg.HEAD_MENU.get(), HeadScreen::new); e.register(Reg.SILO_MENU.get(), SiloScreen::new); e.register(Reg.SORTER_MENU.get(), SorterScreen::new); });
        bus.addListener((EntityRenderersEvent.RegisterRenderers e) -> { e.registerBlockEntityRenderer(Reg.SILO_BE.get(), c -> new SiloArt()); e.registerBlockEntityRenderer(Reg.DRUM_BE.get(), c -> new Renderers.Drum()); e.registerBlockEntityRenderer(Reg.RACK_BE.get(), c -> new Renderers.Rack()); e.registerBlockEntityRenderer(Reg.STAND_BE.get(), c -> new Renderers.Stand()); e.registerBlockEntityRenderer(Reg.BELT_BE.get(), c -> new Renderers.Belt()); });
        bus.addListener((ModelEvent.RegisterAdditional e) -> e.register(Glides.SHIP));
        bus.addListener((RegisterColorHandlersEvent.Block e) -> e.register((s, l, p, i) -> l != null && p != null && i >= 0 && i < 6 && l.getBlockEntity(p) instanceof PipeBE b ? 0xFF000000 | MODE[b.head(Direction.values()[i]).mode.ordinal()] : 0xFF000000 | MODE[0], Reg.DOCKS.values().stream().map(net.neoforged.neoforge.registries.DeferredBlock::get).toArray(net.minecraft.world.level.block.Block[]::new)));
    }
}
