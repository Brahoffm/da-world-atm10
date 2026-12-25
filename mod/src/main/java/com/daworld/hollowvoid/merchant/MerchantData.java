package com.daworld.hollowvoid.merchant;

import net.neoforged.fml.ModList;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** What he asks for, what he sells and when he visits: the same tables and maths as dw_hollow_merchant.js. */
public final class MerchantData {
    public record Req(int count, String id, String name) {}
    public record Tier(String name, int sigils, int weight, List<Req> items) {}
    public record Ware(String id, int cost, String name, String desc, int level) {}
    public record Request(int tier, Req req) {}

    /** with our machines mod he also seeks what it makes, and sells the Hollow Seal its Star Forge needs */
    public static final boolean STARWROUGHT = ModList.get().isLoaded("starwrought");
    @SafeVarargs private static <T> List<T> plus(List<T> base, T... ours) { List<T> l = new ArrayList<>(base); if (STARWROUGHT) l.addAll(List.of(ours)); return List.copyOf(l); }

    /** one metal or another, by what the pack has: always one of them, so that the same day asks for the same place in the list */
    private static Req metal(int count, String id, String name, String ours, String oursName) {
        if (has(id)) return new Req(count, id, name);
        return has(ours) ? new Req(count, ours, oursName) : new Req(count, "minecraft:netherite_ingot", "Netherite Ingot");
    }
    private static boolean has(String id) { return ModList.get().isLoaded(id.substring(0, id.indexOf(':'))); }

    public static final List<Tier> TIERS = List.of(
            new Tier("Offering", 1, 55, plus(List.of(
                    new Req(8, "mysticalagriculture:supremium_ingot", "Supremium Ingot"),
                    new Req(4, "mekanism:ultimate_control_circuit", "Ultimate Control Circuit"),
                    new Req(1, "ae2:cell_component_256k", "256k ME Storage Component"),
                    metal(4, "allthemodium:vibranium_allthemodium_alloy_ingot", "Vibranium-Allthemodium Alloy Ingot", "ironstar:shadesteel_ingot", "Shadesteel Ingot"),
                    new Req(8, "powah:crystal_nitro", "Nitro Crystal"),
                    new Req(1, "draconicevolution:awakened_core", "Draconic Core"),
                    new Req(16, "mekanism:pellet_polonium", "Polonium Pellet"),
                    new Req(2, "mekanism:supercharged_coil", "Supercharged Coil"),
                    new Req(8, "justdirethings:eclipsealloy_ingot", "Eclipse Alloy Ingot"),
                    new Req(1, "irons_spellbooks:legendary_ink", "Legendary Ink")),
                    new Req(16, "starwrought:stellar_alloy", "Stellar Alloy Ingot"),
                    new Req(4, "starwrought:star_core", "Star Core"))),
            new Tier("Tribute", 2, 30, plus(List.of(
                    new Req(4, "mysticalagriculture:awakened_supremium_ingot", "Awakened Supremium Ingot"),
                    new Req(4, "mysticalagradditions:insanium_ingot", "Insanium Ingot"),
                    new Req(1, "powah:energy_cell_nitro", "Nitro Energy Cell"),
                    new Req(4, "mekanism:sps_casing", "SPS Casing"),
                    metal(4, "allthemodium:unobtainium_ingot", "Unobtainium Ingot", "ironstar:faultsteel_ingot", "Faultsteel Ingot"),
                    new Req(1, "modern_industrialization:quantum_helmet", "Quantum Helmet"),
                    new Req(1, "mekanism:qio_drive_supermassive", "Supermassive QIO Drive")),
                    new Req(8, "starwrought:void_alloy", "Void Alloy Ingot"),
                    new Req(4, "starwrought:void_crystal", "Void Crystal"))),
            new Tier("Rare tribute", 3, 15, plus(List.of(
                    new Req(1, "draconicevolution:chaotic_core", "Chaotic Core"),
                    new Req(1, "mekanism:pellet_antimatter", "Antimatter Pellet"),
                    new Req(1, "megacells:cell_component_256m", "256M MEGA Storage Component")),
                    new Req(1, "starwrought:matter_singularity", "Matter Singularity"),
                    new Req(1, "starwrought:light_singularity", "Light Singularity"))));

