package com.daworld.ironstar.machine;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.ItemStackHandler;

import java.util.Locale;

/** What fits the four upgrade slots of a works, and the two of a rig. The same one can go in more than once. */
public enum Upgrade {
    SPEED, THRIFT, YIELD, REACH, HEAT, SILENT, OVERCLOCK, GENESIS;
    public String id() { return name().toLowerCase(Locale.ROOT) + "_upgrade"; }
    public static final class Card extends Item { public final Upgrade kind; public Card(Properties p, Upgrade k) { super(p); kind = k; } }
    public static ItemStackHandler slots(int n, Runnable changed) {
        return new ItemStackHandler(n) {
            @Override protected void onContentsChanged(int s) { changed.run(); }
            @Override public boolean isItemValid(int s, ItemStack st) { return st.getItem() instanceof Card c && (n > 2 || c.kind != OVERCLOCK); }
            @Override public int getSlotLimit(int s) { return 1; }
        };
    }
    /** a Genesis Upgrade counts as two each of the first four and as a Silent Upgrade, but only one of them in a machine does */
    public int in(ItemStackHandler h) { int n = 0; if (this == SPEED || this == THRIFT || this == YIELD || this == REACH || this == SILENT) for (int k = 0; k < h.getSlots(); k++) if (h.getStackInSlot(k).getItem() instanceof Card c && c.kind == GENESIS) { n = this == SILENT ? 1 : 2; break; } for (int k = 0; k < h.getSlots(); k++) if (h.getStackInSlot(k).getItem() instanceof Card c && c.kind == this) n++; return n; }
    /** how much faster, and how much power or fuel for each tick */
    public static float speed(ItemStackHandler h) { return 1 + .5f * SPEED.in(h); }
    public static float cost(ItemStackHandler h) { return (1 + .75f * SPEED.in(h) + OVERCLOCK.in(h)) * (float) Math.pow(.8, THRIFT.in(h)); }
    /** a tenth more for each Yield Upgrade; what isn't whole is a chance */
    public static int more(ItemStackHandler h, int n, float extra, net.minecraft.util.RandomSource r) { float f = n * (.1f * YIELD.in(h) + extra); int w = (int) f; return r.nextFloat() < f - w ? w + 1 : w; }
    /** monsters near by lose interest */
    public static void calm(net.minecraft.server.level.ServerLevel l, net.minecraft.core.BlockPos p) { for (var m : l.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(p).inflate(16), m -> m instanceof net.minecraft.world.entity.monster.Enemy && m.getTarget() instanceof net.minecraft.world.entity.player.Player)) { m.setTarget(null); m.getNavigation().stop(); } }
}
