package com.daworld.ironstar.machine;

import com.daworld.ironstar.Reg3;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.wrapper.InvWrapper;

/** the 27 slots of a Hover Crate */
public class CrateBE extends SmallBE implements MenuProvider {
    public final SimpleContainer items = new SimpleContainer(27) { @Override public void setChanged() { super.setChanged(); CrateBE.this.setChanged(); } @Override public boolean stillValid(Player p) { return level != null && level.getBlockEntity(worldPosition) == CrateBE.this && p.canInteractWithBlock(worldPosition, 4); } };
    public final InvWrapper piped = new InvWrapper(items);
    public CrateBE(BlockPos p, BlockState s) { super(Reg3.CRATE_BE.get(), p, s); }
    @Override public void gone() { Containers.dropContents(level, worldPosition, items); }
    @Override public int signal() { return AbstractContainerMenu.getRedstoneSignalFromContainer(items); }
    @Override public Component getDisplayName() { return getBlockState().getBlock().getName(); }
    @Override public AbstractContainerMenu createMenu(int id, Inventory inv, Player p) { return ChestMenu.threeRows(id, inv, items); }
    @Override protected void saveAdditional(CompoundTag t, HolderLookup.Provider r) { super.saveAdditional(t, r); var at = new CompoundTag(); net.minecraft.world.ContainerHelper.saveAllItems(at, items.getItems(), r); t.put("slots", at); }
    @Override protected void loadAdditional(CompoundTag t, HolderLookup.Provider r) { super.loadAdditional(t, r); items.getItems().replaceAll(s -> net.minecraft.world.item.ItemStack.EMPTY); net.minecraft.world.ContainerHelper.loadAllItems(t.getCompound("slots"), items.getItems(), r); }
    @Override public CompoundTag getUpdateTag(HolderLookup.Provider r) { return new CompoundTag(); }
}
