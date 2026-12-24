package com.daworld.ironstar.test;

import com.daworld.ironstar.Reg;
import com.daworld.ironstar.IronStar;
import com.daworld.ironstar.block.*;
import com.daworld.ironstar.item.DrillItem;
import com.daworld.ironstar.machine.*;
import com.daworld.ironstar.world.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import static com.daworld.ironstar.test.StageOneTests.*;

/** Headless checks of stage 2: power, lines, tanks, the powered machines, the two rigs and the tools. */
@GameTestHolder(IronStar.MODID)
@PrefixGameTestTemplate(false)
public final class StageTwoTests {
    static final IFluidHandler.FluidAction DO = IFluidHandler.FluidAction.EXECUTE;
    static Item it(String id) { Item i = BuiltInRegistries.ITEM.get(IronStar.rl(id)); if (i == Items.AIR) throw new IllegalStateException("no item " + id); return i; }
    static Block bl(String id) { Block b = BuiltInRegistries.BLOCK.get(IronStar.rl(id)); if (b == Blocks.AIR) throw new IllegalStateException("no block " + id); return b; }
    @SuppressWarnings("unchecked") static <T> T put(GameTestHelper h, BlockPos p, Block b) { h.setBlock(p, b); return (T) h.getLevel().getBlockEntity(h.absolutePos(p)); }
    static void fill(HeatBE m, Fluid f, int n) { eq(h0, n, m.pipes.fill(new FluidStack(f, n), DO), "liquid poured in"); }
    private static GameTestHelper h0;
    static int count(HeatBE m, Item i) { int n = 0; for (int k = m.ins + 1; k < m.items.getSlots(); k++) if (m.items.getStackInSlot(k).is(i)) n += m.items.getStackInSlot(k).getCount(); return n; }
    /** one batch in a powered machine; returns it afterwards */
    static PowerBE batch(GameTestHelper h, String machine, int ticks, Fluid f, int mb, ItemStack slot, ItemStack... in) {
        h0 = h; h.setBlock(MID, Blocks.AIR); PowerBE m = put(h, MID, bl(machine)); m.cell.set(40_000); if (f != null) fill(m, f, mb); if (!slot.isEmpty()) m.items.setStackInSlot(m.ins, slot);
        for (int k = 0; k < in.length; k++) { check(h, m.items.isItemValid(k, in[k]), machine + " refuses " + in[k]); m.items.setStackInSlot(k, in[k]); } run(m, ticks); return m;
    }

