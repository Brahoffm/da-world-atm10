package com.daworld.ironstar.machine;

import com.daworld.ironstar.Reg;
import com.daworld.ironstar.Reg3;
import com.daworld.ironstar.Reg4;
import com.daworld.ironstar.item.RodItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * The Cold Reactor in its three sizes. It gets colder as it runs, and gives more power the colder it is; at FREEZE it stops and has to be thawed.
 * The controller lets warmth in, gas or anything molten, whenever it is colder than the target. It never explodes.
 */
public class ReactorBE extends WorksBE {
    public static final int FREEZE = 1000, LEAST = 300, MOST = 950, DOSE = 5, ROOM = 32_000;
    /** rods along one side */
    public final int n;
    public final ItemStackHandler rods;
    public final FluidTank warm = tank(ROOM, f -> warmth(f) > 0), cold = tank(ROOM, f -> true);
    private float chill, owed, wear; private int target = 750, made; private float rate, water; private boolean frozen;
    public ReactorBE(BlockPos p, BlockState s) {
        super(Reg4.REACTOR_BE.get(), p, s, 50_000_000, 0, 1_000_000); n = works.wide - 2;
        rods = new ItemStackHandler(n * n) {
            @Override protected void onContentsChanged(int k) { setChanged(); }
            @Override public boolean isItemValid(int k, ItemStack st) { return RodItem.of(st) != null; }
            @Override public int getSlotLimit(int k) { return 1; }
        };
    }
    /** how much a millibucket warms: gas 1, compressed gas 2, lava 4, Tarfire 8, Coremelt 32 */
    public static int warmth(FluidStack f) { int h = EngineBE.heat(f); return h >= 8 ? 32 : h == 6 ? 8 : h == 4 ? 4 : f.is(Reg3.COMPRESSED.still().get()) ? 2 : f.is(Reg.Tags.GAS) || f.is(Reg3.LIFT_GAS.still().get()) ? 1 : 0; }
    /** share of its power at this cold: a quarter when warm, all of it at 600, a quarter more from 850 on */
    public static float share(float chill) { return chill < 600 ? .25f + .75f * chill / 600 : Math.min(1.25f, 1 + (chill - 600) / 1000); }
    public static RodItem.Kind[] kinds(IItemHandler h) { RodItem.Kind[] k = new RodItem.Kind[h.getSlots()]; for (int i = 0; i < k.length; i++) k[i] = RodItem.of(h.getStackInSlot(i)); return k; }
    /** a big one takes longer to change */
    private float mass() { return n * n * n * .6f; }
    public float chill() { return chill; }
    public void chill(float c) { chill = c; }
    public int target() { return target; }
    public void target(int t) { target = Math.clamp(t, LEAST, MOST); setChanged(); }
    @Override public boolean iced() { return frozen; }
    /** a Thermal Lance: it can start again, half warm */
    public void thaw() { frozen = false; chill = 400; sync(); }

