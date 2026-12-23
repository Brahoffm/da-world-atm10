package com.daworld.ironstar.machine;

import com.daworld.ironstar.Reg;
import com.daworld.ironstar.Reg3;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;

/** The Battery Bank and the Gloam Battery: power goes in on every side but the front, and out at the front. A Dense Cell makes it hold four times as much. It keeps its charge when it is picked up. */
public class BatteryBE extends SmallBE {
    public static final int HOLDS = 4_000_000, FLOW = 20_000;
    public final boolean gloam; private int energy; private boolean dense; private int shown = -1;
    public BatteryBE(BlockPos p, BlockState s) { super(Reg3.BATTERY_BE.get(), p, s); gloam = s.is(com.daworld.ironstar.Reg4.GLOAM_BATTERY.get()); }
    private int flow() { return gloam ? 400_000 : FLOW; }
    public int room() { return gloam ? 400_000_000 : dense ? HOLDS * 4 : HOLDS; }
    public int energy() { return energy; }
    public void set(int n) { energy = Math.clamp(n, 0, room()); setChanged(); }
    /** 0 to 5 bars on its front */
    public int bars() { return energy == 0 ? 0 : 1 + (int) (4L * energy / room()); }
    private final class Side implements IEnergyStorage {
        final boolean out; Side(boolean out) { this.out = out; }
        @Override public int receiveEnergy(int n, boolean sim) { if (out) return 0; int t = Math.min(Math.min(n, flow()), room() - energy); if (!sim && t > 0) { energy += t; setChanged(); } return t; }
        @Override public int extractEnergy(int n, boolean sim) { if (!out) return 0; int t = Math.min(Math.min(n, flow()), energy); if (!sim && t > 0) { energy -= t; setChanged(); } return t; }
        @Override public int getEnergyStored() { return energy; }
        @Override public int getMaxEnergyStored() { return room(); }
        @Override public boolean canExtract() { return out; }
        @Override public boolean canReceive() { return !out; }
    }
    private final Side in = new Side(false), out = new Side(true);
    public IEnergyStorage side(Direction d) { return d == facing() ? out : in; }
    @Override public void tick() {
        if (level.isClientSide) return; Direction d = facing();
        if (energy > 0) { var to = level.getCapability(Capabilities.EnergyStorage.BLOCK, worldPosition.relative(d), d.getOpposite()); if (to != null && to.canReceive()) { int n = to.receiveEnergy(Math.min(flow(), energy), false); if (n > 0) { energy -= n; setChanged(); } } }
        if (level.getGameTime() % 10 == 0 && bars() != shown) { shown = bars(); lit(energy > 0); sync(); level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock()); }
    }
    @Override public boolean click(Player p, ItemStack held) {
        if (held.is(Reg3.item("dense_cell")) && !dense && !gloam) { if (!level.isClientSide) { dense = true; held.consume(1, p); level.playSound(null, worldPosition, SoundEvents.COPPER_BULB_TURN_ON, SoundSource.BLOCKS, 1, .7f); sync(); } }
        var tool = held.getCapability(Capabilities.EnergyStorage.ITEM); if (tool != null && tool.canReceive() && !level.isClientSide) { int n = tool.receiveEnergy(energy, false); energy -= n; if (n > 0) { level.playSound(null, worldPosition, SoundEvents.COPPER_BULB_TURN_ON, SoundSource.BLOCKS, .7f, 1.4f); sync(); } }
        if (!level.isClientSide) p.displayClientMessage(Component.translatable("ironstar.energy", String.format("%,d", energy), String.format("%,d", room())).withColor(0xF2A33A), true); return true;
    }
    @Override public int signal() { return (int) Math.ceil(15.0 * energy / room()); }
    @Override protected void collectImplicitComponents(DataComponentMap.Builder b) { super.collectImplicitComponents(b); if (energy > 0) b.set(Reg.CHARGE.get(), energy); if (dense) b.set(Reg3.DENSE.get(), true); }
    @Override protected void applyImplicitComponents(DataComponentInput i) { super.applyImplicitComponents(i); dense = i.getOrDefault(Reg3.DENSE.get(), false); energy = Math.min(room(), i.getOrDefault(Reg.CHARGE.get(), 0)); }
    @Override protected void saveAdditional(CompoundTag t, HolderLookup.Provider r) { super.saveAdditional(t, r); t.putInt("energy", energy); t.putBoolean("dense", dense); }
    @Override protected void loadAdditional(CompoundTag t, HolderLookup.Provider r) { super.loadAdditional(t, r); dense = t.getBoolean("dense"); energy = t.getInt("energy"); }
}
