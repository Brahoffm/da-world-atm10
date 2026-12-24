package com.daworld.startouched.client;

import com.daworld.startouched.*;
import com.daworld.startouched.forge.*;
import com.daworld.startouched.oru.*;
import com.daworld.startouched.power.*;
import com.daworld.startouched.ship.*;
import net.minecraft.client.Minecraft;
import net.minecraft.core.*;
import net.minecraft.server.level.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.Rotation;

import java.util.List;

import static com.daworld.startouched.client.DevTour.*;

/** the ship from outside and inside, the forge at work, the keeper, and what the weapons look like */
final class Tour {
    private static BlockPos mid, forge;
    private static ItemStack w(Item i, Power... all) { ItemStack s = new ItemStack(i); for (Power p : all) s = Touch.add(s, p); return s; }
    private static ItemStack five(Item i, Power p) { return w(i, p, p, p, p, p); }
    private static void look(double x, double y, double z, double tx, double ty, double tz) { double dx = tx - x, dy = ty - y - 1.62, dz = tz - z; float yaw = (float) Math.toDegrees(Math.atan2(-dx, dz)), pitch = (float) -Math.toDegrees(Math.atan2(dy, Math.hypot(dx, dz))); server(p -> view(p, mid.getX() + .5 + x, mid.getY() + y, mid.getZ() + .5 + z, yaw, pitch)); }
    private static Keeper keeper(ServerLevel l) { return l.getEntitiesOfClass(Keeper.class, new net.minecraft.world.phys.AABB(forge).inflate(20)).stream().findFirst().orElse(null); }
    static void plan(Minecraft mc) {
        at(40, () -> server(p -> {
            ServerLevel l = p.serverLevel(); for (var r : List.of(GameRules.RULE_DAYLIGHT, GameRules.RULE_DOMOBSPAWNING)) l.getGameRules().getRule(r).set(false, l.getServer()); l.setDayTime(18000); l.setWeatherParameters(99999, 0, false, false); mid = new BlockPos(p.blockPosition().getX() & ~15 | 8, 170, p.blockPosition().getZ() & ~15 | 8); forge = mid.offset(ShipPlan.FORGE); ShipPiece.place(l, mid, Rotation.NONE, true); view(p, mid.getX(), mid.getY() + 5, mid.getZ() + 95, 180, 0);
        }));
        at(20, () -> { mc.options.hideGui = true; mc.options.fov().set(70); mc.options.renderDistance().set(16); }); at(300, () -> shot("ship")); at(1, () -> look(70, 30, 70, 0, 0, 0)); at(80, () -> shot("ship_side")); at(1, () -> look(0, 2, 40, 0, -4, 0)); at(60, () -> shot("way_in")); at(1, () -> look(0, -7, 12, 0, -4, 0)); at(80, () -> shot("room")); at(1, () -> look(1, -7, 12, 4, -4.4, 8)); at(60, () -> shot("oru")); at(1, () -> look(3, -7, 13, 4, -4.4, 8)); at(40, () -> shot("oru_front")); for (int k = 0; k < 4; k++) { int n = k; at(25, () -> shot("oru_still_" + n)); } at(1, () -> look(-34, -30, 46, 0, 4, 0)); at(80, () -> shot("ship_below")); at(1, () -> look(24, 14, 34, 4, 6, 6)); at(60, () -> shot("hull_near"));
        // the forge at work
        at(1, () -> { look(0, -7, 9, 0, -3, 0); server(p -> { ForgeBE f = Aboard.forge(p.level(), forge); if (f == null) { log("step failed: no forge"); return; } f.begin(p, five(Items.NETHERITE_SWORD, Power.COPPER), Power.COPPER); }); }); for (int k = 0; k < 5; k++) { int n = k; at(20, () -> shot("work_" + n)); }
        at(40, () -> { mc.options.hideGui = false; server(p -> { ForgeBE f = Aboard.forge(p.level(), forge); f.energy.set(41_000_000); p.openMenu(new net.minecraft.world.SimpleMenuProvider((id, inv, q) -> new ForgeMenu(id, inv, f), Reg.FORGE.get().getName()), forge); }); }); at(20, () -> { window("forge"); shot("forge_empty"); server(p -> { ForgeMenu m = (ForgeMenu) p.containerMenu; m.in.setItem(0, w(Items.NETHERITE_SWORD, Power.DIAMOND, Power.COPPER)); m.in.setItem(1, new ItemStack(Power.Sort.LIGHT.item(3))); m.choose(Power.DIAMOND); }); }); at(20, () -> shot("forge_filled")); at(1, () -> mouse(cx() - 120 + 184, cy() - 119 + 57)); at(10, () -> shot("forge_preview")); at(1, () -> mc.player.closeContainer());
        // talking
        at(10, () -> server(p -> { Keeper k = keeper(p.serverLevel()); if (k == null) log("step failed: no keeper"); else Talk.open(p, k); })); at(140, () -> { window("talk"); shot("talk_first"); mc.setScreen(null); server(p -> { Story s = Story.of(p); s.touched(p, Touch.of(w(Items.IRON_SWORD, Power.TIN))); Talk.open(p, keeper(p.serverLevel())); }); }); at(140, () -> { shot("talk_thanks"); mc.setScreen(null); server(p -> { Story.of(p).step = Story.AWAKEN; p.setItemInHand(InteractionHand.MAIN_HAND, five(Items.NETHERITE_SWORD, Power.LAPIS)); p.getInventory().setItem(9, new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.parse("starwrought:black_hole_singularity")))); Talk.open(p, keeper(p.serverLevel())); }); }); at(140, () -> shot("talk_awaken"));
        at(1, () -> { mc.setScreen(null); mc.options.hideGui = true; look(2, -7, 13, 4, -4, 8); server(p -> { if (!Talk.awaken(p, keeper(p.serverLevel()))) log("step failed: no rite {}", Talk.rite(p, keeper(p.serverLevel()))); }); }); for (int k = 0; k < 4; k++) { int n = k; at(30, () -> shot("rite_" + n)); }
        // every look, held, and in a window with its tooltip
        at(30, () -> { mc.options.hideGui = false; mc.gui.getChat().clearMessages(true); look(0, -7, 9, 0, -5, 0); }); for (Power q : Power.values()) { at(1, () -> hold(five(Items.NETHERITE_SWORD, q))); at(12, () -> shot("held_" + q.getSerializedName())); } at(1, () -> hold(Touch.awaken(five(Items.NETHERITE_SWORD, Power.DIAMOND)))); at(12, () -> shot("held_awakened"));
        at(1, () -> { mc.options.hideGui = false; server(p -> { p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL); int n = 9; for (Power q : Power.values()) p.getInventory().setItem(n++, five(n % 2 == 0 ? Items.DIAMOND_SWORD : Items.BOW, q)); p.getInventory().setItem(29, w(Items.IRON_SWORD, Power.COPPER)); p.getInventory().setItem(30, w(Items.DIAMOND_AXE, Power.COPPER, Power.EMERALD, Power.COPPER)); p.getInventory().setItem(31, Touch.awaken(w(Items.NETHERITE_SWORD, Power.DIAMOND, Power.DIAMOND, Power.COPPER, Power.LAPIS, Power.STARDUST))); p.getInventory().setItem(32, new ItemStack(Power.OSMIUM.singularity())); p.getInventory().setItem(33, new ItemStack(Reg.COMPASS.get())); }); });
        at(20, () -> mc.setScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(mc.player))); int[] slots = {29, 30, 31, 32, 9, 11, 15, 22}; for (int s : slots) { at(2, () -> mouse(cx() - 88 + 8 + s % 9 * 18 + 8, cy() - 83 + 84 + (s / 9 - 1) * 18 + 8)); at(8, () -> shot("tip_" + s)); } at(1, () -> mc.setScreen(null));
        // the black hole of an awakened weapon
        at(1, () -> { mc.options.hideGui = true; look(0, -7, 12, 0, -5, -2); server(p -> { p.setGameMode(net.minecraft.world.level.GameType.CREATIVE); for (int k = 0; k < 4; k++) { var z = EntityType.HUSK.create(p.serverLevel()); z.moveTo(mid.getX() - 4 + k * 3, mid.getY() - 7, mid.getZ() + 5, 0, 0); p.serverLevel().addFreshEntity(z); } }); }); at(20, () -> server(p -> { ItemStack s = Touch.awaken(five(Items.NETHERITE_SWORD, Power.REDSTONE)); p.setItemInHand(InteractionHand.MAIN_HAND, s); Strikes.horizon(p, Touch.of(s)); })); at(40, () -> shot("horizon")); at(50, () -> shot("horizon_end"));
        at(20, () -> { log("DONE"); mc.stop(); });
    }
}
