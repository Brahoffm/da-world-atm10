package com.daworld.vault.bank;

import com.daworld.vault.DaVault;
import com.daworld.vault.ModRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.UuidArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.nio.file.Files;
import java.util.List;
import java.util.UUID;

/**
 * Puts the bankers behind the counter and opens the bank. They stand on the markers the spawn build places
 * (tags dw_banker_personal / dw_banker_faction); the KubeJS version's villagers there are replaced.
 */
public final class BankerEvents {
    static final int VAULT_RANGE = 120;
    private static int ticks;
    private static Boolean old;

    /** the KubeJS bank must not run beside this one: both would keep their own copy of a tab and items could double */
    static boolean oldScript(MinecraftServer s) {
        if (old == null) {
            old = Files.exists(s.getServerDirectory().resolve("kubejs/server_scripts/dw_bank.js"));
            if (old) DaVault.LOG.error("[bank] kubejs/server_scripts/dw_bank.js is still installed. Delete it and restart; until then the mod's bank stays closed.");
        }
        return old;
    }

    @SubscribeEvent public static void tick(ServerTickEvent.Post e) { if (++ticks % 600 == 40 && !oldScript(e.getServer())) place(e.getServer().overworld()); }
    @SubscribeEvent public static void stopped(ServerStoppedEvent e) { Banks.forget(); old = null; ticks = 0; }

    /** one banker on each marker, no doubles, and none of the old villagers */
    public static void place(ServerLevel lvl) {
        for (boolean personal : new boolean[]{true, false}) {
            String tag = personal ? "dw_banker_personal" : "dw_banker_faction";
            EntityType<Banker> type = personal ? ModRegistry.NYX.get() : ModRegistry.ORION.get();
            for (Entity m : lvl.getEntities(EntityType.MARKER, x -> x.getTags().contains(tag))) {
                AABB near = m.getBoundingBox().inflate(8);
                lvl.getEntitiesOfClass(Villager.class, near, v -> v.getTags().contains("dw_banker")).forEach(Entity::discard);
                List<Banker> here = lvl.getEntitiesOfClass(Banker.class, near, b -> b.getType() == type);
                here.stream().skip(1).forEach(Entity::discard);
                if (here.isEmpty()) summon(lvl, personal, m.position(), 45);
            }
        }
    }

    public static Banker summon(ServerLevel lvl, boolean personal, Vec3 at, float yaw) {
        Banker b = (personal ? ModRegistry.NYX : ModRegistry.ORION).get().create(lvl);
        b.moveTo(at.x, at.y, at.z, yaw, 0);
        b.setYHeadRot(yaw); b.setYBodyRot(yaw);
        b.setCustomName(Component.literal(personal ? "Nyx" : "Orion").withStyle(personal ? ChatFormatting.AQUA : ChatFormatting.GOLD, ChatFormatting.BOLD)
                .append(Component.literal(personal ? " - Personal Banker" : " - Faction Banker").withStyle(s -> s.withColor(ChatFormatting.GRAY).withBold(false))));
        b.setCustomNameVisible(true);
        lvl.addFreshEntity(b);
        return b;
    }

    // the spawn is claimed: like the Merchant's, these run first and even when a claim has cancelled the click
    @SubscribeEvent(priority = EventPriority.HIGHEST, receiveCanceled = true)
    public static void interact(PlayerInteractEvent.EntityInteract e) {
        if (!(e.getTarget() instanceof Banker b)) return;
        e.setCanceled(true);
        e.setCancellationResult(InteractionResult.SUCCESS);
        if (e.getHand() == InteractionHand.MAIN_HAND && e.getEntity() instanceof ServerPlayer p && !p.isSpectator()) { b.greet(); BankMenu.open(p, b.personal(), b.position()); }
    }

    /** the vault blocks on the counter open the nearest banker's window */
    @SubscribeEvent(priority = EventPriority.HIGHEST, receiveCanceled = true)
    public static void block(PlayerInteractEvent.RightClickBlock e) {
        Level l = e.getLevel();
        BlockPos at = e.getPos(), sp = l.getSharedSpawnPos();
        if (l.dimension() != Level.OVERWORLD || !l.getBlockState(at).is(Blocks.VAULT) || Math.abs(at.getX() - sp.getX()) > VAULT_RANGE || Math.abs(at.getZ() - sp.getZ()) > VAULT_RANGE) return;
        List<Banker> near = l.getEntitiesOfClass(Banker.class, new AABB(at).inflate(12));
        if (near.isEmpty()) return;
        e.setCanceled(true);
        e.setCancellationResult(InteractionResult.SUCCESS);
        if (e.getHand() != InteractionHand.MAIN_HAND || !(e.getEntity() instanceof ServerPlayer p) || p.isSpectator()) return;
        Vec3 c = Vec3.atCenterOf(at);
        Banker b = near.stream().min(java.util.Comparator.comparingDouble(x -> x.distanceToSqr(c))).get();
        b.greet(); BankMenu.open(p, b.personal(), c);
    }

    /**
     * Admins only: /dwbank [faction] opens your bank (or your faction's vault) anywhere; /dwbank place puts the bankers back;
     * /dwbank orphans lists vaults whose party is gone; /dwbank assign <vault id> <player> gives one to that player's faction.
     */
    @SubscribeEvent public static void commands(RegisterCommandsEvent e) {
        e.getDispatcher().register(Commands.literal("dwbank").requires(s -> s.hasPermission(2))
                .executes(c -> { BankMenu.open(c.getSource().getPlayerOrException(), true, null); return 1; })
                .then(Commands.literal("faction").executes(c -> { BankMenu.open(c.getSource().getPlayerOrException(), false, null); return 1; }))
                .then(Commands.literal("place").executes(c -> { place(c.getSource().getServer().overworld()); return 1; }))
                .then(Commands.literal("orphans").executes(c -> {
                    MinecraftServer s = c.getSource().getServer();
                    List<UUID> l = Banks.orphans(s);
                    c.getSource().sendSuccess(() -> Component.literal(l.isEmpty() ? "Every vault has a faction." : "Vaults without a faction:"), false);
                    for (UUID id : l) c.getSource().sendSuccess(() -> Component.literal(id + " - " + Banks.node(s, false, id).getInt("tabs") + " tabs").withStyle(ChatFormatting.GRAY), false);
                    return l.size();
                }))
                .then(Commands.literal("assign").then(Commands.argument("vault", UuidArgument.uuid()).then(Commands.argument("player", EntityArgument.player()).executes(c -> {
                    MinecraftServer s = c.getSource().getServer();
                    UUID id = UuidArgument.getUuid(c, "vault");
                    Factions.Faction f = Factions.of(EntityArgument.getPlayer(c, "player"));
                    String no = !Banks.orphans(s).contains(id) ? "That isn't a vault without a faction." : f == null ? "That player has no faction." : Banks.node(s, false, f.id()).getInt("tabs") > 0 ? "Their faction already has a vault." : null;
                    if (no != null) { c.getSource().sendFailure(Component.literal(no)); return 0; }
                    Banks.assign(s, id, f.id());
                    c.getSource().sendSuccess(() -> Component.literal("Vault given to " + f.name() + "."), true);
                    return 1;
                })))));
    }

    /** mod bus */
    public static void attributes(EntityAttributeCreationEvent e) { e.put(ModRegistry.NYX.get(), Banker.attributes().build()); e.put(ModRegistry.ORION.get(), Banker.attributes().build()); }
}
