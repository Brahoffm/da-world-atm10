package com.daworld.ironstar.machine;

import com.daworld.ironstar.*;
import com.daworld.ironstar.block.EaterBlocks;
import com.daworld.ironstar.block.EaterBlocks.Deck;
import com.daworld.ironstar.block.EaterBlocks.Port;
import com.daworld.ironstar.block.GiantBlocks;
import com.daworld.ironstar.block.HeatBlock;
import com.daworld.ironstar.item.RodItem;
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
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.*;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.*;

import java.util.*;

/**
 * The Worldeater, a bucket-wheel digger for the Shattered Belt, see {@link GiantBE} for how it goes up. It makes ore by the chest from the seam below.
 * One: the anchors, which catch what drifts by. Two: the hull with a reactor for two rods. Three: the wheel, for ore. Four: the crown, for twice as much and for Coreglass.
 */
public class EaterBE extends GiantBE implements Belt.Air {
    public static final int POWER = 40_000_000, STAGES = 4, STORE = 27;
    public static final TagKey<Biome> DIGS = TagKey.create(Registries.BIOME, IronStar.rl("worldeater_digs"));
    /** rock it digs away for itself; what its sorting room can look for; what the relay leaves on board */
    public static final TagKey<Block> ROCK = TagKey.create(Registries.BLOCK, IronStar.rl("worldeater_clears"));
    public static final TagKey<Item> PICKS = TagKey.create(Registries.ITEM, IronStar.rl("worldeater_picks")), STAYS = TagKey.create(Registries.ITEM, IronStar.rl("stays_aboard"));
    private static final Plan PLAN = new Plan() {
        @Override public String id() { return "worldeater"; }
        @Override public int cells() { return 0; }
        @Override public boolean solid(int n) { return false; }
        @Override public int core() { return 0; }
        @Override public BlockPos cell(BlockPos front, Direction f, int n) { return front; }
        @Override public BlockState shell(Direction f, int n) { return Blocks.AIR.defaultBlockState(); }
        @Override public BlockState coreState(Direction f) { return Reg6.CONTROLLER.get().defaultBlockState().setValue(HeatBlock.FACING, f); }
        @Override public List<ItemStack> parts() { return List.of(); }
        @Override public int[] size() { return new int[]{69, 34, 27}; }
    };
    private boolean crush = true, send = true, weight = true, wet = true; private int makes, drift; private float dug, glass, drawn; private String want = ""; private final List<ItemStack> pending = new ArrayList<>();
    /** the reactor's two rods */
    public final ItemStackHandler rods = new ItemStackHandler(2) { @Override public boolean isItemValid(int s, ItemStack i) { return RodItem.of(i) != null; } @Override public int getSlotLimit(int s) { return 1; } @Override protected void onContentsChanged(int s) { setChanged(); } };
    /** for the picture only */
    public float angle, before, speed;
    public EaterBE(BlockPos p, BlockState s) { super(Reg6.EATER_BE.get(), p, s, Blueprint.worldeater(), STAGES, Deck.values().length, STORE, POWER); }
    public static EaterBE at(Level l, BlockPos p) { return at(l, p, EaterBE.class); }

