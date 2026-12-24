package com.daworld.starwrought.singularity;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/** One of the five kinds at one of its steps. With no kind: one of the twenty from before, which can't be made any more. */
public final class SingularityItem extends Item {
    public final Kind kind; public final int step;
    public SingularityItem(Properties p, Kind kind, int step) { super(p); this.kind = kind; this.step = step; }
    @Override public void appendHoverText(ItemStack s, TooltipContext c, List<Component> out, TooltipFlag f) {
        if (kind == null) { out.add(Component.translatable("starwrought.singularity.old").withColor(0x9AA0BC)); return; }
        out.add(Component.translatable("starwrought.singularity.holds", String.format("%,d", Kind.points(step)), kind.title()).withColor(0x9AA0BC));
        if (step < Kind.STEPS) out.add(Component.translatable("starwrought.singularity.next", Kind.FACTOR).withColor(0x9AA0BC));
    }
}
