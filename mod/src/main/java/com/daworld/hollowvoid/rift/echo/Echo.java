package com.daworld.hollowvoid.rift.echo;

import com.daworld.hollowvoid.ModRegistry;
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
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;

import java.util.UUID;

/**
 * The Echo: a hollow knight of void that fights like a player, with a scythe like yours.
 *   Slash - a wide swing in front of it.            Step - it blinks through you twice, leaving afterimages.
 *   Reap  - it spins; two rings race out across the floor (jump them).
 *   Parry - it guards for 3 s; hit it then and half the blow comes back to you, and it counters.
 *   Below half health: Mirror - darkness pulses and three translucent clones join it (they come back 10 s after dying).
 */
public class Echo extends RiftBoss {
    public static final float SCALE = 2f;
    public static final int WALK = 0, SLASH = 1, STEP_WIND = 2, STEP = 3, REAP = 4, PARRY = 5, ENTER = 6;
    static final int[] LEN = {0, 18, 10, 6, 52, 60, 40};

    private static final EntityDataAccessor<Integer> ACT = SynchedEntityData.defineId(Echo.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> ACT_AT = SynchedEntityData.defineId(Echo.class, EntityDataSerializers.INT);

    int nextMove = 40, stepsLeft, nextPulse, party = 1;
    Vec3 stepFrom, stepTo;
    final UUID[] clones = new UUID[3];
    final long[] cloneDue = new long[3];
    boolean mirrored;

    public Echo(EntityType<? extends Echo> type, Level level) {
        super(type, level);
        if (!isClone()) useBar("The Echo");
    }

    public boolean isClone() { return false; }
    protected float scale() { return SCALE; }

    @Override protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(ACT, ENTER); b.define(ACT_AT, 0);
    }

    public static Echo begin(ServerLevel level, Vec3 centre, int players) {
        Echo e = new Echo(ModRegistry.ECHO.get(), level);
        e.setCentre(centre);
        e.moveTo(centre.x, centre.y, centre.z + 8, 180, 0);
        e.setBaseHealth(RiftConfig.f(RiftConfig.ECHO_HP));
        e.party = Math.max(1, players);
        e.scaleForParty(e.party);
        e.setMain();
        level.addFreshEntity(e);
        e.act(ENTER);
        level.sendParticles(ParticleTypes.REVERSE_PORTAL, e.getX(), e.getY() + 2, e.getZ(), 120, 0.8, 2, 0.8, 0.3);
        e.sound(SoundEvents.ENDERMAN_TELEPORT, 2f, 0.4f);
        return e;
    }

    public int act() { return entityData.get(ACT); }
    public int actAt() { return entityData.get(ACT_AT); }
    public float actTime(float pt) { return (float) (level().getGameTime() - actAt()) + pt; }
    public void act(int a) { entityData.set(ACT, a); entityData.set(ACT_AT, (int) level().getGameTime()); forgetHits(); }

    // ---------- moving like a player: walk at you, stay on the arena ----------
    void face(Vec3 at) {
        float y = Chain.yawTo(position(), at);
        setYRot(y); setYBodyRot(y); setYHeadRot(y);
    }
    void walk(Vec3 to, double speed) {
        Vec3 d = to.subtract(position()).multiply(1, 0, 1);
        double len = d.length();
        Vec3 v = len < 0.1 ? Vec3.ZERO : d.scale(Math.min(speed, len) / len);
        Vec3 next = position().add(v);
        if (dist2D(next, centre()) > ARENA_R - 1.5) v = Vec3.ZERO;          // it never walks off the edge
        setDeltaMovement(v.x, getDeltaMovement().y, v.z);
    }
    void stop() { setDeltaMovement(0, getDeltaMovement().y, 0); }

