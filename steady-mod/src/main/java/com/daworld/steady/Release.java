package com.daworld.steady;

import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;

import java.io.*;
import java.lang.reflect.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * Lets go of closed worlds that other mods still hold on to. Where to look is listed in steadystar/holders.txt, found with tools/HeldWorlds.java.
 * A plain line empties the whole field, as it was before the first world; "in" empties only what belongs to the closed world inside it.
 * "drop" empties the field whatever is in it, "clear" empties the list or table in it (or the tables in the list) and keeps that; both only in the menu.
 * Only what belongs to a closed world is emptied; anything of a running one, and every other setting of a mod, stays as it is.
 */
final class Release {
    private static final int DEEP = 9;
    private static List<String> places; private static final Set<String> told = new HashSet<>();

    /** true for a world, server, creature, block or chunk whose world is over */
    static boolean over(Object o) {
        return switch (o) {
            case Level l -> Leaks.closed(l);
            case MinecraftServer s -> s.isStopped();
            case Entity e -> Leaks.closed(e.level());
            case BlockEntity b -> b.getLevel() != null && Leaks.closed(b.getLevel());
            case LevelChunk c -> Leaks.closed(c.getLevel());
            case Thread t -> t.getState() == Thread.State.TERMINATED;
            case net.neoforged.neoforge.event.server.ServerLifecycleEvent e -> e.getServer().isStopped();
            case null, default -> false;
        };
    }
    /** goes through the list; gives back how many places had something */
    static int run() {
        int n = 0;
        for (String line : places()) { boolean inside = line.startsWith("in "), clear = line.startsWith("clear "), drop = line.startsWith("drop "); String p = line.substring(line.indexOf(' ') + 1); try {
            int dot = p.lastIndexOf('.'); Class<?> c; try { c = Class.forName(p.substring(0, dot), false, Release.class.getClassLoader()); } catch (ClassNotFoundException | LinkageError gone) { continue; }
            Field f = field(c, p.substring(dot + 1)); if (f == null || !Modifier.isStatic(f.getModifiers())) { tell(p + " is not there any more"); continue; }
            f.setAccessible(true); Object v = f.get(null); int[] freed = {0}; if (v == null) continue;
            if (drop) { f.set(null, empty(f)); n++; continue; }
            if (clear) { if (v instanceof Map<?, ?> m) m.clear(); else if (v instanceof Collection<?> l) { boolean slots = !l.isEmpty(); for (Object e : l) slots &= e == null || e instanceof Map; if (!slots) l.clear(); else for (Object e : l) if (e instanceof Map<?, ?> m && !m.isEmpty()) m.clear();      /* a fixed number of slots with a table each: the slots stay */ } n++; continue; }
            if (over(v) | clean(v, 0, Collections.newSetFromMap(new IdentityHashMap<>()), freed) || freed[0] > 0 && !inside) { if (inside || Modifier.isFinal(f.getModifiers())) tell(p + " can't be emptied"); else { f.set(null, null); freed[0]++; } }
            if (freed[0] > 0) { n++; SteadyStar.LOG.debug("Steady Star: let go of a closed world in {}", p); }
        } catch (Throwable t) { tell(p + " is left alone, because of " + t); } }
        return n + listeners();
    }
    /** things that still listen to the game's events after their world is over */
    private static int listeners() {
        int n = 0;
        try {
            Object lists = get(net.neoforged.neoforge.common.NeoForge.EVENT_BUS, "listenerLists"); Set<Object> seen = Collections.newSetFromMap(new IdentityHashMap<>());
            for (Object list : List.copyOf(((Map<?, ?>) get(lists, "backingMap")).values())) {
                if (!(get(list, "listeners") instanceof java.util.concurrent.atomic.AtomicReference<?> r) || !(r.get() instanceof Object[] all)) continue;
                for (Object l : all) { Field f = l == null ? null : field(l.getClass(), "instance"); if (f == null) continue; f.setAccessible(true); Object who = f.get(l); int[] freed = {0}; if (who == null || who instanceof Class) continue; clean(who, DEEP - 6, seen, freed); if (freed[0] > 0) n++; }
            }
        } catch (Throwable t) { tell("listeners are left alone, because of " + t); }
        return n;
    }
    private static Object get(Object o, String n) throws ReflectiveOperationException { for (Class<?> c = o.getClass(); c != null; c = c.getSuperclass()) { Field f = field(c, n); if (f != null) { f.setAccessible(true); return f.get(o); } } throw new NoSuchFieldException(n); }

