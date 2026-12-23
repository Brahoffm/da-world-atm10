package com.daworld.ironstar.item;

import com.daworld.ironstar.Reg3;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;

/** The Melt Bucket: made for Coremelt and Sunmelt and nothing else. An ordinary bucket melts in it. */
public class MeltBucketItem extends Item {
    public MeltBucketItem(Properties p) { super(p); }
    private static java.util.List<com.daworld.ironstar.Reg.Liquid> melts() { return java.util.List.of(Reg3.COREMELT, com.daworld.ironstar.Reg6.SUNMELT); }
    /** the full bucket of what this is, or nothing */
    private static ItemStack full(net.minecraft.world.level.material.Fluid f) { for (var m : melts()) if (f == m.still().get()) return new ItemStack(m.bucket().get()); return ItemStack.EMPTY; }
    private static net.minecraft.world.level.material.Fluid in(ItemStack s) { for (var m : melts()) if (s.is(m.bucket().get())) return m.still().get(); return null; }
    @Override public InteractionResultHolder<ItemStack> use(Level l, Player p, InteractionHand h) {
        ItemStack s = p.getItemInHand(h); BlockHitResult hit = getPlayerPOVHitResult(l, p, ClipContext.Fluid.SOURCE_ONLY); if (hit.getType() != HitResult.Type.BLOCK) return InteractionResultHolder.pass(s); BlockPos at = hit.getBlockPos();
        if (!l.getFluidState(at).isSource() || full(l.getFluidState(at).getType()).isEmpty() || !l.mayInteract(p, at) || !p.mayUseItemAt(at, hit.getDirection(), s)) return InteractionResultHolder.pass(s);
        ItemStack got = full(l.getFluidState(at).getType()); l.setBlock(at, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL); p.playSound(SoundEvents.BUCKET_FILL_LAVA, 1, .8f); return InteractionResultHolder.sidedSuccess(ItemUtils.createFilledResult(s, p, got), l.isClientSide);
    }
    /** the full one: leaves a Melt Bucket behind, not an iron one */
    public static final class Full extends BucketItem {
        public Full(net.minecraft.world.level.material.Fluid f, Properties p) { super(f, p); }
        @Override public InteractionResultHolder<ItemStack> use(Level l, Player p, InteractionHand h) { var r = super.use(l, p, h); return r.getObject().is(Items.BUCKET) ? new InteractionResultHolder<>(r.getResult(), new ItemStack(Reg3.MELT_BUCKET.get())) : r; }
    }
    /** what tanks see of either */
    public static final class Holds implements IFluidHandlerItem {
        private ItemStack s; public Holds(ItemStack s) { this.s = s; }
        private boolean full() { return in(s) != null; }
        @Override public ItemStack getContainer() { return s; }
        @Override public int getTanks() { return 1; }
        @Override public FluidStack getFluidInTank(int t) { return full() ? new FluidStack(in(s), 1000) : FluidStack.EMPTY; }
        @Override public int getTankCapacity(int t) { return 1000; }
        @Override public boolean isFluidValid(int t, FluidStack f) { return !MeltBucketItem.full(f.getFluid()).isEmpty(); }
        @Override public int fill(FluidStack f, FluidAction a) { if (s.getCount() != 1 || full() || f.getAmount() < 1000 || !isFluidValid(0, f)) return 0; if (a.execute()) s = MeltBucketItem.full(f.getFluid()); return 1000; }
        @Override public FluidStack drain(FluidStack f, FluidAction a) { return full() && f.is(in(s)) ? drain(f.getAmount(), a) : FluidStack.EMPTY; }
        @Override public FluidStack drain(int n, FluidAction a) { if (s.getCount() != 1 || !full() || n < 1000) return FluidStack.EMPTY; FluidStack f = getFluidInTank(0); if (a.execute()) s = new ItemStack(Reg3.MELT_BUCKET.get()); return f; }
    }
}
