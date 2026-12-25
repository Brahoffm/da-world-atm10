package com.daworld.hollowvoid.menu;

import com.daworld.hollowvoid.merchant.KubeData;
import com.daworld.hollowvoid.merchant.MerchantData;
import com.daworld.hollowvoid.merchant.MerchantVisits;
import com.daworld.hollowvoid.rift.HollowRift;
import com.daworld.hollowvoid.util.Scheduler;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * The Event Horizon Menu (was kubejs/server_scripts/dw_menu.js): /dw or the ; key opens it. The server keeps the logic
 * (travel with a warm-up and cooldown, home, the wild, the Void Mantle toggle) and sends the client what to draw:
 * where the Hollow Merchant is today, this week's Rift boss, the player's sigils and skill points, the rules and news.
 * The player keys are the scripts' own (dw_tp_ready, dw_sigils, dw_hollow_points, dw_mantle, dw_mantle_on).
 */
public final class DwMenu {
    /** name, x and z from world spawn, yaw; the order the client's map uses (the Rift is placed from HollowRift's gate) */
    public record Place(String name, int dx, int dz, float yaw) {}
    public static final List<Place> PLACES = List.of(
            new Place("Spawn", 0, 0, 180), new Place("Frost Hub", 0, -29, 180), new Place("Mushroom Hub", 29, 0, -90),
            new Place("End Hub", 0, 29, 0), new Place("Nether Hub", -29, 0, 90), new Place("The Vault", 26, -26, -135));
    public static final int RIFT = 6;
    static final Set<UUID> travelling = new HashSet<>();

    // ---------- what the client shows ----------
    public static CompoundTag state(ServerPlayer p, String forWhat) {
        MinecraftServer s = p.server;
        CompoundTag d = KubeData.player(p), t = new CompoundTag();
        t.putString("for", forWhat);
        t.putString("name", p.getGameProfile().getName());
        t.putInt("sigils", d.getInt("dw_sigils"));
        t.putInt("points", d.getInt("dw_hollow_points"));
        t.putInt("mantle", d.getBoolean("dw_mantle") ? (d.getBoolean("dw_mantle_on") ? 2 : 1) : 0);
        t.putLong("cooldown", cooldownLeft(p));
        t.putBoolean("travelling", travelling.contains(p.getUUID()));
        // the Hollow Merchant: here every other day at one of the four hubs, gone at midnight
        LocalDateTime now = LocalDateTime.now();
        long toMidnight = ChronoUnit.MILLIS.between(now, now.toLocalDate().plusDays(1).atStartOfDay());
        boolean here = MerchantVisits.here(s);
        t.putInt("merchant", here ? MerchantData.hubIndex(MerchantVisits.visitDay(s)) : -1);
        t.putLong("merchantMs", here ? toMidnight : toMidnight + (MerchantData.isVisitDay(MerchantData.today() + 1) ? 0 : 86_400_000L));
        // the Hollow Rift: this week's boss, the next Monday, and whether this player took the sigils
        t.putString("boss", HollowRift.thisWeek(s).title);
        LocalDateTime monday = LocalDate.now().with(TemporalAdjusters.next(DayOfWeek.MONDAY)).atStartOfDay();
        t.putLong("rotateMs", ChronoUnit.MILLIS.between(now, monday));
        t.putBoolean("cleared", d.getInt("dw_rift_week") == HollowRift.weekNow());
        BlockPos sp = s.overworld().getSharedSpawnPos();
        t.putInt("riftX", (int) Math.floor(HollowRift.BACK.x) - sp.getX());
        t.putInt("riftZ", (int) Math.floor(HollowRift.BACK.z) - sp.getZ());
        t.put("rules", list(MenuConfig.get(MenuConfig.RULES)));
        t.putString("packUrl", MenuConfig.get(MenuConfig.PACK_URL));
        t.putString("guideUrl", MenuConfig.get(MenuConfig.GUIDE_URL));
        ListTag online = new ListTag();
        for (ServerPlayer o : s.getPlayerList().getPlayers()) if (online.size() < 8) online.add(StringTag.valueOf(o.getGameProfile().getName()));
        t.put("online", online);
        t.putInt("onlineCount", s.getPlayerCount());
        t.putInt("maxPlayers", s.getMaxPlayers());
        return t;
    }

    static ListTag list(List<? extends String> l) { ListTag t = new ListTag(); for (String x : l) t.add(StringTag.valueOf(x)); return t; }

    public static void open(ServerPlayer p) { PacketDistributor.sendToPlayer(p, new MenuNet.Show(state(p, "menu"))); }

