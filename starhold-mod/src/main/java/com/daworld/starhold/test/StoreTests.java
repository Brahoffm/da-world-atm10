package com.daworld.starhold.test;

import com.daworld.starhold.*;
import com.daworld.starhold.store.*;
import com.daworld.starhold.Tier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import net.neoforged.neoforge.gametest.*;

/** Drums, racks, stands and kits: nothing is lost and nothing is made twice. */
@GameTestHolder(Starhold.MODID) @PrefixGameTestTemplate(false)
public final class StoreTests {
    static final BlockPos MID = new BlockPos(8, 3, 8);
    static void check(GameTestHelper h, boolean ok, String what) { if (!ok) h.fail(what); }
    static void eq(GameTestHelper h, Object want, Object got, String what) { check(h, want.equals(got), what + ": wanted " + want + ", got " + got); }
    static Item item(String id) { Item i = BuiltInRegistries.ITEM.get(ResourceLocation.parse(id)); if (i == Items.AIR) throw new GameTestAssertException("no item " + id); return i; }
    static Block block(String id) { Block b = BuiltInRegistries.BLOCK.get(ResourceLocation.parse(id)); if (b == Blocks.AIR) throw new GameTestAssertException("no block " + id); return b; }
    static Fluid fluid(String id) { Fluid f = BuiltInRegistries.FLUID.get(ResourceLocation.parse(id)); if (f == Fluids.EMPTY) throw new GameTestAssertException("no fluid " + id); return f; }
    @SuppressWarnings("unchecked") static <T> T be(GameTestHelper h, BlockPos p) { return (T) h.getLevel().getBlockEntity(h.absolutePos(p)); }
    static ServerPlayer player(GameTestHelper h) { ServerPlayer p = h.makeMockServerPlayerInLevel(); p.setGameMode(GameType.SURVIVAL); BlockPos a = h.absolutePos(MID.above(4)); p.moveTo(a.getX() + .5, a.getY(), a.getZ() + .5); p.getInventory().clearContent(); return p; }
    static void use(GameTestHelper h, ServerPlayer p, ItemStack s, BlockPos at, Direction side) { p.setItemInHand(InteractionHand.MAIN_HAND, s); BlockPos a = h.absolutePos(at); var hit = new BlockHitResult(a.getCenter().relative(side, .5), side, a, false); p.gameMode.useItemOn(p, h.getLevel(), p.getMainHandItem(), InteractionHand.MAIN_HAND, hit); }
    static DrumBE drum(GameTestHelper h, BlockPos p, Tier t) { h.setBlock(p, Reg.DRUMS.get(t).get()); return be(h, p); }

