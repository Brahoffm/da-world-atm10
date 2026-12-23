package com.daworld.ironstar.machine;

import com.daworld.ironstar.Reg3;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

import java.util.*;

/** The Pipeline Pump: draws from what stands behind it, or from a pool behind or under it, and pushes it out at the front as fast as the pipe allows. */
public class PumpBE extends SmallBE {
    public static final int WATTS = 40, FLOW = 4000, REACH = 24;
    public final Cell cell = new Cell(40_000, 2_000, 0, this::setChanged); private int rest;
    public PumpBE(BlockPos p, BlockState s) { super(Reg3.PUMP_BE.get(), p, s); }
    @Override public void tick() {
        if (level.isClientSide) return; if (rest > 0) rest--; long t = level.getGameTime(); if (t % 5 != 0) return;
        boolean on = !level.hasNeighborSignal(worldPosition) && cell.getEnergyStored() >= WATTS * 5 && (carry() || rest == 0 && draw()); if (on) { cell.use(WATTS * 5); setChanged(); lit(true); } else if (rest == 0) lit(false);
    }
    private IFluidHandler front() { Direction d = facing(); return level.getCapability(Capabilities.FluidHandler.BLOCK, worldPosition.relative(d), d.getOpposite()); }
    private boolean carry() {
        Direction d = facing(); IFluidHandler from = level.getCapability(Capabilities.FluidHandler.BLOCK, worldPosition.relative(d.getOpposite()), d), to = front(); if (from == null || to == null) return false; boolean any = false;
        for (int k = 0; k < from.getTanks() && !any; k++) { FluidStack f = from.getFluidInTank(k); if (f.isEmpty()) continue;
            for (int left = FLOW * 5; left > 0; ) { FluidStack can = from.drain(f.copyWithAmount(Math.min(FLOW, left)), IFluidHandler.FluidAction.SIMULATE); int n = can.isEmpty() ? 0 : to.fill(can, IFluidHandler.FluidAction.SIMULATE); if (n <= 0) break; to.fill(from.drain(can.copyWithAmount(n), IFluidHandler.FluidAction.EXECUTE), IFluidHandler.FluidAction.EXECUTE); left -= n; any = true; } }
        return any;
    }
    /** one bucket from the far end of a pool. Water that refills itself is left standing */
    private boolean draw() {
        IFluidHandler to = front(); if (to == null) return false;
        for (Direction d : new Direction[]{facing().getOpposite(), Direction.DOWN}) {
            BlockPos s = worldPosition.relative(d); FluidState f = level.getFluidState(s); if (f.isEmpty() || !(level.getBlockState(s).getBlock() instanceof LiquidBlock)) continue;
            var kind = f.getType() instanceof net.minecraft.world.level.material.FlowingFluid w ? w.getSource() : f.getType(); FluidStack one = new FluidStack(kind, 1000); if (to.fill(one, IFluidHandler.FluidAction.SIMULATE) < 1000) continue;
            BlockPos far = null; ArrayDeque<BlockPos> todo = new ArrayDeque<>(List.of(s)); Set<BlockPos> seen = new HashSet<>(todo);
            while (!todo.isEmpty() && seen.size() < 2000) { BlockPos q = todo.poll(); if (level.getFluidState(q).isSource()) far = q; for (Direction e : Direction.values()) { BlockPos n = q.relative(e); if (n.closerThan(worldPosition, REACH) && level.isLoaded(n) && level.getBlockState(n).getBlock() instanceof LiquidBlock && kind.isSame(level.getFluidState(n).getType()) && seen.add(n)) todo.add(n); } }
            if (far == null) continue; if (kind != Fluids.WATER) level.setBlock(far, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL); to.fill(one, IFluidHandler.FluidAction.EXECUTE); rest = 10; level.playSound(null, worldPosition, SoundEvents.BUCKET_FILL, SoundSource.BLOCKS, .4f, .7f); return true;
        }
        return false;
    }
    @Override protected void saveAdditional(CompoundTag t, HolderLookup.Provider r) { super.saveAdditional(t, r); t.putInt("energy", cell.getEnergyStored()); }
    @Override protected void loadAdditional(CompoundTag t, HolderLookup.Provider r) { super.loadAdditional(t, r); cell.set(t.getInt("energy")); }
}
