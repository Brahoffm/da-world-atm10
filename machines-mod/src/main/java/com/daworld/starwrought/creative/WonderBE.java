package com.daworld.starwrought.creative;

import com.daworld.starwrought.Reg;
import com.daworld.starwrought.Starwrought;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.BlockCapability;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

import java.util.ArrayList;
import java.util.List;

/** What stands in one of the four blocks. It hands what it has to whatever touches it, and pipes may take from it on any side. */
public final class WonderBE extends BlockEntity {
    /** what a machine offers when its work can be finished at once. Our other mods make the same one by its name, so none needs the other */
    public static final BlockCapability<Runnable, Void> TIMELESS = BlockCapability.createVoid(Starwrought.rl("timeless"), Runnable.class);
    public static final TagKey<Item> NEVER = TagKey.create(Registries.ITEM, Starwrought.rl("never_copied"));
    /** a lot, but far enough from the largest number that adding to it goes wrong for nobody */
    public static final int MUCH = 1_000_000_000;
    /** items a second out of a crate, and how far a rune reaches */
    public static final int RATE = 64, REACH = 8;
    private FluidStack fluid = FluidStack.EMPTY; private ItemStack item = ItemStack.EMPTY;
    private long second = -1; private int given;
    private final List<BlockPos> machines = new ArrayList<>();
    public WonderBE(BlockPos p, BlockState s) { super(Reg.WONDER_BE.get(), p, s); }
    public WonderBlock.Kind kind() { return getBlockState().getBlock() instanceof WonderBlock b ? b.kind : WonderBlock.Kind.CELL; }
    public FluidStack fluid() { return fluid; } public ItemStack item() { return item; } public int near() { return machines.size(); }
    public void fluid(FluidStack f) { fluid = f.isEmpty() ? FluidStack.EMPTY : f.copyWithAmount(1000); changed(); }
    public void item(ItemStack s) { item = s.isEmpty() || cant(s) != null ? ItemStack.EMPTY : s.copyWithCount(1); changed(); }
    private void changed() { setChanged(); if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS); }
    /** why a crate can't hold this, or null. Only plain things: a box with something in it or a tool with enchantments would copy that too */
    public static String cant(ItemStack s) {
        if (s.is(NEVER) || BuiltInRegistries.ITEM.getKey(s.getItem()).getPath().contains("creative")) return "crate.never";
        return s.getComponentsPatch().isEmpty() ? null : "crate.plain";
    }
    private int left() { long now = level.getGameTime() / 20; if (now != second) { second = now; given = 0; } return RATE - given; }
    public ItemStack take(int n, boolean sim) { if (item.isEmpty()) return ItemStack.EMPTY; n = Math.min(Math.min(n, left()), item.getMaxStackSize()); if (n <= 0) return ItemStack.EMPTY; if (!sim) given += n; return item.copyWithCount(n); }

    public final IEnergyStorage power = new IEnergyStorage() {
        @Override public int receiveEnergy(int n, boolean sim) { return 0; } @Override public int extractEnergy(int n, boolean sim) { return Math.clamp(n, 0, MUCH); }
        @Override public int getEnergyStored() { return MUCH; } @Override public int getMaxEnergyStored() { return MUCH; } @Override public boolean canExtract() { return true; } @Override public boolean canReceive() { return false; }
    };
    public final IFluidHandler liquid = new IFluidHandler() {
        @Override public int getTanks() { return 1; } @Override public FluidStack getFluidInTank(int t) { return fluid.isEmpty() ? FluidStack.EMPTY : fluid.copyWithAmount(MUCH); }
        @Override public int getTankCapacity(int t) { return MUCH; } @Override public boolean isFluidValid(int t, FluidStack f) { return false; } @Override public int fill(FluidStack f, FluidAction a) { return 0; }
        @Override public FluidStack drain(FluidStack f, FluidAction a) { return FluidStack.isSameFluidSameComponents(f, fluid) ? drain(f.getAmount(), a) : FluidStack.EMPTY; }
        @Override public FluidStack drain(int n, FluidAction a) { return fluid.isEmpty() || n <= 0 ? FluidStack.EMPTY : fluid.copyWithAmount(Math.min(n, MUCH)); }
    };
    public final IItemHandler items = new IItemHandler() {
        @Override public int getSlots() { return 1; } @Override public ItemStack getStackInSlot(int s) { return item.isEmpty() ? ItemStack.EMPTY : item.copyWithCount(item.getMaxStackSize()); }
        @Override public ItemStack insertItem(int s, ItemStack st, boolean sim) { return st; } @Override public ItemStack extractItem(int s, int n, boolean sim) { return take(n, sim); }
        @Override public int getSlotLimit(int s) { return 64; } @Override public boolean isItemValid(int s, ItemStack st) { return false; }
    };

    public void serverTick() {
        long now = level.getGameTime() + (worldPosition.asLong() & 0xFFFF);
        switch (kind()) {
            case CELL -> { for (Direction d : Direction.values()) { BlockPos to = worldPosition.relative(d); if (!level.isLoaded(to)) continue; var h = level.getCapability(Capabilities.EnergyStorage.BLOCK, to, d.getOpposite()); if (h != null && h.canReceive()) h.receiveEnergy(MUCH, false); } }
            case DRUM -> { if (!fluid.isEmpty() && now % 5 == 0) for (Direction d : Direction.values()) { BlockPos to = worldPosition.relative(d); if (!level.isLoaded(to)) continue; var h = level.getCapability(Capabilities.FluidHandler.BLOCK, to, d.getOpposite()); if (h != null) h.fill(fluid.copyWithAmount(MUCH), IFluidHandler.FluidAction.EXECUTE); } }
            case CRATE -> { if (!item.isEmpty() && now % 10 == 0) for (Direction d : Direction.values()) { BlockPos to = worldPosition.relative(d); if (!level.isLoaded(to)) continue; var h = level.getCapability(Capabilities.ItemHandler.BLOCK, to, d.getOpposite()); if (h == null) continue;
                ItemStack out = take(item.getMaxStackSize(), true); if (out.isEmpty()) break; given += out.getCount() - ItemHandlerHelper.insertItemStacked(h, out, false).getCount(); } }
            case RUNE -> {
                if (now % 40 == 0 || machines.isEmpty() && now % 10 == 0) look();
                for (BlockPos p : machines) { Runnable r = level.isLoaded(p) ? level.getCapability(TIMELESS, p) : null; if (r != null) r.run(); }
            }
        }
    }
    /** every machine within reach that can be hurried */
    private void look() {
        machines.clear(); if (!(level instanceof ServerLevel l)) return; BlockPos o = worldPosition;
        for (int x = o.getX() - REACH >> 4; x <= o.getX() + REACH >> 4; x++) for (int z = o.getZ() - REACH >> 4; z <= o.getZ() + REACH >> 4; z++) {
            var c = l.getChunkSource().getChunkNow(x, z); if (c == null) continue;
            for (BlockPos p : List.copyOf(c.getBlockEntities().keySet())) if (Math.abs(p.getX() - o.getX()) <= REACH && Math.abs(p.getY() - o.getY()) <= REACH && Math.abs(p.getZ() - o.getZ()) <= REACH && l.getCapability(TIMELESS, p) != null) machines.add(p.immutable());
        }
    }
    @Override protected void saveAdditional(CompoundTag t, HolderLookup.Provider r) { super.saveAdditional(t, r); if (!fluid.isEmpty()) t.put("fluid", fluid.save(r)); if (!item.isEmpty()) t.put("item", item.save(r)); }
    @Override protected void loadAdditional(CompoundTag t, HolderLookup.Provider r) { super.loadAdditional(t, r); fluid = FluidStack.parseOptional(r, t.getCompound("fluid")); item = ItemStack.parseOptional(r, t.getCompound("item")); }
    @Override public CompoundTag getUpdateTag(HolderLookup.Provider r) { return saveWithoutMetadata(r); }
    @Override public Packet<ClientGamePacketListener> getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
}
