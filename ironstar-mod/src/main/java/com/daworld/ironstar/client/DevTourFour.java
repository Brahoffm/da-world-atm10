package com.daworld.ironstar.client;

import com.daworld.ironstar.Reg;
import com.daworld.ironstar.Reg3;
import com.daworld.ironstar.Reg4;
import com.daworld.ironstar.block.LampBlock;
import com.daworld.ironstar.item.RodItem;
import com.daworld.ironstar.machine.*;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import com.daworld.ironstar.block.HeatBlock;
import static com.daworld.ironstar.client.DevTour.*;
import static com.daworld.ironstar.client.DevTourThree.is;
import static com.daworld.ironstar.client.DevTourTwo.*;

/** Development only, -PdwShowcase=tour4: the reactors, the other works of stage 4, the suits, tools and blocks, on a flat world. */
final class DevTourFour {
    static final java.util.Map<Works, BlockPos> AT = new java.util.EnumMap<>(Works.class);
    static { Works[] w = {Works.ROD_ASSEMBLER, Works.DUSK_BEACON, Works.LAUNCH_GATE, Works.CLASH_GENERATOR, Works.COLD_REACTOR, Works.LARGE_REACTOR, Works.GRAND_REACTOR}; int[] x = {-26, -20, -12, -2, 8, 18, 30}; for (int k = 0; k < 7; k++) AT.put(w[k], new BlockPos(x[k], 0, 8)); }
    static final String[] SMALL = {"gloam_battery", "cold_locker", "gloam_lamp", "reactor_controller"};
    static <T extends WorksBE> T works(ServerPlayer p, Works w) { return be(p, AT.get(w)); }
    static void front(ServerPlayer p, Works w) { BlockPos a = AT.get(w); view(p, o.getX() + a.getX() + .5, o.getY(), o.getZ() + a.getZ() - 2, 0, 35); }
    static void look(Works w) { BlockPos a = AT.get(w); double far = w.wide + 2.5; stand(a.getX() + .5 - w.wide * .75, w.tall * .8 + .5, a.getZ() - far * .8, -34, w.tall > 6 ? 16 : 18); }
    static void suit(ServerPlayer p, String k) { EquipmentSlot[] s = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}; String[] n = {"hood", "jacket", "trousers", "boots"}; for (int i = 0; i < 4; i++) p.setItemSlot(s[i], k == null ? ItemStack.EMPTY : is(k + "_" + n[i], 1)); }

    static void plan(Minecraft mc) {
        at(20, () -> { mc.getWindow().setWindowed(1600, 900); mc.options.guiScale().set(3); mc.options.fov().set(70); mc.options.renderDistance().set(8); mc.options.hideGui = false; mc.resizeDisplay(); });
        at(20, () -> server(DevTourFour::build)); at(60, () -> { stand(.5, 0, .5, 0, 10); hold(ItemStack.EMPTY); });
        // ---- a reactor through its window, as a player does
        at(10, () -> server(p -> { p.setGameMode(GameType.SURVIVAL); p.getInventory().clearContent(); for (ItemStack s : Works.COLD_REACTOR.parts()) for (int n = s.getCount(); n > 0; n -= s.getMaxStackSize()) p.getInventory().add(s.copyWithCount(Math.min(s.getMaxStackSize(), n))); front(p, Works.COLD_REACTOR); p.getInventory().selected = 8; mc.player.getInventory().selected = 8; }));
        at(15, () -> click()); at(12, () -> { window("reactor plans"); PlanScreen.pick(Works.GRAND_REACTOR.ordinal()); }); at(30, () -> { shot("100_plan_grand"); PlanScreen.pick(Works.COLD_REACTOR.ordinal()); }); at(20, () -> { shot("101_plan_cold"); press(cx() - 165 + 234 + 44, cy() - 98 + 178); });
        at(80, () -> { log("after building: {}", carried(mc)); server(p -> { p.setGameMode(GameType.CREATIVE); front(p, Works.ROD_ASSEMBLER); }); }); at(15, () -> click()); at(20, () -> { window("works plans"); PlanScreen.pick(Works.LAUNCH_GATE.ordinal()); }); at(25, () -> { shot("102_plan_gate"); mc.player.closeContainer(); server(p -> { for (Works w : AT.keySet()) if (w != Works.COLD_REACTOR) log("{} goes up: {}", w, WorksBE.build(p, o.offset(AT.get(w)), w)); }); });
        at(140, () -> { server(DevTourFour::feed); mc.options.hideGui = true; stand(4, 15, -24, 0, 20); }); at(120, () -> { shot("103_row"); stand(-19, 9, -9, 0, 14); }); at(20, () -> shot("104_row_left"));
        for (Works w : AT.keySet()) { at(5, () -> look(w)); at(20, () -> shot("105_" + w.id())); }
        at(5, () -> server(p -> { mc.options.hideGui = false; for (Works w : AT.keySet()) { WorksBE b = works(p, w); log("{}: ready {}, {}, {} FE, makes {}, {} full", w, b.ready(), b.status(), b.cell.getEnergyStored(), b.makes(), b.fill()); } }));
        for (Works w : AT.keySet()) { at(5, () -> server(p -> front(p, w))); at(12, () -> click()); at(25, () -> { window(w.id()); if (w == Works.GRAND_REACTOR) mouse(cx() - 146 + 62 + 27, cy() - 119 + 21 + 27); }); at(6, () -> { shot("106_window_" + w.id()); if (w == Works.LAUNCH_GATE) press(cx(), cy() - 101 + 67); }); at(12, () -> { if (w == Works.LAUNCH_GATE) shot("107_window_gate_open"); mc.player.closeContainer(); }); }
        // ---- the open gate, and through it
        at(5, () -> { mc.options.hideGui = true; look(Works.LAUNCH_GATE); }); at(25, () -> { shot("108_gate_open"); mc.options.hideGui = false; server(p -> { p.setGameMode(GameType.SURVIVAL); BlockPos a = AT.get(Works.LAUNCH_GATE); view(p, o.getX() + a.getX() + 2.5, o.getY() + 1.1, o.getZ() + a.getZ() + 1.4, 0, 0); }); }); at(10, () -> { shot("109_in_the_gate"); }); at(60, () -> { log("through the gate: {}", mc.level.dimension().location()); shot("110_arrived"); server(p -> { if (com.daworld.ironstar.world.Belt.here(p.level())) com.daworld.ironstar.world.Belt.home(p); }); }); at(60, () -> { log("home again: {}, z {} from the gate at {}", mc.level.dimension().location(), mc.player.getZ() - o.getZ(), AT.get(Works.LAUNCH_GATE).getZ()); server(p -> p.setGameMode(GameType.CREATIVE)); });
        // ---- frozen, and thawed
        at(5, () -> server(p -> { for (Works w : new Works[]{Works.COLD_REACTOR, Works.GRAND_REACTOR}) { ReactorBE b = works(p, w); b.chill(999.99f); b.warm.setFluid(net.neoforged.neoforge.fluids.FluidStack.EMPTY); } mc.options.hideGui = true; })); at(20, () -> look(Works.GRAND_REACTOR)); at(20, () -> { shot("110_grand_frozen"); look(Works.COLD_REACTOR); }); at(20, () -> { shot("111_cold_frozen"); mc.options.hideGui = false; server(p -> front(p, Works.COLD_REACTOR)); }); at(12, () -> click()); at(25, () -> { window("frozen reactor"); shot("112_window_frozen"); mc.player.closeContainer(); hold(is("thermal_lance", 1)); }); at(12, () -> click()); at(12, () -> server(p -> { ReactorBE b = works(p, Works.COLD_REACTOR); log("after the lance: frozen {}, cold {}", b.iced(), b.chill()); }));
        // ---- small blocks, the locker, darkness
        at(5, () -> { hold(ItemStack.EMPTY); mc.options.hideGui = true; stand(43.5, 1.8, 1.5, 0, 24); }); at(30, () -> shot("113_small")); at(5, () -> { mc.options.hideGui = false; stand(42.5, 0, 4.2, 0, 38); }); at(12, () -> click()); at(20, () -> { window("cold locker"); shot("114_window_locker"); mc.player.closeContainer(); mc.options.hideGui = true; stand(46, 2, -14, 180, 12); }); at(30, () -> { shot("115_blocks"); server(p -> set(p.serverLevel(), new BlockPos(46, 0, -16), bl("gloam_lamp"))); }); at(30, () -> { shot("116_dark_lamp"); server(p -> set(p.serverLevel(), new BlockPos(46, 0, -16), bl("gloam_lamp").setValue(LampBlock.MODE, LampBlock.Mode.LIGHT))); });
        at(20, () -> { stand(28, 3.5, -8, 180, 32); }); at(30, () -> { shot("117_liquids"); server(p -> p.serverLevel().setDayTime(18000)); }); at(40, () -> { shot("118_liquids_night"); stand(46, 2, -14, 180, 12); }); at(30, () -> { shot("119_blocks_night"); stand(4, 15, -24, 0, 20); }); at(40, () -> { shot("120_row_night"); look(Works.LARGE_REACTOR); }); at(25, () -> { shot("121_large_night"); });
        // ---- what the player wears
        at(5, () -> { server(p -> { suit(p, "sealed"); view(p, o.getX() + .5, o.getY() + .1, o.getZ() - 6.5, 200, 5); }); mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT); hold(is("radiation_meter", 1)); }); at(25, () -> { server(p -> p.serverLevel().setDayTime(5000)); }); at(30, () -> { shot("122_sealed"); server(p -> suit(p, "ember")); hold(is("shadesteel_sword", 1)); }); at(20, () -> { shot("123_ember"); server(p -> { suit(p, null); p.setItemSlot(EquipmentSlot.HEAD, is("night_goggles", 1)); }); }); at(20, () -> { shot("124_goggles"); mc.options.setCameraType(CameraType.FIRST_PERSON); });
        // ---- in lava with the Ember Suit, in Duskwater with and without goggles
        at(5, () -> server(p -> { suit(p, "ember"); p.setGameMode(GameType.SURVIVAL); view(p, o.getX() + 24.5, o.getY() + .1, o.getZ() - 14.5, 180, 0); })); at(40, () -> { shot("125_in_coremelt"); log("health in Coremelt: {}", mc.player.getHealth()); server(p -> { p.setGameMode(GameType.CREATIVE); suit(p, null); hold(ItemStack.EMPTY); }); });
        // ---- the Melt Lance in a hill
        at(5, () -> { server(p -> { view(p, o.getX() - 19.5, o.getY(), o.getZ() - 10.5, 180, 0); ItemStack s = is("melt_lance", 1); s.getCapability(net.neoforged.neoforge.capabilities.Capabilities.FluidHandler.ITEM).fill(new net.neoforged.neoforge.fluids.FluidStack(Reg3.COREMELT.still().get(), 4000), net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE); p.getInventory().setItem(0, s); p.getInventory().selected = 0; }); mc.player.getInventory().selected = 0; }); at(20, () -> { shot("126_melt_before"); click(); }); at(14, () -> shot("127_melt_after"));
        for (String s : new String[]{"dusk_rod", "duskwater_bucket", "shadesteel_ingot", "twinstone"}) { at(5, () -> page(is(s, 1), true)); at(25, () -> { shot("128_jei_" + s); mc.setScreen(null); }); } at(5, () -> page(is("reactor_controller", 1), true)); at(25, () -> { shot("129_jei_controller"); mc.setScreen(null); });
        at(40, () -> { log("average server tick {} ms", mc.getSingleplayerServer().getAverageTickTimeNanos() / 1e6); if (!PACK) { log("DONE"); mc.stop(); } });
    }
    static void rods(ReactorBE b, String plan) { String c = "SDTWCA"; for (int k = 0; k < b.rods.getSlots(); k++) { int i = c.indexOf(plan.charAt(k % plan.length())); b.rods.setStackInSlot(k, i < 0 ? ItemStack.EMPTY : new ItemStack(Reg4.RODS.get(RodItem.Kind.values()[i]).get())); } }
    static void feed(ServerPlayer p) {
        PlantBE a = works(p, Works.ROD_ASSEMBLER); a.cell.set(a.cell.getMaxEnergyStored()); a.items.setStackInSlot(0, is("rod_shell", 32)); a.items.setStackInSlot(1, is("duskium", 40)); a.items.setStackInSlot(2, is("pitch_uranium", 32)); pour(a.tanks[0], Reg3.HEAVY_TAR.still().get(), 8000); a.ups.setStackInSlot(0, is("overclock_upgrade", 1)); pour(a.chill, Reg4.DUSKWATER.still().get(), 3500);
        BeaconBE b = works(p, Works.DUSK_BEACON); b.cell.set(1_000_000); GateBE g = works(p, Works.LAUNCH_GATE); g.cell.set(GateBE.POWER); pour(g.tank, Reg3.BOOSTED.still().get(), 64000); ClashBE c = works(p, Works.CLASH_GENERATOR); pour(c.hot, Reg3.COREMELT.still().get(), 32000); pour(c.cold, Reg4.DUSKWATER.still().get(), 32000);
        ReactorBE r = works(p, Works.COLD_REACTOR); rods(r, "DDDDWDDDD"); r.chill(720); pour(r.warm, Reg.TARFIRE.still().get(), 20000); r = works(p, Works.LARGE_REACTOR); rods(r, "DDDDDDWDWDDDTDDDWDWDDDDDD"); r.chill(600); pour(r.warm, Reg3.LIFT_GAS.still().get(), 26000); r = works(p, Works.GRAND_REACTOR); rods(r, "DDDTDDDDWDDDWDCDDDDDCTDDADDTCDDDDDCDWDDDWDDDDTDDS"); r.chill(740); pour(r.warm, Reg3.COREMELT.still().get(), 28000); pour(r.cold, Reg4.DUSKWATER.still().get(), 9000);
        ((BatteryBE) be(p, new BlockPos(40, 0, 6))).set(260_000_000); LockerBE k = be(p, new BlockPos(42, 0, 6)); net.minecraft.world.item.Item[] food = {Items.BREAD, Items.APPLE, Items.COOKED_BEEF, Items.CARROT, Items.COOKED_COD, Items.SWEET_BERRIES}; for (int i = 0; i < 18; i++) k.items.setItem(i, new ItemStack(food[i % 6], 10 + i)); k.items.setItem(20, is("duskium", 30));
    }
    static void build(ServerPlayer p) {
        ServerLevel l = p.serverLevel(); l.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(false, p.server); l.getGameRules().getRule(GameRules.RULE_WEATHER_CYCLE).set(false, p.server); l.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false, p.server); l.setDayTime(5000);
        ChunkPos c = new ChunkPos(-60, 54); o = c.getMiddleBlockPosition(PACK ? 240 : 120); for (int x = -4; x <= 5; x++) for (int z = -3; z <= 3; z++) l.getChunk(c.x + x, c.z + z);
        for (BlockPos q : BlockPos.betweenClosed(o.offset(-34, -1, -26), o.offset(56, -1, 22))) l.setBlock(q, (q.getX() + q.getZ() & 7) == 0 ? bl("polished_husk_brick") : bl("husk_concrete"), 2);
        for (Works w : AT.keySet()) set(l, AT.get(w), facing(bl(w.reactor() ? "reactor_controller" : "works_controller"), Direction.NORTH)); for (int k = 0; k < SMALL.length; k++) { BlockState s = bl(SMALL[k]); set(l, new BlockPos(40 + k * 2, 0, 6), s.hasProperty(HeatBlock.FACING) ? s.setValue(HeatBlock.FACING, Direction.NORTH) : s.hasProperty(LampBlock.MODE) ? s.setValue(LampBlock.MODE, LampBlock.Mode.OFF) : s); } for (int x = 40; x < 47; x++) set(l, new BlockPos(x, 0, 9), bl("nightcopper_cable")); set(l, new BlockPos(43, 1, 9), bl("nightcopper_cable")); set(l, new BlockPos(43, 2, 9), bl("nightcopper_cable"));
        String[] show = {"nightcopper", "nightsteel", "shadesteel"}, form = {"block", "panel", "tile", "lamp", "grate", "beam"}; for (int k = 0; k < 3; k++) for (int f = 0; f < 6; f++) set(l, new BlockPos(41 + f, k, -19), bl(show[k] + "_" + form[f])); String[] more = {"husk_bricks", "polished_husk_brick", "cracked_husk_brick", "husk_concrete", "polished_husk_concrete", "twinstone", "polished_twinstone", "cracked_twinstone", "gloamglass", "pitchglass", "twinstone_stairs", "twinstone_wall"}; for (int k = 0; k < 12; k++) set(l, new BlockPos(47 + k / 3, k % 3, -19), bl(more[k]));
        // Duskwater beside Coremelt, with a wall between; a pool of each; and a hill for the Melt Lance
        for (int k = 0; k < 2; k++) for (BlockPos q : BlockPos.betweenClosed(new BlockPos(22 + k * 6, 0, -18), new BlockPos(28 + k * 6, 0, -12))) { boolean in = q.getX() > 22 + k * 6 && q.getX() < 28 + k * 6 && q.getZ() > -18 && q.getZ() < -12; set(l, q, in ? bl(k == 0 ? "coremelt" : "duskwater") : bl("corestone")); }
        for (BlockPos q : BlockPos.betweenClosed(new BlockPos(-24, 0, -24), new BlockPos(-15, 6, -13))) set(l, q, (q.getY() == 6 ? Blocks.GRASS_BLOCK : (q.getX() * 7 + q.getZ() * 3 + q.getY() * 5) % 23 == 0 ? Blocks.IRON_ORE : (q.getX() + q.getZ() * 5 + q.getY() * 3) % 31 == 0 ? Blocks.GOLD_ORE : Blocks.STONE).defaultBlockState());
    }
}
