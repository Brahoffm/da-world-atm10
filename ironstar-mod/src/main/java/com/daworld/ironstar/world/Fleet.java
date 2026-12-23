package com.daworld.ironstar.world;

import com.daworld.ironstar.machine.Big;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;

import java.util.*;

/** Every rig and works that is loaded, for the Control Room. */
public final class Fleet {
    private static final Map<Level, Set<Big>> ALL = new WeakHashMap<>();
    public static void add(Level l, Big b) { if (l != null && !l.isClientSide) ALL.computeIfAbsent(l, k -> Collections.newSetFromMap(new IdentityHashMap<>())).add(b); }
    public static void remove(Level l, Big b) { Set<Big> s = l == null || l.isClientSide ? null : ALL.get(l); if (s != null) s.remove(b); }
    /** the same player, or two players of one team */
    public static boolean friends(ServerLevel l, String a, String b) { if (a.equals(b)) return true; var s = l.getScoreboard(); var t = s.getPlayersTeam(a); return t != null && t == s.getPlayersTeam(b); }
    public static List<Big> of(ServerLevel l, Big room) { return ALL.getOrDefault(l, Set.of()).stream().filter(b -> b != room && b.plan() != null && !(b instanceof com.daworld.ironstar.machine.RoomBE) && friends(l, room.owner(), b.owner())).sorted(Comparator.comparing((Big b) -> b.plan().id()).thenComparingLong(b -> b.at().asLong())).limit(64).toList(); }
    /** the loaded works of one kind, whoever owns them */
    public static <T extends Big> List<T> kind(Level l, Class<T> c) { return ALL.getOrDefault(l, Set.of()).stream().filter(c::isInstance).map(c::cast).toList(); }
    public static void clear() { ALL.clear(); }
}
