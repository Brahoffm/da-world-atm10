package com.daworld.ironstar.world;

import com.daworld.ironstar.Reg5;
import com.daworld.ironstar.Reg6;
import com.daworld.ironstar.IronStar;
import com.daworld.ironstar.item.Suits;
import com.daworld.ironstar.machine.GateBE;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingBreatheEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.*;

/** The Shattered Belt: what it is like to be there, and the way in and out. No air without a sealed suit, little weight, and whoever falls off is caught. */
public final class Belt {
    public static final ResourceKey<Level> KEY = ResourceKey.create(Registries.DIMENSION, IronStar.rl("shattered_belt"));
    public static boolean here(Level l) { return l.dimension() == KEY; }

    // ---- air and weight
    /** something that makes air: a machine, a pad, a room on board */
    public interface Air {
        boolean covers(double x, double y, double z);
        /** it also gives back everyone's weight */
        default boolean weighs() { return false; }
    }
    private static final Map<Level, Set<Air>> AIR = new WeakHashMap<>();
    public static void air(Level l, Air a) { if (l != null && !l.isClientSide) AIR.computeIfAbsent(l, k -> Collections.newSetFromMap(new IdentityHashMap<>())).add(a); }
    public static void noAir(Level l, Air a) { Set<Air> s = l == null || l.isClientSide ? null : AIR.get(l); if (s != null) s.remove(a); }
    public static boolean suited(Player p) { return Suits.sealed(p) || Suits.diving(p); }
    public static boolean breathes(Player p) { if (suited(p)) return true; for (Air a : AIR.getOrDefault(p.level(), Set.of())) if (a.covers(p.getX(), p.getEyeY(), p.getZ())) return true; return false; }
    public static boolean weighs(Player p) { for (Air a : AIR.getOrDefault(p.level(), Set.of())) if (a.weighs() && a.covers(p.getX(), p.getY(), p.getZ())) return true; return false; }
    private static void breathe(LivingBreatheEvent e) {
        if (!(e.getEntity() instanceof Player p) || !here(p.level()) || p.getAbilities().invulnerable || p.isSpectator() || !e.canBreathe()) return;
        if (p.level().isClientSide) { e.setRefillAirAmount(0); return; }                                                         // the server tells the player's own game how much air is left
        if (!breathes(p)) { e.setCanBreathe(false); e.setConsumeAirAmount(1); }
    }
    private static final ResourceLocation LIGHT = IronStar.rl("belt");
    /** a third of the weight, and falls that hurt far less */
    public static void lighten(Player p, boolean on) {
        for (var a : List.of(Attributes.GRAVITY, Attributes.FALL_DAMAGE_MULTIPLIER)) { var i = p.getAttribute(a); if (i == null) continue; if (on && !i.hasModifier(LIGHT)) i.addTransientModifier(new AttributeModifier(LIGHT, a == Attributes.GRAVITY ? -.66 : -.75, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)); else if (!on && i.hasModifier(LIGHT)) i.removeModifier(LIGHT); }
    }
    private static void tick(PlayerTickEvent.Post e) {
        Player q = e.getEntity(); if (!(q instanceof ServerPlayer p)) return; boolean here = here(p.level()); if (here || p.tickCount % 20 == 0) lighten(p, here && !weighs(p)); if (!here || p.isSpectator()) return;
        if (p.getY() < p.level().getMinBuildHeight() - 6) caught(p);
        if (p.tickCount % 40 == 0 && !p.getAbilities().invulnerable && !breathes(p)) p.displayClientMessage(Component.translatable("ironstar.belt.no_air").withColor(0xFF7460), true);
    }

