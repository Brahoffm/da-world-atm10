package com.daworld.startouched.oru;

import com.daworld.startouched.*;
import com.daworld.startouched.power.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.*;
import net.minecraft.sounds.*;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.*;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.ai.control.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.*;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.*;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.UUID;

/** Oru, the last of the Sereth: hovers beside the Rift Forge, explains it, and awakens weapons that have all their stars. Never moves and can't be hurt. */
public final class Keeper extends PathfinderMob implements GeoEntity {
    public static final int RITE = 130;
    private static final EntityDataAccessor<ItemStack> HELD = SynchedEntityData.defineId(Keeper.class, EntityDataSerializers.ITEM_STACK);
    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("idle"), WORK = RawAnimation.begin().thenLoop("rite"), NOD = RawAnimation.begin().thenPlay("nod");
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this); private UUID owner; private int at;
    public Keeper(EntityType<? extends Keeper> t, Level l) { super(t, l); setPersistenceRequired(); setNoGravity(true); lookControl = new LookControl(this) { @Override public void tick() { } }; }
    public static AttributeSupplier.Builder attributes() { return PathfinderMob.createMobAttributes().add(Attributes.MAX_HEALTH, 100).add(Attributes.MOVEMENT_SPEED, 0).add(Attributes.KNOCKBACK_RESISTANCE, 1); }
    @Override protected void defineSynchedData(SynchedEntityData.Builder b) { super.defineSynchedData(b); b.define(HELD, ItemStack.EMPTY); }

    public ItemStack held() { return entityData.get(HELD); } public boolean busy() { return !held().isEmpty(); } public int at() { return at; }
    /** where the weapon hangs while it is being awakened */
    public Vec3 hands() { return position().add(getLookAngle().multiply(1, 0, 1).normalize().scale(1.5)).add(0, 3.1, 0); }
    void begin(ServerPlayer p, ItemStack w) { owner = p.getUUID(); at = 0; entityData.set(HELD, w.copy()); sound(SoundEvents.BEACON_POWER_SELECT, 1.2f, .5f); sound(SoundEvents.PORTAL_TRIGGER, .35f, 1.4f); }
    private void sound(SoundEvent s, float v, float pitch) { level().playSound(null, getX(), getY() + 2, getZ(), s, SoundSource.NEUTRAL, v, pitch); }
    private void finish(ServerLevel l) {
        UUID o = owner; owner = null; entityData.set(HELD, ItemStack.EMPTY); Vec3 h = hands(); l.sendParticles(ParticleTypes.FLASH, h.x, h.y, h.z, 1, 0, 0, 0, 0); l.sendParticles(ParticleTypes.END_ROD, h.x, h.y, h.z, 120, .2, .2, .2, .35); l.sendParticles(ParticleTypes.REVERSE_PORTAL, h.x, h.y, h.z, 160, .3, .3, .3, .4);
        sound(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, 1, 1); sound(SoundEvents.END_PORTAL_SPAWN, .5f, 1.4f); Keep.give(l.getServer(), o, null);
    }
    /** a trail of light from the keeper to the forge */
    void show(ServerPlayer p) {
        BlockPos f = BlockPos.findClosestMatch(blockPosition(), 14, 8, q -> level().getBlockState(q).is(Reg.FORGE.get())).orElse(null); if (f == null) return; Vec3 a = position().add(0, 2.2, 0), b = f.getCenter().add(0, .6, 0);
        for (int k = 0; k <= 40; k++) { Vec3 q = a.lerp(b, k / 40.).add(0, Math.sin(k / 40. * Math.PI) * 1.2, 0); p.serverLevel().sendParticles(p, ParticleTypes.END_ROD, true, q.x, q.y, q.z, 2, .05, .05, .05, .002); } triggerAnim("action", "nod");
    }

    @Override protected InteractionResult mobInteract(Player p, InteractionHand h) { if (h != InteractionHand.MAIN_HAND) return InteractionResult.PASS; if (p instanceof ServerPlayer s) { Talk.open(s, this); triggerAnim("action", "nod"); sound(SoundEvents.AMETHYST_BLOCK_RESONATE, 1, .6f); } return InteractionResult.sidedSuccess(level().isClientSide); }

    @Override public void tick() {
        if (tickCount <= 1) { yBodyRot = yBodyRotO = getYRot(); yHeadRot = yHeadRotO = getYRot(); }
        setDeltaMovement(Vec3.ZERO); super.tick(); setDeltaMovement(Vec3.ZERO); if (busy()) at++; else at = 0;
        if (level().isClientSide) { sparkle(); return; }
        if (busy() && at >= RITE) finish((ServerLevel) level()); if (tickCount % 40 == 7) for (Keeper k : level().getEntitiesOfClass(Keeper.class, getBoundingBox().inflate(4), k -> k != this && k.getId() < getId() && !busy())) { discard(); return; }
        Player p = level().getNearestPlayer(this, 12); float yaw = yBodyRot, pitch = 0; if (p != null && !p.isSpectator()) { double dx = p.getX() - getX(), dz = p.getZ() - getZ(), dy = p.getEyeY() - getEyeY(); yaw = yBodyRot + Mth.clamp(Mth.wrapDegrees((float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90 - yBodyRot), -60, 60); pitch = Mth.clamp((float) -(Mth.atan2(dy, Math.sqrt(dx * dx + dz * dz)) * Mth.RAD_TO_DEG), -25, 35); }
        setYHeadRot(Mth.approachDegrees(getYHeadRot(), yaw, 4)); setXRot(Mth.approach(getXRot(), pitch, 3));
    }
    private void sparkle() {
        var r = getRandom(); if (tickCount % 3 == 0) { double a = r.nextDouble() * Math.PI * 2; level().addParticle(Strikes.dust(r.nextInt(4) == 0 ? 0xFF50D6 : 0x3CFFD6, .7f), getX() + Math.cos(a) * .6, getY() + .1 + r.nextDouble() * .5, getZ() + Math.sin(a) * .6, 0, -.02, 0); }
        if (!busy()) return; Vec3 h = hands(); double q = at / (double) RITE; for (int k = 0; k < 4; k++) { double a = at * .3 + k * Math.PI / 2, d = 2.4 * (1 - q) + .3; level().addParticle(Strikes.dust(Mth.hsvToRgb((at * .02f + k * .25f) % 1, .6f, 1), 1.3f), h.x + Math.cos(a) * d, h.y + Math.sin(at * .17 + k) * .5, h.z + Math.sin(a) * d, 0, 0, 0); } level().addParticle(ParticleTypes.PORTAL, h.x, h.y - .5, h.z, r.nextGaussian() * 1.5, r.nextGaussian(), r.nextGaussian() * 1.5);
    }

    @Override protected BodyRotationControl createBodyControl() { return new BodyRotationControl(this) { @Override public void clientTick() { } }; }
    @Override public boolean isInvulnerableTo(DamageSource s) { return !s.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || super.isInvulnerableTo(s); }
    @Override public boolean isPushable() { return false; }
    @Override protected void doPush(Entity e) { }
    @Override public void push(double x, double y, double z) { }
    @Override public boolean canBeLeashed() { return false; }
    @Override public boolean removeWhenFarAway(double d) { return false; }
    @Override public void knockback(double s, double x, double z) { }
    @Override public boolean isPersistenceRequired() { return true; }
    @Override protected boolean canRide(Entity e) { return false; }
    /** no carrying them off through a portal */
    @Override public boolean canChangeDimensions(Level a, Level b) { return false; }
    @Override public void addAdditionalSaveData(CompoundTag t) { super.addAdditionalSaveData(t); if (busy() && owner != null) { t.put("held", held().save(registryAccess())); t.putUUID("owner", owner); } }
    @Override public void readAdditionalSaveData(CompoundTag t) { super.readAdditionalSaveData(t); if (t.hasUUID("owner")) { owner = t.getUUID("owner"); entityData.set(HELD, ItemStack.parseOptional(registryAccess(), t.getCompound("held"))); } }

    @Override public void registerControllers(AnimatableManager.ControllerRegistrar c) { c.add(new AnimationController<>(this, "main", 8, s -> s.setAndContinue(busy() ? WORK : IDLE))); c.add(new AnimationController<>(this, "action", 4, s -> PlayState.STOP).triggerableAnim("nod", NOD)); }
    @Override public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }
}
