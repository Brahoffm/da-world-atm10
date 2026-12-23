package com.daworld.starhold.line;

import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.items.ItemStackHandler;

/** Where a line meets a machine: which way things go there, what may pass, and the cards that say more. */
public final class Head {
    /** open: takes what the machine hands over by itself and brings it what others send; take: also pulls; give: only brings; off: neither */
    public enum Mode { OPEN, TAKE, GIVE, OFF }
    public enum Status { IDLE, WORKING, NO_ROOM, TOO_HOT, STOPPED, NO_LINK }
    public final PipeBE pipe; public final Direction side;
    public Mode mode = Mode.OPEN; public boolean items = true, fluids = true, power = true, deny, signal = true; public int priority, keep = 64; public Status status = Status.IDLE;
    public final ItemStackHandler cards = new ItemStackHandler(4) {
        @Override public boolean isItemValid(int k, ItemStack s) { return s.getItem() instanceof Card.CardItem c && (c.card == Card.SPEED || !has(c.card)); }
        @Override public int getSlotLimit(int k) { return 1; }
        @Override protected void onContentsChanged(int k) { changed(); }
    };
    public final ItemStackHandler filter = new ItemStackHandler(9) { @Override protected void onContentsChanged(int k) { changed(); } };
    // what is left of this second's share, for each kind of goods
    private double itemsLeft, fluidLeft; private long filled = -1; public int turn, rest; public long shown;
    Head(PipeBE p, Direction d) { pipe = p; side = d; }
    public void changed() { pipe.settings(); }

    public int count(Card c) { int n = 0; for (int k = 0; k < 4; k++) if (cards.getStackInSlot(k).getItem() instanceof Card.CardItem i && i.card == c) n++; return n; }
    public boolean has(Card c) { return count(c) > 0; }
    public int priority() { return has(Card.PRIORITY) ? priority : 0; }
    public int keep() { return has(Card.KEEP) ? keep : 0; }
    public int power() { return pipe.tier.power * (1 + count(Card.SPEED)); }
    private void refill() { long now = pipe.getLevel().getGameTime(); if (filled < 0) filled = now - 20; if (now == filled) return; int f = 1 + count(Card.SPEED); double i = pipe.tier.items * f, l = (double) pipe.tier.fluid * f, dt = Math.min(20, Math.max(0, now - filled)) / 20.0; itemsLeft = Math.min(i, itemsLeft + i * dt); fluidLeft = Math.min(l, fluidLeft + l * dt); filled = now; }
    public int itemsLeft() { refill(); return (int) (itemsLeft + 1e-6); }
    public int fluidLeft() { refill(); return (int) (fluidLeft + 1e-6); }
    public void usedItems(int n) { itemsLeft -= n; } public void usedFluid(int n) { fluidLeft -= n; }

    public boolean runs() { return mode != Mode.OFF && (!has(Card.REDSTONE) || pipe.getLevel().hasNeighborSignal(pipe.getBlockPos()) == signal); }
    /** may the machine's goods come in here, and may the line's go out? */
    public boolean in() { return (mode == Mode.OPEN || mode == Mode.TAKE) && runs(); }
    public boolean out() { return (mode == Mode.OPEN || mode == Mode.GIVE) && runs(); }
    public boolean passes(ItemStack s) { return items && (!has(Card.FILTER) || listed(s) != deny); }
    public boolean passes(FluidStack f) { return fluids && (!has(Card.FILTER) || listed(f) != deny); }
    private boolean listed(ItemStack s) { for (int k = 0; k < 9; k++) if (ItemStack.isSameItem(filter.getStackInSlot(k), s)) return true; return false; }
    /** a liquid is on the list when a bucket or drum of it is */
    private boolean listed(FluidStack f) { for (int k = 0; k < 9; k++) { ItemStack s = filter.getStackInSlot(k); if (!s.isEmpty() && FluidUtil.getFluidContained(s).filter(q -> FluidStack.isSameFluid(q, f)).isPresent()) return true; } return false; }

    public CompoundTag save(HolderLookup.Provider r) {
        CompoundTag t = new CompoundTag(); t.putByte("mode", (byte) mode.ordinal()); t.putByte("flags", (byte) flags()); t.putInt("priority", priority); t.putInt("keep", keep); t.put("cards", cards.serializeNBT(r)); t.put("filter", filter.serializeNBT(r)); return t;
    }
    public void load(HolderLookup.Provider r, CompoundTag t, boolean withCards) { mode = Mode.values()[Math.floorMod(t.getByte("mode"), 4)]; flags(t.getByte("flags")); priority = t.getInt("priority"); keep = Math.max(1, t.getInt("keep")); filter.deserializeNBT(r, t.getCompound("filter")); if (withCards) cards.deserializeNBT(r, t.getCompound("cards")); }
    public int flags() { return (items ? 1 : 0) | (fluids ? 2 : 0) | (power ? 4 : 0) | (deny ? 8 : 0) | (signal ? 16 : 0); }
    private void flags(int f) { items = (f & 1) > 0; fluids = (f & 2) > 0; power = (f & 4) > 0; deny = (f & 8) > 0; signal = (f & 16) > 0; }
}
