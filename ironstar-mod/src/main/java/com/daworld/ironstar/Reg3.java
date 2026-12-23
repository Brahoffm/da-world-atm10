package com.daworld.ironstar;

import com.daworld.ironstar.block.*;
import com.daworld.ironstar.item.*;
import com.daworld.ironstar.machine.*;
import com.daworld.ironstar.world.Ducts;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.shapes.Shapes;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/** Stage 3, the Works: ten multiblocks, their helpers, and what they make. The metals and stones are in {@link Reg}. */
public final class Reg3 {
    public static Item item(String id) { return BuiltInRegistries.ITEM.get(IronStar.rl(id)); }

    // ---- liquids
    public static final DeferredItem<MeltBucketItem> MELT_BUCKET = Reg.ITEMS.registerItem("melt_bucket", p -> new MeltBucketItem(p.stacksTo(16)));
    public static final Reg.Liquid LIFT_GAS = Reg.liquid("lift_gas", Reg.wet().density(-1200).viscosity(200), 4, 1, MapColor.NONE, StickyLiquid.Touch.NONE, true), COMPRESSED = Reg.liquid("compressed_gas", Reg.wet().density(-400).viscosity(400), 5, 1, MapColor.NONE, StickyLiquid.Touch.NONE, true),
            CONDENSATE = Reg.liquid("condensate", Reg.wet().density(750).viscosity(700), 5, 1, MapColor.COLOR_YELLOW, StickyLiquid.Touch.NONE, false), RIG_FUEL = Reg.liquid("rig_fuel", Reg.wet().density(850).viscosity(1000), 6, 1, MapColor.COLOR_ORANGE, StickyLiquid.Touch.NONE, false), BOOSTED = Reg.liquid("boosted_rig_fuel", Reg.wet().density(800).viscosity(800).lightLevel(7), 5, 1, MapColor.COLOR_MAGENTA, StickyLiquid.Touch.NONE, false),
            HEAVY_TAR = Reg.liquid("heavy_tar", Reg.wet().density(2200).viscosity(9000).motionScale(.004), 40, 3, MapColor.COLOR_BLACK, StickyLiquid.Touch.HOLD, false), CLEARSEEP = Reg.liquid("clearseep", Reg.wet().density(1050).viscosity(1000).canExtinguish(true).lightLevel(5), 6, 1, MapColor.COLOR_LIGHT_GREEN, StickyLiquid.Touch.NONE, false),
            HEAVY_MUD = Reg.liquid("heavy_mud", Reg.wet().density(2100).viscosity(6000).motionScale(.006), 28, 2, MapColor.TERRACOTTA_BLACK, StickyLiquid.Touch.HOLD, false), BITE_MUD = Reg.liquid("bite_mud", Reg.wet().density(1700).viscosity(3500), 18, 2, MapColor.COLOR_YELLOW, StickyLiquid.Touch.STING, false),
            COREMELT = Reg.liquid("coremelt", Reg.wet().density(3200).viscosity(900).temperature(2300).lightLevel(15).motionScale(.006), 5, 1, MapColor.QUARTZ, StickyLiquid.Touch.MELT, false);
    /** too hot for an ordinary bucket, tank or pipe */
    public static boolean hot(FluidStack f) { return !f.isEmpty() && f.getFluid().getFluidType().getTemperature(f) >= 2300; }
    public static final TagKey<Fluid> GASEOUS = net.neoforged.neoforge.common.Tags.Fluids.GASEOUS;
    public static final TagKey<Item> HEATPROOF = TagKey.create(Registries.ITEM, IronStar.rl("heatproof"));
    public static final TagKey<Block> KEEPS_HOT = TagKey.create(Registries.BLOCK, IronStar.rl("keeps_hot"));
    private static final ResourceKey<DamageType> BURNT = ResourceKey.create(Registries.DAMAGE_TYPE, IronStar.rl("coremelt"));
    public static DamageSource coremelt(Level l) { return l.damageSources().source(BURNT); }

