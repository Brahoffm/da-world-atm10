package com.daworld.ironstar.machine;

import com.daworld.ironstar.Reg3;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/** The Auto Bench: put one of what you want in the slot in the middle, and it makes more, by itself. Its slots only take the parts for that. */
public class AutoBenchBE extends HeatBE {
    public AutoBenchBE(BlockPos p, BlockState s) { super(Reg3.AUTO_BE.get(), p, s, 40, 6, 1, 0, 1, Making.Kind.BENCH); }
    private Making want(ItemStack s) { if (level == null || s.isEmpty()) return null; for (var h : Making.all(level, Making.Kind.BENCH)) if (h.value().result().is(s.getItem())) return h.value(); return null; }
    /** what it is set to make, or null */
    public Making recipe() { return want(items.getStackInSlot(ins)); }
    @Override protected boolean fuels(ItemStack s) { return want(s) != null; }
    @Override protected boolean feeds(int slot, ItemStack s) { Making r = want(items.getStackInSlot(ins)); return r != null && slot < r.in().size() && r.in().get(slot).ingredient().test(s); }
    @Override protected Status nothing() { return recipe() != null ? Status.NO_PARTS : Status.NO_RECIPE; }
    @Override protected Job find() {
        Making r = want(items.getStackInSlot(ins)); if (r == null) return null; int[] take = new int[ins];
        for (int k = 0; k < r.in().size(); k++) { if (!r.in().get(k).test(items.getStackInSlot(k))) return null; take[k] = r.in().get(k).count(); }
        return new Job(r, take, java.util.List.of(), java.util.List.of(r.result()), ItemStack.EMPTY, 0, net.neoforged.neoforge.fluids.FluidStack.EMPTY, 40);
    }
}
