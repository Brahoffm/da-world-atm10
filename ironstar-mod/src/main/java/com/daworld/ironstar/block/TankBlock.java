package com.daworld.ironstar.block;

import com.daworld.ironstar.machine.TankBE;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.fluids.FluidUtil;

/** Holds 16 buckets. A full box of them, up to 5x5x8, becomes one tank. */
public class TankBlock extends TransparentBlock implements EntityBlock {
    public TankBlock(Properties p) { super(p); }
    @Override public BlockEntity newBlockEntity(BlockPos p, BlockState s) { return new TankBE(p, s); }
    @Override protected void onPlace(BlockState s, Level l, BlockPos p, BlockState was, boolean moved) { super.onPlace(s, l, p, was, moved); if (!l.isClientSide && !was.is(this)) TankBE.join(l, p); }
    @Override protected void onRemove(BlockState s, Level l, BlockPos p, BlockState now, boolean moved) { if (!s.is(now.getBlock()) && !l.isClientSide && l.getBlockEntity(p) instanceof TankBE t) t.leave(); super.onRemove(s, l, p, now, moved); }
    @Override protected ItemInteractionResult useItemOn(ItemStack st, BlockState s, Level l, BlockPos p, Player pl, InteractionHand h, BlockHitResult hit) {
        if (!(l.getBlockEntity(p) instanceof TankBE t) || FluidUtil.getFluidHandler(st.copyWithCount(1)).isEmpty()) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!l.isClientSide) FluidUtil.interactWithFluidHandler(pl, h, t.head().tank); return ItemInteractionResult.sidedSuccess(l.isClientSide);
    }
    @Override protected boolean hasAnalogOutputSignal(BlockState s) { return true; }
    @Override protected int getAnalogOutputSignal(BlockState s, Level l, BlockPos p) { return l.getBlockEntity(p) instanceof TankBE t ? (int) Math.ceil(15.0 * t.head().tank.getFluidAmount() / t.head().tank.getCapacity()) : 0; }
    @Override public int getLightEmission(BlockState s, net.minecraft.world.level.BlockGetter l, BlockPos p) { return 0; }
}
