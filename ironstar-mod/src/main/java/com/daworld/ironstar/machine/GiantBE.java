package com.daworld.ironstar.machine;

import com.daworld.ironstar.Reg;
import com.daworld.ironstar.Reg3;
import com.daworld.ironstar.Reg4;
import com.daworld.ironstar.Reg5;
import com.daworld.ironstar.IronStar;
import com.daworld.ironstar.block.GiantBlocks;
import com.daworld.ironstar.block.HeatBlock;
import com.daworld.ironstar.world.Fleet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

import java.util.*;

/**
 * What the giants have in common. The controller takes in the parts of the next stage, then puts that stage up block by block on its own; it mends what is lost and takes everything down again when asked.
 * Add-ons are rooms that can be built and taken off one by one. The machine works without any of them. Each takes a circuit, which stays for good, and a supply that runs for an hour.
 * Units count the stages first, then the add-ons.
 */
public abstract class GiantBE extends BlockEntity implements MenuProvider, Big {
    public static final int HOUR = 72_000;
    protected static final int QUIET = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;
    public final Blueprint print; public final int stages, addons, units;
    protected int stage, cursor, repair, skipped, mode; protected boolean building, folding, taking, off, export, moved; protected final int[][] given;
    /** the rooms that stand, a bit for each; the unit whose parts it wants, or -1 for the next stage; and what is going up or down now */
    protected int rooms, pick = -1, job = -1; private Set<BlockPos> hidden;
    protected byte[] deep = new byte[0]; private String owner = ""; private UUID folder; protected HeatBE.Status status = HeatBE.Status.NO_PARTS; private Blueprint.Spot[][] spots; protected long age;
    public final Cell cell; public final ItemStackHandler head, store, ups, circuits, supplies, cata; private int fizz; private ItemStack active = ItemStack.EMPTY; private final List<ItemStack> found = new ArrayList<>(); protected int[] left;

    protected GiantBE(BlockEntityType<?> t, BlockPos p, BlockState s, Blueprint print, int stages, int addons, int room, int power) {
        super(t, p, s); this.print = print; this.stages = stages; this.addons = addons; units = stages + addons; given = new int[units][0]; left = new int[addons]; cell = new Cell(power, 1_000_000, 0, this::setChanged);
        head = new ItemStackHandler(1) { @Override public boolean isItemValid(int k, ItemStack i) { return i.is(bit()); } @Override protected void onContentsChanged(int k) { setChanged(); } };
        store = new ItemStackHandler(room) { @Override protected void onContentsChanged(int k) { setChanged(); } };
        cata = new ItemStackHandler(1) { @Override public boolean isItemValid(int k, ItemStack i) { return Catalyst.of(i) != null; } @Override protected void onContentsChanged(int k) { setChanged(); } };
        ups = new ItemStackHandler(4) {
            @Override public boolean isItemValid(int k, ItemStack i) { return i.getItem() instanceof Upgrade.Card c && c.kind != Upgrade.HEAT && c.kind != Upgrade.OVERCLOCK; }
            @Override public int getSlotLimit(int k) { return 1; }
            @Override protected void onContentsChanged(int k) { upgraded(); setChanged(); }
        };
        circuits = new ItemStackHandler(addons) { @Override public boolean isItemValid(int k, ItemStack i) { return tier(i) > 0; } @Override public int getSlotLimit(int k) { return 1; } @Override protected void onContentsChanged(int k) { setChanged(); if (level != null && !level.isClientSide) lamps(); } };
        supplies = new ItemStackHandler(addons) { @Override public boolean isItemValid(int k, ItemStack i) { return i.is(supply(k)); } @Override public int getSlotLimit(int k) { return 16; } @Override protected void onContentsChanged(int k) { setChanged(); } };
    }

    // ---- what each giant says about itself
    /** the word in its text keys */
    protected abstract String key();
    /** what it digs with, and what is left of that when it is done */
    protected abstract Item bit();
    protected abstract Item worn();
    protected abstract Item supply(int room);
    protected abstract Item used(int room);
    /** the word for a room in the text keys, the stage it needs, and the room it stands on or -1 */
    protected abstract String name(int room);
    protected abstract int stageOf(int room);
    protected int under(int room) { return -1; }
    /** null when it may stand here */
    protected abstract Component refusal(Player p);
    /** how far down it is to the ground at this place, for whatever stands on it */
    protected abstract int depth(BlockPos q);
    /** natural rock that it digs away for itself */
    protected boolean clears(BlockState s, BlockPos q) { return false; }
    /** what a piece leaves behind */
    protected BlockState gap(BlockPos q) { return Blocks.AIR.defaultBlockState(); }
    /** the block of a room's console */
    protected abstract Block socket();
    /** its places for pipes and hoppers */
    protected abstract List<BlockPos> doors();
    /** which advancement goes with this many stages; "all" is for all rooms */
    protected abstract String won(int stages);
    protected abstract HeatBE.Status work();
    /** every fourth tick: hands over at its ports. Once a second: looks after who is on board */
    protected abstract void hand();
    protected void crew() { }
    /** its size changed, its chips changed, it does not run this tick, it goes up now, a unit came down */
    protected void grown() { }
    protected void upgraded() { }
    protected void rest() { }
    protected void starting(int unit) { }
    protected void lowered() { }
    protected void more(CompoundTag t, HolderLookup.Provider r) { }
    protected void saveMore(CompoundTag t, HolderLookup.Provider r) { }
    protected void loadMore(CompoundTag t, HolderLookup.Provider r, boolean all) { }

