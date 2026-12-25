package com.daworld.hollowvoid.merchant;

import com.daworld.hollowvoid.ModRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.ArrayList;
import java.util.UUID;

/**
 * His visits: every other day (server's local date) he appears at one of four spots on the spawn island and leaves
 * at midnight. Server data keys are the script's own (dw_hollow_here, dw_hollow_visit, dw_hollow_uuid), which the
 * Event Horizon menu reads to show where he is.
 */
public final class MerchantVisits {
    static int ticks;

    @SubscribeEvent
    public static void tick(ServerTickEvent.Post e) {
        if (++ticks % 600 != 0 || Boolean.getBoolean("dwquests.noVisits")) return;     // every 30 seconds
        check(e.getServer());
    }

    public static void check(MinecraftServer s) {
        CompoundTag d = KubeData.server(s);
        int day = MerchantData.today();
        boolean here = d.getBoolean("dw_hollow_here");
        if (MerchantData.isVisitDay(day)) {
            if (!here || d.getInt("dw_hollow_visit") != day) startVisit(s, day);
            else if (merchant(s) == null) summon(s, day);                               // after a restart, chunk unload or /kill
        } else if (here) endVisit(s);
    }

    public static boolean here(MinecraftServer s) { return KubeData.server(s).getBoolean("dw_hollow_here"); }
    public static int visitDay(MinecraftServer s) { return KubeData.server(s).getInt("dw_hollow_visit"); }

    /** the live merchant, or null if he isn't loaded */
    public static HollowMerchant merchant(MinecraftServer s) {
        String id = KubeData.server(s).getString("dw_hollow_uuid");
        if (id.isEmpty()) return null;
        try {
            Entity e = s.overworld().getEntity(UUID.fromString(id));
            return e instanceof HollowMerchant m && m.isAlive() && !m.departing() ? m : null;
        } catch (IllegalArgumentException ex) { return null; }
    }

    /** removes every copy of him: the mod's, and the old KubeJS villager */
    static void removeAll(MinecraftServer s, boolean warp) {
        ServerLevel lvl = s.overworld();
        var list = new ArrayList<HollowMerchant>();
        for (Entity e : lvl.getAllEntities()) if (e instanceof HollowMerchant m) list.add(m);
        for (HollowMerchant m : list) { if (warp) m.depart(); else m.discard(); }
        MerchantShop.run(s, "execute in minecraft:overworld run kill @e[type=minecraft:villager,tag=" + MerchantData.TAG + "]");
        KubeData.server(s).putString("dw_hollow_uuid", "");
    }

    static BlockPos findStand(ServerLevel lvl, int x, int y, int z) {
        for (int r = 0; r <= 2; r++) for (int dx = -r; dx <= r; dx++) for (int dz = -r; dz <= r; dz++)
            for (int dy = 3; dy >= -2; dy--) {
                BlockPos feet = new BlockPos(x + dx, y + dy, z + dz);
                var ground = lvl.getBlockState(feet.below());
                if (!ground.isAir() && ground.isSolid() && lvl.getBlockState(feet).isAir() && lvl.getBlockState(feet.above()).isAir()) return feet;
            }
        return new BlockPos(x, y, z);
    }

    public static HollowMerchant summon(MinecraftServer s, int day) {
        removeAll(s, false);
        ServerLevel lvl = s.overworld();
        BlockPos sp = lvl.getSharedSpawnPos();
        int[] spot = MerchantData.SPOTS[MerchantData.hubIndex(day)];
        BlockPos at = findStand(lvl, sp.getX() + spot[0], sp.getY(), sp.getZ() + spot[1]);
        return place(lvl, at, (float) (Mth.atan2(spot[0], -spot[1]) * Mth.RAD_TO_DEG));   // faces the middle of the island
    }

    /** puts him at a spot and records him as the visit's merchant */
    public static HollowMerchant place(ServerLevel lvl, BlockPos at, float yaw) {
        HollowMerchant m = new HollowMerchant(ModRegistry.HOLLOW_MERCHANT.get(), lvl);
        m.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, yaw, 0);
        m.setYHeadRot(yaw); m.setYBodyRot(yaw);
        m.setCustomName(Component.literal("The Hollow Merchant").withStyle(ChatFormatting.DARK_PURPLE));
        m.setCustomNameVisible(true);
        m.setNoAi(true);
        m.setSilent(true);
        lvl.addFreshEntity(m);
        KubeData.server(lvl.getServer()).putString("dw_hollow_uuid", m.getStringUUID());
        lvl.sendParticles(ParticleTypes.REVERSE_PORTAL, at.getX() + 0.5, at.getY() + 1, at.getZ() + 0.5, 120, 0.4, 1, 0.4, 0.05);
        return m;
    }

    public static void startVisit(MinecraftServer s, int day) {
        CompoundTag d = KubeData.server(s);
        d.putInt("dw_hollow_visit", day);
        d.putBoolean("dw_hollow_here", true);
        summon(s, day);
        var r = MerchantData.requestFor(day);
        MerchantShop.announce(s, "The Hollow Merchant has arrived in one of the spawn hubs. He seeks: " + r.req().count() + " " + r.req().name()
                + " (" + MerchantData.TIERS.get(r.tier()).name() + ").");
    }

    public static void endVisit(MinecraftServer s) {
        KubeData.server(s).putBoolean("dw_hollow_here", false);
        removeAll(s, true);                                     // he warps out
        MerchantShop.announce(s, "The Hollow Merchant has faded back into the dark.");
    }
}
