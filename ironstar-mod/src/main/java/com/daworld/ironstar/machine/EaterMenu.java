package com.daworld.ironstar.machine;

import com.daworld.ironstar.Reg6;
import com.daworld.ironstar.block.EaterBlocks.Deck;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;

/** The Worldeater's window: what the next stage needs, its rods and teeth, its store, and its rooms */
public class EaterMenu extends AbstractContainerMenu {
    public static final int LOAD = 100, MODE = 101, EXPORT = 102, NEXT = 103, LAST = 104, CRUSH = 105, SEND = 106, STAGE = 199, ROOM = 200, STORE = 3, UPS = 30, ROOMS = 34, SUPPLIES = 41, OWN = 48;
    public final EaterBE be; public final ContainerData data; public final DataSlot burn;
    public EaterMenu(int id, Inventory inv, EaterBE b) {
        super(Reg6.EATER_MENU.get(), id); be = b; data = b.getLevel().isClientSide ? new SimpleContainerData(17) : b.data;
        addSlot(new MachineSlot(this, b.head, 0, 26, 66)); for (int k = 0; k < 2; k++) addSlot(new MachineSlot(this, b.rods, k, 26, 22 + k * 20)); for (int k = 0; k < 27; k++) addSlot(new MachineSlot(this, b.store, k, 65 + k % 9 * 18, 124 + k / 9 * 18) { @Override public boolean mayPlace(ItemStack s) { return false; } }); for (int k = 0; k < 4; k++) addSlot(new MachineSlot(this, b.ups, k, 48, 22 + k * 20));
        for (int k = 0; k < 7; k++) addSlot(room(b.circuits, k, 14 + k % 2 * 22)); for (int k = 0; k < 7; k++) addSlot(room(b.supplies, k, 240 + k % 2 * 22));
        for (int q = 0; q < 3; q++) for (int c = 0; c < 9; c++) addSlot(new Slot(inv, 9 + q * 9 + c, 65 + c * 18, 186 + q * 18)); for (int c = 0; c < 9; c++) addSlot(new Slot(inv, c, 65 + c * 18, 244)); addDataSlots(data); addSlot(new Catalyst.Place(this, b, 262, 194)); burn = addDataSlot(b.burning());
    }
    private MachineSlot room(net.neoforged.neoforge.items.ItemStackHandler h, int k, int x) { return new MachineSlot(this, h, k, x, 134 + k / 2 * 20) { @Override public boolean isActive() { return be.has(k); } @Override public boolean mayPlace(ItemStack s) { return isActive() && super.mayPlace(s); } }; }
    private int two(int i) { return data.get(i) & 0x7FFF | data.get(i + 1) << 15; }
    public HeatBE.Status status() { return HeatBE.Status.values()[Math.floorMod(data.get(0), HeatBE.Status.values().length)]; }
    public int stage() { return data.get(1) & 7; }
    public boolean building() { return (data.get(1) & 8) > 0; }
    public boolean folding() { return (data.get(1) & 16) > 0; }
    public int energy() { return two(2); }
    public int mode() { return data.get(4) & 3; }
    public boolean export() { return (data.get(4) & 4) > 0; }
    public boolean crush() { return (data.get(4) & 8) > 0; }
    public boolean send() { return (data.get(4) & 16) > 0; }
    public int done() { return data.get(5); }
    public int makes() { return two(6); }
    public int seam() { return two(8); }
    /** how much of a room's supply is left, in thousandths */
    public int left(int room) { return data.get(10 + room); }
    @Override public void broadcastChanges() { if (be.getLevel() != null && be.getLevel().getGameTime() % 40 == 0) be.ask(); super.broadcastChanges(); }
    @Override public boolean clickMenuButton(Player p, int id) {
        if (!be.near(p) || !(p instanceof ServerPlayer sp)) return false; if (id >= STAGE && id < ROOM + 7) { be.pick(id - ROOM); return true; }
        switch (id) { case LOAD -> { return be.load(sp); } case MODE -> be.mode(be.mode() + 1); case EXPORT -> be.export(!be.export()); case NEXT, LAST -> { if (!be.has(Deck.SORTER)) return false; be.look(id == NEXT ? 1 : -1); } case CRUSH -> { if (!be.has(Deck.CRUSHER)) return false; be.act(sp, Deck.CRUSHER.ordinal(), sp.blockPosition()); } case SEND -> { if (!be.has(Deck.RELAY)) return false; be.act(sp, Deck.RELAY.ordinal(), sp.blockPosition()); } default -> { return false; } } return true;
    }
    @Override public boolean stillValid(Player p) { return be.near(p); }
    @Override public ItemStack quickMoveStack(Player p, int i) {
        Slot s = slots.get(i); if (!s.hasItem()) return ItemStack.EMPTY; ItemStack mv = s.getItem().copy(), was = mv.copy();
        if (i < OWN || i >= OWN + 36) { if (!moveItemStackTo(mv, OWN, OWN + 36, true)) return ItemStack.EMPTY; }
        else if (!moveItemStackTo(mv, 0, STORE, false) && !moveItemStackTo(mv, SUPPLIES, OWN, false) && !moveItemStackTo(mv, UPS, SUPPLIES, false) && !moveItemStackTo(mv, OWN + 36, OWN + 37, false) && !(i < OWN + 27 ? moveItemStackTo(mv, OWN + 27, OWN + 36, false) : moveItemStackTo(mv, OWN, OWN + 27, false))) return ItemStack.EMPTY;
        s.setByPlayer(mv.isEmpty() ? ItemStack.EMPTY : mv); return was;
    }
}
