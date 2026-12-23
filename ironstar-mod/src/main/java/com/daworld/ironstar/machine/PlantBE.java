package com.daworld.ironstar.machine;

import com.daworld.ironstar.Reg;
import com.daworld.ironstar.Reg3;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

import java.util.ArrayList;
import java.util.List;

/** The works that turn things into other things: Gas Separator, Field Still, Duskium Separator, Arc Kiln, Melt Forge and Rod Assembler. */
public class PlantBE extends WorksBE {
    /** three inputs, the filter or the pinch, four results */
    public static final int SPECIAL = 3, OUT = 4, SLOTS = 8, ROOM = 32_000, BULK = 8;
    private record Job(Object key, int[] take, int[] tank, int[] sips, List<ItemStack> gives, ItemStack extra, float chance, List<FluidStack> pours, int time, int times, boolean made) { }
    public final ItemStackHandler items = new ItemStackHandler(SLOTS) {
        @Override protected void onContentsChanged(int s) { dirty = true; setChanged(); }
        @Override public boolean isItemValid(int s, ItemStack st) {
            if (s == SPECIAL) return works.special && (works == Works.ARC_KILN ? pinch(st) != null : st.is(Reg.FILTER.get())); if (s >= works.ins) return false;
            for (int k = 0; k < works.ins; k++) if (k != s && ItemStack.isSameItemSameComponents(getStackInSlot(k), st)) return false; return true;
        }
        @Override public int getSlotLimit(int s) { return s == SPECIAL && works != Works.ARC_KILN ? 1 : super.getSlotLimit(s); }
    };
    /** three to fill, two that it fills */
    public final FluidTank[] tanks = new FluidTank[5];
    private Job job; private boolean dirty = true, full, fresh; private int progress;
    public PlantBE(BlockPos p, BlockState s) { super(Reg3.PLANT_BE.get(), p, s, 400_000, 8_000, 0); for (int k = 0; k < 5; k++) tanks[k] = tank(ROOM, k < 3 ? this::drinks : f -> true); }
    @Override protected void changed() { dirty = true; }
    private boolean drinks(FluidStack f) { if (level != null) for (Making.Kind k : works.kinds) for (var r : Making.all(level, k)) for (var q : r.value().liquids()) if (q.ingredient().test(f)) return true; return false; }

    /** what a pinch of something does to a batch in the Arc Kiln: how fast, how much power, how much more metal */
    private static float[] pinch(ItemStack s) { return s.is(Reg.HUM_DUST.get()) ? new float[]{1, 1, .1f} : s.is(Reg3.LITHOLITE.get()) ? new float[]{2, 2.4f, 0} : s.is(Reg3.HUSK.get()) ? new float[]{.7f, .35f, 0} : null; }
    private float[] pinch() { float[] f = works == Works.ARC_KILN ? pinch(items.getStackInSlot(SPECIAL)) : null; return f == null ? new float[]{1, 1, 0} : f; }

