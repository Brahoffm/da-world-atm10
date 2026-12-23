package com.daworld.starhold;

/** The five steps every drum, pipe and belt goes through. The rates are per second, power is per tick. */
public enum Tier {
    RIGSTEEL(32, 8, 10, 8_000, 2, 1, 32), PRESSTEEL(128, 32, 40, 64_000, 4, 4, 96), NIGHTSTEEL(512, 128, 160, 512_000, 6, 16, 256), STELLAR(2048, 512, 640, 4_000_000, 8, 32, 1024), SINGULARITY(8192, 4096, 5000, 32_000_000, 12, 64, Integer.MAX_VALUE);
    public final int drum, items, fluid, power, bundle, flight; public final float speed;
    /** how many blocks a shuttle flies without any chip; flight says it for the chip of each step */
    public static final int NO_CHIP = 12;
    /** what the first two pipes stand: lava, but not Tarfire and hotter */
    public static final int HOT = 1300;
    Tier(int drum, int items, int buckets, int power, float speed, int bundle, int flight) { this.drum = drum * 1000; this.items = items; fluid = buckets * 1000; this.power = power; this.speed = speed; this.bundle = bundle; this.flight = flight; }
    public String id() { return name().toLowerCase(java.util.Locale.ROOT); }
    public boolean heatproof() { return ordinal() >= NIGHTSTEEL.ordinal(); }
}
