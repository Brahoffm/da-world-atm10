package com.daworld.ironstar.client;

import com.daworld.ironstar.Reg;
import com.daworld.ironstar.IronStar;
import com.daworld.ironstar.block.*;
import com.daworld.ironstar.machine.*;
import com.daworld.ironstar.world.Deposits;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import static com.daworld.ironstar.client.DevTour.*;
import com.daworld.ironstar.Reg3;
import static com.daworld.ironstar.client.DevTourTwo.*;

/** Development only, -PdwShowcase=tour3: the ten works, their helpers and windows, on a flat world. */
final class DevTourThree {
    /** where each stands; the wide ones face the other way, across the road */
    static final java.util.Map<Works, BlockPos> AT = new java.util.EnumMap<>(Works.class);
    static { Works[] slim = {Works.GAS_SEPARATOR, Works.FIELD_STILL, Works.GAS_TURBINE, Works.SURVEY_STATION, Works.DUSKIUM_SEPARATOR, Works.MELT_GENERATOR}, broad = {Works.CONTROL_ROOM, Works.DEPOT, Works.ARC_KILN, Works.MELT_FORGE}; for (int k = 0; k < 6; k++) AT.put(slim[k], new BlockPos(-15 + k * 6, 0, 8)); for (int k = 0; k < 4; k++) AT.put(broad[k], new BlockPos(-12 + k * 8, 0, -8)); }
    static final String[] SMALL = {"compressor", "recycler", "auto_bench", "battery_bank", "pipeline_pump", "flare_stack", "hologram_projector", "lift_pad", "hover_crate", "melt_tank"};
    static Direction way(Works w) { return w.wide == 5 ? Direction.SOUTH : Direction.NORTH; }
    static <T extends WorksBE> T works(ServerPlayer p, Works w) { return be(p, AT.get(w)); }
    static void front(ServerPlayer p, Works w) { BlockPos a = AT.get(w); boolean s = way(w) == Direction.SOUTH; view(p, o.getX() + a.getX() + .5, o.getY(), o.getZ() + a.getZ() + (s ? 3 : -2), s ? 180 : 0, 35); }

