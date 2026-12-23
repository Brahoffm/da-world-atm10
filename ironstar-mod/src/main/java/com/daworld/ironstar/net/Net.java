package com.daworld.ironstar.net;

import com.daworld.ironstar.IronStar;
import com.daworld.ironstar.machine.BenchMenu;
import com.daworld.ironstar.world.Flags;
import com.daworld.ironstar.world.Scans;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

import java.util.List;

/** the few messages the windows need */
public final class Net {
    static <T extends CustomPacketPayload> CustomPacketPayload.Type<T> type(String id) { return new CustomPacketPayload.Type<>(IronStar.rl(id)); }
    static final StreamCodec<RegistryFriendlyByteBuf, Flags.Flag> FLAG = StreamCodec.composite(BlockPos.STREAM_CODEC, Flags.Flag::at, ByteBufCodecs.STRING_UTF8, Flags.Flag::name, Flags.Flag::new);

    /** "seep", "lava" and so on, or "item/" and an item's id */
    public record Scan(String target) implements CustomPacketPayload {
        public static final Type<Scan> TYPE = Net.type("scan"); static final StreamCodec<RegistryFriendlyByteBuf, Scan> CODEC = StreamCodec.composite(ByteBufCodecs.stringUtf8(256), Scan::target, Scan::new);
        @Override public Type<Scan> type() { return TYPE; }
    }
    /** a new scan began here, or couldn't: then "why" says so */
    public record Began(int x, int z, boolean ok, Component why, List<Flags.Flag> flags) implements CustomPacketPayload {
        public static final Type<Began> TYPE = Net.type("began"); static final StreamCodec<RegistryFriendlyByteBuf, Began> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Began::x, ByteBufCodecs.VAR_INT, Began::z, ByteBufCodecs.BOOL, Began::ok, ComponentSerialization.STREAM_CODEC, Began::why, FLAG.apply(ByteBufCodecs.list()), Began::flags, Began::new);
        @Override public Type<Began> type() { return TYPE; }
    }
    /** one chunk's answer: -1 never explored, 0 nothing, 1 to 4 a trace to a lot; roughly how high up; and, from the Survey Scanner, how much is left of a deposit */
    public record Heard(int x, int z, int rich, int depth, int size) implements CustomPacketPayload {
        public static final Type<Heard> TYPE = Net.type("heard"); static final StreamCodec<RegistryFriendlyByteBuf, Heard> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Heard::x, ByteBufCodecs.VAR_INT, Heard::z, ByteBufCodecs.VAR_INT, Heard::rich, ByteBufCodecs.VAR_INT, Heard::depth, ByteBufCodecs.VAR_INT, Heard::size, Heard::new);
        @Override public Type<Heard> type() { return TYPE; }
    }
    public record Line(ItemStack icon, Component name, int count, int low, int high) {
        static final StreamCodec<RegistryFriendlyByteBuf, Line> CODEC = StreamCodec.composite(ItemStack.OPTIONAL_STREAM_CODEC, Line::icon, ComponentSerialization.STREAM_CODEC, Line::name, ByteBufCodecs.VAR_INT, Line::count, ByteBufCodecs.VAR_INT, Line::low, ByteBufCodecs.VAR_INT, Line::high, Line::new);
    }
    /** a core sample: everything in one chunk */
    public record Core(int x, int z, List<Line> lines) implements CustomPacketPayload {
        public static final Type<Core> TYPE = Net.type("core"); static final StreamCodec<RegistryFriendlyByteBuf, Core> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Core::x, ByteBufCodecs.VAR_INT, Core::z, Line.CODEC.apply(ByteBufCodecs.list()), Core::lines, Core::new);
        @Override public Type<Core> type() { return TYPE; }
    }
    public record Craft(ResourceLocation recipe, int times) implements CustomPacketPayload {
        public static final Type<Craft> TYPE = Net.type("craft"); static final StreamCodec<RegistryFriendlyByteBuf, Craft> CODEC = StreamCodec.composite(ResourceLocation.STREAM_CODEC, Craft::recipe, ByteBufCodecs.VAR_INT, Craft::times, Craft::new);
        @Override public Type<Craft> type() { return TYPE; }
    }

    /** a press in a rig's window: which plan to build */
    public record Build(BlockPos at, String rig) implements CustomPacketPayload {
        public static final Type<Build> TYPE = Net.type("build"); static final StreamCodec<RegistryFriendlyByteBuf, Build> CODEC = StreamCodec.composite(BlockPos.STREAM_CODEC, Build::at, ByteBufCodecs.stringUtf8(32), Build::rig, Build::new);
        @Override public Type<Build> type() { return TYPE; }
    }

    /** a press in the Works Controller's window */
    public record Raise(BlockPos at, String works) implements CustomPacketPayload {
        public static final Type<Raise> TYPE = Net.type("raise"); static final StreamCodec<RegistryFriendlyByteBuf, Raise> CODEC = StreamCodec.composite(BlockPos.STREAM_CODEC, Raise::at, ByteBufCodecs.stringUtf8(32), Raise::works, Raise::new);
        @Override public Type<Raise> type() { return TYPE; }
    }
    /** a scan asked of a Survey Station */
    public record Survey(BlockPos at, String target) implements CustomPacketPayload {
        public static final Type<Survey> TYPE = Net.type("survey"); static final StreamCodec<RegistryFriendlyByteBuf, Survey> CODEC = StreamCodec.composite(BlockPos.STREAM_CODEC, Survey::at, ByteBufCodecs.stringUtf8(256), Survey::target, Survey::new);
        @Override public Type<Survey> type() { return TYPE; }
    }
    /** one rig on the Control Room's screen; "flags" is its redstone setting, and 4 when it is switched off */
    public record Row(BlockPos at, String id, int status, int power, int room, int flags, int fill) {
        public static Row of(com.daworld.ironstar.machine.Big b) { return new Row(b.at(), (b.plan() instanceof com.daworld.ironstar.machine.Rig ? "ironstar.rig." : "block.ironstar.") + b.plan().id(), b.status().ordinal(), b.power().getEnergyStored(), b.power().getMaxEnergyStored(), b.mode() + (b.off() ? 4 : 0), b.fill()); }
        static final StreamCodec<RegistryFriendlyByteBuf, Row> CODEC = StreamCodec.of((o, r) -> { o.writeBlockPos(r.at); o.writeUtf(r.id); o.writeVarInt(r.status); o.writeVarInt(r.power); o.writeVarInt(r.room); o.writeVarInt(r.flags); o.writeVarInt(r.fill); }, i -> new Row(i.readBlockPos(), i.readUtf(), i.readVarInt(), i.readVarInt(), i.readVarInt(), i.readVarInt(), i.readVarInt()));
    }
    public record Rows(List<Row> all) implements CustomPacketPayload {
        public static final Type<Rows> TYPE = Net.type("rows"); static final StreamCodec<RegistryFriendlyByteBuf, Rows> CODEC = StreamCodec.composite(Row.CODEC.apply(ByteBufCodecs.list()), Rows::all, Rows::new);
        @Override public Type<Rows> type() { return TYPE; }
    }
    /** a press on one of those rows: its switch, or its redstone setting */
    public record Press(BlockPos at, boolean mode) implements CustomPacketPayload {
        public static final Type<Press> TYPE = Net.type("press"); static final StreamCodec<RegistryFriendlyByteBuf, Press> CODEC = StreamCodec.composite(BlockPos.STREAM_CODEC, Press::at, ByteBufCodecs.BOOL, Press::mode, Press::new);
        @Override public Type<Press> type() { return TYPE; }
    }

    public static void register(RegisterPayloadHandlersEvent e) {
        var r = e.registrar("2");
        r.playToServer(Scan.TYPE, Scan.CODEC, (m, c) -> { if (c.player() instanceof ServerPlayer p) Scans.start(p, m.target); });
        r.playToServer(Craft.TYPE, Craft.CODEC, (m, c) -> { if (c.player() instanceof ServerPlayer p && p.containerMenu instanceof BenchMenu b) b.craft(p, m.recipe, m.times); });
        r.playToServer(Build.TYPE, Build.CODEC, (m, c) -> { if (c.player() instanceof ServerPlayer p && p.containerMenu instanceof com.daworld.ironstar.machine.RigMenu b && b.rig.getBlockPos().equals(m.at) && b.stillValid(p)) b.rig.build(p, m.rig); });
        r.playToServer(Raise.TYPE, Raise.CODEC, (m, c) -> { if (c.player() instanceof ServerPlayer p && p.containerMenu instanceof com.daworld.ironstar.machine.PlanMenu b && b.at.equals(m.at) && b.stillValid(p)) com.daworld.ironstar.machine.WorksBE.build(p, m.at, com.daworld.ironstar.machine.Works.of(m.works)); });
        r.playToServer(Survey.TYPE, Survey.CODEC, (m, c) -> { if (c.player() instanceof ServerPlayer p && p.level().isLoaded(m.at) && p.level().getBlockEntity(m.at) instanceof com.daworld.ironstar.machine.StationBE b && b.near(p)) b.survey(p, m.target); });
        r.playToServer(Press.TYPE, Press.CODEC, (m, c) -> { if (c.player() instanceof ServerPlayer p && p.containerMenu instanceof com.daworld.ironstar.machine.RoomMenu b && b.stillValid(p)) b.press(p, m.at, m.mode); });
        r.playToClient(Rows.TYPE, Rows.CODEC, (m, c) -> com.daworld.ironstar.client.RoomScreen.rows(m.all));
        r.playToClient(Began.TYPE, Began.CODEC, (m, c) -> com.daworld.ironstar.client.ScannerScreen.began(m));
        r.playToClient(Heard.TYPE, Heard.CODEC, (m, c) -> com.daworld.ironstar.client.ScannerScreen.heard(m));
        r.playToClient(Core.TYPE, Core.CODEC, (m, c) -> com.daworld.ironstar.client.CoreScreen.open(m));
    }
}
