package com.daworld.ironstar.client;

import com.daworld.ironstar.Reg;
import com.daworld.ironstar.IronStar;
import com.daworld.ironstar.block.HeatBlock;
import com.daworld.ironstar.machine.*;
import com.daworld.ironstar.world.Deposits;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;

import java.util.*;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/** Development only, -PdwShowcase=tour: makes a normal world, counts what generated, uses every machine and tool as a player would, takes pictures and quits. */
public final class DevTour {
    private static final org.slf4j.Logger LOG = com.mojang.logging.LogUtils.getLogger();
    public static BiConsumer<ItemStack, Boolean> jei; public static Consumer<String> filter;
    private record Step(int after, Runnable job) { }
    private static final Deque<Step> STEPS = new ArrayDeque<>();
    private static int wait, since; private static boolean made, planned; private static volatile boolean busy;
    private static final int R = 5, SKY = 220; private static final boolean TWO = "tour2".equals(System.getProperty("ironstar.showcaseMode"));
    /** in a whole modpack: all tours, one after the other, and a look at recipes that clash with other mods */
    static final boolean THREE = "tour3".equals(System.getProperty("ironstar.showcaseMode"));
    static final boolean FOUR = "tour4".equals(System.getProperty("ironstar.showcaseMode"));
    static final boolean FIVE = "tour5".equals(System.getProperty("ironstar.showcaseMode"));
    static final boolean SIX = "tour6".equals(System.getProperty("ironstar.showcaseMode"));
    static final boolean SEVEN = "tour7".equals(System.getProperty("ironstar.showcaseMode"));
    static final boolean BOOK = "guide".equals(System.getProperty("ironstar.showcaseMode"));
    static final boolean QUESTS = "quests".equals(System.getProperty("ironstar.showcaseMode"));
    static final boolean PACK = "pack".equals(System.getProperty("ironstar.showcaseMode"));
    static BlockPos o = BlockPos.ZERO; private static volatile BlockPos cave, swamp, tar; private static volatile float[] look = new float[5];

