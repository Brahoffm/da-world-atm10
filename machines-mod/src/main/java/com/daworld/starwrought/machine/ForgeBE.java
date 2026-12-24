package com.daworld.starwrought.machine;

import com.daworld.starwrought.Reg;
import com.daworld.starwrought.recipe.ForgeRecipe;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;

/** Star Forge: a 9 by 9 crafting table that works by itself once a pattern is complete. Pipes only top up places that already hold something, so they can't spoil a pattern. */
public class ForgeBE extends MultiBE {
    static final String[][] SHAPE = {
            {"FCNCF", "CLCLC", "LCLCL", "CLCLC", "FCLCF"}, {"P   P", " KKK ", " KKK ", " KKK ", "P   P"}, {"P   P", " ... ", " ... ", " ... ", "P   P"},
            {"X   X", " ... ", " ... ", " ... ", "X   X"}, {"     ", "     ", "  .  ", "     ", "     "}};
    public ForgeBE(BlockPos p, BlockState s) { super(Reg.FORGE_BE.get(), p, s, 81, 2, 200_000_000, 20_000_000); }
    @Override protected String[][] shape() { return SHAPE; }
    @Override protected MachineRelic relic() { return MachineRelic.FORGE; }
    /** from before there was a place for its relic: the runes move up by one */
    @Override protected void loadAdditional(net.minecraft.nbt.CompoundTag t, net.minecraft.core.HolderLookup.Provider r) {
        if (t.getCompound("items").getInt("Size") == 85) { t = t.copy(); for (var e : t.getCompound("items").getList("Items", 10)) { var s = (net.minecraft.nbt.CompoundTag) e; if (s.getInt("Slot") > 81) s.putInt("Slot", s.getInt("Slot") + 1); } }
        super.loadAdditional(t, r);
    }
    private ForgeRecipe now;
    public ForgeRecipe pattern() {
        List<ItemStack> l = new ArrayList<>(ins); boolean any = false;
        for (int k = 0; k < ins; k++) { l.add(in(k)); any |= !in(k).isEmpty(); }
        return any ? level.getRecipeManager().getRecipeFor(Reg.FORGING.get(), CraftingInput.of(9, 9, l), level).map(RecipeHolder::value).orElse(null) : null;
    }
    @Override protected boolean accepts(int slot, ItemStack s) { return true; }
    @Override protected boolean pipeable(int slot, ItemStack s) { return ItemStack.isSameItemSameComponents(in(slot), s); }
    @Override protected Status check() { ForgeRecipe r = pattern(); if (r != now) progress = 0; now = r; return r == null ? Status.IDLE : fits(r.result()) ? Status.WORKING : Status.FULL; }
    @Override protected int time() { return now == null ? 400 : now.time(); }
    @Override protected int power() { return now == null ? 10_000 : now.power(); }
    @Override public boolean takesFortune() { return false; }
    @Override protected void finish() {
        ForgeRecipe r = pattern();                                       // looked up again: the grid may have changed this tick
        if (r == null || !fits(r.result())) return;
        for (int k = 0; k < ins; k++) items.extractItem(k, 1, false);
        put(r.result().copy(), 0, outs);
    }
}
