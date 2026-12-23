package com.daworld.starhold.line;

import com.daworld.starhold.*;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;

import java.util.List;

/** Teaches a dock's shuttles to fly farther. */
public class ChipItem extends Item {
    public final com.daworld.starhold.Tier tier;
    public ChipItem(Properties p, com.daworld.starhold.Tier t) { super(p); tier = t; }
    public static Component reach(int n) { return n == Integer.MAX_VALUE ? Starhold.tr("chip.all") : Starhold.tr("chip.reach", String.format("%,d", n)); }
    @Override public void appendHoverText(ItemStack s, TooltipContext c, List<Component> l, TooltipFlag f) { l.add(reach(tier.flight).copy().withColor(0xF2A33A)); l.add(Starhold.tr("chip.tip").withColor(0x93A0AA)); }
}
