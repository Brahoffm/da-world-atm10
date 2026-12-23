package com.daworld.ironstar.machine;

import com.daworld.ironstar.Reg4;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/** The Clash Generator: something molten on one side, Duskwater on the other. Every two steps on the heat ladder between them double the power. */
public class ClashBE extends WorksBE {
    public static final int ROOM = 32_000, SIP = 5, BASE = 3000;
    public final FluidTank hot = tank(ROOM, f -> EngineBE.heat(f) > 0), cold = tank(ROOM, f -> f.is(Reg4.DUSKWATER.still().get()));
    private float spool, owed; private int made;
    public ClashBE(BlockPos p, BlockState s) { super(Reg4.CLASH_BE.get(), p, s, 20_000_000, 0, 1_000_000); }
    /** Duskwater is six steps below nothing; lava makes 3,000, Tarfire 6,000 and Coremelt 12,000 */
    public static int power(int heat, int hotter) { return heat == 0 ? 0 : (int) Math.round(BASE * Math.pow(2, (heat + 6 + hotter * .5 - 10) / 2)); }
    @Override protected void rest() { spool = Math.max(0, spool - .01f); made = 0; push(1_000_000); }
    @Override protected HeatBE.Status work() {
        push(1_000_000); if (hot.getFluidAmount() < SIP || cold.getFluidAmount() < SIP) { rest(); return HeatBE.Status.NO_LIQUID; } if (cell.getEnergyStored() >= cell.getMaxEnergyStored()) { rest(); return HeatBE.Status.FULL; }
        owed += SIP * Math.min(2, Upgrade.cost(ups)) * Math.max(.2f, spool); int sip = Math.min((int) owed, Math.min(hot.getFluidAmount(), cold.getFluidAmount())); int p = power(EngineBE.heat(hot.getFluid()), Upgrade.HEAT.in(ups)); if (sip > 0) { owed -= sip; hot.drain(sip, IFluidHandler.FluidAction.EXECUTE); cold.drain(sip, IFluidHandler.FluidAction.EXECUTE); }
        spool = Math.min(1, spool + .005f); made = Math.round(p * Upgrade.speed(ups) * over() * spool); cell.make(made); return HeatBE.Status.WORKING;
    }
    @Override public int makes() { return made; }
    @Override public int fill() { return 100 * Math.min(hot.getFluidAmount(), cold.getFluidAmount()) / ROOM; }
    @Override public int signal() { return (int) (15L * cell.getEnergyStored() / cell.getMaxEnergyStored()); }
    private final IFluidHandler pipes = new IFluidHandler() {
        @Override public int getTanks() { return 2; }
        @Override public FluidStack getFluidInTank(int t) { return (t == 0 ? hot : cold).getFluid(); }
        @Override public int getTankCapacity(int t) { return ROOM; }
        @Override public boolean isFluidValid(int t, FluidStack f) { return (t == 0 ? hot : cold).isFluidValid(f); }
        @Override public int fill(FluidStack f, FluidAction a) { int n = hot.fill(f, a); return n > 0 ? n : cold.fill(f, a); }
        @Override public FluidStack drain(FluidStack f, FluidAction a) { return FluidStack.EMPTY; }
        @Override public FluidStack drain(int n, FluidAction a) { return FluidStack.EMPTY; }
    };
    @Override public IFluidHandler fluids(int cell) { return pipes; }
    @Override protected void saveAdditional(CompoundTag t, HolderLookup.Provider r) { super.saveAdditional(t, r); t.put("hot", hot.writeToNBT(r, new CompoundTag())); t.put("cold", cold.writeToNBT(r, new CompoundTag())); t.putFloat("spool", spool); }
    @Override protected void loadAdditional(CompoundTag t, HolderLookup.Provider r) { super.loadAdditional(t, r); hot.readFromNBT(r, t.getCompound("hot")); cold.readFromNBT(r, t.getCompound("cold")); spool = t.getFloat("spool"); }
}
