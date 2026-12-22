package com.daworld.hollowvoid.merchant;

import net.minecraft.core.particles.DustColorTransitionOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.ai.control.LookControl;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * The Hollow Merchant: a hooded wanderer on a player's frame, hovering over the ground with a caged black hole
 * on his staff. He never moves, can't be hurt (except by /kill), turns his head to watch nearby players,
 * warps in when he appears and warps out when told to leave.
 *
 * The visits, his requests and his shop stay in the server's KubeJS script: it spawns this entity in place of the
 * old villager. To send him away with the warp: merge the tag {DwLeave:1b} into him (or call {@link #depart()}).
 */
public class HollowMerchant extends PathfinderMob implements GeoEntity {
    static final int UNSET = Integer.MIN_VALUE;
    public static final int ARRIVE_TICKS = 40, DEPART_TICKS = 34;
    private static final EntityDataAccessor<Integer> ARRIVED = SynchedEntityData.defineId(HollowMerchant.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DEPARTED = SynchedEntityData.defineId(HollowMerchant.class, EntityDataSerializers.INT);

    static final RawAnimation IDLE = RawAnimation.begin().thenLoop("idle"), FACE = RawAnimation.begin().thenLoop("face"),
            ARRIVE = RawAnimation.begin().thenPlay("arrive"), DEPART = RawAnimation.begin().thenPlayAndHold("depart"),
            BOW = RawAnimation.begin().thenPlay("bow");
    /** the caged black hole at rest, in model texels (from tools/make_merchant_geo.py), in GeckoLib's frame (x flipped) */
    static final Vec3 LANTERN = new Vec3(-9.94, 30.10, -8.13).scale(1 / 16.0);

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public HollowMerchant(EntityType<? extends HollowMerchant> type, Level level) {
        super(type, level);
        setPersistenceRequired();
        setNoGravity(true);
        lookControl = new LookControl(this) { @Override public void tick() {} };     // the head is turned in watchPlayers
        if (!level.isClientSide) { entityData.set(ARRIVED, (int) level.getGameTime()); addTag(MerchantData.TAG); }   // the Voidrend script skips dw_hollow
    }

    public static AttributeSupplier.Builder attributes() {
        return PathfinderMob.createMobAttributes().add(Attributes.MAX_HEALTH, 20).add(Attributes.MOVEMENT_SPEED, 0).add(Attributes.KNOCKBACK_RESISTANCE, 1);
    }

    @Override protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(ARRIVED, UNSET);
        b.define(DEPARTED, UNSET);
    }

    public int arrivedAt() { return entityData.get(ARRIVED); }
    public int departedAt() { return entityData.get(DEPARTED); }
    public boolean departing() { return departedAt() != UNSET; }
    int now() { return (int) level().getGameTime(); }

    /** Warp out: the depart animation plays, then he is gone. */
    public void depart() {
        if (departing() || level().isClientSide) return;
        entityData.set(DEPARTED, now());
        level().playSound(null, getX(), getY() + 1, getZ(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.NEUTRAL, 0.8f, 0.5f);
        level().playSound(null, getX(), getY() + 1, getZ(), SoundEvents.RESPAWN_ANCHOR_DEPLETE.value(), SoundSource.NEUTRAL, 0.6f, 1.4f);
    }

    /** The bow he gives when a player opens his window. */
    public void bow() { if (!level().isClientSide && !departing()) triggerAnim("action", "bow"); }

    public boolean arriving() { return arrivedAt() != UNSET && now() - arrivedAt() < ARRIVE_TICKS; }

    /** head and body face where he was placed, so the head never has to swing round to catch up */
    void alignHead() {
        float y = getYRot();
        yBodyRot = yBodyRotO = y;
        yHeadRot = yHeadRotO = y;
    }

    @Override public void tick() {
        if (tickCount <= 1 || arriving()) alignHead();
        super.tick();
        setDeltaMovement(Vec3.ZERO);
        if (level().isClientSide) { clientFx(); return; }
        int t = now();
        if (tickCount == 1 && t - arrivedAt() < 5) {                     // he has just appeared
            level().playSound(null, getX(), getY() + 1, getZ(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.NEUTRAL, 0.8f, 0.6f);
            level().playSound(null, getX(), getY() + 1, getZ(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.NEUTRAL, 1f, 0.7f);
        }
        if (arriving()) return;
        if (departing()) {
            int d = t - departedAt();
            if (d == 24 && level() instanceof ServerLevel sl)
                sl.sendParticles(ParticleTypes.REVERSE_PORTAL, getX(), getY() + 1.4, getZ(), 80, 0.15, 0.9, 0.15, 0.12);
            if (d >= DEPART_TICKS) discard();
            return;
        }
        watchPlayers();
    }

    /** Turn the head towards the nearest player (body stays put; the head turns up to 70 degrees either way). */
    void watchPlayers() {
        Player p = level().getNearestPlayer(this, 8);
        float wantYaw = yBodyRot, wantPitch = 0;
        if (p != null && !p.isSpectator()) {
            double dx = p.getX() - getX(), dz = p.getZ() - getZ(), dy = p.getEyeY() - getEyeY();
            wantYaw = (float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90f;
            wantYaw = yBodyRot + Mth.clamp(Mth.wrapDegrees(wantYaw - yBodyRot), -70, 70);
            wantPitch = Mth.clamp((float) -(Mth.atan2(dy, Math.sqrt(dx * dx + dz * dz)) * Mth.RAD_TO_DEG), -30, 30);
        }
        setYHeadRot(Mth.approachDegrees(getYHeadRot(), wantYaw, 6));
        setXRot(Mth.approach(getXRot(), wantPitch, 4));
    }

    void clientFx() {
        var r = getRandom();
        int t = now();
        if (departing() || arriving()) {                                  // the warp: a column of void pulling in or out
            for (int i = 0; i < 6; i++)
                level().addParticle(departing() ? ParticleTypes.REVERSE_PORTAL : ParticleTypes.PORTAL,
                        getX() + (r.nextDouble() - 0.5) * 1.2, getY() + r.nextDouble() * 2.6, getZ() + (r.nextDouble() - 0.5) * 1.2,
                        (r.nextDouble() - 0.5) * 0.6, (r.nextDouble() - 0.5) * 0.6, (r.nextDouble() - 0.5) * 0.6);
            if (departing()) return;
        }
        if (tickCount % 2 == 0) {                                       // wisps off his hem, sinking and going dark
            double a = r.nextDouble() * Math.PI * 2, rad = 0.25 + r.nextDouble() * 0.15;
            level().addParticle(new DustColorTransitionOptions(new Vector3f(0.55f, 0.3f, 0.9f), new Vector3f(0.04f, 0.02f, 0.08f), 0.55f),
                    getX() + Math.cos(a) * rad, getY() + 0.12 + r.nextDouble() * 0.1, getZ() + Math.sin(a) * rad, 0, -0.02, 0);
        }
        if (tickCount % 3 == 0) {                                       // specks pulled into the caged black hole
            Vec3 l = LANTERN.yRot((180f - yBodyRot) * Mth.DEG_TO_RAD).add(position());
            level().addParticle(ParticleTypes.PORTAL, l.x, l.y - 0.4, l.z, (r.nextDouble() - 0.5) * 0.7, (r.nextDouble() - 0.2) * 0.6, (r.nextDouble() - 0.5) * 0.7);
        }
    }

    // ---------- an untouchable, unmovable NPC ----------
    @Override protected BodyRotationControl createBodyControl() { return new BodyRotationControl(this) { @Override public void clientTick() {} }; }
    @Override public boolean isInvulnerableTo(DamageSource s) { return !s.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || super.isInvulnerableTo(s); }
    @Override public boolean isPushable() { return false; }
    @Override protected void doPush(Entity e) {}
    @Override public boolean canBeLeashed() { return false; }
    @Override public boolean removeWhenFarAway(double d) { return false; }
    @Override public void knockback(double s, double x, double z) {}
    @Override public boolean isPersistenceRequired() { return true; }

    @Override public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("DwArrived", arrivedAt());
        if (departing()) tag.putInt("DwDeparted", departedAt());
    }

    @Override public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("DwArrived")) entityData.set(ARRIVED, tag.getInt("DwArrived"));
        if (tag.contains("DwDeparted")) entityData.set(DEPARTED, tag.getInt("DwDeparted"));
        if (tag.getBoolean("DwLeave")) depart();
    }

    // ---------- animation ----------
    @Override public void registerControllers(AnimatableManager.ControllerRegistrar c) {
        c.add(new AnimationController<>(this, "main", 4, s -> {
            if (departing()) return s.setAndContinue(DEPART);
            if (arrivedAt() != UNSET && now() - arrivedAt() < ARRIVE_TICKS) return s.setAndContinue(ARRIVE);
            return s.setAndContinue(IDLE);
        }));
        c.add(new AnimationController<>(this, "face", 0, s -> s.setAndContinue(FACE)));
        c.add(new AnimationController<>(this, "action", 2, s -> PlayState.STOP).triggerableAnim("bow", BOW));
    }

    @Override public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }
}
