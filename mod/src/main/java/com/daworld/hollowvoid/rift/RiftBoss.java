package com.daworld.hollowvoid.rift;

import net.minecraft.core.particles.DustColorTransitionOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.entity.PartEntity;
import org.joml.Vector3f;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Shared by the Hollow's bosses and their pieces: they don't despawn, drift, burn, drown or get pushed; they fight
 * whoever stands in their arena (players in survival or adventure, and in development armour stands tagged
 * dw_rift_dummy); they can have a boss bar and hit boxes along their bodies; health grows with the party.
 *
 * Each remembers its arena's centre (the floor's top, at the middle), so the same code runs in the Hollow and in tests.
 */
public abstract class RiftBoss extends Monster implements GeoEntity {
    public static final String TAG = "dw_rift_boss", MAIN = "dw_rift_main", DUMMY = "dw_rift_dummy";
    public static final double ARENA_R = 20.5;
    static final ResourceLocation PARTY = ResourceLocation.fromNamespaceAndPath("dwquests", "party");

    private static final EntityDataAccessor<Vector3f> CENTRE = SynchedEntityData.defineId(RiftBoss.class, EntityDataSerializers.VECTOR3);

    protected final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    protected BossPart[] parts = new BossPart[0];
    protected ServerBossEvent bar;
    private final Map<UUID, Long> hitAt = new HashMap<>();

    protected RiftBoss(EntityType<? extends RiftBoss> type, Level level) {
        super(type, level);
        setPersistenceRequired();
        xpReward = 0;
        if (!level.isClientSide) addTag(TAG);
    }

