package com.daworld.ironstar.item;

import com.daworld.ironstar.Reg;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.neoforge.fluids.FluidActionResult;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;

import java.util.List;

/** Holds four buckets of one liquid. Right-click scoops up, sneaking pours out. */
public class FlaskItem extends Item {
    public static final int CAPACITY = 4000;
    public FlaskItem(Properties p) { super(p); }
    public static FluidStack held(ItemStack s) { var c = s.get(Reg.HELD.get()); return c == null ? FluidStack.EMPTY : c.copy(); }

    @Override public InteractionResultHolder<ItemStack> use(Level l, Player p, InteractionHand h) {
        ItemStack s = p.getItemInHand(h); boolean pour = p.isSecondaryUseActive(); FluidStack f = held(s);
        BlockHitResult hit = getPlayerPOVHitResult(l, p, pour ? ClipContext.Fluid.NONE : ClipContext.Fluid.SOURCE_ONLY);
        if (hit.getType() != HitResult.Type.BLOCK) return InteractionResultHolder.pass(s);
        BlockPos at = hit.getBlockPos();
        if (pour) {
            if (f.getAmount() < 1000) return InteractionResultHolder.pass(s);
            BlockPos to = l.getBlockState(at).canBeReplaced(f.getFluid()) ? at : at.relative(hit.getDirection());
            if (!l.mayInteract(p, to) || !p.mayUseItemAt(to, hit.getDirection(), s)) return InteractionResultHolder.fail(s);
            FluidActionResult r = FluidUtil.tryPlaceFluid(p, l, h, to, s, f.copyWithAmount(1000));
            return r.isSuccess() ? InteractionResultHolder.sidedSuccess(p.hasInfiniteMaterials() ? s : r.getResult(), l.isClientSide) : InteractionResultHolder.fail(s);
        }
        if (f.getAmount() > CAPACITY - 1000 || !l.getFluidState(at).isSource()) return InteractionResultHolder.pass(s);
        if (!l.mayInteract(p, at) || !p.mayUseItemAt(at, hit.getDirection(), s)) return InteractionResultHolder.fail(s);
        FluidActionResult r = FluidUtil.tryPickUpFluid(s, p, l, at, hit.getDirection());
        return r.isSuccess() ? InteractionResultHolder.sidedSuccess(r.getResult(), l.isClientSide) : InteractionResultHolder.fail(s);
    }
    @Override public boolean isBarVisible(ItemStack s) { return !held(s).isEmpty(); }
    @Override public int getBarWidth(ItemStack s) { return Mth.clamp(Math.round(13f * held(s).getAmount() / CAPACITY), 1, 13); }
    @Override public int getBarColor(ItemStack s) { return 0x6FD36A; }
    @Override public void appendHoverText(ItemStack s, TooltipContext c, List<Component> out, TooltipFlag f) {
        FluidStack h = held(s); if (!h.isEmpty()) out.add(Component.translatable("ironstar.flask", h.getHoverName(), String.format("%,d", h.getAmount()), String.format("%,d", CAPACITY)).withColor(0x9FE08A));
    }
}
