package com.daworld.ironstar.machine;

import com.daworld.ironstar.*;
import com.daworld.ironstar.block.FaultBlocks;
import com.daworld.ironstar.block.FaultBlocks.Shed;
import com.daworld.ironstar.block.FaultBlocks.Port;
import com.daworld.ironstar.block.GiantBlocks;
import com.daworld.ironstar.block.HeatBlock;
import com.daworld.ironstar.world.*;
import net.minecraft.core.*;
import net.minecraft.core.particles.*;
import net.minecraft.core.registries.*;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.*;
import net.minecraft.server.level.*;
import net.minecraft.sounds.*;
import net.minecraft.tags.TagKey;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.*;

import java.util.*;

/**
 * The Faultbreaker, see {@link GiantBE} for how it goes up. It presses water and sand into the rock until that cracks, and then everything comes up at once.
 * The rock never gives way evenly, so the pressure wanders around what the pumps are set to. Below {@link #CRACKS} the water is wasted; at {@link #TRIPS} the relief valve opens and it all has to start over a minute later.
 * One: the pad, with a little brine. Two: the tower, which sinks the well. Three: the pumps. Four: the rings, for twice as much and for Faultlight.
 */
public class FaultBE extends GiantBE {
    public static final int OIL = 0, GAS = 1, BRINE = 2, LIGHT = 3, WATER = 4, POWER = 20_000_000, STAGES = 4, STORE = 9, SINK = 1200, SURGE = 600, SHUT = 1200;
    public static final float CRACKS = 50, TRIPS = 90;
    public static final TagKey<Biome> FITS = TagKey.create(Registries.BIOME, IronStar.rl("faultbreaker_fits"));
    /** ground it levels for itself, and what it can use as sand */
    public static final TagKey<Block> GROUND = TagKey.create(Registries.BLOCK, IronStar.rl("faultbreaker_clears"));
    public static final TagKey<Item> GRIT = TagKey.create(Registries.ITEM, IronStar.rl("fracking_sand"));
    private static final Plan PLAN = new Plan() {
        @Override public String id() { return "faultbreaker"; }
        @Override public int cells() { return 0; }
        @Override public boolean solid(int n) { return false; }
        @Override public int core() { return 0; }
        @Override public BlockPos cell(BlockPos front, Direction f, int n) { return front; }
        @Override public BlockState shell(Direction f, int n) { return Blocks.AIR.defaultBlockState(); }
        @Override public BlockState coreState(Direction f) { return Reg7.CONTROLLER.get().defaultBlockState().setValue(HeatBlock.FACING, f); }
        @Override public List<ItemStack> parts() { return List.of(); }
        @Override public int[] size() { return new int[]{41, 43, 38}; }
    };
    private int bored, throttle = 70, surge, valve, makes, revive; private float pressure, crack, rock, toward, drawn, thirst, grit, owedBurn; private final float[] owed = new float[4]; private boolean wet = true, steer = true;
    public final FluidTank[] tanks = {tank(f -> f.is(Reg7.SHALE.still().get()) || f.is(Reg6.SUNMELT.still().get())), tank(f -> f.is(Reg.GAS.still().get()) || f.is(Reg7.NEBULA.still().get())), tank(f -> f.is(Reg7.LITHIUM.still().get()) || f.is(Reg4.DUSKWATER.still().get())), tank(f -> f.is(Reg7.FAULTLIGHT.still().get())), tank(f -> f.is(net.minecraft.tags.FluidTags.WATER) || f.is(Reg4.DUSKWATER.still().get()))};
    public final ItemStackHandler sand = new ItemStackHandler(2) { @Override public boolean isItemValid(int k, ItemStack i) { return i.is(GRIT); } @Override protected void onContentsChanged(int k) { setChanged(); } }, husks = new ItemStackHandler(1) { @Override public boolean isItemValid(int k, ItemStack i) { return i.is(Reg3.HUSK.get()); } @Override protected void onContentsChanged(int k) { setChanged(); } };
    /** for the picture only */
    public float angle, before, speed, glow;
    public FaultBE(BlockPos p, BlockState s) { super(Reg7.FAULT_BE.get(), p, s, Blueprint.faultbreaker(), STAGES, Shed.values().length, STORE, POWER); }
    private FluidTank tank(java.util.function.Predicate<FluidStack> ok) { return new FluidTank(64_000, ok) { @Override protected void onContentsChanged() { moved = true; setChanged(); } }; }
    public static FaultBE at(Level l, BlockPos p) { return at(l, p, FaultBE.class); }