    static void init() {
        if (!Boolean.getBoolean("ironstar.showcase")) return;
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post e) -> {
            Minecraft mc = Minecraft.getInstance(); if (mc.player == null || mc.level == null) { world(mc); return; }
            mc.options.pauseOnLostFocus = false; mc.getTutorial().setStep(net.minecraft.client.tutorial.TutorialSteps.NONE); mc.getToasts().clear(); if (mc.screen instanceof PauseScreen) mc.setScreen(null);
            if (!planned) { planned = true; if ("lost".equals(System.getProperty("ironstar.showcaseMode"))) DevTourLost.plan(mc); else if (QUESTS) DevTourQuests.plan(mc); else if (BOOK) DevTourGuide.plan(mc); else if (SEVEN) DevTourSeven.plan(mc); else if (SIX) DevTourSix.plan(mc); else if (FIVE) DevTourFive.plan(mc); else if (FOUR) DevTourFour.plan(mc); else if (THREE) DevTourThree.plan(mc); else if (TWO) DevTourTwo.plan(mc); else { if (!Boolean.getBoolean("ironstar.quick")) plan(mc); if (PACK) { at(5, () -> server(DevTour::clashes)); if (Boolean.getBoolean("ironstar.quick")) { at(20, () -> { log("DONE"); mc.stop(); }); return; } DevTourTwo.plan(mc); DevTourThree.plan(mc); DevTourFour.plan(mc); DevTourFive.plan(mc); DevTourSix.plan(mc); DevTourGuide.plan(mc); DevTourSeven.plan(mc); } } }
            if (busy) return;
            Step s = STEPS.peek(); if (s != null && ++since >= s.after) { STEPS.poll(); since = 0; try { s.job.run(); } catch (Exception x) { LOG.error("TOUR step failed", x); } }
        });
    }
    static void world(Minecraft mc) {
        if (made || mc.getOverlay() != null || mc.screen == null || ++wait < 60) return;
        made = true; mc.options.onboardAccessibility = false;
        mc.createWorldOpenFlows().createFreshLevel(SEVEN ? "showcase7" : SIX ? "showcase6" : FIVE ? "showcase5" : FOUR ? "showcase4" : THREE ? "showcase3" : TWO ? "showcase2" : "showcase", new LevelSettings("showcase", GameType.CREATIVE, false, Difficulty.PEACEFUL, true, new GameRules(), WorldDataConfiguration.DEFAULT),
                new WorldOptions(20261222L, true, false), r -> r.registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(TWO || THREE || FOUR || BOOK || QUESTS ? WorldPresets.FLAT : WorldPresets.NORMAL).value().createWorldDimensions(), new TitleScreen());
    }
    static void at(int after, Runnable r) { STEPS.add(new Step(after, r)); }
    static void log(String s, Object... a) { LOG.info("TOUR " + s, a); }
    static void server(Consumer<ServerPlayer> job) {
        Minecraft mc = Minecraft.getInstance(); var srv = mc.getSingleplayerServer(); busy = true;
        srv.execute(() -> { try { job.accept(srv.getPlayerList().getPlayer(mc.player.getUUID())); } catch (Exception x) { LOG.error("TOUR server step failed", x); } finally { busy = false; } });
    }
    static void shot(String n) { Minecraft mc = Minecraft.getInstance(); Screenshot.grab(mc.gameDirectory, "sb_" + n + ".png", mc.getMainRenderTarget(), m -> { }); log("shot {}", n); }
    static void view(ServerPlayer p, double x, double y, double z, float yaw, float pitch) { p.getAbilities().flying = p.getAbilities().mayfly; p.onUpdateAbilities(); p.teleportTo(p.serverLevel(), x, y, z, yaw, pitch); }
    static void stand(double x, double y, double z, float yaw, float pitch) { server(p -> view(p, o.getX() + x, o.getY() + y, o.getZ() + z, yaw, pitch)); }
    static void hold(ItemStack s) { server(p -> { p.getInventory().setItem(0, s); p.getInventory().selected = 0; }); Minecraft.getInstance().player.getInventory().selected = 0; }
    /** what a right-click on whatever the player looks at does */
    static void click() {
        Minecraft mc = Minecraft.getInstance(); HitResult h = mc.hitResult;
        var got = h instanceof BlockHitResult b && h.getType() == HitResult.Type.BLOCK ? mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, b) : net.minecraft.world.InteractionResult.PASS;
        if (!got.consumesAction()) got = mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
        log("right-click with {} on {}: {}", mc.player.getMainHandItem(), h instanceof BlockHitResult b ? mc.level.getBlockState(b.getBlockPos()) : h, got);
    }
    static void press(double x, double y) { Minecraft mc = Minecraft.getInstance(); if (mc.screen == null) { log("NO WINDOW to press in"); return; } mc.screen.mouseClicked(x, y, 0); }
    static void mouse(double x, double y) {
        Minecraft mc = Minecraft.getInstance(); double g = mc.getWindow().getGuiScale();
        try { for (var f : new Object[][]{{"xpos", x * g}, {"ypos", y * g}}) { var d = net.minecraft.client.MouseHandler.class.getDeclaredField((String) f[0]); d.setAccessible(true); d.setDouble(mc.mouseHandler, (double) f[1]); } } catch (ReflectiveOperationException e) { log("no mouse: {}", e.toString()); }
    }
    static void window(String n) { var s = Minecraft.getInstance().screen; log("window {}: {}", n, s == null ? "NONE" : s.getClass().getSimpleName()); }
    static double cx() { return Minecraft.getInstance().getWindow().getGuiScaledWidth() / 2.0; }
    static double cy() { return Minecraft.getInstance().getWindow().getGuiScaledHeight() / 2.0; }

    /** counts what world generation left in the chunks around here */
    static void survey(ServerLevel l, ChunkPos mid, int r, String what) {
        long t0 = System.currentTimeMillis(); for (int x = -r - 2; x <= r + 2; x++) for (int z = -r - 2; z <= r + 2; z++) l.getChunk(mid.x + x, mid.z + z); long t1 = System.currentTimeMillis();
        int chunks = 0, withPool = 0, springs = 0, src = 0, run = 0, salt = 0, glow = 0, oil = 0, shown = 0, tarBlocks = 0, open = 0; Map<Integer, Integer> level = new TreeMap<>(); Map<String, Integer> biome = new TreeMap<>(); List<BlockPos> found = new ArrayList<>(); BlockPos bigTar = null, anyTar = null; int most = 0;
        for (int x = -r; x <= r; x++) for (int z = -r; z <= r; z++) {
            LevelChunk ch = l.getChunk(mid.x + x, mid.z + z); chunks++; int here = 0, tars = 0; BlockPos t = null;
            for (int k = 0; k < ch.getSectionsCount(); k++) { var s = ch.getSection(k); int y0 = ch.getSectionYFromSectionIndex(k) << 4; if (s.hasOnlyAir() || !s.maybeHas(b -> BuiltInRegistries.BLOCK.getKey(b.getBlock()).getNamespace().equals(IronStar.MODID))) continue;
                for (int i = 0; i < 4096; i++) { BlockState b = s.getBlockState(i & 15, i >> 8, i >> 4 & 15); BlockPos p = ch.getPos().getBlockAt(i & 15, y0 + (i >> 8), i >> 4 & 15);
                    if (b.is(Reg.SPRING.get())) { here++; springs++; level.merge(Math.floorDiv(p.getY(), 16) * 16, 1, Integer::sum); found.add(p); if (l.canSeeSky(p.above(2))) open++; }
                    else if (Reg.SEEP.block().get() == b.getBlock()) { if (b.getFluidState().isSource()) src++; else run++; }
                    else if (b.is(Reg.BOGSALT_CLUSTER.get())) salt++; else if (b.is(Reg.BOGLIGHT.get())) glow++; else if (b.is(Reg.STONE.get("tarstone").get())) { tars++; tarBlocks++; if (t == null || p.getY() > t.getY()) t = p; } } }
            if (here > 0) withPool++; boolean has = Deposits.amount(l, ch.getPos(), Deposits.SHALLOW_OIL) > 0; if (has) oil++; if (tars > 0) { shown++; anyTar = t; if (tars > most && l.canSeeSky(t.above())) { most = tars; bigTar = t; } }
        }
        log("SURVEY {}: {} chunks made in {} s | pools {} in {} chunks, {} open to the sky, by height {} | seep still {} running {} | bogsalt {} boglight {} | oil under {} chunks, tarstone in {} ({} blocks)", what, chunks, (t1 - t0) / 1000, springs, withPool, open, level, src, run, salt, glow, oil, shown, tarBlocks);
        for (String ore : new String[]{"coal", "iron", "copper", "gold", "seep", "lava"}) { int[] n = new int[chunks]; int i = 0; var t = com.daworld.ironstar.world.Scans.target(ore); for (int x = -r; x <= r; x++) for (int z = -r; z <= r; z++) n[i++] = com.daworld.ironstar.world.Scans.amount(l.getChunk(mid.x + x, mid.z + z), t); Arrays.sort(n); log("ORE {}: a tenth of chunks under {}, a quarter {}, half {}, three quarters {}, nine tenths {}, most {}", ore, n[chunks / 10], n[chunks / 4], n[chunks / 2], n[chunks * 3 / 4], n[chunks * 9 / 10], n[chunks - 1]); }
        int bog = 0; for (int x = -r; x <= r; x++) for (int z = -r; z <= r; z++) if (l.getBiome(new ChunkPos(mid.x + x, mid.z + z).getMiddleBlockPosition(64)).is(net.neoforged.neoforge.common.Tags.Biomes.IS_SWAMP)) bog++; log("swamp chunks {}", bog);
        BlockPos c = mid.getMiddleBlockPosition(64); found.sort(Comparator.comparingDouble(p -> p.distSqr(c.atY(p.getY()))));
        if (what.equals("swamp")) { swamp = found.stream().filter(p -> l.canSeeSky(p.above(2))).findFirst().orElse(null); } else { cave = found.stream().filter(p -> !l.canSeeSky(p.above(2)) && eye(l, p) != null).findFirst().orElse(null); tar = bigTar != null ? bigTar : anyTar; log("nearest pools {}", found.stream().limit(5).toList()); }
    }
    /** a clear place to look at it from */
    static Vec3 eye(ServerLevel l, BlockPos p) {
        Vec3 to = Vec3.atCenterOf(p.above(2));
        for (double far = 7; far > 3; far--) for (int a = 0; a < 16; a++) { Vec3 e = to.add(Math.cos(a * Math.PI / 8) * far, 2.2, Math.sin(a * Math.PI / 8) * far); if (l.getBlockState(BlockPos.containing(e)).isAir() && l.getBlockState(BlockPos.containing(e).above()).isAir() && l.clip(new ClipContext(e, to, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, net.minecraft.world.phys.shapes.CollisionContext.empty())).getType() == HitResult.Type.MISS) return e; }
        return null;
    }
    static void visit(ServerPlayer p, BlockPos at, String n) {
        if (at == null) { log("nothing to visit: {}", n); return; } Vec3 e = eye(p.serverLevel(), at); if (e == null) e = Vec3.atCenterOf(at.above(6)).add(6, 0, 0); Vec3 d = Vec3.atCenterOf(at.above()).subtract(e);
        view(p, e.x, e.y - p.getEyeHeight(), e.z, (float) Math.toDegrees(Math.atan2(-d.x, d.z)), (float) -Math.toDegrees(Math.atan2(d.y, Math.sqrt(d.x * d.x + d.z * d.z)))); log("visit {} at {}", n, at);
    }

    static final BlockPos CRU = new BlockPos(-3, 0, 4), BEN = new BlockPos(-1, 0, 4), CRA = new BlockPos(1, 0, 4), LAN = new BlockPos(3, 0, 4), KIL = new BlockPos(-10, 0, 5);
    static void plan(Minecraft mc) {
        at(20, () -> { mc.getWindow().setWindowed(1600, 900); mc.options.guiScale().set(3); mc.options.fov().set(70); mc.options.renderDistance().set(8); mc.resizeDisplay(); });
        at(20, () -> server(p -> { p.serverLevel().getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(false, p.server); p.serverLevel().getGameRules().getRule(GameRules.RULE_WEATHER_CYCLE).set(false, p.server); p.serverLevel().setDayTime(5000); survey(p.serverLevel(), p.chunkPosition(), R, "around spawn"); }));
        at(20, () -> server(p -> { var f = p.serverLevel().findClosestBiome3d(h -> h.is(net.neoforged.neoforge.common.Tags.Biomes.IS_SWAMP), p.blockPosition(), 6400, 32, 64); if (f == null) log("no swamp near"); else { log("swamp at {}", f.getFirst()); survey(p.serverLevel(), new ChunkPos(f.getFirst()), 5, "swamp"); } }));
        // ---- in the wild
        at(20, () -> { mc.options.hideGui = true; server(p -> { p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 99999, 0, false, false)); visit(p, cave, "cave pool"); }); });
        at(120, () -> { shot("01_cave_pool"); server(p -> p.removeEffect(MobEffects.NIGHT_VISION)); });
        at(20, () -> { shot("02_cave_pool_dark"); server(p -> visit(p, swamp, "swamp pool")); });
        at(140, () -> { shot("03_swamp_pool"); server(p -> visit(p, tar, "tarstone")); });
        at(140, () -> { shot("04_tarstone"); mc.options.hideGui = false; server(p -> { ItemStack[] kit = {new ItemStack(Reg.SCANNER.get()), new ItemStack(Items.RAW_IRON, 9), new ItemStack(Items.DIAMOND), new ItemStack(Items.CLAY), new ItemStack(Items.RAW_GOLD, 3), new ItemStack(Items.DIRT, 12)}; p.getInventory().clearContent(); for (int k = 0; k < kit.length; k++) p.getInventory().setItem(k, kit[k]); p.getInventory().selected = 0; p.serverLevel().setBlock(p.blockPosition().offset(5, -3, 9), Reg.FLAG.get().defaultBlockState(), 2); com.daworld.ironstar.world.Flags.of(p.serverLevel()).put(p.blockPosition().offset(12, 0, 19), "Oil here"); }); });
        // ---- the scanner and the sampler, where the Tarstone is
        at(10, () -> { mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND); mouse(5, 5); });
        at(8, () -> { window("scanner"); shot("05_scanner_new"); preset(1); });
        at(40, () -> { mouse(cx() - 148 + 10 + 80, cy() - 104 + 24 + 80); });
        at(4, () -> { shot("06_scanner_oil"); preset(5); });
        at(40, () -> { shot("07_scanner_iron"); mouse(5, 5); preset(0); });
        at(40, () -> { shot("08_scanner_seep"); press(cx() - 148 + 184 + 2 * 17 + 4, cy() - 104 + 86 + 4); });
        at(30, () -> { shot("09_scanner_diamond"); mc.setScreen(null); server(p -> { p.getInventory().setItem(0, new ItemStack(Reg.SAMPLER.get())); p.setXRot(85); p.connection.teleport(p.getX(), p.getY(), p.getZ(), p.getYRot(), 85); }); });
        at(6, () -> { server(p -> { view(p, tar.getX() + .5, tar.getY() + 1, tar.getZ() + .5, 0, 88); }); });
        at(10, () -> click());
        at(15, () -> { window("sampler"); mouse(cx() - 125 + 100, cy() - 102 + 24 + 25); });
        at(4, () -> { shot("10_core"); mc.setScreen(null); server(DevTour::build); });
        // ---- the machines
        at(100, () -> { mc.options.hideGui = true; stand(.5, .3, .5, 0, 22); });
        at(20, () -> { shot("11_machines"); mc.options.hideGui = false; hold(Reg.SEEP.bucket().get().getDefaultInstance()); stand(-2.5, 0, 2.2, 0, 38); });
        at(12, () -> click());
        at(6, () -> { log("bucket gone in, now holding {}", mc.player.getMainHandItem()); hold(Reg.SEEP.bucket().get().getDefaultInstance()); });
        at(6, () -> click());
        at(6, () -> { hold(ItemStack.EMPTY); server(p -> { HeatBE m = (HeatBE) p.level().getBlockEntity(o.offset(CRU)); m.items.setStackInSlot(0, new ItemStack(Items.IRON_INGOT, 16)); m.items.setStackInSlot(1, new ItemStack(Items.COAL, 9)); m.items.setStackInSlot(3, new ItemStack(Items.COAL, 5)); m.out.setFluid(new net.neoforged.neoforge.fluids.FluidStack(Reg.TAR.still().get(), 1250)); }); });
        at(30, () -> { mc.options.hideGui = true; });
        at(4, () -> { shot("12_crucible_lit"); stand(-2.5, 1.6, 3.4, 0, 72); });
        at(12, () -> { shot("12b_crucible_above"); mc.options.hideGui = false; stand(-2.5, 0, 2.2, 0, 38); });
        at(12, () -> click());
        at(110, () -> { window("crucible"); shot("13_crucible_window"); mouse(cx() - 97 + 24, cy() - 90 + 50); });
        at(4, () -> { shot("14_crucible_tank"); mc.player.closeContainer(); stand(-.5, 0, 2.2, 0, 38); server(p -> { p.getInventory().clearContent(); int k = 1; for (ItemStack s : new ItemStack[]{new ItemStack(Reg.part("ferrotite_ingot"), 24), new ItemStack(Reg.part("seepcopper_ingot"), 12), new ItemStack(Reg.HAMMER.get()), new ItemStack(Items.REDSTONE, 9), new ItemStack(Items.STICK, 16), new ItemStack(Reg.part("ferrotite_plate"), 10)}) p.getInventory().setItem(k++, s); p.setGameMode(GameType.SURVIVAL); }); });
        at(12, () -> click());
        at(12, () -> { window("bench"); shot("15_bench_window"); press(cx() - 125 + 9 + 3 * 18 + 9, cy() - 110 + 38 + 9); mouse(5, 5); });
        at(8, () -> press(cx() - 125 + 146 + 10, cy() - 110 + 112 + 5));
        at(12, () -> { shot("16_bench_made"); log("carrying after one press: {}", carried(mc)); mc.player.closeContainer(); stand(1.5, 0, 2.2, 0, 38); hold(new ItemStack(Items.RAW_IRON, 1)); });
        at(12, () -> click());
        at(6, () -> { log("crusher took it, holding {}", mc.player.getMainHandItem()); hold(ItemStack.EMPTY); });
        for (int k = 0; k < 9; k++) at(5, () -> click());
        at(1, () -> { mc.options.hideGui = true; }); at(2, () -> { shot("17_crusher"); mc.options.hideGui = false; });
        for (int k = 0; k < 8; k++) at(5, () -> click());
        at(5, () -> { log("carrying after cranking: {}", carried(mc)); stand(-9.5, .2, 1, 0, 12); hold(new ItemStack(Reg.HAMMER.get())); });
        at(12, () -> click());
        at(5, () -> { shot("18_kiln_missing"); server(p -> { p.getInventory().setItem(1, new ItemStack(Reg.STONE.get("bog_bricks").get(), 40)); KilnBE k = (KilnBE) p.level().getBlockEntity(o.offset(KIL)); p.setShiftKeyDown(true); k.hammer(p); p.setShiftKeyDown(false); log("kiln whole: {}, bricks left {}", k.look(), p.getInventory().getItem(1)); k.items.setStackInSlot(0, new ItemStack(Reg.part("ferrotite_ingot"), 8)); k.items.setStackInSlot(1, new ItemStack(Reg.COKE.get(), 4)); k.items.setStackInSlot(3, new ItemStack(Items.COAL, 4)); }); });
        at(60, () -> { mc.options.hideGui = true; stand(-7, 2.4, .4, 32, 18); });
        at(30, () -> { shot("19_kiln"); stand(-13.6, 4.2, .6, -38, 32); server(p -> p.serverLevel().setDayTime(18000)); });
        at(30, () -> { shot("19b_kiln_night"); server(p -> p.serverLevel().setDayTime(5000)); mc.options.hideGui = false; hold(ItemStack.EMPTY); stand(-9.5, 0, 2.6, 0, 26); });
        at(10, () -> click());
        at(60, () -> { window("kiln"); shot("20_kiln_window"); mc.player.closeContainer(); });
        // ---- gear
        at(5, () -> { hold(new ItemStack(Reg.LINE_ITEM.get(), 40)); server(p -> { p.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Reg.HAT.get())); p.setItemSlot(EquipmentSlot.FEET, new ItemStack(Reg.BOOTS.get())); p.serverLevel().setDayTime(18000); }); stand(12.5, 0, .5, 0, -48); });
        at(20, () -> click());
        at(20, () -> { log("line: {} left, {} hanging", mc.player.getMainHandItem(), lines(mc)); log("hat light shining: {}", glows(mc)); mc.options.hideGui = true; });
        at(3, () -> { shot("21_line_and_hat_light"); mc.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_FRONT); stand(12.5, 0, -1.5, 180, 8); });
        at(20, () -> { shot("22_wearing"); mc.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON); server(p -> { p.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY); p.setGameMode(GameType.CREATIVE); p.serverLevel().setDayTime(5000); }); });
        at(20, () -> { log("hat light left behind: {}", glows(mc)); stand(.5, 7.5, 10, 0, 38); });
        at(30, () -> { shot("23_all_blocks"); stand(-6, 3.4, 13.5, 0, 40); }); at(15, () -> { shot("24_blocks_left"); stand(1, 3.4, 13.5, 0, 40); }); at(15, () -> { shot("25_blocks_mid"); stand(8, 3.4, 13.5, 0, 40); }); at(15, () -> { shot("26_blocks_right"); stand(1, 3.4, 19, 0, 40); }); at(15, () -> { shot("27_blocks_back"); mc.options.hideGui = false; });
        // ---- recipe pages
        at(5, () -> page(new ItemStack(Reg.CRUCIBLE), false)); at(25, () -> { shot("30_jei_crucible"); page(new ItemStack(Reg.KILN), false); }); at(25, () -> { shot("31_jei_kiln"); page(new ItemStack(Reg.BENCH), false); }); at(25, () -> { shot("32_jei_bench"); page(new ItemStack(Reg.CRUSHER), false); }); at(25, () -> { shot("33_jei_crusher"); page(new ItemStack(Reg.BOGSALT.get()), true); }); at(25, () -> { shot("34_jei_bogsalt"); page(new ItemStack(Reg.SCANNER.get()), true); }); at(25, () -> { shot("35_jei_scanner"); mc.setScreen(null); });
        at(10, () -> { mc.setScreen(new net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen(mc.player, mc.player.connection.enabledFeatures(), true)); });
        at(20, () -> { shot("36_creative"); mc.setScreen(null); mc.player.connection.sendCommand("tick query"); });
        at(20, () -> { log("average server tick {} ms", mc.getSingleplayerServer().getAverageTickTimeNanos() / 1e6); if (!PACK) { log("DONE"); mc.stop(); } });
    }
    static void clashes(ServerPlayer p) {
        var m = p.server.getRecipeManager(); int ours = 0, bad = 0; var mods = java.util.Set.of(IronStar.MODID, "starwrought", "dwquests", "dwvault");
        for (var h : m.getRecipes()) {
            if (!mods.contains(h.id().getNamespace())) continue; ours++; if (!(h.value() instanceof net.minecraft.world.item.crafting.CraftingRecipe c)) continue;
            int w = c instanceof net.minecraft.world.item.crafting.ShapedRecipe s ? s.getWidth() : 3, ht = c instanceof net.minecraft.world.item.crafting.ShapedRecipe s ? s.getHeight() : 3; List<ItemStack> in = new ArrayList<>(); for (var i : c.getIngredients()) in.add(i.isEmpty() ? ItemStack.EMPTY : i.getItems().length == 0 ? new ItemStack(Items.BARRIER) : i.getItems()[0].copyWithCount(1)); while (in.size() < w * ht) in.add(ItemStack.EMPTY);
            for (var o : m.getRecipesFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING, net.minecraft.world.item.crafting.CraftingInput.of(w, ht, in), p.serverLevel())) if (!o.id().equals(h.id())) { bad++; log("CLASH {} with {}", h.id(), o.id()); }
        }
        log("recipes of ours loaded: {}, clashes {}", ours, bad);
        for (var k : Making.Kind.values()) for (var r : Making.all(p.serverLevel(), k)) for (var i : r.value().in()) if (i.ingredient().hasNoItems()) log("EMPTY ingredient in {}", r.id());
    }
    static void preset(int k) { press(cx() - 148 + 184 + k % 6 * 17 + 4, cy() - 104 + 36 + k / 6 * 17 + 4); }
    static void page(ItemStack s, boolean make) { if (jei != null) jei.accept(s, make); else log("no JEI"); }
    static String carried(Minecraft mc) { StringBuilder s = new StringBuilder(); for (ItemStack i : mc.player.getInventory().items) if (!i.isEmpty()) s.append(i).append(", "); return s.toString(); }
    static int count(Minecraft mc, Block b) { int n = 0; for (BlockPos p : BlockPos.betweenClosed(o.offset(-20, -1, -12), o.offset(24, 14, 30))) if (mc.level.getBlockState(p).is(b)) n++; return n; }
    static int lines(Minecraft mc) { return count(mc, Reg.LINE.get()); }
    static int glows(Minecraft mc) { return count(mc, Reg.GLOW.get()); }

    /** a floor in the sky with every machine, and every block of the mod in rows behind */
    static void build(ServerPlayer p) {
        ServerLevel l = p.serverLevel(); o = new BlockPos(p.getBlockX(), SKY, p.getBlockZ()); for (BlockPos q : BlockPos.betweenClosed(o.offset(-20, -1, -12), o.offset(24, -1, 30))) l.setBlock(q, Blocks.SMOOTH_STONE.defaultBlockState(), 2);
        l.setBlock(o.offset(CRU), Reg.CRUCIBLE.get().defaultBlockState(), 3); l.setBlock(o.offset(BEN), Reg.BENCH.get().defaultBlockState(), 3); l.setBlock(o.offset(CRA), Reg.CRUSHER.get().defaultBlockState(), 3); l.setBlock(o.offset(LAN), Reg.LANTERN.get().defaultBlockState(), 3); l.setBlock(o.offset(5, 0, 4), Reg.FLAG.get().defaultBlockState(), 3); l.setBlock(o.offset(KIL), Reg.KILN.get().defaultBlockState().setValue(HeatBlock.FACING, Direction.NORTH), 3);
        for (BlockPos q : BlockPos.betweenClosed(o.offset(10, 0, 6), o.offset(15, 9, 6))) l.setBlock(q, Blocks.STONE_BRICKS.defaultBlockState(), 2);
        for (BlockPos q : BlockPos.betweenClosed(o.offset(10, 9, 2), o.offset(15, 9, 5))) l.setBlock(q, Blocks.STONE_BRICKS.defaultBlockState(), 2);
        int k = 0; for (Block b : BuiltInRegistries.BLOCK) { if (!BuiltInRegistries.BLOCK.getKey(b).getNamespace().equals(IronStar.MODID) || b.defaultBlockState().isAir() || b instanceof net.minecraft.world.level.block.LiquidBlock || b == Reg.LINE.get()) continue; l.setBlock(o.offset(-9 + k % 12 * 2, 0, 16 + k / 12 * 2), b.defaultBlockState(), 2); k++; }
        view(p, o.getX() + .5, o.getY(), o.getZ() + .5, 0, 20);
    }
}
