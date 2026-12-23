package com.daworld.starhold.belt;

import com.daworld.starhold.Reg;
import net.minecraft.core.*;
import net.minecraft.nbt.*;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

import java.util.*;

/**
 * Carries what lies on it. Both sides move it the same way, so the server only has to speak up when something is put on or taken off, and now and then to set the client right.
 * At an end with nothing behind it goods wait; they never fall off.
 */
public class BeltBE extends BlockEntity {
    public static final float GAP = .2f; public static final int ROOM = 5;
    /** the one furthest along comes first */
    public final List<Cargo> load = new ArrayList<>(); public boolean stopped; private int turn, rest; private long moved = -1; private final IItemHandler[] sides = new IItemHandler[7];
    /** a sorter's lists: five for the left, five for ahead, five for the right */
    public final ItemStackHandler lists = new ItemStackHandler(15) { @Override protected void onContentsChanged(int k) { setChanged(); } };
    public BeltBE(BlockPos p, BlockState s) { super(Reg.BELT_BE.get(), p, s); }
    public BeltBlock block() { return (BeltBlock) getBlockState().getBlock(); }
    public Direction facing() { return getBlockState().getValue(BeltBlock.FACING); }
    public BeltBlock.Slope slope() { return getBlockState().getValue(BeltBlock.SLOPE); }

