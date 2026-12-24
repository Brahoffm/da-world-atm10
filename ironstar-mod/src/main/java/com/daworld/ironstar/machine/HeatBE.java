package com.daworld.ironstar.machine;

import com.daworld.ironstar.Reg;
import com.daworld.ironstar.block.HeatBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

import java.util.List;

/**
 * What the machines share: slots (inputs, fuel, results), tanks, burning or power, recipes, saving, pipes and the window. Fuel and power are only used up while there is work.
 * A machine that burns fuel can run on power too, with a Heating Coil in place of the fuel. In a powered machine that slot takes a Capacitor (twice as fast) or, in the washer, a Filter.
 */
public abstract class HeatBE extends BlockEntity implements MenuProvider {
    public enum Status { WORKING, IDLE, NO_RECIPE, NO_FUEL, FULL, NOT_BUILT, NO_POWER, NO_FILTER, NO_LIQUID, NO_HEAD, PAUSED, RAISING, DRY, NO_PARTS, FROZEN, NO_RODS, READY, OPEN, VENTING, NO_WATER, NO_SAND }
    /** one cycle: how many to take from each input, what liquid to use, and what comes out */
    public record Job(Object key, int[] take, List<FluidStack> uses, List<ItemStack> gives, ItemStack extra, float chance, FluidStack pours, int time) { }

    public final int ins, outs;
    /** power used each tick; 0 burns fuel */
    public final int watts;
    public final Making.Kind[] kinds;
    public final ItemStackHandler items;
    /** two filled from outside, and one filled by the machine. A recipe may drink from any. A machine without tanks has them with no room */
    public final FluidTank in, in2, out;
    public final Cell cell = new Cell(40_000, 2_000, 0, this::setChanged);
    int burn, burnMax, progress, speed = 1;
    private Job job; private boolean dirty = true, fresh; private int off;
    protected Status status = Status.IDLE;

