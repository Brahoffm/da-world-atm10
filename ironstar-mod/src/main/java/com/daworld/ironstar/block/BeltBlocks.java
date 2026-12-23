package com.daworld.ironstar.block;

import com.daworld.ironstar.Reg6;
import com.daworld.ironstar.machine.Cell;
import com.daworld.ironstar.world.Belt;
import com.daworld.ironstar.world.RelayBox;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.wrapper.InvWrapper;

/** Small blocks for life in the Shattered Belt. */
public final class BeltBlocks {
    /** makes air: with power, or for nothing where travellers arrive */
    public static class AirMaker extends Block implements EntityBlock {
        public final int reach, uses;
        public AirMaker(Properties p, int reach, int uses) { super(p); this.reach = reach; this.uses = uses; registerDefaultState(defaultBlockState().setValue(HeatBlock.LIT, uses == 0)); }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(HeatBlock.LIT); }
        @Override public BlockEntity newBlockEntity(BlockPos p, BlockState s) { return new AirBE(p, s); }
        @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level l, BlockState s, BlockEntityType<T> t) { return l.isClientSide ? null : (lv, p, st, be) -> { if (be instanceof AirBE b) b.serverTick(); }; }
        @Override protected InteractionResult useWithoutItem(BlockState s, Level l, BlockPos p, Player pl, BlockHitResult hit) {
            if (pl instanceof ServerPlayer sp) { if (uses == 0) { if (Belt.here(l)) Belt.home(sp); } else sp.displayClientMessage(Component.translatable("ironstar.air." + (s.getValue(HeatBlock.LIT) ? "on" : "off"), reach).withColor(s.getValue(HeatBlock.LIT) ? 0x7CE08A : 0xF2A33A), true); } return InteractionResult.sidedSuccess(l.isClientSide);
        }
        @Override public void stepOn(Level l, BlockPos p, BlockState s, Entity e) { if (uses == 0 && l.isClientSide && e instanceof Player pl && pl.tickCount % 40 == 0 && Belt.here(l)) pl.displayClientMessage(Component.translatable("ironstar.belt.pad").withColor(0x8FD8F0), true); }
        @Override public void animateTick(BlockState s, Level l, BlockPos p, net.minecraft.util.RandomSource r) { if (s.getValue(HeatBlock.LIT) && r.nextInt(3) == 0) l.addParticle(uses == 0 ? ParticleTypes.REVERSE_PORTAL : ParticleTypes.CLOUD, p.getX() + .2 + r.nextDouble() * .6, p.getY() + 1.05, p.getZ() + .2 + r.nextDouble() * .6, 0, uses == 0 ? .12 : .05, 0); }
    }
    public static class AirBE extends BlockEntity implements Belt.Air {
        public final Cell cell = new Cell(100_000, 1000, 0, this::setChanged); private boolean on;
        public AirBE(BlockPos p, BlockState s) { super(Reg6.AIR_BE.get(), p, s); }
        private AirMaker kind() { return (AirMaker) getBlockState().getBlock(); }
        @Override public boolean covers(double x, double y, double z) { return on && worldPosition.distToCenterSqr(x, y, z) <= kind().reach * kind().reach; }
        public void serverTick() { on = kind().uses == 0 || cell.use(kind().uses) && !level.hasNeighborSignal(worldPosition); if (getBlockState().getValue(HeatBlock.LIT) != on) level.setBlock(worldPosition, getBlockState().setValue(HeatBlock.LIT, on), 3); }
        @Override public void onLoad() { super.onLoad(); Belt.air(level, this); }
        @Override public void setRemoved() { super.setRemoved(); Belt.noAir(level, this); }
        @Override public void clearRemoved() { super.clearRemoved(); Belt.air(level, this); }
        @Override protected void saveAdditional(CompoundTag t, HolderLookup.Provider r) { super.saveAdditional(t, r); t.putInt("energy", cell.getEnergyStored()); }
        @Override protected void loadAdditional(CompoundTag t, HolderLookup.Provider r) { super.loadAdditional(t, r); cell.set(t.getInt("energy")); }
    }

    /** the other end of a Relay Room: what was sent to its owner can be taken out here, by hand, by hopper, or into a container below it */
    public static class PadBlock extends Block implements EntityBlock {
        public PadBlock(Properties p) { super(p); }
        @Override protected net.minecraft.world.phys.shapes.VoxelShape getShape(BlockState s, net.minecraft.world.level.BlockGetter l, BlockPos p, net.minecraft.world.phys.shapes.CollisionContext c) { return Block.box(0, 0, 0, 16, 6, 16); }
        @Override public BlockEntity newBlockEntity(BlockPos p, BlockState s) { return new PadBE(p, s); }
        @Override public void setPlacedBy(Level l, BlockPos p, BlockState s, LivingEntity by, ItemStack st) { if (by instanceof Player pl && l.getBlockEntity(p) instanceof PadBE b) { b.owner = pl.getScoreboardName(); b.setChanged(); } }
        @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level l, BlockState s, BlockEntityType<T> t) { return l.isClientSide ? null : (lv, p, st, be) -> { if (be instanceof PadBE b) b.serverTick(); }; }
        @Override protected InteractionResult useWithoutItem(BlockState s, Level l, BlockPos p, Player pl, BlockHitResult hit) {
            if (pl instanceof ServerPlayer sp && l.getBlockEntity(p) instanceof PadBE b && !b.owner.isEmpty()) sp.openMenu(new SimpleMenuProvider((id, inv, q) -> new ChestMenu(MenuType.GENERIC_9x6, id, inv, RelayBox.of(sp.server, b.owner), 6) { @Override public boolean stillValid(Player w) { return !b.isRemoved() && w.canInteractWithBlock(p, 4); } }, Component.translatable("ironstar.relay.of", b.owner))); return InteractionResult.sidedSuccess(l.isClientSide);
        }
        @Override public void animateTick(BlockState s, Level l, BlockPos p, net.minecraft.util.RandomSource r) { if (r.nextInt(4) == 0) l.addParticle(ParticleTypes.REVERSE_PORTAL, p.getX() + .3 + r.nextDouble() * .4, p.getY() + .5, p.getZ() + .3 + r.nextDouble() * .4, 0, .08, 0); }
    }
    public static class PadBE extends BlockEntity {
        public String owner = "";
        public PadBE(BlockPos p, BlockState s) { super(Reg6.PAD_BE.get(), p, s); }
        public IItemHandler box() { return owner.isEmpty() || level == null || level.isClientSide ? null : new InvWrapper(RelayBox.of(level.getServer(), owner)); }
        void serverTick() {
            if (level.getGameTime() % 8 != 0) return; IItemHandler b = box(), to = b == null ? null : level.getCapability(Capabilities.ItemHandler.BLOCK, worldPosition.below(), Direction.UP); if (to == null) return;
            for (int k = 0, moved = 0; k < b.getSlots() && moved < 4; k++) { ItemStack s = b.getStackInSlot(k); if (s.isEmpty()) continue; int n = s.getCount(), rest = ItemHandlerHelper.insertItemStacked(to, s.copy(), false).getCount(); if (rest < n) { b.extractItem(k, n - rest, false); moved++; } }
        }
        @Override protected void saveAdditional(CompoundTag t, HolderLookup.Provider r) { super.saveAdditional(t, r); t.putString("owner", owner); }
        @Override protected void loadAdditional(CompoundTag t, HolderLookup.Provider r) { super.loadAdditional(t, r); owner = t.getString("owner"); }
    }
}
