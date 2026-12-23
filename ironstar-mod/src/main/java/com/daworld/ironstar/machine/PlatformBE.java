package com.daworld.ironstar.machine;
import com.daworld.ironstar.*;
import com.daworld.ironstar.block.GiantBlocks;
import com.daworld.ironstar.block.GiantBlocks.Port;
import com.daworld.ironstar.block.GiantBlocks.Room;
import com.daworld.ironstar.block.HeatBlock;
import com.daworld.ironstar.world.*;
import net.minecraft.core.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.*;
import net.minecraft.server.level.*;
import net.minecraft.sounds.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.*;
import java.util.*;

/**
 * The Leviathan, an offshore platform in four stages, see {@link GiantBE} for how it goes up. Its seven rooms only make it better.
 * One: the jacket, which draws up brine. Two: the decks, with tanks and a power house. Three: the derrick, for oil and gas. Four: the topside, for more of both and for Abyssite.
 */
public class PlatformBE extends GiantBE {
    public static final int OIL = 0, GAS = 1, BRINE = 2, FUEL = 3, POWER = 20_000_000, SINK = 1200, STAGES = 4, UNITS = STAGES + Room.values().length;
    private static final Plan PLAN = new Plan() {
        @Override public String id() { return "leviathan"; }
        @Override public int cells() { return 0; }
        @Override public boolean solid(int n) { return false; }
        @Override public int core() { return 0; }
        @Override public BlockPos cell(BlockPos front, Direction f, int n) { return front; }
        @Override public BlockState shell(Direction f, int n) { return Blocks.AIR.defaultBlockState(); }
        @Override public BlockState coreState(Direction f) { return Reg5.CONTROLLER.get().defaultBlockState().setValue(HeatBlock.FACING, f); }
        @Override public List<ItemStack> parts() { return List.of(); }
        @Override public int[] size() { return new int[]{31, 31, 51}; }
    };
    private int bored, pearl, makes; private boolean intake = true, wet = true; private float owedOil, owedGas, owedBrine, owedBurn, drawn;
    public final FluidTank[] tanks = {tank(f -> f.is(Reg.CRUDE.still().get())), tank(f -> f.is(Reg.GAS.still().get())), tank(f -> f.is(Reg.BRINE.still().get())), tank(f -> f.is(Reg3.RIG_FUEL.still().get()) || f.is(Reg3.BOOSTED.still().get()))};
    /** for the picture only */
    public float angle, before, speed;
    public PlatformBE(BlockPos p, BlockState s) { super(Reg5.PLATFORM_BE.get(), p, s, Blueprint.LEVIATHAN, STAGES, Room.values().length, 6, POWER); }
    private FluidTank tank(java.util.function.Predicate<FluidStack> ok) { return new FluidTank(64_000, ok) { @Override protected void onContentsChanged() { moved = true; setChanged(); } }; }
    private void roomy() { for (FluidTank t : tanks) t.setCapacity(stage < 2 ? 64_000 : stage < 4 ? 512_000 : 2_000_000); }
    public static PlatformBE at(Level l, BlockPos p) { return at(l, p, PlatformBE.class); }