    @GameTest(template = "arena") public static void wireMill(GameTestHelper h) {
        PowerBE m = batch(h, "wire_mill", 60, null, 0, ItemStack.EMPTY, new ItemStack(it("seepcopper_ingot"))); eq(h, 4, count(m, it("seepcopper_wire")), "wires"); eq(h, 40_000 - 60 * 30, m.cell.getEnergyStored(), "power left");
        m = batch(h, "wire_mill", 100, Reg.VARNISH.still().get(), 50, ItemStack.EMPTY, new ItemStack(it("seepcopper_wire"), 4)); eq(h, 4, count(m, it("insulated_wire")), "insulated"); eq(h, 0, m.in.getFluidAmount(), "varnish left");
        m = batch(h, "wire_mill", 100, null, 0, ItemStack.EMPTY, new ItemStack(it("chimegold_ingot"))); check(h, count(m, it("chimegold_contact")) == 4, "no contacts from Chimegold");
        h.succeed();
    }
    /** what a Timeless Rune of Starwrought does to our machines: a batch a tick */
    @GameTest(template = "arena") public static void hurriedMachinesFinishAtOnce(GameTestHelper h) {
        PowerBE m = batch(h, "powered_crusher", 0, null, 0, ItemStack.EMPTY, new ItemStack(Items.RAW_IRON, 8)); Runnable r = h.getLevel().getCapability(HeatBE.TIMELESS, m.getBlockPos()); check(h, r != null, "a rune can't find it");
        for (int k = 0; k < 3; k++) { r.run(); m.serverTick(); } int three = m.items.getStackInSlot(0).getCount(); eq(h, 5, three, "raw iron left after three hurried ticks"); m.serverTick(); eq(h, three, m.items.getStackInSlot(0).getCount(), "without the rune it takes its time"); h.succeed();
    }
    @GameTest(template = "arena") public static void crusherAndCapacitor(GameTestHelper h) {
        PowerBE m = batch(h, "powered_crusher", 120, null, 0, ItemStack.EMPTY, new ItemStack(Items.RAW_IRON)); int slow = count(m, it("iron_dust")); check(h, slow > 0, "no iron dust, " + m.status());
        m = batch(h, "powered_crusher", 60, null, 0, new ItemStack(it("capacitor")), new ItemStack(Items.RAW_IRON)); eq(h, slow, count(m, it("iron_dust")), "with a Capacitor, in half the time"); eq(h, 40_000 - 60 * 100, m.cell.getEnergyStored(), "power left with a Capacitor");;
        m = batch(h, "powered_crusher", 100, null, 0, ItemStack.EMPTY, new ItemStack(it("singing_quartz"))); eq(h, 2, count(m, it("hum_dust")), "hum dust");
        m.cell.set(0); m.items.setStackInSlot(0, new ItemStack(Items.RAW_IRON)); run(m, 5); eq(h, HeatBE.Status.NO_POWER, m.status(), "without power");
        h.succeed();
    }
    @GameTest(template = "arena") public static void pressAndWasher(GameTestHelper h) {
        PowerBE m = batch(h, "circuit_press", 160, null, 0, ItemStack.EMPTY, new ItemStack(it("blank_board")), new ItemStack(it("vacuum_valve"), 2), new ItemStack(Items.REDSTONE, 2), new ItemStack(it("seepcopper_wire"), 2)); eq(h, 2, count(m, it("valve_board")), "boards");
        m = batch(h, "ore_washer", 120, Reg.BRINE.still().get(), 200, ItemStack.EMPTY, new ItemStack(Items.RAW_IRON)); eq(h, HeatBE.Status.NO_FILTER, m.status(), "without a filter"); eq(h, 200, m.in.getFluidAmount(), "brine used without a filter");
        m = batch(h, "ore_washer", 120, Reg.BRINE.still().get(), 200, new ItemStack(it("filter")), new ItemStack(Items.RAW_IRON)); eq(h, 2, count(m, it("iron_dust")), "washed"); eq(h, 1, m.items.getStackInSlot(m.ins).getDamageValue(), "filter wear");
        m = batch(h, "ore_washer", 160, Reg.BITE.still().get(), 200, new ItemStack(it("filter")), new ItemStack(Items.RAW_COPPER)); eq(h, 3, count(m, it("copper_dust")), "washed in Bite");
        h.succeed();
    }
    /** every stage 2 recipe of the kiln, by its result */
    @GameTest(template = "arena") public static void kilnRecipes(GameTestHelper h) {
        var l = h.getLevel(); int n = 0;
        for (var r : Making.all(l, Making.Kind.KILN)) {
            Making m = r.value(); check(h, m.in().size() <= 3 && m.liquids().size() <= 2, r.id() + " is too big for the kiln"); check(h, !m.result().isEmpty() || !m.pours().isEmpty(), r.id() + " makes nothing"); n++;
        }
        check(h, n >= 11, "only " + n + " kiln recipes");
        for (var k : new Object[][]{{Making.Kind.CRUCIBLE, 1}, {Making.Kind.WIRE, 3}, {Making.Kind.PRESS, 4}, {Making.Kind.WASHER, 1}, {Making.Kind.GRINDER, 1}}) for (var r : Making.all(l, (Making.Kind) k[0])) check(h, k[0] == Making.Kind.CRUCIBLE || r.value().in().size() <= (int) k[1] && r.value().liquids().size() <= 1, r.id() + " doesn't fit its machine");
        h.succeed();
    }
    @GameTest(template = "arena") public static void powerFlows(GameTestHelper h) {
        GeneratorBE g = put(h, new BlockPos(3, 3, 8), bl("burner_generator")); g.items.setStackInSlot(1, new ItemStack(Items.COAL, 2)); PowerBE far = put(h, new BlockPos(11, 3, 8), bl("powered_crusher")), by = put(h, new BlockPos(3, 3, 7), bl("wire_mill"));
        for (int x = 4; x < 11; x++) h.setBlock(new BlockPos(x, 3, 8), bl("insulated_wire")); for (int x = 4; x < 11; x++) { BlockPos a = h.absolutePos(new BlockPos(x, 3, 8)); h.getLevel().setBlockAndUpdate(a, Block.updateFromNeighbourShapes(h.getLevel().getBlockState(a), h.getLevel(), a)); }
        h.runAfterDelay(40, () -> {
            int a = far.cell.getEnergyStored(), b = by.cell.getEnergyStored(); check(h, a > 0, "no power at the end of the wire"); check(h, b > 0, "no power next door"); check(h, a + b + g.cell.getEnergyStored() <= 42 * 60, "power out of nowhere: " + (a + b));
            var before = a; h.setBlock(new BlockPos(7, 3, 8), Blocks.AIR); h.runAfterDelay(10, () -> { check(h, far.cell.getEnergyStored() <= before + 60, "power through a cut wire"); h.succeed(); });
        });
    }
    @GameTest(template = "arena") public static void generatorBurns(GameTestHelper h) {
        h0 = h; GeneratorBE g = put(h, MID, bl("burner_generator")); fill(g, Reg.CRUDE.still().get(), 50); run(g, 200); eq(h, 150 * 60, g.cell.getEnergyStored(), "power from 50 mB of oil"); eq(h, 0, g.in.getFluidAmount(), "oil left");
        ItemStack d = new ItemStack(it("powered_drill")); check(h, g.items.isItemValid(0, d), "the generator refuses the drill"); g.items.setStackInSlot(0, d); run(g, 18); check(h, DrillItem.charge(g.items.getStackInSlot(0)) >= 8_000, "the drill didn't charge: " + DrillItem.charge(g.items.getStackInSlot(0)));
        CompoundTag t = g.saveWithoutMetadata(h.getLevel().registryAccess()); GeneratorBE c = new GeneratorBE(g.getBlockPos(), g.getBlockState()); c.loadWithComponents(t, h.getLevel().registryAccess()); eq(h, g.cell.getEnergyStored(), c.cell.getEnergyStored(), "power after loading"); h.succeed();
    }
    @GameTest(template = "arena") public static void pipesPull(GameTestHelper h) {
        TankBE a = put(h, new BlockPos(3, 3, 8), Reg.TANK.get()), b = put(h, new BlockPos(9, 3, 8), Reg.TANK.get()); a.tank.fill(new FluidStack(Reg.TAR.still().get(), 10_000), DO); ServerLevel l = h.getLevel();
        for (int x = 4; x < 9; x++) h.setBlock(new BlockPos(x, 3, 8), bl("pipe")); for (int x = 4; x < 9; x++) { BlockPos p = h.absolutePos(new BlockPos(x, 3, 8)); l.setBlockAndUpdate(p, Block.updateFromNeighbourShapes(l.getBlockState(p), l, p)); }
        BlockPos p = h.absolutePos(new BlockPos(4, 3, 8)); eq(h, DuctBlock.End.JOIN, l.getBlockState(p).getValue(DuctBlock.END.get(Direction.WEST)), "pipe end at the tank"); int full = b.tank.getFluidAmount(); eq(h, 0, full, "it already flows");
        l.setBlockAndUpdate(p, l.getBlockState(p).setValue(DuctBlock.END.get(Direction.WEST), DuctBlock.End.PULL));
        h.succeedWhen(() -> { eq(h, 10_000, a.tank.getFluidAmount() + b.tank.getFluidAmount(), "tar in both tanks"); check(h, b.tank.getFluidAmount() > 500, "nothing came through: " + b.tank.getFluidAmount()); });
    }
    @GameTest(template = "arena") public static void tanksJoin(GameTestHelper h) {
        ServerLevel l = h.getLevel(); BlockPos o = new BlockPos(6, 3, 6); for (int k = 0; k < 8; k++) { TankBE t = put(h, o.offset(k & 1, k >> 1 & 1, k >> 2), Reg.TANK.get()); if (k == 0) t.tank.fill(new FluidStack(Fluids.WATER, 5000), DO); TankBE.join(l, h.absolutePos(o.offset(k & 1, k >> 1 & 1, k >> 2))); }
        TankBE head = ((TankBE) l.getBlockEntity(h.absolutePos(o.offset(1, 1, 1)))).head(); eq(h, 8 * 16_000, head.tank.getCapacity(), "room in 2x2x2"); eq(h, 5000, head.tank.getFluidAmount(), "water after joining");
        head.tank.fill(new FluidStack(Fluids.WATER, 200_000), DO); eq(h, 128_000, head.tank.getFluidAmount(), "a full tank"); l.destroyBlock(h.absolutePos(o.offset(1, 1, 1)), false); int sum = 0; for (int k = 0; k < 7; k++) sum += ((TankBE) l.getBlockEntity(h.absolutePos(o.offset(k & 1, k >> 1 & 1, k >> 2)))).tank.getFluidAmount(); eq(h, 7 * 16_000, sum, "water after breaking one"); h.succeed();
    }

