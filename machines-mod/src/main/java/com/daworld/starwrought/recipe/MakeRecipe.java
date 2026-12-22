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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.Optional;

/**
 * A machine recipe with one sure result. The files are in data/starwrought/recipe and can be changed with a datapack or KubeJS.
 * fusing: every part of "in" is needed, "n" of each. pressing: any part of "in" counts, "n" is what one is worth, and "amount" is what a singularity takes.
 * fueling: each part burns for "time" ticks and makes "power" FE in each of them.
 * The result is named by id: when its mod isn't installed the recipe is left out instead of failing.
 */
public record MakeRecipe(Kind kind, List<Part> in, Optional<ResourceLocation> result, int count, int amount, int time, int power) implements Recipe<SingleRecipeInput> {
    public enum Kind {
        FUSING("fusing"), PRESSING("pressing"), FUELING("fueling");
        public final String id;
        Kind(String id) { this.id = id; }
    }
    public record Part(Ingredient item, int n) {
        static final Codec<Part> CODEC = RecordCodecBuilder.create(i -> i.group(Ingredient.CODEC_NONEMPTY.fieldOf("item").forGetter(Part::item), Codec.intRange(1, 1_000_000).optionalFieldOf("n", 1).forGetter(Part::n)).apply(i, Part::new));
        static final StreamCodec<RegistryFriendlyByteBuf, Part> STREAM = StreamCodec.composite(Ingredient.CONTENTS_STREAM_CODEC, Part::item, ByteBufCodecs.VAR_INT, Part::n, Part::new);
        /** false when it names a tag that nothing here is in. An empty tag shows up as a barrier */
        public boolean exists() { ItemStack[] s = item.getItems(); return s.length > 0 && !(s.length == 1 && s[0].is(net.minecraft.world.item.Items.BARRIER)); }
    }
    public ItemStack out() { return result.flatMap(BuiltInRegistries.ITEM::getOptional).map(i -> new ItemStack(i, count)).orElse(ItemStack.EMPTY); }
    /** whether everything it needs and makes exists in this pack */
    public boolean possible() { return (kind == Kind.FUELING || !out().isEmpty()) && (kind == Kind.FUSING ? in.stream().allMatch(Part::exists) : in.stream().anyMatch(Part::exists)); }
    /** what one of this item counts for, or 0 */
    public int worth(ItemStack s) { if (!s.isEmpty()) for (Part p : in) if (p.item.test(s)) return p.n; return 0; }
    @Override public boolean matches(SingleRecipeInput in, Level level) { return worth(in.item()) > 0; }
    @Override public ItemStack assemble(SingleRecipeInput in, HolderLookup.Provider r) { return out(); }
    @Override public boolean canCraftInDimensions(int w, int h) { return true; }
    @Override public ItemStack getResultItem(HolderLookup.Provider r) { return out(); }
    @Override public boolean isSpecial() { return true; }
    @Override public RecipeSerializer<?> getSerializer() { return Reg.MAKER.get(kind).get(); }
    @Override public RecipeType<?> getType() { return Reg.MAKE.get(kind).get(); }

    public static final class Serializer implements RecipeSerializer<MakeRecipe> {
        private final MapCodec<MakeRecipe> codec;
        private final StreamCodec<RegistryFriendlyByteBuf, MakeRecipe> stream;
        public Serializer(Kind k) {
            codec = RecordCodecBuilder.mapCodec(i -> i.group(
                    Part.CODEC.listOf(1, 16).fieldOf("in").forGetter(MakeRecipe::in), ResourceLocation.CODEC.optionalFieldOf("result").forGetter(MakeRecipe::result),
                    Codec.intRange(1, 64).optionalFieldOf("count", 1).forGetter(MakeRecipe::count), Codec.intRange(1, 100_000_000).optionalFieldOf("amount", 1).forGetter(MakeRecipe::amount),
                    Codec.intRange(1, 1_000_000).optionalFieldOf("time", 100).forGetter(MakeRecipe::time), Codec.intRange(0, 100_000_000).optionalFieldOf("power", 100).forGetter(MakeRecipe::power)).apply(i, (a, b, c, d, e, f) -> new MakeRecipe(k, a, b, c, d, e, f)));
            stream = StreamCodec.composite(Part.STREAM.apply(ByteBufCodecs.list()), MakeRecipe::in, ByteBufCodecs.optional(ResourceLocation.STREAM_CODEC), MakeRecipe::result, ByteBufCodecs.VAR_INT, MakeRecipe::count,
                    ByteBufCodecs.VAR_INT, MakeRecipe::amount, ByteBufCodecs.VAR_INT, MakeRecipe::time, ByteBufCodecs.VAR_INT, MakeRecipe::power, (a, b, c, d, e, f) -> new MakeRecipe(k, a, b, c, d, e, f));
        }
        @Override public MapCodec<MakeRecipe> codec() { return codec; }
        @Override public StreamCodec<RegistryFriendlyByteBuf, MakeRecipe> streamCodec() { return stream; }
    }
}
