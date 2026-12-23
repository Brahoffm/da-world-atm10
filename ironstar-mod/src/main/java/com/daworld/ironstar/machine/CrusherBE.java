package com.daworld.ironstar.machine;

import com.daworld.ironstar.Reg;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;



/** Put something in, turn the crank. Hoppers can feed it and empty it, but only a hand turns it. */
public class CrusherBE extends BlockEntity {
    public final ItemStackHandler items = new ItemStackHandler(2) {
        @Override protected void onContentsChanged(int s) { sync(); }
        @Override public boolean isItemValid(int s, ItemStack st) { return s == 0 && recipe(st) != null; }
    };
    public final IItemHandler automation = new IItemHandler() {
        @Override public int getSlots() { return 2; }
        @Override public ItemStack getStackInSlot(int s) { return items.getStackInSlot(s); }
        @Override public ItemStack insertItem(int s, ItemStack st, boolean sim) { return s == 0 ? items.insertItem(0, st, sim) : st; }
        @Override public ItemStack extractItem(int s, int n, boolean sim) { return s == 1 ? items.extractItem(1, n, sim) : ItemStack.EMPTY; }
        @Override public int getSlotLimit(int s) { return 64; }
        @Override public boolean isItemValid(int s, ItemStack st) { return items.isItemValid(s, st); }
    };
    public int turns;
    /** on the client: how far the crank is from where it should be */
    public float angle, was;

    public CrusherBE(BlockPos p, BlockState s) { super(Reg.CRUSHER_BE.get(), p, s); }
    private Making recipe(ItemStack s) {
        if (level == null || s.isEmpty()) return null;
        for (var h : Making.all(level, Making.Kind.CRUSHER)) if (h.value().in().get(0).ingredient().test(s)) return h.value();
        return null;
    }
    private void sync() { setChanged(); if (level != null && !level.isClientSide) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS); }

    /** anything it can crush goes in; whatever else is in the hand turns the crank only when the hand is empty */
    public boolean put(Player p, ItemStack held) {
        if (recipe(held) == null) return false;
        ItemStack left = items.insertItem(0, held.copy(), false); if (left.getCount() == held.getCount()) return false;
        if (!p.hasInfiniteMaterials()) held.setCount(left.getCount());
        level.playSound(null, worldPosition, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, .7f, .8f); return true;
    }
    public void take(Player p) { for (int k = 1; k >= 0; k--) { ItemStack s = items.getStackInSlot(k); if (s.isEmpty()) continue; items.setStackInSlot(k, ItemStack.EMPTY); if (k == 0) turns = 0; ItemHandlerHelper.giveItemToPlayer(p, s); return; } }
    public void crank(Player p) {
        ItemStack s = items.getStackInSlot(0); Making r = recipe(s);
        if (r == null) { take(p); return; }
        ItemStack out = r.result(), have = items.getStackInSlot(1);
        if (s.getCount() < r.in().get(0).count()) return;
        if (!have.isEmpty() && (!ItemStack.isSameItemSameComponents(have, out) || have.getCount() + out.getCount() > have.getMaxStackSize())) { ItemStack all = have.copy(); items.setStackInSlot(1, ItemStack.EMPTY); ItemHandlerHelper.giveItemToPlayer(p, all); have = ItemStack.EMPTY; }
        turns++; p.causeFoodExhaustion(.02f);
        level.playSound(null, worldPosition, SoundEvents.GRINDSTONE_USE, SoundSource.BLOCKS, .25f, .7f + level.random.nextFloat() * .2f);
        ((ServerLevel) level).sendParticles(new ItemParticleOption(ParticleTypes.ITEM, s.copyWithCount(1)), worldPosition.getX() + .5, worldPosition.getY() + .8, worldPosition.getZ() + .5, 4, .1, .05, .1, .03);
        if (turns < r.time()) { sync(); return; }
        turns = 0; items.setStackInSlot(1, out.copyWithCount(have.getCount() + out.getCount())); items.extractItem(0, r.in().get(0).count(), false);
        if (items.getStackInSlot(0).isEmpty()) take(p);                                                          // done: hand it over
    }
    public void dropAll() { for (int k = 0; k < 2; k++) Block.popResource(level, worldPosition, items.getStackInSlot(k)); }

    @Override protected void saveAdditional(CompoundTag t, HolderLookup.Provider r) { super.saveAdditional(t, r); t.put("items", items.serializeNBT(r)); t.putInt("turns", turns); }
    @Override protected void loadAdditional(CompoundTag t, HolderLookup.Provider r) { super.loadAdditional(t, r); items.deserializeNBT(r, t.getCompound("items")); turns = t.getInt("turns"); }
    @Override public CompoundTag getUpdateTag(HolderLookup.Provider r) { return saveWithoutMetadata(r); }
    @Override public Packet<ClientGamePacketListener> getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
}
