package com.daworld.ironstar.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.Tags;

/** Singing Quartz: hums when there is ore within four blocks, so it can be carried along and set down to listen */
public class QuartzBlock extends GrowthBlock {
    public QuartzBlock(Properties p) { super(p, 13); }
    @Override public void animateTick(BlockState s, Level l, BlockPos p, RandomSource r) {
        for (int k = 0; k < 24; k++) if (l.getBlockState(p.offset(r.nextInt(9) - 4, r.nextInt(9) - 4, r.nextInt(9) - 4)).is(Tags.Blocks.ORES)) {
            l.addParticle(ParticleTypes.NOTE, p.getX() + .3 + r.nextDouble() * .4, p.getY() + .9, p.getZ() + .3 + r.nextDouble() * .4, r.nextDouble(), 0, 0);
            if (r.nextInt(3) == 0) l.playLocalSound(p.getX() + .5, p.getY() + .5, p.getZ() + .5, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.BLOCKS, .7f, .7f + r.nextFloat() * .5f, false); return;
        }
    }
}
