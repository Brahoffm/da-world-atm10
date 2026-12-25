package com.daworld.stellarores.client;

import com.daworld.stellarores.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.*;
import net.minecraft.resources.*;
import net.minecraft.server.level.*;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.levelgen.*;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;

import java.util.*;
import java.util.function.Consumer;

/** Development only, -PdwShowcase=tour: makes a normal world, counts the ores in it, takes pictures and quits. */
@Mod(value = StellarOres.MODID, dist = Dist.CLIENT)
public final class DevTour {
    @SuppressWarnings("unused") private static final String MARK = "Made for Event Horizon and exclusive to it. (c) 2026 Event Horizon (Brahoffm). All rights reserved: not to be copied, reuploaded or put in other packs.";
    private static final org.slf4j.Logger LOG = com.mojang.logging.LogUtils.getLogger();
    private record Step(int after, Runnable job) { }
    private static final Deque<Step> STEPS = new ArrayDeque<>(); private static int wait, since; private static boolean made, planned; private static volatile boolean busy; private static volatile BlockPos o = BlockPos.ZERO, star;
    public DevTour(IEventBus bus) {
        if (!Boolean.getBoolean("stellarores.showcase")) return;
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post e) -> {
            Minecraft mc = Minecraft.getInstance(); if (mc.player == null || mc.level == null) { world(mc); return; }
            mc.options.pauseOnLostFocus = false; mc.getTutorial().setStep(net.minecraft.client.tutorial.TutorialSteps.NONE); mc.getToasts().clear(); if (mc.screen instanceof PauseScreen) mc.setScreen(null);
            if (!planned) { planned = true; plan(mc); } if (busy) return;
            Step s = STEPS.peek(); if (s != null && ++since >= s.after) { STEPS.poll(); since = 0; try { s.job.run(); } catch (Exception x) { LOG.error("TOUR step failed", x); } }
        });
    }
    private static void world(Minecraft mc) {
        if (made || mc.getOverlay() != null || mc.screen == null || ++wait < 60) return; made = true; mc.options.onboardAccessibility = false;
        mc.createWorldOpenFlows().createFreshLevel("showcase", new LevelSettings("showcase", GameType.CREATIVE, false, Difficulty.PEACEFUL, true, new GameRules(), WorldDataConfiguration.DEFAULT), new WorldOptions(20261224L, true, false), r -> r.registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(WorldPresets.NORMAL).value().createWorldDimensions(), new TitleScreen());
    }
    static void at(int after, Runnable r) { STEPS.add(new Step(after, r)); }
    static void server(Consumer<ServerPlayer> job) { Minecraft mc = Minecraft.getInstance(); var srv = mc.getSingleplayerServer(); busy = true; srv.execute(() -> { try { job.accept(srv.getPlayerList().getPlayer(mc.player.getUUID())); } catch (Exception x) { LOG.error("TOUR server step failed", x); } finally { busy = false; } }); }
    static void shot(String n) { Minecraft mc = Minecraft.getInstance(); Screenshot.grab(mc.gameDirectory, "so_" + n + ".png", mc.getMainRenderTarget(), m -> { }); LOG.info("TOUR shot {}", n); }
    static void stand(double x, double y, double z, float yaw, float pitch) { server(p -> { p.getAbilities().flying = true; p.onUpdateAbilities(); p.teleportTo(p.serverLevel(), o.getX() + x, o.getY() + y, o.getZ() + z, yaw, pitch); }); }
    static void set(ServerLevel l, int x, int y, int z, Block b) { l.setBlock(o.offset(x, y, z), b.defaultBlockState(), 2); }

    /** how many of each ore a chunk has, over 100 new chunks far from the start */
    static void census(ServerPlayer w, String dim, int from) {
        ServerLevel l = w.server.getLevel(ResourceKey.create(Registries.DIMENSION, ResourceLocation.parse(dim))); if (l == null) { LOG.info("TOUR no {}", dim); return; }
        Map<String, Integer> n = new TreeMap<>(); int size = 10, stars = 0; long t = System.nanoTime();
        for (int cx = 0; cx < size; cx++) for (int cz = 0; cz < size; cz++) for (var s : l.getChunk(from + cx, from + cz).getSections()) if (!s.hasOnlyAir()) for (int k = 0; k < 4096; k++) {
            Block b = s.getBlockState(k & 15, k >> 4 & 15, k >> 8).getBlock(); var id = BuiltInRegistries.BLOCK.getKey(b); if (id.getNamespace().equals(StellarOres.MODID) || b == Blocks.IRON_ORE || b == Blocks.DEEPSLATE_IRON_ORE || b == Blocks.DIAMOND_ORE || b == Blocks.DEEPSLATE_DIAMOND_ORE || b == Blocks.NETHER_QUARTZ_ORE) n.merge(id.getPath(), 1, Integer::sum);
        }
        LOG.info("TOUR {} per chunk ({} ms): {}", dim, (System.nanoTime() - t) / 1_000_000, n.entrySet().stream().map(e -> e.getKey() + "=" + String.format(Locale.ROOT, "%.1f", e.getValue() / (float) (size * size))).toList());
    }
    static void plan(Minecraft mc) {
        at(40, () -> server(w -> { for (String d : new String[]{"minecraft:overworld", "minecraft:the_nether", "minecraft:the_end", "ironstar:shattered_belt"}) census(w, d, d.endsWith("end") ? 80 : 40); }));
        // every ore on a wall, each rock in its own row
        at(1, () -> server(w -> {
            o = new BlockPos(w.blockPosition().getX(), 200, w.blockPosition().getZ()); ServerLevel l = w.serverLevel(); l.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(false, l.getServer()); l.getGameRules().getRule(GameRules.RULE_WEATHER_CYCLE).set(false, l.getServer()); l.setDayTime(6000); l.setWeatherParameters(99999, 0, false, false);
            Block[] rock = {Blocks.STONE, Blocks.DEEPSLATE, Blocks.NETHERRACK, Blocks.END_STONE, BuiltInRegistries.BLOCK.getOptional(ResourceLocation.parse("ironstar:beltrock")).orElse(Reg.B.get("meteorite").get())}; int[] at = {0, 0, 0, 0, 0};
            for (int r = 0; r < 5; r++) for (int x = 0; x < 19; x++) for (int y = 0; y < 2; y++) set(l, x, 8 - r * 2 + y, 0, rock[r]);
            for (Mat m : Mat.values()) for (Mat.Rock r : Mat.Rock.values()) if (m.rocks.indexOf(r.in) >= 0) { int k = r.ordinal(), x = at[k]++; set(l, 1 + x, 8 - k * 2 + (x & 1), 0, Reg.B.get(r.prefix + m.id() + "_ore").get()); }
            int x = 0; for (Mat m : Mat.values()) for (String f : new String[]{m.id() + "_block", "raw_" + m.id() + "_block"}) if (Reg.B.containsKey(f)) { set(l, 24 + x % 9, 7 - x / 9, 0, Reg.B.get(f).get()); x++; }
            for (int a = -2; a < 36; a++) for (int c = 1; c < 12; c++) set(l, a, -1, c, Blocks.SMOOTH_STONE);
        }));
        at(5, () -> { mc.options.hideGui = true; mc.options.fov().set(50); mc.options.renderDistance().set(12); stand(9.5, 3.2, 14, 180, 0); }); at(120, () -> shot("ores")); at(7, () -> shot("ores2")); at(1, () -> stand(5, 6, 5, 180, 0)); at(40, () -> shot("near")); at(1, () -> stand(28.5, 3.6, 9, 180, 0)); at(40, () -> shot("blocks"));
        at(1, () -> server(w -> w.serverLevel().setDayTime(18000))); at(1, () -> stand(9.5, 3.2, 14, 180, 0)); at(60, () -> shot("ores_night"));
        // a fallen star: the first spot around here that suits one
        at(1, () -> server(w -> {
            ServerLevel l = w.serverLevel(); var f = l.registryAccess().registryOrThrow(Registries.CONFIGURED_FEATURE).get(StellarOres.rl("fallen_star")); int tries = 0;
            for (int d = 24; d < 400 && star == null; d += 12) for (int k = 0; k < 8 && star == null; k++) { int x = o.getX() + (int) (d * Math.cos(k * .785)), z = o.getZ() + (int) (d * Math.sin(k * .785)); l.getChunk(x >> 4, z >> 4); BlockPos p = l.getHeightmapPos(Heightmap.Types.OCEAN_FLOOR, new BlockPos(x, 0, z)); tries++; if (f.place(l, l.getChunkSource().getGenerator(), l.random, p)) star = p; }
            LOG.info("TOUR star after {} tries: {}", tries, star != null); if (star != null) o = star;
        }));
        at(1, () -> stand(.5, 7, 13, 180, 32)); at(120, () -> shot("star_night")); at(1, () -> server(w -> w.serverLevel().setDayTime(3000))); at(60, () -> shot("star_day")); at(1, () -> stand(6, 4, 6, 135, 32)); at(30, () -> shot("star_near")); at(1, () -> server(w -> w.serverLevel().setDayTime(18000))); at(1, () -> stand(.5, 5, 60, 180, 2)); at(60, () -> shot("star_far"));
        at(20, () -> { LOG.info("TOUR DONE"); mc.stop(); });
    }
}
