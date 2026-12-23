package com.daworld.starhold.test;

import com.daworld.starhold.*;
import com.daworld.starhold.Tier;
import com.daworld.starhold.belt.*;
import com.daworld.starhold.line.*;
import com.daworld.starhold.silo.*;
import com.daworld.starhold.store.DrumItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import net.neoforged.neoforge.gametest.*;

import static com.daworld.starhold.test.StoreTests.*;

/** Silos, from the first plate to the last, and the faster docks and belts. */
@GameTestHolder(Starhold.MODID) @PrefixGameTestTemplate(false)
public final class SiloTests {
    static final BlockPos C = new BlockPos(12, 2, 17);
    static SiloBE place(GameTestHelper h, BlockPos p, Direction f, Silo k) { h.setBlock(p, Reg.SILO.get().defaultBlockState().setValue(SiloBlock.FACING, f)); SiloBE b = be(h, p); b.kind = k; b.tank.setCapacity(k.room(false)); return b; }
    static void feed(SiloBE b) { for (ItemStack s : b.kind.parts()) for (int n = s.getCount(); n > 0; n -= 64) b.parts.insertItem(0, s.copyWithCount(Math.min(64, n)), false); }
    static SiloBE up(GameTestHelper h, Silo k) { SiloBE b = place(h, C, Direction.SOUTH, k); feed(b); if (!b.begun()) h.fail("doesn't go up; " + b.why()); return b; }
    static final int UP = 240;
    static int count(ServerPlayer p, Item i) { int n = 0; for (int k = 0; k < p.getInventory().getContainerSize(); k++) if (p.getInventory().getItem(k).is(i)) n += p.getInventory().getItem(k).getCount(); return n; }
    static void clean(GameTestHelper h) { h.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(h.absolutePos(C)).inflate(14)).forEach(ItemEntity::discard); }

    private static void stands(GameTestHelper h, Silo k, String right, String wrong) {
        SiloBE b = up(h, k); h.runAfterDelay(UP, () -> {
            eq(h, SiloBE.Phase.STANDING, b.phase, "stands"); for (int c : k.cells) check(h, h.getLevel().getBlockState(b.where(c)).getBlock() instanceof SiloBlock.Shell, "missing " + c); FluidStack r = new FluidStack(fluid(right), 5_000_000), w = new FluidStack(fluid(wrong), 1000);
            var out = h.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, h.absolutePos(C).offset(5, 0, -5), Direction.EAST); check(h, out != null, "a way in at its side"); eq(h, 0, out.fill(w, FluidAction.EXECUTE), "the wrong one"); eq(h, 5_000_000, out.fill(r, FluidAction.EXECUTE), "the right one");
            eq(h, k.buckets * 1000 - 5_000_000, out.fill(r.copyWithAmount(Integer.MAX_VALUE), FluidAction.EXECUTE), "filled up"); eq(h, 0, out.fill(r, FluidAction.EXECUTE), "full"); eq(h, 15, b.signal(), "signal"); h.succeed(); });
    }
    /** the guide's parts lists are written down by guide.py; they have to say what the silos really take */
    @GameTest(template = "arena") public static void theGuideKnowsTheParts(GameTestHelper h) throws java.io.IOException {
        int seen = 0; try (var in = new java.io.InputStreamReader(java.util.Objects.requireNonNull(SiloTests.class.getResourceAsStream("/assets/starhold/guide.json")), java.nio.charset.StandardCharsets.UTF_8)) {
            for (var c : com.google.gson.JsonParser.parseReader(in).getAsJsonObject().getAsJsonArray("chapters")) for (var q : c.getAsJsonObject().getAsJsonArray("pages")) {
                var p = q.getAsJsonObject(); if (!p.has("silo")) continue; seen++; Silo k = Silo.valueOf(p.get("silo").getAsString().toUpperCase(java.util.Locale.ROOT)); StringBuilder says = new StringBuilder(), is = new StringBuilder("starhold:silo_controller 1, ");
                for (var n : p.getAsJsonArray("need")) says.append(n.getAsJsonArray().get(0).getAsString()).append(' ').append(n.getAsJsonArray().get(1).getAsInt()).append(", "); for (var i : k.parts()) is.append(net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(i.getItem())).append(' ').append(i.getCount()).append(", ");
                StoreTests.eq(h, is.toString(), says.toString(), "parts of " + k);
            }
        }
        StoreTests.eq(h, 4, seen, "silos in the guide"); h.succeed();
    }
    @GameTest(template = "tall", timeoutTicks = 400) public static void plainSilo(GameTestHelper h) { stands(h, Silo.PLAIN, "ironstar:crude_oil", "ironstar:natural_gas"); }
    @GameTest(template = "tall", timeoutTicks = 400) public static void gasSphere(GameTestHelper h) { stands(h, Silo.GAS, "ironstar:nebula_gas", "minecraft:water"); }
    @GameTest(template = "tall", timeoutTicks = 400) public static void hotSilo(GameTestHelper h) { stands(h, Silo.HOT, "ironstar:tarfire", "ironstar:duskwater"); }
    @GameTest(template = "tall", timeoutTicks = 400) public static void coldSilo(GameTestHelper h) { stands(h, Silo.COLD, "ironstar:duskwater", "minecraft:lava"); }

    @GameTest(template = "tall") public static void gasesByTheirTag(GameTestHelper h) { int n = 0; for (var f : net.minecraft.core.registries.BuiltInRegistries.FLUID) { if (!f.isSource(f.defaultFluidState())) continue; FluidStack s = new FluidStack(f, 1); int fits = 0; for (Silo k : Silo.values()) if (k.takes(s)) fits++; eq(h, s.isEmpty() ? 0 : 1, fits, "silos for " + f); if (s.is(net.neoforged.neoforge.common.Tags.Fluids.GASEOUS)) { n++; eq(h, Silo.GAS, Silo.right(s), "a gas"); } } check(h, n > 0, "some gases"); h.succeed(); }
    @GameTest(template = "tall") public static void cellsTurnBothWays(GameTestHelper h) { for (Silo k : Silo.values()) for (Direction f : Direction.Plane.HORIZONTAL) for (int c : k.cells) if (k.cell(Silo.offset(c, f), f) != c) h.fail(k + " " + f + " " + c); for (Direction f : Direction.Plane.HORIZONTAL) { eq(h, BlockPos.ZERO, Silo.offset(Silo.CORE, f), "controller " + f); eq(h, BlockPos.ZERO.relative(f.getOpposite(), 10), Silo.offset(5, f), "behind it " + f); } h.succeed(); }
    /** a player brings parts in two goes, and gets all of them back */
    @GameTest(template = "tall", timeoutTicks = 700) public static void byHandAndBack(GameTestHelper h) {
        ServerPlayer p = player(h); SiloBE b = place(h, C, Direction.SOUTH, Silo.HOT); BlockPos a = h.absolutePos(C.south(2)); p.moveTo(a.getX() + .5, a.getY(), a.getZ() + .5); var need = Silo.HOT.parts(); p.getInventory().add(need.get(0).copyWithCount(50)); b.load(p); eq(h, 50, b.given(0), "some of them"); check(h, !b.begun(), "not yet"); eq(h, 0, count(p, need.get(0).getItem()), "taken");
        b.pick(p, Silo.GAS); eq(h, 50, count(p, need.get(0).getItem()), "back when another is picked"); b.pick(p, Silo.HOT); for (ItemStack s : need) for (int n = s.getCount(); n > 0; n -= 64) p.getInventory().add(s.copyWithCount(Math.min(64, n))); b.load(p); eq(h, SiloBE.Phase.BUILDING, b.phase, "goes up"); eq(h, 50, count(p, need.get(0).getItem()), "takes no more than it needs"); p.getInventory().clearContent();
        h.runAfterDelay(UP, () -> { b.tank.fill(new FluidStack(Fluids.LAVA, 7_000_000), FluidAction.EXECUTE); b.fold(p); });
        h.runAfterDelay(UP * 2, () -> { eq(h, SiloBE.Phase.PLANNING, b.phase, "down"); for (ItemStack s : need) eq(h, s.getCount(), count(p, s.getItem()), s.getItem() + " back"); for (int c : Silo.HOT.cells) check(h, h.getLevel().getBlockState(b.where(c)).isAir(), "left over"); eq(h, 7_000_000, b.tank.getFluidAmount(), "keeps the lava"); check(h, b.tank.drain(1000, FluidAction.SIMULATE).isEmpty(), "but gives none"); check(h, b.refusal(Silo.COLD) != null && b.refusal(Silo.HOT) == null, "and stays hot");
            p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_PICKAXE)); p.gameMode.destroyBlock(h.absolutePos(C)); ItemStack drop = h.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(h.absolutePos(C)).inflate(3)).stream().map(ItemEntity::getItem).filter(s -> s.is(Reg.SILO.get().asItem())).findFirst().orElse(ItemStack.EMPTY); check(h, !drop.isEmpty(), "controller dropped"); eq(h, 7_000_000, drop.getOrDefault(Reg.CONTENT.get(), net.neoforged.neoforge.fluids.SimpleFluidContent.EMPTY).getAmount(), "lava in the item");
            p.setShiftKeyDown(false); use(h, p, drop.copy(), C.below(), Direction.UP); SiloBE n = be(h, C); check(h, n != null, "placed again"); eq(h, 7_000_000, n.tank.getFluidAmount(), "lava back"); eq(h, Silo.HOT, n.kind, "the right silo picked"); clean(h); h.succeed(); });
    }
    @GameTest(template = "tall", timeoutTicks = 400) public static void kitMakesItFourTimes(GameTestHelper h) {
        SiloBE b = up(h, Silo.GAS); check(h, !b.kit.insertItem(0, new ItemStack(Reg.KITS.get(Tier.PRESSTEEL).get()), true).isEmpty(), "the wrong kit"); check(h, b.kit.insertItem(0, new ItemStack(Reg.KITS.get(Tier.STELLAR).get()), false).isEmpty(), "kit"); eq(h, 2_000_000_000, b.tank.getCapacity(), "two million buckets");
        h.runAfterDelay(UP, () -> { FluidStack g = new FluidStack(fluid("ironstar:natural_gas"), Integer.MAX_VALUE); eq(h, 2_000_000_000, b.tank.fill(g, FluidAction.EXECUTE), "all of it"); check(h, b.kit.extractItem(0, 1, false).isEmpty(), "kit stays while it is needed"); b.tank.drain(1_600_000_000, FluidAction.EXECUTE); check(h, !b.kit.extractItem(0, 1, false).isEmpty(), "and comes out after"); eq(h, 400_000_000, b.tank.getFluidAmount(), "nothing lost"); eq(h, 500_000_000, b.tank.getCapacity(), "small again"); h.succeed(); });
    }
    @GameTest(template = "tall") public static void waitsWhenSomethingIsInTheWay(GameTestHelper h) { SiloBE b = place(h, C, Direction.SOUTH, Silo.COLD); h.setBlock(C.north(5).above(3), Blocks.GOLD_BLOCK); feed(b); check(h, !b.begun(), "blocked"); check(h, b.complete(), "keeps its parts"); h.assertBlockPresent(Blocks.GOLD_BLOCK, C.north(5).above(3)); h.setBlock(C.north(5).above(3), Blocks.AIR); b.load(player(h)); eq(h, SiloBE.Phase.BUILDING, b.phase, "goes up now"); h.succeed(); }
    /** what it is and how far it got outlives a restart; so does a hole somebody made in it */
    @GameTest(template = "tall", timeoutTicks = 900) public static void remembersAndMends(GameTestHelper h) {
        SiloBE b = up(h, Silo.COLD); h.runAfterDelay(60, () -> { SiloBE n = new SiloBE(b.getBlockPos(), b.getBlockState()); n.loadWithComponents(b.saveWithoutMetadata(h.getLevel().registryAccess()), h.getLevel().registryAccess()); eq(h, SiloBE.Phase.BUILDING, n.phase, "phase"); eq(h, Silo.COLD, n.kind, "kind"); check(h, n.progress() > .1f && n.progress() == b.progress(), "how far"); });
        h.runAfterDelay(UP, () -> h.getLevel().setBlock(b.where(Silo.COLD.cells[200]), Blocks.AIR.defaultBlockState(), 3)); h.runAfterDelay(UP + 230, () -> { check(h, h.getLevel().getBlockState(b.where(Silo.COLD.cells[200])).getBlock() instanceof SiloBlock.Shell, "mended"); h.succeed(); });
    }
    @GameTest(template = "tall", timeoutTicks = 500) public static void goneWithItsController(GameTestHelper h) { SiloBE b = up(h, Silo.PLAIN); h.runAfterDelay(UP, () -> { ServerPlayer p = player(h); eq(h, 0f, h.getLevel().getBlockState(b.getBlockPos()).getDestroyProgress(p, h.getLevel(), b.getBlockPos()), "can't be mined"); h.setBlock(C, Blocks.AIR); for (int c : Silo.PLAIN.cells) check(h, h.getLevel().getBlockState(b.where(c)).isAir(), "left over"); int n = h.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(h.absolutePos(C)).inflate(6)).stream().map(ItemEntity::getItem).filter(s -> s.is(Silo.PLAIN.parts().getFirst().getItem())).mapToInt(ItemStack::getCount).sum(); eq(h, 192, n, "plates back"); clean(h); h.succeed(); }); }
    @GameTest(template = "tall", timeoutTicks = 500) public static void byBucketAndDrum(GameTestHelper h) {
        SiloBE b = up(h, Silo.PLAIN); h.runAfterDelay(UP, () -> { ServerPlayer p = player(h); use(h, p, new ItemStack(Items.WATER_BUCKET), C.west(5), Direction.SOUTH); eq(h, 1000, b.tank.getFluidAmount(), "a bucket at the edge"); use(h, p, new ItemStack(Items.LAVA_BUCKET), C, Direction.SOUTH); eq(h, 1000, b.tank.getFluidAmount(), "no lava"); check(h, p.getMainHandItem().is(Items.LAVA_BUCKET), "lava stays in the bucket");
            ItemStack d = new ItemStack(Reg.DRUMS.get(Tier.SINGULARITY).get()); d.set(Reg.CONTENT.get(), net.neoforged.neoforge.fluids.SimpleFluidContent.copyOf(new FluidStack(Fluids.WATER, 8_000_000))); use(h, p, d, C, Direction.SOUTH); eq(h, 8_001_000, b.tank.getFluidAmount(), "a whole drum"); check(h, DrumItem.in(p.getMainHandItem()).isEmpty(), "drum empty"); p.getInventory().clearContent(); h.succeed(); });
    }
    /** up the ladder on to the walkway, for every silo */
    private static void climb(GameTestHelper h, Silo k) {
        SiloBE b = up(h, k); h.runAfterDelay(UP, () -> { int x = k.ladderAt[0] + Silo.R, z = k.ladderAt[1] + Silo.R; BlockPos foot = b.where(z * 11 + x), top = b.where((k.ladder - 1) * 121 + z * 11 + x); var s = h.getLevel().getBlockState(foot.above(2)); check(h, s.is(net.minecraft.tags.BlockTags.CLIMBABLE), "ladder");
            for (int y = 1; y <= k.ladder; y++) { var in = new AABB(foot.getX() + .2, foot.getY() + y + .1, foot.getZ() + .3, foot.getX() + .8, foot.getY() + y + 1.9, foot.getZ() + .9); check(h, h.getLevel().noCollision(in), "no room on the ladder at " + y); }
            // somewhere beside its top there is a floor to stand on with room for a head
            boolean floor = false; for (double q = -1.4; q <= 1.4; q += .1) for (double dx : new double[]{-1, -.8, .8, 1}) for (double y = 0; y < 1.8; y += .05) { double cx = top.getX() + .5 + dx, cy = top.getY() - .4 + y, cz = top.getZ() + .5 + q; if (Math.abs(q) < .45 && h.getLevel().noCollision(new AABB(cx - .3, cy + .01, cz - .3, cx + .3, cy + 1.8, cz + .3)) && !h.getLevel().noCollision(new AABB(cx - .3, cy - .1, cz - .3, cx + .3, cy, cz + .3))) floor = true; } check(h, floor, "no walkway beside the top"); h.succeed(); });
    }
    @GameTest(template = "tall", timeoutTicks = 400) public static void climbPlain(GameTestHelper h) { climb(h, Silo.PLAIN); }
    @GameTest(template = "tall", timeoutTicks = 400) public static void climbGas(GameTestHelper h) { climb(h, Silo.GAS); }
    @GameTest(template = "tall", timeoutTicks = 400) public static void climbHot(GameTestHelper h) { climb(h, Silo.HOT); }
    @GameTest(template = "tall", timeoutTicks = 400) public static void climbCold(GameTestHelper h) { climb(h, Silo.COLD); }

    // ---- docks at a silo, and the faster ones
    static PipeBE dock(GameTestHelper h, BlockPos p, Tier t) { h.setBlock(p, Reg.DOCKS.get(t).get()); PipeBlock.refresh(h.getLevel(), h.absolutePos(p)); return be(h, p); }
    @GameTest(template = "tall", timeoutTicks = 800) public static void shuttlesFillIt(GameTestHelper h) {
        BlockPos in = C.offset(6, 0, -5), at = new BlockPos(21, 2, 21); PipeBE d = dock(h, in, Tier.NIGHTSTEEL); SiloBE b = up(h, Silo.PLAIN); h.runAfterDelay(UP, () -> {
            eq(h, PipeBlock.End.HEAD, d.end(Direction.WEST), "the dock that was there first finds it"); h.setBlock(at, Reg.DRUMS.get(Tier.SINGULARITY).get()); com.daworld.starhold.store.DrumBE o = be(h, at); o.tank.fill(new FluidStack(Fluids.WATER, 4_000_000), FluidAction.EXECUTE); PipeBE e = dock(h, at.west(), Tier.NIGHTSTEEL); e.head(Direction.EAST).mode = Head.Mode.TAKE; e.link(d, true); });
        h.runAfterDelay(UP + 200, () -> { int n = b.tank.getFluidAmount(); check(h, n > 1_300_000 && n < 1_800_000, "about 160 buckets a second for ten: " + n); com.daworld.starhold.store.DrumBE o = be(h, at); eq(h, 4_000_000, n + o.tank.getFluidAmount(), "nothing lost"); b.fold(null); }); h.runAfterDelay(UP * 2 + 210, () -> { eq(h, PipeBlock.End.NONE, d.end(Direction.WEST), "and knows when it is gone"); clean(h); h.succeed(); });
    }
    @GameTest(template = "arena", timeoutTicks = 200) public static void swapsADock(GameTestHelper h) {
        BlockPos a = new BlockPos(4, 3, 4); h.setBlock(a.west(), Blocks.CHEST); h.setBlock(a.east(7), Blocks.CHEST); PipeBE one = dock(h, a, Tier.RIGSTEEL), two = dock(h, a.east(6), Tier.RIGSTEEL); one.link(two, true); Head t = one.head(Direction.WEST); t.mode = Head.Mode.TAKE; t.priority = 7; t.cards.setStackInSlot(0, new ItemStack(Reg.CARDS.get(Card.SPEED).get())); one.chip.setStackInSlot(0, new ItemStack(Reg.CHIPS.get(Tier.STELLAR).get()));
        ServerPlayer p = player(h); use(h, p, new ItemStack(Reg.DOCKS.get(Tier.STELLAR).get()), a, Direction.UP); PipeBE n = be(h, a); eq(h, Tier.STELLAR, n.tier, "the better one"); check(h, n.linked(two) && n.reach() == 1024, "links and chip"); Head q = n.head(Direction.WEST); check(h, q.mode == Head.Mode.TAKE && q.priority == 7 && !q.cards.getStackInSlot(0).isEmpty(), "settings and cards"); eq(h, 1, count(p, Reg.DOCKS.get(Tier.RIGSTEEL).get().asItem()), "the old one back"); eq(h, 0, count(p, Reg.DOCKS.get(Tier.STELLAR).get().asItem()), "the new one used");
        check(h, h.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(h.absolutePos(a)).inflate(4)).isEmpty(), "nothing dropped"); net.minecraft.world.Container c = be(h, a.west()); c.setItem(0, new ItemStack(Items.IRON_INGOT, 64)); h.runAfterDelay(30, () -> { net.minecraft.world.Container o = be(h, a.east(7)); eq(h, 64, o.countItem(Items.IRON_INGOT), "still flies"); h.succeed(); });
    }
    @GameTest(template = "arena") public static void swapsABelt(GameTestHelper h) {
        BlockPos a = new BlockPos(4, 3, 4); h.setBlock(a, Reg.BELT.get().defaultBlockState().setValue(BeltBlock.FACING, Direction.EAST)); BeltBE b = be(h, a); b.put(new ItemStack(Items.DIAMOND), .3f, 0, false); ServerPlayer p = player(h); use(h, p, new ItemStack(Reg.BELTS.get(Tier.NIGHTSTEEL).get()), a, Direction.UP); BeltBE n = be(h, a); eq(h, Tier.NIGHTSTEEL, n.block().tier, "the better one"); eq(h, Direction.EAST, n.facing(), "same way"); check(h, n.load.size() == 1 && n.load.getFirst().stack.is(Items.DIAMOND), "still carries it"); eq(h, 1, count(p, Reg.BELT.get().asItem()), "the old one back");
        check(h, h.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(h.absolutePos(a)).inflate(3)).isEmpty(), "nothing dropped"); h.succeed();
    }
    /** each belt moves what its tooltip says, less what is still on its way */
    private static void rate(GameTestHelper h, Tier t, int each) {
        BlockPos a = new BlockPos(4, 3, 4); Block belt = Reg.BELTS.get(t).get(); for (int k = 0; k < 5; k++) h.setBlock(a.east(k), belt.defaultBlockState().setValue(BeltBlock.FACING, Direction.EAST)); h.setBlock(a.east(5), Reg.STAND.get()); h.setBlock(a.east(5), Blocks.BARREL); int[] got = {0}; h.onEachTick(() -> { BeltBE b = be(h, a); b.handler(Direction.WEST).insertItem(0, new ItemStack(Items.IRON_INGOT, 64), false); net.minecraft.world.Container c = be(h, a.east(5)); got[0] += c.countItem(Items.IRON_INGOT); c.clearContent(); });
        int[] from = {0}; h.runAfterDelay(80, () -> from[0] = got[0]); h.runAfterDelay(180, () -> { int n = (got[0] - from[0]) / 5; check(h, n >= each * .85 && n <= each * 1.05, "wanted " + each + " a second, got " + n); h.succeed(); });
    }
    @GameTest(template = "arena", timeoutTicks = 300) public static void beltRatePressteel(GameTestHelper h) { rate(h, Tier.PRESSTEEL, 80); }
    @GameTest(template = "arena", timeoutTicks = 300) public static void beltRateNightsteel(GameTestHelper h) { rate(h, Tier.NIGHTSTEEL, 320); }
    @GameTest(template = "arena", timeoutTicks = 300) public static void beltRateStellar(GameTestHelper h) { rate(h, Tier.STELLAR, 640); }
    @GameTest(template = "arena", timeoutTicks = 300) public static void beltRateSingularity(GameTestHelper h) { rate(h, Tier.SINGULARITY, 1280); }
    /** hot things only fly from the third step on */
    @GameTest(template = "arena") public static void ratesGrow(GameTestHelper h) { for (int k = 1; k < 5; k++) { Tier a = Tier.values()[k - 1], b = Tier.values()[k]; check(h, b.items > a.items && b.fluid > a.fluid && b.power > a.power && b.speed > a.speed, a + " to " + b); } check(h, !Tier.PRESSTEEL.heatproof() && Tier.NIGHTSTEEL.heatproof(), "heat"); h.succeed(); }
}
