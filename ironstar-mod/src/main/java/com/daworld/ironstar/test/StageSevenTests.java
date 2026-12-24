package com.daworld.ironstar.test;

import com.daworld.ironstar.*;
import com.daworld.ironstar.block.*;
import com.daworld.ironstar.block.FaultBlocks.*;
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

/** Headless checks of stage 7: the Faultbreaker levels its site, goes up, cracks the rock, minds its pressure and comes down again; and the catalysts of all three giants. */
@GameTestHolder(IronStar.MODID)
@PrefixGameTestTemplate(false)
public final class StageSevenTests {
    private static final int TOP = 40, UNITS = 11;
    /** a meadow far from the other tests, with a little hill where the machine goes and a hole under one side */
    private static BlockPos meadow(ServerLevel l, int n) {
        BlockPos c = new BlockPos(12_000 + n * 200, TOP, 4000); for (int x = c.getX() - 48 >> 4; x <= c.getX() + 48 >> 4; x++) for (int z = c.getZ() - 48 >> 4; z <= c.getZ() + 48 >> 4; z++) { l.setChunkForced(x, z, true); l.getChunk(x, z); }
        l.removeBlock(c, false); for (BlockPos p : BlockPos.betweenClosed(c.offset(-42, 0, -42), c.offset(42, 46, 42))) if (!l.getBlockState(p).isAir()) l.setBlock(p, Blocks.AIR.defaultBlockState(), 2 | 16);
        BlockState r = Blocks.STONE.defaultBlockState(); for (BlockPos p : BlockPos.betweenClosed(c.offset(-42, -9, -42), c.offset(42, -1, 42))) if (!l.getBlockState(p).is(r.getBlock())) l.setBlock(p, r, 2 | 16);
        for (BlockPos p : BlockPos.betweenClosed(c.offset(8, -4, 8), c.offset(16, -1, 20))) l.setBlock(p, Blocks.AIR.defaultBlockState(), 2 | 16); for (BlockPos p : BlockPos.betweenClosed(c.offset(-9, 0, 10), c.offset(-2, 3, 18))) l.setBlock(p, (p.getY() == TOP + 3 ? Blocks.GRASS_BLOCK : Blocks.DIRT).defaultBlockState(), 2 | 16); return c;
    }
    private static FaultBE start(ServerLevel l, BlockPos c, Direction f) { l.setBlock(c, Reg7.CONTROLLER.get().defaultBlockState().setValue(HeatBlock.FACING, f), 3); return (FaultBE) l.getBlockEntity(c); }
    private static void give(ServerPlayer p, List<ItemStack> s) { p.getInventory().clearContent(); for (ItemStack i : s) for (int n = i.getCount(); n > 0; n -= i.getMaxStackSize()) p.getInventory().add(i.copyWithCount(Math.min(n, i.getMaxStackSize()))); }
    private static void build(GiantBE b) { for (int k = 0; k < 6000 && b.building(); k++) b.serverTick(); }
    private static int standing(FaultBE b) { Set<BlockPos> s = new HashSet<>(); for (int n = 0; n < UNITS; n++) if (n < 4 ? n < b.stage() : b.has(n - 4)) s.addAll(b.places(n)); return s.size(); }
    private static int fixed(ServerLevel l, BlockPos c) { int n = 0; for (BlockPos p : BlockPos.betweenClosed(c.offset(-42, -9, -42), c.offset(42, 46, 42))) if (GiantBlocks.fixed(l.getBlockState(p))) n++; return n; }
    private static ServerPlayer worker(GameTestHelper h, BlockPos c) { ServerPlayer p = player(h); p.moveTo(c.getX() + .5, TOP, c.getZ() - 2.5); return p; }
    private static void done(GiantBE b, ServerPlayer p, int to) { p.setGameMode(GameType.CREATIVE); while (b.stage() < to) { if (!b.load(p)) throw new GameTestAssertException("stage " + b.stage() + " doesn't start"); build(b); } }
    private static int count(GiantBE b, Item i) { int n = 0; for (int k = 0; k < b.store.getSlots(); k++) { ItemStack s = b.store.getStackInSlot(k); if (i == null || s.is(i)) n += s.getCount(); } return n; }
    private static void clear(GiantBE b) { for (int k = 0; k < b.store.getSlots(); k++) b.store.setStackInSlot(k, ItemStack.EMPTY); }
    private static void feed(FaultBE b) { b.cell.set(FaultBE.POWER / 2); b.tanks[FaultBE.WATER].fill(new FluidStack(net.minecraft.world.level.material.Fluids.WATER, 256_000), IFluidHandler.FluidAction.EXECUTE); b.sand.setStackInSlot(0, new ItemStack(Items.SAND, 64)); }
    private static void empty(FaultBE b) { for (int k = 0; k < 4; k++) b.tanks[k].setFluid(FluidStack.EMPTY); }
    private static boolean won(ServerPlayer p, String id) { return p.getAdvancements().getOrStartProgress(p.server.getAdvancements().get(IronStar.rl(id))).isDone(); }

