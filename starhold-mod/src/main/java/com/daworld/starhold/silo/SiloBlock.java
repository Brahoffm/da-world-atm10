package com.daworld.starhold.silo;

import com.daworld.starhold.*;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.*;
import net.neoforged.neoforge.fluids.FluidUtil;

import java.util.List;

/** The controller; the blocks a silo is made of are further down. */
public class SiloBlock extends HorizontalDirectionalBlock implements EntityBlock {
    public SiloBlock(Properties p) { super(p); registerDefaultState(defaultBlockState().setValue(FACING, Direction.SOUTH)); }
    @Override protected MapCodec<? extends HorizontalDirectionalBlock> codec() { return simpleCodec(SiloBlock::new); }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(FACING); }
    @Override public BlockState getStateForPlacement(BlockPlaceContext c) { return defaultBlockState().setValue(FACING, c.getHorizontalDirection().getOpposite()); }
    @Override public BlockEntity newBlockEntity(BlockPos p, BlockState s) { return new SiloBE(p, s); }
    @SuppressWarnings("unchecked") @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level l, BlockState s, BlockEntityType<T> t) { return l.isClientSide || t != Reg.SILO_BE.get() ? null : (BlockEntityTicker<T>) (BlockEntityTicker<SiloBE>) SiloBE::tick; }
    /** while its silo stands it can't be broken off */
    @Override protected float getDestroyProgress(BlockState s, Player w, BlockGetter l, BlockPos p) { return l.getBlockEntity(p) instanceof SiloBE b && b.begun() ? 0 : super.getDestroyProgress(s, w, l, p); }
    @Override public float getExplosionResistance(BlockState s, BlockGetter l, BlockPos p, Explosion e) { return l.getBlockEntity(p) instanceof SiloBE b && b.begun() ? 3_600_000 : super.getExplosionResistance(s, l, p, e); }
    @Override protected void onRemove(BlockState s, Level l, BlockPos p, BlockState now, boolean moved) { if (!s.is(now.getBlock()) && !l.isClientSide && l.getBlockEntity(p) instanceof SiloBE b) b.gone(); super.onRemove(s, l, p, now, moved); }
    @Override protected boolean hasAnalogOutputSignal(BlockState s) { return true; }
    @Override protected int getAnalogOutputSignal(BlockState s, Level l, BlockPos p) { return l.getBlockEntity(p) instanceof SiloBE b ? b.signal() : 0; }
    @Override protected ItemInteractionResult useItemOn(ItemStack st, BlockState s, Level l, BlockPos p, Player w, InteractionHand h, BlockHitResult hit) { return l.getBlockEntity(p) instanceof SiloBE b ? pour(st, l, w, h, b) : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION; }
    @Override protected InteractionResult useWithoutItem(BlockState s, Level l, BlockPos p, Player w, BlockHitResult hit) { return l.getBlockEntity(p) instanceof SiloBE b ? open(l, w, b) : InteractionResult.PASS; }
    /** buckets and drums are filled and emptied by hand anywhere on it */
    static ItemInteractionResult pour(ItemStack st, Level l, Player w, InteractionHand h, SiloBE b) {
        if (!b.stands() || st.isEmpty() || FluidUtil.getFluidHandler(st.copyWithCount(1)).isEmpty()) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION; if (l.isClientSide) return ItemInteractionResult.SUCCESS;
        var f = FluidUtil.getFluidContained(st.copyWithCount(1)).orElse(net.neoforged.neoforge.fluids.FluidStack.EMPTY); var bag = new net.neoforged.neoforge.items.wrapper.InvWrapper(w.getInventory());
        // what holds something is emptied, only what is empty is filled: a drum that is not quite full would otherwise take some more
        var done = f.isEmpty() ? FluidUtil.tryFillContainerAndStow(st, b.tank, bag, Integer.MAX_VALUE, w, true) : FluidUtil.tryEmptyContainerAndStow(st, b.tank, bag, Integer.MAX_VALUE, w, true); if (done.isSuccess()) w.setItemInHand(h, done.getResult()); else { if (!f.isEmpty() && !b.kind.takes(f)) w.displayClientMessage(Starhold.tr("silo.wrong", f.getHoverName(), Silo.right(f).title()), true); } return ItemInteractionResult.CONSUME;
    }
    static InteractionResult open(Level l, Player w, SiloBE b) { if (w instanceof ServerPlayer p) p.openMenu(b, b.getBlockPos()); return InteractionResult.sidedSuccess(l.isClientSide); }
    static boolean part(BlockState s) { return s.getBlock() instanceof Shell; }
    @Override public void appendHoverText(ItemStack s, Item.TooltipContext c, List<Component> l, TooltipFlag f) { var in = s.get(Reg.CONTENT.get()); if (in != null && !in.isEmpty()) l.add(Starhold.tr("silo.inside", in.copy().getHoverName(), String.format("%,d", in.getAmount() / 1000)).withColor(0xF2A33A)); l.add(Starhold.tr("silo.tip").withColor(0x93A0AA)); }

    /** any block of a silo. It has no state of its own: what is solid in it, and what it opens, it asks the silo. It can't be broken and drops nothing */
    public static class Shell extends Block {
        public Shell(Properties p) { super(p); }
        static SiloBE silo(BlockGetter l, BlockPos p) { return l instanceof Level v ? SiloBE.at(v, p) : null; }
        @Override protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { SiloBE b = silo(l, p); return b == null ? Shapes.block() : b.kind.shape(b.cellAt(p), b.facing()); }
        @Override protected VoxelShape getOcclusionShape(BlockState s, BlockGetter l, BlockPos p) { return Shapes.empty(); }
        @Override protected VoxelShape getVisualShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return Shapes.empty(); }
        @Override protected boolean propagatesSkylightDown(BlockState s, BlockGetter l, BlockPos p) { return true; }
        @Override protected float getShadeBrightness(BlockState s, BlockGetter l, BlockPos p) { return 1; }
        @Override protected ItemInteractionResult useItemOn(ItemStack st, BlockState s, Level l, BlockPos p, Player w, InteractionHand h, BlockHitResult hit) { SiloBE b = silo(l, p); return b == null ? ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION : pour(st, l, w, h, b); }
        @Override protected InteractionResult useWithoutItem(BlockState s, Level l, BlockPos p, Player w, BlockHitResult hit) { SiloBE b = silo(l, p); return b == null ? InteractionResult.PASS : open(l, w, b); }
        @Override public ItemStack getCloneItemStack(LevelReader l, BlockPos p, BlockState s) { return new ItemStack(Reg.SILO.get()); }
        /** one that is left over from a silo that is gone goes by itself */
        @Override protected void randomTick(BlockState s, net.minecraft.server.level.ServerLevel l, BlockPos p, net.minecraft.util.RandomSource r) { if (l.isAreaLoaded(p, 32) && silo(l, p) == null) l.removeBlock(p, false); }
    }
    /** one of the cells that carry the picture, each for the three blocks around it */
    public static class Frame extends Shell {
        public static final EnumProperty<Silo> KIND = EnumProperty.create("kind", Silo.class); public static final IntegerProperty PART = IntegerProperty.create("part", 0, Silo.PARTS - 1);
        public Frame(Properties p) { super(p); registerDefaultState(defaultBlockState().setValue(FACING, Direction.SOUTH).setValue(KIND, Silo.PLAIN).setValue(PART, 0)); }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(FACING, KIND, PART); }
    }
}
