package com.daworld.starwrought.test;

import com.daworld.starwrought.Starwrought;
import com.daworld.starwrought.Reg;
import com.daworld.starwrought.machine.*;
import com.daworld.starwrought.recipe.RollRecipe;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;

/** Headless checks of the machines: work, power, runes, automation, building, and that no item is ever lost or made twice. */
@GameTestHolder(Starwrought.MODID)
@PrefixGameTestTemplate(false)
public final class MachineTests {
    static void check(GameTestHelper h, boolean ok, String what) { if (!ok) h.fail(what); }
    static void eq(GameTestHelper h, Object want, Object got, String what) { check(h, want.equals(got), what + ": wanted " + want + ", got " + got); }
    static final BlockPos MID = new BlockPos(12, 2, 8);
    @SuppressWarnings("unchecked") static <T extends MachineBE> T place(GameTestHelper h, MachineBlock b, BlockPos at, Direction f) { h.setBlock(at, b.defaultBlockState().setValue(MachineBlock.FACING, f)); T m = (T) h.getLevel().getBlockEntity(h.absolutePos(at));
        // the test room has a barrier ceiling, lower than the multiblocks are tall
        if (m instanceof MultiBE u) for (MultiBE.Part q : u.parts()) if (h.getLevel().getBlockState(q.pos()).is(Blocks.BARRIER)) h.getLevel().setBlock(q.pos(), Blocks.AIR.defaultBlockState(), 2);
        return m; }
    static ServerPlayer player(GameTestHelper h, GameType g) {
        ServerPlayer p = h.makeMockServerPlayerInLevel(); p.setGameMode(g); BlockPos a = h.absolutePos(new BlockPos(1, 2, 1)); p.moveTo(a.getX() + .5, a.getY(), a.getZ() + .5, 0, 0); p.getInventory().clearContent(); return p;
    }
    static <T extends MultiBE> T built(GameTestHelper h, MachineBlock b, Direction f) {
        T m = place(h, b, MID, f); ServerPlayer p = player(h, GameType.CREATIVE); m.build(p); check(h, m.look(), "didn't form: " + m.missing()); m.energy.set(m.energy.getMaxEnergyStored()); return m;
    }
    static void run(MachineBE m, int ticks) { for (int i = 0; i < ticks; i++) m.serverTick(); }
    static int out(MachineBE m) { int n = 0; for (int k = m.ins; k < m.ins + m.outs; k++) n += m.items.getStackInSlot(k).getCount(); return n; }
    static int held(MachineBE m, Item i) { int n = 0; for (int k = 0; k < m.items.getSlots(); k++) if (m.items.getStackInSlot(k).is(i)) n += m.items.getStackInSlot(k).getCount(); return n; }

