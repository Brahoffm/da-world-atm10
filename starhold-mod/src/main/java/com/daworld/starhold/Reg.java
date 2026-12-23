package com.daworld.starhold;

import com.daworld.starhold.belt.*;
import com.daworld.starhold.line.*;
import com.daworld.starhold.store.*;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.neoforged.neoforge.registries.*;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Supplier;

/** Everything the mod adds. */
public final class Reg {
    static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Starhold.MODID);
    static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Starhold.MODID);
    static final DeferredRegister<BlockEntityType<?>> BES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, Starhold.MODID);
    static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, Starhold.MODID);
    static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Starhold.MODID);
    static final DeferredRegister.DataComponents DATA = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, Starhold.MODID);

    /** what a drum holds, what it is locked to, and what a Line Key has copied */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<SimpleFluidContent>> CONTENT = DATA.registerComponentType("content", b -> b.persistent(SimpleFluidContent.CODEC).networkSynchronized(SimpleFluidContent.STREAM_CODEC)),
            LOCK = DATA.registerComponentType("lock", b -> b.persistent(SimpleFluidContent.CODEC).networkSynchronized(SimpleFluidContent.STREAM_CODEC));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<CustomData>> COPIED = DATA.registerComponentType("copied", b -> b.persistent(CustomData.CODEC).networkSynchronized(CustomData.STREAM_CODEC));
    /** the dock a Line Key links from */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<net.minecraft.core.GlobalPos>> FROM = DATA.registerComponentType("from", b -> b.persistent(net.minecraft.core.GlobalPos.CODEC).networkSynchronized(net.minecraft.core.GlobalPos.STREAM_CODEC));
    public static final TagKey<Item> SINGULARITIES = ItemTags.create(Starhold.rl("singularities"));

    static BlockBehaviour.Properties metal() { return BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(2.5f, 8f).sound(SoundType.NETHERITE_BLOCK).noOcclusion().isRedstoneConductor((s, l, p) -> false).isSuffocating((s, l, p) -> false).isViewBlocking((s, l, p) -> false).isValidSpawn((s, l, p, e) -> false); }
    static <B extends Block> DeferredBlock<B> block(String id, Supplier<B> b) { DeferredBlock<B> r = BLOCKS.register(id, b); ITEMS.registerSimpleBlockItem(r); return r; }

    public static final Map<Tier, DeferredBlock<DrumBlock>> DRUMS = new EnumMap<>(Tier.class);
    public static final Map<Tier, DeferredItem<KitItem>> KITS = new EnumMap<>(Tier.class);
    static {
        for (Tier t : Tier.values()) { DeferredBlock<DrumBlock> b = BLOCKS.register(t.id() + "_drum", () -> new DrumBlock(metal(), t)); ITEMS.registerItem(t.id() + "_drum", p -> new DrumItem(b.get(), p.stacksTo(16))); DRUMS.put(t, b); }
        for (Tier t : Tier.values()) if (t.ordinal() > 0) KITS.put(t, ITEMS.registerItem(t.id() + "_kit", p -> new KitItem(p, t)));
    }
    public static final DeferredBlock<RackBlock> RACK = block("drum_rack", () -> new RackBlock(metal()));
    public static final DeferredBlock<StandBlock> STAND = block("singularity_stand", () -> new StandBlock(metal().lightLevel(s -> s.getValue(StandBlock.FULL) ? 12 : 0)));
    /** a dock and a belt for every step. The two boxes keep up with the fastest belt */
    public static final Map<Tier, DeferredBlock<PipeBlock>> DOCKS = new EnumMap<>(Tier.class);
    public static final Map<Tier, DeferredBlock<BeltBlock>> BELTS = new EnumMap<>(Tier.class);
    static { for (Tier t : Tier.values()) DOCKS.put(t, block(t.id() + "_dock", () -> new PipeBlock(metal().strength(1.2f, 6f).randomTicks(), t))); for (Tier t : Tier.values()) BELTS.put(t, block(t.id() + "_belt", () -> new BeltBlock(metal().strength(1.2f, 6f), t, BeltBlock.Kind.BELT))); }
    public static final DeferredBlock<PipeBlock> PIPE = DOCKS.get(Tier.RIGSTEEL);
    public static final DeferredBlock<BeltBlock> BELT = BELTS.get(Tier.RIGSTEEL), SPLITTER = block("belt_splitter", () -> new BeltBlock(metal(), Tier.SINGULARITY, BeltBlock.Kind.SPLITTER)), SORTER = block("belt_sorter", () -> new BeltBlock(metal(), Tier.SINGULARITY, BeltBlock.Kind.SORTER));

    /** a silo: the controller, and the three blocks it builds with, which nobody can hold */
    public static final DeferredBlock<com.daworld.starhold.silo.SiloBlock> SILO = BLOCKS.register("silo_controller", () -> new com.daworld.starhold.silo.SiloBlock(metal()));
    static { ITEMS.registerItem("silo_controller", p -> new BlockItem(SILO.get(), p.stacksTo(1))); }
    private static BlockBehaviour.Properties wall() { return metal().strength(-1, 3_600_000).noLootTable().dynamicShape().randomTicks().pushReaction(net.minecraft.world.level.material.PushReaction.BLOCK); }
    public static final DeferredBlock<com.daworld.starhold.silo.SiloBlock.Shell> SILO_SHELL = BLOCKS.register("silo_shell", () -> new com.daworld.starhold.silo.SiloBlock.Shell(wall())), SILO_LADDER = BLOCKS.register("silo_ladder", () -> new com.daworld.starhold.silo.SiloBlock.Shell(wall()));
    public static final DeferredBlock<com.daworld.starhold.silo.SiloBlock.Frame> SILO_FRAME = BLOCKS.register("silo_frame", () -> new com.daworld.starhold.silo.SiloBlock.Frame(wall().lightLevel(s -> s.getValue(com.daworld.starhold.silo.SiloBlock.Frame.KIND) == com.daworld.starhold.silo.Silo.HOT ? 12 : 6)));

    public static final DeferredItem<LineKeyItem> KEY = ITEMS.registerItem("line_key", p -> new LineKeyItem(p.stacksTo(1)));
    public static final DeferredItem<Item> BLANK = ITEMS.registerSimpleItem("blank_card");
    public static final Map<Card, DeferredItem<Card.CardItem>> CARDS = new EnumMap<>(Card.class);
    static { for (Card c : Card.values()) CARDS.put(c, ITEMS.registerItem(c.id() + "_card", p -> new Card.CardItem(p, c))); }

    /** how far shuttles fly */
    public static final Map<Tier, DeferredItem<ChipItem>> CHIPS = new EnumMap<>(Tier.class);
    static { for (Tier t : Tier.values()) CHIPS.put(t, ITEMS.registerItem(t.id() + "_chip", p -> new ChipItem(p.stacksTo(16), t))); }

    static Block[] drums() { return DRUMS.values().stream().map(DeferredBlock::get).toArray(Block[]::new); }
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DrumBE>> DRUM_BE = BES.register("drum", () -> BlockEntityType.Builder.of(DrumBE::new, drums()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RackBE>> RACK_BE = BES.register("drum_rack", () -> BlockEntityType.Builder.of(RackBE::new, RACK.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<StandBE>> STAND_BE = BES.register("singularity_stand", () -> BlockEntityType.Builder.of(StandBE::new, STAND.get()).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PipeBE>> PIPE_BE = BES.register("line", () -> BlockEntityType.Builder.of(PipeBE::new, DOCKS.values().stream().map(DeferredBlock::get).toArray(Block[]::new)).build(null));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BeltBE>> BELT_BE = BES.register("belt", () -> BlockEntityType.Builder.of(BeltBE::new, java.util.stream.Stream.concat(BELTS.values().stream(), java.util.stream.Stream.of(SPLITTER, SORTER)).map(DeferredBlock::get).toArray(Block[]::new)).build(null));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<com.daworld.starhold.silo.SiloBE>> SILO_BE = BES.register("silo", () -> BlockEntityType.Builder.of(com.daworld.starhold.silo.SiloBE::new, SILO.get()).build(null));
    public static final DeferredHolder<MenuType<?>, MenuType<com.daworld.starhold.silo.SiloMenu>> SILO_MENU = MENUS.register("silo", () -> IMenuTypeExtension.create(com.daworld.starhold.silo.SiloMenu::client));
    public static final DeferredHolder<MenuType<?>, MenuType<HeadMenu>> HEAD_MENU = MENUS.register("line_head", () -> IMenuTypeExtension.create(HeadMenu::client));
    public static final DeferredHolder<MenuType<?>, MenuType<SorterMenu>> SORTER_MENU = MENUS.register("belt_sorter", () -> IMenuTypeExtension.create(SorterMenu::client));
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB = TABS.register("main", () -> CreativeModeTab.builder().title(Component.translatable("itemGroup.starhold")).icon(() -> new ItemStack(DRUMS.get(Tier.RIGSTEEL).get())).displayItems((p, out) -> ITEMS.getEntries().forEach(i -> out.accept(i.get()))).build());

    static void init(IEventBus bus) { for (DeferredRegister<?> r : new DeferredRegister<?>[]{DATA, BLOCKS, ITEMS, BES, MENUS, TABS}) r.register(bus); }
}
