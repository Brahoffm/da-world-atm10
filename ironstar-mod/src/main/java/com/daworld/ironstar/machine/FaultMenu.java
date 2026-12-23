package com.daworld.ironstar.machine;

import com.daworld.ironstar.Reg7;
import com.daworld.ironstar.block.FaultBlocks.Shed;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;

/** The Faultbreaker's window: what the next stage needs, the pressure and what the pumps are set to, its store, and its rooms */
public class FaultMenu extends AbstractContainerMenu {
    public static final int LOAD = 100, MODE = 101, EXPORT = 102, STEER = 103, RELEASE = 104, LESS = 110, MORE = 111, LESS_1 = 112, MORE_1 = 113, STAGE = 199, ROOM = 200, SAND = 1, HUSK = 3, STORE = 4, UPS = 13, ROOMS = 17, SUPPLIES = 24, OWN = 31;
    public final FaultBE be; public final ContainerData data; public final DataSlot burn;
    public FaultMenu(int id, Inventory inv, FaultBE b) {
        super(Reg7.FAULT_MENU.get(), id); be = b; data = b.getLevel().isClientSide ? new SimpleContainerData(21) : b.data;
        addSlot(new MachineSlot(this, b.head, 0, 11, 124)); for (int k = 0; k < 2; k++) addSlot(new MachineSlot(this, b.sand, k, 37 + k * 18, 124)); addSlot(new MachineSlot(this, b.husks, 0, 81, 124) { @Override public boolean isActive() { return be.has(Shed.HUSK); } @Override public boolean mayPlace(ItemStack s) { return isActive() && super.mayPlace(s); } });
        for (int k = 0; k < 9; k++) addSlot(new MachineSlot(this, b.store, k, 60 + k * 18, 146) { @Override public boolean mayPlace(ItemStack s) { return false; } }); for (int k = 0; k < 4; k++) addSlot(new MachineSlot(this, b.ups, k, 107 + k * 18, 124));
        for (int k = 0; k < 7; k++) addSlot(room(b.circuits, k, 11 + k % 2 * 22)); for (int k = 0; k < 7; k++) addSlot(room(b.supplies, k, 240 + k % 2 * 22));
        for (int q = 0; q < 3; q++) for (int c = 0; c < 9; c++) addSlot(new Slot(inv, 9 + q * 9 + c, 60 + c * 18, 170 + q * 18)); for (int c = 0; c < 9; c++) addSlot(new Slot(inv, c, 60 + c * 18, 228)); addDataSlots(data); addSlot(new Catalyst.Place(this, b, 262, 208)); burn = addDataSlot(b.burning());
    }
    private MachineSlot room(net.neoforged.neoforge.items.ItemStackHandler h, int k, int x) { return new MachineSlot(this, h, k, x, 148 + k / 2 * 20) { @Override public boolean isActive() { return be.has(k); } @Override public boolean mayPlace(ItemStack s) { return isActive() && super.mayPlace(s); } }; }
    private int two(int i) { return data.get(i) & 0x7FFF | data.get(i + 1) << 15; }
    public HeatBE.Status status() { return HeatBE.Status.values()[Math.floorMod(data.get(0), HeatBE.Status.values().length)]; }
    public int stage() { return data.get(1) & 7; }
    public boolean building() { return (data.get(1) & 8) > 0; }
    public boolean folding() { return (data.get(1) & 16) > 0; }
    public int energy() { return two(2); }
    public int mode() { return data.get(4) & 3; }
    public boolean export() { return (data.get(4) & 4) > 0; }
    public boolean steer() { return (data.get(4) & 8) > 0; }
    public int done() { return data.get(5); }
    public int makes() { return data.get(6); }
    public int below() { return two(7); }
    /** in tenths */
    public int pressure() { return data.get(9); }
    public int throttle() { return data.get(10); }
    /** in thousandths */
    public int crack() { return data.get(11); }
    public int surge() { return data.get(12); }
    public int valve() { return data.get(13); }
    /** how much of a room's supply is left, in thousandths */
    public int left(int room) { return data.get(14 + room); }
    @Override public void broadcastChanges() { if (be.getLevel() != null && be.getLevel().getGameTime() % 40 == 0) be.ask(); super.broadcastChanges(); }
    @Override public boolean clickMenuButton(Player p, int id) {
        if (!be.near(p) || !(p instanceof ServerPlayer sp)) return false; if (id >= STAGE && id < ROOM + 7) { be.pick(id - ROOM); return true; }
        switch (id) { case LOAD -> { return be.load(sp); } case MODE -> be.mode(be.mode() + 1); case EXPORT -> be.export(!be.export()); case LESS -> be.throttle(be.throttle() - 5); case MORE -> be.throttle(be.throttle() + 5); case LESS_1 -> be.throttle(be.throttle() - 1); case MORE_1 -> be.throttle(be.throttle() + 1);
            case STEER -> { if (!be.has(Shed.QUAKE)) return false; be.act(sp, Shed.QUAKE.ordinal(), sp.blockPosition()); } case RELEASE -> { if (!be.has(Shed.SURGE)) return false; be.act(sp, Shed.SURGE.ordinal(), sp.blockPosition()); } default -> { return false; } } return true;
    }
    @Override public boolean stillValid(Player p) { return be.near(p); }
    @Override public ItemStack quickMoveStack(Player p, int i) {
        Slot s = slots.get(i); if (!s.hasItem()) return ItemStack.EMPTY; ItemStack mv = s.getItem().copy(), was = mv.copy();
        if (i < OWN || i >= OWN + 36) { if (!moveItemStackTo(mv, OWN, OWN + 36, true)) return ItemStack.EMPTY; }
        else if (!moveItemStackTo(mv, 0, HUSK, false) && !(be.has(Shed.HUSK) && moveItemStackTo(mv, HUSK, STORE, false)) && !moveItemStackTo(mv, SUPPLIES, OWN, false) && !moveItemStackTo(mv, UPS, SUPPLIES, false) && !moveItemStackTo(mv, OWN + 36, OWN + 37, false) && !(i < OWN + 27 ? moveItemStackTo(mv, OWN + 27, OWN + 36, false) : moveItemStackTo(mv, OWN, OWN + 27, false))) return ItemStack.EMPTY;
        s.setByPlayer(mv.isEmpty() ? ItemStack.EMPTY : mv); return was;
    }
}