    @Override protected String key() { return "faultbreaker"; }
    @Override protected Item bit() { return Reg7.PERFORATOR.get(); }
    @Override protected Item worn() { return Reg7.USED_PERFORATOR.get(); }
    @Override protected Item supply(int k) { return Reg7.SUPPLY.get(Shed.values()[k]).get(); }
    @Override protected Item used(int k) { return Reg7.USED.get(Shed.values()[k]).get(); }
    @Override protected String name(int k) { return "f_" + Shed.values()[k].getSerializedName(); }
    @Override protected int stageOf(int k) { return Shed.values()[k].stage; }
    @Override protected Block socket() { return Reg7.SOCKET.get(); }
    @Override protected String won(int n) { return n == 1 ? "pad" : n == STAGES ? "faultbreaker" : n == 99 ? "all_sheds" : null; }
    @Override protected boolean clears(BlockState s, BlockPos q) { return q.getY() >= worldPosition.getY() && s.is(GROUND); }
    @Override protected int depth(BlockPos q) { return depth(level, q); }
    @Override protected Component refusal(Player p) { Component no = refuse((ServerLevel) level, worldPosition, facing(), p); if (no != null) return no; int n = inTheWay((ServerLevel) level, worldPosition, facing()); return n > 0 ? no("space", n) : null; }
    @Override protected void grown() { int n = stage < 2 ? 64_000 : stage < 4 ? 512_000 : 2_000_000; for (int k = 0; k < 3; k++) tanks[k].setCapacity(n); tanks[LIGHT].setCapacity(256_000); tanks[WATER].setCapacity(stage < 3 ? 64_000 : 256_000); }
    @Override protected void upgraded() { field = null; }
    @Override protected void rest() { makes = 0; settle(); }
    @Override protected void lowered() { if (stage < 3) { surge = valve = 0; crack = pressure = 0; } if (stage < 2) bored = 0; }
    @Override protected List<ItemStackHandler> insides() { List<ItemStackHandler> l = new ArrayList<>(super.insides()); l.add(sand); l.add(husks); return l; }
    public int room(Shed d) { return room(d.ordinal()); }
    public boolean has(Shed d) { return has(d.ordinal()); }

    // ---- may it stand here
    private static int depth(Level l, BlockPos ground) { BlockPos.MutableBlockPos q = ground.mutable(); int n = 0; while (n < 8 && q.move(Direction.DOWN).getY() >= l.getMinBuildHeight() && l.getBlockState(q).canBeReplaced()) n++; return n; }
    private static Component no(String k, Object... a) { return Component.translatable("ironstar.faultbreaker.no." + k, a); }
    /** null when all is well, else why not */
    public static Component refuse(ServerLevel l, BlockPos at, Direction f, Player p) {
        if (!l.getBiome(at).is(FITS)) return no("biome"); if (at.getY() + 46 > l.getMaxBuildHeight()) return no("high"); Blueprint b = Blueprint.faultbreaker();
        for (FaultBE o : Fleet.kind(l, FaultBE.class)) if (o.begun() && !o.worldPosition.equals(at) && o.worldPosition.distSqr(at) < 96 * 96) return no("near");
        for (BlockPos g : b.legs(f)) { BlockPos q = at.offset(g); if (!l.isLoaded(q)) return no("far"); if (depth(l, q) > 7) return no("ground"); }
        BlockPos[] c = b.corners(f); if (p != null) for (BlockPos q : BlockPos.betweenClosed(at.offset(c[0]), at.offset(c[1]))) if ((q.getX() & 7) == 0 && (q.getZ() & 7) == 0 && !l.mayInteract(p, q)) return Component.translatable("ironstar.rig.protected"); return null;
    }
    private static Iterable<BlockPos> site(BlockPos at, Direction f) { BlockPos[] c = Blueprint.faultbreaker().corners(f); return BlockPos.betweenClosed(at.offset(c[0]), at.offset(c[1]).above(11)); }
    /** how much stands on the site that it can't level by itself: trees, ore, and whatever somebody built */
    private static int inTheWay(ServerLevel l, BlockPos at, Direction f) { int n = 0; for (BlockPos q : site(at, f)) { BlockState s = l.getBlockState(q); if (!s.isAir() && !q.equals(at) && !s.canBeReplaced() && !s.is(GROUND) && !GiantBlocks.fixed(s)) n++; } return n; }
    public static Component unfit(ServerLevel l, BlockPos at, Direction f, Player p) { Component no = refuse(l, at, f, p); if (no != null) return no; int n = inTheWay(l, at, f); return n > 0 ? no("space", n) : null; }
    @Override public void placed(Player p) {
        owner(p.getScoreboardName()); Component no = unfit((ServerLevel) level, worldPosition, facing(), p); if (no != null) { tell(p, no.copy().withColor(0xFF7460)); return; }
        long n = below(); tell(p, Component.translatable("ironstar.faultbreaker.fits").withColor(0x7CE08A)); tell(p, n > 0 ? Component.translatable("ironstar.faultbreaker.shale", String.format("%,d", n)).withColor(0xF2A33A) : Component.translatable("ironstar.faultbreaker.no_shale").withColor(0xFF7460));
    }
    /** levels the site before the pad is poured */
    @Override protected void starting(int unit) { if (unit != 0) return; for (BlockPos q : site(worldPosition, facing())) { BlockState s = level.getBlockState(q); if (s.isAir() || q.equals(worldPosition) || GiantBlocks.fixed(s) || !s.getFluidState().isEmpty()) continue; if (s.is(GROUND) || s.canBeReplaced()) level.setBlock(q, Blocks.AIR.defaultBlockState(), QUIET); } }

