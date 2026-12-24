package com.daworld.ironstar.test;

import com.daworld.ironstar.*;
import com.daworld.ironstar.block.*;
import com.daworld.ironstar.block.EaterBlocks.*;
import com.daworld.ironstar.item.*;
import com.daworld.ironstar.machine.*;
import com.daworld.ironstar.world.*;
import net.minecraft.core.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.*;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.gametest.*;

import java.util.*;

import static com.daworld.ironstar.test.StageOneTests.*;
import static com.daworld.ironstar.test.StageTwoTests.*;

/** Headless checks of stage 6: the Worldeater goes up by itself, digs, feeds its rooms and comes down again without losing anything; air, weight and the way there and back. */
@GameTestHolder(IronStar.MODID)
@PrefixGameTestTemplate(false)
public final class StageSixTests {
    private static final int TOP = 40, UNITS = 11;
    /** a plate of beltrock far from the other tests; the controller goes to the place this gives back */
    private static BlockPos plate(ServerLevel l, int n) {
        BlockPos c = new BlockPos(8000 + n * 200, TOP, 4000); for (int x = c.getX() - 48 >> 4; x <= c.getX() + 48 >> 4; x++) for (int z = c.getZ() - 48 >> 4; z <= c.getZ() + 48 >> 4; z++) { l.setChunkForced(x, z, true); l.getChunk(x, z); }
        l.removeBlock(c, false); for (BlockPos p : BlockPos.betweenClosed(c.offset(-42, 0, -42), c.offset(42, 38, 42))) if (!l.getBlockState(p).isAir()) l.setBlock(p, Blocks.AIR.defaultBlockState(), 2 | 16);
        BlockState r = Reg.STONE.get("beltrock").get().defaultBlockState(); for (BlockPos p : BlockPos.betweenClosed(c.offset(-42, -14, -42), c.offset(42, -1, 42))) if (!l.getBlockState(p).is(r.getBlock())) l.setBlock(p, r, 2 | 16);
        for (BlockPos p : BlockPos.betweenClosed(c.offset(6, -5, 0), c.offset(16, -1, 6))) l.setBlock(p, Blocks.AIR.defaultBlockState(), 2 | 16);                          // one leg stands in a hole
        net.minecraft.server.commands.FillBiomeCommand.fill(l, c.offset(-4, -4, -4), c.offset(4, 4, 4), l.registryAccess().lookupOrThrow(Registries.BIOME).getOrThrow(ResourceKey.create(Registries.BIOME, IronStar.rl("shattered_belt")))); return c;
    }
    private static EaterBE start(ServerLevel l, BlockPos c, Direction f) { l.setBlock(c, Reg6.CONTROLLER.get().defaultBlockState().setValue(HeatBlock.FACING, f), 3); return (EaterBE) l.getBlockEntity(c); }
    private static void give(ServerPlayer p, List<ItemStack> s) { p.getInventory().clearContent(); for (ItemStack i : s) for (int n = i.getCount(); n > 0; n -= i.getMaxStackSize()) p.getInventory().add(i.copyWithCount(Math.min(n, i.getMaxStackSize()))); }
    private static void grow(GameTestHelper h, EaterBE b) { int s = b.stage(); for (int k = 0; k < 4000 && b.building(); k++) b.serverTick(); eq(h, s + 1, b.stage(), "stage after building"); }
    private static void add(GameTestHelper h, EaterBE b, ServerPlayer p, Deck d) { b.pick(d.ordinal()); check(h, b.chosen() == d.ordinal(), d + " can't be picked"); give(p, b.needs()); check(h, b.load(p) && b.building(), d + " doesn't start"); check(h, p.getInventory().isEmpty(), d + ": parts left over"); for (int k = 0; k < 4000 && b.building(); k++) b.serverTick(); check(h, b.has(d), d + " doesn't stand"); }
    private static int standing(EaterBE b) { Set<BlockPos> s = new HashSet<>(); for (int n = 0; n < UNITS; n++) if (n < 4 ? n < b.stage() : b.has(n - 4)) s.addAll(b.places(n)); return s.size(); }
    private static int fixed(ServerLevel l, BlockPos c) { int n = 0; for (BlockPos p : BlockPos.betweenClosed(c.offset(-42, -14, -42), c.offset(42, 38, 42))) if (GiantBlocks.fixed(l.getBlockState(p))) n++; return n; }
    private static ServerPlayer miner(GameTestHelper h, BlockPos c) { ServerPlayer p = player(h); p.moveTo(c.getX() + .5, TOP, c.getZ() - 2.5); return p; }
    private static void done(EaterBE b, ServerPlayer p) { p.setGameMode(GameType.CREATIVE); while (b.stage() < 4) { if (!b.load(p)) throw new GameTestAssertException("stage " + b.stage() + " doesn't start"); for (int k = 0; k < 4000 && b.building(); k++) b.serverTick(); } }

