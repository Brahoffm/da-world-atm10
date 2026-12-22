package com.daworld.starwrought.machine;

import com.daworld.starwrought.Reg;
import com.daworld.starwrought.recipe.RollRecipe;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/** Void Collector: slowly gathers Void Matter out of nothing. The End is closer to it, so it's faster there. */
public class CollectorBE extends MachineBE {
    public CollectorBE(BlockPos p, BlockState s) { super(Reg.COLLECTOR_BE.get(), p, s, 0, 4, 500_000, 8_000); }
    @Override protected boolean accepts(int slot, ItemStack s) { return false; }
    @Override protected Status check() { return here(RollRecipe.Kind.COLLECTING).isEmpty() ? Status.IDLE : freeSlot() || here(RollRecipe.Kind.COLLECTING).get().real().stream().allMatch(d -> fits(new ItemStack(d.get().get(), d.most()))) ? Status.WORKING : Status.FULL; }
    @Override protected int time() { return here(RollRecipe.Kind.COLLECTING).map(RollRecipe::time).orElse(600); }
    @Override protected int power() { return 500; }
    @Override protected void finish() { here(RollRecipe.Kind.COLLECTING).ifPresent(r -> { for (RollRecipe.Drop d : r.real()) if (level.random.nextFloat() < d.chance()) give(d); }); }
}
