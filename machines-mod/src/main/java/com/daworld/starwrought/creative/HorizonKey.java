package com.daworld.starwrought.creative;

import com.daworld.starwrought.Reg;
import com.daworld.starwrought.Starwrought;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.StringUtil;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** Horizon Key: remembers places by name and takes you to any of them, from any world. */
public final class HorizonKey extends Item {
    public static final int MOST = 12, LONG = 24, MARK = 0, GO = 1, FORGET = 2;
    public record Mark(String name, GlobalPos at, float yaw) {
        public static final Codec<Mark> CODEC = RecordCodecBuilder.create(i -> i.group(Codec.STRING.fieldOf("name").forGetter(Mark::name), GlobalPos.CODEC.fieldOf("at").forGetter(Mark::at), Codec.FLOAT.optionalFieldOf("yaw", 0f).forGetter(Mark::yaw)).apply(i, Mark::new));
        public static final StreamCodec<ByteBuf, Mark> STREAM = StreamCodec.composite(ByteBufCodecs.STRING_UTF8, Mark::name, GlobalPos.STREAM_CODEC, Mark::at, ByteBufCodecs.FLOAT, Mark::yaw, Mark::new);
    }
    /** what a button of its window asks for */
    public record Ask(boolean main, int what, int which, String name) implements CustomPacketPayload {
        public static final Type<Ask> TYPE = new Type<>(Starwrought.rl("horizon_key"));
        public static final StreamCodec<ByteBuf, Ask> CODEC = StreamCodec.composite(ByteBufCodecs.BOOL, Ask::main, ByteBufCodecs.VAR_INT, Ask::what, ByteBufCodecs.VAR_INT, Ask::which, ByteBufCodecs.stringUtf8(64), Ask::name, Ask::new);
        @Override public Type<Ask> type() { return TYPE; }
    }
    /** set by the client: opens the window */
    public static Consumer<InteractionHand> open = h -> { };
    public HorizonKey(Properties p) { super(p); }
    public static void register(RegisterPayloadHandlersEvent e) { e.registrar("1").playToServer(Ask.TYPE, Ask.CODEC, (a, c) -> { if (c.player() instanceof ServerPlayer p) asked(p, a); }); }
    public static List<Mark> marks(ItemStack s) { return s.getOrDefault(Reg.MARKS.get(), List.of()); }
    @Override public InteractionResultHolder<ItemStack> use(Level l, Player p, InteractionHand h) { if (l.isClientSide) open.accept(h); return InteractionResultHolder.sidedSuccess(p.getItemInHand(h), l.isClientSide); }
    private static void say(ServerPlayer p, String k, Object... a) { p.displayClientMessage(Component.translatable("starwrought.key." + k, a).withColor(0x5AE4FF), true); }
    /** @return whether it was done */
    public static boolean asked(ServerPlayer p, Ask a) {
        ItemStack s = p.getItemInHand(a.main ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND); if (!(s.getItem() instanceof HorizonKey) || !p.isAlive() || p.isSpectator()) return false;
        List<Mark> l = new ArrayList<>(marks(s));
        if (a.what == MARK) {
            if (l.size() >= MOST) { say(p, "full"); return false; } if (p.level().dimension().location().equals(Crown.HOLLOW)) { say(p, "hollow"); return false; }
            String n = StringUtil.filterText(a.name).strip(); if (n.length() > LONG) n = n.substring(0, LONG); if (n.isEmpty()) n = p.blockPosition().toShortString();
            l.add(new Mark(n, GlobalPos.of(p.level().dimension(), p.blockPosition()), p.getYRot())); s.set(Reg.MARKS.get(), List.copyOf(l)); say(p, "marked", n); return true;
        }
        if (a.which < 0 || a.which >= l.size()) return false; Mark m = l.get(a.which);
        if (a.what == FORGET) { l.remove(a.which); s.set(Reg.MARKS.get(), List.copyOf(l)); return true; }
        if (a.what != GO || p.getCooldowns().isOnCooldown(s.getItem())) return false; ServerLevel to = p.server.getLevel(m.at.dimension()); if (to == null) { say(p, "gone"); return false; }
        p.getCooldowns().addCooldown(s.getItem(), 40); puff(p); var q = m.at.pos(); p.stopRiding(); p.teleportTo(to, q.getX() + .5, q.getY() + .1, q.getZ() + .5, m.yaw, p.getXRot()); p.fallDistance = 0; puff(p); say(p, "there", m.name); return true;
    }
    private static void puff(ServerPlayer p) { p.serverLevel().sendParticles(ParticleTypes.REVERSE_PORTAL, p.getX(), p.getY() + 1, p.getZ(), 90, .3, .7, .3, .25); p.serverLevel().playSound(null, p.blockPosition(), SoundEvents.PLAYER_TELEPORT, SoundSource.PLAYERS, 1, .7f); }
    @Override public void appendHoverText(ItemStack s, TooltipContext c, List<Component> out, TooltipFlag f) { out.add(Component.translatable(getDescriptionId() + ".tip").withColor(0x9AA0BC)); for (Mark m : marks(s)) out.add(Component.literal(" \u2726 " + m.name).withColor(0x5AE4FF)); }
}
