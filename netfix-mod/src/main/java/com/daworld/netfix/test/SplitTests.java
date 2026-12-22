package com.daworld.netfix.test;

import com.daworld.netfix.JoinFix;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.embedded.EmbeddedChannel;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.CompressionEncoder;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.HandlerNames;
import net.minecraft.network.PacketEncoder;
import net.minecraft.network.VarInt;
import net.minecraft.network.Varint21LengthFieldPrepender;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.ClientboundUpdateTagsPacket;
import net.minecraft.network.protocol.configuration.ConfigurationProtocols;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.network.filters.GenericPacketSplitter;
import net.neoforged.neoforge.network.payload.SplitPacketPayload;

import java.io.ByteArrayOutputStream;
import java.util.Arrays;
import java.util.Random;
import java.util.zip.Inflater;

/** Sends join packets through the same steps as a real connection, then puts them back together. */
@GameTestHolder(JoinFix.MODID)
@PrefixGameTestTemplate(false)
public class SplitTests {
    @GameTest(template = "arena", timeoutTicks = 100) public static void small(GameTestHelper h) { roundTrip(h, 50_000, 1); }
    /** The range that dropped players: under 8 MB raw, over 2 MB compressed. */
    @GameTest(template = "arena", timeoutTicks = 100) public static void justOverTheLimit(GameTestHelper h) { roundTrip(h, 1_100_000, 2); }
    @GameTest(template = "arena", timeoutTicks = 100) public static void nearEightMegabytes(GameTestHelper h) { roundTrip(h, 2_700_000, 2); }
    @GameTest(template = "arena", timeoutTicks = 100) public static void overEightMegabytes(GameTestHelper h) { roundTrip(h, 4_000_000, 2); }

    private static void roundTrip(GameTestHelper h, int ids, int minFrames) {
        try {
            byte[] raw = tags(ids);
            ClientboundUpdateTagsPacket packet = ClientboundUpdateTagsPacket.STREAM_CODEC.decode(new FriendlyByteBuf(Unpooled.wrappedBuffer(raw)));
            EmbeddedChannel ch = new EmbeddedChannel();
            ch.pipeline().addLast(HandlerNames.PREPENDER, new Varint21LengthFieldPrepender())
                    .addLast(HandlerNames.COMPRESS, new CompressionEncoder(256))
                    .addLast(HandlerNames.ENCODER, new PacketEncoder<>(ConfigurationProtocols.CLIENTBOUND))
                    .addLast(GenericPacketSplitter.CHANNEL_HANDLER_NAME, new GenericPacketSplitter());
            ch.writeOutbound(packet);

            ByteBuf wire = Unpooled.buffer();
            for (ByteBuf b; (b = ch.readOutbound()) != null; b.release()) wire.writeBytes(b);
            ByteArrayOutputStream whole = new ByteArrayOutputStream();
            int frames = 0, biggest = 0;
            while (wire.isReadable()) {
                int len = VarInt.read(wire);
                biggest = Math.max(biggest, len);
                byte[] body = inflate(wire.readSlice(len));
                frames++;
                var decoded = minFrames == 1 ? null : ConfigurationProtocols.CLIENTBOUND.codec().decode(Unpooled.wrappedBuffer(body));
                if (decoded instanceof ClientboundCustomPayloadPacket c && c.payload() instanceof SplitPacketPayload s) whole.write(s.payload(), 1, s.payload().length - 1);
                else whole.write(body);
            }
            byte[] back = whole.toByteArray();
            log(ids, raw.length, frames, biggest);
            h.assertTrue(frames >= minFrames, "expected at least " + minFrames + " frames, got " + frames);
            h.assertTrue(biggest <= 2_097_151, "frame of " + biggest);
            // the rejoined packet is its id byte followed by the tags; decode it as the client does and compare
            var again = (ClientboundUpdateTagsPacket) (Object) ConfigurationProtocols.CLIENTBOUND.codec().decode(Unpooled.wrappedBuffer(back));
            FriendlyByteBuf out = new FriendlyByteBuf(Unpooled.buffer());
            ClientboundUpdateTagsPacket.STREAM_CODEC.encode(out, again);
            h.assertTrue(back.length == raw.length + 1 && Arrays.equals(raw, Arrays.copyOf(out.array(), out.readableBytes())), "rejoined packet differs");
            h.succeed();
        } catch (Exception e) {
            com.mojang.logging.LogUtils.getLogger().error("SPLITTEST {} ids failed: {}", ids, e.toString());
            h.fail(e.toString());
        }
    }

    private static void log(int ids, int raw, int frames, int biggest) {
        com.mojang.logging.LogUtils.getLogger().info("SPLITTEST {} ids, {} bytes raw, {} frame(s), biggest {}", ids, raw, frames, biggest);
    }

    /** One registry with one tag full of random item ids, which compress about as badly as a big modpack's real tags. */
    private static byte[] tags(int ids) {
        Random r = new Random(7);
        FriendlyByteBuf b = new FriendlyByteBuf(Unpooled.buffer());
        b.writeVarInt(1);
        b.writeResourceLocation(ResourceLocation.withDefaultNamespace("item"));
        b.writeVarInt(1);
        b.writeResourceLocation(ResourceLocation.fromNamespaceAndPath("c", "test"));
        b.writeVarInt(ids);
        for (int i = 0; i < ids; i++) b.writeVarInt(r.nextInt(60_000));
        return Arrays.copyOf(b.array(), b.readableBytes());
    }

    private static byte[] inflate(ByteBuf frame) throws Exception {
        int size = VarInt.read(frame);
        byte[] in = new byte[frame.readableBytes()];
        frame.readBytes(in);
        if (size == 0) return in;
        byte[] out = new byte[size];
        Inflater inf = new Inflater();
        inf.setInput(in);
        for (int n = 0; n < size; ) n += inf.inflate(out, n, size - n);
        inf.end();
        return out;
    }
}
