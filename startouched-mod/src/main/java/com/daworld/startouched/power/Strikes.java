package com.daworld.startouched.power;

import com.daworld.startouched.*;
import com.daworld.startouched.oru.*;
import net.minecraft.core.particles.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.*;
import net.minecraft.server.level.*;
import net.minecraft.sounds.*;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.util.*;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.*;
import net.minecraft.world.phys.*;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;
import net.neoforged.neoforge.event.enchanting.GetEnchantmentLevelEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.*;
import net.neoforged.neoforge.event.entity.player.*;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.*;

import java.util.*;

/** What star-touched weapons do in a fight. Everything beyond the hit itself strikes monsters only: never players, pets or villagers. */
public final class Strikes {
    /** what is going on around one player */
    private static final class State { boolean crit, strong = true; int fast, hits; long fastUntil, shellUntil, areaAt, holeAt; double shell; }
    private record Cloud(ServerLevel level, Vec3 at, double r, long until, float damage, UUID owner) { }
    private static final class Rust { int n; long until; }
    private static final Map<UUID, State> STATES = new HashMap<>(); private static final List<Cloud> CLOUDS = new ArrayList<>(); private static final Map<LivingEntity, Rust> RUST = new WeakHashMap<>();
    private static final ResourceLocation ID = StarTouched.rl("touch"), FAST = StarTouched.rl("overclock"), RUSTED = StarTouched.rl("rust");
    public static final int HORIZON_WAIT = 400;
    /** true while a power strikes: what it does sets off no further powers */
    private static boolean busy;
    private static State state(Player p) { return STATES.computeIfAbsent(p.getUUID(), k -> new State()); }

    public static void init() {
        var bus = NeoForge.EVENT_BUS;
        bus.addListener(EventPriority.LOWEST, Strikes::attributes); bus.addListener(Strikes::luck); bus.addListener((AttackEntityEvent e) -> { if (!e.getEntity().level().isClientSide) { State s = state(e.getEntity()); s.strong = e.getEntity().getAttackStrengthScale(.5f) > .8f; s.crit = false; } });
        bus.addListener(EventPriority.LOW, Strikes::crit); bus.addListener(EventPriority.LOW, Strikes::incoming); bus.addListener(Strikes::hit); bus.addListener(Strikes::killed); bus.addListener(Strikes::drops);
        bus.addListener((LivingExperienceDropEvent e) -> { Touch t = e.getAttackingPlayer() == null ? null : Touch.of(e.getAttackingPlayer().getMainHandItem()); double n = t == null ? 0 : t.level(Power.GOLD); if (n > 0) e.setDroppedExperience((int) Math.round(e.getDroppedExperience() * (1 + Power.GOLD.share(n, 0)))); });
        bus.addListener(Strikes::use); bus.addListener(Strikes::draw); bus.addListener((PlayerTickEvent.Post e) -> { if (e.getEntity() instanceof ServerPlayer p) tick(p); }); bus.addListener(Strikes::world); bus.addListener(Strikes::shot);
        bus.addListener((PlayerEvent.PlayerLoggedOutEvent e) -> STATES.remove(e.getEntity().getUUID())); bus.addListener((ServerStoppedEvent e) -> { STATES.clear(); CLOUDS.clear(); RUST.clear(); });
    }