    @GameTest(template = "arena", timeoutTicks = 600) public static void faultbreakerRisesAndFolds(GameTestHelper h) {
        ServerLevel l = h.getLevel(); BlockPos c = meadow(l, 0); ServerPlayer p = worker(h, c); var no = FaultBE.unfit(l, c, Direction.NORTH, p); check(h, no == null, "it doesn't fit here: " + (no == null ? "" : no.getString())); FaultBE b = start(l, c, Direction.NORTH);
        BlockPos wall = c.offset(5, 2, 12); l.setBlock(wall, Blocks.OAK_PLANKS.defaultBlockState(), 3); give(p, b.needs()); check(h, !b.load(p) && !p.getInventory().isEmpty(), "somebody's house in the way did not matter"); check(h, l.getBlockState(c.offset(-4, 3, 14)).is(Blocks.GRASS_BLOCK), "it dug before it was sure"); l.removeBlock(wall, false);
        for (int s = 0; s < 4; s++) { List<ItemStack> need = b.needs(); give(p, need.subList(0, need.size() - 1)); b.load(p); check(h, !b.building() && p.getInventory().isEmpty(), "began without all parts, or left some"); check(h, b.goods.insertItem(0, need.getLast().copy(), false).isEmpty() && b.building(), "the last part through a hopper: " + need.getLast()); build(b); eq(h, s + 1, b.stage(), "stage after building"); { StringBuilder m = new StringBuilder(); int q = 0; for (int u = 0; u <= s; u++) for (BlockPos x : b.places(u)) if (!GiantBlocks.fixed(l.getBlockState(x)) && q++ % 15 == 0) m.append(x.subtract(c).toShortString()).append(l.getBlockState(x).getBlock()).append("; "); check(h, q == 0, q + " missing: " + m); } eq(h, standing(b), fixed(l, c), "blocks standing at stage " + (s + 1)); }
        check(h, standing(b) > 2500, "too small: " + standing(b)); check(h, won(p, "faultbreaker") && won(p, "pad"), "no advancement"); check(h, FaultBE.refuse(l, c.offset(40, 0, 0), Direction.NORTH, null) != null, "two side by side"); check(h, l.getBlockState(c.offset(-4, 1, 14)).isAir() || GiantBlocks.fixed(l.getBlockState(c.offset(-4, 1, 14))), "the hill is still there"); check(h, l.getBlockState(c.offset(-30, -1, 0)).is(Blocks.STONE), "it dug outside its site");
        for (Shed d : Shed.values()) { b.pick(d.ordinal()); check(h, b.chosen() == d.ordinal(), d + " can't be picked"); give(p, b.needs()); check(h, b.load(p) && b.building(), d + " doesn't start"); check(h, p.getInventory().isEmpty(), d + ": parts left over"); build(b); check(h, b.has(d), d + " doesn't stand"); eq(h, standing(b), fixed(l, c), "blocks standing with " + d); } check(h, won(p, "all_sheds"), "no advancement for all rooms");
        for (int k = 0; k < 300; k++) b.mendAll(); for (int u = 0; u < UNITS; u++) for (var s : b.plan(u)) check(h, l.getBlockState(c.offset(s.at())).is(s.state().getBlock()), u + ": mending spoiled " + s.at());
        for (var e : FaultBlocks.Port.values()) eq(h, 1, b.ports().getOrDefault(e, List.of()).size(), "ports for " + e);
        // one room off, then everything
        p.getInventory().clearContent(); int r = Shed.QUAKE.ordinal(); b.circuits.setStackInSlot(r, new ItemStack(Reg7.CIRCUIT.get())); b.supplies.setStackInSlot(r, new ItemStack(Reg7.SUPPLY.get(Shed.QUAKE).get(), 2)); b.fold(p, b.places(4 + r).getFirst()); check(h, b.taking(), "a torch on the Quake Room does nothing"); for (int k = 0; k < 2000 && b.taking(); k++) b.serverTick();
        check(h, !b.has(Shed.QUAKE) && b.stage() == 4, "more than the room came off"); eq(h, standing(b), fixed(l, c), "blocks standing without the Quake Room"); for (ItemStack s : b.print.parts(4 + r)) eq(h, s.getCount(), has(p.getInventory(), s.getItem()), "back from the room: " + s); eq(h, 1, has(p.getInventory(), Reg7.CIRCUIT.get()), "its circuit");
        p.getInventory().clearContent(); b.head.setStackInSlot(0, new ItemStack(Reg7.PERFORATOR.get())); b.fold(p); for (int k = 0; k < 9000 && b.folding(); k++) b.serverTick(); check(h, !b.begun(), "still folding"); eq(h, 0, fixed(l, c), "pieces left");
        Map<Item, Integer> back = new HashMap<>(); for (ItemStack s : p.getInventory().items) if (!s.isEmpty()) back.merge(s.getItem(), s.getCount(), Integer::sum); for (ItemEntity e : l.getEntitiesOfClass(ItemEntity.class, new AABB(c).inflate(60))) { back.merge(e.getItem().getItem(), e.getItem().getCount(), Integer::sum); e.discard(); }
        Map<Item, Integer> all = new HashMap<>(); for (int n = 0; n < UNITS; n++) if (n != 4 + r) for (ItemStack s : b.print.parts(n)) all.merge(s.getItem(), s.getCount(), Integer::sum); all.forEach((i, n) -> eq(h, n, back.getOrDefault(i, 0), "back: " + i)); check(h, b.head.getStackInSlot(0).getCount() == 1, "the Perforator is gone"); b.gone(); l.removeBlock(c, false); h.succeed();
    }