    // ---- materials and parts
    public static final DeferredItem<Item> HUSK = Reg.item("husk"), LITHOLITE = Reg.item("litholite"), RIGPLAST = Reg.item("rigplast"), CRYSTAL_CELL = Reg.item("crystal_cell"), DENSE_CELL = Reg.item("dense_cell"), SEEP_DIAMOND = Reg.item("seep_diamond"), PITCH_URANIUM = Reg.item("pitch_uranium"),
            PISTON = Reg.item("hydraulic_piston"), ETCHED = Reg.item("etched_board"), HUM_CHIP = Reg.item("hum_chip"), CIRCUIT = Reg.item("pressure_circuit"), BLANK = Reg.item("upgrade_blank"), MEMORY_CHIP = Reg.item("memory_chip");
    /** they fade while carried: a piece lasts so many seconds on average */
    public static final DeferredItem<DuskItem> DUSKIUM_ORE = Reg.ITEMS.registerItem("duskium_ore", p -> new DuskItem(p, 900, false)), DUSKIUM = Reg.ITEMS.registerItem("duskium", p -> new DuskItem(p, 2400, true));
    public static final Map<Upgrade, DeferredItem<Upgrade.Card>> UPGRADE = new EnumMap<>(Upgrade.class);
    static { for (Upgrade u : Upgrade.values()) UPGRADE.put(u, Reg.ITEMS.registerItem(u.id(), p -> new Upgrade.Card(p.stacksTo(16), u))); }
    /** by "tip_body" */
    public static final Map<String, DeferredItem<HeadItem>> HEADS = new LinkedHashMap<>();
    static {
        for (HeadItem.Body b : HeadItem.Body.values()) for (HeadItem.Tip t : HeadItem.Tip.values()) {
            if (b == HeadItem.Body.RIGSTEEL && t == HeadItem.Tip.FERROTITE) continue;                                    // the one of stage 2
            String id = (b == HeadItem.Body.RIGSTEEL ? "" : b.name().toLowerCase(Locale.ROOT) + "_") + t.name().toLowerCase(Locale.ROOT) + "_drill_head"; int lasts = switch (t) { case FERROTITE -> 600; case PRESSIUM -> 1800; case SEEP_DIAMOND -> 3600; case SHADESTEEL -> 7200; case ABYSSITE -> 14_400; case COREGLASS -> 28_800; };
            HEADS.put(id, Reg.ITEMS.registerItem(id, p -> new HeadItem(p.durability(lasts), t, b)));
        }
    }

