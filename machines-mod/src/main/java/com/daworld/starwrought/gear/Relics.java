package com.daworld.starwrought.gear;

import com.daworld.starwrought.Reg;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;

import java.util.Map;
import java.util.function.Supplier;

/** Gives everyone who is there when a Hollow Rift boss dies its relic. The bosses belong to the Hollow Void mod and are only known by name, so this mod still runs without it. */
public final class Relics {
    static final double NEAR = 128;
    static final Map<ResourceLocation, Supplier<Item>> OF = Map.of(boss("unmade"), () -> Reg.HEART.get(), boss("devourer"), () -> Reg.FANG.get(), boss("echo"), () -> Reg.MIRROR.get());
    private static ResourceLocation boss(String n) { return ResourceLocation.fromNamespaceAndPath("dwquests", n); }
    public static void init() {
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, (LivingDeathEvent e) -> { if (e.getEntity().level() instanceof ServerLevel l) died(l, BuiltInRegistries.ENTITY_TYPE.getKey(e.getEntity().getType()), e.getEntity().position()); });
    }
    /** the chance of a second relic: a fifth for each level of Looting on what the player holds, so Looting V always brings one */
    public static float second(ServerPlayer p) { return Math.min(1, .2f * p.getMainHandItem().getEnchantmentLevel(p.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT).getOrThrow(net.minecraft.world.item.enchantment.Enchantments.LOOTING))); }
    /** @return how many players got one */
    public static int died(ServerLevel l, ResourceLocation type, net.minecraft.world.phys.Vec3 at) {
        Supplier<Item> item = OF.get(type);
        if (item == null) return 0;
        int n = 0;
        for (ServerPlayer p : l.players()) if (!p.isSpectator() && p.position().distanceToSqr(at) < NEAR * NEAR) {
            ItemStack s = new ItemStack(item.get(), 1 + (l.random.nextFloat() < second(p) ? 1 : 0));
            p.sendSystemMessage(Component.translatable("starwrought.relic", s.getHoverName().copy().append(s.getCount() > 1 ? " x" + s.getCount() : "").withStyle(ChatFormatting.LIGHT_PURPLE)).withStyle(ChatFormatting.GRAY));
            if (!p.getInventory().add(s)) p.drop(s, false);
            n++;
        }
        return n;
    }
}
