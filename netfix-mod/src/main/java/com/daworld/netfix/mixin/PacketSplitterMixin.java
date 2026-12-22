package com.daworld.netfix.mixin;

import com.daworld.netfix.JoinFix;
import net.minecraft.network.FriendlyByteBuf;
import net.neoforged.neoforge.network.filters.GenericPacketSplitter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.Arrays;

/**
 * With compression on, NeoForge only splits packets over 8 MB before compression. One that is under 8 MB but still over
 * 2 MB once compressed is sent whole, and Minecraft drops the player: "Packet too large: size N is over 8".
 * Splitting from 2 MB before compression closes that gap. Players' games already know how to rejoin split packets.
 */
@Mixin(value = GenericPacketSplitter.class, remap = false)
public abstract class PacketSplitterMixin {
    @ModifyConstant(method = "<clinit>", constant = @Constant(intValue = 8388608))
    private static int dwnetfix$splitSooner(int limit) {
        return Boolean.getBoolean("dwnetfix.off") ? limit : JoinFix.SPLIT_ABOVE;
    }

    /** The buffer's array is usually longer than what was written. Send only the written part, not the empty tail. */
    @Redirect(method = "encode(Lio/netty/channel/ChannelHandlerContext;Lnet/minecraft/network/protocol/Packet;Ljava/util/List;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/network/FriendlyByteBuf;array()[B"))
    private byte[] dwnetfix$onlyWrittenBytes(FriendlyByteBuf buf) {
        return Arrays.copyOf(buf.array(), buf.readableBytes());
    }
}
