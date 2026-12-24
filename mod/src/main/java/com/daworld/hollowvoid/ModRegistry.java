package com.daworld.hollowvoid;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import com.daworld.hollowvoid.merchant.HollowMerchant;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SwordItem;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModRegistry {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(HollowVoid.MODID);
    public static final DeferredRegister<DataComponentType<?>> COMPONENTS = DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, HollowVoid.MODID);

    /** The Void Scythe is gone since 1.3.0. One that is still in a chest or a bag loads as a Void Ingot, and this keeps what it had stored on it readable. */
    static final String OLD_SCYTHE = "void_scythe";
    static { COMPONENTS.register("scythe_cooldowns", () -> DataComponentType.<net.minecraft.nbt.CompoundTag>builder().persistent(net.minecraft.nbt.CompoundTag.CODEC).networkSynchronized(net.minecraft.network.codec.ByteBufCodecs.COMPOUND_TAG).build()); }

    // moved in from KubeJS (dw_villagers.js) with the same ids, so the ones players already hold stay valid
    /** the Void Metal for Silent Gear (its stats and recipe are in data/dwquests) */
    public static final DeferredItem<Item> VOID_INGOT = ITEMS.registerSimpleItem("void_ingot", new Item.Properties().rarity(Rarity.EPIC).fireResistant());
    /** the Hollow Merchant's currency, dropped by the rift bosses */
    public static final DeferredItem<Item> HOLLOW_MARK = ITEMS.registerSimpleItem("hollow_mark", new Item.Properties().rarity(Rarity.EPIC));
    /** the Hollow Merchant sells it for sigils; the Star Forge's Void Ingot takes it (data/dwquests/recipe/forging) */
    public static final DeferredItem<Item> HOLLOW_SEAL = ITEMS.registerSimpleItem("hollow_seal", new Item.Properties().rarity(Rarity.EPIC).fireResistant());
    /** each calls its boss back to the Hollow */
    public static final java.util.Map<com.daworld.hollowvoid.rift.HollowRift.Boss, DeferredItem<com.daworld.hollowvoid.rift.CallItem>> CALLS = new java.util.EnumMap<>(com.daworld.hollowvoid.rift.HollowRift.Boss.class);
    static { for (var b : com.daworld.hollowvoid.rift.HollowRift.Boss.values()) CALLS.put(b, ITEMS.registerItem("call_" + b.name().toLowerCase(java.util.Locale.ROOT), p -> new com.daworld.hollowvoid.rift.CallItem(p, b), new Item.Properties().rarity(Rarity.EPIC).fireResistant().stacksTo(16))); }
    /** the guide book */
    public static final DeferredItem<HollowGuideItem> HOLLOW_GUIDE = ITEMS.registerItem("hollow_guide", HollowGuideItem::new, new Item.Properties().rarity(Rarity.UNCOMMON));
    /** Emptiness, the Hollow Blade: 10 attack damage (5 + netherite's 4 + the player's 1), sword speed */
    public static final DeferredItem<SwordItem> EMPTINESS = ITEMS.register("emptiness", () -> new SwordItem(net.minecraft.world.item.Tiers.NETHERITE,
            new Item.Properties().rarity(Rarity.EPIC).fireResistant().attributes(SwordItem.createAttributes(net.minecraft.world.item.Tiers.NETHERITE, 5, -2.4f))));

    static void creativeTabs(net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent e) {
        if (e.getTabKey() == net.minecraft.world.item.CreativeModeTabs.INGREDIENTS) { e.accept(VOID_INGOT.get()); e.accept(HOLLOW_MARK.get()); e.accept(HOLLOW_SEAL.get()); CALLS.values().forEach(c -> e.accept(c.get())); if (!net.neoforged.fml.ModList.get().isLoaded("ironstar")) e.accept(HOLLOW_GUIDE.get()); }
        if (e.getTabKey() == net.minecraft.world.item.CreativeModeTabs.COMBAT) { e.accept(EMPTINESS.get()); }
    }

    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, HollowVoid.MODID);
    public static final DeferredHolder<EntityType<?>, EntityType<HollowMerchant>> HOLLOW_MERCHANT = ENTITIES.register("hollow_merchant",
            () -> EntityType.Builder.<HollowMerchant>of(HollowMerchant::new, MobCategory.MISC).sized(0.7f, 2.5f).eyeHeight(2.15f)
                    .clientTrackingRange(10).fireImmune().build("hollow_merchant"));

    // ---------- the Hollow's bosses ----------
    static <T extends net.minecraft.world.entity.Entity> DeferredHolder<EntityType<?>, EntityType<T>> boss(String id, EntityType.EntityFactory<T> f, MobCategory cat, float w, float h, int range) {
        return ENTITIES.register(id, () -> EntityType.Builder.of(f, cat).sized(w, h).clientTrackingRange(range).updateInterval(1).fireImmune().build(id));
    }
    public static final DeferredHolder<EntityType<?>, EntityType<com.daworld.hollowvoid.rift.unmade.UnmadeTentacle>> UNMADE_TENTACLE =
            boss("unmade_tentacle", com.daworld.hollowvoid.rift.unmade.UnmadeTentacle::new, MobCategory.MONSTER, 2f, 3f, 12);
    public static final DeferredHolder<EntityType<?>, EntityType<com.daworld.hollowvoid.rift.unmade.UnmadeArm>> UNMADE_ARM =
            boss("unmade_arm", com.daworld.hollowvoid.rift.unmade.UnmadeArm::new, MobCategory.MONSTER, 2f, 3f, 12);
    public static final DeferredHolder<EntityType<?>, EntityType<com.daworld.hollowvoid.rift.unmade.UnmadeCore>> UNMADE_CORE =
            boss("unmade", com.daworld.hollowvoid.rift.unmade.UnmadeCore::new, MobCategory.MONSTER, 4.5f, 19f, 12);
    public static final DeferredHolder<EntityType<?>, EntityType<com.daworld.hollowvoid.rift.devourer.Devourer>> DEVOURER =
            boss("devourer", com.daworld.hollowvoid.rift.devourer.Devourer::new, MobCategory.MONSTER, 4.4f, 4.0f, 16);
    public static final DeferredHolder<EntityType<?>, EntityType<com.daworld.hollowvoid.rift.echo.Echo>> ECHO =
            boss("echo", com.daworld.hollowvoid.rift.echo.Echo::new, MobCategory.MONSTER, 1.6f, 4.4f, 10);
    public static final DeferredHolder<EntityType<?>, EntityType<com.daworld.hollowvoid.rift.echo.EchoClone>> ECHO_CLONE =
            boss("echo_clone", com.daworld.hollowvoid.rift.echo.EchoClone::new, MobCategory.MONSTER, 1.1f, 3.1f, 10);
    public static final DeferredHolder<EntityType<?>, EntityType<com.daworld.hollowvoid.rift.VoidOrb>> VOID_ORB =
            boss("void_orb", com.daworld.hollowvoid.rift.VoidOrb::new, MobCategory.MISC, 0.6f, 0.6f, 8);
    public static final DeferredHolder<EntityType<?>, EntityType<com.daworld.hollowvoid.rift.VoidPool>> VOID_POOL =
            boss("void_pool", com.daworld.hollowvoid.rift.VoidPool::new, MobCategory.MISC, 4f, 0.2f, 8);

    static void bossAttributes(net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent e) {
        e.put(UNMADE_TENTACLE.get(), com.daworld.hollowvoid.rift.RiftBoss.attributes(300).build());
        e.put(UNMADE_ARM.get(), com.daworld.hollowvoid.rift.RiftBoss.attributes(400).build());
        e.put(UNMADE_CORE.get(), com.daworld.hollowvoid.rift.RiftBoss.attributes(3000).build());
        e.put(DEVOURER.get(), com.daworld.hollowvoid.rift.RiftBoss.attributes(4500).build());
        e.put(ECHO.get(), com.daworld.hollowvoid.rift.RiftBoss.attributes(3200).add(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED, 0.3).build());
        e.put(ECHO_CLONE.get(), com.daworld.hollowvoid.rift.RiftBoss.attributes(150).add(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED, 0.3).build());
    }

    public static void register(IEventBus modBus) {
        modBus.addListener(ModRegistry::bossAttributes);
        ENTITIES.register(modBus);
        modBus.addListener(com.daworld.hollowvoid.merchant.MerchantEvents::attributes);
        ITEMS.addAlias(HollowVoid.id(OLD_SCYTHE), HollowVoid.id("void_ingot"));
        ITEMS.register(modBus);
        modBus.addListener(ModRegistry::creativeTabs);
        COMPONENTS.register(modBus);
    }
}
