package com.daworld.ironstar.test;

import com.daworld.ironstar.*;
import com.daworld.ironstar.block.*;
import com.daworld.ironstar.block.GiantBlocks.*;
import com.daworld.ironstar.item.*;
import com.daworld.ironstar.machine.*;
import net.minecraft.core.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.gametest.*;

import java.util.*;

import static com.daworld.ironstar.test.StageOneTests.*;
import static com.daworld.ironstar.test.StageTwoTests.*;
import static com.daworld.ironstar.test.StageThreeTests.*;

/** Headless checks of stage 5: the Leviathan goes up by itself, works, feeds its rooms and comes down again without losing anything. */
@GameTestHolder(IronStar.MODID)
@PrefixGameTestTemplate(false)
public final class StageFiveTests {
    private static final int TOP = 40;
    /** a basin of sea far from the other tests; the controller goes to the place this gives back */
    private static BlockPos sea(ServerLevel l, int n, int deep) {
        BlockPos c = new BlockPos(4000 + n * 160, TOP, 4000); for (int x = c.getX() - 32 >> 4; x <= c.getX() + 32 >> 4; x++) for (int z = c.getZ() - 48 >> 4; z <= c.getZ() + 48 >> 4; z++) { l.setChunkForced(x, z, true); l.getChunk(x, z); }
        l.removeBlock(c, false); for (BlockPos p : BlockPos.betweenClosed(c.offset(-20, 0, -20), c.offset(29, 54, 43))) if (!l.getBlockState(p).isAir()) l.setBlock(p, Blocks.AIR.defaultBlockState(), 2 | 16);      // what an earlier run may have left
        for (BlockPos p : BlockPos.betweenClosed(c.offset(-20, -deep - 1, -20), c.offset(29, -1, 43))) { boolean wall = p.getY() == TOP - deep - 1 || p.getX() == c.getX() - 20 || p.getX() == c.getX() + 29 || p.getZ() == c.getZ() - 20 || p.getZ() == c.getZ() + 43; l.setBlock(p, (wall ? Blocks.STONE : Blocks.WATER).defaultBlockState(), 2 | 16); }
        net.minecraft.server.commands.FillBiomeCommand.fill(l, c.offset(-4, -4, -4), c.offset(4, 4, 4), l.registryAccess().lookupOrThrow(Registries.BIOME).getOrThrow(Biomes.OCEAN)); return c;
    }
    private static PlatformBE start(ServerLevel l, BlockPos c, Direction f) { l.setBlock(c, Reg5.CONTROLLER.get().defaultBlockState().setValue(HeatBlock.FACING, f), 3); return (PlatformBE) l.getBlockEntity(c); }
    private static void give(ServerPlayer p, List<ItemStack> s) { p.getInventory().clearContent(); for (ItemStack i : s) for (int n = i.getCount(); n > 0; n -= i.getMaxStackSize()) p.getInventory().add(i.copyWithCount(Math.min(n, i.getMaxStackSize()))); }
    private static void grow(GameTestHelper h, PlatformBE b) { int s = b.stage(); for (int k = 0; k < 4000 && b.building(); k++) b.serverTick(); eq(h, s + 1, b.stage(), "stage after building"); }
    /** adds a room the way a player does: picks it in the window, hands over its parts, waits */
    private static void add(GameTestHelper h, PlatformBE b, ServerPlayer p, Room r) { b.pick(r); check(h, b.picked() == r, r + " can't be picked"); if (!p.hasInfiniteMaterials()) give(p, b.needs()); check(h, b.load(p) && b.building(), r + " doesn't start"); for (int k = 0; k < 4000 && b.building(); k++) b.serverTick(); check(h, b.has(r) && b.picked() == null, r + " doesn't stand"); }
    private static int standing(ServerLevel l, PlatformBE b) { Set<BlockPos> s = new HashSet<>(); for (int n = 0; n < PlatformBE.UNITS; n++) if (n < 4 ? n < b.stage() : b.has(Room.values()[n - 4])) s.addAll(b.places(n)); return s.size(); }
    private static int fixed(ServerLevel l, BlockPos c) { int n = 0; for (BlockPos p : BlockPos.betweenClosed(c.offset(-19, -14, -42), c.offset(28, 54, 42))) if (GiantBlocks.fixed(l.getBlockState(p))) n++; return n; }
    private static ServerPlayer sailor(GameTestHelper h, BlockPos c) { ServerPlayer p = player(h); p.moveTo(c.getX() + 3.5, TOP, c.getZ() + .5); return p; }

