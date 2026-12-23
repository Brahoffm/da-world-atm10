package com.daworld.ironstar.block;

import com.daworld.ironstar.machine.Rig;
import com.daworld.ironstar.machine.RigBE;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.fluids.FluidUtil;

/** The Field Controller: pick a plan in its window and it raises the rig round itself. */
public class RigBlock extends Block implements EntityBlock {
    public static final EnumProperty<Rig> RIG = EnumProperty.create("rig", Rig.class);
    public RigBlock(Properties p) { super(p); registerDefaultState(defaultBlockState().setValue(HeatBlock.FACING, Direction.NORTH).setValue(HeatBlock.LIT, false).setValue(RIG, Rig.NONE)); }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(HeatBlock.FACING, HeatBlock.LIT, RIG); }
    @Override public BlockState getStateForPlacement(BlockPlaceContext c) { return defaultBlockState().setValue(HeatBlock.FACING, c.getHorizontalDirection().getOpposite()); }
    @Override protected BlockState rotate(BlockState s, Rotation r) { return s.setValue(HeatBlock.FACING, r.rotate(s.getValue(HeatBlock.FACING))); }
    @Override protected BlockState mirror(BlockState s, Mirror m) { return s.rotate(m.getRotation(s.getValue(HeatBlock.FACING))); }
    @Override protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return s.getValue(RIG) == Rig.NONE ? Shapes.block() : s.getValue(RIG).shape(1, s.getValue(HeatBlock.FACING)); }
    @Override public BlockEntity newBlockEntity(BlockPos p, BlockState s) { return new RigBE(p, s); }
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level l, BlockState s, BlockEntityType<T> t) { return (lv, p, st, be) -> { if (be instanceof RigBE r) { if (lv.isClientSide) r.clientTick(); else r.serverTick(); } }; }
    static ItemInteractionResult pour(ItemStack st, Level l, Player pl, InteractionHand h, RigBE r) {
        if (FluidUtil.getFluidHandler(st.copyWithCount(1)).isEmpty()) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!l.isClientSide) FluidUtil.interactWithFluidHandler(pl, h, r.all); return ItemInteractionResult.sidedSuccess(l.isClientSide);
    }
    static InteractionResult open(Level l, Player pl, RigBE r) { if (pl instanceof ServerPlayer sp) sp.openMenu(r, r.getBlockPos()); return InteractionResult.sidedSuccess(l.isClientSide); }
    @Override protected ItemInteractionResult useItemOn(ItemStack st, BlockState s, Level l, BlockPos p, Player pl, InteractionHand h, BlockHitResult hit) { return l.getBlockEntity(p) instanceof RigBE r && r.rig() != null ? pour(st, l, pl, h, r) : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION; }
    @Override protected InteractionResult useWithoutItem(BlockState s, Level l, BlockPos p, Player pl, BlockHitResult hit) { return l.getBlockEntity(p) instanceof RigBE r ? open(l, pl, r) : InteractionResult.PASS; }
    @Override protected void onRemove(BlockState s, Level l, BlockPos p, BlockState now, boolean moved) { if (!s.is(now.getBlock()) && !l.isClientSide && l.getBlockEntity(p) instanceof RigBE r) { r.broken(); r.dropAll(); } super.onRemove(s, l, p, now, moved); }
    @Override protected boolean hasAnalogOutputSignal(BlockState s) { return true; }
    @Override protected int getAnalogOutputSignal(BlockState s, Level l, BlockPos p) { return l.getBlockEntity(p) instanceof RigBE r ? r.signal() : 0; }
    @Override public void animateTick(BlockState s, Level l, BlockPos p, RandomSource r) {
        if (s.getValue(HeatBlock.LIT) && r.nextInt(5) == 0) l.playLocalSound(p.getX() + .5, p.getY() + 2, p.getZ() + .5, s.getValue(RIG) == Rig.PUMPJACK ? SoundEvents.PISTON_EXTEND : SoundEvents.GRINDSTONE_USE, SoundSource.BLOCKS, .25f, s.getValue(RIG) == Rig.PUMPJACK ? .5f : .6f, false);
    }
}
