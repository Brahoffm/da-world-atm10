package com.daworld.starhold.silo;

import com.daworld.starhold.*;
import com.daworld.starhold.store.DrumTank;
import com.daworld.starhold.store.KitItem;
import net.minecraft.core.*;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.neoforged.neoforge.items.*;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/** The controller of a silo. It takes in the parts, puts the silo up behind itself from the ground, mends it, and takes it down again when asked. What is in the tank stays with the controller. */
public class SiloBE extends BlockEntity implements MenuProvider {
    private static final int QUIET = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE; public enum Phase { PLANNING, BUILDING, STANDING, FOLDING }
    /** every silo that is loaded, so that its blocks can find it. Kept apart for each side */
    private static final Map<Level, Set<SiloBE>> ALL = Collections.synchronizedMap(new WeakHashMap<>());
    public Silo kind = Silo.PLAIN; public Phase phase = Phase.PLANNING; public int[] given = new int[0]; private int cursor, mend; private long age; private boolean dirty, announce = true; private UUID folder;
    public final Tank tank = new Tank();
    public final ItemStackHandler kit = new ItemStackHandler(1) {
        @Override public int getSlotLimit(int k) { return 1; } @Override public boolean isItemValid(int k, ItemStack s) { return s.getItem() instanceof KitItem i && i.to == Tier.STELLAR; }
        /** it stays in while its room is needed */
        @Override public ItemStack extractItem(int k, int n, boolean sim) { return tank.getFluidAmount() > kind.room(false) ? ItemStack.EMPTY : super.extractItem(k, n, sim); }
        @Override protected void onContentsChanged(int k) { size(); touched(); }
    };
    /** hoppers, belts and shuttles may bring the parts */
    public final IItemHandler parts = new IItemHandler() {
        @Override public int getSlots() { return 1; } @Override public ItemStack getStackInSlot(int k) { return ItemStack.EMPTY; } @Override public ItemStack extractItem(int k, int n, boolean sim) { return ItemStack.EMPTY; } @Override public int getSlotLimit(int k) { return 64; } @Override public boolean isItemValid(int k, ItemStack s) { return wants(s) > 0; }
        @Override public ItemStack insertItem(int k, ItemStack s, boolean sim) { int n = Math.min(s.getCount(), wants(s)); if (n <= 0) return s; if (!sim) { give(s, n); start(null); } return s.copyWithCount(s.getCount() - n); }
    };
    public final class Tank extends DrumTank {
        Tank() { super(Silo.PLAIN.room(false), () -> dirty = true); }
        @Override public boolean isFluidValid(FluidStack s) { return phase == Phase.STANDING && kind.takes(s) && super.isFluidValid(s); }
        /** with its kit gone it may hold more than it has room for, and then nothing more goes in */
        @Override public int fill(FluidStack f, FluidAction a) { return fluid.getAmount() >= capacity ? 0 : super.fill(f, a); }
        @Override public FluidStack drain(int n, FluidAction a) { return phase == Phase.STANDING ? super.drain(n, a) : FluidStack.EMPTY; }
        @Override public FluidStack drain(FluidStack f, FluidAction a) { return phase == Phase.STANDING ? super.drain(f, a) : FluidStack.EMPTY; }
        @Override public void put(FluidStack f, FluidStack l) { fluid = f; lock(l); }
    }
    public SiloBE(BlockPos p, BlockState s) { super(Reg.SILO_BE.get(), p, s); }
    public Direction facing() { return getBlockState().getValue(SiloBlock.FACING); }
    public boolean begun() { return phase != Phase.PLANNING; }
    public boolean stands() { return phase == Phase.STANDING; }
    public boolean boosted() { return !kit.getStackInSlot(0).isEmpty(); }
    /** how far it is with going up or coming down */
    public float progress() { return Math.min(1, (float) cursor / kind.cells.length); }
    private void size() { tank.setCapacity(kind.room(boosted())); }
    private void touched() { setChanged(); if (level != null && !level.isClientSide) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS); }

    // ---- which silo a block belongs to
    @Override public void onLoad() { super.onLoad(); ALL.computeIfAbsent(level, l -> ConcurrentHashMap.newKeySet()).add(this); }
    private void forget() { Set<SiloBE> s = level == null ? null : ALL.get(level); if (s != null) s.remove(this); }
    @Override public void setRemoved() { super.setRemoved(); forget(); }
    @Override public void onChunkUnloaded() { super.onChunkUnloaded(); forget(); if (!level.isClientSide && stands()) tellCaps(); }
    public static SiloBE at(Level l, BlockPos p) { Set<SiloBE> s = ALL.get(l); if (s != null) for (SiloBE b : s) if (b.begun() && !b.isRemoved() && b.cellAt(p) >= 0) return b; return null; }
    public int cellAt(BlockPos p) { return kind.cell(p.subtract(worldPosition), facing()); }
    public BlockPos where(int cell) { return worldPosition.offset(Silo.offset(cell, facing())); }
    public AABB bounds() { BlockPos a = where(0), b = where(Silo.WIDE * Silo.WIDE * kind.tall - 1); return AABB.encapsulatingFullBlocks(a, b); }

    // ---- the plan and its parts
    public Component refusal(Silo k) { return tank.isEmpty() || k.takes(tank.getFluid()) ? null : Starhold.tr("silo.holding", tank.getFluid().getHoverName()); }
    public void pick(ServerPlayer p, Silo k) { if (begun() || k == kind) return; Component no = refusal(k); if (no != null) { p.displayClientMessage(no, true); return; } refund(p); kind = k; size(); touched(); }
    private int slot(ItemStack s) { List<ItemStack> need = kind.parts(); for (int k = 0; k < need.size(); k++) if (s.is(need.get(k).getItem())) return k; return -1; }
    public int given(int k) { return k < given.length ? given[k] : 0; }
    public int wants(ItemStack s) { int k = s.isEmpty() || begun() ? -1 : slot(s); return k < 0 ? 0 : kind.parts().get(k).getCount() - given(k); }
    private void give(ItemStack s, int n) { int k = slot(s); given = Arrays.copyOf(given, kind.parts().size()); given[k] += n; touched(); }
    public boolean complete() { List<ItemStack> need = kind.parts(); for (int k = 0; k < need.size(); k++) if (given(k) < need.get(k).getCount()) return false; return true; }
    /** the button: hands over what the player carries, and starts once it is all there */
    public void load(ServerPlayer p) {
        if (begun()) return; if (p.hasInfiniteMaterials()) for (ItemStack n : kind.parts()) { int w = wants(n); if (w > 0) give(n, w); }
        for (int k = 0; k < p.getInventory().getContainerSize(); k++) { ItemStack h = p.getInventory().getItem(k); int n = Math.min(h.getCount(), wants(h)); if (n > 0) { give(h, n); h.shrink(n); } } start(p);
    }
    private List<BlockPos> blocked() { List<BlockPos> l = new ArrayList<>(); for (int c : kind.cells) { BlockPos q = where(c); if (level.isOutsideBuildHeight(q) || !level.getBlockState(q).canBeReplaced() && !SiloBlock.part(level.getBlockState(q))) l.add(q); } return l; }
    /** for whoever wonders why it doesn't go up */
    public String why() { StringBuilder s = new StringBuilder(); List<ItemStack> need = kind.parts(); for (int k = 0; k < need.size(); k++) if (given(k) < need.get(k).getCount()) s.append(need.get(k)).append(" has ").append(given(k)).append("; "); List<BlockPos> bad = blocked(); if (!bad.isEmpty()) s.append(bad.size()).append(" in the way, first ").append(bad.getFirst().subtract(worldPosition)).append(' ').append(level.getBlockState(bad.getFirst())); if (crossed()) s.append(" crosses another"); return s.toString(); }
    private boolean crossed() { AABB b = bounds(); for (SiloBE o : ALL.getOrDefault(level, Set.of())) if (o != this && o.begun() && o.bounds().intersects(b)) return true; return false; }
    private void start(ServerPlayer p) {
        if (!complete()) return; List<BlockPos> bad = blocked(); if (!bad.isEmpty() || crossed()) {
            if (p != null) { p.displayClientMessage(Starhold.tr("silo.blocked", bad.size()).withColor(0xFF7460), false); for (BlockPos q : bad.subList(0, Math.min(200, bad.size()))) ((ServerLevel) level).sendParticles(p, ParticleTypes.FLAME, true, q.getX() + .5, q.getY() + .5, q.getZ() + .5, 4, .25, .25, .25, .005); } return; }
        phase = Phase.BUILDING; cursor = 0; level.playSound(null, worldPosition, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 1.5f, .6f); touched();
    }

    // ---- going up, staying whole, coming down
    private BlockState piece(int c) { int n = kind.part(c); return kind.rung(c) ? Reg.SILO_LADDER.get().defaultBlockState() : n >= 0 ? Reg.SILO_FRAME.get().defaultBlockState().setValue(SiloBlock.Frame.KIND, kind).setValue(SiloBlock.Frame.PART, n).setValue(SiloBlock.FACING, facing()) : Reg.SILO_SHELL.get().defaultBlockState(); }
    private boolean put(int c) { BlockPos q = where(c); BlockState now = level.getBlockState(q), to = piece(c); if (now == to || !now.canBeReplaced() && !SiloBlock.part(now)) return false; level.setBlock(q, to, QUIET); return true; }
    /** nobody gets walled in */
    private void clearOut() { BlockPos f = worldPosition.relative(facing()); for (Player w : level.getEntitiesOfClass(Player.class, bounds(), w -> !w.isSpectator())) w.teleportTo(f.getX() + .5, f.getY(), f.getZ() + .5); }
    private void raise() {
        if (cursor == 0) clearOut(); int pace = Math.max(2, kind.cells.length / 160), done = 0; for (; done < pace && cursor < kind.cells.length; cursor++) { BlockPos q = where(kind.cells[cursor]); if (!level.isLoaded(q)) return; if (put(kind.cells[cursor]) && done++ == 0) ((ServerLevel) level).sendParticles(ParticleTypes.CLOUD, q.getX() + .5, q.getY() + .8, q.getZ() + .5, 5, .5, .3, .5, .02); }
        if (age % 6 == 0) { level.playSound(null, where(kind.cells[Math.min(cursor, kind.cells.length - 1)]), SoundEvents.NETHERITE_BLOCK_PLACE, SoundSource.BLOCKS, 1.2f, .6f + level.random.nextFloat() * .4f); touched(); }
        if (cursor < kind.cells.length) return; phase = Phase.STANDING; given = new int[0]; level.playSound(null, worldPosition.above(6), SoundEvents.TRIDENT_THUNDER.value(), SoundSource.BLOCKS, 1.5f, .8f); touched(); tellAround();
    }
    /** docks, hoppers and pipes next to it hear that there is a tank now, or none any more */
    private void tellCaps() { for (int c : kind.cells) level.invalidateCapabilities(where(c)); level.invalidateCapabilities(worldPosition); }
    private void tellAround() { tellCaps(); for (int c : kind.cells) { int x = c % Silo.WIDE, z = c / Silo.WIDE % Silo.WIDE; if (c < Silo.WIDE * Silo.WIDE || x == 0 || z == 0 || x == 10 || z == 10 || c >= kind.cells[kind.cells.length - 1] - 120) { BlockPos q = where(c); if (level.isLoaded(q)) level.updateNeighborsAt(q, Reg.SILO_SHELL.get()); } } level.updateNeighborsAt(worldPosition, getBlockState().getBlock()); }
    public void fold(ServerPlayer p) { if (!stands()) return; phase = Phase.FOLDING; cursor = kind.cells.length; folder = p == null ? null : p.getUUID(); announce = true; touched(); }
    private void lower() {
        int pace = Math.max(3, kind.cells.length / 120); for (int k = 0; k < pace && cursor > 0; k++) { BlockPos q = where(kind.cells[cursor - 1]); if (!level.isLoaded(q)) return; cursor--; if (SiloBlock.part(level.getBlockState(q))) level.setBlock(q, Blocks.AIR.defaultBlockState(), QUIET); }
        if (age % 6 == 0) { level.playSound(null, worldPosition, SoundEvents.COPPER_BREAK, SoundSource.BLOCKS, 1.5f, .6f); touched(); } if (cursor > 0) return;
        phase = Phase.PLANNING; ServerPlayer p = folder == null ? null : level.getServer().getPlayerList().getPlayer(folder); for (ItemStack s : kind.parts()) hand(p, s); touched(); tellAround();
    }
    private void hand(ServerPlayer p, ItemStack s) { for (int n = s.getCount(), m = s.getMaxStackSize(); n > 0; n -= m) { ItemStack i = s.copyWithCount(Math.min(m, n)); if (p != null && p.level() == level && p.distanceToSqr(worldPosition.getCenter()) < 64 * 64) ItemHandlerHelper.giveItemToPlayer(p, i); else Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY() + 1, worldPosition.getZ(), i); } }
    private void refund(ServerPlayer p) { List<ItemStack> need = kind.parts(); for (int k = 0; k < need.size(); k++) if (given(k) > 0) hand(p, need.get(k).copyWithCount(given(k))); given = new int[0]; }
    /** the controller itself is gone: so is the rest, and the parts lie where it stood */
    void gone() {
        if (begun()) { for (int c : kind.cells) { BlockPos q = where(c); if (level.isLoaded(q) && SiloBlock.part(level.getBlockState(q))) level.setBlock(q, Blocks.AIR.defaultBlockState(), QUIET); } for (ItemStack s : kind.parts()) hand(null, s); phase = Phase.PLANNING; given = new int[0]; tellAround(); } else refund(null);
        ItemStack k = kit.getStackInSlot(0); if (!k.isEmpty()) hand(null, k.copy());
    }
    static void tick(Level l, BlockPos p, BlockState s, SiloBE b) {
        if (l.isClientSide) return; b.age++; switch (b.phase) { case BUILDING -> b.raise(); case FOLDING -> b.lower(); case STANDING -> { for (int k = 0; k < 4; k++) { b.mend = (b.mend + 1) % b.kind.cells.length; if (l.isLoaded(b.where(b.kind.cells[b.mend]))) b.put(b.kind.cells[b.mend]); } } default -> { } }
        if (b.announce && b.phase != Phase.BUILDING) { b.announce = false; b.tellAround(); }
        if (b.dirty && b.age % 10 == 0) { b.dirty = false; b.touched(); l.updateNeighbourForOutputSignal(p, s.getBlock()); }
    }
    public int signal() { return !stands() || tank.isEmpty() ? 0 : 1 + (int) (14. * tank.getFluidAmount() / Math.max(1, tank.getCapacity())); }

    // ---- window, saving
    @Override public Component getDisplayName() { return begun() ? kind.title() : getBlockState().getBlock().getName(); }
    @Override public AbstractContainerMenu createMenu(int id, Inventory inv, Player p) { return new SiloMenu(id, inv, this); }
    @Override protected void saveAdditional(CompoundTag t, HolderLookup.Provider r) { super.saveAdditional(t, r); t.putString("kind", kind.name()); t.putString("phase", phase.name()); t.putInt("cursor", cursor); t.putIntArray("given", given); t.put("tank", tank.save(r)); t.put("kit", kit.serializeNBT(r)); }
    @Override protected void loadAdditional(CompoundTag t, HolderLookup.Provider r) {
        super.loadAdditional(t, r); try { kind = Silo.valueOf(t.getString("kind")); phase = Phase.valueOf(t.getString("phase")); } catch (IllegalArgumentException e) { phase = Phase.PLANNING; }
        cursor = t.getInt("cursor"); given = t.getIntArray("given"); tank.load(r, t.getCompound("tank")); if (t.contains("kit")) kit.deserializeNBT(r, t.getCompound("kit")); size();
    }
    @Override public CompoundTag getUpdateTag(HolderLookup.Provider r) { return saveWithoutMetadata(r); }
    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
    @Override protected void collectImplicitComponents(DataComponentMap.Builder b) { super.collectImplicitComponents(b); if (!tank.isEmpty()) b.set(Reg.CONTENT.get(), SimpleFluidContent.copyOf(tank.getFluid())); if (!tank.lock().isEmpty()) b.set(Reg.LOCK.get(), SimpleFluidContent.copyOf(tank.lock())); }
    @Override protected void applyImplicitComponents(DataComponentInput in) { super.applyImplicitComponents(in); tank.put(in.getOrDefault(Reg.CONTENT.get(), SimpleFluidContent.EMPTY).copy(), in.getOrDefault(Reg.LOCK.get(), SimpleFluidContent.EMPTY).copy()); if (!tank.isEmpty()) { kind = Silo.right(tank.getFluid()); size(); } }
    @Override public void removeComponentsFromTag(CompoundTag t) { t.remove("tank"); }
}