    static RigBE rig(GameTestHelper h, ServerPlayer p, String id, boolean parts) {
        h.setBlock(new BlockPos(8, 4, 5), Reg.CONTROLLER.get().defaultBlockState().setValue(HeatBlock.FACING, Direction.NORTH)); RigBE r = (RigBE) h.getLevel().getBlockEntity(h.absolutePos(new BlockPos(8, 4, 5)));
        if (parts) for (Rig q : Rig.values()) if (q.getSerializedName().equals(id)) q.parts().forEach(s -> p.getInventory().add(s.copy())); r.build(p, id); return r;
    }
    static int shells(GameTestHelper h) { int n = 0; for (BlockPos q : BlockPos.betweenClosed(h.absolutePos(new BlockPos(5, 4, 4)), h.absolutePos(new BlockPos(11, 10, 13)))) if (h.getLevel().getBlockState(q).is(Reg.RIG_SHELL.get())) n++; return n; }
    @GameTest(template = "arena", timeoutTicks = 300) public static void coreDrill(GameTestHelper h) {
        ServerPlayer p = player(h); RigBE r = rig(h, p, "core_drill", false); check(h, r.rig() == null, "raised without parts"); r = rig(h, p, "core_drill", true); eq(h, Rig.CORE_DRILL, r.rig(), "the rig"); eq(h, 0, has(p.getInventory(), it("machine_casing")), "casings left"); RigBE q = r;
        h.runAfterDelay(60, () -> {
            check(h, q.ready(), "it isn't up yet"); int whole = shells(h); check(h, whole > 25, "only " + whole + " pieces"); q.cell.set(200_000); q.items.setStackInSlot(0, new ItemStack(it("ferrotite_drill_head"))); q.tanks[RigBE.FEED].fill(new FluidStack(Reg.MUD.still().get(), 1000), DO);
            for (int k = 0; k < RigBE.CORE * 5; k++) q.serverTick(); int got = 0; for (int k = 1; k <= RigBE.CORES; k++) got += q.items.getStackInSlot(k).getCount(); check(h, got > 4 || q.status() == HeatBE.Status.FULL, "it drilled nothing: " + q.status()); check(h, q.tanks[RigBE.FEED].getFluidAmount() <= 900, "no mud used"); check(h, q.items.getStackInSlot(0).getDamageValue() > 0, "the head doesn't wear");
            p.getInventory().clearContent(); q.fold(p); eq(h, 0, shells(h), "pieces after packing up"); eq(h, 6, has(p.getInventory(), it("machine_casing")), "casings back"); eq(h, 12, has(p.getInventory(), it("rigsteel_rod")), "rods back"); check(h, q.rig() == null, "still a rig"); h.succeed();
        });
    }
    @GameTest(template = "arena", timeoutTicks = 300) public static void breakingARig(GameTestHelper h) {
        ServerPlayer p = player(h); RigBE r = rig(h, p, "pumpjack", true); eq(h, Rig.PUMPJACK, r.rig(), "the rig");
        h.runAfterDelay(60, () -> { check(h, r.ready() && shells(h) > 40, "it isn't up: " + shells(h)); boolean oil = ChunkPos.rangeClosed(new ChunkPos(r.getBlockPos()), 1).anyMatch(c -> Deposits.amount(h.getLevel(), c, Deposits.SHALLOW_OIL) > 0); eq(h, oil ? HeatBE.Status.NO_LIQUID : HeatBE.Status.DRY, r.status(), oil ? "over oil, without mud" : "over no oil"); h.getLevel().destroyBlock(h.absolutePos(new BlockPos(8, 4, 6)), false); eq(h, 0, shells(h), "pieces after breaking one"); check(h, r.rig() == null, "still a rig");
            int n = 0; for (ItemEntity e : h.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(r.getBlockPos()).inflate(8))) if (e.getItem().is(it("rigsteel_rod"))) n += e.getItem().getCount(); check(h, n > 0 && n <= 16, n + " rods came back"); h.succeed(); });
    }
    @GameTest(template = "arena", timeoutTicks = 300) public static void blockedRig(GameTestHelper h) {
        ServerPlayer p = player(h); h.setBlock(new BlockPos(8, 6, 7), Blocks.STONE); RigBE r = rig(h, p, "core_drill", true); check(h, r.rig() == null, "raised through stone"); eq(h, 6, has(p.getInventory(), it("machine_casing")), "casings"); eq(h, 1, r.blocked(Rig.CORE_DRILL).size(), "blocks in the way"); h.succeed();
    }
    /** a pumpjack where there is oil, far from the test's own floor */
    @GameTest(template = "arena", timeoutTicks = 500) public static void pumpjack(GameTestHelper h) {
        ServerLevel l = h.getLevel(); ChunkPos at = null; for (int r = 20; r < 120 && at == null; r++) for (int z = 20; z < 120; z++) { ChunkPos c = new ChunkPos(r, z); if (Deposits.amount(l, c, Deposits.SHALLOW_OIL) > 50) { at = c; break; } } check(h, at != null, "no oil within 100 chunks"); ChunkPos c = at;
        for (int x = -1; x < 2; x++) for (int z = -1; z < 2; z++) l.setChunkForced(c.x + x, c.z + z, true); BlockPos o = c.getMiddleBlockPosition(150); l.setBlockAndUpdate(o, Reg.CONTROLLER.get().defaultBlockState().setValue(HeatBlock.FACING, Direction.NORTH)); RigBE r = (RigBE) l.getBlockEntity(o);
        ServerPlayer p = player(h); Rig.PUMPJACK.parts().forEach(s -> p.getInventory().add(s.copy())); r.build(p, "pumpjack"); eq(h, Rig.PUMPJACK, r.rig(), "the rig"); r.cell.set(200_000);
        BlockPos port = Rig.PUMPJACK.cell(o, Direction.NORTH, 18), side = null; for (Direction d : Direction.Plane.HORIZONTAL) if (l.getBlockState(port.relative(d)).isAir()) { BlockPos q = port.relative(d); int n = 0; for (int k = 0; k < 105; k++) if (Rig.PUMPJACK.cell(o, Direction.NORTH, k).equals(q)) n++; if (n == 0) side = q; } BlockPos tank = side; l.setBlockAndUpdate(tank, Reg.TANK.get().defaultBlockState());
        h.runAfterDelay(80, () -> { check(h, r.ready(), "it isn't up yet"); eq(h, HeatBE.Status.NO_LIQUID, r.status(), "before the mud"); r.tanks[RigBE.FEED].fill(new FluidStack(Reg.MUD.still().get(), 4000), DO); int was = Deposits.left(l, c, Deposits.SHALLOW_OIL);
            h.runAfterDelay(300, () -> { int oil = ((TankBE) l.getBlockEntity(tank)).tank.getFluidAmount() + r.tanks[RigBE.OIL].getFluidAmount(); check(h, oil >= 1000, "only " + oil + " mB of oil, " + r.status()); check(h, ((TankBE) l.getBlockEntity(tank)).tank.getFluidAmount() > 0, "nothing out of the port"); check(h, r.tanks[RigBE.BRINE].getFluidAmount() > 0 && r.tanks[RigBE.SEEP].getFluidAmount() > 0, "no brine or seep"); int now = Deposits.left(l, c, Deposits.SHALLOW_OIL); check(h, now < was && was - now <= oil / 1000 + 1, "the field went from " + was + " to " + now);
                r.fold(p); l.setBlockAndUpdate(o, Blocks.AIR.defaultBlockState()); l.setBlockAndUpdate(tank, Blocks.AIR.defaultBlockState()); for (int x = -1; x < 2; x++) for (int z = -1; z < 2; z++) l.setChunkForced(c.x + x, c.z + z, false); h.succeed(); }); });
    }
    /** all four ways round, every cell leads back to the front */
    @GameTest(template = "arena") public static void rigCells(GameTestHelper h) {
        for (Rig r : new Rig[]{Rig.CORE_DRILL, Rig.PUMPJACK}) for (Direction d : Direction.Plane.HORIZONTAL) { check(h, r.cell(MID, d, 1).equals(MID), "cell 1"); for (int n = 0; n < r.cells(); n++) { BlockPos q = r.cell(MID, d, n); check(h, r.front(q, d, n).equals(MID), r + " cell " + n); if (n != 1 && r.solid(n)) check(h, !r.shape(n, d).isEmpty(), "no shape for " + r + " " + n); } } h.succeed();
    }
    @GameTest(template = "arena", timeoutTicks = 300) public static void conveyor(GameTestHelper h) {
        ServerLevel l = h.getLevel(); ChestBlockEntity a = put(h, new BlockPos(3, 2, 8), Blocks.CHEST), b; a.setItem(0, new ItemStack(Items.IRON_INGOT, 12));
        for (int x = 4; x < 9; x++) h.setBlock(new BlockPos(x, 2, 8), bl("conveyor").defaultBlockState().setValue(HeatBlock.FACING, Direction.EAST)); b = put(h, new BlockPos(9, 2, 8), Blocks.CHEST); h.setBlock(new BlockPos(4, 1, 8), Blocks.STONE);
        h.succeedWhen(() -> eq(h, 12, b.countItem(Items.IRON_INGOT), "iron at the other end"));
    }
    @GameTest(template = "arena") public static void tarfireAndWater(GameTestHelper h) {
        h.setBlock(MID.below(), Blocks.STONE); h.setBlock(MID, BuiltInRegistries.BLOCK.get(IronStar.rl("tarfire"))); h.setBlock(MID.above(), Blocks.WATER); h.setBlock(MID.offset(3, -1, 0), Blocks.OAK_PLANKS);
        h.runAfterDelay(40, () -> { h.assertBlockPresent(bl("cinder_crust"), MID); h.assertBlockPresent(Blocks.OAK_PLANKS, MID.offset(3, -1, 0)); h.succeed(); });
    }
    @GameTest(template = "arena") public static void depositsAndLoot(GameTestHelper h) {
        ServerLevel l = h.getLevel(); for (var id : new net.minecraft.resources.ResourceLocation[]{Deposits.GAS, Deposits.PRESSIUM}) { int n = 0; ChunkPos one = null; for (int x = 0; x < 100; x++) for (int z = 0; z < 100; z++) if (Deposits.amount(l, new ChunkPos(x, z), id) > 0) { n++; one = new ChunkPos(x, z); } check(h, n > 60 && n < 2500, id + " in " + n + " of 10000 chunks"); int a = Deposits.left(l, one, id); Drawn.of(l).take(id, one, 1); eq(h, a - 1, Deposits.left(l, one, id), "left after taking one"); }
        for (String s : new String[]{"core_drill/water", "core_drill/mud"}) check(h, l.getServer().reloadableRegistries().getLootTable(ResourceKey.create(Registries.LOOT_TABLE, IronStar.rl(s))) != net.minecraft.world.level.storage.loot.LootTable.EMPTY, "no loot table " + s); h.succeed();
    }
    @GameTest(template = "arena") public static void drillDigs(GameTestHelper h) {
        ServerPlayer p = player(h); ItemStack d = new ItemStack(it("powered_drill")); d.set(Reg.CHARGE.get(), 100_000); d.set(Reg.WIDE.get(), true); p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, d); for (BlockPos q : BlockPos.betweenClosed(MID.offset(-1, -1, 0), MID.offset(1, 1, 1))) h.setBlock(q, Blocks.STONE);
        BlockPos a = h.absolutePos(MID); p.moveTo(a.getX() + .5, a.getY() - 1, a.getZ() - 2.5, 0, 0); p.setYRot(0); p.setXRot(0); p.gameMode.destroyBlock(a); int left = 0; for (BlockPos q : BlockPos.betweenClosed(MID.offset(-1, -1, 0), MID.offset(1, 1, 1))) if (h.getBlockState(q).is(Blocks.STONE)) left++; eq(h, 9, left, "stone left of 18"); eq(h, 100_000 - 9 * DrillItem.COST, DrillItem.charge(p.getMainHandItem()), "charge"); h.succeed();
    }
}