    // ---- there and back
    /** where each gate lets its travellers out */
    private static final class Pads extends SavedData {
        private final Map<String, BlockPos> all = new HashMap<>();
        static Pads of(ServerLevel l) { return l.getDataStorage().computeIfAbsent(new Factory<>(Pads::new, (t, r) -> { Pads p = new Pads(); for (String k : t.getAllKeys()) p.all.put(k, BlockPos.of(t.getLong(k))); return p; }), IronStar.MODID + "_pads"); }
        @Override public CompoundTag save(CompoundTag t, HolderLookup.Provider r) { all.forEach((k, p) -> t.putLong(k, p.asLong())); return t; }
    }
    private static CompoundTag kept(Player p) { CompoundTag all = p.getPersistentData(); if (!all.contains(Player.PERSISTED_NBT_TAG)) all.put(Player.PERSISTED_NBT_TAG, new CompoundTag()); return all.getCompound(Player.PERSISTED_NBT_TAG); }
    /** through an open gate. False when there is nowhere to go */
    public static boolean go(ServerPlayer p, GateBE gate) {
        if (here(p.level())) { home(p); return true; } ServerLevel l = p.server.getLevel(KEY); if (l == null) return false;
        BlockPos pad = pad(l, gate.getLevel().dimension().location() + "|" + gate.getBlockPos().asLong(), gate.getBlockPos()); CompoundTag k = kept(p); k.putString("ironstar_dim", p.level().dimension().location().toString()); k.putLong("ironstar_gate", gate.getBlockPos().asLong()); k.putLong("ironstar_pad", pad.asLong());
        move(p, l, Vec3.atBottomCenterOf(pad.above()).add(0, .1, 2), 180); if (!breathes(p) || !suited(p)) p.displayClientMessage(Component.translatable("ironstar.belt.hello").withColor(0xF2A33A), false); GateBE.award(p, "belt"); return true;
    }
    private static void move(ServerPlayer p, ServerLevel l, Vec3 to, float yaw) { p.stopRiding(); p.resetFallDistance(); p.changeDimension(new DimensionTransition(l, to, Vec3.ZERO, yaw, 0, DimensionTransition.DO_NOTHING)); l.playSound(null, BlockPos.containing(to), SoundEvents.PLAYER_TELEPORT, SoundSource.PLAYERS, 1, .7f); }
    /** back to the gate this player came through, or to their bed when it is gone */
    public static void home(ServerPlayer p) {
        CompoundTag k = kept(p); ResourceLocation d = ResourceLocation.tryParse(k.getString("ironstar_dim")); ServerLevel l = d == null || !k.contains("ironstar_gate") ? null : p.server.getLevel(ResourceKey.create(Registries.DIMENSION, d));
        if (l != null) { BlockPos g = BlockPos.of(k.getLong("ironstar_gate")); l.getChunk(g); if (l.getBlockEntity(g) instanceof GateBE b && b.open()) { move(p, l, b.before(), b.facing().toYRot()); return; } }
        DimensionTransition t = p.findRespawnPositionAndUseSpawnBlock(true, DimensionTransition.DO_NOTHING); if (here(t.newLevel())) { ServerLevel o = p.server.overworld(); BlockPos s = o.getSharedSpawnPos(); move(p, o, Vec3.atBottomCenterOf(o.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, s)), 0); } else move(p, t.newLevel(), t.pos(), t.yRot());
    }
    /** whoever falls off the belt lands on the pad they came by, sore but alive */
    private static void caught(ServerPlayer p) {
        ServerLevel l = p.serverLevel(); CompoundTag k = kept(p); BlockPos pad = k.contains("ironstar_pad") ? BlockPos.of(k.getLong("ironstar_pad")) : pad(l, "lost", BlockPos.ZERO);
        p.resetFallDistance(); p.setDeltaMovement(Vec3.ZERO); p.teleportTo(l, pad.getX() + .5, pad.getY() + 1.1, pad.getZ() + 2.5, 180, 0); if (!p.getAbilities().invulnerable) p.setHealth(Math.max(2, p.getHealth() / 2)); p.displayClientMessage(Component.translatable("ironstar.belt.caught").withColor(0xF2A33A), true); l.playSound(null, pad, SoundEvents.ENDER_EYE_DEATH, SoundSource.PLAYERS, 1, .6f);
    }
    /** the pad for this gate; the first time it is built on the nearest level ground */
    private static BlockPos pad(ServerLevel l, String key, BlockPos near) {
        Pads all = Pads.of(l); BlockPos p = all.all.get(key); if (p == null) { for (BlockPos q : all.all.values()) if (q.distSqr(new BlockPos(near.getX(), q.getY(), near.getZ())) < 48 * 48) p = q; if (p == null) p = land(l, near.getX(), near.getZ()); all.all.put(key, p); all.setDirty(); }
        l.getChunk(p); if (!l.getBlockState(p).is(Reg6.RETURN_PAD.get())) lay(l, p); return p;
    }
    /** a place where a wide square of ground is nearly flat, searched for in a spiral */
    public static BlockPos land(ServerLevel l, int x, int z) {
        var g = l.getChunkSource().getGenerator(); var rs = l.getChunkSource().randomState(); int step = 24;
        for (int r = 0; r < 40; r++) for (int a = -r; a <= r; a++) for (int b = -r; b <= r; b += Math.abs(a) == r ? 1 : Math.max(1, 2 * r)) {
            int cx = x + a * step, cz = z + b * step, low = 999, high = -999; for (int k = 0; k < 9 && high < 999; k++) { int h = g.getBaseHeight(cx + (k % 3 - 1) * 12, cz + (k / 3 - 1) * 12, Heightmap.Types.WORLD_SURFACE_WG, l, rs); if (h <= l.getMinBuildHeight() + 8) high = 999; low = Math.min(low, h); high = Math.max(high, h); }
            if (high < 999 && high - low <= 4) { l.getChunk(cx >> 4, cz >> 4); return new BlockPos(cx, l.getHeight(Heightmap.Types.MOTION_BLOCKING, cx, cz) - 1, cz); }
        }
        return new BlockPos(x, 100, z);
    }
    private static void lay(ServerLevel l, BlockPos p) {
        BlockState deck = Reg5.block("deck_plating").defaultBlockState(), rim = Reg5.block("hazard_hull").defaultBlockState(), light = Reg5.block("deck_light").defaultBlockState();
        for (BlockPos q : BlockPos.betweenClosed(p.offset(-4, 0, -4), p.offset(4, 4, 4))) { int d = Math.max(Math.abs(q.getX() - p.getX()), Math.abs(q.getZ() - p.getZ())), c = Math.abs(q.getX() - p.getX()) + Math.abs(q.getZ() - p.getZ()); if (q.getY() > p.getY()) { if (!l.getBlockState(q).isAir()) l.setBlock(q, Blocks.AIR.defaultBlockState(), 2); } else { l.setBlock(q, d == 0 ? Reg6.RETURN_PAD.get().defaultBlockState() : c == 6 && d == 3 ? light : d == 4 ? rim : deck, 3); BlockPos u = q.below(); if (l.getBlockState(u).canBeReplaced()) l.setBlock(u, rim, 3); } }
    }
    public static void init() { NeoForge.EVENT_BUS.addListener(Belt::breathe); NeoForge.EVENT_BUS.addListener(Belt::tick); }
    public static void clear() { AIR.clear(); }
}
