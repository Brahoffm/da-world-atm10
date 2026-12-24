package com.daworld.hollowvoid.rift;

import com.daworld.hollowvoid.HollowVoid;
import com.daworld.hollowvoid.merchant.KubeData;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The Hollow Rift (was kubejs/server_scripts/dw_hollow_rift.js): the void gate on the spawn island's west ledge leads
 * to the Hollow (dwquests:the_hollow, from the HollowRift datapack), where this week's boss waits on a floating arena.
 *
 *   The bosses take turns, one a week (the week starts Monday): the Unmade, the Devourer, the Echo.
 *   Walk into either gate's swirl to cross.          Fall off the arena: you land back on the arrival platform.
 *   Step onto the arena: the boss wakes after 10 s; its health grows with every player in the arena.
 *   Kill it: everyone who fought gets the week's Hollow Sigils (once a week each). 10 s later everyone is sent home
 *   and the arena rebuilds itself.
 *   A Call (CallItem) wakes the boss of the player's choice at any time, also after this week's sigils are taken.
 *
 * The player keys (dw_rift_week, dw_sigils) are the script's, in KubeJS's persistent data, so nothing resets.
 * Admins: /hollowrift status | reset | unclaim | start | boss <unmade|devourer|echo|auto>
 */
public final class HollowRift {
    public static final ResourceKey<Level> DIM = ResourceKey.create(Registries.DIMENSION, ResourceLocation.fromNamespaceAndPath("dwquests", "the_hollow"));
    static final int ARENA_Y = 64, HOME_AFTER = 200, WAKE_AFTER = 200;
    public static final Vec3 CENTRE = new Vec3(0.5, ARENA_Y + 1, 0.5);
    static final Vec3 ARRIVE = new Vec3(0.5, 65, -34.5);
    public static final Vec3 BACK = new Vec3(-74.5, 186, 37.5);
    static final float BACK_YAW = -90;

    /** a gate: the swirl's centre and the blocks of its opening (row y -> [from, to] along the gate) */
    record Gate(int plane, int front, Map<Integer, int[]> rows, Vec3 centre, boolean alongZ, double radius) {
        boolean contains(int bx, int by, int bz) {
            int p = alongZ ? bx : bz, along = alongZ ? bz : bx;
            if (p != plane && p != front) return false;
            for (int dy = 0; dy < 3; dy++) { int[] r = rows.get(by + dy); if (r != null && along >= r[0] && along <= r[1]) return true; }
            return false;
        }
    }
    static final Gate ISLAND = new Gate(-82, -81, Map.of(187, new int[]{37, 37}, 188, new int[]{35, 39}, 189, new int[]{34, 40}, 190, new int[]{34, 40},
            191, new int[]{34, 40}, 192, new int[]{34, 40}, 193, new int[]{34, 40}, 194, new int[]{35, 39}), new Vec3(-81.5, 191.41, 37.5), true, 3.8);
    static final Gate HOLLOW = new Gate(-41, -40, Map.of(66, new int[]{0, 0}, 67, new int[]{-1, 1}, 68, new int[]{-2, 2}, 69, new int[]{-1, 1}, 70, new int[]{-1, 1}),
            new Vec3(0.5, 68.77, -40.5), false, 2.3);

    public enum Boss {
        UNMADE("The Unmade", "Something unmade waits ahead"),
        DEVOURER("The Devourer", "Something vast circles in the dark"),
        ECHO("The Echo", "Something waits that moves like you");
        public final String title, hint;
        Boss(String title, String hint) { this.title = title; this.hint = hint; }
    }

