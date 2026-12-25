package com.daworld.starwrought.client;

import com.daworld.starwrought.Starwrought;
import com.daworld.starwrought.Reg;
import com.daworld.starwrought.machine.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;

import java.util.function.Consumer;

/** Development only, -PdwShowcase=machines: builds every machine in a flat world, takes pictures and quits. */
final class DevShowcase {
    private static final boolean LATE = "late".equals(System.getProperty("starwrought.showcaseMode"));
    private static final boolean QUESTS = "quests".equals(System.getProperty("starwrought.showcaseMode"));
    private static int time = -1, wait;
    private static boolean made;
    private static BlockPos o = BlockPos.ZERO;

    static void init() {
        if (!Boolean.getBoolean("starwrought.showcase")) return;
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post e) -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null || mc.level == null) { world(mc); return; }
            mc.options.pauseOnLostFocus = false; mc.getTutorial().setStep(net.minecraft.client.tutorial.TutorialSteps.NONE); mc.getToasts().clear();
            if (mc.screen instanceof PauseScreen) mc.setScreen(null);
            if ("gear".equals(System.getProperty("starwrought.showcaseMode"))) { if ("done".equals(System.getProperty("stararmory.tour"))) DevWonders.tick(mc); return; }          // Star Armory's own tour comes first
            if ("wonders".equals(System.getProperty("starwrought.showcaseMode")) || "places".equals(System.getProperty("starwrought.showcaseMode")) || "rest".equals(System.getProperty("starwrought.showcaseMode")) || "crafts".equals(System.getProperty("starwrought.showcaseMode")) || "book".equals(System.getProperty("starwrought.showcaseMode"))) DevWonders.tick(mc); else if ("film".equals(System.getProperty("starwrought.showcaseMode"))) film(mc, ++time); else if ("sing".equals(System.getProperty("starwrought.showcaseMode"))) sing(mc, ++time); else if (QUESTS) quests(mc, ++time); else if (LATE) late(mc, ++time); else tick(mc, ++time);
        });
    }
    static void world(Minecraft mc) {
        if (made || mc.getOverlay() != null || mc.screen == null || ++wait < 60) return;
        made = true; mc.options.onboardAccessibility = false;
        mc.createWorldOpenFlows().createFreshLevel("showcase", new LevelSettings("showcase", GameType.CREATIVE, false, Difficulty.PEACEFUL, true, new GameRules(), WorldDataConfiguration.DEFAULT),
                new WorldOptions(1, "places".equals(System.getProperty("starwrought.showcaseMode")), false), r -> r.registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow("places".equals(System.getProperty("starwrought.showcaseMode")) ? WorldPresets.NORMAL : WorldPresets.FLAT).value().createWorldDimensions(), new TitleScreen());
    }
    static void server(Consumer<ServerPlayer> job) {
        Minecraft mc = Minecraft.getInstance(); var srv = mc.getSingleplayerServer();
        if (srv != null && mc.player != null) srv.execute(() -> { ServerPlayer p = srv.getPlayerList().getPlayer(mc.player.getUUID()); if (p != null) job.accept(p); });
    }
    static void shot(String n) { Minecraft mc = Minecraft.getInstance(); Screenshot.grab(mc.gameDirectory, "dw_" + n + ".png", mc.getMainRenderTarget(), m -> Starwrought.LOG.info("showcase: {}", m.getString())); }
    static MachineBE place(ServerPlayer p, BlockPos at, MachineBlock b) {
        ServerLevel l = p.serverLevel(); l.setBlock(at, b.defaultBlockState().setValue(MachineBlock.FACING, Direction.NORTH), Block.UPDATE_ALL);
        MachineBE m = (MachineBE) l.getBlockEntity(at); m.energy.set(m.energy.getMaxEnergyStored()); return m;
    }
    static void put(MachineBE m, Item... i) { for (int k = 0; k < i.length; k++) m.items.setStackInSlot(k, new ItemStack(i[k], i[k].getDefaultMaxStackSize())); }
    static void view(double x, double y, double z, float yaw, float pitch) { server(p -> { p.getAbilities().flying = true; p.onUpdateAbilities(); p.teleportTo(p.serverLevel(), o.getX() + x, o.getY() + y, o.getZ() + z, yaw, pitch); }); }
    static void open(BlockPos at) { server(p -> { if (p.level().getBlockEntity(at) instanceof MachineBE m) p.openMenu(m, at); }); }

    /** -PdwShowcase=quests, with FTB Quests in run/mods: gets a few items, claims what that earns, then completes and claims all the rest */
    static void quests(Minecraft mc, int t) {
        String book = "ftbquests open_book " + System.getProperty("starwrought.chapter", "");
        switch (t) {
            case 5 -> { mc.getWindow().setWindowed(1600, 900); mc.options.guiScale().set(2); mc.resizeDisplay(); }
            case 30 -> server(p -> { p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL); p.getInventory().clearContent(); questState(p, "before"); });
            case 60 -> mc.player.connection.sendCommand(book);
            case 100 -> { shot("80_quests_new"); mc.setScreen(null); server(p -> { p.getInventory().add(new ItemStack(Reg.GUIDE.get())); p.getInventory().add(new ItemStack(Reg.SIEVE.get())); p.getInventory().add(new ItemStack(Reg.STARDUST.get(), 15)); }); }
            case 240 -> server(p -> { questState(p, "guide, sieve and 15 stardust"); p.getInventory().add(new ItemStack(Reg.STARDUST.get(), 1)); });
            case 380 -> { server(p -> questState(p, "one stardust more")); mc.player.connection.sendCommand(book); }
            case 410 -> { shot("81_quests_some"); mc.setScreen(null); server(p -> { claim(p); questState(p, "claimed"); p.getInventory().clearContent(); mc.getSingleplayerServer().getCommands().performPrefixedCommand(p.createCommandSourceStack().withPermission(4), "ftbquests change_progress @s complete " + System.getProperty("starwrought.chapter", "")); }); }
            case 440 -> { server(p -> { questState(p, "all completed"); claim(p); questState(p, "all claimed"); claim(p); questState(p, "claimed again"); }); }
            case 460 -> mc.player.connection.sendCommand(book);
            case 490 -> { shot("82_quests_done"); GuideScreen.open("void_ingot", 0); }
            case 505 -> { shot("83_guide_void"); GuideScreen.open("void_ingot", 1); }
            case 520 -> { shot("84_guide_void_ingot"); GuideScreen.open("void_ingot", 1); }
            case 535 -> shot("85_guide_void_craft");
            case 545 -> mc.stop();
            default -> { }
        }
    }
    private static Object call(Object on, String name, Object... a) throws ReflectiveOperationException {
        for (var m : on.getClass().getMethods()) if (m.getName().equals(name) && m.getParameterCount() == a.length) { try { return m.invoke(on, a); } catch (IllegalArgumentException wrong) { /* another one of that name */ } }
        throw new NoSuchMethodException(name);
    }
    private static Object questFile() throws ReflectiveOperationException { return Class.forName("dev.ftb.mods.ftbquests.quest.ServerQuestFile").getField("INSTANCE").get(null); }
    private static java.util.Collection<?> quests() throws ReflectiveOperationException { return (java.util.Collection<?>) call(call(questFile(), "getChapter", Long.parseLong(System.getProperty("starwrought.chapter"), 16)), "getQuests"); }
    private static void questState(ServerPlayer p, String when) {
        try {
            Object team = call(questFile(), "getOrCreateTeamData", p); StringBuilder done = new StringBuilder(); int n = 0;
            for (Object q : quests()) if ((boolean) call(team, "isCompleted", q)) { n++; if (n < 6) done.append(' ').append(((net.minecraft.network.chat.Component) call(q, "getTitle")).getString()).append(','); }
            StringBuilder inv = new StringBuilder(); for (ItemStack s : p.getInventory().items) if (!s.isEmpty()) inv.append(' ').append(s); int dropped = p.serverLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, p.getBoundingBox().inflate(6)).size();
            Starwrought.LOG.info("QUESTS [{}] done {} of {}:{} | xp {} level {} | has{} | on the floor {}", when, n, quests().size(), done, p.totalExperience, p.experienceLevel, inv, dropped);
        } catch (Exception e) { Starwrought.LOG.error("QUESTS [{}] {}", when, e.toString(), e); }
    }
    private static void claim(ServerPlayer p) {
        try { Object team = call(questFile(), "getOrCreateTeamData", p); int n = 0; for (Object q : quests()) if ((boolean) call(team, "isCompleted", q)) for (Object r : (java.util.Collection<?>) call(q, "getRewards")) if (!(boolean) call(team, "isRewardClaimed", p.getUUID(), r)) { call(team, "claimReward", p, r, false); n++; } Starwrought.LOG.info("QUESTS claimed {} rewards", n); }
        catch (Exception e) { Starwrought.LOG.error("QUESTS claim {}", e.toString(), e); }
    }

    /** -PdwShowcase=late: the mid and late machines, their windows, the guide and the recipe pages */
    static final BlockPos SAL = new BlockPos(-22, 0, 14), FOU = new BlockPos(-11, 0, 14), RIF = new BlockPos(0, 0, 14), FOR = new BlockPos(11, 0, 14), REA = new BlockPos(24, 0, 14);
    static MachineBE at(ServerPlayer p, int x, int z) { return (MachineBE) p.level().getBlockEntity(o.offset(x, 0, z)); }
    static MachineBE at(ServerPlayer p, BlockPos b) { return at(p, b.getX(), b.getZ()); }
    static void jei(net.minecraft.world.level.ItemLike i, boolean make) { if (GuideScreen.jei != null) GuideScreen.jei.accept(new ItemStack(i), make); else Starwrought.LOG.warn("showcase: no JEI"); }
    static void late(Minecraft mc, int t) {
        switch (t) {
            case 5 -> { mc.getWindow().setWindowed(1600, 900); mc.options.guiScale().set(3); mc.options.fov().set(60); mc.resizeDisplay(); }
            case 30 -> { mc.options.hideGui = true; server(p -> {
                o = p.blockPosition(); ServerLevel l = p.serverLevel(); l.setDayTime(5000); l.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(false, l.getServer());
                for (BlockPos q : BlockPos.betweenClosed(o.offset(-32, -1, -4), o.offset(36, -1, 28))) l.setBlock(q, Blocks.DEEPSLATE_TILES.defaultBlockState(), 2);
                place(p, o.offset(-3, 0, 4), Reg.CELL.get()).energy.set(4_000_000); put(place(p, o.offset(-1, 0, 4), Reg.FUSER.get()), Items.GOLD_INGOT, Items.DIAMOND, Reg.ALLOY.get()); place(p, o.offset(1, 0, 4), Reg.COLLECTOR.get()); place(p, o.offset(3, 0, 4), Reg.LANTERN.get());
                for (BlockPos b : new BlockPos[]{SAL, FOU, RIF, FOR, REA}) { MultiBE m = (MultiBE) place(p, o.offset(b), b == SAL ? Reg.SALVAGE.get() : b == FOU ? Reg.FOUNDRY.get() : b == RIF ? Reg.RIFT.get() : b == FOR ? Reg.FORGE.get() : Reg.REACTOR.get()); m.build(p); m.energy.set(b == REA ? 0 : m.energy.getMaxEnergyStored()); if (!m.look()) Starwrought.LOG.warn("showcase: not whole {}", m.missing()); }
                put(at(p, FOU), Items.RAW_IRON, Items.RAW_GOLD, Items.SAND, Reg.ALLOY.get(), Items.DIAMOND, Items.GOLD_INGOT); at(p, RIF).items.setStackInSlot(0, new ItemStack(Reg.HEART.get(), 4)); at(p, REA).items.setStackInSlot(0, new ItemStack(Reg.KINDS.get(com.daworld.starwrought.singularity.Kind.LIGHT).get(2).get(), 5)); at(p, REA).items.setStackInSlot(1, new ItemStack(Reg.MATTER_ITEM.get(), 40));
                fill(p, 3); for (int i = 0; i < 12; i++) l.addFreshEntity(new net.minecraft.world.entity.item.ItemEntity(l, o.getX() - 26 + i, o.getY() + 1, o.getZ() + 9, new ItemStack(i % 2 == 0 ? Items.BONE : Items.GUNPOWDER, 3)));
            }); view(.5, .6, .8, 0, 18); }
            case 90 -> shot("30_late_singles");
            case 92 -> view(-3.2, .5, 1.6, 0, 30);
            case 112 -> { shot("31_cell_fuser"); view(2.2, .5, 1.6, 0, 30); }
            case 132 -> { shot("32_collector_press"); view(-18, 2.6, 7.6, 35, 6); }
            case 175 -> { shot("33_salvage"); view(-6, 4.8, 7.4, 38, 22); }
            case 215 -> { shot("34_foundry"); view(3.4, 2, 5.6, 22, -2); }
            case 255 -> { shot("35_rift"); view(16, 4.6, 7.4, 36, 22); }
            case 295 -> { shot("36_forge"); view(31.6, 5.4, 4.6, 33, 8); }
            case 340 -> { shot("37_reactor"); server(p -> p.serverLevel().setDayTime(18000)); }
            case 370 -> { shot("38_reactor_night"); view(3.4, 2, 5.6, 22, -2); }
            case 390 -> { shot("39_rift_night"); view(16, 4.6, 7.4, 36, 22); }
            case 410 -> { shot("40_forge_night"); view(-6, 4.8, 7.4, 38, 22); }
            case 430 -> { shot("41_foundry_night"); view(-18, 2.6, 7.6, 35, 6); }
            case 450 -> { shot("42_salvage_night"); view(.5, .6, .8, 0, 18); }
            case 470 -> { shot("43_singles_night"); mc.options.hideGui = false; server(p -> { p.serverLevel().setDayTime(5000); p.getInventory().clearContent(); int k = 9; for (var l : Reg.KINDS.values()) for (var i : l.subList(0, 3)) p.getInventory().setItem(k++, new ItemStack(i.get())); for (var i : new net.minecraft.world.level.ItemLike[]{Reg.BLACK_HOLE, Reg.ESSENCE, Reg.FANG, Reg.MIRROR, Reg.CORE, Reg.CIRCUIT, Reg.VOID_ALLOY}) p.getInventory().setItem(k++, new ItemStack(i)); }); open(o.offset(-3, 0, 4)); }
            case 490 -> { shot("44_cell_window"); open(o.offset(-1, 0, 4)); }
            case 510 -> { shot("45_fuser_window"); server(p -> { MachineBE m = at(p, 3, 4); m.items.setStackInSlot(0, ItemStack.EMPTY); }); open(o.offset(3, 0, 4)); }
            case 530 -> { shot("46_press_window"); mc.player.closeContainer(); view(.5, 1, 1.5, 0, 20); open(o.offset(1, 0, 4)); }
            case 550 -> { shot("47_collector_window"); mc.player.closeContainer(); view(-22, 1, 12, 0, 10); }
            case 555 -> open(o.offset(SAL));
            case 575 -> { shot("48_salvage_window"); mc.player.closeContainer(); view(-11, 1, 12, 0, 10); }
            case 580 -> open(o.offset(FOU));
            case 600 -> { shot("49_foundry_window"); mc.player.closeContainer(); view(0, 1, 12, 0, 10); }
            case 605 -> open(o.offset(RIF));
            case 625 -> { shot("50_rift_window"); mc.player.closeContainer(); view(11, 1, 12, 0, 10); }
            case 630 -> { server(p -> fill(p, 9)); open(o.offset(FOR)); }
            case 650 -> { shot("51_forge_window"); mc.player.closeContainer(); view(24, 1, 12, 0, 10); server(p -> { MultiBE m = (MultiBE) at(p, REA); Port[] w = {Port.POWER, Port.INPUT, Port.OUTPUT, Port.ANY}; for (int k = 0; k < 20; k++) p.level().setBlock(m.casings().get(k * 2).pos(), Reg.LATE.hatch().get().defaultBlockState().setValue(HatchBlock.PORT, w[k % 4]), 3); m.look(); MachineScreen.showSides(true); }); }
            case 655 -> open(o.offset(REA));
            case 675 -> { shot("52_reactor_sides"); mc.player.closeContainer(); view(0, 1, 12, 0, 10); server(p -> { MultiBE m = (MultiBE) at(p, RIF); p.level().setBlock(m.casings().get(0).pos(), Reg.LATE.hatch().get().defaultBlockState(), 3); m.look(); }); }
            case 680 -> open(o.offset(RIF));
            case 700 -> { shot("53_rift_sides"); mc.player.closeContainer(); view(11, 1, 12, 0, 10); }
            case 705 -> open(o.offset(FOR));
            case 725 -> { shot("54_forge_sides"); MachineScreen.showSides(false); mc.player.closeContainer(); GuideScreen.open("stellar", 1); }
            case 745 -> { shot("55_guide_fusing"); GuideScreen.open("salvage_beacon", 0); }
            case 760 -> { shot("56_guide_salvage"); GuideScreen.open("start", 1); }
            case 775 -> { shot("57_guide_overview"); GuideScreen.open("singularities", 1); }
            case 790 -> { shot("58_guide_pattern"); GuideScreen.open("beyond", 0); }
            case 805 -> { shot("59_guide_beyond"); GuideScreen.open("hollow_reactor", 1); }
            case 820 -> { shot("60_guide_reactor"); GuideScreen.open("cosmic", 0); }
            case 835 -> { shot("61_guide_cosmic"); GuideScreen.open("rift_extractor", 0); }
            case 850 -> { shot("62_guide_rift"); jei(Reg.FUSER, false); }
            case 875 -> { shot("63_jei_fusing"); jei(Reg.PRESS, false); }
            case 900 -> { shot("64_jei_pressing"); jei(Reg.RIFT, false); }
            case 925 -> { shot("65_jei_rift"); jei(Reg.REACTOR, false); }
            case 950 -> { shot("66_jei_reactor"); jei(Reg.BLACK_HOLE, true); }
            case 975 -> { shot("67_jei_forge"); jei(Reg.COLLECTOR, false); }
            case 1000 -> { shot("68_jei_collector"); mc.setScreen(null); mc.options.hideGui = true; server(p -> { p.getInventory().clearContent();
                p.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, new ItemStack(Reg.HELMET.get())); p.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(Reg.CHEST.get())); p.setItemSlot(net.minecraft.world.entity.EquipmentSlot.LEGS, new ItemStack(Reg.LEGS.get())); p.setItemSlot(net.minecraft.world.entity.EquipmentSlot.FEET, new ItemStack(Reg.BOOTS.get())); p.getInventory().setItem(0, new ItemStack(Reg.BLADE.get())); p.getInventory().selected = 0; }); view(6.5, 0, 6, 160, 10); mc.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_FRONT); }
            case 1030 -> { shot("69_gear"); mc.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_BACK); server(p -> p.getInventory().setItem(0, new ItemStack(Reg.BREAKER.get()))); }
            case 1050 -> shot("70_gear_back");
            case 1060 -> mc.stop();
            default -> { }
        }
    }
    /** the pointer, in the window's own pixels */
    static void mouse(double x, double y) {
        Minecraft mc = Minecraft.getInstance(); double g = mc.getWindow().getGuiScale();
        try { for (var f : new Object[][]{{"xpos", x * g}, {"ypos", y * g}}) { var d = net.minecraft.client.MouseHandler.class.getDeclaredField((String) f[0]); d.setAccessible(true); d.setDouble(mc.mouseHandler, (double) f[1]); } } catch (ReflectiveOperationException e) { Starwrought.LOG.error("showcase", e); }
    }
    /** -PdwShowcase=sing: the five kinds, the press, the lantern, the relics and the last two patterns */
    /** -PdwShowcase=film: the press at work, finishing a singularity, and folding five into one, a picture every other tick */
    static void film(Minecraft mc, int t) {
        BlockPos pr = new BlockPos(0, 0, 8);
        if (t == 5) { mc.getWindow().setWindowed(960, 720); mc.options.fov().set(60); mc.resizeDisplay(); }
        if (t == 30) { mc.options.hideGui = true; server(p -> {
            o = p.blockPosition(); ServerLevel l = p.serverLevel(); l.setDayTime(13500); l.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(false, l.getServer());
            for (BlockPos q : BlockPos.betweenClosed(o.offset(-16, -1, -8), o.offset(16, -1, 24))) l.setBlock(q, Blocks.DEEPSLATE_TILES.defaultBlockState(), 2);
            PressBE m = (PressBE) place(p, o.offset(pr), Reg.PRESS.get()); m.build(p); m.look(); m.energy.set(m.energy.getMaxEnergyStored()); m.put(com.daworld.starwrought.singularity.Kind.MATTER, 105_000);
        }); view(-2.6, 3.1, 1.6, -26, 5); }
        if (t >= 60 && t < 330 && t % 10 == 0) server(p -> { PressBE m = (PressBE) at(p, pr); m.energy.set(m.energy.getMaxEnergyStored()); Item[] i = {Items.COBBLESTONE, Items.IRON_BLOCK, Items.OAK_LOG, Items.DIAMOND_BLOCK, Items.GOLD_ORE, Items.WHEAT}; for (int k = 0; k < i.length; k++) m.items.setStackInSlot(k, new ItemStack(i[k], 64)); m.tank.fill(new net.neoforged.neoforge.fluids.FluidStack(net.minecraft.world.level.material.Fluids.WATER, 100_000), net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE); });
        if (t == 200) server(p -> { PressBE m = (PressBE) at(p, pr); m.put(com.daworld.starwrought.singularity.Kind.MATTER, Math.max(0, 128_000 - m.points())); });
        if (t == 340) server(p -> { PressBE m = (PressBE) at(p, pr); m.clear(); for (int k = 0; k < m.items.getSlots(); k++) m.items.setStackInSlot(k, ItemStack.EMPTY); m.items.setStackInSlot(0, new ItemStack(Reg.KINDS.get(com.daworld.starwrought.singularity.Kind.SOUL).get(0).get(), 5)); });
        if (t >= 120 && t < 430 && t % 2 == 0) shot("film_" + t);
        if (t == 440) mc.stop();
    }
    static void sing(Minecraft mc, int t) {
        var K = com.daworld.starwrought.singularity.Kind.values(); BlockPos box = new BlockPos(-3, 0, 4), pr = new BlockPos(-8, 0, 12), lan = new BlockPos(2, 0, 4), dr = new BlockPos(10, 0, 14);
        switch (t) {
            case 5 -> { mc.getWindow().setWindowed(1600, 900); mc.options.guiScale().set(3); mc.options.fov().set(60); mc.resizeDisplay(); }
            case 30 -> { mc.options.hideGui = true; server(p -> {
                o = p.blockPosition(); ServerLevel l = p.serverLevel(); l.setDayTime(5000); l.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(false, l.getServer());
                for (BlockPos q : BlockPos.betweenClosed(o.offset(-16, -1, -4), o.offset(28, -1, 28))) l.setBlock(q, Blocks.DEEPSLATE_TILES.defaultBlockState(), 2);
                l.setBlock(o.offset(box), Blocks.BARREL.defaultBlockState(), 3); var c = (net.minecraft.world.Container) l.getBlockEntity(o.offset(box)); int n = 0; for (var k : Reg.MACHINE_RELICS.values()) c.setItem(n++, new ItemStack(k.get(), 9)); c.setItem(9, new ItemStack(Reg.HEART.get())); c.setItem(10, new ItemStack(Reg.FANG.get())); c.setItem(11, new ItemStack(Reg.MIRROR.get())); c.setItem(12, new ItemStack(Reg.SOUL.get(), 64)); c.setItem(18, new ItemStack(Reg.BLACK_HOLE.get())); c.setItem(19, new ItemStack(Reg.BLACK_HOLE_1.get())); c.setItem(20, new ItemStack(Reg.COSMIC_HOLE.get()));
                p.getInventory().clearContent(); for (int a = 0; a < 5; a++) for (int b = 0; b < 6; b++) p.getInventory().setItem(a < 3 ? 9 + a * 9 + b : a == 3 ? 15 + b % 3 + b / 3 * 9 : b, new ItemStack(Reg.KINDS.get(K[a]).get(b).get()));
                PressBE m = (PressBE) place(p, o.offset(pr), Reg.PRESS.get()); m.build(p); if (!m.look()) Starwrought.LOG.warn("showcase: not whole {}", m.missing()); m.energy.set(m.energy.getMaxEnergyStored()); m.put(K[0], 61_000); m.put(K[1], 9_000); m.put(K[2], 12_000); m.put(K[3], 7_000); m.put(K[4], 4_000); m.tank.fill(new net.neoforged.neoforge.fluids.FluidStack(net.minecraft.world.level.material.Fluids.WATER, 640_000), net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE); put(m, Items.COBBLESTONE, Items.WHEAT, Reg.SOUL.get(), Reg.COMPRESSED.values().iterator().next().get(2).get().asItem());
                place(p, o.offset(lan), Reg.LANTERN.get()); LanternBE q = (LanternBE) l.getBlockEntity(o.offset(lan)); q.take(150);
                MultiBE d = (MultiBE) place(p, o.offset(dr), Reg.DRILL.get()); d.build(p); try { var w = MultiBE.class.getDeclaredField("worked"); w.setAccessible(true); w.setLong(d, 181_000); } catch (ReflectiveOperationException x) { Starwrought.LOG.error("showcase", x); }
                MultiBE f = (MultiBE) place(p, o.offset(20, 0, 20), Reg.FORGE.get()); f.build(p);
            }); view(-1.5, 4.4, 5.4, 38, 14); }
            case 70 -> { shot("90_press_a"); view(-7.5, 2.4, 4.4, 0, 4); }
            case 84 -> { shot("90_press_b"); view(-14.5, 8, 6, -36, 34); }
            case 90 -> { shot("90_press_c"); view(-7.5, .1, 9.6, 0, 5); }
            case 97 -> { mc.options.hideGui = false; open(o.offset(pr)); }
            case 110 -> mouse(2, 2);
            case 125 -> shot("91_press_window");
            case 126 -> { mc.player.closeContainer(); server(p -> { PressBE m = (PressBE) at(p, pr); m.clear(); for (int k = 0; k < 9; k++) m.items.setStackInSlot(k, ItemStack.EMPTY); m.put(K[0], 60_000); m.put(K[1], 50_000); m.put(K[4], 40_000); }); }
            case 130 -> open(o.offset(pr));
            case 140 -> mouse(2, 2);
            case 155 -> shot("92_press_mixed");
            case 156 -> { mc.player.closeContainer(); view(.5, .1, 1.8, 0, 20); }
            case 163 -> open(o.offset(lan));
            case 180 -> shot("93_lantern_window");
            case 181 -> { mc.player.closeContainer(); server(p -> { var c = (net.minecraft.world.level.block.entity.BarrelBlockEntity) p.level().getBlockEntity(o.offset(box)); p.openMenu(c); }); }
            case 210 -> shot("94_items");
            case 212 -> { mc.player.closeContainer(); view(10, 1, 11.5, 0, 10); }
            case 220 -> open(o.offset(dr));
            case 235 -> mouse(252, 105);
            case 250 -> shot("95_drill_window");
            case 252 -> { mc.player.closeContainer(); GuideScreen.open("singularities", 0); }
            case 260 -> mouse(2, 2);
            case 270 -> { shot("96_guide_1"); GuideScreen.open("singularities", 1); }
            case 285 -> { shot("96_guide_2"); GuideScreen.open("singularities", 2); }
            case 300 -> { shot("96_guide_3"); GuideScreen.open("singularities", 3); }
            case 315 -> { shot("96_guide_4"); GuideScreen.open("singularities", 5); }
            case 322 -> { shot("96_guide_6"); GuideScreen.open("soul_lantern", 0); }
            case 330 -> { shot("96_guide_lantern"); GuideScreen.open("singularity_press", 0); }
            case 338 -> { shot("96_guide_press"); GuideScreen.open("singularity_press", 1); }
            case 345 -> { shot("96_guide_press_layers"); jei(Reg.COSMIC_HOLE, true); }
            case 360 -> mouse(2, 2);
            case 375 -> { shot("97_jei_cosmic"); jei(Reg.BLACK_HOLE, true); }
            case 400 -> { shot("97_jei_black_hole"); jei(Reg.BLACK_HOLE_1, true); }
            case 425 -> { shot("97_jei_black_hole_1"); jei(Reg.PRESS, false); }
            case 450 -> { shot("98_jei_press"); jei(Reg.MACHINE_RELICS.get(MachineRelic.DRILL), true); }
            case 475 -> shot("98_jei_relic");
            case 480 -> mc.stop();
            default -> { }
        }
    }
    /** a pattern on the forge, so it has something to work on */
    static void fill(ServerPlayer p, int each) {
        MachineBE m = at(p, FOR); var r = (com.daworld.starwrought.recipe.ForgeRecipe) p.server.getRecipeManager().byKey(Starwrought.rl("forging/starfall_blade")).orElseThrow().value();
        for (int k = 0; k < 81; k++) { ItemStack[] i = r.at(k).getItems(); m.items.setStackInSlot(k, i.length == 0 ? ItemStack.EMPTY : i[0].copyWithCount(each)); } m.energy.set(m.energy.getMaxEnergyStored());
    }

    static void tick(Minecraft mc, int t) {
        switch (t) {
            case 5 -> { mc.getWindow().setWindowed(1600, 900); mc.options.guiScale().set(3); mc.options.fov().set(60); mc.resizeDisplay(); }
            case 30 -> { mc.options.hideGui = true; server(p -> {
                o = p.blockPosition(); ServerLevel l = p.serverLevel(); l.setDayTime(5000); l.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(false, l.getServer());
                for (BlockPos q : BlockPos.betweenClosed(o.offset(-20, -1, -4), o.offset(20, -1, 24))) l.setBlock(q, Blocks.DEEPSLATE_TILES.defaultBlockState(), 2);
                put(place(p, o.offset(1, 0, 4), Reg.SIEVE.get()), Items.COBBLESTONE); put(place(p, o.offset(-1, 0, 4), Reg.KILN.get()), Items.RAW_IRON, Items.SAND, Items.POTATO, Items.COBBLESTONE);
                ((KilnBE) l.getBlockEntity(o.offset(-1, 0, 4))).items.setStackInSlot(8, new ItemStack(Reg.SPEED.get()));
                MultiBE d = (MultiBE) place(p, o.offset(8, 0, 10), Reg.DRILL.get()); d.build(p); put(d, Items.RAW_GOLD);
                MultiBE b = (MultiBE) place(p, o.offset(-8, 0, 10), Reg.DOME.get());
                for (MultiBE.Part q : b.parts()) if (q.what() == 'S') l.setBlock(q.pos(), Blocks.GRASS_BLOCK.defaultBlockState(), 2);
                b.build(p); put(b, Items.WHEAT_SEEDS, Items.OAK_SAPLING, Items.CARROT, Items.CHERRY_SAPLING);
                place(p, o.offset(0, 0, 18), Reg.DRILL.get());
                int k = 0; for (var line : Reg.COMPRESSED.values()) { for (int i = 0; i < line.size(); i++) l.setBlock(o.offset(14 + i, 0, 2 + k), line.get(i).get().defaultBlockState(), 2); k++; }
            }); view(.5, .4, 1.1, 0, 20); }
            case 90 -> shot("1_singles");
            case 92 -> view(2.9, .1, 2.6, 40, 32);
            case 120 -> shot("2_sieve");
            case 122 -> view(-1.9, .1, 2.6, -40, 32);
            case 150 -> shot("3_kiln");
            case 152 -> view(12.6, 2.6, 5.6, 40, 8);
            case 200 -> shot("4_drill");
            case 202 -> view(-13.2, 4.4, 5.6, -42, 22);
            case 260 -> shot("5_dome");
            case 262 -> server(p -> p.serverLevel().setDayTime(18000));
            case 300 -> shot("6_dome_night");
            case 302 -> view(12.6, 2.6, 5.6, 40, 8);
            case 330 -> shot("7_drill_night");
            case 332 -> { server(p -> p.serverLevel().setDayTime(5000)); view(5.2, 2.6, 13.2, 42, 8);
                if (mc.level.getBlockEntity(o.offset(0, 0, 18)) instanceof MultiBE m) m.showUntil = mc.level.getGameTime() + 2000; else Starwrought.LOG.warn("showcase: no drill at the hologram"); }
            case 370 -> shot("8_hologram");
            case 372 -> { mc.options.hideGui = false; view(19.5, 2.6, .2, 40, 30); }
            case 400 -> { mc.options.hideGui = true; shot("9_compressed"); }
            case 402 -> { mc.options.hideGui = false; view(.5, 1, 1.5, 0, 25); server(p -> { p.getInventory().clearContent(); p.getInventory().setItem(9, new ItemStack(Reg.STARDUST.get(), 40)); p.getInventory().setItem(10, new ItemStack(Reg.ALLOY.get(), 12)); p.getInventory().setItem(11, new ItemStack(Reg.SPEED.get(), 2)); p.getInventory().setItem(12, new ItemStack(Reg.THRIFT.get(), 2)); p.getInventory().setItem(13, new ItemStack(Reg.FORTUNE.get(), 2)); }); }
            case 410 -> open(o.offset(1, 0, 4));
            case 440 -> shot("10_sieve_window");
            case 442 -> open(o.offset(-1, 0, 4));
            case 520 -> shot("11_kiln_window");
            case 522 -> { mc.player.closeContainer(); view(8, 1, 8, 0, 10); }
            case 540 -> open(o.offset(8, 0, 10));
            case 590 -> shot("12_drill_window");
            case 592 -> { mc.player.closeContainer(); view(-8, 1, 8, 0, 10); }
            case 610 -> open(o.offset(-8, 0, 10));
            case 660 -> shot("13_dome_window");
            case 662 -> { mc.player.closeContainer(); view(.5, 1, 1.5, 0, 25); server(p -> {
                SieveBE s = (SieveBE) p.level().getBlockEntity(o.offset(1, 0, 4)); s.setSide(Port.Side.FRONT, Port.OUTPUT); s.setSide(Port.Side.LEFT, Port.INPUT); s.setSide(Port.Side.BACK, Port.OFF); s.setSide(Port.Side.RIGHT, Port.POWER);
                MultiBE d = (MultiBE) p.level().getBlockEntity(o.offset(8, 0, 10)); Port[] want = {Port.OUTPUT, Port.POWER, Port.INPUT, Port.ANY};
                for (int k = 0; k < 4; k++) p.level().setBlock(d.casings().get(k).pos(), Reg.HATCH.get().defaultBlockState().setValue(HatchBlock.PORT, want[k]), 3); d.look(); MachineScreen.showSides(true); }); }
            case 670 -> open(o.offset(1, 0, 4));
            case 700 -> shot("14_sieve_sides");
            case 702 -> { mc.player.closeContainer(); mc.options.hideGui = true; view(2.9, .1, 2.6, 40, 32); }
            case 740 -> shot("15_sieve_plates");
            case 742 -> { mc.options.hideGui = false; view(8, 1, 8, 0, 10); }
            case 760 -> open(o.offset(8, 0, 10));
            case 800 -> shot("16_drill_sides");
            case 801 -> { var w = mc.getWindow(); mc.screen.resize(mc, 342, w.getGuiScaledHeight()); }
            case 802 -> shot("16b_small_window");
            case 803 -> { mc.player.closeContainer(); mc.options.hideGui = true; view(12.6, 2.6, 5.6, 40, 12); }
            case 840 -> shot("17_drill_hatches");
            case 842 -> { mc.options.hideGui = false; GuideScreen.open("start", 0); }
            case 860 -> shot("20_guide_start");
            case 861 -> GuideScreen.open("star_sieve", 0);
            case 880 -> shot("21_guide_sieve");
            case 881 -> GuideScreen.open("meteor_drill", 0);
            case 900 -> shot("22_guide_drill");
            case 901 -> GuideScreen.open("meteor_drill", 1);
            case 920 -> shot("23_guide_drill_whole");
            case 921 -> { GuideScreen.open("biodome", 1); ((GuideScreen) mc.screen).layer(2); }
            case 940 -> shot("24_guide_dome_layer");
            case 941 -> GuideScreen.open("multiblocks", 2);
            case 960 -> shot("25_guide_craft");
            case 961 -> GuideScreen.open("sides", 0);
            case 980 -> shot("26_guide_sides");
            case 981 -> { if (GuideScreen.jei != null) GuideScreen.jei.accept(new ItemStack(Reg.SIEVE), false); else Starwrought.LOG.warn("showcase: no JEI"); }
            case 1010 -> { shot("27_jei_sieve"); if (GuideScreen.jei != null) GuideScreen.jei.accept(new ItemStack(Reg.DRILL), false); }
            case 1040 -> { shot("28_jei_drill"); if (GuideScreen.jei != null) GuideScreen.jei.accept(new ItemStack(Reg.DOME), false); }
            case 1070 -> shot("29_jei_dome");
            case 1080 -> mc.stop();
            default -> { }
        }
    }
}
