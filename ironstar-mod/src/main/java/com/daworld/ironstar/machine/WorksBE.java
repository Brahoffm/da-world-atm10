package com.daworld.ironstar.machine;

import com.daworld.ironstar.Reg3;
import com.daworld.ironstar.block.HeatBlock;
import com.daworld.ironstar.block.WorksCore;
import com.daworld.ironstar.block.WorksShell;
import com.daworld.ironstar.world.Fleet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

import java.util.ArrayList;
import java.util.List;

/** The block in the front of every works: goes up round itself, runs, and comes down again. What it does while it stands is in {@link #work}. */
public abstract class WorksBE extends BlockEntity implements MenuProvider, Big {
    public final Works works; public final Cell cell; public final ItemStackHandler ups;
    protected int raised, mode; private boolean off, moved, falling; protected String owner = ""; protected HeatBE.Status status = HeatBE.Status.RAISING;
    /** for the picture only */
    public float angle, before, speed;
    protected WorksBE(BlockEntityType<?> t, BlockPos p, BlockState s, int room, int in, int out) { super(t, p, s); works = ((WorksCore) s.getBlock()).works; cell = new Cell(room, in, out, this::setChanged); ups = Upgrade.slots(4, () -> { setChanged(); changed(); }); }
    protected void changed() { }
    public Direction facing() { return getBlockState().getValue(HeatBlock.FACING); }
    public boolean ready() { return raised >= works.tall; }

