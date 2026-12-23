package com.daworld.starhold.store;

import com.daworld.starhold.Reg;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class StandBE extends BlockEntity {
    private ItemStack item = ItemStack.EMPTY;
    public StandBE(BlockPos p, BlockState s) { super(Reg.STAND_BE.get(), p, s); }
    public ItemStack item() { return item; }
    public void set(ItemStack s) { item = s; setChanged(); if (level != null && !level.isClientSide) { BlockState b = getBlockState().setValue(StandBlock.FULL, !s.isEmpty()); level.setBlockAndUpdate(worldPosition, b); level.sendBlockUpdated(worldPosition, b, b, Block.UPDATE_CLIENTS); } }
    @Override protected void saveAdditional(CompoundTag t, HolderLookup.Provider r) { super.saveAdditional(t, r); if (!item.isEmpty()) t.put("item", item.save(r)); }
    @Override protected void loadAdditional(CompoundTag t, HolderLookup.Provider r) { super.loadAdditional(t, r); item = ItemStack.parseOptional(r, t.getCompound("item")); }
    @Override public CompoundTag getUpdateTag(HolderLookup.Provider r) { return saveWithoutMetadata(r); }
    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
}
