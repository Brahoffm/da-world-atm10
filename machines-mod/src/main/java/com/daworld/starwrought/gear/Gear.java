package com.daworld.starwrought.gear;

import com.daworld.starwrought.Starwrought;
import com.daworld.starwrought.Reg;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.neoforge.common.ItemAbility;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.NeoForgeMod;

import java.util.EnumMap;
import java.util.List;

/** The cosmic gear, forged in the Star Forge. None of it wears out. */
public final class Gear {
    public static final TagKey<Block> MINES = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK, Starwrought.rl("mineable/cosmic"));
    /** no uses: nothing ever takes durability off it */
    static final Tier COSMIC = new Tier() {
        @Override public int getUses() { return 0; }
        @Override public float getSpeed() { return 60; }
        @Override public float getAttackDamageBonus() { return 20; }
        @Override public TagKey<Block> getIncorrectBlocksForDrops() { return BlockTags.INCORRECT_FOR_NETHERITE_TOOL; }
        @Override public int getEnchantmentValue() { return 30; }
        @Override public Ingredient getRepairIngredient() { return Ingredient.EMPTY; }
    };
    public static ArmorMaterial material() {
        return new ArmorMaterial(Util.make(new EnumMap<>(ArmorItem.Type.class), m -> { m.put(ArmorItem.Type.BOOTS, 6); m.put(ArmorItem.Type.LEGGINGS, 10); m.put(ArmorItem.Type.CHESTPLATE, 12); m.put(ArmorItem.Type.HELMET, 6); m.put(ArmorItem.Type.BODY, 12); }),
                30, SoundEvents.ARMOR_EQUIP_NETHERITE, () -> Ingredient.EMPTY, List.of(new ArmorMaterial.Layer(Starwrought.rl("cosmic"))), 6, .2f);
    }
    /** a tool with no uses would break at its first hit; this mark keeps it whole */
    private static Item.Properties whole(Item.Properties p) { return p.component(net.minecraft.core.component.DataComponents.UNBREAKABLE, new net.minecraft.world.item.component.Unbreakable(false)); }
    static void tips(Item i, List<Component> out, int n) { for (int k = 1; k <= n; k++) out.add(Component.translatable(i.getDescriptionId() + ".tip" + k).withStyle(ChatFormatting.GRAY)); }
    static boolean cosmicSet(LivingEntity e) { for (EquipmentSlot s : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) if (!(e.getItemBySlot(s).getItem() instanceof Armor)) return false; return true; }

    /** Starfall Blade: right-click calls stars down on the monsters around you. It never hits players, pets or villagers. */
    public static final class Blade extends SwordItem {
        public static final float STAR = 60; public static final int REACH = 12, WAIT = 160;
        public Blade(Properties p) { super(COSMIC, whole(p).fireResistant().rarity(Rarity.EPIC).stacksTo(1).attributes(SwordItem.createAttributes(COSMIC, 19, -2.2f))); }
        @Override public InteractionResultHolder<ItemStack> use(Level l, Player p, InteractionHand h) {
            ItemStack s = p.getItemInHand(h);
            if (l instanceof ServerLevel sl) {
                int n = 0;
                for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(REACH, 6, REACH), e -> e instanceof Enemy && e.isAlive() && p.distanceTo(e) <= REACH && p.hasLineOfSight(e))) {
                    e.hurt(l.damageSources().playerAttack(p), STAR); n++;
                    for (int k = 0; k < 12; k++) sl.sendParticles(ParticleTypes.END_ROD, e.getX(), e.getY() + k * .6, e.getZ(), 1, .05, .05, .05, 0);
                    sl.sendParticles(ParticleTypes.FIREWORK, e.getX(), e.getY() + e.getBbHeight() / 2, e.getZ(), 14, .2, .3, .2, .12);
                }
                l.playSound(null, p.blockPosition(), n > 0 ? SoundEvents.FIREWORK_ROCKET_LARGE_BLAST : SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1, 1.2f);
                p.getCooldowns().addCooldown(this, n > 0 ? WAIT : 20);
            }
            return InteractionResultHolder.sidedSuccess(s, l.isClientSide);
        }
        @Override public void appendHoverText(ItemStack s, TooltipContext c, List<Component> out, TooltipFlag f) { tips(this, out, 1); }
    }

    /** Worldbreaker: pickaxe, axe, shovel and hoe in one. It clears 3 by 3; sneak to break a single block. */
    public static final class Breaker extends DiggerItem {
        public Breaker(Properties p) { super(COSMIC, MINES, whole(p).fireResistant().rarity(Rarity.EPIC).stacksTo(1).attributes(DiggerItem.createAttributes(COSMIC, 5, -2.8f))); }
        @Override public boolean canPerformAction(ItemStack s, ItemAbility a) { return ItemAbilities.DEFAULT_PICKAXE_ACTIONS.contains(a) || ItemAbilities.DEFAULT_AXE_ACTIONS.contains(a) || ItemAbilities.DEFAULT_SHOVEL_ACTIONS.contains(a) || ItemAbilities.DEFAULT_HOE_ACTIONS.contains(a); }
        private static boolean busy;
        @Override public boolean mineBlock(ItemStack s, Level l, BlockState st, BlockPos at, LivingEntity e) {
            if (busy || !(e instanceof ServerPlayer p) || p.isShiftKeyDown() || st.getDestroySpeed(l, at) <= 0) return true;
            HitResult hit = p.pick(p.blockInteractionRange() + 1, 0, false);
            Direction.Axis a = hit instanceof BlockHitResult b && hit.getType() == HitResult.Type.BLOCK ? b.getDirection().getAxis() : Direction.getNearest(p.getLookAngle()).getAxis();
            busy = true;                                                 // each block goes through the player's own breaking, so land claims and other mods still have their say
            try {
                for (int u = -1; u <= 1; u++) for (int v = -1; v <= 1; v++) {
                    BlockPos q = switch (a) { case X -> at.offset(0, u, v); case Y -> at.offset(u, 0, v); case Z -> at.offset(u, v, 0); };
                    BlockState o = l.getBlockState(q);
                    if (!q.equals(at) && !o.isAir() && o.is(MINES) && o.getDestroySpeed(l, q) >= 0 && o.getDestroySpeed(l, q) <= st.getDestroySpeed(l, at) + 20) p.gameMode.destroyBlock(q);
                }
            } finally { busy = false; }
            return true;
        }
        @Override public void appendHoverText(ItemStack s, TooltipContext c, List<Component> out, TooltipFlag f) { tips(this, out, 2); }
    }

    /** what each piece does comes from attributes, so it ends the moment it's taken off */
    public static class Armor extends ArmorItem {
        public Armor(Holder<ArmorMaterial> m, Type t, Properties p) { super(m, t, p.fireResistant().rarity(Rarity.EPIC).stacksTo(1)); }
        @Override public ItemAttributeModifiers getDefaultAttributeModifiers() {
            ItemAttributeModifiers base = super.getDefaultAttributeModifiers(); EquipmentSlotGroup g = EquipmentSlotGroup.bySlot(type.getSlot());
            return switch (type) {
                case CHESTPLATE -> with(with(base, NeoForgeMod.CREATIVE_FLIGHT, 1, AttributeModifier.Operation.ADD_VALUE, g), Attributes.MAX_HEALTH, 20, AttributeModifier.Operation.ADD_VALUE, g);
                case LEGGINGS -> with(with(base, Attributes.MOVEMENT_SPEED, .35, AttributeModifier.Operation.ADD_MULTIPLIED_BASE, g), Attributes.STEP_HEIGHT, .5, AttributeModifier.Operation.ADD_VALUE, g);
                case BOOTS -> with(with(base, Attributes.FALL_DAMAGE_MULTIPLIER, -1, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL, g), Attributes.JUMP_STRENGTH, .25, AttributeModifier.Operation.ADD_MULTIPLIED_BASE, g);
                default -> with(base, Attributes.OXYGEN_BONUS, 1000, AttributeModifier.Operation.ADD_VALUE, g);
            };
        }
        private ItemAttributeModifiers with(ItemAttributeModifiers b, Holder<Attribute> a, double v, AttributeModifier.Operation o, EquipmentSlotGroup g) { return b.withModifierAdded(a, new AttributeModifier(Starwrought.rl("cosmic_" + type.getName()), v, o), g); }
        @Override public void inventoryTick(ItemStack s, Level l, Entity e, int slot, boolean on) {
            if (l.isClientSide || type != Type.HELMET || !(e instanceof Player p) || p.getItemBySlot(EquipmentSlot.HEAD) != s || p.tickCount % 20 != 0) return;
            p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 320, 0, true, false, false));
            if (cosmicSet(p)) { p.removeEffect(MobEffects.WITHER); p.removeEffect(MobEffects.POISON); p.removeEffect(MobEffects.DARKNESS); p.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 60, 1, true, false, false)); p.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 60, 0, true, false, false)); if (p.getFoodData().needsFood()) p.getFoodData().eat(1, 1); }
        }
        @Override public void appendHoverText(ItemStack s, TooltipContext c, List<Component> out, TooltipFlag f) { tips(this, out, 1); out.add(Component.translatable("starwrought.cosmic_set").withStyle(ChatFormatting.LIGHT_PURPLE)); }
    }
}
