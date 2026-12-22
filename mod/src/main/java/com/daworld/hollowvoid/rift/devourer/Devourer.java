package com.daworld.hollowvoid.rift.devourer;

import com.daworld.hollowvoid.ModRegistry;
import com.daworld.hollowvoid.rift.Chain;
import com.daworld.hollowvoid.rift.RiftBoss;
import com.daworld.hollowvoid.rift.RiftConfig;
import com.daworld.hollowvoid.rift.VoidOrb;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animation.AnimatableManager;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

/**
 * The Devourer: a void wyrm, about 37 blocks long, that swims the dark around the arena. Only its head can be hurt
 * (it is this entity; the body is drawn along the path the head has taken, and crushes whoever it touches).
 *   Coil   - it circles just past the rim, rising over it and sinking under it, spitting Starfall orbs.
 *   Breach - a rift line glows across the floor; it bursts out of the void and arcs over the arena along it,
 *            and the line erupts behind it.
 *   Maw    - its head lands on the rim and inhales, dragging players toward the black hole in its throat.
 *   Below half health: Eclipse - darkness pulses, breaches come in crossing pairs, the Maw pulls harder and orbs rain.
 */
public class Devourer extends RiftBoss {
    public static final float SCALE = 2.2f;
    public static final int SEGMENTS = 29;
    /** where each body segment sits behind the head, in blocks along its path */
    public static double segmentAt(int i) { return (16 + (i - 1) * 9) * SCALE / 16.0; }       // scales 10 long, 9 apart: they overlap, so bends stay closed
    static final double LENGTH = segmentAt(SEGMENTS) + 1;

