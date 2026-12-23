package com.daworld.starhold.line;

import com.daworld.starhold.Reg;
import net.minecraft.core.Direction;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.SlotItemHandler;

/** the window of one head */
public class HeadMenu extends AbstractContainerMenu {
    public static final int MODE = 0, ITEMS = 4, FLUIDS = 5, POWER = 6, DENY = 7, SIGNAL = 8, PRIORITY = 20, KEEP = 40; public static final int CHIP = 49, CHIP_X = 40; public static final int[] STEP = {-64, -10, -1, 1, 10, 64};
    private final Head head; private final ContainerData data;
    public static HeadMenu client(int id, Inventory inv, RegistryFriendlyByteBuf b) { var p = b.readBlockPos(); Direction d = b.readEnum(Direction.class); return new HeadMenu(id, inv, inv.player.level().getBlockEntity(p) instanceof PipeBE q ? q.head(d) : null); }
    public HeadMenu(int id, Inventory inv, Head h) {
        super(Reg.HEAD_MENU.get(), id); head = h; boolean here = inv.player.level().isClientSide || h == null;
        data = here ? new SimpleContainerData(6) : new ContainerData() {
            @Override public int get(int k) { return switch (k) { case 0 -> h.mode.ordinal(); case 1 -> h.flags(); case 2 -> h.priority; case 3 -> h.keep; case 4 -> h.status.ordinal(); default -> Math.min(9999, h.pipe.reach()); }; }
            @Override public void set(int k, int v) { } @Override public int getCount() { return 6; }
        };
        addDataSlots(data); ItemStackHandler cards = here ? new ItemStackHandler(4) { @Override public int getSlotLimit(int k) { return 1; } @Override public boolean isItemValid(int k, ItemStack s) { return s.getItem() instanceof Card.CardItem c && (c.card == Card.SPEED || !HeadMenu.this.has(c.card)); } } : h.cards, filter = here ? new ItemStackHandler(9) : h.filter;
        for (int k = 0; k < 4; k++) addSlot(new SlotItemHandler(cards, k, 116 + k * 18, 57));
        for (int k = 0; k < 9; k++) addSlot(new Ghost(filter, k, 10 + k * 18, 90));
        for (int q = 0; q < 3; q++) for (int c = 0; c < 9; c++) addSlot(new Slot(inv, 9 + q * 9 + c, 19 + c * 18, 157 + q * 18)); for (int c = 0; c < 9; c++) addSlot(new Slot(inv, c, 19 + c * 18, 215));
        addSlot(new SlotItemHandler(here ? new ItemStackHandler(1) { @Override public int getSlotLimit(int k) { return 1; } @Override public boolean isItemValid(int k, ItemStack s) { return s.getItem() instanceof ChipItem; } } : h.pipe.chip, 0, CHIP_X, 57));
    }
    public Head.Mode mode() { return Head.Mode.values()[data.get(0) & 3]; } public boolean flag(int bit) { return (data.get(1) >> bit & 1) > 0; } public int priority() { return data.get(2); } public int keep() { return data.get(3); } public Head.Status status() { return Head.Status.values()[data.get(4) % Head.Status.values().length]; } public int reach() { return data.get(5); }
    public boolean has(Card c) { for (int k = 0; k < 4; k++) if (slots.size() > k && slots.get(k).getItem().getItem() instanceof Card.CardItem i && i.card == c) return true; return false; }
    @Override public boolean clickMenuButton(Player p, int id) {
        if (head == null || !stillValid(p)) return false;
        if (id < 4) head.mode = Head.Mode.values()[Math.max(0, id)]; else if (id == ITEMS) head.items = !head.items; else if (id == FLUIDS) head.fluids = !head.fluids; else if (id == POWER) head.power = !head.power; else if (id == DENY) head.deny = !head.deny; else if (id == SIGNAL) head.signal = !head.signal;
        else if (id >= PRIORITY && id < PRIORITY + 6) head.priority = Math.clamp(head.priority + STEP[id - PRIORITY], -999, 999); else if (id >= KEEP && id < KEEP + 6) head.keep = Math.clamp(head.keep + (head.keep == 1 && STEP[id - KEEP] > 1 ? STEP[id - KEEP] - 1 : STEP[id - KEEP]), 1, 32000); else return false;
        head.changed(); return true;
    }
    @Override public void clicked(int slot, int b, ClickType t, Player p) { if (!Ghost.click(this, slot, t)) super.clicked(slot, b, t, p); }
    @Override public boolean stillValid(Player p) { return head != null && !head.pipe.isRemoved() && p.distanceToSqr(head.pipe.getBlockPos().getCenter()) < 64 && head.pipe.end(head.side) == PipeBlock.End.HEAD; }
    @Override public ItemStack quickMoveStack(Player p, int i) {
        Slot s = slots.get(i); if (!s.hasItem()) return ItemStack.EMPTY; ItemStack mv = s.getItem(), was = mv.copy(); if (i < 4 || i == CHIP) { if (!moveItemStackTo(mv, 13, 49, true)) return ItemStack.EMPTY; } else if (mv.getItem() instanceof ChipItem) { if (!moveItemStackTo(mv, CHIP, CHIP + 1, false)) return ItemStack.EMPTY; } else if (mv.getItem() instanceof Card.CardItem) { if (!moveItemStackTo(mv, 0, 4, false)) return ItemStack.EMPTY; } else { Ghost.add(this, mv, 4, 13); return ItemStack.EMPTY; }
        if (mv.isEmpty()) s.setByPlayer(ItemStack.EMPTY); else s.setChanged(); return mv.getItem() instanceof Card.CardItem && !mv.isEmpty() ? ItemStack.EMPTY : was;
    }
}
