package com.daworld.stararmory.gear;

import com.daworld.stararmory.*;
import net.minecraft.core.*;
import net.minecraft.core.particles.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.*;
import net.minecraft.sounds.*;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.*;
import net.neoforged.bus.api.*;
import net.neoforged.neoforge.common.*;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.entity.player.*;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.*;
import java.util.function.Predicate;

/** What a whole set does, and what our weapons do when they hit. Everything here strikes monsters only: never players, pets or villagers, and never a block. */
public final class Powers {
    public static final String SHOT = "stararmory_shot"; static final ResourceLocation HOLLOW = ResourceLocation.fromNamespaceAndPath("dwquests", "the_hollow");
    /** what we remember about a player until they leave */
    private static final class Mind { long wave, burst, open; int hits; float heat; Level where; Vec3 stood; }
    private static final Map<UUID, Mind> MINDS = new HashMap<>();
    private static Mind mind(Player p) { return MINDS.computeIfAbsent(p.getUUID(), k -> new Mind()); }
    /** our own damage must not set our own powers off again */
    private static boolean busy;
    /** the bosses of the Hollow Rift have to be beaten: there the black hole sleeps */
    public static boolean asleep(Level l) { return l.dimension().location().equals(HOLLOW); }
    private static boolean tide(Line l) { return l == Line.TIDE || l == Line.OMNI; }
    private static boolean belt(Line l) { return l == Line.BELT || l == Line.OMNI; }
    private static boolean fault(Line l) { return l == Line.FAULT || l == Line.OMNI; }
    /** nothing can hurt whoever wears the whole black hole set */
    private static boolean guards(LivingEntity e) { return e instanceof Player p && Piece.whole(p) == Line.OMNI && !asleep(p.level()); }