    private Job find() {
        full = false; List<ItemStack> in = new ArrayList<>(); for (int k = 0; k < 3; k++) in.add(items.getStackInSlot(k)); List<FluidStack> wet = new ArrayList<>(); for (FluidTank t : tanks) wet.add(t.getFluid());
        Making.Input input = new Making.Input(in, wet);
        for (Making.Kind kind : works.kinds) for (RecipeHolder<Making> h : Making.all(level, kind)) {
            Making r = h.value(); int[] at = r.slots(input); if (at == null) continue; int times = works == Works.ARC_KILN ? BULK : 1; int[] take = new int[3], tank = new int[r.liquids().size()], sips = new int[tank.length];
            for (int k = 0; k < at.length; k++) { take[at[k]] = r.in().get(k).count(); times = Math.min(times, in.get(at[k]).getCount() / take[at[k]]); }
            for (int k = 0; k < tank.length; k++) { var q = r.liquids().get(k); sips[k] = q.amount(); for (int t = 0; t < 5; t++) if (q.test(wet.get(t))) { tank[k] = t; times = Math.min(times, wet.get(t).getAmount() / sips[k]); break; } }
            List<FluidStack> pours = new ArrayList<>(); if (!r.pours().isEmpty()) pours.add(r.pours()); if (!r.also().isEmpty()) pours.add(r.also());
            for (; times > 0; times--) { Job j = new Job(h.id(), take, tank, sips, r.result().isEmpty() ? List.of() : List.of(r.result()), r.extra(), r.chance(), pours, r.time(), times, true); if (fits(j)) { full = false; return j; } } full = true;                     // no room for this one: maybe for the next
        }
        if (full) return null;
        return works == Works.ARC_KILN ? smelt(in) : null;
    }
    /** with no recipe of its own it smelts, up to three metals side by side */
    private Job smelt(List<ItemStack> in) {
        int[] take = new int[3]; List<ItemStack> gives = new ArrayList<>(); int time = 0; String key = "";
        for (int k = 0; k < 3; k++) { ItemStack s = in.get(k); if (s.isEmpty()) continue; var h = level.getRecipeManager().getRecipeFor(RecipeType.BLASTING, new SingleRecipeInput(s), level); if (h.isEmpty()) return null; ItemStack o = h.get().value().assemble(new SingleRecipeInput(s), level.registryAccess()); take[k] = Math.min(BULK, s.getCount()); gives.add(o.copyWithCount(o.getCount() * take[k])); time = Math.max(time, h.get().value().getCookingTime()); key += h.get().id() + ";"; }
        if (gives.isEmpty()) return null; Job j = new Job(key, take, new int[0], new int[0], gives, ItemStack.EMPTY, 0, List.of(), time, 1, false); if (fits(j)) return j; full = true; return null;
    }
    private boolean fits(Job j) {
        ItemStackHandler t = new ItemStackHandler(SLOTS); for (int k = OUT; k < SLOTS; k++) t.setStackInSlot(k, items.getStackInSlot(k).copy());
        for (ItemStack s : j.gives) if (store(t, s, s.getCount() * j.times) > 0) return false; if (!j.extra.isEmpty() && store(t, j.extra, j.extra.getCount() * j.times) > 0) return false;
        for (FluidStack f : j.pours) { FluidTank q = goes(f, j.pours.indexOf(f)); if (q == null || q.getSpace() < f.getAmount() * j.times) return false; } return true;
    }
    /** the tank a liquid that was made goes to: always the same one, so that it leaves by the same port */
    private FluidTank goes(FluidStack f, int k) { FluidTank a = tanks[3 + k], b = tanks[4 - k]; return a.isEmpty() || FluidStack.isSameFluidSameComponents(a.getFluid(), f) ? a : works.pours > 1 && FluidStack.isSameFluidSameComponents(b.getFluid(), f) ? b : null; }
    /** puts it with the results; returns what didn't fit */
    private static int store(ItemStackHandler to, ItemStack w, int left) {
        for (int pass = 0; pass < 2 && left > 0; pass++) for (int k = OUT; k < SLOTS && left > 0; k++) { ItemStack h = to.getStackInSlot(k); if (pass == 0 ? h.isEmpty() || !ItemStack.isSameItemSameComponents(h, w) : !h.isEmpty()) continue; int n = Math.min(left, w.getMaxStackSize() - h.getCount()); if (n > 0) { to.setStackInSlot(k, w.copyWithCount(h.getCount() + n)); left -= n; } }
        return left;
    }
    @Override protected HeatBE.Status work() {
        if (level.getGameTime() % 5 == 0) { hand("a", tanks[3]); hand("b", tanks[4]); }
        if (dirty || level.getGameTime() % 40 == 0) { Job was = job; job = find(); dirty = false; if (job == null && !full || job != null && !fresh && (was == null || !job.key.equals(was.key))) progress = 0; if (job != null) fresh = false; }
        if (job == null) { if (full) return HeatBE.Status.FULL; for (int k = 0; k < 3; k++) if (!items.getStackInSlot(k).isEmpty() || !tanks[k].isEmpty()) return HeatBE.Status.NO_RECIPE; return HeatBE.Status.IDLE; }
        ItemStack f = items.getStackInSlot(SPECIAL); if (works == Works.GAS_SEPARATOR && (f.isEmpty() || f.getDamageValue() >= f.getMaxDamage() - 1)) return HeatBE.Status.NO_FILTER;
        float[] with = pinch(); if (!cell.use(Math.round(works.watts * Upgrade.cost(ups) * with[1]))) return HeatBE.Status.NO_POWER;
        progress += Math.round(100 * Upgrade.speed(ups) * over() * with[0] * (works == Works.ARC_KILN || works == Works.MELT_FORGE ? 1 + .5f * Upgrade.HEAT.in(ups) : 1)); if (progress >= job.time * 100) { progress = 0; finish(job, with[2]); dirty = true; } return HeatBE.Status.WORKING;
    }
    private void finish(Job j, float extra) {
        for (int k = 0; k < 3; k++) if (j.take[k] > 0) { ItemStack left = items.getStackInSlot(k).getCraftingRemainingItem(); items.extractItem(k, j.take[k] * j.times, false); if (!left.isEmpty()) Block.popResource(level, worldPosition.above(), left.copyWithCount(j.take[k] * j.times)); }
        for (int k = 0; k < j.tank.length; k++) tanks[j.tank[k]].drain(j.sips[k] * j.times, IFluidHandler.FluidAction.EXECUTE);
        for (ItemStack s : j.gives) store(items, s, s.getCount() * j.times); if (!j.extra.isEmpty()) for (int k = 0; k < j.times; k++) if (level.random.nextFloat() < j.chance) store(items, j.extra, j.extra.getCount());
        // only on what is made here: more from plain smelting would let metal go round and round and grow
        if (j.made) for (ItemStack s : j.gives) { int n = Upgrade.more(ups, s.getCount() * j.times, extra, level.random); if (n > 0) store(items, s, n); }
        for (int k = 0; k < j.pours.size(); k++) { FluidStack f = j.pours.get(k); int n = f.getAmount() * j.times; goes(f, k).fill(f.copyWithAmount(n + Math.round(n * .1f * Upgrade.YIELD.in(ups))), IFluidHandler.FluidAction.EXECUTE); }
        ItemStack s = items.getStackInSlot(SPECIAL); if (works == Works.GAS_SEPARATOR) { s = s.copy(); s.setDamageValue(s.getDamageValue() + 1); items.setStackInSlot(SPECIAL, s); } else if (works == Works.ARC_KILN && !s.isEmpty()) items.extractItem(SPECIAL, 1, false);
    }
    @Override public float progress() { return job == null ? 0 : Math.min(1, progress / (job.time * 100f)); }
    @Override public int fill() { int n = 0, k = 0; for (FluidTank t : tanks) if (!t.isEmpty()) { n = Math.max(n, 100 * t.getFluidAmount() / ROOM); k++; } return k == 0 ? 0 : n; }

