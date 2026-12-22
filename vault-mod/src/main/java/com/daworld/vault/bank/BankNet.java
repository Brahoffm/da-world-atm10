package com.daworld.vault.bank;

import com.daworld.vault.DaVault;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** The bank window's two messages (the items themselves go through Minecraft's own container packets). */
public final class BankNet {
    /** server to client: BankMenu.state for the open window */
    public record Show(int window, CompoundTag state) implements CustomPacketPayload {
        public static final Type<Show> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(DaVault.MODID, "bank_show"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Show> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Show::window, ByteBufCodecs.COMPOUND_TAG, Show::state, Show::new);
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    /** client to server: what the player did; see BankMenu.act */
    public record Act(int window, String action, String arg) implements CustomPacketPayload {
        public static final Type<Act> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(DaVault.MODID, "bank_act"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Act> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Act::window, ByteBufCodecs.stringUtf8(16), Act::action, ByteBufCodecs.stringUtf8(48), Act::arg, Act::new);
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    /** set by ClientSetup, so the server never loads client code */
    public static java.util.function.Consumer<CompoundTag> clientShow = t -> {};

    public static void register(RegisterPayloadHandlersEvent e) {
        var r = e.registrar("1");
        r.playToClient(Show.TYPE, Show.CODEC, (m, ctx) -> ctx.enqueueWork(() -> {
            if (ctx.player().containerMenu instanceof BankMenu b && b.containerId == m.window()) { b.apply(m.state()); clientShow.accept(m.state()); }
        }));
        r.playToServer(Act.TYPE, Act.CODEC, (m, ctx) -> ctx.enqueueWork(() -> {
            if (ctx.player().containerMenu instanceof BankMenu b && b.containerId == m.window() && b.stillValid(ctx.player())) b.act(m.action(), m.arg());
        }));
    }
}
