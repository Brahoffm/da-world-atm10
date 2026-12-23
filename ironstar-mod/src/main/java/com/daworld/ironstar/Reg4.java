package com.daworld.ironstar;

import com.daworld.ironstar.block.*;
import com.daworld.ironstar.item.*;
import com.daworld.ironstar.machine.*;
import com.daworld.ironstar.world.Ducts;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.TintedGlassBlock;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.shapes.Shapes;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.fluids.FluidInteractionRegistry;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;

/** Stage 4, Fissile: the Cold Reactor and its rods, Duskwater, the clash of hot and cold, the suits, and the Launch Gate. The metals and stones are in {@link Reg}, the works in {@link Works}. */
public final class Reg4 {
    // ---- the cold end of the heat ladder: six steps below nothing
    public static final Reg.Liquid DUSKWATER = Reg.liquid("duskwater", Reg.wet().density(1600).viscosity(1400).temperature(90).lightLevel(4).canExtinguish(true).motionScale(.008), 8, 1, MapColor.COLOR_PURPLE, StickyLiquid.Touch.CHILL, false);

    // ---- tags
    private static TagKey<Item> items(String n) { return TagKey.create(Registries.ITEM, IronStar.rl(n)); }
    private static TagKey<Block> blocks(String n) { return TagKey.create(Registries.BLOCK, IronStar.rl(n)); }
    /** the pieces of the two suits; boots that Bite and bare wire don't get through; food a Cold Locker grows back; what the Melt Lance burns up */
    public static final TagKey<Item> SEALED = items("sealed_suit"), EMBER = items("ember_suit"), BITE_PROOF = items("bite_proof_boots"), GROWS_BACK = items("grows_back"), MELTS_AWAY = items("melts_away"), RADIATES_ITEM = items("radiates");
    public static final TagKey<Block> LANCE_MELTS = blocks("lance_melts"), LANCE_SPARES = blocks("melt_lance_spares"), RADIATES = blocks("radiates");

    // ---- materials and parts
    public static final DeferredItem<Item> CANISTER = Reg.ITEMS.registerItem("pressium_canister", p -> new Item(p.stacksTo(1))), WAFER = Reg.item("dusk_wafer"), PROCESSOR = Reg.item("dusk_processor"), CLOTH = Reg.item("sealed_cloth"), SHELL = Reg.item("rod_shell"), SPENT = Reg.item("spent_rod"), LENS = Reg.item("dusk_lens"), EXCHANGER = Reg.item("heat_exchanger"), COLD_CORE = Reg.item("cold_core");
    public static final Map<RodItem.Kind, DeferredItem<RodItem>> RODS = new EnumMap<>(RodItem.Kind.class);
    static { for (RodItem.Kind k : RodItem.Kind.values()) RODS.put(k, Reg.ITEMS.registerItem(k.id(), p -> new RodItem(p.durability(k.lasts).setNoRepair(), k))); }

    // ---- blocks
    public static final DeferredBlock<WorksControl> REACTOR_CONTROLLER = Reg.block("reactor_controller", () -> new WorksControl(Reg.open(Reg.metal()).pushReaction(PushReaction.BLOCK)));
    private static BlockBehaviour.Properties glass() { return Reg.open(BlockBehaviour.Properties.of()).strength(2f, 1200f).sound(SoundType.GLASS); }
    public static final DeferredBlock<TintedGlassBlock> GLOAMGLASS = Reg.block("gloamglass", () -> new TintedGlassBlock(glass().mapColor(MapColor.COLOR_PURPLE)));
    public static final DeferredBlock<TransparentBlock> PITCHGLASS = Reg.block("pitchglass", () -> new TransparentBlock(glass().mapColor(MapColor.COLOR_LIGHT_GREEN).lightLevel(s -> 11)));
    /** two hundred times what bare wire carries */
    public static final DeferredBlock<DuctBlock> CABLE = Reg.block("nightcopper_cable", () -> new DuctBlock(Reg.open(Reg.metal()).strength(.8f), true, false, 200_000, 3));
    public static final DeferredBlock<SmallBlock> GLOAM_BATTERY = Reg.block("gloam_battery", () -> new SmallBlock(Reg.open(Reg.metal()).strength(4f, 20f).lightLevel(s -> s.getValue(HeatBlock.LIT) ? 5 : 0), BatteryBE::new, Shapes.block())), LOCKER = Reg.block("cold_locker", () -> new SmallBlock(Reg.open(Reg.metal()), LockerBE::new, Shapes.block()));
    public static final DeferredBlock<LampBlock> LAMP = Reg.block("gloam_lamp", () -> new LampBlock(Reg.open(Reg.metal()).sound(SoundType.GLASS).lightLevel(s -> s.getValue(LampBlock.MODE) == LampBlock.Mode.LIGHT ? 14 : 0)));