    static List<LivingEntity> monsters(Level l, Vec3 at, double r, Predicate<LivingEntity> also) { return l.getEntitiesOfClass(LivingEntity.class, AABB.ofSize(at, r * 2, r * 2, r * 2), e -> e instanceof Enemy && e.isAlive() && e.position().add(0, e.getBbHeight() / 2, 0).distanceTo(at) <= r + e.getBbWidth() / 2 && also.test(e)); }
    /** hurts a monster in the player's name, also right after another hit, and leaves the next hit its full strength */
    static boolean hurt(LivingEntity e, DamageSource s, float much) { if (busy || much <= 0) return false; busy = true; try { e.invulnerableTime = 0; return e.hurt(s, much); } finally { e.invulnerableTime = 0; busy = false; } }
    static boolean heavy(LivingEntity e) { return e.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE) >= 1 || e.getMaxHealth() > 1000; }
    private static void sound(Level l, Vec3 at, SoundEvent s, float v, float pitch) { l.playSound(null, at.x, at.y, at.z, s, SoundSource.PLAYERS, v, pitch); }

    public static void init() {
        IEventBus b = NeoForge.EVENT_BUS;
        b.addListener(EventPriority.HIGHEST, (LivingIncomingDamageEvent e) -> {
            LivingEntity w = e.getEntity(); if (w.level().isClientSide || !(w instanceof Player p)) return; Line l = Piece.whole(p);
            if (l == Line.OMNI && guards(p) && !e.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) { if (e.getSource().getEntity() instanceof Enemy) heat(p, l, e.getAmount()); e.setCanceled(true); p.clearFire(); }
            else if (belt(l) && e.getSource().is(DamageTypeTags.IS_FIRE)) { e.setCanceled(true); p.clearFire(); }
        });
        b.addListener(EventPriority.HIGHEST, (LivingDeathEvent e) -> { if (guards(e.getEntity()) && !e.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) { e.setCanceled(true); e.getEntity().setHealth(e.getEntity().getMaxHealth()); } });
        b.addListener((LivingDamageEvent.Post e) -> {
            if (e.getEntity().level().isClientSide || busy) return;
            if (e.getEntity() instanceof Player p) { Line l = Piece.whole(p); if (belt(l)) heat(p, l, e.getNewDamage()); }
            if (e.getSource().getEntity() instanceof ServerPlayer p && e.getSource().getDirectEntity() == p && e.getEntity() instanceof Enemy) struck(p, e.getEntity(), e.getNewDamage());
        });
        b.addListener((LivingFallEvent e) -> { if (e.getEntity() instanceof Player p && fault(Piece.whole(p))) { if (p instanceof ServerPlayer s) land(s, e.getDistance()); e.setDamageMultiplier(0); } });
        b.addListener((PlayerFlyableFallEvent e) -> { if (e.getEntity() instanceof ServerPlayer p && fault(Piece.whole(p))) land(p, e.getDistance()); });
        b.addListener((LivingShieldBlockEvent e) -> { if (e.getBlocked() && e.getEntity() instanceof ServerPlayer p && p.getUseItem().getItem() instanceof Arms.Shield s) shield(p, s.line(), e); });
        b.addListener((ProjectileImpactEvent e) -> { if (e.getProjectile() instanceof AbstractArrow a && a.getOwner() instanceof ServerPlayer p && !a.level().isClientSide && a.getPersistentData().contains(SHOT)) landed(p, a, e.getRayTraceResult()); });
        // the black hole bow needs no arrows
        b.addListener((LivingGetProjectileEvent e) -> { if ((e.getProjectileItemStack().isEmpty() || e.getProjectileItemStack().is(Items.ARROW)) && e.getProjectileWeaponItemStack().getItem() instanceof Arms.Bow w && w.line() == Line.OMNI) e.setProjectileItemStack(new ItemStack(Items.ARROW)); });
        b.addListener(EventPriority.LOWEST, (PlayerInteractEvent.LeftClickBlock e) -> { if (!e.isCanceled() && e.getAction() == PlayerInteractEvent.LeftClickBlock.Action.START && e.getEntity() instanceof ServerPlayer p) Arms.Digger.unmake(p, e.getItemStack(), e.getPos()); });
        b.addListener((PlayerTickEvent.Post e) -> { if (e.getEntity() instanceof ServerPlayer p) tick(p); });
        b.addListener((PlayerEvent.PlayerLoggedOutEvent e) -> MINDS.remove(e.getEntity().getUUID()));
    }

    // ---- wearing a whole set
    private static void lend(LivingEntity p, Holder<Attribute> a, String key, double v, AttributeModifier.Operation o, boolean on) {
        AttributeInstance i = p.getAttribute(a); if (i == null) return; ResourceLocation id = StarArmory.rl("set_" + key); AttributeModifier had = i.getModifier(id);
        if (!on) { if (had != null) i.removeModifier(id); } else if (had == null || had.amount() != v) i.addOrUpdateTransientModifier(new AttributeModifier(id, v, o));
    }
    private static void tick(ServerPlayer p) {
        Line l = p.isSpectator() ? null : Piece.whole(p); Mind m = MINDS.get(p.getUUID());
        if (l == null && m == null) return;                              // never wore a set, or nothing left to take back
        if (l == Line.OMNI && !asleep(p.level())) {
            if (p.getY() < p.level().getMinBuildHeight() - 4) { back(p); return; }
            if (p.tickCount % 10 == 0 && p.onGround() && firm(p.level(), p.position())) { m = mind(p); m.where = p.level(); m.stood = p.position(); }
        }
        if (p.tickCount % 10 != 0) return; m = mind(p); var add = AttributeModifier.Operation.ADD_VALUE; var share = AttributeModifier.Operation.ADD_MULTIPLIED_BASE;
        lend(p, NeoForgeMod.SWIM_SPEED, "swim", 1, share, tide(l)); lend(p, Attributes.OXYGEN_BONUS, "breath", 1000, add, tide(l)); lend(p, Attributes.WATER_MOVEMENT_EFFICIENCY, "wade", 1, add, tide(l)); lend(p, Attributes.SUBMERGED_MINING_SPEED, "deep", .8, add, tide(l));
        lend(p, Attributes.KNOCKBACK_RESISTANCE, "still", 1, add, belt(l)); lend(p, Attributes.SAFE_FALL_DISTANCE, "land", 2, add, fault(l)); lend(p, NeoForgeMod.CREATIVE_FLIGHT, "fly", 1, add, l == Line.OMNI);
        if (tide(l) && p.isEyeInFluidType(NeoForgeMod.WATER_TYPE.value())) { p.setAirSupply(p.getMaxAirSupply()); p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 260, 0, true, false, false)); }
        if (l != Line.OMNI) return; p.clearFire(); if (p.getFoodData().needsFood()) p.getFoodData().eat(20, 1);
        for (var bad : List.copyOf(p.getActiveEffects())) if (bad.getEffect().value().getCategory() == MobEffectCategory.HARMFUL && !asleep(p.level())) p.removeEffect(bad.getEffect());
    }
    private static boolean firm(Level l, Vec3 at) { BlockPos b = BlockPos.containing(at.x, at.y - .2, at.z); return !l.getBlockState(b).getCollisionShape(l, b).isEmpty(); }
    /** out of the void: to where they last stood, or to the world's spawn when that is gone */
    private static void back(ServerPlayer p) {
        Mind m = mind(p); ServerLevel l = p.serverLevel(); Vec3 to = m.where == l && m.stood != null && firm(l, m.stood) ? m.stood : null;
        if (to == null) { l = p.server.overworld(); BlockPos s = l.getSharedSpawnPos(); l.getChunk(s); to = Vec3.atBottomCenterOf(l.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, s)); }
        p.stopRiding(); p.setDeltaMovement(Vec3.ZERO); p.teleportTo(l, to.x, to.y + .1, to.z, p.getYRot(), p.getXRot()); p.fallDistance = 0; l.sendParticles(ParticleTypes.REVERSE_PORTAL, to.x, to.y + 1, to.z, 80, .3, .6, .3, .2); sound(l, to, SoundEvents.PLAYER_TELEPORT, 1, .6f);
    }

    /** a hit with whatever is in the hand: the wave of the Leviathan set, and every fifth hit twice with the Faultbreaker set */
    private static void struck(ServerPlayer p, LivingEntity e, float much) {
        Line l = Piece.whole(p); if (l == null) return; Mind m = mind(p); ServerLevel w = p.serverLevel(); long now = w.getGameTime(); Vec3 at = e.position().add(0, e.getBbHeight() / 2, 0);
        if (tide(l) && now >= m.wave) { m.wave = now + 20; wave(p, at, 4.5, 1.1); }
        if (fault(l) && ++m.hits >= 5) { m.hits = 0; if (e.isAlive()) hurt(e, p.damageSources().playerAttack(p), much); w.sendParticles(ParticleTypes.CRIT, at.x, at.y, at.z, 24, .4, .5, .4, .6); w.sendParticles(new DustParticleOptions(new org.joml.Vector3f(.43f, 1, .66f), 1.4f), at.x, at.y, at.z, 24, .5, .6, .5, 0); sound(w, at, SoundEvents.AMETHYST_CLUSTER_BREAK, 1, .7f); }
    }
    private static void wave(ServerPlayer p, Vec3 at, double r, double push) {
        ServerLevel w = p.serverLevel(); for (LivingEntity e : monsters(w, at, r, e -> !heavy(e))) e.knockback(push, p.getX() - e.getX(), p.getZ() - e.getZ());
        for (int k = 0; k < 40; k++) { double a = k * Math.PI / 20; w.sendParticles(ParticleTypes.SPLASH, at.x + Math.cos(a) * r * .6, at.y, at.z + Math.sin(a) * r * .6, 3, .2, .1, .2, .1); w.sendParticles(ParticleTypes.BUBBLE_POP, at.x + Math.cos(a) * r * .8, at.y + .2, at.z + Math.sin(a) * r * .8, 1, .1, .1, .1, .02); }
        sound(w, at, SoundEvents.PLAYER_SPLASH_HIGH_SPEED, .7f, 1.2f);
    }
    /** what the Worldeater set takes warms its core; at 40 it bursts */
    private static void heat(Player p, Line l, float much) {
        if (!(p instanceof ServerPlayer s)) return; Mind m = mind(p); long now = p.level().getGameTime(); if (now < m.burst || !Float.isFinite(much)) return; m.heat += much;
        if (m.heat < 40) { s.serverLevel().sendParticles(ParticleTypes.SMALL_FLAME, p.getX(), p.getY() + 1.2, p.getZ(), 2 + (int) (m.heat / 5), .3, .3, .3, .01); return; }
        m.heat = 0; m.burst = now + 60; Vec3 at = p.position().add(0, 1, 0); burst(s, at, 6, l == Line.OMNI ? 60 : 24);
    }
    private static void burst(ServerPlayer p, Vec3 at, double r, float much) {
        ServerLevel w = p.serverLevel(); for (LivingEntity e : monsters(w, at, r, e -> true)) { hurt(e, p.damageSources().playerAttack(p), much); e.igniteForSeconds(5); if (!heavy(e)) e.knockback(.9, at.x - e.getX(), at.z - e.getZ()); }
        w.sendParticles(ParticleTypes.EXPLOSION, at.x, at.y, at.z, 4, r / 5, .3, r / 5, 0); w.sendParticles(ParticleTypes.LAVA, at.x, at.y, at.z, 24, r / 4, .3, r / 4, 0); w.sendParticles(ParticleTypes.FLAME, at.x, at.y, at.z, 90, .3, .3, .3, r * .04); sound(w, at, SoundEvents.GENERIC_EXPLODE.value(), .8f, 1.3f);
    }
    /** landing cracks the ground under whoever wears the Faultbreaker set */
    private static void land(ServerPlayer p, float far) {
        if (far < 3.5f || p.isSpectator()) return; ServerLevel w = p.serverLevel(); double r = Math.min(8, 3 + far / 5); Vec3 at = p.position(); BlockPos under = p.getOnPos(); BlockState b = w.getBlockState(under); if (b.isAir()) return;
        for (LivingEntity e : monsters(w, at, r, e -> true)) { hurt(e, p.damageSources().playerAttack(p), Math.min(60, 6 + far * 1.5f)); if (!heavy(e)) e.push(0, .45, 0); }
        for (int k = 0; k < 6; k++) crack(w, at, k * Math.PI / 3 + p.getRandom().nextDouble(), r, b); sound(w, at, SoundEvents.MACE_SMASH_GROUND, .9f, .9f);
    }
    private static void crack(ServerLevel w, Vec3 at, double a, double r, BlockState b) { for (double d = .6; d < r; d += .5) { double s = Math.sin(d * 2.7 + a * 5) * .35, x = at.x + Math.cos(a) * d - Math.sin(a) * s, z = at.z + Math.sin(a) * d + Math.cos(a) * s; w.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, b), x, at.y + .1, z, 3, .1, .05, .1, .1); w.sendParticles(ParticleTypes.GLOW, x, at.y + .15, z, 1, .05, .05, .05, 0); } }

    // ---- right-clicking the main weapons: how long until the next one, in ticks
    static int strike(Line l, ServerLevel w, ServerPlayer p) {
        Vec3 eye = p.getEyePosition(), look = p.getLookAngle();
        switch (l) {
            case TIDE -> {
                LivingEntity best = null; double score = .94;
                for (LivingEntity e : monsters(w, eye, 24, p::hasLineOfSight)) { double d = e.position().add(0, e.getBbHeight() / 2, 0).subtract(eye).normalize().dot(look); if (d > score) { score = d; best = e; } }
                if (best == null) { sound(w, eye, SoundEvents.TRIDENT_RIPTIDE_1.value(), .4f, 1.6f); return 10; }
                Vec3 to = best.position().add(0, best.getBbHeight() / 2, 0), d = eye.subtract(to); hurt(best, p.damageSources().playerAttack(p), 12);
                if (!heavy(best)) { best.setDeltaMovement(d.normalize().scale(Math.min(2.4, .5 + d.length() * .14)).add(0, .25, 0)); best.hurtMarked = true; }
                for (double k = 0; k < d.length(); k += .35) { Vec3 q = to.add(d.normalize().scale(k)); w.sendParticles(ParticleTypes.BUBBLE_POP, q.x, q.y - .2, q.z, 2, .05, .05, .05, 0); w.sendParticles(ParticleTypes.FALLING_WATER, q.x, q.y - .2, q.z, 1, .05, .05, .05, 0); }
                sound(w, eye, SoundEvents.TRIDENT_RIPTIDE_2.value(), .8f, 1.1f); return 60;
            }
            case FAULT -> {
                Vec3 dir = new Vec3(look.x, 0, look.z); if (dir.lengthSqr() < .01) return 5; dir = dir.normalize(); Set<LivingEntity> hit = new HashSet<>(); BlockPos.MutableBlockPos q = new BlockPos.MutableBlockPos(); double y = p.getY() + .5;
                for (int k = 1; k <= 16; k++) {
                    double x = p.getX() + dir.x * k, z = p.getZ() + dir.z * k; q.set(Mth.floor(x), Mth.floor(y), Mth.floor(z)); int tries = 0;
                    while (tries++ < 3 && !w.getBlockState(q).getCollisionShape(w, q).isEmpty()) q.move(0, 1, 0); if (tries > 3) break; tries = 0; while (tries++ < 4 && w.getBlockState(q.below()).getCollisionShape(w, q.below()).isEmpty()) q.move(0, -1, 0); if (tries > 4) break;
                    y = q.getY() + .5; BlockState b = w.getBlockState(q.below()); w.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, b), x, q.getY() + .1, z, 14, .4, .1, .4, .2); w.sendParticles(new DustParticleOptions(new org.joml.Vector3f(.43f, 1, .66f), 1.6f), x, q.getY() + .4, z, 8, .25, .4, .25, 0);
                    for (LivingEntity e : monsters(w, new Vec3(x, y + .5, z), 1.9, e -> true)) if (hit.add(e)) { hurt(e, p.damageSources().playerAttack(p), 24); if (!heavy(e)) { e.push(0, .55, 0); e.hurtMarked = true; } }
                }
                sound(w, p.position(), SoundEvents.MACE_SMASH_GROUND_HEAVY, 1, .8f); return 80;
            }
            case OMNI -> {
                if (asleep(w)) { p.displayClientMessage(StarArmory.tr("asleep").withColor(l.color), true); return 20; }
                Vec3 end = eye.add(look.scale(24)); HitResult r = w.clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p)); Vec3 at = r.getLocation().subtract(look.scale(1.2)).add(0, .8, 0);
                Hole.open(w, p, at, 120, 11, 60); return 300;
            }
            default -> { return 0; }
        }
    }

    // ---- shields and arrows
    private static void shield(ServerPlayer p, Line l, LivingShieldBlockEvent e) {
        if (busy || !(e.getDamageSource().getEntity() instanceof LivingEntity foe) || !(foe instanceof Enemy)) return; Vec3 at = p.position().add(0, 1, 0);
        if (tide(l)) wave(p, at, 5, 1.4); if (belt(l)) foe.igniteForSeconds(6);
        if (fault(l)) hurt(foe, p.damageSources().thorns(p), Math.min(100, e.getBlockedDamage() * (l == Line.OMNI ? 2 : .6f)));
    }
    private static void landed(ServerPlayer p, AbstractArrow a, HitResult r) {
        Line l = null; for (Line k : Line.values()) if (k.id.equals(a.getPersistentData().getString(SHOT))) l = k; LivingEntity hit = r instanceof EntityHitResult x && x.getEntity() instanceof LivingEntity e && e instanceof Enemy ? e : null; Vec3 at = r.getLocation(); ServerLevel w = p.serverLevel(); if (l == null || a.level() != w) return;
        switch (l) {
            case TIDE -> { if (hit != null) wave(p, at, 3.5, .9); }
            case BELT -> { if (hit != null) burst(p, at, 3.5, 8); }
            case FAULT -> { if (hit != null) { float twice = (float) (a.getDeltaMovement().length() * a.getBaseDamage()) * .5f; LivingEntity e = hit; p.server.tell(new net.minecraft.server.TickTask(p.server.getTickCount() + 6, () -> { if (e.isAlive() && !p.hasDisconnected()) hurt(e, p.damageSources().playerAttack(p), Math.min(80, twice)); })); } }
            case OMNI -> { Mind m = mind(p); long now = w.getGameTime(); if (!asleep(w) && now >= m.open) { m.open = now + 160; Hole.open(w, p, at.add(0, .8, 0), 60, 7, 40); } }
        }
        a.getPersistentData().remove(SHOT);
    }
    private Powers() { }
}
