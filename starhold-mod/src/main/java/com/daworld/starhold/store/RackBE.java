package com.daworld.starhold.store;

import com.daworld.starhold.Reg;
import com.daworld.starhold.Tier;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

import java.util.*;

/** One place for one drum. Racks that touch act as one tank with many liquids, whichever of them a pipe is on. */
public class RackBE extends BlockEntity {
    public static final int MOST = 256; private static int version;
    public final DrumTank tank = new DrumTank(0, this::changed); private Tier drum; private List<RackBE> group = List.of(); private int seen = -1;
    public RackBE(BlockPos p, BlockState s) { super(Reg.RACK_BE.get(), p, s); }
    public Tier drum() { return drum; }
    private void changed() { setChanged(); if (level != null && !level.isClientSide) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS); }
    public boolean put(ItemStack s) { if (drum != null || !(s.getItem() instanceof DrumItem d)) return false; drum = d.tier; tank.setCapacity(d.tier.drum); tank.put(DrumItem.in(s), DrumItem.lock(s)); changed(); return true; }
    public ItemStack take() { if (drum == null) return ItemStack.EMPTY; ItemStack s = DrumItem.of(drum, tank); drum = null; tank.put(FluidStack.EMPTY, FluidStack.EMPTY); tank.setCapacity(0); changed(); return s; }
    public void upgrade(Tier t) { drum = t; tank.setCapacity(t.drum); changed(); }

    /** every rack that hangs together with this one */
    public List<RackBE> group() {
        if (level == null) return List.of(this); if (seen == version) return group;
        Set<BlockPos> been = new HashSet<>(); Deque<RackBE> todo = new ArrayDeque<>(); List<RackBE> all = new ArrayList<>(); todo.add(this); been.add(worldPosition);
        while (!todo.isEmpty() && all.size() < MOST) { RackBE r = todo.poll(); all.add(r); for (Direction d : Direction.values()) { BlockPos q = r.worldPosition.relative(d); if (been.add(q) && level.isLoaded(q) && level.getBlockEntity(q) instanceof RackBE n) todo.add(n); } }
        group = List.copyOf(all); seen = version; return group;
    }
    @Override public void onLoad() { super.onLoad(); version++; }
    @Override public void setRemoved() { super.setRemoved(); version++; }
    public final IFluidHandler all = new IFluidHandler() {
        private List<DrumTank> tanks() { List<DrumTank> l = new ArrayList<>(); for (RackBE r : group()) if (r.drum != null && !r.isRemoved()) l.add(r.tank); return l; }
        @Override public int getTanks() { return tanks().size(); }
        @Override public FluidStack getFluidInTank(int k) { var l = tanks(); return k < l.size() ? l.get(k).getFluid() : FluidStack.EMPTY; }
        @Override public int getTankCapacity(int k) { var l = tanks(); return k < l.size() ? l.get(k).getCapacity() : 0; }
        @Override public boolean isFluidValid(int k, FluidStack f) { var l = tanks(); return k < l.size() && l.get(k).isFluidValid(f); }
        /** first where it already is, then into drums kept for it, then into an empty one */
        @Override public int fill(FluidStack f, FluidAction a) {
            int left = f.getAmount(); var l = tanks(); if (f.isEmpty()) return 0; boolean[] done = new boolean[l.size()];
            for (int turn = 0; turn < 3 && left > 0; turn++) for (int k = 0; k < l.size() && left > 0; k++) { DrumTank t = l.get(k); if (done[k] || !(turn == 0 ? !t.isEmpty() : turn == 1 ? !t.lock().isEmpty() : true)) continue; done[k] = true; left -= t.fill(f.copyWithAmount(left), a); }
            return f.getAmount() - left;
        }
        @Override public FluidStack drain(FluidStack f, FluidAction a) { int got = 0; for (DrumTank t : tanks()) if (got < f.getAmount() && FluidStack.isSameFluidSameComponents(t.getFluid(), f)) got += t.drain(f.getAmount() - got, a).getAmount(); return got == 0 ? FluidStack.EMPTY : f.copyWithAmount(got); }
        @Override public FluidStack drain(int n, FluidAction a) { for (DrumTank t : tanks()) if (!t.isEmpty()) return drain(t.getFluid().copyWithAmount(n), a); return FluidStack.EMPTY; }
    };
    @Override protected void saveAdditional(CompoundTag t, HolderLookup.Provider r) { super.saveAdditional(t, r); if (drum != null) { t.putString("drum", drum.name()); t.put("tank", tank.save(r)); } }
    @Override protected void loadAdditional(CompoundTag t, HolderLookup.Provider r) { super.loadAdditional(t, r); drum = null; for (Tier k : Tier.values()) if (k.name().equals(t.getString("drum"))) drum = k; tank.setCapacity(drum == null ? 0 : drum.drum); tank.load(r, t.getCompound("tank")); }
    @Override public CompoundTag getUpdateTag(HolderLookup.Provider r) { return saveWithoutMetadata(r); }
    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
}
