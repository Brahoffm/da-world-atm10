package com.daworld.starwrought.test;

import com.daworld.starwrought.Starwrought;
import com.daworld.starwrought.Reg;
import com.daworld.starwrought.gear.Gear;
import com.daworld.starwrought.gear.Relics;
import com.daworld.starwrought.machine.*;
import com.daworld.starwrought.recipe.ForgeRecipe;
import com.daworld.starwrought.recipe.MakeRecipe;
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
            if (k != MakeRecipe.Kind.PRESSING) check(h, r.value().possible(), r.id() + " can't be made");
        }
        eq(h, Reg.SINGULARITIES.length, rm.getAllRecipesFor(Reg.MAKE.get(MakeRecipe.Kind.PRESSING).get()).size(), "pressing recipes");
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
        h.runAfterDelay(230, () -> {
            check(h, out(m) > 0 && m.status() == MachineBE.Status.WORKING, "after 230 ticks of the game: " + m.status() + ", holds " + out(m));
            java.util.Map<String, Integer> times = new java.util.TreeMap<>(); java.util.Set<String> want = new java.util.TreeSet<>();
            var r = m.ground().orElseThrow(); eq(h, dim.location(), r.dimension().orElse(null), "list used"); for (var d : r.drops()) { check(h, d.get().isPresent(), "unknown item " + d.item()); want.add(d.item().toString()); }
            for (int i = 0; i < 3000; i++) {
                for (int k = m.ins; k < m.ins + m.outs; k++) m.items.setStackInSlot(k, ItemStack.EMPTY);
                full(m); run(m, m.ground().get().time());
                for (int k = m.ins; k < m.ins + m.outs; k++) if (!m.items.getStackInSlot(k).isEmpty()) times.merge(BuiltInRegistries.ITEM.getKey(m.items.getStackInSlot(k).getItem()).toString(), 1, Integer::sum);
            }
            System.out.println("DRILLED in " + dim.location() + ", times out of 3000: " + times);
            eq(h, want, times.keySet(), "kinds of items"); ((net.minecraft.server.level.ServerLevel) m.getLevel()).setChunkForced(4, 4, false); h.succeed();
        });
    }
    @GameTest(template = "arena", timeoutTicks = 400) public static void drillsInTheNether(GameTestHelper h) { drillsIn(h, net.minecraft.world.level.Level.NETHER); }
    @GameTest(template = "arena", timeoutTicks = 400) public static void drillsInTheEnd(GameTestHelper h) { drillsIn(h, net.minecraft.world.level.Level.END); }
    @GameTest(template = "arena") public static void collectorIsFasterInTheEnd(GameTestHelper h) {
        CollectorBE m = elsewhere(h, net.minecraft.world.level.Level.END, Reg.COLLECTOR.get(), 8); run(m, 299); eq(h, 0, held(m, Reg.MATTER_ITEM.get()), "too early"); run(m, 1); eq(h, 1, held(m, Reg.MATTER_ITEM.get()), "Void Matter after 300 ticks");
        ((net.minecraft.server.level.ServerLevel) m.getLevel()).setChunkForced(8, 8, false); h.succeed();
    }
    @GameTest(template = "arena") public static void pressMakesSingularities(GameTestHelper h) {
        PressBE m = place(h, Reg.PRESS.get(), MID, Direction.NORTH); full(m);
        m.items.setStackInSlot(0, new ItemStack(Items.IRON_INGOT, 10)); run(m, 20); eq(h, 10, m.matter().amount(), "iron inside"); check(h, !m.items.isItemValid(0, new ItemStack(Items.GOLD_INGOT)), "takes gold with iron inside");
        ItemStack drop = net.minecraft.world.level.block.Block.getDrops(m.getBlockState(), h.getLevel(), m.getBlockPos(), m).get(0); eq(h, 10, drop.get(Reg.MATTER.get()).amount(), "iron in the dropped press");
        Item block = Reg.COMPRESSED.get("iron").get(1).asItem(); m.items.setStackInSlot(0, new ItemStack(block, 10)); run(m, 20);                           // 648 ingots each: 7 are enough
        eq(h, 3, m.items.getStackInSlot(0).getCount(), "blocks left"); eq(h, 10 + 7 * 648, m.matter().amount(), "iron inside"); m.items.setStackInSlot(0, ItemStack.EMPTY); full(m); run(m, 20);
        eq(h, 1, held(m, Reg.SINGULARITY.get("iron").get()), "singularities"); eq(h, 10 + 7 * 648 - 4096, m.matter().amount(), "iron kept"); m.clear(); check(h, m.matter() == null && m.items.isItemValid(0, new ItemStack(Items.GOLD_INGOT)), "gold after clearing");
        // and each singularity is worth what it says, whichever way the material comes
        for (var r : h.getLevel().getRecipeManager().getAllRecipesFor(Reg.MAKE.get(MakeRecipe.Kind.PRESSING).get())) for (var line : Reg.COMPRESSED.entrySet()) if (r.id().getPath().endsWith("/" + line.getKey())) for (int t = 1; t < 4; t++)
            eq(h, 9 * r.value().worth(line.getValue().get(t - 1).toStack()), r.value().worth(line.getValue().get(t).toStack()), line.getKey() + " tier " + (t + 1));
        h.succeed();
    }
    @GameTest(template = "arena") public static void riftGivesEssence(GameTestHelper h) {
        ServerPlayer p = player(h, GameType.SURVIVAL); eq(h, 0, Relics.died(h.getLevel(), ResourceLocation.withDefaultNamespace("zombie"), p.position()), "relics from a zombie");
        check(h, Relics.died(h.getLevel(), ResourceLocation.fromNamespaceAndPath("dwquests", "unmade"), p.position()) >= 1, "nobody got a relic"); eq(h, 1, p.getInventory().countItem(Reg.HEART.get()), "hearts");
        RiftBE m = built(h, Reg.RIFT.get(), Direction.WEST); m.items.setStackInSlot(0, new ItemStack(Reg.HEART.get(), 1)); for (int i = 0; i < 1200; i++) { if (i % 500 == 0) full(m); m.serverTick(); }
        int n = held(m, Reg.ESSENCE.get()); check(h, n >= 6 && n <= 9, n + " essence"); check(h, held(m, Reg.MATTER_ITEM.get()) >= 24, "Void Matter"); eq(h, 0, held(m, Reg.HEART.get()), "hearts left"); h.succeed();
    }
    @GameTest(template = "arena") public static void forgeMakesEveryPattern(GameTestHelper h) {
        ForgeBE m = built(h, Reg.FORGE.get(), Direction.SOUTH); var all = h.getLevel().getRecipeManager().getAllRecipesFor(Reg.FORGING.get()); eq(h, net.neoforged.fml.ModList.get().isLoaded("dwquests") ? 8 : 7, all.size(), "patterns");
        for (var r : all) {
            ForgeRecipe f = r.value(); for (int k = 0; k < 81; k++) { ItemStack[] i = f.at(k).getItems(); m.items.setStackInSlot(k, i.length == 0 ? ItemStack.EMPTY : i[0].copyWithCount(1)); }
            for (int i = 0; i < f.time(); i++) { if (i % 100 == 0) full(m); m.serverTick(); }
            eq(h, 1, held(m, f.result().getItem()), "made of " + r.id()); for (int k = 0; k < 81; k++) check(h, m.items.getStackInSlot(k).isEmpty(), "left in slot " + k); m.items.setStackInSlot(81, ItemStack.EMPTY);
        }
        m.items.setStackInSlot(4, new ItemStack(Items.DIRT)); eq(h, 5, m.automation.insertItem(3, new ItemStack(Items.DIRT, 5), false).getCount(), "pipe into an empty place"); eq(h, 0, m.automation.insertItem(4, new ItemStack(Items.DIRT, 5), false).getCount(), "pipe topping up"); h.succeed();
    }
    @GameTest(template = "arena") public static void forgeWindowKeepsItems(GameTestHelper h) {
        ForgeBE m = built(h, Reg.FORGE.get(), Direction.NORTH); ServerPlayer p = player(h, GameType.SURVIVAL); p.getInventory().add(new ItemStack(Items.COBBLESTONE, 64)); p.getInventory().add(new ItemStack(Reg.SPEED.get(), 4));
        MachineMenu menu = new MachineMenu(5, p.getInventory(), m); p.containerMenu = menu; eq(h, 81 + 1 + 3 + 36, menu.slots.size(), "slots");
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
        var reg = h.getLevel().registryAccess(); PressBE m = place(h, Reg.PRESS.get(), MID, Direction.NORTH); full(m); m.items.setStackInSlot(0, new ItemStack(Items.DIAMOND, 7)); run(m, 20); var t = m.saveWithFullMetadata(reg);
        PressBE n = (PressBE) net.minecraft.world.level.block.entity.BlockEntity.loadStatic(m.getBlockPos(), m.getBlockState(), t, reg); eq(h, 7, n.matter().amount(), "diamonds after loading"); eq(h, m.matter(), n.matter(), "matter"); h.succeed();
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