    @Override protected void rest() { made = 0; rate = water = 0; push(1_000_000); if (!frozen) chill = Math.max(0, chill - .1f); }
    @Override protected HeatBE.Status work() {
        if (level.getGameTime() % 5 == 0) hand("b", cold); if (frozen) { rest(); return HeatBE.Status.FROZEN; }
        RodItem.Kind[] all = kinds(rods); boolean any = false; for (var k : all) any |= k != null; if (!any) { rest(); return HeatBE.Status.NO_RODS; } if (cell.getEnergyStored() >= cell.getMaxEnergyStored()) { rest(); return HeatBE.Status.FULL; }
        float power = 0, c = 0, w = 0, fast = Upgrade.speed(ups); boolean ring = RodItem.ringing(level.getGameTime());
        for (int k = 0; k < all.length; k++) if (all[k] != null) { var g = RodItem.at(all, n, k, ring); power += g.power(); c += g.cold(); w += g.water(); }
        made = Math.round(power * fast * share(chill)); cell.make(made); rate = c * fast; water = w * fast * (1 + .1f * Upgrade.YIELD.in(ups)); chill = Math.max(0, chill + rate / mass());
        owed += water; int sip = (int) owed; if (sip > 0) { owed -= sip; cold.fill(new FluidStack(Reg4.DUSKWATER.still().get(), sip), IFluidHandler.FluidAction.EXECUTE); }
        for (int k = 0; k < 20 && chill > target && warm.getFluidAmount() >= DOSE; k++) { chill = Math.max(0, chill - DOSE * warmth(warm.getFluid()) * (1 + .25f * Upgrade.HEAT.in(ups)) / mass()); warm.drain(DOSE, IFluidHandler.FluidAction.EXECUTE); }
        wear += fast * (float) Math.pow(.8, Upgrade.THRIFT.in(ups)); if (wear >= 20) { wear -= 20; age(); }
        if (chill >= FREEZE) freeze(); push(1_000_000); return frozen ? HeatBE.Status.FROZEN : HeatBE.Status.WORKING;
    }
    /** a second older */
    private void age() { for (int k = 0; k < rods.getSlots(); k++) { ItemStack s = rods.getStackInSlot(k); if (RodItem.of(s) == null) continue; s = s.copy(); s.setDamageValue(s.getDamageValue() + 1); rods.setStackInSlot(k, s.getDamageValue() >= s.getMaxDamage() ? new ItemStack(Reg4.SPENT.get()) : s); } }
    private void freeze() {
        chill = FREEZE; frozen = true; made = 0; sync(); level.playSound(null, worldPosition, SoundEvents.GLASS_BREAK, SoundSource.BLOCKS, 2, .4f); level.playSound(null, worldPosition, SoundEvents.PLAYER_HURT_FREEZE, SoundSource.BLOCKS, 2, .5f);
        BlockPos m = works.cell(worldPosition, facing(), works.wide / 2 + works.deep / 2 * works.wide).above(works.tall / 2); ((ServerLevel) level).sendParticles(ParticleTypes.SNOWFLAKE, m.getX() + .5, m.getY() + .5, m.getZ() + .5, 300, works.wide / 2.0, works.tall / 2.0, works.deep / 2.0, .05);
    }
    @Override public int makes() { return made; }
    @Override public float progress() { return chill / FREEZE; }
    @Override public int fill() { return 100 * warm.getFluidAmount() / ROOM; }
    /** a comparator reads the cold: 15 is frozen */
    @Override public int signal() { return (int) (15 * chill / FREEZE); }
    /** what only this window shows */
    public final ContainerData more = new ContainerData() {
        @Override public int get(int i) { return switch (i) { case 0 -> Math.round(chill); case 1 -> target; case 2 -> frozen ? 1 : 0; case 3 -> Math.round(rate * 100); default -> Math.round(water * 100); }; }
        @Override public void set(int i, int v) { }
        @Override public int getCount() { return 5; }
    };
    private final IFluidHandler pipes = new IFluidHandler() {
        @Override public int getTanks() { return 2; }
        @Override public FluidStack getFluidInTank(int t) { return (t == 0 ? warm : cold).getFluid(); }
        @Override public int getTankCapacity(int t) { return ROOM; }
        @Override public boolean isFluidValid(int t, FluidStack f) { return t == 0 && warm.isFluidValid(f); }
        @Override public int fill(FluidStack f, FluidAction a) { return warm.fill(f, a); }
        @Override public FluidStack drain(FluidStack f, FluidAction a) { return cold.drain(f, a); }
        @Override public FluidStack drain(int n, FluidAction a) { return cold.drain(n, a); }
    };
    /** pipes put rods where there is none, and only take spent ones out */
    private final IItemHandler goods = new IItemHandler() {
        @Override public int getSlots() { return rods.getSlots(); }
        @Override public ItemStack getStackInSlot(int k) { return rods.getStackInSlot(k); }
        @Override public ItemStack insertItem(int k, ItemStack st, boolean sim) { return rods.insertItem(k, st, sim); }
        @Override public ItemStack extractItem(int k, int c, boolean sim) { return rods.getStackInSlot(k).is(Reg4.SPENT.get()) ? rods.extractItem(k, c, sim) : ItemStack.EMPTY; }
        @Override public int getSlotLimit(int k) { return 1; }
        @Override public boolean isItemValid(int k, ItemStack st) { return rods.isItemValid(k, st); }
    };
    @Override public IFluidHandler fluids(int cell) { return pipes; }
    @Override public IItemHandler goods(int cell) { return goods; }
    @Override public void dropAll() { super.dropAll(); drop(rods); }
    @Override public AbstractContainerMenu createMenu(int id, Inventory inv, Player p) { return new ReactorMenu(id, inv, this); }
    @Override protected void saveAdditional(CompoundTag t, HolderLookup.Provider r) { super.saveAdditional(t, r); t.put("rods", rods.serializeNBT(r)); t.put("warm", warm.writeToNBT(r, new CompoundTag())); t.put("cold", cold.writeToNBT(r, new CompoundTag())); t.putFloat("cold_now", chill); t.putInt("target", target); t.putBoolean("frozen", frozen); }
    @Override protected void loadAdditional(CompoundTag t, HolderLookup.Provider r) { super.loadAdditional(t, r); rods.deserializeNBT(r, t.getCompound("rods")); warm.readFromNBT(r, t.getCompound("warm")); cold.readFromNBT(r, t.getCompound("cold")); chill = t.getFloat("cold_now"); target = t.contains("target") ? t.getInt("target") : 750; frozen = t.getBoolean("frozen"); }
}
