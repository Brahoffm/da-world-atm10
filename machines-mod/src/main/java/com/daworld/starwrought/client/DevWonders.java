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
}
