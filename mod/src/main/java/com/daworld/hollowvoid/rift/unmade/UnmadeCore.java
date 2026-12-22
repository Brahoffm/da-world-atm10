package com.daworld.hollowvoid.rift.unmade;

import com.daworld.hollowvoid.ModRegistry;
import com.daworld.hollowvoid.rift.Chain;
import com.daworld.hollowvoid.rift.RiftBoss;
import com.daworld.hollowvoid.rift.RiftConfig;
import com.daworld.hollowvoid.rift.VoidOrb;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import software.bernie.geckolib.animation.AnimatableManager;

import java.util.List;
import java.util.UUID;

/**
 * The Unmade itself. It runs the whole fight:
 *   Phase 1 - it waits under the arena while its eight edge tentacles fight; the boss bar is their health.
 *   Phase 2 - when the last falls it rises through the arena's heart (7 s, unhurtable) with its two arms.
 *     Gaze: the great eye locks on someone (2 s glow), then fires a beam where they stood.
 *     Maw: it spits void orbs that leave damaging pools.
 *     While an arm lives it takes a quarter damage. A dead arm grows back 10 s later.
 *     Below 30%: its lesser eyes fire bolts, and two edge tentacles come back.
 */
public class UnmadeCore extends RiftBoss {
    public static final float SCALE = 1.7f;
    public static final int SUBMERGED = 0, RISING = 1, FIGHT = 2, GAZE_CHARGE = 3, GAZE_FIRE = 4, MAW = 5;
    public static final int RISE_TICKS = 140;
    static final int ARM_RESPAWN = 200;
    /** the great eye and the maw at rest, in model texels */
    static final Vector3f EYE = new Vector3f(0, 119, -25.5f), MOUTH = new Vector3f(0, 89, -24);

    private static final EntityDataAccessor<Integer> STATE = SynchedEntityData.defineId(UnmadeCore.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> STATE_AT = SynchedEntityData.defineId(UnmadeCore.class, EntityDataSerializers.INT);

    final UUID[] arms = new UUID[2];
    final long[] armDue = new long[2];
    int nextAttack, nextBolt;
    boolean secondWave;
    LivingEntity gazeTarget;
    Vec3 beamFrom, beamDir;
    int party = 1;

    public UnmadeCore(EntityType<? extends UnmadeCore> type, Level level) {
        super(type, level);
        setNoGravity(true);
        noPhysics = true;
        useBar("The Unmade");
    }

    @Override protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(STATE, SUBMERGED); b.define(STATE_AT, 0);
    }

    public int state() { return entityData.get(STATE); }
    public float stateTime(float pt) { return (float) (level().getGameTime() - entityData.get(STATE_AT)) + pt; }
    void setState(int s) { entityData.set(STATE, s); entityData.set(STATE_AT, (int) level().getGameTime()); }

    /** start the fight in the arena around `centre` for `players` fighters */
    public static UnmadeCore begin(ServerLevel level, Vec3 centre, int players) {
        UnmadeCore c = new UnmadeCore(ModRegistry.UNMADE_CORE.get(), level);
        c.setCentre(centre);
        c.moveTo(centre.x, centre.y - 30, centre.z, 180, 0);
        c.setBaseHealth(RiftConfig.f(RiftConfig.UNMADE_HP));
        c.party = Math.max(1, players);
        c.scaleForParty(c.party);
        c.setMain();
        c.setInvisible(true);
        level.addFreshEntity(c);
        for (int k = 0; k < 8; k++) c.tentacle(level, k * 45 + 22.5, k);
        return c;
    }

    void tentacle(ServerLevel level, double angle, int seed) {
        UnmadeTentacle t = new UnmadeTentacle(ModRegistry.UNMADE_TENTACLE.get(), level);
        t.plant(centre(), angle, seed);
        t.scaleForParty(party);
        level.addFreshEntity(t);
    }

    List<UnmadeTentacle> tentacles() {
        Vec3 c = centre();
        return level().getEntitiesOfClass(UnmadeTentacle.class, new AABB(c, c).inflate(40), Entity::isAlive);
    }

    @Override
    protected float barProgress() {
        if (state() == SUBMERGED) {                                          // all eight tentacles' health, the dead counting as 0
            float hp = 0;
            for (UnmadeTentacle t : tentacles()) hp += t.getHealth();
            float each = RiftConfig.f(RiftConfig.TENTACLE_HP) * (1 + 0.5f * (party - 1));
            return hp / (8 * each);
        }
        return super.barProgress();
    }

