package com.daworld.starhold.client;

import com.daworld.starhold.*;
import com.daworld.starhold.belt.*;
import com.daworld.starhold.line.*;
import com.daworld.starhold.store.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.*;
import net.minecraft.core.*;
import net.minecraft.core.registries.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.*;
import net.minecraft.world.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.*;
import java.util.function.Consumer;

/** Development only, -PdwShowcase=tour: builds everything in a flat world, uses it as a player would, takes pictures and quits. */
public final class DevTour {
    private static final org.slf4j.Logger LOG = com.mojang.logging.LogUtils.getLogger();
    private record Step(int after, Runnable job) { }
    private static final Deque<Step> STEPS = new ArrayDeque<>(); private static int wait, since; private static boolean made, planned; private static volatile boolean busy; static BlockPos o = BlockPos.ZERO;
    static void init() {
        if (!Boolean.getBoolean("starhold.showcase") && JoinTour.MODE == null) return;
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post e) -> {
            Minecraft mc = Minecraft.getInstance(); if (mc.player == null || mc.level == null) { world(mc); return; }
            mc.options.pauseOnLostFocus = false; mc.getTutorial().setStep(net.minecraft.client.tutorial.TutorialSteps.NONE); mc.getToasts().clear(); if (mc.screen instanceof PauseScreen) mc.setScreen(null);
            if (!planned) { planned = true; if (JoinTour.MODE != null) JoinTour.plan(mc); else Tour.plan(mc); } if (busy) return;
            Step s = STEPS.peek(); if (s != null && ++since >= s.after) { STEPS.poll(); since = 0; try { s.job.run(); } catch (Exception x) { LOG.error("TOUR step failed", x); } }
        });
    }
    private static void world(Minecraft mc) {
        if (JoinTour.MODE != null || made || mc.getOverlay() != null || mc.screen == null || ++wait < 60) return; made = true; mc.options.onboardAccessibility = false;
        mc.createWorldOpenFlows().createFreshLevel("showcase", new LevelSettings("showcase", GameType.CREATIVE, false, Difficulty.PEACEFUL, true, new GameRules(), WorldDataConfiguration.DEFAULT), new WorldOptions(20261223L, false, false), r -> r.registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(WorldPresets.FLAT).value().createWorldDimensions(), new TitleScreen());
    }
    static void at(int after, Runnable r) { STEPS.add(new Step(after, r)); }
    /** goes on when it is so, or after a minute */
    static void until(java.util.function.BooleanSupplier so, String what) { int[] n = {0}; Runnable[] r = {null}; r[0] = () -> { if (so.getAsBoolean()) return; if (++n[0] > 600) { log("step failed: waited in vain for {}", what); return; } STEPS.addFirst(new Step(2, r[0])); }; at(2, r[0]); }
    static void log(String s, Object... a) { LOG.info("TOUR " + s, a); }
    static void server(Consumer<ServerPlayer> job) {
        Minecraft mc = Minecraft.getInstance(); var srv = mc.getSingleplayerServer(); busy = true;
        srv.execute(() -> { try { job.accept(srv.getPlayerList().getPlayer(mc.player.getUUID())); } catch (Exception x) { LOG.error("TOUR server step failed", x); } finally { busy = false; } });
    }
    static void shot(String n) { Minecraft mc = Minecraft.getInstance(); Screenshot.grab(mc.gameDirectory, "sh_" + n + ".png", mc.getMainRenderTarget(), m -> { }); log("shot {}", n); }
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

}