    public static final Ware SEAL = new Ware("seal", 8, "Hollow Seal", "For the Void Ingot", 0);
    public static final List<Ware> SHOP = plus(List.of(
            new Ware("veil", 2, "Veil of the Hollow", "Cosmetic hood", 0),
            new Ware("room", 5, "Room in the Dark", "+1 home, +25 claimable chunks (up to 3 times)", 0),
            new Ware("pearl", 8, "Rift Pearl", "Opens the Hollow Gate fight", 0),
            new Ware("title", 15, "Hollow-Touched", "Title in chat", 0),
            new Ware("voidrend", 20, "Voidrend I", "Sword enchant: hits charge a void slash", 1),
            new Ware("blade", 22, "Emptiness", "The Hollow Blade: 10 attack damage, unbreakable", 0),
            new Ware("hourglass", 36, "Hourglass of the Unmade", "A Time in a Bottle", 0),
            new Ware("mantle", 100, "The Void Mantle", "Void tendrils and a black hole crown. Cosmetic.", 0)), SEAL).stream().sorted(java.util.Comparator.comparingInt(Ware::cost)).toList();
    static final int[] VR_COST = {20, 35, 50};
    static final String[] VR_NUM = {"I", "II", "III"}, VR_DMG = {"150%", "200%", "250%"};
    static final List<String> VR_DESC = List.of("Hits charge it 10% each; at full, the next hit", "unleashes a void slash 20 blocks forward,", "up to 5 blocks wide.");
    public static final Map<String, String> QUOTE = Map.of(
            "veil", "Wear his face. Wear nothing.", "room", "The dark is roomier than it looks.",
            "pearl", "Something waits on the other side. It is not me.", "title", "Let them see where you have been.",
            "blade", "The edge isn't sharp. It just isn't there.", "hourglass", "Time runs differently where nothing was ever made.",
            "seal", "Set it in the fire. The fire will know whose it is.",
            "mantle", "I have never worn anything. The dark has always wanted to be worn.", "voidrend", "Cut, and the nothing follows the cut.");

    public static final List<String> TREES = List.of("combat", "mining", "movement", "energy", "farming");
    public static final Map<String, String> TREE_LINE = Map.of("combat", "Then let it settle in your hands.", "mining", "Dig. Something is always buried.",
            "movement", "Go further than I ever could.", "energy", "Power, at least, you can make.", "farming", "Grow something. It helps.");
    public static final List<String> LINES = List.of("You built this? With hands? ...Remarkable.", "The dark remembers your gift.",
            "A little less empty. Thank you.", "Hold on to what you make. I never could.");
    public static final List<String> GREETINGS = List.of("Ah... you found me. Bring me what I seek, and the void will remember you.",
            "You again. The dark is glad. I think.", "Look closer. Everything I sell was once nothing.", "Trade with me before midnight. I do not wait.");
    public static final String[] HUBS = {"Frost", "Mushroom", "End", "Nether"};
    public static final int[][] SPOTS = {{-2, -41}, {40, 1}, {1, 41}, {-34, -3}};   // x/z from world spawn (SpawnHub v2)
    public static final double SHOP_RANGE = 10;
    public static final String TAG = "dw_hollow";

    /** the server's local date as a day number, like the script's today() */
    public static int today() { return (int) LocalDate.now().toEpochDay(); }
    public static boolean isVisitDay(int day) { return Math.floorMod(day, 2) == 0; }

    /** the script's rng(seed), reproduced exactly, so a visit picks the same request and hub as before */
    public static final class Rng {
        long s;
        public Rng(long seed) { s = Math.floorMod(seed * 2654435761L, 4294967296L); }
        public double next() { s = (s * 1664525L + 1013904223L) % 4294967296L; return s / 4294967296.0; }
    }

    /** for GameTests: a request to use instead of the day's */
    public static Request testRequest;

    public static Request requestFor(int day) {
        if (testRequest != null) return testRequest;
        Rng r = new Rng(day);
        double roll = r.next() * 100, acc = 0;
        for (int i = 0; i < TIERS.size(); i++) {
            acc += TIERS.get(i).weight();
            if (roll < acc || i == TIERS.size() - 1) {
                List<Req> items = TIERS.get(i).items();
                return new Request(i, items.get((int) Math.floor(r.next() * items.size())));
            }
        }
        throw new IllegalStateException();
    }

    public static int hubIndex(int day) { return (int) Math.floor(new Rng(day + 7).next() * SPOTS.length); }

    /** Voidrend is sold I, then II, then III, priced per player */
    public static Ware offer(Ware w, int voidrendBought) {
        if (!w.id().equals("voidrend")) return w;
        int n = Math.min(3, voidrendBought + 1);
        return new Ware("voidrend", VR_COST[n - 1], "Voidrend " + VR_NUM[n - 1],
                "Sword enchant book. The slash deals " + VR_DMG[n - 1] + " of your attack damage.", n);
    }
}