    // ---------- the fight ----------
    @Override
    protected void serverTick(ServerLevel level) {
        hold();
        float t = stateTime(0);
        switch (state()) {
            case SUBMERGED -> {
                if (tickCount > 60 && tentacles().isEmpty()) {
                    setState(RISING);
                    for (int s = 0; s < 2; s++) spawnArm(level, s, RISE_TICKS);           // its arms rise with it
                    setInvisible(false);
                    for (LivingEntity e : targets()) e.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.DARKNESS, 60, 0, false, false));
                    sound(SoundEvents.WITHER_SPAWN, centre(), 3f, 0.5f);
                }
            }
            case RISING -> {
                double y = floorY() - 22 + 22 * Chain.ease(t / RISE_TICKS);
                setPos(centre().x, y, centre().z);
                cracks(level, t);
                if ((int) t % 20 == 0) sound(SoundEvents.WARDEN_EMERGE, centre(), 3f, 0.4f + t / 400f);
                if (t >= RISE_TICKS) {
                    setState(FIGHT);
                    nextAttack = 80;
                    sound(SoundEvents.ENDER_DRAGON_GROWL, centre(), 3f, 0.5f);
                }
            }
            case FIGHT -> {
                tendArms(level);
                lowHealth(level);
                if (--nextAttack <= 0) {
                    LivingEntity target = randomTarget();
                    if (target == null) { nextAttack = 20; break; }
                    if (random.nextFloat() < 0.55f) { gazeTarget = target; setState(GAZE_CHARGE); sound(SoundEvents.ELDER_GUARDIAN_AMBIENT, 2.5f, 0.5f); }
                    else { setState(MAW); sound(SoundEvents.RAVAGER_ROAR, 2.5f, 0.45f); }
                }
            }
            case GAZE_CHARGE -> {
                tendArms(level); lowHealth(level);
                if (gazeTarget == null || !gazeTarget.isAlive()) { setState(FIGHT); nextAttack = 20; break; }
                float want = Chain.yawTo(position(), gazeTarget.position());
                float yaw = getYRot() + Mth.clamp(Mth.wrapDegrees(want - getYRot()), -5, 5);
                face(yaw);
                Vec3 eye = eye();
                Vec3 to = gazeTarget.position().add(0, 1, 0);
                Vec3 d = to.subtract(eye);
                int n = (int) (d.length() * 1.5);
                for (int i = 0; i < n; i += 2) {
                    Vec3 p = eye.add(d.scale(i / (double) n));
                    level.sendParticles(dust(VIOLET, DEEP, 0.7f + t / 60f), p.x, p.y, p.z, 1, 0.02, 0.02, 0.02, 0);
                }
                level.sendParticles(dust(WHITE, VIOLET, 3f), eye.x, eye.y, eye.z, 4, 0.5, 0.5, 0.5, 0);
                if (t >= 40) {
                    beamFrom = eye; beamDir = d.normalize();
                    setState(GAZE_FIRE); forgetHits();
                    sound(SoundEvents.WARDEN_SONIC_BOOM, 3f, 0.6f);
                }
            }
            case GAZE_FIRE -> {
                tendArms(level); lowHealth(level);
                for (double s = 1; s < 42; s += 0.7) {
                    Vec3 p = beamFrom.add(beamDir.scale(s));
                    level.sendParticles(dust(WHITE, VIOLET, 2.6f), p.x, p.y, p.z, 1, 0.12, 0.12, 0.12, 0);
                    if (p.y < floorY()) { level.sendParticles(ParticleTypes.SONIC_BOOM, p.x, floorY() + 0.2, p.z, 1, 0, 0, 0, 0); break; }
                }
                for (LivingEntity e : targets()) {
                    Vec3 c = e.position().add(0, e.getBbHeight() / 2, 0).subtract(beamFrom);
                    double along = c.dot(beamDir);
                    if (along < 0) continue;
                    if (c.subtract(beamDir.scale(along)).length() < 1.3 + e.getBbWidth() / 2)
                        strike(e, RiftConfig.f(RiftConfig.GAZE), beamDir.scale(0.8).add(0, 0.3, 0), 10);
                }
                if (t >= 24) { setState(FIGHT); nextAttack = 70 + random.nextInt(50); }
            }
            case MAW -> {
                tendArms(level); lowHealth(level);
                if (t >= 12 && t <= 24 && (int) t % 4 == 0) {
                    LivingEntity target = randomTarget();
                    if (target != null) {
                        Vec3 land = target.position().add((random.nextDouble() - .5) * 3, 0, (random.nextDouble() - .5) * 3);
                        VoidOrb.lob(this, mouth(), land, 30, RiftConfig.f(RiftConfig.ORB));
                        sound(SoundEvents.WARDEN_SONIC_CHARGE, 1.5f, 1.6f);
                    }
                }
                if (t >= 30) { setState(FIGHT); nextAttack = 60 + random.nextInt(50); }
            }
        }
    }

    void face(float yaw) { setYRot(yaw); setYBodyRot(yaw); setYHeadRot(yaw); }
    public Vec3 eye() { return position().add(Chain.toWorld(EYE, getYRot(), SCALE)); }
    public Vec3 mouth() { return position().add(Chain.toWorld(MOUTH, getYRot(), SCALE)); }

    void cracks(ServerLevel level, float t) {
        Vec3 c = centre();
        for (int k = 0; k < 12; k++) {
            double a = k * Math.PI / 6 + 0.12, r = 1.5 + random.nextDouble() * (2 + t / 20);
            level.sendParticles(dust(VIOLET, BLACK, 2f), c.x + Math.sin(a) * r, floorY() + 0.1, c.z + Math.cos(a) * r, 1, 0.1, 0, 0.1, 0);
        }
        level.sendParticles(ParticleTypes.REVERSE_PORTAL, c.x, floorY() + 1, c.z, 30, 2.5, 1, 2.5, 0.2);
        if ((int) t % 10 == 0) level.sendParticles(ParticleTypes.EXPLOSION, c.x, floorY() + 0.5, c.z, 2, 2, 0.2, 2, 0);
    }

    void spawnArm(ServerLevel level, int s) { spawnArm(level, s, UnmadeArm.LEN_EMERGE); }
    void spawnArm(ServerLevel level, int s, int riseTicks) {
        UnmadeArm a = new UnmadeArm(ModRegistry.UNMADE_ARM.get(), level);
        a.plant(centre(), s == 0 ? -1 : 1, 0, riseTicks);
        a.scaleForParty(party);
        level.addFreshEntity(a);
        arms[s] = a.getUUID();
        armDue[s] = 0;
    }

    boolean armAlive(int s) {
        if (arms[s] == null || !(level() instanceof ServerLevel sl)) return false;
        Entity e = sl.getEntity(arms[s]);
        return e instanceof UnmadeArm a && a.isAlive();
    }
    public boolean anyArm() { return armAlive(0) || armAlive(1); }

    void tendArms(ServerLevel level) {
        long now = level.getGameTime();
        for (int s = 0; s < 2; s++) {
            if (armAlive(s)) continue;
            if (armDue[s] == 0) armDue[s] = now + ARM_RESPAWN;
            else if (now >= armDue[s]) spawnArm(level, s);
        }
    }

    void lowHealth(ServerLevel level) {
        if (getHealth() > getMaxHealth() * 0.3f) return;
        if (!secondWave) {
            secondWave = true;
            double a = random.nextDouble() * 360;
            tentacle(level, a, 11); tentacle(level, a + 180, 12);
            sound(SoundEvents.WARDEN_ROAR, centre(), 3f, 0.5f);
        }
        if (--nextBolt <= 0) {
            nextBolt = 50;
            LivingEntity target = randomTarget();
            if (target != null) {
                Vec3 from = eye().add((random.nextDouble() - .5) * 5, (random.nextDouble() - .5) * 4, (random.nextDouble() - .5) * 5);
                VoidOrb.bolt(this, from, target.position().add(0, 1, 0), 1.1, RiftConfig.f(RiftConfig.ORB) * 0.6f);
                sound(SoundEvents.SHULKER_SHOOT, from, 1.5f, 0.6f);
            }
        }
    }

    @Override
    public boolean hurt(DamageSource s, float amount) {
        if (s.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) return super.hurt(s, amount);   // /kill, the void
        if (state() == SUBMERGED || state() == RISING) return false;
        if (anyArm()) amount *= 0.25f;                                       // its arms shield it
        return super.hurt(s, amount);
    }

    // ---------- the end: it sinks back into the crack, and everything it grew dies with it ----------
    @Override
    protected void tickDeath() {
        deathTime++;
        if (deathTime == 1 && level() instanceof ServerLevel sl) {
            Vec3 c = centre();
            for (Entity e : sl.getEntitiesOfClass(RiftBoss.class, new AABB(c, c).inflate(40), e -> e != this)) e.kill();
            sound(SoundEvents.WITHER_DEATH, c, 3f, 0.5f);
        }
        setPos(getX(), getY() - 0.3, getZ());
        if (level() instanceof ServerLevel sl && deathTime % 2 == 0) cracks(sl, 100);
        if (deathTime >= 70 && !level().isClientSide) remove(RemovalReason.KILLED);
    }

    /** risen, for its picture in the guide book */
    public void pose() { setState(FIGHT); }
    @Override public boolean isInvisible() { return state() == SUBMERGED || super.isInvisible(); }
    @Override public boolean isPickable() { return state() >= FIGHT; }
    @Override protected double drawReach() { return 24; }

    @Override public void addAdditionalSaveData(CompoundTag t) { super.addAdditionalSaveData(t); t.putInt("DwParty", party); }
    @Override public void readAdditionalSaveData(CompoundTag t) { super.readAdditionalSaveData(t); party = Math.max(1, t.getInt("DwParty")); }
    @Override public void registerControllers(AnimatableManager.ControllerRegistrar c) {}
}