    static void tick(Level l, BlockPos p, BlockState s, BeltBE b) {
        if (b.load.isEmpty()) return; long now = l.getGameTime(); float step = b.block().tier.speed / 20; if (b.rest > 0) b.rest--; b.moved = now;
        for (int k = 0; k < b.load.size(); k++) {
            Cargo c = b.load.get(k); c.was = c.at; c.wasSide = c.side; if (b.stopped || c.tick == now) continue; c.side = Math.abs(c.side) < .02f ? 0 : c.side * .75f;
            c.at = Math.max(c.at, Math.min(c.at + step, k == 0 ? 1 : b.load.get(k - 1).at - GAP));
        }
        if (!b.stopped && b.load.getFirst().at >= .999f && b.pass(l, b.load.getFirst(), now)) b.load.removeFirst();
        if (!l.isClientSide) { l.blockEntityChanged(p); if ((now + p.hashCode()) % 80 == 0) b.tell(); }
    }
    private Direction[] ways(Cargo c) {
        Direction f = facing(), a = f.getCounterClockWise(), z = f.getClockWise();
        return switch (block().kind) { case BELT -> new Direction[]{f}; case SPLITTER -> { Direction[] all = {a, f, z}; yield new Direction[]{all[turn % 3], all[(turn + 1) % 3], all[(turn + 2) % 3]}; } case SORTER -> new Direction[]{listed(c.stack, 0) ? a : listed(c.stack, 10) ? z : f}; };
    }
    private boolean listed(ItemStack s, int from) { for (int k = from; k < from + 5; k++) if (ItemStack.isSameItem(lists.getStackInSlot(k), s)) return true; return false; }
    private boolean pass(Level l, Cargo c, long now) {
        // a client doesn't know a sorter's lists or what a machine takes. It waits to be told
        if (l.isClientSide && block().kind == BeltBlock.Kind.SORTER) return false; Direction[] ways = ways(c);
        for (int k = 0; k < ways.length; k++) {
            Direction d = ways[k]; BlockPos q = worldPosition.relative(d); if (slope() == BeltBlock.Slope.UP) q = q.above(); if (!l.isLoaded(q)) continue; BeltBE to = l.getBlockEntity(q) instanceof BeltBE b && b.slope() != BeltBlock.Slope.DOWN ? b : l.getBlockEntity(q.below()) instanceof BeltBE b && b.slope() == BeltBlock.Slope.DOWN && b.facing() == d ? b : null;
            if (to != null) { float e = to.entry(d); if (e < 0 || !to.free(e) && !(e == 0 && to.clears(now))) continue; c.at = c.was = e == 0 ? Math.clamp(c.at - 1, 0, .1f) : e; c.side = c.wasSide = e == 0 ? 0 : to.off(d); c.tick = now; to.add(c); if (block().kind != BeltBlock.Kind.BELT) { turn = (turn + k + 1) % 3; if (!l.isClientSide) { to.tell(); tell(); } } return true; }
            if (l.isClientSide || rest > 0) continue; IItemHandler h = l.getCapability(Capabilities.ItemHandler.BLOCK, q, d.getOpposite()); if (h == null) continue;
            int had = c.stack.getCount(); ItemStack left = net.neoforged.neoforge.items.ItemHandlerHelper.insertItemStacked(h, c.stack.copy(), false); if (left.isEmpty()) { turn = (turn + k + 1) % 3; load.removeFirst(); tell(); load.addFirst(c); return true; } if (left.getCount() < had) { c.stack = left; tell(); }
        }
        if (rest == 0) rest = 5; return false;
    }
    /** where goods moving that way come onto this belt: at its start, half way from the side, or not at all */
    float entry(Direction d) { Direction f = facing(); return d == f ? 0 : d == f.getOpposite() || slope() != BeltBlock.Slope.FLAT || block().kind != BeltBlock.Kind.BELT ? -1 : .5f; }
    /** positive is to the right */
    private float off(Direction d) { return d == facing().getClockWise() ? -.45f : .45f; }
    public boolean free(float at) { if (load.size() >= ROOM + 1) return false; float g = at == 0 ? GAP / 2 : GAP; for (Cargo c : load) if (Math.abs(c.at - at) < g - 1e-3f) return false; return true; }     // at the start it may come closer: it waits there until there is room again
    /** the last one still lies at the start, but only because this belt has not had its turn yet: it will have moved on in a moment */
    private boolean clears(long now) {
        if (stopped || moved == now || load.isEmpty() || load.size() >= ROOM + 1) return false; float step = block().tier.speed / 20, at = 1 + GAP;
        for (Cargo c : load) at = c.tick == now ? c.at : Math.max(c.at, Math.min(c.at + step, at - GAP)); return at >= GAP / 2 - 1e-3f;
    }
    private void add(Cargo c) { int k = 0; while (k < load.size() && load.get(k).at >= c.at) k++; load.add(k, c); }
    /** puts something on the belt; what doesn't fit comes back */
    public ItemStack put(ItemStack s, float at, float side, boolean sim) { if (s.isEmpty() || !free(at)) return s; int n = Math.min(s.getCount(), Math.min(block().tier.bundle, s.getMaxStackSize())); if (!sim) { add(new Cargo(s.copyWithCount(n), at, side)); setChanged(); tell(); } return s.copyWithCount(s.getCount() - n); }
    public ItemStack take(int k, int n, boolean sim) { if (k < 0 || k >= load.size()) return ItemStack.EMPTY; ItemStack s = load.get(k).stack; n = Math.min(n, s.getCount()); if (n <= 0) return ItemStack.EMPTY; ItemStack out = s.copyWithCount(n); if (!sim) { s.shrink(n); if (s.isEmpty()) load.remove(k); setChanged(); tell(); } return out; }
    void tell() { if (level != null && !level.isClientSide) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS); }
    void signal() { boolean on = level.hasNeighborSignal(worldPosition); if (on != stopped) { stopped = on; setChanged(); tell(); } }
    @Override public void onLoad() { super.onLoad(); if (!level.isClientSide) stopped = level.hasNeighborSignal(worldPosition); }

    public IItemHandler handler(Direction from) {
        int i = from == null ? 6 : from.ordinal(); if (sides[i] != null) return sides[i];
        return sides[i] = new IItemHandler() {
            private float at() { return from == null || from.getAxis().isVertical() ? block().kind == BeltBlock.Kind.BELT ? .5f : 0 : entry(from.getOpposite()); }
            @Override public int getSlots() { return ROOM + 1; } @Override public ItemStack getStackInSlot(int k) { return k < load.size() ? load.get(k).stack : ItemStack.EMPTY; }
            @Override public ItemStack insertItem(int k, ItemStack s, boolean sim) { float e = at(); return e < 0 || level == null || level.isClientSide ? s : put(s, e, e > 0 && from != null && from.getAxis().isHorizontal() ? off(from.getOpposite()) : 0, sim); }
            @Override public ItemStack extractItem(int k, int n, boolean sim) { return level == null || level.isClientSide ? ItemStack.EMPTY : take(k, n, sim); }
            @Override public int getSlotLimit(int k) { return block().tier.bundle; } @Override public boolean isItemValid(int k, ItemStack s) { return true; }
        };
    }
    void drop() { for (Cargo c : load) Block.popResource(level, worldPosition, c.stack); load.clear(); }
    private CompoundTag goods(HolderLookup.Provider r) { CompoundTag t = new CompoundTag(); ListTag l = new ListTag(); for (Cargo c : load) l.add(c.save(r)); t.put("load", l); t.putBoolean("stopped", stopped); t.putByte("turn", (byte) turn); return t; }
    @Override protected void saveAdditional(CompoundTag t, HolderLookup.Provider r) { super.saveAdditional(t, r); t.merge(goods(r)); if (getBlockState().getBlock() instanceof BeltBlock b && b.kind == BeltBlock.Kind.SORTER) t.put("lists", lists.serializeNBT(r)); }
    @Override protected void loadAdditional(CompoundTag t, HolderLookup.Provider r) { super.loadAdditional(t, r); read(t, r, false); if (t.contains("lists")) lists.deserializeNBT(r, t.getCompound("lists")); }
    private void read(CompoundTag t, HolderLookup.Provider r, boolean sent) {
        Map<Integer, Cargo> had = new HashMap<>(); for (Cargo c : load) had.put(c.id, c); load.clear(); for (Tag q : t.getList("load", Tag.TAG_COMPOUND)) { Cargo c = Cargo.load(r, (CompoundTag) q, sent), o = had.get(c.id); if (sent && o != null) { c.was = Math.abs(o.at - c.at) < .5f ? o.at : c.at; c.wasSide = o.side; } if (!c.stack.isEmpty()) load.add(c); }
        stopped = t.getBoolean("stopped"); turn = t.getByte("turn");
    }
    @Override public CompoundTag getUpdateTag(HolderLookup.Provider r) { return goods(r); }
    @Override public void handleUpdateTag(CompoundTag t, HolderLookup.Provider r) { read(t, r, true); }
    @Override public void onDataPacket(net.minecraft.network.Connection c, ClientboundBlockEntityDataPacket p, HolderLookup.Provider r) { read(p.getTag(), r, true); }
    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
}