    protected HeatBE(BlockEntityType<?> t, BlockPos p, BlockState s, int watts, int ins, int outs, int tank, int tanks, Making.Kind... kinds) {
        super(t, p, s); this.watts = watts; this.kinds = kinds; this.ins = ins; this.outs = outs;
        items = new ItemStackHandler(ins + 1 + outs) {
            @Override protected void onContentsChanged(int slot) { dirty = true; setChanged(); }
            @Override public boolean isItemValid(int slot, ItemStack st) {
                if (slot == ins) return fuels(st);
                if (slot > ins) return false;
                for (int k = 0; k < ins; k++) if (k != slot && ItemStack.isSameItemSameComponents(getStackInSlot(k), st)) return false;     // one slot each, so that a pipe can't fill every slot with one thing
                return feeds(slot, st);
            }
            @Override public int getSlotLimit(int slot) { return slot == ins && watts > 0 ? 1 : super.getSlotLimit(slot); }
        };
        in = tank(tank); in.setValidator(this::drinks); in2 = tank(tanks > 1 ? tank : 0); in2.setValidator(this::drinks); out = tank(tank);
    }
    /** what the slot under the flame takes */
    protected boolean fuels(ItemStack st) { return watts > 0 ? st.is(Reg.CAPACITOR.get()) : st.getBurnTime(null) > 0 || st.is(Reg.COIL.get()); }
    protected boolean feeds(int slot, ItemStack st) { return true; }
    public boolean coil() { return watts == 0 && items.getStackInSlot(ins).is(Reg.COIL.get()); }
    private FluidTank tank(int cap) { return new FluidTank(cap) { @Override protected void onContentsChanged() { dirty = true; sync(); } }; }
    protected boolean drinks(FluidStack f) { if (level != null) for (Making.Kind k : kinds) for (var r : Making.all(level, k)) for (var q : r.value().liquids()) if (q.ingredient().test(f)) return true; return false; }
    /** the tank a liquid goes to: the one that has it already, or the first empty one */
    private FluidTank goes(FluidStack f) { return in2.getCapacity() > 0 && (FluidStack.isSameFluidSameComponents(in2.getFluid(), f) || !in.isEmpty() && !FluidStack.isSameFluidSameComponents(in.getFluid(), f)) ? in2 : in; }
    protected void sync() { setChanged(); if (level != null && !level.isClientSide) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS); }

    /** what pipes see: they fill the first tanks and empty the last */
    public final IFluidHandler pipes = new IFluidHandler() {
        @Override public int getTanks() { return 3; }
        @Override public FluidStack getFluidInTank(int t) { return (t == 0 ? in : t == 1 ? out : in2).getFluid(); }
        @Override public int getTankCapacity(int t) { return (t == 0 ? in : t == 1 ? out : in2).getCapacity(); }
        @Override public boolean isFluidValid(int t, FluidStack f) { return t != 1 && in.isFluidValid(f); }
        @Override public int fill(FluidStack f, FluidAction a) { return goes(f).fill(f, a); }
        @Override public FluidStack drain(FluidStack f, FluidAction a) { return out.drain(f, a); }
        @Override public FluidStack drain(int n, FluidAction a) { return out.drain(n, a); }
    };
    /** what a bucket in the hand sees: it can also take back what was poured in */
    public final IFluidHandler byHand = new IFluidHandler() {
        private FluidTank full() { return !out.isEmpty() ? out : in.isEmpty() ? in2 : in; }
        @Override public int getTanks() { return 3; }
        @Override public FluidStack getFluidInTank(int t) { return pipes.getFluidInTank(t); }
        @Override public int getTankCapacity(int t) { return pipes.getTankCapacity(t); }
        @Override public boolean isFluidValid(int t, FluidStack f) { return pipes.isFluidValid(t, f); }
        @Override public int fill(FluidStack f, FluidAction a) { return pipes.fill(f, a); }
        @Override public FluidStack drain(FluidStack f, FluidAction a) { return full().drain(f, a); }
        @Override public FluidStack drain(int n, FluidAction a) { return full().drain(n, a); }
    };

    /** like a furnace: ingredients from above, fuel from the sides, results below; a pipe that names no side gets it all */
    private final class Side implements IItemHandler {
        final Direction d; Side(Direction d) { this.d = d; }
        private boolean takes(int s) { return s < ins ? d == null || d == Direction.UP : s == ins && (d == null || d.getAxis().isHorizontal()); }
        @Override public int getSlots() { return items.getSlots(); }
        @Override public ItemStack getStackInSlot(int s) { return items.getStackInSlot(s); }
        @Override public ItemStack insertItem(int s, ItemStack st, boolean sim) { return takes(s) ? items.insertItem(s, st, sim) : st; }
        @Override public ItemStack extractItem(int s, int n, boolean sim) {
            boolean spent = s == ins && !fuels(items.getStackInSlot(s));                                    // the bucket a lava bucket leaves
            return (s > ins || spent) && (d == null || d == Direction.DOWN) ? items.extractItem(s, n, sim) : ItemStack.EMPTY;
        }
        @Override public int getSlotLimit(int s) { return items.getSlotLimit(s); }
        @Override public boolean isItemValid(int s, ItemStack st) { return takes(s) && items.isItemValid(s, st); }
    }
    private final Side[] sides = new Side[7];
    public IItemHandler piped(Direction d) { int k = d == null ? 6 : d.ordinal(); if (sides[k] == null) sides[k] = new Side(d); return sides[k]; }

    public final ContainerData data = new ContainerData() {
        @Override public int get(int i) { return switch (i) { case 0 -> job == null ? 0 : progress * 1000 / Math.max(1, job.time); case 1 -> burnMax == 0 ? 0 : burn * 1000 / burnMax; case 2 -> status.ordinal(); case 3 -> cell.getEnergyStored() & 0x7FFF; default -> cell.getEnergyStored() >> 15; }; }
        @Override public void set(int i, int v) { }
        @Override public int getCount() { return 5; }
    };

    // ---- work
    protected boolean built() { return true; }
    public Status status() { return status; }
    protected List<ItemStack> inputs() { List<ItemStack> l = new java.util.ArrayList<>(); for (int k = 0; k < ins; k++) l.add(items.getStackInSlot(k)); return l; }
    protected Job find() {
        Making.Input input = new Making.Input(inputs(), List.of(in.getFluid(), out.getFluid(), in2.getFluid()));
        for (Making.Kind kind : kinds) for (RecipeHolder<Making> h : Making.all(level, kind)) {
            Making r = h.value(); int[] at = r.slots(input); if (at == null) continue;
            int[] take = new int[ins]; for (int k = 0; k < at.length; k++) take[at[k]] = r.in().get(k).count();
            List<FluidStack> uses = r.liquids().stream().map(q -> (q.test(in.getFluid()) ? in : q.test(in2.getFluid()) ? in2 : out).getFluid().copyWithAmount(q.amount())).toList();
            return new Job(h.id(), take, uses, r.result().isEmpty() ? List.of() : List.of(r.result()), r.extra(), r.chance(), r.pours(), kind == Making.Kind.CRUSHER ? r.time() * 10 : r.time());
        }
        return null;
    }
    /** puts results away; false when they don't all fit. Try it on a copy first */
    private static boolean store(ItemStackHandler to, int from, List<ItemStack> what) {
        for (ItemStack w : what) {
            int left = w.getCount();
            for (int pass = 0; pass < 2 && left > 0; pass++) for (int k = from; k < to.getSlots() && left > 0; k++) {
                ItemStack h = to.getStackInSlot(k); if (pass == 0 ? h.isEmpty() || !ItemStack.isSameItemSameComponents(h, w) : !h.isEmpty()) continue;
                int n = Math.min(left, w.getMaxStackSize() - h.getCount()); if (n > 0) { to.setStackInSlot(k, w.copyWithCount(h.getCount() + n)); left -= n; }
            }
            if (left > 0) return false;
        }
        return true;
    }
    private boolean fits(Job j) {
        ItemStackHandler t = new ItemStackHandler(items.getSlots()); for (int k = 0; k < items.getSlots(); k++) t.setStackInSlot(k, items.getStackInSlot(k).copy());
        return store(t, ins + 1, j.extra.isEmpty() ? j.gives : java.util.stream.Stream.concat(j.gives.stream(), java.util.stream.Stream.of(j.extra)).toList()) && (j.pours.isEmpty() || out.fill(j.pours, IFluidHandler.FluidAction.SIMULATE) == j.pours.getAmount());
    }
    /** what to say when it can't make anything out of what is in it */
    protected Status nothing() { return Status.NO_RECIPE; }
    /** offered to a Timeless Rune, which finishes the work of what is near it. Starwrought makes the same capability by its name, so neither mod needs the other */
    public static final net.neoforged.neoforge.capabilities.BlockCapability<Runnable, Void> TIMELESS = net.neoforged.neoforge.capabilities.BlockCapability.createVoid(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("starwrought", "timeless"), Runnable.class);
    private boolean hurried; public final void hurry() { hurried = true; }
    public void serverTick() {
        boolean now = hurried; hurried = false;
        if (!built()) { rest(Status.NOT_BUILT); return; }
        if (dirty || level.getGameTime() % 40 == 0) {
            dirty = false; Job was = job; job = find();
            if (job == null || !fresh && (was == null || !job.key.equals(was.key))) progress = 0;     // after loading, carry on where it was
            fresh = false;
        }
        if (job == null) { rest(inputs().stream().allMatch(ItemStack::isEmpty) && in.isEmpty() ? Status.IDLE : nothing()); return; }
        if (!fits(job)) { rest(Status.FULL); return; }
        if (!ready()) return;
        if (watts > 0 || burn <= 0 && coil()) {
            boolean fast = items.getStackInSlot(ins).is(Reg.CAPACITOR.get()); int cost = watts == 0 ? 40 : fast ? watts * 5 / 2 : watts;
            if (!cell.use(cost)) { rest(Status.NO_POWER); return; } speed = fast ? 2 : 1;
        } else { if (burn <= 0 && !light()) { rest(Status.NO_FUEL); return; } burn--; }
        progress += now ? job.time : speed; status = Status.WORKING; lit(true); setChanged();
        if (progress >= job.time) { Job j = job; progress = 0; finish(j); dirty = true; }
    }
    /** anything else the machine needs; says so itself with rest() */
    protected boolean ready() { return true; }
    protected void finish(Job j) {
        for (int k = 0; k < ins; k++) if (j.take[k] > 0) {
            ItemStack left = items.getStackInSlot(k).getCraftingRemainingItem(); items.extractItem(k, j.take[k], false);
            if (!left.isEmpty()) { if (items.getStackInSlot(k).isEmpty()) items.setStackInSlot(k, left); else Block.popResource(level, worldPosition.above(), left); }
        }
        for (FluidStack u : j.uses) for (FluidTank t : new FluidTank[]{in, in2, out}) if (FluidStack.isSameFluidSameComponents(t.getFluid(), u) && t.getFluidAmount() >= u.getAmount()) { t.drain(u.getAmount(), IFluidHandler.FluidAction.EXECUTE); break; }
        store(items, ins + 1, j.gives); if (!j.extra.isEmpty() && level.random.nextFloat() < j.chance) store(items, ins + 1, List.of(j.extra)); if (!j.pours.isEmpty()) out.fill(j.pours.copy(), IFluidHandler.FluidAction.EXECUTE);
    }
    protected boolean light() {
        ItemStack f = items.getStackInSlot(ins); int n = f.getBurnTime(null); if (n <= 0) return false;
        ItemStack left = f.getCraftingRemainingItem(); burn = burnMax = n; speed = f.is(Reg.TARFIRE.bucket().get()) ? 2 : 1; items.extractItem(ins, 1, false);
        if (!left.isEmpty() && items.getStackInSlot(ins).isEmpty()) items.setStackInSlot(ins, left);
        return true;
    }
    protected void rest(Status s) { status = s; if (s != Status.NO_FUEL && s != Status.FULL && s != Status.NO_POWER && s != Status.NO_FILTER) progress = 0; lit(false); }
    /** on at once, off a moment later, so it doesn't flicker between two items */
    protected void lit(boolean on) {
        off = on ? 0 : off + 1; BlockState s = getBlockState();
        if (s.getValue(HeatBlock.LIT) != on && (on || off > 10)) level.setBlock(worldPosition, s.setValue(HeatBlock.LIT, on), Block.UPDATE_ALL);
    }
    public void dropAll() { for (int k = 0; k < items.getSlots(); k++) Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), items.getStackInSlot(k)); }
    public int signal() { float f = 0; for (int k = ins + 1; k < items.getSlots(); k++) { ItemStack s = items.getStackInSlot(k); if (!s.isEmpty()) f += (float) s.getCount() / s.getMaxStackSize(); } return f == 0 ? 0 : 1 + (int) (f / outs * 14); }

    // ---- saving and syncing
    @Override protected void saveAdditional(CompoundTag t, HolderLookup.Provider r) {
        super.saveAdditional(t, r); t.put("items", items.serializeNBT(r)); t.put("in", in.writeToNBT(r, new CompoundTag())); t.put("out", out.writeToNBT(r, new CompoundTag())); t.putInt("burn", burn); t.putInt("burnMax", burnMax); t.putInt("progress", progress); t.putInt("speed", speed); t.put("in2", in2.writeToNBT(r, new CompoundTag())); t.putInt("energy", cell.getEnergyStored());
    }
    @Override protected void loadAdditional(CompoundTag t, HolderLookup.Provider r) {
        super.loadAdditional(t, r); CompoundTag i = t.getCompound("items").copy(); i.putInt("Size", ins + 1 + outs); items.deserializeNBT(r, i);
        in.readFromNBT(r, t.getCompound("in")); out.readFromNBT(r, t.getCompound("out")); burn = t.getInt("burn"); burnMax = t.getInt("burnMax"); progress = t.getInt("progress"); speed = Math.max(1, t.getInt("speed")); in2.readFromNBT(r, t.getCompound("in2")); cell.set(t.getInt("energy")); dirty = true;
        fresh = true;
    }
    @Override public CompoundTag getUpdateTag(HolderLookup.Provider r) { return saveWithoutMetadata(r); }
    @Override public Packet<ClientGamePacketListener> getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
    @Override public Component getDisplayName() { return getBlockState().getBlock().getName(); }
    @Override public AbstractContainerMenu createMenu(int id, Inventory inv, Player p) { return new HeatMenu(id, inv, this); }
    public boolean near(Player p) { return level != null && level.getBlockEntity(worldPosition) == this && p.canInteractWithBlock(worldPosition, 4); }
}
