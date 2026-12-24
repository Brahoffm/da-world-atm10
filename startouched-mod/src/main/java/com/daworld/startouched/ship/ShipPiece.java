package com.daworld.startouched.ship;

import com.daworld.startouched.Reg;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.*;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;

/** the whole ship; each chunk builds its own part of it */
public final class ShipPiece extends StructurePiece {
    private final BlockPos mid; private final Rotation turn; private final boolean belt;
    public ShipPiece(BlockPos mid, Rotation turn, boolean belt) { super(Reg.SHIP_PIECE.get(), 0, ShipPlan.box(mid, turn)); this.mid = mid; this.turn = turn; this.belt = belt; }
    public ShipPiece(CompoundTag t) { super(Reg.SHIP_PIECE.get(), t); mid = BlockPos.of(t.getLong("mid")); turn = Rotation.values()[t.getByte("turn") & 3]; belt = t.getBoolean("belt"); }
    @Override protected void addAdditionalSaveData(StructurePieceSerializationContext c, CompoundTag t) { t.putLong("mid", mid.asLong()); t.putByte("turn", (byte) turn.ordinal()); t.putBoolean("belt", belt); }
    @Override public void postProcess(WorldGenLevel l, StructureManager m, ChunkGenerator g, RandomSource r, BoundingBox box, ChunkPos c, BlockPos p) { build(l, mid, turn, belt, c, box); }
    static void build(LevelAccessor l, BlockPos mid, Rotation turn, boolean belt, ChunkPos c, BoundingBox box) {
        for (var q : ShipPlan.cells(turn, belt ? 'b' : 'e', c.x - (mid.getX() >> 4), c.z - (mid.getZ() >> 4))) { BlockPos at = mid.offset(q.at()); if (box != null && !box.isInside(at)) continue; BlockState s = q.state(); if (s.isAir() && l.isEmptyBlock(at)) continue; l.setBlock(at, s, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE); }
    }
    /** puts a whole ship into a world that already stands; for tests and pictures. The middle has to be the eighth block of its chunk */
    public static void place(LevelAccessor l, BlockPos mid, Rotation turn, boolean belt) { BoundingBox b = ShipPlan.box(mid, turn); for (int x = b.minX() >> 4; x <= b.maxX() >> 4; x++) for (int z = b.minZ() >> 4; z <= b.maxZ() >> 4; z++) { l.getChunk(x, z); build(l, mid, turn, belt, new ChunkPos(x, z), null); } }
}