    // ---- the rooms
    @Override public void act(ServerPlayer p, int k, BlockPos at) {
        switch (Shed.values()[k]) {
            case BOILER -> { export = !export; say(p, "cooler", export); } case QUAKE -> { steer = !steer; say(p, "f_quake", steer); }
            case SURGE -> { if (!release()) { p.displayClientMessage(Component.translatable("ironstar.room.act.f_surge.off", Math.round(crack * 100)).withColor(0xF2A33A), true); break; } say(p, "f_surge", true); }
            case LIGHT -> { long n = below(), all = field().stream().mapToLong(Patch::was).sum(); p.displayClientMessage(Component.translatable("ironstar.room.act.f_light", String.format("%,d", n), all == 0 ? 0 : n * 100 / all).withColor(0x8FD8F0), true); }
            default -> tell(p, k);
        }
        setChanged(); level.playSound(null, at, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, .8f, 1);
    }
    /** the Surge Room lets a rock that is half cracked go early: a shorter surge */
    public boolean release() { if (room(Shed.SURGE) == 0 || crack < .5f || surge > 0 || valve > 0) return false; burst(crack); return true; }
    private void burst(float size) { crack = 0; surge = Math.round(SURGE * size * (1 + .1f * room(Shed.SURGE))); moved = true; ServerLevel l = (ServerLevel) level; double[] w = turned(print.mark("well")), c = turned(print.mark("crown")); l.playSound(null, w[0], w[1], w[2], SoundEvents.WARDEN_SONIC_BOOM, SoundSource.BLOCKS, 2, .7f); l.sendParticles(ParticleTypes.SCRAPE, w[0], w[1] + 12, w[2], 160, 2, 12, 2, .1); l.sendParticles(ParticleTypes.GLOW, c[0], c[1] + 5, c[2], 60, 1, 2, 1, .3); for (ServerPlayer p : l.getPlayers(p -> p.distanceToSqr(worldPosition.getCenter()) < 96 * 96)) award(p, "surge"); }
    public static Component about(Shed d, int n) { String k = "ironstar.room.does.f_" + d.getSerializedName(); return n == 0 ? Component.translatable("ironstar.room.empty") : switch (d) { case WATER, SAND, QUAKE -> Component.translatable(k, 12 * n); case BOILER -> Component.translatable(k, String.format("%,d", 3000 * n)); case SURGE -> Component.translatable(k, 10 * n); case HUSK -> Component.translatable(k, n * 3); case LIGHT -> Component.translatable(k, 20 * n); }; }
    @Override public Component about(int k, int n) { return about(Shed.values()[k], n); }