    /** every recipe file in the mod loads, and every machine has recipes */
    @GameTest(template = "arena") public static void recipesLoad(GameTestHelper h) {
        var srv = h.getLevel().getServer();
        long files = srv.getResourceManager().listResources("recipe", r -> r.getNamespace().equals(Starwrought.MODID)).size(), got = srv.getRecipeManager().getRecipes().stream().filter(r -> r.id().getNamespace().equals(Starwrought.MODID)).count();
        long twins = srv.getResourceManager().listResources("recipe", r -> r.getNamespace().equals(Starwrought.MODID) && r.getPath().endsWith("_alone.json")).size(); boolean iron = net.neoforged.fml.ModList.get().isLoaded("ironstar");
        eq(h, files - twins - (iron ? 1 : 0), got, "recipes loaded, one of each pair, and the old guide only without IronStar");
        for (RollRecipe.Kind k : RollRecipe.Kind.values()) check(h, !srv.getRecipeManager().getAllRecipesFor(Reg.TYPE.get(k).get()).isEmpty(), "no recipes for " + k);
        for (var r : srv.getRecipeManager().getAllRecipesFor(Reg.TYPE.get(RollRecipe.Kind.SIFTING).get())) for (var d : r.value().drops()) if (d.item().getNamespace().equals("minecraft") || d.item().getNamespace().equals(Starwrought.MODID)) check(h, d.get().isPresent(), "unknown item " + d.item());
        h.succeed();
    }
    @GameTest(template = "arena") public static void sieveRunsWithAndWithoutPower(GameTestHelper h) {
        SieveBE m = place(h, Reg.SIEVE.get(), MID, Direction.NORTH);
        m.items.setStackInSlot(0, new ItemStack(Items.COBBLESTONE, 10));
        run(m, 239); eq(h, 10, m.items.getStackInSlot(0).getCount(), "cobble before 240 slow ticks"); eq(h, MachineBE.Status.SLOW, m.status(), "status");
        run(m, 1); eq(h, 9, m.items.getStackInSlot(0).getCount(), "cobble after 240 slow ticks");
        m.energy.set(20_000); run(m, 60); eq(h, 8, m.items.getStackInSlot(0).getCount(), "cobble after 60 powered ticks"); eq(h, 20_000 - 60 * 20, m.energy.getEnergyStored(), "power left");
        h.succeed();
    }
    @GameTest(template = "arena") public static void sieveStopsWhenFull(GameTestHelper h) {
        SieveBE m = place(h, Reg.SIEVE.get(), MID, Direction.NORTH); m.energy.set(20_000);
        for (int k = m.ins; k < m.ins + m.outs; k++) m.items.setStackInSlot(k, new ItemStack(Items.DIRT, 64));
        m.items.setStackInSlot(0, new ItemStack(Items.GRAVEL, 5)); run(m, 200);
        eq(h, 5, m.items.getStackInSlot(0).getCount(), "gravel kept"); eq(h, MachineBE.Status.FULL, m.status(), "status"); eq(h, 20_000, m.energy.getEnergyStored(), "power not wasted"); h.succeed();
    }
    @GameTest(template = "arena") public static void kilnSmeltsFourLanes(GameTestHelper h) {
        KilnBE m = place(h, Reg.KILN.get(), MID, Direction.NORTH); m.energy.set(60_000);
        Item[] in = {Items.RAW_IRON, Items.SAND, Items.POTATO, Items.COBBLESTONE}, want = {Items.IRON_INGOT, Items.GLASS, Items.BAKED_POTATO, Items.STONE};
        for (int i = 0; i < 4; i++) m.items.setStackInSlot(i, new ItemStack(in[i], 3));
        m.items.setStackInSlot(6, new ItemStack(Items.DIRT));                                              // lane 3 is blocked: it must wait, and lose nothing
        run(m, 160 * 3 + 5);
        for (int i = 0; i < 4; i++) if (i != 2) { ItemStack s = m.items.getStackInSlot(4 + i); check(h, s.is(want[i]) && s.getCount() == 3 && m.items.getStackInSlot(i).isEmpty(), "lane " + i + " made " + s); }
        eq(h, 3, m.items.getStackInSlot(2).getCount(), "blocked lane's potatoes"); eq(h, MachineBE.Status.FULL, m.status(), "status");
        check(h, !m.items.insertItem(8, new ItemStack(Reg.FORTUNE.get()), false).isEmpty(), "the kiln took a Fortune Rune");
        check(h, m.items.insertItem(8, new ItemStack(Reg.SPEED.get()), false).isEmpty(), "the kiln refused a Speed Rune"); h.succeed();
    }
    @GameTest(template = "arena") public static void runesChangeSpeedAndPower(GameTestHelper h) {
        SieveBE m = place(h, Reg.SIEVE.get(), MID, Direction.NORTH); m.items.setStackInSlot(0, new ItemStack(Items.COBBLESTONE));
        eq(h, 240, m.total(), "time"); eq(h, 20, m.cost(), "cost");
        m.items.setStackInSlot(13, new ItemStack(Reg.SPEED.get())); eq(h, 156, m.total(), "time with speed"); eq(h, 32, m.cost(), "cost with speed");
        m.items.setStackInSlot(14, new ItemStack(Reg.THRIFT.get())); eq(h, 22, m.cost(), "cost with both"); h.succeed();
    }
    @GameTest(template = "arena") public static void pipesOnlyTouchInputsAndOutputs(GameTestHelper h) {
        SieveBE m = place(h, Reg.SIEVE.get(), MID, Direction.NORTH);
        var c = h.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, m.getBlockPos(), Direction.UP); check(h, c != null, "no item access"); eq(h, 13, c.getSlots(), "slots pipes see");
        check(h, c.insertItem(0, new ItemStack(Items.DIAMOND), false).getCount() == 1, "took a diamond"); check(h, c.insertItem(0, new ItemStack(Items.GRAVEL, 4), false).isEmpty(), "refused gravel");
        check(h, c.insertItem(3, new ItemStack(Items.GRAVEL), false).getCount() == 1, "a pipe filled an output"); check(h, c.extractItem(0, 64, false).isEmpty(), "a pipe emptied an input");
        m.items.setStackInSlot(3, new ItemStack(Items.FLINT, 7)); eq(h, 7, c.extractItem(3, 64, false).getCount(), "taken from an output");
        var e = h.getLevel().getCapability(Capabilities.EnergyStorage.BLOCK, m.getBlockPos(), null); check(h, e != null && e.receiveEnergy(1000, false) == 400 && e.extractEnergy(100, false) == 0, "power access"); h.succeed();
    }
    /** each setting lets through exactly what it says, on the right face, whichever way the machine is turned */
    @GameTest(template = "arena") public static void sidesFollowTheirSettings(GameTestHelper h) {
        var l = h.getLevel();
        for (Direction f : Direction.Plane.HORIZONTAL) for (Port.Side s : Port.Side.values()) for (Port p : Port.values()) {
            SieveBE m = place(h, Reg.SIEVE.get(), MID, f); m.setSide(s, p); m.items.setStackInSlot(2, new ItemStack(Items.FLINT, 4));
            for (Direction d : Direction.values()) {
                Port want = d == s.in(f) ? p : Port.ANY; String at = p + " on " + s + ", facing " + f + ", from " + d;
                var c = l.getCapability(Capabilities.ItemHandler.BLOCK, m.getBlockPos(), d); eq(h, want.in || want.out, c != null, "items: " + at);
                eq(h, want.power, l.getCapability(Capabilities.EnergyStorage.BLOCK, m.getBlockPos(), d) != null, "power: " + at);
                if (c != null) { eq(h, want.in, c.insertItem(0, new ItemStack(Items.GRAVEL), true).isEmpty(), "in: " + at); eq(h, want.out, !c.extractItem(2, 1, true).isEmpty(), "out: " + at); }
            }
            m.items.setStackInSlot(2, ItemStack.EMPTY); h.setBlock(MID, Blocks.AIR);
        }
        check(h, Port.Side.of(Direction.NORTH, Direction.WEST) == Port.Side.RIGHT, "left and right are swapped"); h.succeed();
    }
    /** clicks in the Sides panel, there and back, on a side and on a hatch; nonsense numbers do nothing */
    @GameTest(template = "arena") public static void sidePanelClicks(GameTestHelper h) {
        ServerPlayer p = player(h, GameType.SURVIVAL); SieveBE m = place(h, Reg.SIEVE.get(), MID, Direction.NORTH); p.moveTo(m.getBlockPos().getX() + .5, m.getBlockPos().getY(), m.getBlockPos().getZ() - 1.5);
        MachineMenu menu = new MachineMenu(5, p.getInventory(), m); int left = Port.Side.LEFT.ordinal() * 2;
        menu.clickMenuButton(p, left); eq(h, Port.INPUT, m.side(Port.Side.LEFT), "one click"); menu.clickMenuButton(p, left + 1); menu.clickMenuButton(p, left + 1); eq(h, Port.OFF, m.side(Port.Side.LEFT), "two back");
        for (int bad : new int[]{-1, 12, 15, 16, 999}) check(h, !menu.clickMenuButton(p, bad), "took button " + bad);
        h.setBlock(MID, Blocks.AIR); DrillBE d = place(h, Reg.DRILL.get(), MID, Direction.NORTH); var at = d.casings().get(1).pos(); h.getLevel().setBlock(at, Reg.HATCH.get().defaultBlockState(), 3); d.build(player(h, GameType.CREATIVE)); check(h, d.look(), "drill didn't form");
        MachineMenu dm = new MachineMenu(6, p.getInventory(), d); check(h, dm.clickMenuButton(p, 18), "hatch click refused"); eq(h, Port.INPUT, ((HatchBE) h.getLevel().getBlockEntity(at)).port(), "hatch after a click");
        check(h, !dm.clickMenuButton(p, 16) && !dm.clickMenuButton(p, 2) && !dm.clickMenuButton(p, 999), "clicked something that isn't a hatch"); check(h, d.look(), "changing a hatch broke the drill"); h.succeed();
    }
    /** an Output side fills the chest beside it; an Everything side leaves its neighbour alone */
    @GameTest(template = "arena", timeoutTicks = 80) public static void outputSidePushes(GameTestHelper h) {
        SieveBE m = place(h, Reg.SIEVE.get(), MID, Direction.NORTH); var l = h.getLevel(); BlockPos a = m.getBlockPos().relative(Port.Side.LEFT.in(Direction.NORTH)), b = m.getBlockPos().relative(Port.Side.RIGHT.in(Direction.NORTH));
        l.setBlock(a, Blocks.CHEST.defaultBlockState(), 3); l.setBlock(b, Blocks.CHEST.defaultBlockState(), 3); m.setSide(Port.Side.LEFT, Port.OUTPUT); m.items.setStackInSlot(5, new ItemStack(Items.FLINT, 30));
        h.runAfterDelay(25, () -> { eq(h, 30, ((ChestBlockEntity) l.getBlockEntity(a)).countItem(Items.FLINT), "flint in the Output chest"); eq(h, 0, ((ChestBlockEntity) l.getBlockEntity(b)).countItem(Items.FLINT), "flint in the other chest"); eq(h, 0, held(m, Items.FLINT), "flint left"); h.succeed(); });
    }
    @GameTest(template = "arena") public static void multiblocksFormInEveryDirection(GameTestHelper h) {
        for (MachineBlock b : List.of(Reg.DRILL.get(), Reg.DOME.get(), Reg.SALVAGE.get(), Reg.FOUNDRY.get(), Reg.RIFT.get(), Reg.FORGE.get(), Reg.REACTOR.get())) for (Direction f : Direction.Plane.HORIZONTAL) {
            BlockPos at = new BlockPos(12, 2, 12); MultiBE m = place(h, b, at, f); ServerPlayer p = player(h, GameType.CREATIVE);
            check(h, !m.look(), "formed out of nothing"); m.build(p); check(h, m.look(), b + " facing " + f + " misses " + m.missing());
            for (MultiBE.Part q : List.copyOf(m.parts())) if (q.what() != '.') h.getLevel().setBlock(q.pos(), Blocks.AIR.defaultBlockState(), 2);
            check(h, !m.look(), "still formed when gone"); h.setBlock(at, Blocks.AIR);
        }
        h.succeed();
    }
    @GameTest(template = "arena") public static void drillDigsAndStopsWhenBroken(GameTestHelper h) {
        DrillBE m = built(h, Reg.DRILL.get(), Direction.NORTH);
        run(m, 1000); check(h, out(m) >= 10, "ten cycles gave " + out(m)); int had = out(m);
        h.getLevel().setBlock(m.parts().get(0).pos(), Blocks.AIR.defaultBlockState(), 3); check(h, !m.look(), "formed with a block missing");
        run(m, 300); eq(h, had, out(m), "items after it broke"); eq(h, MachineBE.Status.NOT_BUILT, m.status(), "status"); h.succeed();
    }
    @GameTest(template = "arena") public static void drillFocusWorks(GameTestHelper h) {
        DrillBE m = built(h, Reg.DRILL.get(), Direction.NORTH); m.items.setStackInSlot(0, new ItemStack(Items.RAW_GOLD));
        int gold = 0, all = 3000; float w = 0, g = 0;
        for (var d : m.ground().orElseThrow().real()) { float k = d.chance() * (d.item().getPath().equals("raw_gold") ? DrillBE.FOCUS : 1); w += k; if (d.item().getPath().equals("raw_gold")) g = k; }
        for (int i = 0; i < all; i++) { for (int k = 1; k <= 12; k++) m.items.setStackInSlot(k, ItemStack.EMPTY); m.energy.set(100_000); int before = out(m); while (out(m) == before) m.serverTick(); if (held(m, Items.RAW_GOLD) > 1) gold++; }
        double want = g / w, got = (double) gold / all; check(h, Math.abs(want - got) < .05, "gold share " + got + ", wanted " + want); eq(h, 1, m.items.getStackInSlot(0).getCount(), "focus kept"); h.succeed();
    }
    @GameTest(template = "arena") public static void domeGrowsAndKeepsSeeds(GameTestHelper h) {
        DomeBE m = built(h, Reg.DOME.get(), Direction.EAST);
        check(h, m.items.insertItem(0, new ItemStack(Items.WHEAT_SEEDS, 2), false).isEmpty() && m.items.insertItem(1, new ItemStack(Items.OAK_SAPLING), false).isEmpty(), "seeds refused");
        check(h, !m.items.insertItem(2, new ItemStack(Items.WHEAT_SEEDS), false).isEmpty(), "took the same seed twice"); check(h, !m.items.insertItem(2, new ItemStack(Items.COBBLESTONE), false).isEmpty(), "took cobblestone");
        run(m, 300); check(h, held(m, Items.WHEAT) >= 2 && held(m, Items.OAK_LOG) >= 4, "harvest: " + held(m, Items.WHEAT) + " wheat, " + held(m, Items.OAK_LOG) + " logs");
        eq(h, 2, m.items.getStackInSlot(0).getCount(), "seeds kept"); h.succeed();
    }
    /** a hatch gives pipes and cables the whole machine, fills a chest beside it, and stops when the machine breaks */
    @GameTest(template = "arena", timeoutTicks = 80) public static void hatchConnects(GameTestHelper h) {
        DrillBE m = place(h, Reg.DRILL.get(), MID, Direction.NORTH); var l = h.getLevel();
        BlockPos hatch = m.getBlockPos().relative(Direction.SOUTH).relative(Direction.EAST), chest = hatch.east();
        l.setBlock(hatch, Reg.HATCH.get().defaultBlockState(), 3); l.setBlock(chest, Blocks.CHEST.defaultBlockState(), 3);
        check(h, l.getCapability(Capabilities.ItemHandler.BLOCK, hatch, Direction.EAST) == null, "a loose hatch has slots");
        m.build(player(h, GameType.CREATIVE)); check(h, m.look() && l.getBlockState(hatch).is(Reg.HATCH.get()), "didn't form around the hatch");
        var e = l.getCapability(Capabilities.EnergyStorage.BLOCK, hatch, Direction.EAST); check(h, e != null && e.receiveEnergy(500, false) == 500 && m.energy.getEnergyStored() == 500, "power through the hatch");
        ((HatchBE) l.getBlockEntity(hatch)).setPort(Port.OUTPUT); check(h, l.getCapability(Capabilities.EnergyStorage.BLOCK, hatch, Direction.EAST) == null, "an Output hatch takes power");
        m.items.setStackInSlot(3, new ItemStack(Items.RAW_GOLD, 40)); m.items.setStackInSlot(0, new ItemStack(Items.RAW_IRON));
        h.runAfterDelay(30, () -> {
            eq(h, 40, ((ChestBlockEntity) l.getBlockEntity(chest)).countItem(Items.RAW_GOLD), "gold in the chest"); eq(h, 1, held(m, Items.RAW_IRON), "focus stays"); eq(h, 0, held(m, Items.RAW_GOLD), "gold left behind");
            l.setBlock(m.getBlockPos(), Blocks.AIR.defaultBlockState(), 3); check(h, l.getCapability(Capabilities.ItemHandler.BLOCK, hatch, Direction.EAST) == null, "hatch outlived its machine"); h.succeed();
        });
    }
    @GameTest(template = "arena") public static void buildingUsesTheInventory(GameTestHelper h) {
        DrillBE m = place(h, Reg.DRILL.get(), MID, Direction.NORTH); ServerPlayer p = player(h, GameType.SURVIVAL);
        p.getInventory().add(new ItemStack(Reg.FRAME.get(), 10)); p.getInventory().add(new ItemStack(Reg.PILLAR.get(), 3)); m.build(p);
        long frames = m.parts().stream().filter(q -> q.what() == 'F' && q.fits(h.getLevel().getBlockState(q.pos()))).count(), pillars = m.parts().stream().filter(q -> q.what() == 'P' && q.fits(h.getLevel().getBlockState(q.pos()))).count();
        eq(h, 8L, frames, "frames placed"); eq(h, 2, p.getInventory().countItem(Reg.FRAME.asItem()), "frames left"); eq(h, 3L, pillars, "pillars placed"); eq(h, 0, p.getInventory().countItem(Reg.PILLAR.asItem()), "pillars left"); check(h, !m.look(), "formed unfinished"); h.succeed();
    }
    /** someone else's land: when a claim mod refuses the block, it isn't placed and isn't used up */
    @GameTest(template = "arena") public static void buildingRespectsClaims(GameTestHelper h) {
        DrillBE m = place(h, Reg.DRILL.get(), MID, Direction.NORTH); ServerPlayer p = player(h, GameType.SURVIVAL); p.getInventory().add(new ItemStack(Reg.FRAME.get(), 10));
        Consumer<BlockEvent.EntityPlaceEvent> no = e -> { if (e.getEntity() == p) e.setCanceled(true); }; NeoForge.EVENT_BUS.addListener(BlockEvent.EntityPlaceEvent.class, no);
        try { m.build(p); } finally { NeoForge.EVENT_BUS.unregister(no); }
        eq(h, 10, p.getInventory().countItem(Reg.FRAME.asItem()), "frames kept"); check(h, m.parts().stream().noneMatch(q -> q.what() == 'F' && q.fits(h.getLevel().getBlockState(q.pos()))), "a refused block was placed"); h.succeed();
    }
    @GameTest(template = "arena") public static void savesAndLoads(GameTestHelper h) {
        SieveBE m = place(h, Reg.SIEVE.get(), MID, Direction.NORTH); m.items.setStackInSlot(0, new ItemStack(Items.GRAVEL, 33)); m.items.setStackInSlot(4, new ItemStack(Items.DIAMOND, 2)); m.items.setStackInSlot(14, new ItemStack(Reg.FORTUNE.get())); m.energy.set(5000); m.setSide(Port.Side.LEFT, Port.OUTPUT); m.setSide(Port.Side.TOP, Port.OFF); run(m, 10);
        var r = h.getLevel().registryAccess(); CompoundTag t = m.saveWithFullMetadata(r); SieveBE n = new SieveBE(m.getBlockPos(), m.getBlockState()); n.loadWithComponents(t, r); eq(h, t, n.saveWithFullMetadata(r), "saved data"); eq(h, Port.OUTPUT, n.side(Port.Side.LEFT), "saved side"); h.succeed();
    }
    @GameTest(template = "arena") public static void breakingDropsEverything(GameTestHelper h) {
        SieveBE m = place(h, Reg.SIEVE.get(), MID, Direction.NORTH); m.items.setStackInSlot(0, new ItemStack(Items.GRAVEL, 33)); m.items.setStackInSlot(8, new ItemStack(Reg.SPEED.get()));
        BlockPos at = m.getBlockPos(); h.getLevel().destroyBlock(at, true); var found = h.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(at).inflate(3));
        for (Item i : new Item[]{Items.GRAVEL, Reg.SPEED.get(), Reg.SIEVE.asItem()}) eq(h, i == Items.GRAVEL ? 33 : 1, found.stream().filter(e -> e.getItem().is(i)).mapToInt(e -> e.getItem().getCount()).sum(), "dropped " + i); found.forEach(ItemEntity::discard); h.succeed();
    }
    /** shift-clicking everything back and forth never changes how much there is, and the runes find their slots */
    @GameTest(template = "arena") public static void windowKeepsItems(GameTestHelper h) {
        SieveBE m = place(h, Reg.SIEVE.get(), MID, Direction.NORTH); ServerPlayer p = player(h, GameType.SURVIVAL);
        Item[] all = {Items.COBBLESTONE, Reg.SPEED.get(), Items.DIAMOND, Items.FLINT}; int[] n = {100, 5, 9, 20};
        for (int i = 0; i < 2; i++) p.getInventory().add(new ItemStack(Items.COBBLESTONE, 50)); p.getInventory().add(new ItemStack(Reg.SPEED.get(), 5)); p.getInventory().add(new ItemStack(Items.DIAMOND, 9)); m.items.setStackInSlot(2, new ItemStack(Items.FLINT, 20));
        MachineMenu menu = new MachineMenu(5, p.getInventory(), m); p.containerMenu = menu;
        for (int round = 0; round < 3; round++) for (int s = 0; s < menu.slots.size(); s++) {
            menu.clicked(s, 0, ClickType.QUICK_MOVE, p);
            for (int i = 0; i < all.length; i++) eq(h, n[i], held(m, all[i]) + p.getInventory().countItem(all[i]), all[i] + " after clicking slot " + s);
        }
        menu.slots.get(13).set(ItemStack.EMPTY); p.getInventory().clearContent(); p.getInventory().add(new ItemStack(Reg.THRIFT.get(), 2)); int from = -1;
        for (int s = 16; s < menu.slots.size(); s++) if (menu.slots.get(s).getItem().is(Reg.THRIFT.get())) from = s;
        menu.clicked(from, 0, ClickType.QUICK_MOVE, p); check(h, menu.slots.get(13).getItem().is(Reg.THRIFT.get()) && menu.slots.get(13).getItem().getCount() == 1, "rune slot holds " + menu.slots.get(13).getItem()); h.succeed();
    }
    /** compressing and unpacking gives back what went in, every tier; and the plain 3x3 of a vanilla block stays free for other mods */
    @GameTest(template = "arena") public static void compressingIsEven(GameTestHelper h) {
        var l = h.getLevel(); var rm = l.getRecipeManager(); Block[] first = {Blocks.COBBLESTONE, Blocks.IRON_BLOCK, Blocks.COPPER_BLOCK, Blocks.GOLD_BLOCK, Reg.STARDUST_BLOCK.get()}; int m = 0;
        for (var line : Reg.COMPRESSED.values()) {
            Block small = first[m++];
            for (int t = 0; t < line.size(); t++) {
                boolean bound = t == 0 && small != Reg.STARDUST_BLOCK.get(); List<ItemStack> grid = new ArrayList<>(Collections.nCopies(9, new ItemStack(small))); Block big = line.get(t).get();
                if (bound) { check(h, rm.getRecipeFor(RecipeType.CRAFTING, CraftingInput.of(3, 3, grid), l).isEmpty(), "plain 3x3 of " + small + " is taken"); grid.set(4, new ItemStack(Reg.STARDUST.get())); }
                var up = CraftingInput.of(3, 3, grid); var a = rm.getRecipeFor(RecipeType.CRAFTING, up, l); check(h, a.isPresent() && a.get().value().assemble(up, l.registryAccess()).is(big.asItem()), "can't make " + big);
                var one = CraftingInput.of(1, 1, List.of(new ItemStack(big))); var b = rm.getRecipeFor(RecipeType.CRAFTING, one, l); ItemStack back = b.isEmpty() ? ItemStack.EMPTY : b.get().value().assemble(one, l.registryAccess());
                check(h, back.is(small.asItem()) && back.getCount() == (bound ? 8 : 9), big + " unpacks to " + back); small = big;
            }
        }
        h.succeed();
    }
}
