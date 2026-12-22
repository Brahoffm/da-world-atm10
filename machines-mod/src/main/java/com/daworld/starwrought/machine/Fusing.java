package com.daworld.starwrought.machine;

import com.daworld.starwrought.recipe.MakeRecipe;
import net.minecraft.world.item.ItemStack;

/** Finding and taking what a fusing recipe needs from a machine's input slots, whatever order it lies in. */
final class Fusing {
    /** how many to take from each input slot for {@code times} of the recipe, or null when there isn't enough */
    static int[] plan(MachineBE m, MakeRecipe r, int times) {
        int[] take = new int[m.ins];
        for (MakeRecipe.Part p : r.in()) {
            int need = p.n() * times;
            for (int k = 0; k < m.ins && need > 0; k++) { ItemStack s = m.in(k); if (s.isEmpty() || !p.item().test(s)) continue; int n = Math.min(need, s.getCount() - take[k]); take[k] += n; need -= n; }
            if (need > 0) return null;
        }
        return take;
    }
    /** the recipe that uses the most kinds of what's there and has room for its result */
    static MakeRecipe find(MachineBE m, boolean room) {
        MakeRecipe best = null;
        for (MakeRecipe r : m.makes(MakeRecipe.Kind.FUSING)) if ((best == null || r.in().size() > best.in().size()) && plan(m, r, 1) != null && (!room || m.fits(r.out()))) best = r;
        return best;
    }
    static boolean make(MachineBE m, MakeRecipe r) {
        int[] take = plan(m, r, 1);
        if (take == null || !m.fits(r.out())) return false;
        for (int k = 0; k < take.length; k++) if (take[k] > 0) m.items.extractItem(k, take[k], false);
        m.put(r.out(), 0, m.outs); return true;
    }
    static boolean used(MachineBE m, ItemStack s) { return m.makes(MakeRecipe.Kind.FUSING).stream().anyMatch(r -> r.worth(s) > 0); }
    /** how many other input slots already hold this item */
    static int slots(MachineBE m, int but, ItemStack s) { int n = 0; for (int k = 0; k < m.ins; k++) if (k != but && m.in(k).is(s.getItem())) n++; return n; }
}
