package com.daworld.ironstar.world;

import com.daworld.ironstar.IronStar;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.Map;

/** What rigs have already taken out of each chunk's deposits. The deposits themselves are never stored, see {@link Deposits}. */
public final class Drawn extends SavedData {
    private final Map<ResourceLocation, Map<Long, Integer>> all = new HashMap<>();
    public static Drawn of(ServerLevel l) { return l.getDataStorage().computeIfAbsent(new Factory<>(Drawn::new, Drawn::load), IronStar.MODID + "_drawn"); }
    private static Drawn load(CompoundTag t, HolderLookup.Provider r) {
        Drawn d = new Drawn(); for (String k : t.getAllKeys()) { CompoundTag c = t.getCompound(k); long[] at = c.getLongArray("at"); int[] n = c.getIntArray("n"); Map<Long, Integer> m = new HashMap<>(); for (int i = 0; i < Math.min(at.length, n.length); i++) m.put(at[i], n[i]); ResourceLocation id = ResourceLocation.tryParse(k); if (id != null) d.all.put(id, m); } return d;
    }
    @Override public CompoundTag save(CompoundTag t, HolderLookup.Provider r) {
        all.forEach((k, m) -> { CompoundTag c = new CompoundTag(); c.putLongArray("at", m.keySet().stream().mapToLong(Long::longValue).toArray()); c.putIntArray("n", m.values().stream().mapToInt(Integer::intValue).toArray()); t.put(k.toString(), c); }); return t;
    }
    public int taken(ResourceLocation id, ChunkPos c) { return all.getOrDefault(id, Map.of()).getOrDefault(c.toLong(), 0); }
    public void take(ResourceLocation id, ChunkPos c, int n) { all.computeIfAbsent(id, k -> new HashMap<>()).merge(c.toLong(), n, Integer::sum); setDirty(); }
}
