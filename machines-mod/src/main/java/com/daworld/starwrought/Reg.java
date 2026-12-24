package com.daworld.starwrought;

import com.daworld.starwrought.creative.*;
import com.daworld.starwrought.machine.*;
import com.daworld.starwrought.gear.Gear;
import com.daworld.starwrought.recipe.ForgeRecipe;
import com.daworld.starwrought.recipe.MakeRecipe;
import com.daworld.starwrought.recipe.RollRecipe;
import com.daworld.starwrought.singularity.Kind;
import com.daworld.starwrought.singularity.SingularityItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Supplier;

/** Everything the mod adds. A new machine needs: a block and a block entity here, its class, and its recipes. */
public final class Reg {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Starwrought.MODID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Starwrought.MODID);
    static final DeferredRegister<BlockEntityType<?>> BES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, Starwrought.MODID);
    static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, Starwrought.MODID);
    static final DeferredRegister<RecipeType<?>> TYPES = DeferredRegister.create(Registries.RECIPE_TYPE, Starwrought.MODID);
    static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS = DeferredRegister.create(Registries.RECIPE_SERIALIZER, Starwrought.MODID);
    static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Starwrought.MODID);

    static BlockBehaviour.Properties metal() { return BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(2.5f, 8f).sound(SoundType.COPPER).requiresCorrectToolForDrops(); }
    static int lit(BlockState s) { return s.getValue(MachineBlock.LIT) ? 12 : 3; }
    static <B extends Block> DeferredBlock<B> block(String id, Supplier<B> b) { DeferredBlock<B> r = BLOCKS.register(id, b); ITEMS.registerSimpleBlockItem(r); return r; }

    // ---- early (copper) building blocks, shared by every early multiblock
    public static final DeferredBlock<Block> FRAME = block("copper_frame", () -> new Block(metal().lightLevel(s -> 4)));
    public static final DeferredBlock<Block> CASING = block("copper_casing", () -> new Block(metal()));
    public static final DeferredBlock<Block> LAMP = block("copper_lamp", () -> new Block(metal().lightLevel(s -> 14)));
    public static final DeferredBlock<Block> VENT = block("copper_vent", () -> new Block(metal()));
    public static final DeferredBlock<Block> PILLAR = block("copper_pillar", () -> new ShapedBlock(metal().noOcclusion(), Block.box(4, 0, 4, 12, 16, 12)));
    public static final DeferredBlock<Block> GLASS = block("dome_glass", () -> new TransparentBlock(BlockBehaviour.Properties.of().strength(1f, 6f).sound(SoundType.GLASS).noOcclusion()
            .isValidSpawn((s, l, p, e) -> false).isRedstoneConductor((s, l, p) -> false).isSuffocating((s, l, p) -> false).isViewBlocking((s, l, p) -> false)));
    public static final DeferredBlock<Block> CRYSTAL = block("sun_crystal", () -> new ShapedBlock(BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).strength(1f).sound(SoundType.AMETHYST_CLUSTER).noOcclusion().lightLevel(s -> 13), Block.box(3, 0, 3, 13, 14, 13)));
    public static final DeferredBlock<HatchBlock> HATCH = block("rune_hatch", () -> new HatchBlock(metal()));

    // ---- the same set for the mid (navy and gold) and late (void) multiblocks
    private static DeferredBlock<Block> pillar(String id) { return block(id, () -> new ShapedBlock(metal().noOcclusion(), Block.box(4, 0, 4, 12, 16, 12))); }
    private static DeferredBlock<Block> crystal(String id, MapColor c) { return block(id, () -> new ShapedBlock(BlockBehaviour.Properties.of().mapColor(c).strength(1f).sound(SoundType.AMETHYST_CLUSTER).noOcclusion().lightLevel(s -> 13), Block.box(3, 0, 3, 13, 14, 13))); }
    public static final DeferredBlock<Block> STAR_GLASS = block("star_glass", () -> new TransparentBlock(BlockBehaviour.Properties.of().strength(1f, 6f).sound(SoundType.GLASS).noOcclusion()
            .isValidSpawn((s, l, p, e) -> false).isRedstoneConductor((s, l, p) -> false).isSuffocating((s, l, p) -> false).isViewBlocking((s, l, p) -> false)));
    /** the blocks one stage's multiblocks are built from, and the tag of everything that counts as a casing */
    public record Tier(DeferredBlock<Block> frame, DeferredBlock<Block> casing, DeferredBlock<Block> lamp, DeferredBlock<Block> vent, DeferredBlock<Block> pillar, DeferredBlock<Block> glass, DeferredBlock<Block> crystal, DeferredBlock<HatchBlock> hatch, TagKey<Block> casings) { }
    private static TagKey<Block> casings(String n) { return TagKey.create(Registries.BLOCK, Starwrought.rl(n + "_casings")); }
    private static Tier set(String n, DeferredBlock<Block> crystal) {
        return new Tier(block(n + "_frame", () -> new Block(metal().lightLevel(s -> 4))), block(n + "_casing", () -> new Block(metal())), block(n + "_lamp", () -> new Block(metal().lightLevel(s -> 14))), block(n + "_vent", () -> new Block(metal())),
                pillar(n + "_pillar"), STAR_GLASS, crystal, block(n + "_hatch", () -> new HatchBlock(metal())), casings(n));
    }
    public static final Tier EARLY = new Tier(FRAME, CASING, LAMP, VENT, PILLAR, GLASS, CRYSTAL, HATCH, casings("copper")), MID = set("stellar", crystal("sky_crystal", MapColor.COLOR_LIGHT_BLUE)), LATE = set("void", crystal("void_crystal", MapColor.COLOR_PURPLE));
    public static Tier tier(int t) { return t == 1 ? EARLY : t == 2 ? MID : LATE; }
    // ---- machines
    public static final DeferredBlock<MachineBlock> SIEVE = block("star_sieve", () -> new MachineBlock(metal().noOcclusion().lightLevel(Reg::lit), SieveBE::new, Block.box(0, 0, 0, 16, 15, 16)));
    public static final DeferredBlock<MachineBlock> KILN = block("solar_kiln", () -> new MachineBlock(metal().noOcclusion().lightLevel(Reg::lit), KilnBE::new, Block.box(0, 0, 0, 16, 14, 16)));
    public static final DeferredBlock<MachineBlock> DRILL = block("meteor_drill", () -> new MachineBlock(metal().lightLevel(Reg::lit), DrillBE::new, Shapes.block()));
    public static final DeferredBlock<MachineBlock> DOME = block("biodome", () -> new MachineBlock(metal().lightLevel(Reg::lit), DomeBE::new, Shapes.block()));

    private static DeferredBlock<MachineBlock> single(String id, java.util.function.BiFunction<BlockPos, BlockState, ? extends MachineBE> f, int tier) { return block(id, () -> new MachineBlock(metal().noOcclusion().lightLevel(Reg::lit), f, Shapes.block(), tier)); }
    private static DeferredBlock<MachineBlock> multi(String id, java.util.function.BiFunction<BlockPos, BlockState, ? extends MachineBE> f, int tier) { return block(id, () -> new MachineBlock(metal().lightLevel(Reg::lit), f, Shapes.block(), tier)); }
    public static final DeferredBlock<MachineBlock> CELL = single("star_cell", CellBE::new, 2), FUSER = single("alloy_fuser", FuserBE::new, 2), SALVAGE = multi("salvage_beacon", SalvageBE::new, 2), FOUNDRY = multi("star_foundry", FoundryBE::new, 2);
    public static final DeferredBlock<MachineBlock> COLLECTOR = single("void_collector", CollectorBE::new, 3), PRESS = multi("singularity_press", PressBE::new, 3), LANTERN = single("soul_lantern", LanternBE::new, 3), RIFT = multi("rift_extractor", RiftBE::new, 3), FORGE = multi("star_forge", ForgeBE::new, 3), REACTOR = multi("hollow_reactor", ReactorBE::new, 3);
    // ---- our own compressed blocks: tier 1 is 8 of the block bound with a Stardust, each tier after it 9 of the one before. A new material is one more word here and in tools/machines_art.py
    public static final int TIERS = 4;
    public static final DeferredBlock<Block> STARDUST_BLOCK = block("stardust_block", () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).strength(1.5f).sound(SoundType.AMETHYST).lightLevel(s -> 9)));
    public static final Map<String, java.util.List<DeferredBlock<Block>>> COMPRESSED = new java.util.LinkedHashMap<>();
    static {
        for (String m : new String[]{"cobblestone", "iron", "copper", "gold", "stardust"}) {
            java.util.List<DeferredBlock<Block>> l = new java.util.ArrayList<>();
            for (int t = 1; t <= TIERS; t++) { float hard = 2 + t * 1.5f; l.add(block("compressed_" + m + "_" + t, () -> new Block(metal().strength(hard, 10f).sound(m.equals("cobblestone") ? SoundType.STONE : SoundType.METAL)))); }
            COMPRESSED.put(m, l);
        }
    }

    public static final DeferredItem<Item> STARDUST = ITEMS.registerSimpleItem("stardust"), ALLOY = ITEMS.registerSimpleItem("star_alloy");
    public static final DeferredItem<RuneItem> SPEED = ITEMS.registerItem("speed_rune", RuneItem::new), THRIFT = ITEMS.registerItem("thrift_rune", RuneItem::new), FORTUNE = ITEMS.registerItem("fortune_rune", RuneItem::new);

    // ---- parts, late materials, and what the Rift's bosses leave behind
    public static final DeferredItem<Item> STELLAR = ITEMS.registerSimpleItem("stellar_alloy"), CIRCUIT = ITEMS.registerSimpleItem("rune_circuit"), CORE = ITEMS.registerSimpleItem("star_core"), MATTER_ITEM = ITEMS.registerSimpleItem("void_matter"), VOID_ALLOY = ITEMS.registerSimpleItem("void_alloy");
    private static DeferredItem<Item> relic(String id) { return ITEMS.registerSimpleItem(id, new Item.Properties().rarity(net.minecraft.world.item.Rarity.EPIC).fireResistant()); }
    private static DeferredItem<Item> tipped(String id, int most) { return ITEMS.registerItem(id, p -> new Item(p) {
        @Override public void appendHoverText(net.minecraft.world.item.ItemStack s, TooltipContext c, java.util.List<net.minecraft.network.chat.Component> out, net.minecraft.world.item.TooltipFlag f) { out.add(net.minecraft.network.chat.Component.translatable(getDescriptionId() + ".tip").withColor(0x9AA0BC)); }
    }, new Item.Properties().rarity(net.minecraft.world.item.Rarity.EPIC).fireResistant().stacksTo(most)); }
    public static final DeferredItem<Item> HEART = relic("unmade_heart"), FANG = relic("devourer_fang"), MIRROR = relic("echo_mirror"), ESSENCE = relic("rift_essence");
    /** one soul: what a Soul Lantern catches, and a point of Soul in the press */
    public static final DeferredItem<Item> SOUL = ITEMS.registerSimpleItem("soul", new Item.Properties().rarity(net.minecraft.world.item.Rarity.UNCOMMON));
    private static DeferredItem<SingularityItem> singularity(String id, Kind k, int step) { return ITEMS.registerItem(id, p -> new SingularityItem(p, k, step), new Item.Properties().rarity(k != null && step > 2 ? net.minecraft.world.item.Rarity.EPIC : net.minecraft.world.item.Rarity.RARE).fireResistant()); }
    /** the five kinds, each plain and from 1x to 5x */
    public static final Map<Kind, java.util.List<DeferredItem<SingularityItem>>> KINDS = new EnumMap<>(Kind.class);
    static { for (Kind k : Kind.ALL) { java.util.List<DeferredItem<SingularityItem>> l = new java.util.ArrayList<>(); for (int s = 0; s <= Kind.STEPS; s++) l.add(singularity(k.item(s), k, s)); KINDS.put(k, l); } }
    public static final DeferredItem<Item> BLACK_HOLE = relic("black_hole_singularity"), BLACK_HOLE_1 = relic("black_hole_singularity_1");
    /** the last thing there is to make */
    public static final DeferredItem<Item> COSMIC_HOLE = tipped("cosmic_black_hole", 1);
    public static final Map<MachineRelic, DeferredItem<Item>> MACHINE_RELICS = new EnumMap<>(MachineRelic.class);
    static { for (MachineRelic r : MachineRelic.values()) MACHINE_RELICS.put(r, tipped(r.id, 64)); }
    /** the twenty from before: what players have still works, but they can't be made any more */
    public static final String[] SINGULARITIES = {"cobblestone", "coal", "copper", "iron", "gold", "redstone", "lapis", "quartz", "diamond", "emerald", "netherite", "stardust", "osmium", "tin", "lead", "uranium", "zinc", "aluminum", "nickel", "silver"};
    public static final Map<String, DeferredItem<SingularityItem>> SINGULARITY = new java.util.LinkedHashMap<>();
    static { for (String s : SINGULARITIES) SINGULARITY.put(s, singularity(s + "_singularity", null, 0)); }
    public static final DeferredItem<Item> COSMIC = relic("cosmic_singularity");
    static final DeferredRegister<net.minecraft.world.item.ArmorMaterial> ARMOR = DeferredRegister.create(Registries.ARMOR_MATERIAL, Starwrought.MODID);
    static final DeferredHolder<net.minecraft.world.item.ArmorMaterial, net.minecraft.world.item.ArmorMaterial> COSMIC_ARMOR = ARMOR.register("cosmic", Gear::material);
    public static final DeferredItem<Gear.Blade> BLADE = ITEMS.registerItem("starfall_blade", Gear.Blade::new);
    public static final DeferredItem<Gear.Breaker> BREAKER = ITEMS.registerItem("worldbreaker", Gear.Breaker::new);
    private static DeferredItem<Gear.Armor> armor(String id, ArmorItem.Type t) { return ITEMS.registerItem(id, p -> new Gear.Armor(COSMIC_ARMOR, t, p)); }
    public static final DeferredItem<Gear.Armor> HELMET = armor("cosmic_helmet", ArmorItem.Type.HELMET), CHEST = armor("cosmic_chestplate", ArmorItem.Type.CHESTPLATE), LEGS = armor("cosmic_leggings", ArmorItem.Type.LEGGINGS), BOOTS = armor("cosmic_boots", ArmorItem.Type.BOOTS);
    // ---- the creative items: each is made from one whole Cosmic Black Hole
    private static DeferredBlock<WonderBlock> wonder(String id, WonderBlock.Kind k) {
        DeferredBlock<WonderBlock> b = BLOCKS.register(id, () -> new WonderBlock(metal().strength(5, 1200).noOcclusion().lightLevel(s -> 12), k));
        ITEMS.registerItem(id, p -> new net.minecraft.world.item.BlockItem(b.get(), p) {
            @Override public void appendHoverText(net.minecraft.world.item.ItemStack s, TooltipContext c, java.util.List<net.minecraft.network.chat.Component> out, net.minecraft.world.item.TooltipFlag f) { for (int n = 1; n < 3; n++) out.add(net.minecraft.network.chat.Component.translatable("item.starwrought." + id + ".tip" + n).withColor(0x9AA0BC)); }
        }, one());
        return b;
    }
    private static Item.Properties one() { return new Item.Properties().rarity(net.minecraft.world.item.Rarity.EPIC).fireResistant().stacksTo(1); }
    public static final DeferredBlock<WonderBlock> ENDLESS_CELL = wonder("endless_cell", WonderBlock.Kind.CELL), ENDLESS_DRUM = wonder("endless_drum", WonderBlock.Kind.DRUM), BOUNDLESS_CRATE = wonder("boundless_crate", WonderBlock.Kind.CRATE), TIMELESS_RUNE = wonder("timeless_rune", WonderBlock.Kind.RUNE);
    public static final DeferredItem<PerfectItem> PERFECT = ITEMS.registerItem("perfect_singularity", PerfectItem::new, one());
    public static final DeferredItem<Crown> CROWN = ITEMS.registerItem("voidwalker_crown", p -> new Crown(COSMIC_ARMOR, p), one());
    public static final DeferredItem<Unmaker> UNMAKER = ITEMS.registerItem("the_unmaker", Unmaker::new, one());
    public static final DeferredItem<HorizonKey> KEY = ITEMS.registerItem("horizon_key", HorizonKey::new, one());
    public static final DeferredItem<GuideItem> GUIDE = ITEMS.registerItem("machine_guide", GuideItem::new);

    static <T extends net.minecraft.world.level.block.entity.BlockEntity> DeferredHolder<BlockEntityType<?>, BlockEntityType<T>> be(String id, BlockEntityType.BlockEntitySupplier<T> f, DeferredBlock<?>... b) {
        return BES.register(id, () -> BlockEntityType.Builder.of(f, java.util.Arrays.stream(b).map(DeferredBlock::get).toArray(Block[]::new)).build(null));
    }
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SieveBE>> SIEVE_BE = be("star_sieve", SieveBE::new, SIEVE);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<KilnBE>> KILN_BE = be("solar_kiln", KilnBE::new, KILN);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DrillBE>> DRILL_BE = be("meteor_drill", DrillBE::new, DRILL);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DomeBE>> DOME_BE = be("biodome", DomeBE::new, DOME);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CellBE>> CELL_BE = be("star_cell", CellBE::new, CELL);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FuserBE>> FUSER_BE = be("alloy_fuser", FuserBE::new, FUSER);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SalvageBE>> SALVAGE_BE = be("salvage_beacon", SalvageBE::new, SALVAGE);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FoundryBE>> FOUNDRY_BE = be("star_foundry", FoundryBE::new, FOUNDRY);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CollectorBE>> COLLECTOR_BE = be("void_collector", CollectorBE::new, COLLECTOR);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PressBE>> PRESS_BE = be("singularity_press", PressBE::new, PRESS);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LanternBE>> LANTERN_BE = be("soul_lantern", LanternBE::new, LANTERN);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RiftBE>> RIFT_BE = be("rift_extractor", RiftBE::new, RIFT);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ForgeBE>> FORGE_BE = be("star_forge", ForgeBE::new, FORGE);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ReactorBE>> REACTOR_BE = be("hollow_reactor", ReactorBE::new, REACTOR);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<HatchBE>> HATCH_BE = be("rune_hatch", HatchBE::new, HATCH, MID.hatch, LATE.hatch);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WonderBE>> WONDER_BE = be("wonder", WonderBE::new, ENDLESS_CELL, ENDLESS_DRUM, BOUNDLESS_CRATE, TIMELESS_RUNE);

    static final DeferredRegister.DataComponents DATA = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, Starwrought.MODID);
    /** the power in a Star Cell that was picked up, and what a Singularity Press held */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> STORED = DATA.registerComponentType("stored", b -> b.persistent(com.mojang.serialization.Codec.INT).networkSynchronized(net.minecraft.network.codec.ByteBufCodecs.VAR_INT));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<PressBE.Matter>> MATTER = DATA.registerComponentType("matter", b -> b.persistent(PressBE.Matter.CODEC).networkSynchronized(PressBE.Matter.STREAM));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<PressBE.Mix>> MIX = DATA.registerComponentType("mix", b -> b.persistent(PressBE.Mix.CODEC).networkSynchronized(PressBE.Mix.STREAM));

    /** which kind a Perfect Singularity is turned to, and the places in a Horizon Key */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> TURNED = DATA.registerComponentType("turned", b -> b.persistent(com.mojang.serialization.Codec.INT).networkSynchronized(net.minecraft.network.codec.ByteBufCodecs.VAR_INT));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<java.util.List<HorizonKey.Mark>>> MARKS = DATA.registerComponentType("marks", b -> b.persistent(HorizonKey.Mark.CODEC.listOf()).networkSynchronized(HorizonKey.Mark.STREAM.apply(net.minecraft.network.codec.ByteBufCodecs.list())));

    public static final DeferredHolder<MenuType<?>, MenuType<MachineMenu>> MENU = MENUS.register("machine", () -> IMenuTypeExtension.create((id, inv, buf) -> {
        BlockPos at = buf.readBlockPos();
        if (inv.player.level().getBlockEntity(at) instanceof MachineBE m) return new MachineMenu(id, inv, m);
        throw new IllegalStateException("no machine at " + at);
    }));

    public static final Map<RollRecipe.Kind, DeferredHolder<RecipeType<?>, RecipeType<RollRecipe>>> TYPE = new EnumMap<>(RollRecipe.Kind.class);
    public static final Map<RollRecipe.Kind, DeferredHolder<RecipeSerializer<?>, RecipeSerializer<RollRecipe>>> SERIALIZER = new EnumMap<>(RollRecipe.Kind.class);
    public static final Map<MakeRecipe.Kind, DeferredHolder<RecipeType<?>, RecipeType<MakeRecipe>>> MAKE = new EnumMap<>(MakeRecipe.Kind.class);
    public static final Map<MakeRecipe.Kind, DeferredHolder<RecipeSerializer<?>, RecipeSerializer<MakeRecipe>>> MAKER = new EnumMap<>(MakeRecipe.Kind.class);
    public static final DeferredHolder<RecipeType<?>, RecipeType<ForgeRecipe>> FORGING = TYPES.register("forging", () -> RecipeType.simple(Starwrought.rl("forging")));
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<ForgeRecipe>> FORGER = SERIALIZERS.register("forging", ForgeRecipe.Serializer::new);
    static {
        for (MakeRecipe.Kind k : MakeRecipe.Kind.values()) {
            MAKE.put(k, TYPES.register(k.id, () -> RecipeType.simple(Starwrought.rl(k.id))));
            MAKER.put(k, SERIALIZERS.register(k.id, () -> new MakeRecipe.Serializer(k)));
        }
        for (RollRecipe.Kind k : RollRecipe.Kind.values()) {
            TYPE.put(k, TYPES.register(k.id, () -> RecipeType.simple(Starwrought.rl(k.id))));
            SERIALIZER.put(k, SERIALIZERS.register(k.id, () -> new RollRecipe.Serializer(k)));
        }
        TABS.register("machines", () -> CreativeModeTab.builder().title(Component.translatable("itemGroup.starwrought")).icon(() -> SIEVE.toStack())
                .displayItems((p, out) -> ITEMS.getEntries().forEach(i -> { if (i.get() instanceof SingularityItem s && s.kind == null || i == COSMIC) return; if (i != GUIDE || !net.neoforged.fml.ModList.get().isLoaded("ironstar")) out.accept(i.get()); })).build());
    }

    static void register(IEventBus bus) {
        BLOCKS.register(bus); ITEMS.register(bus); BES.register(bus); MENUS.register(bus); TYPES.register(bus); SERIALIZERS.register(bus); DATA.register(bus); ARMOR.register(bus); TABS.register(bus);
        bus.addListener((RegisterCapabilitiesEvent e) -> {
            for (var t : java.util.List.of(SIEVE_BE, KILN_BE, DRILL_BE, DOME_BE, CELL_BE, FUSER_BE, SALVAGE_BE, FOUNDRY_BE, COLLECTOR_BE, PRESS_BE, LANTERN_BE, RIFT_BE, FORGE_BE, REACTOR_BE)) machine(e, t.get());
            for (var t : java.util.List.of(SIEVE_BE, KILN_BE, DRILL_BE, DOME_BE, FUSER_BE, SALVAGE_BE, FOUNDRY_BE, COLLECTOR_BE, PRESS_BE, RIFT_BE, FORGE_BE)) e.registerBlockEntity(WonderBE.TIMELESS, t.get(), (m, v) -> m::hurry);
            e.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, WONDER_BE.get(), (w, side) -> w.kind() == WonderBlock.Kind.CELL ? w.power : null);
            e.registerBlockEntity(Capabilities.FluidHandler.BLOCK, WONDER_BE.get(), (w, side) -> w.kind() == WonderBlock.Kind.DRUM ? w.liquid : null);
            e.registerBlockEntity(Capabilities.ItemHandler.BLOCK, WONDER_BE.get(), (w, side) -> w.kind() == WonderBlock.Kind.CRATE ? w.items : null);
            e.registerBlockEntity(Capabilities.FluidHandler.BLOCK, HATCH_BE.get(), (h, side) -> h.liquid());
            e.registerBlockEntity(Capabilities.ItemHandler.BLOCK, HATCH_BE.get(), (h, side) -> h.slots());
            e.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, HATCH_BE.get(), (h, side) -> h.power());
        });
    }
    static <T extends MachineBE> void machine(RegisterCapabilitiesEvent e, BlockEntityType<T> t) {
        e.registerBlockEntity(Capabilities.ItemHandler.BLOCK, t, (m, side) -> m.port(side).items(m));
        e.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, t, (m, side) -> m.powerAt(side));
    }

    /** a plain block with its own outline */
    static final class ShapedBlock extends Block {
        private final VoxelShape shape;
        ShapedBlock(Properties p, VoxelShape shape) { super(p); this.shape = shape; }
        @Override protected VoxelShape getShape(BlockState s, net.minecraft.world.level.BlockGetter l, BlockPos p, net.minecraft.world.phys.shapes.CollisionContext c) { return shape; }
    }
}
