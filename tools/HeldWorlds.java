import java.io.*;
import java.nio.*;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

/** Reads a memory snapshot (.hprof, 64 bit) and says who still holds on to closed worlds.
 *  java -Xmx6g tools/HeldWorlds.java file.hprof [rounds=40] [target=class ...] [cut=Class.field ...] [top] [why=class ...]
 *  why=class says who keeps the things of that class ("numbers" for plain number arrays): counts and MB for each owner, and no rounds.
 *  Each round it looks for the shortest way from the game to a world, prints it, cuts it there and looks again. Weak and soft references don't count. */
public class HeldWorlds {
    static final int SEG = 1 << 30; static MappedByteBuffer[] map; static long size;
    static int u1(long p) { return map[(int) (p >> 30)].get((int) (p & SEG - 1)) & 255; }
    static int u2(long p) { return u1(p) << 8 | u1(p + 1); }
    static int i4(long p) { int o = (int) (p & SEG - 1); return o <= SEG - 4 ? map[(int) (p >> 30)].getInt(o) : u2(p) << 16 | u2(p + 2); }
    static long i8(long p) { int o = (int) (p & SEG - 1); return o <= SEG - 8 ? map[(int) (p >> 30)].getLong(o) : (long) i4(p) << 32 | i4(p + 4) & 0xffffffffL; }
    static final int[] T = {0, 0, 8, 0, 1, 2, 4, 8, 1, 2, 4, 8};
    static class C { long id, sup; String name = "?"; long[] sId = {}; String[] sName = {}; int[] fOff = {}; String[] fName = {}; int own; int[] aOff; String[] aName; int weak = -1; long n, bytes; }
    static final Map<Long, C> classes = new HashMap<>(); static final Map<Long, String> str = new HashMap<>(); static final Map<Long, Long> nameOf = new HashMap<>();
    static long[] bits; static int[] rank; static long base; static int count; static long[] at; static int[] roots = new int[1 << 16]; static int nr;
    static long lo = Long.MAX_VALUE, hi;
    static int ix(long id) { if (id == 0) return -1; long s = id - base >> 3; if (s < 0 || s >> 6 >= bits.length) return -1; int w = (int) (s >> 6); long b = 1L << (s & 63); return (bits[w] & b) == 0 ? -1 : rank[w] + Long.bitCount(bits[w] & b - 1); }

