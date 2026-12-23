package com.daworld.ironstar.block;

import com.daworld.ironstar.Reg;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/** Swallows the sound of every block within eight blocks, other mods' machines too. The sounds are stopped in each player's own game. */
public class MufflerBlock extends Block implements EntityBlock {
    public static final int REACH = 8;
    /** the ones this player's game has loaded */
    public static final Set<BlockPos> NEAR = ConcurrentHashMap.newKeySet();
    public static boolean quiet(double x, double y, double z) { for (BlockPos p : NEAR) if (p.distToCenterSqr(x, y, z) < REACH * REACH) return true; return false; }
    public MufflerBlock(Properties p) { super(p); }
    @Override public BlockEntity newBlockEntity(BlockPos p, BlockState s) { return new Here(p, s); }
    public static class Here extends BlockEntity {
        public Here(BlockPos p, BlockState s) { super(Reg.MUFFLER_BE.get(), p, s); }
        @Override public void onLoad() { super.onLoad(); if (level.isClientSide) NEAR.add(worldPosition); }
        @Override public void setRemoved() { super.setRemoved(); if (level != null && level.isClientSide) NEAR.remove(worldPosition); }
    }
}
