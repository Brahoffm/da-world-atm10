package com.daworld.hollowvoid.scythe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/**
 * When each skill is ready again (game time), stored on the scythe itself so the player's game knows it
 * and can draw the cooldowns over the hotbar slot.
 */
public record ScytheCooldowns(long harvestStart, long harvestReady, long riftStart, long riftReady) {
    public static final ScytheCooldowns NONE = new ScytheCooldowns(0, 0, 0, 0);
    public static final Codec<ScytheCooldowns> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.LONG.fieldOf("harvest_start").forGetter(ScytheCooldowns::harvestStart),
            Codec.LONG.fieldOf("harvest_ready").forGetter(ScytheCooldowns::harvestReady),
            Codec.LONG.fieldOf("rift_start").forGetter(ScytheCooldowns::riftStart),
            Codec.LONG.fieldOf("rift_ready").forGetter(ScytheCooldowns::riftReady)).apply(i, ScytheCooldowns::new));
    public static final StreamCodec<ByteBuf, ScytheCooldowns> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_LONG, ScytheCooldowns::harvestStart, ByteBufCodecs.VAR_LONG, ScytheCooldowns::harvestReady,
            ByteBufCodecs.VAR_LONG, ScytheCooldowns::riftStart, ByteBufCodecs.VAR_LONG, ScytheCooldowns::riftReady,
            ScytheCooldowns::new);

    public ScytheCooldowns withHarvest(long now, long cd) { return new ScytheCooldowns(now, now + cd, riftStart, riftReady); }
    public ScytheCooldowns withRift(long now, long cd) { return new ScytheCooldowns(harvestStart, harvestReady, now, now + cd); }

    /** 1 just used .. 0 ready. */
    public static float left(long start, long ready, long now) {
        if (now >= ready || ready <= start) return 0f;
        return (float) (ready - now) / (float) (ready - start);
    }
}