    // ---- the rooms
    /** the four circuits, simplest first; 0 for anything else */
    public static int tier(ItemStack s) { return s.is(Reg.BOARD.get()) ? 1 : s.is(Reg3.CIRCUIT.get()) ? 2 : s.is(Reg4.PROCESSOR.get()) ? 3 : s.is(Reg5.CIRCUIT.get()) || s.is(com.daworld.ironstar.Reg6.CIRCUIT.get()) || s.is(com.daworld.ironstar.Reg7.CIRCUIT.get()) ? 4 : 0; }
    public boolean has(int room) { return room >= 0 && (rooms & 1 << room) != 0; }
    public Component title(int room) { return Component.translatable("ironstar.room." + name(room)); }
    /** what this room still needs before it can go up; null when nothing is missing */
    public Component lacks(int room) { return stage < stageOf(room) ? Component.translatable("ironstar." + key() + ".stage." + stageOf(room)) : under(room) >= 0 && !has(under(room)) ? title(under(room)) : null; }
    /** the room whose parts it wants; -1 for the next stage */
    public int chosen() { return pick < stages ? -1 : pick - stages; }
    public void pick(int room) { if (building || folding || taking || has(room)) return; pick = room < 0 ? -1 : stages + room; sync(); }
    public int left(int room) { return left[room]; }
    public void left(int room, int ticks) { left[room] = ticks; }
    /** once a tick while it runs. With no room for the used one the last moment lasts until there is */
    private void spend() {
        for (int k = 0; k < addons; k++) { if (!has(k) || tier(circuits.getStackInSlot(k)) == 0) continue;
            if (left[k] == 1) { if (!ItemHandlerHelper.insertItem(store, new ItemStack(used(k)), true).isEmpty()) continue; ItemHandlerHelper.insertItem(store, new ItemStack(used(k)), false); left[k] = 0; }
            if (left[k] == 0) { if (supplies.getStackInSlot(k).isEmpty()) continue; supplies.extractItem(k, 1, false); left[k] = HOUR; } if (age % 2 == 0 || !circuits.getStackInSlot(k).is(com.daworld.ironstar.Reg7.CIRCUIT.get())) left[k]--; }
    }
    // ---- the catalyst: one is used up in ten minutes of real work, and finds things on the way
    /** whether it is at the thing it is for, and not just catching its breath */
    protected boolean digging() { return status == HeatBE.Status.WORKING && stage >= 3; }
    private void react() {
        found.replaceAll(s -> ItemHandlerHelper.insertItemStacked(store, s, false)); found.removeIf(ItemStack::isEmpty); if (!found.isEmpty()) return;                      // no room for what it found: nothing is wasted meanwhile
        if (fizz <= 0) { ItemStack next = cata.extractItem(0, 1, false); if (!next.isEmpty()) fizz = Catalyst.LASTS; if (!next.isEmpty() || !active.isEmpty()) { active = next; moved = true; } if (next.isEmpty()) return; }
        if (--fizz % (Catalyst.LASTS / Catalyst.ROLLS) == 0) { Catalyst c = Catalyst.of(active); if (c != null) for (Catalyst.Find f : c.in(key())) { float n = f.each() / Catalyst.ROLLS; int k = whole(n) + (level.random.nextFloat() < n - whole(n) ? 1 : 0); if (k > 0) found.add(new ItemStack(f.item(), k)); } }
    }
    /** the one that is working now, and how much of it is left in thousandths */
    public ItemStack active() { return active; }
    public net.minecraft.world.inventory.DataSlot burning() { return level == null || level.isClientSide ? net.minecraft.world.inventory.DataSlot.standalone() : new net.minecraft.world.inventory.DataSlot() { @Override public int get() { return (fizz * 1000 + Catalyst.LASTS - 1) / Catalyst.LASTS; } @Override public void set(int v) { } }; }
    /** how well a room works: its circuit gives 1 to 4, and a supply that is running two more */
    public int room(int room) { int n = !has(room) ? 0 : tier(circuits.getStackInSlot(room)); return n == 0 ? 0 : left[room] > 0 ? n + 2 : n; }
    public void supply(ServerPlayer p, int room, ItemStack s) { ItemStack rest = supplies.insertItem(room, s.copy(), false); if (rest.getCount() < s.getCount()) level.playSound(null, p.blockPosition(), SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 1, .8f); if (!p.hasInfiniteMaterials()) s.setCount(rest.getCount()); tell(p, room); }
    /** a right-click on a room's console */
    public abstract void act(ServerPlayer p, int room, BlockPos at);
    protected static void say(ServerPlayer p, String room, boolean on) { p.displayClientMessage(Component.translatable("ironstar.room.act." + room + (on ? ".on" : ".off")).withColor(on ? 0x7CE08A : 0xF2A33A), true); }
    /** what a room does at this level */
    public abstract Component about(int room, int n);
    public void tell(ServerPlayer p, int room) { p.displayClientMessage(title(room).copy().append(": ").append(about(room, room(room))).withColor(room(room) > 0 ? 0x7CE08A : 0xF2A33A), true); }
    /** the circuit in this hand goes in and the old one comes out; without a hand it only comes out */
    public void swap(ServerPlayer p, int room, InteractionHand h) {
        ItemStack old = circuits.getStackInSlot(room); if (h == null && old.isEmpty()) { tell(p, room); return; } ItemStack in = ItemStack.EMPTY; if (h != null) { if (ItemStack.isSameItem(old, p.getItemInHand(h))) { tell(p, room); return; } in = p.hasInfiniteMaterials() ? p.getItemInHand(h).copyWithCount(1) : p.getItemInHand(h).split(1); }
        circuits.setStackInSlot(room, in); if (!old.isEmpty()) ItemHandlerHelper.giveItemToPlayer(p, old); level.playSound(null, p.blockPosition(), in.isEmpty() ? SoundEvents.ITEM_FRAME_REMOVE_ITEM : SoundEvents.COPPER_BULB_TURN_ON, SoundSource.BLOCKS, 1, 1.2f); tell(p, room);
    }
    /** the consoles show which circuit they hold */
    protected void lamps() { for (int r = 0; r < addons; r++) if (has(r)) for (Blueprint.Spot s : spots(stages + r)) if (s.state().is(socket())) { BlockPos q = worldPosition.offset(s.at()); if (!level.isLoaded(q)) continue; BlockState b = level.getBlockState(q); int k = tier(circuits.getStackInSlot(r)); if (b.is(socket()) && b.getValue(GiantBlocks.Console.LEVEL) != k) level.setBlock(q, b.setValue(GiantBlocks.Console.LEVEL, k), QUIET); } }
    /** everybody inside its corners */
    protected List<Player> aboard(int down, int up) { BlockPos[] c = print.corners(facing()); AABB on = AABB.encapsulatingFullBlocks(worldPosition.offset(c[0]).below(down), worldPosition.offset(c[1]).above(up)); return level.getEntitiesOfClass(Player.class, on, p -> !p.isSpectator()); }
    protected static void calmly(Player p, Holder<net.minecraft.world.effect.MobEffect> e) { if (!p.hasEffect(e) || p.getEffect(e).endsWithin(60)) p.addEffect(new net.minecraft.world.effect.MobEffectInstance(e, 130, 0, true, false, true)); }

