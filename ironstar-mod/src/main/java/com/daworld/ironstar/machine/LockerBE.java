package com.daworld.ironstar.machine;

import com.daworld.ironstar.Reg4;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.wrapper.InvWrapper;

/** The Cold Locker: 54 slots, and plain food in it slowly grows back, one a minute for each stack, as long as one is left. */
public class LockerBE extends SmallBE implements MenuProvider {
    public static final int EVERY = 1200;
    public final SimpleContainer items = new SimpleContainer(54) { @Override public void setChanged() { super.setChanged(); LockerBE.this.setChanged(); } @Override public boolean stillValid(Player p) { return level != null && level.getBlockEntity(worldPosition) == LockerBE.this && p.canInteractWithBlock(worldPosition, 4); } };
    public final InvWrapper piped = new InvWrapper(items); private int age;
    public LockerBE(BlockPos p, BlockState s) { super(Reg4.LOCKER_BE.get(), p, s); }
    @Override public void tick() { if (!level.isClientSide && ++age >= EVERY) { age = 0; grow(); } }
    public static boolean grows(ItemStack s) { return s.is(Reg4.GROWS_BACK) && !s.is(net.neoforged.neoforge.common.Tags.Items.FOODS_GOLDEN) && s.getRarity() == Rarity.COMMON; }
    public void grow() { for (int k = 0; k < items.getContainerSize(); k++) { ItemStack s = items.getItem(k); if (!s.isEmpty() && s.getCount() < s.getMaxStackSize() && grows(s)) { s.grow(1); items.setChanged(); } } }
    @Override public void gone() { Containers.dropContents(level, worldPosition, items); }
    @Override public int signal() { return AbstractContainerMenu.getRedstoneSignalFromContainer(items); }
    @Override public Component getDisplayName() { return getBlockState().getBlock().getName(); }
    @Override public AbstractContainerMenu createMenu(int id, Inventory inv, Player p) { return ChestMenu.sixRows(id, inv, items); }
    @Override protected void saveAdditional(CompoundTag t, HolderLookup.Provider r) { super.saveAdditional(t, r); var at = new CompoundTag(); ContainerHelper.saveAllItems(at, items.getItems(), r); t.put("slots", at); t.putInt("age", age); }
    @Override protected void loadAdditional(CompoundTag t, HolderLookup.Provider r) { super.loadAdditional(t, r); items.getItems().replaceAll(s -> ItemStack.EMPTY); ContainerHelper.loadAllItems(t.getCompound("slots"), items.getItems(), r); age = t.getInt("age"); }
    @Override public CompoundTag getUpdateTag(HolderLookup.Provider r) { return new CompoundTag(); }
}
