package com.daworld.ironstar.machine;

import com.daworld.ironstar.Reg;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/** Burns anything a furnace burns, and Tar, Crude Oil or Natural Gas from its tank. Hands its power to whatever stands next to it, and charges a tool in its slot. */
public class GeneratorBE extends HeatBE {
    public static final int MAKES = 60, SIP = 50;
    public GeneratorBE(BlockPos p, BlockState s) { super(Reg.GENERATOR_BE.get(), p, s, 0, 1, 0, 8000, 1); }
    /** ticks that a millibucket burns */
    public static int burns(FluidStack f) { return f.is(Reg.Tags.CRUDE) ? 3 : f.is(Reg.Tags.GAS) ? 2 : f.is(Reg.Tags.TAR) ? 1 : 0; }
    @Override protected boolean drinks(FluidStack f) { return burns(f) > 0; }
    @Override protected boolean fuels(ItemStack st) { return st.getBurnTime(null) > 0; }
    @Override protected boolean feeds(int slot, ItemStack st) { return st.getCapability(Capabilities.EnergyStorage.ITEM) != null; }
    @Override public void serverTick() {
        boolean room = cell.getEnergyStored() < cell.getMaxEnergyStored();
        if (room && burn <= 0 && in.getFluidAmount() >= SIP) { speed = 1; burn = burnMax = burns(in.getFluid()) * SIP; in.drain(SIP, IFluidHandler.FluidAction.EXECUTE); }
        if (burn > 0 || room && light()) { burn--; cell.make(MAKES * speed); status = Status.WORKING; lit(true); setChanged(); } else rest(room ? Status.NO_FUEL : Status.FULL);
        IEnergyStorage tool = items.getStackInSlot(0).getCapability(Capabilities.EnergyStorage.ITEM); if (tool != null) give(tool, 500);
        // shared out evenly; the later ones get what the earlier ones didn't want, and each takes a turn at being first
        List<IEnergyStorage> next = new ArrayList<>(); int first = (int) (level.getGameTime() % 6);
        for (int k = 0; k < 6; k++) { Direction d = Direction.values()[(k + first) % 6]; IEnergyStorage to = level.getCapability(Capabilities.EnergyStorage.BLOCK, worldPosition.relative(d), d.getOpposite()); if (to != null && to.canReceive()) next.add(to); }
        for (int k = 0; k < next.size() && cell.getEnergyStored() > 0; k++) give(next.get(k), Math.max(1, Math.min(4000, cell.getEnergyStored() / (next.size() - k))));
    }
    private void give(IEnergyStorage to, int most) { int n = to.receiveEnergy(Math.min(most, cell.getEnergyStored()), false); if (n > 0) { cell.use(n); setChanged(); } }
    @Override public int signal() { return (int) Math.ceil(15.0 * cell.getEnergyStored() / cell.getMaxEnergyStored()); }
}