    // ---------- what the player did ----------
    public static void act(ServerPlayer p, String action, String arg) {
        switch (action) {
            case "open" -> open(p);
            case "status" -> PacketDistributor.sendToPlayer(p, new MenuNet.Show(state(p, "pause")));
            case "travel" -> {
                int i;
                try { i = Integer.parseInt(arg); } catch (NumberFormatException e) { return; }
                if (i >= 0 && i < PLACES.size()) travelTo(p, PLACES.get(i));
                else if (i == RIFT) warmup(p, "the Hollow Rift", q -> {
                    q.teleportTo(q.server.overworld(), HollowRift.BACK.x, HollowRift.BACK.y, HollowRift.BACK.z, -90, 0);
                    arrive(q);
                });
            }
            case "home" -> { close(p); p.server.getCommands().performPrefixedCommand(p.createCommandSourceStack(), "home"); }
            case "wild" -> warmup(p, "the wild", q -> q.server.getCommands().performPrefixedCommand(
                    q.server.createCommandSourceStack().withEntity(q).withPosition(q.position()).withLevel(q.serverLevel())
                            .withPermission(2).withSuppressedOutput(), "function spawnhub:enter"));
            case "mantle" -> {
                CompoundTag d = KubeData.player(p);
                if (!d.getBoolean("dw_mantle")) return;
                boolean on = !d.getBoolean("dw_mantle_on");
                d.putBoolean("dw_mantle_on", on);
                p.sendSystemMessage(Component.literal(on ? "The void unfurls." : "The void settles back into you.").withStyle(ChatFormatting.LIGHT_PURPLE));
                open(p);
            }
            case "link" -> {                       // the client opens links itself; this is the fallback in chat
                String url = "guide".equals(arg) ? MenuConfig.get(MenuConfig.GUIDE_URL) : MenuConfig.get(MenuConfig.PACK_URL);
                p.sendSystemMessage(Component.literal("Event Horizon: ").withStyle(ChatFormatting.AQUA).append(Component.literal("[open link]")
                        .withStyle(Style.EMPTY.withColor(ChatFormatting.GOLD).withUnderlined(true).withClickEvent(new ClickEvent(ClickEvent.Action.OPEN_URL, url)))));
            }
            default -> {}
        }
    }

    static void close(ServerPlayer p) { PacketDistributor.sendToPlayer(p, new MenuNet.Show(closeTag())); }
    static CompoundTag closeTag() { CompoundTag t = new CompoundTag(); t.putString("for", "close"); return t; }

    // ---------- travel ----------
    static long cooldownLeft(ServerPlayer p) { return Math.max(0, KubeData.player(p).getLong("dw_tp_ready") - System.currentTimeMillis()); }

    static void travelTo(ServerPlayer p, Place pl) {
        warmup(p, pl.name(), q -> {
            ServerLevel lvl = q.server.overworld();
            BlockPos sp = lvl.getSharedSpawnPos();
            BlockPos at = findStand(lvl, sp.getX() + pl.dx(), sp.getY(), sp.getZ() + pl.dz());
            q.teleportTo(lvl, at.getX() + 0.5, at.getY(), at.getZ() + 0.5, pl.yaw(), 0);
            arrive(q);
        });
    }

    static void arrive(ServerPlayer q) { q.playNotifySound(SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1f, 1f); }

    /** hold still for the warm-up, then go; moving or logging out cancels it */
    static void warmup(ServerPlayer p, String label, java.util.function.Consumer<ServerPlayer> go) {
        long left = cooldownLeft(p);
        if (left > 0) { p.displayClientMessage(Component.literal("You can travel again in " + (left + 999) / 1000 + "s.").withStyle(ChatFormatting.RED), true); return; }
        if (!travelling.add(p.getUUID())) return;
        close(p);
        double x0 = p.getX(), y0 = p.getY(), z0 = p.getZ();
        p.displayClientMessage(Component.literal("Travelling to " + label + "... hold still").withStyle(ChatFormatting.AQUA), true);
        p.playNotifySound(SoundEvents.PORTAL_TRIGGER, SoundSource.PLAYERS, 0.4f, 1.4f);
        Scheduler.later(MenuConfig.get(MenuConfig.WARMUP_TICKS), "dw menu travel", () -> {
            travelling.remove(p.getUUID());
            if (p.isRemoved() || p.hasDisconnected()) return;
            if (Math.abs(p.getX() - x0) > 1 || Math.abs(p.getY() - y0) > 1 || Math.abs(p.getZ() - z0) > 1) {
                p.displayClientMessage(Component.literal("Travel cancelled: you moved.").withStyle(ChatFormatting.RED), true);
                return;
            }
            KubeData.player(p).putLong("dw_tp_ready", System.currentTimeMillis() + MenuConfig.get(MenuConfig.COOLDOWN_SECONDS) * 1000L);
            go.accept(p);
        });
    }

    static BlockPos findStand(ServerLevel lvl, int x, int y, int z) {
        for (int r = 0; r <= 2; r++) for (int dx = -r; dx <= r; dx++) for (int dz = -r; dz <= r; dz++)
            for (int dy = 3; dy >= -3; dy--) {
                BlockPos feet = new BlockPos(x + dx, y + dy, z + dz);
                var ground = lvl.getBlockState(feet.below());
                if (!ground.isAir() && ground.isSolid() && lvl.getBlockState(feet).isAir() && lvl.getBlockState(feet.above()).isAir()) return feet;
            }
        return new BlockPos(x, y, z);
    }

    @SubscribeEvent
    public static void onCommands(RegisterCommandsEvent e) {
        e.getDispatcher().register(Commands.literal("dw").executes(c -> {
            if (c.getSource().getEntity() instanceof ServerPlayer p) open(p);
            return 1;
        }));
    }
}
