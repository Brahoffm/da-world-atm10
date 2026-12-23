package com.daworld.ironstar.machine;

import com.daworld.ironstar.Reg3;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

/** The Depot: 216 slots and four big tanks. It empties what stands against its orange side and fills what stands against its green one. */
public class DepotBE extends WorksBE {
    public static final int PAGE = 54, PAGES = 4, ROOM = 128_000;
    public final ItemStackHandler items = new ItemStackHandler(PAGE * PAGES) { @Override protected void onContentsChanged(int s) { setChanged(); } };
    public final FluidTank[] tanks = new FluidTank[4]; private int turn;
    public DepotBE(BlockPos p, BlockState s) { super(Reg3.DEPOT_BE.get(), p, s, 0, 0, 0); for (int k = 0; k < 4; k++) tanks[k] = tank(ROOM, f -> !Reg3.hot(f)); }
    @Override protected HeatBE.Status work() {
        if (level.getGameTime() % 10 == 0) { turn++;
            each("load", (q, d, to) -> { if (d.getAxis().isVertical()) return; IItemHandler h = level.getCapability(Capabilities.ItemHandler.BLOCK, to, d.getOpposite()); if (h != null) move(h, items, 32); IFluidHandler f = level.getCapability(Capabilities.FluidHandler.BLOCK, to, d.getOpposite()); if (f != null) for (int k = 0; k < f.getTanks(); k++) { FluidStack w = f.getFluidInTank(k); if (w.isEmpty()) continue; w = f.drain(w.copyWithAmount(Math.min(8000, w.getAmount())), IFluidHandler.FluidAction.SIMULATE); int n = store.fill(w, IFluidHandler.FluidAction.SIMULATE); if (n > 0) { store.fill(f.drain(w.copyWithAmount(n), IFluidHandler.FluidAction.EXECUTE), IFluidHandler.FluidAction.EXECUTE); break; } } });
            each("unload", (q, d, to) -> { if (d.getAxis().isVertical()) return; IItemHandler h = level.getCapability(Capabilities.ItemHandler.BLOCK, to, d.getOpposite()); if (h != null) move(items, h, 32); IFluidHandler f = level.getCapability(Capabilities.FluidHandler.BLOCK, to, d.getOpposite()); if (f != null) for (int k = 0; k < 4; k++) { FluidTank t = tanks[(k + turn) % 4]; if (t.isEmpty()) continue; int n = f.fill(t.getFluid().copyWithAmount(Math.min(8000, t.getFluidAmount())), IFluidHandler.FluidAction.EXECUTE); if (n > 0) { t.drain(n, IFluidHandler.FluidAction.EXECUTE); break; } } });
        }
        return HeatBE.Status.WORKING;
    }
    /** the first thing the other side wants */
    private static void move(IItemHandler from, IItemHandler to, int most) {
        for (int k = 0; k < from.getSlots(); k++) { ItemStack s = from.extractItem(k, most, true); if (s.isEmpty()) continue; int n = s.getCount() - ItemHandlerHelper.insertItemStacked(to, s, true).getCount(); if (n > 0) { ItemHandlerHelper.insertItemStacked(to, from.extractItem(k, n, false), false); return; } }
    }
    private final IFluidHandler store = new IFluidHandler() {
        @Override public int getTanks() { return 4; }
        @Override public FluidStack getFluidInTank(int t) { return tanks[t].getFluid(); }
        @Override public int getTankCapacity(int t) { return ROOM; }
        @Override public boolean isFluidValid(int t, FluidStack f) { return tanks[t].isFluidValid(f); }
        @Override public int fill(FluidStack f, FluidAction a) { for (FluidTank t : tanks) if (FluidStack.isSameFluidSameComponents(t.getFluid(), f)) return t.fill(f, a); for (FluidTank t : tanks) if (t.isEmpty()) return t.fill(f, a); return 0; }
        @Override public FluidStack drain(FluidStack f, FluidAction a) { for (FluidTank t : tanks) if (FluidStack.isSameFluidSameComponents(t.getFluid(), f)) return t.drain(f, a); return FluidStack.EMPTY; }
        @Override public FluidStack drain(int n, FluidAction a) { for (FluidTank t : tanks) if (!t.isEmpty()) return t.drain(n, a); return FluidStack.EMPTY; }
    };
    @Override public IFluidHandler fluids(int cell) { return store; }
    @Override public IItemHandler goods(int cell) { return items; }
    @Override public int fill() { int n = 0; for (int k = 0; k < items.getSlots(); k++) if (!items.getStackInSlot(k).isEmpty()) n++; return n * 100 / items.getSlots(); }
    @Override public void dropAll() { super.dropAll(); drop(items); }
    @Override public AbstractContainerMenu createMenu(int id, Inventory inv, Player p) { return new DepotMenu(id, inv, this); }
    @Override protected void saveAdditional(CompoundTag t, HolderLookup.Provider r) { super.saveAdditional(t, r); t.put("items", items.serializeNBT(r)); for (int k = 0; k < 4; k++) t.put("tank" + k, tanks[k].writeToNBT(r, new CompoundTag())); }
    @Override protected void loadAdditional(CompoundTag t, HolderLookup.Provider r) { super.loadAdditional(t, r); if (t.contains("items")) items.deserializeNBT(r, t.getCompound("items")); for (int k = 0; k < 4; k++) tanks[k].readFromNBT(r, t.getCompound("tank" + k)); }
    /** the window sends the goods itself: they are too many for every change */
    @Override public CompoundTag getUpdateTag(HolderLookup.Provider r) { CompoundTag t = super.getUpdateTag(r); t.remove("items"); return t; }
}