    /** the pictures of multiblocks in Immersive Engineering's manual are made once and keep the world of that moment. They get the one that is there now, or none in the menu */
    static void manual(Level now) {
        try {
            Class<?> c = Class.forName("blusunrize.immersiveengineering.client.manual.ManualElementMultiblock", false, Release.class.getClassLoader()); Field level = c.getDeclaredField("level"); level.setAccessible(true);
            Object book = Class.forName("blusunrize.immersiveengineering.api.ManualHelper", false, Release.class.getClassLoader()).getMethod("getManual").invoke(null); if (book == null) return;
            for (Object pair : (Collection<?>) get(book, "autoloadedEntries")) for (Object e : (Collection<?>) get(((com.mojang.datafixers.util.Pair<?, ?>) pair).getSecond(), "specialElements")) { Object made = get(e, "element"); try { made = get(made, "value"); } catch (NoSuchFieldException x) { continue; } if (c.isInstance(made)) level.set(made, now); }
        } catch (ClassNotFoundException none) { } catch (Throwable t) { tell("the engineer's manual is left alone, because of " + t); }
    }
    /** Athena keeps the text of every block's model file once the game has loaded, about half a gigabyte. It has a way to be told to stop */
    static void models() {
        try { Class.forName("earth.terrarium.athena.impl.loading.AthenaResourceLoader", false, Release.class.getClassLoader()).getMethod("setGetter", java.util.function.Function.class).invoke(null, (Object) null); }
        catch (ClassNotFoundException none) { } catch (Throwable t) { tell("Athena is left alone, because of " + t); }
    }
    private static void tell(String s) { if (told.add(s)) SteadyStar.LOG.warn("Steady Star: {}", s); }

    /** empties what is over inside `o`. True if something is left that could not be taken out, so that whoever holds `o` has to let go of it */
    private static boolean clean(Object o, int deep, Set<Object> seen, int[] freed) throws ReflectiveOperationException {
        if (o == null || deep > DEEP || !seen.add(o)) return false; boolean stuck = false;
        if (o instanceof Map<?, ?> m) {
            for (Iterator<? extends Map.Entry<?, ?>> i = m.entrySet().iterator(); i.hasNext(); ) { var e = i.next(); if (over(e.getKey()) || over(e.getValue()) || clean(e.getKey(), deep + 1, seen, freed) | clean(e.getValue(), deep + 1, seen, freed)) try { i.remove(); freed[0]++; } catch (UnsupportedOperationException x) { stuck = true; } } return stuck;
        }
        if (o instanceof Collection<?> l) {
            List<Object> out = new ArrayList<>(); for (Object e : l) if (over(e) || clean(e, deep + 1, seen, freed)) out.add(e); if (out.isEmpty()) return false;
            Set<Object> away = Collections.newSetFromMap(new IdentityHashMap<>()); away.addAll(out); try { l.removeIf(away::contains); freed[0] += out.size(); return false; } catch (UnsupportedOperationException x) { return true; }
        }
        Class<?> c = o.getClass(); if (o instanceof Object[] a) { for (int i = 0; i < a.length; i++) if (over(a[i]) || clean(a[i], deep + 1, seen, freed)) { a[i] = null; freed[0]++; } return false; }
        if (!ours(c)) return false;
        for (; c != null && ours(c); c = c.getSuperclass()) for (Field f : c.getDeclaredFields()) {
            if (Modifier.isStatic(f.getModifiers()) || f.getType().isPrimitive()) continue; Object v;
            try { f.setAccessible(true); v = f.get(o); } catch (InaccessibleObjectException x) { continue; }
            if (v == null || !(over(v) || clean(v, deep + 1, seen, freed))) continue;
            // what is fixed for good inside a record or a lambda can't be changed: then the whole of it has to go
            try { f.set(o, empty(f)); freed[0]++; } catch (IllegalAccessException x) { stuck = true; }
        }
        return stuck;
    }
    /** some are called without a look whether they are there: those get one that does nothing */
    private static Object empty(Field f) {
        Class<?> t = f.getType(); if (t == Runnable.class) return (Runnable) () -> { }; if (t == java.util.function.BooleanSupplier.class) return (java.util.function.BooleanSupplier) () -> false;
        return t == java.util.function.BiFunction.class ? (java.util.function.BiFunction<Object, Object, Object>) (a, b) -> Optional.empty() : null;
    }
    /** things of mods only: the game's own objects lead everywhere */
    private static boolean ours(Class<?> c) { String n = c.getName(); return !(c.isArray() || c.isEnum() || n.startsWith("java.") || n.startsWith("javax.") || n.startsWith("jdk.") || n.startsWith("sun.") || n.startsWith("net.minecraft.") || n.startsWith("com.mojang.") || n.startsWith("net.neoforged.") || n.startsWith("org.slf4j.") || n.startsWith("org.apache.")) || n.startsWith("net.minecraft.world.item.Item$TooltipContext"); }

    private static Field field(Class<?> c, String n) { for (Field f : c.getDeclaredFields()) if (f.getName().equals(n)) return f; return null; }
    private static List<String> places() {
        if (places != null) return places;
        try (var r = new BufferedReader(new InputStreamReader(Objects.requireNonNull(Release.class.getResourceAsStream("/steadystar/holders.txt")), StandardCharsets.UTF_8))) { places = r.lines().map(s -> s.replaceAll("#.*", "").strip()).filter(s -> !s.isEmpty()).toList(); }
        catch (Exception e) { places = List.of(); SteadyStar.LOG.error("Steady Star: its list is missing", e); }
        return places;
    }
}