    // ---- the rooms
    public boolean has(Room r) { return has(r.ordinal()); }
    public Component lacks(Room r) { return lacks(r.ordinal()); }
    /** the room whose parts it wants; null for the next stage */
    public Room picked() { return chosen() < 0 ? null : Room.values()[chosen()]; }
    public void pick(Room r) { pick(r == null ? -1 : r.ordinal()); }
    public int left(Room r) { return left(r.ordinal()); }
    public void left(Room r, int ticks) { left(r.ordinal(), ticks); }
    public int room(Room r) { return room(r.ordinal()); }
    @Override protected String key() { return "leviathan"; }
    @Override protected Item bit() { return Reg5.BIG_HEAD.get(); }
    @Override protected Item worn() { return Reg5.USED_HEAD.get(); }
    @Override protected Item supply(int k) { return Reg5.SUPPLY.get(Room.values()[k]).get(); }
    @Override protected Item used(int k) { return Reg5.USED.get(Room.values()[k]).get(); }
    @Override protected String name(int k) { return Room.values()[k].getSerializedName(); }
    @Override protected int stageOf(int k) { return Room.values()[k].stage; }
    @Override protected int under(int k) { Room r = Room.values()[k].under(); return r == null ? -1 : r.ordinal(); }
    @Override protected Block socket() { return Reg5.SOCKET.get(); }
    @Override protected List<BlockPos> doors() { ports = null; List<BlockPos> l = new ArrayList<>(); ports().values().forEach(l::addAll); return l; }
    @Override protected String won(int n) { return n == 1 ? "jacket" : n == STAGES ? "leviathan" : n == 99 ? "all_rooms" : null; }
    @Override protected Component refusal(Player p) { return refuse((ServerLevel) level, worldPosition, facing(), p); }
    @Override protected int depth(BlockPos q) { return depth(level, q); }
    @Override protected BlockState gap(BlockPos q) { return q.getY() < worldPosition.getY() ? Blocks.WATER.defaultBlockState() : super.gap(q); }
    @Override protected void grown() { roomy(); }
    @Override protected void upgraded() { field = null; }
    @Override protected void rest() { makes = 0; }
    @Override protected void lowered() { if (stage < 3) bored = 0; }
    @Override public void act(ServerPlayer p, int k, BlockPos at) { Room r = Room.values()[k];
        switch (r) {
            case PUMP -> { intake = !intake; say(p, "pump", intake); } case ENGINE -> { export = !export; say(p, "engine", export); } case SWITCH -> { mode(mode + 1); p.displayClientMessage(Component.translatable("ironstar.mode." + mode).withColor(0xF2A33A), true); } case DRILL -> { off = !off; say(p, "drill", !off); }
            case WORKSHOP -> { p.openMenu(new SimpleMenuProvider((id, inv, q) -> new CraftingMenu(id, inv, ContainerLevelAccess.create(level, at)) { @Override public boolean stillValid(Player w) { return w.canInteractWithBlock(at, 4); } }, Component.translatable("ironstar.room.workshop"))); return; }
            case BUNK -> { p.setRespawnPosition(level.dimension(), p.blockPosition(), p.getYRot(), true, false); say(p, "bunk", true); } case CONTROL -> { p.openMenu(this, worldPosition); return; }
        }
        setChanged(); level.playSound(null, at, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, .8f, 1);
    }
    public static Object[] does(Room r, int n) { return switch (r) { case PUMP -> new Object[]{50 * n}; case ENGINE, CONTROL -> new Object[]{25 * n}; case SWITCH, DRILL -> new Object[]{10 * n}; case WORKSHOP -> new Object[]{15 * n}; case BUNK -> new Object[]{}; }; }
    public static Component about(Room r, int n) { String k = "ironstar.room.does." + r.getSerializedName(); return n == 0 ? Component.translatable("ironstar.room.empty") : Component.translatable(r == Room.BUNK ? k + "." + n : k, does(r, n)); }
    @Override public Component about(int k, int n) { return about(Room.values()[k], n); }
    /** the Bunk Room looks after everybody on board */
    @Override protected void crew() { int n = room(Room.BUNK); if (n > 0) for (Player p : aboard(3, 55)) {
            if (age % 200 == 0 && p.getFoodData().needsFood()) p.getFoodData().eat(n > 1 ? 2 : 1, .5f); if (n >= 2 && p.getHealth() < p.getMaxHealth()) calmly(p, net.minecraft.world.effect.MobEffects.REGENERATION); if (n >= 3) calmly(p, net.minecraft.world.effect.MobEffects.DIG_SPEED); if (n >= 4) calmly(p, net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE); if (n >= 5) calmly(p, net.minecraft.world.effect.MobEffects.DAMAGE_BOOST); if (n >= 6) calmly(p, net.minecraft.world.effect.MobEffects.MOVEMENT_SPEED);
    } }
    public float flareSize() { return speed * (tanks[GAS].getFluidAmount() >= tanks[GAS].getCapacity() ? 1.6f : .9f); }
    /** 0 the drill string hangs at the surface, 1 it is all the way down */
    public float down() { return bored / (float) SINK; }