    // ---- what lies below
    private record Patch(ChunkPos at, int was) { }
    private List<Patch> field;
    public int reach() { return 2 + Upgrade.REACH.in(ups); }
    public boolean belt() { return level.getBiome(worldPosition).is(EaterBE.DIGS); }
    private static ResourceLocation kind(ServerLevel l, BlockPos at) { return l.getBiome(at).is(EaterBE.DIGS) ? Deposits.FAULT : Deposits.SHALE; }
    private List<Patch> field() { if (field == null) { field = new ArrayList<>(); double[] w = turned(print.mark("well")); ResourceLocation k = kind((ServerLevel) level, worldPosition); ChunkPos.rangeClosed(new ChunkPos(BlockPos.containing(w[0], w[1], w[2])), reach()).forEach(c -> { int n = Deposits.amount((ServerLevel) level, c, k); if (n > 0) field.add(new Patch(c, n)); }); } return field; }
    public long below() { ResourceLocation k = kind((ServerLevel) level, worldPosition); long n = 0; Drawn d = Drawn.of((ServerLevel) level); for (Patch p : field()) n += Math.max(0, p.was - d.taken(k, p.at)); return n; }
    private boolean draw() { ResourceLocation k = kind((ServerLevel) level, worldPosition); Drawn d = Drawn.of((ServerLevel) level); Patch best = null; int most = 0; for (Patch p : field()) { int n = p.was - d.taken(k, p.at); if (n > most) { most = n; best = p; } } if (best == null) return false; d.take(k, best.at, 1); return true; }

