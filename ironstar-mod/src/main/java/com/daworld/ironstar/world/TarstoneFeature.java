package com.daworld.ironstar.world;

import com.daworld.ironstar.Reg;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/** A lump of black rock breaking the surface, only where shallow oil lies below: the sign to look for without a scanner. */
public final class TarstoneFeature extends Feature<NoneFeatureConfiguration> {
    public TarstoneFeature(Codec<NoneFeatureConfiguration> c) { super(c); }
    @Override public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> c) {
        WorldGenLevel l = c.level();
        return Deposits.amount(l.getLevel(), new ChunkPos(c.origin()), Deposits.SHALLOW_OIL) > 0 && lump(l, c.origin().below(), c.random());
    }
    public static boolean lump(WorldGenLevel l, BlockPos mid, RandomSource r) {
        double a = 1.6 + r.nextDouble() * 1.6, b = 1.6 + r.nextDouble() * 1.2, h = 1.6 + r.nextDouble(); int n = 0;
        for (BlockPos p : BlockPos.betweenClosed(mid.offset(-4, -4, -4), mid.offset(4, 2, 4))) {
            double x = p.getX() - mid.getX(), y = p.getY() - mid.getY() + 1, z = p.getZ() - mid.getZ();
            if (x * x / (a * a) + y * y / (h * h) + z * z / (b * b) > 1 - r.nextDouble() * .3) continue;
            var s = l.getBlockState(p);
            if (s.is(Reg.Tags.POOL_GROUND) || p.getY() > mid.getY() && s.canBeReplaced() && s.getFluidState().isEmpty() && !l.getBlockState(p.below()).canBeReplaced()) { l.setBlock(p, Reg.STONE.get("tarstone").get().defaultBlockState(), Block.UPDATE_CLIENTS); n++; }
        }
        return n > 0;
    }
}