    @GameTest(template = "arena", timeoutTicks = 600) public static void faultbreakerCracksTheRock(GameTestHelper h) {
        ServerLevel l = h.getLevel(); BlockPos c = meadow(l, 1); FaultBE b = start(l, c, Direction.EAST); ServerPlayer p = worker(h, c); done(b, p, 1); check(h, !b.belt(), "a meadow in the Shattered Belt"); b.deposit(100_000);
        // one and two: brine, then the well, then a little oil
        b.serverTick(); eq(h, HeatBE.Status.NO_POWER, b.status(), "without power"); b.cell.set(FaultBE.POWER / 2); for (int k = 0; k < 100; k++) b.serverTick(); check(h, b.tanks[FaultBE.BRINE].getFluid().is(Reg7.LITHIUM.still().get()) && Math.abs(b.tanks[FaultBE.BRINE].getFluidAmount() - 500) < 20, "brine: " + b.tanks[FaultBE.BRINE].getFluid());
        done(b, p, 2); b.deposit(100_000); b.serverTick(); eq(h, HeatBE.Status.NO_HEAD, b.status(), "without a Perforator"); check(h, b.goods.insertItem(0, new ItemStack(Reg7.PERFORATOR.get()), false).isEmpty(), "a Perforator through a hopper"); for (int k = 0; k < FaultBE.SINK; k++) b.serverTick(); check(h, b.tanks[FaultBE.OIL].isEmpty(), "oil before the well is sunk"); for (int k = 0; k < 100; k++) b.serverTick(); check(h, Math.abs(b.tanks[FaultBE.OIL].getFluidAmount() - 1000) < 40, "seep: " + b.tanks[FaultBE.OIL].getFluidAmount());
        // three and four: water and sand, through the ports
        done(b, p, 4); b.deposit(100_000); b.head.setStackInSlot(0, new ItemStack(Reg7.PERFORATOR.get())); b.serverTick(); eq(h, HeatBE.Status.NO_WATER, b.status(), "without water"); BlockPos w = b.ports().get(FaultBlocks.Port.WATER).getFirst(), o = b.ports().get(FaultBlocks.Port.OIL).getFirst(); var in = l.getCapability(Capabilities.FluidHandler.BLOCK, w, Direction.UP); eq(h, 1000, in.fill(new FluidStack(net.minecraft.world.level.material.Fluids.WATER, 1000), IFluidHandler.FluidAction.EXECUTE), "water into its port"); eq(h, 0, in.fill(new FluidStack(net.minecraft.world.level.material.Fluids.LAVA, 1000), IFluidHandler.FluidAction.EXECUTE), "lava into the water port"); eq(h, 0, l.getCapability(Capabilities.FluidHandler.BLOCK, o, Direction.UP).fill(new FluidStack(net.minecraft.world.level.material.Fluids.WATER, 1000), IFluidHandler.FluidAction.EXECUTE), "water into the oil port"); check(h, l.getCapability(Capabilities.FluidHandler.BLOCK, o, Direction.UP).drain(100, IFluidHandler.FluidAction.EXECUTE).is(Reg7.SHALE.still().get()), "no oil out of the oil port");
        b.serverTick(); eq(h, HeatBE.Status.NO_SAND, b.status(), "without sand"); check(h, b.goods.insertItem(0, new ItemStack(Items.RED_SAND, 10), false).isEmpty(), "red sand through a hopper"); feed(b); empty(b);
        // set as it comes: it never trips, and surges come round
        int surges = 0, was = 0; long oil = 0, light = 0, had = b.below(); float top = 0; for (int k = 0; k < 24_000; k++) { b.serverTick(); check(h, b.venting() == 0, "the valve opens at the usual setting, tick " + k); top = Math.max(top, b.pressure()); if (b.surging() > was) surges++; was = b.surging(); if (k % 200 == 0) { feed(b); oil += b.tanks[FaultBE.OIL].getFluidAmount(); light += b.tanks[FaultBE.LIGHT].getFluidAmount(); empty(b); } }
        com.mojang.logging.LogUtils.getLogger().info("faultbreaker, 20 minutes at 70: {} surges, {} mB/t oil, {} mB/t Faultlight, top pressure {}", surges, oil / 24_000, light / 24_000f, top); check(h, surges >= 8 && surges <= 30, "surges in 20 minutes: " + surges); check(h, light > 2000, "Faultlight: " + light); check(h, b.below() < had - 1000, "nothing taken out of the rock"); check(h, won(p, "surge") || p.distanceToSqr(c.getCenter()) > 96 * 96, "no advancement for a surge");
        // too low, too high
        b.press(0, 0); b.throttle(30); for (int k = 0; k < 3000; k++) { b.serverTick(); if (k % 200 == 0) feed(b); } check(h, b.crack() == 0 && b.pressure() < 46, "30 cracks the rock: " + b.crack() + " at " + b.pressure()); b.throttle(100); b.press(80, .8f); int t = 0; while (b.venting() == 0 && t++ < 2000) b.serverTick(); check(h, b.venting() > 0 && b.crack() < .6f, "100 does not open the valve"); eq(h, HeatBE.Status.VENTING, b.status(), "valve"); int blocks = fixed(l, c); for (int k = 0; k < FaultBE.SHUT; k++) b.serverTick(); eq(h, 0, b.venting(), "the valve stays open"); eq(h, blocks, fixed(l, c), "something broke"); check(h, b.pressure() < 20, "pressure after the valve: " + b.pressure());
        // more pressure is quicker
        b.throttle(60); b.press(60, 0); int slow = 0; while (b.surging() == 0 && slow++ < 20_000) { b.press(60, b.crack()); b.serverTick(); if (slow % 200 == 0) { feed(b); empty(b); } } b.serverTick(); for (int k = 0; k < 700; k++) b.serverTick(); int quick = 0; while (b.surging() == 0 && quick++ < 20_000) { b.press(85, b.crack()); b.serverTick(); if (quick % 200 == 0) { feed(b); empty(b); } } check(h, quick * 2 < slow, "at 85: " + quick + " ticks, at 60: " + slow);
        // rooms
        for (Shed d : Shed.values()) { b.pick(d.ordinal()); check(h, b.load(p), d + " doesn't start"); build(b); b.circuits.setStackInSlot(d.ordinal(), new ItemStack(Reg7.CIRCUIT.get())); } b.press(76, 0); b.throttle(100); feed(b); for (int k = 0; k < 6000; k++) { b.serverTick(); if (k % 200 == 0) { feed(b); empty(b); } check(h, b.venting() == 0, "the Quake Room lets it trip"); } check(h, b.pressure() > 74 && b.pressure() < 90, "the Quake Room holds " + b.pressure());
        for (int k = 0; k < 1000; k++) { b.press(76, .2f); b.serverTick(); if (k % 200 == 0) { feed(b); empty(b); } } b.press(76, .3f); check(h, !b.release(), "let go too early"); b.press(76, .6f); if (b.surging() == 0) check(h, b.release() && b.surging() > 300 && b.surging() < 800, "let go half way: " + b.surging());
        b.act(p, Shed.BOILER.ordinal(), c); b.tanks[FaultBE.GAS].setFluid(new FluidStack(Reg.GAS.still().get(), 100_000)); b.cell.set(1_000_000); b.serverTick(); int e = b.cell.getEnergyStored(); b.serverTick(); check(h, b.cell.getEnergyStored() - e > 0, "the Boiler House gives less than the pumps take: " + (b.cell.getEnergyStored() - e) + ", room " + b.room(Shed.BOILER) + ", gas " + b.tanks[FaultBE.GAS].getFluidAmount() + ", export " + b.export() + ", power " + e); check(h, b.goods.insertItem(0, new ItemStack(Reg3.HUSK.get(), 3), false).isEmpty(), "Husk through a hopper"); clear(b); b.tanks[FaultBE.LIGHT].setFluid(new FluidStack(Reg7.FAULTLIGHT.still().get(), 5000)); for (int k = 0; k < 150; k++) b.serverTick(); check(h, count(b, Reg3.DUSKIUM.get()) == 1 && b.husks.getStackInSlot(0).getCount() == 2, "Husk to Duskium: " + count(b, Reg3.DUSKIUM.get()));
        // a supply lasts twice as long with a Fault Processor
        int s = Shed.LIGHT.ordinal(); b.goods.insertItem(0, new ItemStack(Reg7.SUPPLY.get(Shed.LIGHT).get()), false); b.serverTick(); eq(h, 6, b.room(Shed.LIGHT), "with a supply"); int left = b.left(s); for (int k = 0; k < 200; k++) b.serverTick(); eq(h, 100, left - b.left(s), "ticks used up in 200");
        // worn out, saved, empty
        ItemStack bit = b.head.getStackInSlot(0); feed(b); clear(b); b.press(76, 0); bit.setDamageValue(bit.getMaxDamage() - 1); for (int k = 0; k < 25; k++) b.serverTick(); eq(h, 1, count(b, Reg7.USED_PERFORATOR.get()), "used Perforator"); b.head.setStackInSlot(0, new ItemStack(Reg7.PERFORATOR.get()));
        var r = l.registryAccess(); FaultBE q = (FaultBE) net.minecraft.world.level.block.entity.BlockEntity.loadStatic(c, b.getBlockState(), b.saveWithFullMetadata(r), r); check(h, q != null && q.stage() == 4 && q.has(Shed.LIGHT) && q.throttle() == 100 && Math.abs(q.pressure() - b.pressure()) < .01 && q.sand.getStackInSlot(0).getCount() == b.sand.getStackInSlot(0).getCount() && q.tanks[FaultBE.WATER].getFluidAmount() == b.tanks[FaultBE.WATER].getFluidAmount(), "it forgets things when saved"); b.gone(); l.removeBlock(c, false); h.succeed();
    }
    @GameTest(template = "arena", timeoutTicks = 600) public static void faultbreakerInTheBelt(GameTestHelper h) {
        ServerLevel l = h.getLevel(); BlockPos c = meadow(l, 2); net.minecraft.server.commands.FillBiomeCommand.fill(l, c.offset(-4, -4, -4), c.offset(4, 4, 4), l.registryAccess().lookupOrThrow(Registries.BIOME).getOrThrow(ResourceKey.create(Registries.BIOME, IronStar.rl("shattered_belt")))); FaultBE b = start(l, c, Direction.SOUTH); ServerPlayer p = worker(h, c); done(b, p, 4); check(h, b.belt(), "not the belt"); b.deposit(100_000); b.sunk(); b.head.setStackInSlot(0, new ItemStack(Reg7.PERFORATOR.get())); b.cell.set(FaultBE.POWER); b.sand.setStackInSlot(0, new ItemStack(it("belt_dust"), 64)); b.tanks[FaultBE.WATER].fill(new FluidStack(Reg4.DUSKWATER.still().get(), 10_000), IFluidHandler.FluidAction.EXECUTE);
        b.press(75, .999f); for (int k = 0; k < 200; k++) b.serverTick(); check(h, Math.abs(8000 - b.tanks[FaultBE.WATER].getFluidAmount()) < 40, "Duskwater left: " + b.tanks[FaultBE.WATER].getFluidAmount()); check(h, b.surging() > 0, "no surge"); check(h, b.tanks[0].getFluid().is(Reg6.SUNMELT.still().get()) && b.tanks[1].getFluid().is(Reg7.NEBULA.still().get()) && b.tanks[2].getFluid().is(Reg4.DUSKWATER.still().get()) && b.tanks[3].getFluidAmount() > 1000, "the wrong liquids: " + b.tanks[0].getFluid() + b.tanks[1].getFluid() + b.tanks[2].getFluid() + b.tanks[3].getFluid());
        // catalysts: nothing happens while it stands still, one lasts 12,000 working ticks, and things turn up in the store
        ItemStack glass = new ItemStack(Reg6.COREGLASS.get(), 5); check(h, b.goods.insertItem(0, glass.copy(), false).isEmpty() && b.cata.getStackInSlot(0).getCount() == 5, "catalysts through a hopper"); int water = b.tanks[FaultBE.WATER].getFluidAmount(); b.tanks[FaultBE.WATER].setFluid(FluidStack.EMPTY); b.press(0, 0); for (int k = 0; k < 800; k++) b.serverTick(); eq(h, 5, b.cata.getStackInSlot(0).getCount(), "used up while it stands still"); clear(b); int found = 0; Item[] any = {Items.DIAMOND, Items.EMERALD, Reg7.SHARD.get(), Reg7.EMBER.get()};
        for (int k = 0; k < 48_000; k++) { if (k % 100 == 0) { b.cell.set(FaultBE.POWER); b.tanks[FaultBE.WATER].setFluid(new FluidStack(Reg4.DUSKWATER.still().get(), 10_000)); b.sand.setStackInSlot(0, new ItemStack(it("belt_dust"), 64)); for (int q = 0; q < 4; q++) b.tanks[q].setFluid(FluidStack.EMPTY); b.head.getStackInSlot(0).setDamageValue(0); } b.press(75, 0); b.serverTick(); if (k == 11_990) eq(h, 4, b.cata.getStackInSlot(0).getCount(), "one lasts ten minutes"); if (k == 12_010) eq(h, 3, b.cata.getStackInSlot(0).getCount(), "after ten minutes"); }
        for (Item i : any) found += count(b, i); eq(h, 1, b.cata.getStackInSlot(0).getCount(), "after forty minutes"); check(h, found >= 2 && found <= 30, "found with four Coreglass: " + found); com.mojang.logging.LogUtils.getLogger().info("four Coreglass in the Faultbreaker found {} things", found); b.gone(); l.removeBlock(c, false); h.succeed();
    }