    // ---- may it stand here
    /** how many blocks of water, or of anything that gives way, are under the block above the water */
    private static int depth(Level l, BlockPos surface) { BlockPos.MutableBlockPos q = surface.mutable(); int n = 0; while (n < 110 && q.move(Direction.DOWN).getY() >= l.getMinBuildHeight() && l.getBlockState(q).canBeReplaced()) n++; return n; }
    /** null when all is well, else why not */
    public static Component refuse(ServerLevel l, BlockPos at, Direction f, Player p) {
        if (!l.getBiome(at).is(net.minecraft.tags.BiomeTags.IS_OCEAN)) return Component.translatable("ironstar.leviathan.no.ocean");
        if (at.getY() + 52 > l.getMaxBuildHeight()) return Component.translatable("ironstar.leviathan.no.high");
        for (PlatformBE b : Fleet.kind(l, PlatformBE.class)) if (b.begun() && !b.worldPosition.equals(at) && b.worldPosition.distSqr(at) < 96 * 96) return Component.translatable("ironstar.leviathan.no.near");
        for (BlockPos g : Blueprint.LEVIATHAN.legs(f)) { BlockPos q = at.offset(g); if (!l.isLoaded(q)) return Component.translatable("ironstar.leviathan.no.far"); if (!l.getFluidState(q.below()).is(net.minecraft.tags.FluidTags.WATER)) return Component.translatable("ironstar.leviathan.no.water"); int d = depth(l, q); if (d < 8) return Component.translatable("ironstar.leviathan.no.shallow", d); if (d > 60) return Component.translatable("ironstar.leviathan.no.deep", d); }
        BlockPos[] c = Blueprint.LEVIATHAN.corners(f); if (p != null) for (BlockPos q : BlockPos.betweenClosed(at.offset(c[0]), at.offset(c[1]))) if ((q.getX() & 7) == 0 && (q.getZ() & 7) == 0 && !l.mayInteract(p, q)) return Component.translatable("ironstar.rig.protected"); return null;
    }
    /** the same, and nothing stands where the platform or its rooms will be: for whoever still looks for a place */
    public static Component unfit(ServerLevel l, BlockPos at, Direction f, Player p) {
        Component no = refuse(l, at, f, p); if (no != null) return no; byte[] deep = Blueprint.LEVIATHAN.measure(q -> 8, f); int n = 0;
        for (int u = 0; u < UNITS; u++) for (Blueprint.Spot s : Blueprint.LEVIATHAN.spots(u, f, deep)) if (s.at().getY() >= 0) { BlockPos q = at.offset(s.at()); if (!l.isLoaded(q)) return Component.translatable("ironstar.leviathan.no.far"); if (!l.getBlockState(q).canBeReplaced()) n++; }
        return n > 0 ? Component.translatable("ironstar.leviathan.no.space", n) : null;
    }
    @Override public void placed(Player p) {
        owner(p.getScoreboardName()); ServerLevel l = (ServerLevel) level; Component no = unfit(l, worldPosition, facing(), p); if (no != null) { tell(p, no.copy().withColor(0xFF7460)); return; }
        long oil = oil(); tell(p, Component.translatable("ironstar.leviathan.fits").withColor(0x7CE08A)); tell(p, oil > 0 ? Component.translatable("ironstar.leviathan.oil", String.format("%,d", oil)).withColor(0xF2A33A) : Component.translatable("ironstar.leviathan.no_oil").withColor(0xFF7460));
    }

