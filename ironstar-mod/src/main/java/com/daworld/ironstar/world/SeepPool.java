package com.daworld.ironstar.world;

import com.daworld.ironstar.Reg;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

import java.util.HashSet;
import java.util.Set;

/** A small Seep pool sunk into the floor of a cave or a swamp, with its spring underneath and salt and fungus on the shore. Starts at the air above the floor. */
public final class SeepPool extends Feature<NoneFeatureConfiguration> {
    public SeepPool(Codec<NoneFeatureConfiguration> c) { super(c); }
    static boolean ground(WorldGenLevel l, BlockPos p) { return l.getBlockState(p).is(Reg.Tags.POOL_GROUND); }

    @Override public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> c) { return dig(c.level(), c.origin(), c.random()); }
    public static boolean dig(WorldGenLevel l, BlockPos at, RandomSource r) {
        BlockPos mid = at.below(); double rx = 1.8 + r.nextDouble() * 2, rz = 1.8 + r.nextDouble() * 2;
        Set<BlockPos> pool = new HashSet<>();
        for (int x = -4; x <= 4; x++) for (int z = -4; z <= 4; z++) {
            BlockPos p = mid.offset(x, 0, z); double d = x * x / (rx * rx) + z * z / (rz * rz);
            if (d < 1 - r.nextDouble() * .25 && ground(l, p) && ground(l, p.below()) && l.getBlockState(p.above()).isAir()) pool.add(p);
        }
        // only cells with a wall or more pool on every side, so that it can't run out
        for (boolean again = true; again; ) again = pool.removeIf(p -> { for (Direction d : Direction.Plane.HORIZONTAL) { BlockPos q = p.relative(d); if (!pool.contains(q) && !ground(l, q)) return true; } return false; });
        if (pool.size() < 6) return false;
        BlockPos deep = pool.stream().min(java.util.Comparator.<BlockPos>comparingDouble(p -> p.distSqr(mid)).thenComparing(p -> p.asLong())).get();
        for (BlockPos p : pool) { l.setBlock(p, Reg.SEEP.block().get().defaultBlockState(), Block.UPDATE_CLIENTS); if (r.nextInt(3) == 0) l.setBlock(p.below(), Blocks.MUD.defaultBlockState(), Block.UPDATE_CLIENTS); }
        l.setBlock(deep.below(), Reg.SPRING.get().defaultBlockState(), Block.UPDATE_CLIENTS);
        for (int x = -6; x <= 6; x++) for (int z = -6; z <= 6; z++) for (int y = 2; y >= -2; y--) {
            BlockPos p = mid.offset(x, y, z);
            if (pool.contains(p) || !ground(l, p) || !l.getBlockState(p.above()).isAir()) continue;
            boolean shore = pool.stream().anyMatch(q -> Math.abs(q.getX() - p.getX()) + Math.abs(q.getZ() - p.getZ()) <= 2 && Math.abs(q.getY() - p.getY()) <= 1);
            if (shore && r.nextInt(3) == 0 && l.getBlockState(p).isSolidRender(l, p)) l.setBlock(p, Blocks.MUD.defaultBlockState(), Block.UPDATE_CLIENTS);
            BlockState g = shore && r.nextInt(4) == 0 ? Reg.BOGSALT_CLUSTER.get().defaultBlockState() : r.nextInt(shore ? 7 : 16) == 0 ? Reg.BOGLIGHT.get().defaultBlockState() : null;
            if (g != null && g.canSurvive(l, p.above())) l.setBlock(p.above(), g, Block.UPDATE_CLIENTS);
            break;
        }
        return true;
    }
}