    @GameTest(template = "arena", timeoutTicks = 600) public static void worldeaterRisesAndFolds(GameTestHelper h) {
        ServerLevel l = h.getLevel(); BlockPos c = plate(l, 0); EaterBE b = start(l, c, Direction.NORTH); ServerPlayer p = miner(h, c); Component(h, EaterBE.refuse(l, c, Direction.NORTH, p)); check(h, EaterBE.refuse(l, h.absolutePos(BlockPos.ZERO), Direction.NORTH, p) != null, "it fits outside the belt");
        // loose rock in the way is dug off, anything else stops it
        BlockPos rock = b.plan(0).stream().map(s -> c.offset(s.at())).filter(q -> q.getY() == TOP + 1).findFirst().orElseThrow(); l.setBlock(rock, Reg.STONE.get("beltrock").get().defaultBlockState(), 3); check(h, EaterBE.unfit(l, c, Direction.NORTH, p) == null, "belt rock is in its way"); l.setBlock(rock, Blocks.STONE_BRICKS.defaultBlockState(), 3); give(p, b.needs()); check(h, EaterBE.unfit(l, c, Direction.NORTH, p) != null && !b.load(p) && !p.getInventory().isEmpty(), "a wall in the way did not matter"); l.setBlock(rock, Reg.STONE.get("beltrock").get().defaultBlockState(), 3);
        for (int s = 0; s < 4; s++) { List<ItemStack> need = b.needs(); give(p, need.subList(0, need.size() - 1)); b.load(p); check(h, !b.building() && p.getInventory().isEmpty(), "began without all parts, or left some"); check(h, b.goods.insertItem(0, need.getLast().copy(), false).isEmpty() && b.building(), "the last part through a hopper"); grow(h, b); eq(h, standing(b), fixed(l, c), "blocks standing at stage " + (s + 1)); }
        check(h, standing(b) > 3000, "too small: " + standing(b)); check(h, p.getAdvancements().getOrStartProgress(p.server.getAdvancements().get(IronStar.rl("worldeater"))).isDone(), "no advancement"); check(h, EaterBE.refuse(l, c.offset(60, 0, 0), Direction.NORTH, null) != null, "two side by side");
        for (Deck d : Deck.values()) { add(h, b, p, d); eq(h, standing(b), fixed(l, c), "blocks standing with " + d); } check(h, p.getAdvancements().getOrStartProgress(p.server.getAdvancements().get(IronStar.rl("all_decks"))).isDone(), "no advancement for all rooms");
        for (int k = 0; k < 300; k++) b.mendAll(); for (Deck d : Deck.values()) for (var s : b.plan(4 + d.ordinal())) check(h, l.getBlockState(c.offset(s.at())).is(s.state().getBlock()), d + ": mending spoiled " + s.at());
        // one room off: its parts, circuit and supply come back, and the railing too
        p.getInventory().clearContent(); int r = Deck.AIR.ordinal(); b.circuits.setStackInSlot(r, new ItemStack(Reg.BOARD.get())); b.supplies.setStackInSlot(r, new ItemStack(Reg6.SUPPLY.get(Deck.AIR).get(), 2)); b.fold(p, b.places(4 + r).getFirst()); check(h, b.taking(), "a torch on the Air Room does nothing"); for (int k = 0; k < 2000 && b.taking(); k++) b.serverTick();
        check(h, !b.has(Deck.AIR) && b.stage() == 4, "more than the room came off"); eq(h, standing(b), fixed(l, c), "blocks standing without the Air Room"); for (ItemStack s : b.print.parts(4 + r)) eq(h, s.getCount(), has(p.getInventory(), s.getItem()), "back from the room: " + s); eq(h, 1, has(p.getInventory(), Reg.BOARD.get()), "its circuit"); eq(h, 1, has(p.getInventory(), Reg6.SUPPLY.get(Deck.AIR).get()), "its waiting supply"); eq(h, 1, has(p.getInventory(), Reg6.USED.get(Deck.AIR).get()), "the supply that was running");
        // and down
        p.getInventory().clearContent(); b.rods.setStackInSlot(0, new ItemStack(Reg4.RODS.get(RodItem.Kind.CORE).get())); BlockPos leg = b.places(0).stream().filter(q -> q.getY() == TOP + 3).findFirst().orElseThrow(); check(h, Reg3.big(l, leg) == b, "a torch on a leg doesn't find the machine"); b.fold(p); for (int k = 0; k < 8000 && b.folding(); k++) b.serverTick(); check(h, !b.begun(), "still folding"); eq(h, 0, fixed(l, c), "pieces left");
        Map<Item, Integer> back = new HashMap<>(); for (ItemStack s : p.getInventory().items) if (!s.isEmpty()) back.merge(s.getItem(), s.getCount(), Integer::sum); for (ItemEntity e : l.getEntitiesOfClass(ItemEntity.class, new AABB(c).inflate(60))) { back.merge(e.getItem().getItem(), e.getItem().getCount(), Integer::sum); e.discard(); }
        Map<Item, Integer> all = new HashMap<>(); for (int n = 0; n < UNITS; n++) if (n != 4 + r) for (ItemStack s : b.print.parts(n)) all.merge(s.getItem(), s.getCount(), Integer::sum); all.forEach((i, n) -> eq(h, n, back.getOrDefault(i, 0), "back: " + i)); check(h, b.rods.getStackInSlot(0).getCount() == 1, "the rod is gone"); b.gone(); l.removeBlock(c, false); h.succeed();
    }
    private static void Component(GameTestHelper h, net.minecraft.network.chat.Component no) { check(h, no == null, "it doesn't fit here: " + (no == null ? "" : no.getString())); }

