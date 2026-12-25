package com.daworld.startouched.client;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;

/** Development only: starts our own checks. The build leaves this class and everything it starts out of the jar (see build.gradle), so nothing in the mod itself may refer to them. */
@EventBusSubscriber(modid = "startouched", bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
final class DevHook {
    @SubscribeEvent static void on(FMLCommonSetupEvent e) { e.enqueueWork(DevTour::init); }
}
