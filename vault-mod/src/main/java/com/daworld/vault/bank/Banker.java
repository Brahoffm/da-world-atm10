package com.daworld.vault.bank;

import com.daworld.vault.ModRegistry;
import net.minecraft.core.particles.DustColorTransitionOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.ai.control.LookControl;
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

/** Nyx (personal banking) and Orion (faction vaults): two void astronauts hovering on their jets behind the Vault's counter. */
public class Banker extends PathfinderMob implements GeoEntity {
    static final RawAnimation IDLE = RawAnimation.begin().thenLoop("idle"), BLINK = RawAnimation.begin().thenLoop("blink"), GREET = RawAnimation.begin().thenPlay("greet");
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public Banker(EntityType<? extends Banker> type, Level level) {
        super(type, level);
        setPersistenceRequired();
        setNoGravity(true);
        lookControl = new LookControl(this) { @Override public void tick() {} };
    }

    public static AttributeSupplier.Builder attributes() {
        return PathfinderMob.createMobAttributes().add(Attributes.MAX_HEALTH, 20).add(Attributes.MOVEMENT_SPEED, 0).add(Attributes.KNOCKBACK_RESISTANCE, 1);
    }

    public boolean personal() { return getType() == ModRegistry.NYX.get(); }
    public void greet() { if (!level().isClientSide) triggerAnim("action", "greet"); }

    @Override public void tick() {
        if (tickCount <= 1) { float y = getYRot(); yBodyRot = yBodyRotO = y; yHeadRot = yHeadRotO = y; }
        super.tick();
        setDeltaMovement(Vec3.ZERO);
        if (level().isClientSide) { jets(); return; }
        Player p = level().getNearestPlayer(this, 8);
        float yaw = yBodyRot, pitch = 0;
        if (p != null && !p.isSpectator()) {
            double dx = p.getX() - getX(), dz = p.getZ() - getZ();
            yaw = yBodyRot + Mth.clamp(Mth.wrapDegrees((float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90f - yBodyRot), -65, 65);
            pitch = Mth.clamp((float) -(Mth.atan2(p.getEyeY() - getEyeY(), Math.sqrt(dx * dx + dz * dz)) * Mth.RAD_TO_DEG), -25, 25);
        }
        setYHeadRot(Mth.approachDegrees(getYHeadRot(), yaw, 6));
        setXRot(Mth.approach(getXRot(), pitch, 4));
    }

    /** exhaust from the two thrusters on their back, in their own colours */
    void jets() {
        if (tickCount % 2 != 0) return;
        var r = getRandom();
        boolean nyx = personal();
        Vector3f from = nyx ? new Vector3f(0.75f, 1f, 1f) : new Vector3f(1f, 0.9f, 0.5f), to = nyx ? new Vector3f(0.15f, 0.55f, 1f) : new Vector3f(1f, 0.4f, 0.08f);
        double a = yBodyRot * Mth.DEG_TO_RAD, bx = Math.sin(a), bz = -Math.cos(a);          // straight behind them
        double side = nyx ? 0.16 : 0.5, behind = nyx ? 0.24 : 0.31, h = nyx ? 0.55 : 0.75;
        for (int s = -1; s <= 1; s += 2)
            level().addParticle(new DustColorTransitionOptions(from, to, 0.7f), getX() + bx * behind + bz * side * s + (r.nextDouble() - .5) * .06, getY() + h - r.nextDouble() * .35,
                    getZ() + bz * behind - bx * side * s + (r.nextDouble() - .5) * .06, 0, -0.08, 0);
        if (tickCount % 24 == 0) level().addParticle(nyx ? ParticleTypes.END_ROD : ParticleTypes.SMALL_FLAME, getX() + (r.nextDouble() - .5) * .6, getY() + .1, getZ() + (r.nextDouble() - .5) * .6, 0, .01, 0);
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

    @Override public void registerControllers(AnimatableManager.ControllerRegistrar c) {
        c.add(new AnimationController<>(this, "main", 4, s -> s.setAndContinue(IDLE)));
        c.add(new AnimationController<>(this, "face", 0, s -> s.setAndContinue(BLINK)));
        c.add(new AnimationController<>(this, "action", 2, s -> PlayState.STOP).triggerableAnim("greet", GREET));
    }
    @Override public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }
}
