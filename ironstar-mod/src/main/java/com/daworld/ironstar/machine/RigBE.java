package com.daworld.ironstar.machine;

import com.daworld.ironstar.Reg;
import com.daworld.ironstar.Reg3;
import com.daworld.ironstar.item.HeadItem;
import com.daworld.ironstar.IronStar;
import com.daworld.ironstar.block.HeatBlock;
import com.daworld.ironstar.block.RigBlock;
import com.daworld.ironstar.world.Deposits;
import com.daworld.ironstar.world.Drawn;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

import java.util.ArrayList;
import java.util.List;

/** What a Field Controller does: raises a rig, runs it, and takes it down again. */
public class RigBE extends BlockEntity implements MenuProvider, Big {
    public static final int CORES = 12, FEED = 0, OIL = 1, GAS = 2, BRINE = 3, SEEP = 4, ROOM = 16_000, WELL = 4_000, CORE = 160, STROKE = 40, SIP = 100;
    public static final int[] WATTS = {0, 100, 80};
    /** the drill head, and twelve slots for what it brings up */
    public final ItemStackHandler items = new ItemStackHandler(1 + CORES) {
        @Override protected void onContentsChanged(int s) { setChanged(); }
        @Override public boolean isItemValid(int s, ItemStack st) { return s == 0 && st.is(Reg.Tags.HEADS); }
        @Override public int getSlotLimit(int s) { return s == 0 ? 1 : 64; }
    };
    public final FluidTank[] tanks = new FluidTank[5];
    public final Cell cell = new Cell(200_000, 4_000, 0, this::setChanged);
    public final ItemStackHandler ups = Upgrade.slots(2, this::setChanged); private int mode; private boolean halt; private String owner = ""; private float gain;
    private int raised, progress, owed; private boolean opened, moved; private HeatBE.Status status = HeatBE.Status.IDLE; private int left, was;
    /** for the picture only */
    public float angle, before, speed;
    public RigBE(BlockPos p, BlockState s) { super(Reg.RIG_BE.get(), p, s); for (int k = 0; k < 5; k++) tanks[k] = new FluidTank(ROOM) { @Override protected void onContentsChanged() { moved = true; setChanged(); } }; tanks[FEED].setValidator(f -> f.is(FluidTags.WATER) || f.is(Reg.Tags.MUD)); }
    /** null while nothing is built */
    public Rig rig() { Rig r = getBlockState().hasProperty(RigBlock.RIG) ? getBlockState().getValue(RigBlock.RIG) : Rig.NONE; return r == Rig.NONE ? null : r; }
    private Direction facing() { return getBlockState().getValue(HeatBlock.FACING); }
    public boolean ready() { return rig() != null && raised >= rig().tall; }