    // ---- how far it is
    public Direction facing() { return getBlockState().getValue(HeatBlock.FACING); }
    public int stage() { return stage; }
    public boolean building() { return building; }
    public boolean folding() { return folding; }
    /** one room is coming off */
    public boolean taking() { return taking; }
    public boolean begun() { return stage > 0 || building || folding; }
    public boolean gathering() { return !building && !folding && !taking && target() >= 0; }
    /** what it takes parts for: a stage, a room, or -1 when there is nothing left to build */
    private int target() { return pick >= stages ? pick : stage < stages ? stage : -1; }
    /** the giant a block belongs to */
    public static <T extends GiantBE> T at(Level l, BlockPos p, Class<T> c) { for (T b : Fleet.kind(l, c)) if (b.begun() && b.near(p)) return b; return null; }
    protected boolean near(BlockPos p) { BlockPos[] c = print.corners(facing()); BlockPos a = worldPosition.offset(c[0]), b = worldPosition.offset(c[1]); return p.getX() >= Math.min(a.getX(), b.getX()) && p.getX() <= Math.max(a.getX(), b.getX()) && p.getZ() >= Math.min(a.getZ(), b.getZ()) && p.getZ() <= Math.max(a.getZ(), b.getZ()) && Math.abs(p.getY() - worldPosition.getY()) < 130; }
    protected Blueprint.Spot[] spots(int n) { if (spots == null) spots = new Blueprint.Spot[units][]; if (spots[n] == null) spots[n] = print.spots(n, facing(), deep); return spots[n]; }
    /** what is in the way above the ground, from this unit up to that one */
    private List<BlockPos> blocked(int from, int to) { List<BlockPos> out = new ArrayList<>(); for (int n = from; n <= to; n++) for (Blueprint.Spot s : spots(n)) if (s.at().getY() >= 0) { BlockPos q = worldPosition.offset(s.at()); BlockState b = level.getBlockState(q); if (!b.canBeReplaced() && !GiantBlocks.fixed(b) && !clears(b, q)) out.add(q); } return out; }
    protected static void tell(Player p, Component c) { p.displayClientMessage(c, false); }