    @Override protected String key() { return "worldeater"; }
    @Override protected Item bit() { return Reg6.TEETH.get(); }
    @Override protected Item worn() { return Reg6.USED_TEETH.get(); }
    @Override protected Item supply(int k) { return Reg6.SUPPLY.get(Deck.values()[k]).get(); }
    @Override protected Item used(int k) { return Reg6.USED.get(Deck.values()[k]).get(); }
    @Override protected String name(int k) { return Deck.values()[k].getSerializedName(); }
    @Override protected int stageOf(int k) { return Deck.values()[k].stage; }
    @Override protected Block socket() { return Reg6.SOCKET.get(); }
    @Override protected String won(int n) { return n == 1 ? "anchored" : n == STAGES ? "worldeater" : n == 99 ? "all_decks" : null; }
    @Override protected boolean clears(BlockState s, BlockPos q) { return s.is(ROCK); }
    @Override protected int depth(BlockPos q) { return depth(level, q); }
    @Override protected Component refusal(Player p) { return refuse((ServerLevel) level, worldPosition, facing(), p); }
    @Override protected void upgraded() { field = null; }
    @Override protected void rest() { makes = 0; }
    @Override protected List<ItemStackHandler> insides() { List<ItemStackHandler> l = new ArrayList<>(super.insides()); l.add(rods); return l; }
    @Override public void gone() { super.gone(); for (ItemStack s : pending) Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY() + 1, worldPosition.getZ(), s); pending.clear(); }
    public int room(Deck d) { return room(d.ordinal()); }
    public boolean has(Deck d) { return has(d.ordinal()); }

    // ---- may it stand here
    private static int depth(Level l, BlockPos ground) { BlockPos.MutableBlockPos q = ground.mutable(); int n = 0; while (n < 64 && q.move(Direction.DOWN).getY() >= l.getMinBuildHeight() && l.getBlockState(q).canBeReplaced()) n++; return n; }
    private static Component no(String k, Object... a) { return Component.translatable("ironstar.worldeater.no." + k, a); }
    /** null when all is well, else why not */
    public static Component refuse(ServerLevel l, BlockPos at, Direction f, Player p) {
        if (!l.getBiome(at).is(DIGS)) return no("belt"); if (at.getY() + 38 > l.getMaxBuildHeight()) return no("high"); Blueprint b = Blueprint.worldeater();
        for (EaterBE o : Fleet.kind(l, EaterBE.class)) if (o.begun() && !o.worldPosition.equals(at) && o.worldPosition.distSqr(at) < 128 * 128) return no("near");
        for (BlockPos g : b.legs(f)) { BlockPos q = at.offset(g); if (!l.isLoaded(q)) return no("far"); if (depth(l, q) > 24) return no("ground"); }
        BlockPos[] c = b.corners(f); if (p != null) for (BlockPos q : BlockPos.betweenClosed(at.offset(c[0]), at.offset(c[1]))) if ((q.getX() & 7) == 0 && (q.getZ() & 7) == 0 && !l.mayInteract(p, q)) return Component.translatable("ironstar.rig.protected"); return null;
    }
    /** the same, and nothing but loose rock is in the way: for whoever still looks for a place */
    public static Component unfit(ServerLevel l, BlockPos at, Direction f, Player p) {
        Component no = refuse(l, at, f, p); if (no != null) return no; Blueprint b = Blueprint.worldeater(); byte[] deep = b.measure(q -> 1, f); int n = 0;
        for (int u = 0; u < b.stages(); u++) for (Blueprint.Spot s : b.spots(u, f, deep)) if (s.at().getY() >= 0) { BlockPos q = at.offset(s.at()); if (!l.isLoaded(q)) return no("far"); BlockState now = l.getBlockState(q); if (!now.canBeReplaced() && !now.is(ROCK)) n++; } return n > 0 ? no("space", n) : null;
    }
    @Override public void placed(Player p) {
        owner(p.getScoreboardName()); Component no = unfit((ServerLevel) level, worldPosition, facing(), p); if (no != null) { tell(p, no.copy().withColor(0xFF7460)); return; }
        long n = seam(); tell(p, Component.translatable("ironstar.worldeater.fits").withColor(0x7CE08A)); tell(p, n > 0 ? Component.translatable("ironstar.worldeater.ore", String.format("%,d", n)).withColor(0xF2A33A) : Component.translatable("ironstar.worldeater.no_ore").withColor(0xFF7460));
    }
    /** the wheel needs a trench to turn in */
    @Override protected void starting(int unit) {
        if (unit != 2) return; double[] w = turned(print.mark("wheel")); Rotation r = Blueprint.turn(facing()); BlockPos m = BlockPos.containing(w[0], w[1], w[2]);
        for (int x = -10; x <= 10; x++) for (int y = -10; y <= 10; y++) if (x * x + y * y <= 100) for (int z = -2; z <= 2; z++) { BlockPos q = m.offset(new BlockPos(x, y, z).rotate(r)); if (level.isLoaded(q) && level.getBlockState(q).is(ROCK)) level.setBlock(q, Blocks.AIR.defaultBlockState(), QUIET); }
    }

    // ---- the rooms
    @Override public void act(ServerPlayer p, int k, BlockPos at) {
        switch (Deck.values()[k]) {
            case AIR -> { weight = !weight; say(p, "air", weight); } case COOLER -> { export = !export; say(p, "cooler", export); } case CRUSHER -> { crush = !crush; say(p, "crusher", crush); } case RELAY -> { send = !send; say(p, "relay", send); }
            case SORTER -> { look(1); p.displayClientMessage(Component.translatable("ironstar.room.act.sorter", wanted() == null ? Component.translatable("ironstar.worldeater.all") : wanted().getDescription()).withColor(0xF2A33A), true); }
            case TEETH -> { p.openMenu(new SimpleMenuProvider((id, inv, q) -> new BenchMenu(id, inv, at) { @Override public boolean stillValid(Player w) { return w.canInteractWithBlock(at, 4); } }, title(k)), at); return; }
            case LENS -> { long n = seam(), all = field().stream().mapToLong(Patch::was).sum(); p.displayClientMessage(Component.translatable("ironstar.room.act.lens", String.format("%,d", n), all == 0 ? 0 : n * 100 / all).withColor(0x8FD8F0), true); }
        }
        setChanged(); level.playSound(null, at, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, .8f, 1);
    }
    public static Component about(Deck d, int n) { String k = "ironstar.room.does." + d.getSerializedName(); return n == 0 ? Component.translatable("ironstar.room.empty") : switch (d) { case AIR -> Component.translatable(k + "." + n); case COOLER, LENS -> Component.translatable(k, 25 * n); case SORTER -> Component.translatable(k, 1 + 2 * n); case CRUSHER -> Component.translatable(k, 10 * n); case TEETH -> Component.translatable(k, 15 * n); case RELAY -> Component.translatable(k, n); }; }
    @Override public Component about(int k, int n) { return about(Deck.values()[k], n); }
    /** the Air Room: everyone near it breathes, and has their weight back if they like */
    @Override public boolean covers(double x, double y, double z) { if (room(Deck.AIR) == 0) return false; BlockPos[] c = print.corners(facing()); BlockPos a = worldPosition.offset(c[0]), b = worldPosition.offset(c[1]); return x > Math.min(a.getX(), b.getX()) - 3 && x < Math.max(a.getX(), b.getX()) + 4 && z > Math.min(a.getZ(), b.getZ()) - 3 && z < Math.max(a.getZ(), b.getZ()) + 4 && y > worldPosition.getY() - 12 && y < worldPosition.getY() + 40; }
    @Override public boolean weighs() { return weight && room(Deck.AIR) >= 2; }
    @Override protected void crew() { int n = room(Deck.AIR); if (n >= 3) for (Player p : aboard(12, 40)) { calmly(p, MobEffects.DIG_SPEED); if (n >= 4) calmly(p, MobEffects.DAMAGE_RESISTANCE); if (n >= 5) calmly(p, MobEffects.REGENERATION); if (n >= 6) calmly(p, MobEffects.MOVEMENT_SPEED); } }
    @Override public void onLoad() { super.onLoad(); Belt.air(level, this); }
    @Override public void setRemoved() { super.setRemoved(); Belt.noAir(level, this); }
    @Override public void clearRemoved() { super.clearRemoved(); Belt.air(level, this); }

    // ---- the seam below
    private record Patch(ChunkPos at, int was) { }
    private List<Patch> field;
    public int reach() { return 2 + Upgrade.REACH.in(ups); }
    private List<Patch> field() { if (field == null) { field = new ArrayList<>(); double[] w = turned(print.mark("wheel")); ChunkPos.rangeClosed(new ChunkPos(BlockPos.containing(w[0], w[1], w[2])), reach()).forEach(c -> { int n = Deposits.amount((ServerLevel) level, c, Deposits.BELT); if (n > 0) field.add(new Patch(c, n)); }); } return field; }
    public long seam() { long n = 0; Drawn d = Drawn.of((ServerLevel) level); for (Patch p : field()) n += Math.max(0, p.was - d.taken(Deposits.BELT, p.at)); return n; }
    private boolean draw(int n) { Drawn d = Drawn.of((ServerLevel) level); Patch best = null; int most = 0; for (Patch p : field()) { int k = p.was - d.taken(Deposits.BELT, p.at); if (k > most) { most = k; best = p; } } if (best == null) return false; d.take(Deposits.BELT, best.at, Math.min(n, most)); return true; }

    // ---- running
    /** two rods, each forty times what it gives in a Cold Reactor. It only burns them while the power is wanted */
    private void burn() {
        if (stage < 2 || cell.getEnergyStored() > (export ? POWER - 200_000 : POWER / 2)) return;
        for (int k = 0; k < 2; k++) { ItemStack r = rods.getStackInSlot(k); RodItem.Kind q = RodItem.of(r); if (q == null) continue; if (r.getDamageValue() >= r.getMaxDamage() - 1) { ItemStack u = new ItemStack(Reg4.SPENT.get()); if (ItemHandlerHelper.insertItem(store, u, true).isEmpty()) { ItemHandlerHelper.insertItem(store, u, false); rods.setStackInSlot(k, ItemStack.EMPTY); } continue; } makes += q.power * 40 * (4 + room(Deck.COOLER)) / 4; if (age % 20 == 0) r.setDamageValue(r.getDamageValue() + 1); }
        cell.make(makes);
    }
    private List<ItemStack> loot(String t) { ServerLevel l = (ServerLevel) level; ResourceKey<LootTable> k = ResourceKey.create(Registries.LOOT_TABLE, IronStar.rl("worldeater/" + t)); return l.getServer().reloadableRegistries().getLootTable(k).getRandomItems(new LootParams.Builder(l).withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(worldPosition)).create(LootContextParamSets.CHEST)); }
    /** what the Sorting Room looks for, or null for anything */
    public Item wanted() { Item i = want.isEmpty() ? null : BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse(want)).orElse(null); return i; }
    public static List<Item> picks() { return BuiltInRegistries.ITEM.getTag(PICKS).map(t -> t.stream().map(Holder::value).toList()).orElse(List.of()); }
    public void look(int by) { List<Item> l = picks(); int k = Math.floorMod(l.indexOf(wanted()) + 1 + by, l.size() + 1) - 1; want = k < 0 ? "" : BuiltInRegistries.ITEM.getKey(l.get(k)).toString(); sync(); }
    /** what kind of island the wheel digs in: each has its own ore. {@code seam} is the Belt's own rock */
    public String seamKind() { double[] w = turned(print.mark("wheel")); return seamKind(level, BlockPos.containing(w[0], worldPosition.getY(), w[2])); }
    public static String seamKind(Level l, BlockPos at) { String n = l.getBiome(at).unwrapKey().map(k -> k.location()).filter(r -> r.getNamespace().equals(IronStar.MODID) && r.getPath().startsWith("lost_")).map(ResourceLocation::getPath).orElse(null); return n == null ? "seam" : "seam_" + n; }
    /** one bucket of the wheel */
    private void scoop() {
        Item w = wanted(); int tries = w == null ? 1 : 1 + 2 * room(Deck.SORTER); List<ItemStack> up = List.of(); for (int k = 0; k < tries; k++) { up = loot(seamKind()); if (w == null || up.stream().anyMatch(s -> s.is(w))) break; }
        int mill = room(Deck.CRUSHER); float more = .1f * mill + .1f * Upgrade.YIELD.in(ups);
        for (ItemStack s : up) { if (mill > 0 && crush) s = crushed(s); float extra = s.getCount() * more; int n = s.getCount() + whole(extra) + (level.random.nextFloat() < extra - whole(extra) ? 1 : 0); if ((drawn += s.getCount()) >= 1) { wet = draw((int) drawn); drawn -= (int) drawn; } while (n > 0) { ItemStack o = s.copyWithCount(Math.min(n, s.getMaxStackSize())); n -= o.getCount(); pending.add(o); } }
    }
    private static final Map<Item, ItemStack> DUST = new HashMap<>(); private static Object dustOf;
    /** raw ore as the Powered Crusher would hand it back; everything else as it is */
    private ItemStack crushed(ItemStack s) {
        if (dustOf != level.getRecipeManager()) { DUST.clear(); dustOf = level.getRecipeManager(); } if (!s.is(net.neoforged.neoforge.common.Tags.Items.RAW_MATERIALS)) return s;
        ItemStack d = DUST.computeIfAbsent(s.getItem(), i -> { for (Making.Kind k : List.of(Making.Kind.GRINDER, Making.Kind.CRUSHER)) for (var m : Making.all(level, k)) if (m.value().in().size() == 1 && m.value().liquids().isEmpty() && m.value().in().getFirst().count() == 1 && m.value().in().getFirst().ingredient().test(new ItemStack(i))) return m.value().result().copy(); return ItemStack.EMPTY; });
        return d.isEmpty() ? s : d.copyWithCount(Math.min(d.getMaxStackSize(), d.getCount() * s.getCount()));
    }
    /** what lies on the belt goes to the store; false while some of it has no room */
    private boolean unload() { pending.replaceAll(s -> ItemHandlerHelper.insertItemStacked(store, s, false)); pending.removeIf(ItemStack::isEmpty); return pending.isEmpty(); }
    @Override protected HeatBE.Status work() {
        float fast = Upgrade.speed(ups), cost = Upgrade.cost(ups); makes = 400; cell.make(400); burn(); if (!unload()) return HeatBE.Status.FULL;                    // sun plates give the first bit of power
        if (cell.use(Math.round(200 * cost)) && (drift += Math.round(10 * fast)) >= 4000) { drift = 0; pending.addAll(loot("drift")); } if (stage < 3) return HeatBE.Status.WORKING;
        if (blunt()) return HeatBE.Status.NO_HEAD; if (field().isEmpty()) return HeatBE.Status.DRY; if (!cell.use(Math.round((stage < 4 ? 8000 : 16_000) * cost))) return HeatBE.Status.NO_POWER;
        ItemStack bit = head.getStackInSlot(0); if (age % 20 == 0 && level.random.nextFloat() >= .15f * room(Deck.TEETH)) bit.setDamageValue(bit.getDamageValue() + 1);
        dug += fast * (stage < 4 ? 1 : 2) * (wet ? 1 : .1f); for (; dug >= 20; dug -= 20) scoop();
        if (stage == 4 && wet && (glass += fast * (1 + .25f * room(Deck.LENS))) >= 600) { glass = 0; pending.add(new ItemStack(Reg6.COREGLASS.get(), 1 + Upgrade.more(ups, 1, 0, level.random))); }
        return wet ? HeatBE.Status.WORKING : HeatBE.Status.DRY;
    }
    private void relay() {
        int n = room(Deck.RELAY); if (n == 0 || !send || owner().isEmpty()) return; SimpleContainer to = RelayBox.of(level.getServer(), owner()); int gone = 0;
        for (int k = 0; k < STORE && gone < n; k++) { ItemStack s = store.getStackInSlot(k); if (s.isEmpty() || s.is(STAYS)) continue; ItemStack rest = to.addItem(s.copy()); if (rest.getCount() < s.getCount()) { store.setStackInSlot(k, rest); gone++; } }
        if (gone > 0 && age % 60 == 0) for (BlockPos q : places(STAGES + Deck.RELAY.ordinal())) if (level.getBlockState(q).is(Reg6.PLASMA.get())) { ((ServerLevel) level).sendParticles(ParticleTypes.REVERSE_PORTAL, q.getX() + .5, q.getY() + 1.2, q.getZ() + .5, 12, .2, .6, .2, .02); break; }
    }
    private Map<Port, List<BlockPos>> ports;
    public Map<Port, List<BlockPos>> ports() { if (ports == null) { ports = new EnumMap<>(Port.class); if (stage > 0) for (Blueprint.Spot s : spots(0)) if (s.state().is(Reg6.PORT.get())) ports.computeIfAbsent(s.state().getValue(EaterBlocks.PortBlock.KIND), k -> new ArrayList<>()).add(worldPosition.offset(s.at())); } return ports; }
    @Override protected List<BlockPos> doors() { ports = null; List<BlockPos> l = new ArrayList<>(); ports().values().forEach(l::addAll); return l; }
    @Override protected void hand() {
        if (age % 20 == 0) relay();
        for (var e : ports().entrySet()) for (BlockPos p : e.getValue()) { if (e.getKey() == Port.PARTS || !level.isLoaded(p)) continue; for (Direction d : Direction.values()) {
            BlockPos to = p.relative(d); if (!level.isLoaded(to) || level.getBlockState(to).isAir() || GiantBlocks.fixed(level.getBlockState(to))) continue;
            if (e.getKey() == Port.POWER) { if (!export || cell.getEnergyStored() <= POWER / 2) continue; var h = level.getCapability(Capabilities.EnergyStorage.BLOCK, to, d.getOpposite()); if (h != null && h.canReceive()) cell.use(h.receiveEnergy(Math.min(200_000, cell.getEnergyStored() - POWER / 2), false)); }
            else { IItemHandler h = level.getCapability(Capabilities.ItemHandler.BLOCK, to, d.getOpposite()); if (h != null) for (int k = 0; k < STORE; k++) { ItemStack s = store.getStackInSlot(k); if (!s.isEmpty()) store.setStackInSlot(k, ItemHandlerHelper.insertItem(h, s.copy(), false)); } }
        } }
    }
    @Override protected ItemStack takes(ItemStack s, boolean sim) { return RodItem.of(s) == null || stage < 2 ? null : ItemHandlerHelper.insertItem(rods, s, sim); }
    @Override public void clientTick() {
        before = angle; boolean on = getBlockState().getValue(HeatBlock.LIT) && stage >= 3; speed += ((on ? 1 : 0) - speed) * .03f; if (speed < .002f) speed = 0; angle += speed; if (angle > 72_000) { angle -= 72_000; before -= 72_000; }
        var g = level.random; if (stage >= 2 && getBlockState().getValue(HeatBlock.LIT) && g.nextInt(3) == 0) { double[] b = turned(print.mark("ball")); double a = g.nextDouble() * 6.283; level.addAlwaysVisibleParticle(ParticleTypes.END_ROD, true, b[0] + 5 * Math.cos(a), b[1] + g.nextGaussian() * 2, b[2] + 5 * Math.sin(a), 0, .03, 0); }
        if (speed > .3f) { double[] w = turned(print.mark("wheel")); BlockState r = Reg.STONE.get("beltrock").get().defaultBlockState(); for (int k = 0; k < 3; k++) level.addAlwaysVisibleParticle(new BlockParticleOption(ParticleTypes.BLOCK, r), true, w[0] + g.nextGaussian() * 2.5, w[1] - 7.5 + g.nextDouble(), w[2] + g.nextGaussian() * 1.5, g.nextGaussian() * .2, .35, g.nextGaussian() * .2); if (g.nextInt(2) == 0) level.addAlwaysVisibleParticle(ParticleTypes.WHITE_ASH, true, w[0] + g.nextGaussian() * 5, w[1] + g.nextGaussian() * 6, w[2] + g.nextGaussian() * 3, 0, .05, 0); }
        if (stage >= 4) for (int k = 0; k < 2; k++) { double[] j = turned(print.mark("jet" + g.nextInt(4))); level.addAlwaysVisibleParticle(ParticleTypes.PORTAL, true, j[0] + g.nextGaussian() * .5, j[1] - 1, j[2] + g.nextGaussian() * .5, 0, -.6, 0); }
    }

    // ---- what the outside sees
    public static Cell power(Level l, BlockPos p, BlockState s) { EaterBE b = at(l, p); return b == null || s.getValue(EaterBlocks.PortBlock.KIND) != Port.POWER ? null : b.cell; }
    public static IItemHandler goods(Level l, BlockPos p, BlockState s) { EaterBE b = at(l, p); return b == null || s.getValue(EaterBlocks.PortBlock.KIND) == Port.POWER ? null : b.goods; }
    /** status, stage, power, switches, how far the building is, power made, ore in reach, and how much of each supply is left */
    public final ContainerData data = new ContainerData() {
        @Override public int get(int i) { return switch (i) { case 0 -> status.ordinal(); case 1 -> stage + (building ? 8 : 0) + (folding || taking ? 16 : 0); case 2 -> cell.getEnergyStored() & 0x7FFF; case 3 -> cell.getEnergyStored() >> 15; case 4 -> mode + (export ? 4 : 0) + (crush ? 8 : 0) + (send ? 16 : 0) + (weight ? 32 : 0); case 5 -> built(); case 6 -> makes & 0x7FFF; case 7 -> makes >> 15; case 8 -> shown & 0x7FFF; case 9 -> shown >> 15; default -> left[i - 10] * 1000 / HOUR; }; }
        @Override public void set(int i, int v) { }
        @Override public int getCount() { return 10 + left.length; }
    };
    private int shown;
    public void ask() { shown = (int) Math.min(1_000_000_000, seam()); }
    @Override public AbstractContainerMenu createMenu(int id, Inventory inv, Player p) { ask(); return new EaterMenu(id, inv, this); }
    @Override public Plan plan() { return PLAN; }
    @Override public int fill() { int n = 0; for (int k = 0; k < STORE; k++) if (!store.getStackInSlot(k).isEmpty()) n++; return 100 * n / STORE; }
    /** for tests and the tour: as if this much lay under it, all in its own chunk */
    public void deposit(int n) { ChunkPos c = new ChunkPos(worldPosition); field = new ArrayList<>(List.of(new Patch(c, n + Drawn.of((ServerLevel) level).taken(Deposits.BELT, c)))); wet = true; }
    public void crush(boolean b) { crush = b; }
    @Override protected void more(CompoundTag t, HolderLookup.Provider r) { t.putString("want", want); }
    @Override protected void saveMore(CompoundTag t, HolderLookup.Provider r) { t.put("rods", rods.serializeNBT(r)); t.putBoolean("crush", crush); t.putBoolean("send", send); t.putBoolean("weight", weight); t.putBoolean("wet", wet); t.putFloat("glass", glass); t.putInt("drift", drift); ListTag l = new ListTag(); for (ItemStack s : pending) if (!s.isEmpty()) l.add(s.save(r)); t.put("pending", l); }
    @Override protected void loadMore(CompoundTag t, HolderLookup.Provider r, boolean all) { want = t.getString("want"); if (!all) return; rods.deserializeNBT(r, t.getCompound("rods")); crush = t.getBoolean("crush"); send = t.getBoolean("send"); weight = t.getBoolean("weight"); wet = t.getBoolean("wet"); glass = t.getFloat("glass"); drift = t.getInt("drift"); pending.clear(); for (Tag q : t.getList("pending", Tag.TAG_COMPOUND)) ItemStack.parse(r, q).ifPresent(pending::add); }
}
