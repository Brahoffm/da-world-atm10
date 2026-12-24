package com.daworld.starwrought.test;

import com.daworld.starwrought.Reg;
import com.daworld.starwrought.Starwrought;
import com.daworld.starwrought.creative.*;
import com.daworld.starwrought.gear.Relics;
import com.daworld.starwrought.machine.*;
import com.daworld.starwrought.singularity.Kind;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.List;

import static com.daworld.starwrought.test.MachineTests.*;

/** Headless checks of the creative items, the last recipe, and Looting on the bosses' relics. */
@GameTestHolder(Starwrought.MODID)
@PrefixGameTestTemplate(false)
public final class WonderTests {
    static WonderBE put(GameTestHelper h, WonderBlock b, BlockPos at) { h.setBlock(at, b); return (WonderBE) h.getLevel().getBlockEntity(h.absolutePos(at)); }
    static int count(ChestBlockEntity c) { int n = 0; for (int k = 0; k < c.getContainerSize(); k++) n += c.getItem(k).getCount(); return n; }

    @GameTest(template = "arena") public static void eachWonderTakesOneCosmicHole(GameTestHelper h) {
        var rm = h.getLevel().getRecipeManager(); var all = rm.getAllRecipesFor(Reg.FORGING.get());
        for (Item w : List.of(Reg.ENDLESS_CELL.asItem(), Reg.ENDLESS_DRUM.asItem(), Reg.BOUNDLESS_CRATE.asItem(), Reg.TIMELESS_RUNE.asItem(), Reg.PERFECT.get(), Reg.CROWN.get(), Reg.UNMAKER.get(), Reg.KEY.get())) {
            var r = all.stream().filter(x -> x.value().result().is(w)).toList(); eq(h, 1, r.size(), "recipes of " + w); int n = 0; for (int k = 0; k < 81; k++) if (r.getFirst().value().at(k).test(Reg.COSMIC_HOLE.toStack())) n++; eq(h, 1, n, "Cosmic Black Holes in " + w);
        }
        var c = all.stream().filter(x -> x.value().result().is(Reg.COSMIC_HOLE.get())).toList(); eq(h, 1, c.size(), "recipes of the Cosmic Black Hole that count here"); int holes = 0, relics = 0;
        for (int k = 0; k < 81; k++) { var i = c.getFirst().value().at(k); check(h, !i.isEmpty(), "an empty place"); if (i.test(Reg.BLACK_HOLE_1.toStack())) holes++; for (var r : Reg.MACHINE_RELICS.values()) if (i.test(r.toStack())) relics++; }
        eq(h, 4, holes, "Black Holes 1x"); eq(h, 32, relics, "machine relics"); h.succeed();
    }
    @GameTest(template = "arena", timeoutTicks = 40) public static void cellNeverRunsOut(GameTestHelper h) {
        CellBE c = place(h, Reg.CELL.get(), MID.east(), Direction.NORTH); WonderBE w = put(h, Reg.ENDLESS_CELL.get(), MID); eq(h, 123_456_789, w.power.extractEnergy(123_456_789, false), "taken out"); eq(h, 0, w.power.receiveEnergy(5, false), "put in");
        h.runAfterDelay(3, () -> { eq(h, CellBE.CAP, c.energy.getEnergyStored(), "in the cell beside it"); h.succeed(); });
    }
    @GameTest(template = "arena") public static void drumNeverRunsDry(GameTestHelper h) {
        WonderBE w = put(h, Reg.ENDLESS_DRUM.get(), MID); check(h, w.liquid.drain(1000, IFluidHandler.FluidAction.EXECUTE).isEmpty(), "an empty one gives nothing"); w.fluid(new FluidStack(Fluids.LAVA, 1)); for (int k = 0; k < 3; k++) eq(h, 5_000_000, w.liquid.drain(5_000_000, IFluidHandler.FluidAction.EXECUTE).getAmount(), "lava");
        var t = w.saveWithFullMetadata(h.getLevel().registryAccess()); WonderBE b = put(h, Reg.ENDLESS_DRUM.get(), MID.east(2)); b.loadWithComponents(t, h.getLevel().registryAccess()); check(h, b.fluid().is(Fluids.LAVA), "remembered"); h.succeed();
    }
    @GameTest(template = "arena", timeoutTicks = 80) public static void crateGivesAtItsPace(GameTestHelper h) {
        var r = h.getLevel().registryAccess();
        for (var i : List.of(Reg.KINDS.get(Kind.MATTER).get(0), Reg.KINDS.get(Kind.SOUL).get(5), Reg.BLACK_HOLE, Reg.BLACK_HOLE_1, Reg.COSMIC_HOLE, Reg.HEART, Reg.ESSENCE, Reg.CORE, Reg.PERFECT, Reg.CROWN, Reg.UNMAKER, Reg.KEY, Reg.MACHINE_RELICS.get(MachineRelic.RIFT))) check(h, WonderBE.cant(new ItemStack(i.get())) != null, i.getId() + " can be copied");
        for (var b : List.of(Reg.ENDLESS_CELL, Reg.ENDLESS_DRUM, Reg.BOUNDLESS_CRATE, Reg.TIMELESS_RUNE)) check(h, WonderBE.cant(b.toStack()) != null, b.getId() + " can be copied");
        ItemStack s = new ItemStack(Items.DIAMOND_SWORD); check(h, WonderBE.cant(s) == null, "a plain sword"); s.enchant(r.lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.SHARPNESS), 5); check(h, WonderBE.cant(s) != null, "an enchanted one");
        h.setBlock(MID.east(), Blocks.CHEST); WonderBE w = put(h, Reg.BOUNDLESS_CRATE.get(), MID); w.item(new ItemStack(Items.DIAMOND, 7)); ChestBlockEntity c = h.getBlockEntity(MID.east());
        h.runAfterDelay(60, () -> { int n = count(c); check(h, n >= 128 && n <= 256, "in 3 seconds: " + n); h.succeed(); });
    }
    @GameTest(template = "arena", timeoutTicks = 80) public static void runeFinishesTheWork(GameTestHelper h) {
        SieveBE m = place(h, Reg.SIEVE.get(), MID, Direction.NORTH), far = place(h, Reg.SIEVE.get(), MID.west(10), Direction.NORTH); for (SieveBE x : List.of(m, far)) { x.items.setStackInSlot(0, new ItemStack(Items.COBBLESTONE, 64)); x.energy.set(x.energy.getMaxEnergyStored()); }
        WonderBE w = put(h, Reg.TIMELESS_RUNE.get(), MID.east(2)); h.runAfterDelay(25, () -> { eq(h, 1, w.near(), "machines near"); int left = m.items.getStackInSlot(0).getCount(); check(h, left < 60, "left beside it: " + left); check(h, far.items.getStackInSlot(0).getCount() >= 63, "too far: " + far.items.getStackInSlot(0).getCount()); h.succeed(); });
    }
    /** hurried, a big machine's relic still takes as long as ever */
    @GameTest(template = "arena") public static void runeLeavesRelicsAlone(GameTestHelper h) {
        PressBE m = built(h, Reg.PRESS.get(), Direction.EAST); var reg = h.getLevel().registryAccess(); var t = m.saveWithFullMetadata(reg); t.putLong("worked", 0); m.loadWithComponents(t, reg);
        for (int k = 0; k < 200; k++) { if (k % 20 == 0) LateTests.full(m); m.items.setStackInSlot(0, new ItemStack(Items.COBBLESTONE, 64)); m.hurry(); m.serverTick(); }
        long n = m.saveWithFullMetadata(reg).getLong("worked"); check(h, n > 150 && n <= 200, "work for its relic in 200 ticks: " + n); h.succeed();
    }
    @GameTest(template = "arena") public static void crownGuards(GameTestHelper h) {
        ServerPlayer p = player(h, GameType.SURVIVAL); BlockPos a = h.absolutePos(MID); h.setBlock(MID.below(), Blocks.STONE); p.moveTo(a.getX() + .5, a.getY(), a.getZ() + .5); var hit = p.damageSources().lava();
        p.setItemSlot(EquipmentSlot.HEAD, Reg.CROWN.toStack()); float was = p.getHealth(); p.invulnerableTime = 0; p.hurt(hit, 500); eq(h, was, p.getHealth(), "health"); p.setOnGround(true); p.tickCount = 20; Crown.tick(p); p.moveTo(p.getX(), h.getLevel().getMinBuildHeight() - 20, p.getZ()); Crown.tick(p); check(h, Math.abs(p.getY() - a.getY()) < 1.5, "carried back to " + p.getY() + ", not " + a.getY());
        check(h, p.getMaxHealth() > 0 && Reg.CROWN.toStack().is(net.minecraft.tags.ItemTags.HEAD_ARMOR), "a head piece"); p.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY); check(h, !Crown.guards(p), "without it"); h.succeed();
    }
    @GameTest(template = "arena") public static void unmakerBreaksBedrock(GameTestHelper h) {
        ServerPlayer p = player(h, GameType.SURVIVAL); BlockPos at = h.absolutePos(MID); p.moveTo(at.getX() + 1.5, at.getY(), at.getZ() + .5); p.setItemInHand(InteractionHand.MAIN_HAND, Reg.UNMAKER.toStack()); h.setBlock(MID, Blocks.BEDROCK);
        java.util.function.Consumer<BlockEvent.BreakEvent> claim = e -> { if (e.getPos().equals(at)) e.setCanceled(true); }; NeoForge.EVENT_BUS.addListener(claim); check(h, !Unmaker.unmake(p, at), "broken in claimed land"); h.assertBlockPresent(Blocks.BEDROCK, MID); NeoForge.EVENT_BUS.unregister(claim);
        check(h, Unmaker.unmake(p, at), "bedrock holds"); h.assertBlockPresent(Blocks.AIR, MID); h.setBlock(MID, Blocks.BARRIER); check(h, !Unmaker.unmake(p, at), "a barrier"); check(h, Blocks.OBSIDIAN.defaultBlockState().getDestroyProgress(p, h.getLevel(), at) >= 1, "obsidian in one hit"); h.succeed();
    }
    @GameTest(template = "arena") public static void keyTakesYouBack(GameTestHelper h) {
        ServerPlayer p = player(h, GameType.SURVIVAL); BlockPos a = h.absolutePos(MID); p.moveTo(a.getX() + .5, a.getY(), a.getZ() + .5); ItemStack k = Reg.KEY.toStack(); p.setItemInHand(InteractionHand.MAIN_HAND, k);
        check(h, HorizonKey.asked(p, new HorizonKey.Ask(true, HorizonKey.MARK, 0, " Home ")), "marked"); eq(h, "Home", HorizonKey.marks(k).getFirst().name(), "name"); check(h, ItemStack.matches(k, ItemStack.parseOptional(h.getLevel().registryAccess(), (net.minecraft.nbt.CompoundTag) k.save(h.getLevel().registryAccess()))), "saved and loaded"); p.moveTo(a.getX() + 30, a.getY() + 5, a.getZ());
        check(h, HorizonKey.asked(p, new HorizonKey.Ask(true, HorizonKey.GO, 0, "")), "went"); check(h, p.blockPosition().distManhattan(a) <= 1, "at " + p.blockPosition()); check(h, !HorizonKey.asked(p, new HorizonKey.Ask(true, HorizonKey.GO, 3, "")), "a place that isn't there"); check(h, HorizonKey.asked(p, new HorizonKey.Ask(true, HorizonKey.FORGET, 0, "")) && HorizonKey.marks(k).isEmpty(), "forgotten"); h.succeed();
    }
    @GameTest(template = "arena") public static void perfectTurns(GameTestHelper h) {
        ServerPlayer p = player(h, GameType.SURVIVAL); ItemStack s = Reg.PERFECT.toStack(); p.setItemInHand(InteractionHand.MAIN_HAND, s); for (int k = 0; k < 10; k++) { eq(h, Kind.ALL[k % 5], PerfectItem.kind(s), "kind"); s.use(h.getLevel(), p, InteractionHand.MAIN_HAND); } PressBE m = built(h, Reg.PRESS.get(), Direction.EAST); check(h, !m.items.isItemValid(0, s), "a press takes it"); h.succeed();
    }
    @GameTest(template = "arena") public static void lootingFindsASecondRelic(GameTestHelper h) {
        ServerPlayer p = player(h, GameType.SURVIVAL); var loot = h.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.LOOTING); eq(h, 0f, Relics.second(p), "bare hands");
        for (int n : new int[]{3, 5, 9}) { ItemStack s = new ItemStack(Items.IRON_SWORD); s.enchant(loot, n); p.setItemInHand(InteractionHand.MAIN_HAND, s); check(h, Math.abs(Relics.second(p) - Math.min(1, n * .2f)) < .001, "Looting " + n + ": " + Relics.second(p)); }
        BlockPos a = h.absolutePos(MID); p.moveTo(a.getX(), a.getY(), a.getZ()); p.getInventory().add(ItemStack.EMPTY); Relics.died(h.getLevel(), net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("dwquests", "echo"), p.position()); eq(h, 2, p.getInventory().countItem(Reg.MIRROR.get()), "relics with Looting IX"); h.succeed();
    }
}
