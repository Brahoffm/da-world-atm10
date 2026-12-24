package com.daworld.startouched.test;

import com.daworld.startouched.*;
import com.daworld.startouched.forge.*;
import com.daworld.startouched.oru.*;
import com.daworld.startouched.power.*;
import com.daworld.startouched.ship.*;
import net.minecraft.core.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.NbtOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.phys.*;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.gametest.*;

import java.util.*;

/** Weapons, forge, keeper and ship. */
@GameTestHolder(StarTouched.MODID) @PrefixGameTestTemplate(false)
public final class StarTests {
    static final BlockPos MID = new BlockPos(8, 3, 8);
    static void check(GameTestHelper h, boolean ok, String what) { if (!ok) h.fail(what); }
    static void eq(GameTestHelper h, Object want, Object got, String what) { check(h, want.equals(got), what + ": wanted " + want + ", got " + got); }
    static void near(GameTestHelper h, double want, double got, String what) { check(h, Math.abs(want - got) < .02 + Math.abs(want) * .01, what + ": wanted " + want + ", got " + got); }
    static Item item(String id) { Item i = BuiltInRegistries.ITEM.get(ResourceLocation.parse(id)); if (i == Items.AIR) throw new GameTestAssertException("no item " + id); return i; }
    static ServerPlayer player(GameTestHelper h) { ServerPlayer p = h.makeMockServerPlayerInLevel(); p.setGameMode(GameType.SURVIVAL); BlockPos a = h.absolutePos(MID.above()); p.moveTo(a.getX() + .5, a.getY(), a.getZ() + .5); p.getInventory().clearContent(); return p; }
    static ItemStack stars(Item i, Power... all) { ItemStack s = new ItemStack(i); for (Power p : all) s = Touch.add(s, p); return s; }
    static ItemStack five(Item i, Power p) { return stars(i, p, p, p, p, p); }
    static ForgeBE forge(GameTestHelper h) { h.setBlock(MID, Reg.FORGE.get()); ForgeBE f = (ForgeBE) h.getLevel().getBlockEntity(h.absolutePos(MID)); f.energy.set(ForgeBE.ROOM); return f; }
    static ForgeMenu open(ServerPlayer p, ForgeBE f) { ForgeMenu m = new ForgeMenu(1, p.getInventory(), f); p.containerMenu = m; return m; }
    static LivingEntity zombie(GameTestHelper h, BlockPos p) { var z = h.spawnWithNoFreeWill(EntityType.ZOMBIE, p); z.getAttribute(Attributes.MAX_HEALTH).setBaseValue(1000); z.setHealth(1000); z.getAttribute(Attributes.ARMOR).setBaseValue(0); z.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.STONE_BUTTON)); return z; }
    static void hit(ServerPlayer p, LivingEntity v, ItemStack w, float d) { p.setItemInHand(InteractionHand.MAIN_HAND, w); v.invulnerableTime = 0; v.hurt(p.damageSources().playerAttack(p), d); }
    static int count(ServerPlayer p, Item i) { return p.getInventory().countItem(i); }

    @GameTest(template = "arena") public static void everyFileLoads(GameTestHelper h) {
        var srv = h.getLevel().getServer(); StringBuilder bad = new StringBuilder(); boolean all = ModList.get().isLoaded("ironstar") && ModList.get().isLoaded("dwquests"); int n = 0;
        for (var f : srv.getResourceManager().listResources("recipe", r -> r.getNamespace().equals(StarTouched.MODID)).keySet()) { var id = f.withPath(f.getPath().substring(7, f.getPath().length() - 5)); boolean alone = id.getPath().endsWith("_alone"), twin = !alone && srv.getResourceManager().getResource(f.withPath(q -> q.replace(".json", "_alone.json"))).isPresent(), on = srv.getRecipeManager().byKey(id).isPresent(); n++; if (on != (alone ? !all : !twin || all)) bad.append(id).append(' '); }
        check(h, bad.isEmpty(), "recipes that are there when they shouldn't be, or missing: " + bad); check(h, n >= 20, "only " + n + " recipes"); for (int k = 1; k <= StarTouched.STARS; k++) { StarRecipe r = StarRecipe.of(h.getLevel(), k); check(h, r != null, "star " + k); for (var p : r.parts()) check(h, p.getItems().length > 0, "star " + k + " asks for nothing"); check(h, r.power() <= ForgeBE.ROOM, "too much power for star " + k); }
        for (Power p : Power.values()) { check(h, p.singularity() != Items.AIR && p.old() != Items.AIR, "no singularity for " + p); eq(h, List.of(p), Power.of(new ItemStack(p.old())).powers(), "an old singularity"); check(h, Power.of(new ItemStack(p.singularity())).powers().contains(p), "not offered: " + p); } for (Power.Sort k : Power.Sort.values()) for (int q = 0; q <= 5; q++) { check(h, k.item(q) != Items.AIR, k + " " + q); eq(h, q, Power.of(new ItemStack(k.item(q))).step(), "step"); } check(h, Power.cosmic(new ItemStack(item("starwrought:black_hole_singularity"))) && Power.cosmic(new ItemStack(item("starwrought:cosmic_singularity"))) && Power.of(new ItemStack(item("starwrought:cosmic_singularity"))) == null, "cosmic");
        for (String a : List.of("aboard", "met", "first_star", "three_stars", "five_stars", "awakened")) check(h, srv.getAdvancements().get(StarTouched.rl(a)) != null, "advancement " + a); eq(h, 3, BuiltInRegistries.ITEM.getTag(Reg.RELICS).map(t -> t.size()).orElse(0), "relics");
        var s = srv.registryAccess().registryOrThrow(Registries.STRUCTURE); check(h, s.containsKey(StarTouched.rl("ship_belt")) && s.containsKey(StarTouched.rl("ship_end")), "ships"); check(h, srv.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).containsKey(Reg.STARFIRE.location()), "damage type"); h.succeed();
    }

    // ---- weapons
    @GameTest(template = "arena") public static void whatCountsAsAWeapon(GameTestHelper h) {
        for (Item i : List.of(Items.IRON_SWORD, Items.NETHERITE_AXE, Items.BOW, Items.CROSSBOW, Items.TRIDENT, Items.MACE)) check(h, Touch.fits(new ItemStack(i)), i + " is a weapon"); for (Item i : List.of(Items.DIAMOND_PICKAXE, Items.NETHERITE_SHOVEL, Items.IRON_HOE, Items.SHIELD, Items.DIAMOND_CHESTPLATE, Items.STICK, Items.FISHING_ROD, Items.ENDER_PEARL)) check(h, !Touch.fits(new ItemStack(i)), i + " is no weapon"); h.succeed();
    }
    @GameTest(template = "arena") public static void starsAddToTheWeaponsOwn(GameTestHelper h) {
        ItemStack s = new ItemStack(Items.DIAMOND_SWORD); double was = total(s, Attributes.ATTACK_DAMAGE), pace = total(s, Attributes.ATTACK_SPEED); near(h, 6, was, "a diamond sword"); near(h, was + 7 * .08, total(stars(Items.DIAMOND_SWORD, Power.IRON), Attributes.ATTACK_DAMAGE), "one star"); near(h, was + 7 * .40, total(five(Items.DIAMOND_SWORD, Power.IRON), Attributes.ATTACK_DAMAGE), "five stars"); ItemStack a = Touch.awaken(five(Items.DIAMOND_SWORD, Power.IRON));
        near(h, was + 7 * .60, total(a, Attributes.ATTACK_DAMAGE), "awakened"); check(h, a.has(DataComponents.UNBREAKABLE) && !a.isDamageableItem(), "still breaks"); near(h, pace + 1.6 * .10, total(five(Items.DIAMOND_SWORD, Power.IRON), Attributes.ATTACK_SPEED), "speed"); near(h, .3 * 6, total(Touch.awaken(five(Items.DIAMOND_SWORD, Power.TIN)), Attributes.ENTITY_INTERACTION_RANGE), "Long Arm"); near(h, 2, total(stars(Items.DIAMOND_SWORD, Power.NETHERITE), Attributes.ARMOR), "Unyielding"); h.succeed();
    }
    static double total(ItemStack s, Holder<Attribute> a) { double[] d = {0}; s.forEachModifier(EquipmentSlot.MAINHAND, (b, m) -> { if (b.equals(a) && m.operation() == AttributeModifier.Operation.ADD_VALUE) d[0] += m.amount(); }); return d[0]; }
    @GameTest(template = "arena") public static void remembersItsStars(GameTestHelper h) {
        ItemStack s = stars(Items.IRON_SWORD, Power.COAL, Power.GOLD, Power.COAL); s.set(DataComponents.CUSTOM_NAME, net.minecraft.network.chat.Component.literal("Old Friend")); var r = h.getLevel().registryAccess(); ItemStack b = ItemStack.parseOptional(r, (net.minecraft.nbt.CompoundTag) s.save(r)); check(h, ItemStack.matches(s, b), "saved and loaded"); Touch t = Touch.of(b); eq(h, 3, t.count(), "stars"); eq(h, 2., t.level(Power.COAL), "Ember"); eq(h, Power.COAL, t.look(), "look"); eq(h, List.of(Power.COAL, Power.GOLD), t.kinds(), "kinds"); eq(h, 3., new Touch(t.stars(), true).level(Power.COAL), "awakened");
        eq(h, Power.GOLD, new Touch(List.of(Power.COAL, Power.GOLD), false).look(), "of two the newer"); eq(h, "Old Friend", Touch.add(b, Power.TIN).getHoverName().getString(), "its name"); var buf = new net.minecraft.network.RegistryFriendlyByteBuf(io.netty.buffer.Unpooled.buffer(), r); ItemStack.STREAM_CODEC.encode(buf, b); check(h, ItemStack.matches(b, ItemStack.STREAM_CODEC.decode(buf)), "sent to a client"); h.succeed();
    }

    /** a higher step makes a stronger star, and weapons from before steps still load */
    @GameTest(template = "arena") public static void stepsMakeItStronger(GameTestHelper h) {
        ItemStack s = Touch.add(Touch.add(new ItemStack(Items.IRON_SWORD), Power.TIN, 5), Power.TIN); near(h, 3, Touch.of(s).level(Power.TIN), "a 5x and a plain one"); near(h, .9, total(s, Attributes.ENTITY_INTERACTION_RANGE), "reach"); near(h, 4, Touch.of(Touch.awaken(s)).level(Power.TIN), "awakened"); eq(h, List.of(5, 0), Touch.of(Touch.awaken(s)).steps(), "steps");
        var r = h.getLevel().registryAccess(); check(h, ItemStack.matches(s, ItemStack.parseOptional(r, (net.minecraft.nbt.CompoundTag) s.save(r))), "saved and loaded"); var old = com.google.gson.JsonParser.parseString("{\"stars\":[\"coal\",\"coal\"]}"); eq(h, 2., Touch.CODEC.parse(com.mojang.serialization.JsonOps.INSTANCE, old).getOrThrow().level(Power.COAL), "an old weapon");
        for (Power p : Power.values()) for (int k = 5; k <= 55; k++) p.text(k / 5.); h.succeed();
    }
    /** Starwrought's Perfect Singularity counts as a 5x of the kind it is turned to, and stays */
    @GameTest(template = "arena") public static void aPerfectOneIsNotUsedUp(GameTestHelper h) {
        ServerPlayer p = player(h); ForgeMenu m = open(p, forge(h)); fill(h, m, new ItemStack(Items.IRON_SWORD), Power.IRON); ItemStack s = new ItemStack(item("starwrought:perfect_singularity")); p.setItemInHand(InteractionHand.MAIN_HAND, s); s.use(h.getLevel(), p, InteractionHand.MAIN_HAND); p.setItemInHand(InteractionHand.OFF_HAND, s); s.use(h.getLevel(), p, InteractionHand.OFF_HAND);
        eq(h, 5, Power.of(s).step(), "its step"); eq(h, Power.Sort.LIGHT.powers, Power.of(s).powers(), "turned twice"); m.in.setItem(1, s.copy()); m.choose(Power.STARDUST); check(h, m.work(p), "the forge: " + m.say()); check(h, Power.endless(m.in.getItem(1)), "it was used up"); h.succeed();
    }
    /** Oru makes a Star of the Sereth for those who finished their story, as often as they bring what it takes */
    @GameTest(template = "arena", timeoutTicks = 400) public static void oruMakesStars(GameTestHelper h) {
        ServerPlayer p = player(h); var k = Reg.KEEPER.get().create(h.getLevel()); k.moveTo(h.absolutePos(MID).getCenter()); h.getLevel().addFreshEntity(k); eq(h, com.daworld.startouched.oru.Talk.Star.NOT_YET, com.daworld.startouched.oru.Talk.star(p, k), "too early");
        com.daworld.startouched.oru.Story.of(p).step = com.daworld.startouched.oru.Story.DONE; eq(h, com.daworld.startouched.oru.Talk.Star.NO_PARTS, com.daworld.startouched.oru.Talk.star(p, k), "nothing to give"); com.daworld.startouched.oru.Talk.STAR_PARTS.forEach((i, n) -> { for (int c = n; c > 0; c -= 64) p.getInventory().add(new ItemStack(item(i), Math.min(64, c))); });
        check(h, com.daworld.startouched.oru.Talk.star(p, k, true), "begun"); com.daworld.startouched.oru.Talk.STAR_PARTS.forEach((i, n) -> eq(h, 0, count(p, item(i)), "left of " + i)); eq(h, com.daworld.startouched.oru.Talk.Star.BUSY, com.daworld.startouched.oru.Talk.star(p, k), "at work"); h.succeedWhen(() -> h.assertTrue(count(p, Reg.SERETH.get()) == 1, "no star yet"));
    }
    @GameTest(template = "arena") public static void thePlayerPicksThePower(GameTestHelper h) {
        ServerPlayer p = player(h); ForgeMenu m = open(p, forge(h)); m.in.setItem(0, new ItemStack(Items.IRON_SWORD)); m.in.setItem(1, new ItemStack(Power.Sort.SOUL.item(2))); for (int k = 0; k < 4; k++) { check(h, m.clickMenuButton(p, k + 1), "button"); eq(h, Power.Sort.SOUL.powers.get(k), m.chosen(), "power " + k); eq(h, List.of(2), Touch.of(m.preview()).steps(), "step"); }
        m.in.setItem(1, new ItemStack(Power.GOLD.old())); eq(h, Power.GOLD, m.chosen(), "an old one has only its own"); h.succeed();
    }

    // ---- powers
    private static net.minecraft.world.entity.projectile.AbstractArrow shoot(GameTestHelper h, ServerPlayer p, ItemStack bow) { var a = ((ArrowItem) Items.ARROW).createArrow(h.getLevel(), new ItemStack(Items.ARROW), p, bow); a.setDeltaMovement(0, 2, 0); h.getLevel().addFreshEntity(a); return a; }
    @GameTest(template = "arena") public static void tinSpeedsUpShots(GameTestHelper h) {
        ServerPlayer p = player(h); near(h, 2, shoot(h, p, new ItemStack(Items.BOW)).getDeltaMovement().y, "a plain bow"); near(h, 2, shoot(h, p, five(Items.BOW, Power.IRON)).getDeltaMovement().y, "without tin"); near(h, 2.12, shoot(h, p, stars(Items.BOW, Power.TIN)).getDeltaMovement().y, "one star"); near(h, 2.6, shoot(h, p, five(Items.CROSSBOW, Power.TIN)).getDeltaMovement().y, "five stars"); near(h, 2.72, shoot(h, p, Touch.awaken(five(Items.BOW, Power.TIN))).getDeltaMovement().y, "awakened");
        near(h, 0, total(five(Items.BOW, Power.TIN), Attributes.ENTITY_INTERACTION_RANGE), "a bow has no reach"); near(h, 1.5, total(five(Items.IRON_SWORD, Power.TIN), Attributes.ENTITY_INTERACTION_RANGE), "a sword has"); h.succeed();
    }
    @GameTest(template = "arena") public static void arcLeapsToMonstersOnly(GameTestHelper h) {
        ServerPlayer p = player(h); LivingEntity a = zombie(h, MID.north(3)), b = zombie(h, MID.north(4)); var v = h.spawnWithNoFreeWill(EntityType.VILLAGER, MID.north(3).east()); var c = h.spawnWithNoFreeWill(EntityType.COW, MID.north(3).west()); float vh = v.getHealth(), ch = c.getHealth(); hit(p, a, Touch.awaken(five(Items.STICK, Power.COPPER)), 50); near(h, 950, a.getHealth(), "the one that was hit"); near(h, 990, b.getHealth(), "the next one"); eq(h, vh, v.getHealth(), "villager"); eq(h, ch, c.getHealth(), "cow"); h.succeed();
    }
    @GameTest(template = "arena") public static void hitsLeaveTheirMark(GameTestHelper h) {
        ServerPlayer p = player(h); LivingEntity a = zombie(h, MID.north(3)); a.getAttribute(Attributes.ARMOR).setBaseValue(20); hit(p, a, stars(Items.STICK, Power.COAL, Power.LEAD, Power.ZINC), 10); check(h, a.isOnFire(), "Ember"); check(h, a.hasEffect(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN), "Dead Weight"); near(h, 19.4, a.getAttributeValue(Attributes.ARMOR), "Corrode"); for (int k = 0; k < 15; k++) hit(p, a, stars(Items.STICK, Power.ZINC), 1); near(h, 14, a.getAttributeValue(Attributes.ARMOR), "Corrode ends at ten");
        LivingEntity b = zombie(h, MID.north(5)); hit(p, b, stars(Items.STICK, Power.LAPIS, Power.LAPIS), 100); near(h, 890, b.getHealth(), "Runeburn"); LivingEntity c = zombie(h, MID.south(4)); c.getAttribute(Attributes.ARMOR).setBaseValue(20); float w = c.getHealth(); hit(p, c, new ItemStack(Items.STICK), 50); float plain = w - c.getHealth(); w = c.getHealth(); hit(p, c, stars(Items.STICK, Power.IRON, Power.IRON), 50); check(h, w - c.getHealth() > plain * 1.12, "Crush: " + plain + " and " + (w - c.getHealth())); h.succeed();
    }
    @GameTest(template = "arena") public static void eachHitSpeedsUp(GameTestHelper h) {
        ServerPlayer p = player(h); LivingEntity a = zombie(h, MID.north(3)); ItemStack s = stars(Items.STICK, Power.REDSTONE); double was = p.getAttributeValue(Attributes.ATTACK_SPEED); hit(p, a, s, 1); check(h, p.getAttributeValue(Attributes.ATTACK_SPEED) > was * 1.02, "Overclock"); h.runAfterDelay(5, h::succeed);
    }
    @GameTest(template = "arena", timeoutTicks = 200) public static void falloutBurnsOn(GameTestHelper h) { ServerPlayer p = player(h); LivingEntity a = zombie(h, MID.north(3)); hit(p, a, Touch.awaken(five(Items.STICK, Power.URANIUM)), 100); float w = a.getHealth(); h.runAfterDelay(100, () -> { check(h, a.getHealth() < w - 100, "only " + (w - a.getHealth())); h.succeed(); }); }
    @GameTest(template = "arena") public static void starfallCountsHits(GameTestHelper h) { ServerPlayer p = player(h); LivingEntity a = zombie(h, MID.north(3)); for (int k = 0; k < 9; k++) { int n = k; h.runAfterDelay(1 + k, () -> { if (n == 8) near(h, 920, a.getHealth(), "eight hits"); hit(p, a, stars(Items.STICK, Power.STARDUST), 10); }); } h.runAfterDelay(12, () -> { near(h, 900, a.getHealth(), "the ninth calls a star"); h.succeed(); }); }
    @GameTest(template = "arena") public static void aBluntHitIsJustAHit(GameTestHelper h) { ServerPlayer p = player(h); LivingEntity a = zombie(h, MID.north(3)); hit(p, a, new ItemStack(Items.STICK), 10); near(h, 990, a.getHealth(), "no stars, no powers"); check(h, !a.isOnFire(), "on fire"); h.succeed(); }
    @GameTest(template = "arena", timeoutTicks = 200) public static void eventHorizonDragsAndBursts(GameTestHelper h) {
        ServerPlayer p = player(h); ItemStack s = Touch.awaken(five(Items.NETHERITE_SWORD, Power.DIAMOND)); p.setItemInHand(InteractionHand.MAIN_HAND, s); s.forEachModifier(EquipmentSlot.MAINHAND, (b, m) -> { var i = p.getAttribute(b); if (i != null) i.addOrUpdateTransientModifier(m); }); p.moveTo(p.getX(), p.getY(), p.getZ(), 180, 20); LivingEntity a = zombie(h, MID.north(5)); var v = h.spawnWithNoFreeWill(EntityType.VILLAGER, MID.north(4)); float vh = v.getHealth(); check(h, Strikes.horizon(p, Touch.of(s)), "opens"); check(h, !Strikes.horizon(p, Touch.of(s)), "opens twice");
        h.runAfterDelay(Horizon.LIFE + 20, () -> { check(h, a.getHealth() < 990, "the zombie has " + a.getHealth()); eq(h, vh, v.getHealth(), "villager"); check(h, h.getLevel().getEntitiesOfClass(Horizon.class, new AABB(h.absolutePos(MID)).inflate(12)).isEmpty(), "it is still open"); h.succeed(); });
    }

    // ---- the forge
    static void fill(GameTestHelper h, ForgeMenu m, ItemStack w, Power p) { m.in.setItem(0, w); m.in.setItem(1, new ItemStack(p.singularity(), 1)); m.choose(p); StarRecipe r = m.next(); if (r != null) for (int k = 0; k < r.parts().size(); k++) { ItemStack[] all = r.parts().get(k).getItems(); m.in.setItem(2 + k, all[0].copyWithCount(r.parts().get(k).count())); } }
    @GameTest(template = "arena", timeoutTicks = 200) public static void forgeGivesAStar(GameTestHelper h) {
        ServerPlayer p = player(h); ForgeBE f = forge(h); ForgeMenu m = open(p, f); eq(h, ForgeMenu.Say.NO_WEAPON, m.say(), "empty"); m.in.setItem(0, new ItemStack(Items.IRON_SWORD)); eq(h, ForgeMenu.Say.NO_SINGULARITY, m.say(), "weapon only"); fill(h, m, new ItemStack(Items.IRON_SWORD), Power.COPPER); f.energy.set(0); eq(h, ForgeMenu.Say.NO_POWER, m.say(), "without power"); check(h, !m.work(p), "works without power"); f.energy.set(ForgeBE.ROOM); check(h, m.work(p), "does not start: " + m.say()); int left = f.energy.getEnergyStored(); eq(h, ForgeBE.ROOM - StarRecipe.of(h.getLevel(), 1).power(), left, "power"); check(h, m.weapon().isEmpty() && m.in.getItem(1).isEmpty(), "takes them"); check(h, !m.work(p), "starts twice");
        h.runAfterDelay(ForgeBE.WORK + 10, () -> { Touch t = Touch.of(m.weapon()); check(h, t != null && t.count() == 1 && t.look() == Power.COPPER, "no star: " + m.weapon()); eq(h, 0, Keep.of(p.server).owed(p.getUUID()), "owed"); eq(h, 1, Story.of(p).best, "story"); h.succeed(); });
    }
    @GameTest(template = "arena", timeoutTicks = 800) public static void allFiveStars(GameTestHelper h) { ServerPlayer p = player(h); ForgeBE f = forge(h); ForgeMenu m = open(p, f); m.in.setItem(0, new ItemStack(Items.IRON_SWORD)); more(h, p, f, m, 0); }
    private static void more(GameTestHelper h, ServerPlayer p, ForgeBE f, ForgeMenu m, int n) {
        eq(h, n, m.stars(), "stars"); if (n == StarTouched.STARS) { eq(h, ForgeMenu.Say.SLEEPING, m.say(), "after five"); check(h, Touch.ready(m.weapon()), "ready"); for (int k = 0; k < 3; k++) check(h, m.in.getItem(2 + k).isEmpty(), "parts left over"); h.succeed(); return; }
        f.energy.set(ForgeBE.ROOM); fill(h, m, m.weapon(), Power.values()[n]); if (!m.next().parts().isEmpty()) { ItemStack part = m.in.removeItem(2, 1); eq(h, ForgeMenu.Say.NO_PARTS, m.say(), "one part short"); if (m.in.getItem(2).isEmpty()) m.in.setItem(2, part); else m.in.getItem(2).grow(1); } check(h, m.work(p), "star " + (n + 1) + ": " + m.say()); h.runAfterDelay(ForgeBE.WORK + 5, () -> more(h, p, f, m, n + 1));
    }
    @GameTest(template = "arena") public static void brokenForgeLosesNothing(GameTestHelper h) { ServerPlayer p = player(h); ForgeBE f = forge(h); ForgeMenu m = open(p, f); fill(h, m, new ItemStack(Items.IRON_SWORD), Power.TIN); check(h, m.work(p), "starts"); h.setBlock(MID, Blocks.AIR); h.runAfterDelay(5, () -> { int had = count(p, Items.IRON_SWORD) + Keep.of(p.server).owed(p.getUUID()); eq(h, 1, had, "swords in the bag or kept"); Keep.give(p.server, p.getUUID(), null); eq(h, 0, Keep.of(p.server).owed(p.getUUID()), "still owed"); h.succeed(); }); }
    @GameTest(template = "arena") public static void closingGivesItBack(GameTestHelper h) { ServerPlayer p = player(h); ForgeMenu m = open(p, forge(h)); fill(h, m, stars(Items.IRON_SWORD, Power.TIN, Power.TIN), Power.TIN); m.removed(p); eq(h, 1, count(p, Items.IRON_SWORD), "sword"); eq(h, 1, count(p, Power.TIN.singularity()), "singularity"); check(h, m.in.isEmpty(), "left in the window"); h.succeed(); }
    @GameTest(template = "arena") public static void shiftClickFindsTheSlot(GameTestHelper h) { ServerPlayer p = player(h); ForgeMenu m = open(p, forge(h)); p.getInventory().setItem(9, new ItemStack(Items.IRON_SWORD)); p.getInventory().setItem(10, new ItemStack(Power.TIN.singularity(), 5)); p.getInventory().setItem(11, new ItemStack(Items.DIRT, 5)); for (int k = 0; k < 3; k++) m.quickMoveStack(p, ForgeMenu.OWN + k); check(h, m.weapon().is(Items.IRON_SWORD), "weapon"); eq(h, 1, m.in.getItem(1).getCount(), "one singularity"); eq(h, 4, count(p, Power.TIN.singularity()), "the rest stays"); eq(h, 5, count(p, Items.DIRT), "dirt"); h.succeed(); }
    @GameTest(template = "arena") public static void shipForgeCantBeTaken(GameTestHelper h) { ServerPlayer p = player(h); h.setBlock(MID, Reg.FORGE.get().defaultBlockState().setValue(ForgeBlock.BOUND, true)); BlockPos a = h.absolutePos(MID); eq(h, 0f, h.getLevel().getBlockState(a).getDestroyProgress(p, h.getLevel(), a), "can be mined"); h.setBlock(MID, Reg.FORGE.get()); p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.NETHERITE_PICKAXE)); check(h, h.getLevel().getBlockState(a).getDestroyProgress(p, h.getLevel(), a) > 0, "one's own can't"); h.succeed(); }

    // ---- the keeper
    static Keeper keeper(GameTestHelper h) { Keeper k = h.spawn(Reg.KEEPER.get(), MID.north(3)); return k; }
    @GameTest(template = "arena", timeoutTicks = 300) public static void fromFirstWordToAwakening(GameTestHelper h) {
        ServerPlayer p = player(h); Keeper k = keeper(h); Story s = Story.of(p); eq(h, 0, Talk.open(p, k).step(), "first words"); eq(h, 1, s.step, "step"); eq(h, 0, Talk.open(p, k).thanks(), "thanks for nothing"); s.touched(p, Touch.of(stars(Items.IRON_SWORD, Power.TIN))); eq(h, 1, Talk.open(p, k).thanks(), "first star"); eq(h, 8, count(p, item("starwrought:void_matter")), "reward"); for (int i = 0; i < 25; i++) s.kill(p); eq(h, 2, Talk.open(p, k).thanks(), "fights"); ItemStack w = five(Items.IRON_SWORD, Power.TIN); s.touched(p, Touch.of(w)); eq(h, 3, Talk.open(p, k).thanks(), "three"); eq(h, 4, Talk.open(p, k).thanks(), "five");
        eq(h, Talk.Rite.NO_WEAPON, Talk.rite(p, k), "empty hands"); p.setItemInHand(InteractionHand.MAIN_HAND, w); eq(h, Talk.Rite.NO_COSMIC, Talk.rite(p, k), "no cosmic"); p.getInventory().setItem(20, new ItemStack(item("starwrought:black_hole_singularity"))); check(h, Talk.awaken(p, k), "begins"); check(h, k.busy() && p.getMainHandItem().isEmpty() && count(p, item("starwrought:black_hole_singularity")) == 0, "takes both"); check(h, !Talk.awaken(p, k), "twice");
        h.runAfterDelay(Keeper.RITE + 10, () -> { ItemStack out = p.getInventory().items.stream().filter(i -> i.is(Items.IRON_SWORD)).findFirst().orElse(ItemStack.EMPTY); check(h, Touch.of(out) != null && Touch.of(out).awakened(), "not awakened: " + out); check(h, !k.busy(), "still busy"); eq(h, 5, Talk.open(p, k).thanks(), "awakened"); eq(h, 1, count(p, Reg.FORGE.get().asItem()), "a forge for home"); eq(h, 0, Talk.open(p, k).thanks(), "rewards twice"); h.succeed(); });
    }
    @GameTest(template = "arena", timeoutTicks = 100) public static void keeperStaysAndCantBeHurt(GameTestHelper h) { ServerPlayer p = player(h); Keeper k = keeper(h); Vec3 at = k.position(); k.hurt(p.damageSources().playerAttack(p), 500); k.push(3, 3, 3); h.runAfterDelay(40, () -> { check(h, k.isAlive() && k.getHealth() == k.getMaxHealth(), "hurt"); check(h, k.position().distanceTo(at) < .01, "moved by " + k.position().distanceTo(at)); h.succeed(); }); }

    // ---- the ship, far away from the other tests
    @GameTest(template = "arena") public static void carvedBlocksTurn(GameTestHelper h) {
        for (int s = 1; s < 255; s++) { int q = s; for (int k = 0; k < 4; k++) q = CarvedBlock.turn(q, Rotation.CLOCKWISE_90); eq(h, s, q, "four quarter turns"); eq(h, s, CarvedBlock.turn(CarvedBlock.turn(s, Rotation.CLOCKWISE_90), Rotation.COUNTERCLOCKWISE_90), "there and back"); eq(h, CarvedBlock.turn(s, Rotation.CLOCKWISE_180), CarvedBlock.turn(CarvedBlock.turn(s, Rotation.CLOCKWISE_90), Rotation.CLOCKWISE_90), "half a turn"); }
        eq(h, 1 << 4, CarvedBlock.turn(1, Rotation.CLOCKWISE_90), "north-west goes north-east"); var b = Reg.CARVED.get("pale_bone").get(); h.setBlock(MID, b); ServerPlayer p = player(h); BlockPos a = h.absolutePos(MID); var d = Block.getDrops(h.getLevel().getBlockState(a), h.getLevel(), a, null, p, new ItemStack(Items.NETHERITE_PICKAXE)); check(h, d.size() == 1 && d.get(0).is(Reg.HULL.get("pale_bone").asItem()), "drops the whole block: " + d); h.succeed();
    }
    static BlockPos put(GameTestHelper h, int n, Rotation r, boolean belt) { BlockPos a = h.absolutePos(MID); BlockPos mid = new BlockPos((a.getX() >> 4) + 200 + n * 24 << 4 | 8, 170, (a.getZ() >> 4) + 200 << 4 | 8); ShipPiece.place(h.getLevel(), mid, r, belt); return mid; }
    @GameTest(template = "arena", timeoutTicks = 1200) public static void shipIsWhole(GameTestHelper h) {
        ServerLevel l = h.getLevel(); int n = 0; for (Rotation r : List.of(Rotation.NONE, Rotation.CLOCKWISE_90)) {
            BlockPos mid = put(h, n++, r, n == 1), f = mid.offset(ShipPlan.FORGE.rotate(r)); ForgeBE b = Aboard.forge(l, f); check(h, b != null, "no forge " + r); Direction d = b.getBlockState().getValue(ForgeBlock.FACING); for (BlockPos spot : List.of(ShipPlan.ARRIVE, ShipPlan.KEEPER)) { BlockPos q = ShipPlan.from(f, d, spot); check(h, !l.getBlockState(q.below()).getCollisionShape(l, q.below()).isEmpty(), "no floor at " + spot + " " + r + ": " + l.getBlockState(q.below())); for (int k = 0; k < (spot == ShipPlan.KEEPER ? 5 : 3); k++) check(h, l.isEmptyBlock(q.above(k)), "in the way at " + spot + " + " + k + " " + r + ": " + l.getBlockState(q.above(k))); }
            for (int k = 1; k < 7; k++) check(h, l.isEmptyBlock(f.above(k)), "in the way of the black hole " + k); int blocks = 0, plain = 0; for (int x = -6; x <= 6; x++) for (int z = -6; z <= 6; z++) for (var c : ShipPlan.cells(r, n == 1 ? 'b' : 'e', x, z)) { if (c.at().equals(ShipPlan.FORGE.rotate(r)) && c.state().isAir()) continue; blocks++; if (l.getBlockState(mid.offset(c.at())) != c.state()) plain++; } check(h, blocks > 40000 && plain == 0, plain + " of " + blocks + " blocks are missing"); } h.succeed();
    }
    /** the test server's world is made without structures, so they are switched on while one is looked for */
    private static <T> T withStructures(ServerLevel l, java.util.function.Supplier<T> what) {
        Object[] in = {l.getServer().getWorldData(), l.structureManager()}; var f = new java.lang.reflect.Field[2]; Object was = l.getServer().getWorldData().worldGenOptions(), on = l.getServer().getWorldData().worldGenOptions().withStructures(true);
        try { f[0] = net.minecraft.world.level.storage.PrimaryLevelData.class.getDeclaredField("worldOptions"); f[1] = StructureManager.class.getDeclaredField("worldOptions"); for (int k = 0; k < 2; k++) { f[k].setAccessible(true); f[k].set(in[k], on); } try { return what.get(); } finally { for (int k = 0; k < 2; k++) f[k].set(in[k], was); } }
        catch (ReflectiveOperationException x) { throw new IllegalStateException(x); }
    }
    @GameTest(template = "arena", timeoutTicks = 1200) public static void shipIsFoundInTheEnd(GameTestHelper h) {
        ServerLevel end = h.getLevel().getServer().getLevel(Level.END); if (end == null) { h.fail("no End"); return; } BlockPos f = withStructures(end, () -> { BlockPos q = Aboard.find(end, new BlockPos(2500, 80, 0)); if (q != null) end.getChunk(q); return q; }); check(h, f != null, "no ship in the End"); check(h, Aboard.forge(end, f) != null, "no forge at " + f + ": " + end.getBlockState(f)); check(h, Math.hypot(f.getX(), f.getZ()) > 1000, "too near the dragon");
        // no land in the space the ship takes up
        int planned = 0; for (int x = -6; x <= 6; x++) for (int z = -6; z <= 6; z++) for (var c : ShipPlan.cells(Rotation.NONE, 'e', x, z)) if (!c.state().isAir() && !c.at().equals(ShipPlan.FORGE)) planned++;
        List<BlockPos> ships = withStructures(end, () -> { List<BlockPos> l = new java.util.ArrayList<>(); for (int[] a : new int[][]{{2500, 0}, {-3000, 2500}, {0, -4500}}) { BlockPos q = Aboard.find(end, new BlockPos(a[0], 80, a[1])); if (q != null && !l.contains(q)) l.add(q); } for (BlockPos q : l) for (int x = -6; x <= 6; x++) for (int z = -6; z <= 6; z++) end.getChunk((q.getX() >> 4) + x, (q.getZ() >> 4) + z); return l; });
        for (BlockPos q : ships) { int[] n = {0, end.getMinBuildHeight()}; net.minecraft.world.level.levelgen.structure.BoundingBox box = null; for (Rotation r : Rotation.values()) { net.minecraft.world.level.levelgen.structure.BoundingBox b = ShipPlan.box(q.subtract(ShipPlan.FORGE), r); if (box == null || end.getBlockState(q).getValue(ForgeBlock.FACING) == r.rotate(Direction.SOUTH)) box = b; }
            for (BlockPos b : BlockPos.betweenClosed(box.minX(), box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ())) if (!end.getBlockState(b).isAir()) n[0]++; for (int x = box.minX(); x <= box.maxX(); x += 3) for (int z = box.minZ(); z <= box.maxZ(); z += 3) for (int y = box.minY() - 1; y > n[1]; y--) if (!end.isEmptyBlock(new BlockPos(x, y, z))) { n[1] = y; break; }
            com.mojang.logging.LogUtils.getLogger().info("END SHIP at {}: {} blocks, {} planned, bottom {}, land up to {}", q, n[0], planned + 1, box.minY(), n[1]); check(h, Math.abs(n[0] - planned - 1) < 40, "land in the ship at " + q + ": " + n[0] + " blocks for " + planned); }
        check(h, ships.size() > 1, "only " + ships.size() + " ships"); check(h, Aboard.find(h.getLevel(), BlockPos.ZERO) == null, "one in the overworld"); h.succeed();
    }
    @GameTest(template = "arena", timeoutTicks = 1200) public static void aboardAndBack(GameTestHelper h) {
        ServerPlayer p = player(h); BlockPos mid = put(h, 3, Rotation.CLOCKWISE_180, false), f = mid.offset(ShipPlan.FORGE.rotate(Rotation.CLOCKWISE_180)); BlockPos from = p.blockPosition(); check(h, Aboard.board(p, f), "comes aboard"); check(h, Aboard.on(p) != null, "is aboard"); check(h, p.position().distanceTo(f.getCenter()) < 14, "too far from the forge"); check(h, p.serverLevel().noCollision(p), "stuck in a wall"); check(h, Aboard.leave(p), "goes back"); eq(h, from, p.blockPosition(), "back where they were"); check(h, Aboard.on(p) == null, "still aboard"); h.succeed();
    }
}
