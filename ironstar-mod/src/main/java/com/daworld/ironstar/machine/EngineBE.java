package com.daworld.ironstar.machine;

import com.daworld.ironstar.Reg;
import com.daworld.ironstar.Reg3;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

import java.util.ArrayList;
import java.util.List;

/** The Gas Turbine and the Melt Generator. Both need ten seconds to get going. */
public class EngineBE extends WorksBE {
    public static final int ROOM = 32_000;
    public final FluidTank tank = tank(ROOM, f -> burn(f, 0) != null);
    private float spool, owed; private int made;
    public EngineBE(BlockPos p, BlockState s) { super(Reg3.ENGINE_BE.get(), p, s, 4_000_000, 0, 20_000); }
    /** the heat level of a molten liquid: lava 4, Tarfire 6, Coremelt 8 */
    public static int heat(FluidStack f) { int t = f.getFluid().getFluidType().getTemperature(f); return f.is(net.minecraft.tags.FluidTags.LAVA) ? 4 : t >= 2900 ? 10 : t >= 2300 ? 8 : t >= 1700 ? 6 : t >= 1300 ? 4 : 0; }
    /** power a tick, and how much ten ticks of it use up; null when it doesn't burn here */
    public int[] burn(FluidStack f, int hotter) {
        if (works == Works.GAS_TURBINE) return f.is(com.daworld.ironstar.Reg7.FAULT_FUEL.still().get()) ? new int[]{6000, 20} : f.is(com.daworld.ironstar.Reg7.NEBULA.still().get()) ? new int[]{3000, 30} : f.is(Reg3.BOOSTED.still().get()) ? new int[]{1500, 20} : f.is(Reg3.RIG_FUEL.still().get()) ? new int[]{1000, 20} : f.is(Reg3.COMPRESSED.still().get()) ? new int[]{1200, 30} : f.is(Reg.Tags.GAS) ? new int[]{500, 30} : null;
        int h = heat(f); if (h == 0) return null; h += 2 * hotter; return new int[]{h <= 4 ? 200 : h == 6 ? 600 : h == 8 ? 1800 : 1800 + (h - 8) * 600, 50};
    }
    @Override protected HeatBE.Status work() {
        push(20_000); int[] b = tank.isEmpty() ? null : burn(tank.getFluid(), Upgrade.HEAT.in(ups)); if (b == null) return stop(HeatBE.Status.NO_FUEL); if (cell.getEnergyStored() >= cell.getMaxEnergyStored()) return stop(HeatBE.Status.FULL);
        owed += b[1] / 10f * Upgrade.cost(ups) * Math.max(.2f, spool); int sip = (int) owed; if (sip > 0) { owed -= sip; tank.drain(sip, IFluidHandler.FluidAction.EXECUTE); }
        spool = Math.min(1, spool + .005f); made = Math.round(b[0] * Upgrade.speed(ups) * over() * spool); cell.make(made); return HeatBE.Status.WORKING;
    }
    private HeatBE.Status stop(HeatBE.Status s) { spool = Math.max(0, spool - .01f); made = 0; return s; }
    @Override public int makes() { return made; }
    @Override public int fill() { return 100 * tank.getFluidAmount() / ROOM; }
    @Override public int signal() { return (int) (15L * cell.getEnergyStored() / cell.getMaxEnergyStored()); }
    @Override public IFluidHandler fluids(int cell) { return tank; }
    @Override protected void saveAdditional(CompoundTag t, HolderLookup.Provider r) { super.saveAdditional(t, r); t.put("tank", tank.writeToNBT(r, new CompoundTag())); t.putFloat("spool", spool); }
    @Override protected void loadAdditional(CompoundTag t, HolderLookup.Provider r) { super.loadAdditional(t, r); tank.readFromNBT(r, t.getCompound("tank")); spool = t.getFloat("spool"); }
}
