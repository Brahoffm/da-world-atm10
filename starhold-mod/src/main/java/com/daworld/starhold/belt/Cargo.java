package com.daworld.starhold.belt;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

/** One thing lying on a belt: how far along it is, 0 to 1, and how far off the middle. */
public final class Cargo {
    private static int next; public final int id; public ItemStack stack; public float at, was, side, wasSide; long tick = -1;
    public Cargo(ItemStack s, float at, float side) { this(next++, s, at, side); }
    private Cargo(int id, ItemStack s, float at, float side) { this.id = id; stack = s; this.at = was = at; this.side = wasSide = side; }
    CompoundTag save(HolderLookup.Provider r) { CompoundTag t = new CompoundTag(); t.put("item", stack.save(r)); t.putFloat("at", at); t.putFloat("side", side); t.putInt("id", id); return t; }
    static Cargo load(HolderLookup.Provider r, CompoundTag t, boolean sent) { ItemStack s = ItemStack.parseOptional(r, t.getCompound("item")); return sent ? new Cargo(t.getInt("id"), s, t.getFloat("at"), t.getFloat("side")) : new Cargo(s, t.getFloat("at"), t.getFloat("side")); }
}
