package com.daworld.stellarores;

import com.daworld.stellarores.Mat.Kind;
import com.daworld.stellarores.Mat.Rock;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.*;

import java.util.*;
import java.util.function.Supplier;

/** Everything the mod adds. */
public final class Reg {
    static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(StellarOres.MODID);
    static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(StellarOres.MODID);
    static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, StellarOres.MODID);
    static final DeferredRegister<net.minecraft.world.level.block.entity.BlockEntityType<?>> BES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, StellarOres.MODID);
    static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(Registries.FEATURE, StellarOres.MODID);

    /** by name, in the order they are shown */
    public static final Map<String, DeferredBlock<? extends Block>> B = new LinkedHashMap<>();
    public static final Map<String, DeferredItem<? extends Item>> I = new LinkedHashMap<>();
    private static void block(String id, Supplier<? extends Block> b) { var r = BLOCKS.register(id, b); B.put(id, r); I.put(id, ITEMS.registerSimpleBlockItem(r)); }
    private static void item(String id) { I.put(id, ITEMS.registerSimpleItem(id, id.startsWith("netherite") ? new Item.Properties().fireResistant() : new Item.Properties())); }

    private static BlockBehaviour.Properties ore(Rock r) {
        var p = BlockBehaviour.Properties.of().requiresCorrectToolForDrops();
        return switch (r) {
            case STONE -> p.mapColor(MapColor.STONE).strength(3, 3);
            case DEEPSLATE -> p.mapColor(MapColor.DEEPSLATE).strength(4.5f, 3).sound(SoundType.DEEPSLATE);
            case NETHER -> p.mapColor(MapColor.NETHER).strength(3, 3).sound(SoundType.NETHER_ORE);
            case END -> p.mapColor(MapColor.SAND).strength(3, 9);
            case BELT -> p.mapColor(MapColor.TERRACOTTA_CYAN).strength(4.5f, 9).sound(SoundType.DEEPSLATE);
        };
    }
    static {
        I.put("star_hammer", ITEMS.registerItem("star_hammer", HammerItem::new, new Item.Properties().durability(192)));
        for (Mat m : Mat.values()) for (Rock r : Rock.values()) if (m.rocks.indexOf(r.in) >= 0)
            block(r.prefix + m.id() + "_ore", () -> new DropExperienceBlock(m.kind == Kind.MINERAL || m.kind == Kind.GEM ? UniformInt.of(1, 4) : ConstantInt.of(0), ore(r)));
        block("star_heart", () -> new StarHeartBlock(BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ).strength(6, 1200).requiresCorrectToolForDrops().sound(SoundType.AMETHYST).lightLevel(s -> 15)));
        block("meteorite", () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(3, 9).requiresCorrectToolForDrops().sound(SoundType.NETHERITE_BLOCK)));
        for (Mat m : Mat.values()) {
            String n = m.id(); boolean metal = m.kind == Kind.METAL, whole = metal || m.kind == Kind.ALLOY;
            if (metal) { item("raw_" + n); block("raw_" + n + "_block", () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.RAW_IRON).strength(5, 6).requiresCorrectToolForDrops())); }
            if (m.kind == Kind.MINERAL || m.kind == Kind.GEM) { item(n); if (m.kind == Kind.GEM) item(n + "_dust"); block(n + "_block", () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ).strength(2, 3).requiresCorrectToolForDrops().sound(SoundType.CALCITE))); continue; }
            if (whole) item(n + "_ingot");
            if (whole || m == Mat.COPPER || m == Mat.NETHERITE) item(n + "_nugget");
            item(n + "_dust"); if (m.kind == Kind.DUST) continue;
            for (String f : List.of("plate", "gear", "rod")) item(n + "_" + f);
            if (whole) block(n + "_block", () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(5, 6).requiresCorrectToolForDrops().sound(SoundType.METAL)));
        }
    }
    public static final Supplier<net.minecraft.world.level.block.entity.BlockEntityType<StarHeartBlock.Beam>> BEAM = BES.register("star_heart", () -> net.minecraft.world.level.block.entity.BlockEntityType.Builder.of(StarHeartBlock.Beam::new, B.get("star_heart").get()).build(null));
    public static final Supplier<Feature<NoneFeatureConfiguration>> FALLEN_STAR = FEATURES.register("fallen_star", FallenStar::new);
    public static final Supplier<CreativeModeTab> TAB = TABS.register("main", () -> CreativeModeTab.builder().title(Component.translatable("itemGroup.stellarores")).icon(() -> I.get("end_iridium_ore").toStack())
            .displayItems((p, o) -> I.values().forEach(o::accept)).build());

    static void init(IEventBus bus) { BLOCKS.register(bus); ITEMS.register(bus); TABS.register(bus); FEATURES.register(bus); BES.register(bus); }
}
