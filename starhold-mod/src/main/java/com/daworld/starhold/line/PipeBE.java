package com.daworld.starhold.line;

import com.daworld.starhold.Reg;
import com.daworld.starhold.Tier;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

import java.util.*;

public class PipeBE extends BlockEntity {
    public final Tier tier; private final Head[] heads = new Head[6]; private final Side[] sides = new Side[6]; Line line;
    /** the docks this one is linked to; a link counts only while both ends have it and it is within reach */
    final Set<BlockPos> links = new LinkedHashSet<>();
    public final ItemStackHandler chip = new ItemStackHandler(1) { @Override public int getSlotLimit(int k) { return 1; } @Override public boolean isItemValid(int k, ItemStack s) { return s.getItem() instanceof ChipItem; } @Override protected void onContentsChanged(int k) { if (level != null && !level.isClientSide) { setChanged(); loosenAll(); } } };
    public PipeBE(BlockPos p, BlockState s) { super(Reg.PIPE_BE.get(), p, s); tier = ((PipeBlock) s.getBlock()).tier; }
    static PipeBE at(Level l, BlockPos p) { return l.isLoaded(p) && l.getBlockEntity(p) instanceof PipeBE b && !b.isRemoved() ? b : null; }
    public PipeBlock.End end(Direction d) { return getBlockState().getValue(PipeBlock.END.get(d)); }
    public Head head(Direction d) { int k = d.ordinal(); return heads[k] != null ? heads[k] : (heads[k] = new Head(this, d)); }
    public Line line() { return Line.of(this); }
    public int reach() { return chip.getStackInSlot(0).getItem() instanceof ChipItem c ? c.tier.flight : Tier.NO_CHIP; }
    /** the better chip of the two counts */
    public boolean reaches(PipeBE o) { long r = Math.max(reach(), o.reach()); return worldPosition.distSqr(o.worldPosition) <= (double) r * r; }
    public boolean linked(PipeBE o) { return links.contains(o.worldPosition) && o.links.contains(worldPosition); }
    public void link(PipeBE o, boolean on) { if (on) { links.add(o.worldPosition); o.links.add(worldPosition); } else { links.remove(o.worldPosition); o.links.remove(worldPosition); } for (PipeBE b : new PipeBE[]{this, o}) { b.loosen(); b.setChanged(); } }
    /** the docks one can fly to from here right now */
    List<PipeBE> next() { List<PipeBE> l = new ArrayList<>(); for (BlockPos p : links) { PipeBE q = at(level, p); if (q != null && q != this && linked(q) && reaches(q)) l.add(q); } return l; }
    void loosenAll() { loosen(); for (BlockPos p : links) { PipeBE q = at(level, p); if (q != null) q.loosen(); } }
    /** the dock is gone for good */
    void unlink() { for (BlockPos p : links) { PipeBE q = at(level, p); if (q != null) { q.links.remove(worldPosition); q.loosen(); q.setChanged(); } } links.clear(); }
    /** pipes came, went or were turned: whoever needs the line next puts it together anew */
    public void loosen() { if (line != null) line.dead = true; }
    void settings() { if (level == null || level.isClientSide) return; setChanged(); if (line != null) line.sort(); level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS); }
    @Override public void onLoad() { super.onLoad(); if (level != null && !level.isClientSide) loosenAll(); }
    @Override public void setRemoved() { super.setRemoved(); loosen(); }
    @Override public void setBlockState(BlockState s) { super.setBlockState(s); loosen(); }

    static void serverTick(Level l, BlockPos p, BlockState s, PipeBE b) {
        long t = l.getGameTime() + (p.hashCode() & 0xFF);
        for (Direction d : Direction.values()) {
            if (b.end(d) != PipeBlock.End.HEAD) continue; Head h = b.head(d); if (h.mode != Head.Mode.TAKE) { if (h.mode == Head.Mode.OFF) h.status = Head.Status.STOPPED; continue; } if (!h.runs()) { h.status = Head.Status.STOPPED; continue; }
            Line n = b.line(); boolean moved = h.power && n.pullPower(h); if (moved) h.status = Head.Status.WORKING; if (t % 5 != 0 || h.rest > 0 && --h.rest > 0) continue;
            h.status = moved ? Head.Status.WORKING : Head.Status.IDLE; boolean i = h.items && n.pullItems(h), f = h.fluids && n.pullFluids(h); if (i || f) h.status = Head.Status.WORKING; h.rest = i || f ? 0 : 4; if (n.from(h).isEmpty()) h.status = Head.Status.NO_LINK;      // nothing to do: look again in a second
        }
    }

    // ---- what a machine finds when it pushes into the pipe by itself
    public Side side(Direction d) { int k = d.ordinal(); return sides[k] != null ? sides[k] : (sides[k] = new Side(d)); }
    public final class Side implements IItemHandler, IFluidHandler, IEnergyStorage {
        private final Direction d; Side(Direction d) { this.d = d; }
        private Head open() { if (level == null || level.isClientSide || end(d) != PipeBlock.End.HEAD) return null; Head h = head(d); return h.in() ? h : null; }
        @Override public int getSlots() { return 1; } @Override public ItemStack getStackInSlot(int k) { return ItemStack.EMPTY; } @Override public ItemStack extractItem(int k, int n, boolean sim) { return ItemStack.EMPTY; } @Override public int getSlotLimit(int k) { return 64; }
        @Override public boolean isItemValid(int k, ItemStack s) { return true; }
        @Override public ItemStack insertItem(int k, ItemStack s, boolean sim) {
            Head h = open(); if (h == null || s.isEmpty() || !h.passes(s)) return s; int n = Math.min(s.getCount(), h.itemsLeft()); if (n <= 0) return s;
            int went = n - line().send(h, s.copyWithCount(n), sim).getCount(); if (!sim && went > 0) h.usedItems(went); return went == 0 ? s : s.copyWithCount(s.getCount() - went);
        }
        @Override public int getTanks() { return 1; } @Override public FluidStack getFluidInTank(int k) { return FluidStack.EMPTY; } @Override public int getTankCapacity(int k) { return tier.fluid; } @Override public boolean isFluidValid(int k, FluidStack f) { return true; }
        @Override public FluidStack drain(FluidStack f, FluidAction a) { return FluidStack.EMPTY; } @Override public FluidStack drain(int n, FluidAction a) { return FluidStack.EMPTY; }
        @Override public int fill(FluidStack f, FluidAction a) { Head h = open(); if (h == null || f.isEmpty() || !h.passes(f) || Line.hot(h, f)) return 0; int n = Math.min(f.getAmount(), h.fluidLeft()); if (n <= 0) return 0; int went = line().send(h, f.copyWithAmount(n), a); if (a.execute()) h.usedFluid(went); return went; }
        @Override public int receiveEnergy(int n, boolean sim) { Head h = open(); return h == null || !h.power ? 0 : line().send(h, Math.min(n, h.power()), sim); }
        @Override public int extractEnergy(int n, boolean sim) { return 0; } @Override public int getEnergyStored() { return 0; } @Override public int getMaxEnergyStored() { return tier.power; } @Override public boolean canExtract() { return false; } @Override public boolean canReceive() { return true; }
    }

    /** the cards fall out with the pipe */
    void drop() { Block.popResource(level, worldPosition, chip.getStackInSlot(0)); for (Head h : heads) if (h != null) for (int k = 0; k < 4; k++) Block.popResource(level, worldPosition, h.cards.getStackInSlot(k)); }
    @Override protected void saveAdditional(CompoundTag t, HolderLookup.Provider r) { super.saveAdditional(t, r); t.putLongArray("links", links.stream().mapToLong(BlockPos::asLong).toArray()); t.put("chip", chip.serializeNBT(r)); for (Head h : heads) if (h != null) t.put(h.side.getName(), h.save(r)); }
    @Override protected void loadAdditional(CompoundTag t, HolderLookup.Provider r) { super.loadAdditional(t, r); links.clear(); for (long p : t.getLongArray("links")) links.add(BlockPos.of(p)); if (t.contains("chip")) chip.deserializeNBT(r, t.getCompound("chip")); for (Direction d : Direction.values()) if (t.contains(d.getName())) head(d).load(r, t.getCompound(d.getName()), true); }
    @Override public CompoundTag getUpdateTag(HolderLookup.Provider r) { CompoundTag t = new CompoundTag(); for (Head h : heads) if (h != null) { CompoundTag q = new CompoundTag(); q.putByte("mode", (byte) h.mode.ordinal()); t.put(h.side.getName(), q); } return t; }
    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
    @Override public void handleUpdateTag(CompoundTag t, HolderLookup.Provider r) { for (Direction d : Direction.values()) if (t.contains(d.getName())) head(d).mode = Head.Mode.values()[t.getCompound(d.getName()).getByte("mode") & 3]; if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL_IMMEDIATE); }
    @Override public void onDataPacket(net.minecraft.network.Connection c, ClientboundBlockEntityDataPacket p, HolderLookup.Provider r) { handleUpdateTag(p.getTag(), r); }
}
