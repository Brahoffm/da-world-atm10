package com.daworld.ironstar.machine;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

/** Anything a controller can raise: the rigs of stage 2 and the works of stage 3. */
public interface Plan {
    String id();
    int cells();
    boolean solid(int n);
    /** the cell the controller stands in */
    int core();
    BlockPos cell(BlockPos front, Direction f, int n);
    BlockState shell(Direction f, int n);
    BlockState coreState(Direction f);
    List<ItemStack> parts();
    int[] size();
    static List<Plan> all() { List<Plan> l = new java.util.ArrayList<>(List.of(Rig.CORE_DRILL, Rig.PUMPJACK)); l.addAll(List.of(Works.values())); return l; }
}
