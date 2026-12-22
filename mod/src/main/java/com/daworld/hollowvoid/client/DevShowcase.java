package com.daworld.hollowvoid.client;

import com.daworld.hollowvoid.HollowVoid;
import com.daworld.hollowvoid.ModRegistry;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Husk;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;

/**
 * Development only (never runs unless the game is started with -Ddwquests.showcase=true, which only the dev
 * test client does): holds the scythe up in a test world and takes screenshots from several views, then quits.
 */
public final class DevShowcase {
    private static int t = -1, frameNo = 0;
    private static boolean capturing;

    public static void init() {
        if (!Boolean.getBoolean("dwquests.showcase")) return;
        NeoForge.EVENT_BUS.addListener(DevShowcase::tick);
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.client.event.RenderFrameEvent.Post e) -> {
            if (capturing && (tt < 0 || frameNo++ % 12 == 0)) shot((tt < 0 ? "swing_" : "loading_") + String.format("%03d", tt < 0 ? frameNo++ : frameNo));
        });
    }

    static void server(java.util.function.Consumer<ServerPlayer> job) {
        Minecraft mc = Minecraft.getInstance();
        var srv = mc.getSingleplayerServer();
        if (srv == null || mc.player == null) return;
        srv.execute(() -> { ServerPlayer p = srv.getPlayerList().getPlayer(mc.player.getUUID()); if (p != null) job.accept(p); });
    }

    private static boolean made; private static int wait;
    /** a flat world to take the pictures in, when there is none yet */
    static void world(Minecraft mc) {
        if (made || mc.getOverlay() != null || mc.screen == null || mc.getSingleplayerServer() != null || new java.io.File(mc.gameDirectory, "saves/showcase").exists() || ++wait < 60) return;
        made = true; mc.options.onboardAccessibility = false;
        mc.createWorldOpenFlows().createFreshLevel("showcase", new net.minecraft.world.level.LevelSettings("showcase", GameType.CREATIVE, false, net.minecraft.world.Difficulty.PEACEFUL, true, new net.minecraft.world.level.GameRules(), net.minecraft.world.level.WorldDataConfiguration.DEFAULT),
                new net.minecraft.world.level.levelgen.WorldOptions(1, false, false), r -> r.registryOrThrow(net.minecraft.core.registries.Registries.WORLD_PRESET).getHolderOrThrow(net.minecraft.world.level.levelgen.presets.WorldPresets.FLAT).value().createWorldDimensions(), new net.minecraft.client.gui.screens.TitleScreen());
    }
    /** -PdwShowcase=guide: every page of the guide book */
    static void guide(Minecraft mc) {
        if (t == 5) { mc.getWindow().setWindowed(1600, 900); mc.options.guiScale().set(3); mc.resizeDisplay(); }
        if (t < 60) return;
        int k = (t - 60) / 12, c = 0; while (c < HollowGuideScreen.chapters().size() && k >= HollowGuideScreen.pages(c)) k -= HollowGuideScreen.pages(c++);
        if (c >= HollowGuideScreen.chapters().size()) { mc.stop(); return; }
        if ((t - 60) % 12 == 0) HollowGuideScreen.open(c, k);
        if ((t - 60) % 12 == 10) shot("guide_" + String.format("%02d", c) + "_" + k);
    }

    private static int tt = -1;
    /** -PdwShowcase=title: the pack's title screen for one round of its visitors, then its loading screen (needs FancyMenu and the pack's config in run/) */
    static void title(Minecraft mc) {
        if (tt < 0 && (mc.getOverlay() != null || mc.screen == null || ++wait < 40)) return;
        tt++;
        mc.getToasts().clear();
        if (tt == 0) { mc.options.onboardAccessibility = false; mc.getWindow().setWindowed(1920, 1080); mc.options.guiScale().set(2); mc.resizeDisplay(); mc.setScreen(new net.minecraft.client.gui.screens.TitleScreen()); }
        if (tt >= 40 && tt < 840 && tt % 8 == 0) shot("title_" + String.format("%04d", tt));
        if (tt == 860) { capturing = true; mc.reloadResourcePacks(); }
        if (tt > 880 && mc.getOverlay() == null) mc.stop();
    }

    static void shot(String name) {
        Minecraft mc = Minecraft.getInstance();
        Screenshot.grab(mc.gameDirectory, "dw_" + name + ".png", mc.getMainRenderTarget(), msg -> HollowVoid.LOG.info("showcase: {}", msg.getString()));
    }

    static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        mc.options.pauseOnLostFocus = false;
        if ("title".equals(System.getProperty("dwquests.showcaseMode"))) { title(mc); return; }
        if (mc.player == null || mc.level == null) { world(mc); return; }
        if (t < 0) {                                  // big, clean pictures: no tutorial hints, no advancement or recipe pop-ups
            mc.getTutorial().setStep(net.minecraft.client.tutorial.TutorialSteps.NONE);
            mc.getWindow().setWindowed(1600, 900); mc.options.guiScale().set(3); mc.resizeDisplay();
        }
        mc.getToasts().clear();
        t++;
        if ("menu".equals(System.getProperty("dwquests.showcaseMode"))) { menu(mc); return; }
        if ("devourer".equals(System.getProperty("dwquests.showcaseMode"))) { if (mc.screen instanceof net.minecraft.client.gui.screens.PauseScreen) mc.setScreen(null); DevBossShowcase.devourer(mc, t); return; }
        if ("echo".equals(System.getProperty("dwquests.showcaseMode"))) { if (mc.screen instanceof net.minecraft.client.gui.screens.PauseScreen) mc.setScreen(null); DevBossShowcase.echo(mc, t); return; }
        if ("bosses".equals(System.getProperty("dwquests.showcaseMode"))) { if (mc.screen instanceof net.minecraft.client.gui.screens.PauseScreen) mc.setScreen(null); DevBossShowcase.tick(mc, t); return; }
        if ("shop".equals(System.getProperty("dwquests.showcaseMode"))) { if (mc.screen instanceof net.minecraft.client.gui.screens.PauseScreen) mc.setScreen(null); shop(mc); return; }
        if ("guide".equals(System.getProperty("dwquests.showcaseMode"))) { if (mc.screen instanceof net.minecraft.client.gui.screens.PauseScreen) mc.setScreen(null); guide(mc); return; }
        if ("merchant".equals(System.getProperty("dwquests.showcaseMode"))) { if (mc.screen instanceof net.minecraft.client.gui.screens.PauseScreen) mc.setScreen(null); merchant(mc); return; }
        if (t >= 276 && t < 400 && (t - 276) % 4 == 0) shot("idle_" + String.format("%03d", t - 276));
        if (mc.screen instanceof net.minecraft.client.gui.screens.PauseScreen) mc.setScreen(null);
        // a swing in first person; every rendered frame of it is captured (see frame below)
        if (t == 56 || t == 66) { mc.player.swing(InteractionHand.MAIN_HAND); capturing = true; }
        if (t == 64 || t == 74) capturing = false;
        switch (t) {
            case 40 -> server(p -> {
                ServerLevel lvl = p.serverLevel();
                p.setGameMode(GameType.CREATIVE);
                lvl.setDayTime(18000);
                lvl.setWeatherParameters(6000, 0, false, false);
                p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModRegistry.VOID_SCYTHE.get()));
                p.teleportTo(lvl, p.getX(), p.getY(), p.getZ(), 0f, 12f);
                for (int i = 0; i < 4; i++) {
                    Husk h = EntityType.HUSK.create(lvl);
                    double a = Math.PI / 4 + i * Math.PI / 2;
                    h.moveTo(p.getX() + Math.cos(a) * 4, p.getY(), p.getZ() + Math.sin(a) * 4, 0, 0);
                    h.setNoAi(true);
                    lvl.addFreshEntity(h);
                }
            });
            case 45 -> { mc.options.setCameraType(CameraType.FIRST_PERSON); mc.options.hideGui = false; }
            case 80 -> shot("1_first_person_night");
            case 88 -> shot("2_first_person_night_b");
            case 95 -> server(p -> p.getMainHandItem().use(p.level(), p, InteractionHand.MAIN_HAND));
            case 100 -> shot("3_skill_flare");
            case 112 -> shot("4_harvest_sweep");
            case 125 -> shot("5_cooldown_overlay");
            case 135 -> mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
            case 155 -> shot("6_third_person_front_night");
            case 160 -> mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            case 180 -> shot("7_third_person_back_night");
            case 185 -> server(p -> p.serverLevel().setDayTime(6000));
            case 200 -> shot("8_third_person_back_day");
            case 205 -> mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
            case 225 -> shot("9_third_person_front_day");
            case 230 -> { mc.options.setCameraType(CameraType.FIRST_PERSON); }
            case 245 -> shot("10_first_person_day");
            case 250 -> mc.setScreen(new InventoryScreen(mc.player));
            case 265 -> shot("11_inventory");
            case 270 -> { mc.setScreen(null); mc.options.hideGui = true; server(p -> {
                var srv = p.getServer();
                int x = p.getBlockX(), y = p.getBlockY(), z = p.getBlockZ();
                p.teleportTo(p.serverLevel(), x + 0.5, y, z + 0.5, 0f, 0f);
                p.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                var src = srv.createCommandSourceStack().withSuppressedOutput();
                // a glass block marks the unit cube the model's 0..16 space should fill; the model is drawn on it, facing the camera
                srv.getCommands().performPrefixedCommand(src, "setblock " + x + " " + (y + 1) + " " + (z + 4) + " minecraft:glass");
                srv.getCommands().performPrefixedCommand(src, "summon item_display " + (x + 0.5) + " " + (y + 1.5) + " " + (z + 4.5)
                        + " {item:{id:\"dwquests:void_scythe\",count:1},item_display:\"none\",Rotation:[145f,0f],brightness:{sky:15,block:15}}");
            }); }
            case 300 -> shot("12_model_space");
            // 330 .. 435: the stands; before that, a shot every 4 ticks of the model over its 6 s idle loop (tendrils)
            case 405 -> server(p -> {
                var srv = p.getServer();
                var src = srv.createCommandSourceStack().withSuppressedOutput();
                int x = p.getBlockX(), y = p.getBlockY(), z = p.getBlockZ();
                srv.getCommands().performPrefixedCommand(src, "kill @e[type=item_display]");
                srv.getCommands().performPrefixedCommand(src, "setblock " + x + " " + (y + 1) + " " + (z + 4) + " minecraft:air");
                // two armor stands holding the scythe: one facing the camera, one side-on (the blade's profile)
                String stand = "{ShowArms:1b,NoGravity:1b,NoBasePlate:1b,HandItems:[{id:\"dwquests:void_scythe\",count:1},{}],Rotation:[%sf,0f]}";
                srv.getCommands().performPrefixedCommand(src, "summon armor_stand " + (x - 1.5) + " " + y + " " + (z + 5.5) + " " + String.format(stand, "180"));
                srv.getCommands().performPrefixedCommand(src, "summon armor_stand " + (x + 2.5) + " " + y + " " + (z + 5.5) + " " + String.format(stand, "90"));
                p.teleportTo(p.serverLevel(), x + 0.5, y, z + 0.5, 0f, 8f);
            });
            case 430 -> shot("13_stands_front_and_side");
            case 435 -> mc.stop();
            default -> {}
        }
    }

    static void cmd(ServerPlayer p, String c) {
        var srv = p.getServer();
        srv.getCommands().performPrefixedCommand(srv.createCommandSourceStack().withSuppressedOutput(), c);
    }

    static int mx, my, mz;

    /** -PdwShowcase=merchant: the Hollow Merchant warps in, idles, watches the player, bows, winks and warps out. */
    static void merchant(Minecraft mc) {
        if (t > 41 && t <= 87 && t % 2 == 0) shot("arrive_" + String.format("%03d", t));
        if (t >= 110 && t < 230 && (t - 110) % 3 == 0) shot("idle_" + String.format("%03d", t - 110));
        if (t >= 322 && t <= 356 && t % 2 == 0) shot("bow_" + String.format("%03d", t));
        if (t >= 440 && t <= 480 && t % 2 == 0) shot("face_" + String.format("%03d", t));
        if (t >= 506 && t <= 546 && t % 2 == 0) shot("depart_" + String.format("%03d", t));
        switch (t) {
            case 30 -> { mc.options.hideGui = true; mc.options.setCameraType(CameraType.FIRST_PERSON); server(p -> {
                p.setGameMode(GameType.CREATIVE);
                p.serverLevel().setDayTime(6000);
                p.serverLevel().setWeatherParameters(6000, 0, false, false);
                mx = p.getBlockX(); my = p.getBlockY(); mz = p.getBlockZ();
                p.teleportTo(p.serverLevel(), mx + 0.5, my, mz + 0.5, 0f, 12f);
            }); }
            case 40 -> server(p -> cmd(p, "summon dwquests:hollow_merchant " + (mx + 0.5) + " " + my + " " + (mz + 5.5)
                    + " {Rotation:[180f,0f],CustomName:'{\"text\":\"The Hollow Merchant\",\"color\":\"dark_purple\"}',CustomNameVisible:1b}"));
            case 100 -> shot("1_front_day");
            case 232 -> mc.options.hideGui = false;
            case 236 -> shot("2_nameplate");
            case 238 -> { mc.options.hideGui = true; server(p -> p.teleportTo(p.serverLevel(), mx + 4.5, my, mz + 5.5, 90f, 10f)); }
            case 270 -> shot("3_side_head_turns");
            case 272 -> server(p -> p.teleportTo(p.serverLevel(), mx + 0.5, my, mz + 9.5, 180f, 10f));
            case 300 -> shot("4_back");
            case 304 -> server(p -> p.teleportTo(p.serverLevel(), mx + 0.5, my, mz + 0.5, 0f, 12f));
            case 320 -> server(p -> p.serverLevel().getEntitiesOfClass(com.daworld.hollowvoid.merchant.HollowMerchant.class, p.getBoundingBox().inflate(12)).forEach(m -> m.bow()));
            case 360 -> server(p -> p.serverLevel().setDayTime(18000));
            case 380 -> shot("5_front_night");
            case 400 -> server(p -> p.teleportTo(p.serverLevel(), mx + 0.5, my + 0.6, mz + 3.2, 0f, -8f));
            case 430 -> shot("6_closeup_night");
            case 490 -> server(p -> { p.teleportTo(p.serverLevel(), mx + 0.5, my, mz + 0.5, 0f, 12f); p.serverLevel().setDayTime(13000); });
            case 504 -> server(p -> cmd(p, "data merge entity @e[type=dwquests:hollow_merchant,limit=1] {DwLeave:1b}"));
            case 560 -> mc.stop();
            default -> {}
        }
    }

    /** puts the mouse at a GUI position (the window isn't focused, so nothing else moves it) */
    static void mouse(Minecraft mc, double gx, double gy) {
        try {
            var w = mc.getWindow();
            var fx = mc.mouseHandler.getClass().getDeclaredField("xpos"); fx.setAccessible(true);
            var fy = mc.mouseHandler.getClass().getDeclaredField("ypos"); fy.setAccessible(true);
            fx.setDouble(mc.mouseHandler, gx * w.getScreenWidth() / w.getGuiScaledWidth());
            fy.setDouble(mc.mouseHandler, gy * w.getScreenHeight() / w.getGuiScaledHeight());
        } catch (ReflectiveOperationException e) { HollowVoid.LOG.warn("showcase: can't move the mouse", e); }
    }
    static MerchantScreen ms(Minecraft mc) { return mc.screen instanceof MerchantScreen s ? s : null; }
    static void at(Minecraft mc, int rx, int ry) { var s = ms(mc); if (s != null) mouse(mc, s.x0 + rx, s.y0 + ry); }
    static void press(Minecraft mc, int rx, int ry) { var s = ms(mc); if (s != null) s.mouseClicked(s.x0 + rx, s.y0 + ry, 0); }
    static void release(Minecraft mc) { var s = ms(mc); if (s != null) s.mouseReleased(0, 0, 0); }

    static com.daworld.hollowvoid.client.menu.DwMenuScreen dm(Minecraft mc) { return mc.screen instanceof com.daworld.hollowvoid.client.menu.DwMenuScreen s ? s : null; }
    static void mat(Minecraft mc, int rx, int ry) { var s = dm(mc); if (s != null) mouse(mc, s.x0 + rx, s.y0 + ry); }
    static void mpress(Minecraft mc, int rx, int ry) { var s = dm(mc); if (s != null) { mouse(mc, s.x0 + rx, s.y0 + ry); s.mouseClicked(s.x0 + rx, s.y0 + ry, 0); } }

    /** -PdwShowcase=menu: the Da World Menu opened, the map hovered, the pages, a trip, then the Esc menu */
    static void menu(Minecraft mc) {
        if ((t < 196 || t > 252) && mc.screen instanceof com.daworld.hollowvoid.client.menu.DwPauseScreen) mc.setScreen(null);
        if (t >= 41 && t <= 50) shot("menu_open_" + String.format("%03d", t));
        switch (t) {
            case 30 -> { mc.options.hideGui = false; mc.options.setCameraType(CameraType.FIRST_PERSON); server(p -> {
                var lvl = p.serverLevel();
                lvl.setDayTime(14000); lvl.setWeatherParameters(6000, 0, false, false);
                var d = com.daworld.hollowvoid.merchant.KubeData.server(p.getServer());
                d.putBoolean("dw_hollow_here", true); d.putInt("dw_hollow_visit", com.daworld.hollowvoid.merchant.MerchantData.today());
                var pd = com.daworld.hollowvoid.merchant.KubeData.player(p);
                pd.putInt("dw_sigils", 7); pd.putInt("dw_hollow_points", 2); pd.putBoolean("dw_mantle", true); pd.putBoolean("dw_mantle_on", true);
                pd.putLong("dw_tp_ready", 0);
            }); }
            case 40 -> server(com.daworld.hollowvoid.menu.DwMenu::open);
            case 60 -> mat(mc, 114, 61);                 // Frost Hub
            case 64 -> shot("menu_1_hover_frost");
            case 68 -> mat(mc, 51, 93);                  // the Rift gate
            case 72 -> shot("menu_2_hover_rift");
            case 76 -> mpress(mc, 236, 174);             // Rules
            case 80 -> shot("menu_3_rules");
            case 84 -> mpress(mc, 300, 174);             // News
            case 88 -> shot("menu_4_news");
            case 92 -> mpress(mc, 360, 174);             // Jobs
            case 96 -> shot("menu_5_jobs");
            case 100 -> { mpress(mc, 370, 31); mat(mc, 146, 93); }   // back to Today, hover the Mushroom Hub
            case 106 -> shot("menu_6_today");
            case 110 -> mpress(mc, 146, 93);             // travel there
            case 114 -> shot("menu_7_travelling");
            case 180 -> shot("menu_8_arrived");
            case 186 -> server(com.daworld.hollowvoid.menu.DwMenu::open);
            case 192 -> shot("menu_9_cooldown");
            case 196 -> mc.setScreen(null);
            case 200 -> mc.pauseGame(false);
            case 212 -> shot("menu_10_pause");
            case 214 -> { var s = mc.screen; if (s != null) mouse(mc, s.width / 2.0 - 60, s.height / 2.0 - 44 + 35); }
            case 220 -> shot("menu_11_pause_hover");
            case 222 -> mc.setScreen(new com.daworld.hollowvoid.client.menu.UpdatesScreen(mc.screen));
            case 232 -> shot("menu_12_updates");
            case 234 -> { var s = mc.screen; if (s != null) s.mouseScrolled(0, 0, 0, -4); }
            case 238 -> shot("menu_13_updates_scrolled");
            case 240 -> mc.setScreen(new net.minecraft.client.gui.screens.TitleScreen());
            case 252 -> shot("menu_14_title");
            case 254 -> server(com.daworld.hollowvoid.menu.DwMenu::open);
            case 264 -> shot("menu_15_menu_outdated");
            case 270 -> mc.stop();
            default -> {}
        }
    }

    /** -PdwShowcase=shop: his window, opened, hovered, an offering held, a skill point placed and a ware bought */
    static void shop(Minecraft mc) {
        if (t >= 61 && t <= 76) shot("open_" + String.format("%03d", t));
        if (t >= 80 && t < 120 && t % 4 == 0) shot("idle_" + String.format("%03d", t));
        if (t >= 160 && t <= 190) shot("suck_" + String.format("%03d", t));
        if (t >= 228 && t <= 262 && t % 3 == 0) shot("buy_" + String.format("%03d", t));
        switch (t) {
            case 30 -> { mc.options.hideGui = false; mc.options.setCameraType(CameraType.FIRST_PERSON); server(p -> {
                var lvl = p.serverLevel();
                lvl.setDayTime(6000); lvl.setWeatherParameters(6000, 0, false, false);
                mx = p.getBlockX(); my = p.getBlockY(); mz = p.getBlockZ();
                p.teleportTo(lvl, mx + 0.5, my, mz + 0.5, 0f, 10f);
                com.daworld.hollowvoid.merchant.MerchantData.testRequest = new com.daworld.hollowvoid.merchant.MerchantData.Request(0,
                        new com.daworld.hollowvoid.merchant.MerchantData.Req(8, "minecraft:diamond", "Diamond"));
                var d = com.daworld.hollowvoid.merchant.KubeData.server(p.getServer());
                d.putBoolean("dw_hollow_here", true); d.putInt("dw_hollow_visit", com.daworld.hollowvoid.merchant.MerchantData.today());
                var pd = com.daworld.hollowvoid.merchant.KubeData.player(p);
                pd.putInt("dw_sigils", 7); pd.putInt("dw_hollow_done", 0); pd.putInt("dw_hollow_points", 0);
                p.getInventory().clearContent();
                p.getInventory().add(new ItemStack(net.minecraft.world.item.Items.DIAMOND, 12));
                com.daworld.hollowvoid.merchant.MerchantVisits.place(lvl, new net.minecraft.core.BlockPos(mx, my, mz + 3), 180f);
            }); }
            case 60 -> server(p -> com.daworld.hollowvoid.merchant.MerchantShop.talk(p, com.daworld.hollowvoid.merchant.MerchantVisits.merchant(p.getServer())));
            case 122 -> at(mc, 280, 33 + (com.daworld.hollowvoid.merchant.MerchantData.SHOP.size() - 1) * 18 + 8);                 // hover the Void Mantle
            case 130 -> shot("1_hover_mantle");
            case 134 -> at(mc, 156, 70);                              // hover his request
            case 138 -> shot("2_hover_request");
            case 140 -> at(mc, 156, 181);                             // onto Offer, and hold it
            case 142 -> press(mc, 156, 181);
            case 148 -> shot("3_holding_offer");
            case 156 -> shot("4_holding_offer_b");
            case 170 -> release(mc);
            case 196 -> at(mc, 60, 100);                              // the skill tree picker: hover Combat
            case 200 -> shot("5_tree_picker");
            case 204 -> press(mc, 60, 100);
            case 206 -> release(mc);
            case 214 -> shot("6_after_tree");
            case 224 -> at(mc, 260, 33 + 8);                          // hold the Veil of the Hollow to buy it
            case 226 -> press(mc, 260, 33 + 8);
            case 250 -> release(mc);
            case 266 -> { at(mc, 260, 33 + (com.daworld.hollowvoid.merchant.MerchantData.SHOP.size() - 1) * 18 + 8); press(mc, 260, 33 + (com.daworld.hollowvoid.merchant.MerchantData.SHOP.size() - 1) * 18 + 8); }   // the Mantle: too dear
            case 268 -> shot("7_cant_afford");
            case 270 -> release(mc);
            case 290 -> shot("8_end");
            case 300 -> mc.stop();
            default -> {}
        }
    }
}
