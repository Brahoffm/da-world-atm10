package com.daworld.steady;

import com.sun.management.HotSpotDiagnosticMXBean;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.*;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;

import java.lang.management.ManagementFactory;

/** Development only, -Dsteadystar.tour=true: goes into a flat world and out again three times, counts what stays in memory, and quits. With -Dsteadystar.dump=file it also writes the memory down. */
final class Tour {
    private static int wait, in, rounds, title; private static long since; private static boolean busy;
    static void init() { NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post e) -> tick(Minecraft.getInstance())); }
    private static void log(String s, Object... a) { SteadyStar.LOG.info("STEADY " + s, a); }
    private static double up() { return Math.round(ManagementFactory.getRuntimeMXBean().getUptime() / 100.0) / 10.0; }
    static long used() { for (int i = 0; i < 4; i++) { System.gc(); try { Thread.sleep(300); } catch (InterruptedException ignored) { } } var r = Runtime.getRuntime(); return (r.totalMemory() - r.freeMemory()) >> 20; }

    private static void tick(Minecraft mc) {
        if (mc.player == null) {
            if (mc.screen instanceof net.minecraft.client.gui.screens.DatapackLoadFailureScreen) { log("FAILED to load the world"); end(mc); return; }
            in = 0; if (busy || mc.getOverlay() != null || mc.screen == null || ++wait < 80) return;
            if (title == rounds) { title++; log("title screen, round {}, at {} s, {} MB used, still held: {}", rounds, up(), used(), Leaks.held()); }
            if (rounds == 3) { end(mc); return; }
            busy = true; since = System.nanoTime(); mc.options.pauseOnLostFocus = false; mc.options.onboardAccessibility = false;
            if (rounds == 0) mc.createWorldOpenFlows().createFreshLevel("showcase", new LevelSettings("showcase", GameType.CREATIVE, false, Difficulty.PEACEFUL, true, new GameRules(), WorldDataConfiguration.DEFAULT), new WorldOptions(1, false, false), r -> r.registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(WorldPresets.FLAT).value().createWorldDimensions(), new TitleScreen());
            else mc.createWorldOpenFlows().openWorld("showcase", () -> log("FAILED to open the world again"));
            return;
        }
        if (++in == 1) log("in the world, round {}, after {} s, at {} s", rounds + 1, (System.nanoTime() - since) / 100_000_000 / 10.0, up());
        if (in == 100 && rounds == 0 && mc.getSingleplayerServer() != null) {
            var s = mc.getSingleplayerServer(); var per = new java.util.TreeMap<String, Integer>(); for (var r : s.getRecipeManager().getRecipes()) per.merge(r.id().getNamespace(), 1, Integer::sum);
            log("recipes of ours: {}", per.entrySet().stream().filter(e -> java.util.List.of("dwquests", "dwvault", "stellarores", "ironstar", "starwrought", "startouched", "stararmory", "starhold").contains(e.getKey())).toList());
            log("of the ATM team in recipes or items: {}", java.util.stream.Stream.concat(per.keySet().stream(), net.minecraft.core.registries.BuiltInRegistries.ITEM.keySet().stream().map(net.minecraft.resources.ResourceLocation::getNamespace)).filter(n -> n.startsWith("allthe") || n.startsWith("atm")).distinct().toList());
            log("enchantments of ours: {}", s.registryAccess().registryOrThrow(Registries.ENCHANTMENT).keySet().stream().filter(k -> k.getNamespace().equals("dwquests")).toList());
            log("village houses of ours: {}", s.registryAccess().registryOrThrow(Registries.TEMPLATE_POOL).entrySet().stream().filter(e -> e.getKey().location().getPath().matches("village/\\w+/houses")).map(e -> e.getKey().location().getPath() + " " + e.getValue().getShuffledTemplates(net.minecraft.util.RandomSource.create(1)).stream().map(Object::toString).filter(t -> t.contains("dwquests")).distinct().count()).toList());
            for (String c : new String[]{"puffish_skills category list @s", "gateways list"}) s.getCommands().performPrefixedCommand(mc.getSingleplayerServer().createCommandSourceStack(), c);
        }
        if (mc.screen instanceof net.minecraft.client.gui.screens.PauseScreen) mc.setScreen(null);
        if (in == 400) { log("leaving, at {} s, {} MB used", up(), used()); rounds++; wait = 0; busy = false; mc.level.disconnect(); mc.disconnect(new TitleScreen()); }
    }
    private static void end(Minecraft mc) {
        String f = System.getProperty("steadystar.dump");
        if (f != null) try { new java.io.File(f).delete(); ManagementFactory.newPlatformMXBeanProxy(ManagementFactory.getPlatformMBeanServer(), "com.sun.management:type=HotSpotDiagnostic", HotSpotDiagnosticMXBean.class).dumpHeap(f, true); log("memory written down"); } catch (Exception x) { log("FAILED {}", x.toString()); }
        log("DONE"); mc.stop();
    }
}