    interface V { void root(long id); void obj(long id, long pos, int tag); }
    static void walk(V v, boolean first) {
        long p = 0; while (u1(p) != 0) p++; p += 13;
        while (p < size) {
            int tag = u1(p); long len = i4(p + 5) & 0xffffffffL, b = p + 9; p = b + len;
            if (first && tag == 1) { byte[] s = new byte[(int) len - 8]; for (int i = 0; i < s.length; i++) s[i] = (byte) u1(b + 8 + i); str.put(i8(b), new String(s, StandardCharsets.UTF_8)); }
            else if (first && tag == 2) nameOf.put(i8(b + 4), i8(b + 16));
            else if (tag == 0x0C || tag == 0x1C) for (long q = b; q < p; ) {
                int t = u1(q++); long id = i8(q);
                switch (t) {
                    case 0xFF, 5, 7 -> { v.root(id); q += 8; } case 1 -> { v.root(id); q += 16; } case 2, 3, 8 -> { v.root(id); q += 16; } case 4, 6 -> { v.root(id); q += 12; }
                    case 0x20 -> { v.obj(id, q, t); long r = q + 8 + 4 + 48 + 4; int n = u2(r); r += 2; for (int i = 0; i < n; i++) r += 3 + T[u1(r + 2)];
                        n = u2(r); r += 2; for (int i = 0; i < n; i++) r += 9 + T[u1(r + 8)]; n = u2(r); q = r + 2 + 9L * n; }
                    case 0x21 -> { v.obj(id, q, t); q += 24 + (i4(q + 20) & 0xffffffffL); }
                    case 0x22 -> { v.obj(id, q, t); q += 24 + 8L * i4(q + 12); }
                    case 0x23 -> { v.obj(id, q, t); q += 17 + (long) T[u1(q + 16)] * i4(q + 12); }
                    default -> throw new IllegalStateException("tag " + t + " at " + q);
                }
            }
        }
    }
    static void readClass(long id, long q) {
        C c = new C(); c.id = id; c.sup = i8(q + 12); long r = q + 64; int n = u2(r); r += 2; for (int i = 0; i < n; i++) r += 3 + T[u1(r + 2)];
        n = u2(r); r += 2; List<Long> v = new ArrayList<>(), vn = new ArrayList<>(); for (int i = 0; i < n; i++) { int t = u1(r + 8); if (t == 2) { v.add(i8(r + 9)); vn.add(i8(r)); } r += 9 + T[t]; }
        c.sId = v.stream().mapToLong(x -> x).toArray(); c.sName = vn.stream().map(str::get).toArray(String[]::new);
        n = u2(r); r += 2; int o = 0; List<Integer> f = new ArrayList<>(); List<String> fn = new ArrayList<>(); for (int i = 0; i < n; i++, r += 9) { int t = u1(r + 8); if (t == 2) { f.add(o); fn.add(str.get(i8(r))); } o += T[t]; }
        c.fOff = f.stream().mapToInt(x -> x).toArray(); c.fName = fn.toArray(String[]::new); c.own = o; classes.put(id, c);
    }
    static void all(C c) {
        if (c.aOff != null) return; List<Integer> o = new ArrayList<>(); List<String> n = new ArrayList<>(); int b = 0; boolean ref = is(c, "java.lang.ref.Reference");
        for (C k = c; k != null; k = classes.get(k.sup)) { for (int i = 0; i < k.fOff.length; i++) { if (ref && k.name.equals("java.lang.ref.Reference")) continue; o.add(b + k.fOff[i]); n.add(k.name + "." + k.fName[i]); } b += k.own; }
        c.aName = n.toArray(String[]::new); c.aOff = o.stream().mapToInt(x -> x).toArray();
    }
    static boolean is(C c, String n) { for (; c != null; c = classes.get(c.sup)) if (c.name.equals(n)) return true; return false; }
    static C classOf(int i) { long q = at[i]; int t = u1(q - 1); return t == 0x20 ? null : t == 0x21 ? classes.get(i8(q + 12)) : t == 0x22 ? classes.get(i8(q + 16)) : null; }
    static String name(int i) { long q = at[i]; int t = u1(q - 1); return t == 0x20 ? "class " + classes.get(i8(q)).name : t == 0x23 ? "numbers" : String.valueOf(classOf(i).name); }

