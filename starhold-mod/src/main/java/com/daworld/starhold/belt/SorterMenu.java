package com.daworld.starhold.belt;

import com.daworld.starhold.Reg;
import com.daworld.starhold.line.Ghost;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.ItemStackHandler;

/** a sorter's window: what goes left and what goes right. The rest goes straight on */
public class SorterMenu extends AbstractContainerMenu {
    private final BeltBE be;
    public static SorterMenu client(int id, Inventory inv, RegistryFriendlyByteBuf b) { return new SorterMenu(id, inv, inv.player.level().getBlockEntity(b.readBlockPos()) instanceof BeltBE q ? q : null); }
    public SorterMenu(int id, Inventory inv, BeltBE b) {
        super(Reg.SORTER_MENU.get(), id); be = b; ItemStackHandler h = b == null || inv.player.level().isClientSide ? new ItemStackHandler(15) : b.lists;
        for (int k = 0; k < 5; k++) addSlot(new Ghost(h, k, 74 + k * 18, 24)); for (int k = 0; k < 5; k++) addSlot(new Ghost(h, 10 + k, 74 + k * 18, 46));
        for (int q = 0; q < 3; q++) for (int c = 0; c < 9; c++) addSlot(new Slot(inv, 9 + q * 9 + c, 10 + c * 18, 90 + q * 18)); for (int c = 0; c < 9; c++) addSlot(new Slot(inv, c, 10 + c * 18, 148));
    }
    @Override public void clicked(int slot, int b, ClickType t, Player p) { if (!Ghost.click(this, slot, t)) super.clicked(slot, b, t, p); }
    @Override public boolean stillValid(Player p) { return be != null && !be.isRemoved() && p.distanceToSqr(be.getBlockPos().getCenter()) < 64; }
    @Override public ItemStack quickMoveStack(Player p, int i) { if (slots.get(i).hasItem()) Ghost.add(this, slots.get(i).getItem(), 0, 5); return ItemStack.EMPTY; }
}
