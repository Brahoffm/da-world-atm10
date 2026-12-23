package com.daworld.starhold.store;

import com.daworld.starhold.Reg;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.SimpleFluidContent;

public class DrumBE extends BlockEntity {
    public final DrumTank tank;
    public DrumBE(BlockPos p, BlockState s) { super(Reg.DRUM_BE.get(), p, s); tank = new DrumTank(((DrumBlock) s.getBlock()).tier.drum, this::changed); }
    private void changed() { setChanged(); if (level != null && !level.isClientSide) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS); }
    @Override protected void saveAdditional(CompoundTag t, HolderLookup.Provider r) { super.saveAdditional(t, r); t.put("tank", tank.save(r)); }
    @Override protected void loadAdditional(CompoundTag t, HolderLookup.Provider r) { super.loadAdditional(t, r); tank.load(r, t.getCompound("tank")); }
    @Override public CompoundTag getUpdateTag(HolderLookup.Provider r) { return saveWithoutMetadata(r); }
    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
    // the liquid goes with the item
    @Override protected void collectImplicitComponents(DataComponentMap.Builder b) { super.collectImplicitComponents(b); if (!tank.isEmpty()) b.set(Reg.CONTENT.get(), SimpleFluidContent.copyOf(tank.getFluid())); if (!tank.lock().isEmpty()) b.set(Reg.LOCK.get(), SimpleFluidContent.copyOf(tank.lock())); }
    @Override protected void applyImplicitComponents(DataComponentInput in) { super.applyImplicitComponents(in); tank.put(in.getOrDefault(Reg.CONTENT.get(), SimpleFluidContent.EMPTY).copy(), in.getOrDefault(Reg.LOCK.get(), SimpleFluidContent.EMPTY).copy()); }
    @Override public void removeComponentsFromTag(CompoundTag t) { t.remove("tank"); }
}
