package com.daworld.ironstar.machine;

import com.daworld.ironstar.Reg3;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

/** The Works Controller's window: which works to raise */
public class PlanMenu extends AbstractContainerMenu {
    public final BlockPos at;
    public PlanMenu(int id, Inventory inv, BlockPos at) { super(Reg3.PLAN_MENU.get(), id); this.at = at; }
    /** the plans this controller knows */
    public static java.util.List<Works> plans(net.minecraft.world.level.Level l, BlockPos at) { var b = l.getBlockState(at).getBlock(); return java.util.Arrays.stream(Works.values()).filter(w -> w.base() == b).toList(); }
    @Override public boolean stillValid(Player p) { return p.level().getBlockState(at).getBlock() instanceof com.daworld.ironstar.block.WorksControl && p.canInteractWithBlock(at, 4); }
    @Override public ItemStack quickMoveStack(Player p, int i) { return ItemStack.EMPTY; }
}
