package com.daworld.starwrought.machine;

import com.daworld.starwrought.Reg;
import com.daworld.starwrought.recipe.MakeRecipe;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/** Alloy Fuser: melts up to three things together. Everything past the early machines is made from what comes out of it. */
public class FuserBE extends MachineBE {
    public FuserBE(BlockPos p, BlockState s) { super(Reg.FUSER_BE.get(), p, s, 3, 2, 200_000, 4_000); }
    /** one slot for each kind, so a full pipe of one metal can't take the place of the others */
    @Override protected boolean accepts(int slot, ItemStack s) { return Fusing.used(this, s) && Fusing.slots(this, slot, s) == 0; }
    private MakeRecipe now;
    @Override protected Status check() { MakeRecipe any = Fusing.find(this, false), r = Fusing.find(this, true); if (r != now) progress = 0; now = r; return r != null ? Status.WORKING : any != null ? Status.FULL : Status.IDLE; }
    @Override protected int time() { return now == null ? 200 : now.time(); }
    @Override protected int power() { return now == null ? 120 : now.power(); }
    @Override public boolean takesFortune() { return false; }
    @Override protected void finish() { if (now != null) Fusing.make(this, now); }
}
