package com.daworld.starwrought.client;

import com.daworld.starwrought.Reg;
import com.daworld.starwrought.Starwrought;
import com.daworld.starwrought.creative.*;
import com.daworld.starwrought.machine.*;
import com.daworld.starwrought.recipe.ForgeRecipe;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.*;

import static com.daworld.starwrought.client.DevShowcase.*;

/** Development only, showcase mode "wonders", in the whole pack: the creative items, the last recipe, and a Call for each boss in the real Hollow. */
final class DevWonders {
    private record Step(int after, Runnable job) { }
    private static final Deque<Step> Q = new ArrayDeque<>(); private static int since; private static boolean planned; private static BlockPos o; private static volatile Object seen;
    private static void at(int n, Runnable r) { Q.add(new Step(n, r)); }
    private static void log(String s, Object... a) { Starwrought.LOG.info("TOUR " + s, a); }
    private static void ok(boolean so, String what) { log("{} {}", so ? "ok" : "FAILED", what); }
    private static ResourceLocation id(String s) { return ResourceLocation.parse(s); }
    private static ItemStack item(String s, int n) { return new ItemStack(BuiltInRegistries.ITEM.get(id(s)), n); }
    private static void look(double x, double y, double z, double tx, double ty, double tz) { double dx = tx - x, dy = ty - y - 1.62, dz = tz - z; server(p -> { p.getAbilities().mayfly = true; p.getAbilities().flying = true; p.onUpdateAbilities(); p.teleportTo(p.serverLevel(), o.getX() + x, o.getY() + y, o.getZ() + z, (float) Math.toDegrees(Math.atan2(-dx, dz)), (float) -Math.toDegrees(Math.atan2(dy, Math.hypot(dx, dz)))); }); }
    private static void hold(ItemStack s) { server(p -> { p.getInventory().selected = 0; p.setItemInHand(InteractionHand.MAIN_HAND, s); }); Minecraft.getInstance().player.getInventory().selected = 0; }
    static void tick(Minecraft mc) {
        if (!planned) { planned = true; plan(mc); }
        Step s = Q.peek(); if (s != null && ++since >= s.after) { Q.poll(); since = 0; try { s.job.run(); } catch (Exception x) { Starwrought.LOG.error("TOUR FAILED step", x); } }
    }
    private static void plan(Minecraft mc) {
        if ("places".equals(System.getProperty("starwrought.showcaseMode"))) { places(mc); return; }
        if ("gear".equals(System.getProperty("starwrought.showcaseMode"))) { at(5, () -> server(p -> p.setGameMode(GameType.CREATIVE))); crafts(mc); return; }
        at(20, () -> { mc.getWindow().setWindowed(1600, 900); mc.options.guiScale().set(3); mc.options.fov().set(60); mc.options.hideGui = true; mc.resizeDisplay(); });
        at(40, () -> server(p -> {
            o = p.blockPosition().atY(200); ServerLevel l = p.serverLevel(); l.setDayTime(5000); l.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(false, l.getServer()); l.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false, l.getServer()); p.setGameMode(GameType.CREATIVE);
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-10, -1, -4), o.offset(24, -1, 26))) l.setBlock(q, Blocks.DEEPSLATE_TILES.defaultBlockState(), 2);
            int x = -5; for (var b : List.of(Reg.ENDLESS_CELL, Reg.ENDLESS_DRUM, Reg.BOUNDLESS_CRATE, Reg.TIMELESS_RUNE)) { l.setBlock(o.offset(x, 0, 6), b.get().defaultBlockState(), 3); x += 3; }
            ((WonderBE) l.getBlockEntity(o.offset(-2, 0, 6))).fluid(new FluidStack(Fluids.LAVA, 1)); ((WonderBE) l.getBlockEntity(o.offset(1, 0, 6))).item(new ItemStack(Items.DIAMOND));
            l.setBlock(o.offset(1, 0, 7), Blocks.CHEST.defaultBlockState(), 3); l.setBlock(o.offset(-5, 0, 7), BuiltInRegistries.BLOCK.get(id("mekanism:ultimate_energy_cube")).defaultBlockState(), 3); l.setBlock(o.offset(-2, 0, 7), BuiltInRegistries.BLOCK.get(id("mekanism:ultimate_fluid_tank")).defaultBlockState(), 3);
            MachineBE s = place(p, o.offset(5, 0, 8), Reg.SIEVE.get()); s.items.setStackInSlot(0, new ItemStack(Items.COBBLESTONE, 64));
        }));
        at(1, () -> look(0, 1.2, 1, -.5, .6, 6)); at(260, () -> shot("c01_blocks"));
        if ("rest".equals(System.getProperty("starwrought.showcaseMode"))) { rest(mc); return; }
        if ("book".equals(System.getProperty("starwrought.showcaseMode"))) { power(); book(mc); return; }
        if ("crafts".equals(System.getProperty("starwrought.showcaseMode"))) { crafts(mc); return; }
        double[] X = {-4.5, -1.5, 1.5, 4.5}; String[] N = {"cell", "drum", "crate", "rune"};
        for (int k = 0; k < 4; k++) { int i = k; at(1, () -> look(X[i] + .7, -.3, 4.6, X[i], .7, 6.5)); at(25, () -> shot("c02_" + N[i] + "_a")); at(12, () -> shot("c02_" + N[i] + "_b")); }
        at(5, () -> server(p -> {
            ServerLevel l = p.serverLevel(); for (Direction d : Direction.values()) { var e = l.getCapability(Capabilities.EnergyStorage.BLOCK, o.offset(-5, 0, 7), d); log("the energy cube from {}: {}", d, e == null ? "closed" : e.getEnergyStored() + " of " + e.getMaxEnergyStored() + (e.canReceive() ? ", takes" : "")); } var f = l.getCapability(Capabilities.FluidHandler.BLOCK, o.offset(-2, 0, 7), Direction.NORTH); log("the tank holds {}", f == null ? "nothing it shows" : f.getFluidInTank(0));
            var c = (net.minecraft.world.Container) l.getBlockEntity(o.offset(1, 0, 7)); int n = 0; for (int k = 0; k < c.getContainerSize(); k++) n += c.getItem(k).getCount(); ok(n > 200, "the chest got " + n + " diamonds"); MachineBE s = (MachineBE) l.getBlockEntity(o.offset(5, 0, 8)); ok(s.items.getStackInSlot(0).getCount() < 40, "the sieve has " + s.items.getStackInSlot(0).getCount() + " cobblestone left of 64");
        }));
        // what is worn and held
        at(5, () -> { look(12, 0, 0, 12, 1.4, -5); server(p -> p.setItemSlot(EquipmentSlot.HEAD, Reg.CROWN.toStack())); mc.options.fov().set(30); mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT); }); at(30, () -> shot("c03_crown")); at(3, () -> mc.options.setCameraType(CameraType.THIRD_PERSON_BACK)); at(10, () -> { shot("c03_crown_back"); mc.options.fov().set(60); mc.options.setCameraType(CameraType.FIRST_PERSON); });
        for (var h : new Object[][]{{"unmaker", Reg.UNMAKER}, {"key", Reg.KEY}, {"perfect", Reg.PERFECT}}) { at(3, () -> { mc.options.hideGui = false; hold(((net.neoforged.neoforge.registries.DeferredItem<?>) h[1]).toStack()); }); at(60, () -> shot("c04_" + h[0])); }
        // the Unmaker, by a real click on bedrock in survival
        at(3, () -> { hold(Reg.UNMAKER.toStack()); server(p -> { p.serverLevel().setBlock(o.offset(12, 1, 3), Blocks.BEDROCK.defaultBlockState(), 3); p.setGameMode(GameType.SURVIVAL); p.teleportTo(p.serverLevel(), o.getX() + 12.5, o.getY(), o.getZ() + .5, 0, 5); }); });
        at(20, () -> { BlockPos b = o.offset(12, 1, 3); mc.gameMode.startDestroyBlock(b, Direction.NORTH); mc.player.swing(InteractionHand.MAIN_HAND); }); at(10, () -> { ok(mc.level.getBlockState(o.offset(12, 1, 3)).isAir(), "one click broke bedrock in survival"); server(p -> { float was = p.getHealth(); p.hurt(p.damageSources().lava(), 100); ok(p.isAlive() && p.getHealth() == was, "the Crown stops 100 damage"); p.setGameMode(GameType.CREATIVE); }); });
        // the key
        at(5, () -> { hold(Reg.KEY.toStack()); }); at(8, () -> server(p -> { HorizonKey.asked(p, new HorizonKey.Ask(true, HorizonKey.MARK, 0, "Home")); HorizonKey.asked(p, new HorizonKey.Ask(true, HorizonKey.MARK, 0, "The big forge")); })); at(8, () -> { mc.options.hideGui = false; mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND); }); at(12, () -> { ok(mc.screen instanceof KeyScreen, "the key opens its window"); shot("c05_key_window"); mc.setScreen(null); });
        if (!net.neoforged.fml.ModList.get().isLoaded("mekanism")) { at(20, () -> { log("DONE"); mc.stop(); }); return; }          // alone: only the looks
        // the last recipe, with every mod there
        at(5, () -> server(p -> {
            var all = p.server.getRecipeManager().getAllRecipesFor(Reg.FORGING.get()).stream().filter(r -> r.value().result().is(Reg.COSMIC_HOLE.get())).toList(); ok(all.size() == 1 && all.getFirst().id().getPath().equals("forging/cosmic_black_hole"), "one recipe for the Cosmic Black Hole: " + all.stream().map(r -> r.id().toString()).toList());
            ForgeBE m = (ForgeBE) place(p, o.offset(16, 0, 18), Reg.FORGE.get()); m.build(p); ForgeRecipe r = all.getFirst().value(); int empty = 0; for (int k = 0; k < 81; k++) { ItemStack[] i = r.at(k).getItems(); if (i.length == 0) empty++; m.items.setStackInSlot(k, i.length == 0 ? ItemStack.EMPTY : i[0].copyWithCount(1)); } ok(empty == 0, "every one of the 81 parts exists (" + empty + " missing)");
            for (int i = 0; i < r.time() + 5; i++) { if (i % 50 == 0) m.energy.set(m.energy.getMaxEnergyStored()); m.serverTick(); } int n = 0; for (int k = 81; k < m.items.getSlots(); k++) if (m.items.getStackInSlot(k).is(Reg.COSMIC_HOLE.get())) n++; ok(n == 1, "the forge made it, after " + r.time() + " ticks");
            m.items.setStackInSlot(81, ItemStack.EMPTY); for (int k = 0; k < 81; k++) m.items.setStackInSlot(k, r.at(k).getItems()[0].copyWithCount(1)); m.energy.set(m.energy.getMaxEnergyStored());
        }));
        at(5, () -> { mc.options.hideGui = true; look(16.5, 3, 11, 16.5, 2, 18); }); at(40, () -> shot("c06_forge")); at(2, () -> { mc.options.hideGui = false; server(p -> { BlockPos b = o.offset(16, 0, 18); p.openMenu((MachineBE) p.level().getBlockEntity(b), b); }); }); at(25, () -> { shot("c06_forge_window"); mc.player.closeContainer(); });
        for (String s : new String[]{"starwrought:cosmic_black_hole_singularity", "starwrought:endless_cell", "starwrought:voidwalker_crown", "starwrought:perfect_singularity", "dwquests:call_unmade", "dwquests:call_devourer", "dwquests:call_echo"}) { at(5, () -> { ItemStack i = s.contains("cosmic") ? Reg.COSMIC_HOLE.toStack() : item(s, 1); if (i.isEmpty()) ok(false, "no item " + s); else jei(i.getItem(), true); }); at(30, () -> { log("JEI for {}: {}", s, mc.screen == null ? "NONE" : mc.screen.getClass().getSimpleName()); shot("c07_jei_" + s.substring(s.indexOf(':') + 1)); mc.setScreen(null); }); }
        at(5, () -> server(p -> { p.getInventory().clearContent(); int k = 9; for (var i : List.of(Reg.ENDLESS_CELL, Reg.ENDLESS_DRUM, Reg.BOUNDLESS_CRATE, Reg.TIMELESS_RUNE)) p.getInventory().setItem(k++, i.toStack()); for (var i : List.of(Reg.PERFECT, Reg.CROWN, Reg.UNMAKER, Reg.KEY)) p.getInventory().setItem(k++, i.toStack()); for (String s : List.of("startouched:star_of_the_sereth", "dwquests:call_unmade", "dwquests:call_devourer", "dwquests:call_echo")) p.getInventory().setItem(k++, item(s, 1)); p.setGameMode(GameType.SURVIVAL); }));
        at(10, () -> mc.setScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(mc.player))); at(20, () -> { shot("c08_items"); mc.setScreen(null); });
        // Oru, after the story
        at(5, () -> server(p -> { try {
            p.setGameMode(GameType.CREATIVE); var k = BuiltInRegistries.ENTITY_TYPE.get(id("startouched:keeper")).create(p.serverLevel()); k.moveTo(o.getX() + 20.5, o.getY(), o.getZ() + 5.5, 180, 0); p.serverLevel().addFreshEntity(k); p.teleportTo(p.serverLevel(), o.getX() + 20.5, o.getY(), o.getZ() + 1.5, 0, 0);
            Class<?> st = Class.forName("com.daworld.startouched.oru.Story"), ta = Class.forName("com.daworld.startouched.oru.Talk"); Object s = st.getMethod("of", net.minecraft.world.entity.player.Player.class).invoke(null, p); st.getField("step").setInt(s, st.getField("DONE").getInt(null)); p.getInventory().clearContent(); p.getInventory().add(item("starwrought:rift_essence", 8)); p.getInventory().add(item("starwrought:star_core", 16)); for (int n = 0; n < 4; n++) p.getInventory().add(item("starwrought:soul", 64));
            ta.getMethod("open", ServerPlayer.class, k.getClass()).invoke(null, p, k); } catch (Exception x) { Starwrought.LOG.error("TOUR FAILED Oru", x); } }));
        at(150, () -> { shot("c09_oru_talk"); mc.setScreen(null); });
        // a Call for each boss, by hand, in the real Hollow
        ResourceKey<Level> hollow = ResourceKey.create(Registries.DIMENSION, id("dwquests:the_hollow"));
        for (String b : new String[]{"unmade", "devourer", "echo"}) {
            at(20, () -> server(p -> { p.server.getCommands().performPrefixedCommand(p.createCommandSourceStack().withPermission(4), "hollowrift reset"); p.getInventory().clearContent(); p.teleportTo(p.server.getLevel(hollow), .5, 65, -12.5, 0, 0); p.getInventory().selected = 0; p.setItemInHand(InteractionHand.MAIN_HAND, item("dwquests:call_" + b, 2)); p.setGameMode(GameType.SURVIVAL); p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE, 4000, 4)); }));
            at(60, () -> server(p -> { p.teleportTo(p.serverLevel(), .5, 65, -12.5, 0, 0); log("stands at {}", p.position()); }));
            at(20, () -> { mc.player.getInventory().selected = 0; mc.options.hideGui = false; log("uses {} in {}: {}", mc.player.getMainHandItem(), mc.level.dimension().location(), mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND)); });
            at(40, () -> { shot("c10_" + b + "_waking"); server(p -> ok(p.getMainHandItem().getCount() == 1, "one Call used up, left: " + p.getMainHandItem())); });
            at(330, () -> { shot("c10_" + b + "_fight"); server(p -> {
                LivingEntity e = p.serverLevel().getEntitiesOfClass(LivingEntity.class, new AABB(p.blockPosition()).inflate(120), x -> BuiltInRegistries.ENTITY_TYPE.getKey(x.getType()).equals(id("dwquests:" + b))).stream().findFirst().orElse(null); ok(e != null, "the boss that was called is there: " + b); if (e == null) return;
                ItemStack s = new ItemStack(Items.NETHERITE_SWORD); s.enchant(p.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.LOOTING), 5); p.setItemInHand(InteractionHand.MAIN_HAND, s); p.setHealth(20); e.invulnerableTime = 0; log("health {} of {}", e.getHealth(), e.getMaxHealth()); if (!e.hurt(p.damageSources().playerAttack(p), 1_000_000) || e.isAlive()) { log("one blow left it at {}", e.getHealth()); e.setHealth(1); e.invulnerableTime = 0; e.hurt(p.damageSources().playerAttack(p), 1_000_000); }
            }); });
            at(140, () -> { shot("c10_" + b + "_done"); server(p -> { Map<String, Integer> has = new TreeMap<>(); for (ItemStack s : p.getInventory().items) if (!s.isEmpty()) has.merge(BuiltInRegistries.ITEM.getKey(s.getItem()).toString(), s.getCount(), Integer::sum); log("after {}: {}", b, has); int rel = has.getOrDefault(BuiltInRegistries.ITEM.getKey(b.equals("unmade") ? Reg.HEART.get() : b.equals("devourer") ? Reg.FANG.get() : Reg.MIRROR.get()).toString(), 0); ok(rel == 2, rel + " relics with Looting V"); ok(has.getOrDefault("dwquests:hollow_mark", 0) == 1, "a Hollow Mark"); }); });
        }
        at(40, () -> { log("DONE"); mc.stop(); });
    }
    /** mode "rest": power into other mods' blocks, the Unmade fought to its end, Oru making a star by its button, and every recipe of the pack in a file */
    private static void rest(Minecraft mc) {
        power(); others(mc);
    }
    private static void power() {
        String[] B = {"mekanism:basic_energy_cube", "mekanism:ultimate_energy_cube", "mekanism:enrichment_chamber", "powah:energy_cell_starter", "powah:energy_cell_nitro", "immersiveengineering:capacitor_lv", "industrialforegoing:common_black_hole_unit", "oritech:small_storage_block", "enderio:basic_capacitor_bank", "fluxnetworks:flux_plug"};
        at(5, () -> server(p -> { p.setGameMode(GameType.CREATIVE); p.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY); for (int k = 0; k < B.length; k++) { var at = o.offset(-9 + k * 3, 0, 14); p.serverLevel().setBlock(at, Reg.ENDLESS_CELL.get().defaultBlockState(), 3);
            for (int n = 0; n < 2; n++) { ItemStack i = item(B[k], 1); if (i.isEmpty()) { log("no block {}", B[k]); break; } BlockPos to = n == 0 ? at.above() : at.south(); p.setItemInHand(InteractionHand.MAIN_HAND, i); var r = p.gameMode.useItemOn(p, p.serverLevel(), i, InteractionHand.MAIN_HAND, new BlockHitResult(at.getCenter(), n == 0 ? Direction.UP : Direction.SOUTH, at, false)); if (p.serverLevel().getBlockState(to).isAir()) log("{} was not placed: {}", B[k], r); } } }));
        at(60, () -> server(p -> { for (int k = 0; k < B.length; k++) for (int n = 0; n < 2; n++) { var at = o.offset(-9 + k * 3, 0, 14); BlockPos to = n == 0 ? at.above() : at.south(); StringBuilder t = new StringBuilder(); for (Direction d : Direction.values()) { var e = p.serverLevel().getCapability(Capabilities.EnergyStorage.BLOCK, to, d); t.append(' ').append(d).append(e == null ? ":closed" : ":" + e.getEnergyStored() + "/" + e.getMaxEnergyStored() + (e.canReceive() ? "+" : "")); } log("POWER {} {}:{}", B[k], n == 0 ? "on top" : "beside", t); } }));
        at(5, () -> look(3, 4, 6, 3, 0, 14)); at(40, () -> shot("d01_power"));
    }
    private static void others(Minecraft mc) {
        at(5, () -> server(p -> { try {
            var k = BuiltInRegistries.ENTITY_TYPE.get(id("startouched:keeper")).create(p.serverLevel()); k.moveTo(o.getX() + 20.5, o.getY(), o.getZ() + 5.5, 180, 0); p.serverLevel().addFreshEntity(k); p.teleportTo(p.serverLevel(), o.getX() + 20.5, o.getY(), o.getZ() + 1.5, 0, 0);
            Class<?> st = Class.forName("com.daworld.startouched.oru.Story"), ta = Class.forName("com.daworld.startouched.oru.Talk"); Object s = st.getMethod("of", net.minecraft.world.entity.player.Player.class).invoke(null, p); st.getField("step").setInt(s, st.getField("DONE").getInt(null)); p.getInventory().clearContent(); p.setGameMode(GameType.SURVIVAL); p.getInventory().add(item("starwrought:rift_essence", 9)); p.getInventory().add(item("starwrought:star_core", 16)); for (int n = 0; n < 4; n++) p.getInventory().add(item("starwrought:soul", 64));
            ta.getMethod("open", ServerPlayer.class, k.getClass()).invoke(null, p, k); } catch (Exception x) { Starwrought.LOG.error("TOUR FAILED Oru", x); } }));
        at(160, () -> { shot("d02_oru_before"); mc.options.hideGui = true; if (mc.screen != null) mc.screen.mouseClicked(387, 196, 0); });
        at(60, () -> { shot("d02_oru_making"); if (mc.screen != null) mc.setScreen(null); });
        at(40, () -> shot("d02_oru_making2"));
        at(260, () -> server(p -> { Map<String, Integer> has = new TreeMap<>(); for (ItemStack s : p.getInventory().items) if (!s.isEmpty()) has.merge(BuiltInRegistries.ITEM.getKey(s.getItem()).toString(), s.getCount(), Integer::sum); ok(has.equals(Map.of("starwrought:rift_essence", 1, "startouched:star_of_the_sereth", 1)), "Oru made a star for what it costs: " + has); }));
        ResourceKey<Level> hollow = ResourceKey.create(Registries.DIMENSION, id("dwquests:the_hollow"));
        at(20, () -> server(p -> { p.server.getCommands().performPrefixedCommand(p.createCommandSourceStack().withPermission(4), "hollowrift reset"); p.getInventory().clearContent(); p.teleportTo(p.server.getLevel(hollow), .5, 65, -12.5, 0, 0); p.getInventory().selected = 0; p.setItemInHand(InteractionHand.MAIN_HAND, item("dwquests:call_unmade", 1)); }));
        at(60, () -> server(p -> p.teleportTo(p.serverLevel(), .5, 65, -12.5, 0, 0))); at(20, () -> { mc.options.hideGui = false; mc.player.getInventory().selected = 0; log("calls: {}", mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND)); });
        at(300, () -> server(p -> { ItemStack s = new ItemStack(Items.NETHERITE_SWORD); s.enchant(p.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.LOOTING), 5); p.setItemInHand(InteractionHand.MAIN_HAND, s); }));
        for (int k = 0; k < 90; k++) { int n = k; at(10, () -> { if (n == 45) shot("d03_unmade"); server(p -> { p.setHealth(20); p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE, 400, 4)); List<LivingEntity> all = p.serverLevel().getEntitiesOfClass(LivingEntity.class, new AABB(new BlockPos(0, 65, 0)).inflate(60), x -> x.isAlive() && BuiltInRegistries.ENTITY_TYPE.getKey(x.getType()).toString().startsWith("dwquests:unmade")); if (n % 10 == 0) log("alive: {}", all.stream().map(x -> x.getType().toShortString() + " " + (int) x.getHealth()).toList());
            for (LivingEntity x : all) { x.invulnerableTime = 0; x.hurt(p.damageSources().playerAttack(p), 1_000_000); } }); }); }
        at(20, () -> { shot("d03_unmade_done"); server(p -> { int r = p.getInventory().countItem(Reg.HEART.get()), m = p.getInventory().countItem(item("dwquests:hollow_mark", 1).getItem()); ok(r == 2 && m == 1, "the Unmade left " + r + " hearts and " + m + " Mark"); }); });
        at(20, () -> server(p -> { int n = 0, bad = 0; var ops = p.registryAccess().createSerializationContext(com.mojang.serialization.JsonOps.INSTANCE); try (var w = java.nio.file.Files.newBufferedWriter(p.server.getServerDirectory().resolve("recipes_dump.jsonl"))) {
            for (var r : p.server.getRecipeManager().getRecipes()) { String out = ""; try { ItemStack i = r.value().getResultItem(p.registryAccess()); out = i.isEmpty() ? "" : BuiltInRegistries.ITEM.getKey(i.getItem()) + " " + i.getCount(); } catch (Exception | LinkageError x) { } String j = "null"; try { var e = net.minecraft.world.item.crafting.Recipe.CODEC.encodeStart(ops, r.value()).result(); if (e.isPresent()) j = e.get().toString(); else bad++; } catch (Exception | LinkageError x) { bad++; } w.write("{\"id\":\"" + r.id() + "\",\"out\":\"" + out + "\",\"r\":" + j + "}\n"); n++; } } catch (java.io.IOException x) { Starwrought.LOG.error("TOUR FAILED dump", x); } log("{} recipes written, {} without their parts", n, bad); }));
        at(40, () -> { log("DONE"); mc.stop(); });
    }
    // ---- mode "book": Chapters 3 and 4 in the quest book. Every quest is done as a player would, by holding what it asks for
    private static final String[] CHAPTERS = {"75A950A027D5C810", "726558C1EE13299B", "74F1222CD8518B11", "54C16A818A88AA6C"};
    private static Object call(Object on, String name, Object... a) throws ReflectiveOperationException {
        ReflectiveOperationException last = new NoSuchMethodException(name); Class<?> c = on instanceof Class<?> k ? k : on.getClass();
        for (var m : c.getMethods()) if (m.getName().equals(name) && m.getParameterCount() == a.length) { try { return m.invoke(on instanceof Class<?> ? null : on, a); } catch (IllegalArgumentException wrong) { last = new NoSuchMethodException(name + " for these"); } }
        throw last;
    }
    private static Object file(boolean client) throws ReflectiveOperationException { return client ? call(Class.forName("dev.ftb.mods.ftbquests.client.ClientQuestFile"), "getInstance") : Class.forName("dev.ftb.mods.ftbquests.quest.ServerQuestFile").getField("INSTANCE").get(null); }
    private static List<?> quests(String chapter, boolean client) throws ReflectiveOperationException { return List.copyOf((java.util.Collection<?>) call(call(file(client), "getChapter", Long.parseLong(chapter, 16)), "getQuests")); }
    private static String title(Object q) { try { return ((net.minecraft.network.chat.Component) call(q, "getTitle")).getString(); } catch (ReflectiveOperationException e) { return e.toString(); } }
    private interface Job { void run() throws Exception; }
    private static Runnable safe(String what, Job j) { return () -> { try { j.run(); } catch (Exception e) { Starwrought.LOG.error("TOUR FAILED {}", what, e); } }; }
    private static Object gui;
    /** a smart filter asks for one of several: the test brings the first, and checks that all of them exist */
    private static ItemStack one(ItemStack f, String quest) {
        if (!BuiltInRegistries.ITEM.getKey(f.getItem()).toString().equals("ftbfiltersystem:smart_filter")) return f;
        var c = BuiltInRegistries.DATA_COMPONENT_TYPE.get(id("ftbfiltersystem:filter")); var m = java.util.regex.Pattern.compile("(item|item_tag)\\(([a-z0-9_:/]+)\\)").matcher(String.valueOf(f.get(c))); ItemStack first = ItemStack.EMPTY;
        while (m.find()) { ItemStack s = m.group(1).equals("item") ? item(m.group(2), 1) : BuiltInRegistries.ITEM.getTag(net.minecraft.tags.TagKey.create(Registries.ITEM, id(m.group(2)))).filter(t -> t.size() > 0).map(t -> new ItemStack(t.get(0))).orElse(ItemStack.EMPTY); if (s.isEmpty()) log("FAILED nothing called {} in {}", m.group(2), quest); else if (first.isEmpty()) first = s; }
        return first;
    }
    private static void look(String shot) {
        for (int c = 0; c < CHAPTERS.length; c++) { int n = c; at(10, safe("open", () -> { gui = call(Class.forName("dev.ftb.mods.ftbquests.client.ClientQuestFile"), "openGui"); })); at(15, safe("chapter", () -> call(gui, "selectChapter", call(file(true), "getChapter", Long.parseLong(CHAPTERS[n], 16)))));
            at(20, () -> shot("q" + (n + 1) + shot)); at(5, safe("zoom", () -> { for (int z = 0; z < 2; z++) call(gui, "addZoom", n == 3 ? 0d : -1d); })); at(5, safe("middle", () -> call(gui.getClass().getField("questPanel").get(gui), "scrollTo", new double[]{11.5, 1, 0, 0}[n], new double[]{0, 0, -1.5, 1}[n]))); at(20, () -> shot("q" + (n + 1) + shot + "_far")); }
        at(5, () -> Minecraft.getInstance().setScreen(null));
    }
    private static void book(Minecraft mc) {
        at(5, () -> { mc.options.hideGui = false; mc.getWindow().setWindowed(1600, 900); mc.options.guiScale().set(2); mc.resizeDisplay(); });
        at(40, safe("list", () -> { for (Object g : (List<?>) call(file(true), "getChapterGroups")) { StringBuilder t = new StringBuilder(); for (Object c : (List<?>) call(g, "getChapters")) t.append(" [").append(title(c)).append(']'); if (t.toString().contains("Chapter") || t.toString().contains("IronStar")) log("section '{}':{}", title(g), t); } }));
        look("_new");
        at(5, () -> server(p -> { p.setGameMode(GameType.SURVIVAL); p.getInventory().clearContent(); try { Class<?> c = file(false).getClass(); while (true) try { var f = c.getDeclaredField("detectionDelay"); f.setAccessible(true); log("the book looks every {} ticks, here every 5", f.getInt(file(false))); f.setInt(file(false), 5); break; } catch (NoSuchFieldException e) { c = c.getSuperclass(); } } catch (Exception e) { Starwrought.LOG.error("TOUR FAILED delay", e); } }));
        at(20, safe("plan", () -> {
            for (String c : CHAPTERS) { int size = quests(c, true).size(); for (int k = 0; k < size; k++) { int n = k; boolean[] had = {false};
                at(3, () -> server(p -> { try { Object q = quests(c, false).get(n), team = call(file(false), "getOrCreateTeamData", p); had[0] = (boolean) call(team, "isCompleted", q); if (had[0]) log("done before its turn: {}", title(q)); if (!(boolean) call(team, "canStartTasks", q)) log("FAILED can't start: {}", title(q));
                    p.getInventory().clearContent();
                    for (Object t : (java.util.Collection<?>) call(q, "getTasks")) switch (t.getClass().getSimpleName()) {
                        case "ItemTask" -> { ItemStack i = one((ItemStack) call(t, "getItemStack"), title(q)); if (i.isEmpty() || BuiltInRegistries.ITEM.getKey(i.getItem()).toString().contains("missing")) log("FAILED no item in {}", title(q)); for (long left = (long) call(t, "getMaxProgress"); left > 0; left -= i.getMaxStackSize()) p.getInventory().add(i.copyWithCount((int) Math.min(left, i.getMaxStackSize()))); }
                        case "AdvancementTask" -> { var f = t.getClass().getDeclaredField("advancement"); f.setAccessible(true); p.server.getCommands().performPrefixedCommand(p.createCommandSourceStack().withPermission(4), "advancement grant @s only " + f.get(t)); }
                        default -> call(team, "setProgress", t, 1L); }
                } catch (Exception e) { Starwrought.LOG.error("TOUR FAILED quest {}", n, e); } }));
                at(24, () -> server(p -> { try { Object q = quests(c, false).get(n); if (!(boolean) call(call(file(false), "getOrCreateTeamData", p), "isCompleted", q)) log("FAILED not done: {} holding {}", title(q), p.getInventory().items.stream().filter(x -> !x.isEmpty()).toList()); } catch (Exception e) { Starwrought.LOG.error("TOUR FAILED quest {}", n, e); } })); } }
            at(20, () -> server(p -> { try { Object team = call(file(false), "getOrCreateTeamData", p); for (String c : CHAPTERS) { int done = 0, gifts = 0, bad = 0; for (Object q : quests(c, false)) { if ((boolean) call(team, "isCompleted", q)) done++;
                for (Object r : (java.util.Collection<?>) call(q, "getRewards")) { p.getInventory().clearContent(); int xp = p.totalExperience; call(team, "claimReward", p, r, false); gifts++; if (p.getInventory().isEmpty() && p.totalExperience == xp) { bad++; log("FAILED empty reward in {}", title(q)); } } }
                ok(done == quests(c, false).size() && bad == 0, "chapter " + c + ": " + done + " of " + quests(c, false).size() + " done, " + gifts + " rewards"); } } catch (Exception e) { Starwrought.LOG.error("TOUR FAILED rewards", e); } }));
            look("_done");
            at(10, safe("open", () -> { gui = call(Class.forName("dev.ftb.mods.ftbquests.client.ClientQuestFile"), "openGui"); call(gui, "selectChapter", call(file(true), "getChapter", Long.parseLong(CHAPTERS[0], 16))); }));
            for (String w : new String[]{"2:Cosmic Black Hole", "2:Twice the spoils", "2:Fallen Core", "2:Spike", "3:Unmaker", "3:Not for sale", "0:First light", "0:First power", "1:Look up", "1:Applied", "1:One of three"}) {
                at(5, safe("view " + w, () -> { boolean found = false; for (Object q : quests(CHAPTERS[w.charAt(0) - '0'], true)) if (title(q).contains(w.substring(2))) { call(gui, "selectChapter", call(q, "getChapter")); call(gui, "viewQuest", q); found = true; } if (!found) log("no quest called {}", w); })); at(20, () -> shot("q_page_" + w.replaceAll("[^A-Za-z0-9]", "").toLowerCase())); }
            at(10, () -> { log("DONE"); mc.stop(); });
        }));
    }
    // ---- mode "crafts": the chapters about other mods. Too many to wait for the book's own look around, so each item is tried on its task at once
    /** a bounty: the prey must exist, and one that a player really kills must count */
    private static void hunt(net.minecraft.server.level.ServerPlayer p, Object team, Object t, Object q) throws ReflectiveOperationException {
        if (!t.getClass().getSimpleName().equals("KillTask")) return;
        var f = t.getClass().getDeclaredField("entityTypeId"); f.setAccessible(true); var who = (net.minecraft.resources.ResourceLocation) f.get(t);
        if (!BuiltInRegistries.ENTITY_TYPE.containsKey(who)) { log("FAILED no such prey: {} in {}", who, title(q)); return; }
        var e = BuiltInRegistries.ENTITY_TYPE.get(who).create(p.serverLevel()); if (!(e instanceof net.minecraft.world.entity.LivingEntity prey)) { log("FAILED {} can't be hunted, in {}", who, title(q)); return; }
        long before = (long) call(team, "getProgress", t); prey.moveTo(p.getX(), p.getY(), p.getZ());
        call(t, "kill", team, prey); long now = (long) call(team, "getProgress", t); if (now <= before) log("FAILED a kill of {} does not count, in {}", who, title(q));
    }
    /** the pictures only once the server is through with every tab */
    private static void wait(java.util.concurrent.atomic.AtomicInteger left, Runnable then) { at(10, () -> { if (left.get() > 0) wait(left, then); else then.run(); }); }
    private static final Set<Object> TABLES = Collections.newSetFromMap(new IdentityHashMap<>());
    /** a reward by chance or by choice: its table must be there, with only real items in it. True when something is wrong */
    private static boolean table(Object r, String quest) throws ReflectiveOperationException {
        if (!List.of("RandomReward", "LootReward", "ChoiceReward").contains(r.getClass().getSimpleName())) return false;
        Object t = call(r, "getTable"); if (t == null) { log("FAILED no table in {}", quest); return true; } if (!TABLES.add(t)) return false; boolean bad = false; int n = 0;
        for (Object w : (java.util.Collection<?>) call(t, "getWeightedRewards")) { Object x = call(w, "getReward"); n++; if (x.getClass().getSimpleName().equals("ItemReward")) { ItemStack i = (ItemStack) call(x, "getItem"); if (i.isEmpty() || BuiltInRegistries.ITEM.getKey(i.getItem()).toString().contains("missing")) { bad = true; log("FAILED no item in table {} of {}", title(t), quest); } } }
        if (n == 0) { bad = true; log("FAILED empty table {} of {}", title(t), quest); } return bad;
    }
    /** Star Charts on a folder of its own: a new book, an owner's change, a newer tab, lost texts, a tab we no longer have */
    private static void charts() throws Exception {
        var root = java.nio.file.Files.createTempDirectory("charts"); var q = root.resolve("quests"); var put = Class.forName("com.daworld.starcharts.StarCharts").getMethod("install", java.nio.file.Path.class); var note = root.resolve("starcharts.txt"); var tab = q.resolve("chapters/craft_create.snbt"); var lang = q.resolve("lang/en_us.snbt");
        log("charts, new: {}", put.invoke(null, q)); String made = java.nio.file.Files.readString(tab), words = java.nio.file.Files.readString(lang);
        ok(java.nio.file.Files.readAllLines(note).size() > 80 && words.contains("chapter_group.") && java.nio.file.Files.readString(q.resolve("chapter_groups.snbt")).contains("34E6D11269B5C1E2"), "charts: a new book gets everything");
        java.nio.file.Files.writeString(tab, "{ mine: 1b }"); java.nio.file.Files.writeString(q.resolve("chapters/theirs.snbt"), "{ }"); log("charts, again: {}", put.invoke(null, q));
        ok(java.nio.file.Files.readString(tab).equals("{ mine: 1b }"), "charts: an owner's change stays");
        java.nio.file.Files.writeString(note, java.nio.file.Files.readString(note).replaceAll("craft_create \\w+", "craft_create old") + "craft_gone x\n"); java.nio.file.Files.writeString(q.resolve("chapters/craft_gone.snbt"), "{ }"); java.nio.file.Files.writeString(lang, "{ other: \"kept\" }"); log("charts, newer: {}", put.invoke(null, q));
        ok(java.nio.file.Files.readString(tab).equals(made), "charts: a newer tab replaces the old one"); ok(!java.nio.file.Files.exists(q.resolve("chapters/craft_gone.snbt")) && java.nio.file.Files.exists(q.resolve("chapters/theirs.snbt")), "charts: only our own old tab is taken away");
        String back = java.nio.file.Files.readString(lang); ok(back.contains("kept") && back.length() > words.length() - 10, "charts: lost texts come back, others stay");
    }
    // ---- mode "places", in a normal world: what each world can really generate, written to dw_places.json; then every place in dw_places_find.txt is looked for
    private static void places(Minecraft mc) {
        at(100, () -> server(p -> { try {
            var all = new com.google.gson.JsonObject();
            for (ServerLevel l : p.server.getAllLevels()) {
                var biomes = l.getChunkSource().getGenerator().getBiomeSource().possibleBiomes(); var w = new com.google.gson.JsonObject(); var b = new com.google.gson.JsonArray(); biomes.forEach(h -> h.unwrapKey().ifPresent(k -> b.add(k.location().toString()))); w.add("biomes", b); var s = new com.google.gson.JsonObject();
                for (var set : l.getChunkSource().getGeneratorState().possibleStructureSets()) for (var e : set.value().structures()) if (e.weight() > 0 && e.structure().value().biomes().stream().anyMatch(biomes::contains)) {
                    String far = set.value().placement() instanceof net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement r ? r.spacing() + "" : "rings"; int sum = 0; for (var o : set.value().structures()) sum += o.weight();
                    s.addProperty(e.structure().unwrapKey().orElseThrow().location().toString(), far + " " + e.weight() + "/" + sum); }
                w.add("structures", s); all.add(l.dimension().location().toString(), w); log("{}: {} biomes, {} structures", l.dimension().location(), b.size(), s.size());
            }
            java.nio.file.Files.writeString(java.nio.file.Path.of("dw_places.json"), all.toString());
        } catch (Exception e) { Starwrought.LOG.error("TOUR FAILED places", e); } }));
        // every quest of the exploring tabs: look for its place, stand there, and ask the quest itself
        visits(mc, 0);
    }
    /** the book comes some time after the world */
    private static void visits(Minecraft mc, int tries) {
        at(40, safe("plan", () -> { if (file(true) == null) { if (tries < 60) visits(mc, tries + 1); else { log("FAILED no quest book"); mc.stop(); } return; }
            var some = java.nio.file.Path.of("dw_places_only.txt"); List<String> only = java.nio.file.Files.exists(some) ? java.nio.file.Files.readAllLines(some) : List.of();
            var todo = new ArrayDeque<String[]>(); for (Object g : (List<?>) call(file(true), "getChapterGroups")) if (title(g).contains("every place")) for (Object c : (List<?>) call(g, "getChapters")) { String ch = String.format("%016X", c.getClass().getField("id").getLong(c)); int size = quests(ch, true).size(); log("tab {}: {} quests", title(c), size); for (int k = size - 1; k >= 0; k--) if (only.isEmpty() || only.contains(title(quests(ch, true).get(k)))) todo.addFirst(new String[]{ch, k + ""}); }
            next(mc, todo); }));
    }
    /** one search a time, and the game goes on in between */
    private static void next(Minecraft mc, Deque<String[]> todo) {
        String[] w = todo.poll(); if (w == null) { at(20, () -> { log("DONE"); mc.stop(); }); return; }
        server(p -> { try { Object q = quests(w[0], false).get(Integer.parseInt(w[1])); for (Object t : (java.util.Collection<?>) call(q, "getTasks")) visit(p, q, t); } catch (Exception e) { Starwrought.LOG.error("TOUR FAILED quest {} of {}", w[1], w[0], e); } mc.execute(() -> at(2, () -> next(mc, todo))); });
    }
    private static Object field(Object on, String name) throws ReflectiveOperationException { var f = on.getClass().getDeclaredField(name); f.setAccessible(true); return f.get(on); }
    @SuppressWarnings("unchecked") private static void visit(ServerPlayer p, Object q, Object t) throws Exception {
        String kind = t.getClass().getSimpleName(), what = title(q); long from = System.currentTimeMillis(); Object team = call(file(false), "getOrCreateTeamData", p); BlockPos zero = new BlockPos(0, 64, 0);
        if (kind.equals("DimensionTask")) { var w = (ResourceKey<Level>) field(t, "dimension"); ServerLevel l = p.server.getLevel(w); ok(l != null && stands(t, team, l, zero), "world " + w.location() + ": " + what); return; }
        if (!kind.equals("StructureTask") && !kind.equals("BiomeTask")) return;
        boolean land = kind.equals("BiomeTask"); var either = (com.mojang.datafixers.util.Either<ResourceKey<Object>, net.minecraft.tags.TagKey<Object>>) field(t, land ? "biome" : "structure"); var reg = p.server.registryAccess().registryOrThrow(land ? (ResourceKey<net.minecraft.core.Registry<Object>>) (Object) Registries.BIOME : (ResourceKey<net.minecraft.core.Registry<Object>>) (Object) Registries.STRUCTURE);
        List<net.minecraft.core.Holder<Object>> want = either.map(k -> List.of((net.minecraft.core.Holder<Object>) reg.getHolderOrThrow(k)), k -> reg.getTag(k).orElseThrow().stream().toList()); boolean possible = false;
        for (ServerLevel l : p.server.getAllLevels()) {
            var gen = l.getChunkSource(); BlockPos at = null; var biomes = gen.getGenerator().getBiomeSource().possibleBiomes();
            if (land) { if (want.stream().noneMatch(biomes::contains)) continue; possible = true; var r = l.findClosestBiome3d(h -> want.contains(h), zero, 9600, 64, 64); if (r == null) r = l.findClosestBiome3d(h -> want.contains(h), zero, 32000, 192, 64); if (r != null) at = r.getFirst(); }
            else { var here = want.stream().map(h -> (net.minecraft.core.Holder<net.minecraft.world.level.levelgen.structure.Structure>) (Object) h).filter(h -> !gen.getGeneratorState().getPlacementsForStructure(h).isEmpty() && h.value().biomes().stream().anyMatch(biomes::contains)).toList(); if (here.isEmpty()) continue; possible = true;
                var r = gen.getGenerator().findNearestMapStructure(l, net.minecraft.core.HolderSet.direct(here), zero, 12, false);
                if (r == null) for (var h : here) {      // from the land it belongs in, and far enough for those that try every chunk
                    var b = l.findClosestBiome3d(x -> h.value().biomes().contains(x), zero, 32000, 128, 64); if (b == null) continue;
                    int far = 25; for (var pl : gen.getGeneratorState().getPlacementsForStructure(h)) if (pl instanceof net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement rs && rs.spacing() < 5) far = 100;
                    r = gen.getGenerator().findNearestMapStructure(l, net.minecraft.core.HolderSet.direct(h), b.getFirst(), far, false); if (r != null) break; }
                if (r != null) { var c = l.getChunk(r.getFirst().getX() >> 4, r.getFirst().getZ() >> 4, net.minecraft.world.level.chunk.status.ChunkStatus.STRUCTURE_STARTS); var s = c.getStartForStructure(r.getSecond().value()); if (s != null && !s.getPieces().isEmpty()) at = s.getPieces().get(0).getBoundingBox().getCenter(); else log("no start at {} for {}", r.getFirst(), what); } }
            if (at != null) { boolean so = stands(t, team, l, at); if (land) for (int d = 4; d <= 48 && !so; d += 4) for (Direction x : Direction.values()) so |= stands(t, team, l, at.relative(x, d)); ok(so, (land ? "land " : "find ") + l.dimension().location() + " " + (int) Math.hypot(at.getX(), at.getZ()) + " blocks: " + what + " (" + (System.currentTimeMillis() - from) + " ms)"); return; }
        }
        log("{} {}: {} ({} ms)", possible ? "NOTFOUND near the start," : "FAILED can never be found,", kind, what, System.currentTimeMillis() - from);
    }
    private static boolean stands(Object t, Object team, ServerLevel l, BlockPos at) throws ReflectiveOperationException {
        var f = net.neoforged.neoforge.common.util.FakePlayerFactory.getMinecraft(l); f.setPos(at.getX() + .5, at.getY(), at.getZ() + .5); return (boolean) call(t, "canSubmit", team, f);
    }
    private static void crafts(Minecraft mc) {
        at(5, () -> { mc.options.hideGui = false; mc.getWindow().setWindowed(1600, 900); mc.options.guiScale().set(2); mc.resizeDisplay(); });
        at(5, safe("charts", () -> charts()));
        at(40, safe("plan", () -> {
            var ids = new java.util.ArrayList<String>(); for (Object g : (List<?>) call(file(true), "getChapterGroups")) if (title(g).contains("Event Horizon")) for (Object c : (List<?>) call(g, "getChapters")) ids.add(String.format("%016X", c.getClass().getField("id").getLong(c)));
            ids.addAll(List.of(CHAPTERS)); log("{} chapters", ids.size()); var some = java.nio.file.Path.of("dw_tabs.txt"); var shown = java.nio.file.Files.exists(some) ? java.nio.file.Files.readAllLines(some) : ids;          // of which tabs to take a picture
            var left = new java.util.concurrent.atomic.AtomicInteger(ids.size());
            for (String c : ids) at(1, () -> server(p -> { try { Object team = call(file(false), "getOrCreateTeamData", p); int done = 0, gifts = 0, bad = 0, picks = 0; var all = new java.util.ArrayList<Object>(quests(c, false)); int before;
                do { before = all.size(); for (Object q : List.copyOf(all)) if ((boolean) call(team, "areDependenciesComplete", q)) { all.remove(q);
                    for (Object t : (java.util.Collection<?>) call(q, "getTasks")) { if (t.getClass().getSimpleName().equals("ItemTask")) { ItemStack i = one((ItemStack) call(t, "getItemStack"), title(q)); if (i.isEmpty() || BuiltInRegistries.ITEM.getKey(i.getItem()).toString().contains("missing")) { bad++; log("FAILED no item in {}", title(q)); } else if (!(boolean) t.getClass().getMethod("test", ItemStack.class).invoke(t, i)) { bad++; log("FAILED {} is not taken by {}", i, title(q)); } } hunt(p, team, t, q); call(team, "setProgress", t, (long) call(t, "getMaxProgress")); }
                    if ((boolean) call(team, "isCompleted", q)) done++; else log("FAILED not done: {}", title(q));
                    for (Object r : (java.util.Collection<?>) call(q, "getRewards")) { p.getInventory().clearContent(); int xp = p.totalExperience; gifts++; if (table(r, title(q))) { bad++; continue; } if (r.getClass().getSimpleName().equals("ChoiceReward")) { picks++; continue; } call(team, "claimReward", p, r, false); if (p.getInventory().isEmpty() && p.totalExperience == xp) { bad++; log("FAILED empty reward in {}", title(q)); } } } } while (all.size() < before);
                for (Object q : all) log("FAILED never opens: {}", title(q));
                ok(all.isEmpty() && bad == 0 && done == quests(c, false).size(), "chapter " + title(call(file(false), "getChapter", Long.parseLong(c, 16))) + ": " + done + " of " + quests(c, false).size() + " done, " + gifts + " rewards, " + picks + " of them to choose"); p.getInventory().clearContent(); } catch (Exception e) { Starwrought.LOG.error("TOUR FAILED chapter {}", c, e); } left.decrementAndGet(); }));
            wait(left, () -> {
            for (String c : ids) if (shown.contains(c)) { at(6, safe("open", () -> gui = call(Class.forName("dev.ftb.mods.ftbquests.client.ClientQuestFile"), "openGui"))); at(10, safe("chapter", () -> call(gui, "selectChapter", call(file(true), "getChapter", Long.parseLong(c, 16)))));
                at(5, safe("middle", () -> call(gui.getClass().getField("questPanel").get(gui), "scrollTo", 0d, 0d))); at(10, () -> shot("craft_" + c)); }
            at(10, () -> { log("DONE"); mc.stop(); }); });
        }));
    }
}
