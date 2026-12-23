package com.daworld.ironstar.machine;

import com.daworld.ironstar.Reg;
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
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

import java.util.ArrayList;
import java.util.List;

/**
 * Every machine recipe. The files are in data/ironstar/recipe and can be changed with a datapack or KubeJS.
 * "time" is ticks, or turns of the crank in the hand crusher. "extra" comes out as well, "chance" of the time. "hammer" recipes on the bench wear a Rig Hammer.
 */
public record Making(Kind kind, List<SizedIngredient> in, List<SizedFluidIngredient> liquids, ItemStack result, ItemStack extra, float chance, FluidStack pours, FluidStack also, int time, boolean hammer) implements Recipe<Making.Input> {
    public enum Kind {
        CRUCIBLE("crucible"), BENCH("bench"), CRUSHER("crusher"), KILN("kiln"), GRINDER("powered_crusher"), WIRE("wire_mill"), PRESS("circuit_press"), WASHER("ore_washer"),
        COMPRESSOR("compressor"), SEPARATOR("gas_separator"), STILL("field_still"), SPIN("duskium_separator"), ARC("arc_kiln"), MELT("melt_forge"), RODS("rod_assembler");
        public final String id;
        Kind(String id) { this.id = id; }
    }
    public record Input(List<ItemStack> items, List<FluidStack> liquids) implements RecipeInput {
        @Override public ItemStack getItem(int i) { return items.get(i); }
        @Override public int size() { return items.size(); }
        @Override public boolean isEmpty() { return items.stream().allMatch(ItemStack::isEmpty); }
    }

    /** which slot feeds each ingredient, or null. Every filled slot has to be used, so a stray item stops the machine instead of vanishing */
    public int[] slots(Input input) {
        for (SizedFluidIngredient l : liquids) if (input.liquids.stream().noneMatch(l::test)) return null;
        int filled = 0; for (ItemStack s : input.items) if (!s.isEmpty()) filled++;
        if (filled != in.size()) return null;
        int[] at = new int[in.size()];
        return assign(input, at, 0, 0) ? at : null;
    }
    private boolean assign(Input input, int[] at, int k, int used) {
        if (k == in.size()) return true;
        for (int s = 0; s < input.size(); s++) if ((used & 1 << s) == 0 && in.get(k).test(input.getItem(s))) { at[k] = s; if (assign(input, at, k + 1, used | 1 << s)) return true; }
        return false;
    }
    @Override public boolean matches(Input i, Level l) { return slots(i) != null; }
    @Override public ItemStack assemble(Input i, HolderLookup.Provider r) { return result.copy(); }
    @Override public boolean canCraftInDimensions(int w, int h) { return true; }
    @Override public ItemStack getResultItem(HolderLookup.Provider r) { return result; }
    @Override public NonNullList<Ingredient> getIngredients() { NonNullList<Ingredient> l = NonNullList.create(); in.forEach(i -> l.add(i.ingredient())); return l; }
    @Override public boolean isSpecial() { return true; }
    @Override public RecipeSerializer<?> getSerializer() { return Reg.MAKER.get(kind).get(); }
    @Override public RecipeType<?> getType() { return Reg.MAKING.get(kind).get(); }

    /** all recipes of a kind, always in the same order */
    public static List<RecipeHolder<Making>> all(Level l, Kind k) {
        List<RecipeHolder<Making>> r = new ArrayList<>(l.getRecipeManager().getAllRecipesFor(Reg.MAKING.get(k).get()));
        r.sort(java.util.Comparator.comparing(h -> h.id().toString())); return r;
    }

    public static final class Serializer implements RecipeSerializer<Making> {
        private final MapCodec<Making> codec;
        private final StreamCodec<RegistryFriendlyByteBuf, Making> stream;
        public Serializer(Kind k) {
            codec = RecordCodecBuilder.<Making>mapCodec(i -> i.group(
                    SizedIngredient.FLAT_CODEC.listOf(0, 6).optionalFieldOf("in", List.of()).forGetter(Making::in), SizedFluidIngredient.FLAT_CODEC.listOf(0, 3).optionalFieldOf("liquids", List.of()).forGetter(Making::liquids),
                    ItemStack.OPTIONAL_CODEC.optionalFieldOf("result", ItemStack.EMPTY).forGetter(Making::result), ItemStack.OPTIONAL_CODEC.optionalFieldOf("extra", ItemStack.EMPTY).forGetter(Making::extra), Codec.floatRange(0, 1).optionalFieldOf("chance", 1f).forGetter(Making::chance), FluidStack.OPTIONAL_CODEC.optionalFieldOf("pours", FluidStack.EMPTY).forGetter(Making::pours), FluidStack.OPTIONAL_CODEC.optionalFieldOf("also", FluidStack.EMPTY).forGetter(Making::also),
                    Codec.intRange(1, 1_000_000).optionalFieldOf("time", 200).forGetter(Making::time), Codec.BOOL.optionalFieldOf("hammer", false).forGetter(Making::hammer)).apply(i, (a, b, c, x, y, d, w, e, f) -> new Making(k, a, b, c, x, y, d, w, e, f)))
                    .validate(m -> m.result.isEmpty() && m.pours.isEmpty() ? com.mojang.serialization.DataResult.error(() -> "makes nothing") : com.mojang.serialization.DataResult.success(m));
            StreamCodec<RegistryFriendlyByteBuf, List<SizedIngredient>> many = SizedIngredient.STREAM_CODEC.apply(ByteBufCodecs.list()); StreamCodec<RegistryFriendlyByteBuf, List<SizedFluidIngredient>> wet = SizedFluidIngredient.STREAM_CODEC.apply(ByteBufCodecs.list());
            stream = StreamCodec.of((o, m) -> {
                many.encode(o, m.in); wet.encode(o, m.liquids); ItemStack.OPTIONAL_STREAM_CODEC.encode(o, m.result); ItemStack.OPTIONAL_STREAM_CODEC.encode(o, m.extra); o.writeFloat(m.chance); FluidStack.OPTIONAL_STREAM_CODEC.encode(o, m.pours); FluidStack.OPTIONAL_STREAM_CODEC.encode(o, m.also); o.writeVarInt(m.time); o.writeBoolean(m.hammer);
            }, i -> new Making(k, many.decode(i), wet.decode(i), ItemStack.OPTIONAL_STREAM_CODEC.decode(i), ItemStack.OPTIONAL_STREAM_CODEC.decode(i), i.readFloat(), FluidStack.OPTIONAL_STREAM_CODEC.decode(i), FluidStack.OPTIONAL_STREAM_CODEC.decode(i), i.readVarInt(), i.readBoolean()));
        }
        @Override public MapCodec<Making> codec() { return codec; }
        @Override public StreamCodec<RegistryFriendlyByteBuf, Making> streamCodec() { return stream; }
    }
}
