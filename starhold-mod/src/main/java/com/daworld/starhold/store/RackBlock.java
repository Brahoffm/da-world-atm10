package com.daworld.starhold.store;

import com.daworld.starhold.Starhold;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.items.ItemHandlerHelper;

public class RackBlock extends HorizontalDirectionalBlock implements EntityBlock {
    public RackBlock(Properties p) { super(p); registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH)); }
    @Override protected MapCodec<? extends HorizontalDirectionalBlock> codec() { return simpleCodec(RackBlock::new); }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(FACING); }
    @Override public BlockState getStateForPlacement(BlockPlaceContext c) { return defaultBlockState().setValue(FACING, c.getHorizontalDirection().getOpposite()); }
    @Override public BlockEntity newBlockEntity(BlockPos p, BlockState s) { return new RackBE(p, s); }
    @Override protected boolean hasAnalogOutputSignal(BlockState s) { return true; }
    @Override protected int getAnalogOutputSignal(BlockState s, Level l, BlockPos p) { return l.getBlockEntity(p) instanceof RackBE b && b.drum() != null ? DrumBlock.signal(b.tank) : 0; }
    @Override protected ItemInteractionResult useItemOn(ItemStack st, BlockState s, Level l, BlockPos p, Player who, InteractionHand hand, BlockHitResult hit) {
        if (!(l.getBlockEntity(p) instanceof RackBE b)) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (st.getItem() instanceof DrumItem && b.drum() == null) { if (!l.isClientSide) { b.put(st); if (!who.hasInfiniteMaterials()) st.shrink(1); l.playSound(null, p, SoundEvents.NETHERITE_BLOCK_PLACE, SoundSource.BLOCKS, .8f, 1.1f); } return ItemInteractionResult.sidedSuccess(l.isClientSide); }
        return b.drum() == null ? ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION : DrumBlock.pour(st, l, who, hand, b.tank);
    }
    /** what is in this one and in all of them; sneaking takes the drum out */
    @Override protected InteractionResult useWithoutItem(BlockState s, Level l, BlockPos p, Player who, BlockHitResult hit) {
        if (!(l.getBlockEntity(p) instanceof RackBE b)) return InteractionResult.PASS; if (l.isClientSide) return InteractionResult.SUCCESS;
        if (b.drum() == null) who.displayClientMessage(Starhold.tr("rack.empty"), true);
        else if (who.isShiftKeyDown()) { ItemHandlerHelper.giveItemToPlayer(who, b.take()); l.playSound(null, p, SoundEvents.NETHERITE_BLOCK_BREAK, SoundSource.BLOCKS, .7f, 1.2f); }
        else who.displayClientMessage(DrumItem.about(b.tank.getFluid(), b.tank.getCapacity(), b.tank.lock()).copy().append(Starhold.tr("rack.all", b.group().stream().filter(r -> r.drum() != null).count(), b.group().size())), true);
        return InteractionResult.CONSUME;
    }
    @Override protected void onRemove(BlockState s, Level l, BlockPos p, BlockState now, boolean moved) { if (!s.is(now.getBlock()) && l.getBlockEntity(p) instanceof RackBE b && b.drum() != null) Block.popResource(l, p, b.take()); super.onRemove(s, l, p, now, moved); }
}
