package com.daworld.hollowvoid.rift.unmade;

import com.daworld.hollowvoid.rift.Chain;
import com.daworld.hollowvoid.rift.RiftBoss;
import com.daworld.hollowvoid.rift.RiftConfig;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import software.bernie.geckolib.animation.AnimatableManager;

/**
 * One of the Unmade's eight edge tentacles. It rises out of the void just past the arena's rim and slams down on
 * anyone in reach (about 10 blocks in from the rim, within 35 degrees either side of straight in):
 *   rear (1.5 s, the strip it will hit glows) - slam - stuck on the floor (3 s, takes double damage) - rise.
 * Its pose is worked out the same way on both sides (see {@link #pose}), so its hit boxes follow what you see.
 */
public class UnmadeTentacle extends RiftBoss {
    public static final int N = 14;
    public static final float SEG = 13, SCALE = 1f;
    public static final int IDLE = 0, REAR = 1, SLAM = 2, STUCK = 3, RISE = 4, EMERGE = 5;
    static final int[] LEN = {0, 30, 4, 60, 20, 40};
    static final double REACH = 10.5, HALF_WIDTH = 1.4;
    static final float CONE = 35;

    private static final EntityDataAccessor<Integer> STATE = SynchedEntityData.defineId(UnmadeTentacle.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> STATE_AT = SynchedEntityData.defineId(UnmadeTentacle.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> HOME_YAW = SynchedEntityData.defineId(UnmadeTentacle.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> SEED = SynchedEntityData.defineId(UnmadeTentacle.class, EntityDataSerializers.INT);

    int nextAttack;
    float aimFrom, aimTo;

    public UnmadeTentacle(EntityType<? extends UnmadeTentacle> type, Level level) {
        super(type, level);
        setNoGravity(true);
        noPhysics = true;
        makeParts(7, 1.9f, 1.9f);
    }

    @Override protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(STATE, EMERGE); b.define(STATE_AT, 0); b.define(HOME_YAW, 0f); b.define(SEED, 0);
    }

    /** put it on the rim at `angleDeg` round the arena (0 = +z), facing the middle */
    public void plant(Vec3 centre, double angleDeg, int seed) {
        setCentre(centre);
        double a = Math.toRadians(angleDeg), r = ARENA_R + 1.4;
        Vec3 base = new Vec3(centre.x + Math.sin(a) * r, centre.y - 0.4, centre.z + Math.cos(a) * r);
        float yaw = Chain.yawTo(base, centre);
        moveTo(base.x, base.y, base.z, yaw, 0);
        setYBodyRot(yaw); setYHeadRot(yaw);
        entityData.set(HOME_YAW, yaw);
        entityData.set(SEED, seed);
        setState(EMERGE);
        setBaseHealth(RiftConfig.f(RiftConfig.TENTACLE_HP));
        nextAttack = 60 + random.nextInt(80);
    }

    public int state() { return entityData.get(STATE); }
    public float stateTime(float pt) { return (float) (level().getGameTime() - entityData.get(STATE_AT)) + pt; }
    void setState(int s) { entityData.set(STATE, s); entityData.set(STATE_AT, (int) level().getGameTime()); }
    public float seed() { return entityData.get(SEED) * 1.7f; }

    // ---------- the pose ----------
    /** per-segment rotations (degrees, model frame) for a state at `st` ticks into it; `time` drives the idle sway */
    public static float[][] pose(int state, float st, float time, float ph) {
        float[] rx = new float[N], rz = new float[N];
        float w = (float) (2 * Math.PI * time / 120.0);
        float k;
        for (int i = 0; i < N; i++) {
            float idleX = i == 0 ? -6 : (float) (-2.2 - 3 * Math.sin(w + ph + 0.45 * i) - (i > 10 ? 6 : 0));
            float idleZ = (float) (6 * Math.sin(w + 0.7 * ph + 0.35 * i));
            float rearX = i == 0 ? 20 : 9;
            float smashX = i == 0 ? -30 : i == 1 ? -45 : i == 2 ? -15 : i >= N - 3 ? -3 : 0;
            switch (state) {
                case REAR -> { k = Chain.ease(st / LEN[REAR]); rx[i] = Chain.lerp(idleX, rearX, k); rz[i] = idleZ * (1 - k); }
                case SLAM -> { k = Chain.ease(st / LEN[SLAM]); rx[i] = Chain.lerp(rearX, smashX, k); rz[i] = 0; }
                case STUCK -> { rx[i] = smashX + (float) (1.5 * Math.sin(st * 0.9 + i)); rz[i] = (float) (2 * Math.sin(st * 0.5 + i * 0.7)); }
                case RISE -> { k = Chain.ease(st / LEN[RISE]); rx[i] = Chain.lerp(smashX, idleX, k); rz[i] = idleZ * k; }
                default -> { rx[i] = idleX; rz[i] = idleZ; }
            }
        }
        return new float[][]{rx, rz};
    }

    public float[][] pose(float pt) { return pose(state(), stateTime(pt), level().getGameTime() + pt, seed()); }

    // ---------- the fight ----------
    @Override
    protected void serverTick(ServerLevel level) {
        hold();
        int s = state();
        float t = stateTime(0);
        Vec3 home = position();
        switch (s) {
            case EMERGE -> {
                if (t < 2) setPos(getX(), floorY() - 12, getZ());
                double y = floorY() - 12 + 11.6 * Chain.ease(t / LEN[EMERGE]);
                setPos(getX(), y, getZ());
                if (t % 3 == 0) puff(ParticleTypes.REVERSE_PORTAL, home.add(0, 1, 0), 12, 0.8, 0.05);
                if (t == 1) sound(SoundEvents.WARDEN_EMERGE, 1.5f, 0.6f);
                if (t >= LEN[EMERGE]) setState(IDLE);
            }
            case IDLE -> {
                if (--nextAttack <= 0) {
                    LivingEntity target = pick();
                    if (target != null) {
                        aimFrom = getYRot();
                        float want = Chain.yawTo(position(), target.position());
                        float home2 = entityData.get(HOME_YAW);
                        aimTo = home2 + Math.max(-CONE, Math.min(CONE, net.minecraft.util.Mth.wrapDegrees(want - home2)));
                        setState(REAR);
                        sound(SoundEvents.ELDER_GUARDIAN_CURSE, 0.6f, 0.5f);
                    } else nextAttack = 10;
                }
            }
            case REAR -> {
                float yaw = Chain.lerp(aimFrom, aimTo, Chain.ease(t / 12f));
                face(yaw);
                floorLine(stripStart(), stripEnd(), HALF_WIDTH * 2, VIOLET, 1.6f, t > 20 ? 6 : 3);
                if (t >= LEN[REAR]) setState(SLAM);
            }
            case SLAM -> {
                if (t >= LEN[SLAM]) {
                    impact(level);
                    setState(STUCK);
                }
            }
            case STUCK -> { if (t >= LEN[STUCK]) setState(RISE); }
            case RISE -> {
                face(Chain.lerp(getYRot(), entityData.get(HOME_YAW), 0.2f));
                if (t >= LEN[RISE]) { setState(IDLE); nextAttack = cooldown(); }
            }
        }
    }

    void face(float yaw) { setYRot(yaw); setYBodyRot(yaw); setYHeadRot(yaw); }
    Vec3 stripStart() { return position().add(Chain.front(getYRot()).scale(0.6)); }
    Vec3 stripEnd() { return position().add(Chain.front(getYRot()).scale(REACH)); }

    /** someone in reach: on the floor, up to REACH in, within the cone */
    LivingEntity pick() {
        LivingEntity best = null; double bd = 1e9;
        float home = entityData.get(HOME_YAW);
        for (LivingEntity e : targets()) {
            double d = dist2D(e.position(), position());
            if (d > REACH + 1 || e.getY() > floorY() + 4) continue;
            float yaw = Chain.yawTo(position(), e.position());
            if (Math.abs(net.minecraft.util.Mth.wrapDegrees(yaw - home)) > CONE + 8) continue;
            if (d < bd) { bd = d; best = e; }
        }
        return best;
    }

    int cooldown() {
        int alive = level().getEntitiesOfClass(UnmadeTentacle.class, getBoundingBox().inflate(60)).size();
        double k = 0.35 + 0.65 * Math.min(1, alive / 8.0);              // the fewer left, the faster they slam
        return (int) ((50 + random.nextInt(60)) * k);
    }

    void impact(ServerLevel level) {
        forgetHits();
        Vec3 a = stripStart(), b = stripEnd(), d = b.subtract(a);
        double len = d.length();
        Vec3 u = d.scale(1 / len);
        for (LivingEntity e : targets()) {
            Vec3 p = e.position().subtract(a);
            double along = p.x * u.x + p.z * u.z, side = Math.abs(p.x * u.z - p.z * u.x);
            if (along < -0.5 || along > len + 0.5 || side > HALF_WIDTH + e.getBbWidth() / 2 || e.getY() > floorY() + 2.5) continue;
            strike(e, RiftConfig.f(RiftConfig.TENTACLE_SLAM), u.scale(0.6).add(0, 0.55, 0), 10);
        }
        for (int i = 0; i < 18; i++) {
            Vec3 p = a.add(d.scale(i / 17.0));
            level.sendParticles(ParticleTypes.SONIC_BOOM, p.x, floorY() + 0.3, p.z, 1, 0, 0, 0, 0);
            level.sendParticles(dust(VIOLET, BLACK, 2.2f), p.x, floorY() + 0.4, p.z, 6, 0.8, 0.2, 0.8, 0);
        }
        sound(SoundEvents.GENERIC_EXPLODE.value(), a.add(d.scale(0.6)), 1.4f, 0.55f);
        sound(SoundEvents.WARDEN_ATTACK_IMPACT, a.add(d.scale(0.6)), 2f, 0.5f);
    }

    @Override
    public boolean hurt(DamageSource s, float amount) {
        if (s.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) return super.hurt(s, amount);   // /kill, the void
        if (state() == EMERGE) return false;
        if (state() == STUCK) amount *= 2;                                   // caught on the floor
        return super.hurt(s, amount);
    }

    // ---------- its hit boxes follow the pose ----------
    @Override
    protected void placeParts() {
        if (parts.length == 0) return;
        float[][] p = pose(0);
        Chain c = Chain.of(p[0], null, p[1], SEG);
        for (int k = 0; k < parts.length; k++) {
            int i = 1 + k * 2;
            Vector3f m = c.along(i, 0.5f);
            parts[k].place(position().add(Chain.toWorld(m, getYRot(), SCALE)));
        }
    }
    @Override public boolean partsActive() { return state() != EMERGE && deathTime == 0; }

    // ---------- dying: it sinks back into the void ----------
    @Override
    protected void tickDeath() {
        deathTime++;
        setPos(getX(), getY() - 0.25, getZ());
        if (deathTime % 2 == 0 && level() instanceof ServerLevel sl)
            sl.sendParticles(ParticleTypes.REVERSE_PORTAL, getX(), floorY() + 1, getZ(), 20, 1.2, 1.5, 1.2, 0.1);
        if (deathTime == 1) sound(SoundEvents.WARDEN_DEATH, 1.6f, 0.6f);
        if (deathTime >= 40 && !level().isClientSide) remove(RemovalReason.KILLED);
    }

    @Override public void addAdditionalSaveData(CompoundTag t) { super.addAdditionalSaveData(t); }
    @Override public void registerControllers(AnimatableManager.ControllerRegistrar c) {}
}
