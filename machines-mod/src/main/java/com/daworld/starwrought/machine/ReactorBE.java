package com.daworld.starwrought.machine;

import com.daworld.starwrought.Reg;
import com.daworld.starwrought.recipe.MakeRecipe;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.IEnergyStorage;

/** Hollow Reactor: a caged black hole. It turns matter into power, and makes more the longer it has been fed without a break. */
public class ReactorBE extends MultiBE {
    private static final String GAP = " ..... ";
    private static String[] cage(String corner, String middle) { String r = corner + "     " + corner; return new String[]{r, GAP, GAP, middle, GAP, GAP, r}; }
    static final String[][] SHAPE = {
            {"FCCNCCF", "CKKKKKC", "LKVKVKL", "CKKKKKC", "LKVKVKL", "CKKKKKC", "FCLCLCF"}, cage("K", " ..P.. "), cage("K", GAP), cage("W", GAP), cage("K", GAP), cage("K", GAP),
            {"FCLCLCF", "C     C", "L     L", "C     C", "L     L", "C     C", "FCLCLCF"}};
    /** ticks from cold to full strength, and the part of its power it makes cold */
    public static final int WARM = 2400; public static final float COLD = .25f;
    private int left, full, rate, heat;
    public ReactorBE(BlockPos p, BlockState s) { super(Reg.REACTOR_BE.get(), p, s, 4, 1, 1_000_000_000, 0); }
    @Override protected String[][] shape() { return SHAPE; }
    @Override protected MachineRelic relic() { return MachineRelic.REACTOR; }
    MakeRecipe fuel(ItemStack s) { if (!s.isEmpty()) for (MakeRecipe r : makes(MakeRecipe.Kind.FUELING)) if (r.worth(s) > 0) return r; return null; }
    @Override protected boolean accepts(int slot, ItemStack s) { return fuel(s) != null; }
    @Override protected Status check() { return Status.IDLE; }
    @Override protected int time() { return 1; }
    @Override protected int power() { return 1; }
    @Override protected void finish() { }
    @Override public int runeSlots() { return 0; }
    @Override protected int maxOut() { return Integer.MAX_VALUE; }
    /** FE a tick right now */
    @Override protected int extra() { return left > 0 && status == Status.WORKING ? made() : 0; }
    @Override protected int shownProgress() { return full == 0 ? 0 : (int) (left * 1000L / full); }
    public int made() { return (int) (rate * (COLD + (1 - COLD) * heat / WARM)); }
    public int heat() { return heat; }
    @Override public int signal() { return (int) (energy.getEnergyStored() * 15L / energy.getMaxEnergyStored()); }
    @Override public void serverTick() {
        everyTick();
        if (!built()) { status = Status.NOT_BUILT; light(false); return; }
        boolean full = energy.getEnergyStored() >= energy.getMaxEnergyStored();
        if (left <= 0 && !full) for (int k = 0; k < ins; k++) {
            MakeRecipe r = fuel(in(k));
            if (r != null) { items.extractItem(k, 1, false); left = this.full = r.time(); rate = r.power(); break; }
        }
        status = full ? Status.FULL : left > 0 ? Status.WORKING : Status.IDLE;
        if (status == Status.WORKING) { heat = Math.min(WARM, heat + 1); energy.add(made()); left--; done(1); setChanged(); }
        else if (heat > 0) { heat = Math.max(0, heat - 4); setChanged(); }
        light(status == Status.WORKING);
    }
    /** power leaves through every hatch that isn't Input or Off, and is pushed out of Power and Output */
    @Override public IEnergyStorage hatchPower(Port p) { return p.power || p.out ? energy : null; }
    @Override protected void hatchTick(BlockPos hatch, Port p) {
        if (p != Port.POWER && p != Port.OUTPUT) return;
        for (Direction d : Direction.values()) { BlockPos to = hatch.relative(d); if (!isPart(to)) Port.pushPower(energy, level, to, d); }
    }
    @Override protected void saveAdditional(CompoundTag t, HolderLookup.Provider r) { super.saveAdditional(t, r); t.putIntArray("burn", new int[]{left, full, rate, heat}); }
    @Override protected void loadAdditional(CompoundTag t, HolderLookup.Provider r) { super.loadAdditional(t, r); int[] b = t.getIntArray("burn"); if (b.length == 4) { left = b[0]; full = b[1]; rate = b[2]; heat = b[3]; } }
    @Override public void clientTick() {
        if (!getBlockState().getValue(MachineBlock.LIT)) return;
        var r = level.random; BlockPos c = worldPosition.relative(front().getOpposite(), 3).above(3);
        double a = r.nextDouble() * Math.PI * 2, q = 2 + r.nextDouble() * .6, x = Math.cos(a) * q, z = Math.sin(a) * q;
        level.addParticle(ParticleTypes.REVERSE_PORTAL, c.getX() + .5 + x, c.getY() + .5 + (r.nextDouble() - .5) * .4, c.getZ() + .5 + z, -x * .06, 0, -z * .06);
        if (r.nextInt(8) == 0) level.addParticle(ParticleTypes.END_ROD, c.getX() + .5, c.getY() + .5, c.getZ() + .5, 0, r.nextBoolean() ? .25 : -.25, 0);
    }
}
