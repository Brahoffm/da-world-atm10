package com.daworld.starwrought.machine;

/** What each big machine makes on the side, once in a long while of working. Nine of every one go into the Cosmic Black Hole. */
public enum MachineRelic {
    DRILL("fallen_core", 288_000), DOME("eternal_seed", 288_000), SALVAGE("drifter_compass", 72_000), FOUNDRY("undying_ember", 288_000), RIFT("rift_shard", 12_000), FORGE("first_spark", 60_000), REACTOR("captured_horizon", 288_000), PRESS("folded_space", 288_000);
    public final String id;
    /** ticks of work for one. Speed Runes do more work in the same time */
    public final int work;
    MachineRelic(String id, int work) { this.id = id; this.work = work; }
}
