package com.daworld.starhold.line;

import com.daworld.starhold.Starhold;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.*;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;
import java.util.function.Consumer;

/** Something went from one machine to another: whoever is near either end sees a shuttle carry it over. A little less than one a second for each head. */
public record Glide(List<BlockPos> way, ItemStack item, FluidStack fluid, float speed) implements CustomPacketPayload {
    public static final Type<Glide> TYPE = new Type<>(Starhold.rl("glide"));
    public static final StreamCodec<RegistryFriendlyByteBuf, Glide> CODEC = StreamCodec.composite(BlockPos.STREAM_CODEC.apply(ByteBufCodecs.list(80)), Glide::way, ItemStack.OPTIONAL_STREAM_CODEC, Glide::item, FluidStack.OPTIONAL_STREAM_CODEC, Glide::fluid, ByteBufCodecs.FLOAT, Glide::speed, Glide::new);
    /** set by the client */
    public static Consumer<Glide> show = g -> { };
    @Override public Type<Glide> type() { return TYPE; }
    static void item(Head h, Line.Stop t, ItemStack s) { send(h, t, s, FluidStack.EMPTY); }
    static void fluid(Head h, Line.Stop t, FluidStack f) { send(h, t, ItemStack.EMPTY, f.copyWithAmount(1)); }
    private static void send(Head h, Line.Stop t, ItemStack s, FluidStack f) {
        if (!(h.pipe.getLevel() instanceof ServerLevel l) || l.getGameTime() - h.shown < 24 && l.getGameTime() >= h.shown) return; h.shown = l.getGameTime(); var w = t.way(); if (w.size() < 4) { h.shown = 0; return; } BlockPos p = h.pipe.getBlockPos(), q = t.head().pipe.getBlockPos();
        Glide g = new Glide(w.size() > 80 ? w.subList(0, 80) : w, s, f, 4 + 2 * h.pipe.tier.ordinal());
        for (var who : l.players()) if ((who.distanceToSqr(p.getCenter()) < 96 * 96 || who.distanceToSqr(q.getCenter()) < 96 * 96) && who.connection != null && who.connection.hasChannel(TYPE)) PacketDistributor.sendToPlayer(who, g);
    }
}
