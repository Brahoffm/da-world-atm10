package com.daworld.hollowvoid.scythe;

import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;

/** The Void Scythe's tier: netherite's +4 damage and repair item, with 16,000 durability (same as the KubeJS 'dw_void' tier). */
public enum VoidTier implements Tier {
    INSTANCE;
    @Override public int getUses() { return 16000; }
    @Override public float getSpeed() { return 12f; }
    @Override public float getAttackDamageBonus() { return 4f; }
    @Override public TagKey<Block> getIncorrectBlocksForDrops() { return BlockTags.INCORRECT_FOR_NETHERITE_TOOL; }
    @Override public int getEnchantmentValue() { return 22; }
    @Override public Ingredient getRepairIngredient() { return Ingredient.of(Items.NETHERITE_INGOT); }
}
