package com.daworld.starwrought;

import net.neoforged.neoforge.common.ModConfigSpec;

/** What a server owner may want to change. Kept with the world, and sent to everyone who joins. */
public final class Config {
    private static final ModConfigSpec.Builder B = new ModConfigSpec.Builder();
    private static final ModConfigSpec.IntValue SPEED = B.comment("The most points a Singularity Press takes in each tick, before Speed Runes. A plain singularity takes 128,000 points.").defineInRange("pressPointsPerTick", 100, 1, 1_000_000),
            SHARE = B.comment("How much of what is in the press one kind needs, in percent, to decide the singularity").defineInRange("pressShare", 51, 21, 100),
            FE = B.comment("How much power counts for one point of Light").defineInRange("fePerPoint", 10_000, 1000, 1_000_000), RANGE = B.comment("How far a Soul Lantern reaches, in blocks").defineInRange("lanternRange", 16, 1, 64);
    private static final ModConfigSpec.DoubleValue SPAWNER = B.comment("The part of its souls a mob has when it came out of a spawner").defineInRange("spawnerShare", .25, 0, 1),
            RELIC = B.comment("How long the big machines work for a relic: 2 is twice as long, 0.5 half").defineInRange("relicTime", 1., .001, 1000);
    static final ModConfigSpec SPEC = B.build();
    private static <T> T get(ModConfigSpec.ConfigValue<T> v) { return SPEC.isLoaded() ? v.get() : v.getDefault(); }
    public static int pressSpeed() { return get(SPEED); }
    public static int pressShare() { return get(SHARE); }
    public static int fePerPoint() { return get(FE); }
    public static int lanternRange() { return get(RANGE); }
    public static double relicTime() { return get(RELIC); }
    public static double spawnerShare() { return get(SPAWNER); }
}
