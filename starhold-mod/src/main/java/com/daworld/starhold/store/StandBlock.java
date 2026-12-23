package com.daworld.starhold.store;

import com.daworld.starhold.Reg;
import com.daworld.starhold.Starhold;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.*;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/** Holds one singularity where everyone can see it. */
public class StandBlock extends BaseEntityBlock {
    public static final BooleanProperty FULL = BooleanProperty.create("full"); private static final VoxelShape SHAPE = Shapes.or(Block.box(2, 0, 2, 14, 4, 14), Block.box(5, 4, 5, 11, 9, 11), Block.box(3, 9, 3, 13, 12, 13));
    public StandBlock(Properties p) { super(p); registerDefaultState(defaultBlockState().setValue(FULL, false)); }
    @Override protected MapCodec<? extends BaseEntityBlock> codec() { return simpleCodec(StandBlock::new); }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(FULL); }
    @Override protected RenderShape getRenderShape(BlockState s) { return RenderShape.MODEL; }
    @Override protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return SHAPE; }
    @Override public BlockEntity newBlockEntity(BlockPos p, BlockState s) { return new StandBE(p, s); }
    @Override protected boolean hasAnalogOutputSignal(BlockState s) { return true; }
    @Override protected int getAnalogOutputSignal(BlockState s, Level l, BlockPos p) { return s.getValue(FULL) ? 15 : 0; }
    @Override protected ItemInteractionResult useItemOn(ItemStack st, BlockState s, Level l, BlockPos p, Player who, InteractionHand hand, BlockHitResult hit) {
        if (!(l.getBlockEntity(p) instanceof StandBE b) || !b.item().isEmpty()) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION; if (!st.is(Reg.SINGULARITIES)) { if (!l.isClientSide) who.displayClientMessage(Starhold.tr("stand.only"), true); return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION; }
        if (!l.isClientSide) b.set(who.hasInfiniteMaterials() ? st.copyWithCount(1) : st.split(1)); return ItemInteractionResult.sidedSuccess(l.isClientSide);
    }
    @Override protected InteractionResult useWithoutItem(BlockState s, Level l, BlockPos p, Player who, BlockHitResult hit) {
        if (!(l.getBlockEntity(p) instanceof StandBE b) || b.item().isEmpty()) return InteractionResult.PASS; if (!l.isClientSide) { ItemStack i = b.item(); b.set(ItemStack.EMPTY); ItemHandlerHelper.giveItemToPlayer(who, i); } return InteractionResult.sidedSuccess(l.isClientSide);
    }
    @Override protected void onRemove(BlockState s, Level l, BlockPos p, BlockState now, boolean moved) { if (!s.is(now.getBlock()) && l.getBlockEntity(p) instanceof StandBE b) Block.popResource(l, p, b.item()); super.onRemove(s, l, p, now, moved); }
    @Override public void animateTick(BlockState s, Level l, BlockPos p, RandomSource r) { if (s.getValue(FULL)) l.addParticle(ParticleTypes.PORTAL, p.getX() + .5, p.getY() + 1.1, p.getZ() + .5, (r.nextDouble() - .5) * 1.4, r.nextDouble() * .6 - .2, (r.nextDouble() - .5) * 1.4); }
}
