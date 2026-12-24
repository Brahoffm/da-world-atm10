package com.daworld.starwrought.creative;

import com.daworld.starwrought.Reg;
import com.daworld.starwrought.singularity.Kind;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/** Perfect Singularity: counts as a 5x of whichever kind it is turned to, and the Rift Forge doesn't use it up. Nothing else takes it. */
public final class PerfectItem extends Item {
    public PerfectItem(Properties p) { super(p); }
    public static Kind kind(ItemStack s) { return Kind.ALL[Math.floorMod(s.getOrDefault(Reg.TURNED.get(), 0), Kind.ALL.length)]; }
    @Override public InteractionResultHolder<ItemStack> use(Level l, Player p, InteractionHand h) {
        ItemStack s = p.getItemInHand(h); s.set(Reg.TURNED.get(), Math.floorMod(s.getOrDefault(Reg.TURNED.get(), 0) + (p.isSecondaryUseActive() ? -1 : 1), Kind.ALL.length));
        p.displayClientMessage(Component.translatable("starwrought.perfect.now", kind(s).title()), true); p.playSound(SoundEvents.AMETHYST_BLOCK_CHIME, .7f, .8f + kind(s).ordinal() * .15f);
        return InteractionResultHolder.sidedSuccess(s, l.isClientSide);
    }
    @Override public void appendHoverText(ItemStack s, TooltipContext c, List<Component> out, TooltipFlag f) {
        out.add(Component.translatable("starwrought.perfect.now", kind(s).title())); for (int k = 1; k < 3; k++) out.add(Component.translatable(getDescriptionId() + ".tip" + k).withColor(0x9AA0BC));
    }
}
