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

/** Development only, -PdwShowcase=tour2: the stage 2 machines, both rigs, the lines, the winch and their windows, on a flat world over an oil field. */
final class DevTourTwo {
    static Item it(String id) { return BuiltInRegistries.ITEM.get(IronStar.rl(id)); }
    static BlockState bl(String id) { return BuiltInRegistries.BLOCK.get(IronStar.rl(id)).defaultBlockState(); }
    static final BlockPos DRILL = new BlockPos(-10, 0, 8), PUMP = new BlockPos(9, 0, 8), GEN = new BlockPos(-4, 0, 4);
    static final String[] ROW = {"burner_generator", "powered_crusher", "wire_mill", "circuit_press", "ore_washer"};
    static BlockPos mach(int k) { return GEN.offset(k * 2, 0, 0); }
    static <T> T be(ServerPlayer p, BlockPos at) { @SuppressWarnings("unchecked") T t = (T) p.level().getBlockEntity(o.offset(at)); return t; }
    static void set(ServerLevel l, BlockPos at, BlockState s) { l.setBlock(o.offset(at), s, 3); }
    static BlockState facing(BlockState s, Direction d) { return s.setValue(HeatBlock.FACING, d); }
    static void pour(net.neoforged.neoforge.fluids.capability.templates.FluidTank t, Fluid f, int n) { t.fill(new FluidStack(f, n), IFluidHandler.FluidAction.EXECUTE); }

