package com.daworld.ironstar.machine;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import com.daworld.ironstar.block.HeatBlock;

/** the inside of a stage 3 block that has no window of slots and fire: see {@link com.daworld.ironstar.block.SmallBlock} */
public abstract class SmallBE extends BlockEntity {
    protected SmallBE(BlockEntityType<?> t, BlockPos p, BlockState s) { super(t, p, s); }
    /** both sides */
    public void tick() { }
    /** a right click; true when it did something. Called on both sides */
    public boolean click(Player p, ItemStack held) { return false; }
    public void gone() { }
    public int signal() { return 0; }
    protected Direction facing() { return getBlockState().getValue(HeatBlock.FACING); }
    protected void lit(boolean on) { if (getBlockState().getValue(HeatBlock.LIT) != on) level.setBlock(worldPosition, getBlockState().setValue(HeatBlock.LIT, on), Block.UPDATE_ALL); }
    protected void sync() { setChanged(); if (level != null && !level.isClientSide) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS); }
    @Override public CompoundTag getUpdateTag(HolderLookup.Provider r) { return saveWithoutMetadata(r); }
    @Override public Packet<ClientGamePacketListener> getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
}
