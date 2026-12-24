package com.daworld.starwrought.singularity;

import com.mojang.serialization.Codec;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.StringRepresentable;

/** What a singularity is made of. Whichever kind has the largest part of what went into a press decides which one comes out. */
public enum Kind implements StringRepresentable {
    /** blocks and items */ MATTER("matter", 0xE0B496),
    /** liquids */ TIDAL("tidal", 0x6ECEFF),
    /** power, and what is left of burnt fuel */ LIGHT("light", 0xFFD660),
    /** what grows */ LIVING("living", 0x8EE868),
    /** what dies */ SOUL("soul", 0xFF707C);

    public static final Kind[] ALL = values();
    public static final Codec<Kind> CODEC = StringRepresentable.fromEnum(Kind::values);
    /** a plain singularity, then 1x to 5x */
    public static final int STEPS = 5;
    /** points in a plain one, and how many of one step make one of the next */
    public static final int PLAIN = 128_000, FACTOR = 5;
    public final String id; public final int color;
    Kind(String id, int color) { this.id = id; this.color = color; }
    @Override public String getSerializedName() { return id; }
    public MutableComponent title() { return Component.translatable("starwrought.kind." + id).withColor(color); }
    public String item(int step) { return id + "_singularity" + (step == 0 ? "" : "_" + step); }
    public static long points(int step) { long n = PLAIN; for (int k = 0; k < step; k++) n *= FACTOR; return n; }
}
