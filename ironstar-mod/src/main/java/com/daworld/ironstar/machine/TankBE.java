package com.daworld.ironstar.machine;

import com.daworld.ironstar.Reg;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

import java.util.*;

/** One block of a Fluid Tank. The lowest north-west block of a box, its head, holds everything; the others only know where it is. */
public class TankBE extends BlockEntity {
    public static final int EACH = 16_000, WIDE = 5, TALL = 8;
    /** from this block to the head */
    private BlockPos back = BlockPos.ZERO;
    /** the box, in blocks; only the head's counts */
    public int sx = 1, sy = 1, sz = 1;
    public final FluidTank tank = new FluidTank(EACH) { @Override protected void onContentsChanged() { sync(); } };
    public TankBE(BlockPos p, BlockState s) { super(Reg.TANK_BE.get(), p, s); tank.setValidator(f -> getBlockState().is(Reg.MELT_TANK.get()) || !com.daworld.ironstar.Reg3.hot(f)); }
    public TankBE head() { return !back.equals(BlockPos.ZERO) && level != null && level.isLoaded(worldPosition.subtract(back)) && level.getBlockEntity(worldPosition.subtract(back)) instanceof TankBE t ? t : this; }
    public boolean isHead() { return back.equals(BlockPos.ZERO); }
    private void sync() { setChanged(); if (level != null && !level.isClientSide) { level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS); level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock()); } }
    private List<TankBE> all() { List<TankBE> l = new ArrayList<>(); for (BlockPos q : BlockPos.betweenClosed(worldPosition, worldPosition.offset(sx - 1, sy - 1, sz - 1))) if (level.getBlockEntity(q) instanceof TankBE t) l.add(t); return l; }
    private void one() { back = BlockPos.ZERO; sx = sy = sz = 1; tank.setCapacity(EACH); }

    /** makes one tank of everything that touches this block, if that is a full box with one liquid in it */
    public static void join(Level l, BlockPos at) {
        if (!(l.getBlockEntity(at) instanceof TankBE)) return; ArrayDeque<BlockPos> todo = new ArrayDeque<>(List.of(at)); Set<BlockPos> seen = new HashSet<>(todo); int most = WIDE * WIDE * TALL;
        int x0 = at.getX(), y0 = at.getY(), z0 = at.getZ(), x1 = x0, y1 = y0, z1 = z0; FluidStack in = FluidStack.EMPTY; long sum = 0; Set<TankBE> heads = new HashSet<>();
        while (!todo.isEmpty()) {
            BlockPos p = todo.poll(); if (!l.isLoaded(p)) return; x0 = Math.min(x0, p.getX()); y0 = Math.min(y0, p.getY()); z0 = Math.min(z0, p.getZ()); x1 = Math.max(x1, p.getX()); y1 = Math.max(y1, p.getY()); z1 = Math.max(z1, p.getZ());
            if (!(l.getBlockEntity(p) instanceof TankBE t)) return;
            if (heads.add(t.head())) { FluidStack f = t.head().tank.getFluid(); if (!f.isEmpty()) { if (!in.isEmpty() && !FluidStack.isSameFluidSameComponents(in, f)) return; if (in.isEmpty()) in = f.copy(); sum += f.getAmount(); } }
            for (Direction d : Direction.values()) { BlockPos q = p.relative(d); if (l.getBlockState(q).is(l.getBlockState(at).getBlock()) && seen.add(q)) todo.add(q); } if (seen.size() > most) return;
        }
        int w = x1 - x0 + 1, h = y1 - y0 + 1, d = z1 - z0 + 1; if (w > WIDE || d > WIDE || h > TALL || seen.size() != w * h * d) return;
        BlockPos low = new BlockPos(x0, y0, z0); for (BlockPos p : seen) if (l.getBlockEntity(p) instanceof TankBE t) { t.tank.setFluid(FluidStack.EMPTY); t.one(); t.back = p.subtract(low); }
        TankBE head = (TankBE) l.getBlockEntity(low); head.sx = w; head.sy = h; head.sz = d; head.tank.setCapacity(EACH * seen.size()); if (sum > 0) head.tank.setFluid(in.copyWithAmount((int) sum)); for (BlockPos p : seen) if (l.getBlockEntity(p) instanceof TankBE t) t.sync();
        for (BlockPos p : seen) l.invalidateCapabilities(p);
    }
    /** this block is going: the others share what was inside, lowest first. What doesn't fit without this block is lost */
    public void leave() {
        TankBE h = head(); List<TankBE> all = h.all(); if (all.size() < 2) return; FluidStack f = h.tank.getFluid().copy(); h.tank.setFluid(FluidStack.EMPTY); all.sort(Comparator.comparingInt(t -> t.worldPosition.getY())); int left = f.getAmount();
        for (TankBE t : all) { t.one(); if (t != this && left > 0) { int n = Math.min(left, EACH); t.tank.setFluid(f.copyWithAmount(n)); left -= n; } t.sync(); level.invalidateCapabilities(t.worldPosition); }
    }
    @Override protected void saveAdditional(CompoundTag t, HolderLookup.Provider r) { super.saveAdditional(t, r); t.put("tank", tank.writeToNBT(r, new CompoundTag())); t.putLong("back", back.asLong()); t.putIntArray("size", new int[]{sx, sy, sz}); }
    @Override protected void loadAdditional(CompoundTag t, HolderLookup.Provider r) {
        super.loadAdditional(t, r); back = BlockPos.of(t.getLong("back")); int[] s = t.getIntArray("size"); if (s.length == 3) { sx = s[0]; sy = s[1]; sz = s[2]; } tank.setCapacity(EACH * sx * sy * sz); tank.readFromNBT(r, t.getCompound("tank"));
    }
    @Override public CompoundTag getUpdateTag(HolderLookup.Provider r) { return saveWithoutMetadata(r); }
    @Override public Packet<ClientGamePacketListener> getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
    public IFluidHandler piped() { return new IFluidHandler() {
        @Override public int getTanks() { return 1; }
        @Override public FluidStack getFluidInTank(int t) { return head().tank.getFluid(); }
        @Override public int getTankCapacity(int t) { return head().tank.getCapacity(); }
        @Override public boolean isFluidValid(int t, FluidStack f) { return true; }
        @Override public int fill(FluidStack f, FluidAction a) { return head().tank.fill(f, a); }
        @Override public FluidStack drain(FluidStack f, FluidAction a) { return head().tank.drain(f, a); }
        @Override public FluidStack drain(int n, FluidAction a) { return head().tank.drain(n, a); }
    }; }
}