    public enum State { IDLE, WAKING, FIGHT, LOOT }
    public static State state = State.IDLE;
    static long tick, wakeAt, lootUntil, since;
    static int empty;
    public static final Set<String> fighters = new HashSet<>();
    static final Map<String, Long> cool = new HashMap<>();
    public static Boss current;
    /** who called this boss back, and with what; null for the week's own */
    static java.util.UUID caller; static net.minecraft.world.item.ItemStack callItem = net.minecraft.world.item.ItemStack.EMPTY;
    static boolean called() { return caller != null; }
    static void forget() { caller = null; callItem = net.minecraft.world.item.ItemStack.EMPTY; }
    /** the boss never got to fight: whoever called it gets the Call back */
    public static void giveBack(MinecraftServer s) {
        ServerPlayer p = caller == null ? null : s.getPlayerList().getPlayer(caller);
        if (p != null) net.neoforged.neoforge.items.ItemHandlerHelper.giveItemToPlayer(p, callItem.copy());
        forget();
    }
    /** wakes the boss of a Call. Returns why not, or null when it did */
    public static String call(ServerPlayer p, CallItem item) {
        return p.level().dimension() != DIM || !inArena(p) ? "where" : answer(p, item);
    }
    /** the rest of a Call, once its user stands on the arena */
    public static String answer(ServerPlayer p, CallItem item) {
        if (p.isSpectator() || state == State.FIGHT || state == State.LOOT || state == State.WAKING && called()) return "busy";
        MinecraftServer s = p.server;
        wake(s, hollowPlayers(s), item.boss);
        caller = p.getUUID(); callItem = new net.minecraft.world.item.ItemStack(item);
        return null;
    }

    // ---------- the week ----------
    public static int weekNow() { return Math.floorDiv((int) LocalDate.now().toEpochDay() + 3, 7); }   // 1 Jan 1970 was a Thursday
    public static Boss thisWeek(MinecraftServer s) {
        CompoundTag d = KubeData.server(s);
        String forced = d.getString("dw_rift_force");
        if (!forced.isEmpty() && d.getInt("dw_rift_force_week") == weekNow()) {
            try { return Boss.valueOf(forced); } catch (IllegalArgumentException ignored) {}
        }
        return Boss.values()[Math.floorMod(weekNow(), 3)];
    }
    static boolean claimed(ServerPlayer p) { return KubeData.player(p).getInt("dw_rift_week") == weekNow(); }

    static boolean inArena(ServerPlayer p) {
        if (p.level().dimension() != DIM) return false;
        double x = p.getX() - 0.5, z = p.getZ() - 0.5;
        return Math.sqrt(x * x + z * z) <= RiftBoss.ARENA_R && p.getY() >= ARENA_Y && p.getY() < ARENA_Y + 30;
    }
    static List<ServerPlayer> hollowPlayers(MinecraftServer s) {
        List<ServerPlayer> out = new ArrayList<>();
        for (ServerPlayer p : s.getPlayerList().getPlayers()) if (p.level().dimension() == DIM) out.add(p);
        return out;
    }

    // ---------- talking ----------
    static void title(ServerPlayer p, String text, String sub, net.minecraft.ChatFormatting c, net.minecraft.ChatFormatting sc) {
        p.connection.send(new ClientboundSetTitleTextPacket(Component.literal(text).withStyle(c)));
        p.connection.send(new ClientboundSetSubtitleTextPacket(Component.literal(sub).withStyle(sc)));
    }
    static void bar(ServerPlayer p, String text, net.minecraft.ChatFormatting c) { p.displayClientMessage(Component.literal(text).withStyle(c), true); }
    static void tell(ServerPlayer p, Component c) { p.sendSystemMessage(c); }
    static void sound(ServerPlayer p, SoundEvent s, float pitch) { p.playNotifySound(s, SoundSource.PLAYERS, 1, pitch); }
    static final net.minecraft.ChatFormatting DP = net.minecraft.ChatFormatting.DARK_PURPLE, LP = net.minecraft.ChatFormatting.LIGHT_PURPLE,
            GOLD = net.minecraft.ChatFormatting.GOLD, GRAY = net.minecraft.ChatFormatting.GRAY;