    // ---- the weapon's own numbers
    private static void attributes(ItemAttributeModifierEvent e) {
        Touch t = Touch.of(e.getItemStack()); if (t == null) return; var g = EquipmentSlotGroup.MAINHAND; double hit = Touch.own(e.getModifiers(), Attributes.ATTACK_DAMAGE), pace = 4 + Touch.own(e.getModifiers(), Attributes.ATTACK_SPEED); double n;
        if (hit > 0) add(e, Attributes.ATTACK_DAMAGE, (1 + hit) * StarTouched.damage(t.count(), t.awakened())); if (hit > 0 && pace > 0) add(e, Attributes.ATTACK_SPEED, pace * StarTouched.speed(t.count()));
        if ((n = t.level(Power.TIN)) > 0 && !Touch.ranged(e.getItemStack())) add(e, Attributes.ENTITY_INTERACTION_RANGE, Power.TIN.at(n, 0));
        if ((n = t.level(Power.ALUMINUM)) > 0) e.addModifier(Attributes.MOVEMENT_SPEED, new AttributeModifier(ID, Power.ALUMINUM.share(n, 0), AttributeModifier.Operation.ADD_MULTIPLIED_BASE), g);
        if ((n = t.level(Power.NETHERITE)) > 0) { add(e, Attributes.ARMOR, Power.NETHERITE.at(n, 0)); add(e, Attributes.KNOCKBACK_RESISTANCE, Power.NETHERITE.at(n, 1) / 100); }
    }
    private static void add(ItemAttributeModifierEvent e, net.minecraft.core.Holder<Attribute> a, double v) { if (v != 0) e.addModifier(a, new AttributeModifier(ID, Math.round(v * 100) / 100., AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND); }
    private static void luck(GetEnchantmentLevelEvent e) { Touch t = Touch.of(e.getStack()); double n = t == null ? 0 : t.level(Power.EMERALD); if (n > 0 && e.isTargetting(Enchantments.LOOTING)) e.getHolder(Enchantments.LOOTING).ifPresent(h -> e.getEnchantments().set(h, e.getEnchantments().getLevel(h) + (int) (n + 1e-6))); }

    /** Long Arm on a bow: its shots leave faster. Marked, since a shot joins a world again when it goes through a portal */
    private static void shot(EntityJoinLevelEvent e) {
        if (e.getLevel().isClientSide || e.loadedFromDisk() || !(e.getEntity() instanceof Projectile a) || !(a.getOwner() instanceof Player) || a.getWeaponItem() == null || !Touch.ranged(a.getWeaponItem())) return; Touch t = Touch.of(a.getWeaponItem()); double n = t == null ? 0 : t.level(Power.TIN); String mark = ID.toString();
        if (n == 0 || a.getPersistentData().getBoolean(mark)) return; a.getPersistentData().putBoolean(mark, true); a.setDeltaMovement(a.getDeltaMovement().scale(1 + Power.TIN.share(n, 1)));
    }

    // ---- a hit
    /** the weapon a player hit with, by hand or from afar */
    private static ItemStack weapon(DamageSource s) { ItemStack w = s.getWeaponItem(); return w == null ? ItemStack.EMPTY : w; }
    /** whether powers may touch it at all */
    static boolean fair(Entity e) { return e instanceof LivingEntity && !(e instanceof Player) && !(e instanceof AbstractVillager) && !(e instanceof Keeper) && !(e instanceof OwnableEntity o && o.getOwnerUUID() != null); }
    static List<LivingEntity> foes(Level l, Vec3 at, double r, Entity but) { return l.getEntitiesOfClass(LivingEntity.class, new AABB(at, at).inflate(r), e -> e != but && e instanceof Enemy && e.isAlive() && fair(e) && e.getBoundingBox().getCenter().distanceTo(at) <= r + e.getBbWidth() / 2); }
    static DamageSource starfire(Player p) { return p.level().damageSources().source(Reg.STARFIRE, p); }
    static void strike(Player p, LivingEntity e, double damage) { if (damage <= 0 || !e.isAlive()) return; boolean was = busy; busy = true; try { e.hurt(starfire(p), (float) damage); } finally { busy = was; } }

    private static double critChance(Touch t) { double n = t.level(Power.QUARTZ); return StarTouched.crit(t.count()) + (n > 0 ? Power.QUARTZ.at(n, 0) / 100 : 0); }
    private static float critForce(Touch t) { double n = t.level(Power.QUARTZ); return n > 0 ? (float) Power.QUARTZ.share(n, 1) : 0; }
    private static void crit(CriticalHitEvent e) {
        Player p = e.getEntity(); Touch t = Touch.of(p.getMainHandItem()); if (t == null || p.level().isClientSide) return; State s = state(p); if (!e.isCriticalHit() && s.strong && p.getRandom().nextDouble() < critChance(t)) { e.setCriticalHit(true); e.setDisableSweep(false); e.setDamageMultiplier(Math.max(1.5f, e.getDamageMultiplier())); }
        if (e.isCriticalHit()) { s.crit = true; e.setDamageMultiplier(e.getDamageMultiplier() + critForce(t)); }
    }
    private static void incoming(LivingIncomingDamageEvent e) {
        LivingEntity v = e.getEntity(); if (!(v.level() instanceof ServerLevel l)) return; long now = l.getGameTime();
        if (v instanceof ServerPlayer p) { State s = STATES.get(p.getUUID()); if (s != null && s.shellUntil > now) e.setAmount(e.getAmount() * (float) (1 - Math.min(.6, Power.COBBLESTONE.share(s.shell, 0)))); }
        if (busy || !(e.getSource().getEntity() instanceof ServerPlayer p)) return; ItemStack w = weapon(e.getSource()); Touch t = Touch.of(w); if (t == null) return; double k = 1; double n;
        if (e.getSource().getDirectEntity() instanceof Projectile) { State s = state(p); s.strong = true; k += StarTouched.damage(t.count(), t.awakened()); s.crit = p.getRandom().nextDouble() < critChance(t); if (s.crit) k *= 1.5 + critForce(t); }
        if ((n = t.level(Power.COAL)) > 0 && v.isOnFire()) k += Power.COAL.share(n, 1); if ((n = t.level(Power.IRON)) > 0) k += Power.IRON.share(n, 0) * Math.min(20, v.getArmorValue()) / 20;
        if ((n = t.level(Power.SILVER)) > 0) { if (v.getType().is(EntityTypeTags.UNDEAD)) k += Power.SILVER.share(n, 0); if (dark(l)) k += Power.SILVER.share(n, 1); } if (k != 1) e.setAmount((float) (e.getAmount() * k));
    }
    /** night, and wherever there is no day */
    private static boolean dark(Level l) { return l.dimensionType().hasFixedTime() || !l.dimensionType().hasSkyLight() || l.isNight(); }

    private static void hit(LivingDamageEvent.Post e) {
        LivingEntity v = e.getEntity(); if (busy || !(e.getSource().getEntity() instanceof ServerPlayer p) || p == v || !(v.level() instanceof ServerLevel l) || e.getNewDamage() <= 0) return; ItemStack w = weapon(e.getSource()); Touch t = Touch.of(w); if (t == null || !fair(v)) return;
        State s = state(p); boolean far = e.getSource().getDirectEntity() instanceof Projectile; if (!far && !s.strong) return; long now = l.getGameTime(); float d = e.getNewDamage(); Vec3 at = v.getBoundingBox().getCenter(); double n; boolean first = s.areaAt != now; s.areaAt = now;
        for (Power q : t.kinds()) { sparks(l, q, at, 5 + t.count(), v.getBbWidth() / 2); }
        // what each hit does to the one it lands on
        if ((n = t.level(Power.COAL)) > 0) v.igniteForSeconds((float) Power.COAL.at(n, 0));
        if ((n = t.level(Power.LAPIS)) > 0) strike(p, v, d * Power.LAPIS.share(n, 0));
        if ((n = t.level(Power.LEAD)) > 0) { v.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, Math.max(0, (int) Math.round(Power.LEAD.at(n, 0) / 15) - 1)), p); if (n >= 4) v.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 0), p); }
        if ((n = t.level(Power.ZINC)) > 0) rust(v, n, now);
        // and once for each swing or shot, however many it caught
        if (first) {
            if ((n = t.level(Power.COBBLESTONE)) > 0) { s.shell = n; s.shellUntil = now + 60; }
            if ((n = t.level(Power.REDSTONE)) > 0) { s.fast = Math.min(5, s.fast + 1); s.fastUntil = now + 60; fast(p, s.fast * Power.REDSTONE.share(n, 0)); }
            if ((n = t.level(Power.COPPER)) > 0) arc(l, p, v, (int) Power.COPPER.at(n, 0), d * .01 * 20 * StarTouched.strength());
            if ((n = t.level(Power.OSMIUM)) > 0) for (LivingEntity o : foes(l, at, Power.OSMIUM.at(n, 0), v)) pull(o, at, .45);
            if ((n = t.level(Power.URANIUM)) > 0) cloud(l, p, v.position(), 1.5 + .3 * n, d * Power.URANIUM.share(n, 0));
            if ((n = t.level(Power.DIAMOND)) > 0 && s.crit) { for (LivingEntity o : foes(l, at, 3.5, null)) strike(p, o, d * Power.DIAMOND.share(n, 0)); l.sendParticles(dust(Power.DIAMOND.color, 1.3f), at.x, at.y, at.z, 40, 1.1, .8, 1.1, 0); l.sendParticles(ParticleTypes.END_ROD, at.x, at.y, at.z, 14, .2, .2, .2, .25); sound(l, at, SoundEvents.AMETHYST_CLUSTER_BREAK, 1.2f, .8f); }
            if ((n = t.level(Power.STARDUST)) > 0 && ++s.hits >= Power.STARDUST.at(n, 0)) { s.hits = 0; for (LivingEntity o : foes(l, at, 3, null)) strike(p, o, d * StarTouched.strength()); for (int k = 0; k < 24; k++) l.sendParticles(ParticleTypes.END_ROD, at.x + k * .08, at.y + k * .7, at.z, 1, .04, .04, .04, 0); l.sendParticles(ParticleTypes.FIREWORK, at.x, at.y, at.z, 30, .3, .3, .3, .2); sound(l, at, SoundEvents.FIREWORK_ROCKET_LARGE_BLAST, 1, 1.3f); }
            if (far && t.awakened() && now >= s.holeAt) { s.holeAt = now + HORIZON_WAIT; Horizon.open(l, p, at, d, t.look()); }
        }
    }
    /** the hit leaps on to the nearest monsters, one after the other */
    private static void arc(ServerLevel l, ServerPlayer p, LivingEntity from, int jumps, double damage) {
        Set<Entity> done = new HashSet<>(Set.of(from)); Vec3 at = from.getBoundingBox().getCenter();
        for (int k = 0; k < jumps; k++) { Vec3 a = at; LivingEntity to = foes(l, at, 5, null).stream().filter(e -> !done.contains(e)).min(Comparator.comparingDouble(e -> e.distanceToSqr(a))).orElse(null); if (to == null) return; done.add(to); Vec3 b = to.getBoundingBox().getCenter(); for (int j = 0; j <= 10; j++) { Vec3 q = a.lerp(b, j / 10.); l.sendParticles(ParticleTypes.ELECTRIC_SPARK, q.x, q.y, q.z, 1, .06, .06, .06, 0); } strike(p, to, damage); at = b; }
    }
    private static void rust(LivingEntity v, double n, long now) { Rust r = RUST.computeIfAbsent(v, k -> new Rust()); r.n = Math.min(10, r.n + 1); r.until = now + 120; var a = v.getAttribute(Attributes.ARMOR); if (a != null) a.addOrUpdateTransientModifier(new AttributeModifier(RUSTED, -Math.min(.9, r.n * Power.ZINC.share(n, 0)), AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)); }
    private static void cloud(ServerLevel l, ServerPlayer p, Vec3 at, double r, double damage) { CLOUDS.removeIf(c -> c.owner.equals(p.getUUID()) && c.level == l && c.at.distanceTo(at) < 1); if (CLOUDS.size() < 200) CLOUDS.add(new Cloud(l, at, r, l.getGameTime() + 80, (float) damage, p.getUUID())); }
    static void pull(LivingEntity e, Vec3 to, double force) { Vec3 d = to.subtract(e.getBoundingBox().getCenter()); if (d.lengthSqr() < .2 || e.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE) >= 1) return; e.setDeltaMovement(e.getDeltaMovement().scale(.6).add(d.normalize().scale(Math.min(force, d.length() * .3)))); e.hurtMarked = true; }

    // ---- a kill
    private static void killed(LivingDeathEvent e) { if (e.getSource().getEntity() instanceof ServerPlayer p && e.getEntity() instanceof Enemy && Touch.of(weapon(e.getSource())) != null) Story.of(p).kill(p); }
    private static void drops(LivingDropsEvent e) {
        if (!(e.getSource().getEntity() instanceof ServerPlayer p) || !(e.getEntity().level() instanceof ServerLevel l) || !(e.getEntity() instanceof Enemy)) return; Touch t = Touch.of(weapon(e.getSource())); if (t == null) return; double n; Vec3 at = e.getEntity().position();
        if ((n = t.level(Power.GOLD)) > 0 && p.getRandom().nextInt(100) < Power.GOLD.at(n, 1)) e.getDrops().add(new ItemEntity(l, at.x, at.y + .3, at.z, new ItemStack(Items.GOLD_NUGGET, 1 + p.getRandom().nextInt(3))));
        if ((n = t.level(Power.NICKEL)) > 0) { for (ItemEntity i : e.getDrops()) i.setPos(p.getX(), p.getY() + .2, p.getZ()); for (ItemEntity i : l.getEntitiesOfClass(ItemEntity.class, new AABB(at, at).inflate(Power.NICKEL.at(n, 0)), i -> !i.hasPickUpDelay())) i.teleportTo(p.getX(), p.getY() + .2, p.getZ()); }
    }

    // ---- time
    private static void fast(Player p, double by) { var a = p.getAttribute(Attributes.ATTACK_SPEED); if (a == null) return; if (by > 0) a.addOrUpdateTransientModifier(new AttributeModifier(FAST, by, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)); else a.removeModifier(FAST); }
    private static void tick(ServerPlayer p) { State s = STATES.get(p.getUUID()); if (s == null || s.fast == 0) return; Touch t = Touch.of(p.getMainHandItem()); if (p.level().getGameTime() > s.fastUntil || t == null || t.level(Power.REDSTONE) == 0) { s.fast = 0; fast(p, 0); } }
    /** an overclocked bow is drawn faster as well; both sides see the same pace, since the game tells the player's own copy */
    private static void draw(LivingEntityUseItemEvent.Tick e) { if (!(e.getEntity() instanceof Player p) || !(Touch.ranged(e.getItem()))) return; var a = p.getAttribute(Attributes.ATTACK_SPEED); var m = a == null ? null : a.getModifier(FAST); if (m != null && Mth.floor((e.getDuration() + 1) * m.amount()) != Mth.floor(e.getDuration() * m.amount())) e.setDuration(e.getDuration() - 1); }
    private static void world(ServerTickEvent.Post e) {
        int now = e.getServer().getTickCount();
        if (!CLOUDS.isEmpty()) CLOUDS.removeIf(c -> {
            long t = c.level.getGameTime(); if (t > c.until) return true; if (t % 3 == 0) c.level.sendParticles(dust(0x8CE246, 1.6f), c.at.x, c.at.y + .4, c.at.z, 7, c.r * .45, .3, c.r * .45, 0);
            if (t % 10 == 0 && c.level.getPlayerByUUID(c.owner) instanceof ServerPlayer p) for (LivingEntity v : foes(c.level, c.at.add(0, .6, 0), c.r, null)) strike(p, v, c.damage); return false;
        });
        if (now % 20 == 0 && !RUST.isEmpty()) RUST.entrySet().removeIf(r -> { LivingEntity v = r.getKey(); if (v.isAlive() && v.level().getGameTime() <= r.getValue().until) return false; var a = v.getAttribute(Attributes.ARMOR); if (a != null) a.removeModifier(RUSTED); return true; });
    }

    // ---- the black hole of an awakened weapon
    private static void use(PlayerInteractEvent.RightClickItem e) {
        Player p = e.getEntity(); Touch t = Touch.of(e.getItemStack()); if (e.getHand() != net.minecraft.world.InteractionHand.MAIN_HAND || t == null || !t.awakened() || !p.isShiftKeyDown() || Touch.ranged(e.getItemStack())) return;
        e.setCanceled(true); e.setCancellationResult(net.minecraft.world.InteractionResult.sidedSuccess(p.level().isClientSide)); if (p instanceof ServerPlayer q) horizon(q, t);
    }
    public static boolean horizon(ServerPlayer p, Touch t) {
        State s = state(p); ServerLevel l = p.serverLevel(); long now = l.getGameTime(), wait = s.holeAt - now; if (wait > 0 && wait <= HORIZON_WAIT) { p.displayClientMessage(StarTouched.tr("horizon.wait", (wait + 19) / 20).withColor(0xB79AE0), true); return false; }
        Vec3 a = p.getEyePosition(), b = a.add(p.getLookAngle().scale(18)); HitResult h = l.clip(new ClipContext(a, b, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p)); Vec3 to = h.getType() == HitResult.Type.MISS ? b : h.getLocation().subtract(p.getLookAngle().scale(.8));
        for (LivingEntity o : l.getEntitiesOfClass(LivingEntity.class, new AABB(a, to).inflate(1), o -> o != p && fair(o) && o.isAlive())) { var c = o.getBoundingBox().inflate(.4).clip(a, to); if (c.isPresent() && c.get().distanceTo(a) < to.distanceTo(a)) to = c.get(); }
        s.holeAt = now + HORIZON_WAIT; Horizon.open(l, p, to, (float) p.getAttributeValue(Attributes.ATTACK_DAMAGE), t.look()); return true;
    }

    public static DustParticleOptions dust(int c, float size) { return new DustParticleOptions(new org.joml.Vector3f((c >> 16 & 255) / 255f, (c >> 8 & 255) / 255f, (c & 255) / 255f), size); }
    static void sparks(ServerLevel l, Power q, Vec3 at, int n, double r) { l.sendParticles(dust(q.color, .9f), at.x, at.y, at.z, n, r + .15, .35, r + .15, 0); if (q.motif == Power.Motif.ZAP) l.sendParticles(ParticleTypes.ELECTRIC_SPARK, at.x, at.y, at.z, 4, r, .3, r, .2); }
    static void sound(ServerLevel l, Vec3 at, SoundEvent s, float v, float pitch) { l.playSound(null, at.x, at.y, at.z, s, SoundSource.PLAYERS, v, pitch); }
}
