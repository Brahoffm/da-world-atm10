package com.daworld.ironstar.machine;

import com.daworld.ironstar.Reg3;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.state.BlockState;

/** The Control Room: one screen for every rig and works its owner's team has. */
public class RoomBE extends WorksBE {
    public RoomBE(BlockPos p, BlockState s) { super(Reg3.ROOM_BE.get(), p, s, 0, 0, 0); }
    @Override protected HeatBE.Status work() { return HeatBE.Status.WORKING; }
    @Override public AbstractContainerMenu createMenu(int id, Inventory inv, Player p) { return new RoomMenu(id, inv, this); }
}