    static void plan(Minecraft mc) {
        at(20, () -> { mc.getWindow().setWindowed(1600, 900); mc.options.guiScale().set(3); mc.options.fov().set(70); mc.options.renderDistance().set(8); mc.options.hideGui = false; mc.resizeDisplay(); });
        at(20, () -> server(DevTourThree::build)); at(60, () -> { stand(.5, 0, .5, 0, 10); hold(ItemStack.EMPTY); });
        // ---- the first one through its window, as a player does
        at(10, () -> server(p -> { p.setGameMode(GameType.SURVIVAL); p.getInventory().clearContent(); for (ItemStack s : Works.FIELD_STILL.parts()) for (int n = s.getCount(); n > 0; n -= 64) p.getInventory().add(s.copyWithCount(Math.min(64, n))); front(p, Works.FIELD_STILL); p.getInventory().selected = 8; mc.player.getInventory().selected = 8; }));
        at(15, () -> click()); at(12, () -> { window("plans"); PlanScreen.pick(Works.MELT_FORGE.ordinal()); }); at(30, () -> { shot("70_plan_forge"); PlanScreen.pick(Works.DEPOT.ordinal()); }); at(20, () -> { shot("71_plan_depot"); PlanScreen.pick(Works.FIELD_STILL.ordinal()); }); at(20, () -> { shot("72_plan_still"); press(cx() - 165 + 234 + 44, cy() - 98 + 178); });
        at(60, () -> { log("after building: {}", carried(mc)); server(p -> { p.setGameMode(GameType.CREATIVE); for (Works w : AT.keySet()) if (w != Works.FIELD_STILL) log("{} goes up: {}", w, WorksBE.build(p, o.offset(AT.get(w)), w)); }); });
        at(70, () -> { server(DevTourThree::feed); mc.options.hideGui = true; stand(.5, 7, -14, 0, 14); });
        at(80, () -> { shot("73_row_one"); stand(.5, 7, 16, 180, 16); }); at(20, () -> shot("74_row_two"));
        for (Works w : AT.keySet()) { BlockPos a = AT.get(w); boolean s = way(w) == Direction.SOUTH; double far = w.wide == 5 ? 7 : 5.5; at(5, () -> stand(a.getX() + .5 + (s ? 3.6 : -3.6), w.tall > 4 ? 4.2 : 2.6, a.getZ() + (s ? far : -far + 1), s ? 150 : -30, w.tall > 5 ? 14 : 18)); at(16, () -> shot("75_" + w.id())); }
        at(5, () -> { stand(AT.get(Works.CONTROL_ROOM).getX() - .6, .3, -7.9, 165, 4); }); at(16, () -> shot("76_inside_control_room")); at(5, () -> stand(AT.get(Works.GAS_TURBINE).getX() + 2.8, 9, 6, 45, 55)); at(16, () -> { shot("77_turbine_top"); server(p -> { for (Works w : AT.keySet()) { WorksBE b = works(p, w); log("{}: ready {}, {}, {} FE, {} full", w, b.ready(), b.status(), b.cell.getEnergyStored(), b.fill()); } }); mc.options.hideGui = false; });
        // ---- the windows
        for (Works w : AT.keySet()) { at(5, () -> server(p -> front(p, w))); at(12, () -> click()); at(25, () -> { window(w.id()); shot("78_window_" + w.id()); if (w != Works.SURVEY_STATION) mc.player.closeContainer(); else press(cx() - 125 + 125, cy() - 101 + 59); });
            if (w == Works.SURVEY_STATION) { at(12, () -> { window("station map"); for (int k = 0; k < 8; k++) if (mc.screen instanceof ScannerScreen) preset(1); }); at(230, () -> { shot("79_station_map"); mc.setScreen(null); server(p -> { WorksBE b = works(p, w); log("station after a survey: {}, {} FE", b.status(), b.cell.getEnergyStored()); }); }); } }
        // ---- the small machines
        at(5, () -> { mc.options.hideGui = true; stand(26, 2.6, 1.5, 0, 26); }); at(30, () -> { shot("80_small"); stand(23, 2, 2, 0, 22); }); at(12, () -> { shot("81_small_left"); mc.options.hideGui = false; });
        for (int k = 0; k < 3; k++) { int n = k; at(5, () -> stand(20 + n * 2 + .5, 0, 4.2, 0, 38)); at(12, () -> click()); at(30, () -> { window(SMALL[n]); shot("82_window_" + SMALL[n]); mc.player.closeContainer(); }); }
        at(5, () -> stand(32.5, 0, 4.2, 0, 32)); for (int k = 0; k < 4; k++) at(12, () -> click()); at(10, () -> { mc.options.hideGui = true; stand(25.5, 5, 0, -40, 8); }); at(20, () -> shot("83_hologram"));
        // ---- the lift, the crate, the blocks, the hot stuff
        at(5, () -> { mc.options.hideGui = false; server(p -> { p.setGameMode(GameType.SURVIVAL); view(p, o.getX() + 34.5, o.getY() + .3, o.getZ() + 6.5, 180, 0); }); }); at(60, () -> { log("on the lift pad, height {}", mc.player.getY() - o.getY()); server(p -> { p.setGameMode(GameType.CREATIVE); }); });
        at(5, () -> { mc.options.hideGui = true; stand(26, 3.5, -4, 180, 26); }); at(25, () -> { shot("84_blocks"); stand(31, 4.5, -17.5, 90, 38); }); at(25, () -> { shot("85_liquids"); server(p -> p.serverLevel().setDayTime(18000)); }); at(40, () -> { shot("86_liquids_night"); stand(.5, 7, -14, 0, 14); }); at(40, () -> { shot("87_row_one_night"); stand(.5, 7, 16, 180, 16); }); at(30, () -> { shot("88_row_two_night"); server(p -> p.serverLevel().setDayTime(5000)); mc.options.hideGui = false; });
        at(5, () -> server(p -> { p.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new ItemStack(it("warm_jacket"))); mc.execute(() -> mc.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_FRONT)); })); at(20, () -> { shot("89_jacket"); mc.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON); });
        for (String s : new String[]{"rig_fuel_bucket", "cindersteel_ingot", "duskium"}) { at(5, () -> page(new ItemStack(it(s)), true)); at(25, () -> { shot("90_jei_" + s); mc.setScreen(null); }); }
        at(5, () -> page(new ItemStack(it("works_controller")), true)); at(25, () -> { shot("91_jei_controller"); mc.setScreen(null); server(p -> { p.serverLevel().destroyBlock(o.offset(AT.get(Works.ARC_KILN)).above(1), false); log("after breaking a piece: {}", p.level().getBlockState(o.offset(AT.get(Works.ARC_KILN))).getBlock()); }); });
        at(40, () -> { log("average server tick {} ms", mc.getSingleplayerServer().getAverageTickTimeNanos() / 1e6); if (!PACK) { log("DONE"); mc.stop(); } });
    }
    static ItemStack is(String id, int n) { return new ItemStack(it(id), n); }
    static void feed(ServerPlayer p) {
        for (Works w : AT.keySet()) { WorksBE b = works(p, w); b.cell.set(w == Works.GAS_TURBINE || w == Works.MELT_GENERATOR ? 0 : b.cell.getMaxEnergyStored()); }
        PlantBE a = works(p, Works.GAS_SEPARATOR); pour(a.tanks[0], Reg.GAS.still().get(), 32000); a.items.setStackInSlot(PlantBE.SPECIAL, is("filter", 1)); a.ups.setStackInSlot(0, is("speed_upgrade", 1)); a = works(p, Works.FIELD_STILL); pour(a.tanks[0], Reg.CRUDE.still().get(), 32000); a.ups.setStackInSlot(0, is("thrift_upgrade", 1));
        a = works(p, Works.DUSKIUM_SEPARATOR); pour(a.tanks[0], Reg3.BITE_MUD.still().get(), 20000); a.items.setStackInSlot(0, is("duskium_ore", 40)); a = works(p, Works.ARC_KILN); a.items.setStackInSlot(0, is("pressteel_ingot", 64)); a.items.setStackInSlot(1, is("cinder", 64)); a.items.setStackInSlot(2, is("hum_dust", 32)); a.items.setStackInSlot(PlantBE.SPECIAL, is("litholite", 20));
        a = works(p, Works.MELT_FORGE); pour(a.tanks[0], Reg.TARFIRE.still().get(), 32000); a.items.setStackInSlot(0, is("pressium_dust", 64)); a.items.setStackInSlot(1, is("litholite", 40)); pour(((EngineBE) works(p, Works.GAS_TURBINE)).tank, Reg3.BOOSTED.still().get(), 32000); pour(((EngineBE) works(p, Works.MELT_GENERATOR)).tank, Reg3.COREMELT.still().get(), 32000);
        DepotBE d = works(p, Works.DEPOT); String[] goods = {"pressteel_ingot", "rigplast", "litholite", "duskium", "hum_chip", "pressure_circuit", "saltsteel_ingot", "bellsteel_ingot", "seep_diamond"}; for (int k = 0; k < 40; k++) d.items.setStackInSlot(k, is(goods[k % goods.length], 20 + k)); pour(d.tanks[0], Reg3.RIG_FUEL.still().get(), 90000); pour(d.tanks[1], Reg3.CLEARSEEP.still().get(), 50000);
        PowerBE c = be(p, new BlockPos(20, 0, 6)); c.cell.set(40000); pour(c.in, Reg.GAS.still().get(), 8000); RecyclerBE r = be(p, new BlockPos(22, 0, 6)); r.cell.set(40000); r.items.setStackInSlot(0, is("pressure_casing", 9)); AutoBenchBE e = be(p, new BlockPos(24, 0, 6)); e.cell.set(40000); e.items.setStackInSlot(e.ins, is("pressure_casing", 1)); var need = e.recipe().in(); for (int k = 0; k < need.size() - 1; k++) e.items.setStackInSlot(k, need.get(k).getItems()[0].copyWithCount(32));
        ((BatteryBE) be(p, new BlockPos(26, 0, 6))).set(2_700_000); pour(((FlareBE) be(p, new BlockPos(30, 0, 6))).tank, Reg.GAS.still().get(), 8000); TankBE m = be(p, new BlockPos(38, 0, 6)); pour(m.tank, Reg3.COREMELT.still().get(), 11000);
    }
    static void build(ServerPlayer p) {
        ServerLevel l = p.serverLevel(); l.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(false, p.server); l.getGameRules().getRule(GameRules.RULE_WEATHER_CYCLE).set(false, p.server); l.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false, p.server); l.setDayTime(5000);
        ChunkPos c = new ChunkPos(-60, 40); o = c.getMiddleBlockPosition(PACK ? 240 : 120); for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) l.getChunk(c.x + x, c.z + z);
        for (BlockPos q : BlockPos.betweenClosed(o.offset(-24, -1, -24), o.offset(44, -1, 20))) l.setBlock(q, (q.getX() + q.getZ() & 7) == 0 ? bl("polished_corestone") : bl("tarcrete"), 2);
        for (Works w : AT.keySet()) set(l, AT.get(w), facing(bl("works_controller"), way(w))); for (int k = 0; k < SMALL.length; k++) { BlockState s = bl(SMALL[k]); set(l, new BlockPos(20 + k * 2, 0, 6), s.hasProperty(HeatBlock.FACING) ? facing(s, Direction.NORTH) : s); }
        // a wall of the new blocks, and a pool of every new liquid
        String[] show = {"pressteel", "saltsteel", "bellsteel", "cindersteel"}, form = {"block", "panel", "tile", "lamp", "grate", "beam"}; for (int k = 0; k < 4; k++) for (int f = 0; f < 6; f++) set(l, new BlockPos(21 + f, k, -9), bl(show[k] + "_" + form[f])); String[] more = {"corestone", "polished_corestone", "cracked_corestone", "pitchstone", "tarfoam", "emberglass", "pressure_casing", "cinder_bricks"}; for (int k = 0; k < 8; k++) set(l, new BlockPos(28 + k % 2, k / 2, -9), bl(more[k]));
        for (int x = 20; x < 30; x++) set(l, new BlockPos(x, 0, -7), bl("high_pressure_pipe")); for (int y = 1; y < 3; y++) set(l, new BlockPos(20, y, -7), bl("high_pressure_pipe"));
        String[] liq = {"condensate", "rig_fuel", "boosted_rig_fuel", "heavy_tar", "clearseep", "heavy_mud", "bite_mud", "coremelt"}; for (int k = 0; k < 8; k++) { int x = 14 + k % 4 * 4, z = -22 + k / 4 * 4; for (BlockPos q : BlockPos.betweenClosed(new BlockPos(x, 0, z), new BlockPos(x + 4, 0, z + 4))) { boolean in = q.getX() > x && q.getX() < x + 4 && q.getZ() > z && q.getZ() < z + 4; set(l, q, in ? bl(liq[k]) : bl("corestone")); } }
    }
}
