package com.daworld.stararmory;

import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;

import java.util.function.Supplier;

/** The four sets, weakest first, and every number that tells them apart. Armor is given as helmet, chest, legs, boots. */
public enum Line implements Tier {
    TIDE("tide", 0x59E8FF, 3000, 12, 7, new int[]{4, 9, 7, 4}, new int[]{3, 6, 5, 3}, 4, .10f, 200, .20, 2, 1.6, 13, () -> item("ironstar", "tidesteel_ingot")),
    BELT("belt", 0xFF8F2E, 4000, 16, 9, new int[]{4, 10, 8, 5}, new int[]{3, 8, 6, 3}, 4.5f, .12f, 350, .30, 3, 2, 14, () -> item("ironstar", "beltium_ingot")),
    FAULT("fault", 0x6EFFA8, 5000, 22, 12, new int[]{5, 11, 9, 5}, new int[]{4, 9, 7, 4}, 5, .15f, 500, .40, 4, 2.5, 15, () -> item("ironstar", "faultsteel_ingot")),
    /** this one never wears out */
    OMNI("omni", 0xC9B8FF, 0, 60, 30, new int[]{7, 13, 10, 7}, new int[]{7, 13, 10, 7}, 8, .25f, 1500, 1, 10, 6, 15, () -> null);

    public final String id; public final int color, uses, dig, damage; public final int[] armor, robe; public final float tough, still;
    /** for a whole set of robes: mana, spell power (a share), and spell damage; then how hard its bow shoots and how many spells its book holds */
    public final int mana; public final double power; public final int sting; public final double bow; public final int spells; private final Supplier<Item> mends;
    Line(String id, int color, int uses, int dig, int damage, int[] armor, int[] robe, float tough, float still, int mana, double power, int sting, double bow, int spells, Supplier<Item> mends) { this.id = id; this.color = color; this.uses = uses; this.dig = dig; this.damage = damage; this.armor = armor; this.robe = robe; this.tough = tough; this.still = still; this.mana = mana; this.power = power; this.sting = sting; this.bow = bow; this.spells = spells; this.mends = mends; }
    private static Item item(String mod, String id) { return net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(mod, id)); }
    @Override public int getUses() { return uses; }
    @Override public float getSpeed() { return dig; }
    @Override public float getAttackDamageBonus() { return damage; }
    @Override public TagKey<Block> getIncorrectBlocksForDrops() { return BlockTags.INCORRECT_FOR_NETHERITE_TOOL; }
    @Override public int getEnchantmentValue() { return 18 + ordinal() * 4; }
    @Override public Ingredient getRepairIngredient() { Item i = mends.get(); return i == null ? Ingredient.EMPTY : Ingredient.of(i); }
}