    private final IFluidHandler pipes = new IFluidHandler() {
        @Override public int getTanks() { return 5; }
        @Override public FluidStack getFluidInTank(int t) { return tanks[t].getFluid(); }
        @Override public int getTankCapacity(int t) { return ROOM; }
        @Override public boolean isFluidValid(int t, FluidStack f) { return t < works.wets && tanks[0].isFluidValid(f); }
        @Override public int fill(FluidStack f, FluidAction a) { for (int k = 0; k < works.wets; k++) if (FluidStack.isSameFluidSameComponents(tanks[k].getFluid(), f)) return tanks[k].fill(f, a); for (int k = 0; k < works.wets; k++) if (tanks[k].isEmpty()) return tanks[k].fill(f, a); return 0; }
        @Override public FluidStack drain(FluidStack f, FluidAction a) { for (int k = 3; k < 5; k++) if (FluidStack.isSameFluidSameComponents(tanks[k].getFluid(), f)) return tanks[k].drain(f, a); return FluidStack.EMPTY; }
        @Override public FluidStack drain(int n, FluidAction a) { for (int k = 3; k < 5; k++) if (!tanks[k].isEmpty()) return tanks[k].drain(n, a); return FluidStack.EMPTY; }
    };
    private final IItemHandler goods = new IItemHandler() {
        @Override public int getSlots() { return SLOTS; }
        @Override public ItemStack getStackInSlot(int s) { return items.getStackInSlot(s); }
        @Override public ItemStack insertItem(int s, ItemStack st, boolean sim) { return s < OUT ? items.insertItem(s, st, sim) : st; }
        @Override public ItemStack extractItem(int s, int n, boolean sim) { return s >= OUT ? items.extractItem(s, n, sim) : ItemStack.EMPTY; }
        @Override public int getSlotLimit(int s) { return items.getSlotLimit(s); }
        @Override public boolean isItemValid(int s, ItemStack st) { return s < OUT && items.isItemValid(s, st); }
    };
    @Override public IFluidHandler fluids(int cell) { return pipes; }
    @Override public IItemHandler goods(int cell) { return goods; }
    @Override public void dropAll() { super.dropAll(); drop(items); }
    @Override protected void saveAdditional(CompoundTag t, HolderLookup.Provider r) { super.saveAdditional(t, r); t.put("items", items.serializeNBT(r)); for (int k = 0; k < 5; k++) t.put("tank" + k, tanks[k].writeToNBT(r, new CompoundTag())); t.putInt("progress", progress); }
    @Override protected void loadAdditional(CompoundTag t, HolderLookup.Provider r) { super.loadAdditional(t, r); items.deserializeNBT(r, t.getCompound("items")); for (int k = 0; k < 5; k++) tanks[k].readFromNBT(r, t.getCompound("tank" + k)); progress = t.getInt("progress"); dirty = fresh = true; }
}