    public static AttributeSupplier.Builder attributes(double hp) {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, hp).add(Attributes.KNOCKBACK_RESISTANCE, 1)
                .add(Attributes.FOLLOW_RANGE, 64).add(Attributes.ARMOR, 10).add(Attributes.MOVEMENT_SPEED, 0.3).add(Attributes.ATTACK_DAMAGE, 1);
    }

    @Override protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(CENTRE, new Vector3f(0.5f, 65, 0.5f));
    }

    // ---------- the arena ----------
    public Vec3 centre() { Vector3f c = entityData.get(CENTRE); return new Vec3(c.x, c.y, c.z); }
    public void setCentre(Vec3 c) { entityData.set(CENTRE, new Vector3f((float) c.x, (float) c.y, (float) c.z)); }
    public double floorY() { return centre().y; }

    /** who it fights: alive, in the arena (within 32 blocks of the middle, not far above or below) */
    public List<LivingEntity> targets() {
        Vec3 c = centre();
        AABB box = new AABB(c.x - 32, c.y - 6, c.z - 32, c.x + 32, c.y + 24, c.z + 32);
        List<LivingEntity> out = new ArrayList<>();
        for (LivingEntity e : level().getEntitiesOfClass(LivingEntity.class, box)) {
            if (!e.isAlive() || e instanceof RiftBoss) continue;
            if (e instanceof Player p) { if (p.isSpectator() || p.isCreative()) continue; }
            else if (!e.getTags().contains(DUMMY)) continue;
            out.add(e);
        }
        return out;
    }

    public LivingEntity nearestTarget(Vec3 from, double within) {
        LivingEntity best = null; double bd = within * within;
        for (LivingEntity e : targets()) { double d = e.distanceToSqr(from); if (d < bd) { bd = d; best = e; } }
        return best;
    }

    public LivingEntity randomTarget() {
        List<LivingEntity> t = targets();
        return t.isEmpty() ? null : t.get(random.nextInt(t.size()));
    }

    /** a hit from one of its attacks; the same attack can't hit the same target twice within `cooldown` ticks */
    public boolean strike(LivingEntity e, float damage, Vec3 push, int cooldown) {
        long now = level().getGameTime();
        Long last = hitAt.get(e.getUUID());
        if (last != null && now - last < cooldown) return false;
        hitAt.put(e.getUUID(), now);
        boolean hit = e.hurt(damageSources().mobAttack(this), damage);
        if (push != null && push.lengthSqr() > 0) {
            e.setDeltaMovement(e.getDeltaMovement().add(push));
            e.hurtMarked = true;
            if (e instanceof ServerPlayer sp) sp.connection.send(new net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket(sp));
        }
        return hit;
    }
    protected void forgetHits() { hitAt.clear(); }

    // ---------- the party ----------
    public void scaleForParty(int players) {
        var hp = getAttribute(Attributes.MAX_HEALTH);
        if (hp == null) return;
        hp.removeModifier(PARTY);
        if (players > 1) hp.addPermanentModifier(new AttributeModifier(PARTY, 0.5 * (players - 1), AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
        setHealth(getMaxHealth());
    }

    public void setBaseHealth(double hp) {
        var a = getAttribute(Attributes.MAX_HEALTH);
        if (a != null) a.setBaseValue(hp);
        setHealth(getMaxHealth());
    }

    // ---------- the boss bar ----------
    protected void useBar(String name) {
        bar = new ServerBossEvent(Component.literal(name).withStyle(net.minecraft.ChatFormatting.DARK_PURPLE), BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.NOTCHED_10);
        bar.setDarkenScreen(true);
    }
    protected float barProgress() { return getHealth() / getMaxHealth(); }
    @Override public void startSeenByPlayer(ServerPlayer p) { super.startSeenByPlayer(p); if (bar != null) bar.addPlayer(p); }
    @Override public void stopSeenByPlayer(ServerPlayer p) { super.stopSeenByPlayer(p); if (bar != null) bar.removePlayer(p); }

    // ---------- parts ----------
    protected void makeParts(int n, float w, float h) {
        parts = new BossPart[n];
        for (int i = 0; i < n; i++) parts[i] = new BossPart(this, w, h);
        setId(ENTITY_COUNTER.getAndAdd(n + 1) + 1);
    }
    @Override public void setId(int id) { super.setId(id); if (parts != null) for (int i = 0; i < parts.length; i++) parts[i].setId(id + i + 1); }
    @Override public boolean isMultipartEntity() { return parts.length > 0; }
    @Override public PartEntity<?>[] getParts() { return parts; }
    public boolean partsActive() { return true; }
    public boolean hurtFromPart(DamageSource s, float amount) { return hurt(s, amount); }

    /** how far past its hit box it draws (tentacles and wyrms reach a long way) */
    protected double drawReach() { return 12; }
    @Override public AABB getBoundingBoxForCulling() { return getBoundingBox().inflate(drawReach()); }

    // ---------- ticking ----------
    @Override
    public void tick() {
        super.tick();
        if (level() instanceof ServerLevel sl) {
            serverTick(sl);
            if (bar != null) bar.setProgress(Math.max(0, Math.min(1, barProgress())));
        } else clientTick();
        placeParts();
    }
    protected void serverTick(ServerLevel level) {}
    protected void clientTick() {}
    protected void placeParts() {}

    @Override protected void registerGoals() {}
    @Override public boolean removeWhenFarAway(double d) { return false; }
    @Override public void checkDespawn() {}
    @Override public boolean isPushable() { return false; }
    @Override protected void doPush(Entity e) {}
    @Override public boolean canBeLeashed() { return false; }
    @Override public boolean fireImmune() { return true; }
    @Override protected boolean shouldDropLoot() { return false; }
    @Override public boolean shouldDropExperience() { return false; }

    @Override
    public boolean isInvulnerableTo(DamageSource s) {
        if (s.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return false;
        if (s.is(DamageTypes.FALL) || s.is(DamageTypes.IN_WALL) || s.is(DamageTypes.DROWN) || s.is(DamageTypes.CRAMMING)
                || s.is(DamageTypeTags.IS_FIRE) || s.is(DamageTypes.FREEZE) || s.is(DamageTypes.FELL_OUT_OF_WORLD) || s.is(DamageTypes.MAGIC) && s.getEntity() == null)
            return true;
        if (s.getEntity() instanceof RiftBoss) return true;               // its own attacks
        return super.isInvulnerableTo(s);
    }

    @Override public void knockback(double strength, double x, double z) {}

    // ---------- saving ----------
    @Override public void addAdditionalSaveData(CompoundTag t) {
        super.addAdditionalSaveData(t);
        Vec3 c = centre();
        t.putDouble("DwCx", c.x); t.putDouble("DwCy", c.y); t.putDouble("DwCz", c.z);
    }
    @Override public void readAdditionalSaveData(CompoundTag t) {
        super.readAdditionalSaveData(t);
        if (t.contains("DwCx")) setCentre(new Vec3(t.getDouble("DwCx"), t.getDouble("DwCy"), t.getDouble("DwCz")));
    }

    @Override public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }

    // ---------- effects ----------
    public static final float[] VIOLET = {0.75f, 0.45f, 1f}, DEEP = {0.25f, 0.05f, 0.45f}, WHITE = {1f, 0.92f, 1f}, BLACK = {0.05f, 0f, 0.1f};
    private static final Map<String, DustColorTransitionOptions> DUST = new HashMap<>();
    public static ParticleOptions dust(float[] a, float[] b, float size) {
        float s = Math.max(0.2f, Math.min(4f, Math.round(size * 10) / 10f));
        String k = a[0] + "," + a[1] + "," + a[2] + "|" + b[0] + "," + b[1] + "," + b[2] + "|" + s;
        return DUST.computeIfAbsent(k, x -> new DustColorTransitionOptions(new Vector3f(a[0], a[1], a[2]), new Vector3f(b[0], b[1], b[2]), s));
    }
    public void puff(ParticleOptions p, Vec3 at, int n, double spread, double speed) {
        if (level() instanceof ServerLevel sl) sl.sendParticles(p, at.x, at.y, at.z, n, spread, spread, spread, speed);
    }
    /** a glowing strip on the floor from a to b (the warning before an attack lands) */
    public void floorLine(Vec3 a, Vec3 b, double width, float[] col, float size, int density) {
        if (!(level() instanceof ServerLevel sl)) return;
        Vec3 d = b.subtract(a); double len = d.length();
        if (len < 1e-3) return;
        Vec3 u = d.scale(1 / len), side = new Vec3(-u.z, 0, u.x);
        int n = (int) (len * density);
        for (int i = 0; i < n; i++) {
            double f = random.nextDouble(), s = (random.nextDouble() - 0.5) * width;
            Vec3 p = a.add(d.scale(f)).add(side.scale(s));
            sl.sendParticles(dust(col, DEEP, size), p.x, floorY() + 0.08, p.z, 1, 0, 0, 0, 0);
        }
    }
    public void sound(SoundEvent s, float vol, float pitch) { level().playSound(null, getX(), getY(), getZ(), s, SoundSource.HOSTILE, vol, pitch); }
    public void sound(SoundEvent s, Vec3 at, float vol, float pitch) { level().playSound(null, at.x, at.y, at.z, s, SoundSource.HOSTILE, vol, pitch); }

    /** stay put: these bosses place themselves */
    protected void hold() { setDeltaMovement(Vec3.ZERO); }

    @Override public void move(MoverType type, Vec3 delta) { if (!isNoGravity() || type != MoverType.SELF) super.move(type, delta); }
    public int now() { return (int) level().getGameTime(); }
    public static double dist2D(Vec3 a, Vec3 b) { double dx = a.x - b.x, dz = a.z - b.z; return Math.sqrt(dx * dx + dz * dz); }
    @Override public boolean shouldShowName() { return false; }
    public boolean isMain() { return getTags().contains(MAIN); }
    public static boolean isBoss(Entity e) { return e instanceof RiftBoss; }
    public void setMain() { addTag(MAIN); }
    public static boolean onlyMob(Entity e) { return e instanceof Mob; }
}
