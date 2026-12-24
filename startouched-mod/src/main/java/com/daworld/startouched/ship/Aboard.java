package com.daworld.startouched.ship;

import com.daworld.startouched.*;
import com.daworld.startouched.forge.*;
import com.daworld.startouched.oru.*;
import com.mojang.datafixers.util.Pair;
import net.minecraft.core.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.*;
import net.minecraft.sounds.*;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.*;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Finding a ship, stepping aboard and back, and catching whoever falls off. */
public final class Aboard {
    public static final TagKey<Structure> SHIPS = TagKey.create(Registries.STRUCTURE, StarTouched.rl("ships"));
    /** a ship this near can be stepped onto */
    public static final int STEP = 200; private static final int FAR = 110;
    /** the forge of the nearest ship, or null; it is only sure to be there once its chunk has been made */
    public static BlockPos find(ServerLevel l, BlockPos from) {
        var all = l.registryAccess().registryOrThrow(Registries.STRUCTURE).getTag(SHIPS); if (all.isEmpty()) return null; Pair<BlockPos, Holder<Structure>> f = l.getChunkSource().getGenerator().findNearestMapStructure(l, all.get(), from, 60, false);
        return f == null || !(f.getSecond().value() instanceof ShipStructure s) ? null : s.middle(new ChunkPos(f.getFirst())).offset(ShipPlan.FORGE);
    }
    public static ForgeBE forge(Level l, BlockPos p) { return l.getBlockEntity(p) instanceof ForgeBE b && b.bound() ? b : null; }
    /** the forge whose ship this player is on, or null */
    public static ForgeBE on(ServerPlayer p) { GlobalPos s = Story.of(p).ship; return s == null || s.dimension() != p.level().dimension() || s.pos().distToCenterSqr(p.position()) > FAR * FAR || !p.level().isLoaded(s.pos()) ? null : forge(p.level(), s.pos()); }

    public static boolean board(ServerPlayer p, BlockPos at) {
        ServerLevel l = p.serverLevel(); l.getChunk(at); ForgeBE f = forge(l, at); if (f == null) return false; Story s = Story.of(p); if (on(p) == null) s.from = GlobalPos.of(l.dimension(), p.blockPosition()); s.ship = GlobalPos.of(l.dimension(), at); arrive(p, f); StarTouched.award(p, "aboard"); return true;
    }
    private static void arrive(ServerPlayer p, ForgeBE f) { Direction d = f.getBlockState().getValue(ForgeBlock.FACING); move(p, Vec3.atBottomCenterOf(ShipPlan.from(f.getBlockPos(), d, ShipPlan.ARRIVE)), d.getOpposite().toYRot()); }
    public static boolean leave(ServerPlayer p) { Story s = Story.of(p); if (s.from == null || s.from.dimension() != p.level().dimension()) return false; Vec3 to = Vec3.atBottomCenterOf(s.from.pos()); s.ship = null; s.from = null; move(p, to, p.getYRot()); return true; }
    private static void move(ServerPlayer p, Vec3 to, float yaw) { ServerLevel l = p.serverLevel(); puff(l, p.position()); p.stopRiding(); p.resetFallDistance(); p.setDeltaMovement(Vec3.ZERO); p.teleportTo(l, to.x, to.y + .05, to.z, yaw, 0); puff(l, to); }
    private static void puff(ServerLevel l, Vec3 v) { l.sendParticles(ParticleTypes.REVERSE_PORTAL, v.x, v.y + 1, v.z, 70, .3, .8, .3, .15); l.playSound(null, v.x, v.y, v.z, SoundEvents.CHORUS_FRUIT_TELEPORT, SoundSource.PLAYERS, 1, .6f); }

    /** whoever steps off over the void is set down on the ship again */
    private static void tick(PlayerTickEvent.Post e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return; Story s = p.hasData(Reg.STORY) ? Story.of(p) : null; if (s == null || s.ship == null) return;
        if (p.getY() < p.level().getMinBuildHeight() + 2 && !p.isSpectator() && !p.getAbilities().flying && !p.isFallFlying()) { ForgeBE f = on(p); if (f != null) { arrive(p, f); p.displayClientMessage(StarTouched.tr("caught").withColor(0xB79AE0), true); } }
        else if (p.tickCount % 40 == 0 && (s.ship.dimension() != p.level().dimension() || s.ship.pos().distToCenterSqr(p.position()) > FAR * FAR * 4)) { s.ship = null; s.from = null; }
    }
    /** the ship always has its keeper */
    public static void keeper(ServerLevel l, ForgeBE f) {
        Vec3 at = Vec3.atBottomCenterOf(ShipPlan.from(f.getBlockPos(), f.getBlockState().getValue(ForgeBlock.FACING), ShipPlan.KEEPER)); if (!l.isPositionEntityTicking(BlockPos.containing(at)) || l.getNearestPlayer(at.x, at.y, at.z, 48, false) == null || !l.getEntitiesOfClass(Keeper.class, new AABB(at, at).inflate(12)).isEmpty()) return;
        Keeper k = Reg.KEEPER.get().create(l); if (k == null) return; float yaw = f.getBlockState().getValue(ForgeBlock.FACING).toYRot() + 25; k.moveTo(at.x, at.y, at.z, yaw, 0); k.setYBodyRot(yaw); k.setYHeadRot(yaw); l.addFreshEntity(k);
    }
    public static void init() { NeoForge.EVENT_BUS.addListener(Aboard::tick); NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerChangedDimensionEvent e) -> { if (e.getEntity().hasData(Reg.STORY)) { Story s = Story.of(e.getEntity()); s.ship = null; s.from = null; } }); }
}
