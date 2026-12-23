package com.daworld.ironstar.test;

import com.daworld.ironstar.*;
import com.daworld.ironstar.block.*;
import com.daworld.ironstar.item.*;
import com.daworld.ironstar.machine.*;
import net.minecraft.core.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.*;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.gametest.*;

import static com.daworld.ironstar.test.StageOneTests.*;
import static com.daworld.ironstar.test.StageTwoTests.*;
import static com.daworld.ironstar.test.StageThreeTests.*;

/** Headless checks of stage 4: the reactor and its rods, the other works, the suits, the tools and the gate. */
@GameTestHolder(IronStar.MODID)
@PrefixGameTestTemplate(false)
public final class StageFourTests {
    private static ItemStack rod(RodItem.Kind k) { return new ItemStack(Reg4.RODS.get(k).get()); }
    private static void load(ReactorBE b, RodItem.Kind... k) { for (int i = 0; i < b.rods.getSlots(); i++) b.rods.setStackInSlot(i, k[i % k.length] == null ? ItemStack.EMPTY : rod(k[i % k.length])); }
    private static UseOnContext on(ServerPlayer p, BlockPos at, Direction side) { return new UseOnContext(p, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(at), side, at, false)); }
    private static int dropped(GameTestHelper h, BlockPos at, Item i) { int n = 0; for (ItemEntity e : h.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(h.absolutePos(at)).inflate(7))) if (e.getItem().is(i)) n += e.getItem().getCount(); return n; }
    private static void near(GameTestHelper h, double want, double got, double by, String what) { check(h, Math.abs(want - got) <= by, what + ": wanted about " + want + ", got " + got); }

    @GameTest(template = "arena") public static void rodSums(GameTestHelper h) {
        var D = RodItem.Kind.DUSK; RodItem.Kind[] nine = new RodItem.Kind[9]; java.util.Arrays.fill(nine, D); float p = 0; for (int k = 0; k < 9; k++) p += RodItem.at(nine, 3, k, false).power(); near(h, 6000, p, .1, "nine Dusk Rods"); near(h, .4, RodItem.at(nine, 3, 4, false).cold(), .001, "cold in the middle");
        nine[1] = RodItem.Kind.TAR; near(h, .35 * .85, RodItem.at(nine, 3, 4, false).cold(), .001, "calmed by a Tar Rod"); nine[1] = RodItem.Kind.SALT; near(h, 2.5, RodItem.at(nine, 3, 1, false).water(), .001, "Duskwater from a Salt Rod among three"); nine[1] = RodItem.Kind.CHIME; near(h, 3 * 500, RodItem.at(nine, 3, 0, true).power(), .1, "a row that rings"); near(h, 700, RodItem.at(nine, 3, 4, true).power(), .1, "another row"); near(h, .25, ReactorBE.share(0), .001, "warm"); near(h, 1, ReactorBE.share(600), .001, "cold"); near(h, 1.25, ReactorBE.share(900), .001, "very cold"); h.succeed();
    }
    @GameTest(template = "arena", timeoutTicks = 300) public static void coldReactor(GameTestHelper h) {
        BatteryBE bat = put(h, FRONT.offset(0, 0, 5), Reg4.GLOAM_BATTERY.get()); h.setBlock(FRONT.offset(0, 0, 5), Reg4.GLOAM_BATTERY.get().defaultBlockState().setValue(HeatBlock.FACING, Direction.SOUTH)); BatteryBE to = (BatteryBE) h.getLevel().getBlockEntity(h.absolutePos(FRONT.offset(0, 0, 5)));
        raise(h, Works.COLD_REACTOR, (ReactorBE b) -> {
            b.serverTick(); eq(h, HeatBE.Status.NO_RODS, b.status(), "without rods"); load(b, RodItem.Kind.DUSK); b.serverTick(); eq(h, HeatBE.Status.WORKING, b.status(), "with rods"); near(h, 1500, b.makes(), 10, "power while warm"); check(h, to.energy() > 0, "nothing reached the battery");
            b.chill(700); b.serverTick(); near(h, 6600, b.makes(), 10, "power at 700"); b.warm.fill(wet(Reg.TARFIRE, 32000), DO); for (int k = 0; k < 6000; k++) b.serverTick(); check(h, !b.iced() && b.chill() > 700 && b.chill() < 755, "the controller holds " + b.chill() + " instead of 750"); check(h, b.warm.getFluidAmount() < 32000 && b.warm.getFluidAmount() > 10000, "warmth left: " + b.warm.getFluidAmount());
            eq(h, 300, b.rods.getStackInSlot(0).getDamageValue(), "seconds of wear"); b.warm.setFluid(net.neoforged.neoforge.fluids.FluidStack.EMPTY); for (int k = 0; k < 2000; k++) b.serverTick(); check(h, b.iced(), "it did not freeze"); eq(h, HeatBE.Status.FROZEN, b.status(), "frozen"); eq(h, 0, b.makes(), "power while frozen");
            ServerPlayer p = player(h); p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Reg4.LANCE.get())); for (BlockPos q : new BlockPos[]{b.getBlockPos(), b.getBlockPos().above().south(2)}) { b.chill(999.99f); for (int k = 0; k < 5 && !b.iced(); k++) b.serverTick(); check(h, b.iced(), "not frozen again"); p.gameMode.useItemOn(p, h.getLevel(), p.getMainHandItem(), InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(q), Direction.NORTH, q, false)); check(h, !b.iced(), "the lance did not thaw it"); } eq(h, 40, p.getMainHandItem().getDamageValue(), "wear of the lance"); b.serverTick(); eq(h, HeatBE.Status.WORKING, b.status(), "after thawing"); h.succeed();
        });
    }
    @GameTest(template = "arena", timeoutTicks = 300) public static void rodsRunOut(GameTestHelper h) {
        TankBE t = null; for (var e : Works.COLD_REACTOR.ports.entrySet()) if (e.getValue().equals("b")) { BlockPos q = Works.COLD_REACTOR.cell(FRONT, Direction.NORTH, e.getKey()); t = put(h, q.getX() > FRONT.getX() ? q.east() : q.west(), Reg.TANK.get()); } TankBE tank = t;
        raise(h, Works.COLD_REACTOR, (ReactorBE b) -> {
            load(b, RodItem.Kind.SALT, RodItem.Kind.DUSK); b.rods.getStackInSlot(0).setDamageValue(3599); var pipe = h.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, b.getBlockPos().above().south(2), Direction.NORTH); check(h, pipe != null, "no way in for pipes"); check(h, pipe.extractItem(0, 1, true).isEmpty(), "a pipe took a good rod"); for (int k = 0; k < 41; k++) b.serverTick();
            check(h, b.rods.getStackInSlot(0).is(Reg4.SPENT.get()), "the old rod still runs"); check(h, pipe.extractItem(0, 1, false).is(Reg4.SPENT.get()), "a pipe can't take the spent one"); check(h, pipe.insertItem(0, rod(RodItem.Kind.STARTER), false).isEmpty(), "a pipe can't put a rod in"); check(h, b.cold.getFluidAmount() + tank.tank.getFluidAmount() > 200, "too little Duskwater");
            h.runAfterDelay(12, () -> { check(h, tank.tank.getFluidAmount() > 0, "no Duskwater at the port"); PowerBE m = batch(h, "powered_crusher", 110, null, 0, ItemStack.EMPTY, new ItemStack(Reg4.SPENT.get())); eq(h, 1, count(m, Reg4.SHELL.get()), "shell"); h.succeed(); });
        });
    }
    @GameTest(template = "arena", timeoutTicks = 300) public static void largeReactor(GameTestHelper h) { raise(h, Works.LARGE_REACTOR, (ReactorBE b) -> { eq(h, 25, b.rods.getSlots(), "rods"); load(b, RodItem.Kind.DUSK); b.chill(600); b.serverTick(); near(h, 18000, b.makes(), 30, "power"); h.succeed(); }); }
    @GameTest(template = "arena", timeoutTicks = 300) public static void grandReactor(GameTestHelper h) { raise(h, Works.GRAND_REACTOR, (ReactorBE b) -> { eq(h, 49, b.rods.getSlots(), "rods"); load(b, RodItem.Kind.DUSK); b.chill(900); b.serverTick(); near(h, 45500, b.makes(), 60, "power"); h.getLevel().destroyBlock(b.getBlockPos().above(), false); check(h, h.getBlockState(FRONT).is(Reg4.REACTOR_CONTROLLER.get()), "the controller is gone"); check(h, dropped(h, FRONT, rod(RodItem.Kind.DUSK).getItem()) == 49, "rods lost"); h.succeed(); }); }
    @GameTest(template = "arena", timeoutTicks = 200) public static void rodAssembler(GameTestHelper h) {
        raise(h, Works.ROD_ASSEMBLER, (PlantBE b) -> {
            Object[][] all = {{"starter_rod", "pitch_uranium", 1, "husk", 2}, {"dusk_rod", "duskium", 2, "pitch_uranium", 1}, {"tar_rod", "duskium", 1, null, 0}, {"salt_rod", "duskium", 1, "saltsteel_ingot", 2}, {"chime_rod", "duskium", 1, "bellsteel_ingot", 2}, {"amber_rod", "duskium", 1, "deep_amber", 4}};
            for (Object[] r : all) { b.items.setStackInSlot(0, new ItemStack(Reg4.SHELL.get())); b.items.setStackInSlot(1, new ItemStack(it((String) r[1]), (int) r[2])); if (r[3] != null) b.items.setStackInSlot(2, new ItemStack(it((String) r[3]), (int) r[4])); else b.tanks[0].fill(wet(Reg3.HEAVY_TAR, 500), DO); ticks(b, 205); eq(h, 1, made(b, (String) r[0]), r[0] + ", " + b.status()); clear(b); }
            b.ups.setStackInSlot(0, new ItemStack(it("overclock_upgrade"))); b.inlet().fill(wet(Reg4.DUSKWATER, 1000), DO); eq(h, 1000, b.chill.getFluidAmount(), "coolant"); b.items.setStackInSlot(0, new ItemStack(Reg4.SHELL.get())); b.items.setStackInSlot(1, new ItemStack(it("pitch_uranium"))); b.items.setStackInSlot(2, new ItemStack(it("husk"), 2)); ticks(b, 72); eq(h, 1, made(b, "starter_rod"), "three times as fast"); check(h, b.chill.getFluidAmount() < 1000, "no coolant used"); h.succeed();
        });
    }
    @GameTest(template = "arena", timeoutTicks = 300) public static void clashGenerator(GameTestHelper h) {
        raise(h, Works.CLASH_GENERATOR, (ClashBE b) -> { b.serverTick(); eq(h, HeatBE.Status.NO_LIQUID, b.status(), "empty"); var in = b.fluids(0); in.fill(new net.neoforged.neoforge.fluids.FluidStack(net.minecraft.world.level.material.Fluids.LAVA, 16000), DO); in.fill(wet(Reg4.DUSKWATER, 16000), DO); for (int k = 0; k < 400; k++) b.serverTick(); eq(h, 3000, b.makes(), "on lava"); check(h, b.hot.getFluidAmount() == b.cold.getFluidAmount() && b.hot.getFluidAmount() < 15000, "liquid used"); b.hot.setFluid(wet(Reg3.COREMELT, 8000)); b.serverTick(); eq(h, 12000, b.makes(), "on Coremelt"); h.succeed(); });
    }
    @GameTest(template = "arena", timeoutTicks = 300) public static void duskBeacon(GameTestHelper h) {
        raise(h, Works.DUSK_BEACON, (BeaconBE b) -> { b.cell.set(1_000_000); b.serverTick(); eq(h, HeatBE.Status.WORKING, b.status(), "with power"); BlockPos at = h.absolutePos(new BlockPos(2, 4, 2)); check(h, b.covers(at.getX() + 60, at.getZ()) && !b.covers(at.getX() + 200, at.getZ()), "reach");
            java.util.function.Predicate<MobSpawnType> comes = t -> { EntityType.ZOMBIE.spawn(h.getLevel(), at, t); var l = h.getLevel().getEntitiesOfClass(Zombie.class, new AABB(at).inflate(3)); l.forEach(Entity::discard); return !l.isEmpty(); };
            check(h, comes.test(MobSpawnType.SPAWNER), "a spawner stopped working"); check(h, !comes.test(MobSpawnType.NATURAL), "a zombie came by itself"); b.off(true); b.serverTick(); check(h, comes.test(MobSpawnType.NATURAL), "it works while switched off"); h.succeed(); });
    }
    @GameTest(template = "arena", timeoutTicks = 300) public static void launchGate(GameTestHelper h) {
        raise(h, Works.LAUNCH_GATE, (GateBE b) -> { ServerPlayer p = player(h); b.serverTick(); eq(h, HeatBE.Status.NO_POWER, b.status(), "empty"); check(h, !b.open(p), "opened while empty"); b.cell.set(GateBE.POWER); b.tank.fill(wet(Reg3.BOOSTED, 64000), DO); b.serverTick(); eq(h, HeatBE.Status.READY, b.status(), "filled"); check(h, b.open(p), "it does not open"); b.serverTick(); eq(h, HeatBE.Status.OPEN, b.status(), "opened"); eq(h, 0, b.tank.getFluidAmount(), "fuel left");
            check(h, p.getAdvancements().getOrStartProgress(p.server.getAdvancements().get(IronStar.rl("gate_open"))).isDone(), "no advancement"); Vec3 c = b.way().getCenter(); near(h, FRONT.getX() + .5, h.relativeVec(c).x, .1, "middle of the way"); p.moveTo(c.x, b.way().minY + .1, c.z - .3); h.runAfterDelay(8, () -> { if (h.getLevel().getServer().getLevel(com.daworld.ironstar.world.Belt.KEY) == null) check(h, Math.abs(p.getDeltaMovement().z) > .1 || !b.way().intersects(p.getBoundingBox()), "nothing pushes back"); else check(h, com.daworld.ironstar.world.Belt.here(p.level()), "still in " + p.level().dimension().location()); h.succeed(); }); });
    }

    private static void wear(LivingEntity e, String kind) { for (var s : new Object[][]{{EquipmentSlot.HEAD, "hood"}, {EquipmentSlot.CHEST, "jacket"}, {EquipmentSlot.LEGS, "trousers"}, {EquipmentSlot.FEET, "boots"}}) e.setItemSlot((EquipmentSlot) s[0], kind == null ? ItemStack.EMPTY : new ItemStack(it(kind + "_" + s[1]))); }
    @GameTest(template = "arena") public static void suits(GameTestHelper h) {
        Zombie z = h.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(3, 2, 3)); var src = h.getLevel().damageSources(); wear(z, "sealed"); check(h, Suits.sealed(z) && !Suits.ember(z), "the Sealed Suit"); check(h, !z.hurt(src.freeze(), 1), "cold gets through"); check(h, z.hurt(src.lava(), 1), "it should not stop lava"); z.invulnerableTime = 0; wear(z, "ember"); check(h, Suits.sealed(z) && Suits.ember(z), "the Ember Suit"); check(h, !z.hurt(src.lava(), 4), "lava gets through"); z.setItemSlot(EquipmentSlot.FEET, ItemStack.EMPTY); check(h, !Suits.ember(z), "three pieces are enough");
        ServerPlayer p = player(h); ItemStack d = new ItemStack(Reg3.item("duskium"), 20); p.getInventory().setItem(0, d); p.tickCount = 20; d.getItem().inventoryTick(d, h.getLevel(), p, 0, false); check(h, p.hasEffect(MobEffects.MOVEMENT_SLOWDOWN), "Duskium doesn't slow"); p.removeAllEffects(); wear(p, "sealed"); d.getItem().inventoryTick(d, h.getLevel(), p, 0, false); check(h, !p.hasEffect(MobEffects.MOVEMENT_SLOWDOWN), "it slows through the suit");
        p.getInventory().setItem(1, new ItemStack(Reg4.CANISTER.get())); d.setCount(64); for (int k = 0; k < 400; k++) d.getItem().inventoryTick(d, h.getLevel(), p, 0, false); eq(h, 64, d.getCount(), "Duskium beside a canister");
        p.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Reg4.GOGGLES.get())); NeoForge.EVENT_BUS.post(new PlayerTickEvent.Post(p)); check(h, p.hasEffect(MobEffects.NIGHT_VISION), "goggles in the off hand do nothing"); h.succeed();
    }
    @GameTest(template = "arena") public static void shadesteelTools(GameTestHelper h) {
        ServerPlayer p = player(h); BlockPos a = h.absolutePos(MID); p.moveTo(a.getX() + .5, a.getY() - 1, a.getZ() - 2.5, 0, 0); ItemStack axe = new ItemStack(it("shadesteel_axe")); axe.set(Reg.CHARGE.get(), 100_000); axe.set(Reg.WIDE.get(), true); p.setItemInHand(InteractionHand.MAIN_HAND, axe);
        for (int y = 0; y < 6; y++) h.setBlock(MID.above(y), Blocks.OAK_LOG); h.setBlock(MID.offset(1, 5, 1), Blocks.OAK_LOG); h.setBlock(MID.offset(5, 0, 0), Blocks.OAK_LOG); p.gameMode.destroyBlock(a); for (int y = 0; y < 6; y++) check(h, h.getBlockState(MID.above(y)).isAir(), "a log is left at " + y); check(h, h.getBlockState(MID.offset(1, 5, 1)).isAir(), "the branch is left"); check(h, h.getBlockState(MID.offset(5, 0, 0)).is(Blocks.OAK_LOG), "it took another tree"); eq(h, 100_000 - 7 * ShadeTool.USE, DrillItem.charge(p.getMainHandItem()), "charge of the axe");
        h.setBlock(MID, Blocks.OAK_LOG); p.getMainHandItem().useOn(on(p, a, Direction.NORTH)); check(h, h.getBlockState(MID).is(Blocks.STRIPPED_OAK_LOG), "it doesn't strip"); h.setBlock(MID, Blocks.DIRT); h.setBlock(MID.above(), Blocks.AIR); ItemStack hoe = new ItemStack(it("shadesteel_hoe")); p.setItemInHand(InteractionHand.MAIN_HAND, hoe); p.getMainHandItem().useOn(on(p, a, Direction.UP)); check(h, h.getBlockState(MID).is(Blocks.DIRT), "an empty hoe tills"); hoe.set(Reg.CHARGE.get(), 1000); p.getMainHandItem().useOn(on(p, a, Direction.UP)); check(h, h.getBlockState(MID).is(Blocks.FARMLAND), "the hoe doesn't till");
        ItemStack pick = new ItemStack(it("shadesteel_pickaxe")); check(h, pick.getDestroySpeed(Blocks.STONE.defaultBlockState()) < 1, "an empty pickaxe digs fast"); pick.set(Reg.CHARGE.get(), 1000); check(h, pick.isCorrectToolForDrops(Blocks.ANCIENT_DEBRIS.defaultBlockState()) && pick.getDestroySpeed(Blocks.STONE.defaultBlockState()) > 12, "the pickaxe is weak");
        BatteryBE b = put(h, new BlockPos(2, 3, 12), Reg4.GLOAM_BATTERY.get()); b.set(5_000_000); ItemStack sw = new ItemStack(it("shadesteel_sword")); for (int k = 0; k < 12; k++) b.click(p, sw); eq(h, 1_000_000, DrillItem.charge(sw), "charge from the battery"); eq(h, 4_000_000, b.energy(), "what the battery gave"); Zombie z = h.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(3, 2, 3)); sw.getItem().hurtEnemy(sw, z, p); check(h, z.getTicksFrozen() > 200, "the sword doesn't chill"); h.succeed();
    }
    @GameTest(template = "arena") public static void meltLance(GameTestHelper h) {
        for (BlockPos q : BlockPos.betweenClosed(new BlockPos(4, 2, 5), new BlockPos(12, 9, 13))) h.setBlock(q, Blocks.STONE); BlockPos face = new BlockPos(8, 5, 5); h.setBlock(face.offset(1, 0, 2), Blocks.IRON_ORE); h.setBlock(face.offset(-2, 0, 3), Blocks.WATER); ServerPlayer p = player(h); BlockPos a = h.absolutePos(face); p.moveTo(a.getX() + .5, a.getY(), a.getZ() - 2); ItemStack l = new ItemStack(Reg4.MELT_LANCE.get()); p.setItemInHand(InteractionHand.MAIN_HAND, l);
        l.useOn(on(p, a, Direction.NORTH)); check(h, h.getBlockState(face).is(Blocks.STONE), "it works while empty"); eq(h, 4000, l.getCapability(Capabilities.FluidHandler.ITEM).fill(wet(Reg3.COREMELT, 9000), DO), "Coremelt it holds"); l.useOn(on(p, a, Direction.NORTH));
        for (int k = 0; k < 6; k++) for (int u = -1; u <= 1; u++) for (int v = -1; v <= 1; v++) check(h, h.getBlockState(face.offset(u, v, k)).isAir(), "left in the tunnel at " + u + " " + v + " " + k); check(h, h.getBlockState(face.offset(0, 0, 6)).is(Blocks.STONE), "it went too far"); check(h, h.getBlockState(face.offset(0, 2, 2)).is(Blocks.SMOOTH_STONE), "the roof is rough"); check(h, h.getBlockState(face.offset(-2, 0, 3)).is(Blocks.SMOOTH_BASALT), "the water was not sealed off");
        eq(h, 1, dropped(h, face, Items.IRON_INGOT), "iron"); eq(h, 0, dropped(h, face, Items.STONE) + dropped(h, face, Items.COBBLESTONE), "stone"); eq(h, 3750, FlaskItem.held(l).getAmount(), "Coremelt left"); h.succeed();
    }
    @GameTest(template = "arena") public static void lockerAndLamp(GameTestHelper h) {
        LockerBE b = put(h, MID, Reg4.LOCKER.get()); int k = 0; for (Item i : new Item[]{Items.BREAD, Items.CARROT, Items.COOKED_BEEF, Items.APPLE, Items.GOLDEN_APPLE, Items.ENCHANTED_GOLDEN_APPLE, Items.GOLDEN_CARROT, Items.DIAMOND}) b.items.setItem(k++, new ItemStack(i, 3)); b.items.setItem(20, new ItemStack(Reg3.item("duskium"), 5)); for (int n = 0; n < LockerBE.EVERY; n++) b.tick(); for (k = 0; k < 8; k++) eq(h, k < 4 ? 4 : 3, b.items.getItem(k).getCount(), b.items.getItem(k) + ""); eq(h, 5, b.items.getItem(20).getCount(), "Duskium");
        check(h, h.getLevel().getCapability(Capabilities.ItemHandler.BLOCK, h.absolutePos(MID), Direction.UP) != null, "no pipes"); BlockPos q = MID.east(3); h.setBlock(q, Reg4.LAMP.get()); ServerPlayer p = player(h); BlockPos a = h.absolutePos(q); for (LampBlock.Mode m : new LampBlock.Mode[]{LampBlock.Mode.OFF, LampBlock.Mode.LIGHT, LampBlock.Mode.DARK}) { h.getBlockState(q).useWithoutItem(h.getLevel(), p, new BlockHitResult(Vec3.atCenterOf(a), Direction.UP, a, false)); eq(h, m, h.getBlockState(q).getValue(LampBlock.MODE), "lamp"); } h.succeed();
    }
    @GameTest(template = "arena") public static void cableCarries(GameTestHelper h) {
        BlockPos f = new BlockPos(3, 3, 8); h.setBlock(f, Reg4.GLOAM_BATTERY.get().defaultBlockState().setValue(HeatBlock.FACING, Direction.EAST)); h.setBlock(f.east(5), Reg4.GLOAM_BATTERY.get().defaultBlockState().setValue(HeatBlock.FACING, Direction.EAST)); for (int x = 1; x < 5; x++) h.setBlock(f.east(x), Reg4.CABLE.get()); for (int x = 1; x < 5; x++) { BlockPos a = h.absolutePos(f.east(x)); h.getLevel().setBlockAndUpdate(a, Block.updateFromNeighbourShapes(h.getLevel().getBlockState(a), h.getLevel(), a)); }
        BatteryBE from = (BatteryBE) h.getLevel().getBlockEntity(h.absolutePos(f)), to = (BatteryBE) h.getLevel().getBlockEntity(h.absolutePos(f.east(5))); from.set(50_000_000); h.runAfterDelay(20, () -> { check(h, to.energy() >= 2_000_000, "only " + to.energy() + " in a second"); eq(h, 50_000_000, from.energy() + to.energy(), "lost on the way"); h.succeed(); });
    }
    @GameTest(template = "arena") public static void hotMeetsCold(GameTestHelper h) {
        BlockPos a = MID, b = MID.east(4); for (BlockPos q : new BlockPos[]{a, b}) for (BlockPos o : BlockPos.betweenClosed(q.offset(-1, -1, -1), q.offset(2, 0, 1))) h.setBlock(o, bl("cinder_bricks")); h.setBlock(a, Blocks.AIR); h.setBlock(a.east(), Blocks.AIR); h.setBlock(b, Blocks.AIR); h.setBlock(b.east(), Blocks.AIR);
        h.setBlock(a, bl("duskwater")); h.setBlock(a.east(), bl("coremelt")); h.setBlock(b, bl("duskwater")); h.setBlock(b.east(), Blocks.WATER); h.runAfterDelay(30, () -> { check(h, h.getBlockState(a.east()).is(bl("twinstone")) || h.getBlockState(a).is(bl("twinstone")), "no Twinstone: " + h.getBlockState(a) + h.getBlockState(a.east())); check(h, h.getBlockState(b).is(Blocks.BLUE_ICE) || h.getBlockState(b.east()).is(Blocks.BLUE_ICE), "no ice: " + h.getBlockState(b) + h.getBlockState(b.east())); h.succeed(); });
    }
    @GameTest(template = "arena") public static void compressorsAndMeter(GameTestHelper h) {
        BlockPos at = new BlockPos(4, 3, 4); PowerBE m = put(h, at, bl("compressor")); m.cell.set(40_000); var pipe = m.pipes; pipe.fill(wet(Reg.BRINE, 500), DO); pipe.fill(wet(Reg3.CLEARSEEP, 500), DO); m.items.setStackInSlot(0, new ItemStack(Reg3.item("duskium"))); for (int k = 0; k < 165; k++) m.serverTick(); check(h, m.out.getFluid().is(Reg4.DUSKWATER.still().get()) && m.out.getFluidAmount() == 1000, "no Duskwater: " + m.out.getFluid());
        ServerPlayer p = player(h); float was = MeterItem.read(h.getLevel(), p); h.setBlock(new BlockPos(3, 2, 2), bl("pitchstone")); check(h, MeterItem.read(h.getLevel(), p) > was + .5, "the meter hears no Pitchstone"); h.succeed();
    }
}
