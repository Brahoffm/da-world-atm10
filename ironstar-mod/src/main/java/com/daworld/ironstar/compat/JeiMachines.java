package com.daworld.ironstar.compat;

import com.daworld.ironstar.*;
import com.daworld.ironstar.machine.Making;
import net.minecraft.world.level.ItemLike;

/** the item that stands for each kind of recipe */
public final class JeiMachines {
    public static ItemLike of(Making.Kind k) { return switch (k) { case CRUCIBLE -> Reg.CRUCIBLE; case BENCH -> Reg.BENCH; case CRUSHER -> Reg.CRUSHER; case KILN -> Reg.KILN; case GRINDER -> Reg.POWERED_CRUSHER; case WIRE -> Reg.WIRE_MILL; case PRESS -> Reg.PRESS; case WASHER -> Reg.WASHER; case COMPRESSOR -> Reg.COMPRESSOR; default -> Reg3.CONTROLLER; }; }
}
