package com.daworld.startouched.forge;

import com.daworld.startouched.Reg;
import com.mojang.serialization.*;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.crafting.SizedIngredient;

import java.util.List;

/** What one star costs beside its singularity. */
public record StarRecipe(int star, int power, List<SizedIngredient> parts) implements Recipe<RecipeInput> {
    public static final class Serializer implements RecipeSerializer<StarRecipe> {
        private static final MapCodec<StarRecipe> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(Codec.intRange(1, 64).fieldOf("star").forGetter(StarRecipe::star), Codec.intRange(0, ForgeBE.ROOM).fieldOf("power").forGetter(StarRecipe::power), SizedIngredient.FLAT_CODEC.listOf(0, 3).optionalFieldOf("parts", List.of()).forGetter(StarRecipe::parts)).apply(i, StarRecipe::new));
        private static final StreamCodec<RegistryFriendlyByteBuf, StarRecipe> STREAM = StreamCodec.composite(ByteBufCodecs.VAR_INT, StarRecipe::star, ByteBufCodecs.VAR_INT, StarRecipe::power, SizedIngredient.STREAM_CODEC.apply(ByteBufCodecs.list(3)), StarRecipe::parts, StarRecipe::new);
        @Override public MapCodec<StarRecipe> codec() { return CODEC; }
        @Override public StreamCodec<RegistryFriendlyByteBuf, StarRecipe> streamCodec() { return STREAM; }
    }
    public static StarRecipe of(Level l, int star) { for (var r : l.getRecipeManager().getAllRecipesFor(Reg.STAR.get())) if (r.value().star == star) return r.value(); return null; }
    /** whether any star asks for this */
    public static boolean part(Level l, ItemStack s) { return l.getRecipeManager().getAllRecipesFor(Reg.STAR.get()).stream().anyMatch(r -> r.value().parts.stream().anyMatch(p -> p.ingredient().test(s))); }
    @Override public boolean matches(RecipeInput in, Level l) { return false; }
    @Override public ItemStack assemble(RecipeInput in, HolderLookup.Provider r) { return ItemStack.EMPTY; }
    @Override public boolean canCraftInDimensions(int w, int h) { return true; }
    @Override public ItemStack getResultItem(HolderLookup.Provider r) { return ItemStack.EMPTY; }
    @Override public boolean isSpecial() { return true; }
    @Override public RecipeSerializer<?> getSerializer() { return Reg.STAR_SERIALIZER.get(); }
    @Override public RecipeType<?> getType() { return Reg.STAR.get(); }
}
