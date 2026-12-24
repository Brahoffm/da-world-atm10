package com.daworld.starwrought.machine;

import com.daworld.starwrought.Reg;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;

/** The Rune Hatch: pipes and cables on it reach the multiblock it's part of, as far as its port setting lets them. Set to Output it pushes finished items into a chest next to it. */
public class HatchBE extends BlockEntity {
    private BlockPos controller;
    public HatchBE(BlockPos p, BlockState s) { super(Reg.HATCH_BE.get(), p, s); }

    void link(BlockPos c) { if (java.util.Objects.equals(c, controller)) { if (level != null) level.invalidateCapabilities(worldPosition); return; } controller = c; setChanged(); if (level != null) level.invalidateCapabilities(worldPosition); }
    boolean linkedTo(BlockPos c) { return c.equals(controller); }
    public MultiBE machine() { return controller != null && level != null && level.isLoaded(controller) && level.getBlockEntity(controller) instanceof MultiBE m && m.built() ? m : null; }

    public Port port() { return getBlockState().getValue(HatchBlock.PORT); }
    public void setPort(Port p) { level.setBlock(worldPosition, getBlockState().setValue(HatchBlock.PORT, p), net.minecraft.world.level.block.Block.UPDATE_ALL); level.invalidateCapabilities(worldPosition); level.updateNeighborsAt(worldPosition, getBlockState().getBlock()); }
    public IItemHandler slots() { MultiBE m = machine(); return m == null ? null : port().items(m); }
    public net.neoforged.neoforge.energy.IEnergyStorage power() { MultiBE m = machine(); return m == null ? null : m.hatchPower(port()); }

    public net.neoforged.neoforge.fluids.capability.IFluidHandler liquid() { return machine() instanceof PressBE m && port().in ? m.liquid() : null; }

    void serverTick() {
        MultiBE m = machine();
        if (m == null) return;
        m.hatchTick(worldPosition, port());
        if (port() == Port.OUTPUT && (level.getGameTime() + worldPosition.asLong()) % 10 == 0) m.pushFrom(worldPosition);
    }
    @Override protected void saveAdditional(CompoundTag t, HolderLookup.Provider r) { super.saveAdditional(t, r); if (controller != null) t.putLong("controller", controller.asLong()); }
    @Override protected void loadAdditional(CompoundTag t, HolderLookup.Provider r) { super.loadAdditional(t, r); controller = t.contains("controller") ? BlockPos.of(t.getLong("controller")) : null; }
}
