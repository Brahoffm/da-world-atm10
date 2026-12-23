package com.daworld.ironstar.machine;

import com.daworld.ironstar.Reg;
import com.daworld.ironstar.Reg3;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/** The Flare Stack: burns gas nobody needs, so that a pumpjack never has to stop for a full tank. */
public class FlareBE extends SmallBE {
    public static final int BURNS = 200, MAKES = 20;
    public final FluidTank tank = new FluidTank(8_000, f -> f.is(Reg.Tags.GAS) || f.is(Reg3.GASEOUS)) { @Override protected void onContentsChanged() { setChanged(); } };
    public final Cell cell = new Cell(20_000, 0, 1_000, this::setChanged); private int off;
    public FlareBE(BlockPos p, BlockState s) { super(Reg3.FLARE_BE.get(), p, s); }
    @Override public void tick() {
        if (level.isClientSide) return; int n = tank.drain(BURNS, IFluidHandler.FluidAction.EXECUTE).getAmount();
        if (n > 0) { cell.make(Math.max(1, MAKES * n / BURNS)); off = 20; } else if (off > 0) off--; lit(off > 0);
        for (Direction d : Direction.values()) { if (cell.getEnergyStored() == 0) break; var e = level.getCapability(Capabilities.EnergyStorage.BLOCK, worldPosition.relative(d), d.getOpposite()); if (e != null && e.canReceive()) cell.use(e.receiveEnergy(cell.getEnergyStored(), false)); }
    }
    @Override protected void saveAdditional(CompoundTag t, HolderLookup.Provider r) { super.saveAdditional(t, r); t.put("tank", tank.writeToNBT(r, new CompoundTag())); t.putInt("energy", cell.getEnergyStored()); }
    @Override protected void loadAdditional(CompoundTag t, HolderLookup.Provider r) { super.loadAdditional(t, r); tank.readFromNBT(r, t.getCompound("tank")); cell.set(t.getInt("energy")); }
}
