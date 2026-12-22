package com.daworld.vault.bank;

import com.daworld.vault.DaVault;
import net.minecraft.server.level.ServerPlayer;

import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.function.Predicate;

/** FTB Teams parties ("factions"), read by reflection so the mod still runs without FTB Teams (dev client, tests). */
public final class Factions {
    public record Faction(UUID id, String name, UUID leader, boolean owner, boolean officer) {}
    private static final String API = "dev.ftb.mods.ftbteams.api.";
    private static boolean warned;
    /** for GameTests */
    public static Function<ServerPlayer, Faction> testLookup;
    public static Predicate<UUID> testExists;

    private static Object call(String type, Object on, String name, Class<?>[] sig, Object... args) throws ReflectiveOperationException {
        return Class.forName(API + type).getMethod(name, sig).invoke(on, args);
    }
    private static Object manager() throws ReflectiveOperationException {
        return call("FTBTeamsAPI$API", call("FTBTeamsAPI", null, "api", new Class<?>[0]), "getManager", new Class<?>[0]);
    }
    private static void warn(Exception e) { if (!warned) { warned = true; DaVault.LOG.warn("[bank] FTB Teams isn't available; faction vaults are closed", e); } }

    /** the player's party, or null */
    public static Faction of(ServerPlayer p) {
        if (testLookup != null) return testLookup.apply(p);
        try {
            Class<?>[] none = {}, uuid = {UUID.class};
            Object team = ((Optional<?>) call("TeamManager", manager(), "getTeamForPlayer", new Class<?>[]{ServerPlayer.class}, p)).orElse(null);
            if (team == null || !(boolean) call("Team", team, "isPartyTeam", none)) return null;
            Object rank = call("Team", team, "getRankForPlayer", uuid, p.getUUID());
            if (!(boolean) call("TeamRank", rank, "isMemberOrBetter", none)) return null;
            return new Faction((UUID) call("Team", team, "getId", none), ((net.minecraft.network.chat.Component) call("Team", team, "getName", none)).getString(), (UUID) call("Team", team, "getOwner", none),
                    (boolean) call("TeamRank", rank, "isOwner", none), (boolean) call("TeamRank", rank, "isOfficerOrBetter", none));
        } catch (ReflectiveOperationException | RuntimeException e) { warn(e); return null; }
    }

    /** whether a party still exists; true when unsure, so a vault is never taken from a living party */
    static boolean exists(UUID id) {
        if (testExists != null) return testExists.test(id);
        try { return ((Optional<?>) call("TeamManager", manager(), "getTeamByID", new Class<?>[]{UUID.class}, id)).isPresent(); }
        catch (ReflectiveOperationException | RuntimeException e) { warn(e); return true; }
    }
}
