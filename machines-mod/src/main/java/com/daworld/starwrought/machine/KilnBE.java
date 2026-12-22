package com.daworld.starwrought.machine;

import com.daworld.starwrought.Reg;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.state.BlockState;

/** Solar Kiln: four furnaces in one, each input with its own output. It makes its own power under an open sky by day. */
public class KilnBE extends MachineBE {
    public static final int LANES = 4, SUN = 50;
    public KilnBE(BlockPos p, BlockState s) { super(Reg.KILN_BE.get(), p, s, LANES, LANES, 60_000, 800); }

    ItemStack smelt(ItemStack s) {
        if (s.isEmpty() || level == null) return ItemStack.EMPTY;
        SingleRecipeInput in = new SingleRecipeInput(s);
        return level.getRecipeManager().getRecipeFor(RecipeType.SMELTING, in, level).map(r -> r.value().assemble(in, level.registryAccess())).orElse(ItemStack.EMPTY);
    }
    private boolean fits(int lane, ItemStack out) {
        ItemStack have = items.getStackInSlot(ins + lane);
        return have.isEmpty() || ItemStack.isSameItemSameComponents(have, out) && have.getCount() + out.getCount() <= have.getMaxStackSize();
    }
    @Override protected boolean accepts(int slot, ItemStack s) { return !smelt(s).isEmpty(); }
    @Override protected Status check() {
        Status r = Status.IDLE;
        for (int i = 0; i < LANES; i++) { ItemStack out = smelt(in(i)); if (out.isEmpty()) continue; if (fits(i, out)) return Status.WORKING; r = Status.FULL; }
        return r;
    }
    @Override protected int time() { return 160; }
    @Override protected int power() { return 30; }
    @Override public boolean takesFortune() { return false; }
    public boolean sunny() { return level.dimensionType().hasSkyLight() && level.isDay() && !level.isRaining() && level.canSeeSky(worldPosition.above()); }
    @Override protected void everyTick() { if (energy.getEnergyStored() < energy.getMaxEnergyStored() && sunny()) { energy.add(SUN); setChanged(); } }
    @Override protected void finish() {
        for (int i = 0; i < LANES; i++) {
            ItemStack out = smelt(in(i));
            if (out.isEmpty() || !fits(i, out)) continue;
            items.extractItem(i, 1, false); put(out, i, i + 1);
        }
    }
}
