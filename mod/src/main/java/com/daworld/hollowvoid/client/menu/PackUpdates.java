package com.daworld.hollowvoid.client.menu;

import com.daworld.hollowvoid.HollowVoid;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.neoforged.fml.loading.FMLPaths;

import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * Is this player's pack up to date? At startup the game asks GitHub for the pack's releases (the release notes are
 * the update log) and compares the newest with the version the installer wrote to config/daworld/pack_version.txt.
 * The title screen and the menus read the answer from here. The last good answer is kept for when GitHub can't be
 * reached.
 */
public final class PackUpdates {
    static final String REPO = "Brahoffm/da-world-atm10";
    static final String API = "https://api.github.com/repos/" + REPO + "/releases?per_page=12";
    static final String LATEST_PAGE = "https://github.com/" + REPO + "/releases/latest";

    public record Release(String tag, String name, String date, String url, List<String> lines) {}

    static volatile List<Release> releases = List.of();
    static volatile boolean checked, offline;
    static String installed = "?";
    /** only the server's player pack has releases to look for; its installer leaves this file. The pack itself is updated by the launcher */
    public static final boolean ON = Files.exists(dir().resolve("pack_version.txt"));

    static Path dir() { return FMLPaths.CONFIGDIR.get().resolve("daworld"); }

    public static void start() {
        if (!ON) return;
        installed = readInstalled();
        try {
            Path cache = dir().resolve("updates_cache.json");
            if (Files.exists(cache)) releases = parse(Files.readString(cache));
        } catch (Exception e) { HollowVoid.LOG.debug("updates: no cache", e); }
        Thread th = new Thread(PackUpdates::fetch, "Event Horizon update check");
        th.setDaemon(true);
        th.start();
    }

    /** the pack version the installer recorded; without one, the version this jar was released with */
    static String readInstalled() {
        try {
            Path f = dir().resolve("pack_version.txt");
            if (Files.exists(f)) return Files.readString(f).trim();
        } catch (Exception ignored) {}
        try (InputStream in = PackUpdates.class.getResourceAsStream("/assets/dwquests/pack_version.txt")) {
            if (in != null) return new String(in.readAllBytes(), StandardCharsets.UTF_8).trim();
        } catch (Exception ignored) {}
        return "?";
    }

    static void fetch() {
        try {
            HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(8)).followRedirects(HttpClient.Redirect.NORMAL).build();
            HttpRequest req = HttpRequest.newBuilder(URI.create(API)).timeout(Duration.ofSeconds(12))
                    .header("Accept", "application/vnd.github+json").header("User-Agent", "DaWorld-PlayerPack").GET().build();
            HttpResponse<String> res = http.send(req, HttpResponse.BodyHandlers.ofString());
            if (res.statusCode() != 200) throw new IllegalStateException("GitHub said " + res.statusCode());
            List<Release> got = parse(res.body());
            if (!got.isEmpty()) {
                releases = got;
                Files.createDirectories(dir());
                Files.writeString(dir().resolve("updates_cache.json"), res.body());
            }
            offline = false;
        } catch (Exception e) {
            offline = true;
            HollowVoid.LOG.info("Event Horizon update check failed: {}", e.toString());
        }
        checked = true;
    }

    static List<Release> parse(String json) {
        List<Release> out = new ArrayList<>();
        JsonArray arr = JsonParser.parseString(json).getAsJsonArray();
        for (JsonElement el : arr) {
            JsonObject o = el.getAsJsonObject();
            if (bool(o, "draft") || bool(o, "prerelease")) continue;
            String tag = str(o, "tag_name"), date = str(o, "published_at"), name = str(o, "name").isEmpty() ? tag : str(o, "name");
            List<String> lines = clean(str(o, "body"));
            while (!lines.isEmpty() && (lines.get(0).replace("#", "").strip().equalsIgnoreCase(name.strip()) || lines.get(0).isEmpty())) lines.remove(0);
            out.add(new Release(tag, name, date.length() >= 10 ? date.substring(0, 10) : date, str(o, "html_url"), lines));
        }
        out.sort((a, b) -> compare(b.tag, a.tag));
        return out;
    }

    static String str(JsonObject o, String k) { return o.has(k) && !o.get(k).isJsonNull() ? o.get(k).getAsString() : ""; }
    static boolean bool(JsonObject o, String k) { return o.has(k) && !o.get(k).isJsonNull() && o.get(k).getAsBoolean(); }

    /** release notes as plain lines: markdown marks, links and code fences taken out */
    static List<String> clean(String body) {
        List<String> out = new ArrayList<>();
        boolean fence = false;
        for (String raw : body.replace("\r", "").split("\n")) {
            String s = raw.strip();
            if (s.startsWith("```")) { fence = !fence; continue; }
            if (fence || s.startsWith("|") || s.startsWith("<")) continue;
            boolean head = s.startsWith("#");
            s = s.replaceAll("^#+\\s*", "").replaceAll("^[-*+]\\s+", "- ").replaceAll("\\*\\*|__|`", "")
                    .replaceAll("!?\\[([^\\]]*)]\\([^)]*\\)", "$1");
            if (s.isEmpty() && (out.isEmpty() || out.get(out.size() - 1).isEmpty())) continue;
            out.add(head ? "#" + s : s);
        }
        while (!out.isEmpty() && out.get(out.size() - 1).isEmpty()) out.remove(out.size() - 1);
        return out;
    }

    /** v2.10 > v2.9 > v2.0 */
    static int compare(String a, String b) {
        String[] x = a.replaceAll("[^0-9.]", "").split("\\."), y = b.replaceAll("[^0-9.]", "").split("\\.");
        for (int i = 0; i < Math.max(x.length, y.length); i++) {
            int p = i < x.length && !x[i].isEmpty() ? Integer.parseInt(x[i]) : 0, q = i < y.length && !y[i].isEmpty() ? Integer.parseInt(y[i]) : 0;
            if (p != q) return Integer.compare(p, q);
        }
        return 0;
    }

    public static String installed() { return installed; }
    public static String latest() { List<Release> r = releases; return r.isEmpty() ? null : r.get(0).tag.replaceFirst("^v", ""); }
    /** true only when GitHub (or the cache) shows a newer pack than this one */
    public static boolean outdated() { String l = latest(); return l != null && compare(l, installed) > 0; }
    public static List<Release> releases() { return releases; }
    public static String downloadUrl() { return LATEST_PAGE; }
    /** how many releases this player is behind */
    public static int behind() { int n = 0; for (Release r : releases) if (compare(r.tag, installed) > 0) n++; return n; }
}