    // ---- the parts of the next stage
    public List<ItemStack> needs() { return target() < 0 ? List.of() : print.parts(target()); }
    public int given(int k) { int u = target(); return u >= 0 && k < given[u].length ? given[u][k] : 0; }
    /** how many of these it still wants */
    public int wants(ItemStack s) { if (!gathering() || s.isEmpty() || chosen() >= 0 && lacks(chosen()) != null) return 0; List<ItemStack> need = needs(); for (int k = 0; k < need.size(); k++) if (s.is(need.get(k).getItem())) return need.get(k).getCount() - given(k); return 0; }
    protected void give(ItemStack s, int n) { List<ItemStack> need = needs(); int u = target(); if (given[u].length != need.size()) given[u] = Arrays.copyOf(given[u], need.size()); for (int k = 0; k < need.size(); k++) if (s.is(need.get(k).getItem())) given[u][k] += n; moved = true; setChanged(); }
    private boolean complete() { List<ItemStack> need = needs(); if (need.isEmpty()) return false; for (int k = 0; k < need.size(); k++) if (given(k) < need.get(k).getCount()) return false; return true; }
    /** the button in its window: hands over what the player carries, and starts as soon as it is all there */
    public boolean load(ServerPlayer p) {
        if (!gathering()) return false; if (stage == 0) { Component no = refusal(p); if (no != null) { tell(p, no.copy().withColor(0xFF7460)); return false; } survey(); }
        int r = chosen(); if (r >= 0 && lacks(r) != null) { tell(p, Component.translatable("ironstar.room.needs", title(r), lacks(r)).withColor(0xFF7460)); return false; }
        if (stage == 0 || r >= 0) { List<BlockPos> bad = stage == 0 ? blocked(0, units - 1) : blocked(pick, pick); if (!bad.isEmpty()) { tell(p, Component.translatable("ironstar.rig.blocked", bad.size()).withColor(0xFF7460)); for (BlockPos q : bad.subList(0, Math.min(200, bad.size()))) ((ServerLevel) level).sendParticles(p, ParticleTypes.FLAME, true, q.getX() + .5, q.getY() + .5, q.getZ() + .5, 4, .25, .25, .25, .005); return false; } }
        for (ItemStack need : needs()) {
            if (p.hasInfiniteMaterials()) { give(need, wants(need)); continue; }
            for (int k = 0; k < p.getInventory().getContainerSize(); k++) { ItemStack h = p.getInventory().getItem(k); if (!h.is(need.getItem())) continue; int n = Math.min(h.getCount(), wants(h)); if (n > 0) { give(h, n); h.shrink(n); } }
        }
        if (owner.isEmpty()) owner = p.getScoreboardName(); start(); sync(); return true;
    }
    private void survey() { deep = print.measure(q -> depth(worldPosition.offset(q)), facing()); spots = null; setChanged(); }
    protected void start() { if (!complete()) return; if (stage == 0 && deep.length == 0) { if (refusal(null) != null) return; survey(); } if (pick >= stages && !blocked(pick, pick).isEmpty()) return; job = target(); hidden = null; building = true; cursor = 0; skipped = 0; starting(job); level.playSound(null, worldPosition, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 1.5f, .6f); moved = true; setChanged(); }

