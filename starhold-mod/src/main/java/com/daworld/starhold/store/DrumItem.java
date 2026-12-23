package com.daworld.starhold.store;

import com.daworld.starhold.Reg;
import com.daworld.starhold.Starhold;
import com.daworld.starhold.Tier;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.neoforged.neoforge.fluids.capability.templates.FluidHandlerItemStack;

import java.util.List;

public class DrumItem extends BlockItem {
    public final Tier tier;
    public DrumItem(DrumBlock b, Properties p) { super(b, p); tier = b.tier; }
    public static FluidStack in(ItemStack s) { return s.getOrDefault(Reg.CONTENT.get(), SimpleFluidContent.EMPTY).copy(); }
    public static FluidStack lock(ItemStack s) { return s.getOrDefault(Reg.LOCK.get(), SimpleFluidContent.EMPTY).copy(); }
    /** 12.5 for 12,500 mB */
    public static String buckets(int mb) { return mb % 1000 == 0 ? String.format("%,d", mb / 1000) : String.format("%,.1f", mb / 1000f); }
    /** a drum with this in it */
    public static ItemStack of(Tier t, DrumTank k) { ItemStack s = new ItemStack(Reg.DRUMS.get(t).get()); if (!k.isEmpty()) s.set(Reg.CONTENT.get(), SimpleFluidContent.copyOf(k.getFluid())); if (!k.lock().isEmpty()) s.set(Reg.LOCK.get(), SimpleFluidContent.copyOf(k.lock())); return s; }
    public static Component about(FluidStack f, int cap, FluidStack lock) {
        var c = f.isEmpty() ? Starhold.tr("drum.empty", buckets(cap)) : Starhold.tr("drum.holds", f.getHoverName(), buckets(f.getAmount()), buckets(cap)); return lock.isEmpty() ? c : c.append(Starhold.tr("drum.lock", lock.getHoverName()));
    }
    @Override public void appendHoverText(ItemStack s, TooltipContext c, List<Component> l, TooltipFlag f) { l.add(about(in(s), tier.drum, lock(s)).copy().withColor(0xF2A33A)); l.add(Starhold.tr("drum.tip").withColor(0x93A0AA)); }
    @Override public boolean isBarVisible(ItemStack s) { return !in(s).isEmpty(); }
    @Override public int getBarWidth(ItemStack s) { return Math.max(1, Math.round(13f * in(s).getAmount() / tier.drum)); }
    @Override public int getBarColor(ItemStack s) { return 0xF2A33A; }

    /** the liquid in a carried drum. Works on one drum at a time, not on a pile of them */
    public static final class Inside extends FluidHandlerItemStack {
        public Inside(ItemStack s, Tier t) { super(Reg.CONTENT, s, t.drum); }
        @Override public boolean canFillFluidType(FluidStack f) { FluidStack k = lock(container); return k.isEmpty() || FluidStack.isSameFluidSameComponents(k, f); }
        @Override public boolean isFluidValid(int tank, FluidStack f) { return canFillFluidType(f); }
    }
}
