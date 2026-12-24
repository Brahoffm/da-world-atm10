package com.daworld.startouched.ship;

import com.daworld.startouched.Reg;
import com.mojang.serialization.*;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.*;

import java.util.Optional;

/** The ship: hangs at a fixed height, and only where nothing reaches up to it. */
public final class ShipStructure extends Structure {
    public static final MapCodec<ShipStructure> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(settingsCodec(i), Codec.INT.fieldOf("height").forGetter(s -> s.height), Codec.INT.optionalFieldOf("away_from_middle", 0).forGetter(s -> s.away), Codec.BOOL.fieldOf("in_belt").forGetter(s -> s.belt)).apply(i, ShipStructure::new));
    public final int height, away; public final boolean belt;
    public ShipStructure(StructureSettings s, int height, int away, boolean belt) { super(s); this.height = height; this.away = away; this.belt = belt; }
    public BlockPos middle(ChunkPos c) { return new BlockPos(c.getMiddleBlockX(), height, c.getMiddleBlockZ()); }
    @Override protected Optional<GenerationStub> findGenerationPoint(GenerationContext c) {
        BlockPos m = middle(c.chunkPos()); if ((double) m.getX() * m.getX() + (double) m.getZ() * m.getZ() < (double) away * away) return Optional.empty(); Rotation r = Rotation.getRandom(c.random()); BoundingBox b = ShipPlan.box(m, r); if (b.minY() < c.heightAccessor().getMinBuildHeight() || b.maxY() >= c.heightAccessor().getMaxBuildHeight()) return Optional.empty();
        // the ground, looked at every 12 blocks or so, has to stay below the ship
        for (int i = 0; i <= 12; i++) for (int k = 0; k <= 12; k++) { int x = b.minX() + (b.maxX() - b.minX()) * i / 12, z = b.minZ() + (b.maxZ() - b.minZ()) * k / 12; if (c.chunkGenerator().getFirstOccupiedHeight(x, z, Heightmap.Types.WORLD_SURFACE_WG, c.heightAccessor(), c.randomState()) >= b.minY()) return Optional.empty(); }
        return Optional.of(new GenerationStub(m, p -> p.addPiece(new ShipPiece(m, r, belt))));
    }
    @Override public StructureType<?> type() { return Reg.SHIP_TYPE.get(); }
}
