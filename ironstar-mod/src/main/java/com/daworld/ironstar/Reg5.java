package com.daworld.ironstar;

import com.daworld.ironstar.block.GiantBlocks;
import com.daworld.ironstar.block.GiantBlocks.*;
import com.daworld.ironstar.block.HeatBlock;
import com.daworld.ironstar.item.*;
import com.daworld.ironstar.machine.*;
import net.minecraft.core.registries.*;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.*;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.capabilities.*;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.*;
import net.neoforged.neoforge.registries.*;

import java.util.*;

/** Stage 5, the Leviathan: an offshore platform made of real blocks, the metal of the deep sea, and what goes with both. */
public final class Reg5 {
    public static Block block(String id) { return BuiltInRegistries.BLOCK.get(IronStar.rl(id)); }
    // ---- building blocks. "fixed" ones belong to a platform
    private static BlockBehaviour.Properties hull() { return Reg.metal().strength(3f, 12f).pushReaction(PushReaction.BLOCK).isValidSpawn((s, l, p, e) -> !GiantBlocks.fixed(s) && Block.isFaceFull(s.getCollisionShape(l, p), net.minecraft.core.Direction.UP)); }
    public static final String[] PAINT = {"white", "orange", "yellow", "teal", "red", "dark", "steel"}, TRUSS = {"steel", "orange", "yellow"};
    static {
        for (String c : PAINT) { var b = Reg.block(c + "_hull", () -> new Plain(hull())); Reg.block(c + "_hull_stairs", () -> new Stairs(b.get().defaultBlockState(), hull())); Reg.block(c + "_hull_slab", () -> new Slab(hull())); }
        for (String c : TRUSS) Reg.block(c + "_truss", () -> new Wet(Reg.open(Reg.metal()), Shapes.block()));
    }
    private static final DeferredBlock<Plain> HAZARD = Reg.block("hazard_hull", () -> new Plain(hull())), PLATING = Reg.block("deck_plating", () -> new Plain(hull())), GRATING = Reg.block("deck_grating", () -> new Plain(Reg.open(Reg.metal()))), WINDOW = Reg.block("hull_window", () -> new Plain(hull().lightLevel(s -> 11))), DECK_LIGHT = Reg.block("deck_light", () -> new Plain(hull().lightLevel(s -> 15))), WARNING = Reg.block("warning_light", () -> new Plain(Reg.open(Reg.metal()).lightLevel(s -> 9))), PREVENTER = Reg.block("blowout_preventer", () -> new Plain(hull().strength(6f, 1200f))), ABYSSITE_BLOCK = Reg.block("abyssite_block", () -> new Plain(hull().sound(SoundType.AMETHYST).mapColor(MapColor.COLOR_CYAN).lightLevel(s -> 12)));
    private static final DeferredBlock<Stairs> STEPS = Reg.block("deck_stairs", () -> new Stairs(PLATING.get().defaultBlockState(), hull()));
    private static final DeferredBlock<Rail> RAIL = Reg.block("safety_rail", () -> new Rail(Reg.open(Reg.metal())));
    private static final DeferredBlock<Rungs> LADDER = Reg.block("rig_ladder", () -> new Rungs(Reg.open(Reg.metal()).strength(.8f)));
    private static final DeferredBlock<Casing> LEG = Reg.block("leg_casing", () -> new Casing(hull().strength(5f, 1200f)));
    private static final DeferredBlock<Tube> PIPE = Reg.block("rig_pipe", () -> new Tube(Reg.open(Reg.metal()), 4)), STRING = Reg.block("drill_string", () -> new Tube(Reg.open(Reg.metal()), 3));
    public static final DeferredBlock<Wet> CLUSTER = Reg.block("abyssite_cluster", () -> new Wet(Reg.open(Reg.metal()).sound(SoundType.AMETHYST_CLUSTER).mapColor(MapColor.COLOR_CYAN).strength(1.5f).lightLevel(s -> 10), Block.box(3, 0, 3, 13, 12, 13)));
    public static final DeferredBlock<PortBlock> PORT = Reg.BLOCKS.register("leviathan_port", () -> new PortBlock(hull().noLootTable()));
    public static final DeferredBlock<Terminal> TERMINAL = Reg.BLOCKS.register("leviathan_terminal", () -> new Terminal(Reg.open(Reg.metal()).noLootTable().lightLevel(s -> 7)));
    public static final DeferredBlock<Socket> SOCKET = Reg.BLOCKS.register("leviathan_socket", () -> new Socket(Reg.open(Reg.metal()).noLootTable().lightLevel(s -> 3 + 2 * s.getValue(GiantBlocks.Socket.LEVEL))));
    public static final DeferredBlock<Controller> CONTROLLER = Reg.BLOCKS.register("leviathan_controller", () -> new Controller(Reg.open(Reg.metal()).lightLevel(s -> s.getValue(HeatBlock.LIT) ? 12 : 6).pushReaction(PushReaction.BLOCK), PlatformBE::new));
    public static final DeferredItem<BlockItem> CONTROLLER_ITEM = Reg.ITEMS.registerItem("leviathan_controller", p -> new PlaceOnWaterBlockItem(CONTROLLER.get(), p.stacksTo(1)));
    // ---- materials, parts and tools
    public static final DeferredItem<Item> ABYSSITE = Reg.item("abyssite"), DUST = Reg.item("abyssite_dust"), CIRCUIT = Reg.item("abyssal_processor"), HEART = Reg.ITEMS.registerItem("abyssal_heart", p -> new Item(p.stacksTo(16).rarity(Rarity.EPIC).fireResistant())), FRAME = Reg.item("platform_frame"), SECTION = Reg.item("derrick_section"), MOORING = Reg.item("mooring_line");
    /** three hours of drilling */
    public static final DeferredItem<Item> BIG_HEAD = Reg.ITEMS.registerItem("leviathan_drill_head", p -> new Item(p.durability(10_800).setNoRepair()));
    public static final DeferredItem<SounderItem> SOUNDER = Reg.ITEMS.registerItem("depth_sounder", p -> new SounderItem(p.stacksTo(1)));
    /** one kind of supply for each room, and what is left of it an hour later; the last pair is the drill head's */
    public static final Map<GiantBlocks.Room, DeferredItem<Item>> SUPPLY = new EnumMap<>(GiantBlocks.Room.class), USED = new EnumMap<>(GiantBlocks.Room.class);
    static { String[] id = {"sea_filter", "oil_cartridge", "power_fuse", "mud_cartridge", "grinding_wheel", "ration_crate", "sounding_tape"}; for (var r : GiantBlocks.Room.values()) { SUPPLY.put(r, Reg.ITEMS.registerItem(id[r.ordinal()], p -> new Item(p.stacksTo(16)))); USED.put(r, Reg.item("used_" + id[r.ordinal()])); } }
    public static final DeferredItem<Item> USED_HEAD = Reg.item("used_leviathan_drill_head");
    public static final TagKey<Item> DIVE = TagKey.create(Registries.ITEM, IronStar.rl("dive_suit"));
    static final DeferredHolder<ArmorMaterial, ArmorMaterial> DIVE_ARMOR = Reg.ARMOR.register("dive", Suits::dive);
    public static final Map<String, DeferredItem<ArmorItem>> SUIT = new LinkedHashMap<>();
    static {
        String[] piece = {"hood", "jacket", "trousers", "boots"}; ArmorItem.Type[] type = {ArmorItem.Type.HELMET, ArmorItem.Type.CHESTPLATE, ArmorItem.Type.LEGGINGS, ArmorItem.Type.BOOTS};
        for (int k = 0; k < 4; k++) { ArmorItem.Type t = type[k]; String id = "dive_" + piece[k]; SUIT.put(id, Reg.ITEMS.registerItem(id, p -> new ArmorItem(DIVE_ARMOR, t, p.durability(t.getDurability(40))))); }
    }
    // ---- the machine
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PlatformBE>> PLATFORM_BE = Reg.be("leviathan", PlatformBE::new, CONTROLLER);
    public static final DeferredHolder<MenuType<?>, MenuType<PlatformMenu>> PLATFORM_MENU = Reg3.menu("leviathan", PlatformBE.class, PlatformMenu::new);
    static void caps(RegisterCapabilitiesEvent e) {
        e.registerBlock(Capabilities.FluidHandler.BLOCK, (l, p, s, b, side) -> PlatformBE.fluids(l, p, s), PORT.get()); e.registerBlock(Capabilities.EnergyStorage.BLOCK, (l, p, s, b, side) -> PlatformBE.power(l, p, s), PORT.get()); e.registerBlock(Capabilities.ItemHandler.BLOCK, (l, p, s, b, side) -> PlatformBE.goods(l, p, s), PORT.get());
        e.registerBlockEntity(Capabilities.ItemHandler.BLOCK, PLATFORM_BE.get(), (b, side) -> b.goods);
    }
    /** what a platform put there stays there, whatever hits it, until it is taken down as a whole */
    static void guard() {
        NeoForge.EVENT_BUS.addListener((BlockEvent.BreakEvent e) -> { if (GiantBlocks.fixed(e.getState()) && e.getLevel() instanceof net.minecraft.world.level.Level l && GiantBE.at(l, e.getPos(), GiantBE.class) instanceof GiantBE) { e.setCanceled(true); e.getPlayer().displayClientMessage(Component.translatable("ironstar.giant.fixed"), true); } });
        NeoForge.EVENT_BUS.addListener((ExplosionEvent.Detonate e) -> e.getAffectedBlocks().removeIf(p -> GiantBlocks.fixed(e.getLevel().getBlockState(p)) || e.getLevel().getBlockEntity(p) instanceof GiantBE));
    }
    static void load() { }
}
