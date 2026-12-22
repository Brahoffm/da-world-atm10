package com.daworld.hollowvoid.rift.echo;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

/** One of the Echo's mirrors: smaller, weaker, drawn see-through; it only walks and slashes. */
public class EchoClone extends Echo {
    public static final float SCALE = 1.4f;

    public EchoClone(EntityType<? extends EchoClone> type, Level level) { super(type, level); }

    @Override public boolean isClone() { return true; }
    @Override protected float scale() { return SCALE; }
}
