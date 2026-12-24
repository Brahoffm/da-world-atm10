package com.daworld.startouched.oru;

import com.daworld.startouched.*;
import com.daworld.startouched.power.*;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.*;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.function.Consumer;

/** What is said between a player and the keeper of the ship. The server decides everything; the window only shows it. */
public final class Talk {
    /** whether the keeper can awaken a weapon now, or what is missing */
    public enum Rite { NOT_YET, NO_WEAPON, NO_COSMIC, BUSY, READY }
    /** whether the keeper will make a Star of the Sereth */
    public enum Star { NOT_YET, NO_PARTS, BUSY, READY }
    /** thanks: the step that was just finished, or 0 */
    public record Says(int who, int step, int thanks, int count, Rite rite, Star star) implements CustomPacketPayload {
        public static final Type<Says> TYPE = new Type<>(StarTouched.rl("says"));
        public static final StreamCodec<ByteBuf, Says> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Says::who, ByteBufCodecs.VAR_INT, Says::step, ByteBufCodecs.VAR_INT, Says::thanks, ByteBufCodecs.VAR_INT, Says::count, ByteBufCodecs.idMapper(k -> Rite.values()[Math.floorMod(k, Rite.values().length)], Rite::ordinal), Says::rite, ByteBufCodecs.idMapper(k -> Star.values()[Math.floorMod(k, Star.values().length)], Star::ordinal), Says::star, Says::new);
        @Override public Type<Says> type() { return TYPE; }
    }
    public static final int AWAKEN = 0, SHOW = 1, STAR = 2;
    public record Answer(int who, int what) implements CustomPacketPayload {
        public static final Type<Answer> TYPE = new Type<>(StarTouched.rl("answer"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Answer> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Answer::who, ByteBufCodecs.VAR_INT, Answer::what, Answer::new);
        @Override public Type<Answer> type() { return TYPE; }
    }
    /** set by the client: opens the window */
    public static Consumer<Says> show = s -> { };

    static int cosmic(ServerPlayer p) { var i = p.getInventory(); for (int k = 0; k < i.getContainerSize(); k++) if (Power.cosmic(i.getItem(k))) return k; return -1; }
    public static Rite rite(ServerPlayer p, Keeper k) { if (Story.of(p).step < Story.AWAKEN) return Rite.NOT_YET; if (k.busy()) return Rite.BUSY; if (!Touch.ready(p.getMainHandItem())) return Rite.NO_WEAPON; return cosmic(p) < 0 ? Rite.NO_COSMIC : Rite.READY; }
    public static Says open(ServerPlayer p, Keeper k) {
        Story s = Story.of(p); int was = s.step; boolean on = s.advance(p); Says m = new Says(k.getId(), was == 0 ? 0 : s.step, on ? was : 0, s.step == Story.FIGHT ? s.kills : s.best, rite(p, k), star(p, k)); if (p.connection.hasChannel(Says.TYPE)) PacketDistributor.sendToPlayer(p, m); return m;
    }
    public static void answered(ServerPlayer p, Answer a) { if (!(p.level().getEntity(a.who) instanceof Keeper k) || p.distanceToSqr(k) > 100 || !p.isAlive()) return; if (a.what == AWAKEN) awaken(p, k); else if (a.what == SHOW) k.show(p); else if (a.what == STAR) star(p, k, true); }
    /** what one Star of the Sereth takes. Nothing in it waits for a day or a week */
    public static final java.util.LinkedHashMap<String, Integer> STAR_PARTS = new java.util.LinkedHashMap<>(); static { STAR_PARTS.put("starwrought:rift_essence", 8); STAR_PARTS.put("starwrought:star_core", 16); STAR_PARTS.put("starwrought:soul", 256); }
    private static net.minecraft.world.item.Item item(String id) { return net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.parse(id)); }
    public static Star star(ServerPlayer p, Keeper k) { if (Story.of(p).step < Story.DONE) return Star.NOT_YET; if (k.busy()) return Star.BUSY; for (var e : STAR_PARTS.entrySet()) if (p.getInventory().countItem(item(e.getKey())) < e.getValue()) return Star.NO_PARTS; return Star.READY; }
    /** takes the parts and begins; the star is written down in the Keep first, so nothing can lose it */
    public static boolean star(ServerPlayer p, Keeper k, boolean go) {
        if (star(p, k) != Star.READY) return false; for (var e : STAR_PARTS.entrySet()) { var i = item(e.getKey()); p.getInventory().clearOrCountMatchingItems(s -> s.is(i), e.getValue(), p.inventoryMenu.getCraftSlots()); }
        ItemStack out = new ItemStack(com.daworld.startouched.Reg.SERETH.get()); Keep.of(p.server).put(p.getUUID(), out); k.begin(p, out); return true;
    }
    public static boolean awaken(ServerPlayer p, Keeper k) {
        if (rite(p, k) != Rite.READY) return false; ItemStack w = p.getMainHandItem(), out = Touch.awaken(w); p.getInventory().getItem(cosmic(p)).shrink(1); p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, ItemStack.EMPTY); Keep.of(p.server).put(p.getUUID(), out); k.begin(p, out); return true;
    }
}
