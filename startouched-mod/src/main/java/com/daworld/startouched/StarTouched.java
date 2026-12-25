package com.daworld.startouched;

import com.daworld.startouched.oru.*;
import com.daworld.startouched.power.Strikes;
import com.daworld.startouched.ship.*;
import net.minecraft.network.chat.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.capabilities.*;
import net.neoforged.neoforge.common.*;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/**
 * Star Touched, an original mod of the Event Horizon pack. All rights reserved.
 * <p>
 * Alien ships, their keeper Oru, and the Rift Forge, which fuses weapons with singularities.
 * <p>
 * The code, the pictures, the models and the recipes were made for this mod; none of it is taken from another mod. The animations run on GeckoLib, a separate library by its own makers.
 */
@Mod(StarTouched.MODID)
public final class StarTouched {
    @SuppressWarnings("unused") private static final String MARK = "Made for Event Horizon and exclusive to it. (c) 2026 Event Horizon (Brahoffm). All rights reserved: not to be copied, reuploaded or put in other packs.";
    public static final String MODID = "startouched"; public static final int STARS = 5;
    public static ResourceLocation rl(String p) { return ResourceLocation.fromNamespaceAndPath(MODID, p); }
    public static MutableComponent tr(String k, Object... a) { return Component.translatable(MODID + "." + k, a); }

    // ---- what a server owner may want to change
    private static final ModConfigSpec.Builder B = new ModConfigSpec.Builder();
    private static final ModConfigSpec.DoubleValue DAMAGE = B.comment("How much of its own damage each star adds to a weapon").defineInRange("damagePerStar", .08, 0, 10), AWAKENED = B.comment("How much of its own damage an awakened weapon gains, in place of its five stars").defineInRange("damageAwakened", .60, 0, 50),
            SPEED = B.comment("How much faster each star makes a weapon").defineInRange("speedPerStar", .02, 0, 1), CRIT = B.comment("The chance of a critical hit each star adds").defineInRange("critPerStar", .04, 0, .2), POWERS = B.comment("How strong the powers of the singularities are, compared with what the tooltips say").defineInRange("powerStrength", 1., 0, 10);
    private static final ModConfigSpec SPEC = B.build();
    private static double get(ModConfigSpec.DoubleValue v) { return SPEC.isLoaded() ? v.get() : v.getDefault(); }
    public static double damage(int stars, boolean awakened) { return awakened ? get(AWAKENED) : stars * get(DAMAGE); }
    public static double speed(int stars) { return stars * get(SPEED); }
    public static double crit(int stars) { return stars * get(CRIT); }
    public static double strength() { return get(POWERS); }

    public StarTouched(IEventBus bus, ModContainer mod) {
        mod.registerConfig(ModConfig.Type.COMMON, SPEC); Reg.init(bus); Strikes.init(); Aboard.init(); Keep.init();
        bus.addListener((EntityAttributeCreationEvent e) -> e.put(Reg.KEEPER.get(), Keeper.attributes().build()));
        bus.addListener((RegisterCapabilitiesEvent e) -> e.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, Reg.FORGE_BE.get(), (b, d) -> b.energy));
        bus.addListener((RegisterPayloadHandlersEvent e) -> { var r = e.registrar("1"); r.playToClient(Talk.Says.TYPE, Talk.Says.CODEC, (m, c) -> c.enqueueWork(() -> Talk.show.accept(m))); r.playToServer(Talk.Answer.TYPE, Talk.Answer.CODEC, (m, c) -> c.enqueueWork(() -> Talk.answered((ServerPlayer) c.player(), m))); });
    }
    /** gives an advancement that nothing but our own code gives */
    public static void award(ServerPlayer p, String id) { var a = p.server.getAdvancements().get(rl(id)); if (a != null) for (String c : p.getAdvancements().getOrStartProgress(a).getRemainingCriteria()) p.getAdvancements().award(a, c); }
}