    @GameTest(template = "arena", timeoutTicks = 600) public static void worldeaterDigs(GameTestHelper h) {
        ServerLevel l = h.getLevel(); BlockPos c = plate(l, 1); EaterBE b = start(l, c, Direction.EAST); ServerPlayer p = miner(h, c); b.owner("digger_test"); done(b, p); check(h, EaterBE.refuse(l, c, Direction.EAST, p) == null, "turned east it doesn't fit"); b.deposit(100_000); long had = b.seam(); check(h, had >= 100_000, "deposit " + had);
        // power: two rods, forty times what they give elsewhere, and only while it is wanted
        b.serverTick(); eq(h, HeatBE.Status.NO_HEAD, b.status(), "without teeth"); check(h, b.goods.insertItem(0, new ItemStack(Reg4.RODS.get(RodItem.Kind.CORE).get()), false).isEmpty(), "a rod through a hopper"); check(h, b.goods.insertItem(0, new ItemStack(Reg6.TEETH.get()), false).isEmpty(), "teeth through a hopper"); int was = b.cell.getEnergyStored(); b.serverTick(); b.serverTick(); check(h, b.cell.getEnergyStored() - was > 2 * (1200 * 40 - 17_000), "the reactor gives " + (b.cell.getEnergyStored() - was) / 2); eq(h, HeatBE.Status.WORKING, b.status(), "with teeth and a rod");
        for (int k = 0; k < 800; k++) { b.serverTick(); if (k % 100 == 99) { if (k > 600) check(h, count(b, null) > 0, "nothing dug up"); for (int q = 0; q < b.store.getSlots() - 1 && k < 700; q++) b.store.setStackInSlot(q, ItemStack.EMPTY); } } check(h, b.seam() < had, "the seam doesn't shrink"); check(h, b.head.getStackInSlot(0).getDamageValue() > 20, "teeth don't wear"); eq(h, HeatBE.Status.WORKING, b.status(), "after a while");
        // the store runs full and nothing is lost on the way
        for (int q = 0; q < b.store.getSlots(); q++) b.store.setStackInSlot(q, new ItemStack(Items.STICK, 64)); for (int k = 0; k < 60; k++) b.serverTick(); eq(h, HeatBE.Status.FULL, b.status(), "a full store"); clear(b);
        // rooms: sort for diamonds, crush, send home
        for (Deck d : Deck.values()) { b.pick(d.ordinal()); check(h, b.load(p), d + " doesn't start"); for (int k = 0; k < 4000 && b.building(); k++) b.serverTick(); b.circuits.setStackInSlot(d.ordinal(), new ItemStack(Reg5.CIRCUIT.get())); } clear(b); b.act(p, Deck.RELAY.ordinal(), c); while (b.wanted() != Items.RAW_IRON) b.look(1); b.cell.set(EaterBE.POWER / 2); clear(b); for (int k = 0; k < 300; k++) b.serverTick(); check(h, count(b, Items.RAW_IRON) == 0 && count(b, it("iron_dust")) > 60, "sorted and crushed iron: " + count(b, it("iron_dust")) + ", raw " + count(b, Items.RAW_IRON)); b.act(p, Deck.CRUSHER.ordinal(), c); clear(b); for (int k = 0; k < 200; k++) b.serverTick(); check(h, count(b, Items.RAW_IRON) > 20, "raw iron: " + count(b, Items.RAW_IRON));
        SimpleContainer box = RelayBox.of(l.getServer(), "digger_test"); box.clearContent(); b.act(p, Deck.RELAY.ordinal(), c); b.store.setStackInSlot(20, new ItemStack(Reg4.SPENT.get())); for (int k = 0; k < 100; k++) b.serverTick(); check(h, box.countItem(Items.RAW_IRON) > 20, "nothing was sent home"); eq(h, 1, count(b, Reg4.SPENT.get()), "spent rods stay");
        // the other end: out of a pad into the chest under it
        h.setBlock(MID, Blocks.CHEST); h.setBlock(MID.above(), Reg6.RELAY_PAD.get()); BeltBlocks.PadBE pad = (BeltBlocks.PadBE) h.getBlockEntity(MID.above()); pad.owner = "digger_test"; int sent = box.countItem(Items.RAW_IRON); check(h, l.getCapability(Capabilities.ItemHandler.BLOCK, h.absolutePos(MID.above()), Direction.UP).getSlots() == RelayBox.SLOTS, "a hopper finds no box");
        // supplies: one is used, lasts an hour and comes back used
        int s = Deck.SORTER.ordinal(); b.goods.insertItem(0, new ItemStack(Reg6.SUPPLY.get(Deck.SORTER).get(), 2), false); b.serverTick(); eq(h, 6, b.room(Deck.SORTER), "with a supply"); eq(h, 1, b.supplies.getStackInSlot(s).getCount(), "supplies left"); b.supplies.setStackInSlot(s, ItemStack.EMPTY); b.left(s, 2); clear(b); b.serverTick(); b.serverTick(); check(h, count(b, Reg6.USED.get(Deck.SORTER).get()) == 1, "no used screen"); eq(h, 4, b.room(Deck.SORTER), "after it ran out");
        // Coreglass, blunt teeth, and the air and weight on board
        clear(b); b.act(p, Deck.RELAY.ordinal(), c); int glass = 0; for (int k = 0; k < 700; k++) { b.serverTick(); if (k % 20 == 0) { glass += count(b, Reg6.COREGLASS.get()); b.cell.set(EaterBE.POWER / 2); clear(b); } } check(h, glass >= 1, "no Coreglass"); ItemStack t = b.head.getStackInSlot(0); t.setDamageValue(t.getMaxDamage() - 1); b.serverTick(); eq(h, 1, count(b, Reg6.USED_TEETH.get()), "used teeth"); check(h, b.head.getStackInSlot(0).isEmpty(), "blunt teeth stay on");
        BlockPos in = b.places(1).getFirst(); check(h, b.covers(in.getX(), in.getY(), in.getZ()) && b.weighs(), "no air on board"); check(h, !b.covers(c.getX() + 100, TOP, c.getZ()), "air a hundred blocks away"); CompoundCheck(h, b);
        h.runAfterDelay(30, () -> { int got = 0; var chest = l.getCapability(Capabilities.ItemHandler.BLOCK, h.absolutePos(MID), Direction.UP); for (int k = 0; k < chest.getSlots(); k++) if (chest.getStackInSlot(k).is(Items.RAW_IRON)) got += chest.getStackInSlot(k).getCount(); eq(h, sent, got + box.countItem(Items.RAW_IRON), "iron through the pad"); check(h, got > 0, "the pad fills no chest"); b.gone(); l.removeBlock(c, false); h.succeed(); });
    }
    private static void CompoundCheck(GameTestHelper h, EaterBE b) { var r = h.getLevel().registryAccess(); var t = b.saveWithFullMetadata(r); EaterBE q = (EaterBE) net.minecraft.world.level.block.entity.BlockEntity.loadStatic(b.getBlockPos(), b.getBlockState(), t, r); check(h, q != null && q.stage() == 4 && q.has(Deck.LENS) && q.wanted() == b.wanted() && q.rods.getStackInSlot(0).getCount() == b.rods.getStackInSlot(0).getCount(), "it forgets things when saved"); }
    private static int count(EaterBE b, Item i) { int n = 0; for (int k = 0; k < b.store.getSlots(); k++) { ItemStack s = b.store.getStackInSlot(k); if (i == null || s.is(i)) n += s.getCount(); } return n; }
    private static void clear(EaterBE b) { for (int k = 0; k < b.store.getSlots(); k++) b.store.setStackInSlot(k, ItemStack.EMPTY); }

