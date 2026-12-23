package com.daworld.ironstar.item;

import com.daworld.ironstar.Reg3;
import com.daworld.ironstar.machine.Big;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;

/** The Memory Card: sneak and right-click to copy a rig's settings, right-click to give them to another */
public class MemoryCardItem extends Item {
    public MemoryCardItem(Properties p) { super(p); }
    @Override public InteractionResult onItemUseFirst(ItemStack st, UseOnContext c) {
        Big b = Reg3.big(c.getLevel(), c.getClickedPos()); if (b == null || b.plan() == null || c.getPlayer() == null) return InteractionResult.PASS; if (!(c.getPlayer() instanceof ServerPlayer p)) return InteractionResult.SUCCESS; if (!p.level().mayInteract(p, c.getClickedPos())) return InteractionResult.FAIL;
        Integer m = st.get(Reg3.MODE.get()); boolean copy = p.isSecondaryUseActive(); if (!copy && m == null) { p.displayClientMessage(Component.translatable("ironstar.card.empty"), true); return InteractionResult.CONSUME; }
        if (copy) st.set(Reg3.MODE.get(), b.mode() + (b.off() ? 4 : 0)); else { b.mode(m & 3); b.off(m >= 4); }
        p.displayClientMessage(Component.translatable(copy ? "ironstar.card.copied" : "ironstar.card.pasted", b.title()).withColor(0x7CE08A), true); p.level().playSound(null, b.at(), SoundEvents.UI_BUTTON_CLICK.value(), SoundSource.PLAYERS, .4f, copy ? 1.6f : 1.2f); return InteractionResult.CONSUME;
    }
}
