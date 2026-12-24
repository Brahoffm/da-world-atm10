package com.daworld.startouched.oru;

import com.daworld.startouched.*;
import com.daworld.startouched.forge.*;
import com.daworld.startouched.power.Touch;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.items.ItemHandlerHelper;

import java.util.*;

/** Weapons that are being worked on, by owner. They are written down here the moment they leave their owner's hands, so a crash or a broken forge can't lose them: whoever is owed one gets it when they next come in. */
public final class Keep extends SavedData {
    private final Map<UUID, List<ItemStack>> all = new HashMap<>();
    public static Keep of(MinecraftServer s) { return s.overworld().getDataStorage().computeIfAbsent(new Factory<>(Keep::new, Keep::load), StarTouched.MODID + "_keep"); }
    private static Keep load(CompoundTag t, HolderLookup.Provider r) { Keep k = new Keep(); for (String u : t.getAllKeys()) { List<ItemStack> l = new ArrayList<>(); for (Tag i : t.getList(u, Tag.TAG_COMPOUND)) { ItemStack s = ItemStack.parseOptional(r, (CompoundTag) i); if (!s.isEmpty()) l.add(s); } if (!l.isEmpty()) k.all.put(UUID.fromString(u), l); } return k; }
    @Override public CompoundTag save(CompoundTag t, HolderLookup.Provider r) { all.forEach((u, l) -> { ListTag q = new ListTag(); for (ItemStack s : l) q.add(s.save(r)); t.put(u.toString(), q); }); return t; }
    public void put(UUID who, ItemStack s) { all.computeIfAbsent(who, k -> new ArrayList<>()).add(s.copy()); setDirty(); }
    public int owed(UUID who) { return all.getOrDefault(who, List.of()).size(); }

    /** hands a player what they are owed: into the window they are still looking at, or into their bag. Not here means later */
    public static void give(MinecraftServer srv, UUID who, ForgeBE from) {
        Keep k = of(srv); ServerPlayer p = who == null ? null : srv.getPlayerList().getPlayer(who); if (p == null || !p.isAlive()) return; List<ItemStack> l = k.all.remove(who); if (l == null) return; k.setDirty();
        for (ItemStack s : l) { Story.of(p).touched(p, Touch.of(s)); if (from != null && p.containerMenu instanceof ForgeMenu m && m.forge() == from && m.weapon().isEmpty()) m.in.setItem(ForgeMenu.WEAPON, s); else ItemHandlerHelper.giveItemToPlayer(p, s); }
    }
    public static void init() { NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedInEvent e) -> { if (e.getEntity() instanceof ServerPlayer p) give(p.server, p.getUUID(), null); }); NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerRespawnEvent e) -> { if (e.getEntity() instanceof ServerPlayer p) give(p.server, p.getUUID(), null); }); }
}
