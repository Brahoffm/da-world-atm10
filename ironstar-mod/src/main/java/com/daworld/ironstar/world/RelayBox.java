package com.daworld.ironstar.world;

import com.daworld.ironstar.IronStar;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.Map;

/** What a Relay Room has sent and nobody has fetched yet: one box for each player, the same at every Relay Pad of theirs, in any dimension. */
public final class RelayBox extends SavedData {
    public static final int SLOTS = 54;
    private final Map<String, SimpleContainer> all = new HashMap<>();
    private static RelayBox of(MinecraftServer s) { return s.overworld().getDataStorage().computeIfAbsent(new Factory<>(RelayBox::new, RelayBox::load), IronStar.MODID + "_relay"); }
    public static SimpleContainer of(MinecraftServer s, String owner) { RelayBox b = of(s); return b.all.computeIfAbsent(owner, k -> b.box()); }
    private SimpleContainer box() { SimpleContainer c = new SimpleContainer(SLOTS); c.addListener(q -> setDirty()); return c; }
    private static RelayBox load(CompoundTag t, HolderLookup.Provider r) { RelayBox b = new RelayBox(); for (String k : t.getAllKeys()) { SimpleContainer c = b.box(); net.minecraft.core.NonNullList<net.minecraft.world.item.ItemStack> l = net.minecraft.core.NonNullList.withSize(SLOTS, net.minecraft.world.item.ItemStack.EMPTY); net.minecraft.world.ContainerHelper.loadAllItems(t.getCompound(k), l, r); for (int i = 0; i < SLOTS; i++) c.setItem(i, l.get(i)); b.all.put(k, c); } b.setDirty(false); return b; }
    @Override public CompoundTag save(CompoundTag t, HolderLookup.Provider r) { all.forEach((k, c) -> { CompoundTag q = new CompoundTag(); net.minecraft.world.ContainerHelper.saveAllItems(q, c.getItems(), r); t.put(k, q); }); return t; }
}
