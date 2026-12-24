package com.daworld.ironstar.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockMatchTest;

import java.util.List;
import java.util.Optional;

/**
 * All the ore in one kind of island of the Shattered Belt, from a list. Ore of a mod that isn't there is left out, so one list fits every pack.
 * Original work by Da World Inc., written for our own mining world; not taken from another mod.
 */
public final class LostOres extends Feature<LostOres.Config> {
    /** one ore: about how many veins in a chunk of solid rock, and how big they are */
    public record Vein(ResourceLocation ore, float count, int size) {
        static final Codec<Vein> CODEC = RecordCodecBuilder.create(i -> i.group(ResourceLocation.CODEC.fieldOf("ore").forGetter(Vein::ore), Codec.floatRange(0, 256).fieldOf("count").forGetter(Vein::count), Codec.intRange(1, 64).fieldOf("size").forGetter(Vein::size)).apply(i, Vein::new));
        public Optional<Block> block() { return BuiltInRegistries.BLOCK.getOptional(ore); }
    }
    public record Config(Block rock, int low, int high, List<Vein> veins) implements FeatureConfiguration {
        static final Codec<Config> CODEC = RecordCodecBuilder.create(i -> i.group(BuiltInRegistries.BLOCK.byNameCodec().fieldOf("rock").forGetter(Config::rock), Codec.INT.fieldOf("low").forGetter(Config::low), Codec.INT.fieldOf("high").forGetter(Config::high), Vein.CODEC.listOf().fieldOf("veins").forGetter(Config::veins)).apply(i, Config::new));
    }
    public LostOres() { super(Config.CODEC); }
    @Override public boolean place(FeaturePlaceContext<Config> c) {
        Config f = c.config(); var r = c.random(); var l = c.level(); int x = c.origin().getX() & ~15, z = c.origin().getZ() & ~15; boolean any = false;
        for (Vein v : f.veins) {
            Block b = v.block().orElse(null); if (b == null) continue; int n = (int) v.count; if (r.nextFloat() < v.count - n) n++; OreConfiguration ore = null;
            for (; n > 0; n--) {
                BlockPos p = new BlockPos(x + r.nextInt(16), f.low + r.nextInt(f.high - f.low), z + r.nextInt(16)); if (!l.getBlockState(p).is(f.rock)) continue;             // most of the Belt is empty
                if (ore == null) ore = new OreConfiguration(new BlockMatchTest(f.rock), b.defaultBlockState(), v.size); any |= Feature.ORE.place(ore, l, c.chunkGenerator(), r, p);
            }
        }
        return any;
    }
}
