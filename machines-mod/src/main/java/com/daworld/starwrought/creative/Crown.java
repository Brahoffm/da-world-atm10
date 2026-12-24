package com.daworld.starwrought.creative;

import com.daworld.starwrought.Reg;
import com.daworld.starwrought.Starwrought;
import com.daworld.starwrought.gear.Gear;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/** Voidwalker's Crown: nothing can hurt whoever wears it, and the void carries them back. Not in the Hollow Rift: its bosses have to be beaten. It also does all a Cosmic Helmet does. */
public final class Crown extends Gear.Armor {
    static final ResourceLocation HOLLOW = ResourceLocation.fromNamespaceAndPath("dwquests", "the_hollow");
    /** where each wearer last stood on firm ground, and in which world */
    private record Ground(Level level, Vec3 at) { }
    private static final Map<Player, Ground> STOOD = new WeakHashMap<>();
    public Crown(Holder<ArmorMaterial> m, Properties p) { super(m, ArmorItem.Type.HELMET, p); }
    public static boolean guards(Entity e) { return e instanceof Player p && p.getItemBySlot(EquipmentSlot.HEAD).getItem() instanceof Crown && !p.level().dimension().location().equals(HOLLOW); }
    private static boolean stops(LivingEntity e, DamageSource s) { return guards(e) && !s.is(DamageTypeTags.BYPASSES_INVULNERABILITY); }
    public static void init() {
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, (LivingIncomingDamageEvent e) -> { if (stops(e.getEntity(), e.getSource())) { e.setCanceled(true); e.getEntity().clearFire(); } });
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, (LivingDeathEvent e) -> { if (stops(e.getEntity(), e.getSource())) { e.setCanceled(true); e.getEntity().setHealth(e.getEntity().getMaxHealth()); } });
        NeoForge.EVENT_BUS.addListener((PlayerTickEvent.Post e) -> { if (e.getEntity() instanceof ServerPlayer p) tick(p); });
    }
    public static void tick(ServerPlayer p) {
        if (!guards(p) || p.isSpectator()) return;
        if (p.getY() < p.level().getMinBuildHeight() - 4) { back(p); return; }
        if (p.tickCount % 10 == 0 && p.onGround() && firm(p.level(), p.position())) STOOD.put(p, new Ground(p.level(), p.position()));
    }
    private static boolean firm(Level l, Vec3 at) { BlockPos b = BlockPos.containing(at.x, at.y - .2, at.z); return !l.getBlockState(b).getCollisionShape(l, b).isEmpty(); }
    /** out of the void: to where they last stood, or to the world's spawn when that is gone */
    public static void back(ServerPlayer p) {
        Ground g = STOOD.get(p); ServerLevel l = p.serverLevel(); Vec3 to = g != null && g.level == l && firm(l, g.at) ? g.at : null;
        if (to == null) { l = p.server.overworld(); BlockPos s = l.getSharedSpawnPos(); l.getChunk(s); to = Vec3.atBottomCenterOf(l.getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, s)); }
        p.stopRiding(); p.setDeltaMovement(Vec3.ZERO); p.teleportTo(l, to.x, to.y + .1, to.z, p.getYRot(), p.getXRot()); p.fallDistance = 0; p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 60, 0, true, false));
        l.sendParticles(ParticleTypes.REVERSE_PORTAL, to.x, to.y + 1, to.z, 80, .3, .6, .3, .2); l.playSound(null, p.blockPosition(), SoundEvents.PLAYER_TELEPORT, SoundSource.PLAYERS, 1, .6f); p.displayClientMessage(Component.translatable("starwrought.crown.back").withColor(0xBA68FF), true);
    }
    @Override public ResourceLocation getArmorTexture(ItemStack s, Entity e, EquipmentSlot slot, ArmorMaterial.Layer layer, boolean inner) { return Starwrought.rl("textures/models/armor/voidwalker_crown.png"); }
    @Override public void appendHoverText(ItemStack s, TooltipContext c, List<Component> out, TooltipFlag f) { for (int k = 1; k < 4; k++) out.add(Component.translatable(getDescriptionId() + ".tip" + k).withColor(0x9AA0BC)); }
}
