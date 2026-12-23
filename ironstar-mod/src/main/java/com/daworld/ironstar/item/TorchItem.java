package com.daworld.ironstar.item;

import com.daworld.ironstar.Reg;
import com.daworld.ironstar.block.RigShell;
import com.daworld.ironstar.machine.RigBE;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

/** The Cutting Torch: goes through metal blocks in a moment, and folds a rig back into its parts without losing any. */
public class TorchItem extends Item {
    protected TorchItem(Properties p, Tool t) { super(p.component(net.minecraft.core.component.DataComponents.TOOL, t)); }
    public TorchItem(Properties p) { super(p.component(net.minecraft.core.component.DataComponents.TOOL, new Tool(List.of(Tool.Rule.minesAndDrops(Reg.Tags.TORCH_CUTS, 40f)), 1f, 1))); }
    @Override public InteractionResult useOn(UseOnContext c) {
        Level l = c.getLevel(); BlockPos p = c.getClickedPos(); com.daworld.ironstar.machine.Big r = com.daworld.ironstar.Reg3.big(l, p); BlockPos at = r == null ? p : r.at();
        if (r == null || c.getPlayer() == null || !c.getPlayer().isSecondaryUseActive()) return InteractionResult.PASS;
        if (c.getPlayer() instanceof ServerPlayer sp && l.mayInteract(sp, at) && l.mayInteract(sp, p)) { r.fold(sp, p); c.getItemInHand().hurtAndBreak(10, sp, LivingEntity.getSlotForHand(c.getHand())); l.playSound(null, p, net.minecraft.sounds.SoundEvents.BLAZE_SHOOT, net.minecraft.sounds.SoundSource.BLOCKS, .6f, .7f); }
        return InteractionResult.sidedSuccess(l.isClientSide);
    }
    @Override public boolean mineBlock(ItemStack s, Level l, BlockState b, BlockPos p, LivingEntity by) { if (!l.isClientSide && b.getDestroySpeed(l, p) != 0) s.hurtAndBreak(1, by, EquipmentSlot.MAINHAND); return true; }
    @Override public void postHurtEnemy(ItemStack s, LivingEntity to, LivingEntity by) { to.igniteForSeconds(5); s.hurtAndBreak(2, by, EquipmentSlot.MAINHAND); }
    @Override public boolean hurtEnemy(ItemStack s, LivingEntity to, LivingEntity by) { return true; }
    @Override public boolean isValidRepairItem(ItemStack s, ItemStack with) { return with.is(Reg.COKE.get()); }
}