    // ---- running
    /** the Boiler House burns the gas it brings up */
    private void burn() {
        int n = room(Shed.BOILER); if (n == 0 || tanks[GAS].isEmpty() || cell.getEnergyStored() > (export ? POWER - 200_000 : POWER / 2)) return; owedBurn += 3000f * n / (tanks[GAS].getFluid().is(Reg7.NEBULA.still().get()) ? 1500 : 300); int sip = whole(owedBurn); if (tanks[GAS].getFluidAmount() < sip) { owedBurn = 0; return; } owedBurn -= sip; tanks[GAS].drain(sip, IFluidHandler.FluidAction.EXECUTE); makes = 3000 * n; cell.make(makes);
    }
    private void flow(int t, Fluid f, float n) { owed[t] += n; int k = whole(owed[t]); if (k <= 0) return; owed[t] -= k; if (!tanks[t].isEmpty() && !tanks[t].getFluid().is(f)) return; tanks[t].fill(new FluidStack(f, k), IFluidHandler.FluidAction.EXECUTE); }
    /** nobody presses: it goes down by itself, and the cracks close again */
    private void settle() { if (pressure > 0) { pressure = Math.max(0, pressure * .985f - .02f); moved = true; } if (surge > 0) surge--; else crack = Math.max(0, crack - .0005f); }
    private HeatBE.Status stop(HeatBE.Status s) { settle(); return s; }
    @Override protected boolean digging() { return super.digging() && (pressure >= CRACKS || surge > 0); }
    @Override protected HeatBE.Status work() {
        float fast = Upgrade.speed(ups), cost = Upgrade.cost(ups), more = 1 + .1f * Upgrade.YIELD.in(ups); makes = 0; burn(); revive(); boolean belt = belt(); Fluid oil = (belt ? Reg6.SUNMELT : Reg7.SHALE).still().get(), gas = (belt ? Reg7.NEBULA : Reg.GAS).still().get(), brine = (belt ? Reg4.DUSKWATER : Reg7.LITHIUM).still().get();
        if (valve > 0) { valve--; pressure *= .97f; moved = true; return HeatBE.Status.VENTING; }
        if (stage == 1) { if (tanks[BRINE].getSpace() == 0) return HeatBE.Status.FULL; if (!cell.use(Math.round(200 * cost))) return HeatBE.Status.NO_POWER; flow(BRINE, brine, 5 * fast); return HeatBE.Status.WORKING; }
        if (blunt()) return stop(HeatBE.Status.NO_HEAD); if (field().isEmpty()) return stop(HeatBE.Status.DRY); if (tanks[OIL].getSpace() == 0 && (stage < 4 || tanks[LIGHT].getSpace() == 0)) return stop(HeatBE.Status.FULL);
        if (stage >= 3 && tanks[WATER].isEmpty()) return stop(HeatBE.Status.NO_WATER); if (stage >= 3 && sand.getStackInSlot(0).isEmpty() && sand.getStackInSlot(1).isEmpty()) return stop(HeatBE.Status.NO_SAND);
        if (!cell.use(Math.round((stage < 3 ? 2000 : stage < 4 ? 5000 : 10_000) * cost))) return stop(HeatBE.Status.NO_POWER); ItemStack bit = head.getStackInSlot(0); if (age % 20 == 0) bit.setDamageValue(bit.getDamageValue() + 1);
        if (bored < SINK) { bored++; if (bored % 20 == 0) moved = true; return HeatBE.Status.WORKING; }
        if (stage == 2) { flow(OIL, oil, 10 * fast); return HeatBE.Status.WORKING; }
        // water and sand go down whether it helps or not. Duskwater is so dense that a quarter of it does
        thirst += 40 * fast * (1 - .12f * room(Shed.WATER)) * (tanks[WATER].getFluid().is(Reg4.DUSKWATER.still().get()) ? .25f : 1); int sip = whole(thirst); thirst -= sip; tanks[WATER].drain(sip, IFluidHandler.FluidAction.EXECUTE);
        if ((grit += .01f * fast * (1 - .12f * room(Shed.SAND))) >= 1) { grit -= 1; sand.extractItem(sand.getStackInSlot(0).isEmpty() ? 1 : 0, 1, false); }
        // the rock gives a little here and holds a little there
        if (age % 300 == 0) toward = level.random.nextFloat() * 28 - 14; rock += (toward - rock) * .012f; int q = room(Shed.QUAKE); float calm = rock * (1 - .12f * q), goal = q > 0 && steer ? 76 + 2 * q + calm * .2f : throttle + calm;
        pressure += (goal - pressure) * .015f; if (age % 10 == 0) moved = true;
        if (pressure >= TRIPS) { trip(); return HeatBE.Status.VENTING; }
        if (surge > 0) surge--; else if (pressure >= CRACKS) { crack += (pressure - CRACKS) / (TRIPS - CRACKS) / 500 * fast; if (crack >= 1) burst(1); } else crack = Math.max(0, crack - .0003f);
        float flow = (surge > 0 ? 1 : pressure >= CRACKS ? .1f : 0) * (stage < 4 ? 1 : 2) * (wet ? 1 : .1f) * fast; flow(OIL, oil, (belt ? 40 : 120) * flow * more); flow(GAS, gas, 80 * flow * more); flow(BRINE, brine, 40 * flow * more); if (stage == 4) flow(LIGHT, Reg7.FAULTLIGHT.still().get(), (belt ? 3 : 1) * flow * more * (1 + .2f * room(Shed.LIGHT)));
        if ((drawn += 120 * flow) >= 1000) { drawn -= 1000; wet = draw(); } return wet ? HeatBE.Status.WORKING : HeatBE.Status.DRY;
    }
    /** too much: the relief valve opens for a minute. Nothing breaks, but the rock loses half of what it had */
    private void trip() { valve = SHUT; crack *= .5f; surge = 0; moved = true; double[] c = turned(print.mark("crown")); level.playSound(null, c[0], c[1], c[2], SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 4, .5f); level.playSound(null, worldPosition, SoundEvents.BELL_BLOCK, SoundSource.BLOCKS, 3, .6f); }
    /** the Husk Lab wakes Husk up again with Faultlight */
    private void revive() { int n = room(Shed.HUSK); if (n == 0 || husks.getStackInSlot(0).isEmpty() || tanks[LIGHT].getFluidAmount() < 100) { revive = 0; return; } if ((revive += n) < 400) return; ItemStack d = new ItemStack(Reg3.DUSKIUM.get()); if (!ItemHandlerHelper.insertItem(store, d, true).isEmpty()) return; revive = 0; husks.extractItem(0, 1, false); tanks[LIGHT].drain(100, IFluidHandler.FluidAction.EXECUTE); ItemHandlerHelper.insertItem(store, d, false); }
    @Override protected ItemStack takes(ItemStack s, boolean sim) { return s.is(GRIT) ? ItemHandlerHelper.insertItemStacked(sand, s, sim) : s.is(Reg3.HUSK.get()) && has(Shed.HUSK) ? husks.insertItem(0, s, sim) : null; }
    public int throttle() { return throttle; }
    public void throttle(int n) { throttle = Math.clamp(n, 0, 100); sync(); }
    public float pressure() { return pressure; }
    public float crack() { return crack; }
    public int surging() { return surge; }
    public int venting() { return valve; }
    public boolean steers() { return steer; }

