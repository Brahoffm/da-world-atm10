package com.daworld.ironstar;

import com.daworld.ironstar.block.*;
import com.daworld.ironstar.item.*;
import com.daworld.ironstar.machine.*;
import com.daworld.ironstar.world.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.TagKey;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.neoforged.neoforge.fluids.capability.templates.FluidHandlerItemStack;
import net.neoforged.neoforge.registries.*;

import java.util.*;
import java.util.function.Supplier;

/** Everything the mod adds. A new metal or stone is one more word in METALS or STONES, plus its colours in gen.py. */
public final class Reg {
    static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(IronStar.MODID);
    static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(IronStar.MODID);
    static final DeferredRegister<FluidType> FLUID_TYPES = DeferredRegister.create(NeoForgeRegistries.Keys.FLUID_TYPES, IronStar.MODID);
    static final DeferredRegister<Fluid> FLUIDS = DeferredRegister.create(Registries.FLUID, IronStar.MODID);
    static final DeferredRegister<BlockEntityType<?>> BES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, IronStar.MODID);
    static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, IronStar.MODID);
    static final DeferredRegister<RecipeType<?>> TYPES = DeferredRegister.create(Registries.RECIPE_TYPE, IronStar.MODID);
    static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS = DeferredRegister.create(Registries.RECIPE_SERIALIZER, IronStar.MODID);
    static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(Registries.FEATURE, IronStar.MODID);
    static final DeferredRegister<ArmorMaterial> ARMOR = DeferredRegister.create(Registries.ARMOR_MATERIAL, IronStar.MODID);
    static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, IronStar.MODID);
    static final DeferredRegister.DataComponents DATA = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, IronStar.MODID);

    static <B extends Block> DeferredBlock<B> block(String id, Supplier<B> b) { DeferredBlock<B> r = BLOCKS.register(id, b); ITEMS.registerSimpleBlockItem(r); return r; }
    static DeferredItem<Item> item(String id) { return ITEMS.registerSimpleItem(id); }
    static BlockBehaviour.Properties metal() { return BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(3f, 8f).sound(SoundType.NETHERITE_BLOCK).requiresCorrectToolForDrops(); }
    static BlockBehaviour.Properties stone() { return BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_BLACK).strength(1.8f, 7f).sound(SoundType.DEEPSLATE).requiresCorrectToolForDrops(); }
    static BlockBehaviour.Properties open(BlockBehaviour.Properties p) { return p.noOcclusion().isValidSpawn((s, l, q, e) -> false).isRedstoneConductor((s, l, q) -> false).isSuffocating((s, l, q) -> false).isViewBlocking((s, l, q) -> false); }

    // ---- liquids
    public record Liquid(String id, DeferredHolder<FluidType, FluidType> type, DeferredHolder<Fluid, FlowingFluid> still, DeferredHolder<Fluid, FlowingFluid> flowing, DeferredBlock<LiquidBlock> block, DeferredItem<BucketItem> bucket) { }
    public static final Map<String, Liquid> LIQUIDS = new LinkedHashMap<>();
    static Liquid liquid(String id, FluidType.Properties p, int tick, int drop, MapColor color, StickyLiquid.Touch touch, boolean gas) {
        DeferredHolder<FluidType, FluidType> type = FLUID_TYPES.register(id, () -> new FluidType(p.descriptionId("fluid_type.ironstar." + id)) { @Override public boolean isVaporizedOnPlacement(net.minecraft.world.level.Level l, BlockPos at, net.neoforged.neoforge.fluids.FluidStack s) { return gas; } @Override public ItemStack getBucket(net.neoforged.neoforge.fluids.FluidStack s) { return touch == StickyLiquid.Touch.MELT ? ItemStack.EMPTY : super.getBucket(s); } });
        Liquid[] me = new Liquid[1];
        Supplier<BaseFlowingFluid.Properties> props = () -> new BaseFlowingFluid.Properties(type, me[0].still, me[0].flowing).bucket(me[0].bucket).block(me[0].block).tickRate(tick).levelDecreasePerBlock(drop).slopeFindDistance(3).explosionResistance(100f);
        me[0] = new Liquid(id, type, FLUIDS.register(id, () -> new BaseFlowingFluid.Source(props.get())), FLUIDS.register("flowing_" + id, () -> new BaseFlowingFluid.Flowing(props.get())),
                BLOCKS.register(id, () -> new StickyLiquid(me[0].still.get(), BlockBehaviour.Properties.of().mapColor(color).replaceable().noCollission().strength(100f).pushReaction(PushReaction.DESTROY).noLootTable().liquid().lightLevel(s -> touch.ordinal() >= StickyLiquid.Touch.BURN.ordinal() || id.equals("faultlight") ? 15 : 0), touch)),
                ITEMS.registerItem(id + "_bucket", q -> touch == StickyLiquid.Touch.MELT ? new MeltBucketItem.Full(me[0].still.get(), q.craftRemainder(Reg3.MELT_BUCKET.get()).stacksTo(1)) : new BucketItem(me[0].still.get(), q.craftRemainder(Items.BUCKET).stacksTo(1))));
        LIQUIDS.put(id, me[0]); return me[0];
    }
    static FluidType.Properties wet() { return FluidType.Properties.create().canConvertToSource(false).supportsBoating(true).fallDistanceModifier(0f)
            .sound(net.neoforged.neoforge.common.SoundActions.BUCKET_FILL, net.minecraft.sounds.SoundEvents.BUCKET_FILL).sound(net.neoforged.neoforge.common.SoundActions.BUCKET_EMPTY, net.minecraft.sounds.SoundEvents.BUCKET_EMPTY); }
    public static final Liquid SEEP = liquid("seep", wet().density(1300).viscosity(2400).canExtinguish(true), 14, 2, MapColor.COLOR_GREEN, StickyLiquid.Touch.NONE, false);
    public static final Liquid TAR = liquid("tar", wet().density(1800).viscosity(6000).motionScale(.006), 30, 2, MapColor.COLOR_BLACK, StickyLiquid.Touch.HOLD, false);
    // stage 2
    public static final Liquid BITE = liquid("bite", wet().density(1200).viscosity(1200), 8, 2, MapColor.COLOR_YELLOW, StickyLiquid.Touch.STING, false), MUD = liquid("drilling_mud", wet().density(1600).viscosity(4000).motionScale(.008), 20, 2, MapColor.COLOR_BROWN, StickyLiquid.Touch.HOLD, false),
            CRUDE = liquid("crude_oil", wet().density(900).viscosity(3500).motionScale(.01), 16, 1, MapColor.COLOR_BLACK, StickyLiquid.Touch.NONE, false), GAS = liquid("natural_gas", wet().density(-800).viscosity(300), 5, 1, MapColor.NONE, StickyLiquid.Touch.NONE, true),
            BRINE = liquid("brine", wet().density(1200).viscosity(1100).canExtinguish(true), 6, 1, MapColor.WATER, StickyLiquid.Touch.NONE, false), VARNISH = liquid("amber_varnish", wet().density(1100).viscosity(3000), 18, 2, MapColor.COLOR_ORANGE, StickyLiquid.Touch.HOLD, false),
            TARFIRE = liquid("tarfire", wet().density(3000).viscosity(4000).temperature(1700).lightLevel(15).motionScale(.004), 12, 1, MapColor.FIRE, StickyLiquid.Touch.BURN, false);

    // ---- found in the world
    public static final DeferredBlock<SpringBlock> SPRING = block("seep_spring", () -> new SpringBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GREEN).strength(4f, 6f).sound(SoundType.MUD_BRICKS).randomTicks()));
    public static final DeferredBlock<GrowthBlock> BOGSALT_CLUSTER = block("bogsalt_cluster", () -> new GrowthBlock(BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ).strength(.4f).sound(SoundType.AMETHYST_CLUSTER).noCollission().noOcclusion().pushReaction(PushReaction.DESTROY), 9));
    public static final DeferredBlock<GrowthBlock> BOGLIGHT = block("boglight", () -> new GrowthBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_GREEN).instabreak().sound(SoundType.FUNGUS).noCollission().noOcclusion().lightLevel(s -> 9).pushReaction(PushReaction.DESTROY), 11));

    // ---- stones: the block, polished, cracked, stairs, slab and wall
    public static final String[][] STONES = {{"tarstone", "tarstone"}, {"bog_bricks", "bog_brick"}, {"tarcrete", "tarcrete"}, {"hushstone", "hushstone"}, {"cinder_bricks", "cinder_brick"}, {"corestone", "corestone"}, {"husk_bricks", "husk_brick"}, {"husk_concrete", "husk_concrete"}, {"twinstone", "twinstone"}, {"beltrock", "beltrock"}};
    public static final Map<String, DeferredBlock<Block>> STONE = new LinkedHashMap<>();
    static {
        for (String[] n : STONES) {
            boolean road = n[0].equals("tarcrete"); Supplier<BlockBehaviour.Properties> p = () -> road ? stone().speedFactor(1.2f) : n[0].equals("hushstone") ? stone().sound(SoundType.WOOL).mapColor(MapColor.COLOR_CYAN) : n[0].equals("husk_concrete") ? stone().strength(6f, 1200f).sound(SoundType.STONE).mapColor(MapColor.COLOR_LIGHT_GRAY) : n[0].equals("twinstone") ? stone().strength(3f, 1200f).lightLevel(s -> 8) : stone();
            DeferredBlock<Block> b = block(n[0], () -> new Block(p.get())); STONE.put(n[0], b);
            block("polished_" + n[1], () -> new Block(p.get())); block("cracked_" + n[1], () -> new Block(p.get()));
            block(n[1] + "_stairs", () -> new StairBlock(b.get().defaultBlockState(), p.get())); block(n[1] + "_slab", () -> new SlabBlock(p.get())); block(n[1] + "_wall", () -> new WallBlock(p.get().forceSolidOn()));
        }
    }
    // Seep-soaked wood: it doesn't burn
    private static BlockBehaviour.Properties wood() { return BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_GREEN).strength(2f, 4f).sound(SoundType.WOOD); }
    public static final DeferredBlock<Block> SEEPWOOD = block("seepwood_planks", () -> new Block(wood()));
    static {
        block("seepwood_tiles", () -> new Block(wood())); block("seepwood_stairs", () -> new StairBlock(SEEPWOOD.get().defaultBlockState(), wood())); block("seepwood_slab", () -> new SlabBlock(wood()));
        block("seepwood_fence", () -> new FenceBlock(wood().forceSolidOn())); block("seepwood_fence_gate", () -> new FenceGateBlock(WoodType.MANGROVE, wood().forceSolidOn())); block("seepwood_trapdoor", () -> new TrapDoorBlock(BlockSetType.MANGROVE, open(wood())));
    }

    // ---- metals: seven forms, a storage block and ten building blocks each
    public static final String[] METALS = {"ferrotite", "seepcopper", "rigsteel", "chimegold", "blackbrass", "pressium", "pressteel", "saltsteel", "bellsteel", "cindersteel", "nightcopper", "nightsteel", "shadesteel", "tidesteel", "beltium", "skysteel", "faultsteel"}, FORMS = {"ingot", "nugget", "dust", "plate", "rod", "gear", "wire"};
    public static final Map<String, DeferredItem<Item>> PART = new LinkedHashMap<>();
    public static final Map<String, DeferredBlock<Block>> METAL_BLOCK = new LinkedHashMap<>();
    static {
        for (String m : METALS) {
            for (String f : FORMS) PART.put(m + "_" + f, item(m + "_" + f));
            DeferredBlock<Block> b = block(m + "_block", () -> new Block(metal())); METAL_BLOCK.put(m, b);
            block(m + "_panel", () -> new Block(metal())); block(m + "_tile", () -> new Block(metal())); block(m + "_grate", () -> new TransparentBlock(open(metal()))); block(m + "_beam", () -> new RotatedPillarBlock(metal()));
            block(m + "_stairs", () -> new StairBlock(b.get().defaultBlockState(), metal())); block(m + "_slab", () -> new SlabBlock(metal())); block(m + "_catwalk", () -> new ShapedBlock(open(metal()), Block.box(0, 14, 0, 16, 16, 16)));
            block(m + "_railing", () -> new IronBarsBlock(open(metal())) { }); block(m + "_hatch", () -> new TrapDoorBlock(BlockSetType.COPPER, open(metal()))); block(m + "_lamp", () -> new Block(metal().lightLevel(s -> 15)));
        }
    }
    public static Item part(String id) { return PART.get(id).get(); }

    // ---- materials
    public static final DeferredItem<Item> BOGSALT = item("bogsalt"), BOGSALT_DUST = item("bogsalt_dust"), COKE = item("coke"), RESIN = item("tar_resin"), SEAL = item("seal"), TAR_PAPER = item("tar_paper"), RUBBER = item("seep_rubber"),
            IRON_DUST = item("iron_dust"), COPPER_DUST = item("copper_dust"), GOLD_DUST = item("gold_dust");
    public static final DeferredBlock<Block> COKE_BLOCK = block("coke_block", () -> new Block(stone().sound(SoundType.STONE)));

    // ---- stage 2: finds, parts and machines
    public static final DeferredBlock<QuartzBlock> QUARTZ_CLUSTER = block("singing_quartz_cluster", () -> new QuartzBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PINK).strength(1.2f).sound(SoundType.AMETHYST_CLUSTER).noCollission().noOcclusion().lightLevel(s -> 5).requiresCorrectToolForDrops().pushReaction(PushReaction.DESTROY)));
    public static final DeferredItem<Item> QUARTZ = item("singing_quartz"), PRESSIUM_ORE = item("pressium_ore"), AMBER = item("deep_amber"), HUM_DUST = item("hum_dust"), CINDER = item("cinder"), CONTACT = item("chimegold_contact"), BEARING = item("bearing"), VALVE = item("vacuum_valve"), BLANK = item("blank_board"), BOARD = item("valve_board"),
            MOTOR = item("motor"), SENSOR = item("seismic_sensor"), PUMP_CORE = item("pump_core"), GEARBOX = item("gearbox"), CAPACITOR = item("capacitor"), COIL = item("heating_coil");
    public static final DeferredItem<HeadItem> HEAD = ITEMS.registerItem("ferrotite_drill_head", p -> new HeadItem(p.durability(600), HeadItem.Tip.FERROTITE, HeadItem.Body.RIGSTEEL));
    public static final DeferredItem<FilterItem> FILTER = ITEMS.registerItem("filter", p -> new FilterItem(p.durability(200).setNoRepair()));
    public static final DeferredItem<GaugeItem> GAUGE = ITEMS.registerItem("pressure_gauge", GaugeItem::new);
    public static final DeferredBlock<Block> CASING = block("machine_casing", () -> new Block(metal())), CINDER_CRUST = block("cinder_crust", () -> new Block(stone().sound(SoundType.BASALT)));
    public static final DeferredBlock<TransparentBlock> AMBERGLASS = block("amberglass", () -> new TransparentBlock(open(BlockBehaviour.Properties.of()).mapColor(MapColor.COLOR_ORANGE).strength(.4f).sound(SoundType.GLASS).lightLevel(s -> 6)));
    public static final DeferredBlock<DuctBlock> BARE_WIRE = block("bare_wire", () -> new DuctBlock(open(metal()).strength(.6f).noCollission(), true, true, 120, 1)), WIRE = block("insulated_wire", () -> new DuctBlock(open(metal()).strength(.6f), true, false, 2000, 2)),
            PIPE = block("pipe", () -> new DuctBlock(open(metal()).strength(1.2f), false, false, 500, 3)), HOSE = block("hose", () -> new DuctBlock(open(metal()).strength(.4f).sound(SoundType.WOOL), false, false, 100, 2.5));
    static HeatBlock powered() { return new HeatBlock(open(metal()), PowerBE::new, net.minecraft.world.phys.shapes.Shapes.block()); }
    public static final DeferredBlock<HeatBlock> GENERATOR = block("burner_generator", () -> new HeatBlock(open(metal()).lightLevel(s -> s.getValue(HeatBlock.LIT) ? 12 : 0), GeneratorBE::new, net.minecraft.world.phys.shapes.Shapes.block())),
            POWERED_CRUSHER = block("powered_crusher", Reg::powered), WIRE_MILL = block("wire_mill", Reg::powered), PRESS = block("circuit_press", Reg::powered), WASHER = block("ore_washer", Reg::powered), COMPRESSOR = block("compressor", Reg::powered);
    public static final DeferredBlock<TankBlock> TANK = block("fluid_tank", () -> new TankBlock(open(metal()).sound(SoundType.GLASS))), MELT_TANK = block("melt_tank", () -> new TankBlock(open(metal()).strength(4f, 1200f)));
    public static final DeferredBlock<MufflerBlock> MUFFLER = block("muffler", () -> new MufflerBlock(metal().sound(SoundType.WOOL)));
    public static final DeferredBlock<ConveyorBlock> CONVEYOR = block("conveyor", () -> new ConveyorBlock(open(metal()).strength(.8f)));
    public static final DeferredBlock<WinchBlock> WINCH = block("electric_winch", () -> new WinchBlock(open(metal())));
    public static final DeferredBlock<RigBlock> CONTROLLER = block("field_controller", () -> new RigBlock(open(metal()).lightLevel(s -> s.getValue(HeatBlock.LIT) ? 7 : 0).pushReaction(PushReaction.BLOCK)));
    /** the pieces of a raised rig; no item, no drops: the controller gives the parts back */
    public static final DeferredBlock<RigShell> RIG_SHELL = BLOCKS.register("rig_shell", () -> new RigShell(open(metal()).dynamicShape().pushReaction(PushReaction.BLOCK).noLootTable()));

    // ---- machines
    public static final DeferredBlock<HeatBlock> CRUCIBLE = block("seep_crucible", () -> new HeatBlock(open(stone()).lightLevel(s -> s.getValue(HeatBlock.LIT) ? 11 : 0), CrucibleBE::new, Block.box(1, 0, 1, 15, 14, 15)));
    public static final DeferredBlock<HeatBlock> KILN = block("field_kiln", () -> new KilnBlock(open(stone()).lightLevel(s -> s.getValue(HeatBlock.LIT) ? 13 : 0).pushReaction(PushReaction.BLOCK)));
    /** the walls of a finished kiln; no item */
    public static final DeferredBlock<KilnShell> KILN_SHELL = BLOCKS.register("kiln_shell", () -> new KilnShell(open(stone()).pushReaction(PushReaction.BLOCK)));
    public static final DeferredBlock<BenchBlock> BENCH = block("parts_bench", () -> new BenchBlock(open(metal())));
    public static final DeferredBlock<CrusherBlock> CRUSHER = block("hand_crusher", () -> new CrusherBlock(open(metal())));
    public static final DeferredBlock<LanternBlock> LANTERN = block("rig_lantern", () -> new LanternBlock(open(metal()).lightLevel(s -> 15).pushReaction(PushReaction.DESTROY)));
    public static final DeferredBlock<FlagBlock> FLAG = block("signal_flag", () -> new FlagBlock(open(BlockBehaviour.Properties.of()).mapColor(MapColor.COLOR_ORANGE).strength(.6f).sound(SoundType.WOOL).noCollission().pushReaction(PushReaction.DESTROY)));
    public static final DeferredBlock<LineBlock> LINE = BLOCKS.register("climbing_line", () -> new LineBlock(open(BlockBehaviour.Properties.of()).strength(.2f).sound(SoundType.WOOL).noCollission().pushReaction(PushReaction.DESTROY)));
    /** the moving light of a Hard Hat. Counts as air, goes out by itself, and has no item */
    public static final DeferredBlock<GlowBlock> GLOW = BLOCKS.register("hat_glow", () -> new GlowBlock(BlockBehaviour.Properties.of().replaceable().noCollission().noLootTable().air().lightLevel(s -> 13)));

    // ---- tools and gear
    public static final DeferredItem<ScannerItem> SCANNER = ITEMS.registerItem("hand_scanner", p -> new ScannerItem(p.stacksTo(1), 2)), SURVEY = ITEMS.registerItem("survey_scanner", p -> new ScannerItem(p.stacksTo(1), 4));
    public static final DeferredItem<GuideItem> GUIDE = ITEMS.registerItem("guide", GuideItem::new);
    public static final DeferredItem<HammerItem> HAMMER = ITEMS.registerItem("rig_hammer", p -> new HammerItem(p.durability(480).attributes(HammerItem.hit())));
    public static final DeferredItem<SamplerItem> SAMPLER = ITEMS.registerItem("core_sampler", p -> new SamplerItem(p.durability(96)));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<SimpleFluidContent>> HELD = DATA.registerComponentType("held", b -> b.persistent(SimpleFluidContent.CODEC).networkSynchronized(SimpleFluidContent.STREAM_CODEC));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> CHARGE = DATA.registerComponentType("charge", b -> b.persistent(com.mojang.serialization.Codec.INT).networkSynchronized(net.minecraft.network.codec.ByteBufCodecs.VAR_INT));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Boolean>> WIDE = DATA.registerComponentType("wide", b -> b.persistent(com.mojang.serialization.Codec.BOOL).networkSynchronized(net.minecraft.network.codec.ByteBufCodecs.BOOL));
    public static final DeferredItem<DrillItem> DRILL = ITEMS.registerItem("powered_drill", p -> new DrillItem(p.stacksTo(1)));
    public static final DeferredItem<TorchItem> TORCH = ITEMS.registerItem("cutting_torch", p -> new TorchItem(p.durability(500)));
    public static final DeferredItem<FlaskItem> FLASK = ITEMS.registerItem("seep_flask", p -> new FlaskItem(p.stacksTo(1)));
    public static final DeferredItem<LineItem> LINE_ITEM = ITEMS.registerItem("climbing_line", p -> new LineItem(LINE.get(), p));
    static final DeferredHolder<ArmorMaterial, ArmorMaterial> RIG = ARMOR.register("rig", Wearables::material);
    public static final DeferredItem<ArmorItem> HAT = ITEMS.registerItem("hard_hat", p -> new ArmorItem(RIG, ArmorItem.Type.HELMET, p.durability(ArmorItem.Type.HELMET.getDurability(18))));
    public static final DeferredItem<ArmorItem> BOOTS = ITEMS.registerItem("rig_boots", p -> new ArmorItem(RIG, ArmorItem.Type.BOOTS, p.durability(ArmorItem.Type.BOOTS.getDurability(18)).attributes(Wearables.boots())));

    // ---- block entities, windows, recipes, features
    static <T extends BlockEntity> DeferredHolder<BlockEntityType<?>, BlockEntityType<T>> be(String id, BlockEntityType.BlockEntitySupplier<T> f, DeferredBlock<?>... b) { return BES.register(id, () -> BlockEntityType.Builder.of(f, java.util.Arrays.stream(b).map(DeferredBlock::get).toArray(Block[]::new)).build(null)); }
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CrucibleBE>> CRUCIBLE_BE = be("seep_crucible", CrucibleBE::new, CRUCIBLE);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<KilnBE>> KILN_BE = be("field_kiln", KilnBE::new, KILN);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CrusherBE>> CRUSHER_BE = be("hand_crusher", CrusherBE::new, CRUSHER);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PowerBE>> POWER_BE = be("powered_machine", PowerBE::new, POWERED_CRUSHER, WIRE_MILL, PRESS, WASHER, COMPRESSOR);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GeneratorBE>> GENERATOR_BE = be("burner_generator", GeneratorBE::new, GENERATOR);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TankBE>> TANK_BE = be("fluid_tank", TankBE::new, TANK, MELT_TANK);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MufflerBlock.Here>> MUFFLER_BE = be("muffler", MufflerBlock.Here::new, MUFFLER);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WinchBE>> WINCH_BE = be("electric_winch", WinchBE::new, WINCH);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RigBE>> RIG_BE = be("field_controller", RigBE::new, CONTROLLER);
    public static final DeferredHolder<MenuType<?>, MenuType<RigMenu>> RIG_MENU = MENUS.register("rig", () -> IMenuTypeExtension.create((id, inv, buf) -> {
        BlockPos at = buf.readBlockPos(); if (inv.player.level().getBlockEntity(at) instanceof RigBE r) return new RigMenu(id, inv, r); throw new IllegalStateException("no rig at " + at);
    }));

    public static final DeferredHolder<MenuType<?>, MenuType<HeatMenu>> HEAT_MENU = MENUS.register("heat", () -> IMenuTypeExtension.create((id, inv, buf) -> {
        BlockPos at = buf.readBlockPos();
        if (inv.player.level().getBlockEntity(at) instanceof HeatBE m) return new HeatMenu(id, inv, m);
        throw new IllegalStateException("no machine at " + at);
    }));
    public static final DeferredHolder<MenuType<?>, MenuType<BenchMenu>> BENCH_MENU = MENUS.register("bench", () -> IMenuTypeExtension.create((id, inv, buf) -> new BenchMenu(id, inv, buf.readBlockPos())));

    public static final Map<Making.Kind, DeferredHolder<RecipeType<?>, RecipeType<Making>>> MAKING = new EnumMap<>(Making.Kind.class);
    public static final Map<Making.Kind, DeferredHolder<RecipeSerializer<?>, RecipeSerializer<Making>>> MAKER = new EnumMap<>(Making.Kind.class);
    static { for (Making.Kind k : Making.Kind.values()) { MAKING.put(k, TYPES.register(k.id, () -> RecipeType.simple(IronStar.rl(k.id)))); MAKER.put(k, SERIALIZERS.register(k.id, () -> new Making.Serializer(k))); } }

    static {
        FEATURES.register("seep_pool", () -> new SeepPool(NoneFeatureConfiguration.CODEC)); FEATURES.register("tarstone", () -> new TarstoneFeature(NoneFeatureConfiguration.CODEC)); FEATURES.register("lost_ores", com.daworld.ironstar.world.LostOres::new);
        TABS.register("ironstar", () -> CreativeModeTab.builder().title(Component.translatable("itemGroup.ironstar")).icon(() -> new ItemStack(SCANNER.get())).displayItems((p, out) -> { ITEMS.getEntries().forEach(i -> { if (i.get() == Reg3.COREMELT.bucket().get()) out.accept(Reg3.MELT_BUCKET.get()); if (i.get() != Reg3.MELT_BUCKET.get()) out.accept(i.get()); }); ItemStack full = new ItemStack(DRILL.get()); full.set(CHARGE.get(), DrillItem.HOLDS); out.accept(full); for (var t : Reg4.TOOLS.values()) { ItemStack q = new ItemStack(t.get()); q.set(CHARGE.get(), t.get().holds); out.accept(q); } }).build());
    }

    public static final class Tags {
        /** what the hand scanner and the core sampler can hear; bigger scanners will get tags of their own */
        public static final TagKey<Block> HAND_SCAN = TagKey.create(Registries.BLOCK, IronStar.rl("scan/hand"));
        public static final TagKey<Block> KILN_WALLS = TagKey.create(Registries.BLOCK, IronStar.rl("kiln_walls"));
        public static final TagKey<Block> TORCH_CUTS = TagKey.create(Registries.BLOCK, IronStar.rl("torch_cuts"));
        public static final TagKey<Item> HEADS = TagKey.create(Registries.ITEM, IronStar.rl("drill_heads"));
        public static final TagKey<Fluid> CRUDE = fluid("crude_oil"), GAS = fluid("natural_gas"), TAR = fluid("tar"), MUD = TagKey.create(Registries.FLUID, IronStar.rl("drilling_mud"));
        private static TagKey<Fluid> fluid(String n) { return TagKey.create(Registries.FLUID, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("c", n)); }
        /** ground that a Seep pool may cut into */
        public static final TagKey<Block> POOL_GROUND = TagKey.create(Registries.BLOCK, IronStar.rl("pool_ground"));
    }

    /** Tarfire and water: a crust of Cinder where it was still, plain basalt where it ran */
    static void meet() {
        net.neoforged.neoforge.fluids.FluidInteractionRegistry.addInteraction(TARFIRE.type().get(), new net.neoforged.neoforge.fluids.FluidInteractionRegistry.InteractionInformation(net.neoforged.neoforge.common.NeoForgeMod.WATER_TYPE.value(), f -> f.isSource() ? CINDER_CRUST.get().defaultBlockState() : net.minecraft.world.level.block.Blocks.BASALT.defaultBlockState()));
    }
    static void register(IEventBus bus) {
        Reg3.load(); Reg4.load(); Reg5.load(); Reg6.load(); Reg7.load();
        for (DeferredRegister<?> r : List.of(BLOCKS, ITEMS, FLUID_TYPES, FLUIDS, BES, MENUS, TYPES, SERIALIZERS, FEATURES, ARMOR, TABS, DATA)) r.register(bus);
        bus.addListener((DataPackRegistryEvent.NewRegistry e) -> e.dataPackRegistry(Deposits.KEY, Deposits.Type.CODEC));
        bus.addListener((net.neoforged.neoforge.registries.datamaps.RegisterDataMapTypesEvent e) -> e.register(com.daworld.ironstar.machine.Catalyst.TYPE)); bus.addListener(Reg3::caps); bus.addListener(Reg4::caps); bus.addListener(Reg5::caps); bus.addListener(Reg6::caps); bus.addListener(Reg7::caps); Reg5.guard();
        bus.addListener((RegisterCapabilitiesEvent e) -> {
            e.registerBlockEntity(Capabilities.ItemHandler.BLOCK, CRUCIBLE_BE.get(), HeatBE::piped); e.registerBlockEntity(Capabilities.ItemHandler.BLOCK, KILN_BE.get(), HeatBE::piped);
            e.registerBlockEntity(Capabilities.FluidHandler.BLOCK, CRUCIBLE_BE.get(), (b, side) -> b.pipes);
            e.registerBlockEntity(Capabilities.ItemHandler.BLOCK, CRUSHER_BE.get(), (b, side) -> b.automation);
            for (var t : List.of(CRUCIBLE_BE, KILN_BE, POWER_BE, Reg3.RECYCLER_BE, Reg3.AUTO_BE)) e.registerBlockEntity(HeatBE.TIMELESS, t.get(), (b, v) -> ((HeatBE) b)::hurry);
            for (var t : List.of(CRUCIBLE_BE, KILN_BE, POWER_BE, GENERATOR_BE)) { e.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, t.get(), (b, side) -> ((HeatBE) b).cell); if (t != CRUCIBLE_BE) e.registerBlockEntity(Capabilities.FluidHandler.BLOCK, t.get(), (b, side) -> ((HeatBE) b).in.getCapacity() > 0 ? ((HeatBE) b).pipes : null); }
            e.registerBlockEntity(Capabilities.ItemHandler.BLOCK, POWER_BE.get(), HeatBE::piped); e.registerBlockEntity(Capabilities.ItemHandler.BLOCK, GENERATOR_BE.get(), HeatBE::piped);
            e.registerBlockEntity(Capabilities.FluidHandler.BLOCK, TANK_BE.get(), (b, side) -> b.piped()); e.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, WINCH_BE.get(), (b, side) -> b.cell);
            e.registerBlockEntity(Capabilities.FluidHandler.BLOCK, RIG_BE.get(), (b, side) -> b.rig() == null ? null : b.all); e.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, RIG_BE.get(), (b, side) -> b.rig() == null ? null : b.cell); e.registerBlockEntity(Capabilities.ItemHandler.BLOCK, RIG_BE.get(), (b, side) -> b.rig() == null ? null : b.piped);
            // the walls of the big ones pass everything on to the block that does the work
            e.registerBlock(Capabilities.ItemHandler.BLOCK, (l, p, s, b, side) -> l.getBlockEntity(KilnShell.front(p, s)) instanceof KilnBE k ? k.piped(side) : null, KILN_SHELL.get());
            e.registerBlock(Capabilities.FluidHandler.BLOCK, (l, p, s, b, side) -> l.getBlockEntity(KilnShell.front(p, s)) instanceof KilnBE k ? k.pipes : null, KILN_SHELL.get());
            e.registerBlock(Capabilities.EnergyStorage.BLOCK, (l, p, s, b, side) -> l.getBlockEntity(KilnShell.front(p, s)) instanceof KilnBE k ? k.cell : null, KILN_SHELL.get());
            e.registerBlock(Capabilities.ItemHandler.BLOCK, (l, p, s, b, side) -> l.getBlockEntity(RigShell.front(p, s)) instanceof RigBE r && r.rig() == Rig.CORE_DRILL ? r.piped : null, RIG_SHELL.get());
            e.registerBlock(Capabilities.FluidHandler.BLOCK, (l, p, s, b, side) -> l.getBlockEntity(RigShell.front(p, s)) instanceof RigBE r ? r.port(RigShell.cell(s)) : null, RIG_SHELL.get());
            e.registerBlock(Capabilities.EnergyStorage.BLOCK, (l, p, s, b, side) -> l.getBlockEntity(RigShell.front(p, s)) instanceof RigBE r ? r.cell : null, RIG_SHELL.get());
            for (DeferredBlock<DuctBlock> d : List.of(BARE_WIRE, WIRE)) e.registerBlock(Capabilities.EnergyStorage.BLOCK, (l, p, s, b, side) -> Ducts.power(l, p, side, d.get()), d.get());
            for (DeferredBlock<DuctBlock> d : List.of(PIPE, HOSE)) e.registerBlock(Capabilities.FluidHandler.BLOCK, (l, p, s, b, side) -> Ducts.fluid(l, p, side, d.get()), d.get());
            e.registerItem(Capabilities.EnergyStorage.ITEM, (s, c) -> new net.neoforged.neoforge.energy.ComponentEnergyStorage(s, CHARGE.get(), DrillItem.HOLDS, 2000, 0), DRILL.get());
            e.registerItem(Capabilities.FluidHandler.ITEM, (s, c) -> new FluidHandlerItemStack(HELD, s, FlaskItem.CAPACITY), FLASK.get());
        });
    }
}