    // ---- building
    public static int count(Inventory v, ItemStack want) { int n = 0; for (int k = 0; k < v.getContainerSize(); k++) if (v.getItem(k).is(want.getItem())) n += v.getItem(k).getCount(); return n; }
    /** cells that something is standing in */
    public List<BlockPos> blocked(Rig r) { List<BlockPos> l = new ArrayList<>(); for (int n = 0; n < r.cells(); n++) if (n != 1) { BlockPos q = r.cell(worldPosition, facing(), n); BlockState b = level.getBlockState(q); if (!b.canBeReplaced() || !b.getFluidState().isEmpty() || !level.isInWorldBounds(q)) l.add(q); } return l; }
    public void build(ServerPlayer p, String id) {
        Rig r = null; for (Rig q : Rig.values()) if (q != Rig.NONE && q.getSerializedName().equals(id)) r = q; if (r == null || rig() != null) return;
        for (int n = 0; n < r.cells(); n++) if (!level.mayInteract(p, r.cell(worldPosition, facing(), n))) { tell(p, "ironstar.rig.protected"); return; }
        List<BlockPos> bad = blocked(r); if (!bad.isEmpty()) { p.displayClientMessage(Component.translatable("ironstar.rig.blocked", bad.size()), true); for (BlockPos q : bad) ((ServerLevel) level).sendParticles(p, ParticleTypes.FLAME, true, q.getX() + .5, q.getY() + .5, q.getZ() + .5, 6, .25, .25, .25, .005); p.closeContainer(); return; }
        if (!p.hasInfiniteMaterials()) {
            for (ItemStack w : r.parts()) if (count(p.getInventory(), w) < w.getCount()) { tell(p, "ironstar.rig.parts"); return; }
            for (ItemStack w : r.parts()) { int need = w.getCount(); for (int k = 0; k < p.getInventory().getContainerSize() && need > 0; k++) { ItemStack s = p.getInventory().getItem(k); if (s.is(w.getItem())) { int t = Math.min(need, s.getCount()); s.shrink(t); need -= t; } } }
        }
        raised = 0; progress = 0; opened = false; owner = p.getScoreboardName(); level.setBlock(worldPosition, getBlockState().setValue(RigBlock.RIG, r), Block.UPDATE_ALL); setChanged(); p.closeContainer();
    }
    private static void tell(ServerPlayer p, String k) { p.displayClientMessage(Component.translatable(k), true); }
    private void raise(Rig r) {
        Direction f = facing(); int each = r.wide * r.deep;
        for (int n = raised * each; n < (raised + 1) * each; n++) if (n != 1) { BlockState b = level.getBlockState(r.cell(worldPosition, f, n)); if (!b.canBeReplaced()) { broken(); return; } }
        for (int n = raised * each; n < (raised + 1) * each; n++) if (n != 1 && r.solid(n)) { BlockPos q = r.cell(worldPosition, f, n); level.setBlock(q, r.shell(f, n), Block.UPDATE_ALL); ((ServerLevel) level).sendParticles(ParticleTypes.CLOUD, q.getX() + .5, q.getY() + .2, q.getZ() + .5, 3, .4, .2, .4, .01); }
        level.playSound(null, worldPosition.above(raised), SoundEvents.ANVIL_PLACE, SoundSource.BLOCKS, .5f, .6f + raised * .1f); raised++; sync();
    }
    private boolean falling;
    private void down() {
        Rig r = rig(); Direction f = facing(); falling = true;
        try { for (int n = 0; n < r.cells(); n++) if (n != 1 && r.solid(n)) { BlockPos q = r.cell(worldPosition, f, n); if (level.getBlockState(q) == r.shell(f, n)) level.setBlock(q, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL); } } finally { falling = false; }
        raised = 0; progress = 0; opened = false; status = HeatBE.Status.IDLE; if (level.getBlockState(worldPosition).is(Reg.CONTROLLER.get())) level.setBlock(worldPosition, getBlockState().setValue(RigBlock.RIG, Rig.NONE).setValue(HeatBlock.LIT, false), Block.UPDATE_ALL); setChanged();
    }
    /** a piece was broken off: the rig comes down, and one plain part in four is lost. Before it was finished nothing is */
    public void broken() {
        if (falling || rig() == null) return; boolean whole = ready(); List<ItemStack> parts = rig().parts(); down();
        for (ItemStack s : parts) { int n = s.getCount(); if (whole && n > 2) { int lost = 0; for (int k = 0; k < n; k++) if (level.random.nextInt(4) == 0) lost++; n -= lost; } if (n > 0) Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY() + 1, worldPosition.getZ(), s.copyWithCount(n)); }
    }
    /** with a Cutting Torch: every part goes back to the player */
    @Override public void fold(ServerPlayer p) { List<ItemStack> parts = rig().parts(); down(); for (ItemStack s : parts) ItemHandlerHelper.giveItemToPlayer(p, s); }
    public void dropAll() { for (int k = 0; k < 2; k++) { Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), ups.getStackInSlot(k)); ups.setStackInSlot(k, ItemStack.EMPTY); } for (int k = 0; k < items.getSlots(); k++) { Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), items.getStackInSlot(k)); items.setStackInSlot(k, ItemStack.EMPTY); } }

    // ---- work
    public void serverTick() {
        Rig r = rig(); if (r == null) return; long t = level.getGameTime();
        if (raised < r.tall) { status = HeatBE.Status.RAISING; if (t % 8 == 0) raise(r); return; }
        if (r == Rig.PUMPJACK) hand(r);
        if (t % 20 == 0) look(r);
        status = Big.halted(this, level.hasNeighborSignal(worldPosition)) ? HeatBE.Status.PAUSED : r == Rig.CORE_DRILL ? drill() : pump();
        boolean on = status == HeatBE.Status.WORKING; if (getBlockState().getValue(HeatBlock.LIT) != on) level.setBlock(worldPosition, getBlockState().setValue(HeatBlock.LIT, on), Block.UPDATE_ALL);
        if (on) { setChanged(); if (t % 40 == 0 && Upgrade.SILENT.in(ups) > 0) Upgrade.calm((ServerLevel) level, worldPosition); } if (moved && t % 5 == 0) sync();
    }
    /** what lies below, for the window */
    private void look(Rig r) {
        ServerLevel l = (ServerLevel) level; left = was = 0; ResourceLocation id = r == Rig.CORE_DRILL ? Deposits.PRESSIUM : Deposits.SHALLOW_OIL;
        for (ChunkPos c : reach(r)) { left += Deposits.left(l, c, id); was += Deposits.amount(l, c, id); }
    }
    /** a drill reaches its own chunk, a pumpjack the ones around it as well; a Reach Upgrade adds a ring */
    private List<ChunkPos> reach(Rig r) { ChunkPos c = new ChunkPos(worldPosition); int far = (r == Rig.CORE_DRILL ? 0 : 1) + (Upgrade.REACH.in(ups) > 0 ? 1 : 0); return far == 0 ? List.of(c) : ChunkPos.rangeClosed(c, far).sorted(java.util.Comparator.comparingInt(q -> q.distanceSquared(c))).toList(); }
    private boolean take(Rig r, ResourceLocation id, int n) { ServerLevel l = (ServerLevel) level; for (ChunkPos c : reach(r)) if (Deposits.left(l, c, id) >= n) { Drawn.of(l).take(id, c, n); return true; } return false; }

    private HeatBE.Status drill() {
        ItemStack head = items.getStackInSlot(0); if (head.isEmpty()) return HeatBE.Status.NO_HEAD;
        if (tanks[FEED].getFluidAmount() < SIP) return HeatBE.Status.NO_LIQUID;
        if (free() < 2) return HeatBE.Status.FULL;
        if (!cell.use(Math.round(WATTS[1] * Upgrade.cost(ups)))) return HeatBE.Status.NO_POWER;
        var in = tanks[FEED].getFluid(); boolean heavy = in.is(Reg3.HEAVY_MUD.still().get()), bite = in.is(Reg3.BITE_MUD.still().get()), mud = in.is(Reg.Tags.MUD);
        if ((progress += step((heavy ? .67f : bite ? 2 : 1) * (HeadItem.tip(head) == HeadItem.Tip.SHADESTEEL ? 2 : HeadItem.tip(head) == HeadItem.Tip.ABYSSITE ? 3 : 1))) < CORE) return HeatBE.Status.WORKING;
        progress = 0; tanks[FEED].drain(SIP, IFluidHandler.FluidAction.EXECUTE); ServerLevel l = (ServerLevel) level; HeadItem.Tip tip = HeadItem.tip(head); HeadItem.Body body = HeadItem.body(head); float more = tip == HeadItem.Tip.SEEP_DIAMOND || tip == HeadItem.Tip.SHADESTEEL ? .25f : tip == HeadItem.Tip.ABYSSITE ? .5f : 0; List<ItemStack> up = new ArrayList<>();
        up.addAll(loot(l, heavy ? "heavy_mud" : bite ? "bite_mud" : mud ? "mud" : "water"));
        if (mud) { int here = Deposits.left(l, new ChunkPos(worldPosition), Deposits.PRESSIUM); if (Upgrade.REACH.in(ups) > 0) here = left; if (here > 0 && l.random.nextFloat() < (heavy ? .5f : .35f) + Math.min(.4f, here / 2500f)) { int n = Math.min(here, 1 + l.random.nextInt(2)); if (take(Rig.CORE_DRILL, Deposits.PRESSIUM, n)) up.add(new ItemStack(Reg.PRESSIUM_ORE.get(), n)); } }
        // only Heavy Mud holds back what lies this deep, and only a hard tip gets there
        if (heavy && tip != HeadItem.Tip.FERROTITE) { if (l.random.nextFloat() < .4f) up.add(new ItemStack(Reg3.PITCHSTONE.get(), 1 + l.random.nextInt(2))); if (l.random.nextFloat() < .45f && take(Rig.CORE_DRILL, Deposits.DUSKIUM, 1)) up.add(new ItemStack(Reg3.DUSKIUM_ORE.get())); }
        for (ItemStack s : up) { int n = Upgrade.more(ups, s.getCount(), more, l.random); if (n > 0) s.grow(n); }
        if (body == HeadItem.Body.BELLSTEEL && l.random.nextInt(16) == 0) { up.addAll(loot(l, "rare")); level.playSound(null, worldPosition, SoundEvents.BELL_BLOCK, SoundSource.BLOCKS, 1.5f, .8f); }
        for (ItemStack s : up) put(s);
        int wear = head.getDamageValue() + (!mud || bite && body != HeadItem.Body.SALTSTEEL ? 3 : 1); if (wear >= head.getMaxDamage()) { items.setStackInSlot(0, ItemStack.EMPTY); level.playSound(null, worldPosition, SoundEvents.ITEM_BREAK, SoundSource.BLOCKS, 1, .7f); } else { head.setDamageValue(wear); setChanged(); }
        l.sendParticles(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, Blocks.DEEPSLATE.defaultBlockState()), worldPosition.getX() + .5 - facing().getStepX(), worldPosition.getY() + .5, worldPosition.getZ() + .5 - facing().getStepZ(), 20, .3, .2, .3, .1);
        return HeatBE.Status.WORKING;
    }
    private List<ItemStack> loot(ServerLevel l, String table) { return l.getServer().reloadableRegistries().getLootTable(ResourceKey.create(Registries.LOOT_TABLE, IronStar.rl("core_drill/" + table))).getRandomItems(new LootParams.Builder(l).withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(worldPosition)).create(LootContextParamSets.CHEST)); }
    /** whole ticks of work done in this one */
    private int step(float pace) { gain += pace * Upgrade.speed(ups); int n = (int) gain; gain -= n; return n; }
    private int free() { int n = 0; for (int k = 1; k <= CORES; k++) if (items.getStackInSlot(k).isEmpty()) n++; return n; }
    private void put(ItemStack s) {
        for (int pass = 0; pass < 2; pass++) for (int k = 1; k <= CORES && !s.isEmpty(); k++) { ItemStack h = items.getStackInSlot(k); if (pass == 0 ? h.isEmpty() || !ItemStack.isSameItemSameComponents(h, s) : !h.isEmpty()) continue; int n = Math.min(s.getCount(), s.getMaxStackSize() - h.getCount()); if (n > 0) { items.setStackInSlot(k, s.copyWithCount(h.getCount() + n)); s.shrink(n); } }
        if (!s.isEmpty()) Block.popResource(level, worldPosition.above(), s);
    }

    private HeatBE.Status pump() {
        if (was == 0) return HeatBE.Status.DRY;
        if (!opened) { if (!tanks[FEED].getFluid().is(Reg.Tags.MUD) || tanks[FEED].getFluidAmount() < WELL) return HeatBE.Status.NO_LIQUID; if (cell.getEnergyStored() < 2_000) return HeatBE.Status.NO_POWER; cell.use(2_000); tanks[FEED].drain(WELL, IFluidHandler.FluidAction.EXECUTE); opened = true; }
        if (tanks[OIL].getSpace() < 200) return HeatBE.Status.FULL;
        if (!cell.use(Math.round(WATTS[2] * Upgrade.cost(ups)))) return HeatBE.Status.NO_POWER;
        if ((progress += step(1)) < STROKE) return HeatBE.Status.WORKING;
        progress = 0; boolean rich = left > 0 || owed > 0; int oil = rich ? 200 : 20;                                      // an empty field still trickles
        if (rich) { owed -= oil; if (owed < 0 && take(Rig.PUMPJACK, Deposits.SHALLOW_OIL, 1)) owed += 1000; owed = Math.max(0, owed); }
        ServerLevel l = (ServerLevel) level; boolean gas = false; for (ChunkPos c : reach(Rig.PUMPJACK)) if (Deposits.left(l, c, Deposits.GAS) > 0) { gas = true; if (l.random.nextInt(8) == 0) Drawn.of(l).take(Deposits.GAS, c, 1); break; }
        give(OIL, Reg.CRUDE.still().get(), oil); give(GAS, Reg.GAS.still().get(), gas ? 160 : rich ? 40 : 4); give(BRINE, Reg.BRINE.still().get(), rich ? 100 : 10); give(SEEP, Reg.SEEP.still().get(), rich ? 10 : 1);
        return HeatBE.Status.WORKING;
    }
    private void give(int t, net.minecraft.world.level.material.Fluid f, int n) { tanks[t].fill(new FluidStack(f, n + Upgrade.more(ups, n, 0, level.random)), IFluidHandler.FluidAction.EXECUTE); }
    /** each liquid out of its own port, into whatever stands there */
    private void hand(Rig r) {
        for (var e : r.ports.entrySet()) {
            FluidTank t = tanks[e.getValue()]; if (t.isEmpty()) continue; BlockPos q = r.cell(worldPosition, facing(), e.getKey());
            for (Direction d : Direction.values()) { if (d == Direction.UP) continue; BlockPos to = q.relative(d); if (level.getBlockState(to).is(Reg.RIG_SHELL.get())) continue; IFluidHandler h = level.getCapability(Capabilities.FluidHandler.BLOCK, to, d.getOpposite()); if (h == null) continue; int n = h.fill(t.getFluid().copyWithAmount(Math.min(500, t.getFluidAmount())), IFluidHandler.FluidAction.EXECUTE); if (n > 0) t.drain(n, IFluidHandler.FluidAction.EXECUTE); if (t.isEmpty()) break; }
        }
    }
    public int signal() { if (rig() == Rig.PUMPJACK) return (int) Math.ceil(15.0 * tanks[OIL].getFluidAmount() / ROOM); return rig() == Rig.CORE_DRILL ? (CORES - free()) * 15 / CORES : 0; }
    public void clientTick() { before = angle; speed += ((getBlockState().getValue(HeatBlock.LIT) ? 1 : 0) - speed) * .06f; if (speed < .002f) speed = 0; angle += speed * (rig() == Rig.PUMPJACK ? 360f / STROKE : 13.5f); if (angle > 2160) { angle -= 2160; before -= 2160; } }

    // ---- what pipes and hands see
    private final class Port implements IFluidHandler {
        final int[] out; Port(int... out) { this.out = out; }
        @Override public int getTanks() { return out.length + 1; }
        @Override public FluidStack getFluidInTank(int t) { return tanks[t == 0 ? FEED : out[t - 1]].getFluid(); }
        @Override public int getTankCapacity(int t) { return ROOM; }
        @Override public boolean isFluidValid(int t, FluidStack f) { return t == 0 && tanks[FEED].isFluidValid(f); }
        @Override public int fill(FluidStack f, FluidAction a) { return tanks[FEED].fill(f, a); }
        @Override public FluidStack drain(FluidStack f, FluidAction a) { for (int k : out) if (FluidStack.isSameFluidSameComponents(tanks[k].getFluid(), f)) return tanks[k].drain(f, a); return FluidStack.EMPTY; }
        @Override public FluidStack drain(int n, FluidAction a) { for (int k : out) if (!tanks[k].isEmpty()) return tanks[k].drain(n, a); return FluidStack.EMPTY; }
    }
    public final IFluidHandler all = new Port(OIL, GAS, BRINE, SEEP); private final IFluidHandler plain = new Port(); private final IFluidHandler[] each = {plain, new Port(OIL), new Port(GAS), new Port(BRINE), new Port(SEEP)};
    public IFluidHandler port(int cell) { Rig r = rig(); return r == null ? null : each[r.ports.getOrDefault(cell, 0)]; }
    /** heads go in, cores come out */
    public final IItemHandler piped = new IItemHandler() {
        @Override public int getSlots() { return 1 + CORES; }
        @Override public ItemStack getStackInSlot(int s) { return items.getStackInSlot(s); }
        @Override public ItemStack insertItem(int s, ItemStack st, boolean sim) { return s == 0 && rig() == Rig.CORE_DRILL ? items.insertItem(0, st, sim) : st; }
        @Override public ItemStack extractItem(int s, int n, boolean sim) { return s > 0 ? items.extractItem(s, n, sim) : ItemStack.EMPTY; }
        @Override public int getSlotLimit(int s) { return items.getSlotLimit(s); }
        @Override public boolean isItemValid(int s, ItemStack st) { return items.isItemValid(s, st); }
    };
    public final ContainerData data = new ContainerData() {
        @Override public int get(int i) { return switch (i) { case 0 -> progress * 1000 / (rig() == Rig.PUMPJACK ? STROKE : CORE); case 1 -> status.ordinal(); case 2 -> cell.getEnergyStored() & 0x7FFF; case 3 -> cell.getEnergyStored() >> 15; case 4 -> left & 0x7FFF; case 5 -> left >> 15; case 6 -> was & 0x7FFF; case 7 -> was >> 15; case 8 -> opened ? 1 : 0; default -> mode; }; }
        @Override public void set(int i, int v) { }
        @Override public int getCount() { return 10; }
    };
    @Override public HeatBE.Status status() { return status; }

    // ---- for the Control Room
    @Override public BlockPos at() { return worldPosition; }
    @Override public Plan plan() { return rig(); }
    @Override public Cell power() { return cell; }
    @Override public int fill() { return rig() == Rig.PUMPJACK ? 100 * tanks[OIL].getFluidAmount() / ROOM : (CORES - free()) * 100 / CORES; }
    @Override public boolean off() { return halt; }
    @Override public void off(boolean b) { halt = b; setChanged(); }
    @Override public int mode() { return mode; }
    @Override public void mode(int m) { mode = Math.floorMod(m, 3); setChanged(); }
    @Override public String owner() { return owner; }
    @Override public void onLoad() { super.onLoad(); com.daworld.ironstar.world.Fleet.add(level, this); }
    @Override public void setRemoved() { super.setRemoved(); com.daworld.ironstar.world.Fleet.remove(level, this); }
    @Override public void clearRemoved() { super.clearRemoved(); if (level != null) com.daworld.ironstar.world.Fleet.add(level, this); }

    private void sync() { moved = false; setChanged(); level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS); }
    @Override protected void saveAdditional(CompoundTag t, HolderLookup.Provider r) {
        super.saveAdditional(t, r); t.put("items", items.serializeNBT(r)); for (int k = 0; k < 5; k++) t.put("tank" + k, tanks[k].writeToNBT(r, new CompoundTag())); t.putInt("energy", cell.getEnergyStored()); t.putInt("raised", raised); t.putInt("progress", progress); t.putInt("owed", owed); t.putBoolean("opened", opened); t.put("ups", ups.serializeNBT(r)); t.putInt("mode", mode); t.putBoolean("off", halt); t.putString("owner", owner);
    }
    @Override protected void loadAdditional(CompoundTag t, HolderLookup.Provider r) {
        super.loadAdditional(t, r); items.deserializeNBT(r, t.getCompound("items")); for (int k = 0; k < 5; k++) tanks[k].readFromNBT(r, t.getCompound("tank" + k)); cell.set(t.getInt("energy")); raised = t.getInt("raised"); progress = t.getInt("progress"); owed = t.getInt("owed"); opened = t.getBoolean("opened"); if (t.contains("ups")) ups.deserializeNBT(r, t.getCompound("ups")); mode = t.getInt("mode"); halt = t.getBoolean("off"); owner = t.getString("owner");
    }
    @Override public CompoundTag getUpdateTag(HolderLookup.Provider r) { return saveWithoutMetadata(r); }
    @Override public Packet<ClientGamePacketListener> getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
    @Override public Component getDisplayName() { return Component.translatable(rig() == null ? "block.ironstar.field_controller" : "ironstar.rig." + rig().getSerializedName()); }
    @Override public AbstractContainerMenu createMenu(int id, Inventory inv, Player p) { return new RigMenu(id, inv, this); }
    public boolean near(Player p) { return level != null && level.getBlockEntity(worldPosition) == this && p.canInteractWithBlock(worldPosition, 9); }
}
