package com.daworld.hollowvoid.scythe;

import com.daworld.hollowvoid.util.Fx;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** Reap, the kill implosion, the held effects and the "ready" announcements. */
public final class ScytheEvents {
    private static final Map<UUID, Long> LAST_ARC = new HashMap<>();
    private static final Set<String> TOLD = new HashSet<>();     // uuid + skill + ready time, once announced

    static boolean isScythe(ItemStack s) { return s.getItem() instanceof VoidScytheItem; }

    @SubscribeEvent
    public static void onIncomingDamage(LivingIncomingDamageEvent event) {
        LivingEntity victim = event.getEntity();
        DamageSource src = event.getSource();
        if (victim.level().isClientSide || !(src.getEntity() instanceof Player p) || victim instanceof Player) return;
        if (ScytheSkills.BUSY.contains(p.getUUID()) || src.getDirectEntity() != p || !src.is(DamageTypes.PLAYER_ATTACK)) return;
        if (!isScythe(p.getMainHandItem())) return;
        long t = p.level().getGameTime();
        Long last = LAST_ARC.get(p.getUUID());
        boolean arc = last == null || t - last >= 6;
        if (arc) LAST_ARC.put(p.getUUID(), t);
        ScytheSkills.reap(p, victim, event.getAmount(), arc);
    }

    @SubscribeEvent
    public static void onDeath(LivingDeathEvent event) {
        LivingEntity m = event.getEntity();
        if (m.level().isClientSide || m instanceof Player) return;
        if (event.getSource().getEntity() instanceof Player p && isScythe(p.getMainHandItem())) ScytheSkills.soul(m);
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player p = event.getEntity();
        if (p.level().isClientSide || p.isSpectator() || p.isInvisible()) return;
        ItemStack held = p.getMainHandItem();
        if (!isScythe(held)) return;
        long tc = p.level().getGameTime();
        if (tc % 2 != 0) return;
        ScytheSkills.heldEffects(p, tc);
        if (tc % 20 == 0) {
            ScytheCooldowns cd = VoidScytheItem.cooldowns(held);
            announce(p, "Void Harvest", cd.harvestReady(), tc);
            announce(p, "Rift Step", cd.riftReady(), tc);
        }
    }

    private static void announce(Player p, String name, long ready, long now) {
        if (ready <= 0 || now < ready || now - ready > 200) return;    // only right after it comes back
        if (TOLD.add(p.getUUID() + name + ready)) VoidScytheItem.say(p, name + " ready", true);
    }

    /** Effect blocks left behind if the server stopped mid-skill never come back. */
    @SubscribeEvent
    public static void onJoin(EntityJoinLevelEvent event) {
        if (event.loadedFromDisk() && event.getEntity() instanceof Display.BlockDisplay d && d.getTags().contains(Fx.TAG)) event.setCanceled(true);
    }
}
