package com.daworld.starhold.line;

import com.daworld.starhold.Starhold;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;

import java.util.List;

/** What a line's head can be taught. Four fit in one; only speed counts more than once. */
public enum Card {
    FILTER, SPEED, PRIORITY, SHARE, KEEP, REDSTONE;
    public String id() { return name().toLowerCase(java.util.Locale.ROOT); }
    public static final class CardItem extends Item {
        public final Card card; public CardItem(Properties p, Card c) { super(p); card = c; }
        @Override public void appendHoverText(ItemStack s, TooltipContext c, List<Component> l, TooltipFlag f) { l.add(Starhold.tr("card." + card.id()).withColor(0x93A0AA)); }
    }
}
