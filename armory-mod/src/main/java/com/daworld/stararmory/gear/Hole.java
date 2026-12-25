package com.daworld.stararmory.gear;

import com.daworld.stararmory.Reg;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.*;
import net.minecraft.sounds.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;

/** A black hole someone opened: it drags monsters in and crushes them, then closes. It touches no block and no one else, and is never saved. */
public final class Hole extends Entity {
    private static final EntityDataAccessor<Integer> LIFE = SynchedEntityData.defineId(Hole.class, EntityDataSerializers.INT); private static final EntityDataAccessor<Float> REACH = SynchedEntityData.defineId(Hole.class, EntityDataSerializers.FLOAT);
    private UUID owner; private float bite;
    public Hole(EntityType<? extends Hole> t, Level l) { super(t, l); noPhysics = true; setNoGravity(true); }
    static void open(ServerLevel w, ServerPlayer p, Vec3 at, int life, float reach, float bite) {
        Hole h = new Hole(Reg.HOLE.get(), w); h.setPos(at); h.owner = p.getUUID(); h.bite = bite; h.entityData.set(LIFE, life); h.entityData.set(REACH, reach); w.addFreshEntity(h); w.playSound(null, at.x, at.y, at.z, SoundEvents.WARDEN_SONIC_CHARGE, SoundSource.PLAYERS, 1, .7f);
    }
    public int life() { return entityData.get(LIFE); }
    public float reach() { return entityData.get(REACH); }
    @Override public void tick() {
        super.tick(); Vec3 at = position();
        if (level().isClientSide) { for (int k = 0; k < 3; k++) { Vec3 d = new Vec3(random.nextGaussian(), random.nextGaussian(), random.nextGaussian()).normalize().scale(reach() * (.4 + random.nextDouble() * .5)); level().addParticle(ParticleTypes.PORTAL, at.x, at.y, at.z, d.x, d.y, d.z); } return; }
        ServerLevel w = (ServerLevel) level(); if (tickCount > life() || owner == null) { w.playSound(null, at.x, at.y, at.z, SoundEvents.WARDEN_SONIC_BOOM, SoundSource.PLAYERS, .7f, 1.3f); w.sendParticles(ParticleTypes.REVERSE_PORTAL, at.x, at.y, at.z, 120, .2, .2, .2, .6); discard(); return; }
        ServerPlayer p = w.getServer().getPlayerList().getPlayer(owner); if (p == null) { discard(); return; }
        for (LivingEntity e : Powers.monsters(w, at, reach(), e -> true)) {
            Vec3 to = at.subtract(e.position().add(0, e.getBbHeight() / 2, 0)); double d = to.length(); if (!Powers.heavy(e) && d > .3) { e.setDeltaMovement(e.getDeltaMovement().scale(.7).add(to.normalize().scale(Math.min(.55, .12 + 1.2 / (d + 1))))); e.hurtMarked = true; e.fallDistance = 0; }
            if (tickCount % 10 == 0 && d < 3 + e.getBbWidth() / 2) Powers.hurt(e, p.damageSources().indirectMagic(this, p), bite);
        }
    }
    @Override protected void defineSynchedData(SynchedEntityData.Builder b) { b.define(LIFE, 100); b.define(REACH, 8f); }
    @Override protected void readAdditionalSaveData(CompoundTag t) { }
    @Override protected void addAdditionalSaveData(CompoundTag t) { }
    @Override public boolean shouldBeSaved() { return false; }
    @Override public boolean isPickable() { return false; }
    @Override public boolean isAttackable() { return false; }
}
