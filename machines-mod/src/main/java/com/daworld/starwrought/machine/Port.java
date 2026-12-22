package com.daworld.starwrought.machine;

import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/** What one side of a machine, or one Rune Hatch, lets through. */
public enum Port implements StringRepresentable {
    /** items in and out, and power; it never pushes by itself, or a hopper feeding the machine would get the results */
    ANY("any", 'E', 0xFF8A90A8, true, true, true),
    INPUT("input", 'I', 0xFF4AA8FF, true, false, false),
    /** also pushes results into whatever is next to it */
    OUTPUT("output", 'O', 0xFFFF9A3C, false, true, false),
    POWER("power", 'P', 0xFF5CE08A, false, false, true),
    OFF("off", '-', 0xFF3A3F58, false, false, false);

    public final String id; public final char letter; public final int color; public final boolean in, out, power;
    Port(String id, char letter, int color, boolean in, boolean out, boolean power) { this.id = id; this.letter = letter; this.color = color; this.in = in; this.out = out; this.power = power; }
    @Override public String getSerializedName() { return id; }
    public Port next(boolean back) { return values()[Math.floorMod(ordinal() + (back ? -1 : 1), values().length)]; }
    public static Port of(int i) { return i >= 0 && i < values().length ? values()[i] : ANY; }
    public MutableComponent label() { return Component.translatable("starwrought.port." + id).withColor(this == OFF ? 0x9AA0BC : color & 0xFFFFFF); }

    /** a machine's sides as someone standing in front of it sees them, so they turn with the machine */
    public enum Side {
        FRONT, BACK, LEFT, RIGHT, TOP, BOTTOM;
        public static Side of(Direction front, Direction d) {
            return d == Direction.UP ? TOP : d == Direction.DOWN ? BOTTOM : d == front ? FRONT : d == front.getOpposite() ? BACK : d == front.getClockWise() ? LEFT : RIGHT;
        }
        public Direction in(Direction front) {
            return switch (this) { case FRONT -> front; case BACK -> front.getOpposite(); case LEFT -> front.getClockWise(); case RIGHT -> front.getCounterClockWise(); case TOP -> Direction.UP; case BOTTOM -> Direction.DOWN; };
        }
    }

    /** the machine's slots as this port shows them; null when no items pass */
    public IItemHandler items(MachineBE m) {
        if (!in && !out) return null;
        if (in && out) return m.automation;
        IItemHandler a = m.automation;
        return new IItemHandler() {
            @Override public int getSlots() { return a.getSlots(); }
            @Override public ItemStack getStackInSlot(int s) { return a.getStackInSlot(s); }
            @Override public ItemStack insertItem(int s, ItemStack st, boolean sim) { return in ? a.insertItem(s, st, sim) : st; }
            @Override public ItemStack extractItem(int s, int n, boolean sim) { return out ? a.extractItem(s, n, sim) : ItemStack.EMPTY; }
            @Override public int getSlotLimit(int s) { return a.getSlotLimit(s); }
            @Override public boolean isItemValid(int s, ItemStack st) { return in && a.isItemValid(s, st); }
        };
    }
    /** hands power to the block at {@code to}, which lies {@code d} of the port */
    static void pushPower(net.neoforged.neoforge.energy.IEnergyStorage from, Level level, BlockPos to, Direction d) {
        int have = from.extractEnergy(Integer.MAX_VALUE, true);
        if (have <= 0 || !level.isLoaded(to)) return;
        var h = level.getCapability(Capabilities.EnergyStorage.BLOCK, to, d.getOpposite());
        if (h == null || !h.canReceive()) return;
        int took = h.receiveEnergy(have, false);
        if (took > 0) from.extractEnergy(took, false);
    }
    /** pushes finished items into the block at {@code to}, which lies {@code d} of the port */
    static void push(MachineBE m, Level level, BlockPos to, Direction d) {
        if (!level.isLoaded(to)) return;
        IItemHandler h = level.getCapability(Capabilities.ItemHandler.BLOCK, to, d.getOpposite());
        if (h == null) return;
        for (int k = m.ins; k < m.ins + m.outs; k++) {
            ItemStack s = m.items.getStackInSlot(k);
            if (s.isEmpty()) continue;
            ItemStack left = ItemHandlerHelper.insertItemStacked(h, s.copy(), false);
            if (left.getCount() != s.getCount()) m.items.setStackInSlot(k, left);
        }
    }
}
