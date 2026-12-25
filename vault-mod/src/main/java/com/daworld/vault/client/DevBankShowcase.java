package com.daworld.vault.client;

import com.daworld.vault.DaVault;
import com.daworld.vault.bank.BankerEvents;
import com.daworld.vault.bank.BankMenu;
import com.daworld.vault.bank.Banks;
import com.daworld.vault.bank.Factions;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.Difficulty;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;


/** Development only, -PdwShowcase=bank: Nyx and Orion in the world, then every state of both bank windows. */
public final class DevBankShowcase {
    private static int time = -1;

    public static void init() {
        if (!Boolean.getBoolean("dwvault.showcase")) return;
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.client.event.ClientTickEvent.Post e) -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null || mc.level == null) { world(mc); return; }
            mc.options.pauseOnLostFocus = false;
            mc.getTutorial().setStep(net.minecraft.client.tutorial.TutorialSteps.NONE); mc.getToasts().clear();
            if (mc.screen instanceof net.minecraft.client.gui.screens.PauseScreen) mc.setScreen(null);
            tick(mc, ++time);
        });
    }
    static void server(java.util.function.Consumer<net.minecraft.server.level.ServerPlayer> job) {
        Minecraft mc = Minecraft.getInstance();
        var srv = mc.getSingleplayerServer();
        if (srv == null || mc.player == null) return;
        srv.execute(() -> { net.minecraft.server.level.ServerPlayer p = srv.getPlayerList().getPlayer(mc.player.getUUID()); if (p != null) job.accept(p); });
    }
    static void shot(String name) {
        Minecraft mc = Minecraft.getInstance();
        net.minecraft.client.Screenshot.grab(mc.gameDirectory, "dw_" + name + ".png", mc.getMainRenderTarget(), msg -> DaVault.LOG.info("showcase: {}", msg.getString()));
    }
    /** puts the mouse at a GUI position (the window isn't focused, so nothing else moves it) */
    static void mouse(Minecraft mc, double gx, double gy) {
        try {
            var w = mc.getWindow();
            var fx = mc.mouseHandler.getClass().getDeclaredField("xpos"); fx.setAccessible(true);
            var fy = mc.mouseHandler.getClass().getDeclaredField("ypos"); fy.setAccessible(true);
            fx.setDouble(mc.mouseHandler, gx * w.getScreenWidth() / w.getGuiScaledWidth());
            fy.setDouble(mc.mouseHandler, gy * w.getScreenHeight() / w.getGuiScaledHeight());
        } catch (ReflectiveOperationException e) { DaVault.LOG.warn("showcase: can't move the mouse", e); }
    }

    private static int wait;
    private static boolean made;
    private static final UUID TEAM = new UUID(7, 7);
    static int x, y, z;

    /** no showcase world yet: make a flat one */
    static void world(Minecraft mc) {
        if (made || mc.level != null || mc.getOverlay() != null || !"bank".equals(System.getProperty("dwvault.showcaseMode")) || mc.screen == null || ++wait < 60) return;
        made = true;
        mc.options.onboardAccessibility = false;
        DaVault.LOG.info("showcase: making a world (screen was {})", mc.screen.getClass().getSimpleName());
        mc.createWorldOpenFlows().createFreshLevel("showcase", new LevelSettings("showcase", GameType.CREATIVE, false, Difficulty.PEACEFUL, true, new GameRules(), WorldDataConfiguration.DEFAULT),
                new WorldOptions(1, false, false), r -> r.registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(WorldPresets.FLAT).value().createWorldDimensions(), new TitleScreen());
    }

    static BankScreen bs(Minecraft mc) { return mc.screen instanceof BankScreen s ? s : null; }
    static void at(Minecraft mc, int rx, int ry) { var s = bs(mc); if (s != null) mouse(mc, s.getGuiLeft() + rx, s.getGuiTop() + ry); }
    static void press(Minecraft mc, int rx, int ry) { at(mc, rx, ry); var s = bs(mc); if (s != null) s.mouseClicked(s.getGuiLeft() + rx, s.getGuiTop() + ry, 0); }
    static void release(Minecraft mc) { var s = bs(mc); if (s != null) s.mouseReleased(0, 0, 0); }

    static void tick(Minecraft mc, int t) {
        if (t >= 300 && t <= 345 && t % 3 == 0) shot("bank_door_" + t);
        switch (t) {
            case 30 -> { mc.options.hideGui = true; mc.options.setCameraType(CameraType.FIRST_PERSON); server(p -> {
                var lvl = p.serverLevel();
                p.setGameMode(GameType.CREATIVE);
                lvl.setDayTime(6000); lvl.setWeatherParameters(6000, 0, false, false);
                x = p.getBlockX(); y = p.getBlockY(); z = p.getBlockZ();
                p.teleportTo(lvl, x + 0.5, y, z + 0.5, 0f, 4f);
                BankerEvents.summon(lvl, true, new Vec3(x + 1.7, y + .4, z + 4), 180); BankerEvents.summon(lvl, false, new Vec3(x - .7, y + .4, z + 4), 180);
            }); }
            case 80 -> shot("bank_1_both_day");
            case 84 -> server(p -> p.serverLevel().setDayTime(18000));
            case 110 -> shot("bank_2_both_night");
            case 112 -> server(p -> p.teleportTo(p.serverLevel(), x + 4.8, y, z + 4, 90f, 4f));
            case 135 -> shot("bank_3_side");
            case 137 -> server(p -> p.teleportTo(p.serverLevel(), x + .5, y, z + 7.5, 180f, 4f));
            case 160 -> shot("bank_4_back");
            case 164 -> { mc.options.hideGui = false; server(p -> {
                p.setGameMode(GameType.SURVIVAL);
                p.teleportTo(p.serverLevel(), x + 0.5, y, z + 0.5, 0f, 4f);
                var n = Banks.node(p.server, true, p.getUUID());
                n.putInt("tabs", 2); n.putString("name0", "Ores"); n.putString("icon0", "minecraft:diamond");
                Item[] items = {Items.DIAMOND, Items.NETHERITE_SWORD, Items.BREAD, Items.RAW_IRON, Items.SHULKER_BOX, Items.NETHERITE_INGOT, Items.TRIDENT, Items.OAK_LOG, Items.ENDER_PEARL};
                var tab = Banks.tab(p.server, true, p.getUUID(), 0);
                for (int i = 0; i < 20; i++) tab.setItem(i, new ItemStack(items[i % 9], Math.min(items[i % 9].getDefaultMaxStackSize(), 3 + i * 3)));
                p.getInventory().clearContent();
                p.getInventory().add(new ItemStack(Items.ALLIUM, 5)); p.getInventory().setItem(20, new ItemStack(Items.COOKED_BEEF, 31));
                for (ItemStack s : new ItemStack[]{new ItemStack(BankMenu.icon("minecraft:netherite_block").getItem(), 20)}) p.getInventory().setItem(12, s);
                BankMenu.open(p, true, p.position());
            }); }
            case 215 -> shot("bank_5_nyx");
            case 217 -> at(mc, 120, 46);
            case 222 -> shot("bank_6_nyx_item_tooltip");
            case 224 -> at(mc, 320, 112);
            case 229 -> shot("bank_7_nyx_tab_tooltip");
            case 231 -> { var s = bs(mc); if (s != null) s.search.setValue("dia"); }
            case 240 -> shot("bank_8_nyx_search");
            case 242 -> { var s = bs(mc); if (s != null) s.search.setValue(""); press(mc, 320, 180); }
            case 248 -> shot("bank_9_nyx_rename");
            case 250 -> press(mc, 210, 118);
            case 252 -> press(mc, 320, 44 + 22);                       // tab 2
            case 262 -> server(p -> { Banks.node(p.server, true, p.getUUID()).putInt("tabs", 1); });
            case 284 -> shot("bank_10_nyx_locked");
            case 290 -> press(mc, 190, 194);
            case 304 -> shot("bank_11_nyx_holding");
            case 370 -> { release(mc); shot("bank_12_nyx_unlocked"); }
            case 374 -> server(p -> {
                Factions.testLookup = q -> new Factions.Faction(TEAM, "Event Horizon Crew", q.getUUID(), true, true);
                var n = Banks.node(p.server, false, TEAM);
                n.putInt("tabs", 3); n.putInt("a1", 3); n.putString("name0", "Shared");
                var l = new net.minecraft.nbt.ListTag();
                for (String s : new String[]{"12/21 18:20|Captain|put|64|Diamond", "12/21 18:12|Crewmate|took|12|Ender Pearl", "12/20 22:01|Crewmate|put|3|Netherite Ingot"}) l.add(net.minecraft.nbt.StringTag.valueOf(s));
                n.put("log0", l);
                var tab = Banks.tab(p.server, false, TEAM, 0);
                for (int i = 0; i < 31; i++) tab.setItem(i, new ItemStack(i % 3 == 0 ? Items.DIAMOND : i % 3 == 1 ? Items.GOLD_INGOT : Items.OAK_PLANKS, 5 + i));
                BankMenu.open(p, false, p.position());
            });
            case 425 -> shot("bank_13_orion");
            case 427 -> press(mc, 300, 180);
            case 435 -> shot("bank_14_orion_log");
            case 437 -> press(mc, 190, 213);
            case 440 -> press(mc, 345, 180);
            case 448 -> shot("bank_15_orion_rules");
            case 450 -> press(mc, 190, 213);
            case 454 -> press(mc, 320, 44 + 66);
            case 470 -> shot("bank_16_orion_locked");
            case 474 -> server(p -> { Factions.testLookup = q -> null; BankMenu.open(p, false, p.position()); });
            case 500 -> shot("bank_17_orion_no_faction");
            case 510 -> mc.stop();
            default -> {}
        }
    }
}