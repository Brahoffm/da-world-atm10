package com.daworld.ironstar;

import com.daworld.ironstar.block.*;
import com.daworld.ironstar.block.BeltBlocks.*;
import com.daworld.ironstar.block.GiantBlocks.*;
import com.daworld.ironstar.item.*;
import com.daworld.ironstar.machine.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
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

/** Stage 6: the Shattered Belt, what is found there, and the Worldeater that digs it. */
public final class Reg6 {
    private static BlockBehaviour.Properties rock() { return Reg.stone().mapColor(MapColor.TERRACOTTA_LIGHT_GRAY).strength(1.8f, 9f); }
    private static BlockBehaviour.Properties hull() { return Reg.metal().strength(3f, 12f).pushReaction(PushReaction.BLOCK); }
    // ---- the ground
    public static final DeferredBlock<Block> DUST = Reg.block("belt_dust", () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_GRAY).strength(.6f).sound(SoundType.SAND))), CRUST = Reg.block("hot_crust", () -> new Block(rock().mapColor(MapColor.COLOR_ORANGE).lightLevel(s -> 9))), ORE = Reg.block("beltium_ore", () -> new Block(rock().strength(3.5f, 9f)));
    public static final DeferredBlock<Wet> SHARDS = Reg.block("star_shard_cluster", () -> new Wet(Reg.open(BlockBehaviour.Properties.of()).mapColor(MapColor.COLOR_LIGHT_BLUE).strength(.8f).sound(SoundType.AMETHYST_CLUSTER).noCollission().lightLevel(s -> 8).pushReaction(PushReaction.DESTROY), Block.box(3, 0, 3, 13, 12, 13)));
    // ---- blocks to build with
    public static final DeferredBlock<Plain> PLASMA = Reg.block("plasma_hull", () -> new Plain(hull().mapColor(MapColor.COLOR_PURPLE).lightLevel(s -> 13)));
    private static final DeferredBlock<Plain> GLASS_BLOCK = Reg.block("coreglass_block", () -> new Plain(hull().sound(SoundType.AMETHYST).mapColor(MapColor.COLOR_ORANGE).lightLevel(s -> 15))), STAR_LAMP = Reg.block("star_lamp", () -> new Plain(hull().mapColor(MapColor.COLOR_LIGHT_BLUE).lightLevel(s -> 15)));
    // ---- living there
    public static final DeferredBlock<AirMaker> AIR_MAKER = Reg.block("air_maker", () -> new AirMaker(Reg.open(Reg.metal()).lightLevel(s -> s.getValue(HeatBlock.LIT) ? 8 : 0), 10, 20)), RETURN_PAD = Reg.BLOCKS.register("return_pad", () -> new AirMaker(Reg.metal().strength(-1f, 3_600_000f).noLootTable().lightLevel(s -> 13), 7, 0));
    public static final DeferredBlock<PadBlock> RELAY_PAD = Reg.block("relay_pad", () -> new PadBlock(Reg.open(Reg.metal()).lightLevel(s -> 7)));
    // ---- the Worldeater
    public static final DeferredBlock<EaterBlocks.PortBlock> PORT = Reg.BLOCKS.register("worldeater_port", () -> new EaterBlocks.PortBlock(hull().noLootTable()));
    public static final DeferredBlock<Terminal> TERMINAL = Reg.BLOCKS.register("worldeater_terminal", () -> new Terminal(Reg.open(Reg.metal()).noLootTable().lightLevel(s -> 7)));
    public static final DeferredBlock<EaterBlocks.Socket> SOCKET = Reg.BLOCKS.register("worldeater_socket", () -> new EaterBlocks.Socket(Reg.open(Reg.metal()).noLootTable().lightLevel(s -> 3 + 2 * s.getValue(Console.LEVEL))));
    public static final DeferredBlock<Controller> CONTROLLER = Reg.BLOCKS.register("worldeater_controller", () -> new Controller(Reg.open(Reg.metal()).lightLevel(s -> s.getValue(HeatBlock.LIT) ? 12 : 6).pushReaction(PushReaction.BLOCK), EaterBE::new));
    public static final DeferredItem<BlockItem> CONTROLLER_ITEM = Reg.ITEMS.registerItem("worldeater_controller", p -> new BlockItem(CONTROLLER.get(), p.stacksTo(1)));
    // ---- materials and parts
    public static final DeferredItem<Item> RAW = Reg.item("raw_beltium"), SHARD = Reg.item("star_shard"), STAR_DUST = Reg.item("star_dust"), COREGLASS = Reg.ITEMS.registerItem("coreglass", p -> new Item(p.rarity(Rarity.RARE).fireResistant())), GLASS_DUST = Reg.item("coreglass_dust"), CIRCUIT = Reg.item("core_processor"), FRAME = Reg.item("excavator_frame"), BOOM = Reg.item("boom_section"), BUCKET = Reg.item("digger_bucket"), HUB = Reg.item("wheel_hub"), JET = Reg.item("plasma_jet");
    /** three hours of digging */
    public static final DeferredItem<Item> TEETH = Reg.ITEMS.registerItem("bucket_teeth", p -> new Item(p.durability(10_800).setNoRepair())), USED_TEETH = Reg.item("used_bucket_teeth");
    public static final Map<EaterBlocks.Deck, DeferredItem<Item>> SUPPLY = new EnumMap<>(EaterBlocks.Deck.class), USED = new EnumMap<>(EaterBlocks.Deck.class);
    static { String[] id = {"air_canister", "coolant_pack", "sorting_screen", "crusher_jaw", "weld_rods", "signal_crystal", "core_filter"}; for (var r : EaterBlocks.Deck.values()) { SUPPLY.put(r, Reg.ITEMS.registerItem(id[r.ordinal()], p -> new Item(p.stacksTo(16)))); USED.put(r, Reg.item("used_" + id[r.ordinal()])); } }
    public static final DeferredItem<SeamItem> SEAM = Reg.ITEMS.registerItem("seam_finder", p -> new SeamItem(p.stacksTo(1)));
    static final DeferredHolder<ArmorMaterial, ArmorMaterial> DRIFT_ARMOR = Reg.ARMOR.register("drift", Suits::drift);
    /** half the weight, a step up of a whole block, and no fall hurts */
    public static final DeferredItem<ArmorItem> BOOTS = Reg.ITEMS.registerItem("drift_boots", p -> new ArmorItem(DRIFT_ARMOR, ArmorItem.Type.BOOTS, p.durability(ArmorItem.Type.BOOTS.getDurability(40)).attributes(Suits.drifting())));
    public static final Reg.Liquid SUNMELT = Reg.liquid("sunmelt", Reg.wet().density(3600).viscosity(700).temperature(3100).lightLevel(15).motionScale(.005), 4, 1, MapColor.COLOR_PINK, StickyLiquid.Touch.MELT, false);
    // ---- the machines
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AirBE>> AIR_BE = Reg.be("air_maker", AirBE::new, AIR_MAKER, RETURN_PAD);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PadBE>> PAD_BE = Reg.be("relay_pad", PadBE::new, RELAY_PAD);
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<EaterBE>> EATER_BE = Reg.be("worldeater", EaterBE::new, CONTROLLER);
    public static final DeferredHolder<MenuType<?>, MenuType<EaterMenu>> EATER_MENU = Reg3.menu("worldeater", EaterBE.class, EaterMenu::new);
    static void caps(RegisterCapabilitiesEvent e) {
        e.registerBlock(Capabilities.EnergyStorage.BLOCK, (l, p, s, b, side) -> EaterBE.power(l, p, s), PORT.get()); e.registerBlock(Capabilities.ItemHandler.BLOCK, (l, p, s, b, side) -> EaterBE.goods(l, p, s), PORT.get()); e.registerBlockEntity(Capabilities.ItemHandler.BLOCK, EATER_BE.get(), (b, side) -> b.goods);
        e.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, AIR_BE.get(), (b, side) -> b.cell); e.registerBlockEntity(Capabilities.ItemHandler.BLOCK, PAD_BE.get(), (b, side) -> b.box()); e.registerItem(Capabilities.FluidHandler.ITEM, (s, c) -> new MeltBucketItem.Holds(s), SUNMELT.bucket().get());
    }
    static void load() { }
}
