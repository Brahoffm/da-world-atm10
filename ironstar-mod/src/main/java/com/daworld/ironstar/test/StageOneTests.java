package com.daworld.ironstar.test;

import com.daworld.ironstar.Reg;
import com.daworld.ironstar.IronStar;
import com.daworld.ironstar.block.*;
import com.daworld.ironstar.item.FlaskItem;
import com.daworld.ironstar.machine.*;
import com.daworld.ironstar.world.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** Headless checks of stage 1: every file loads, every machine works, nothing is lost or made twice, and pools and deposits behave. */
@GameTestHolder(IronStar.MODID)
@PrefixGameTestTemplate(false)
public final class StageOneTests {
    static final BlockPos MID = new BlockPos(8, 3, 8);
    static void check(GameTestHelper h, boolean ok, String what) { if (!ok) h.fail(what); }
    static void eq(GameTestHelper h, Object want, Object got, String what) { check(h, want.equals(got), what + ": wanted " + want + ", got " + got); }
    static ServerPlayer player(GameTestHelper h) { ServerPlayer p = h.makeMockServerPlayerInLevel(); p.setGameMode(GameType.SURVIVAL); BlockPos a = h.absolutePos(new BlockPos(2, 2, 2)); p.moveTo(a.getX() + .5, a.getY(), a.getZ() + .5); p.getInventory().clearContent(); return p; }
    static int has(Inventory v, Item i) { int n = 0; for (int k = 0; k < v.getContainerSize(); k++) if (v.getItem(k).is(i)) n += v.getItem(k).getCount(); return n; }
    static void run(HeatBE m, int n) { for (int k = 0; k < n; k++) m.serverTick(); }
    static CrucibleBE crucible(GameTestHelper h) { h.setBlock(MID, Reg.CRUCIBLE.get()); return (CrucibleBE) h.getLevel().getBlockEntity(h.absolutePos(MID)); }
    static void pour(HeatBE m, net.minecraft.world.level.material.Fluid f, int n) { m.in.fill(new FluidStack(f, n), IFluidHandler.FluidAction.EXECUTE); }

