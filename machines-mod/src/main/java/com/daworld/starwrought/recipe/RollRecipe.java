package com.daworld.starwrought.recipe;

import com.daworld.starwrought.Reg;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.Optional;

/**
 * A machine recipe that rolls for its results. The files are in data/starwrought/recipe and can be changed with a datapack or KubeJS.
 * sifting: ingredient -> each drop rolls its own chance. growing: the same, and the ingredient stays. drilling: no ingredient,
 * one drop is picked by weight, and "dimension" limits it (the recipe without one is used everywhere else).
 * "rolls" repeats the whole roll, for compressed ingredients. Drops name items by id, so a drop from a mod that isn't installed is skipped instead of breaking the recipe.
 */
public record RollRecipe(Kind kind, Ingredient ingredient, List<Drop> drops, int time, Optional<ResourceLocation> dimension, Optional<ResourceLocation> plant, int rolls) implements Recipe<SingleRecipeInput> {
    public enum Kind {
        SIFTING("sifting"), DRILLING("drilling"), GROWING("growing"),
        /** no ingredient; "dimension" works as for drilling, but every drop rolls its own chance */ COLLECTING("collecting"),
        EXTRACTING("extracting");
        public final String id;
        Kind(String id) { this.id = id; }
    }
    /** one id, or a list of them of which the first that exists here is used */
    static final Codec<ResourceLocation> FIRST = Codec.either(ResourceLocation.CODEC, ResourceLocation.CODEC.listOf(1, 16)).xmap(
            e -> e.map(id -> id, l -> l.stream().filter(BuiltInRegistries.ITEM::containsKey).findFirst().orElse(l.getLast())), com.mojang.datafixers.util.Either::left);
    public record Drop(ResourceLocation item, int min, int max, float chance) {
        static final Codec<Drop> CODEC = RecordCodecBuilder.create(i -> i.group(
                FIRST.fieldOf("item").forGetter(Drop::item), Codec.intRange(1, 64).optionalFieldOf("min", 1).forGetter(Drop::min),
                Codec.intRange(1, 64).optionalFieldOf("max", 1).forGetter(Drop::max), Codec.floatRange(0, 100000).optionalFieldOf("chance", 1f).forGetter(Drop::chance)).apply(i, Drop::new));
        static final StreamCodec<RegistryFriendlyByteBuf, Drop> STREAM = StreamCodec.composite(ResourceLocation.STREAM_CODEC, Drop::item, ByteBufCodecs.VAR_INT, Drop::min, ByteBufCodecs.VAR_INT, Drop::max, ByteBufCodecs.FLOAT, Drop::chance, Drop::new);
        public Optional<Item> get() { return BuiltInRegistries.ITEM.getOptional(item); }
        public int most() { return Math.max(min, max); }
    }
    /** the drops whose item exists here */
    public List<Drop> real() { return drops.stream().filter(d -> d.get().isPresent()).toList(); }

    @Override public boolean matches(SingleRecipeInput in, Level level) { return !ingredient.isEmpty() && ingredient.test(in.item()); }
    @Override public ItemStack assemble(SingleRecipeInput in, HolderLookup.Provider r) { return ItemStack.EMPTY; }
    @Override public boolean canCraftInDimensions(int w, int h) { return true; }
    @Override public ItemStack getResultItem(HolderLookup.Provider r) { return ItemStack.EMPTY; }
    @Override public boolean isSpecial() { return true; }
    @Override public RecipeSerializer<?> getSerializer() { return Reg.SERIALIZER.get(kind).get(); }
    @Override public RecipeType<?> getType() { return Reg.TYPE.get(kind).get(); }

    public static final class Serializer implements RecipeSerializer<RollRecipe> {
        private final MapCodec<RollRecipe> codec;
        private final StreamCodec<RegistryFriendlyByteBuf, RollRecipe> stream;
        public Serializer(Kind k) {
            codec = RecordCodecBuilder.mapCodec(i -> i.group(
                    Ingredient.CODEC.optionalFieldOf("ingredient", Ingredient.EMPTY).forGetter(RollRecipe::ingredient), Drop.CODEC.listOf().fieldOf("drops").forGetter(RollRecipe::drops),
                    Codec.intRange(1, 72000).optionalFieldOf("time", 100).forGetter(RollRecipe::time), ResourceLocation.CODEC.optionalFieldOf("dimension").forGetter(RollRecipe::dimension),
                    ResourceLocation.CODEC.optionalFieldOf("plant").forGetter(RollRecipe::plant),
                    Codec.intRange(1, 6561).optionalFieldOf("rolls", 1).forGetter(RollRecipe::rolls)).apply(i, (a, b, c, d, e, f) -> new RollRecipe(k, a, b, c, d, e, f)));
            stream = StreamCodec.composite(Ingredient.CONTENTS_STREAM_CODEC, RollRecipe::ingredient, Drop.STREAM.apply(ByteBufCodecs.list()), RollRecipe::drops, ByteBufCodecs.VAR_INT, RollRecipe::time,
                    ByteBufCodecs.optional(ResourceLocation.STREAM_CODEC), RollRecipe::dimension, ByteBufCodecs.optional(ResourceLocation.STREAM_CODEC), RollRecipe::plant, ByteBufCodecs.VAR_INT, RollRecipe::rolls, (a, b, c, d, e, f) -> new RollRecipe(k, a, b, c, d, e, f));
        }
        @Override public MapCodec<RollRecipe> codec() { return codec; }
        @Override public StreamCodec<RegistryFriendlyByteBuf, RollRecipe> streamCodec() { return stream; }
    }
}
