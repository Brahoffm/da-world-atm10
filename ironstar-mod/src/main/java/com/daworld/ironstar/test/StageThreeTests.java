package com.daworld.ironstar.test;

import com.daworld.ironstar.*;
import com.daworld.ironstar.block.*;
import com.daworld.ironstar.item.*;
import com.daworld.ironstar.machine.*;
import com.daworld.ironstar.world.*;
import net.minecraft.core.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.material.*;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.gametest.*;
import java.util.*;
import java.util.function.Consumer;

import static com.daworld.ironstar.test.StageOneTests.*;
import static com.daworld.ironstar.test.StageTwoTests.*;

/** Headless checks of stage 3: its ten works, their helpers and what they make. */
@GameTestHolder(IronStar.MODID)
@PrefixGameTestTemplate(false)
public final class StageThreeTests {
    static final BlockPos FRONT = new BlockPos(8, 4, 5);
    static FluidStack wet(Reg.Liquid f, int n) { return new FluidStack(f.still().get(), n); }
    /** raises it from its parts as a player does, waits until it stands, then goes on */
    @SuppressWarnings("unchecked") static <T extends WorksBE> void raise(GameTestHelper h, Works w, Consumer<T> then) {
        ServerPlayer p = player(h); p.getInventory().clearContent(); BlockPos at = h.absolutePos(FRONT); h.setBlock(FRONT, w.base().defaultBlockState().setValue(HeatBlock.FACING, Direction.NORTH));
        check(h, !WorksBE.build(p, at, w), "raised without parts"); for (ItemStack s : w.parts()) for (int n = s.getCount(); n > 0; n -= s.getMaxStackSize()) p.getInventory().add(s.copyWithCount(Math.min(s.getMaxStackSize(), n)));
        check(h, WorksBE.build(p, at, w), "it would not go up"); for (ItemStack s : w.parts()) eq(h, 0, has(p.getInventory(), s.getItem()), "parts left of " + s);
        h.runAfterDelay(20 + w.tall * 12, () -> { T b = (T) h.getLevel().getBlockEntity(at); check(h, b != null && b.ready(), w + " isn't up"); eq(h, solid(w), pieces(h, w), "pieces of " + w); then.accept(b); });
    }
    private static int solid(Works w) { int n = 0; for (int k = 0; k < w.cells(); k++) if (k != w.core() && w.solid(k)) n++; return n; }
    private static int pieces(GameTestHelper h, Works w) { int n = 0; for (int k = 0; k < w.cells(); k++) if (h.getLevel().getBlockState(w.cell(h.absolutePos(FRONT), Direction.NORTH, k)).is(Reg3.SHELL.get(w).get())) n++; return n; }
    static void ticks(WorksBE b, int n) { for (int k = 0; k < n; k++) { if (b.cell.getEnergyStored() < b.cell.getMaxEnergyStored() / 2 && !(b instanceof EngineBE)) b.cell.set(b.cell.getMaxEnergyStored()); b.serverTick(); } }
    static int made(PlantBE b, String id) { int n = 0; for (int k = PlantBE.OUT; k < PlantBE.SLOTS; k++) if (b.items.getStackInSlot(k).is(it(id))) n += b.items.getStackInSlot(k).getCount(); return n; }
    static void clear(PlantBE b) { for (int k = 0; k < PlantBE.SLOTS; k++) b.items.setStackInSlot(k, ItemStack.EMPTY); for (var t : b.tanks) t.setFluid(FluidStack.EMPTY); b.ups.setStackInSlot(0, ItemStack.EMPTY); b.ups.setStackInSlot(1, ItemStack.EMPTY); ticks(b, 1); }