    // ---------- crossing ----------
    static void toHollow(MinecraftServer s, ServerPlayer p) {
        ServerLevel h = s.getLevel(DIM);
        if (h == null) return;
        p.teleportTo(h, ARRIVE.x, ARRIVE.y, ARRIVE.z, 0, 0);
        p.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 40, 0, true, false));
        p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 60, 0, true, false));
        Boss b = thisWeek(s);
        title(p, "The Hollow", claimed(p) ? "You have taken its sigils this week" : "This week: " + b.title + ". " + b.hint, DP, LP);
        sound(p, SoundEvents.PORTAL_TRAVEL, 0.6f);
    }
    static void toIsland(MinecraftServer s, ServerPlayer p) {
        p.teleportTo(s.overworld(), BACK.x, BACK.y, BACK.z, BACK_YAW, 0);
        p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 60, 0, true, false));
        sound(p, SoundEvents.ENDERMAN_TELEPORT, 0.7f);
    }

    // ---------- the fight ----------
    static void wake(MinecraftServer s, List<ServerPlayer> ps) { wake(s, ps, thisWeek(s)); }
    static void wake(MinecraftServer s, List<ServerPlayer> ps, Boss which) {
        state = State.WAKING; wakeAt = tick + WAKE_AFTER; fighters.clear(); forget();
        current = which;
        for (ServerPlayer p : ps) { title(p, current.title + " stirs", "It wakes in 10 seconds", DP, LP); sound(p, SoundEvents.WARDEN_EMERGE, 0.6f); }
    }

    static void summon(MinecraftServer s, List<ServerPlayer> ps) {
        ServerLevel h = s.getLevel(DIM);
        if (h == null) return;
        clearBosses(h);
        int n = 0;
        for (ServerPlayer p : ps) if (inArena(p)) n++;
        n = Math.max(1, n);
        start(h, current, CENTRE, n);
        HollowVoid.LOG.info("[hollowvoid] the Hollow's {} woke for {} player(s)", current.title, n);
        state = State.FIGHT; empty = 0; since = tick;
        for (ServerPlayer p : ps) {
            title(p, current.title.toUpperCase(), n > 1 ? "Stronger for each of you (" + n + ")" : "Alone, then", DP, LP);
            sound(p, SoundEvents.WITHER_SPAWN, 0.5f);
        }
    }

    /** start `boss` in the arena around `centre` (also used by tests and the showcase) */
    public static RiftBoss start(ServerLevel level, Boss boss, Vec3 centre, int players) {
        return switch (boss) {
            case UNMADE -> com.daworld.hollowvoid.rift.unmade.UnmadeCore.begin(level, centre, players);
            case DEVOURER -> com.daworld.hollowvoid.rift.devourer.Devourer.begin(level, centre, players);
            case ECHO -> com.daworld.hollowvoid.rift.echo.Echo.begin(level, centre, players);
        };
    }

    public static void bossDied(MinecraftServer s) {
        state = State.LOOT; lootUntil = tick + HOME_AFTER;
        int week = weekNow(), reward = RiftConfig.REWARD.get();
        List<String> paid = new ArrayList<>();
        for (ServerPlayer p : hollowPlayers(s)) if (inArena(p)) fighters.add(p.getGameProfile().getName());
        for (ServerPlayer p : s.getPlayerList().getPlayers()) {
            String n = p.getGameProfile().getName();
            if (!fighters.contains(n)) continue;
            if (called()) called(p);
            if (claimed(p)) { if (!called()) tell(p, Component.literal("You have already taken the Hollow's sigils this week. They return on Monday.").withStyle(GRAY)); continue; }
            CompoundTag d = KubeData.player(p);
            d.putInt("dw_rift_week", week);
            d.putInt("dw_sigils", d.getInt("dw_sigils") + reward);
            paid.add(n);
            tell(p, Component.literal((current == null ? "It" : current.title) + " is undone. ").withStyle(DP)
                    .append(Component.literal("+" + reward + " Hollow Sigils").withStyle(GOLD))
                    .append(Component.literal(" (" + d.getInt("dw_sigils") + " now).").withStyle(GRAY)));
        }
        for (ServerPlayer p : hollowPlayers(s)) {
            title(p, "UNDONE", paid.contains(p.getGameProfile().getName()) ? "+" + reward + " Hollow Sigils" : called() ? "It can be called again" : "The Hollow is quiet again", DP, GOLD);
            sound(p, SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, 1);
        }
        HollowVoid.LOG.info("[hollowvoid] {} was killed; sigils for: {}", current, paid);
    }

    /** what a boss that was called back leaves each of its fighters, on top of its relic: no week to wait for */
    static void called(ServerPlayer p) {
        int n = RiftConfig.CALL_REWARD.get(), marks = RiftConfig.CALL_MARKS.get(); CompoundTag d = KubeData.player(p);
        if (n > 0) { d.putInt("dw_sigils", d.getInt("dw_sigils") + n); tell(p, Component.literal("+" + n + " Hollow Sigil" + (n > 1 ? "s" : "")).withStyle(GOLD).append(Component.literal(" (" + d.getInt("dw_sigils") + " now) for the boss you called back.").withStyle(GRAY))); }
        if (marks > 0) net.neoforged.neoforge.items.ItemHandlerHelper.giveItemToPlayer(p, new net.minecraft.world.item.ItemStack(com.daworld.hollowvoid.ModRegistry.HOLLOW_MARK.get(), marks));
    }

    static void closeHollow(MinecraftServer s) {
        for (ServerPlayer p : hollowPlayers(s)) { toIsland(s, p); title(p, "The Hollow lets you go", "", LP, LP); }
        reset(s);
    }

    public static void reset(MinecraftServer s) {
        ServerLevel h = s.getLevel(DIM);
        if (h != null) clearBosses(h);
        s.getCommands().performPrefixedCommand(s.createCommandSourceStack().withSuppressedOutput().withPermission(4), "function dwrift:reset_arena");
        state = State.IDLE; fighters.clear(); empty = 0; forget();
    }

    static void clearBosses(ServerLevel h) {
        AABB box = new AABB(CENTRE, CENTRE).inflate(80, 120, 80);
        for (Entity e : h.getEntitiesOfClass(Entity.class, box, e -> e instanceof RiftBoss || e instanceof VoidOrb || e instanceof VoidPool)) e.discard();
    }

    static boolean bossAlive(ServerLevel h) {
        return !h.getEntitiesOfClass(RiftBoss.class, new AABB(CENTRE, CENTRE).inflate(80, 120, 80), b -> b.isMain() && b.isAlive()).isEmpty();
    }

    @SubscribeEvent
    public static void onDeath(LivingDeathEvent e) {
        if (e.getEntity() instanceof RiftBoss b && b.isMain() && state == State.FIGHT && b.level().dimension() == DIM && b.getServer() != null)
            bossDied(b.getServer());
    }

    @SubscribeEvent
    public static void onStarted(ServerStartedEvent e) { state = State.IDLE; ServerLevel h = e.getServer().getLevel(DIM); if (h != null) clearBosses(h); }

    // ---------- every tick ----------
    @SubscribeEvent
    public static void onTick(ServerTickEvent.Post e) {
        MinecraftServer s = e.getServer();
        tick++;
        ServerLevel islandLv = null, hollowLv = s.getLevel(DIM);
        boolean anyHollow = false;
        for (ServerPlayer p : s.getPlayerList().getPlayers()) {
            String name = p.getGameProfile().getName();
            int bx = p.getBlockX(), by = p.getBlockY(), bz = p.getBlockZ();
            boolean ready = cool.getOrDefault(name, 0L) < tick && !p.isSpectator();
            if (p.level().dimension() == Level.OVERWORLD) {
                double dx = p.getX() - ISLAND.centre.x, dz = p.getZ() - ISLAND.centre.z;
                if (dx * dx + dz * dz < 48 * 48 && Math.abs(p.getY() - ISLAND.centre.y) < 40) islandLv = p.serverLevel();
                if (ready && ISLAND.contains(bx, by, bz)) { cool.put(name, tick + 60); toHollow(s, p); }
            } else if (p.level().dimension() == DIM) {
                anyHollow = true;
                if (ready && HOLLOW.contains(bx, by, bz)) { cool.put(name, tick + 60); toIsland(s, p); continue; }
                if (p.getY() < ARENA_Y - 30) {                            // fell into the void: back to the arrival platform
                    p.teleportTo(p.serverLevel(), ARRIVE.x, ARRIVE.y, ARRIVE.z, 0, 0);
                    p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 60, 0, true, false));
                    bar(p, "The void spits you back out.", LP);
                }
            }
        }
        if (islandLv != null) swirl(islandLv, ISLAND, tick);
        if (anyHollow && hollowLv != null) swirl(hollowLv, HOLLOW, tick);

        if (tick % 10 != 0) return;
        List<ServerPlayer> ps = hollowPlayers(s);
        switch (state) {
            case IDLE -> {
                boolean eligible = false;
                for (ServerPlayer p : ps) if (inArena(p) && !p.isSpectator() && !p.isCreative() && !claimed(p)) eligible = true;
                if (eligible) wake(s, ps);
                else for (ServerPlayer p : ps) if (inArena(p) && claimed(p)) bar(p, thisWeek(s).title + " sleeps until Monday. A Call wakes it sooner.", GRAY);
            }
            case WAKING -> {
                long left = (wakeAt - tick + 19) / 20;
                for (ServerPlayer p : ps) bar(p, current.title + " wakes in " + left + "...", DP);
                if (hollowLv != null) hollowLv.sendParticles(ParticleTypes.PORTAL, CENTRE.x, CENTRE.y + 1, CENTRE.z, 20, 0, 0, 0, 2.5);
                if (ps.isEmpty()) { giveBack(s); state = State.IDLE; }
                else if (tick >= wakeAt) summon(s, ps);
            }
            case FIGHT -> {
                for (ServerPlayer p : ps) if (inArena(p)) fighters.add(p.getGameProfile().getName());
                if (ps.isEmpty()) { if (++empty >= 120) { HollowVoid.LOG.info("[hollowvoid] arena empty for a minute: the boss sleeps again"); reset(s); } }
                else empty = 0;
                if (tick % 100 == 0 && tick - since > 100 && hollowLv != null && !bossAlive(hollowLv) && state == State.FIGHT) {
                    HollowVoid.LOG.warn("[hollowvoid] the Hollow's boss is gone without dying: back to sleep");
                    giveBack(s);
                    for (ServerPlayer p : ps) p.teleportTo(hollowLv, ARRIVE.x, ARRIVE.y, ARRIVE.z, 0, 0);
                    reset(s);
                }
            }
            case LOOT -> {
                long secs = (lootUntil - tick + 19) / 20;
                for (ServerPlayer p : ps) bar(p, "The Hollow closes in " + secs + "s", LP);
                if (tick >= lootUntil) closeHollow(s);
            }
        }
    }

    // the swirl in a gate (same design as tools/rift_fx.py)
    static void swirl(ServerLevel lv, Gate g, long t) {
        double side = t % 2 == 0 ? 0.18 : -0.18, k = g.radius / 3.8, TAU = Math.PI * 2;
        for (int arm = 0; arm < 3; arm++) for (int i = 0; i < 14; i++) {
            double sN = (i + 1) / 14.0, r = (0.35 + 3.45 * sN) * k, a = arm * TAU / 3 + 2.6 * sN - 0.09 * t;
            float[] col = {(float) (1.0 - 0.38 * sN), (float) (0.80 - 0.60 * sN), (float) (1.0 - 0.05 * sN)};
            put(lv, g, side, r * Math.sin(a), r * Math.cos(a), col, new float[]{0.30f, 0.05f, 0.55f}, (float) ((1.7 - 0.8 * sN) * Math.max(0.7, k)));
        }
        for (int h = 0; h < 6; h++) {
            double ha = lv.random.nextDouble() * TAU, hr = g.radius * Math.sqrt(lv.random.nextDouble());
            put(lv, g, side * 1.3, hr * Math.sin(ha), hr * Math.cos(ha), new float[]{0.32f, 0.08f, 0.55f}, new float[]{0.10f, 0f, 0.20f}, (float) (2.6 * Math.max(0.7, k)));
        }
        for (int j = 0; j < 8; j++) {
            double ra = j * TAU / 8 + 0.2 * t;
            put(lv, g, side, 0.6 * k * Math.sin(ra), 0.6 * k * Math.cos(ra), new float[]{1f, 0.9f, 1f}, new float[]{0.7f, 0.3f, 1f}, 1.2f);
        }
        if (t % 2 == 0) lv.sendParticles(ParticleTypes.PORTAL, g.centre.x, g.centre.y, g.centre.z, 5, 0, 0, 0, 1.3 * k);
        if (t % 3 == 0) for (int m = 0; m < 6; m++) {
            double sa = lv.random.nextDouble() * TAU;
            put(lv, g, side, (g.radius + 0.25) * Math.sin(sa), (g.radius + 0.25) * Math.cos(sa), new float[]{0.85f, 0.45f, 1f}, new float[]{0.35f, 0.05f, 0.60f}, 1f);
        }
    }
    static void put(ServerLevel lv, Gate g, double across, double u, double v, float[] c0, float[] c1, float s) {
        Vec3 c = g.centre;
        Vec3 p = g.alongZ ? new Vec3(c.x + across, c.y + u, c.z + v) : new Vec3(c.x + v, c.y + u, c.z + across);
        lv.sendParticles(RiftBoss.dust(c0, c1, s), p.x, p.y, p.z, 1, 0, 0, 0, 0);
    }

    // ---------- the Hollow can't be broken or built on (admins in creative can) ----------
    @SubscribeEvent
    public static void onBreak(BlockEvent.BreakEvent e) {
        if (e.getLevel() instanceof Level l && l.dimension() == DIM && !(e.getPlayer().isCreative() && e.getPlayer().hasPermissions(2))) e.setCanceled(true);
    }
    @SubscribeEvent
    public static void onPlace(BlockEvent.EntityPlaceEvent e) {
        if (e.getLevel() instanceof Level l && l.dimension() == DIM && !(e.getEntity() instanceof net.minecraft.world.entity.player.Player p && p.isCreative() && p.hasPermissions(2)))
            e.setCanceled(true);
    }

    // ---------- /hollowrift (admins) ----------
    @SubscribeEvent
    public static void onCommands(RegisterCommandsEvent e) {
        e.getDispatcher().register(Commands.literal("hollowrift").requires(src -> src.hasPermission(2))
                .then(Commands.literal("status").executes(c -> {
                    MinecraftServer s = c.getSource().getServer();
                    String msg = "Hollow Rift: " + state.name().toLowerCase() + ", " + hollowPlayers(s).size() + " player(s) in the Hollow, week " + weekNow()
                            + ", this week's boss: " + thisWeek(s).title + ".";
                    if (c.getSource().getEntity() instanceof ServerPlayer p) msg += " You " + (claimed(p) ? "have" : "have not") + " claimed this week.";
                    String m = msg;
                    c.getSource().sendSuccess(() -> Component.literal(m).withStyle(LP), false);
                    return 1;
                }))
                .then(Commands.literal("reset").executes(c -> {
                    reset(c.getSource().getServer());
                    c.getSource().sendSuccess(() -> Component.literal("The Hollow is reset and its boss sleeps.").withStyle(LP), false);
                    return 1;
                }))
                .then(Commands.literal("unclaim").executes(c -> {
                    if (c.getSource().getEntity() instanceof ServerPlayer p) KubeData.player(p).putInt("dw_rift_week", 0);
                    c.getSource().sendSuccess(() -> Component.literal("You can claim the Hollow's sigils again this week.").withStyle(LP), false);
                    return 1;
                }))
                .then(Commands.literal("start").executes(c -> {                 // wake it now (testing)
                    MinecraftServer s = c.getSource().getServer();
                    forget(); current = thisWeek(s);
                    summon(s, hollowPlayers(s));
                    return 1;
                }))
                .then(Commands.literal("boss").then(Commands.argument("which", StringArgumentType.word())
                        .suggests((c, b) -> { for (String n : new String[]{"unmade", "devourer", "echo", "auto"}) b.suggest(n); return b.buildFuture(); })
                        .executes(c -> {
                            String w = StringArgumentType.getString(c, "which").toUpperCase();
                            CompoundTag d = KubeData.server(c.getSource().getServer());
                            if (w.equals("AUTO")) d.remove("dw_rift_force");
                            else {
                                try { Boss.valueOf(w); } catch (IllegalArgumentException x) { c.getSource().sendFailure(Component.literal("unmade, devourer, echo or auto")); return 0; }
                                d.putString("dw_rift_force", w); d.putInt("dw_rift_force_week", weekNow());
                            }
                            c.getSource().sendSuccess(() -> Component.literal("This week's boss: " + thisWeek(c.getSource().getServer()).title + ".").withStyle(LP), false);
                            return 1;
                        }))));
    }
}
