package com.daworld.startouched.forge;

import com.daworld.startouched.*;
import com.daworld.startouched.oru.*;
import com.daworld.startouched.power.*;
import com.daworld.startouched.ship.*;
import net.minecraft.core.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.*;
import net.minecraft.sounds.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.energy.EnergyStorage;

import java.util.UUID;

/** Draws power from the rift by itself, and shows what it is working on. The finished weapon is written down with {@link Keep} before the work begins, so nothing that happens to the forge can lose it. */
public final class ForgeBE extends BlockEntity {
    public static final int ROOM = 60_000_000, SHIP_RATE = 20_000, HOME_RATE = 2_000, WORK = 110;
    public static final class Store extends EnergyStorage {
        private final Runnable changed; Store(Runnable changed) { super(ROOM, 2_000_000, 0); this.changed = changed; }
        @Override public int receiveEnergy(int n, boolean sim) { int k = super.receiveEnergy(n, sim); if (k > 0 && !sim) changed.run(); return k; }
        public void set(int n) { energy = Math.clamp(n, 0, ROOM); }
    }
    public final Store energy = new Store(this::setChanged);
    private ItemStack shown = ItemStack.EMPTY; private UUID owner; private int at; private Power look = Power.STARDUST;
    public ForgeBE(BlockPos p, BlockState s) { super(Reg.FORGE_BE.get(), p, s); }
    public boolean bound() { return getBlockState().getValue(ForgeBlock.BOUND); }
    public boolean working() { return !shown.isEmpty(); } public ItemStack shown() { return shown; } public Power look() { return look; } public int at() { return at; }
    /** where the black hole hangs, over the middle of the block */
    public double height() { return bound() ? 5.6 : 1.55; }
    public Vec3 heart() { return Vec3.atBottomCenterOf(worldPosition).add(0, height(), 0); }

    /** begins to show how the weapon takes its star; the weapon itself is with Keep already */
    public void begin(ServerPlayer p, ItemStack result, Power q) { shown = result.copy(); owner = p.getUUID(); look = q; at = 0; sync(); level.playSound(null, worldPosition, SoundEvents.RESPAWN_ANCHOR_CHARGE, SoundSource.BLOCKS, 1, .6f); level.playSound(null, worldPosition, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 1, .7f); }
    /** hands the finished weapon over */
    public void finish() { if (!working() || !(level instanceof ServerLevel l)) return; UUID o = owner; shown = ItemStack.EMPTY; owner = null; at = 0; setChanged(); Vec3 h = heart(); l.sendParticles(ParticleTypes.REVERSE_PORTAL, h.x, h.y, h.z, 90, .2, .2, .2, .35); l.sendParticles(Strikes.dust(look.color, 2), h.x, h.y, h.z, 40, .6, .6, .6, 0); l.playSound(null, worldPosition, SoundEvents.TOTEM_USE, SoundSource.BLOCKS, .5f, 1.5f); Keep.give(l.getServer(), o, this); }
    void serverTick() {
        ServerLevel l = (ServerLevel) level; if (energy.getEnergyStored() < ROOM) { energy.set(energy.getEnergyStored() + (bound() ? SHIP_RATE : HOME_RATE)); if (l.getGameTime() % 40 == 0) setChanged(); }
        if (working() && ++at >= WORK) { finish(); sync(); }
        if (bound() && (l.getGameTime() + worldPosition.asLong()) % 60 == 0) Aboard.keeper(l, this);
    }
    void clientTick() {
        var r = level.random; Vec3 h = heart(); if (working()) at++; double s = bound() ? 1 : .35;
        if (r.nextInt(bound() ? 1 : 3) == 0 || working()) { double a = r.nextDouble() * Math.PI * 2, d = (3 + r.nextDouble() * 2) * s; level.addParticle(ParticleTypes.PORTAL, h.x, h.y - .4, h.z, Math.cos(a) * d, r.nextGaussian() * s + .3, Math.sin(a) * d); }
        if (working() && at % 2 == 0) { double a = at * .35; level.addParticle(Strikes.dust(look.color, 1.2f), h.x + Math.cos(a) * 2 * s, h.y + (WORK / 2. - at) / WORK * 2 * s, h.z + Math.sin(a) * 2 * s, 0, 0, 0); }
    }

    private Object air;
    @Override public void onLoad() { super.onLoad(); if (level instanceof ServerLevel && bound()) air = AirLink.on(level, worldPosition, air); }
    @Override public void setRemoved() { super.setRemoved(); AirLink.off(level, air); air = null; }
    @Override public void onChunkUnloaded() { super.onChunkUnloaded(); AirLink.off(level, air); air = null; }

    void sync() { setChanged(); if (level != null && !level.isClientSide) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS); }
    @Override protected void saveAdditional(CompoundTag t, HolderLookup.Provider r) { super.saveAdditional(t, r); t.putInt("energy", energy.getEnergyStored()); if (working()) { t.put("shown", shown.save(r)); t.putInt("at", at); t.putString("look", look.getSerializedName()); if (owner != null) t.putUUID("owner", owner); } }
    @Override protected void loadAdditional(CompoundTag t, HolderLookup.Provider r) { super.loadAdditional(t, r); if (t.contains("energy")) energy.set(t.getInt("energy")); shown = ItemStack.parseOptional(r, t.getCompound("shown")); at = t.getInt("at"); owner = t.hasUUID("owner") ? t.getUUID("owner") : null; for (Power p : Power.values()) if (p.getSerializedName().equals(t.getString("look"))) look = p; }
    @Override public CompoundTag getUpdateTag(HolderLookup.Provider r) { return saveWithoutMetadata(r); }
    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
}
