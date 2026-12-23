package com.daworld.ironstar.machine;

import com.daworld.ironstar.Reg;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/** The Parts Bench: pick a part from the list and it is made from what you carry. */
public class BenchMenu extends AbstractContainerMenu {
    public static final int INV_X = 44, INV_Y = 138;
    private final BlockPos at;
    public BenchMenu(int id, Inventory inv, BlockPos at) {
        super(Reg.BENCH_MENU.get(), id); this.at = at;
        for (int r = 0; r < 3; r++) for (int c = 0; c < 9; c++) addSlot(new Slot(inv, 9 + r * 9 + c, INV_X + c * 18, INV_Y + r * 18));
        for (int c = 0; c < 9; c++) addSlot(new Slot(inv, c, INV_X + c * 18, INV_Y + 58));
    }
    @Override public boolean stillValid(Player p) { return p.level().getBlockState(at).is(Reg.BENCH.get()) && p.canInteractWithBlock(at, 4); }
    @Override public ItemStack quickMoveStack(Player p, int i) {
        Slot s = slots.get(i); if (!s.hasItem()) return ItemStack.EMPTY;
        ItemStack mv = s.getItem().copy(), was = mv.copy(); if (!(i < 27 ? moveItemStackTo(mv, 27, 36, false) : moveItemStackTo(mv, 0, 27, false))) return ItemStack.EMPTY;
        s.setByPlayer(mv.isEmpty() ? ItemStack.EMPTY : mv); return was;
    }

    /** the 36 slots a recipe may take from; armour and the off hand are left alone */
    public static int[] counts(Inventory inv) { int[] n = new int[Inventory.INVENTORY_SIZE]; for (int k = 0; k < n.length; k++) n[k] = inv.getItem(k).getCount(); return n; }
    /** takes one recipe's worth out of n; false when something is short */
    public static boolean pay(Inventory inv, Making r, int[] n) {
        for (SizedIngredient i : r.in()) { int need = i.count(); for (int k = 0; k < n.length && need > 0; k++) if (n[k] > 0 && i.ingredient().test(inv.getItem(k))) { int t = Math.min(n[k], need); n[k] -= t; need -= t; } if (need > 0) return false; }
        return true;
    }
    public static int hammer(Inventory inv) { for (int k = 0; k < Inventory.INVENTORY_SIZE; k++) if (inv.getItem(k).is(Reg.HAMMER.get())) return k; return inv.offhand.get(0).is(Reg.HAMMER.get()) ? Inventory.SLOT_OFFHAND : -1; }
    /** how many times this recipe can be made, up to a limit */
    public static int most(Inventory inv, Making r, int limit) { if (r.hammer() && hammer(inv) < 0) return 0; int[] n = counts(inv); int k = 0; while (k < limit && pay(inv, r, n)) k++; return k; }

    public void craft(ServerPlayer p, ResourceLocation id, int times) {
        if (!stillValid(p) || p.isSpectator()) return;
        var h = p.level().getRecipeManager().byKey(id).orElse(null);
        if (h == null || !(h.value() instanceof Making r) || r.kind() != Making.Kind.BENCH) return;
        Inventory inv = p.getInventory(); int made = 0;
        for (int limit = Math.max(1, Math.min(64, times)); made < limit; made++) {
            int hammer = hammer(inv); if (r.hammer() && hammer < 0) break;
            int[] n = counts(inv); if (!pay(inv, r, n)) break;
            for (int k = 0; k < n.length; k++) { ItemStack s = inv.getItem(k); int used = s.getCount() - n[k]; if (used <= 0) continue; ItemStack left = s.getCraftingRemainingItem(); s.shrink(used); if (!left.isEmpty()) ItemHandlerHelper.giveItemToPlayer(p, left.copyWithCount(used)); }
            if (r.hammer()) inv.getItem(hammer).hurtAndBreak(1, p, EquipmentSlot.MAINHAND);
            ItemStack out = r.result().copy(); out.onCraftedBy(p.level(), p, out.getCount()); if (!inv.add(out)) p.drop(out, false);
            p.awardStat(Stats.ITEM_CRAFTED.get(r.result().getItem()), r.result().getCount());
        }
        if (made > 0) { p.level().playSound(null, at, net.minecraft.sounds.SoundEvents.SMITHING_TABLE_USE, net.minecraft.sounds.SoundSource.BLOCKS, .5f, 1.1f); broadcastChanges(); p.triggerRecipeCrafted(h, java.util.List.of(r.result())); }
    }
}
