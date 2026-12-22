package com.daworld.starwrought.machine;

import com.daworld.starwrought.Reg;
import com.daworld.starwrought.recipe.MakeRecipe;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** Singularity Press: crushes thousands of one item into a singularity. Blocks and compressed blocks count for all that went into them. It holds one material at a time. */
public class PressBE extends MachineBE {
    /** what is being pressed, by the singularity it will become, and how much of it is in */
    public record Matter(ResourceLocation result, int amount) {
        public static final Codec<Matter> CODEC = RecordCodecBuilder.create(i -> i.group(ResourceLocation.CODEC.fieldOf("result").forGetter(Matter::result), Codec.INT.fieldOf("amount").forGetter(Matter::amount)).apply(i, Matter::new));
        public static final StreamCodec<RegistryFriendlyByteBuf, Matter> STREAM = StreamCodec.composite(ResourceLocation.STREAM_CODEC, Matter::result, ByteBufCodecs.VAR_INT, Matter::amount, Matter::new);
        public Component name() { return BuiltInRegistries.ITEM.getOptional(result).map(i -> i.getDescription()).orElse(Component.literal(result.toString())); }
    }
    private Matter matter;
    public PressBE(BlockPos p, BlockState s) { super(Reg.PRESS_BE.get(), p, s, 1, 1, 2_000_000, 40_000); }
    public Matter matter() { return matter; }
    /** the recipe for what's inside, or for the item when it's empty */
    public MakeRecipe pressing(ItemStack s) {
        for (MakeRecipe r : makes(MakeRecipe.Kind.PRESSING)) if (matter != null ? r.result().get().equals(matter.result) : r.worth(s) > 0) return r;
        return null;
    }
    private void set(Matter m) { matter = m; setChanged(); level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS); }
    @Override protected boolean accepts(int slot, ItemStack s) { MakeRecipe r = pressing(s); return r != null && r.worth(s) > 0; }
    private boolean done(MakeRecipe r) { return matter != null && matter.amount >= r.amount(); }
    @Override protected Status check() {
        MakeRecipe r = pressing(in(0));
        if (r == null) return Status.IDLE;
        return done(r) ? fits(r.out()) ? Status.WORKING : Status.FULL : r.worth(in(0)) > 0 ? Status.WORKING : Status.IDLE;
    }
    @Override protected int time() { return 20; }
    @Override protected int power() { return 4_000; }
    @Override public boolean takesFortune() { return false; }
    @Override protected int extra() { return matter == null ? 0 : matter.amount; }
    @Override protected int shownProgress() { MakeRecipe r = matter == null ? null : pressing(ItemStack.EMPTY); return r == null ? 0 : (int) Math.min(1000, matter.amount * 1000L / r.amount()); }
    @Override protected void finish() {
        MakeRecipe r = pressing(in(0));
        if (r == null) return;
        if (done(r)) { if (fits(r.out())) { put(r.out(), 0, outs); int left = matter.amount - r.amount(); set(left > 0 ? new Matter(matter.result, left) : null); } return; }
        int worth = r.worth(in(0));
        if (worth <= 0) return;
        int have = matter == null ? 0 : matter.amount, n = Math.min(in(0).getCount(), (r.amount() - have + worth - 1) / worth);   // never more than it still needs
        items.extractItem(0, n, false); set(new Matter(r.result().get(), have + n * worth));
    }
    /** throws away what's inside, to start on something else */
    public void clear() { if (matter != null) { set(null); refresh(); } }
    @Override protected void saveAdditional(CompoundTag t, HolderLookup.Provider r) { super.saveAdditional(t, r); if (matter != null) { t.putString("matter", matter.result.toString()); t.putInt("amount", matter.amount); } }
    @Override protected void loadAdditional(CompoundTag t, HolderLookup.Provider r) { super.loadAdditional(t, r); ResourceLocation id = ResourceLocation.tryParse(t.getString("matter")); matter = t.contains("matter") && id != null ? new Matter(id, t.getInt("amount")) : null; }
    @Override protected void applyImplicitComponents(DataComponentInput in) { super.applyImplicitComponents(in); matter = in.get(Reg.MATTER.get()); }
    @Override protected void collectImplicitComponents(DataComponentMap.Builder b) { super.collectImplicitComponents(b); if (matter != null) b.set(Reg.MATTER.get(), matter); }
    @SuppressWarnings("deprecation") @Override public void removeComponentsFromTag(CompoundTag t) { t.remove("matter"); t.remove("amount"); }
}
