package com.daworld.starwrought.test;

import com.daworld.starwrought.Starwrought;
import com.daworld.starwrought.Reg;
import com.daworld.starwrought.gear.Gear;
import com.daworld.starwrought.gear.Relics;
import com.daworld.starwrought.machine.*;
import com.daworld.starwrought.recipe.ForgeRecipe;
import com.daworld.starwrought.recipe.MakeRecipe;
import com.daworld.starwrought.singularity.Kind;
import com.daworld.starwrought.singularity.Worth;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.List;

import static com.daworld.starwrought.test.MachineTests.*;

/** Headless checks of the mid and late machines, singularities and cosmic gear. */
@GameTestHolder(Starwrought.MODID)
@PrefixGameTestTemplate(false)
public final class LateTests {
    static void full(MachineBE m) { m.energy.set(m.energy.getMaxEnergyStored()); }
    static ResourceLocation late(String p) { return Starwrought.rl(p); }

    /** our own results and ingredients all exist, and every singularity can be pressed */
    @GameTest(template = "arena") public static void lateRecipesAreWhole(GameTestHelper h) {
        var rm = h.getLevel().getRecipeManager();
        for (MakeRecipe.Kind k : MakeRecipe.Kind.values()) for (var r : rm.getAllRecipesFor(Reg.MAKE.get(k).get())) if (r.value().result().map(i -> i.getNamespace().equals(Starwrought.MODID)).orElse(true)) {
            check(h, r.value().out().isEmpty() == (k == MakeRecipe.Kind.FUELING), r.id() + " makes " + r.value().out());
            check(h, r.value().possible(), r.id() + " can't be made");
        }
        for (var r : rm.getAllRecipesFor(Reg.FORGING.get())) for (int k = 0; k < 81; k++) if (!r.value().at(k).isEmpty()) check(h, !r.value().at(k).hasNoItems(), r.id() + " slot " + k);
        h.succeed();
    }
    @GameTest(template = "arena") public static void cellsJoin(GameTestHelper h) {
        CellBE[] c = new CellBE[3]; for (int i = 0; i < 3; i++) c[i] = place(h, Reg.CELL.get(), MID.east(i), Direction.NORTH);
        IEnergyStorage e = h.getLevel().getCapability(Capabilities.EnergyStorage.BLOCK, c[2].getBlockPos(), Direction.UP);
        eq(h, 3 * CellBE.CAP, e.getMaxEnergyStored(), "room of three"); eq(h, 9_000_001, e.receiveEnergy(9_000_001, false), "taken in"); eq(h, 9_000_001, e.getEnergyStored(), "held");
        check(h, Math.abs(c[0].energy.getEnergyStored() - 3_000_000) <= 1, "first cell holds " + c[0].energy.getEnergyStored());
        eq(h, 6_000_000 - 1, e.receiveEnergy(Integer.MAX_VALUE, false), "filled up"); eq(h, 3_000_000, e.extractEnergy(3_000_000, false), "taken out");
        var drops = net.minecraft.world.level.block.Block.getDrops(c[1].getBlockState(), h.getLevel(), c[1].getBlockPos(), c[1]); eq(h, 4_000_000, drops.get(0).get(Reg.STORED.get()), "power in the dropped cell");
        h.getLevel().removeBlock(c[1].getBlockPos(), false);
        IEnergyStorage left = h.getLevel().getCapability(Capabilities.EnergyStorage.BLOCK, c[0].getBlockPos(), Direction.UP); eq(h, CellBE.CAP, left.getMaxEnergyStored(), "room of the one left"); eq(h, 4_000_000, left.getEnergyStored(), "power of the one left"); eq(h, 4_000_000, e.getEnergyStored(), "power of the other");
        CellBE back = place(h, Reg.CELL.get(), MID.east(1), Direction.NORTH); back.applyComponentsFromItemStack(drops.get(0)); back.onLoad(); eq(h, 12_000_000, e.getEnergyStored(), "power once it's back"); h.succeed();
    }
    @GameTest(template = "arena") public static void cellPushesAndCharges(GameTestHelper h) {
        CellBE c = place(h, Reg.CELL.get(), MID, Direction.NORTH); c.energy.set(100_000); SieveBE s = place(h, Reg.SIEVE.get(), MID.above(), Direction.NORTH);
        run(c, 3); eq(h, 0, s.energy.getEnergyStored(), "pushed without an Output side"); c.setSide(Port.Side.TOP, Port.OUTPUT);
        IEnergyStorage top = h.getLevel().getCapability(Capabilities.EnergyStorage.BLOCK, c.getBlockPos(), Direction.UP); check(h, top.canExtract() && !top.canReceive() && top.receiveEnergy(10, false) == 0, "Output side takes power");
        run(c, 3); eq(h, 1200, s.energy.getEnergyStored(), "power in the sieve"); eq(h, 98_800, c.energy.getEnergyStored(), "power left");
        c.setSide(Port.Side.TOP, Port.OFF); check(h, h.getLevel().getCapability(Capabilities.EnergyStorage.BLOCK, c.getBlockPos(), Direction.UP) == null, "Off side connects"); h.succeed();
    }
    @GameTest(template = "arena") public static void fuserMelts(GameTestHelper h) {
        FuserBE m = place(h, Reg.FUSER.get(), MID, Direction.NORTH); full(m);
        for (Item i : new Item[]{Items.GOLD_INGOT, Reg.ALLOY.get(), Items.DIAMOND}) { ItemStack left = new ItemStack(i, i == Items.DIAMOND ? 3 : 7); for (int k = 0; k < 3; k++) left = m.automation.insertItem(k, left, false); check(h, left.isEmpty(), "kept out " + left); }
        eq(h, 5, m.automation.insertItem(0, new ItemStack(Items.IRON_INGOT, 5), false).getCount(), "iron where gold is");
        run(m, 200); eq(h, 2, held(m, Reg.STELLAR.get()), "alloy after one round"); run(m, 1000); eq(h, 6, held(m, Reg.STELLAR.get()), "alloy at the end"); eq(h, 1, held(m, Items.GOLD_INGOT), "gold left"); eq(h, 1, held(m, Reg.ALLOY.get()), "star alloy left"); eq(h, 0, held(m, Items.DIAMOND), "diamonds left"); eq(h, MachineBE.Status.IDLE, m.status(), "status"); h.succeed();
    }
    @GameTest(template = "arena") public static void foundryWorksInBulk(GameTestHelper h) {
        FoundryBE m = built(h, Reg.FOUNDRY.get(), Direction.EAST);
        m.items.setStackInSlot(0, new ItemStack(Items.RAW_COPPER, 40)); m.items.setStackInSlot(1, new ItemStack(Items.GOLD_INGOT, 20)); m.items.setStackInSlot(2, new ItemStack(Reg.ALLOY.get(), 20)); m.items.setStackInSlot(3, new ItemStack(Items.DIAMOND, 10)); m.items.setStackInSlot(4, new ItemStack(Items.SAND, 5));
        run(m, 100); eq(h, 16, held(m, Reg.STELLAR.get()), "alloys in one round"); eq(h, 16, held(m, Items.COPPER_INGOT), "copper in one round"); eq(h, 5, held(m, Items.GLASS), "glass"); eq(h, 24, held(m, Items.RAW_COPPER), "ore left");
        full(m); run(m, 400); eq(h, 20, held(m, Reg.STELLAR.get()), "alloys in all"); eq(h, 40, held(m, Items.COPPER_INGOT), "copper in all"); eq(h, 0, held(m, Items.DIAMOND), "diamonds left"); h.succeed();
    }
    @GameTest(template = "arena", timeoutTicks = 160) public static void salvageGathersAndSorts(GameTestHelper h) {
        SalvageBE m = built(h, Reg.SALVAGE.get(), Direction.NORTH); var l = h.getLevel(); BlockPos out = m.casings().get(0).pos(), out2 = m.casings().get(2).pos();
        l.setBlock(out, Reg.MID.hatch().get().defaultBlockState().setValue(HatchBlock.PORT, Port.OUTPUT), 3); l.setBlock(out2, Reg.MID.hatch().get().defaultBlockState().setValue(HatchBlock.PORT, Port.OUTPUT), 3); check(h, m.look(), "hatches broke it: " + m.missing());
        BlockPos a = null, b = null; for (Direction d : Direction.Plane.HORIZONTAL) { if (!m.isPart(out.relative(d))) a = out.relative(d); if (!m.isPart(out2.relative(d))) b = out2.relative(d); }
        l.setBlock(a, Blocks.CHEST.defaultBlockState(), 3); l.setBlock(b, Blocks.CHEST.defaultBlockState(), 3); ChestBlockEntity ca = (ChestBlockEntity) l.getBlockEntity(a), cb = (ChestBlockEntity) l.getBlockEntity(b);
        ca.setItem(0, new ItemStack(Items.BONE)); cb.setItem(0, new ItemStack(Items.STRING)); m.items.setStackInSlot(0, new ItemStack(Items.BONE)); m.items.setStackInSlot(1, new ItemStack(Items.STRING));
        for (Item i : new Item[]{Items.BONE, Items.STRING, Items.DIRT}) { ItemEntity e = new ItemEntity(l, m.getBlockPos().getX() + 5.5, m.getBlockPos().getY() + 1, m.getBlockPos().getZ() + .5, new ItemStack(i, 12), 0, 0, 0); l.addFreshEntity(e); }
        h.runAfterDelay(140, () -> {
            check(h, ca.countItem(Items.BONE) > 1, "nothing came: " + m.status() + ", holds " + out(m) + ", near " + l.getEntitiesOfClass(ItemEntity.class, new net.minecraft.world.phys.AABB(m.getBlockPos()).inflate(16)).stream().map(e -> e.getItem() + " age " + e.getAge() + " at " + e.blockPosition()).toList());
            eq(h, 13, ca.countItem(Items.BONE), "bones in the bone chest"); eq(h, 13, cb.countItem(Items.STRING), "string in the string chest"); eq(h, 0, ca.countItem(Items.STRING) + cb.countItem(Items.BONE), "in the wrong chest");
            eq(h, 1, l.getEntitiesOfClass(ItemEntity.class, new net.minecraft.world.phys.AABB(m.getBlockPos()).inflate(12), e -> e.getItem().is(Items.DIRT)).size(), "dirt the filter leaves alone"); h.succeed();
        });
    }
    @GameTest(template = "arena") public static void collectorGathers(GameTestHelper h) {
        CollectorBE m = place(h, Reg.COLLECTOR.get(), MID, Direction.NORTH); run(m, 100); eq(h, MachineBE.Status.NO_POWER, m.status(), "status without power"); full(m); run(m, 599); eq(h, 0, held(m, Reg.MATTER_ITEM.get()), "too early"); run(m, 1); eq(h, 1, held(m, Reg.MATTER_ITEM.get()), "Void Matter"); h.succeed();
    }
    /** clears a room in the middle of a kept-loaded chunk of another dimension, and puts a machine there */
    @SuppressWarnings("unchecked") static <T extends MachineBE> T elsewhere(GameTestHelper h, net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dim, com.daworld.starwrought.machine.MachineBlock b, int chunk) {
        var l = h.getLevel().getServer().getLevel(dim); check(h, l != null, "there is no " + dim.location()); l.setChunkForced(chunk, chunk, true); l.getChunk(chunk, chunk);
        BlockPos at = new BlockPos(chunk * 16 + 8, 60, chunk * 16 + 8);
        for (BlockPos q : BlockPos.betweenClosed(at.offset(-7, -1, -7), at.offset(7, 9, 7))) l.setBlock(q, (q.getY() == 59 ? Blocks.OBSIDIAN : Blocks.AIR).defaultBlockState(), 2);
        l.setBlock(at, b.defaultBlockState().setValue(com.daworld.starwrought.machine.MachineBlock.FACING, Direction.NORTH), 3);
        T m = (T) l.getBlockEntity(at); if (m instanceof MultiBE u) { u.build(player(h, GameType.CREATIVE)); check(h, u.look(), "didn't form in " + dim.location() + ": " + u.missing()); }
        full(m); return m;
    }
    /** the drill works by itself in that dimension, and brings up everything on its list there and nothing else */
    static void drillsIn(GameTestHelper h, net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dim) {
        DrillBE m = elsewhere(h, dim, Reg.DRILL.get(), 4);
        firstDrop(h, m, dim, 230);
    }
    /** the chunks around it load in the background, so its first job may start late; it has 600 ticks */
    static void firstDrop(GameTestHelper h, DrillBE m, net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dim, int wait) {
        h.runAfterDelay(wait, () -> {
            if (out(m) == 0 && m.status() == MachineBE.Status.WORKING && h.getTick() < 600) { firstDrop(h, m, dim, 10); return; }
            check(h, out(m) > 0 && m.status() == MachineBE.Status.WORKING, "after 230 ticks of the game: " + m.status() + ", holds " + out(m));
            java.util.Map<String, Integer> times = new java.util.TreeMap<>(); java.util.Set<String> want = new java.util.TreeSet<>();
            var r = m.ground().orElseThrow(); eq(h, dim.location(), r.dimension().orElse(null), "list used"); for (var d : r.drops()) { check(h, d.get().isPresent() || !net.neoforged.fml.ModList.get().isLoaded(d.item().getNamespace()), "unknown item " + d.item()); if (d.get().isPresent()) want.add(d.item().toString()); }
            for (int i = 0; i < 3000; i++) {
                for (int k = m.ins; k < m.ins + m.outs; k++) m.items.setStackInSlot(k, ItemStack.EMPTY);
                full(m); run(m, m.ground().get().time());
                for (int k = m.ins; k < m.ins + m.outs; k++) if (!m.items.getStackInSlot(k).isEmpty()) times.merge(BuiltInRegistries.ITEM.getKey(m.items.getStackInSlot(k).getItem()).toString(), 1, Integer::sum);
            }
            System.out.println("DRILLED in " + dim.location() + ", times out of 3000: " + times);
            Integer relics = times.remove("starwrought:fallen_core"); eq(h, 1, relics == null ? 0 : relics, "relics in " + 3000 * m.ground().get().time() + " ticks of work"); eq(h, want, times.keySet(), "kinds of items"); ((net.minecraft.server.level.ServerLevel) m.getLevel()).setChunkForced(4, 4, false); h.succeed();
        });
    }
    @GameTest(template = "arena", timeoutTicks = 800) public static void drillsInTheNether(GameTestHelper h) { drillsIn(h, net.minecraft.world.level.Level.NETHER); }
    @GameTest(template = "arena", timeoutTicks = 800) public static void drillsInTheEnd(GameTestHelper h) { drillsIn(h, net.minecraft.world.level.Level.END); }
    @GameTest(template = "arena") public static void collectorIsFasterInTheEnd(GameTestHelper h) {
        CollectorBE m = elsewhere(h, net.minecraft.world.level.Level.END, Reg.COLLECTOR.get(), 8); run(m, 299); eq(h, 0, held(m, Reg.MATTER_ITEM.get()), "too early"); run(m, 1); eq(h, 1, held(m, Reg.MATTER_ITEM.get()), "Void Matter after 300 ticks");
        ((net.minecraft.server.level.ServerLevel) m.getLevel()).setChunkForced(8, 8, false); h.succeed();
    }
    static double worth(GameTestHelper h, net.minecraft.world.level.ItemLike i) { Worth w = Worth.of(h.getLevel(), new ItemStack(i)); return w == null ? 0 : w.points(); }
    static Item made(Kind k, int step) { return Reg.KINDS.get(k).get(step).get(); }
    /** runs a press with its power kept up, and hands it more of an item whenever it runs low */
    static void feed(PressBE m, Item i, int ticks) { for (int t = 0; t < ticks; t++) { if (t % 100 == 0) full(m); if (i != null && m.items.getStackInSlot(0).getCount() < 32) m.items.setStackInSlot(0, new ItemStack(i, 64)); m.serverTick(); } }
    @GameTest(template = "arena") public static void thingsHaveAWorth(GameTestHelper h) {
        eq(h, 1., worth(h, Items.COBBLESTONE), "cobble"); eq(h, 9., worth(h, Items.IRON_BLOCK), "iron block"); eq(h, 72., worth(h, Items.DIAMOND_BLOCK), "diamond block, 9 times 8"); eq(h, .1, worth(h, Items.IRON_NUGGET), "nugget");
        eq(h, .5, worth(h, Items.WHEAT), "wheat"); eq(h, 4.5, worth(h, Items.HAY_BLOCK), "hay, from its recipe"); eq(h, Kind.LIVING, Worth.of(h.getLevel(), new ItemStack(Items.HAY_BLOCK)).kind(), "kind of hay"); eq(h, Kind.LIVING, Worth.of(h.getLevel(), new ItemStack(Items.OAK_LOG)).kind(), "kind of a log");
        eq(h, 0., worth(h, Items.DIAMOND_SWORD), "a sword"); eq(h, 0., worth(h, Reg.BLACK_HOLE), "a Black Hole"); eq(h, 128_000., worth(h, Reg.SINGULARITY.get("iron")), "an old singularity"); for (var r : Reg.MACHINE_RELICS.values()) eq(h, 0., worth(h, r), "a relic");
        for (var l : Reg.COMPRESSED.values()) for (int t = 1; t < 4; t++) eq(h, 9 * worth(h, l.get(t - 1)), worth(h, l.get(t)), "tier " + (t + 1) + " of " + l.get(t).getId());
        // nothing may be worth more after it is taken apart or packed the usual way
        for (Item[] q : new Item[][]{{Items.IRON_INGOT, Items.IRON_NUGGET}, {Items.GOLD_INGOT, Items.GOLD_NUGGET}, {Items.IRON_BLOCK, Items.IRON_INGOT}, {Items.NETHERITE_BLOCK, Items.NETHERITE_INGOT}}) check(h, 9 * worth(h, q[1]) <= worth(h, q[0]), "nine " + q[1] + " count for more than " + q[0]);
        h.succeed();
    }
    @GameTest(template = "arena") public static void pressMakesMatter(GameTestHelper h) {
        PressBE m = built(h, Reg.PRESS.get(), Direction.NORTH); full(m); m.items.setStackInSlot(8, new ItemStack(Items.COBBLESTONE, 10)); run(m, 5); eq(h, 10L, m.points(Kind.MATTER), "points inside");
        ItemStack drop = net.minecraft.world.level.block.Block.getDrops(m.getBlockState(), h.getLevel(), m.getBlockPos(), m).get(0); eq(h, 10L, drop.get(Reg.MIX.get()).total(), "points in the dropped press"); m.clear();
        Item big = Reg.COMPRESSED.get("cobblestone").get(3).asItem(); m.items.setStackInSlot(0, new ItemStack(big, 22)); run(m, 100); long early = m.points(); check(h, early <= 100 * 100 + 5832, "took in " + early + " in 100 ticks");
        for (int t = 0; t < 1300; t++) { if (t % 100 == 0) full(m); m.serverTick(); }                                   // 22 of 5,832 points each
        eq(h, 1, held(m, made(Kind.MATTER, 0)), "singularities after about a minute"); eq(h, 22 * 5832L - 128_000, m.points(), "points kept"); h.succeed();
    }
    @GameTest(template = "arena") public static void pressNeedsMostOfOneKind(GameTestHelper h) {
        PressBE m = built(h, Reg.PRESS.get(), Direction.NORTH); m.put(Kind.MATTER, 64_000); m.put(Kind.SOUL, 64_000); feed(m, null, 5); eq(h, 0, out(m), "made from half and half"); eq(h, MachineBE.Status.MIXED, m.status(), "status"); eq(h, 128_000L, m.points(), "points kept");
        m.put(Kind.SOUL, 2_700); feed(m, null, 2); eq(h, 1, held(m, made(Kind.SOUL, 0)), "Soul from 51%"); eq(h, 2_700L, m.points(), "points over"); check(h, Math.abs(m.points(Kind.SOUL) - 1_378) < 3, "the rest lost its mix: " + m.points(Kind.SOUL)); h.succeed();
    }
    @GameTest(template = "arena") public static void fiveMakeTheNextStep(GameTestHelper h) {
        PressBE m = built(h, Reg.PRESS.get(), Direction.NORTH); full(m);
        for (int s = 1; s <= Kind.STEPS; s++) { m.setStep(s); m.items.setStackInSlot(0, new ItemStack(made(Kind.LIGHT, s - 1), 5)); run(m, 3); eq(h, 1, held(m, made(Kind.LIGHT, s)), "step " + s); eq(h, 0L, m.points(), "points over at step " + s); m.items.setStackInSlot(9, ItemStack.EMPTY); }
        eq(h, 400_000_000L, Kind.points(5), "points in a 5x"); m.setStep(1); m.items.setStackInSlot(0, new ItemStack(made(Kind.LIGHT, 0), 4)); run(m, 3); eq(h, 0, out(m), "made from four"); h.succeed();
    }
    /** a single-block press from the last release, still standing after the update: it waits with everything in it until the rest is built around it */
    @GameTest(template = "arena") public static void placedPressesWaitToBeBuilt(GameTestHelper h) {
        var reg = h.getLevel().registryAccess(); PressBE m = place(h, Reg.PRESS.get(), MID, Direction.NORTH); var t = m.saveWithFullMetadata(reg); for (String k : new String[]{"mix", "step", "feed", "owed", "worked"}) t.remove(k);
        var old = new net.neoforged.neoforge.items.ItemStackHandler(5); old.setStackInSlot(0, new ItemStack(Items.IRON_INGOT, 64)); old.setStackInSlot(1, new ItemStack(Reg.SINGULARITY.get("iron").get(), 3)); old.setStackInSlot(3, new ItemStack(Reg.SPEED.get()));
        t.put("items", old.serializeNBT(reg)); t.putString("matter", "starwrought:iron_singularity"); t.putInt("amount", 7000); t.putInt("energy", 5_000_000); m.loadWithComponents(t, reg); run(m, 40);
        eq(h, MachineBE.Status.NOT_BUILT, m.status(), "status"); eq(h, 64, held(m, Items.IRON_INGOT), "iron while it waits"); eq(h, 3, out(m), "results while it waits"); eq(h, 7000L, m.points(), "points while it waits"); eq(h, 5_000_000, m.energy.getEnergyStored(), "power while it waits");
        ItemStack drop = net.minecraft.world.level.block.Block.getDrops(m.getBlockState(), h.getLevel(), m.getBlockPos(), m).get(0); eq(h, 7000L, drop.get(Reg.MIX.get()).total(), "points when picked up instead");
        ServerPlayer p = player(h, GameType.CREATIVE); m.build(p); check(h, m.look(), "didn't form: " + m.missing()); run(m, 20); eq(h, 7064L, m.points(Kind.MATTER), "points once built"); eq(h, 3, held(m, Reg.SINGULARITY.get("iron").get()), "results once built"); eq(h, 1, held(m, Reg.SPEED.get()), "runes"); h.succeed();
    }
    @GameTest(template = "arena") public static void pressMakesItsRelic(GameTestHelper h) {
        var reg = h.getLevel().registryAccess(); PressBE m = built(h, Reg.PRESS.get(), Direction.EAST); var t = m.saveWithFullMetadata(reg); t.putLong("worked", MachineRelic.PRESS.work - 5); m.loadWithComponents(t, reg); Item relic = Reg.MACHINE_RELICS.get(MachineRelic.PRESS).get();
        run(m, 50); eq(h, 0, out(m), "a relic for doing nothing"); feed(m, Items.COBBLESTONE, 4); eq(h, 0, held(m, relic), "relics too early"); feed(m, Items.COBBLESTONE, 2); eq(h, 1, held(m, relic), "relics");
        m.items.setStackInSlot(0, new ItemStack(made(Kind.TIDAL, 0), 5)); run(m, 3); eq(h, 1, held(m, made(Kind.TIDAL, 1)), "a singularity beside the relic"); MachineMenu w = new MachineMenu(6, player(h, GameType.SURVIVAL).getInventory(), m); check(h, w.relic() < .01f, "the window shows " + w.relic()); h.succeed();
    }
    /** the window's own buttons and the hatches of the Sides panel are told apart */
    @GameTest(template = "arena") public static void pressButtonsWork(GameTestHelper h) {
        PressBE m = built(h, Reg.PRESS.get(), Direction.NORTH); BlockPos at = m.casings().get(0).pos(); h.getLevel().setBlock(at, Reg.LATE.hatch().get().defaultBlockState(), 3); m.look(); ServerPlayer p = player(h, GameType.SURVIVAL); BlockPos c = m.getBlockPos(); p.moveTo(c.getX() + .5, c.getY(), c.getZ() - 1.5, 0, 0);
        MachineMenu w = new MachineMenu(7, p.getInventory(), m); check(h, w.clickMenuButton(p, MachineMenu.STEP_UP), "step up"); eq(h, 1, m.step(), "step"); w.clickMenuButton(p, MachineMenu.FEED); check(h, m.feeds(), "feed"); check(h, w.clickMenuButton(p, 16), "the first hatch"); eq(h, Port.INPUT, ((HatchBE) h.getLevel().getBlockEntity(at)).port(), "its port"); eq(h, 1, m.step(), "step after the hatch"); h.succeed();
    }
    /** players near it are told what goes in, and none of that is saved */
    @GameTest(template = "arena") public static void pressShowsWhatGoesIn(GameTestHelper h) {
        var reg = h.getLevel().registryAccess(); PressBE m = built(h, Reg.PRESS.get(), Direction.NORTH); full(m); check(h, m.show().isEmpty(), "shows something before it has anything");
        m.items.setStackInSlot(0, new ItemStack(Items.COBBLESTONE, 64)); m.items.setStackInSlot(1, new ItemStack(Items.IRON_BLOCK, 64)); m.items.setStackInSlot(2, new ItemStack(made(Kind.SOUL, 0), 2)); run(m, 3);
        check(h, m.show().stream().anyMatch(s -> s.is(Items.COBBLESTONE)), "cobblestone isn't shown"); check(h, m.show().stream().noneMatch(s -> s.is(made(Kind.SOUL, 0))), "shows a singularity that only waits");
        PressBE c = new PressBE(m.getBlockPos(), m.getBlockState()); c.loadWithComponents(m.getUpdateTag(reg), reg); eq(h, m.show().size(), c.show().size(), "things a player sees"); eq(h, m.points(), c.points(), "points a player sees"); check(h, c.most() == Kind.MATTER, "the kind a player sees");
        check(h, !m.saveWithFullMetadata(reg).contains("show"), "it is saved"); check(h, m.triggerEvent(1, 4 * 8 + 5 + 64) && m.getBlockState().triggerEvent(h.getLevel(), m.getBlockPos(), 1, 0), "a burst isn't passed on");
        h.succeed();
    }
    /** the same without setting the press to anything, as a player would try it first */
    @GameTest(template = "arena") public static void fiveMakeTheNextStepUntold(GameTestHelper h) {
        PressBE m = built(h, Reg.PRESS.get(), Direction.NORTH); full(m);
        for (int s = 1; s <= Kind.STEPS; s++) {
            Item was = made(Kind.SOUL, s - 1), next = made(Kind.SOUL, s); m.items.setStackInSlot(0, new ItemStack(was, 2)); m.items.setStackInSlot(4, new ItemStack(was, 4)); run(m, 10); eq(h, 1, held(m, next), "made at step " + s); eq(h, 1, held(m, was), "left over at step " + s); eq(h, 0L, m.points(), "pressed at step " + s);
            for (int k = 0; k <= 9; k++) m.items.setStackInSlot(k, ItemStack.EMPTY);
        }
        m.items.setStackInSlot(0, new ItemStack(made(Kind.SOUL, 0), 4)); m.items.setStackInSlot(1, new ItemStack(made(Kind.LIGHT, 0), 4)); int fe = m.energy.getEnergyStored(); run(m, 10); eq(h, 0, out(m), "four of each make nothing"); eq(h, 8, held(m, made(Kind.SOUL, 0)) + held(m, made(Kind.LIGHT, 0)), "four of each stay"); eq(h, fe, m.energy.getEnergyStored(), "waiting costs no power"); check(h, !m.items.isItemValid(0, new ItemStack(made(Kind.SOUL, Kind.STEPS))), "takes a 5x, with no step beyond it");
        h.succeed();
    }
    @GameTest(template = "arena") public static void pressTakesLiquidAndPower(GameTestHelper h) {
        PressBE m = built(h, Reg.PRESS.get(), Direction.NORTH); full(m); BlockPos in = m.casings().get(5).pos(); h.getLevel().setBlock(in, Reg.LATE.hatch().get().defaultBlockState(), 3); check(h, m.look(), "a hatch broke it"); HatchBE hatch = (HatchBE) h.getLevel().getBlockEntity(in);
        check(h, h.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, m.getBlockPos(), Direction.UP) == null, "liquid without a hatch"); hatch.setPort(Port.OUTPUT); check(h, hatch.liquid() == null, "Output takes liquid"); hatch.setPort(Port.ANY); eq(h, 0, hatch.slots().insertItem(0, new ItemStack(Items.DIRT, 3), true).getCount(), "dirt through the hatch");
        var f = h.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, in, Direction.UP);
        eq(h, 100_000, f.fill(new net.neoforged.neoforge.fluids.FluidStack(net.minecraft.world.level.material.Fluids.LAVA, 100_000), net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE), "lava taken"); check(h, f.drain(1000, net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE).isEmpty(), "gives lava back");
        run(m, 10); eq(h, 200L, m.points(Kind.TIDAL), "points of 100 buckets of lava"); check(h, m.tank.isEmpty(), "lava left"); eq(h, 0L, m.points(Kind.LIGHT), "power pressed without being told to");
        m.clear(); m.setFeed(true); full(m); int before = m.energy.getEnergyStored(); run(m, 10); eq(h, 1000L, m.points(Kind.LIGHT), "points of Light in ten ticks"); eq(h, before - 10_000_000 - 10 * m.cost(), m.energy.getEnergyStored(), "power left");
        run(m, 100); check(h, m.energy.getEnergyStored() >= PressBE.KEEP / 2, "it ate the power it runs on");
        ServerPlayer p = player(h, GameType.SURVIVAL); m.clear(); m.setFeed(false); p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.WATER_BUCKET)); BlockPos at = m.getBlockPos(); p.moveTo(at.getX() + .5, at.getY(), at.getZ() - 1.5, 0, 0);
        p.gameMode.useItemOn(p, h.getLevel(), p.getMainHandItem(), InteractionHand.MAIN_HAND, new net.minecraft.world.phys.BlockHitResult(at.getCenter(), Direction.NORTH, at, false)); eq(h, 1000, m.tank.getFluidAmount(), "water from a bucket"); check(h, p.getMainHandItem().is(Items.BUCKET), "the bucket is " + p.getMainHandItem()); p.discard(); h.succeed();
    }
    /** a press from the version before: its one slot, result and runes find their new places, and what it held counts as Matter */
    @GameTest(template = "arena") public static void oldPressesLoad(GameTestHelper h) {
        var reg = h.getLevel().registryAccess(); PressBE m = built(h, Reg.PRESS.get(), Direction.NORTH); var t = m.saveWithFullMetadata(reg); for (String k : new String[]{"mix", "step", "feed", "owed"}) t.remove(k);
        var old = new net.neoforged.neoforge.items.ItemStackHandler(5); old.setStackInSlot(0, new ItemStack(Items.IRON_INGOT, 5)); old.setStackInSlot(1, new ItemStack(Reg.SINGULARITY.get("iron").get())); old.setStackInSlot(2, new ItemStack(Reg.SPEED.get())); old.setStackInSlot(4, new ItemStack(Reg.THRIFT.get()));
        t.put("items", old.serializeNBT(reg)); t.putString("matter", "starwrought:iron_singularity"); t.putInt("amount", 3000); m.loadWithComponents(t, reg);
        eq(h, 5, m.items.getStackInSlot(0).getCount(), "iron"); check(h, m.items.getStackInSlot(9).is(Reg.SINGULARITY.get("iron").get()) && m.items.getStackInSlot(11).is(Reg.SPEED.get()) && m.items.getStackInSlot(13).is(Reg.THRIFT.get()), "result and runes moved wrongly"); eq(h, 3000L, m.points(Kind.MATTER), "points");
        ForgeBE f = place(h, Reg.FORGE.get(), new BlockPos(4, 2, 4), Direction.NORTH); var u = f.saveWithFullMetadata(reg); var o = new net.neoforged.neoforge.items.ItemStackHandler(85); o.setStackInSlot(80, new ItemStack(Items.DIRT)); o.setStackInSlot(81, new ItemStack(Reg.BLADE.get())); o.setStackInSlot(82, new ItemStack(Reg.SPEED.get())); o.setStackInSlot(84, new ItemStack(Reg.THRIFT.get())); u.put("items", o.serializeNBT(reg)); f.loadWithComponents(u, reg);
        check(h, f.items.getStackInSlot(80).is(Items.DIRT) && f.items.getStackInSlot(81).is(Reg.BLADE.get()) && f.items.getStackInSlot(82).isEmpty() && f.items.getStackInSlot(83).is(Reg.SPEED.get()) && f.items.getStackInSlot(85).is(Reg.THRIFT.get()), "the forge's things moved wrongly"); h.succeed();
    }
    @GameTest(template = "arena") public static void lanternCatchesSouls(GameTestHelper h) {
        LanternBE m = place(h, Reg.LANTERN.get(), MID, Direction.NORTH); BlockPos at = m.getBlockPos(); h.setBlock(MID.below(), Blocks.CHEST); h.runAfterDelay(2, () -> { var z = h.spawn(EntityType.ZOMBIE, MID.offset(2, 0, 0)); z.setNoAi(true); z.kill(); eq(h, 4, held(m, Reg.SOUL.get()), "souls of a zombie");
        var s = EntityType.ZOMBIE.spawn(h.getLevel(), h.absolutePos(MID.offset(-2, 0, 0)), net.minecraft.world.entity.MobSpawnType.SPAWNER); s.kill(); eq(h, 5, held(m, Reg.SOUL.get()), "with one from a spawner"); var c = h.spawn(EntityType.SLIME, MID.offset(0, 0, 2)); c.setSize(1, true); c.kill(); eq(h, 6, held(m, Reg.SOUL.get()), "with a slime");
        ServerPlayer p = player(h, GameType.SURVIVAL); p.moveTo(at.getX() + 1, at.getY(), at.getZ()); p.kill(); eq(h, 6, held(m, Reg.SOUL.get()), "after a player died"); p.discard(); });
        h.runAfterDelay(32, () -> { eq(h, 0, held(m, Reg.SOUL.get()), "souls left in the lantern"); eq(h, 6, ((ChestBlockEntity) h.getLevel().getBlockEntity(at.below())).countItem(Reg.SOUL.get()), "souls in the chest"); eq(h, 100_000, m.room(), "room"); eq(h, 100_000, m.take(200_000), "taken when full"); h.succeed(); });
    }
    /** each big machine makes its own relic after its time at work, and the forge and reactor have a place for it */
    @GameTest(template = "arena") public static void bigMachinesMakeRelics(GameTestHelper h) {
        ReactorBE r = built(h, Reg.REACTOR.get(), Direction.NORTH); r.items.setStackInSlot(0, new ItemStack(made(Kind.MATTER, 5), 1)); for (int i = 0; i < MachineRelic.REACTOR.work; i++) { if (i == MachineRelic.REACTOR.work - 1) eq(h, 0, out(r), "relics too early"); if (i % 5 == 0) r.energy.set(0); r.serverTick(); }
        eq(h, 1, held(r, Reg.MACHINE_RELICS.get(MachineRelic.REACTOR).get()), "relics of the reactor"); eq(h, 8, Reg.MACHINE_RELICS.size(), "kinds of relics"); h.succeed();
    }
    @GameTest(template = "arena") public static void riftMakesItsRelic(GameTestHelper h) {
        RiftBE m = built(h, Reg.RIFT.get(), Direction.WEST); m.items.setStackInSlot(0, new ItemStack(Items.NETHER_STAR, 10));
        for (int i = 0; i < 12_000; i++) { if (i % 500 == 0) { full(m); for (int k = m.ins; k < m.ins + m.outs; k++) m.items.setStackInSlot(k, ItemStack.EMPTY); } m.serverTick(); }
        eq(h, 1, held(m, Reg.MACHINE_RELICS.get(MachineRelic.RIFT).get()), "relics after ten stars"); h.succeed();
    }
    @GameTest(template = "arena") public static void riftGivesEssence(GameTestHelper h) {
        ServerPlayer p = player(h, GameType.SURVIVAL); eq(h, 0, Relics.died(h.getLevel(), ResourceLocation.withDefaultNamespace("zombie"), p.position()), "relics from a zombie");
        check(h, Relics.died(h.getLevel(), ResourceLocation.fromNamespaceAndPath("dwquests", "unmade"), p.position()) >= 1, "nobody got a relic"); eq(h, 1, p.getInventory().countItem(Reg.HEART.get()), "hearts");
        RiftBE m = built(h, Reg.RIFT.get(), Direction.WEST); m.items.setStackInSlot(0, new ItemStack(Reg.HEART.get(), 1)); for (int i = 0; i < 1200; i++) { if (i % 500 == 0) full(m); m.serverTick(); }
        int n = held(m, Reg.ESSENCE.get()); check(h, n >= 6 && n <= 9, n + " essence"); check(h, held(m, Reg.MATTER_ITEM.get()) >= 24, "Void Matter"); eq(h, 0, held(m, Reg.HEART.get()), "hearts left"); h.succeed();
    }
    @GameTest(template = "arena") public static void forgeMakesEveryPattern(GameTestHelper h) {
        ForgeBE m = built(h, Reg.FORGE.get(), Direction.SOUTH); var all = h.getLevel().getRecipeManager().getAllRecipesFor(Reg.FORGING.get()); eq(h, net.neoforged.fml.ModList.get().isLoaded("dwquests") ? 18 : 17, all.size(), "patterns");
        for (var r : all) {
            ForgeRecipe f = r.value(); for (int k = 0; k < 81; k++) { ItemStack[] i = f.at(k).getItems(); m.items.setStackInSlot(k, i.length == 0 ? ItemStack.EMPTY : i[0].copyWithCount(1)); }
            for (int i = 0; i < f.time(); i++) { if (i % 100 == 0) full(m); m.serverTick(); }
            if (f.result().is(Reg.COSMIC_HOLE.get())) { eq(h, 4, (int) java.util.stream.IntStream.range(0, 81).filter(k -> f.at(k).test(new ItemStack(Reg.BLACK_HOLE_1.get()))).count(), "Black Holes 1x in the last recipe"); for (var q : Reg.MACHINE_RELICS.values()) eq(h, 4, (int) java.util.stream.IntStream.range(0, 81).filter(k -> f.at(k).test(new ItemStack(q.get()))).count(), "in the last recipe: " + q.getId()); }
            eq(h, 1, held(m, f.result().getItem()), "made of " + r.id()); for (int k = 0; k < 81; k++) check(h, m.items.getStackInSlot(k).isEmpty(), "left in slot " + k); m.items.setStackInSlot(81, ItemStack.EMPTY);
        }
        m.items.setStackInSlot(4, new ItemStack(Items.DIRT)); eq(h, 5, m.automation.insertItem(3, new ItemStack(Items.DIRT, 5), false).getCount(), "pipe into an empty place"); eq(h, 0, m.automation.insertItem(4, new ItemStack(Items.DIRT, 5), false).getCount(), "pipe topping up"); h.succeed();
    }
    @GameTest(template = "arena") public static void forgeWindowKeepsItems(GameTestHelper h) {
        ForgeBE m = built(h, Reg.FORGE.get(), Direction.NORTH); ServerPlayer p = player(h, GameType.SURVIVAL); p.getInventory().add(new ItemStack(Items.COBBLESTONE, 64)); p.getInventory().add(new ItemStack(Reg.SPEED.get(), 4));
        MachineMenu menu = new MachineMenu(5, p.getInventory(), m); p.containerMenu = menu; eq(h, 81 + 2 + 3 + 36, menu.slots.size(), "slots");
        for (int s = 0; s < menu.slots.size(); s++) { menu.clicked(s, 0, ClickType.QUICK_MOVE, p); eq(h, 64, held(m, Items.COBBLESTONE) + p.getInventory().countItem(Items.COBBLESTONE), "cobble after slot " + s); eq(h, 4, held(m, Reg.SPEED.get()) + p.getInventory().countItem(Reg.SPEED.get()), "runes after slot " + s); }
        h.succeed();
    }
    @GameTest(template = "arena") public static void reactorMakesPower(GameTestHelper h) {
        ReactorBE m = built(h, Reg.REACTOR.get(), Direction.NORTH); m.energy.set(0); m.items.setStackInSlot(1, new ItemStack(Reg.MATTER_ITEM.get(), 2)); check(h, !m.items.isItemValid(0, new ItemStack(Items.DIRT)), "burns dirt");
        run(m, 1); int first = m.energy.getEnergyStored(); check(h, first >= 25_000 && first < 25_200, "cold start made " + first); eq(h, 1, held(m, Reg.MATTER_ITEM.get()), "fuel left");
        BlockPos at = m.casings().get(0).pos(); h.getLevel().setBlock(at, Reg.LATE.hatch().get().defaultBlockState(), 3); check(h, m.look(), "hatch broke it"); HatchBE hatch = (HatchBE) h.getLevel().getBlockEntity(at); eq(h, first, hatch.power().extractEnergy(first, false), "out through a hatch"); eq(h, 0, hatch.power().receiveEnergy(100, false), "power going in");
        hatch.setPort(Port.INPUT); check(h, hatch.power() == null, "Input gives power"); run(m, 399); eq(h, 1, held(m, Reg.MATTER_ITEM.get()), "fuel after 400 ticks"); run(m, 1); eq(h, 0, held(m, Reg.MATTER_ITEM.get()), "fuel after 401 ticks");
        run(m, 2400); check(h, m.heat() < ReactorBE.WARM && m.status() == MachineBE.Status.IDLE, "still going"); m.energy.set(m.energy.getMaxEnergyStored()); m.items.setStackInSlot(0, new ItemStack(Reg.MATTER_ITEM.get())); run(m, 20); eq(h, 1, held(m, Reg.MATTER_ITEM.get()), "fuel burnt with no room for power"); eq(h, MachineBE.Status.FULL, m.status(), "status"); h.succeed();
    }
    @GameTest(template = "arena") public static void lateMachinesSave(GameTestHelper h) {
        var reg = h.getLevel().registryAccess(); PressBE m = built(h, Reg.PRESS.get(), Direction.NORTH); full(m); m.items.setStackInSlot(0, new ItemStack(Items.DIAMOND, 7)); run(m, 20); m.setStep(3); m.setFeed(true); var t = m.saveWithFullMetadata(reg);
        PressBE n = (PressBE) net.minecraft.world.level.block.entity.BlockEntity.loadStatic(m.getBlockPos(), m.getBlockState(), t, reg); eq(h, 56L, n.points(Kind.MATTER), "points after loading"); eq(h, 3, n.step(), "step"); check(h, n.feeds(), "forgot to press power"); h.succeed();
    }
    @GameTest(template = "arena") public static void gearWorks(GameTestHelper h) {
        ServerPlayer p = player(h, GameType.SURVIVAL); var l = h.getLevel(); BlockPos c = new BlockPos(8, 3, 8);
        for (BlockPos q : BlockPos.betweenClosed(c.offset(-1, -1, 0), c.offset(1, 1, 0))) h.setBlock(q, Blocks.STONE); h.setBlock(c.offset(1, 1, 0), Blocks.BEDROCK);
        BlockPos a = h.absolutePos(c); p.moveTo(a.getX() + .5, a.getY() - 1, a.getZ() - 2.5, 0, 0); p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Reg.BREAKER.get())); p.gameMode.destroyBlock(a); int left = 0;
        for (BlockPos q : BlockPos.betweenClosed(c.offset(-1, -1, 0), c.offset(1, 1, 0))) if (!h.getBlockState(q).isAir()) left++; eq(h, 1, left, "blocks left of 3 by 3 (bedrock)"); eq(h, 0, p.getMainHandItem().getDamageValue(), "wear");
        var z = h.spawn(EntityType.ZOMBIE, new BlockPos(5, 2, 8)); var v = h.spawn(EntityType.VILLAGER, new BlockPos(6, 2, 8)); z.setNoAi(true); v.setNoAi(true); BlockPos at = h.absolutePos(new BlockPos(5, 2, 6)); p.moveTo(at.getX() + .5, at.getY(), at.getZ() + .5, 0, 0);
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Reg.BLADE.get())); p.getMainHandItem().use(l, p, InteractionHand.MAIN_HAND); check(h, !z.isAlive(), "the zombie lives with " + z.getHealth()); eq(h, v.getMaxHealth(), v.getHealth(), "villager health"); check(h, p.getCooldowns().isOnCooldown(Reg.BLADE.get()), "no cooldown");
        EquipmentSlot[] s = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}; Item[] g = {Reg.HELMET.get(), Reg.CHEST.get(), Reg.LEGS.get(), Reg.BOOTS.get()};
        for (int i = 0; i < 4; i++) { ItemStack st = new ItemStack(g[i]); st.forEachModifier(s[i], (at2, m) -> { var ins = p.getAttribute(at2); if (ins == null) h.fail("players have no " + at2.getRegisteredName()); }); check(h, ((Gear.Armor) g[i]).getEquipmentSlot() == s[i], "slot of " + g[i]); }
        p.discard(); h.succeed();
    }
    /** nothing new is missing a name, a picture or a block that drops itself */
    @GameTest(template = "arena") public static void everythingHasAName(GameTestHelper h) {
        List<String> bad = new java.util.ArrayList<>(); var lang = net.minecraft.locale.Language.getInstance();
        for (var i : Reg.ITEMS.getEntries()) if (!lang.has(i.get().getDescriptionId())) bad.add(i.getId().toString());
        for (var b : Reg.BLOCKS.getEntries()) if (net.minecraft.world.level.block.Block.getDrops(b.get().defaultBlockState(), h.getLevel(), h.absolutePos(MID), null).stream().noneMatch(s -> s.is(b.get().asItem()))) bad.add("drop of " + b.getId());
        check(h, bad.isEmpty(), "missing: " + bad); h.succeed();
    }
}
