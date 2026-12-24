package com.daworld.startouched.ship;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.neoforged.fml.ModList;

import java.lang.reflect.*;

/** The ship keeps its air and its weight in the Shattered Belt. IronStar Industries may be missing, so it is only reached by name. */
public final class AirLink {
    public static final double REACH = 44;
    private static final org.slf4j.Logger LOG = com.mojang.logging.LogUtils.getLogger();
    private static Method on, off; private static Class<?> air; private static boolean looked;
    private static boolean there() {
        if (!looked) { looked = true; if (ModList.get().isLoaded("ironstar")) try { Class<?> b = Class.forName("com.daworld.ironstar.world.Belt"), a = Class.forName("com.daworld.ironstar.world.Belt$Air"); on = b.getMethod("air", Level.class, a); off = b.getMethod("noAir", Level.class, a); air = a; } catch (ReflectiveOperationException x) { LOG.warn("No air for the ship: IronStar Industries has changed", x); } } return air != null;
    }
    static boolean covers(BlockPos p, double x, double y, double z) { return p.distToCenterSqr(x, y, z) < REACH * REACH; }
    /** registers the air round a forge and returns what {@link #off} needs to take it away again */
    public static Object on(Level l, BlockPos p, Object was) {
        if (!there()) return null; off(l, was); Object a = Proxy.newProxyInstance(air.getClassLoader(), new Class<?>[]{air}, (self, m, v) -> switch (m.getName()) { case "covers" -> covers(p, (Double) v[0], (Double) v[1], (Double) v[2]); case "weighs" -> true; case "hashCode" -> System.identityHashCode(self); case "equals" -> self == v[0]; default -> "ship air"; });
        try { on.invoke(null, l, a); } catch (ReflectiveOperationException x) { return null; } return a;
    }
    public static void off(Level l, Object a) { if (a != null && l != null) try { off.invoke(null, l, a); } catch (ReflectiveOperationException ignored) { } }
}
