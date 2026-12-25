package com.daworld.stellarores;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/** A crater with what is left of a star in it: meteorite, ores of the Shattered Belt, and a glowing heart. */
public class FallenStar extends Feature<NoneFeatureConfiguration> {
    /** the ores in one, the common ones more than once */
    private static final String[] ORES = {"nickel", "nickel", "nickel", "osmium", "osmium", "osmium", "uranium", "platinum", "platinum", "iridium"};
    public FallenStar() { super(NoneFeatureConfiguration.CODEC); }

    private static boolean ground(BlockState s) { return s.is(BlockTags.OVERWORLD_CARVER_REPLACEABLES) || s.is(BlockTags.DIRT) || s.is(BlockTags.SAND) || s.is(Blocks.GRAVEL) || s.is(Blocks.SNOW_BLOCK); }
    private static int top(WorldGenLevel l, int x, int z) { return l.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z) - 1; }

    @Override public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> c) {
        WorldGenLevel l = c.level(); RandomSource r = c.random(); BlockPos o = c.origin(); int R = 5 + r.nextInt(3), y0 = top(l, o.getX(), o.getZ());
        // dry, fairly even ground only
        int low = y0, high = y0;
        for (int dx = -R; dx <= R; dx += R) for (int dz = -R; dz <= R; dz += R) {
            int x = o.getX() + dx, z = o.getZ() + dz, y = top(l, x, z); low = Math.min(low, y); high = Math.max(high, y);
            if (!l.getFluidState(new BlockPos(x, y + 1, z)).isEmpty() || !ground(l.getBlockState(new BlockPos(x, y, z)))) return false;
        }
        if (high - low > 5 || low - 8 < l.getMinBuildHeight()) return false;
        int base = (low + high) / 2, deep = 2 + R / 3; BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int dx = -R - 2; dx <= R + 2; dx++) for (int dz = -R - 2; dz <= R + 2; dz++) {
            double d = Math.sqrt(dx * dx + dz * dz) + (r.nextDouble() - .5) * .7; int x = o.getX() + dx, z = o.getZ() + dz, y = top(l, x, z);
            if (d <= R) {
                int floor = Math.min(y, base - (int) Math.round(deep * (1 - d * d / (R * R))));
                for (int k = y + 2; k > floor; k--) set(l, p.set(x, k, z), Blocks.AIR.defaultBlockState());
                set(l, p.set(x, floor, z), scorched(r, d / R)); if (r.nextInt(3) > 0) set(l, p.set(x, floor - 1, z), scorched(r, .4));
            } else if (d <= R + 1.6 && r.nextInt(5) > 0) { BlockState s = l.getBlockState(p.set(x, y, z)); if (ground(s)) { set(l, p.set(x, y + 1, z), r.nextInt(3) == 0 ? Blocks.COARSE_DIRT.defaultBlockState() : s); if (s.is(Blocks.GRASS_BLOCK)) set(l, p.set(x, y, z), Blocks.DIRT.defaultBlockState()); } }
        }
        // the star itself, half sunk into the middle
        BlockPos m = new BlockPos(o.getX(), base - deep + 1, o.getZ()); double size = 1.9 + r.nextDouble() * .7;
        for (BlockPos q : BlockPos.betweenClosed(m.offset(-3, -3, -3), m.offset(3, 3, 3))) {
            double d = Math.sqrt(q.distSqr(m)); if (d > size + (r.nextDouble() - .5) * .5) continue;
            set(l, q, d < .5 ? block("star_heart") : r.nextInt(5) < 2 ? block("belt_" + ORES[r.nextInt(ORES.length)] + "_ore") : block("meteorite"));
        }
        // sparks of light stay visible: leave the top open
        set(l, m.above(), Blocks.AIR.defaultBlockState()); for (int k = 2; k <= 3; k++) set(l, m.above(k), Blocks.AIR.defaultBlockState());
        return true;
    }
    private static BlockState block(String id) { return Reg.B.get(id).get().defaultBlockState(); }
    private static BlockState scorched(RandomSource r, double out) {
        int k = r.nextInt(12); Block b = out > .75 ? k < 7 ? Blocks.COARSE_DIRT : k < 10 ? Blocks.TUFF : Blocks.BLACKSTONE : k == 0 ? Blocks.MAGMA_BLOCK : k < 5 ? Blocks.BLACKSTONE : k < 9 ? Blocks.TUFF : Blocks.BASALT;
        return b.defaultBlockState();
    }
    private void set(WorldGenLevel l, BlockPos p, BlockState s) { if (!l.getBlockState(p).is(Blocks.BEDROCK) && l.getBlockEntity(p) == null) l.setBlock(p, s, 2); }
}
