package com.daworld.ironstar.world;

import com.daworld.ironstar.IronStar;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biome;

/**
 * What lies hidden under a chunk. Nothing is stored: a deposit is worked out from the world's seed, so every chunk has its own, old ones too.
 * The files are in data/ironstar/ironstar/deposit. The world is split into squares of "spacing" chunks; each may hold one field, rich in the middle and thin at the edge.
 */
public final class Deposits {
    public static final ResourceKey<Registry<Type>> KEY = ResourceKey.createRegistryKey(IronStar.rl("deposit"));
    public static final ResourceLocation SHALLOW_OIL = IronStar.rl("shallow_oil"), GAS = IronStar.rl("natural_gas"), PRESSIUM = IronStar.rl("pressium"), DUSKIUM = IronStar.rl("duskium"), OFFSHORE = IronStar.rl("offshore_oil"), BELT = IronStar.rl("belt_seam"), SHALE = IronStar.rl("shale"), FAULT = IronStar.rl("belt_fault");

    /** amounts are buckets, or pieces of ore, in one chunk at the middle of the field */
    public record Type(HolderSet<Biome> biomes, int spacing, float chance, float smallest, float largest, int least, int most, int depth) {
        public static final Codec<Type> CODEC = RecordCodecBuilder.create(i -> i.group(
                RegistryCodecs.homogeneousList(Registries.BIOME).fieldOf("biomes").forGetter(Type::biomes), Codec.intRange(2, 512).fieldOf("spacing").forGetter(Type::spacing), Codec.floatRange(0, 1).fieldOf("chance").forGetter(Type::chance),
                Codec.floatRange(.5f, 64).fieldOf("smallest").forGetter(Type::smallest), Codec.floatRange(.5f, 64).fieldOf("largest").forGetter(Type::largest),
                Codec.intRange(1, 100_000_000).fieldOf("least").forGetter(Type::least), Codec.intRange(1, 100_000_000).fieldOf("most").forGetter(Type::most), Codec.INT.fieldOf("depth").forGetter(Type::depth)).apply(i, Type::new));
    }

    private static long mix(long z) { z = (z ^ z >>> 30) * 0xBF58476D1CE4E5B9L; z = (z ^ z >>> 27) * 0x94D049BB133111EBL; return z ^ z >>> 31; }
    private static float roll(long h, int n) { return (mix(h + n * 0x9E3779B97F4A7C15L) >>> 40) / (float) (1 << 24); }

    public static Type type(ServerLevel l, ResourceLocation id) { return l.registryAccess().registryOrThrow(KEY).get(id); }
    /** what is still there: what a scanner tells and a rig can take */
    public static int left(ServerLevel l, ChunkPos c, ResourceLocation id) { return Math.max(0, amount(l, c, id) - Drawn.of(l).taken(id, c)); }
    /** what the chunk was made with, or 0 */
    public static int amount(ServerLevel l, ChunkPos c, ResourceLocation id) {
        Type t = type(l, id); if (t == null) return 0;
        int cx = Math.floorDiv(c.x, t.spacing), cz = Math.floorDiv(c.z, t.spacing); double best = 0;
        int reach = (int) Math.ceil(t.largest / t.spacing);
        for (int x = cx - reach; x <= cx + reach; x++) for (int z = cz - reach; z <= cz + reach; z++) {
            long h = mix(l.getSeed() ^ mix(id.toString().hashCode() * 0x632BE59BD9B4E019L + x * 341873128712L) + z * 132897987541L);
            if (roll(h, 1) >= t.chance) continue;
            double mx = (x + roll(h, 2)) * t.spacing, mz = (z + roll(h, 3)) * t.spacing, r = t.smallest + (t.largest - t.smallest) * roll(h, 4), d = Math.hypot(c.x + .5 - mx, c.z + .5 - mz) / r;
            if (d >= 1) continue;
            Holder<Biome> b = l.getUncachedNoiseBiome((int) Math.floor(mx * 4), 16, (int) Math.floor(mz * 4));
            if (t.biomes.contains(b)) best = Math.max(best, (t.least + (t.most - t.least) * (double) roll(h, 5)) * (1 - d * d * .85));
        }
        return (int) best;
    }
}