    @GameTest(template = "arena") public static void airAndWeight(GameTestHelper h) {
        ServerPlayer p = player(h); BlockPos a = h.absolutePos(MID); p.moveTo(a.getX() + 2.5, a.getY(), a.getZ() + .5); check(h, !Belt.breathes(p), "air from nowhere"); h.setBlock(MID, Reg6.AIR_MAKER.get()); BeltBlocks.AirBE b = (BeltBlocks.AirBE) h.getBlockEntity(MID); b.onLoad(); b.serverTick(); check(h, !Belt.breathes(p), "air without power"); b.cell.set(10_000); b.serverTick(); check(h, Belt.breathes(p) && !Belt.weighs(p), "no air by a running Air Maker"); p.moveTo(a.getX() + 14, a.getY(), a.getZ()); check(h, !Belt.breathes(p), "air from 14 blocks away"); for (int k = 0; k < 500; k++) b.serverTick(); check(h, b.cell.getEnergyStored() < 20 && !h.getBlockState(MID).getValue(HeatBlock.LIT), "it uses no power"); h.setBlock(MID, Blocks.AIR);
        for (var s : new Object[][]{{EquipmentSlot.HEAD, "hood"}, {EquipmentSlot.CHEST, "jacket"}, {EquipmentSlot.LEGS, "trousers"}, {EquipmentSlot.FEET, "boots"}}) p.setItemSlot((EquipmentSlot) s[0], new ItemStack(it("sealed_" + s[1]))); check(h, Belt.breathes(p), "the Sealed Suit holds no air"); p.setItemSlot(EquipmentSlot.FEET, new ItemStack(it("drift_boots"))); check(h, Belt.breathes(p), "Drift Boots spoil the Sealed Suit"); p.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY); check(h, !Belt.breathes(p), "three pieces are enough");
        double g = p.getAttributeValue(Attributes.GRAVITY); Belt.lighten(p, true); Belt.lighten(p, true); check(h, Math.abs(g * .34 - p.getAttributeValue(Attributes.GRAVITY)) < .001, "weight in the belt: " + p.getAttributeValue(Attributes.GRAVITY)); Belt.lighten(p, false); check(h, Math.abs(g - p.getAttributeValue(Attributes.GRAVITY)) < .0001, "weight at home"); h.succeed();
    }
    @GameTest(template = "arena") public static void sunmelt(GameTestHelper h) {
        FluidStack f = new FluidStack(Reg6.SUNMELT.still().get(), 1000); eq(h, 10, EngineBE.heat(f), "heat of Sunmelt"); eq(h, 8, EngineBE.heat(new FluidStack(Reg3.COREMELT.still().get(), 1000)), "heat of Coremelt"); check(h, ClashBE.power(10, 0) == 2 * ClashBE.power(8, 0), "the Clash Generator doesn't care");
        for (var m : List.of(Reg3.COREMELT, Reg6.SUNMELT)) { var b = new ItemStack(Reg3.MELT_BUCKET.get()).getCapability(Capabilities.FluidHandler.ITEM); eq(h, 1000, b.fill(new FluidStack(m.still().get(), 1000), IFluidHandler.FluidAction.EXECUTE), "into a Melt Bucket"); check(h, b.getContainer().is(m.bucket().get()), "the wrong bucket: " + b.getContainer()); FluidStack o = b.drain(1000, IFluidHandler.FluidAction.EXECUTE); check(h, o.is(m.still().get()) && b.getContainer().is(Reg3.MELT_BUCKET.get()), "out of it again: " + o); }
        check(h, RodItem.Kind.CORE.power > RodItem.Kind.CHIME.power && RodItem.Kind.TIDAL.lasts == 28_800, "the new rods"); h.succeed();
    }
    @GameTest(template = "arena") public static void lanceTakesSunmelt(GameTestHelper h) {
        ItemStack lance = new ItemStack(it("melt_lance")); var f = lance.getCapability(Capabilities.FluidHandler.ITEM); eq(h, 0, f.fill(new FluidStack(net.minecraft.world.level.material.Fluids.WATER, 1000), IFluidHandler.FluidAction.EXECUTE), "water in the lance"); eq(h, 1000, f.fill(new FluidStack(Reg6.SUNMELT.still().get(), 1000), IFluidHandler.FluidAction.EXECUTE), "Sunmelt in the lance"); lance = f.getContainer();
        ServerPlayer p = player(h); p.setItemInHand(InteractionHand.MAIN_HAND, lance); BlockPos q = h.absolutePos(MID); h.setBlock(MID, Blocks.STONE); p.getMainHandItem().useOn(new net.minecraft.world.item.context.UseOnContext(p, InteractionHand.MAIN_HAND, new net.minecraft.world.phys.BlockHitResult(q.getCenter(), Direction.UP, q, false)));
        check(h, h.getBlockState(MID).isAir(), "the lance does not melt stone"); eq(h, 875, p.getMainHandItem().getCapability(Capabilities.FluidHandler.ITEM).getFluidInTank(0).getAmount(), "left after one shot"); h.succeed();
    }
    /** the places of a machine keep to themselves: what mods that sort chests look at says there is nothing to sort, and shift-clicking still works */
    @GameTest(template = "arena") public static void sortersLeaveMachinesAlone(GameTestHelper h) {
        ServerPlayer p = player(h); h.setBlock(MID, Reg6.CONTROLLER.get()); EaterBE b = (EaterBE) h.getBlockEntity(MID); EaterMenu m = new EaterMenu(1, p.getInventory(), b); for (int k = 0; k < m.slots.size(); k++) { var s = m.slots.get(k); check(h, s.container == p.getInventory() || s instanceof MachineSlot && s.container.getContainerSize() == 0 && s.container instanceof net.minecraft.world.inventory.CraftingContainer, "a sorter would touch slot " + k); }
        p.getInventory().clearContent(); p.getInventory().setItem(9, new ItemStack(Reg6.TEETH.get())); int at = -1; for (int k = 0; k < m.slots.size(); k++) if (m.slots.get(k).getItem().is(Reg6.TEETH.get())) at = k; m.quickMoveStack(p, at); check(h, b.head.getStackInSlot(0).is(Reg6.TEETH.get()) && p.getInventory().isEmpty(), "shift-click in"); m.quickMoveStack(p, 0); check(h, b.head.getStackInSlot(0).isEmpty() && has(p.getInventory(), Reg6.TEETH.get()) == 1, "shift-click out"); h.succeed();
    }
    /** the land itself, where the test server has the dimension */
    @GameTest(template = "arena", timeoutTicks = 1200) public static void shatteredBelt(GameTestHelper h) {
        ServerLevel l = h.getLevel().getServer().getLevel(Belt.KEY); if (l == null) { com.mojang.logging.LogUtils.getLogger().info("no Shattered Belt on the test server"); h.succeed(); return; }
        int land = 0, all = 0; var g = l.getChunkSource().getGenerator(); for (int x = -640; x <= 640; x += 32) for (int z = -640; z <= 640; z += 32) { all++; if (g.getBaseHeight(x, z, Heightmap.Types.WORLD_SURFACE_WG, l, l.getChunkSource().randomState()) > 8) land++; } com.mojang.logging.LogUtils.getLogger().info("belt: {}% land", 100 * land / all); check(h, land * 100 > all * 25 && land * 100 < all * 90, "land " + 100 * land / all + "%");
        BlockPos p = Belt.land(l, 0, 0); check(h, l.getBlockState(p).is(Reg6.DUST.get()), "no dust on top at " + p + ": " + l.getBlockState(p)); check(h, l.getBiome(p).is(EaterBE.DIGS), "the wrong biome"); h.succeed();
    }

    /** each kind of island: the Worldeater knows it, digs up its own ore there, and the rock holds only ore that belongs in it */
    @GameTest(template = "arena", timeoutTicks = 600) public static void lostIslands(GameTestHelper h) {
        ServerLevel l = h.getLevel(); var biomes = l.registryAccess().registryOrThrow(Registries.BIOME); var features = l.registryAccess().registryOrThrow(Registries.CONFIGURED_FEATURE); BlockPos at = new BlockPos(20000, 100, 4000);
        for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) l.getChunk((at.getX() >> 4) + x, (at.getZ() >> 4) + z);
        for (String[] k : new String[][]{{"lost_meadow", "stone", "raw_copper"}, {"lost_depths", "deepslate", "diamond"}, {"lost_nether", "netherrack", "quartz"}, {"lost_end", "end_stone", "ender_pearl"}}) {
            var b = biomes.getHolderOrThrow(ResourceKey.create(Registries.BIOME, IronStar.rl(k[0]))); check(h, b.is(EaterBE.DIGS), k[0] + " can't be dug"); net.minecraft.server.commands.FillBiomeCommand.fill(l, at.offset(-4, -4, -4), at.offset(4, 4, 4), b); eq(h, "seam_" + k[0], EaterBE.seamKind(l, at), "kind of island");
            var table = l.getServer().reloadableRegistries().getLootTable(ResourceKey.create(Registries.LOOT_TABLE, IronStar.rl("worldeater/seam_" + k[0]))); check(h, table != net.minecraft.world.level.storage.loot.LootTable.EMPTY, "no list for " + k[0]); Set<Item> got = new HashSet<>();
            for (int n = 0; n < 600; n++) for (ItemStack s : table.getRandomItems(new net.minecraft.world.level.storage.loot.LootParams.Builder(l).withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ORIGIN, net.minecraft.world.phys.Vec3.atCenterOf(at)).create(net.minecraft.world.level.storage.loot.parameters.LootContextParamSets.CHEST))) got.add(s.getItem());
            check(h, got.contains(BuiltIn.item(k[2])) && got.stream().anyMatch(i -> net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(i).equals(IronStar.rl("raw_beltium"))), k[0] + " gives " + got); for (Item i : got) check(h, i.getDefaultInstance().is(EaterBE.PICKS), i + " can't be looked for");
            Block rock = BuiltIn.block(k[1]); for (BlockPos q : BlockPos.betweenClosed(at.offset(0, -60, 0), at.offset(15, 20, 15))) l.setBlock(q, rock.defaultBlockState(), 2 | 16); var f = features.get(IronStar.rl(k[0] + "_ores")); if (!k[0].equals("lost_end")) check(h, f.place(l, l.getChunkSource().getGenerator(), l.random, at), "no ore in " + k[0]);
            Map<Block, Integer> ore = new HashMap<>(); for (BlockPos q : BlockPos.betweenClosed(at.offset(0, -60, 0), at.offset(15, 20, 15))) { Block o = l.getBlockState(q).getBlock(); if (o != rock) ore.merge(o, 1, Integer::sum); } int all = ore.values().stream().mapToInt(Integer::intValue).sum();
            var may = ((LostOres.Config) f.config()).veins().stream().flatMap(v -> v.block().stream()).toList(); for (Block o : ore.keySet()) check(h, may.contains(o), o + " in " + k[0]); if (!k[0].equals("lost_end")) check(h, all > 300 && all < 256 * 81 / 5, all + " ore in " + k[0] + ": " + ore);
        }
        eq(h, "seam", EaterBE.seamKind(l, h.absolutePos(BlockPos.ZERO)), "kind elsewhere"); h.succeed();
    }
    private static final class BuiltIn { static Item item(String n) { return net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.withDefaultNamespace(n)); } static Block block(String n) { return net.minecraft.core.registries.BuiltInRegistries.BLOCK.get(net.minecraft.resources.ResourceLocation.withDefaultNamespace(n)); } }
}
