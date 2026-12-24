package com.daworld.hollowvoid.rift;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/** Calls one boss back to the arena of the Hollow, whichever week it is and however often it was beaten. Used up by it. */
public final class CallItem extends Item {
    public final HollowRift.Boss boss;
    public CallItem(Properties p, HollowRift.Boss boss) { super(p); this.boss = boss; }
    @Override public InteractionResultHolder<ItemStack> use(Level l, Player p, InteractionHand h) {
        ItemStack s = p.getItemInHand(h);
        if (l.isClientSide) return InteractionResultHolder.consume(s);
        if (!(p instanceof ServerPlayer sp)) return InteractionResultHolder.pass(s);
        String no = HollowRift.call(sp, this);
        if (no != null) { sp.displayClientMessage(Component.translatable("dwquests.call." + no).withStyle(ChatFormatting.GRAY), true); return InteractionResultHolder.fail(s); }
        s.consume(1, p); p.getCooldowns().addCooldown(this, 40);
        return InteractionResultHolder.consume(s);
    }
    @Override public boolean isFoil(ItemStack s) { return true; }
    @Override public void appendHoverText(ItemStack s, TooltipContext c, List<Component> out, TooltipFlag f) {
        out.add(Component.translatable("dwquests.call.tip", boss.title).withStyle(ChatFormatting.GRAY));
        out.add(Component.translatable("dwquests.call.tip2").withStyle(ChatFormatting.LIGHT_PURPLE));
    }
}