    // ---- running
    private Map<Port, List<BlockPos>> ports;
    public Map<Port, List<BlockPos>> ports() { if (ports == null) { ports = new EnumMap<>(Port.class); if (stage > 0) for (Blueprint.Spot s : spots(0)) if (s.state().is(Reg5.PORT.get())) ports.computeIfAbsent(s.state().getValue(GiantBlocks.PortBlock.KIND), k -> new ArrayList<>()).add(worldPosition.offset(s.at())); } return ports; }
    /** the chunks its drill reaches, and what each was made with */
    private record Patch(ChunkPos at, int was) { }
    private List<Patch> field;
    public int reach() { return 2 + Upgrade.REACH.in(ups); }
    private List<Patch> field() { if (field == null) { field = new ArrayList<>(); double[] s = Blueprint.LEVIATHAN.string; ChunkPos m = new ChunkPos(worldPosition.offset(new BlockPos((int) s[0], 0, (int) s[2]).rotate(Blueprint.turn(facing())))); ChunkPos.rangeClosed(m, reach()).forEach(c -> { int n = Deposits.amount((ServerLevel) level, c, Deposits.OFFSHORE); if (n > 0) field.add(new Patch(c, n)); }); } return field; }
    public long oil() { long n = 0; Drawn d = Drawn.of((ServerLevel) level); for (Patch p : field()) n += Math.max(0, p.was - d.taken(Deposits.OFFSHORE, p.at)); return n; }
    /** takes a bucket out of the fullest chunk; false when there is none left */
    private boolean draw() { Drawn d = Drawn.of((ServerLevel) level); Patch best = null; int most = 0; for (Patch p : field()) { int n = p.was - d.taken(Deposits.OFFSHORE, p.at); if (n > most) { most = n; best = p; } } if (best == null) return false; d.take(Deposits.OFFSHORE, best.at, 1); return true; }
    /** the power house: Rig Fuel first, then the platform's own gas */
    private void burn() {
        if (stage < 2 || cell.getEnergyStored() > POWER / 2 && !(export && cell.getEnergyStored() < POWER - 20_000)) return; FluidTank t = !tanks[FUEL].isEmpty() ? tanks[FUEL] : tanks[GAS]; if (t.isEmpty()) return;
        int per = t == tanks[GAS] ? 250 : t.getFluid().is(Reg3.BOOSTED.still().get()) ? 1125 : 750; per = per * (4 + room(Room.ENGINE)) / 4; int made = stage < 4 ? 6000 : 12_000; owedBurn += made / (float) per; int sip = whole(owedBurn); if (t.getFluidAmount() < sip) { owedBurn = 0; return; } owedBurn -= sip; t.drain(sip, IFluidHandler.FluidAction.EXECUTE); cell.make(made); makes = made;
    }
    @Override protected HeatBE.Status work() {
        float fast = Upgrade.speed(ups), cost = Upgrade.cost(ups) * (1 - .1f * room(Room.SWITCH)); makes = 0; burn(); HeatBE.Status s = HeatBE.Status.WORKING;
        boolean room = tanks[BRINE].getFluidAmount() < tanks[BRINE].getCapacity(); if (room && intake && cell.use(Math.round(200 * cost))) { owedBrine += 20 * stage * fast * (1 + .5f * room(Room.PUMP)); int n = whole(owedBrine); owedBrine -= n; tanks[BRINE].fill(new FluidStack(Reg.BRINE.still().get(), n), IFluidHandler.FluidAction.EXECUTE); } else if (stage < 3) s = !intake ? HeatBE.Status.PAUSED : room ? HeatBE.Status.NO_POWER : HeatBE.Status.FULL;
        if (stage < 3) return s; ItemStack bit = head.getStackInSlot(0); if (blunt()) return HeatBE.Status.NO_HEAD; if (tanks[OIL].getFluidAmount() >= tanks[OIL].getCapacity()) return HeatBE.Status.FULL; if (!cell.use(Math.round(2000 * cost))) return HeatBE.Status.NO_POWER;
        if (age % 20 == 0 && level.random.nextFloat() >= .15f * room(Room.WORKSHOP)) bit.setDamageValue(bit.getDamageValue() + 1);
        if (bored < SINK) { bored++; if (bored % 20 == 0) moved = true; return HeatBE.Status.WORKING; }
        if (field().isEmpty()) return HeatBE.Status.DRY; float flow = (stage < 4 ? 60 : 100) * fast * (1 + .1f * room(Room.DRILL)) * (wet ? 1 + .1f * Upgrade.YIELD.in(ups) : .1f), gas = flow * (stage < 4 ? .2f : .5f); owedOil += flow; owedGas += gas; int n = whole(owedOil), g = whole(owedGas); owedOil -= n; owedGas -= g;
        if ((drawn += flow / (1 + .1f * Upgrade.YIELD.in(ups))) >= 1000) { drawn -= 1000; wet = draw(); }
        tanks[OIL].fill(new FluidStack(Reg.CRUDE.still().get(), n), IFluidHandler.FluidAction.EXECUTE); tanks[GAS].fill(new FluidStack(Reg.GAS.still().get(), g), IFluidHandler.FluidAction.EXECUTE);
        pearl += Math.round(10 * fast * (1 + .25f * room(Room.CONTROL))); if (wet && pearl >= (stage < 4 ? 12_000 : 3000)) { pearl = 0; ItemStack a = new ItemStack(Reg5.ABYSSITE.get(), 1 + Upgrade.more(ups, 1, 0, level.random)); ItemHandlerHelper.insertItem(store, a, false); if (stage == 4 && level.random.nextInt(100) == 0) ItemHandlerHelper.insertItem(store, new ItemStack(Reg5.HEART.get()), false); }
        return wet ? HeatBE.Status.WORKING : HeatBE.Status.DRY;
    }
    /** hands over at its ports to whatever stands against them */
    @Override protected void hand() {
        for (var e : ports().entrySet()) for (BlockPos p : e.getValue()) { if (!level.isLoaded(p)) continue; for (Direction d : Direction.values()) {
            BlockPos to = p.relative(d); if (!level.isLoaded(to) || level.getBlockState(to).isAir() || GiantBlocks.fixed(level.getBlockState(to))) continue;
            switch (e.getKey()) {
                case OIL, GAS, BRINE -> { FluidTank t = tanks[e.getKey().ordinal()]; if (t.isEmpty()) break; IFluidHandler h = level.getCapability(Capabilities.FluidHandler.BLOCK, to, d.getOpposite()); if (h == null) break; int n = h.fill(t.getFluid().copyWithAmount(Math.min(8000, t.getFluidAmount())), IFluidHandler.FluidAction.EXECUTE); if (n > 0) t.drain(n, IFluidHandler.FluidAction.EXECUTE); }
                case POWER -> { if (!export || cell.getEnergyStored() <= POWER / 2) break; var h = level.getCapability(Capabilities.EnergyStorage.BLOCK, to, d.getOpposite()); if (h != null && h.canReceive()) cell.use(h.receiveEnergy(Math.min(80_000, cell.getEnergyStored() - POWER / 2), false)); }
                case CARGO -> { IItemHandler h = level.getCapability(Capabilities.ItemHandler.BLOCK, to, d.getOpposite()); if (h != null) for (int k = 0; k < store.getSlots(); k++) { ItemStack s = store.getStackInSlot(k); if (!s.isEmpty()) store.setStackInSlot(k, ItemHandlerHelper.insertItem(h, s.copy(), false)); } }
                default -> { }
            }
        } }
    }
    @Override public void clientTick() {
        before = angle; boolean on = getBlockState().getValue(HeatBlock.LIT) && stage >= 3; speed += ((on ? 1 : 0) - speed) * .03f; if (speed < .002f) speed = 0; angle += speed; if (angle > 72_000) { angle -= 72_000; before -= 72_000; }
        if (stage < 2) return; Rotation r = Blueprint.turn(facing()); var g = level.random;
        if (stage == 4 && speed > .3f && g.nextInt(3) == 0) { double[] f = turned(Blueprint.LEVIATHAN.flame); level.addAlwaysVisibleParticle(ParticleTypes.CAMPFIRE_SIGNAL_SMOKE, true, f[0], f[1] + 3, f[2], .02, .09, .02); }
        if (getBlockState().getValue(HeatBlock.LIT) && has(Room.SWITCH) && g.nextInt(10) == 0) { BlockPos q = new BlockPos(g.nextBoolean() ? -13 : -10, 26, 4).rotate(r).offset(worldPosition); level.addAlwaysVisibleParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, true, q.getX() + .5, q.getY() + .1, q.getZ() + .5, 0, .06, 0); }
    }

    // ---- what the outside sees
    /** a bucket or tank held against a port, then what is in that tank now */
    public void dip(ServerPlayer p, Port k, InteractionHand h) {
        if (stage < 1) return; FluidTank t = tanks[k == Port.FUEL ? FUEL : k.ordinal()]; net.neoforged.neoforge.fluids.FluidUtil.interactWithFluidHandler(p, h, sides[k == Port.FUEL ? FUEL : k.ordinal()]);
        p.displayClientMessage(Component.translatable("ironstar.port." + k.getSerializedName()).append(": ").append(Component.translatable("ironstar.tank.amount", String.format("%,d", t.getFluidAmount()), String.format("%,d", t.getCapacity()))).withColor(0xF2A33A), true);
    }
    static IFluidHandler only(FluidTank t, boolean in) { return new IFluidHandler() {
        @Override public int getTanks() { return 1; }
        @Override public FluidStack getFluidInTank(int k) { return t.getFluid(); }
        @Override public int getTankCapacity(int k) { return t.getCapacity(); }
        @Override public boolean isFluidValid(int k, FluidStack f) { return in && t.isFluidValid(f); }
        @Override public int fill(FluidStack f, FluidAction a) { return in ? t.fill(f, a) : 0; }
        @Override public FluidStack drain(FluidStack f, FluidAction a) { return in ? FluidStack.EMPTY : t.drain(f, a); }
        @Override public FluidStack drain(int n, FluidAction a) { return in ? FluidStack.EMPTY : t.drain(n, a); }
    }; }
    private final IFluidHandler[] sides = {only(tanks[0], false), only(tanks[1], false), only(tanks[2], false), only(tanks[3], true)};
    public static IFluidHandler fluids(Level l, BlockPos p, BlockState s) { PlatformBE b = at(l, p); return b == null || b.stage < 1 ? null : switch (s.getValue(GiantBlocks.PortBlock.KIND)) { case OIL -> b.sides[0]; case GAS -> b.sides[1]; case BRINE -> b.sides[2]; case FUEL -> b.sides[3]; default -> null; }; }
    public static Cell power(Level l, BlockPos p, BlockState s) { PlatformBE b = at(l, p); return b == null || s.getValue(GiantBlocks.PortBlock.KIND) != Port.POWER ? null : b.cell; }
    public static IItemHandler goods(Level l, BlockPos p, BlockState s) { PlatformBE b = at(l, p); return b == null || s.getValue(GiantBlocks.PortBlock.KIND) != Port.CARGO ? null : b.goods; }

    // ---- its window
    /** status, stage, power, switches, how far the building or the drill is, power made, oil in reach, and how much of each supply is left */
    public final ContainerData data = new ContainerData() {
        @Override public int get(int i) { return switch (i) { case 0 -> status.ordinal(); case 1 -> stage + (building ? 8 : 0) + (folding || taking ? 16 : 0); case 2 -> cell.getEnergyStored() & 0x7FFF; case 3 -> cell.getEnergyStored() >> 15; case 4 -> mode + (export ? 4 : 0); case 5 -> job >= 0 ? built() : bored * 1000 / SINK; case 6 -> makes; case 7 -> shown & 0x7FFF; case 8 -> shown >> 15; default -> left[i - 9] * 1000 / HOUR; }; }
        @Override public void set(int i, int v) { }
        @Override public int getCount() { return 9 + left.length; }
    };
    /** buckets of oil in reach, as the window last asked */
    private int shown;
    public void ask() { shown = (int) Math.min(1_000_000_000, oil()); }
    @Override public AbstractContainerMenu createMenu(int id, Inventory inv, Player p) { ask(); return new PlatformMenu(id, inv, this); }
    @Override public Plan plan() { return PLAN; }
    @Override public int fill() { return (int) (100L * tanks[stage < 3 ? BRINE : OIL].getFluidAmount() / tanks[0].getCapacity()); }

    /** for tests and the tour: as if this many ticks had been spent sinking the string */
    public void sunk() { bored = SINK; }
    /** as if this many buckets lay under it, all in its own chunk */
    public void deposit(int n) { ChunkPos c = new ChunkPos(worldPosition); field = new ArrayList<>(List.of(new Patch(c, n + Drawn.of((ServerLevel) level).taken(Deposits.OFFSHORE, c)))); wetAgain(); }
    public void wetAgain() { wet = true; }
    @Override protected void more(CompoundTag t, HolderLookup.Provider r) { t.putInt("bored", bored); ListTag l = new ListTag(); for (FluidTank k : tanks) l.add(k.writeToNBT(r, new CompoundTag())); t.put("tanks", l); }
    @Override protected void saveMore(CompoundTag t, HolderLookup.Provider r) { t.putInt("pearl", pearl); t.putFloat("drawn", drawn); t.putBoolean("wet", wet); t.putBoolean("intake", intake); }
    @Override protected void loadMore(CompoundTag t, HolderLookup.Provider r, boolean all) { bored = t.getInt("bored"); ListTag l = t.getList("tanks", Tag.TAG_COMPOUND); for (int k = 0; k < Math.min(4, l.size()); k++) tanks[k].readFromNBT(r, l.getCompound(k)); if (all) { pearl = t.getInt("pearl"); drawn = t.getFloat("drawn"); wet = t.getBoolean("wet"); intake = t.getBoolean("intake"); } }
}
