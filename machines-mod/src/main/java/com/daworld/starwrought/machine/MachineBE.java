package com.daworld.starwrought.machine;

import com.daworld.starwrought.Reg;
import com.daworld.starwrought.recipe.MakeRecipe;
import com.daworld.starwrought.recipe.RollRecipe;
import net.minecraft.core.BlockPos;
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
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.EnergyStorage;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

import java.util.List;
import java.util.Optional;

/**
 * The base every machine shares: input, output and rune slots, power (FE), progress, saving, automation on every side, and the window.
 * A machine says when it can work ({@link #check}), how long and how much power that takes, and what one finished cycle does ({@link #finish}).
 */
public abstract class MachineBE extends BlockEntity implements MenuProvider {
    public static final int DATA = 8 + PressBE.MORE;
    /** why a machine is or isn't working; shown in its window */
    public enum Status { WORKING, SLOW, IDLE, FULL, NO_POWER, NOT_BUILT, MIXED }

    /** energy that machines can also set and spend themselves; cables can only fill it, or on a generator only empty it */
    public final class Energy extends EnergyStorage {
        Energy(int cap, int in, int out) { super(cap, in, out); }
        @Override public int extractEnergy(int n, boolean sim) { int r = super.extractEnergy(n, sim); if (r > 0 && !sim) setChanged(); return r; }
        @Override public int receiveEnergy(int n, boolean sim) { int r = super.receiveEnergy(n, sim); if (r > 0 && !sim) setChanged(); return r; }
        public void set(int n) { energy = Math.max(0, Math.min(capacity, n)); }
        void add(int n) { set(energy + n); }
    }

    public final int ins, outs;
    public final Energy energy;
    protected int progress;                    // in quarter ticks: a powered machine makes 4 a tick
    protected Status status = Status.IDLE;
    protected Status ready = Status.IDLE;
    private boolean dirty = true;

    public final ItemStackHandler items;
    /** what pipes and hoppers see: they fill inputs and empty outputs, and never touch runes */
    public final IItemHandler automation = new IItemHandler() {
        @Override public int getSlots() { return ins + outs; }
        @Override public ItemStack getStackInSlot(int s) { return items.getStackInSlot(s); }
        @Override public ItemStack insertItem(int s, ItemStack st, boolean sim) { return s < ins && pipeable(s, st) ? items.insertItem(s, st, sim) : st; }
        @Override public ItemStack extractItem(int s, int n, boolean sim) { return s >= ins && s < ins + outs ? items.extractItem(s, n, sim) : ItemStack.EMPTY; }
        @Override public int getSlotLimit(int s) { return items.getSlotLimit(s); }
        @Override public boolean isItemValid(int s, ItemStack st) { return s < ins && pipeable(s, st) && items.isItemValid(s, st); }
    };
    public final ContainerData data = new ContainerData() {
        @Override public int get(int i) {
            return switch (i) { case 0 -> shownProgress(); case 1 -> shownEnergy() & 0xFFFF; case 2 -> shownEnergy() >>> 16; case 3 -> status.ordinal(); case 4 -> cost() & 0xFFFF; case 5 -> cost() >>> 16; case 6 -> extra() & 0xFFFF; case 7 -> extra() >>> 16; default -> more(i - 8); };
        }
        @Override public void set(int i, int v) { }
        @Override public int getCount() { return DATA; }
    };

    protected MachineBE(BlockEntityType<?> t, BlockPos p, BlockState s, int ins, int outs, int cap, int maxIn) {
        super(t, p, s);
        this.ins = ins; this.outs = outs; energy = new Energy(cap, maxIn, maxOut());
        items = new ItemStackHandler(ins + outs + runeSlots()) {
            @Override protected void onContentsChanged(int slot) { changed(slot); }
            @Override public boolean isItemValid(int slot, ItemStack st) { return slot < ins ? accepts(slot, st) : slot >= ins + outs && rune(st); }
            @Override public int getSlotLimit(int slot) { return slot >= ins + outs ? 1 : super.getSlotLimit(slot); }
        };
    }