    public static final int ENTER = 0, COIL = 1, BREACH_GO = 2, BREACH_RUN = 3, MAW_GO = 4, MAW = 5, LEAVE = 6;
    private static final EntityDataAccessor<Integer> MODE = SynchedEntityData.defineId(Devourer.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> MODE_AT = SynchedEntityData.defineId(Devourer.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> FACE = SynchedEntityData.defineId(Devourer.class, EntityDataSerializers.FLOAT);

    /** the head's recent positions, newest first: the body follows them (kept on both sides) */
    public final ArrayDeque<Vec3> trail = new ArrayDeque<>();
    Vec3 vel = Vec3.ZERO;
    int modeLen, nextOrb, breachesLeft, nextPulse;
    double coilDir = 1, coilPhase;
    Vec3 lineA, lineB, runStart, runApex, runEnd, mawAt, mawOut;
    int party = 1;

    public Devourer(EntityType<? extends Devourer> type, Level level) {
        super(type, level);
        setNoGravity(true);
        noPhysics = true;
        useBar("The Devourer");
    }

    @Override protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(MODE, ENTER); b.define(MODE_AT, 0); b.define(FACE, 0f);
    }

    public static Devourer begin(ServerLevel level, Vec3 centre, int players) {
        Devourer d = new Devourer(ModRegistry.DEVOURER.get(), level);
        d.setCentre(centre);
        Vec3 start = centre.add(0, -16, -(ARENA_R + 8));                     // under the rim, outside the arena
        d.moveTo(start.x, start.y, start.z, 0, 0);
        d.vel = new Vec3(0.3, 0.35, 0);                                      // already rising and turning, so its head never flips
        d.seedTrail();
        d.setBaseHealth(RiftConfig.f(RiftConfig.DEVOURER_HP));
        d.party = Math.max(1, players);
        d.scaleForParty(d.party);
        d.setMain();
        d.setMode(ENTER, 110);
        level.addFreshEntity(d);
        return d;
    }

    public int mode() { return entityData.get(MODE); }
    public float modeTime(float pt) { return (float) (level().getGameTime() - entityData.get(MODE_AT)) + pt; }
    void setMode(int m, int len) { entityData.set(MODE, m); entityData.set(MODE_AT, (int) level().getGameTime()); modeLen = len; forgetHits(); }
    public float face() { return entityData.get(FACE); }
    boolean eclipse() { return getHealth() < getMaxHealth() * 0.5f; }

    // ---------- the body: points along the path behind the head ----------
    /** the point `u` blocks behind `head` along `trail` (newest first) */
    public static Vec3 along(Vec3 head, Iterable<Vec3> trail, double u) {
        Vec3 prev = head;
        double done = 0;
        for (Vec3 p : trail) {
            double d = p.distanceTo(prev);
            if (done + d >= u && d > 1e-6) return prev.lerp(p, (u - done) / d);
            done += d; prev = p;
        }
        return prev.add(0, -(u - done), 0);                               // not enough path yet: hang straight down
    }

    void record() {
        if (trail.isEmpty() || trail.peekFirst().distanceToSqr(position()) > 0.0025) trail.addFirst(position());
        while (trail.size() > 600) trail.removeLast();
    }

    /** before it has a path, its body hangs down and out behind the head (not straight down, which would spin the head) */
    void seedTrail() {
        if (!trail.isEmpty()) return;
        Vec3 out = position().subtract(centre()).multiply(1, 0, 1);
        out = out.lengthSqr() < 1e-4 ? new Vec3(0, 0, -1) : out.normalize();
        Vec3 back = out.scale(0.45).add(0, -1, 0).normalize();
        for (double u = 0; u <= LENGTH + 4; u += 0.5) trail.addLast(position().add(back.scale(u)));
    }

    /** facing you with its body winding away behind it, for its picture in the guide book */
    public void pose() {
        trail.clear(); look = new Vec3(-0.35, -0.1, -1);
        for (double u = 0; u <= LENGTH + 4; u += 0.5) trail.addLast(position().add(9 * Math.sin(u * 0.15), 1.6 * Math.sin(u * 0.3), u * 0.55));
    }

    /** client: where the head is looking, eased so it turns smoothly */
    public Vec3 look;

    @Override protected void clientTick() {
        seedTrail();
        record();
        Vec3 dir = position().subtract(along(position(), trail, 3.0));
        if (mode() == MAW) dir = Chain.front(face()).add(0, -0.12, 0);                 // gaping across the arena, not up its own body
        if (dir.lengthSqr() > 1e-4) look = look == null ? dir.normalize() : look.scale(0.7).add(dir.normalize().scale(0.3)).normalize();
    }

    // ---------- moving: it steers, it never teleports ----------
    void steer(Vec3 target, double speed, double turn) {
        Vec3 want = target.subtract(position());
        double d = want.length();
        if (d > 1e-4) want = want.scale(Math.min(speed, d) / d);
        vel = vel.add(want.subtract(vel).scale(turn));
        go(position().add(vel));
    }
    void go(Vec3 p) {
        Vec3 d = p.subtract(position());
        setPos(p.x, p.y, p.z);
        if (d.lengthSqr() > 1e-5) entityData.set(FACE, Chain.yawTo(Vec3.ZERO, d));
    }

    // ---------- the fight ----------
    @Override
    protected void serverTick(ServerLevel level) {
        hold();
        float t = modeTime(0);
        Vec3 c = centre();
        switch (mode()) {
            case ENTER -> {
                steer(coilPoint(0.5), 0.55, 0.06);
                if (t == 1) sound(SoundEvents.ENDER_DRAGON_GROWL, c, 3f, 0.5f);
                if (t >= modeLen) setMode(COIL, 240 + random.nextInt(120));
            }
            case COIL -> {
                steer(coilPoint(0.35), eclipse() ? 0.68 : 0.6, 0.1);
                if (--nextOrb <= 0) { starfall(3); nextOrb = 80; }
                if (t >= modeLen) {
                    if (random.nextFloat() < 0.55f) { breachesLeft = eclipse() ? 2 : 1; planBreach(null); }
                    else planMaw();
                }
            }
            case BREACH_GO -> {
                floorLine(lineA, lineB, 2.4, VIOLET, 1.8f, t > 30 ? 5 : 2);
                steer(runStart, 0.8, 0.12);
                if ((t >= 40 && position().distanceTo(runStart) < 3.5) || t > 160) {
                    setMode(BREACH_RUN, 90);
                    sound(SoundEvents.WARDEN_SONIC_BOOM, c, 3f, 0.4f);
                }
            }
            case BREACH_RUN -> {
                float k = t / modeLen;
                go(bezier(runStart, runApex, runEnd, Math.min(1, k)));
                vel = bezier(runStart, runApex, runEnd, Math.min(1, k + 0.02f)).subtract(position());
                crush(RiftConfig.f(RiftConfig.BREACH), 1.0);
                if (t >= modeLen) {
                    erupt(level);
                    if (--breachesLeft > 0) planBreach(lineB.subtract(lineA));
                    else setMode(COIL, 200 + random.nextInt(120));
                }
            }
            case MAW_GO -> {
                Vec3 target = t < 50 ? mawOut : mawAt;
                steer(target, 0.7, 0.12);
                if (t >= 50 && position().distanceTo(mawAt) < 1.2) {
                    setMode(MAW, 100);
                    entityData.set(FACE, Chain.yawTo(mawAt, c));
                    sound(SoundEvents.WARDEN_ROAR, mawAt, 3f, 0.5f);
                } else if (t > 200) setMode(COIL, 200);
            }
            case MAW -> {
                vel = Vec3.ZERO;
                setPos(mawAt.x, mawAt.y, mawAt.z);
                inhale(level, t);
                if (t >= modeLen) setMode(LEAVE, 40);
            }
            case LEAVE -> {
                steer(mawAt.add(mawAt.subtract(c).multiply(1, 0, 1).normalize().scale(8)).add(0, -6, 0), 0.6, 0.1);
                if (t >= modeLen) { coilDir = random.nextBoolean() ? 1 : -1; setMode(COIL, 200 + random.nextInt(120)); }
            }
        }
        record();
        if (mode() != MAW) crush(RiftConfig.f(RiftConfig.CONTACT), 0.6);
        if (eclipse() && --nextPulse <= 0) {
            nextPulse = 200;
            for (LivingEntity e : targets()) e.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 120, 0, false, false));
        }
    }

    Vec3 coilPoint(double ahead) {
        Vec3 c = centre();
        double a = Math.atan2(getX() - c.x, getZ() - c.z) + ahead * coilDir;
        double r = ARENA_R + 3, y = floorY() + 1.5 + (eclipse() ? 6 : 4) * Math.sin(3 * a + coilPhase);
        return new Vec3(c.x + Math.sin(a) * r, y, c.z + Math.cos(a) * r);
    }

    void starfall(int n) {
        for (int i = 0; i < n; i++) {
            LivingEntity e = randomTarget();
            if (e == null) return;
            Vec3 land = e.position().add((random.nextDouble() - .5) * 4, 0, (random.nextDouble() - .5) * 4);
            VoidOrb.lob(this, position().add(0, 1.5, 0), land, 34, RiftConfig.f(RiftConfig.ORB));
        }
        sound(SoundEvents.WARDEN_SONIC_CHARGE, 2f, 1.4f);
    }

    /** a line across the arena through someone (or crossing the last one at right angles) */
    void planBreach(Vec3 crossing) {
        Vec3 c = centre();
        LivingEntity e = randomTarget();
        Vec3 through = e != null ? new Vec3(e.getX(), floorY(), e.getZ()) : new Vec3(c.x, floorY(), c.z);
        Vec3 dir;
        if (forcedDir != null) { dir = forcedDir; through = new Vec3(c.x, floorY(), c.z); }
        else if (crossing != null) dir = new Vec3(-crossing.z, 0, crossing.x).normalize();
        else { double a = random.nextDouble() * Math.PI * 2; dir = new Vec3(Math.sin(a), 0, Math.cos(a)); }
        // where the line meets the rim, both ways
        Vec3 o = through.subtract(c.x, 0, c.z);
        double b = o.x * dir.x + o.z * dir.z, cc = o.x * o.x + o.z * o.z - ARENA_R * ARENA_R;
        double root = Math.sqrt(Math.max(0, b * b - cc));
        lineA = through.add(dir.scale(-b - root));
        lineB = through.add(dir.scale(-b + root));
        runStart = lineA.add(dir.scale(-8)).add(0, -10, 0);
        runEnd = lineB.add(dir.scale(8)).add(0, -10, 0);
        Vec3 mid = lineA.add(lineB).scale(0.5);
        runApex = new Vec3(mid.x, floorY() + 36, mid.z);                      // a quadratic arc that tops out 13 above the floor
        setMode(BREACH_GO, 0);
        sound(SoundEvents.ELDER_GUARDIAN_CURSE, mid, 2f, 0.5f);
    }

    static Vec3 bezier(Vec3 a, Vec3 b, Vec3 c, float k) {
        return a.scale((1 - k) * (1 - k)).add(b.scale(2 * (1 - k) * k)).add(c.scale(k * k));
    }

    void erupt(ServerLevel level) {
        forgetHits();
        Vec3 d = lineB.subtract(lineA);
        for (int i = 0; i <= 24; i++) {
            Vec3 p = lineA.add(d.scale(i / 24.0));
            level.sendParticles(ParticleTypes.EXPLOSION, p.x, floorY() + 0.5, p.z, 1, 0.3, 0.2, 0.3, 0);
            level.sendParticles(dust(WHITE, VIOLET, 2.5f), p.x, floorY() + 0.6, p.z, 6, 0.6, 0.6, 0.6, 0);
        }
        sound(SoundEvents.GENERIC_EXPLODE.value(), lineA.add(d.scale(0.5)), 3f, 0.6f);
        Vec3 u = d.normalize();
        for (LivingEntity e : targets()) {
            Vec3 p = e.position().subtract(lineA);
            double along = p.x * u.x + p.z * u.z, side = Math.abs(p.x * u.z - p.z * u.x);
            if (along > -1 && along < d.length() + 1 && side < 1.6 + e.getBbWidth() / 2 && e.getY() < floorY() + 2)
                strike(e, RiftConfig.f(RiftConfig.BREACH) * 0.6f, new Vec3(0, 1.1, 0), 0);
        }
    }

    /** whoever touches its head or body is crushed and thrown */
    void crush(float damage, double throwUp) {
        List<Vec3> pts = new ArrayList<>();
        pts.add(position());
        for (double u = 2; u < LENGTH; u += 2) pts.add(along(position(), trail, u));
        for (LivingEntity e : targets()) {
            Vec3 m = e.position().add(0, e.getBbHeight() / 2, 0);
            for (int i = 0; i < pts.size(); i++) {
                double r = (i == 0 ? 2.2 : 1.9 - i * 0.04) + e.getBbWidth() / 2;
                if (m.distanceToSqr(pts.get(i)) < r * r) {
                    Vec3 away = m.subtract(pts.get(i)).multiply(1, 0, 1);
                    away = away.lengthSqr() < 1e-4 ? new Vec3(1, 0, 0) : away.normalize();
                    strike(e, damage, away.scale(0.9).add(0, throwUp * 0.6, 0), 20);
                    break;
                }
            }
        }
    }

    /** dev showcase: a breach along `dir` through the middle */
    public void forceBreach(Vec3 dir) { breachesLeft = 1; forcedDir = dir.multiply(1, 0, 1).normalize(); planBreach(null); forcedDir = null; }
    /** dev showcase: the maw at the rim at angle `a` (radians, 0 = +z) */
    public void forceMaw(double a) { forcedAngle = a; planMaw(); forcedAngle = Double.NaN; }
    Vec3 forcedDir;
    double forcedAngle = Double.NaN;

    void planMaw() {
        Vec3 c = centre();
        LivingEntity e = randomTarget();
        double a = !Double.isNaN(forcedAngle) ? forcedAngle : e != null ? Math.atan2(e.getX() - c.x, e.getZ() - c.z) : random.nextDouble() * Math.PI * 2;
        Vec3 out = new Vec3(Math.sin(a), 0, Math.cos(a));
        mawAt = c.add(out.scale(ARENA_R + 1.2)).add(0, 1.9, 0);
        mawOut = mawAt.add(out.scale(6)).add(0, -4, 0);
        setMode(MAW_GO, 0);
    }

    void inhale(ServerLevel level, float t) {
        Vec3 c = centre(), in = c.subtract(mawAt).multiply(1, 0, 1).normalize();
        double pull = eclipse() ? 0.11 : 0.07;
        for (LivingEntity e : targets()) {
            Vec3 to = mawAt.subtract(e.position());
            double d = to.length();
            if (d > 17 || to.scale(-1 / d).dot(in) < 0.2) continue;
            e.setDeltaMovement(e.getDeltaMovement().add(to.normalize().scale(pull)));
            e.hurtMarked = true;
            if (d < 3.2) {
                strike(e, RiftConfig.f(RiftConfig.MAW), in.scale(1.8).add(0, 0.9, 0), 30);
                sound(SoundEvents.WARDEN_ATTACK_IMPACT, mawAt, 2f, 0.5f);
            }
        }
        for (int i = 0; i < 6; i++) {                               // dust and light streaming into the maw
            double a = random.nextDouble() * 1.6 - 0.8, r = 4 + random.nextDouble() * 12;
            Vec3 dir = new Vec3(in.x * Math.cos(a) - in.z * Math.sin(a), 0, in.x * Math.sin(a) + in.z * Math.cos(a));
            Vec3 p = mawAt.add(dir.scale(r)).add(0, random.nextDouble() * 2 - 1.2, 0);
            Vec3 v = mawAt.subtract(p).scale(0.08);
            level.sendParticles(dust(VIOLET, BLACK, 1.4f), p.x, p.y, p.z, 0, v.x, v.y, v.z, 1);
            level.sendParticles(ParticleTypes.REVERSE_PORTAL, p.x, p.y, p.z, 0, v.x, v.y, v.z, 1);
        }
        if ((int) t % 20 == 0) sound(SoundEvents.ELYTRA_FLYING, mawAt, 1.5f, 0.4f);
        if (eclipse() && (int) t % 25 == 0) starfall(2);
    }

    @Override
    public boolean hurt(DamageSource s, float amount) {
        if (s.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) return super.hurt(s, amount);   // /kill, the void
        if (mode() == ENTER) return false;
        return super.hurt(s, amount);
    }

    @Override
    protected void tickDeath() {
        deathTime++;
        if (deathTime == 1) sound(SoundEvents.ENDER_DRAGON_DEATH, centre(), 3f, 0.6f);
        vel = vel.scale(0.9).add(0, -0.04, 0);
        go(position().add(vel));
        record();
        if (level() instanceof ServerLevel sl && deathTime % 2 == 0) {
            for (int i = 0; i < 4; i++) {
                Vec3 p = along(position(), trail, random.nextDouble() * LENGTH);
                sl.sendParticles(ParticleTypes.REVERSE_PORTAL, p.x, p.y, p.z, 10, 1, 1, 1, 0.1);
            }
        }
        if (deathTime >= 80 && !level().isClientSide) remove(RemovalReason.KILLED);
    }

    @Override protected double drawReach() { return LENGTH + 6; }
    @Override public void registerControllers(AnimatableManager.ControllerRegistrar c) {}
}