    @GameTest(template = "arena") public static void everyFileLoads(GameTestHelper h) {
        var srv = h.getLevel().getServer(); var files = srv.getResourceManager().listResources("recipe", r -> r.getNamespace().equals(Starhold.MODID)).keySet(); StringBuilder bad = new StringBuilder(); for (var f : files) { var id = f.withPath(f.getPath().substring(7, f.getPath().length() - 5)); if (srv.getRecipeManager().byKey(id).isEmpty()) bad.append(id).append(' '); }
        check(h, bad.isEmpty(), "recipes that didn't load: " + bad); eq(h, 33, files.size(), "recipes"); var tag = BuiltInRegistries.ITEM.getTag(Reg.SINGULARITIES); check(h, tag.isPresent() && tag.get().size() == 54, "singularities " + tag.map(t -> t.size()).orElse(0));
        for (Item i : BuiltInRegistries.ITEM) if (BuiltInRegistries.ITEM.getKey(i).getNamespace().equals(Starhold.MODID)) { boolean made = srv.getRecipeManager().getRecipes().stream().anyMatch(r -> r.value().getResultItem(srv.registryAccess()).is(i)); check(h, made || i instanceof DrumItem d && d.tier != Tier.RIGSTEEL, "no way to make " + i); } h.succeed();
    }
    @GameTest(template = "arena") public static void drumHoldsOneLiquid(GameTestHelper h) {
        DrumBE d = drum(h, MID, Tier.RIGSTEEL); eq(h, 32000, d.tank.fill(new FluidStack(Fluids.WATER, 50000), FluidAction.EXECUTE), "filled"); eq(h, 0, d.tank.fill(new FluidStack(Fluids.LAVA, 1000), FluidAction.EXECUTE), "a second liquid"); d.tank.drain(32000, FluidAction.EXECUTE); eq(h, 1000, d.tank.fill(new FluidStack(Fluids.LAVA, 1000), FluidAction.EXECUTE), "after emptying");
        check(h, d.tank.toggle(), "lock"); d.tank.drain(1000, FluidAction.EXECUTE); eq(h, 0, d.tank.fill(new FluidStack(Fluids.WATER, 1000), FluidAction.EXECUTE), "locked to lava"); eq(h, 500, d.tank.fill(new FluidStack(Fluids.LAVA, 500), FluidAction.EXECUTE), "its own"); d.tank.drain(500, FluidAction.EXECUTE); d.tank.toggle(); check(h, !d.tank.toggle(), "empty and unlocked has nothing to lock to"); h.succeed();
    }
    @GameTest(template = "arena") public static void drumKeepsItsLiquid(GameTestHelper h) {
        ServerPlayer p = player(h); DrumBE d = drum(h, MID, Tier.PRESSTEEL); Fluid oil = fluid("ironstar:crude_oil"); d.tank.fill(new FluidStack(oil, 77500), FluidAction.EXECUTE); d.tank.toggle(); p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_PICKAXE)); p.gameMode.destroyBlock(h.absolutePos(MID)); h.assertBlockPresent(Blocks.AIR, MID);
        var drops = h.getLevel().getEntitiesOfClass(ItemEntity.class, new net.minecraft.world.phys.AABB(h.absolutePos(MID)).inflate(3)); eq(h, 1, drops.size(), "drops"); ItemStack s = drops.getFirst().getItem().copy(); drops.getFirst().discard(); eq(h, 77500, DrumItem.in(s).getAmount(), "in the item"); eq(h, 77500, s.getCapability(Capabilities.FluidHandler.ITEM).getFluidInTank(0).getAmount(), "seen by others");
        h.setBlock(MID.below(), Blocks.STONE); p.setShiftKeyDown(false); use(h, p, s, MID.below(), Direction.UP); DrumBE n = be(h, MID); check(h, n != null, "not placed"); eq(h, 77500, n.tank.getFluidAmount(), "placed again"); check(h, n.tank.getFluid().is(oil) && n.tank.lock().is(oil), "oil and lock"); check(h, p.getMainHandItem().isEmpty(), "item used up"); h.succeed();
    }
    @GameTest(template = "arena") public static void bucketsWork(GameTestHelper h) {
        ServerPlayer p = player(h); DrumBE d = drum(h, MID, Tier.RIGSTEEL); use(h, p, new ItemStack(item("ironstar:seep_bucket")), MID, Direction.UP); eq(h, 1000, d.tank.getFluidAmount(), "poured in"); check(h, p.getMainHandItem().is(Items.BUCKET), "empty bucket back"); use(h, p, new ItemStack(Items.BUCKET), MID, Direction.UP); eq(h, 0, d.tank.getFluidAmount(), "taken out"); check(h, p.getMainHandItem().is(item("ironstar:seep_bucket")), "full bucket"); h.succeed();
    }
    @GameTest(template = "arena") public static void aPileOfDrumsIsNoTank(GameTestHelper h) { ItemStack s = new ItemStack(Reg.DRUMS.get(Tier.RIGSTEEL).get(), 3); eq(h, 0, s.getCapability(Capabilities.FluidHandler.ITEM).fill(new FluidStack(Fluids.WATER, 1000), FluidAction.EXECUTE), "three at once"); s.setCount(1); eq(h, 1000, s.getCapability(Capabilities.FluidHandler.ITEM).fill(new FluidStack(Fluids.WATER, 1000), FluidAction.EXECUTE), "one"); h.succeed(); }
    @GameTest(template = "arena") public static void kitsLiftDrums(GameTestHelper h) {
        ServerPlayer p = player(h); DrumBE d = drum(h, MID, Tier.RIGSTEEL); d.tank.fill(new FluidStack(Fluids.WATER, 31000), FluidAction.EXECUTE); ItemStack wrong = new ItemStack(Reg.KITS.get(Tier.STELLAR).get()); use(h, p, wrong, MID, Direction.UP); eq(h, 1, p.getMainHandItem().getCount(), "the wrong kit stays"); h.assertBlockPresent(Reg.DRUMS.get(Tier.RIGSTEEL).get(), MID);
        for (Tier t : Tier.values()) if (t.ordinal() > 0) { use(h, p, new ItemStack(Reg.KITS.get(t).get()), MID, Direction.UP); h.assertBlockPresent(Reg.DRUMS.get(t).get(), MID); check(h, p.getMainHandItem().isEmpty(), "kit used"); DrumBE n = be(h, MID); eq(h, 31000, n.tank.getFluidAmount(), t + " keeps"); eq(h, t.drum, n.tank.getCapacity(), t + " room"); }
        check(h, h.getLevel().getEntitiesOfClass(ItemEntity.class, new net.minecraft.world.phys.AABB(h.absolutePos(MID)).inflate(3)).isEmpty(), "nothing dropped"); h.succeed();
    }
    @GameTest(template = "arena") public static void racksActAsOne(GameTestHelper h) {
        ServerPlayer p = player(h); BlockPos[] at = {MID, MID.east(), MID.east().above()}; for (BlockPos q : at) { h.setBlock(q, Reg.RACK.get()); use(h, p, new ItemStack(Reg.DRUMS.get(Tier.RIGSTEEL).get()), q, Direction.NORTH); check(h, p.getMainHandItem().isEmpty(), "drum taken"); }
        var t = h.getLevel().getCapability(Capabilities.FluidHandler.BLOCK, h.absolutePos(MID), Direction.UP); eq(h, 3, t.getTanks(), "drums"); eq(h, 40000, t.fill(new FluidStack(Fluids.WATER, 40000), FluidAction.EXECUTE), "water over two"); eq(h, 32000, t.fill(new FluidStack(Fluids.LAVA, 40000), FluidAction.EXECUTE), "lava in the third"); eq(h, 24000, t.fill(new FluidStack(Fluids.WATER, 40000), FluidAction.EXECUTE), "the rest of the water");
        eq(h, 64000, t.drain(new FluidStack(Fluids.WATER, 100000), FluidAction.SIMULATE).getAmount(), "all the water"); eq(h, 50000, t.drain(new FluidStack(Fluids.WATER, 50000), FluidAction.EXECUTE).getAmount(), "some water");
        RackBE r = be(h, at[2]); ItemStack out = r.take(); check(h, out.getItem() instanceof DrumItem, "a drum"); eq(h, 2, t.getTanks(), "two left"); h.setBlock(at[1], Blocks.AIR); eq(h, 1, t.getTanks(), "parted"); int left = t.getFluidInTank(0).getAmount() + DrumItem.in(out).getAmount();
        for (var e : h.getLevel().getEntitiesOfClass(ItemEntity.class, new net.minecraft.world.phys.AABB(h.absolutePos(MID)).inflate(4))) { left += DrumItem.in(e.getItem()).getAmount(); e.discard(); } eq(h, 14000 + 32000, left, "all accounted for"); h.succeed();
    }
    @GameTest(template = "arena") public static void rackFillsLockedDrumsFirst(GameTestHelper h) {
        h.setBlock(MID, Reg.RACK.get()); h.setBlock(MID.above(), Reg.RACK.get()); RackBE a = be(h, MID), b = be(h, MID.above()); a.put(new ItemStack(Reg.DRUMS.get(Tier.RIGSTEEL).get())); b.put(new ItemStack(Reg.DRUMS.get(Tier.RIGSTEEL).get())); b.tank.lock(new FluidStack(Fluids.WATER, 1)); eq(h, 5000, a.all.fill(new FluidStack(Fluids.WATER, 5000), FluidAction.EXECUTE), "filled"); eq(h, 5000, b.tank.getFluidAmount(), "the one kept for water"); eq(h, 0, a.tank.getFluidAmount(), "the free one"); h.succeed();
    }
    @GameTest(template = "arena") public static void standTakesSingularities(GameTestHelper h) {
        ServerPlayer p = player(h); h.setBlock(MID, Reg.STAND.get()); use(h, p, new ItemStack(Items.APPLE), MID, Direction.UP); StandBE s = be(h, MID); check(h, s.item().isEmpty(), "no apples"); use(h, p, new ItemStack(item("starwrought:iron_singularity")), MID, Direction.UP); check(h, !s.item().isEmpty() && p.getMainHandItem().isEmpty(), "put on"); check(h, h.getBlockState(MID).getValue(StandBlock.FULL), "glows"); use(h, p, ItemStack.EMPTY, MID, Direction.UP); check(h, s.item().isEmpty() && p.getInventory().contains(new ItemStack(item("starwrought:iron_singularity"))), "taken back"); h.succeed();
    }
}
