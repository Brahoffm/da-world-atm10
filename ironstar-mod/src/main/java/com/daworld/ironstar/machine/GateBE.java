package com.daworld.ironstar.machine;

import com.daworld.ironstar.Reg3;
import com.daworld.ironstar.Reg4;
import com.daworld.ironstar.IronStar;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/** The Launch Gate: filled with power and Boosted Rig Fuel it opens once and for all, and leads to the Shattered Belt. */
public class GateBE extends WorksBE {
    public static final int POWER = 50_000_000, FUEL = 64_000;
    public final FluidTank tank = tank(FUEL, f -> f.is(Reg3.BOOSTED.still().get()));
    private boolean open;
    public GateBE(BlockPos p, BlockState s) { super(Reg4.GATE_BE.get(), p, s, POWER, 1_000_000, 0); }
    public boolean open() { return open; }
    public boolean full() { return cell.getEnergyStored() >= POWER && tank.getFluidAmount() >= FUEL; }
    @Override protected HeatBE.Status work() {
        if (!open) return cell.getEnergyStored() < POWER ? HeatBE.Status.NO_POWER : tank.getFluidAmount() < FUEL ? HeatBE.Status.NO_FUEL : HeatBE.Status.READY;
        if (level.getGameTime() % 4 == 0) for (ServerPlayer p : ((ServerLevel) level).getEntitiesOfClass(ServerPlayer.class, way(), p -> !p.isSpectator())) {
            if (com.daworld.ironstar.world.Belt.go(p, this)) continue;                                   // only without that dimension does it push back
            Direction f = facing(); double side = (p.getX() - worldPosition.getX() - .5) * f.getStepX() + (p.getZ() - worldPosition.getZ() - .5) * f.getStepZ() + works.deep / 2; int d = side >= 0 ? 1 : -1; p.setDeltaMovement(f.getStepX() * .9 * d, .25, f.getStepZ() * .9 * d); p.hurtMarked = true; p.displayClientMessage(Component.translatable("ironstar.gate.nothing").withColor(0x8FD8F0), true); level.playSound(null, p.blockPosition(), SoundEvents.ENDER_EYE_DEATH, SoundSource.BLOCKS, 1, .6f);
        }
        return HeatBE.Status.OPEN;
    }
    public static void award(ServerPlayer p, String id) { var a = p.server.getAdvancements().get(IronStar.rl(id)); if (a != null) p.getAdvancements().award(a, "opened"); }
    /** where whoever comes back steps out */
    public net.minecraft.world.phys.Vec3 before() { AABB w = way(); Direction f = facing(); return new net.minecraft.world.phys.Vec3(w.getCenter().x + f.getStepX() * 3.5, w.minY + .1, w.getCenter().z + f.getStepZ() * 3.5); }
    /** the opening: the middle layer of the frame, without its posts */
    public AABB way() { int row = works.deep / 2 * works.wide, up = works.wide * works.deep; Direction f = facing(); return AABB.encapsulatingFullBlocks(works.cell(worldPosition, f, row + 1 + up), works.cell(worldPosition, f, row + works.wide - 2 + up * (works.tall - 2))).deflate(Math.abs(f.getStepX()) * .3, 0, Math.abs(f.getStepZ()) * .3); }
    public boolean open(ServerPlayer p) {
        if (open || !ready() || !full()) return false; cell.set(0); tank.drain(FUEL, IFluidHandler.FluidAction.EXECUTE); open = true; sync();
        level.playSound(null, worldPosition, SoundEvents.END_PORTAL_SPAWN, SoundSource.BLOCKS, 1, .7f); award(p, "gate_open"); return true;
    }
    @Override public int fill() { return 100 * tank.getFluidAmount() / FUEL; }
    @Override public float progress() { return open ? 1 : (cell.getEnergyStored() / (float) POWER + tank.getFluidAmount() / (float) FUEL) / 2; }
    @Override public int signal() { return (int) (15 * progress()); }
    @Override public IFluidHandler fluids(int cell) { return tank; }
    @Override protected void saveAdditional(CompoundTag t, HolderLookup.Provider r) { super.saveAdditional(t, r); t.put("tank", tank.writeToNBT(r, new CompoundTag())); t.putBoolean("open", open); }
    @Override protected void loadAdditional(CompoundTag t, HolderLookup.Provider r) { super.loadAdditional(t, r); tank.readFromNBT(r, t.getCompound("tank")); open = t.getBoolean("open"); }
}
