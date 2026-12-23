package com.daworld.starhold.client;

import com.daworld.starhold.belt.BeltBE;
import com.daworld.starhold.line.Head;
import com.daworld.starhold.silo.*;
import com.daworld.starhold.test.ServerCheck;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.*;
import net.minecraft.client.multiplayer.*;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.core.BlockPos;

import static com.daworld.starhold.client.DevTour.*;

/** Development only, with -Dstarhold.join=first|again|watch: a player on a real server, who does everything over the wire. ServerCheck is the other end. */
final class JoinTour {
    static final String MODE = System.getProperty("starhold.join"); private static int air;
    private static void cmd(String s) { Minecraft.getInstance().player.connection.sendCommand("shtest " + s); }
    private static void slot(int k) { Minecraft.getInstance().player.getInventory().selected = k; }
    /** stands somewhere and does something there once the client looks that way too */
    private static void go(double x, double z, float yaw, float pitch, Runnable then) { at(2, () -> cmd("at " + x + " -60 " + z + " " + yaw + " " + pitch)); at(15, then); }
    private static void press(int id) { var mc = Minecraft.getInstance(); window("menu"); mc.gameMode.handleInventoryButtonClick(mc.player.containerMenu.containerId, id); }
    private static void close() { Minecraft.getInstance().player.closeContainer(); }
    /** what this player's game knows of the silo, without asking the server */
    private static void see(String when) {
        var l = Minecraft.getInstance().level; if (!(l.getBlockEntity(ServerCheck.SILO) instanceof SiloBE b)) { log("SEES {}: no silo, but {}", when, l.getBlockState(ServerCheck.SILO)); return; } int right = 0; for (int c : b.kind.cells) { var s = l.getBlockState(b.where(c)); if (s.getBlock() instanceof SiloBlock.Shell && s.getShape(l, b.where(c)) == b.kind.shape(c, b.facing())) right++; }
        log("SEES {}: {} {} {} mB, locked {}, blocks {}/{}, with the right shape {}, parts given {}", when, b.kind, b.phase, b.tank.getFluidAmount(), !b.tank.lock().isEmpty(), java.util.Arrays.stream(b.kind.cells).filter(c -> l.getBlockState(b.where(c)).getBlock() instanceof SiloBlock.Shell).count(), b.kind.cells.length, right, java.util.Arrays.toString(b.given));
    }
    private static void watch(int ticks) { at(1, () -> air = 0); for (int k = 0; k < ticks / 4; k++) at(4, () -> air = Math.max(air, Glides.count())); at(1, () -> log("SEES shuttles in the air at once {}, flown in all {}", air, Glides.flown)); }
    static void plan(Minecraft mc) {
        at(60, () -> { mc.options.fov().set(70); log("joined as {}, server {}", mc.player.getGameProfile().getName(), mc.getCurrentServer() == null ? "?" : mc.getCurrentServer().ip); });
        switch (MODE) { case "first" -> first(mc); case "again" -> again(mc); default -> watcher(mc); }
        at(20, () -> { log("DONE"); mc.stop(); });
    }
    private static void first(Minecraft mc) {
        at(1, () -> cmd("setup")); at(40, () -> slot(0)); go(.5, 6.5, 180, 45, DevTour::click); at(15, () -> { log("SEES placed: {}", mc.level.getBlockState(ServerCheck.SILO)); slot(8); }); go(.5, 6.5, 180, 25, DevTour::click); at(15, () -> { shot("join_plan"); press(SiloMenu.LOAD); }); at(15, () -> { see("parts handed over"); close(); });
        go(16, 18, 142, 0, () -> { }); at(60, () -> { see("going up"); shot("join_rise"); }); at(200, () -> { see("built"); shot("join_built"); cmd("state built"); });
        at(1, () -> cmd("drum")); at(5, () -> slot(0)); go(3.5, 6.2, 180, 50, DevTour::click); at(20, () -> { see("a drum poured in"); cmd("state poured"); });
        at(1, () -> cmd("docks")); at(5, () -> slot(0)); go(15.5, 4.5, 180, 28.4f, DevTour::click); go(22.5, 4.5, 180, 28.4f, DevTour::click); at(10, () -> slot(1)); go(22.5, 4.5, 180, 25, DevTour::click); go(15.5, 4.5, 180, 25, DevTour::click); at(10, () -> slot(8)); go(15.5, 4.5, 180, 25, DevTour::click); at(15, () -> { shot("join_dock"); press(Head.Mode.TAKE.ordinal()); }); at(5, JoinTour::close);
        go(19, 8, 180, 15, () -> { }); at(30, () -> shot("join_flight")); watch(100); at(1, () -> cmd("state docks"));
        at(1, () -> cmd("belts")); at(5, () -> slot(2)); go(17.5, 10.5, 180, 38, DevTour::click); at(10, () -> cmd("cargo")); at(25, () -> { int n = 0; for (int k = 0; k < 6; k++) if (mc.level.getBlockEntity(ServerCheck.BELT.east(k)) instanceof BeltBE b) n += b.load.stream().mapToInt(c -> c.stack.getCount()).sum(); log("SEES on the belts: {} diamonds, third belt {}", n, mc.level.getBlockState(ServerCheck.BELT.east(2)).getBlock()); shot("join_belt"); }); at(120, () -> cmd("state belts"));
        // leaves and comes back
        at(10, () -> { var s = mc.getCurrentServer(); log("leaves"); mc.level.disconnect(); mc.disconnect(new TitleScreen()); ConnectScreen.startConnecting(new TitleScreen(), mc, ServerAddress.parseString(s.ip), s, false, null); });
        at(100, () -> { see("back again"); cmd("state back"); }); go(16, 18, 142, 0, () -> { }); at(30, () -> shot("join_back"));
    }
    /** the server was restarted since, and another player is there */
    private static void again(Minecraft mc) {
        at(1, () -> { see("after the restart"); cmd("state restarted"); }); until(() -> mc.level.players().size() > 1, "the other player"); at(20, () -> cmd("refill")); go(19, 12, 180, 10, () -> { }); watch(80); at(1, () -> cmd("state refilled"));
        until(() -> mc.level.getBlockEntity(ServerCheck.SILO) instanceof SiloBE b && !b.tank.lock().isEmpty(), "the other one to lock it"); at(5, () -> see("locked by the other player"));
        at(60, () -> slot(8)); go(.5, 6.5, 180, 25, DevTour::click); at(15, () -> press(SiloMenu.FOLD)); at(5, JoinTour::close); go(16, 18, 142, 0, () -> { }); at(220, () -> { see("taken down"); cmd("state down"); }); at(60, () -> { });
    }
    private static void watcher(Minecraft mc) {
        go(3, 14, 180, 5, () -> { }); until(() -> mc.level.players().size() > 1, "the first player"); at(1, () -> see("on arrival")); watch(120); at(1, () -> shot("join_two")); at(1, () -> slot(8)); go(2.5, 6.5, 151, 20, DevTour::click); at(15, () -> press(SiloMenu.LOCK)); at(10, () -> { see("locked it"); close(); }); go(16, 18, 142, 0, () -> { });
        until(() -> mc.level.getBlockEntity(ServerCheck.SILO) instanceof SiloBE b && b.phase == SiloBE.Phase.FOLDING, "it to come down"); at(40, () -> { see("coming down"); shot("join_fold"); }); at(220, () -> { see("down"); });
    }
}
