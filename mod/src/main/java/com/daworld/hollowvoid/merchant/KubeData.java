package com.daworld.hollowvoid.merchant;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.saveddata.SavedData;

import java.lang.reflect.Method;

/**
 * The data the KubeJS scripts already keep, so nothing is lost when the Merchant moves into the mod.
 *
 * KubeJS gives every entity and the server a "persistentData" tag of its own (saved under KubeJSPersistentData).
 * Players' sigils, rooms, titles, the Void Mantle and Voidrend purchases live there, and other scripts (the Event Horizon
 * menu, the Void Mantle) keep reading them. When KubeJS is installed this reads and writes those same tags; without
 * it (the dev client, GameTests) it falls back to NeoForge's persistent data and a saved-data file of the mod's own.
 */
public final class KubeData {
    private static Method entityGet, serverGet;
    private static boolean triedEntity, triedServer;

    private static CompoundTag call(Object o, boolean server) {
        try {
            if (server ? !triedServer : !triedEntity) {
                Method m = o.getClass().getMethod("kjs$getPersistentData");
                if (server) serverGet = m; else entityGet = m;
            }
        } catch (ReflectiveOperationException | RuntimeException e) { /* KubeJS not installed */ }
        if (server) triedServer = true; else triedEntity = true;
        Method m = server ? serverGet : entityGet;
        if (m == null) return null;
        try { return (CompoundTag) m.invoke(o); } catch (ReflectiveOperationException | RuntimeException e) { return null; }
    }

    /** a player's data: KubeJS's p.persistentData */
    public static CompoundTag player(ServerPlayer p) {
        CompoundTag t = call(p, false);
        if (t != null) return t;
        CompoundTag root = p.getPersistentData();
        if (!root.contains("dwquests")) root.put("dwquests", new CompoundTag());
        return root.getCompound("dwquests");
    }

    /** the server's data: KubeJS's server.persistentData */
    public static CompoundTag server(MinecraftServer s) {
        CompoundTag t = call(s, true);
        if (t != null) return t;
        Store st = s.overworld().getDataStorage().computeIfAbsent(new SavedData.Factory<>(Store::new, Store::load, null), "dwquests_hollow");
        st.setDirty();
        return st.tag;
    }

    static final class Store extends SavedData {
        CompoundTag tag = new CompoundTag();
        static Store load(CompoundTag t, HolderLookup.Provider p) { Store s = new Store(); s.tag = t.getCompound("data"); return s; }
        @Override public CompoundTag save(CompoundTag t, HolderLookup.Provider p) { t.put("data", tag); return t; }
    }
}
