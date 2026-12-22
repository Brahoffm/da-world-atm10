package com.daworld.vault;

import com.daworld.vault.bank.BankMenu;
import com.daworld.vault.bank.Banker;
import com.daworld.vault.bank.BankerEvents;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModRegistry {
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, DaVault.MODID);
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, DaVault.MODID);

    static DeferredHolder<EntityType<?>, EntityType<Banker>> banker(String id, float w) {
        return ENTITIES.register(id, () -> EntityType.Builder.<Banker>of(Banker::new, MobCategory.MISC).sized(w, 2.5f).eyeHeight(2.1f).clientTrackingRange(10).fireImmune().build(id));
    }
    public static final DeferredHolder<EntityType<?>, EntityType<Banker>> NYX = banker("nyx", 0.8f), ORION = banker("orion", 1f);
    public static final DeferredHolder<MenuType<?>, MenuType<BankMenu>> BANK_MENU = MENUS.register("bank", () -> IMenuTypeExtension.create((id, inv, buf) -> new BankMenu(id, inv, buf.readBoolean())));

    static void register(IEventBus modBus) {
        ENTITIES.register(modBus);
        MENUS.register(modBus);
        modBus.addListener(BankerEvents::attributes);
    }
}