package com.daworld.ironstar.block;

import com.daworld.ironstar.Reg;
import com.daworld.ironstar.machine.WinchBE;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** Hangs a line of its own straight down, and pulls whoever climbs it up fast while it has power. */
public class WinchBlock extends BenchBlock implements EntityBlock {
    public static final int LONG = 64;
    public WinchBlock(Properties p) { super(p); }
    @Override protected net.minecraft.world.phys.shapes.VoxelShape getShape(BlockState s, net.minecraft.world.level.BlockGetter l, BlockPos p, net.minecraft.world.phys.shapes.CollisionContext c) { return net.minecraft.world.phys.shapes.Shapes.block(); }
    @Override public BlockEntity newBlockEntity(BlockPos p, BlockState s) { return new WinchBE(p, s); }
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level l, BlockState s, BlockEntityType<T> t) { return (lv, p, st, be) -> { if (be instanceof WinchBE w) w.tick(); }; }
    @Override protected InteractionResult useWithoutItem(BlockState s, Level l, BlockPos p, Player pl, BlockHitResult hit) {
        if (l.isClientSide) return InteractionResult.SUCCESS;
        if (l.getBlockState(p.below()).is(Reg.LINE.get())) reel(l, p);
        else {
            int n = 0; BlockPos q = p.below(); for (; n < LONG && l.isInWorldBounds(q) && l.getBlockState(q).isAir() && l.mayInteract(pl, q); n++, q = q.below()) l.setBlock(q, Reg.LINE.get().defaultBlockState().setValue(LineBlock.WINCH, true), UPDATE_ALL);
            if (n == 0) { pl.displayClientMessage(net.minecraft.network.chat.Component.translatable("ironstar.winch.room"), true); return InteractionResult.CONSUME; }
        }
        l.playSound(null, p, SoundEvents.CHAIN_PLACE, SoundSource.BLOCKS, 1, .7f); return InteractionResult.CONSUME;
    }
    /** its line is its own, so it goes back in and doesn't drop */
    private static void reel(Level l, BlockPos p) { int n = 0; while (n < LONG && l.getBlockState(p.below(n + 1)).is(Reg.LINE.get()) && l.getBlockState(p.below(n + 1)).getValue(LineBlock.WINCH)) n++; for (; n > 0; n--) l.setBlock(p.below(n), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), UPDATE_ALL); }
    @Override protected void onRemove(BlockState s, Level l, BlockPos p, BlockState now, boolean moved) { if (!s.is(now.getBlock()) && !l.isClientSide) reel(l, p); super.onRemove(s, l, p, now, moved); }
}