    static void plan(Minecraft mc) {
        at(20, () -> { mc.getWindow().setWindowed(1600, 900); mc.options.guiScale().set(3); mc.options.fov().set(70); mc.options.renderDistance().set(8); mc.resizeDisplay(); });
        at(20, () -> server(DevTourTwo::build));
        at(60, () -> { stand(.5, 0, .5, 0, 10); hold(ItemStack.EMPTY); });
        // ---- raising the rigs as a player does
        at(20, () -> server(p -> { p.setGameMode(GameType.SURVIVAL); p.getInventory().clearContent(); for (Rig r : new Rig[]{Rig.CORE_DRILL, Rig.PUMPJACK}) r.parts().forEach(s -> p.getInventory().add(s.copy())); view(p, o.getX() + DRILL.getX() + .5, o.getY(), o.getZ() + DRILL.getZ() - 2, 0, 35); p.getInventory().selected = 8; mc.player.getInventory().selected = 8; }));
        at(15, () -> click());
        at(12, () -> { window("controller"); shot("40_plans"); press(cx() - 129 + 9 + 59, cy() - 107 + 110); });
        at(14, () -> { log("after building: {}", carried(mc)); mc.options.hideGui = true; stand(-15.5, 3, .5, -35, 15); });
        at(8, () -> shot("41_drill_rising"));
        at(40, () -> { mc.options.hideGui = false; server(p -> view(p, o.getX() + PUMP.getX() + .5, o.getY(), o.getZ() + PUMP.getZ() - 2, 0, 35)); });
        at(15, () -> click()); at(12, () -> press(cx() - 129 + 130 + 59, cy() - 107 + 110));
        at(50, () -> { log("after both: {}", carried(mc)); server(p -> { p.setGameMode(GameType.CREATIVE); RigBE d = be(p, DRILL), j = be(p, PUMP); log("drill {} ready {}, pumpjack {} ready {}", d.rig(), d.ready(), j.rig(), j.ready()); d.cell.set(200_000); j.cell.set(200_000); d.items.setStackInSlot(0, new ItemStack(it("ferrotite_drill_head"))); pour(d.tanks[0], Reg.MUD.still().get(), 9000); pour(j.tanks[0], Reg.MUD.still().get(), 6000); }); mc.options.hideGui = true; });
        at(60, () -> { stand(0, 5, -7, 0, 12); }); at(20, () -> { shot("42_overview"); stand(-14, 2, 3, -36, -2); });
        at(25, () -> { shot("43_drill"); stand(-4.5, 5, 15.5, 135, 25); }); at(20, () -> { shot("44_drill_back"); stand(14.5, 2.5, 5.5, 42, 2); });
        at(20, () -> { shot("45_pump_a"); }); at(13, () -> shot("46_pump_b")); at(13, () -> { shot("47_pump_c"); stand(3.5, 3.5, 13, -90, 16); }); at(20, () -> { shot("48_pump_side"); stand(4, 5, 19, -135, 25); });
        at(20, () -> { shot("49_pump_back"); mc.options.hideGui = false; server(p -> view(p, o.getX() + DRILL.getX() + .5, o.getY(), o.getZ() + DRILL.getZ() - 2, 0, 35)); });
        at(15, () -> click()); at(200, () -> { window("drill"); shot("50_drill_window"); mc.player.closeContainer(); server(p -> view(p, o.getX() + PUMP.getX() + .5, o.getY(), o.getZ() + PUMP.getZ() - 2, 0, 35)); });
        at(15, () -> click()); at(15, () -> { window("pumpjack"); shot("51_pump_window"); mouse(cx() - 97 + 56, cy() - 97 + 60); }); at(4, () -> { shot("52_pump_tank"); mc.player.closeContainer(); server(p -> { RigBE d = be(p, DRILL), j = be(p, PUMP); log("drill {}, pumpjack {}; tanks oil {} gas {} brine {} seep {}, power {} / {}", d.status(), j.status(), j.tanks[1].getFluidAmount(), j.tanks[2].getFluidAmount(), j.tanks[3].getFluidAmount(), j.tanks[4].getFluidAmount(), d.cell.getEnergyStored(), j.cell.getEnergyStored()); for (int k = 1; k < 7; k++) log("core {}: {}", k, d.items.getStackInSlot(k)); }); });
        // ---- the machines
        at(5, () -> { server(p -> { for (int k = 0; k < 5; k++) { HeatBE m = be(p, mach(k)); log("{}: {} FE, {}", ROW[k], m.cell.getEnergyStored(), m.status()); } GeneratorBE g = be(p, GEN); g.items.setStackInSlot(1, new ItemStack(Items.COAL, 20)); g.items.setStackInSlot(0, new ItemStack(it("powered_drill"))); PowerBE c = be(p, mach(1)), w = be(p, mach(2)), q = be(p, mach(3)), a = be(p, mach(4)); c.items.setStackInSlot(0, new ItemStack(Items.RAW_IRON, 20)); w.items.setStackInSlot(0, new ItemStack(it("seepcopper_wire"), 32)); pour(w.in, Reg.VARNISH.still().get(), 3000);
            q.items.setStackInSlot(0, new ItemStack(it("blank_board"), 8)); q.items.setStackInSlot(1, new ItemStack(it("vacuum_valve"), 16)); q.items.setStackInSlot(2, new ItemStack(Items.REDSTONE, 16)); q.items.setStackInSlot(3, new ItemStack(it("seepcopper_wire"), 16)); a.items.setStackInSlot(0, new ItemStack(Items.RAW_COPPER, 16)); a.items.setStackInSlot(1, new ItemStack(it("filter"))); pour(a.in, Reg.BITE.still().get(), 4000); }); mc.options.hideGui = true; stand(.5, 1.2, .2, 0, 28); });
        at(60, () -> { shot("53_machines"); mc.options.hideGui = false; });
        for (int k = 0; k < 5; k++) { int n = k; at(5, () -> stand(GEN.getX() + n * 2 + .5, 0, GEN.getZ() - 1.8, 0, 38)); at(12, () -> click()); at(35, () -> { window(ROW[n]); shot("54_window_" + ROW[n]); mc.player.closeContainer(); }); }
        // ---- lines, tanks, belts
        at(5, () -> { mc.options.hideGui = true; stand(-1, 3.4, -9.5, 180, 26); }); at(30, () -> { shot("55_lines_and_tanks"); stand(5.5, 2.4, -9, 215, 20); }); at(20, () -> { shot("56_tank"); server(p -> { TankBE t = ((TankBE) be(p, new BlockPos(9, 0, -14))).head(); log("tank holds {} of {}", t.tank.getFluidAmount(), t.tank.getCapacity()); var c = (net.minecraft.world.level.block.entity.ChestBlockEntity) p.level().getBlockEntity(o.offset(-1, 0, -17)); log("chest at the end of the belt: {}", c.getItem(0)); }); });
        // ---- the winch
        at(5, () -> { mc.options.hideGui = false; server(p -> { p.setGameMode(GameType.SURVIVAL); view(p, o.getX() + 18.5, o.getY() + 9, o.getZ() - 1.4, 180, 40); WinchBE w = be(p, new BlockPos(18, 9, -4)); w.cell.set(20_000); }); });
        at(6, () -> server(p -> { p.getInventory().clearContent(); p.setGameMode(GameType.CREATIVE); view(p, o.getX() + 18.5, o.getY() + 9.2, o.getZ() - 5.6, 0, 48); }));
        at(12, () -> click());
        at(12, () -> { log("winch let down {} lines", lines(mc)); server(p -> { p.setGameMode(GameType.SURVIVAL); view(p, o.getX() + 18.5, o.getY(), o.getZ() - 3.5, 180, 0); }); });
        at(15, () -> { log("at the bottom, y {}", mc.player.getY() - o.getY()); mc.options.keyJump.setDown(true); });
        at(12, () -> { log("12 ticks later, y {}", mc.player.getY() - o.getY()); shot("57_winch"); mc.options.keyJump.setDown(false); server(p -> { WinchBE w = be(p, new BlockPos(18, 9, -4)); log("winch power left {}", w.cell.getEnergyStored()); p.setGameMode(GameType.CREATIVE); }); });
        // ---- scanner, gauge, pools
        at(5, () -> { stand(.5, 0, .5, 180, 0); hold(new ItemStack(it("survey_scanner"))); });
        at(15, () -> { mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND); mouse(5, 5); }); at(10, () -> { window("survey"); preset(1); }); at(120, () -> { mouse(cx() - 148 + 90, cy() - 104 + 104); }); at(4, () -> { shot("58_survey"); mc.setScreen(null); });
        at(5, () -> { hold(new ItemStack(it("pressure_gauge"))); stand(.5, 0, .5, 0, 85); }); at(12, () -> click()); at(5, () -> { shot("59_gauge"); hold(ItemStack.EMPTY); server(p -> p.serverLevel().setDayTime(18000)); mc.options.hideGui = true; stand(-13, 6, -1, 180, 42); });
        at(40, () -> { shot("60_liquids_night"); stand(0, 5, -7, 0, 12); }); at(40, () -> { shot("61_night"); server(p -> p.serverLevel().setDayTime(5000)); mc.options.hideGui = false; });
        String[] pages = {"ore_washer"}; for (String s : pages) { at(5, () -> page(new ItemStack(it(s)), false)); at(25, () -> shot("62_jei_" + s)); }
        at(5, () -> page(new ItemStack(it("field_controller")), true)); at(25, () -> { shot("63_jei_controller"); mc.setScreen(null); server(p -> { RigBE d = be(p, DRILL); p.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY); p.serverLevel().destroyBlock(o.offset(DRILL).above(0).south(), false); log("after breaking a piece: rig {}", d.rig()); }); });
        at(20, () -> { log("average server tick {} ms", mc.getSingleplayerServer().getAverageTickTimeNanos() / 1e6); if (!PACK) { log("DONE"); mc.stop(); } });
    }

    static void build(ServerPlayer p) {
        ServerLevel l = p.serverLevel(); l.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(false, p.server); l.getGameRules().getRule(GameRules.RULE_WEATHER_CYCLE).set(false, p.server); l.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false, p.server); l.setDayTime(5000);
        ChunkPos c = null; for (int r = 2; r < 150 && c == null; r++) for (int z = 2; z < 150; z++) if (Deposits.amount(l, new ChunkPos(r, z), Deposits.SHALLOW_OIL) > 100) { c = new ChunkPos(r, z); break; }
        if (c == null) { log("no oil anywhere"); c = p.chunkPosition(); } o = c.getMiddleBlockPosition(PACK ? 240 : 120); log("oil field at {}: {} buckets", c, Deposits.amount(l, c, Deposits.SHALLOW_OIL));
        for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) l.getChunk(c.x + x, c.z + z);
        for (BlockPos q : BlockPos.betweenClosed(o.offset(-20, -1, -20), o.offset(24, -1, 22))) l.setBlock(q, (q.getX() + q.getZ() & 7) == 0 ? bl("polished_tarstone") : Blocks.SMOOTH_STONE.defaultBlockState(), 2);
        set(l, DRILL, facing(bl("field_controller"), Direction.NORTH)); set(l, PUMP, facing(bl("field_controller"), Direction.NORTH)); for (int k = 0; k < 5; k++) set(l, mach(k), facing(bl(ROW[k]), Direction.NORTH));
        for (int x = -4; x <= 4; x++) set(l, new BlockPos(x, 0, 5), bl("insulated_wire"));
        GeneratorBE g = be(p, GEN); g.items.setStackInSlot(1, new ItemStack(Items.COAL_BLOCK, 4));
        // two tanks joined by a pipe that pulls, a hose, bare wire, and a belt between two chests
        for (BlockPos q : BlockPos.betweenClosed(new BlockPos(9, 0, -14), new BlockPos(11, 2, -12))) set(l, q, bl("fluid_tank")); for (BlockPos q : BlockPos.betweenClosed(new BlockPos(2, 0, -14), new BlockPos(3, 1, -13))) set(l, q, bl("fluid_tank")); TankBE.join(l, o.offset(9, 0, -14)); TankBE.join(l, o.offset(2, 0, -14)); pour(((TankBE) be(p, new BlockPos(9, 0, -14))).head().tank, Reg.CRUDE.still().get(), 260_000); pour(((TankBE) be(p, new BlockPos(2, 0, -14))).head().tank, Reg.TARFIRE.still().get(), 60_000);
        for (int x = 4; x < 9; x++) set(l, new BlockPos(x, 0, -13), bl("pipe")); for (int x = -4; x < 1; x++) { set(l, new BlockPos(x, 0, -13), bl("hose")); set(l, new BlockPos(x, 0, -11), bl("bare_wire")); set(l, new BlockPos(x, 0, -9), bl("insulated_wire")); } set(l, new BlockPos(-2, 1, -13), bl("pipe"));
        BlockPos e = o.offset(4, 0, -13); l.setBlock(e, l.getBlockState(e).setValue(DuctBlock.END.get(Direction.WEST), DuctBlock.End.PULL), 3);
        set(l, new BlockPos(-8, 0, -17), Blocks.CHEST.defaultBlockState()); ((net.minecraft.world.level.block.entity.ChestBlockEntity) l.getBlockEntity(o.offset(-8, 0, -17))).setItem(0, new ItemStack(it("rigsteel_ingot"), 48)); for (int x = -7; x < -1; x++) set(l, new BlockPos(x, 0, -17), facing(bl("conveyor"), Direction.EAST)); set(l, new BlockPos(-1, 0, -17), Blocks.CHEST.defaultBlockState());
        for (BlockPos q : BlockPos.betweenClosed(new BlockPos(16, 8, -9), new BlockPos(20, 8, -5))) set(l, q, bl("rigsteel_grate")); set(l, new BlockPos(18, 9, -4), facing(bl("electric_winch"), Direction.NORTH)); for (int y = 0; y < 8; y++) set(l, new BlockPos(16, y, -9), bl("rigsteel_beam")); for (int y = 0; y < 8; y++) set(l, new BlockPos(20, y, -9), bl("rigsteel_beam"));
        // every new liquid in a small pool
        String[] liq = {"bite", "drilling_mud", "crude_oil", "brine", "amber_varnish", "tarfire"}; for (int k = 0; k < 6; k++) for (BlockPos q : BlockPos.betweenClosed(new BlockPos(-20 + k % 3 * 4, 0, -14 + k / 3 * 4), new BlockPos(-16 + k % 3 * 4, 0, -10 + k / 3 * 4))) { boolean in = q.getX() > -20 + k % 3 * 4 && q.getX() < -16 + k % 3 * 4 && q.getZ() > -14 + k / 3 * 4 && q.getZ() < -10 + k / 3 * 4; set(l, q, in ? bl(liq[k]) : bl("cinder_bricks")); }
    }
}
