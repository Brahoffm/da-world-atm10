package com.daworld.hollowvoid.merchant;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/**
 * /hollow                      your sigils, and whether he is here today
 * /hollow mantle               show or hide the Void Mantle
 * /hollow admin mantle         give yourself the Void Mantle, or take it back
 * /hollow admin respawn        put him back during a visit
 * /hollow admin visit          start a visit now, whatever the day (testing)
 * /hollow admin leave          end the visit now; he warps out
 */
public final class MerchantCommands {
    @SubscribeEvent
    public static void register(RegisterCommandsEvent e) {
        CommandDispatcher<CommandSourceStack> d = e.getDispatcher();
        d.register(Commands.literal("hollow")
                .executes(c -> info(c.getSource()))
                .then(Commands.literal("mantle").executes(c -> mantle(c.getSource())))
                .then(Commands.literal("admin").requires(s -> s.hasPermission(2))
                        .then(Commands.literal("mantle").executes(c -> {
                            ServerPlayer p = c.getSource().getPlayerOrException();
                            CompoundTag pd = KubeData.player(p);
                            boolean has = !pd.getBoolean("dw_mantle");
                            pd.putBoolean("dw_mantle", has); pd.putBoolean("dw_mantle_on", has);
                            MerchantShop.tell(p, has ? "Void Mantle granted." : "Void Mantle removed.", ChatFormatting.LIGHT_PURPLE);
                            return 1;
                        }))
                        .then(Commands.literal("respawn").executes(c -> {
                            var s = c.getSource().getServer();
                            if (MerchantVisits.here(s)) MerchantVisits.summon(s, MerchantVisits.visitDay(s));
                            return 1;
                        }))
                        .then(Commands.literal("visit").executes(c -> { MerchantVisits.startVisit(c.getSource().getServer(), MerchantData.today()); return 1; }))
                        .then(Commands.literal("leave").executes(c -> { MerchantVisits.endVisit(c.getSource().getServer()); return 1; }))));
    }

    static int info(CommandSourceStack src) {
        ServerPlayer p = src.getPlayer();
        if (p == null) return 1;
        var s = src.getServer();
        String msg = "You hold " + MerchantShop.sigils(p) + " Hollow Sigils. ";
        if (MerchantVisits.here(s)) {
            int vd = MerchantVisits.visitDay(s);
            var r = MerchantData.requestFor(vd);
            msg += "He is in the " + MerchantData.HUBS[MerchantData.hubIndex(vd)] + " hub today, seeking " + r.req().count() + " " + r.req().name() + ". Right-click him to trade.";
        } else msg += "He is not here today. He returns tomorrow.";
        p.sendSystemMessage(Component.literal(msg).withStyle(ChatFormatting.LIGHT_PURPLE));
        if (KubeData.player(p).getInt("dw_hollow_points") > 0)
            p.sendSystemMessage(Component.literal("You have a skill point from him waiting. Right-click him to place it.").withStyle(ChatFormatting.AQUA));
        return 1;
    }

    static int mantle(CommandSourceStack src) {
        ServerPlayer p = src.getPlayer();
        if (p == null) return 1;
        CompoundTag pd = KubeData.player(p);
        if (!pd.getBoolean("dw_mantle")) { MerchantShop.tell(p, "The Hollow Merchant sells the Void Mantle for 100 sigils.", ChatFormatting.LIGHT_PURPLE); return 1; }
        boolean on = !pd.getBoolean("dw_mantle_on");
        pd.putBoolean("dw_mantle_on", on);
        MerchantShop.tell(p, on ? "The void unfurls." : "The void settles back into you.", ChatFormatting.LIGHT_PURPLE);
        return 1;
    }
}
