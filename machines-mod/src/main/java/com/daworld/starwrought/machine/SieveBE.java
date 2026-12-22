package com.daworld.starwrought.machine;

import com.daworld.starwrought.Reg;
import com.daworld.starwrought.recipe.RollRecipe;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/** Star Sieve: shakes cobble, gravel and the like into ores and Stardust. The first machine, so it also runs without power, at a quarter of the speed. */
public class SieveBE extends MachineBE {
    public SieveBE(BlockPos p, BlockState s) { super(Reg.SIEVE_BE.get(), p, s, 1, 12, 20_000, 400); }
    @Override protected boolean accepts(int slot, ItemStack s) { return recipe(RollRecipe.Kind.SIFTING, s).isPresent(); }
    @Override protected Status check() { return recipe(RollRecipe.Kind.SIFTING, in(0)).isEmpty() ? Status.IDLE : freeSlot() ? Status.WORKING : Status.FULL; }
    @Override protected int time() { return recipe(RollRecipe.Kind.SIFTING, in(0)).map(RollRecipe::time).orElse(60); }
    @Override protected int power() { return 20; }
    @Override protected boolean runsWithoutPower() { return true; }
    @Override protected void finish() {
        recipe(RollRecipe.Kind.SIFTING, in(0)).ifPresent(r -> {
            items.extractItem(0, 1, false);
            for (int n = 0; n < r.rolls(); n++) for (RollRecipe.Drop d : r.real()) if (level.random.nextFloat() < d.chance()) give(d);
        });
    }
}