    /** every catalyst finds something in every giant, and all three giants use theirs up */
    @GameTest(template = "arena") public static void catalysts(GameTestHelper h) {
        for (Item i : List.of(Reg5.HEART.get(), Reg6.COREGLASS.get(), Reg6.SHARD.get())) { Catalyst c = Catalyst.of(new ItemStack(i)); check(h, c != null, i + " is no catalyst"); for (String g : List.of("leviathan", "worldeater", "faultbreaker")) check(h, c.in(g).size() >= 3, i + " finds little in the " + g); } check(h, Catalyst.of(new ItemStack(Items.DIAMOND)) == null, "a diamond is a catalyst");
        // a new one of these costs less than it brings: no machine may live off its own catalyst
        for (Item i : List.of(Reg5.HEART.get(), Reg6.COREGLASS.get(), Reg6.SHARD.get())) for (String g : List.of("leviathan", "worldeater", "faultbreaker")) for (var f : Catalyst.of(new ItemStack(i)).in(g)) check(h, f.item() != i || f.each() < 1, i + " pays for itself in the " + g);
        ServerPlayer p = player(h); for (var c : List.of(Reg5.CONTROLLER, Reg6.CONTROLLER, Reg7.CONTROLLER)) {
            h.setBlock(MID, c.get()); GiantBE b = (GiantBE) h.getBlockEntity(MID); net.minecraft.world.inventory.AbstractContainerMenu m = b.createMenu(1, p.getInventory(), p); check(h, m.slots.getLast() instanceof Catalyst.Place, "the last slot is no catalyst slot"); p.getInventory().clearContent(); p.getInventory().setItem(9, new ItemStack(Reg6.SHARD.get(), 7)); int at = -1; for (int k = 0; k < m.slots.size(); k++) { var s = m.slots.get(k); if (s.getItem().is(Reg6.SHARD.get())) at = k; check(h, s.container == p.getInventory() || s instanceof MachineSlot, "a sorter would touch slot " + k); }
            m.quickMoveStack(p, at); eq(h, 7, b.cata.getStackInSlot(0).getCount(), "shift-clicked into the slot"); check(h, !m.slots.getLast().mayPlace(new ItemStack(Items.STICK)), "a stick as a catalyst"); m.quickMoveStack(p, m.slots.size() - 1); eq(h, 7, has(p.getInventory(), Reg6.SHARD.get()), "and out again"); h.setBlock(MID, Blocks.AIR);
        } h.succeed();
    }
    @GameTest(template = "arena") public static void genesis(GameTestHelper h) {
        h.setBlock(MID, Reg7.CONTROLLER.get()); FaultBE b = (FaultBE) h.getBlockEntity(MID); b.ups.setStackInSlot(0, new ItemStack(it("genesis_upgrade"))); for (Upgrade u : List.of(Upgrade.SPEED, Upgrade.THRIFT, Upgrade.YIELD, Upgrade.REACH)) eq(h, 2, u.in(b.ups), "Genesis as " + u); eq(h, 4, b.reach(), "reach"); b.ups.setStackInSlot(1, new ItemStack(it("genesis_upgrade"))); eq(h, 2, Upgrade.SPEED.in(b.ups), "two of them");
        check(h, RodItem.Kind.FAULT.power > RodItem.Kind.CORE.power, "the Fault Rod is weak"); h.setBlock(MID, Blocks.AIR); h.succeed();
    }

