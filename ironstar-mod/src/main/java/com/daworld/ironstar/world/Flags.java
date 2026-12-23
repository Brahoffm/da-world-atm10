package com.daworld.ironstar.world;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** where the Signal Flags of one dimension stand */
public final class Flags extends SavedData {
    public record Flag(BlockPos at, String name) { }
    private final Map<BlockPos, String> all = new HashMap<>();
    public static Flags of(ServerLevel l) { return l.getDataStorage().computeIfAbsent(new Factory<>(Flags::new, Flags::load), "ironstar_flags"); }
    static Flags load(CompoundTag t, HolderLookup.Provider r) {
        Flags f = new Flags(); for (Tag e : t.getList("flags", Tag.TAG_COMPOUND)) { CompoundTag c = (CompoundTag) e; f.all.put(BlockPos.of(c.getLong("at")), c.getString("name")); } return f;
    }
    @Override public CompoundTag save(CompoundTag t, HolderLookup.Provider r) {
        ListTag l = new ListTag(); all.forEach((p, n) -> { CompoundTag c = new CompoundTag(); c.putLong("at", p.asLong()); c.putString("name", n); l.add(c); }); t.put("flags", l); return t;
    }
    public void put(BlockPos p, String n) { all.put(p.immutable(), n.length() > 40 ? n.substring(0, 40) : n); setDirty(); }
    public void remove(BlockPos p) { if (all.remove(p) != null) setDirty(); }
    public List<Flag> near(ChunkPos c, int r) {
        List<Flag> out = new ArrayList<>();
        all.forEach((p, n) -> { if (out.size() < 64 && Math.abs((p.getX() >> 4) - c.x) <= r && Math.abs((p.getZ() >> 4) - c.z) <= r) out.add(new Flag(p, n)); }); return out;
    }
}
