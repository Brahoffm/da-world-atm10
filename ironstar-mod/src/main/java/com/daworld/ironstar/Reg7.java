package com.daworld.ironstar;

import com.daworld.ironstar.block.*;
import com.daworld.ironstar.block.GiantBlocks.*;
import com.daworld.ironstar.item.*;
import com.daworld.ironstar.machine.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;

import java.util.*;

/** Stage 7: the Faultbreaker, the liquids it presses out of the rock, and the finds that only a catalyst brings up. */
public final class Reg7 {
    private static BlockBehaviour.Properties hull() { return Reg.metal().strength(3f, 12f).pushReaction(PushReaction.BLOCK); }
    // ---- blocks to build with
    public static final DeferredBlock<Plain> CONCRETE = Reg.block("pad_concrete", () -> new Plain(Reg.stone().mapColor(MapColor.STONE).strength(2.5f, 60f).pushReaction(PushReaction.BLOCK))), CASING = Reg.block("fault_casing", () -> new Plain(hull())), RING = Reg.block("pressure_ring", () -> new Plain(hull().mapColor(MapColor.COLOR_LIGHT_GREEN).lightLevel(s -> 12))), PUMP = Reg.block("frack_pump", () -> new Plain(hull())), VALVE = Reg.block("relief_valve", () -> new Plain(Reg.open(hull()))), LAMP = Reg.block("faultglow_lamp", () -> new Plain(hull().mapColor(MapColor.COLOR_LIGHT_GREEN).lightLevel(s -> 15)));
    public static final DeferredBlock<Wet> TRUSS = Reg.block("red_truss", () -> new Wet(Reg.open(Reg.metal()), net.minecraft.world.phys.shapes.Shapes.block()));
    public static final DeferredBlock<Plain> NEBULA_GLASS = Reg.block("nebula_glass", () -> new Plain(Reg.open(BlockBehaviour.Properties.of()).mapColor(MapColor.COLOR_PURPLE).strength(1f, 6f).sound(SoundType.GLASS).lightLevel(s -> 10).pushReaction(PushReaction.BLOCK)) { @Override protected boolean skipRendering(net.minecraft.world.level.block.state.BlockState s, net.minecraft.world.level.block.state.BlockState n, net.minecraft.core.Direction d) { return n.is(this) || super.skipRendering(s, n, d); } });
    // ---- the Faultbreaker
    public static final DeferredBlock<FaultBlocks.PortBlock> PORT = Reg.BLOCKS.register("faultbreaker_port", () -> new FaultBlocks.PortBlock(hull().noLootTable()));
    public static final DeferredBlock<Terminal> TERMINAL = Reg.BLOCKS.register("faultbreaker_terminal", () -> new Terminal(Reg.open(Reg.metal()).noLootTable().lightLevel(s -> 7)));
    public static final DeferredBlock<FaultBlocks.Socket> SOCKET = Reg.BLOCKS.register("faultbreaker_socket", () -> new FaultBlocks.Socket(Reg.open(Reg.metal()).noLootTable().lightLevel(s -> 3 + 2 * s.getValue(Console.LEVEL))));
    public static final DeferredBlock<Controller> CONTROLLER = Reg.BLOCKS.register("faultbreaker_controller", () -> new Controller(Reg.open(Reg.metal()).lightLevel(s -> s.getValue(HeatBlock.LIT) ? 12 : 6).pushReaction(PushReaction.BLOCK), FaultBE::new));
    public static final DeferredItem<BlockItem> CONTROLLER_ITEM = Reg.ITEMS.registerItem("faultbreaker_controller", p -> new BlockItem(CONTROLLER.get(), p.stacksTo(1)));
    // ---- materials and parts
    public static final DeferredItem<Item> SHARD = Reg.ITEMS.registerItem("fault_shard", p -> new Item(p.rarity(Rarity.RARE))), SALT = Reg.item("lithium_salt"), LITHIUM_CELL = Reg.item("lithium_cell"), CIRCUIT = Reg.item("fault_processor");
    /** three hours of pumping */
    public static final DeferredItem<Item> PERFORATOR = Reg.ITEMS.registerItem("perforator", p -> new Item(p.durability(10_800).setNoRepair())), USED_PERFORATOR = Reg.item("used_perforator");
    public static final Map<FaultBlocks.Shed, DeferredItem<Item>> SUPPLY = new EnumMap<>(FaultBlocks.Shed.class), USED = new EnumMap<>(FaultBlocks.Shed.class);
    static { String[] id = {"water_sieve", "sand_binder", "burner_tip", "quake_roll", "valve_spring", "waking_salt", "light_prism"}; for (var r : FaultBlocks.Shed.values()) { SUPPLY.put(r, Reg.ITEMS.registerItem(id[r.ordinal()], p -> new Item(p.stacksTo(16)))); USED.put(r, Reg.item("used_" + id[r.ordinal()])); } }
    public static final DeferredItem<ShaleItem> SOUNDER = Reg.ITEMS.registerItem("shale_sounder", p -> new ShaleItem(p.stacksTo(1)));
    /** one in each giant, and only with a catalyst */
    public static final DeferredItem<Item> MOON = Reg.ITEMS.registerItem("drowned_moon", Reg7::find), SEED = Reg.ITEMS.registerItem("planet_seed", Reg7::find), EMBER = Reg.ITEMS.registerItem("first_ember", Reg7::find);
    private static Item find(Item.Properties p) { return new Item(p.rarity(Rarity.EPIC).fireResistant().stacksTo(16)) { @Override public boolean isFoil(ItemStack s) { return true; } }; }
    // ---- liquids
    public static final Reg.Liquid SHALE = Reg.liquid("shale_oil", Reg.wet().density(950).viscosity(4200).motionScale(.009), 18, 2, MapColor.COLOR_BROWN, StickyLiquid.Touch.NONE, false);
    public static final Reg.Liquid LITHIUM = Reg.liquid("lithium_brine", Reg.wet().density(1250).viscosity(1200).canExtinguish(true), 6, 1, MapColor.COLOR_PINK, StickyLiquid.Touch.NONE, false);
    public static final Reg.Liquid NEBULA = Reg.liquid("nebula_gas", Reg.wet().density(-900).viscosity(250).lightLevel(9), 5, 1, MapColor.COLOR_PURPLE, StickyLiquid.Touch.NONE, true);
    public static final Reg.Liquid FAULTLIGHT = Reg.liquid("faultlight", Reg.wet().density(1500).viscosity(900).lightLevel(15), 6, 1, MapColor.COLOR_LIGHT_GREEN, StickyLiquid.Touch.NONE, false);
    public static final Reg.Liquid FAULT_FUEL = Reg.liquid("fault_fuel", Reg.wet().density(780).viscosity(600).lightLevel(11), 5, 1, MapColor.COLOR_LIGHT_GREEN, StickyLiquid.Touch.NONE, false);
    // ---- the machine
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FaultBE>> FAULT_BE = Reg.be("faultbreaker", FaultBE::new, CONTROLLER);
    public static final DeferredHolder<MenuType<?>, MenuType<FaultMenu>> FAULT_MENU = Reg3.menu("faultbreaker", FaultBE.class, FaultMenu::new);
    static void caps(RegisterCapabilitiesEvent e) {
        e.registerBlock(Capabilities.EnergyStorage.BLOCK, (l, p, s, b, side) -> FaultBE.power(l, p, s), PORT.get()); e.registerBlock(Capabilities.ItemHandler.BLOCK, (l, p, s, b, side) -> FaultBE.goods(l, p, s), PORT.get()); e.registerBlock(Capabilities.FluidHandler.BLOCK, (l, p, s, b, side) -> FaultBE.fluids(l, p, s), PORT.get()); e.registerBlockEntity(Capabilities.ItemHandler.BLOCK, FAULT_BE.get(), (b, side) -> b.goods);
    }
    static void load() { }
}
