package com.daworld.hollowvoid.rift;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

/** A pool of void left where a heavy orb lands: 2 blocks across, it hurts whoever stands in it, then fades (6 s). */
public class VoidPool extends Entity {
    static final int LIFE = 120;
    static final double R = 2.0;
    RiftBoss owner;

    public VoidPool(EntityType<? extends VoidPool> type, Level level) { super(type, level); noPhysics = true; }

    @Override
    public void tick() {
        super.tick();
        if (level() instanceof ServerLevel sl) {
            if (tickCount > LIFE || owner == null || !owner.isAlive()) { discard(); return; }
            if (tickCount % 3 == 0)
                for (int i = 0; i < 6; i++) {
                    double a = random.nextDouble() * Math.PI * 2, r = R * Math.sqrt(random.nextDouble());
                    sl.sendParticles(RiftBoss.dust(RiftBoss.DEEP, RiftBoss.BLACK, 2.6f), getX() + Math.cos(a) * r, getY() + 0.1, getZ() + Math.sin(a) * r, 1, 0, 0, 0, 0);
                }
            if (tickCount % 6 == 0) sl.sendParticles(ParticleTypes.REVERSE_PORTAL, getX(), getY() + 0.2, getZ(), 4, R * 0.5, 0.05, R * 0.5, 0.02);
            if (tickCount % 10 == 0)
                for (LivingEntity e : owner.targets())
                    if (e.getY() < getY() + 1 && RiftBoss.dist2D(e.position(), position()) < R + e.getBbWidth() / 2)
                        owner.strike(e, RiftConfig.f(RiftConfig.POOL), null, 0);
        }
    }

    @Override protected void defineSynchedData(SynchedEntityData.Builder b) {}
    @Override public boolean shouldBeSaved() { return false; }
    @Override protected void readAdditionalSaveData(CompoundTag t) {}
    @Override protected void addAdditionalSaveData(CompoundTag t) {}
}