    /** our mods build off each other: each recipe file loads, and of a linked one and its "_alone" twin exactly one does */
    @GameTest(template = "arena", timeoutTicks = 40)
    public static void linkedRecipes(GameTestHelper h) {
        var srv = h.getLevel().getServer(); var rm = srv.getRecipeManager(); var mods = net.neoforged.fml.ModList.get(); int n = 0, twins = 0; StringBuilder bad = new StringBuilder();
        for (var e : srv.getResourceManager().listResources("recipe", r -> java.util.Set.of("ironstar", "starhold", "starwrought", "dwquests", "startouched").contains(r.getNamespace())).entrySet()) {
            var id = e.getKey().withPath(e.getKey().getPath().substring(7, e.getKey().getPath().length() - 5)); boolean on = rm.byKey(id).isPresent(), has; n++;
            try (var in = e.getValue().openAsReader()) { has = com.google.gson.JsonParser.parseReader(in).getAsJsonObject().has("neoforge:conditions"); } catch (java.io.IOException x) { throw new java.io.UncheckedIOException(x); }
            if (!has && !on) bad.append(id).append(" does not load; ");
            if (id.getPath().endsWith("_alone")) { twins++; if (on == rm.byKey(id.withPath(id.getPath().replace("_alone", ""))).isPresent()) bad.append(id).append(" and its twin; "); }
        }
        boolean sw = mods.isLoaded("starwrought"); var c = (com.daworld.ironstar.machine.Making) rm.byKey(com.daworld.ironstar.IronStar.rl("bench/leviathan_controller" + (sw ? "" : "_alone"))).orElseThrow().value();
        if (c.in().size() != (sw ? 5 : 4)) bad.append("the Leviathan Controller takes ").append(c.in().size()).append("; ");
        if (rm.byKey(net.minecraft.resources.ResourceLocation.parse("starwrought:machine_guide")).isPresent() || rm.byKey(net.minecraft.resources.ResourceLocation.parse("dwquests:hollow_guide")).isPresent()) bad.append("an old guide can still be made; ");
        com.mojang.logging.LogUtils.getLogger().info("linked recipes: {} files, {} twins, with Starwrought: {}", n, twins, sw); if (!bad.isEmpty()) h.fail(bad.toString()); h.succeed();
    }
}
