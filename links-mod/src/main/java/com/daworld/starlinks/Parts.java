package com.daworld.starlinks;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/** The parts many mods share. One of each, so that every recipe can give and take the same one. Pictures, names and tags come from parts.py. */
final class Parts {
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(StarLinks.MODID);
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(StarLinks.MODID);
    private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, StarLinks.MODID);
    private static final String[] NAMES = {"coal_dust", "charcoal_dust", "coke_dust", "obsidian_dust", "emerald_dust", "lapis_dust", "quartz_dust", "ender_dust", "saltpeter_dust", "sawdust",
        "obsidian_plate", "silicon", "copper_wire", "electrum_wire", "aluminum_wire", "gold_wire", "iron_wire", "lead_wire", "steel_wire"};

    static void init(IEventBus bus) {
        DeferredItem<Item> icon = null;
        for (String n : NAMES) { DeferredItem<Item> i = ITEMS.registerSimpleItem(n); if (n.equals("copper_wire")) icon = i; }
        block("silicon_block", MapColor.COLOR_LIGHT_BLUE, SoundType.METAL);
        block("charcoal_block", MapColor.COLOR_BLACK, SoundType.STONE);
        DeferredItem<Item> face = icon;
        TABS.register("tab", () -> CreativeModeTab.builder().title(Component.translatable("itemGroup.starlinks")).icon(() -> face.get().getDefaultInstance())
            .displayItems((p, out) -> ITEMS.getEntries().forEach(i -> out.accept(i.get()))).build());
        ITEMS.register(bus); BLOCKS.register(bus); TABS.register(bus);
    }
    private static void block(String name, MapColor colour, SoundType sound) {
        ITEMS.registerSimpleBlockItem(BLOCKS.registerSimpleBlock(name, BlockBehaviour.Properties.of().mapColor(colour).strength(4F, 6F).requiresCorrectToolForDrops().sound(sound)));
    }
}
