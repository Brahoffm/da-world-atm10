package com.daworld.hollowvoid.rift.unmade;

import com.daworld.hollowvoid.rift.Chain;
import com.daworld.hollowvoid.rift.RiftBoss;
import com.daworld.hollowvoid.rift.RiftConfig;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import software.bernie.geckolib.animation.AnimatableManager;

/**
 * One of the Unmade's two arms: a long hooked tentacle with its own eye, rising beside the trunk.
 *   Sweep: its eye flares and it rears (1.5 s), then it sweeps low across the arena - jump it or get clear.
 *   Grab: it rears at someone (1 s), seizes them, lifts and squeezes (4 s, or until it's hit hard enough to let go).
 * While either arm lives the Unmade takes a quarter damage; a dead arm grows back 10 s later (the Unmade does that).
 */
public class UnmadeArm extends RiftBoss {
    public static final int N = 14;
    public static final float SEG = 11.5f, SCALE = 1.7f;
    public static final int IDLE = 0, SWEEP_WIND = 1, SWEEP = 2, SWEEP_END = 3, GRAB_WIND = 4, GRAB = 5, EMERGE = 6;
    public static final int LEN_EMERGE = 50;
    static final int[] LEN = {0, 30, 16, 20, 20, 80, 50};

    private static final EntityDataAccessor<Integer> STATE = SynchedEntityData.defineId(UnmadeArm.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> STATE_AT = SynchedEntityData.defineId(UnmadeArm.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> SIDE = SynchedEntityData.defineId(UnmadeArm.class, EntityDataSerializers.INT);

    int nextAttack;
    Entity held;
    float hurtWhileHolding;

    public UnmadeArm(EntityType<? extends UnmadeArm> type, Level level) {
        super(type, level);
        setNoGravity(true);
        noPhysics = true;
        makeParts(7, 2.2f, 2.2f);
    }

    @Override protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(STATE, EMERGE); b.define(STATE_AT, 0); b.define(SIDE, 1);
    }

    /** how long it takes to rise (with the Unmade it rises over the Unmade's own rise) */
    int emergeTicks = LEN[EMERGE];

    public void plant(Vec3 centre, int side, float facing) { plant(centre, side, facing, LEN[EMERGE]); }
    public void plant(Vec3 centre, int side, float facing, int riseTicks) {
        emergeTicks = riseTicks;
        setCentre(centre);
        Vec3 right = new Vec3(Math.cos(Math.toRadians(facing)), 0, Math.sin(Math.toRadians(facing)));
        Vec3 base = centre.add(right.scale(side * 6.6)).add(0, -0.3 - SUNK, 0);   // starts under the floor: it only ever rises
        moveTo(base.x, base.y, base.z, facing, 0);
        face(facing);
        entityData.set(SIDE, side);
        setBaseHealth(RiftConfig.f(RiftConfig.ARM_HP));
        setState(EMERGE);
        nextAttack = 60 + random.nextInt(60);
    }

    public int side() { return entityData.get(SIDE); }
    static final double SUNK = 16;
    public int state() { return entityData.get(STATE); }
    public float stateTime(float pt) { return (float) (level().getGameTime() - entityData.get(STATE_AT)) + pt; }
    void setState(int s) { entityData.set(STATE, s); entityData.set(STATE_AT, (int) level().getGameTime()); }

    // ---------- the pose ----------
    public static float[][] pose(int state, float st, float time, int sd) {
        float[] rx = new float[N], ry = new float[N], rz = new float[N];
        float w = (float) (2 * Math.PI * time / 120.0);
        for (int i = 0; i < N; i++) {
            float idleX = i == 0 ? (float) (-8 + 6 * Math.sin(w)) : (float) (-6 - 6 * Math.sin(2 * w + 0.5 * i + sd));
            float idleY = i == 0 ? (float) (10 * Math.sin(w) * sd) : 0;
            float idleZ = i == 0 ? 8 * sd : (float) (sd * 4 * Math.sin(w + 0.4 * i));
            float rearX = i == 0 ? 14 : 7, rearY = i == 0 ? -80 : 0;
            float lowX = i == 0 ? -80 : i >= N - 3 ? -2 : 0.6f;
            float grabX = i == 0 ? -28 : -7;
            float k;
            switch (state) {
                case SWEEP_WIND -> { k = Chain.ease(st / LEN[SWEEP_WIND]); rx[i] = Chain.lerp(idleX, rearX, k); ry[i] = Chain.lerp(idleY, rearY, k); rz[i] = idleZ * (1 - k); }
                case SWEEP -> {
                    k = Chain.ease(st / LEN[SWEEP]);
                    float in = Chain.ease(Math.min(1, st / 4f));
                    rx[i] = Chain.lerp(rearX, lowX, in); ry[i] = i == 0 ? Chain.lerp(-80, 80, k) : 0; rz[i] = 0;
                }
                case SWEEP_END -> { k = Chain.ease(st / LEN[SWEEP_END]); rx[i] = Chain.lerp(lowX, idleX, k); ry[i] = i == 0 ? Chain.lerp(80, idleY, k) : 0; rz[i] = idleZ * k; }
                case GRAB_WIND -> { k = Chain.ease(st / LEN[GRAB_WIND]); rx[i] = Chain.lerp(idleX, rearX, k); ry[i] = idleY * (1 - k); rz[i] = idleZ * (1 - k); }
                case GRAB -> {
                    k = Chain.ease(Math.min(1, st / 5f));
                    float squeeze = (float) (3 * Math.sin(st * 0.6 + i));
                    rx[i] = Chain.lerp(rearX, grabX, k) + squeeze; ry[i] = 0; rz[i] = 0;
                }
                default -> { rx[i] = idleX; ry[i] = idleY; rz[i] = idleZ; }
            }
        }
        return new float[][]{rx, ry, rz};
    }

    public float[][] pose(float pt) { return pose(state(), stateTime(pt), level().getGameTime() + pt, side()); }
    Chain chain() { float[][] p = pose(0); return Chain.of(p[0], p[1], p[2], SEG); }
    Vec3 world(Vector3f m) { return position().add(Chain.toWorld(m, getYRot(), SCALE)); }

    // ---------- the fight ----------
    @Override
    protected void serverTick(ServerLevel level) {
        hold();
        float t = stateTime(0);
        switch (state()) {
            case EMERGE -> {
                double y = floorY() - 0.3 - SUNK * (1 - Chain.ease(t / emergeTicks));
                setPos(getX(), y, getZ());
                if (t % 3 == 0) puff(ParticleTypes.REVERSE_PORTAL, position().add(0, 0.5, 0), 14, 1, 0.08);
                if (t == 1) sound(SoundEvents.WARDEN_EMERGE, 1.6f, 0.75f);
                if (t >= emergeTicks) setState(IDLE);
            }
            case IDLE -> {
                if (--nextAttack <= 0) {
                    LivingEntity target = nearestTarget(position(), 18);
                    if (target == null) { nextAttack = 15; break; }
                    face(Chain.yawTo(position(), target.position()));
                    boolean grab = dist2D(target.position(), position()) < 13 && random.nextFloat() < 0.4f;
                    setState(grab ? GRAB_WIND : SWEEP_WIND);
                    held = grab ? target : null;
                    sound(SoundEvents.WARDEN_ROAR, 1f, 1.2f);
                }
            }
            case SWEEP_WIND -> {
                eyeFlare(level);
                if (t >= LEN[SWEEP_WIND]) { setState(SWEEP); forgetHits(); sound(SoundEvents.PLAYER_ATTACK_SWEEP, 2f, 0.4f); }
            }
            case SWEEP -> {
                sweepHits(level);
                if (t >= LEN[SWEEP]) setState(SWEEP_END);
            }
            case SWEEP_END -> { if (t >= LEN[SWEEP_END]) { setState(IDLE); nextAttack = 60 + random.nextInt(60); } }
            case GRAB_WIND -> {
                eyeFlare(level);
                if (held != null) face(Chain.yawTo(position(), held.position()));
                if (t >= LEN[GRAB_WIND]) {
                    if (held instanceof LivingEntity le && le.isAlive() && dist2D(le.position(), position()) < 15) {
                        setState(GRAB); hurtWhileHolding = 0;
                        sound(SoundEvents.WARDEN_ATTACK_IMPACT, 1.5f, 0.7f);
                    } else { held = null; setState(IDLE); nextAttack = 30; }
                }
            }
            case GRAB -> {
                if (!(held instanceof LivingEntity le) || !le.isAlive()) { release(); break; }
                Chain c = chain();
                Vec3 tip = world(c.joints[N]);
                le.teleportTo(tip.x, tip.y - 1.2, tip.z);
                le.setDeltaMovement(Vec3.ZERO);
                le.fallDistance = 0;
                if (le instanceof ServerPlayer sp) sp.connection.teleport(tip.x, tip.y - 1.2, tip.z, sp.getYRot(), sp.getXRot());
                if ((int) t % 20 == 10) { forgetHits(); strike(le, RiftConfig.f(RiftConfig.ARM_GRAB), null, 5); }
                if ((int) t % 4 == 0) level.sendParticles(dust(VIOLET, BLACK, 1.4f), tip.x, tip.y - 0.6, tip.z, 6, 0.4, 0.6, 0.4, 0);
                if (t >= LEN[GRAB] || hurtWhileHolding >= getMaxHealth() * 0.12f) release();
            }
        }
    }

    void release() {
        if (held instanceof LivingEntity le) {
            le.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.SLOW_FALLING, 40, 0, false, false));
            sound(SoundEvents.WARDEN_HURT, 1f, 0.6f);
        }
        held = null;
        setState(IDLE);
        nextAttack = 50 + random.nextInt(50);
    }

    void face(float yaw) { setYRot(yaw); setYBodyRot(yaw); setYHeadRot(yaw); }

    void eyeFlare(ServerLevel level) {
        Vec3 eye = world(chain().along(11, 0.5f));
        level.sendParticles(dust(WHITE, VIOLET, 2.4f), eye.x, eye.y, eye.z, 3, 0.3, 0.3, 0.3, 0);
        level.sendParticles(ParticleTypes.END_ROD, eye.x, eye.y, eye.z, 1, 0.2, 0.2, 0.2, 0.02);
    }

    /** anyone close to the low-swinging arm, with their feet near the floor (a well-timed jump clears it) */
    void sweepHits(ServerLevel level) {
        Chain c = chain();
        Vec3[] j = new Vec3[N + 1];
        for (int i = 0; i <= N; i++) j[i] = world(c.joints[i]);
        for (int i = 2; i <= N; i += 2) level.sendParticles(dust(VIOLET, BLACK, 2f), j[i].x, j[i].y, j[i].z, 2, 0.3, 0.3, 0.3, 0);
        for (LivingEntity e : targets()) {
            if (e.getY() > floorY() + 1.1) continue;
            for (int i = 1; i < N; i++) {
                if (segDist(e.position(), j[i], j[i + 1]) < 1.5) {
                    Vec3 away = e.position().subtract(position()); away = new Vec3(away.x, 0, away.z).normalize();
                    strike(e, RiftConfig.f(RiftConfig.ARM_SWEEP), away.scale(1.1).add(0, 0.5, 0), 20);
                    break;
                }
            }
        }
    }

    static double segDist(Vec3 p, Vec3 a, Vec3 b) {
        double ax = a.x, az = a.z, dx = b.x - ax, dz = b.z - az, L = dx * dx + dz * dz;
        double f = L < 1e-6 ? 0 : Math.max(0, Math.min(1, ((p.x - ax) * dx + (p.z - az) * dz) / L));
        double qx = ax + dx * f - p.x, qz = az + dz * f - p.z;
        return Math.sqrt(qx * qx + qz * qz);
    }

    @Override
    public boolean hurt(DamageSource s, float amount) {
        if (s.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) return super.hurt(s, amount);   // /kill, the void
        if (state() == EMERGE) return false;
        boolean hit = super.hurt(s, amount);
        if (hit && state() == GRAB) hurtWhileHolding += amount;
        return hit;
    }

    @Override
    protected void placeParts() {
        Chain c = chain();
        for (int k = 0; k < parts.length; k++) parts[k].place(world(c.along(1 + k * 2, 0.5f)));
    }
    @Override public boolean partsActive() { return state() != EMERGE && deathTime == 0; }
    @Override protected double drawReach() { return 22; }

    @Override
    protected void tickDeath() {
        deathTime++;
        if (deathTime == 1) { if (held != null) release(); sound(SoundEvents.WARDEN_DEATH, 1.6f, 0.8f); }
        setPos(getX(), getY() - 0.35, getZ());
        if (deathTime % 2 == 0 && level() instanceof ServerLevel sl)
            sl.sendParticles(ParticleTypes.REVERSE_PORTAL, getX(), floorY() + 1, getZ(), 24, 1.2, 1.5, 1.2, 0.1);
        if (deathTime >= 40 && !level().isClientSide) remove(RemovalReason.KILLED);
    }

    @Override public void registerControllers(AnimatableManager.ControllerRegistrar c) {}
}
