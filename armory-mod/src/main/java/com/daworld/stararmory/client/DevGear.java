package com.daworld.stararmory.client;

import com.daworld.stararmory.*;
import com.daworld.stararmory.gear.*;
import com.mojang.logging.LogUtils;
import net.minecraft.client.*;
import net.minecraft.core.*;
import net.minecraft.core.registries.*;
import net.minecraft.resources.*;
import net.minecraft.server.level.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;

import java.util.*;
import java.util.function.*;

/** Development only, with Starwrought's showcase mode "gear": pictures of every set, and each power tried in survival. The quest tabs come after it, in Starwrought's own tour. */
final class DevGear {
    private record Step(int after, Runnable job) { }
    private static final Deque<Step> Q = new ArrayDeque<>(); private static int since; private static boolean planned; private static BlockPos o;
    private static final Map<String, Object> KEEP = new java.util.concurrent.ConcurrentHashMap<>();
    static void init() {
        if (!Boolean.getBoolean("starwrought.showcase") || !"gear".equals(System.getProperty("starwrought.showcaseMode"))) return;
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post e) -> {
            Minecraft mc = Minecraft.getInstance(); if (mc.player == null || mc.level == null || "done".equals(System.getProperty("stararmory.tour"))) return;
            if (!planned) { planned = true; plan(mc); }
            Step s = Q.peek(); if (s != null && ++since >= s.after) { Q.poll(); since = 0; try { s.job.run(); } catch (Throwable x) { LogUtils.getLogger().error("TOUR FAILED gear step", x); } }
        });
    }
    private static void at(int n, Runnable r) { Q.add(new Step(n, r)); }
    private static void log(String s, Object... a) { LogUtils.getLogger().info("TOUR " + s, a); }
    private static void ok(boolean so, String what) { log("{} {}", so ? "ok" : "FAILED", what); }
    private static void server(Consumer<ServerPlayer> job) {
        Minecraft mc = Minecraft.getInstance(); var srv = mc.getSingleplayerServer(); if (srv == null) return;
        srv.execute(() -> { ServerPlayer p = srv.getPlayerList().getPlayer(mc.player.getUUID()); if (p != null) try { job.accept(p); } catch (Throwable x) { LogUtils.getLogger().error("TOUR FAILED gear on the server", x); } });
    }
    private static void shot(String n) { Minecraft mc = Minecraft.getInstance(); Screenshot.grab(mc.gameDirectory, "dw_" + n + ".png", mc.getMainRenderTarget(), m -> { }); }
    private static ItemStack it(String id) { return Reg.ALL.get(id).get().getDefaultInstance(); }
    private static ItemStack other(String id) { return BuiltInRegistries.ITEM.get(ResourceLocation.parse(id)).getDefaultInstance(); }
    private static final String[] PLATE = {"helmet", "chestplate", "leggings", "boots"}, CLOTH = {"hood", "robe", "skirt", "shoes"};
    private static void wear(LivingEntity e, String set, boolean robe) { for (int k = 0; k < 4; k++) e.setItemSlot(Reg.TYPES[k].getSlot(), set == null ? ItemStack.EMPTY : it(set + "_" + (robe ? CLOTH : PLATE)[k])); }
    private static void hold(ItemStack s) { server(p -> { p.getInventory().selected = 0; p.setItemInHand(InteractionHand.MAIN_HAND, s); p.getCooldowns().removeCooldown(s.getItem()); }); Minecraft.getInstance().player.getInventory().selected = 0; }
    /** a clean floor, a fresh player looking south along it */
    private static void fresh(ServerPlayer p) {
        ServerLevel l = p.serverLevel(); for (Entity e : l.getEntities(p, new AABB(o).inflate(60), e -> !(e instanceof net.minecraft.world.entity.player.Player))) e.discard();
        p.setGameMode(GameType.SURVIVAL); p.getAbilities().flying = false; p.onUpdateAbilities(); p.removeAllEffects(); p.setHealth(p.getMaxHealth()); p.clearFire(); p.fallDistance = 0; p.getInventory().clearContent(); p.invulnerableTime = 0; stand(p, 0);
    }
    private static void stand(ServerPlayer p, double up) { p.teleportTo(p.serverLevel(), o.getX() + .5, o.getY() + up, o.getZ() + .5, 0, 0); }
    /** a monster that stands still but can be thrown about */
    private static <T extends Mob> T mob(ServerPlayer p, EntityType<T> t, double x, double z, double health) {
        T h = t.create(p.serverLevel()); h.moveTo(o.getX() + .5 + x, o.getY(), o.getZ() + .5 + z, 180, 0); h.goalSelector.removeAllGoals(g -> true); h.targetSelector.removeAllGoals(g -> true); h.setPersistenceRequired();
        if (health > 0) { h.getAttribute(Attributes.MAX_HEALTH).setBaseValue(health); h.setHealth((float) health); } p.serverLevel().addFreshEntity(h); return h;
    }
    private static LivingEntity kept(String k) { return (LivingEntity) KEEP.get(k); }
    @SuppressWarnings("unchecked") private static List<Float> took() { return (List<Float>) KEEP.get("took"); }
    private static float lost(LivingEntity e) { return e.getMaxHealth() - e.getHealth(); }
    /** a test of a power: what stands ready, ticks until the click, then ticks until it is judged */
    private static void test(String set, boolean robe, Consumer<ServerPlayer> ready, int wait, Runnable act, int then, Consumer<ServerPlayer> judge) {
        at(3, () -> server(p -> { fresh(p); wear(p, set, robe); })); at(14, () -> server(ready)); at(wait, act); at(then, () -> server(judge));
    }
    private static void click() { Minecraft mc = Minecraft.getInstance(); mc.player.getInventory().selected = 0; mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND); }

    private static void plan(Minecraft mc) {
        at(200, () -> { mc.getWindow().setWindowed(1600, 900); mc.options.guiScale().set(3); mc.options.fov().set(70); mc.options.bobView().set(false); mc.resizeDisplay(); });
        at(40, () -> server(p -> {
            o = p.blockPosition().atY(200); ServerLevel l = p.serverLevel(); l.setDayTime(5000); l.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(false, p.server); l.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false, p.server); l.getGameRules().getRule(GameRules.RULE_KEEPINVENTORY).set(true, p.server); p.server.setDifficulty(Difficulty.NORMAL, true);
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-14, -2, -14), o.offset(14, -1, 26))) l.setBlock(q, Blocks.DEEPSLATE_TILES.defaultBlockState(), 2); fresh(p);
            int n = 0, bad = 0; Set<String> made = new TreeSet<>(); for (var r : p.server.getRecipeManager().getRecipes()) if (r.id().getNamespace().equals("stararmory")) { n++; ItemStack i = r.value().getResultItem(p.registryAccess()); if (i.isEmpty()) bad++; else made.add(BuiltInRegistries.ITEM.getKey(i.getItem()).getPath()); }
            Set<String> none = new TreeSet<>(Reg.ALL.keySet()); none.removeAll(made); ok(n == 56 && bad == 0 && none.isEmpty(), "recipes loaded: " + n + ", without a result " + bad + ", items without one " + none);
        }));
        pictures(mc); powers(mc); spells(); hollow();
        at(20, () -> { server(p -> { fresh(p); wear(p, null, false); p.server.setDifficulty(Difficulty.PEACEFUL, true); }); mc.options.setCameraType(CameraType.FIRST_PERSON); }); at(20, () -> { log("GEAR DONE"); System.setProperty("stararmory.tour", "done"); });
    }

    private static void pictures(Minecraft mc) {
        for (Line l : Line.values()) for (boolean robe : new boolean[]{false, true}) {
            String n = "g1_" + l.ordinal() + l.id + (robe ? "_robe" : "_armor"); at(2, () -> { server(p -> { p.setGameMode(GameType.CREATIVE); wear(p, l.id, robe); p.setItemInHand(InteractionHand.MAIN_HAND, it(l.id + (robe ? "_book" : "_weapon"))); p.teleportTo(p.serverLevel(), o.getX() + .5, o.getY(), o.getZ() + .5, 25, 0); }); mc.options.hideGui = true; mc.options.fov().set(52); mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT); });
            at(16, () -> shot(n)); at(1, () -> mc.options.setCameraType(CameraType.THIRD_PERSON_BACK)); at(4, () -> shot(n + "_back"));
        }
        // what is held: seen by oneself and by others, with bow and shield also in use
        for (Line l : Line.values()) for (String k : new String[]{"weapon", "mace", "tool", "bow", "shield", "book"}) {
            String n = "_" + l.ordinal() + l.id + "_" + k; boolean uses = k.equals("bow") || k.equals("shield");
            at(2, () -> { server(p -> { wear(p, l.id, false); p.teleportTo(p.serverLevel(), o.getX() + .5, o.getY(), o.getZ() + .5, 25, 0); p.getInventory().setItem(9, new ItemStack(Items.ARROW, 64)); }); hold(it(l.id + "_" + k)); mc.options.hideGui = false; mc.options.fov().set(70); mc.options.setCameraType(CameraType.FIRST_PERSON); });
            at(32, () -> shot("g2" + n)); at(1, () -> { mc.options.fov().set(45); mc.options.hideGui = true; mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT); }); at(3, () -> shot("g3" + n));
            if (uses) { at(1, () -> { mc.options.keyUse.setDown(true); click(); mc.options.hideGui = false; mc.options.fov().set(70); mc.options.setCameraType(CameraType.FIRST_PERSON); }); at(22, () -> shot("g2" + n + "_use")); at(1, () -> { mc.options.hideGui = true; mc.options.fov().set(45); mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT); }); at(3, () -> { shot("g3" + n + "_use"); mc.options.keyUse.setDown(false); mc.gameMode.releaseUsingItem(mc.player); }); }
        }
        // on others
        at(3, () -> { mc.options.setCameraType(CameraType.FIRST_PERSON); mc.options.hideGui = true; mc.options.fov().set(60); server(p -> { fresh(p); wear(p, null, false); int x = -3; for (Line l : Line.values()) { Mob h = l.ordinal() % 2 == 0 ? mob(p, EntityType.HUSK, x, 5, 0) : mob(p, EntityType.SKELETON, x, 5, 0); h.setNoAi(true); wear(h, l.id, l == Line.BELT); h.setItemInHand(InteractionHand.MAIN_HAND, it(l.id + "_mace")); x += 2; } }); });
        at(20, () -> shot("g4_mobs"));
        at(2, () -> { mc.options.hideGui = false; server(p -> { fresh(p); int k = 0; for (var i : Reg.ALL.values()) if (k < 36) p.getInventory().setItem((k++ + 9) % 36, i.get().getDefaultInstance()); }); }); at(10, () -> mc.setScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(mc.player))); at(15, () -> { shot("g5_items1"); mc.setScreen(null); });
        at(2, () -> server(p -> { p.getInventory().clearContent(); int k = -20; for (var i : Reg.ALL.values()) if (k++ >= 0 && k <= 36) p.getInventory().setItem((k + 8) % 36, i.get().getDefaultInstance()); })); at(10, () -> mc.setScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(mc.player))); at(15, () -> { shot("g5_items2"); mc.setScreen(null); });
        for (String s : new String[]{"tide_chestplate", "omni_weapon"}) { at(4, () -> { if (com.daworld.starwrought.client.GuideScreen.jei != null) com.daworld.starwrought.client.GuideScreen.jei.accept(it(s), true); else log("FAILED no recipe viewer"); }); at(25, () -> { shot("g6_jei_" + s); mc.setScreen(null); }); }
        at(4, () -> { ok(com.daworld.ironstar.client.GuideScreen.openBook("stararmory"), "the guide opens at our chapters"); }); at(25, () -> { shot("g7_guide"); if (!com.daworld.ironstar.client.GuideScreen.open(StarArmory.rl("omni_helmet"))) log("the guide has no page of its own for the black hole helmet"); }); at(25, () -> { shot("g7_guide_hole"); mc.setScreen(null); });
    }

    private static void powers(Minecraft mc) {
        at(2, () -> { mc.options.hideGui = false; mc.options.fov().set(70); mc.options.setCameraType(CameraType.FIRST_PERSON); });
        for (Line l : Line.values()) test(l.id, false, p -> { }, 12, () -> { }, 1, p -> { int want = 0; for (int a : l.armor) want += a; ok(Piece.whole(p) == l && p.getAttributeValue(Attributes.ARMOR) >= Math.min(30, want), l + " set worn, armor " + p.getAttributeValue(Attributes.ARMOR) + " of " + want); });
        // Leviathan
        test("tide", false, p -> { hold(it("tide_weapon")); KEEP.put("a", mob(p, EntityType.HUSK, 0, 14, 200)); }, 14, DevGear::click, 14, p -> { LivingEntity a = kept("a"); double d = a.distanceTo(p); ok(lost(a) > 0 && d < 9, "the trident pulls: " + lost(a) + " damage, from 14 to " + (int) d + " blocks"); });
        test("tide", false, p -> { KEEP.put("a", mob(p, EntityType.HUSK, 0, 2, 200)); KEEP.put("b", mob(p, EntityType.HUSK, 1.6, 3, 200)); KEEP.put("v", mob(p, EntityType.COW, -3.2, 3, 0)); p.setItemInHand(InteractionHand.MAIN_HAND, it("tide_weapon")); }, 14, () -> server(p -> p.attack(kept("a"))), 12, p -> { double b = kept("b").distanceTo(p), v = kept("v").distanceTo(p); ok(lost(kept("a")) > 0 && b > 4.2 && v < 5 && lost(kept("v")) == 0, "a hit pushes a wave: the husk beside it went from 3.4 to " + String.format("%.1f", b) + ", the cow stayed at " + String.format("%.1f", v)); });
        test("tide", false, p -> { ServerLevel l = p.serverLevel(); for (BlockPos q : BlockPos.betweenClosed(o.offset(-2, 0, 8), o.offset(2, 4, 12))) { boolean wall = Math.abs(q.getX() - o.getX()) == 2 || q.getZ() == o.getZ() + 8 || q.getZ() == o.getZ() + 12; l.setBlock(q, wall ? Blocks.GLASS.defaultBlockState() : Blocks.WATER.defaultBlockState(), 2); } p.setAirSupply(40); p.teleportTo(l, o.getX() + .5, o.getY(), o.getZ() + 10.5, 0, 0); }, 80, () -> { }, 1, p -> { ok(p.isUnderWater() && p.getAirSupply() > 200 && p.getHealth() == p.getMaxHealth(), "breathing under water: air " + p.getAirSupply() + ", under water " + p.isUnderWater()); for (BlockPos q : BlockPos.betweenClosed(o.offset(-2, 0, 8), o.offset(2, 4, 12))) p.serverLevel().setBlock(q, Blocks.AIR.defaultBlockState(), 2); });
        // Worldeater
        test("belt", false, p -> { }, 12, () -> server(p -> { float was = p.getHealth(); p.hurt(p.damageSources().lava(), 10); p.hurt(p.damageSources().onFire(), 5); ok(p.getHealth() == was, "no fire damage"); ok(p.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE) >= 1, "no knockback: " + p.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE)); }), 2, p -> { });
        test("belt", false, p -> { KEEP.put("a", mob(p, EntityType.HUSK, 0, 3, 200)); KEEP.put("v", mob(p, EntityType.VILLAGER, 2, 2, 0)); KEEP.put("w", mob(p, EntityType.WOLF, -2, 2, 0)); }, 10, () -> server(p -> { int n = 0; while (lost(kept("a")) == 0 && n++ < 80) { p.invulnerableTime = 0; p.setHealth(p.getMaxHealth()); p.hurt(p.damageSources().mobAttack(kept("a")), 25); } p.setHealth(p.getMaxHealth()); ok(n < 80, "the core bursts, after " + n + " hits of 25"); }), 4, p -> ok(lost(kept("a")) >= 10 && lost(kept("v")) == 0 && lost(kept("w")) == 0, "the burst took " + lost(kept("a")) + " from the husk, nothing from villager and wolf"));
        // Faultbreaker
        test("fault", false, p -> { KEEP.put("a", mob(p, EntityType.HUSK, 0, 2, 200)); KEEP.put("v", mob(p, EntityType.VILLAGER, 2, 0, 0)); stand(p, 14); }, 45, () -> { }, 1, p -> ok(p.onGround() && p.getHealth() == p.getMaxHealth() && lost(kept("a")) > 0 && lost(kept("v")) == 0, "a fall of 14: lost " + (p.getMaxHealth() - p.getHealth()) + ", the husk " + lost(kept("a"))));
        test("fault", false, p -> { p.setItemInHand(InteractionHand.MAIN_HAND, it("fault_tool")); KEEP.put("a", mob(p, EntityType.IRON_GOLEM, 0, 60, 900)); }, 4, () -> { }, 1, p -> KEEP.put("took", new ArrayList<Float>()));
        for (int k = 0; k < 10; k++) at(24, () -> server(p -> { for (Entity x : p.serverLevel().getEntities(p, new AABB(o).inflate(70), x -> x instanceof Mob)) x.discard(); LivingEntity a = mob(p, EntityType.HUSK, 0, 2, 900); p.attack(a); took().add(lost(a)); }));
        at(4, () -> server(p -> { var t = took(); int twice = 0; for (float f : t) if (f > t.get(0) * 1.5) twice++; ok(twice == 2, "every fifth hit strikes twice: " + t); }));
        test("fault", false, p -> { hold(it("fault_weapon")); p.serverLevel().setBlock(o.offset(0, 0, 7), Blocks.STONE.defaultBlockState(), 2); KEEP.put("a", mob(p, EntityType.HUSK, 0, 12, 200)); KEEP.put("v", mob(p, EntityType.VILLAGER, 0, 5, 0)); }, 14, DevGear::click, 6, p -> { ok(lost(kept("a")) > 0 && lost(kept("v")) == 0, "the crack climbs a step and reaches 12 blocks: " + lost(kept("a")) + " damage"); p.serverLevel().setBlock(o.offset(0, 0, 7), Blocks.AIR.defaultBlockState(), 2); });
        // the black hole
        test("omni", false, p -> { hold(it("omni_weapon")); KEEP.put("a", mob(p, EntityType.HUSK, 3, 14, 900)); KEEP.put("b", mob(p, EntityType.HUSK, -4, 12, 40)); KEEP.put("v", mob(p, EntityType.VILLAGER, 1, 13, 0)); for (int k = 1; k < 3; k++) p.serverLevel().setBlock(o.offset(0, k, 15), Blocks.STONE.defaultBlockState(), 2); }, 14, DevGear::click, 40, p -> { shot2("g8_hole"); var h = p.serverLevel().getEntitiesOfClass(Hole.class, new AABB(o).inflate(40)); ok(h.size() == 1, "one black hole open: " + h.size()); });
        at(85, () -> server(p -> { ok(lost(kept("a")) >= 60 && !kept("b").isAlive() && lost(kept("v")) == 0, "it took " + lost(kept("a")) + " from one husk, the weaker one is dead: " + !kept("b").isAlive() + ", the villager lost " + lost(kept("v"))); ok(p.serverLevel().getEntitiesOfClass(Hole.class, new AABB(o).inflate(40)).isEmpty() && p.serverLevel().getBlockState(o.offset(0, 1, 15)).is(Blocks.STONE), "it closed, and broke no block"); for (int k = 1; k < 3; k++) p.serverLevel().setBlock(o.offset(0, k, 15), Blocks.AIR.defaultBlockState(), 2); }));
        test("omni", true, p -> { p.getFoodData().setFoodLevel(6); p.igniteForSeconds(10); p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.WITHER, 400, 2)); p.hurt(p.damageSources().magic(), 1000); LivingEntity a = mob(p, EntityType.HUSK, 0, 2, 0); p.invulnerableTime = 0; p.hurt(p.damageSources().mobAttack(a), 1000); }, 14, () -> { }, 1, p -> { ok(p.isAlive() && p.getHealth() == p.getMaxHealth() && !p.isOnFire() && p.getActiveEffects().isEmpty(), "nothing hurts: health " + p.getHealth() + ", effects " + p.getActiveEffects().size()); ok(p.getFoodData().getFoodLevel() == 20 && p.mayFly(), "fed " + p.getFoodData().getFoodLevel() + ", can fly " + p.mayFly()); });
        test("omni", false, p -> { }, 14, () -> server(p -> p.teleportTo(p.serverLevel(), o.getX() + 40, p.level().getMinBuildHeight() - 8, o.getZ() + .5, 0, 0)), 30, p -> ok(p.isAlive() && p.getY() > 190, "the void brings one back, to height " + (int) p.getY()));
        // bows: a real pull and release
        for (Line l : Line.values()) {
            test(l.id, false, p -> { hold(it(l.id + "_bow")); if (l != Line.OMNI) p.getInventory().setItem(9, new ItemStack(Items.ARROW, 5)); KEEP.put("a", mob(p, EntityType.HUSK, 0, 9, 900)); }, 14, () -> { mc.options.keyUse.setDown(true); click(); }, 26, p -> { });
            at(1, () -> { mc.options.keyUse.setDown(false); mc.gameMode.releaseUsingItem(mc.player); }); at(22, () -> server(p -> { LivingEntity a = kept("a"); boolean hole = !p.serverLevel().getEntitiesOfClass(Hole.class, new AABB(o).inflate(40)).isEmpty(); ok(lost(a) > 0 && (l != Line.OMNI || hole) && (l != Line.BELT || a.isOnFire()), l + " bow: " + lost(a) + " damage, at " + String.format("%.1f", a.distanceTo(p)) + " blocks, burning " + a.isOnFire() + ", hole " + hole + ", arrows left " + p.getInventory().countItem(Items.ARROW)); }));
            test(null, false, p -> { hold(it(l.id + "_shield")); Mob a = mob(p, EntityType.HUSK, 0, 1.6, 200); KEEP.put("a", a); }, 14, () -> { mc.options.keyUse.setDown(true); click(); }, 12, p -> { Mob a = (Mob) kept("a"); float was = p.getHealth(); p.invulnerableTime = 0; p.hurt(p.damageSources().mobAttack(a), 10); ok(p.isBlocking() && p.getHealth() == was, l + " shield blocks: raised " + p.isBlocking() + ", lost " + (was - p.getHealth())); });
            at(10, () -> { mc.options.keyUse.setDown(false); mc.gameMode.releaseUsingItem(mc.player); server(p -> { LivingEntity a = kept("a"); boolean pushed = a.distanceTo(p) > 2.4, back = lost(a) > 0; ok(switch (l) { case TIDE -> pushed; case BELT -> a.isOnFire(); case FAULT -> back; case OMNI -> pushed && a.isOnFire() && back; }, l + " shield answers: pushed " + pushed + ", burning " + a.isOnFire() + ", hurt " + lost(a)); }); });
            // tools: every width, by the player's own digging
            test(null, false, p -> { for (BlockPos q : BlockPos.betweenClosed(o.offset(-4, 0, 3), o.offset(4, 8, 3))) p.serverLevel().setBlock(q, Blocks.STONE.defaultBlockState(), 2); p.teleportTo(p.serverLevel(), o.getX() + .5, o.getY() + 2.4, o.getZ() + .5, 0, 0); p.getAbilities().mayfly = p.getAbilities().flying = true; p.onUpdateAbilities(); }, 8, () -> server(p -> {
                for (String k : l == Line.BELT ? new String[]{"tool", "weapon"} : new String[]{"tool"}) { StringBuilder t = new StringBuilder(); int max = k.equals("weapon") || l == Line.OMNI ? 7 : l == Line.TIDE ? 3 : 5; boolean fine = true;
                    for (int w = 1; w <= max; w += 2) { ItemStack s = it(l.id + "_" + k); s.set(Reg.WIDE.get(), w); p.setItemInHand(InteractionHand.MAIN_HAND, s); p.gameMode.destroyBlock(o.offset(0, 4, 3)); int air = 0; for (BlockPos q : BlockPos.betweenClosed(o.offset(-4, 0, 3), o.offset(4, 8, 3))) { if (p.serverLevel().getBlockState(q).isAir()) air++; p.serverLevel().setBlock(q, Blocks.STONE.defaultBlockState(), 2); } t.append(' ').append(air); fine &= air == w * w; }
                    ok(fine, l + " " + k + " digs" + t); }
                ItemStack mace = it(l.id + "_mace"); p.setItemInHand(InteractionHand.MAIN_HAND, mace); LivingEntity a = mob(p, EntityType.HUSK, 0, 1, 900); p.fallDistance = 0; float low, high; p.attack(a); low = lost(a); a.setHealth(900); a.invulnerableTime = 0; p.fallDistance = 10; p.attack(a); high = lost(a); ok(high > low + 10, l + " mace: " + low + " standing, " + high + " after a fall of 10"); p.fallDistance = 0; }), 2, p -> { for (BlockPos q : BlockPos.betweenClosed(o.offset(-4, 0, 3), o.offset(4, 8, 3))) p.serverLevel().setBlock(q, Blocks.AIR.defaultBlockState(), 2); });
        }
        // choosing the width by a real click, and bedrock by a real click
        test(null, false, p -> { hold(it("belt_weapon")); p.setShiftKeyDown(true); p.setXRot(-60); p.teleportTo(p.serverLevel(), o.getX() + .5, o.getY(), o.getZ() + .5, 0, -60); }, 10, () -> mc.options.keyShift.setDown(true), 6, p -> { }); at(2, DevGear::click); at(8, () -> { mc.options.keyShift.setDown(false); server(p -> ok(Arms.Digger.wide(p.getMainHandItem()) == 3, "sneak and right-click: now " + Arms.Digger.wide(p.getMainHandItem()) + " wide")); });
        test(null, false, p -> { hold(it("omni_tool")); p.serverLevel().setBlock(o.offset(0, 1, 3), Blocks.BEDROCK.defaultBlockState(), 3); }, 16, () -> mc.gameMode.startDestroyBlock(o.offset(0, 1, 3), Direction.NORTH), 10, p -> ok(p.serverLevel().getBlockState(o.offset(0, 1, 3)).isAir(), "the black hole tool takes bedrock"));
        // what never wears out does not break
        test(null, false, p -> { }, 6, () -> server(p -> { for (ItemStack s : List.of(it("omni_weapon"), it("omni_mace"), it("omni_tool"), other("starwrought:starfall_blade"), other("starwrought:worldbreaker"), it("fault_weapon"))) { LivingEntity a = mob(p, EntityType.HUSK, 0, 2, 900); p.setItemInHand(InteractionHand.MAIN_HAND, s); for (int k = 0; k < 20 && a.isAlive(); k++) { a.setHealth(900); a.invulnerableTime = 0; p.attack(a); } ok(!p.getMainHandItem().isEmpty(), "whole after 20 hits: " + BuiltInRegistries.ITEM.getKey(s.getItem()) + ", wear " + p.getMainHandItem().getDamageValue()); a.discard(); } }), 3, p -> { });
    }
    private static void shot2(String n) { Minecraft.getInstance().execute(() -> shot(n)); }

    private static double worth(ServerPlayer p, String attribute) { return BuiltInRegistries.ATTRIBUTE.getHolder(ResourceLocation.parse(attribute)).map(p::getAttributeValue).orElse(-1.); }
    private static void spells() {
        String iron = "irons_spellbooks:max_mana", ars = "ars_nouveau:ars_nouveau.perk.max_mana", power = "irons_spellbooks:spell_power";
        test(null, false, p -> { }, 10, () -> { }, 1, p -> { KEEP.put("iron", worth(p, iron)); KEEP.put("ars", worth(p, ars)); KEEP.put("power", worth(p, power)); });
        for (Line l : Line.values()) test(l.id, true, Spells::take, 12, () -> { }, 1, p -> {
            double i = worth(p, iron) - (double) KEEP.get("iron"), a = worth(p, ars) - (double) KEEP.get("ars"), w = worth(p, power) / (double) KEEP.get("power") - 1; ok(Piece.robes(p) == l && Math.abs(i - l.mana) < 1 && Math.abs(a - l.mana) < 1 && Math.abs(w - l.power) < .02, l + " robes: mana +" + i + " and +" + a + ", spell power +" + (int) Math.round(w * 100) + "%"); Spells.book(p, l, () -> worth(p, iron), () -> worth(p, ars)); Spells.cost(p, l); });
        at(2, () -> server(p -> Spells.take(p)));
    }
    /** apart, so that nothing here is looked for without the spell mods */
    private static final class Spells {
        static void book(ServerPlayer p, Line l, Supplier<Double> iron, Supplier<Double> ars) {
            var c = top.theillusivec4.curios.api.CuriosApi.getCuriosInventory(p).orElseThrow(); c.setEquippedCurio("spellbook", 0, ItemStack.EMPTY); ItemStack s = it(l.id + "_book"); boolean slot = c.getStacksHandler("spellbook").isPresent();
            var m = ((io.redspace.ironsspellbooks.item.SpellBook) s.getItem()); m.initializeSpellContainer(s); var box = io.redspace.ironsspellbooks.api.spells.ISpellContainer.get(s); var gives = m.getAttributeModifiers(new top.theillusivec4.curios.api.SlotContext("spellbook", p, 0, false, true), ResourceLocation.parse("stararmory:test"), s);
            c.setEquippedCurio("spellbook", 0, s); double mana = gives.entries().stream().filter(e -> e.getKey().getRegisteredName().endsWith("max_mana")).mapToDouble(e -> e.getValue().amount()).sum();
            ok(slot && box != null && box.getMaxSpellCount() == l.spells && mana >= l.mana, l + " spell book: a slot for it " + slot + ", room for " + (box == null ? -1 : box.getMaxSpellCount()) + " spells, mana +" + mana + " over both mods");
        }
        static void take(ServerPlayer p) { top.theillusivec4.curios.api.CuriosApi.getCuriosInventory(p).orElseThrow().setEquippedCurio("spellbook", 0, ItemStack.EMPTY); }
        static void cost(ServerPlayer p, Line l) {
            var d = io.redspace.ironsspellbooks.api.magic.MagicData.getPlayerMagicData(p); d.setMana(100); float had = d.getMana(); d.setMana(60); boolean free = d.getMana() == had;
            var s = new com.hollingsworth.arsnouveau.api.spell.Spell(com.hollingsworth.arsnouveau.common.spell.method.MethodSelf.INSTANCE, com.hollingsworth.arsnouveau.common.spell.effect.EffectHeal.INSTANCE); int cost = new com.hollingsworth.arsnouveau.api.spell.SpellResolver(com.hollingsworth.arsnouveau.api.spell.SpellContext.fromEntity(s, p, ItemStack.EMPTY)).getResolveCost();
            ok(l == Line.OMNI ? free && cost == 0 : !free && cost > 0, l + " robes: Iron's spells free " + free + ", an Ars healing spell costs " + cost);
        }
    }

    /** in the Hollow Rift the black hole sleeps */
    private static void hollow() {
        ResourceKey<Level> k = ResourceKey.create(Registries.DIMENSION, ResourceLocation.parse("dwquests:the_hollow"));
        at(3, () -> server(p -> { fresh(p); wear(p, "omni", false); hold(it("omni_weapon")); p.teleportTo(p.server.getLevel(k), .5, 65, -12.5, 0, 0); })); at(120, () -> server(p -> { p.teleportTo(p.serverLevel(), .5, 65, -12.5, 0, 0); p.setHealth(p.getMaxHealth()); p.invulnerableTime = 0; p.hurt(p.damageSources().magic(), 6); ok(p.level().dimension() == k && p.getHealth() < p.getMaxHealth(), "in the Hollow Rift one can be hurt: lost " + (p.getMaxHealth() - p.getHealth())); }));
        at(10, DevGear::click); at(10, () -> server(p -> { ok(p.serverLevel().getEntitiesOfClass(Hole.class, p.getBoundingBox().inflate(40)).isEmpty(), "and no black hole opens there"); p.teleportTo(p.server.overworld(), o.getX() + .5, o.getY(), o.getZ() + .5, 0, 0); })); at(60, () -> { });
    }
    private DevGear() { }
}
