package com.daworld.hollowvoid.merchant;

import com.daworld.hollowvoid.HollowVoid;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** The two messages behind his window: the server sends what to show; the client sends what the player did. */
public final class MerchantNet {
    /** server to client: open (or refresh) his window with this state; see MerchantShop.state */
    public record Show(CompoundTag state) implements CustomPacketPayload {
        public static final Type<Show> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(HollowVoid.MODID, "merchant_show"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Show> CODEC = StreamCodec.composite(ByteBufCodecs.COMPOUND_TAG, Show::state, Show::new);
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    /** client to server: offer | buy <ware> | tree <tree> */
    public record Act(String action, String arg) implements CustomPacketPayload {
        public static final Type<Act> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(HollowVoid.MODID, "merchant_act"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Act> CODEC = StreamCodec.composite(
                ByteBufCodecs.stringUtf8(32), Act::action, ByteBufCodecs.stringUtf8(64), Act::arg, Act::new);
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    /** the client's half lives in client code; this hook is set by ClientSetup so the server never loads it */
    public static java.util.function.Consumer<CompoundTag> clientShow = t -> {};

    public static void register(RegisterPayloadHandlersEvent e) {
        var r = e.registrar("1");
        r.playToClient(Show.TYPE, Show.CODEC, (p, ctx) -> ctx.enqueueWork(() -> clientShow.accept(p.state())));
        r.playToServer(Act.TYPE, Act.CODEC, (p, ctx) -> ctx.enqueueWork(() -> {
            if (ctx.player() instanceof ServerPlayer sp) MerchantShop.act(sp, p.action(), p.arg());
        }));
    }

}