    // ---- blocks
    public static final DeferredBlock<Block> CASING = Reg.block("pressure_casing", () -> new Block(Reg.metal().strength(4f, 20f))), PITCHSTONE = Reg.block("pitchstone", () -> new Block(Reg.stone().strength(3f, 9f)));
    public static final DeferredBlock<FoamBlock> TARFOAM = Reg.block("tarfoam", () -> new FoamBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(.4f).sound(SoundType.WOOL)));
    public static final DeferredBlock<TransparentBlock> EMBERGLASS = Reg.block("emberglass", () -> new TransparentBlock(Reg.open(BlockBehaviour.Properties.of()).mapColor(MapColor.FIRE).strength(1.5f, 1200f).sound(SoundType.GLASS).lightLevel(s -> 9)));
    public static final DeferredBlock<DuctBlock> HP_PIPE = Reg.block("high_pressure_pipe", () -> new DuctBlock(Reg.open(Reg.metal()).strength(2f, 20f), false, false, 4000, 4));
    public static final DeferredBlock<HeatBlock> RECYCLER = Reg.block("recycler", () -> new HeatBlock(Reg.open(Reg.metal()), RecyclerBE::new, Shapes.block())), AUTO_BENCH = Reg.block("auto_bench", () -> new HeatBlock(Reg.open(Reg.metal()), AutoBenchBE::new, Shapes.block()));
    public static final DeferredBlock<SmallBlock> BATTERY = Reg.block("battery_bank", () -> new SmallBlock(Reg.open(Reg.metal()).lightLevel(s -> s.getValue(HeatBlock.LIT) ? 5 : 0), BatteryBE::new, Shapes.block())), PUMP = Reg.block("pipeline_pump", () -> new SmallBlock(Reg.open(Reg.metal()), PumpBE::new, Shapes.block())),
            FLARE = Reg.block("flare_stack", () -> new SmallBlock(Reg.open(Reg.metal()).lightLevel(s -> s.getValue(HeatBlock.LIT) ? 15 : 0), FlareBE::new, Shapes.or(Block.box(3, 0, 3, 13, 3, 13), Block.box(5, 3, 5, 11, 16, 11)))),
            HOLO = Reg.block("hologram_projector", () -> new SmallBlock(Reg.open(Reg.metal()).lightLevel(s -> s.getValue(HeatBlock.LIT) ? 8 : 0), HoloBE::new, Block.box(1, 0, 1, 15, 8, 15))), LIFT = Reg.block("lift_pad", () -> new SmallBlock(Reg.open(Reg.metal()).lightLevel(s -> s.getValue(HeatBlock.LIT) ? 9 : 0), LiftBE::new, Block.box(0, 0, 0, 16, 4, 16))),
            CRATE = Reg.block("hover_crate", () -> new SmallBlock(Reg.open(Reg.metal()).strength(1.2f), CrateBE::new, Block.box(1, 2, 1, 15, 15, 15)));
    public static final DeferredBlock<WorksControl> CONTROLLER = Reg.block("works_controller", () -> new WorksControl(Reg.open(Reg.metal()).pushReaction(PushReaction.BLOCK)));
    /** the block at the front of each works, and its walls. No items: a Works Controller makes them */
    public static final Map<Works, DeferredBlock<WorksCore>> CORE = new EnumMap<>(Works.class); public static final Map<Works, DeferredBlock<WorksShell>> SHELL = new EnumMap<>(Works.class);
    private static WorksBE inside(Works w, BlockPos p, BlockState s) { return switch (w) { case GAS_TURBINE, MELT_GENERATOR -> new EngineBE(p, s); case SURVEY_STATION -> new StationBE(p, s); case CONTROL_ROOM -> new RoomBE(p, s); case DEPOT -> new DepotBE(p, s); case CLASH_GENERATOR -> new ClashBE(p, s); case DUSK_BEACON -> new BeaconBE(p, s); case LAUNCH_GATE -> new GateBE(p, s); case COLD_REACTOR, LARGE_REACTOR, GRAND_REACTOR -> new ReactorBE(p, s); default -> new PlantBE(p, s); }; }
    static { for (Works w : Works.values()) {
        CORE.put(w, Reg.BLOCKS.register(w.id(), () -> new WorksCore(w, Reg.open(Reg.metal()).lightLevel(s -> s.getValue(HeatBlock.LIT) ? 7 : 0).pushReaction(PushReaction.BLOCK), (p, s) -> inside(w, p, s))));
        SHELL.put(w, Reg.BLOCKS.register(w.id() + "_shell", () -> new WorksShell(w, Reg.open(Reg.metal()).dynamicShape().pushReaction(PushReaction.BLOCK).noLootTable())));
    } }

    // ---- tools
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Boolean>> DENSE = Reg.DATA.registerComponentType("dense", b -> b.persistent(com.mojang.serialization.Codec.BOOL).networkSynchronized(ByteBufCodecs.BOOL));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<BlockPos>> START = Reg.DATA.registerComponentType("start", b -> b.persistent(BlockPos.CODEC).networkSynchronized(BlockPos.STREAM_CODEC));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> MODE = Reg.DATA.registerComponentType("mode", b -> b.persistent(com.mojang.serialization.Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT));
    public static final DeferredItem<ResonatorItem> RESONATOR = Reg.ITEMS.registerItem("resonator", p -> new ResonatorItem(p.durability(1200)));
    public static final DeferredItem<PipeGunItem> PIPE_GUN = Reg.ITEMS.registerItem("pipe_gun", p -> new PipeGunItem(p.durability(400)));
    public static final DeferredItem<MemoryCardItem> MEMORY_CARD = Reg.ITEMS.registerItem("memory_card", p -> new MemoryCardItem(p.stacksTo(1)));
    static final DeferredHolder<ArmorMaterial, ArmorMaterial> WARM = Reg.ARMOR.register("warm", Wearables::warm);
    public static final DeferredItem<ArmorItem> JACKET = Reg.ITEMS.registerItem("warm_jacket", p -> new ArmorItem(WARM, ArmorItem.Type.CHESTPLATE, p.durability(ArmorItem.Type.CHESTPLATE.getDurability(22))));

    // ---- block entities and windows
    static DeferredBlock<?>[] cores(Works... w) { return java.util.Arrays.stream(w).map(CORE::get).toArray(DeferredBlock[]::new); }
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PlantBE>> PLANT_BE = Reg.be("plant", PlantBE::new, cores(Works.GAS_SEPARATOR, Works.FIELD_STILL, Works.DUSKIUM_SEPARATOR, Works.ARC_KILN, Works.MELT_FORGE, Works.ROD_ASSEMBLER));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<EngineBE>> ENGINE_BE = Reg.be("engine", EngineBE::new, cores(Works.GAS_TURBINE, Works.MELT_GENERATOR));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<StationBE>> STATION_BE = Reg.be("survey_station", StationBE::new, cores(Works.SURVEY_STATION));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RoomBE>> ROOM_BE = Reg.be("control_room", RoomBE::new, cores(Works.CONTROL_ROOM));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DepotBE>> DEPOT_BE = Reg.be("depot", DepotBE::new, cores(Works.DEPOT));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BatteryBE>> BATTERY_BE = Reg.be("battery_bank", BatteryBE::new, BATTERY, Reg4.GLOAM_BATTERY);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PumpBE>> PUMP_BE = Reg.be("pipeline_pump", PumpBE::new, PUMP);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FlareBE>> FLARE_BE = Reg.be("flare_stack", FlareBE::new, FLARE);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<HoloBE>> HOLO_BE = Reg.be("hologram_projector", HoloBE::new, HOLO);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LiftBE>> LIFT_BE = Reg.be("lift_pad", LiftBE::new, LIFT);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CrateBE>> CRATE_BE = Reg.be("hover_crate", CrateBE::new, CRATE);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RecyclerBE>> RECYCLER_BE = Reg.be("recycler", RecyclerBE::new, RECYCLER);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AutoBenchBE>> AUTO_BE = Reg.be("auto_bench", AutoBenchBE::new, AUTO_BENCH);

    interface Opens<M, B> { M open(int id, net.minecraft.world.entity.player.Inventory inv, B be); }
    static <M extends net.minecraft.world.inventory.AbstractContainerMenu, B> DeferredHolder<MenuType<?>, MenuType<M>> menu(String id, Class<B> c, Opens<M, B> f) {
        return Reg.MENUS.register(id, () -> IMenuTypeExtension.create((n, inv, buf) -> { BlockPos at = buf.readBlockPos(); var be = inv.player.level().getBlockEntity(at); if (c.isInstance(be)) return f.open(n, inv, c.cast(be)); throw new IllegalStateException("no " + id + " at " + at); }));
    }
    public static final DeferredHolder<MenuType<?>, MenuType<WorksMenu>> WORKS_MENU = menu("works", WorksBE.class, WorksMenu::new);
    public static final DeferredHolder<MenuType<?>, MenuType<DepotMenu>> DEPOT_MENU = menu("depot", DepotBE.class, DepotMenu::new);
    public static final DeferredHolder<MenuType<?>, MenuType<RoomMenu>> ROOM_MENU = menu("control_room", RoomBE.class, RoomMenu::new);
    public static final DeferredHolder<MenuType<?>, MenuType<PlanMenu>> PLAN_MENU = Reg.MENUS.register("plans", () -> IMenuTypeExtension.create((n, inv, buf) -> new PlanMenu(n, inv, buf.readBlockPos())));

    /** the rig or works that this block is a piece of, or null */
    public static Big big(Level l, BlockPos p) {
        BlockState s = l.getBlockState(p); if (s.getBlock() instanceof WorksShell w) return w.be(l, p, s); if (com.daworld.ironstar.block.GiantBlocks.fixed(s)) return com.daworld.ironstar.machine.GiantBE.at(l, p, com.daworld.ironstar.machine.GiantBE.class);
        return l.getBlockEntity(s.is(Reg.RIG_SHELL.get()) ? RigShell.front(p, s) : p) instanceof Big b && b.plan() != null ? b : null;
    }

    static void caps(RegisterCapabilitiesEvent e) {
        for (Works w : Works.values()) for (Block b : new Block[]{CORE.get(w).get(), SHELL.get(w).get()}) {
            e.registerBlock(Capabilities.ItemHandler.BLOCK, (l, p, s, be, side) -> big(l, p) instanceof WorksBE x && x.ready() ? x.goods(0) : null, b);
            e.registerBlock(Capabilities.FluidHandler.BLOCK, (l, p, s, be, side) -> big(l, p) instanceof WorksBE x && x.ready() ? x.inlet() : null, b);
            e.registerBlock(Capabilities.EnergyStorage.BLOCK, (l, p, s, be, side) -> big(l, p) instanceof WorksBE x && x.ready() && x.cell.getMaxEnergyStored() > 0 ? x.cell : null, b);
        }
        e.registerBlock(Capabilities.FluidHandler.BLOCK, (l, p, s, b, side) -> Ducts.fluid(l, p, side, HP_PIPE.get()), HP_PIPE.get());
        e.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, BATTERY_BE.get(), (b, side) -> side == null ? null : b.side(side)); e.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, PUMP_BE.get(), (b, side) -> b.cell);
        e.registerBlockEntity(Capabilities.FluidHandler.BLOCK, FLARE_BE.get(), (b, side) -> b.tank); e.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, FLARE_BE.get(), (b, side) -> b.cell);
        e.registerBlockEntity(Capabilities.ItemHandler.BLOCK, CRATE_BE.get(), (b, side) -> b.piped);
        for (var t : java.util.List.of(RECYCLER_BE, AUTO_BE)) { e.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, t.get(), (b, side) -> ((HeatBE) b).cell); e.registerBlockEntity(Capabilities.ItemHandler.BLOCK, t.get(), (b, side) -> ((HeatBE) b).piped(side)); }
        e.registerItem(Capabilities.FluidHandler.ITEM, (s, c) -> new MeltBucketItem.Holds(s), MELT_BUCKET.get(), COREMELT.bucket().get());
    }
    /** Coremelt and water leave Corestone's plain cousin, deepslate; Tarfire it only heats */
    static void meet() {
        net.neoforged.neoforge.fluids.FluidInteractionRegistry.addInteraction(COREMELT.type().get(), new net.neoforged.neoforge.fluids.FluidInteractionRegistry.InteractionInformation(net.neoforged.neoforge.common.NeoForgeMod.WATER_TYPE.value(), f -> f.isSource() ? Reg.CINDER_CRUST.get().defaultBlockState() : net.minecraft.world.level.block.Blocks.DEEPSLATE.defaultBlockState()));
    }
    static void load() { }
}