    // ---------- the fight ----------
    @Override
    protected void serverTick(ServerLevel level) {
        if (getY() < floorY() - 6) { setPos(centre().x, floorY() + 1, centre().z); setDeltaMovement(Vec3.ZERO); }   // fell off somehow: back to the middle
        float t = actTime(0);
        LivingEntity target = nearestTarget(position(), 40);
        switch (act()) {
            case ENTER -> { stop(); if (target != null) face(target.position()); if (t >= LEN[ENTER]) act(WALK); }
            case WALK -> {
                if (target == null) { stop(); break; }
                face(target.position());
                double d = distanceTo(target);
                walk(target.position(), d > 8 ? 0.32 : 0.24);
                if (--nextMove <= 0) choose(target, d);
                else if (d < 3.2 && nextMove < 30) { act(SLASH); stop(); }
            }
            case SLASH -> {
                stop();
                if (t < 6 && target != null) face(target.position());
                if (t == 4) sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.5f, 0.6f);
                if (t == 9) slash(level, 3.8, 100, isClone() ? RiftConfig.f(RiftConfig.CLONE_SLASH) : RiftConfig.f(RiftConfig.SLASH));
                if (t >= LEN[SLASH]) { act(WALK); nextMove = Math.max(nextMove, 10); }
            }
            case STEP_WIND -> {
                stop();
                if (target != null && t < 8) {
                    face(target.position());
                    Vec3 dir = target.position().subtract(position()).multiply(1, 0, 1).normalize();
                    stepFrom = position();
                    stepTo = clampToArena(target.position().add(dir.scale(4)));
                }
                if (stepTo != null) floorLine(stepFrom, stepTo, 1.2, VIOLET, 1.4f, 2);
                if (t >= LEN[STEP_WIND]) { act(STEP); sound(SoundEvents.ENDERMAN_TELEPORT, 2f, 1.4f); }
            }
            case STEP -> {
                if (stepFrom == null || stepTo == null) { act(WALK); break; }
                float k = Math.min(1, (t + 1) / LEN[STEP]);
                Vec3 p = stepFrom.lerp(stepTo, k);
                setPos(p.x, p.y, p.z); stop();
                level.sendParticles(dust(VIOLET, BLACK, 2.4f), p.x, p.y + 1.5, p.z, 8, 0.4, 1.2, 0.4, 0);   // its afterimage
                level.sendParticles(ParticleTypes.REVERSE_PORTAL, p.x, p.y + 1.5, p.z, 6, 0.3, 1, 0.3, 0.05);
                Vec3 dir = stepTo.subtract(stepFrom).normalize();
                for (LivingEntity e : targets())
                    if (e.position().distanceTo(p) < 1.8 + e.getBbWidth() / 2) strike(e, RiftConfig.f(RiftConfig.STEP), dir.scale(0.6).add(0, 0.4, 0), 20);
                if (t >= LEN[STEP]) {
                    if (--stepsLeft > 0) act(STEP_WIND);
                    else { act(WALK); nextMove = 40 + random.nextInt(30); }
                }
            }
            case REAP -> {
                stop();
                if (t == 18) sound(SoundEvents.WARDEN_SONIC_CHARGE, 2f, 0.8f);
                if (t >= 20 && t < 24) level.sendParticles(dust(WHITE, VIOLET, 2f), getX(), getY() + 1.4, getZ(), 30, 2.5, 0.3, 2.5, 0);
                ring(level, t - 24, 0);
                ring(level, t - 34, 1);
                if (t >= LEN[REAP] + 6) { act(WALK); nextMove = 50 + random.nextInt(40); }
            }
            case PARRY -> {
                stop();
                if (target != null) face(target.position());
                if ((int) t % 4 == 0) level.sendParticles(dust(WHITE, VIOLET, 1.2f), getX(), getY() + 2.2, getZ(), 6, 0.9, 1.2, 0.9, 0);
                if (t >= LEN[PARRY]) { act(WALK); nextMove = 30 + random.nextInt(30); }
            }
        }
        if (!isClone()) mirror(level);
    }

    void choose(LivingEntity target, double d) {
        if (isClone()) { act(d < 4 ? SLASH : WALK); nextMove = 20; return; }
        float r = random.nextFloat();
        if (d > 7 || r < 0.3f) { stepsLeft = 2; act(STEP_WIND); }
        else if (r < 0.6f) act(REAP);
        else if (r < 0.8f) act(PARRY);
        else act(SLASH);
        stop();
        nextMove = 60;
    }

    Vec3 clampToArena(Vec3 p) {
        Vec3 c = centre(), d = p.subtract(c).multiply(1, 0, 1);
        double r = ARENA_R - 2;
        if (d.length() > r) d = d.normalize().scale(r);
        return new Vec3(c.x + d.x, floorY(), c.z + d.z);
    }

    void slash(ServerLevel level, double reach, double cone, float damage) {
        Vec3 f = Chain.front(getYRot());
        float s = scale() / SCALE;
        for (int i = -6; i <= 6; i++) {                                    // the arc of the swing
            double a = Math.toRadians(i * cone / 12);
            Vec3 d = new Vec3(f.x * Math.cos(a) - f.z * Math.sin(a), 0, f.x * Math.sin(a) + f.z * Math.cos(a));
            Vec3 p = position().add(d.scale(reach * 0.8 * s)).add(0, 1.4 * s, 0);
            level.sendParticles(dust(WHITE, VIOLET, 1.8f), p.x, p.y, p.z, 2, 0.1, 0.1, 0.1, 0);
            level.sendParticles(ParticleTypes.SWEEP_ATTACK, p.x, p.y, p.z, i % 3 == 0 ? 1 : 0, 0, 0, 0, 0);
        }
        for (LivingEntity e : targets()) {
            Vec3 to = e.position().subtract(position()).multiply(1, 0, 1);
            if (to.length() > reach * s + e.getBbWidth() / 2) continue;
            double ang = Math.toDegrees(Math.acos(Mth.clamp(to.normalize().dot(f), -1, 1)));
            if (ang <= cone / 2 || to.length() < 1) strike(e, damage, f.scale(0.7).add(0, 0.3, 0), 10);
        }
    }

    /** a ring racing out over the floor: anyone on the ground where it passes is hit */
    void ring(ServerLevel level, float age, int which) {
        if (age < 0 || age > 20) return;
        double r = 0.5 * age;
        if (age == 0) { sound(SoundEvents.PLAYER_ATTACK_SWEEP, 2f, 0.5f); forgetHits(); }
        int n = (int) (r * 5) + 6;
        for (int i = 0; i < n; i++) {
            double a = i * Math.PI * 2 / n;
            level.sendParticles(dust(which == 0 ? WHITE : VIOLET, DEEP, 1.6f), getX() + Math.sin(a) * r, floorY() + 0.25, getZ() + Math.cos(a) * r, 1, 0, 0.05, 0, 0);
        }
        for (LivingEntity e : targets()) {
            double d = dist2D(e.position(), position());
            if (Math.abs(d - r) < 0.7 + e.getBbWidth() / 2 && e.getY() < floorY() + 0.6) {
                Vec3 out = e.position().subtract(position()).multiply(1, 0, 1);
                out = out.lengthSqr() < 1e-4 ? new Vec3(1, 0, 0) : out.normalize();
                strike(e, RiftConfig.f(RiftConfig.REAP), out.scale(0.8).add(0, 0.4, 0), 8);
            }
        }
    }

    // ---------- the mirror phase ----------
    void mirror(ServerLevel level) {
        if (getHealth() > getMaxHealth() * 0.5f) return;
        if (!mirrored) {
            mirrored = true;
            sound(SoundEvents.ILLUSIONER_MIRROR_MOVE, centre(), 3f, 0.6f);
            for (int i = 0; i < 3; i++) spawnClone(level, i);
        }
        if (--nextPulse <= 0) {
            nextPulse = 200;
            for (LivingEntity e : targets()) e.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 100, 0, false, false));
        }
        long now = level.getGameTime();
        for (int i = 0; i < 3; i++) {
            if (clones[i] != null && level.getEntity(clones[i]) instanceof EchoClone c && c.isAlive()) continue;
            if (cloneDue[i] == 0) cloneDue[i] = now + 200;
            else if (now >= cloneDue[i]) spawnClone(level, i);
        }
    }

    void spawnClone(ServerLevel level, int i) {
        EchoClone c = new EchoClone(ModRegistry.ECHO_CLONE.get(), level);
        c.setCentre(centre());
        double a = i * Math.PI * 2 / 3 + random.nextDouble();
        Vec3 p = centre().add(Math.sin(a) * 10, 0, Math.cos(a) * 10);
        c.moveTo(p.x, p.y, p.z, 0, 0);
        c.setBaseHealth(RiftConfig.f(RiftConfig.CLONE_HP));
        level.addFreshEntity(c);
        c.act(ENTER);
        level.sendParticles(ParticleTypes.REVERSE_PORTAL, p.x, p.y + 1.5, p.z, 60, 0.5, 1.2, 0.5, 0.2);
        clones[i] = c.getUUID();
        cloneDue[i] = 0;
    }

    @Override
    public boolean hurt(DamageSource s, float amount) {
        if (s.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) return super.hurt(s, amount);   // /kill, the void
        if (act() == ENTER) return false;
        if (act() == PARRY && s.getEntity() instanceof LivingEntity attacker && attacker != this && !level().isClientSide) {
            float back = Math.min(60, amount * 0.5f);                       // its guard turns the blow around
            Vec3 away = attacker.position().subtract(position()).multiply(1, 0, 1);
            away = away.lengthSqr() < 1e-4 ? new Vec3(1, 0, 0) : away.normalize();
            forgetHits();
            strike(attacker, back, away.scale(0.9).add(0, 0.4, 0), 0);
            sound(SoundEvents.SHIELD_BLOCK, 2f, 0.6f);
            if (level() instanceof ServerLevel sl) sl.sendParticles(ParticleTypes.FLASH, getX(), getY() + 2, getZ(), 1, 0, 0, 0, 0);
            act(SLASH);
            return false;
        }
        return super.hurt(s, amount);
    }

    @Override
    protected void tickDeath() {
        deathTime++;
        stop();
        if (deathTime == 1 && level() instanceof ServerLevel sl && !isClone()) {
            Vec3 c = centre();
            for (EchoClone e : sl.getEntitiesOfClass(EchoClone.class, new AABB(c, c).inflate(40))) e.kill();
            sound(SoundEvents.WITHER_DEATH, 2f, 1.2f);
        }
        if (level() instanceof ServerLevel sl && deathTime % 3 == 0)
            sl.sendParticles(ParticleTypes.REVERSE_PORTAL, getX(), getY() + 1.5, getZ(), 10, 0.5, 1.2, 0.5, 0.1);
        if (deathTime >= (isClone() ? 20 : 45) && !level().isClientSide) remove(RemovalReason.KILLED);
    }

    @Override public void addAdditionalSaveData(CompoundTag t) { super.addAdditionalSaveData(t); t.putInt("DwParty", party); }
    @Override public void readAdditionalSaveData(CompoundTag t) { super.readAdditionalSaveData(t); party = Math.max(1, t.getInt("DwParty")); }

    // ---------- animation: the synced action picks the clip ----------
    static final RawAnimation IDLE = RawAnimation.begin().thenLoop("idle"), WALK_A = RawAnimation.begin().thenLoop("walk"),
            SLASH_A = RawAnimation.begin().thenPlay("slash"), STEP_A = RawAnimation.begin().thenPlayAndHold("step"),
            REAP_A = RawAnimation.begin().thenPlay("reap"), PARRY_A = RawAnimation.begin().thenLoop("parry"),
            DEATH_A = RawAnimation.begin().thenPlayAndHold("death");
    private int seenAt = -1;

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar c) {
        c.add(new AnimationController<>(this, "main", 3, s -> {
            if (deathTime > 0 || isDeadOrDying()) return s.setAndContinue(DEATH_A);
            int a = act();
            if (actAt() != seenAt && a != WALK) { seenAt = actAt(); s.getController().forceAnimationReset(); }
            return switch (a) {
                case SLASH -> s.setAndContinue(SLASH_A);
                case STEP_WIND, STEP -> s.setAndContinue(STEP_A);
                case REAP -> s.setAndContinue(REAP_A);
                case PARRY -> s.setAndContinue(PARRY_A);
                default -> s.setAndContinue(s.isMoving() || getDeltaMovement().horizontalDistanceSqr() > 1e-3 ? WALK_A : IDLE);
            };
        }));
    }
}