    // ---- what each machine fills in
    protected abstract boolean accepts(int slot, ItemStack s);
    /** IDLE: nothing to do, FULL: no room for the results, WORKING: go */
    protected abstract Status check();
    /** ticks for one cycle with power, before runes */
    protected abstract int time();
    /** FE a tick, before runes */
    protected abstract int power();
    protected abstract void finish();
    /** after a finished cycle, with the ticks it would have taken without runes */
    protected void done(int ticks) { }
    protected boolean built() { return true; }
    protected boolean runsWithoutPower() { return false; }
    /** no Fortune in the kiln: more metal than went in would let players crush and smelt in circles */
    public boolean takesFortune() { return true; }
    protected void everyTick() { }
    /** three, or none for machines that runes do nothing for. Asked while the machine is being made, so it must be a plain number, as must {@link #maxOut} */
    public int runeSlots() { return 3; }
    /** FE a tick cables may take out; more than 0 only for machines that make or store power */
    protected int maxOut() { return 0; }
    /** false for slots that pipes and hoppers must leave alone, such as a filter */
    protected boolean pipeable(int slot, ItemStack s) { return true; }
    /** one more number for the window; each machine decides what it means */
    protected int extra() { return 0; }
    /** further numbers, 16 bits each, for a window that shows more than the rest */
    protected int more(int i) { return 0; }
    protected int shownProgress() { return (int) (progress * 1000L / Math.max(1, total())); }
    protected int shownEnergy() { return energy.getEnergyStored(); }
    /** what cables find on one face of the block */
    public net.neoforged.neoforge.energy.IEnergyStorage powerAt(net.minecraft.core.Direction d) { return port(d).power ? energy : null; }
    public int tier() { return getBlockState().getBlock() instanceof MachineBlock b ? b.tier : 1; }
    /** Port settings that make sense here, in the order a click steps through them */
    public Port nextPort(Port p, boolean back) { return p.next(back); }

    boolean rune(ItemStack s) { return s.is(Reg.SPEED.get()) || s.is(Reg.THRIFT.get()) || takesFortune() && s.is(Reg.FORTUNE.get()); }
    int runes(Item i) { int n = 0; for (int k = 0; k < runeSlots(); k++) if (items.getStackInSlot(ins + outs + k).is(i)) n++; return n; }
    public int total() { return Math.max(4, (int) (time() * 4 * Math.pow(0.65, runes(Reg.SPEED.get())))); }
    public int cost() { return Math.max(1, (int) (power() * Math.pow(1.6, runes(Reg.SPEED.get())) * Math.pow(0.7, runes(Reg.THRIFT.get())))); }
    public Status status() { return status; }

    private void changed(int slot) {
        dirty = true; setChanged();
        if (level != null && !level.isClientSide && slot < ins) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }
    public void refresh() { dirty = true; }

    private boolean hurried; private double worth;
    /** a Timeless Rune is near: what it works on this tick is finished this tick */
    public final void hurry() { hurried = true; }
    protected final boolean takeHurry() { boolean h = hurried; hurried = false; return h; }

    public void serverTick() {
        boolean fast = takeHurry();
        everyTick(); pushOut();
        if (!built()) { status = Status.NOT_BUILT; progress = 0; light(false); return; }
        if (dirty || level.getGameTime() % 40 == 0) { dirty = false; ready = check(); }
        if (ready != Status.WORKING) { status = ready; progress = 0; light(false); return; }
        int cost = cost();
        if (energy.getEnergyStored() >= cost) { energy.add(-cost); progress += 4; status = Status.WORKING; }
        else if (runsWithoutPower()) { progress += 1; status = Status.SLOW; }
        else { status = Status.NO_POWER; light(false); return; }
        setChanged(); light(true);
        if (fast) {                                    // work for its relic counts the real time that went by, as if it weren't hurried
            worth += time() * 4.0 / total(); progress = 0; finish(); int n = (int) worth; worth -= n; if (n > 0) done(n); dirty = true; return;
        }
        if (progress >= total()) { int worked = time(); progress = 0; finish(); done(worked); dirty = true; }
    }
    /** turned on at once, off only a moment later, so a machine waiting on its next item doesn't flicker */
    private int off;
    protected void light(boolean on) {
        off = on ? 0 : off + 1;
        BlockState s = getBlockState();
        if (s.getValue(MachineBlock.LIT) != on && (on || off > 10)) level.setBlock(worldPosition, s.setValue(MachineBlock.LIT, on), Block.UPDATE_ALL);
    }

    // ---- sides
    private final Port[] sides = new Port[6];
    { java.util.Arrays.fill(sides, Port.ANY); }
    public Port side(Port.Side s) { return sides[s.ordinal()]; }
    /** what passes through one face of the block; a multiblock only connects through its Rune Hatches */
    public Port port(net.minecraft.core.Direction d) { return this instanceof MultiBE ? Port.OFF : d == null ? Port.ANY : side(Port.Side.of(getBlockState().getValue(MachineBlock.FACING), d)); }
    public void setSide(Port.Side s, Port p) {
        if (sides[s.ordinal()] == p) return;
        sides[s.ordinal()] = p; setChanged();
        if (level == null || level.isClientSide) return;
        level.invalidateCapabilities(worldPosition); level.updateNeighborsAt(worldPosition, getBlockState().getBlock());
        level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }
    protected void pushOut() {
        if (this instanceof MultiBE || (level.getGameTime() + worldPosition.asLong()) % 10 != 0) return;
        for (net.minecraft.core.Direction d : net.minecraft.core.Direction.values()) if (port(d) == Port.OUTPUT) Port.push(this, level, worldPosition.relative(d), d);
    }

