package com.daworld.starcharts;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.mojang.logging.LogUtils;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;
import org.slf4j.Logger;

/** Our quests, kept in this mod. The quest book (FTB Quests) reads files from its config folder once the server has started, so they are put there just before. */
@Mod(StarCharts.MODID)
public final class StarCharts {
    @SuppressWarnings("unused") private static final String MARK = "Made for Event Horizon and exclusive to it. (c) 2026 Event Horizon (Brahoffm). All rights reserved: not to be copied, reuploaded or put in other packs.";
    public static final String MODID = "starcharts";
    private static final String TABLE = "reward_tables/";     // how a table is told from a tab in starcharts.txt
    private static final Logger LOG = LogUtils.getLogger();

    public StarCharts() {
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, ServerAboutToStartEvent.class, e -> {
            try { LOG.info("Star Charts: {}", install(FMLPaths.CONFIGDIR.get().resolve("ftbquests/quests"))); }
            catch (Exception x) { LOG.error("Star Charts could not put its quests into the quest book", x); }
        });
    }

    /**
     * Writes each tab that is new, missing, or changed since it was last written. A tab that only the server's owner changed stays as it is until this mod brings a newer one.
     * What was written is remembered in starcharts.txt beside the quests folder. Tabs of anyone else are never touched.
     */
    public static String install(Path quests) throws IOException {
        Path note = quests.resolveSibling("starcharts.txt"), chapters = quests.resolve("chapters"), langFile = quests.resolve("lang/en_us.snbt"), groupFile = quests.resolve("chapter_groups.snbt");
        Files.createDirectories(chapters); Files.createDirectories(langFile.getParent());
        Map<String, String> had = Files.exists(note) ? pairs(Files.readAllLines(note)) : new LinkedHashMap<>(), ours = pairs(lines("index.txt"));
        CompoundTag lang = Files.exists(langFile) ? read(langFile) : new CompoundTag(); int written = 0, texts = 0;
        for (var e : ours.entrySet()) {
            String name = e.getKey(), stamp = e.getValue(); Path to = chapters.resolve(name + ".snbt"); boolean fresh = !stamp.equals(had.get(name));
            if (fresh || !Files.exists(to)) { Files.write(to, bytes("chapters/" + name + ".snbt")); written++; }
            CompoundTag words = parse(bytes("lang/" + name + ".snbt"));
            for (String key : words.getAllKeys()) if (fresh || !lang.contains(key)) { if (!words.get(key).equals(lang.get(key))) texts++; lang.put(key, words.get(key)); }
        }
        // rewards by chance and by choice: one file for each table, and their titles
        Path tables = quests.resolve("reward_tables"); Files.createDirectories(tables); Map<String, String> loot = pairs(lines("tables.txt")); boolean titles = false;
        for (var e : loot.entrySet()) {
            Path to = tables.resolve(e.getKey() + ".snbt"); boolean fresh = !e.getValue().equals(had.get(TABLE + e.getKey())); titles |= fresh;
            if (fresh || !Files.exists(to)) { Files.write(to, bytes("reward_tables/" + e.getKey() + ".snbt")); written++; }
        }
        CompoundTag names = parse(bytes("lang/reward_tables.snbt"));
        for (String key : names.getAllKeys()) if ((titles || !lang.contains(key)) && !names.get(key).equals(lang.get(key))) { texts++; lang.put(key, names.get(key)); }
        int gone = 0; for (String name : had.keySet()) {
            boolean table = name.startsWith(TABLE); String file = table ? name.substring(TABLE.length()) : name;
            if (!(table ? loot : ours).containsKey(file) && Files.deleteIfExists((table ? tables : chapters).resolve(file + ".snbt"))) gone++;
        }
        CompoundTag groups = Files.exists(groupFile) ? read(groupFile) : new CompoundTag(); boolean moved = groups(groups, lang);
        if (texts > 0 || moved) write(langFile, lang);
        if (moved) write(groupFile, groups);
        List<String> now = new ArrayList<>(); ours.forEach((k, v) -> now.add(k + " " + v)); loot.forEach((k, v) -> now.add(TABLE + k + " " + v)); Files.write(note, now);
        return ours.size() + " tabs, " + loot.size() + " reward tables, " + written + " written, " + gone + " taken away, " + texts + " texts changed";
    }

    /** groups.txt: "id place title". Adds ours where they are missing; the order that is there stays */
    private static boolean groups(CompoundTag file, CompoundTag lang) throws IOException {
        ListTag list = file.getList("chapter_groups", Tag.TAG_COMPOUND); boolean changed = false;
        for (String l : lines("groups.txt")) {
            String[] p = l.split(" ", 3); boolean there = false; for (int i = 0; i < list.size(); i++) there |= list.getCompound(i).getString("id").equals(p[0]);
            if (!there) { CompoundTag g = new CompoundTag(); g.putString("id", p[0]); list.add(Math.min(Integer.parseInt(p[1]), list.size()), g); changed = true; }
            String key = "chapter_group." + p[0] + ".title"; if (!lang.contains(key)) { lang.putString(key, p[2]); changed = true; }
        }
        if (changed) file.put("chapter_groups", list);
        return changed;
    }

    private static byte[] bytes(String name) throws IOException { try (InputStream in = StarCharts.class.getResourceAsStream("/starcharts/" + name)) { if (in == null) throw new IOException("missing in the mod: " + name); return in.readAllBytes(); } }
    private static List<String> lines(String name) throws IOException { return new String(bytes(name), StandardCharsets.UTF_8).lines().filter(l -> !l.isBlank()).toList(); }
    private static Map<String, String> pairs(List<String> lines) { Map<String, String> m = new LinkedHashMap<>(); for (String l : lines) { int i = l.indexOf(' '); if (i > 0) m.put(l.substring(0, i), l.substring(i + 1).trim()); } return m; }

    // the quest book's own reader and writer, which come with it (FTB Library)
    private static Object snbt(String name, Class<?>[] types, Object... with) throws IOException {
        try { return Class.forName("dev.ftb.mods.ftblibrary.snbt.SNBT").getMethod(name, types).invoke(null, with); }
        catch (java.lang.reflect.InvocationTargetException e) { throw new IOException(name, e.getCause()); } catch (ReflectiveOperationException e) { throw new IOException("the quest book's library has changed: " + name, e); }
    }
    private static CompoundTag read(Path p) throws IOException { return (CompoundTag) snbt("tryRead", new Class<?>[]{Path.class}, p); }
    private static CompoundTag parse(byte[] b) throws IOException { return (CompoundTag) snbt("readLines", new Class<?>[]{List.class}, new String(b, StandardCharsets.UTF_8).lines().toList()); }
    private static void write(Path p, CompoundTag t) throws IOException { snbt("tryWrite", new Class<?>[]{Path.class, CompoundTag.class}, p, t); }
}
