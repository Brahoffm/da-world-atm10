package com.daworld.starwrought.recipe;

import com.daworld.starwrought.Reg;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;

/** A Star Forge recipe: like a shaped crafting recipe, up to 9 by 9, with a time in ticks and a cost in FE for each of them. */
public record ForgeRecipe(ShapedRecipePattern pattern, ItemStack result, int time, int power) implements Recipe<CraftingInput> {
    public static final int SIZE = 9;
    @Override public boolean matches(CraftingInput in, Level level) { return pattern.matches(in); }
    @Override public ItemStack assemble(CraftingInput in, HolderLookup.Provider r) { return result.copy(); }
    @Override public boolean canCraftInDimensions(int w, int h) { return w >= pattern.width() && h >= pattern.height(); }
    @Override public ItemStack getResultItem(HolderLookup.Provider r) { return result; }
    @Override public NonNullList<Ingredient> getIngredients() { return pattern.ingredients(); }
    /** what belongs in one place of the 9 by 9 grid, with the pattern in its middle */
    public Ingredient at(int slot) {
        int x = slot % SIZE - (SIZE - pattern.width()) / 2, y = slot / SIZE - (SIZE - pattern.height()) / 2;
        return x < 0 || y < 0 || x >= pattern.width() || y >= pattern.height() ? Ingredient.EMPTY : pattern.ingredients().get(x + y * pattern.width());
    }
    @Override public boolean isSpecial() { return true; }
    @Override public RecipeSerializer<?> getSerializer() { return Reg.FORGER.get(); }
    @Override public RecipeType<?> getType() { return Reg.FORGING.get(); }

    public static final class Serializer implements RecipeSerializer<ForgeRecipe> {
        private static final MapCodec<ForgeRecipe> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(ShapedRecipePattern.MAP_CODEC.forGetter(ForgeRecipe::pattern), ItemStack.STRICT_CODEC.fieldOf("result").forGetter(ForgeRecipe::result),
                Codec.intRange(1, 1_000_000).optionalFieldOf("time", 400).forGetter(ForgeRecipe::time), Codec.intRange(0, 10_000_000).optionalFieldOf("power", 10_000).forGetter(ForgeRecipe::power)).apply(i, ForgeRecipe::new));
        private static final StreamCodec<RegistryFriendlyByteBuf, ForgeRecipe> STREAM = StreamCodec.composite(ShapedRecipePattern.STREAM_CODEC, ForgeRecipe::pattern, ItemStack.STREAM_CODEC, ForgeRecipe::result,
                ByteBufCodecs.VAR_INT, ForgeRecipe::time, ByteBufCodecs.VAR_INT, ForgeRecipe::power, ForgeRecipe::new);
        @Override public MapCodec<ForgeRecipe> codec() { return CODEC; }
        @Override public StreamCodec<RegistryFriendlyByteBuf, ForgeRecipe> streamCodec() { return STREAM; }
    }
}
