package com.daworld.starhold.line;

import com.daworld.starhold.Reg;
import com.daworld.starhold.Starhold;
import com.daworld.starhold.belt.BeltBE;
import com.daworld.starhold.belt.BeltBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

import java.util.List;

/** Links two docks, or parts them; turns belts; and carries one head's settings to others. */
public class LineKeyItem extends Item {
    public LineKeyItem(Properties p) { super(p); }
    @Override public InteractionResult onItemUseFirst(ItemStack s, UseOnContext c) {
        Level l = c.getLevel(); BlockPos p = c.getClickedPos(); Player who = c.getPlayer(); if (who == null) return InteractionResult.PASS;
        if (l.getBlockEntity(p) instanceof BeltBE b && !who.isShiftKeyDown()) { if (!l.isClientSide) { BeltBlock.turn(l, p); click(l, p); } return InteractionResult.sidedSuccess(l.isClientSide); }
        if (!(l.getBlockEntity(p) instanceof PipeBE b)) return InteractionResult.PASS; if (l.isClientSide) return InteractionResult.SUCCESS;
        PipeBlock.refresh(l, p); Direction d = PipeBlock.aimed(l.getBlockState(p), p, new BlockHitResult(c.getClickLocation(), c.getClickedFace(), p, false)); CustomData had = s.get(Reg.COPIED.get()); Component say;
        if (who.isShiftKeyDown()) { if (d == null) return InteractionResult.CONSUME; s.remove(Reg.FROM.get()); s.set(Reg.COPIED.get(), CustomData.of(b.head(d).save(l.registryAccess()))); say = Starhold.tr("key.copied"); }
        else if (had != null) { if (d == null) return InteractionResult.CONSUME; say = Starhold.tr(paste(who, b.head(d), had.copyTag()) ? "key.pasted" : "key.short"); }
        else say = link(s, l, p, b);
        who.displayClientMessage(say, true); click(l, p); return InteractionResult.CONSUME;
    }
    /** the first click remembers this dock, the second links the other one, or parts them if they were linked */
    private static Component link(ItemStack s, Level l, BlockPos p, PipeBE b) {
        GlobalPos g = s.get(Reg.FROM.get()); if (g == null) { s.set(Reg.FROM.get(), GlobalPos.of(l.dimension(), p)); return Starhold.tr("key.from"); } s.remove(Reg.FROM.get()); if (g.pos().equals(p) && g.dimension() == l.dimension()) return Starhold.tr("key.forgot");
        if (g.dimension() != l.dimension()) return Starhold.tr("key.world"); PipeBE a = PipeBE.at(l, g.pos()); if (a == null) return Starhold.tr("key.gone"); if (a.linked(b)) { a.link(b, false); return Starhold.tr("key.cut"); }
        if (!a.reaches(b)) { s.set(Reg.FROM.get(), g); return Starhold.tr("key.far", String.format("%,d", (long) Math.ceil(Math.sqrt(p.distSqr(g.pos())))), String.format("%,d", Math.max(a.reach(), b.reach()))); } a.link(b, true); return Starhold.tr("key.joined");
    }
    private static void click(Level l, BlockPos p) { l.playSound(null, p, SoundEvents.COPPER_BULB_TURN_ON, SoundSource.BLOCKS, .8f, 1.3f); }
    /** the settings always go over; the cards come out of the player's own pockets. True when none was missing */
    public static boolean paste(Player who, Head h, CompoundTag t) {
        var r = who.level().registryAccess(); h.load(r, t, false); ItemStackHandler want = new ItemStackHandler(4); want.deserializeNBT(r, t.getCompound("cards")); boolean all = true;
        for (int k = 0; k < 4; k++) { ItemStack had = h.cards.getStackInSlot(k); if (!had.isEmpty()) { h.cards.setStackInSlot(k, ItemStack.EMPTY); ItemHandlerHelper.giveItemToPlayer(who, had); } }
        for (int k = 0; k < 4; k++) { ItemStack w = want.getStackInSlot(k); if (w.isEmpty()) continue; if (who.hasInfiniteMaterials()) { h.cards.setStackInSlot(k, w.copyWithCount(1)); continue; } int at = who.getInventory().findSlotMatchingItem(w); if (at < 0) all = false; else h.cards.setStackInSlot(k, who.getInventory().removeItem(at, 1)); }
        h.changed(); return all;
    }
    @Override public InteractionResultHolder<ItemStack> use(Level l, Player who, InteractionHand hand) { ItemStack s = who.getItemInHand(hand); if (!who.isShiftKeyDown() || !s.has(Reg.COPIED.get()) && !s.has(Reg.FROM.get())) return InteractionResultHolder.pass(s); if (!l.isClientSide) { s.remove(Reg.COPIED.get()); s.remove(Reg.FROM.get()); who.displayClientMessage(Starhold.tr("key.forgot"), true); } return InteractionResultHolder.sidedSuccess(s, l.isClientSide); }
    @Override public boolean isFoil(ItemStack s) { return s.has(Reg.COPIED.get()) || s.has(Reg.FROM.get()); }
    @Override public void appendHoverText(ItemStack s, TooltipContext c, List<Component> l, TooltipFlag f) { for (String k : new String[]{"key.tip.link", "key.tip.copy", "key.tip.belt"}) l.add(Starhold.tr(k).withColor(0x93A0AA)); if (s.has(Reg.COPIED.get())) l.add(Starhold.tr("key.tip.full").withColor(0xF2A33A)); GlobalPos g = s.get(Reg.FROM.get()); if (g != null) l.add(Starhold.tr("key.tip.from", g.pos().toShortString()).withColor(0xF2A33A)); }
}