    // ---- putting it up, keeping it whole, taking it down
    /** @param over a room: it takes the place of the railing that stood there */
    private boolean put(Blueprint.Spot s, boolean over) {
        BlockPos q = worldPosition.offset(s.at()); BlockState now = level.getBlockState(q); if (now.is(s.state().getBlock()) && GiantBlocks.fixed(now)) return false; if (!now.canBeReplaced() && !(over && GiantBlocks.fixed(now)) && !clears(now, q)) { skipped++; return false; }
        BlockState b = s.state(); if (b.hasProperty(BlockStateProperties.WATERLOGGED)) b = b.setValue(BlockStateProperties.WATERLOGGED, now.getFluidState().getType() == Fluids.WATER); level.setBlock(q, b, QUIET); return true;
    }
    /** nobody gets walled in */
    private void lift(BlockPos q) { for (Entity e : level.getEntitiesOfClass(Entity.class, new AABB(q).inflate(0, .1, 0), e -> e instanceof Player || e instanceof Boat)) { if (e.isSpectator() || e.isPassenger()) continue; double y = q.getY() + 1.01; if (level.getBlockState(q.above()).canBeReplaced() && e.getY() < y) e.teleportTo(e.getX(), y, e.getZ()); } }
    private void raise() {
        Blueprint.Spot[] all = spots(job); int r = job - stages; if (r >= 0 && age % Math.max(1, 120 / all.length) != 0) return; int pace = r >= 0 ? Math.max(1, all.length / 160) : Math.max(3, all.length / 700); ServerLevel l = (ServerLevel) level;
        for (int done = 0; done < pace && cursor < all.length; cursor++) {
            BlockPos q = worldPosition.offset(all[cursor].at()); if (!level.isLoaded(q)) return; if (r < 0 && hidden().contains(q) || !put(all[cursor], r >= 0)) continue; lift(q);
            if (done++ == 0) { l.sendParticles(level.getFluidState(q.above()).isEmpty() ? ParticleTypes.CLOUD : ParticleTypes.BUBBLE, q.getX() + .5, q.getY() + .8, q.getZ() + .5, 5, .5, .3, .5, .02); if (age % 8 == 0) level.playSound(null, q, job < 1 ? SoundEvents.COPPER_PLACE : SoundEvents.NETHERITE_BLOCK_PLACE, SoundSource.BLOCKS, 1.2f, .6f + level.random.nextFloat() * .4f); }
        }
        if (cursor < all.length) return; building = false; given[job] = new int[0]; if (r >= 0) { added(r, l); return; } job = -1; stage++; cursor = 0; repair = 0; grown(); upgraded(); wake(); lamps(); level.playSound(null, worldPosition.above(stage * 8), SoundEvents.TRIDENT_THUNDER.value(), SoundSource.BLOCKS, 2, .8f); sync();
        for (ServerPlayer p : witnesses(l)) { tell(p, Component.translatable("ironstar." + key() + ".up." + stage).withColor(0x7CE08A)); award(p, won(stage)); }
    }
    private List<ServerPlayer> witnesses(ServerLevel l) { return l.getPlayers(p -> p.distanceToSqr(worldPosition.getCenter()) < 96 * 96); }
    protected static void award(ServerPlayer p, String id) { var a = id == null ? null : p.server.getAdvancements().get(IronStar.rl(id)); if (a != null) p.getAdvancements().award(a, "opened"); }
    private void added(int r, ServerLevel l) {
        rooms |= 1 << r; job = pick = -1; cursor = 0; hidden = null; lamps(); level.playSound(null, worldPosition.offset(spots(stages + r)[0].at()), SoundEvents.BEACON_POWER_SELECT, SoundSource.BLOCKS, 1.5f, 1); sync();
        for (ServerPlayer p : witnesses(l)) { tell(p, Component.translatable("ironstar.room.up", title(r)).withColor(0x7CE08A)); if (rooms == (1 << addons) - 1) award(p, won(99)); }
    }
    /** the places its rooms take up: nothing of the machine itself belongs there while they stand */
    private Set<BlockPos> hidden() { if (hidden == null) { hidden = new HashSet<>(); for (int r = 0; r < addons; r++) if (has(r)) for (Blueprint.Spot s : spots(stages + r)) hidden.add(worldPosition.offset(s.at())); } return hidden; }
    private void mend() { int all = 0; for (int n = 0; n < units; n++) if (stands(n)) all += spots(n).length; if (all == 0) return; for (int k = 0; k < 40; k++) { int i = repair = (repair + 1) % all; for (int n = 0; n < units; n++) { if (!stands(n)) continue; if (i < spots(n).length) { BlockPos q = worldPosition.offset(spots(n)[i].at()); if (level.isLoaded(q) && !(n < stages && hidden().contains(q))) put(spots(n)[i], n >= stages); break; } i -= spots(n).length; } } }
    private boolean stands(int unit) { return unit < stages ? unit < stage : has(unit - stages); }
    private void clear(Blueprint.Spot s) { BlockPos q = worldPosition.offset(s.at()); if (GiantBlocks.fixed(level.getBlockState(q))) level.setBlock(q, gap(q), QUIET); }
    @Override public void fold(ServerPlayer p) { if (folding || !begun()) return; folder = p.getUUID(); refund(p); folding = true; taking = false; moved = true; setChanged(); }
    /** a torch on a room takes off that room alone; anywhere else it is the whole machine */
    @Override public void fold(ServerPlayer p, BlockPos at) {
        int r = -1; BlockPos in = at.subtract(worldPosition); for (int k = 0; k < addons; k++) if (has(k)) for (Blueprint.Spot s : spots(stages + k)) if (s.at().equals(in)) { r = k; break; }
        if (r < 0) { fold(p); return; } if (building || folding || taking) { tell(p, Component.translatable("ironstar.room.busy").withColor(0xFF7460)); return; }
        for (int k = 0; k < addons; k++) if (has(k) && under(k) == r) { tell(p, Component.translatable("ironstar.room.top", title(k)).withColor(0xFF7460)); return; }
        folder = p.getUUID(); taking = true; job = stages + r; cursor = spots(job).length; moved = true; setChanged();
    }
    private void refund(ServerPlayer p) { for (int u = 0; u < units; u++) if (!(building && u == job)) { List<ItemStack> need = print.parts(u); for (int k = 0; k < given[u].length; k++) if (given[u][k] > 0) hand(p, need.get(k).copyWithCount(given[u][k])); given[u] = new int[0]; } }
    /** the unit that comes off next: a room that carries no other, then the last stage */
    private int top() { for (int r = addons - 1; r >= 0; r--) { boolean free = has(r); for (int k = 0; k < addons; k++) free &= !(has(k) && under(k) == r); if (free) return stages + r; } return stage - 1; }
    protected void hand(ServerPlayer p, ItemStack s) { for (int n = s.getCount(), m = s.getMaxStackSize(); n > 0; n -= m) { ItemStack i = s.copyWithCount(Math.min(m, n)); if (p != null && p.level() == level && p.distanceToSqr(worldPosition.getCenter()) < 128 * 128) ItemHandlerHelper.giveItemToPlayer(p, i); else Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY() + 1, worldPosition.getZ(), i); } }
    /** from the top down, first the rooms, then one stage after the other; every part comes back */
    private void lower() {
        if (job < 0) { job = top(); if (job >= 0) cursor = spots(job).length; } int n = job; if (n < 0) { folding = false; pick = -1; deep = new byte[0]; spots = null; grown(); wake(); sync(); return; }
        Blueprint.Spot[] all = spots(n); int pace = Math.max(n < stages ? 12 : 2, all.length / 160); for (int k = 0; k < pace && cursor > 0; k++) { BlockPos q = worldPosition.offset(all[cursor - 1].at()); if (!level.isLoaded(q)) return; clear(all[--cursor]); }
        if (age % 5 == 0) level.playSound(null, worldPosition, SoundEvents.COPPER_BREAK, SoundSource.BLOCKS, 1.5f, .6f); if (cursor > 0) return;
        ServerPlayer p = folder == null ? null : level.getServer().getPlayerList().getPlayer(folder); if (building) building = false; else if (n < stages) stage--; else rooms &= ~(1 << n - stages); given[n] = new int[0]; hidden = null; job = -1; for (ItemStack s : print.parts(n)) hand(p, s);
        if (taking) { taking = false; Set<BlockPos> was = new HashSet<>(); for (Blueprint.Spot s : all) was.add(s.at()); for (int k = 0; k < stage; k++) for (Blueprint.Spot s : spots(k)) if (was.contains(s.at())) put(s, false); }
        for (int r = 0; r < addons; r++) if (!has(r)) { for (ItemStackHandler h : List.of(circuits, supplies)) if (!h.getStackInSlot(r).isEmpty()) { hand(p, h.getStackInSlot(r).copy()); h.setStackInSlot(r, ItemStack.EMPTY); } if (left[r] > 0) hand(p, new ItemStack(used(r))); left[r] = 0; }
        lowered(); grown(); upgraded(); moved = true; setChanged();
    }
    /** what else falls out when the controller is gone */
    protected List<ItemStackHandler> insides() { return List.of(head, store, ups, circuits, supplies, cata); }
    /** the controller itself is gone, by a command or in creative: the rest goes too */
    public void gone() {
        if (begun()) for (int n = units - 1; n >= 0; n--) if (deep.length > 0) for (Blueprint.Spot s : spots(n)) if (level.isLoaded(worldPosition.offset(s.at()))) clear(s);
        for (ItemStack s : found) Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY() + 1, worldPosition.getZ(), s); found.clear();
        refund(null); for (ItemStackHandler h : insides()) for (int k = 0; k < h.getSlots(); k++) { Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY() + 1, worldPosition.getZ(), h.getStackInSlot(k)); h.setStackInSlot(k, ItemStack.EMPTY); }
    }

    // ---- running
    protected void wake() { level.invalidateCapabilities(worldPosition); for (BlockPos p : doors()) level.invalidateCapabilities(p); }
    protected static int whole(float f) { return (int) f; }
    /** a bit that is done goes to the store as a used one, once there is room */
    protected boolean blunt() { ItemStack b = head.getStackInSlot(0); if (b.isEmpty()) return true; if (b.getDamageValue() < b.getMaxDamage() - 1) return false; ItemStack u = new ItemStack(worn()); if (!ItemHandlerHelper.insertItem(store, u, true).isEmpty()) return true; ItemHandlerHelper.insertItem(store, u, false); head.setStackInSlot(0, ItemStack.EMPTY); level.playSound(null, worldPosition, SoundEvents.GRINDSTONE_USE, SoundSource.BLOCKS, 1, .5f); return true; }
    public void serverTick() {
        long t = ++age;
        boolean busy = folding || building && job < stages; if (folding || taking) lower(); else if (building) raise();                 // it keeps working while a room goes up or comes off
        if (busy) status = HeatBE.Status.RAISING; else if (stage == 0) status = HeatBE.Status.NO_PARTS;
        else { boolean halt = Big.halted(this, level.hasNeighborSignal(worldPosition)); status = halt ? HeatBE.Status.PAUSED : work(); if (halt) rest(); else { spend(); if (digging()) react(); } if (t % 4 == 0) hand(); if (t % 10 == 0 && !building && !taking) mend(); if (t % 20 == 0) crew(); if (t % 40 == 0 && Upgrade.SILENT.in(ups) > 0) Upgrade.calm((ServerLevel) level, worldPosition); setChanged(); }
        boolean on = status == HeatBE.Status.WORKING; if (getBlockState().getValue(HeatBlock.LIT) != on) level.setBlock(worldPosition, getBlockState().setValue(HeatBlock.LIT, on), Block.UPDATE_CLIENTS); if (t % 10 == 0 && moved) sync();
    }
    public abstract void clientTick();
    /** the controller has just been put down */
    public abstract void placed(Player p);
    /** a point of the blueprint in the world */
    public double[] turned(double[] p) { double x = p[0], z = p[2]; double[] q = switch (facing()) { case EAST -> new double[]{-z, x}; case SOUTH -> new double[]{-x, -z}; case WEST -> new double[]{z, -x}; default -> new double[]{x, z}; }; return new double[]{worldPosition.getX() + .5 + q[0], worldPosition.getY() + p[1], worldPosition.getZ() + .5 + q[1]}; }

    // ---- what hoppers see: slot 0 takes parts, bits and supplies, the rest is what it brought up
    /** something else this giant takes; null when it is nothing of its own */
    protected ItemStack takes(ItemStack s, boolean sim) { return null; }
    public final IItemHandler goods = new IItemHandler() {
        @Override public int getSlots() { return 1 + store.getSlots(); }
        @Override public ItemStack getStackInSlot(int k) { return k == 0 ? ItemStack.EMPTY : store.getStackInSlot(k - 1); }
        @Override public ItemStack insertItem(int k, ItemStack s, boolean sim) {
            if (k != 0 || s.isEmpty()) return s; if (s.is(bit())) return head.insertItem(0, s, sim); for (int r = 0; r < addons; r++) if (s.is(supply(r))) return !has(r) ? s : supplies.insertItem(r, s, sim); ItemStack own = takes(s, sim); if (own != null) return own;
            int n = Math.min(s.getCount(), wants(s)); if (n <= 0) return cata.insertItem(0, s, sim); if (!sim) { give(s, n); start(); } return s.copyWithCount(s.getCount() - n);
        }
        @Override public ItemStack extractItem(int k, int n, boolean sim) { return k == 0 ? ItemStack.EMPTY : store.extractItem(k - 1, n, sim); }
        @Override public int getSlotLimit(int k) { return 64; }
        @Override public boolean isItemValid(int k, ItemStack s) { if (k != 0) return false; for (int r = 0; r < addons; r++) if (s.is(supply(r))) return true; return s.is(bit()) || wants(s) > 0 || takes(s, true) != null || Catalyst.of(s) != null; }
    };

    // ---- its window, and the Control Room
    public void export(boolean b) { export = b; setChanged(); }
    public boolean export() { return export; }
    @Override public Component getDisplayName() { return title(); }
    /** from the controller, the ports, and every terminal on board */
    public boolean near(Player p) { return level != null && level.getBlockEntity(worldPosition) == this && near(p.blockPosition()) || p.canInteractWithBlock(worldPosition, 9); }
    @Override public BlockPos at() { return worldPosition; }
    @Override public HeatBE.Status status() { return status; }
    @Override public Cell power() { return cell; }
    @Override public boolean off() { return off; }
    @Override public void off(boolean b) { off = b; setChanged(); }
    @Override public int mode() { return mode; }
    @Override public void mode(int m) { mode = Math.floorMod(m, 3); setChanged(); }
    @Override public String owner() { return owner; }
    public void owner(String s) { owner = s; setChanged(); }
    @Override public void onLoad() { super.onLoad(); Fleet.add(level, this); if (!level.isClientSide && stage > 0) wake(); }
    @Override public void setRemoved() { super.setRemoved(); Fleet.remove(level, this); }
    @Override public void clearRemoved() { super.clearRemoved(); if (level != null) Fleet.add(level, this); }
    /** how far the building has got, in thousandths */
    protected int built() { return job < 0 ? 0 : (int) (1000L * cursor / Math.max(1, spots(job).length)); }

    // ---- for tests and the tour
    public int count(int n) { return spots(n).length; }
    public List<Blueprint.Spot> plan(int n) { return List.of(spots(n)); }
    public List<BlockPos> places(int n) { return Arrays.stream(spots(n)).map(s -> worldPosition.offset(s.at())).toList(); }
    public void mendAll() { mend(); }
    public void fizz(int n) { fizz = n; }

    // ---- saving
    protected void sync() { moved = false; setChanged(); level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS); }
    private void write(CompoundTag t, HolderLookup.Provider r) {
        t.putInt("stage", stage); t.putBoolean("building", building); t.putBoolean("folding", folding); for (int u = 0; u < units; u++) t.putIntArray("given" + u, given[u]); t.putInt("rooms", rooms); t.putInt("pick", pick); t.putInt("job", job); t.putBoolean("taking", taking); t.putInt("mode", mode); t.putBoolean("off", off); t.putBoolean("export", export); t.putString("owner", owner); t.putInt("energy", cell.getEnergyStored()); if (!active.isEmpty()) t.put("active", active.save(r)); more(t, r);
    }
    @Override protected void saveAdditional(CompoundTag t, HolderLookup.Provider r) { super.saveAdditional(t, r); write(t, r); t.putInt("cursor", cursor); t.putByteArray("deep", deep); t.put("head", head.serializeNBT(r)); t.put("store", store.serializeNBT(r)); t.put("ups", ups.serializeNBT(r)); t.put("circuits", circuits.serializeNBT(r)); t.put("supplies", supplies.serializeNBT(r)); t.putIntArray("left", left); t.put("cata", cata.serializeNBT(r)); t.putInt("fizz", fizz); net.minecraft.nbt.ListTag fl = new net.minecraft.nbt.ListTag(); for (ItemStack s : found) if (!s.isEmpty()) fl.add(s.save(r)); t.put("found", fl); if (folder != null) t.putUUID("folder", folder); saveMore(t, r); }
    @Override protected void loadAdditional(CompoundTag t, HolderLookup.Provider r) {
        super.loadAdditional(t, r); stage = Math.clamp(t.getInt("stage"), 0, stages); rooms = t.getInt("rooms"); pick = t.contains("pick") ? t.getInt("pick") : -1; job = t.contains("job") ? t.getInt("job") : -1; taking = t.getBoolean("taking") && job >= 0; hidden = null; building = t.getBoolean("building") && job >= 0; folding = t.getBoolean("folding"); for (int u = 0; u < units; u++) given[u] = t.getIntArray("given" + u); mode = t.getInt("mode"); off = t.getBoolean("off"); export = t.getBoolean("export"); owner = t.getString("owner"); cell.set(t.getInt("energy")); active = ItemStack.parseOptional(r, t.getCompound("active")); grown(); moved = false; boolean all = t.contains("deep");
        if (all) { cursor = t.getInt("cursor"); deep = t.getByteArray("deep"); head.deserializeNBT(r, t.getCompound("head")); store.deserializeNBT(r, t.getCompound("store")); ups.deserializeNBT(r, t.getCompound("ups")); circuits.deserializeNBT(r, t.getCompound("circuits")); supplies.deserializeNBT(r, t.getCompound("supplies")); left = Arrays.copyOf(t.getIntArray("left"), addons); cata.deserializeNBT(r, t.getCompound("cata")); fizz = t.getInt("fizz"); found.clear(); for (net.minecraft.nbt.Tag q : t.getList("found", net.minecraft.nbt.Tag.TAG_COMPOUND)) ItemStack.parse(r, q).ifPresent(found::add); if (t.hasUUID("folder")) folder = t.getUUID("folder"); spots = null; }
        loadMore(t, r, all);
    }
    @Override public CompoundTag getUpdateTag(HolderLookup.Provider r) { CompoundTag t = new CompoundTag(); write(t, r); return t; }
    @Override public Packet<ClientGamePacketListener> getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
}
