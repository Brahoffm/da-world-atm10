package com.daworld.ironstar.machine;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/** A raised rig or works, as the Control Room, the Cutting Torch and the Memory Card see it. */
public interface Big {
    BlockPos at();
    Plan plan();
    HeatBE.Status status();
    Cell power();
    /** how full its main tank or store is, 0 to 100, or -1 */
    int fill();
    boolean off();
    void off(boolean b);
    /** 0 a redstone signal stops it, 1 it only runs with one, 2 it doesn't care */
    int mode();
    void mode(int m);
    String owner();
    void fold(ServerPlayer p);
    /** a torch held against this block of it: a giant may take off only the part that was meant */
    default void fold(ServerPlayer p, BlockPos at) { fold(p); }
    default Component title() { return plan() == null ? Component.empty() : Component.translatable(plan() instanceof Rig r ? "ironstar.rig." + r.id() : "block.ironstar." + plan().id()); }
    static boolean halted(Big b, boolean signal) { return b.off() || b.mode() == 0 && signal || b.mode() == 1 && !signal; }
}