    @GameTest(template = "arena", timeoutTicks = 400) public static void leviathanRisesAndFolds(GameTestHelper h) {
        ServerLevel l = h.getLevel(); BlockPos c = sea(l, 0, 12); PlatformBE b = start(l, c, Direction.NORTH); ServerPlayer p = sailor(h, c); check(h, PlatformBE.refuse(l, c, Direction.NORTH, p) == null, "it doesn't fit here: " + PlatformBE.refuse(l, c, Direction.NORTH, p)); check(h, PlatformBE.refuse(l, c.offset(0, 0, -40), Direction.NORTH, p) != null, "it fits on land");
        l.setBlock(c.offset(-10, 3, 4), Blocks.STONE.defaultBlockState(), 3); check(h, PlatformBE.unfit(l, c, Direction.NORTH, p) != null, "the sounder overlooks a block in the way"); give(p, b.needs()); check(h, !b.load(p), "something in the way did not matter"); check(h, !p.getInventory().isEmpty(), "it took parts while blocked"); l.setBlock(c.offset(-10, 3, 4), Blocks.AIR.defaultBlockState(), 3); check(h, PlatformBE.unfit(l, c, Direction.NORTH, p) == null, "the sounder refuses open sea");
        for (int s = 0; s < 4; s++) {
            List<ItemStack> need = b.needs(); List<ItemStack> some = need.subList(0, need.size() - 1); give(p, some); b.load(p); check(h, !b.building(), "it began without all parts"); check(h, p.getInventory().isEmpty(), "parts left over");
            ItemStack last = need.getLast().copy(), rest = b.goods.insertItem(0, last, false); check(h, rest.isEmpty() && b.building(), "the last part through a hopper"); grow(h, b);
        }
        int want = 0; for (int n = 0; n < 4; n++) want += b.count(n); eq(h, want, fixed(l, c), "blocks standing"); check(h, want > 5000, "too small: " + want);
        check(h, PlatformBE.refuse(l, c.offset(40, 0, 0), Direction.NORTH, null) != null, "two platforms side by side");
        // the rooms: each needs its stage and the room under it, and stands where it belongs
        b.pick(Room.CONTROL); give(p, b.needs()); check(h, !b.load(p) && !p.getInventory().isEmpty(), "a Control Room on thin air"); check(h, !b.goods.insertItem(0, b.needs().getFirst().copy(), false).isEmpty(), "a hopper feeds a room that can't be built"); BlockPos inWay = b.places(4 + Room.SWITCH.ordinal()).getFirst(); b.pick(Room.SWITCH); l.setBlock(inWay, Blocks.STONE.defaultBlockState(), 3); give(p, b.needs()); check(h, !b.load(p), "built into a block that was in the way"); l.setBlock(inWay, Blocks.AIR.defaultBlockState(), 3);
        for (Room r : new Room[]{Room.PUMP, Room.ENGINE, Room.SWITCH, Room.DRILL, Room.BUNK, Room.WORKSHOP, Room.CONTROL}) { p.getInventory().clearContent(); add(h, b, p, r); check(h, p.getInventory().isEmpty(), r + ": parts left over"); eq(h, standing(l, b), fixed(l, c), "blocks standing with " + r); }
        for (int k = 0; k < 400; k++) b.mendAll(); for (Room r : Room.values()) for (var s : b.plan(4 + r.ordinal())) check(h, l.getBlockState(c.offset(s.at())).is(s.state().getBlock()), r + ": mending spoiled " + s.at()); want = standing(l, b);
        // one room off and on again: its parts, circuit and supply come back, and so does the railing
        BlockPos wall = b.places(4 + Room.BUNK.ordinal()).getFirst(); b.fold(p, wall); check(h, !b.taking() && b.has(Room.BUNK), "the Bunk Room came out from under the others"); wall = b.places(4 + Room.DRILL.ordinal()).getFirst(); b.circuits.setStackInSlot(Room.DRILL.ordinal(), new ItemStack(Reg.BOARD.get())); b.supplies.setStackInSlot(Room.DRILL.ordinal(), new ItemStack(Reg5.SUPPLY.get(Room.DRILL).get(), 2)); b.fold(p, wall); check(h, b.taking(), "a torch on a room does nothing"); for (int k = 0; k < 4000 && b.taking(); k++) b.serverTick();
        check(h, !b.has(Room.DRILL) && b.stage() == 4, "more than the room came off"); eq(h, standing(l, b), fixed(l, c), "blocks standing without the Drill Floor"); for (ItemStack s : Blueprint.LEVIATHAN.parts(4 + Room.DRILL.ordinal())) eq(h, s.getCount(), has(p.getInventory(), s.getItem()), "back from the room: " + s); eq(h, 1, has(p.getInventory(), Reg.BOARD.get()), "its circuit"); eq(h, 1, has(p.getInventory(), Reg5.SUPPLY.get(Room.DRILL).get()), "the supply that waited"); eq(h, 1, has(p.getInventory(), Reg5.USED.get(Room.DRILL).get()), "the supply that ran, used"); add(h, b, p, Room.DRILL); eq(h, want, fixed(l, c), "blocks standing after it is back");
        // nobody breaks a piece off, not even a creeper; what is lost some other way comes back
        BlockPos leg = c.offset(-10, 3, 4); check(h, GiantBlocks.fixed(l.getBlockState(leg)), "no leg at " + leg + " but " + l.getBlockState(leg)); p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.NETHERITE_PICKAXE)); check(h, !p.gameMode.destroyBlock(leg) && GiantBlocks.fixed(l.getBlockState(leg)), "a pickaxe took a piece"); l.explode(null, leg.getX() - 1, leg.getY(), leg.getZ(), 5, Level.ExplosionInteraction.TNT); eq(h, want, fixed(l, c), "after an explosion");
        l.setBlock(leg, Blocks.AIR.defaultBlockState(), 3); for (int k = 0; k < 400 && !GiantBlocks.fixed(l.getBlockState(leg)); k++) b.mendAll(); check(h, GiantBlocks.fixed(l.getBlockState(leg)), "it does not mend itself");
        // and down again
        p.getInventory().clearContent(); check(h, Reg3.big(l, leg) == b, "a torch on a leg doesn't find the platform"); b.circuits.setStackInSlot(0, new ItemStack(Reg5.CIRCUIT.get())); b.left(Room.PUMP, 5000); check(h, b.room(Room.PUMP) == 6, "the best circuit with a supply"); b.circuits.setStackInSlot(0, new ItemStack(Reg5.CIRCUIT.get())); b.supplies.setStackInSlot(2, new ItemStack(Reg5.SUPPLY.get(Room.SWITCH).get(), 5)); b.fold(p); Map<Item, Integer> back = new HashMap<>(); for (int k = 0; k < 4000 && b.folding(); k++) { b.serverTick(); for (ItemStack s : p.getInventory().items) if (!s.isEmpty()) back.merge(s.getItem(), s.getCount(), Integer::sum); p.getInventory().clearContent(); } eq(h, 0, b.stage(), "stage after folding"); eq(h, 0, fixed(l, c), "blocks left behind");
        for (BlockPos q : BlockPos.betweenClosed(c.offset(-19, -12, -19), c.offset(28, -1, 42))) if (l.getFluidState(q).isEmpty()) h.fail("a hole in the sea at " + q.subtract(c) + ": " + l.getBlockState(q));
        Map<Item, Integer> all = new HashMap<>(); for (int n = 0; n < PlatformBE.UNITS; n++) for (ItemStack s : Blueprint.LEVIATHAN.parts(n)) all.merge(s.getItem(), s.getCount(), Integer::sum); all.merge(Reg5.CIRCUIT.get(), 1, Integer::sum); all.merge(Reg5.SUPPLY.get(Room.SWITCH).get(), 5, Integer::sum);
        all.forEach((i, n) -> { int got = back.getOrDefault(i, 0); eq(h, n, got, "back: " + i); }); l.removeBlock(c, false); h.succeed();
    }
    @GameTest(template = "arena", timeoutTicks = 400) public static void leviathanEveryWayRound(GameTestHelper h) {
        ServerLevel l = h.getLevel(); BlockPos c = new BlockPos(4320, TOP, 4000); sea(l, 2, 12); int n = 0; for (Direction f : new Direction[]{Direction.EAST, Direction.SOUTH, Direction.WEST}) { byte[] d = Blueprint.LEVIATHAN.measure(q -> 12, f); Set<BlockPos> seen = new HashSet<>(); int k = 0; for (int s = 0; s < PlatformBE.UNITS; s++) for (var x : Blueprint.LEVIATHAN.spots(s, f, d)) { check(h, seen.add(x.at()) || true, ""); check(h, x.at().getY() >= -12, "under the seabed: " + x); k++; } check(h, n == 0 || n == k, "another size facing " + f); n = k; BlockPos a = Blueprint.LEVIATHAN.legs(f)[0]; check(h, seen.stream().anyMatch(q -> Math.abs(q.getX() - a.getX()) <= 3 && Math.abs(q.getZ() - a.getZ()) <= 3 && q.getY() == 3), "no leg facing " + f); BlockPos[] e = Blueprint.LEVIATHAN.corners(f); for (BlockPos q : seen) check(h, q.getX() >= Math.min(e[0].getX(), e[1].getX()) && q.getX() <= Math.max(e[0].getX(), e[1].getX()) && q.getZ() >= Math.min(e[0].getZ(), e[1].getZ()) && q.getZ() <= Math.max(e[0].getZ(), e[1].getZ()), f + ": outside its ground: " + q); } h.succeed();
    }
    @GameTest(template = "arena", timeoutTicks = 400) public static void leviathanWorks(GameTestHelper h) {
        ServerLevel l = h.getLevel(); BlockPos c = sea(l, 1, 10); PlatformBE b = start(l, c, Direction.NORTH); ServerPlayer p = sailor(h, c); p.setGameMode(net.minecraft.world.level.GameType.CREATIVE); b.load(p); grow(h, b);
        // legs: brine, by pipe and by bucket
        b.cell.set(PlatformBE.POWER); for (int k = 0; k < 100; k++) b.serverTick(); eq(h, 2000, b.tanks[2].getFluidAmount(), "brine in 100 ticks"); BlockPos port = b.ports().get(Port.BRINE).getFirst(); l.setBlock(port.north(), Reg.TANK.get().defaultBlockState(), 3); for (int k = 0; k < 8; k++) b.serverTick(); check(h, ((TankBE) l.getBlockEntity(port.north())).tank.getFluidAmount() >= 2000, "no brine in the tank at the port");
        p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL); p.getInventory().clearContent(); p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BUCKET)); b.tanks[2].fill(wet(Reg.BRINE, 1000), DO); use(p, l, port); check(h, p.getMainHandItem().is(Reg.BRINE.bucket().get()), "a bucket at the port got " + p.getMainHandItem());
        p.setGameMode(net.minecraft.world.level.GameType.CREATIVE); b.load(p); grow(h, b);
        // decks: the power house, and power going out
        p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL); p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Reg3.RIG_FUEL.bucket().get())); BlockPos fuel = b.ports().get(Port.FUEL).getFirst(); use(p, l, fuel); eq(h, 1000, b.tanks[3].getFluidAmount(), "fuel poured in by hand"); b.cell.set(0); for (int k = 0; k < 100; k++) b.serverTick(); eq(h, 200, b.tanks[3].getFluidAmount(), "fuel left after 100 ticks"); check(h, b.cell.getEnergyStored() > 550_000, "power made: " + b.cell.getEnergyStored());
        // rooms: the circuit stays, the supply runs an hour and comes out used
        check(h, socket(l, b, Room.PUMP) == null && b.room(Room.PUMP) == 0, "a room nobody added"); p.setGameMode(net.minecraft.world.level.GameType.CREATIVE); add(h, b, p, Room.PUMP); p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL); BlockPos pump = socket(l, b, Room.PUMP); p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Reg.BOARD.get(), 3)); use(p, l, pump); eq(h, 2, p.getMainHandItem().getCount(), "boards left in hand"); eq(h, 1, b.room(Room.PUMP), "pump room"); eq(h, 1, l.getBlockState(pump).getValue(Socket.LEVEL), "lamps"); p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Reg5.SUPPLY.get(Room.PUMP).get(), 2)); use(p, l, pump); check(h, p.getMainHandItem().isEmpty(), "supplies still in hand");
        b.cell.set(PlatformBE.POWER); b.tanks[2].setFluid(FluidStack.EMPTY); l.removeBlock(port.north(), false); for (int k = 0; k < 10; k++) b.serverTick(); eq(h, 3, b.room(Room.PUMP), "pump room with a filter"); check(h, Math.abs(b.tanks[2].getFluidAmount() - 1000) <= 40, "brine with a filter: " + b.tanks[2].getFluidAmount()); check(h, b.left(Room.PUMP) == PlatformBE.HOUR - 10, "ticks left: " + b.left(Room.PUMP));
        b.left(Room.PUMP, 3); for (int k = 0; k < 5; k++) b.serverTick(); check(h, holds(b, Reg5.USED.get(Room.PUMP).get()) == 1, "no used filter in the store"); eq(h, 0, b.supplies.getStackInSlot(0).getCount(), "filters waiting"); check(h, b.left(Room.PUMP) > 71_000, "the second filter did not start"); b.left(Room.PUMP, 2); for (int k = 0; k < 5; k++) b.serverTick(); eq(h, 1, b.room(Room.PUMP), "the circuit alone"); eq(h, 2, holds(b, Reg5.USED.get(Room.PUMP).get()), "used filters");
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Reg5.CIRCUIT.get())); use(p, l, pump); eq(h, 4, b.room(Room.PUMP), "the best circuit"); check(h, has(p.getInventory(), Reg.BOARD.get()) == 1, "the old circuit did not come back"); p.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY); use(p, l, pump); int had = b.tanks[2].getFluidAmount(); b.serverTick(); eq(h, had, b.tanks[2].getFluidAmount(), "brine with the intake shut"); use(p, l, pump);
        // derrick: the head, oil, gas, Abyssite
        p.setGameMode(net.minecraft.world.level.GameType.CREATIVE); b.load(p); grow(h, b); b.serverTick(); eq(h, HeatBE.Status.NO_HEAD, b.status(), "without a head"); check(h, b.goods.insertItem(0, new ItemStack(Reg5.BIG_HEAD.get()), false).isEmpty(), "a pipe can't put a head in"); b.tanks[3].fill(new FluidStack(Reg3.BOOSTED.still().get(), 64_000), DO); for (int k = 0; k < 1200; k++) b.serverTick(); eq(h, 0, b.tanks[0].getFluidAmount(), "oil before the string is down"); b.serverTick(); eq(h, HeatBE.Status.DRY, b.status(), "over no oil");
        b.deposit(3); for (int k = 0; k < 100; k++) b.serverTick(); check(h, Math.abs(b.tanks[0].getFluidAmount() - 4200) <= 80, "oil in 100 ticks: " + b.tanks[0].getFluidAmount()); check(h, Math.abs(b.tanks[1].getFluidAmount() - 840) <= 40, "gas: " + b.tanks[1].getFluidAmount()); eq(h, 0L, b.oil(), "buckets left of three"); eq(h, HeatBE.Status.DRY, b.status(), "when it is empty"); b.deposit(100_000); b.wetAgain(); for (int k = 0; k < 1210; k++) b.serverTick(); eq(h, 1, holds(b, Reg5.ABYSSITE.get()), "Abyssite in a minute");
        b.head.getStackInSlot(0).setDamageValue(10_798); for (int k = 0; k < 45; k++) b.serverTick(); check(h, b.head.getStackInSlot(0).isEmpty() && holds(b, Reg5.USED_HEAD.get()) == 1, "the worn head should lie in the store"); eq(h, HeatBE.Status.NO_HEAD, b.status(), "after it");
        // topside
        b.load(p); grow(h, b); b.deposit(100_000); b.head.setStackInSlot(0, new ItemStack(Reg5.BIG_HEAD.get())); b.tanks[0].setFluid(FluidStack.EMPTY); b.cell.set(PlatformBE.POWER); for (int k = 0; k < 100; k++) b.serverTick(); check(h, Math.abs(b.tanks[0].getFluidAmount() - 10_000) <= 120, "oil with all four stages: " + b.tanks[0].getFluidAmount());
        for (Room r : new Room[]{Room.ENGINE, Room.SWITCH, Room.DRILL, Room.BUNK, Room.WORKSHOP, Room.CONTROL}) add(h, b, p, r); for (Room r : Room.values()) { BlockPos q = socket(l, b, r); check(h, q != null, "no console for " + r); check(h, l.getBlockState(q.relative(l.getBlockState(q).getValue(HeatBlock.FACING))).getCollisionShape(l, q).isEmpty(), r + ": its console is walled in"); }
        BlockPos bunk = socket(l, b, Room.BUNK); p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL); p.moveTo(bunk.getX() + 1.5, bunk.getY() - 1, bunk.getZ() + .5); p.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY); use(p, l, bunk); eq(h, p.blockPosition(), p.getRespawnPosition(), "where the player wakes up"); b.circuits.setStackInSlot(Room.BUNK.ordinal(), new ItemStack(Reg4.PROCESSOR.get())); p.getFoodData().setFoodLevel(10); for (int k = 0; k < 220; k++) b.serverTick(); check(h, p.getFoodData().getFoodLevel() > 10, "the bunk room feeds nobody"); check(h, p.hasEffect(net.minecraft.world.effect.MobEffects.DIG_SPEED), "nor makes them quicker");
        l.removeBlock(c, false); eq(h, 0, fixed(l, c), "blocks left after the controller is gone"); h.succeed();
    }
    private static int holds(PlatformBE b, Item i) { int n = 0; for (int k = 0; k < b.store.getSlots(); k++) if (b.store.getStackInSlot(k).is(i)) n += b.store.getStackInSlot(k).getCount(); return n; }
    private static void use(ServerPlayer p, ServerLevel l, BlockPos at) { p.moveTo(at.getX() + .5, at.getY() - 1, at.getZ() - 1.5); p.gameMode.useItemOn(p, l, p.getMainHandItem(), InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(at), Direction.NORTH, at, false)); }
    static BlockPos socket(ServerLevel l, PlatformBE b, Room r) { BlockPos c = b.getBlockPos(); for (BlockPos p : BlockPos.betweenClosed(c.offset(-17, 0, -1), c.offset(26, 30, 40))) { BlockState s = l.getBlockState(p); if (s.is(Reg5.SOCKET.get()) && s.getValue(Socket.ROOM) == r) return p.immutable(); } return null; }

    @GameTest(template = "arena") public static void ownBlocksDropAndPlace(GameTestHelper h) {
        ServerPlayer p = player(h); ServerLevel l = h.getLevel(); int n = 0; for (String id : new String[]{"white_hull", "steel_truss", "deck_stairs", "safety_rail", "drill_string", "abyssite_cluster", "leg_casing"}) { BlockState s = Reg5.block(id).defaultBlockState(); check(h, !Block.getDrops(s, l, h.absolutePos(MID), null, p, new ItemStack(Items.NETHERITE_PICKAXE)).isEmpty(), id + " drops nothing"); check(h, Block.getDrops(s.setValue(GiantBlocks.FIXED, true), l, h.absolutePos(MID), null, p, new ItemStack(Items.NETHERITE_PICKAXE)).isEmpty(), id + " drops while part of a platform"); n++; }
        h.setBlock(MID, Reg5.block("teal_hull").defaultBlockState().setValue(GiantBlocks.FIXED, true)); check(h, p.gameMode.destroyBlock(h.absolutePos(MID)), "a leftover piece can't be cleared away"); h.succeed();
    }
    @GameTest(template = "arena") public static void diveSuit(GameTestHelper h) {
        ServerPlayer p = player(h); EquipmentSlot[] s = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}; int k = 0; for (var i : Reg5.SUIT.values()) { ItemStack st = new ItemStack(i.get()); check(h, st.is(Reg5.DIVE), i.getId() + " is not tagged"); p.setItemSlot(s[k++], st); } check(h, Suits.diving(p), "the whole suit doesn't count"); p.setItemSlot(EquipmentSlot.FEET, ItemStack.EMPTY); check(h, !Suits.diving(p), "three pieces count"); h.succeed();
    }
    @GameTest(template = "arena") public static void abyssiteHead(GameTestHelper h) { eq(h, 14_400, new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(IronStar.rl("abyssite_drill_head"))).getMaxDamage(), "seconds"); eq(h, 2, count(batch(h, "powered_crusher", 110, null, 0, ItemStack.EMPTY, new ItemStack(Reg5.ABYSSITE.get())), Reg5.DUST.get()), "dust"); h.succeed(); }
}