    @GameTest(template = "arena") public static void worksCells(GameTestHelper h) {
        for (Works w : Works.values()) { check(h, w.parts().size() >= 3, w + " needs too little"); for (ItemStack s : w.parts()) check(h, !s.isEmpty(), w + " has a part that isn't there");
            for (Direction d : Direction.Plane.HORIZONTAL) for (int n = 0; n < w.cells(); n++) { eq(h, MID, w.front(w.cell(MID, d, n), d, n), w + " cell " + n); if (w.solid(n)) check(h, !w.shape(n, d).isEmpty(), "no shape for " + w + " " + n); } }
        h.succeed();
    }
    @GameTest(template = "arena") public static void worksRecipesFit(GameTestHelper h) {
        int n = 0; for (Works w : Works.values()) for (Making.Kind k : w.kinds) for (var r : Making.all(h.getLevel(), k)) { Making m = r.value(); n++; int pours = (m.pours().isEmpty() ? 0 : 1) + (m.also().isEmpty() ? 0 : 1); check(h, m.in().size() <= w.ins && m.liquids().size() <= w.wets && pours <= w.pours, r.id() + " doesn't fit the " + w); }
        for (var r : Making.all(h.getLevel(), Making.Kind.COMPRESSOR)) check(h, r.value().in().size() <= 3 && r.value().liquids().size() <= 2, r.id() + " doesn't fit the compressor"); for (var r : Making.all(h.getLevel(), Making.Kind.PRESS)) check(h, r.value().in().size() <= 4 && r.value().liquids().size() <= 1, r.id() + " doesn't fit the press"); check(h, n > 25, "only " + n + " recipes"); h.succeed();
    }
    @GameTest(template = "arena", timeoutTicks = 200) public static void gasSeparator(GameTestHelper h) {
        BlockPos out = null; for (var e : Works.GAS_SEPARATOR.ports.entrySet()) if (e.getValue().equals("a")) out = Works.GAS_SEPARATOR.cell(FRONT, Direction.NORTH, e.getKey()); BlockPos side = out.relative(Direction.EAST).getX() > FRONT.getX() + 1 ? out.east() : out.west();
        Works.GAS_SEPARATOR.ports.keySet(); TankBE t = put(h, side, Reg.TANK.get());
        raise(h, Works.GAS_SEPARATOR, (PlantBE b) -> {
            b.tanks[0].fill(wet(Reg.GAS, 2000), DO); ticks(b, 110); eq(h, HeatBE.Status.NO_FILTER, b.status(), "without a filter"); b.items.setStackInSlot(PlantBE.SPECIAL, new ItemStack(it("filter"))); ticks(b, 210);
            eq(h, 600, b.tanks[4].getFluidAmount(), "condensate"); eq(h, 2, b.items.getStackInSlot(PlantBE.SPECIAL).getDamageValue(), "filter wear");
            h.runAfterDelay(10, () -> { eq(h, 800, b.tanks[3].getFluidAmount() + t.tank.getFluidAmount(), "lift gas"); check(h, t.tank.getFluidAmount() > 0, "nothing came out of the port"); clear(b);
                b.items.setStackInSlot(PlantBE.SPECIAL, new ItemStack(it("filter"))); b.tanks[0].fill(wet(Reg.BRINE, 1000), DO); ticks(b, 105); eq(h, 2, made(b, "bogsalt_dust"), "salt out of brine"); h.succeed(); });
        });
    }
    @GameTest(template = "arena", timeoutTicks = 200) public static void fieldStill(GameTestHelper h) {
        raise(h, Works.FIELD_STILL, (PlantBE b) -> {
            b.tanks[0].fill(wet(Reg.CRUDE, 2000), DO); ticks(b, 205); check(h, b.tanks[3].getFluid().is(Reg3.RIG_FUEL.still().get()), "no Rig Fuel"); eq(h, 1200, b.tanks[3].getFluidAmount(), "Rig Fuel"); eq(h, 400, b.tanks[4].getFluidAmount(), "Heavy Tar"); clear(b);
            b.tanks[0].fill(wet(Reg.SEEP, 500), DO); b.tanks[1].fill(wet(Reg.BRINE, 500), DO); ticks(b, 105); check(h, b.tanks[3].getFluid().is(Reg3.CLEARSEEP.still().get()), "no Clearseep, " + b.status()); clear(b);
            b.tanks[0].fill(wet(Reg3.RIG_FUEL, 1000), DO); b.tanks[1].fill(wet(Reg3.CLEARSEEP, 100), DO); b.tanks[2].fill(wet(Reg3.COMPRESSED, 500), DO); ticks(b, 145); check(h, b.tanks[3].getFluid().is(Reg3.BOOSTED.still().get()), "no Boosted Rig Fuel, " + b.status()); clear(b);
            b.tanks[0].fill(wet(Reg3.CONDENSATE, 250), DO); b.items.setStackInSlot(0, new ItemStack(it("tar_resin"))); ticks(b, 125); eq(h, 4, made(b, "rigplast"), "Rigplast"); clear(b);
            b.tanks[0].fill(wet(Reg.BRINE, 1000), DO); b.tanks[1].fill(wet(Reg.BITE, 250), DO); ticks(b, 165); eq(h, 1, made(b, "litholite"), "Litholite"); h.succeed();
        });
    }
    @GameTest(template = "arena", timeoutTicks = 200) public static void turbineAndBattery(GameTestHelper h) {
        raise(h, Works.GAS_TURBINE, (EngineBE b) -> {
            BlockPos at = null; for (var e : Works.GAS_TURBINE.ports.entrySet()) { BlockPos q = Works.GAS_TURBINE.cell(FRONT, Direction.NORTH, e.getKey()); if (q.getZ() > FRONT.getZ() + 1) at = q.south(); } check(h, at != null, "no port at the back");
            h.setBlock(at, Reg3.BATTERY.get().defaultBlockState().setValue(HeatBlock.FACING, Direction.SOUTH)); BatteryBE c = (BatteryBE) h.getLevel().getBlockEntity(h.absolutePos(at)); b.tank.fill(wet(Reg3.RIG_FUEL, 32_000), DO); ticks(b, 400); check(h, b.makes() == 1000, "makes " + b.makes() + " FE/t"); check(h, c.energy() > 100_000, "the battery has " + c.energy()); int used = 32_000 - b.tank.getFluidAmount(); check(h, used > 500 && used <= 800, used + " mB burnt");
            b.ups.setStackInSlot(0, new ItemStack(it("speed_upgrade"))); ticks(b, 5); eq(h, 1500, b.makes(), "with a Speed Upgrade"); eq(h, 4_000_000, c.room(), "battery room"); ServerPlayer p = player(h); check(h, c.click(p, new ItemStack(it("dense_cell"))), "it refuses a Dense Cell"); eq(h, 16_000_000, c.room(), "battery room with a Dense Cell"); h.succeed();
        });
    }
    @GameTest(template = "arena", timeoutTicks = 200) public static void meltGenerator(GameTestHelper h) {
        raise(h, Works.MELT_GENERATOR, (EngineBE b) -> { int[] want = {200, 600, 1800}; Fluid[] f = {Fluids.LAVA, Reg.TARFIRE.still().get(), Reg3.COREMELT.still().get()}; for (int k = 0; k < 3; k++) { b.tank.setFluid(new FluidStack(f[k], 32_000)); b.cell.set(0); ticks(b, 210); eq(h, want[k], b.makes(), "from " + f[k]); } eq(h, 0, b.tank.fill(new FluidStack(Fluids.WATER, 1000), DO), "water in the generator"); h.succeed(); });
    }
    @GameTest(template = "arena", timeoutTicks = 200) public static void surveyStation(GameTestHelper h) {
        raise(h, Works.SURVEY_STATION, (StationBE b) -> { ticks(b, 1); eq(h, HeatBE.Status.IDLE, b.status(), "with power"); eq(h, 16, b.reach(), "reach"); int was = b.cell.getEnergyStored(); try { b.survey(player(h), "duskium"); } catch (UnsupportedOperationException noClient) { h.succeed(); return; } eq(h, StationBE.COST, was - b.cell.getEnergyStored(), "power for a survey"); b.serverTick(); eq(h, HeatBE.Status.WORKING, b.status(), "during a survey"); h.succeed(); });
    }
    @GameTest(template = "arena", timeoutTicks = 200) public static void controlRoom(GameTestHelper h) {
        raise(h, Works.CONTROL_ROOM, (RoomBE b) -> { b.serverTick(); eq(h, HeatBE.Status.WORKING, b.status(), "the room"); b.off(true); b.serverTick(); eq(h, HeatBE.Status.PAUSED, b.status(), "switched off"); h.succeed(); });
    }
    @GameTest(template = "arena", timeoutTicks = 260) public static void depot(GameTestHelper h) {
        BlockPos in = null, out = null; for (var e : Works.DEPOT.ports.entrySet()) { BlockPos q = Works.DEPOT.cell(FRONT, Direction.NORTH, e.getKey()); q = q.getX() > FRONT.getX() ? q.east() : q.west(); if (e.getValue().equals("load")) in = q; else out = q; }
        ChestBlockEntity a = put(h, in, Blocks.CHEST), b = put(h, out, Blocks.CHEST); a.setItem(0, new ItemStack(Items.IRON_INGOT, 64)); a.setItem(5, new ItemStack(it("rigplast"), 40));
        raise(h, Works.DEPOT, (DepotBE d) -> h.runAfterDelay(140, () -> { eq(h, 0, a.countItem(Items.IRON_INGOT), "iron left outside"); eq(h, 64, b.countItem(Items.IRON_INGOT), "iron at the green side"); eq(h, 40, b.countItem(it("rigplast")), "plastic at the green side"); h.succeed(); }));
    }
    @GameTest(template = "arena", timeoutTicks = 200) public static void duskiumSeparator(GameTestHelper h) {
        raise(h, Works.DUSKIUM_SEPARATOR, (PlantBE b) -> { b.tanks[0].fill(wet(Reg3.BITE_MUD, 500), DO); b.items.setStackInSlot(0, new ItemStack(it("duskium_ore"), 2)); ticks(b, 245); eq(h, 1, made(b, "duskium"), "Duskium"); eq(h, 1, made(b, "husk"), "Husk"); clear(b); b.tanks[0].fill(wet(Reg3.BITE_MUD, 250), DO); b.items.setStackInSlot(0, new ItemStack(Items.RAW_IRON, 2)); ticks(b, 165); eq(h, 8, made(b, "iron_dust"), "iron dust"); h.succeed(); });
    }
    @GameTest(template = "arena", timeoutTicks = 200) public static void arcKiln(GameTestHelper h) {
        raise(h, Works.ARC_KILN, (PlantBE b) -> {
            b.items.setStackInSlot(0, new ItemStack(it("pressteel_ingot"), 16)); b.items.setStackInSlot(1, new ItemStack(it("cinder"), 16)); b.items.setStackInSlot(2, new ItemStack(it("hum_dust"), 8)); ticks(b, 205); eq(h, 16, made(b, "cindersteel_ingot"), "Cindersteel from a batch of eight"); clear(b);
            b.items.setStackInSlot(0, new ItemStack(it("pressteel_ingot"), 2)); b.items.setStackInSlot(1, new ItemStack(it("chimegold_ingot"))); b.items.setStackInSlot(2, new ItemStack(it("hum_dust"))); b.items.setStackInSlot(PlantBE.SPECIAL, new ItemStack(it("litholite"))); ticks(b, 105); eq(h, 2, made(b, "bellsteel_ingot"), "Bellsteel, twice as fast"); clear(b);
            b.items.setStackInSlot(0, new ItemStack(Items.RAW_IRON, 8)); b.items.setStackInSlot(1, new ItemStack(Items.RAW_GOLD, 8)); ticks(b, 105); int iron = 0; for (int k = PlantBE.OUT; k < PlantBE.SLOTS; k++) if (b.items.getStackInSlot(k).is(Items.IRON_INGOT)) iron += b.items.getStackInSlot(k).getCount(); eq(h, 8, iron, "iron smelted beside gold"); h.succeed();
        });
    }
    @GameTest(template = "arena", timeoutTicks = 200) public static void meltForge(GameTestHelper h) {
        raise(h, Works.MELT_FORGE, (PlantBE b) -> {
            b.tanks[0].fill(wet(Reg.TARFIRE, 1000), DO); b.items.setStackInSlot(0, new ItemStack(it("pressium_dust"), 2)); b.items.setStackInSlot(1, new ItemStack(it("litholite"))); ticks(b, 205); check(h, b.tanks[3].getFluid().is(Reg3.COREMELT.still().get()) && b.tanks[3].getFluidAmount() == 1000, "no Coremelt, " + b.status());
            b.items.setStackInSlot(0, new ItemStack(Items.GLASS, 4)); b.items.setStackInSlot(1, new ItemStack(it("cinder"), 2)); ticks(b, 405); eq(h, 4, made(b, "emberglass"), "Emberglass from its own Coremelt"); eq(h, 500, b.tanks[3].getFluidAmount(), "Coremelt left"); clear(b);
            b.tanks[0].fill(wet(Reg3.COREMELT, 250), DO); b.items.setStackInSlot(0, new ItemStack(Items.STONE, 8)); ticks(b, 205); eq(h, 8, made(b, "corestone"), "Corestone"); h.succeed();
        });
    }
    @GameTest(template = "arena", timeoutTicks = 200) public static void breakingAWorks(GameTestHelper h) {
        raise(h, Works.GAS_TURBINE, (EngineBE b) -> { BlockPos q = Works.GAS_TURBINE.cell(FRONT, Direction.NORTH, Works.GAS_TURBINE.core() + 9 * 2 + 3); h.getLevel().destroyBlock(h.absolutePos(q), false); eq(h, 0, pieces(h, Works.GAS_TURBINE), "pieces left"); check(h, h.getBlockState(FRONT).is(Reg3.CONTROLLER.get()), "the controller is gone");
            int n = 0; for (ItemEntity e : h.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(h.absolutePos(FRONT)).inflate(8))) if (e.getItem().is(it("pressure_casing"))) n += e.getItem().getCount(); check(h, n > 0 && n <= 10, n + " casings came back"); h.succeed(); });
    }

    @GameTest(template = "arena") public static void compressor(GameTestHelper h) {
        PowerBE m = batch(h, "compressor", 165, Reg.GAS.still().get(), 2000, ItemStack.EMPTY); eq(h, 1000, m.out.getFluidAmount(), "Compressed Gas");
        m = batch(h, "compressor", 165, Reg3.CLEARSEEP.still().get(), 500, ItemStack.EMPTY, new ItemStack(it("bogsalt_dust"), 4), new ItemStack(it("pressium_ingot"))); eq(h, 1, count(m, it("crystal_cell")), "Crystal Cell"); m = batch(h, "compressor", 165, Reg3.CLEARSEEP.still().get(), 500, ItemStack.EMPTY, new ItemStack(Items.DIAMOND), new ItemStack(it("pressium_ingot"))); eq(h, 1, count(m, it("seep_diamond")), "Seep Diamond"); h.succeed();
    }
    @GameTest(template = "arena") public static void autoBenchAndRecycler(GameTestHelper h) {
        h.setBlock(MID, Blocks.AIR); AutoBenchBE a = put(h, MID, bl("auto_bench")); a.cell.set(40_000); a.items.setStackInSlot(a.ins, new ItemStack(it("pressure_casing"))); Making r = a.recipe(); check(h, r != null, "no plan for a Pressure Casing"); for (int k = 0; k < r.in().size(); k++) { ItemStack s = r.in().get(k).getItems()[0].copy(); check(h, a.items.isItemValid(k, s), "it refuses " + s); a.items.setStackInSlot(k, s); }
        run(a, 45); eq(h, 1, count(a, it("pressure_casing")), "made"); eq(h, 1, a.items.getStackInSlot(a.ins).getCount(), "the pattern");
        h.setBlock(MID, Blocks.AIR); RecyclerBE c = put(h, MID, bl("recycler")); int lost = 0; for (int k = 0; k < 20; k++) { c.cell.set(40_000); c.items.setStackInSlot(0, new ItemStack(it("pressure_casing"))); run(c, 105); int got = 0; for (int s = c.ins + 1; s < c.items.getSlots(); s++) { got += c.items.getStackInSlot(s).getCount(); c.items.setStackInSlot(s, ItemStack.EMPTY); } check(h, got > 0 && got <= 8, "it gave back " + got + " of 8, " + c.status()); lost += 8 - got; } check(h, lost > 10, "it loses only " + lost + " of 160");
        // nothing it takes apart may give more than any recipe puts in
        for (var e : RecyclerBE.costs(h.getLevel()).entrySet()) check(h, e.getValue().makes() > 0 && e.getValue().from().stream().noneMatch(s -> s.is(e.getKey())), e.getKey() + " comes back as itself"); h.succeed();
    }
    @GameTest(template = "arena", timeoutTicks = 200) public static void pumpAndFlare(GameTestHelper h) {
        TankBE a = put(h, new BlockPos(3, 3, 8), Reg.TANK.get()), b = put(h, new BlockPos(5, 3, 8), Reg.TANK.get()); h.setBlock(new BlockPos(4, 3, 8), Reg3.PUMP.get().defaultBlockState().setValue(HeatBlock.FACING, Direction.EAST)); a.tank.fill(wet(Reg3.LIFT_GAS, 12_000), DO); PumpBE p = (PumpBE) h.getLevel().getBlockEntity(h.absolutePos(new BlockPos(4, 3, 8))); p.cell.set(40_000);
        FlareBE f = put(h, new BlockPos(11, 3, 8), Reg3.FLARE.get()); f.tank.fill(wet(Reg.GAS, 4000), DO); eq(h, 0, f.tank.fill(new FluidStack(Fluids.WATER, 10), DO), "water in the flare");
        h.runAfterDelay(40, () -> { eq(h, 12_000, b.tank.getFluidAmount(), "pumped over"); eq(h, 0, f.tank.getFluidAmount(), "gas left to burn"); check(h, f.cell.getEnergyStored() > 100, "no power from the flare"); h.succeed(); });
    }
    @GameTest(template = "arena") public static void coremeltNeedsItsOwn(GameTestHelper h) {
        TankBE a = put(h, new BlockPos(3, 3, 8), Reg.TANK.get()), b = put(h, new BlockPos(6, 3, 8), Reg.MELT_TANK.get()); eq(h, 0, a.tank.fill(wet(Reg3.COREMELT, 1000), DO), "Coremelt in an ordinary tank"); eq(h, 1000, b.tank.fill(wet(Reg3.COREMELT, 1000), DO), "Coremelt in a Melt Tank");
        var full = new ItemStack(it("melt_bucket")).getCapability(Capabilities.FluidHandler.ITEM); eq(h, 1000, full.fill(wet(Reg3.COREMELT, 1000), DO), "in a Melt Bucket"); check(h, full.getContainer().is(it("coremelt_bucket")), "not a full bucket"); full.drain(1000, DO); check(h, full.getContainer().is(it("melt_bucket")), "the bucket changed kind"); eq(h, 0, new ItemStack(it("melt_bucket")).getCapability(Capabilities.FluidHandler.ITEM).fill(wet(Reg.TARFIRE, 1000), DO), "Tarfire in a Melt Bucket"); Reg3.coremelt(h.getLevel()); h.succeed();
    }
    @GameTest(template = "arena", timeoutTicks = 2400) public static void coremeltCools(GameTestHelper h) {
        for (BlockPos q : BlockPos.betweenClosed(new BlockPos(3, 2, 7), new BlockPos(5, 3, 9))) h.setBlock(q, Blocks.STONE); for (BlockPos q : BlockPos.betweenClosed(new BlockPos(9, 2, 7), new BlockPos(11, 3, 9))) h.setBlock(q, bl("corestone")); BlockPos a = new BlockPos(4, 3, 8), b = new BlockPos(10, 3, 8); for (BlockPos q : List.of(a, b)) h.setBlock(q, Reg3.COREMELT.block().get());
        ServerLevel l = h.getLevel(); for (int k = 0; k < 400; k++) for (BlockPos q : List.of(a, b)) { var s = h.getBlockState(q); if (s.isRandomlyTicking()) s.randomTick(l, h.absolutePos(q), l.random); } check(h, !h.getBlockState(a).is(Reg3.COREMELT.block().get()), "it stays hot on stone"); check(h, h.getBlockState(b).is(Reg3.COREMELT.block().get()), "it cools on Corestone: " + h.getBlockState(b)); h.succeed();
    }
    @GameTest(template = "arena") public static void toolsOfStageThree(GameTestHelper h) {
        ServerLevel l = h.getLevel(); ServerPlayer p = player(h); p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL); p.getInventory().clearContent();
        // the crate moves with what is in it
        BlockPos c = new BlockPos(5, 3, 5); CrateBE b = put(h, c, Reg3.CRATE.get()); b.items.setItem(3, new ItemStack(Items.GOLD_INGOT, 7)); p.setYRot(-90); p.setXRot(0); check(h, SmallBlock.push(l, h.absolutePos(c), p), "the crate won't move"); check(h, l.getBlockEntity(h.absolutePos(c.relative(p.getDirection()))) instanceof CrateBE n && n.items.countItem(Items.GOLD_INGOT) == 7, "gold lost on the way"); check(h, h.getBlockState(c).isAir(), "two crates");
        for (ItemEntity e : l.getEntitiesOfClass(ItemEntity.class, new AABB(h.absolutePos(c)).inflate(3))) check(h, !e.getItem().is(Items.GOLD_INGOT), "gold spilled");
        // the pipe gun lays exactly the way it plans
        ItemStack gun = new ItemStack(it("pipe_gun")); p.setItemInHand(InteractionHand.MAIN_HAND, gun); p.getInventory().add(new ItemStack(it("pipe"), 30)); BlockPos s = new BlockPos(3, 1, 10), e = new BlockPos(9, 1, 12);
        for (BlockPos q : List.of(s, e)) gun.getItem().onItemUseFirst(gun, new UseOnContext(p, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(h.absolutePos(q)), Direction.UP, h.absolutePos(q), false))); int pipes = 0; for (BlockPos q : BlockPos.betweenClosed(new BlockPos(2, 1, 9), new BlockPos(10, 3, 13))) if (h.getBlockState(q).is(bl("pipe"))) pipes++; eq(h, 9, pipes, "pipes laid"); eq(h, 21, has(p.getInventory(), it("pipe")), "pipes left"); h.succeed();
    }
    /** the deep things come only with Heavy Mud and a hard head */
    @GameTest(template = "arena", timeoutTicks = 200) public static void deepDrilling(GameTestHelper h) {
        ServerPlayer p = player(h); RigBE r = rig(h, p, "core_drill", true);
        h.runAfterDelay(60, () -> { check(h, r.ready(), "it isn't up yet"); int[] got = new int[2]; String[] heads = {"ferrotite_drill_head", "saltsteel_pressium_drill_head"};
            for (int t = 0; t < 2; t++) { r.items.setStackInSlot(0, new ItemStack(it(heads[t]))); check(h, r.items.isItemValid(0, new ItemStack(it(heads[t]))), "the drill refuses " + heads[t]); for (int c = 0; c < 40; c++) { r.cell.set(r.cell.getMaxEnergyStored()); r.tanks[RigBE.FEED].fill(wet(Reg3.HEAVY_MUD, 1000), DO); for (int k = 0; k < RigBE.CORE * 3 / 2 + 2; k++) r.serverTick(); for (int k = 1; k <= RigBE.CORES; k++) { if (r.items.getStackInSlot(k).is(it("pitchstone"))) got[t] += r.items.getStackInSlot(k).getCount(); r.items.setStackInSlot(k, ItemStack.EMPTY); } } }
            eq(h, 0, got[0], "Pitchstone with a Ferrotite head"); check(h, got[1] > 3, "only " + got[1] + " Pitchstone in 40 cores"); h.succeed(); });
    }
    @GameTest(template = "arena") public static void everyBucketHasAPage(GameTestHelper h) {
        var all = com.daworld.ironstar.compat.Fills.all(h.getLevel()); for (var q : Reg.LIQUIDS.values()) check(h, all.stream().anyMatch(f -> f.liquid() == q), "nothing says how to fill a bucket with " + q.id());
        for (var f : all) { boolean melt = f.liquid() == Reg3.COREMELT || f.liquid() == Reg6.SUNMELT; check(h, f.empty().is(melt ? it("melt_bucket") : Items.BUCKET), f.liquid().id() + " starts from " + f.empty()); check(h, !f.from().isEmpty(), "no source for " + f.liquid().id()); var c = f.empty().getCapability(Capabilities.FluidHandler.ITEM); eq(h, 1000, c.fill(f.bucketful(), DO), f.liquid().id() + " into its bucket"); check(h, c.getContainer().is(f.full().getItem()), "that gives " + c.getContainer()); }
        h.succeed();
    }
    @GameTest(template = "arena") public static void jeiListGetsOurTabsOnce(GameTestHelper h) {
        try { var t = java.nio.file.Files.createTempFile("tabs", ".ini"); java.nio.file.Files.writeString(t, "minecraft:crafting\r\nminecraft:anvil\r\n");
            check(h, com.daworld.ironstar.compat.JeiOrder.mend(t), "not added"); String s = java.nio.file.Files.readString(t); check(h, s.startsWith("minecraft:crafting\r\nironstar:fill\r\n") && s.endsWith("\r\nminecraft:anvil\r\n") && s.contains("ironstar:bench"), "the list is now " + s);
            check(h, !com.daworld.ironstar.compat.JeiOrder.mend(t), "added twice"); 
            java.nio.file.Files.writeString(t, "[visible]\n\\=minecraft:crafting\n\\=minecraft:anvil\n\\=ironstar:bench\n[hidden]\n\\=ironstar:kiln\n"); check(h, com.daworld.ironstar.compat.JeiOrder.mend(t), "new kind not done"); s = java.nio.file.Files.readString(t);
            check(h, s.startsWith("[visible]\n\\=minecraft:crafting\n\\=ironstar:fill\n") && s.indexOf("ironstar:bench") < s.indexOf("minecraft:anvil") && s.split("ironstar:bench\n", -1).length == 2 && s.endsWith("\\=minecraft:anvil\n[hidden]\n\\=ironstar:kiln\n") && s.split("ironstar:kiln\n", -1).length == 2, "the list is now " + s); java.nio.file.Files.delete(t); } catch (java.io.IOException e) { throw new java.io.UncheckedIOException(e); }
        h.succeed();
    }
}
