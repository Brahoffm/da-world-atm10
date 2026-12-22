package com.daworld.hollowvoid.rift;

import com.daworld.hollowvoid.ModRegistry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * A ball of void spat by a boss: it hurts what it hits, and the heavy kind falls in an arc and leaves a pool
 * ({@link VoidPool}) where it lands. Drawn only as particles (its renderer draws nothing).
 */
public class VoidOrb extends Projectile {
    private static final EntityDataAccessor<Boolean> HEAVY = SynchedEntityData.defineId(VoidOrb.class, EntityDataSerializers.BOOLEAN);
    float damage = 10;
    int life;

    public VoidOrb(EntityType<? extends VoidOrb> type, Level level) { super(type, level); }

    /** a heavy orb lobbed to land at `target` after `ticks` */
    public static VoidOrb lob(RiftBoss owner, Vec3 from, Vec3 target, int ticks, float damage) {
        VoidOrb o = new VoidOrb(ModRegistry.VOID_ORB.get(), owner.level());
        o.setOwner(owner); o.damage = damage; o.entityData.set(HEAVY, true);
        o.setPos(from);
        double g = 0.05;
        Vec3 d = target.subtract(from);
        o.setDeltaMovement(d.x / ticks, d.y / ticks + 0.5 * g * ticks, d.z / ticks);
        owner.level().addFreshEntity(o);
        return o;
    }

    /** a light orb flying straight at `speed` blocks a tick */
    public static VoidOrb bolt(RiftBoss owner, Vec3 from, Vec3 target, double speed, float damage) {
        VoidOrb o = new VoidOrb(ModRegistry.VOID_ORB.get(), owner.level());
        o.setOwner(owner); o.damage = damage; o.entityData.set(HEAVY, false);
        o.setPos(from);
        o.setDeltaMovement(target.subtract(from).normalize().scale(speed));
        owner.level().addFreshEntity(o);
        return o;
    }

    boolean heavy() { return entityData.get(HEAVY); }

    @Override protected void defineSynchedData(SynchedEntityData.Builder b) { b.define(HEAVY, true); }

    @Override
    public void tick() {
        super.tick();
        if (++life > 200) { discard(); return; }
        Vec3 v = getDeltaMovement();
        if (heavy()) setDeltaMovement(v.x, v.y - 0.05, v.z);
        HitResult hit = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
        if (hit.getType() != HitResult.Type.MISS && !level().isClientSide) { onHit(hit); return; }
        setPos(position().add(getDeltaMovement()));
        if (level().isClientSide) {
            for (int i = 0; i < (heavy() ? 4 : 2); i++)
                level().addParticle(RiftBoss.dust(RiftBoss.VIOLET, RiftBoss.BLACK, heavy() ? 2.2f : 1.2f),
                        getX() + (random.nextDouble() - .5) * .4, getY() + (random.nextDouble() - .5) * .4, getZ() + (random.nextDouble() - .5) * .4, 0, 0, 0);
            level().addParticle(ParticleTypes.REVERSE_PORTAL, getX(), getY(), getZ(), 0, 0, 0);
        }
    }

    @Override protected boolean canHitEntity(Entity e) {
        return super.canHitEntity(e) && !(e instanceof RiftBoss) && !(e instanceof BossPart) && !(e instanceof VoidOrb);
    }

    @Override
    protected void onHitEntity(EntityHitResult r) {
        if (r.getEntity() instanceof LivingEntity le && getOwner() instanceof RiftBoss b) b.strike(le, damage, getDeltaMovement().normalize().scale(0.4), 0);
    }

    @Override
    protected void onHit(HitResult r) {
        super.onHit(r);
        if (level() instanceof ServerLevel sl) {
            sl.sendParticles(RiftBoss.dust(RiftBoss.WHITE, RiftBoss.VIOLET, 2f), getX(), getY(), getZ(), 14, 0.5, 0.5, 0.5, 0);
            sl.playSound(null, getX(), getY(), getZ(), SoundEvents.SCULK_SHRIEKER_BREAK, SoundSource.HOSTILE, 1f, 0.6f);
            if (heavy() && getOwner() instanceof RiftBoss b) {
                VoidPool p = new VoidPool(ModRegistry.VOID_POOL.get(), sl);
                p.setPos(getX(), b.floorY(), getZ());
                p.owner = b;
                sl.addFreshEntity(p);
            }
        }
        discard();
    }

    @Override public boolean shouldBeSaved() { return false; }
    @Override protected void readAdditionalSaveData(CompoundTag t) {}
    @Override protected void addAdditionalSaveData(CompoundTag t) {}
}
