package com.daworld.ironstar.compat;

import com.daworld.ironstar.machine.Making;
import net.neoforged.fml.loading.FMLPaths;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;

/**
 * JEI keeps a list of its recipe tabs, and tabs it hears of later go to the end: behind anvils and drains, where nobody looks for how to get a bucket.
 * So ours are moved up once, to right after crafting: when the list doesn't have the bucket tab yet. Tabs a player has hidden stay hidden, and later changes stay as they are.
 * There are two lists: the one JEI works with, and the older kind that it starts from when a pack ships it.
 */
public final class JeiOrder {
    public static void mend() {
        for (String f : List.of("jei/client/recipe-category-sort-order.ini", "jei/recipe-category-sort-order.ini"))
            try { mend(FMLPaths.CONFIGDIR.get().resolve(f)); } catch (IOException | RuntimeException e) { org.slf4j.LoggerFactory.getLogger("IronStar").warn("could not move our tabs up in JEI's list", e); }
    }
    public static boolean mend(Path list) throws IOException {
        if (!Files.isRegularFile(list)) return false; String all = Files.readString(list); List<String> lines = new ArrayList<>(all.lines().toList());
        int at = -1, hidden = lines.indexOf("[hidden]"); for (int k = 0; k < lines.size() && at < 0; k++) if (id(lines.get(k)).equals("minecraft:crafting")) at = k;
        if (at < 0 || hidden >= 0 && at > hidden || lines.stream().anyMatch(l -> id(l).equals("ironstar:fill"))) return false;
        Set<String> off = new HashSet<>(); if (hidden >= 0) for (String l : lines.subList(hidden, lines.size())) off.add(id(l));
        List<String> ours = new ArrayList<>(List.of("ironstar:fill")); for (Making.Kind k : Making.Kind.values()) ours.add("ironstar:" + k.id); ours.removeAll(off);
        String crafting = lines.get(at), before = crafting.substring(0, crafting.indexOf("minecraft:")); List<String> out = new ArrayList<>();
        for (int k = 0; k < lines.size(); k++) { if (!ours.contains(id(lines.get(k)))) out.add(lines.get(k)); if (k == at) for (String o : ours) out.add(before + o); }
        String end = all.contains("\r\n") ? "\r\n" : "\n"; Path t = list.resolveSibling("ironstar-tabs.tmp"); Files.writeString(t, String.join(end, out) + end); Files.move(t, list, StandardCopyOption.REPLACE_EXISTING); return true;
    }
    private static String id(String l) { l = l.trim(); return l.startsWith("\\=") ? l.substring(2) : l; }
}
