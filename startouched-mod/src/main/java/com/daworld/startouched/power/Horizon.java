package com.daworld.startouched.power;

import com.daworld.startouched.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.*;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;

/** Event Horizon: a black hole that drags monsters in for four seconds and then bursts. */
public final class Horizon extends Entity {
    public static final int LIFE = 80; public static final double REACH = 8;
    private static final EntityDataAccessor<Integer> COLOR = SynchedEntityData.defineId(Horizon.class, EntityDataSerializers.INT);
    private UUID owner; private float damage;
    public Horizon(EntityType<? extends Horizon> t, Level l) { super(t, l); noPhysics = true; setNoGravity(true); }
    static Horizon open(ServerLevel l, ServerPlayer p, Vec3 at, float damage, Power look) {
        Horizon h = new Horizon(Reg.HORIZON.get(), l); h.setPos(at.x, at.y, at.z); h.owner = p.getUUID(); h.damage = damage; h.entityData.set(COLOR, look.color); l.addFreshEntity(h);
        Strikes.sound(l, at, SoundEvents.RESPAWN_ANCHOR_DEPLETE.value(), 1.2f, .5f); Strikes.sound(l, at, SoundEvents.WARDEN_SONIC_CHARGE, .7f, .6f); return h;
    }
    public int color() { return entityData.get(COLOR); }
    @Override protected void defineSynchedData(SynchedEntityData.Builder b) { b.define(COLOR, 0xB060FF); }
    @Override public void tick() {
        super.tick(); if (level().isClientSide) { for (int k = 0; k < 3; k++) { Vec3 d = new Vec3(random.nextGaussian(), random.nextGaussian() * .5, random.nextGaussian()).normalize().scale(2 + random.nextDouble() * 4); level().addParticle(ParticleTypes.PORTAL, getX() + d.x * .1, getY() - .5, getZ() + d.z * .1, d.x, d.y + .4, d.z); } return; }
        ServerLevel l = (ServerLevel) level(); if (!(l.getPlayerByUUID(owner == null ? new UUID(0, 0) : owner) instanceof ServerPlayer p) || tickCount > LIFE + 5) { discard(); return; } Vec3 at = position();
        if (tickCount < LIFE) { for (LivingEntity e : Strikes.foes(l, at, REACH, null)) { Strikes.pull(e, at, .5); if (tickCount % 10 == 0 && e.distanceToSqr(at) < 16) Strikes.strike(p, e, damage * .35 * StarTouched.strength()); } return; }
        for (LivingEntity e : Strikes.foes(l, at, REACH * .75, null)) Strikes.strike(p, e, damage * 1.5 * StarTouched.strength());
        l.sendParticles(ParticleTypes.REVERSE_PORTAL, at.x, at.y, at.z, 160, .3, .3, .3, .5); l.sendParticles(Strikes.dust(color(), 2), at.x, at.y, at.z, 60, 1.6, 1.2, 1.6, 0); l.sendParticles(ParticleTypes.FLASH, at.x, at.y, at.z, 1, 0, 0, 0, 0); Strikes.sound(l, at, SoundEvents.WARDEN_SONIC_BOOM, 1, .8f); discard();
    }
    @Override public boolean isAttackable() { return false; }
    @Override public boolean isPickable() { return false; }
    @Override protected void readAdditionalSaveData(CompoundTag t) { }
    @Override protected void addAdditionalSaveData(CompoundTag t) { }
}