    // ---- tools and gear
    public static final DeferredItem<MeterItem> METER = Reg.ITEMS.registerItem("radiation_meter", p -> new MeterItem(p.stacksTo(1)));
    public static final DeferredItem<LanceItem> LANCE = Reg.ITEMS.registerItem("thermal_lance", p -> new LanceItem(p.durability(1500)));
    public static final DeferredItem<MeltLanceItem> MELT_LANCE = Reg.ITEMS.registerItem("melt_lance", p -> new MeltLanceItem(p.stacksTo(1)));
    public static final Map<ShadeTool.Kind, DeferredItem<ShadeTool>> TOOLS = new EnumMap<>(ShadeTool.Kind.class);
    static { for (ShadeTool.Kind k : ShadeTool.Kind.values()) TOOLS.put(k, Reg.ITEMS.registerItem(k.id(), p -> new ShadeTool(p, k))); }
    static final DeferredHolder<ArmorMaterial, ArmorMaterial> SEALED_ARMOR = Reg.ARMOR.register("sealed", () -> Suits.sealed()), EMBER_ARMOR = Reg.ARMOR.register("ember", () -> Suits.emberly()), GOGGLE_ARMOR = Reg.ARMOR.register("goggles", () -> Suits.goggles());
    public static final DeferredItem<ArmorItem> GOGGLES = Reg.ITEMS.registerItem("night_goggles", p -> new ArmorItem(GOGGLE_ARMOR, ArmorItem.Type.HELMET, p.durability(ArmorItem.Type.HELMET.getDurability(25))));
    /** by id: sealed_hood, sealed_jacket, sealed_trousers, sealed_boots, and the same of ember */
    public static final Map<String, DeferredItem<ArmorItem>> SUIT = new LinkedHashMap<>();
    static {
        String[] piece = {"hood", "jacket", "trousers", "boots"}; ArmorItem.Type[] type = {ArmorItem.Type.HELMET, ArmorItem.Type.CHESTPLATE, ArmorItem.Type.LEGGINGS, ArmorItem.Type.BOOTS};
        for (int k = 0; k < 4; k++) { ArmorItem.Type t = type[k]; String id = "sealed_" + piece[k]; SUIT.put(id, Reg.ITEMS.registerItem(id, p -> new ArmorItem(SEALED_ARMOR, t, p.durability(t.getDurability(30))))); }
        for (int k = 0; k < 4; k++) { ArmorItem.Type t = type[k]; String id = "ember_" + piece[k]; SUIT.put(id, Reg.ITEMS.registerItem(id, p -> new ArmorItem(EMBER_ARMOR, t, p.fireResistant().durability(t.getDurability(42))))); }
    }

    // ---- block entities and windows
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ReactorBE>> REACTOR_BE = Reg.be("reactor", ReactorBE::new, Reg3.cores(Works.COLD_REACTOR, Works.LARGE_REACTOR, Works.GRAND_REACTOR));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ClashBE>> CLASH_BE = Reg.be("clash_generator", ClashBE::new, Reg3.cores(Works.CLASH_GENERATOR));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BeaconBE>> BEACON_BE = Reg.be("dusk_beacon", BeaconBE::new, Reg3.cores(Works.DUSK_BEACON));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GateBE>> GATE_BE = Reg.be("launch_gate", GateBE::new, Reg3.cores(Works.LAUNCH_GATE));
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LockerBE>> LOCKER_BE = Reg.be("cold_locker", LockerBE::new, LOCKER);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LampBlock.Here>> LAMP_BE = Reg.be("gloam_lamp", LampBlock.Here::new, LAMP);
    public static final DeferredHolder<MenuType<?>, MenuType<ReactorMenu>> REACTOR_MENU = Reg3.menu("reactor", ReactorBE.class, ReactorMenu::new);

    static void caps(RegisterCapabilitiesEvent e) {
        e.registerBlock(Capabilities.EnergyStorage.BLOCK, (l, p, s, b, side) -> Ducts.power(l, p, side, CABLE.get()), CABLE.get()); e.registerBlockEntity(Capabilities.ItemHandler.BLOCK, LOCKER_BE.get(), (b, side) -> b.piped);
        for (var t : TOOLS.values()) e.registerItem(Capabilities.EnergyStorage.ITEM, (s, c) -> new net.neoforged.neoforge.energy.ComponentEnergyStorage(s, Reg.CHARGE.get(), ShadeTool.ROOM, 100_000, 0), t.get());
        e.registerItem(Capabilities.FluidHandler.ITEM, (s, c) -> new MeltLanceItem.Holds(s), MELT_LANCE.get());
    }
    /** Coremelt that meets Duskwater turns to Twinstone; Duskwater freezes water it runs into */
    static void meet() {
        FluidInteractionRegistry.addInteraction(Reg3.COREMELT.type().get(), new FluidInteractionRegistry.InteractionInformation(DUSKWATER.type().get(), f -> f.isSource() ? Reg.STONE.get("twinstone").get().defaultBlockState() : net.minecraft.world.level.block.Blocks.SMOOTH_BASALT.defaultBlockState()));
        FluidInteractionRegistry.addInteraction(DUSKWATER.type().get(), new FluidInteractionRegistry.InteractionInformation(net.neoforged.neoforge.common.NeoForgeMod.WATER_TYPE.value(), f -> f.isSource() ? net.minecraft.world.level.block.Blocks.BLUE_ICE.defaultBlockState() : net.minecraft.world.level.block.Blocks.PACKED_ICE.defaultBlockState()));
    }
    static void load() { }
}
