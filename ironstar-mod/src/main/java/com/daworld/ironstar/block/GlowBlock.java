package com.daworld.ironstar.block;

import com.daworld.ironstar.item.Wearables;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.AirBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** the light that follows a Hard Hat. It stays until the wearer is two blocks on, when the next one is already lit, so walking doesn't flicker */
public class GlowBlock extends AirBlock {
    public static final int STAY = 12;
    public GlowBlock(Properties p) { super(p); }
    @Override protected void tick(BlockState s, ServerLevel l, BlockPos p, RandomSource r) {
        if (l.players().stream().anyMatch(pl -> Wearables.shining(pl) && Wearables.spot(pl).distManhattan(p) <= 1)) l.scheduleTick(p, this, STAY);
        else l.setBlock(p, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
    }
    /** a light left behind by a crash or a chunk that unloaded */
    @Override protected boolean isRandomlyTicking(BlockState s) { return true; }
    @Override protected void randomTick(BlockState s, ServerLevel l, BlockPos p, RandomSource r) { tick(s, l, p, r); }
}