    private Map<Port, List<BlockPos>> ports;
    public Map<Port, List<BlockPos>> ports() { if (ports == null) { ports = new EnumMap<>(Port.class); if (stage > 0) for (Blueprint.Spot s : spots(0)) if (s.state().is(Reg7.PORT.get())) ports.computeIfAbsent(s.state().getValue(FaultBlocks.PortBlock.KIND), k -> new ArrayList<>()).add(worldPosition.offset(s.at())); } return ports; }
    @Override protected List<BlockPos> doors() { ports = null; List<BlockPos> l = new ArrayList<>(); ports().values().forEach(l::addAll); return l; }
    @Override protected void hand() {
        for (var e : ports().entrySet()) for (BlockPos p : e.getValue()) { if (e.getKey() == Port.WATER || !level.isLoaded(p)) continue; for (Direction d : Direction.values()) {
            BlockPos to = p.relative(d); if (!level.isLoaded(to) || level.getBlockState(to).isAir() || GiantBlocks.fixed(level.getBlockState(to))) continue;
            switch (e.getKey()) {
                case POWER -> { if (!export || cell.getEnergyStored() <= POWER / 2) break; var h = level.getCapability(Capabilities.EnergyStorage.BLOCK, to, d.getOpposite()); if (h != null && h.canReceive()) cell.use(h.receiveEnergy(Math.min(200_000, cell.getEnergyStored() - POWER / 2), false)); }
                case CARGO -> { IItemHandler h = level.getCapability(Capabilities.ItemHandler.BLOCK, to, d.getOpposite()); if (h != null) for (int k = 0; k < STORE; k++) { ItemStack s = store.getStackInSlot(k); if (!s.isEmpty()) store.setStackInSlot(k, ItemHandlerHelper.insertItem(h, s.copy(), false)); } }
                default -> { FluidTank t = tanks[e.getKey().ordinal()]; if (t.isEmpty()) break; IFluidHandler h = level.getCapability(Capabilities.FluidHandler.BLOCK, to, d.getOpposite()); if (h == null) break; int n = h.fill(t.getFluid().copyWithAmount(Math.min(8000, t.getFluidAmount())), IFluidHandler.FluidAction.EXECUTE); if (n > 0) t.drain(n, IFluidHandler.FluidAction.EXECUTE); }
            }
        } }
    }
    @Override public void clientTick() {
        before = angle; boolean on = getBlockState().getValue(HeatBlock.LIT) && stage >= 2; speed += ((on ? 1 : 0) - speed) * .03f; if (speed < .002f) speed = 0; angle += speed; if (angle > 72_000) { angle -= 72_000; before -= 72_000; } glow += (pressure / 100 - glow) * .08f;
        var g = level.random; if (stage >= 3 && speed > .3f && g.nextInt(4) == 0) { double[] b = turned(print.mark("pump" + g.nextInt(8))); level.addAlwaysVisibleParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, true, b[0], b[1] + 2.5, b[2], 0, .04, 0); }
        if (valve > 0) for (int k = 0; k < 6; k++) { double[] v = turned(print.mark("vent" + k % 2)); level.addAlwaysVisibleParticle(ParticleTypes.CLOUD, true, v[0], v[1], v[2], g.nextGaussian() * .08, .5 + g.nextDouble() * .4, g.nextGaussian() * .08); }
        if (surge > 0) for (int k = 0; k < 3; k++) { double a = g.nextDouble() * 6.283; double[] w = turned(print.mark("well")); level.addAlwaysVisibleParticle(ParticleTypes.GLOW, true, w[0] + 2.4 * Math.cos(a), w[1] + g.nextDouble() * 34, w[2] + 2.4 * Math.sin(a), 0, .4, 0); }
    }

    // ---- what the outside sees
    /** a bucket or tank held against a port, then what is in that tank now */
    public void dip(ServerPlayer p, Port k, InteractionHand h) {
        if (stage < 1) return; FluidTank t = tanks[k.ordinal()]; net.neoforged.neoforge.fluids.FluidUtil.interactWithFluidHandler(p, h, sides[k.ordinal()]);
        p.displayClientMessage(Component.translatable("ironstar.port.f_" + k.getSerializedName()).append(": ").append(Component.translatable("ironstar.tank.amount", String.format("%,d", t.getFluidAmount()), String.format("%,d", t.getCapacity()))).withColor(0xF2A33A), true);
    }
    private final IFluidHandler[] sides = {PlatformBE.only(tanks[0], false), PlatformBE.only(tanks[1], false), PlatformBE.only(tanks[2], false), PlatformBE.only(tanks[3], false), PlatformBE.only(tanks[4], true)};
    public static IFluidHandler fluids(Level l, BlockPos p, BlockState s) { FaultBE b = at(l, p); int k = s.getValue(FaultBlocks.PortBlock.KIND).ordinal(); return b == null || b.stage < 1 || k > WATER ? null : b.sides[k]; }
    public static Cell power(Level l, BlockPos p, BlockState s) { FaultBE b = at(l, p); return b == null || s.getValue(FaultBlocks.PortBlock.KIND) != Port.POWER ? null : b.cell; }
    public static IItemHandler goods(Level l, BlockPos p, BlockState s) { FaultBE b = at(l, p); return b == null || s.getValue(FaultBlocks.PortBlock.KIND) != Port.CARGO ? null : b.goods; }
    /** status, stage, power, switches, how far the building or the well is, power made, what lies below, pressure, pumps, cracks, surge, valve, and how much of each supply is left */
    public final ContainerData data = new ContainerData() {
        @Override public int get(int i) { return switch (i) { case 0 -> status.ordinal(); case 1 -> stage + (building ? 8 : 0) + (folding || taking ? 16 : 0); case 2 -> cell.getEnergyStored() & 0x7FFF; case 3 -> cell.getEnergyStored() >> 15; case 4 -> mode + (export ? 4 : 0) + (steer ? 8 : 0); case 5 -> job >= 0 ? built() : bored * 1000 / SINK; case 6 -> makes; case 7 -> shown & 0x7FFF; case 8 -> shown >> 15; case 9 -> Math.round(pressure * 10); case 10 -> throttle; case 11 -> Math.round(crack * 1000); case 12 -> surge; case 13 -> valve; default -> left[i - 14] * 1000 / HOUR; }; }
        @Override public void set(int i, int v) { }
        @Override public int getCount() { return 14 + left.length; }
    };
    private int shown;
    public void ask() { shown = (int) Math.min(1_000_000_000, below()); }
    @Override public AbstractContainerMenu createMenu(int id, Inventory inv, Player p) { ask(); return new FaultMenu(id, inv, this); }
    @Override public Plan plan() { return PLAN; }
    @Override public int fill() { int k = stage < 2 ? BRINE : stage < 4 ? OIL : LIGHT; return (int) (100L * tanks[k].getFluidAmount() / tanks[k].getCapacity()); }

    /** for tests and the tour: the well is sunk; this much lies under it; the pressure and the cracks are where one wants them */
    public void sunk() { bored = SINK; }
    public void deposit(int n) { ChunkPos c = new ChunkPos(worldPosition); field = new ArrayList<>(List.of(new Patch(c, n + Drawn.of((ServerLevel) level).taken(kind((ServerLevel) level, worldPosition), c)))); wet = true; }
    public void press(float p, float c) { pressure = p; crack = c; rock = toward = 0; }
    @Override protected void more(CompoundTag t, HolderLookup.Provider r) { t.putInt("bored", bored); t.putInt("throttle", throttle); t.putFloat("pressure", pressure); t.putFloat("crack", crack); t.putInt("surge", surge); t.putInt("valve", valve); t.putBoolean("steer", steer); ListTag l = new ListTag(); for (FluidTank k : tanks) l.add(k.writeToNBT(r, new CompoundTag())); t.put("tanks", l); }
    @Override protected void saveMore(CompoundTag t, HolderLookup.Provider r) { t.put("sand", sand.serializeNBT(r)); t.put("husks", husks.serializeNBT(r)); t.putFloat("drawn", drawn); t.putFloat("rock", rock); t.putBoolean("wet", wet); }
    @Override protected void loadMore(CompoundTag t, HolderLookup.Provider r, boolean all) { bored = t.getInt("bored"); throttle = t.contains("throttle") ? t.getInt("throttle") : 70; pressure = t.getFloat("pressure"); crack = t.getFloat("crack"); surge = t.getInt("surge"); valve = t.getInt("valve"); steer = !t.contains("steer") || t.getBoolean("steer"); ListTag l = t.getList("tanks", Tag.TAG_COMPOUND); for (int k = 0; k < Math.min(5, l.size()); k++) tanks[k].readFromNBT(r, l.getCompound(k)); if (!all) return; sand.deserializeNBT(r, t.getCompound("sand")); husks.deserializeNBT(r, t.getCompound("husks")); drawn = t.getFloat("drawn"); rock = toward = t.getFloat("rock"); wet = t.getBoolean("wet"); }
}
