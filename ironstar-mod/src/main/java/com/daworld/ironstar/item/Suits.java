package com.daworld.ironstar.item;

import com.daworld.ironstar.Reg;
import com.daworld.ironstar.Reg3;
import com.daworld.ironstar.Reg4;
import com.daworld.ironstar.IronStar;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingEquipmentChangeEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.List;
import java.util.Map;

/** The Sealed Suit, the Ember Suit made from it, and the Night Goggles. A suit only does its work when all four pieces are on. */
public final class Suits {
    public static ArmorMaterial sealed() { return new ArmorMaterial(Map.of(ArmorItem.Type.HELMET, 3, ArmorItem.Type.CHESTPLATE, 7, ArmorItem.Type.LEGGINGS, 6, ArmorItem.Type.BOOTS, 3, ArmorItem.Type.BODY, 7), 12, SoundEvents.ARMOR_EQUIP_LEATHER, () -> Ingredient.of(Reg4.CLOTH.get()), List.of(new ArmorMaterial.Layer(IronStar.rl("sealed"))), 2, .05f); }
    public static ArmorMaterial emberly() { return new ArmorMaterial(Map.of(ArmorItem.Type.HELMET, 4, ArmorItem.Type.CHESTPLATE, 9, ArmorItem.Type.LEGGINGS, 7, ArmorItem.Type.BOOTS, 4, ArmorItem.Type.BODY, 9), 15, SoundEvents.ARMOR_EQUIP_NETHERITE, () -> Ingredient.of(Reg.part("cindersteel_ingot")), List.of(new ArmorMaterial.Layer(IronStar.rl("ember"))), 3.5f, .1f); }
    public static ArmorMaterial goggles() { return new ArmorMaterial(Map.of(ArmorItem.Type.HELMET, 2, ArmorItem.Type.CHESTPLATE, 2, ArmorItem.Type.LEGGINGS, 2, ArmorItem.Type.BOOTS, 2, ArmorItem.Type.BODY, 2), 12, SoundEvents.ARMOR_EQUIP_LEATHER, () -> Ingredient.of(net.neoforged.neoforge.common.Tags.Items.LEATHERS), List.of(new ArmorMaterial.Layer(IronStar.rl("goggles"))), 0, 0); }
    public static ArmorMaterial dive() { return new ArmorMaterial(Map.of(ArmorItem.Type.HELMET, 4, ArmorItem.Type.CHESTPLATE, 8, ArmorItem.Type.LEGGINGS, 7, ArmorItem.Type.BOOTS, 4, ArmorItem.Type.BODY, 9), 18, SoundEvents.ARMOR_EQUIP_TURTLE, () -> Ingredient.of(Reg.part("tidesteel_ingot")), List.of(new ArmorMaterial.Layer(IronStar.rl("dive"))), 3f, .1f); }
    public static ArmorMaterial drift() { return new ArmorMaterial(Map.of(ArmorItem.Type.HELMET, 4, ArmorItem.Type.CHESTPLATE, 8, ArmorItem.Type.LEGGINGS, 7, ArmorItem.Type.BOOTS, 4, ArmorItem.Type.BODY, 9), 18, SoundEvents.ARMOR_EQUIP_ELYTRA, () -> Ingredient.of(Reg.part("beltium_ingot")), List.of(new ArmorMaterial.Layer(IronStar.rl("drift"))), 2f, .05f); }
    /** what the Drift Boots do, on top of what boots of their metal do */
    public static net.minecraft.world.item.component.ItemAttributeModifiers drifting() {
        var g = net.minecraft.world.entity.EquipmentSlotGroup.FEET; var id = IronStar.rl("drift"); var add = net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE; var mul = net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL; var a = net.minecraft.world.entity.ai.attributes.Attributes.ARMOR;
        return net.minecraft.world.item.component.ItemAttributeModifiers.builder().add(a, new net.minecraft.world.entity.ai.attributes.AttributeModifier(id, 4, add), g).add(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR_TOUGHNESS, new net.minecraft.world.entity.ai.attributes.AttributeModifier(id, 2, add), g).add(net.minecraft.world.entity.ai.attributes.Attributes.GRAVITY, new net.minecraft.world.entity.ai.attributes.AttributeModifier(id, -.5, mul), g).add(net.minecraft.world.entity.ai.attributes.Attributes.FALL_DAMAGE_MULTIPLIER, new net.minecraft.world.entity.ai.attributes.AttributeModifier(id, -1, mul), g).add(net.minecraft.world.entity.ai.attributes.Attributes.STEP_HEIGHT, new net.minecraft.world.entity.ai.attributes.AttributeModifier(id, .5, add), g).build();
    }
    public static boolean diving(LivingEntity e) { return all(e, com.daworld.ironstar.Reg5.DIVE); }
    /** under water the whole Dive Suit swims two and a half times as fast and digs as if on land */
    private static void swim(Player p) {
        boolean on = p.isInWater() && diving(p); for (var a : List.of(net.neoforged.neoforge.common.NeoForgeMod.SWIM_SPEED, net.minecraft.world.entity.ai.attributes.Attributes.SUBMERGED_MINING_SPEED)) { var i = p.getAttribute(a); if (i == null) continue; var id = IronStar.rl("dive"); if (on && !i.hasModifier(id)) i.addTransientModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(id, a == net.neoforged.neoforge.common.NeoForgeMod.SWIM_SPEED ? 1.5 : .8, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE)); else if (!on && i.hasModifier(id)) i.removeModifier(id); }
        if (on && p.isUnderWater()) { p.setAirSupply(p.getMaxAirSupply()); if (p.tickCount % 20 == 0) { var now = p.getEffect(MobEffects.NIGHT_VISION); if (now == null || now.endsWithin(GLIMPSE)) p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, GLIMPSE, 0, true, false, false)); } }
    }
    private static boolean all(LivingEntity e, TagKey<Item> t) { for (EquipmentSlot s : List.of(EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET)) if (!e.getItemBySlot(s).is(t)) return false; return true; }
    public static boolean sealed(LivingEntity e) { return all(e, Reg4.SEALED); }
    public static boolean ember(LivingEntity e) { return all(e, Reg4.EMBER); }
    /** on the head, or in the off hand when something else is on the head */
    public static boolean sees(LivingEntity e) { return e.getItemBySlot(EquipmentSlot.HEAD).is(Reg4.GOGGLES.get()) || e.getOffhandItem().is(Reg4.GOGGLES.get()); }
    public static boolean spares(LivingEntity e, DamageSource s) { return s.is(DamageTypeTags.IS_FIRE) && ember(e) || s.is(DamageTypeTags.IS_FREEZING) && sealed(e); }
    public static boolean molten(LivingEntity e) { return e.isInLava() || e.isInFluidType(Reg.TARFIRE.type().get()) || e.isInFluidType(Reg3.COREMELT.type().get()) || e.isInFluidType(com.daworld.ironstar.Reg6.SUNMELT.type().get()); }
    private static final int GLIMPSE = 260;
    static void tick(PlayerTickEvent.Post e) {
        Player p = e.getEntity(); if (p.isSpectator()) return;
        if (ember(p)) { p.clearFire(); if (p.isLocalPlayer() && !p.getAbilities().flying && molten(p)) { Vec3 v = p.getDeltaMovement(); double k = Math.hypot(v.x, v.z) < .22 ? 1.5 : 1; p.setDeltaMovement(v.x * k, p.isShiftKeyDown() ? Math.max(-.3, v.y - .03) : v.y, v.z * k); } }
        if (p.level().isClientSide) return; swim(p); if (sealed(p)) { if (p.isUnderWater()) p.setAirSupply(p.getMaxAirSupply()); p.setTicksFrozen(0); }
        if (p.tickCount % 20 == 0 && sees(p)) { var now = p.getEffect(MobEffects.NIGHT_VISION); if (now == null || now.endsWithin(GLIMPSE)) p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, GLIMPSE, 0, true, false, false)); }
    }
    static void changed(LivingEquipmentChangeEvent e) { if (e.getFrom().is(Reg4.GOGGLES.get()) && !sees(e.getEntity())) { var now = e.getEntity().getEffect(MobEffects.NIGHT_VISION); if (now != null && now.isAmbient() && now.endsWithin(GLIMPSE)) e.getEntity().removeEffect(MobEffects.NIGHT_VISION); } }
    public static void init() { NeoForge.EVENT_BUS.addListener(Suits::tick); NeoForge.EVENT_BUS.addListener(Suits::changed); NeoForge.EVENT_BUS.addListener((LivingIncomingDamageEvent e) -> { if (spares(e.getEntity(), e.getSource())) e.setCanceled(true); }); }
}