    @GameTest(template = "arena") public static void everyFileLoads(GameTestHelper h) {
        var srv = h.getLevel().getServer(); var files = srv.getResourceManager().listResources("recipe", r -> r.getNamespace().equals(IronStar.MODID)).keySet(); int bad = 0; StringBuilder s = new StringBuilder();
        for (var f : files) { var id = f.withPath(f.getPath().substring(7, f.getPath().length() - 5)); var twin = id.withPath(p -> p.endsWith("_alone") ? p.replace("_alone", "") : p + "_alone"); if (srv.getRecipeManager().byKey(id).isEmpty() && srv.getRecipeManager().byKey(twin).isEmpty()) { bad++; s.append(id).append(' '); } }
        check(h, bad == 0, bad + " recipes didn't load: " + s); check(h, files.size() > 680, "only " + files.size() + " recipe files");
        long adv = srv.getAdvancements().getAllAdvancements().stream().filter(a -> a.id().getNamespace().equals(IronStar.MODID) && !a.id().getPath().startsWith("recipes/")).count(); eq(h, 128L, adv, "advancements");
        check(h, Deposits.type(h.getLevel(), Deposits.SHALLOW_OIL) != null, "no shallow oil"); h.succeed();
    }
    @GameTest(template = "arena") public static void crucibleCooks(GameTestHelper h) {
        CrucibleBE m = crucible(h); m.items.setStackInSlot(0, new ItemStack(Items.IRON_INGOT, 5)); m.items.setStackInSlot(1, new ItemStack(Items.COAL, 8)); m.items.setStackInSlot(3, new ItemStack(Items.COAL, 1)); pour(m, Reg.SEEP.still().get(), 1000);
        run(m, 199); eq(h, 0, m.items.getStackInSlot(4).getCount(), "done too early"); run(m, 1); eq(h, 2, m.items.getStackInSlot(4).getCount(), "Ferrotite"); check(h, m.items.getStackInSlot(4).is(Reg.part("ferrotite_ingot")), "wrong metal");
        eq(h, 750, m.in.getFluidAmount(), "Seep left"); run(m, 400); eq(h, 4, m.items.getStackInSlot(4).getCount(), "stops with one iron left"); eq(h, 1, m.items.getStackInSlot(0).getCount(), "iron left"); eq(h, HeatBE.Status.NO_RECIPE, m.status(), "status"); h.succeed();
    }
    @GameTest(template = "arena") public static void tarThenCoke(GameTestHelper h) {
        CrucibleBE m = crucible(h); m.items.setStackInSlot(0, new ItemStack(Reg.STONE.get("tarstone").get(), 2)); m.items.setStackInSlot(1, new ItemStack(Items.COAL, 3)); m.items.setStackInSlot(3, new ItemStack(Items.COAL, 1));
        run(m, 200); eq(h, 500, m.out.getFluidAmount(), "Tar"); run(m, 201); eq(h, 2, m.items.getStackInSlot(4).getCount(), "Coke cooked in its own Tar"); eq(h, 375, m.out.getFluidAmount(), "Tar left"); h.succeed();
    }
    @GameTest(template = "arena") public static void crucibleKeepsItsPlace(GameTestHelper h) {
        CrucibleBE m = crucible(h); m.items.setStackInSlot(0, new ItemStack(Items.IRON_INGOT, 2)); m.items.setStackInSlot(1, new ItemStack(Items.COAL)); m.items.setStackInSlot(3, new ItemStack(Items.COAL)); pour(m, Reg.SEEP.still().get(), 250); run(m, 150);
        CompoundTag t = m.saveWithoutMetadata(h.getLevel().registryAccess()); m.loadWithComponents(t, h.getLevel().registryAccess()); run(m, 50); eq(h, 2, m.items.getStackInSlot(4).getCount(), "went on after loading"); h.succeed();
    }
    @GameTest(template = "arena") public static void pipesOnTheRightSides(GameTestHelper h) {
        CrucibleBE m = crucible(h); ItemStack iron = new ItemStack(Items.IRON_INGOT, 64);
        eq(h, 64, m.piped(Direction.NORTH).insertItem(0, iron, true).getCount(), "iron from the side"); eq(h, 0, m.piped(Direction.UP).insertItem(0, iron, false).getCount(), "iron from above"); eq(h, 64, m.piped(Direction.UP).insertItem(1, iron, true).getCount(), "a second slot of iron");
        eq(h, 0, m.piped(Direction.EAST).insertItem(3, new ItemStack(Items.COAL), true).getCount(), "fuel from the side"); check(h, m.piped(Direction.DOWN).extractItem(0, 64, true).isEmpty(), "took an ingredient out"); eq(h, 0, m.pipes.fill(new FluidStack(net.minecraft.world.level.material.Fluids.WATER, 1000), IFluidHandler.FluidAction.SIMULATE), "water"); h.succeed();
    }
    @GameTest(template = "arena") public static void crankDoublesOre(GameTestHelper h) {
        h.setBlock(MID, Reg.CRUSHER.get()); CrusherBE c = (CrusherBE) h.getLevel().getBlockEntity(h.absolutePos(MID)); ServerPlayer p = player(h); ItemStack ore = new ItemStack(Items.RAW_IRON, 3);
        check(h, c.put(p, ore), "wouldn't take ore"); eq(h, 0, ore.getCount(), "left in the hand"); for (int k = 0; k < 36; k++) c.crank(p);
        eq(h, 6, has(p.getInventory(), Reg.IRON_DUST.get()), "dust"); check(h, c.items.getStackInSlot(0).isEmpty() && c.items.getStackInSlot(1).isEmpty(), "something stayed inside"); check(h, !c.put(p, new ItemStack(Items.DIRT)), "took dirt"); h.succeed();
    }
    @GameTest(template = "arena") public static void benchTakesAndWears(GameTestHelper h) {
        ServerPlayer p = player(h); BlockPos at = h.absolutePos(new BlockPos(2, 2, 3)); h.getLevel().setBlockAndUpdate(at, Reg.BENCH.get().defaultBlockState()); BenchMenu b = new BenchMenu(1, p.getInventory(), at); var id = IronStar.rl("bench/ferrotite_plate");
        p.getInventory().add(new ItemStack(Reg.part("ferrotite_ingot"), 5)); b.craft(p, id, 1); eq(h, 0, has(p.getInventory(), Reg.part("ferrotite_plate")), "made without a hammer");
        p.getInventory().add(new ItemStack(Reg.HAMMER.get())); b.craft(p, id, 3); eq(h, 3, has(p.getInventory(), Reg.part("ferrotite_plate")), "plates"); eq(h, 2, has(p.getInventory(), Reg.part("ferrotite_ingot")), "ingots left"); eq(h, 3, p.getInventory().getItem(BenchMenu.hammer(p.getInventory())).getDamageValue(), "wear");
        b.craft(p, id, 64); eq(h, 5, has(p.getInventory(), Reg.part("ferrotite_plate")), "all of it"); b.craft(p, IronStar.rl("crucible/ferrotite_ingot"), 1); eq(h, 0, has(p.getInventory(), Reg.part("ferrotite_ingot")), "used a crucible recipe on the bench");
        p.getInventory().add(new ItemStack(Items.PAPER, 4)); p.getInventory().add(new ItemStack(Reg.TAR.bucket().get())); b.craft(p, IronStar.rl("bench/tar_paper"), 1); eq(h, 1, has(p.getInventory(), Items.BUCKET), "the bucket back"); h.succeed();
    }
    @GameTest(template = "arena") public static void kilnBuildsAndJoins(GameTestHelper h) {
        ServerLevel l = h.getLevel(); for (Direction f : Direction.Plane.HORIZONTAL) {
            BlockPos at = h.absolutePos(MID); l.setBlockAndUpdate(at, Reg.KILN.get().defaultBlockState().setValue(HeatBlock.FACING, f)); KilnBE k = (KilnBE) l.getBlockEntity(at); for (var s : k.spots()) l.setBlockAndUpdate(s.at(), Blocks.AIR.defaultBlockState());
            check(h, !k.look(), "whole without walls"); ServerPlayer p = player(h); p.getInventory().add(new ItemStack(Reg.STONE.get("bog_bricks").get(), 30)); p.setShiftKeyDown(true); k.hammer(p); check(h, k.look(), "didn't build facing " + f + ": " + k.wrong()); eq(h, 6, has(p.getInventory(), Reg.STONE.get("bog_bricks").asItem()), "bricks used");
            for (var s : k.spots()) eq(h, s.shell(), l.getBlockState(s.at()), "takes its shape"); check(h, l.getBlockState(at).getValue(KilnBlock.BUILT), "not shown as built"); for (var s : k.spots()) { eq(h, at, KilnShell.front(s.at(), s.shell()), "finds its front"); if (s.wall()) eq(h, Reg.STONE.get("bog_bricks").asItem(), Block.getDrops(s.shell(), l, s.at(), null, p, new ItemStack(Items.DIAMOND_PICKAXE)).get(0).getItem(), "a wall's drop"); }
            l.destroyBlock(k.spots().get(5).at(), false); int bricks = 0; for (var s : k.spots()) { check(h, !l.getBlockState(s.at()).is(Reg.KILN_SHELL.get()), "kept its shape broken"); if (l.getBlockState(s.at()).is(Reg.STONE.get("bog_bricks").get())) bricks++; } eq(h, 23, bricks, "bricks after breaking one"); check(h, !l.getBlockState(at).getValue(KilnBlock.BUILT), "still shown as built"); check(h, !k.look(), "whole with a hole"); k.hammer(p); check(h, k.look(), "didn't mend"); p.getInventory().clearContent();
            k.items.setStackInSlot(0, new ItemStack(Reg.part("ferrotite_ingot"), 2)); k.items.setStackInSlot(1, new ItemStack(Reg.COKE.get())); k.items.setStackInSlot(3, new ItemStack(Items.COAL)); run(k, 240); eq(h, 2, k.items.getStackInSlot(4).getCount(), "Rigsteel");
            k.items.setStackInSlot(4, ItemStack.EMPTY); k.items.setStackInSlot(0, new ItemStack(Items.RAW_IRON)); k.items.setStackInSlot(1, new ItemStack(Items.RAW_GOLD)); run(k, 100); check(h, k.items.getStackInSlot(4).is(Items.IRON_INGOT) && k.items.getStackInSlot(5).is(Items.GOLD_INGOT), "two at once");
            var all = k.spots(); l.setBlockAndUpdate(at, Blocks.AIR.defaultBlockState()); for (var s : all) check(h, s.wall() ? l.getBlockState(s.at()).is(Reg.STONE.get("bog_bricks").get()) : l.getBlockState(s.at()).isAir(), "walls when the kiln is taken away"); for (var s : all) l.setBlockAndUpdate(s.at(), Blocks.AIR.defaultBlockState()); p.discard();
        }
        h.succeed();
    }
    /** a flat floor of stone, three deep */
    static BlockPos floor(GameTestHelper h) { for (int x = 1; x < 15; x++) for (int z = 1; z < 15; z++) for (int y = 1; y < 5; y++) h.setBlock(new BlockPos(x, y, z), y < 4 ? Blocks.STONE : Blocks.AIR); return h.absolutePos(new BlockPos(8, 4, 8)); }
    @GameTest(template = "arena") public static void poolHoldsAndRefills(GameTestHelper h) {
        ServerLevel l = h.getLevel(); BlockPos at = floor(h); RandomSource r = RandomSource.create(7); check(h, SeepPool.dig(l, at, r), "no pool"); BlockPos spring = null; int seep = 0;
        for (BlockPos q : BlockPos.betweenClosed(at.offset(-6, -3, -6), at.offset(6, 0, 6))) { if (l.getBlockState(q).is(Reg.SPRING.get())) spring = q.immutable(); if (l.getFluidState(q).isSource()) seep++; }
        check(h, spring != null && seep >= 6, "spring " + spring + ", seep " + seep); BlockPos top = spring.above(); l.setBlockAndUpdate(top, Blocks.AIR.defaultBlockState()); check(h, SpringBlock.refill(l, spring, r), "didn't refill"); check(h, l.getFluidState(top).isSource(), "not where it was taken"); check(h, !SpringBlock.refill(l, spring, r), "filled past full"); h.succeed();
    }
    @GameTest(template = "arena") public static void depositsStayPut(GameTestHelper h) {
        ServerLevel l = h.getLevel(); int hit = 0, most = 0; for (int x = -60; x < 60; x++) for (int z = -60; z < 60; z++) { ChunkPos c = new ChunkPos(x, z); int a = Deposits.amount(l, c, Deposits.SHALLOW_OIL); if (a > 0) hit++; most = Math.max(most, a); if (a != Deposits.amount(l, c, Deposits.SHALLOW_OIL)) h.fail("changed"); }
        check(h, most <= 4000, "too rich: " + most); System.out.println("[ironstar] oil under " + hit + " of 14400 chunks, richest " + most); h.succeed();
    }
    @GameTest(template = "arena") public static void scannerHears(GameTestHelper h) {
        ServerLevel l = h.getLevel(); BlockPos at = h.absolutePos(MID); ChunkPos c = new ChunkPos(at); int before = Scans.listen(l, c, Scans.target("gold")).rich(); for (int k = 0; k < 14; k++) l.setBlockAndUpdate(new BlockPos(c.getMinBlockX() + k, at.getY() + 2, c.getMinBlockZ() + 3), Blocks.DEEPSLATE_GOLD_ORE.defaultBlockState());
        check(h, before == 0 && Scans.listen(l, c, Scans.target("gold")).rich() == 1, "gold"); eq(h, 14, Scans.amount(l.getChunk(c.x, c.z), Scans.target("gold")), "gold ore counted"); check(h, Scans.target("item/minecraft:raw_iron") != null && Scans.target("item/minecraft:iron_ingot") != null, "iron by item"); check(h, Scans.target("item/minecraft:diamond") == null, "heard diamond"); check(h, Scans.target("item/minecraft:dirt") == null && Scans.target("item/nonsense") == null && Scans.target("") == null, "nonsense");
        eq(h, -1, Scans.listen(l, new ChunkPos(90000, 90000), Scans.target("gold")).rich(), "a chunk nobody saw"); for (int k = 0; k < 14; k++) l.setBlockAndUpdate(new BlockPos(c.getMinBlockX() + k, at.getY() + 2, c.getMinBlockZ() + 3), Blocks.AIR.defaultBlockState()); h.succeed();
    }
    @GameTest(template = "arena") public static void flaskHoldsFour(GameTestHelper h) {
        ItemStack s = new ItemStack(Reg.FLASK.get()); var f = s.getCapability(net.neoforged.neoforge.capabilities.Capabilities.FluidHandler.ITEM); check(h, f != null, "no tank"); eq(h, 4000, f.fill(new FluidStack(Reg.SEEP.still().get(), 9000), IFluidHandler.FluidAction.EXECUTE), "filled"); eq(h, 4000, FlaskItem.held(f.getContainer()).getAmount(), "holds"); h.succeed();
    }
    @GameTest(template = "arena") public static void lineHangs(GameTestHelper h) {
        ServerLevel l = h.getLevel(); BlockPos top = h.absolutePos(new BlockPos(4, 5, 4)); l.setBlockAndUpdate(top, Blocks.STONE.defaultBlockState()); for (int k = 1; k < 4; k++) l.setBlock(top.below(k), Reg.LINE.get().defaultBlockState(), Block.UPDATE_ALL);
        l.setBlockAndUpdate(top, Blocks.AIR.defaultBlockState()); for (int k = 1; k < 4; k++) check(h, l.getBlockState(top.below(k)).isAir(), "line " + k + " hangs from nothing: " + l.getBlockState(top.below(k)) + " beside " + l.getBlockState(top.below(k).north()) + l.getBlockState(top.below(k).south()) + l.getBlockState(top.below(k).east()) + l.getBlockState(top.below(k).west()) + " above " + l.getBlockState(top.below(k - 1))); h.succeed();
    }
}
