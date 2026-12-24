package com.daworld.starwrought.machine;

import com.daworld.starwrought.Reg;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

import java.util.ArrayList;
import java.util.List;

/** Salvage Beacon: gathers what lies on the ground around it. Items in its left slots are a filter. Its output hatches sort: a kind of item goes to the chest that already has some. */
public class SalvageBE extends MultiBE {
    static final String[][] SHAPE = {{"FNF", "LCL", "FLF"}, {"X  ", " P ", "  X"}, {"   ", " P ", "   "}, {"   ", " P ", "   "}, {"   ", " L ", "   "}};
    public static final int REACH = 16, HIGH = 8, AGE = 40, BATCH = 24;
    public SalvageBE(BlockPos p, BlockState s) { super(Reg.SALVAGE_BE.get(), p, s, 9, 16, 400_000, 8_000); }
    @Override protected String[][] shape() { return SHAPE; }
    @Override protected MachineRelic relic() { return MachineRelic.SALVAGE; }
    private BlockPos middle() { return worldPosition.relative(front().getOpposite()); }
    @Override protected boolean accepts(int slot, ItemStack s) { return true; }
    @Override protected boolean pipeable(int slot, ItemStack s) { return false; }
    @Override public boolean takesFortune() { return false; }
    private boolean wanted(ItemStack s) { boolean any = false; for (int k = 0; k < ins; k++) if (!in(k).isEmpty()) { if (in(k).is(s.getItem())) return true; any = true; } return !any; }
    /** items other mods hold in place (conveyors, magnets' opt-outs) and ones thrown a moment ago stay where they are */
    List<ItemEntity> around() {
        return level.getEntitiesOfClass(ItemEntity.class, new AABB(middle()).inflate(REACH, HIGH, REACH), e -> e.isAlive() && e.getAge() >= AGE && !e.hasPickUpDelay() && !e.getPersistentData().getBoolean("PreventRemoteMovement") && wanted(e.getItem()));
    }
    @Override protected Status check() { List<ItemEntity> l = around(); return l.isEmpty() ? Status.IDLE : freeSlot() || l.stream().anyMatch(e -> fits(e.getItem())) ? Status.WORKING : Status.FULL; }
    @Override protected int time() { return 20; }
    @Override protected int power() { return 200; }
    @Override protected void finish() {
        int n = 0;
        for (ItemEntity e : around()) {
            if (n++ >= BATCH) break;
            ItemStack was = e.getItem(), left = put(was.copy(), 0, outs);
            if (left.getCount() == was.getCount()) continue;
            if (level instanceof ServerLevel l) l.sendParticles(ParticleTypes.END_ROD, e.getX(), e.getY() + .3, e.getZ(), 6, .1, .2, .1, .03);
            if (left.isEmpty()) e.discard(); else e.setItem(left);
        }
        tidy();
    }
    /** joins stacks and puts the same kinds next to each other */
    void tidy() {
        List<ItemStack> all = new ArrayList<>();
        for (int k = ins; k < ins + outs; k++) if (!items.getStackInSlot(k).isEmpty()) { all.add(items.getStackInSlot(k).copy()); items.setStackInSlot(k, ItemStack.EMPTY); }
        all.sort(java.util.Comparator.comparingInt((ItemStack s) -> net.minecraft.world.item.Item.getId(s.getItem())).thenComparing(s -> -s.getCount()));
        for (ItemStack s : all) put(s, 0, outs);
    }
    @Override protected void everyTick() { super.everyTick(); if (built() && Math.floorMod(level.getGameTime() + worldPosition.asLong(), 10) == 5) sort(); }
    @Override protected void pushFrom(BlockPos hatch) { }
    private void sort() {
        List<IItemHandler> to = new ArrayList<>();
        for (Part q : parts()) if (level.getBlockEntity(q.pos()) instanceof HatchBE h && h.port() == Port.OUTPUT) for (Direction d : Direction.values()) {
            BlockPos at = q.pos().relative(d);
            if (isPart(at) || !level.isLoaded(at)) continue;
            IItemHandler i = level.getCapability(Capabilities.ItemHandler.BLOCK, at, d.getOpposite()); if (i != null) to.add(i);
        }
        if (to.isEmpty()) return;
        for (int k = ins; k < ins + outs; k++) {
            ItemStack s = items.getStackInSlot(k).copy(), was = s;
            if (s.isEmpty()) continue;
            for (IItemHandler h : to) if (!s.isEmpty() && has(h, s)) s = ItemHandlerHelper.insertItemStacked(h, s, false);
            for (IItemHandler h : to) if (!s.isEmpty()) s = ItemHandlerHelper.insertItemStacked(h, s, false);
            if (s.getCount() != was.getCount()) items.setStackInSlot(k, s);
        }
    }
    private static boolean has(IItemHandler h, ItemStack s) { for (int k = 0; k < h.getSlots(); k++) if (h.getStackInSlot(k).is(s.getItem())) return true; return false; }
}