    static int[] parent, queue; static Set<String> cuts = new HashSet<>();
    interface E { void to(int j, String edge); }
    static void edges(int i, E e) {
        long q = at[i]; switch (u1(q - 1)) {
            case 0x20 -> { C c = classes.get(i8(q)); for (int k = 0; k < c.sId.length; k++) { int j = ix(c.sId[k]); if (j >= 0 && (cuts.isEmpty() || !cuts.contains(c.name + "." + c.sName[k]))) e.to(j, c.name + "." + c.sName[k]); } int j = ix(i8(q + 20)); if (j >= 0) e.to(j, "<loader>"); j = ix(c.sup); if (j >= 0) e.to(j, "<super>"); }
            case 0x21 -> { C c = classes.get(i8(q + 12)); all(c); for (int k = 0; k < c.aOff.length; k++) { int j = ix(i8(q + 24 + c.aOff[k])); if (j >= 0 && !(cuts.contains(c.aName[k]))) e.to(j, c.aName[k]); } int j = ix(c.id); if (j >= 0) e.to(j, "<class>"); }
            case 0x22 -> { int n = i4(q + 12); for (int k = 0; k < n; k++) { int j = ix(i8(q + 24 + 8L * k)); if (j >= 0) e.to(j, "[" + k + "]"); } }
        }
    }
    static long sizeOf(int i) { long q = at[i]; return switch (u1(q - 1)) { case 0x21 -> 16 + i4(q + 20) / 8 * 5L; case 0x22 -> 16 + 4L * i4(q + 12); case 0x23 -> 16 + (long) T[u1(q + 16)] * i4(q + 12); default -> 0; }; }
    /** everything that can be reached; stops at `block`. Edge names are only made when a way is printed, but cuts need them, so names are kept made beforehand */
    static long search(BitSet block) {
        Arrays.fill(parent, -2); int h = 0, t = 0; long sum = 0;
        for (int k = 0; k < nr; k++) { int i = roots[k]; if (parent[i] == -2 && (block == null || !block.get(i))) { parent[i] = -1; queue[t++] = i; } }
        int[] tt = {t}; while (h < tt[0]) { int i = queue[h++]; sum += sizeOf(i); edges(i, (j, n) -> { if (parent[j] == -2 && (block == null || !block.get(j))) { parent[j] = i; queue[tt[0]++] = j; } }); }
        return sum;
    }
    /** the first few named fields on the shortest way from the game to each thing, added up */
    static void owners(Set<String> why) {
        int[] key = new int[count]; List<String> names = new ArrayList<>(List.of("?", "")); Map<String, Integer> id = new HashMap<>(Map.of("", 1)); int[] path = new int[1 << 20]; List<Map<String, Integer>> next = new ArrayList<>();
        Map<String, Map<Integer, long[]>> sum = new LinkedHashMap<>(); for (String w : why) sum.put(w, new HashMap<>());
        for (int i = 0; i < count; i++) {
            if (parent[i] == -2) continue; int t = u1(at[i] - 1); String n = t == 0x23 ? "numbers" : t == 0x20 ? null : name(i); var m = n == null ? null : sum.get(n); if (m == null) continue;
            int d = 0; int j = i; while (j >= 0 && key[j] == 0 && d < path.length) { path[d++] = j; j = parent[j]; }
            int k = j >= 0 ? key[j] : 1;
            while (d-- > 0) { int to = path[d], from = parent[to]; if (from >= 0 && u1(at[from] - 1) != 0x22) { String[] e = {null}; edges(from, (x, y) -> { if (x == to && e[0] == null) e[0] = y; }); String s = e[0]; int was = k; boolean st = u1(at[from] - 1) == 0x20;
                    if (s != null && s.charAt(0) != '<') { while (next.size() <= was) next.add(new HashMap<>()); k = next.get(was).computeIfAbsent(s, z -> { String have = names.get(was);
                        if (have.chars().filter(c -> c == '>').count() >= 4 || z.startsWith("java.") || z.startsWith("it.unimi") || z.startsWith("com.google.common")) return was;
                        String way = have + " > " + (st ? z : z.replaceAll("^(?:\\w+\\.)+(?=[A-Z][\\w$]*\\.)", "")); Integer had = id.get(way); if (had == null) { names.add(way); id.put(way, had = names.size() - 1); } return had; }); } } key[to] = k; }
            long[] v = m.computeIfAbsent(key[i], z -> new long[2]); v[0]++; v[1] += sizeOf(i);
        }
        sum.forEach((w, m) -> { System.out.println("\n" + w); m.entrySet().stream().sorted((x, y) -> Long.compare(y.getValue()[1], x.getValue()[1])).limit(22).forEach(e -> System.out.printf("%,12d %,7d MB %s%n", e.getValue()[0], e.getValue()[1] >> 20, names.get(e.getKey()))); });
    }
    public static void main(String[] a) throws Exception {
        long t0 = System.nanoTime(); int rounds = 40; boolean top = false; Set<String> want = new HashSet<>(), why = new LinkedHashSet<>();
        for (int i = 1; i < a.length; i++) { if (a[i].startsWith("rounds=")) rounds = Integer.parseInt(a[i].substring(7)); else if (a[i].startsWith("cut=")) cuts.add(a[i].substring(4)); else if (a[i].startsWith("target=")) want.add(a[i].substring(7)); else if (a[i].equals("top")) top = true; else if (a[i].startsWith("why=")) why.add(a[i].substring(4)); }
        if (want.isEmpty()) want.addAll(List.of("net.minecraft.client.multiplayer.ClientLevel", "net.minecraft.server.level.ServerLevel", "net.minecraft.client.server.IntegratedServer"));
        try (FileChannel ch = FileChannel.open(Path.of(a[0]))) { size = ch.size(); map = new MappedByteBuffer[(int) (size + SEG - 1 >> 30)]; for (int i = 0; i < map.length; i++) map[i] = ch.map(FileChannel.MapMode.READ_ONLY, (long) i << 30, Math.min(SEG, size - ((long) i << 30))); }
        List<long[]> cls = new ArrayList<>();
        walk(new V() { public void root(long id) { } public void obj(long id, long pos, int tag) { lo = Math.min(lo, id); hi = Math.max(hi, id); if (tag == 0x20) cls.add(new long[]{id, pos}); } }, true);
        for (long[] c : cls) readClass(c[0], c[1]); for (C c : classes.values()) { Long n = nameOf.get(c.id); if (n != null) c.name = str.get(n).replace('/', '.'); }
        base = lo & ~511L; bits = new long[(int) ((hi - base >> 9) + 1)];
        walk(new V() { public void root(long id) { } public void obj(long id, long pos, int tag) { long s = id - base >> 3; bits[(int) (s >> 6)] |= 1L << (s & 63); } }, false);
        rank = new int[bits.length]; for (int i = 0; i < bits.length; i++) { rank[i] = count; count += Long.bitCount(bits[i]); }
        at = new long[count]; parent = new int[count]; queue = new int[count];
        walk(new V() { public void root(long id) { int i = ix(id); if (i >= 0) { if (nr == roots.length) roots = Arrays.copyOf(roots, nr * 2); roots[nr++] = i; } } public void obj(long id, long pos, int tag) { at[ix(id)] = pos; } }, false);
        System.out.printf("%,d objects, %,d classes, read in %d s%n", count, classes.size(), (System.nanoTime() - t0) / 1_000_000_000);
        BitSet targets = new BitSet(); Map<String, Integer> levels = new TreeMap<>();
        for (int i = 0; i < count; i++) { C c = classOf(i); if (c == null) continue; if (top) { c.n++; c.bytes += sizeOf(i); } if (u1(at[i] - 1) == 0x21) { if (want.contains(c.name)) targets.set(i); if (is(c, "net.minecraft.world.level.Level")) levels.merge(c.name, 1, Integer::sum); } }
        System.out.println("worlds of every kind: " + levels);
        if (top) classes.values().stream().sorted((x, y) -> Long.compare(y.bytes, x.bytes)).limit(60).forEach(c -> System.out.printf("%,12d %,8d MB  %s%n", c.n, c.bytes >> 20, c.name));
        long with = search(null); int live = 0; for (int i = targets.nextSetBit(0); i >= 0; i = targets.nextSetBit(i + 1)) if (parent[i] != -2) live++; long without = search(targets);
        System.out.printf("held: %d of %d. In use %,d MB, without them %,d MB%n", live, targets.cardinality(), with >> 20, without >> 20);
        if (!why.isEmpty()) { search(null); owners(why); return; }
        for (int r = 1; r <= rounds; r++) {
            search(null); int left = 0; Map<String, List<String>> ways = new LinkedHashMap<>(); Map<String, Integer> hit = new HashMap<>();
            for (int i = targets.nextSetBit(0); i >= 0; i = targets.nextSetBit(i + 1)) {
                if (parent[i] == -2) continue; left++; List<Integer> way = new ArrayList<>(); for (int j = i; j >= 0; j = parent[j]) way.add(0, j);
                List<String> es = new ArrayList<>(), text = new ArrayList<>(); text.add(name(way.get(0))); String cut = null, near = null;
                for (int k = 1; k < way.size(); k++) { int from = way.get(k - 1), to = way.get(k); String[] e = {null}; edges(from, (j, n) -> { if (j == to && e[0] == null) e[0] = n; }); es.add(e[0]);
                    text.add("   ." + e[0] + " -> " + name(to)); if (e[0] == null || e[0].startsWith("<") || e[0].startsWith("[")) continue;
                    if (u1(at[from] - 1) == 0x20) { if (!e[0].startsWith("net.minecraft.client.Minecraft.")) cut = e[0]; } else if (!e[0].startsWith("java.") && !e[0].startsWith("it.unimi") && !e[0].startsWith("com.google")) { C c = classOf(from); if (near == null || !(is(c, "net.minecraft.world.level.Level") || is(c, "net.minecraft.world.level.chunk.ChunkAccess") || is(c, "net.minecraft.world.level.block.entity.BlockEntity") || is(c, "net.minecraft.world.entity.Entity"))) near = e[0]; } }
                String k = cut != null ? cut : near != null ? near : "?"; hit.merge(k, 1, Integer::sum); ways.putIfAbsent(k, text);
            }
            System.out.printf("%n== round %d: %d still held%n", r, left); if (left == 0) break;
            for (var w : ways.entrySet()) { System.out.printf("HOLDER %s (%d)%n", w.getKey(), hit.get(w.getKey())); List<String> t = w.getValue(); for (int k = 0; k < t.size(); k++) if (t.size() < 26 || k < 12 || k > t.size() - 12) System.out.println("     " + t.get(k)); }
            if (ways.containsKey("?") && ways.size() == 1) break; cuts.addAll(ways.keySet()); cuts.remove("?");
        }
    }
}