    // ---- helpers for the machines
    protected ItemStack in(int i) { return items.getStackInSlot(i); }
    /** puts a result away; what doesn't fit is returned */
    protected ItemStack put(ItemStack s, int from, int to) {
        for (int pass = 0; pass < 2 && !s.isEmpty(); pass++) for (int k = ins + from; k < ins + to && !s.isEmpty(); k++) {
            ItemStack have = items.getStackInSlot(k);
            if (pass == 0 ? have.isEmpty() || !ItemStack.isSameItemSameComponents(have, s) : !have.isEmpty()) continue;
            int n = Math.min(s.getCount(), s.getMaxStackSize() - have.getCount());
            if (n <= 0) continue;
            items.setStackInSlot(k, s.copyWithCount(have.getCount() + n)); s = s.copyWithCount(s.getCount() - n);
        }
        return s;
    }
    /** whether all of it would go into the result slots */
    protected boolean fits(ItemStack s) {
        int left = s.getCount();
        for (int k = ins; k < ins + outs && left > 0; k++) { ItemStack have = items.getStackInSlot(k); if (have.isEmpty() || ItemStack.isSameItemSameComponents(have, s)) left -= s.getMaxStackSize() - have.getCount(); }
        return left <= 0;
    }
    /** this dimension's recipe, or the one for everywhere else */
    protected Optional<RollRecipe> here(RollRecipe.Kind k) {
        RollRecipe any = null;
        for (RollRecipe r : recipes(k)) { if (r.dimension().isEmpty()) any = r; else if (r.dimension().get().equals(level.dimension().location())) return Optional.of(r); }
        return Optional.ofNullable(any);
    }
    protected List<MakeRecipe> makes(MakeRecipe.Kind k) { return level == null ? List.of() : level.getRecipeManager().getAllRecipesFor(Reg.MAKE.get(k).get()).stream().map(RecipeHolder::value).filter(MakeRecipe::possible).toList(); }
    protected boolean freeSlot() { for (int k = ins; k < ins + outs; k++) if (items.getStackInSlot(k).isEmpty()) return true; return false; }
    protected Optional<RollRecipe> recipe(RollRecipe.Kind k, ItemStack s) {
        return s.isEmpty() || level == null ? Optional.empty() : level.getRecipeManager().getRecipeFor(Reg.TYPE.get(k).get(), new SingleRecipeInput(s), level).map(RecipeHolder::value);
    }
    protected List<RollRecipe> recipes(RollRecipe.Kind k) { return level == null ? List.of() : level.getRecipeManager().getAllRecipesFor(Reg.TYPE.get(k).get()).stream().map(RecipeHolder::value).toList(); }
    /** each drop's own amount, with a 25% chance of a second helping per Fortune Rune */
    protected void give(RollRecipe.Drop d) {
        Item i = d.get().orElse(null);
        if (i == null) return;
        var r = level.random;
        for (int k = 0; k <= (r.nextFloat() < 0.25f * runes(Reg.FORTUNE.get()) ? 1 : 0); k++) put(new ItemStack(i, d.min() + r.nextInt(d.most() - d.min() + 1)), 0, outs);
    }

    public void dropAll() { for (int k = 0; k < items.getSlots(); k++) Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), items.getStackInSlot(k)); }
    public int signal() {
        float f = 0; int n = 0;
        for (int k = ins; k < ins + outs; k++) { ItemStack s = items.getStackInSlot(k); if (!s.isEmpty()) { f += (float) s.getCount() / s.getMaxStackSize(); n++; } }
        return n == 0 ? 0 : 1 + (int) (f / outs * 14);
    }

    // ---- saving, syncing, the window
    @Override protected void saveAdditional(CompoundTag t, HolderLookup.Provider r) { super.saveAdditional(t, r); t.put("items", items.serializeNBT(r)); t.putInt("energy", energy.getEnergyStored()); t.putInt("progress", progress); t.putIntArray("sides", java.util.Arrays.stream(sides).mapToInt(Enum::ordinal).toArray()); }
    @Override protected void loadAdditional(CompoundTag t, HolderLookup.Provider r) {
        super.loadAdditional(t, r);
        CompoundTag i = t.getCompound("items").copy(); i.putInt("Size", ins + outs + runeSlots());         // slots never shrink with old data
        items.deserializeNBT(r, i); energy.set(t.getInt("energy")); progress = t.getInt("progress"); dirty = true;
        int[] sd = t.getIntArray("sides"); for (int k = 0; k < 6; k++) sides[k] = k < sd.length ? Port.of(sd[k]) : Port.ANY;
    }
    @Override public CompoundTag getUpdateTag(HolderLookup.Provider r) { return saveWithoutMetadata(r); }
    @Override public Packet<ClientGamePacketListener> getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
    @Override public Component getDisplayName() { return getBlockState().getBlock().getName(); }
    @Override public AbstractContainerMenu createMenu(int id, Inventory inv, Player p) { return new MachineMenu(id, inv, this); }
    public boolean near(Player p) { return level != null && level.getBlockEntity(worldPosition) == this && p.canInteractWithBlock(worldPosition, 4); }
}
