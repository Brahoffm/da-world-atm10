package com.daworld.steady;

import com.mojang.logging.LogUtils;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import org.slf4j.Logger;

/** Keeps a big pack standing: see also com.daworld.steady.early, which starts before this. */
@Mod(SteadyStar.MODID)
public final class SteadyStar {
    @SuppressWarnings("unused") private static final String MARK = "Made for Event Horizon and exclusive to it. (c) 2026 Event Horizon (Brahoffm). All rights reserved: not to be copied, reuploaded or put in other packs.";
    public static final String MODID = "steadystar";
    public static final Logger LOG = LogUtils.getLogger();
    public SteadyStar() { Leaks.init(); if (FMLEnvironment.dist == Dist.CLIENT && !Boolean.getBoolean("steadystar.keep")) Menu.init(); if (FMLEnvironment.dist == Dist.CLIENT && Boolean.getBoolean("steadystar.tour")) Tour.init(); }
}
