package com.daworld.startouched;

import com.daworld.startouched.forge.*;
import com.daworld.startouched.oru.*;
import com.daworld.startouched.power.*;
import com.daworld.startouched.ship.*;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.*;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.*;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.levelgen.structure.*;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.material.*;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.*;

import java.util.*;
import java.util.function.Supplier;

public final class Reg {
    static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(StarTouched.MODID);
    static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(StarTouched.MODID);
    static final DeferredRegister.DataComponents DATA = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, StarTouched.MODID);
    private static final List<DeferredRegister<?>> ALL = new ArrayList<>(List.of(DATA, BLOCKS, ITEMS));
    private static <T> DeferredRegister<T> of(ResourceKey<net.minecraft.core.Registry<T>> k) { DeferredRegister<T> r = DeferredRegister.create(k, StarTouched.MODID); ALL.add(r); return r; }
    static final DeferredRegister<BlockEntityType<?>> BES = of(Registries.BLOCK_ENTITY_TYPE); static final DeferredRegister<MenuType<?>> MENUS = of(Registries.MENU); static final DeferredRegister<CreativeModeTab> TABS = of(Registries.CREATIVE_MODE_TAB); static final DeferredRegister<EntityType<?>> ENTITIES = of(Registries.ENTITY_TYPE);
    static final DeferredRegister<StructureType<?>> STRUCTURES = of(Registries.STRUCTURE_TYPE); static final DeferredRegister<StructurePieceType> PIECES = of(Registries.STRUCTURE_PIECE); static final DeferredRegister<RecipeType<?>> RECIPES = of(Registries.RECIPE_TYPE); static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS = of(Registries.RECIPE_SERIALIZER);
    static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, StarTouched.MODID); static { ALL.add(ATTACHMENTS); }

    /** the stars on a weapon, and the ship a compass points to */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Touch>> TOUCH = DATA.registerComponentType("touch", b -> b.persistent(Touch.CODEC).networkSynchronized(Touch.STREAM));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<GlobalPos>> SHIP = DATA.registerComponentType("ship", b -> b.persistent(GlobalPos.CODEC).networkSynchronized(GlobalPos.STREAM_CODEC));
    /** how far each player has come with the ship's keeper */
    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Story>> STORY = ATTACHMENTS.register("story", () -> AttachmentType.builder(Story::new).serialize(Story.CODEC).copyOnDeath().build());

    public static final TagKey<Item> WEAPONS = ItemTags.create(StarTouched.rl("weapons")), NEVER = ItemTags.create(StarTouched.rl("never")), RELICS = ItemTags.create(StarTouched.rl("relics"));
    public static final ResourceKey<DamageType> STARFIRE = ResourceKey.create(Registries.DAMAGE_TYPE, StarTouched.rl("starfire"));

    // ---- what the ship is made of
    private static BlockBehaviour.Properties hull(MapColor c) { return BlockBehaviour.Properties.of().mapColor(c).strength(8, 1200).requiresCorrectToolForDrops().sound(SoundType.NETHERITE_BLOCK).isValidSpawn((s, l, p, e) -> false); }
    private static <B extends Block> DeferredBlock<B> block(String id, Supplier<B> b) { DeferredBlock<B> r = BLOCKS.register(id, b); ITEMS.registerSimpleBlockItem(r); return r; }
    public static final Map<String, DeferredBlock<Block>> HULL = new LinkedHashMap<>();
    static {
        for (String n : List.of("umbral_plate", "dusk_plate", "tide_plate", "violet_plate", "inner_shell")) HULL.put(n, block(n, () -> new Block(hull(MapColor.COLOR_PURPLE))));
        HULL.put("pale_bone", block("pale_bone", () -> new Block(hull(MapColor.QUARTZ).sound(SoundType.BONE_BLOCK))));
        for (String n : List.of("vein", "heartvein", "rift_edge")) HULL.put(n, block(n, () -> new Block(hull(MapColor.COLOR_CYAN).sound(SoundType.AMETHYST).lightLevel(s -> 13).emissiveRendering((s, l, p) -> true))));
        HULL.put("floor_vein", block("floor_vein", () -> new Block(hull(MapColor.COLOR_PURPLE).lightLevel(s -> 9))));
    }
    /** the same, with corners missing: what makes the ship round */
    public static final Map<String, DeferredBlock<CarvedBlock>> CARVED = new LinkedHashMap<>();
    static { for (var e : HULL.entrySet()) if (!e.getKey().equals("floor_vein")) CARVED.put(e.getKey(), BLOCKS.register(e.getKey() + "_carved", () -> new CarvedBlock(e.getValue(), BlockBehaviour.Properties.ofFullCopy(e.getValue().get()).dropsLike(e.getValue().get())))); }
    /** the open rift behind the ship: light and no substance */
    public static final DeferredBlock<VeilBlock> VEIL = block("rift_veil", () -> new VeilBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(8, 1200).noCollission().noOcclusion().sound(SoundType.AMETHYST).lightLevel(s -> 5).pushReaction(PushReaction.BLOCK).isValidSpawn((s, l, p, e) -> false)));

    public static final DeferredBlock<ForgeBlock> FORGE = BLOCKS.register("rift_forge", () -> new ForgeBlock(hull(MapColor.COLOR_BLACK).noOcclusion().lightLevel(s -> 14)));
    static { ITEMS.registerItem("rift_forge", p -> new BlockItem(FORGE.get(), p.stacksTo(1).rarity(Rarity.EPIC).fireResistant())); }
    public static final DeferredItem<RiftCompassItem> COMPASS = ITEMS.registerItem("rift_compass", p -> new RiftCompassItem(p.stacksTo(1).rarity(Rarity.RARE).fireResistant()));

    /** what Oru makes for those who finished their story; it belongs in the middle of a Cosmic Black Hole */
    public static final DeferredItem<Item> SERETH = ITEMS.registerItem("star_of_the_sereth", p -> new Item(p.stacksTo(16).rarity(Rarity.EPIC).fireResistant()) { @Override public void appendHoverText(ItemStack s, TooltipContext c, List<Component> out, TooltipFlag f) { out.add(StarTouched.tr("sereth.tip").withColor(0x9A92B4)); } });

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ForgeBE>> FORGE_BE = BES.register("rift_forge", () -> BlockEntityType.Builder.of(ForgeBE::new, FORGE.get()).build(null));
    public static final DeferredHolder<MenuType<?>, MenuType<ForgeMenu>> FORGE_MENU = MENUS.register("rift_forge", () -> IMenuTypeExtension.create(ForgeMenu::client));
    public static final DeferredHolder<RecipeType<?>, RecipeType<StarRecipe>> STAR = RECIPES.register("star", () -> RecipeType.simple(StarTouched.rl("star")));
    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<StarRecipe>> STAR_SERIALIZER = SERIALIZERS.register("star", StarRecipe.Serializer::new);

    public static final DeferredHolder<EntityType<?>, EntityType<Keeper>> KEEPER = ENTITIES.register("keeper", () -> EntityType.Builder.<Keeper>of(Keeper::new, MobCategory.MISC).sized(1.1f, 4.2f).eyeHeight(3.5f).clientTrackingRange(10).fireImmune().build("keeper"));
    public static final DeferredHolder<EntityType<?>, EntityType<Horizon>> HORIZON = ENTITIES.register("event_horizon", () -> EntityType.Builder.<Horizon>of(Horizon::new, MobCategory.MISC).sized(1, 1).clientTrackingRange(8).updateInterval(10).fireImmune().noSave().build("event_horizon"));

    public static final DeferredHolder<StructureType<?>, StructureType<ShipStructure>> SHIP_TYPE = STRUCTURES.register("ship", () -> () -> ShipStructure.CODEC);
    public static final DeferredHolder<StructurePieceType, StructurePieceType> SHIP_PIECE = PIECES.register("ship", () -> (StructurePieceType.ContextlessType) ShipPiece::new);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB = TABS.register("main", () -> CreativeModeTab.builder().title(Component.translatable("itemGroup.startouched")).icon(() -> new ItemStack(FORGE.get())).displayItems((p, out) -> ITEMS.getEntries().forEach(i -> out.accept(i.get()))).build());

    static void init(IEventBus bus) { ALL.forEach(r -> r.register(bus)); }
}
