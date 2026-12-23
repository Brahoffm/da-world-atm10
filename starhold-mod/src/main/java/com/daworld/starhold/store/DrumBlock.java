package com.daworld.starhold.store;

import com.daworld.starhold.Starhold;
import com.daworld.starhold.Tier;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.*;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

public class DrumBlock extends HorizontalDirectionalBlock implements EntityBlock {
    private static final VoxelShape SHAPE = Block.box(1, 0, 1, 15, 16, 15); public final Tier tier;
    public DrumBlock(Properties p, Tier t) { super(p); tier = t; registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH)); }
    @Override protected MapCodec<? extends HorizontalDirectionalBlock> codec() { return simpleCodec(p -> new DrumBlock(p, tier)); }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(FACING); }
    @Override public BlockState getStateForPlacement(BlockPlaceContext c) { return defaultBlockState().setValue(FACING, c.getHorizontalDirection().getOpposite()); }
    @Override protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return SHAPE; }
    @Override public BlockEntity newBlockEntity(BlockPos p, BlockState s) { return new DrumBE(p, s); }
    @Override protected boolean hasAnalogOutputSignal(BlockState s) { return true; }
    @Override protected int getAnalogOutputSignal(BlockState s, Level l, BlockPos p) { return l.getBlockEntity(p) instanceof DrumBE b ? signal(b.tank) : 0; }
    static int signal(FluidTank t) { return t.isEmpty() ? 0 : 1 + (int) (14L * t.getFluidAmount() / t.getCapacity()); }
    @Override protected ItemInteractionResult useItemOn(ItemStack st, BlockState s, Level l, BlockPos p, Player who, InteractionHand hand, BlockHitResult hit) { return l.getBlockEntity(p) instanceof DrumBE b ? pour(st, l, who, hand, b.tank) : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION; }
    /** buckets and other small vessels. A drum in hand is there to be placed */
    static ItemInteractionResult pour(ItemStack st, Level l, Player who, InteractionHand hand, DrumTank tank) {
        if (st.getItem() instanceof DrumItem || st.getCapability(Capabilities.FluidHandler.ITEM) == null) return st.getItem() instanceof DrumItem ? ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!l.isClientSide) FluidUtil.interactWithFluidHandler(who, hand, tank); return ItemInteractionResult.sidedSuccess(l.isClientSide);
    }
    /** a look at what is in it; sneaking locks it to that liquid, or lets go of it */
    @Override protected InteractionResult useWithoutItem(BlockState s, Level l, BlockPos p, Player who, BlockHitResult hit) {
        if (!(l.getBlockEntity(p) instanceof DrumBE b)) return InteractionResult.PASS; if (l.isClientSide) return InteractionResult.SUCCESS;
        if (who.isShiftKeyDown() && !b.tank.toggle()) who.displayClientMessage(Starhold.tr("drum.nothing"), true); else who.displayClientMessage(DrumItem.about(b.tank.getFluid(), tier.drum, b.tank.lock()), true); return InteractionResult.CONSUME;
    }
}
