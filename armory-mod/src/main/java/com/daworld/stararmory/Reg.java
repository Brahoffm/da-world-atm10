package com.daworld.stararmory;

import com.daworld.stararmory.compat.IronSpells;
import com.daworld.stararmory.gear.*;
import com.mojang.serialization.Codec;
import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.*;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.*;

import java.util.*;
import java.util.function.Function;

public final class Reg {
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(StarArmory.MODID);
    private static final DeferredRegister<ArmorMaterial> MATERIALS = DeferredRegister.create(Registries.ARMOR_MATERIAL, StarArmory.MODID);
    private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, StarArmory.MODID);
    private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, StarArmory.MODID);
    private static final DeferredRegister.DataComponents PARTS = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, StarArmory.MODID);
    /** how wide a tool digs: 1, 3, 5 or 7 blocks */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> WIDE = PARTS.registerComponentType("wide", b -> b.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT));
    public static final DeferredHolder<EntityType<?>, EntityType<Hole>> HOLE = ENTITIES.register("black_hole", () -> EntityType.Builder.<Hole>of(Hole::new, MobCategory.MISC).sized(1, 1).fireImmune().clientTrackingRange(8).updateInterval(20).build("black_hole"));
    /** every item of ours, in the order of the creative tab, by its id */
    public static final Map<String, DeferredItem<? extends Item>> ALL = new LinkedHashMap<>();
    public static final ArmorItem.Type[] TYPES = {ArmorItem.Type.HELMET, ArmorItem.Type.CHESTPLATE, ArmorItem.Type.LEGGINGS, ArmorItem.Type.BOOTS};

    private static <T extends Item> void add(String id, Function<Item.Properties, T> f) { ALL.put(id, ITEMS.registerItem(id, f)); }
    private static Holder<ArmorMaterial> material(Line l, boolean robe) {
        int[] a = robe ? l.robe : l.armor; EnumMap<ArmorItem.Type, Integer> m = new EnumMap<>(ArmorItem.Type.class); for (int k = 0; k < 4; k++) m.put(TYPES[k], a[k]); m.put(ArmorItem.Type.BODY, a[1]);
        // the plates are drawn by client/GearLayer; the picture named here is empty
        return MATERIALS.register(l.id + (robe ? "_robe" : ""), () -> new ArmorMaterial(m, l.getEnchantmentValue() + (robe ? 8 : 0), robe ? SoundEvents.ARMOR_EQUIP_LEATHER : SoundEvents.ARMOR_EQUIP_NETHERITE, l::getRepairIngredient, List.of(new ArmorMaterial.Layer(StarArmory.rl("blank"))), robe ? l.tough / 2 : l.tough, robe ? 0 : l.still));
    }
    static {
        for (Line l : Line.values()) {
            Holder<ArmorMaterial> plate = material(l, false), cloth = material(l, true);
            for (ArmorItem.Type t : TYPES) add(l.id + "_" + t.getName(), p -> new Piece(l, false, plate, t, p));
            for (int k = 0; k < 4; k++) { ArmorItem.Type t = TYPES[k]; add(l.id + "_" + new String[]{"hood", "robe", "skirt", "shoes"}[k], p -> new Piece(l, true, cloth, t, p)); }
            add(l.id + "_weapon", p -> l == Line.BELT ? new Arms.Digger(l, true, p) : new Arms.Blade(l, p));
            add(l.id + "_bow", p -> new Arms.Bow(l, p)); add(l.id + "_shield", p -> new Arms.Shield(l, p)); add(l.id + "_mace", p -> new Arms.Mace(l, p));
            add(l.id + "_tool", p -> new Arms.Digger(l, false, p));
            add(l.id + "_book", p -> StarArmory.has(StarArmory.IRONS) ? IronSpells.book(l, p) : new Arms.Book(l, p));
        }
        TABS.register("tab", () -> CreativeModeTab.builder().title(StarArmory.tr("tab")).icon(() -> ALL.get("omni_helmet").get().getDefaultInstance()).displayItems((c, o) -> ALL.values().forEach(i -> o.accept(i.get()))).build());
    }
    static void init(IEventBus bus) { PARTS.register(bus); MATERIALS.register(bus); ITEMS.register(bus); ENTITIES.register(bus); TABS.register(bus); }
    private Reg() { }
}