    // ---- building
    private static void tell(ServerPlayer p, Component c) { p.displayClientMessage(c, true); }
    /** the cells something is standing in */
    public static List<BlockPos> blocked(Level l, BlockPos at, Direction f, Plan r) { List<BlockPos> out = new ArrayList<>(); for (int n = 0; n < r.cells(); n++) if (n != r.core()) { BlockPos q = r.cell(at, f, n); BlockState b = l.getBlockState(q); if (!b.canBeReplaced() || !b.getFluidState().isEmpty() || !l.isInWorldBounds(q)) out.add(q); } return out; }
    /** a Works Controller becomes the works itself */
    public static boolean build(ServerPlayer p, BlockPos at, Works w) {
        Level l = p.level(); BlockState s = l.getBlockState(at); if (w == null || !s.is(w.base())) return false; Direction f = s.getValue(HeatBlock.FACING);
        for (int n = 0; n < w.cells(); n++) if (!l.mayInteract(p, w.cell(at, f, n))) { tell(p, Component.translatable("ironstar.rig.protected")); return false; }
        List<BlockPos> bad = blocked(l, at, f, w); if (!bad.isEmpty()) { tell(p, Component.translatable("ironstar.rig.blocked", bad.size())); for (BlockPos q : bad) ((ServerLevel) l).sendParticles(p, ParticleTypes.FLAME, true, q.getX() + .5, q.getY() + .5, q.getZ() + .5, 6, .25, .25, .25, .005); p.closeContainer(); return false; }
        if (!p.hasInfiniteMaterials()) {
            for (ItemStack i : w.parts()) if (RigBE.count(p.getInventory(), i) < i.getCount()) { tell(p, Component.translatable("ironstar.rig.parts")); return false; }
            for (ItemStack i : w.parts()) { int need = i.getCount(); for (int k = 0; k < p.getInventory().getContainerSize() && need > 0; k++) { ItemStack h = p.getInventory().getItem(k); if (h.is(i.getItem())) { int t = Math.min(need, h.getCount()); h.shrink(t); need -= t; } } }
        }
        l.setBlock(at, w.coreState(f), Block.UPDATE_ALL); if (l.getBlockEntity(at) instanceof WorksBE b) { b.owner = p.getScoreboardName(); b.setChanged(); } p.closeContainer(); return true;
    }
    private void raise() {
        Direction f = facing(); int each = works.wide * works.deep;
        for (int n = raised * each; n < (raised + 1) * each; n++) if (n != works.core() && !level.getBlockState(works.cell(worldPosition, f, n)).canBeReplaced()) { broken(); return; }
        for (int n = raised * each; n < (raised + 1) * each; n++) if (n != works.core() && works.solid(n)) { BlockPos q = works.cell(worldPosition, f, n); level.setBlock(q, works.shell(f, n), Block.UPDATE_ALL); if (n % 3 == 0) ((ServerLevel) level).sendParticles(ParticleTypes.CLOUD, q.getX() + .5, q.getY() + .2, q.getZ() + .5, 3, .4, .2, .4, .01); }
        level.playSound(null, worldPosition.above(raised), SoundEvents.ANVIL_PLACE, SoundSource.BLOCKS, .5f, .5f + raised * .1f); raised++; sync();
    }
    private void down() {
        Direction f = facing(); falling = true;
        try {
            for (int n = 0; n < works.cells(); n++) if (n != works.core() && works.solid(n)) { BlockPos q = works.cell(worldPosition, f, n); if (level.getBlockState(q) == works.shell(f, n)) level.setBlock(q, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL); }
            if (level.getBlockState(worldPosition).is(Reg3.CORE.get(works).get())) level.setBlock(worldPosition, works.base().defaultBlockState().setValue(HeatBlock.FACING, f), Block.UPDATE_ALL);
        } finally { falling = false; }
    }
    /** a piece was broken off: it all comes down and one plain part in four is lost. Before it was finished nothing is */
    public void broken() {
        if (falling || isRemoved() && level.getBlockEntity(worldPosition) == this) return; boolean whole = ready(); down();
        for (ItemStack s : works.parts()) { int n = s.getCount(); if (whole && n > 2) { int lost = 0; for (int k = 0; k < n; k++) if (level.random.nextInt(4) == 0) lost++; n -= lost; } for (int m = s.getMaxStackSize(); n > 0; n -= m) Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY() + 1, worldPosition.getZ(), s.copyWithCount(Math.min(m, n))); }
    }
    @Override public void fold(ServerPlayer p) { down(); for (ItemStack s : works.parts()) for (int n = s.getCount(), m = s.getMaxStackSize(); n > 0; n -= m) ItemHandlerHelper.giveItemToPlayer(p, s.copyWithCount(Math.min(m, n))); }
    protected void drop(ItemStackHandler h) { for (int k = 0; k < h.getSlots(); k++) { ItemStack s = h.getStackInSlot(k); h.setStackInSlot(k, ItemStack.EMPTY); Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY() + 1, worldPosition.getZ(), s); } }
    public void dropAll() { drop(ups); }

    // ---- running
    protected abstract HeatBE.Status work();
    /** a tick while it is switched off */
    protected void rest() { }
    public void serverTick() {
        long t = level.getGameTime(); if (!ready()) { status = HeatBE.Status.RAISING; if (t % 6 == 0) raise(); return; }
        if (Big.halted(this, level.hasNeighborSignal(worldPosition))) { rest(); status = iced() ? HeatBE.Status.FROZEN : HeatBE.Status.PAUSED; } else status = work();
        boolean on = status == HeatBE.Status.WORKING || status == HeatBE.Status.OPEN; if (getBlockState().getValue(HeatBlock.LIT) != on) level.setBlock(worldPosition, getBlockState().setValue(HeatBlock.LIT, on), Block.UPDATE_ALL);
        if (on) { setChanged(); if (t % 40 == 0 && Upgrade.SILENT.in(ups) > 0) Upgrade.calm((ServerLevel) level, worldPosition); } if (moved && t % 5 == 0) sync();
    }
    public void clientTick() { before = angle; speed += ((getBlockState().getValue(HeatBlock.LIT) ? 1 : 0) - speed) * .04f; if (speed < .002f) speed = 0; angle += speed; if (angle > 36000) { angle -= 36000; before -= 36000; } }
    protected FluidTank tank(int room, java.util.function.Predicate<net.neoforged.neoforge.fluids.FluidStack> ok) { return new FluidTank(room, ok) { @Override protected void onContentsChanged() { moved = true; WorksBE.this.setChanged(); changed(); } }; }
    interface Out { void at(BlockPos cell, Direction d, BlockPos to); }
    /** every place outside that touches a port of this kind */
    protected void each(String role, Out o) {
        for (var e : works.ports.entrySet()) if (e.getValue().equals(role)) { BlockPos q = works.cell(worldPosition, facing(), e.getKey()); for (Direction d : Direction.values()) { BlockPos to = q.relative(d); BlockState s = level.getBlockState(to); if (!s.isAir() && !(s.getBlock() instanceof WorksShell w && w.be(level, to, s) == this) && !to.equals(worldPosition)) o.at(q, d, to); } }
    }
    protected void hand(String role, FluidTank t) { if (!t.isEmpty()) each(role, (q, d, to) -> { if (t.isEmpty()) return; IFluidHandler h = level.getCapability(Capabilities.FluidHandler.BLOCK, to, d.getOpposite()); if (h == null) return; int n = h.fill(t.getFluid().copyWithAmount(Math.min(4000, t.getFluidAmount())), IFluidHandler.FluidAction.EXECUTE); if (n > 0) t.drain(n, IFluidHandler.FluidAction.EXECUTE); }); }

    /** hands its power to whatever touches a power port, shared out evenly */
    protected void push(int most) {
        if (cell.getEnergyStored() == 0) return; java.util.List<net.neoforged.neoforge.energy.IEnergyStorage> to = new java.util.ArrayList<>(); each("power", (q, d, at) -> { var e = level.getCapability(Capabilities.EnergyStorage.BLOCK, at, d.getOpposite()); if (e != null && e.canReceive()) to.add(e); });
        for (int k = 0; k < to.size() && cell.getEnergyStored() > 0; k++) { int n = to.get(k).receiveEnergy(Math.max(1, Math.min(most, cell.getEnergyStored() / (to.size() - k))), false); if (n > 0) cell.use(n); } setChanged();
    }
    // ---- the Overclock Upgrade: three times the speed, as long as there is Duskwater to cool it
    public final FluidTank chill = tank(4000, f -> f.is(com.daworld.ironstar.Reg4.DUSKWATER.still().get()));
    /** once every tick it works: how much faster, and pays for it */
    protected float over() { int k = Upgrade.OVERCLOCK.in(ups); if (k == 0 || chill.getFluidAmount() < k) return 1; chill.drain(k, IFluidHandler.FluidAction.EXECUTE); return 1 + 2 * k; }
    private final IFluidHandler cooled = new IFluidHandler() {
        private IFluidHandler own() { IFluidHandler h = fluids(0); return h == null ? net.neoforged.neoforge.fluids.capability.templates.EmptyFluidHandler.INSTANCE : h; }
        @Override public int getTanks() { return own().getTanks() + 1; }
        @Override public net.neoforged.neoforge.fluids.FluidStack getFluidInTank(int t) { return t < own().getTanks() ? own().getFluidInTank(t) : chill.getFluid(); }
        @Override public int getTankCapacity(int t) { return t < own().getTanks() ? own().getTankCapacity(t) : chill.getCapacity(); }
        @Override public boolean isFluidValid(int t, net.neoforged.neoforge.fluids.FluidStack f) { return t < own().getTanks() ? own().isFluidValid(t, f) : chill.isFluidValid(f); }
        @Override public int fill(net.neoforged.neoforge.fluids.FluidStack f, FluidAction a) { int n = chill.fill(f, a); return n > 0 ? n : own().fill(f, a); }
        @Override public net.neoforged.neoforge.fluids.FluidStack drain(net.neoforged.neoforge.fluids.FluidStack f, FluidAction a) { return own().drain(f, a); }
        @Override public net.neoforged.neoforge.fluids.FluidStack drain(int n, FluidAction a) { return own().drain(n, a); }
    };
    /** what pipes and buckets reach: its tanks, and the coolant of an Overclock Upgrade */
    public IFluidHandler inlet() { return Upgrade.OVERCLOCK.in(ups) > 0 ? cooled : fluids(0); }
    /** frozen solid, for the picture */
    public boolean iced() { return false; }

    // ---- what the outside sees; null when it has none
    public IFluidHandler fluids(int cell) { return null; }
    public IItemHandler goods(int cell) { return null; }
    /** how much it makes a tick, for the window */
    public int makes() { return 0; }
    public float progress() { return 0; }
    public int signal() { return Math.max(0, fill()) * 15 / 100; }
    public final ContainerData data = new ContainerData() {
        @Override public int get(int i) { return switch (i) { case 0 -> (int) (progress() * 1000); case 1 -> status.ordinal(); case 2 -> cell.getEnergyStored() & 0x7FFF; case 3 -> cell.getEnergyStored() >> 15; case 4 -> mode; case 5 -> makes() & 0x7FFF; case 6 -> makes() >> 15; default -> chill.getFluidAmount(); }; }
        @Override public void set(int i, int v) { }
        @Override public int getCount() { return 8; }
    };

    // ---- for the Control Room
    @Override public BlockPos at() { return worldPosition; }
    @Override public Plan plan() { return works; }
    @Override public HeatBE.Status status() { return status; }
    @Override public Cell power() { return cell; }
    @Override public int fill() { return -1; }
    @Override public boolean off() { return off; }
    @Override public void off(boolean b) { off = b; setChanged(); }
    @Override public int mode() { return mode; }
    @Override public void mode(int m) { mode = Math.floorMod(m, 3); setChanged(); }
    @Override public String owner() { return owner; }
    @Override public void onLoad() { super.onLoad(); Fleet.add(level, this); }
    @Override public void setRemoved() { super.setRemoved(); Fleet.remove(level, this); }
    @Override public void clearRemoved() { super.clearRemoved(); if (level != null) Fleet.add(level, this); }

    protected void sync() { moved = false; setChanged(); level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS); }
    @Override protected void saveAdditional(CompoundTag t, HolderLookup.Provider r) { super.saveAdditional(t, r); t.putInt("raised", raised); t.putInt("mode", mode); t.putBoolean("off", off); t.putString("owner", owner); t.putInt("energy", cell.getEnergyStored()); t.put("ups", ups.serializeNBT(r)); t.put("chill", chill.writeToNBT(r, new CompoundTag())); }
    @Override protected void loadAdditional(CompoundTag t, HolderLookup.Provider r) { super.loadAdditional(t, r); raised = t.getInt("raised"); mode = t.getInt("mode"); off = t.getBoolean("off"); owner = t.getString("owner"); cell.set(t.getInt("energy")); ups.deserializeNBT(r, t.getCompound("ups")); chill.readFromNBT(r, t.getCompound("chill")); }
    @Override public CompoundTag getUpdateTag(HolderLookup.Provider r) { return saveWithoutMetadata(r); }
    @Override public Packet<ClientGamePacketListener> getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
    @Override public Component getDisplayName() { return getBlockState().getBlock().getName(); }
    @Override public AbstractContainerMenu createMenu(int id, Inventory inv, Player p) { return new WorksMenu(id, inv, this); }
    public boolean near(Player p) { return level != null && level.getBlockEntity(worldPosition) == this && p.canInteractWithBlock(worldPosition, 9); }
}
