package com.daworld.hollowvoid.rift;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Health and damage of the Hollow's bosses, in config/dwquests-server.toml (per world: serverconfig/), so they can be
 * tuned without a new jar. Health is before the party bonus (+50% for each extra player in the arena).
 */
public final class RiftConfig {
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.DoubleValue
            TENTACLE_HP, TENTACLE_SLAM, UNMADE_HP, ARM_HP, ARM_SWEEP, ARM_GRAB, GAZE, ORB, POOL,
            DEVOURER_HP, BREACH, CONTACT, MAW,
            ECHO_HP, SLASH, STEP, REAP, CLONE_HP, CLONE_SLASH;
    public static final ModConfigSpec.IntValue REWARD, CALL_REWARD, CALL_MARKS;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        b.comment("The Hollow's weekly bosses. Health is before the party bonus (+50% per extra player).").push("hollow");
        REWARD = b.comment("Hollow Sigils each fighter claims once a week").defineInRange("reward_sigils", 6, 0, 1000);
        CALL_REWARD = b.comment("Hollow Sigils each fighter gets for a boss that was called back, every time").defineInRange("call_sigils", 1, 0, 1000);
        CALL_MARKS = b.comment("Hollow Marks each fighter gets for a boss that was called back, every time").defineInRange("call_marks", 1, 0, 64);
        b.push("unmade");
        TENTACLE_HP = b.defineInRange("tentacle_health", 300.0, 1, 1e6);
        TENTACLE_SLAM = b.defineInRange("tentacle_slam_damage", 28.0, 0, 1e4);
        UNMADE_HP = b.defineInRange("unmade_health", 3000.0, 1, 1e6);
        ARM_HP = b.defineInRange("arm_health", 400.0, 1, 1e6);
        ARM_SWEEP = b.defineInRange("arm_sweep_damage", 22.0, 0, 1e4);
        ARM_GRAB = b.comment("each second while held").defineInRange("arm_grab_damage", 6.0, 0, 1e4);
        GAZE = b.defineInRange("gaze_damage", 30.0, 0, 1e4);
        ORB = b.defineInRange("orb_damage", 14.0, 0, 1e4);
        POOL = b.comment("each half second in a pool").defineInRange("pool_damage", 4.0, 0, 1e4);
        b.pop().push("devourer");
        DEVOURER_HP = b.defineInRange("devourer_health", 4500.0, 1, 1e6);
        BREACH = b.defineInRange("breach_damage", 30.0, 0, 1e4);
        CONTACT = b.defineInRange("body_contact_damage", 12.0, 0, 1e4);
        MAW = b.defineInRange("maw_damage", 40.0, 0, 1e4);
        b.pop().push("echo");
        ECHO_HP = b.defineInRange("echo_health", 3200.0, 1, 1e6);
        SLASH = b.defineInRange("slash_damage", 20.0, 0, 1e4);
        STEP = b.defineInRange("rift_step_damage", 24.0, 0, 1e4);
        REAP = b.defineInRange("reap_damage", 30.0, 0, 1e4);
        CLONE_HP = b.defineInRange("clone_health", 150.0, 1, 1e6);
        CLONE_SLASH = b.defineInRange("clone_slash_damage", 12.0, 0, 1e4);
        b.pop().pop();
        SPEC = b.build();
    }

    public static float f(ModConfigSpec.DoubleValue v) {
        try { return v.get().floatValue(); } catch (IllegalStateException notLoaded) { return v.getDefault().floatValue(); }
    }
}
