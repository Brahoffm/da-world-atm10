package com.daworld.startouched.forge;

import com.daworld.startouched.*;
import com.daworld.startouched.oru.*;
import com.daworld.startouched.power.*;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.*;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** The window of a Rift Forge. What lies in it belongs to the player who has it open, and goes back to them when they close it. */
public final class ForgeMenu extends AbstractContainerMenu {
    public static final int WEAPON = 0, SINGULARITY = 1, PARTS = 2, OWN = 5;
    /** what stands in the way of the next star, READY when nothing does */
    public enum Say { NO_WEAPON, FULL, SLEEPING, NO_SINGULARITY, COSMIC, NO_PARTS, NO_POWER, BUSY, READY }
    /** which of the powers its singularity offers the player wants */
    private int pick;
    public final SimpleContainer in = new SimpleContainer(5) { @Override public void setChanged() { super.setChanged(); slotsChanged(this); } };
    private final ForgeBE forge; private final ContainerData data; private final Level level; private final Player player;
    public static ForgeMenu client(int id, Inventory inv, RegistryFriendlyByteBuf b) { return new ForgeMenu(id, inv, inv.player.level().getBlockEntity(b.readBlockPos()) instanceof ForgeBE f ? f : null); }
    public ForgeMenu(int id, Inventory inv, ForgeBE f) {
        super(Reg.FORGE_MENU.get(), id); forge = f; player = inv.player; level = player.level();
        data = level.isClientSide || f == null ? new SimpleContainerData(5) : new ContainerData() { @Override public int get(int k) { return switch (k) { case 0 -> f.energy.getEnergyStored() & 0xFFFF; case 1 -> f.energy.getEnergyStored() >>> 16; case 2 -> f.working() ? 1 : 0; case 3 -> f.at(); default -> pick; }; } @Override public void set(int k, int v) { } @Override public int getCount() { return 5; } };
        addDataSlots(data);
        addSlot(new Slot(in, 0, 40, 49) { @Override public boolean mayPlace(ItemStack s) { return Touch.fits(s); } @Override public int getMaxStackSize() { return 1; } });
        addSlot(new Slot(in, 1, 92, 49) { @Override public boolean mayPlace(ItemStack s) { return Power.of(s) != null; } @Override public int getMaxStackSize() { return 1; } });
        for (int k = 0; k < 3; k++) addSlot(new Slot(in, PARTS + k, 74 + 18 * k, 89) { @Override public boolean mayPlace(ItemStack s) { return StarRecipe.part(level, s); } });
        for (int r = 0; r < 3; r++) for (int c = 0; c < 9; c++) addSlot(new Slot(inv, 9 + r * 9 + c, 39 + c * 18, 156 + r * 18)); for (int c = 0; c < 9; c++) addSlot(new Slot(inv, c, 39 + c * 18, 214));
    }
    public ForgeBE forge() { return forge; }
    public int power() { return data.get(1) << 16 | data.get(0) & 0xFFFF; } public boolean busy() { return data.get(2) != 0; } public int at() { return data.get(3); }
    public ItemStack weapon() { return in.getItem(WEAPON); } public Power.Source source() { return Power.of(in.getItem(SINGULARITY)); } public int pick() { return data.get(4); }
    public Power chosen() { Power.Source s = source(); return s == null ? null : s.pick(pick()); }
    public void choose(Power p) { Power.Source s = source(); if (s != null && s.powers().contains(p)) pick = s.powers().indexOf(p); }
    public int stars() { Touch t = Touch.of(weapon()); return t == null ? 0 : t.count(); }
    /** what the next star costs */
    public StarRecipe next() { return StarRecipe.of(level, stars() + 1); }
    /** how many of the k-th part are here */
    public int have(StarRecipe r, int k) { int n = 0; for (int i = 0; i < 3; i++) if (r.parts().get(k).ingredient().test(in.getItem(PARTS + i))) n += in.getItem(PARTS + i).getCount(); return n; }
    public Say say() {
        if (busy()) return Say.BUSY; if (weapon().isEmpty()) return Say.NO_WEAPON; Touch t = Touch.of(weapon()); if (t != null && t.awakened()) return Say.FULL; StarRecipe r = next(); if (stars() >= StarTouched.STARS || r == null) return Say.SLEEPING;
        if (chosen() == null) return Say.NO_SINGULARITY; for (int k = 0; k < r.parts().size(); k++) if (have(r, k) < r.parts().get(k).count()) return Say.NO_PARTS; return power() < r.power() ? Say.NO_POWER : Say.READY;
    }
    public ItemStack preview() { Say s = say(); return s == Say.BUSY || s == Say.NO_WEAPON || s == Say.FULL || s == Say.SLEEPING || chosen() == null ? ItemStack.EMPTY : Touch.add(weapon(), chosen(), source().step()); }
    @Override public boolean clickMenuButton(Player p, int id) { if (id >= 1 && id <= 4) { pick = id - 1; return true; } return id == 0 && p instanceof ServerPlayer s && work(s); }
    public boolean work(ServerPlayer p) {
        if (forge == null || forge.working() || !stillValid(p) || say() != Say.READY || !Touch.fits(weapon())) return false; StarRecipe r = next(); Power q = chosen(); ItemStack out = Touch.add(weapon(), q, source().step());
        for (var part : r.parts()) { int left = part.count(); for (int i = 0; i < 3 && left > 0; i++) if (part.ingredient().test(in.getItem(PARTS + i))) left -= in.removeItem(PARTS + i, left).getCount(); }
        in.setItem(WEAPON, ItemStack.EMPTY); if (!Power.endless(in.getItem(SINGULARITY))) in.removeItem(SINGULARITY, 1); forge.energy.set(forge.energy.getEnergyStored() - r.power()); Keep.of(p.server).put(p.getUUID(), out); forge.begin(p, out, q); return true;
    }
    @Override public void removed(Player p) { super.removed(p); if (!level.isClientSide) clearContainer(p, in); }
    @Override public boolean stillValid(Player p) { return forge != null && !forge.isRemoved() && p.distanceToSqr(forge.getBlockPos().getCenter()) < 100; }
    @Override public ItemStack quickMoveStack(Player p, int i) {
        Slot s = slots.get(i); if (!s.hasItem()) return ItemStack.EMPTY; ItemStack mv = s.getItem(), was = mv.copy(); int end = slots.size();
        if (i < OWN) { if (!moveItemStackTo(mv, OWN, end, true)) return ItemStack.EMPTY; }
        else if (Power.of(mv) != null ? !moveItemStackTo(mv, SINGULARITY, PARTS, false) : Touch.fits(mv) ? !moveItemStackTo(mv, WEAPON, SINGULARITY, false) : !(StarRecipe.part(level, mv) && moveItemStackTo(mv, PARTS, OWN, false))) { if (i < end - 9 ? !moveItemStackTo(mv, end - 9, end, false) : !moveItemStackTo(mv, OWN, end - 9, false)) return ItemStack.EMPTY; }
        if (mv.isEmpty()) s.setByPlayer(ItemStack.EMPTY); else s.setChanged(); if (mv.getCount() == was.getCount()) return ItemStack.EMPTY; s.onTake(p, mv); return was;
    }
}
