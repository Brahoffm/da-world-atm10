package com.daworld.ironstar.item;

import com.daworld.ironstar.Reg;
import com.daworld.ironstar.IronStar;
import com.daworld.ironstar.block.HeatBlock;
import com.daworld.ironstar.machine.KilnBE;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;

/** Shapes metal on the Parts Bench, puts multiblocks together and turns our machines. Also hits hard, slowly. */
public class HammerItem extends Item {
    public HammerItem(Properties p) { super(p); }
    public static ItemAttributeModifiers hit() {
        return ItemAttributeModifiers.builder().add(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_ID, 7, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_ID, -3.2, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND).build();
    }
    /** on a crafting table it is worn, not used up */
    @Override public boolean hasCraftingRemainingItem(ItemStack s) { return true; }
    @Override public ItemStack getCraftingRemainingItem(ItemStack s) { ItemStack r = s.copyWithCount(1); r.setDamageValue(s.getDamageValue() + 1); return r.getDamageValue() >= r.getMaxDamage() ? ItemStack.EMPTY : r; }
    /** before the block opens its window */
    @Override public InteractionResult onItemUseFirst(ItemStack st, UseOnContext c) {
        Level l = c.getLevel(); BlockPos p = c.getClickedPos(); BlockState s = l.getBlockState(p);
        boolean kiln = l.getBlockEntity(p) instanceof KilnBE;
        if (s.getBlock() instanceof com.daworld.ironstar.block.DuctBlock d) { if (c.getPlayer() instanceof ServerPlayer sp && l.mayInteract(sp, p)) d.hammer(sp, s, p, com.daworld.ironstar.block.DuctBlock.arm(p, c.getClickLocation(), c.getClickedFace())); return InteractionResult.sidedSuccess(l.isClientSide); }
        if (l.getBlockEntity(p) instanceof com.daworld.ironstar.machine.RigBE r && r.rig() != null || com.daworld.ironstar.Reg3.big(l, p) != null || s.getBlock() instanceof com.daworld.ironstar.block.WorksShell || s.is(Reg.RIG_SHELL.get()) || s.is(Reg.KILN_SHELL.get())) return InteractionResult.PASS;
        if (!kiln && !(s.hasProperty(HeatBlock.FACING) && s.getBlockHolder().unwrapKey().map(k -> k.location().getNamespace().equals(IronStar.MODID)).orElse(false))) return InteractionResult.PASS;
        if (!(c.getPlayer() instanceof ServerPlayer sp)) return InteractionResult.sidedSuccess(l.isClientSide);
        if (!l.mayInteract(sp, p) || !sp.mayUseItemAt(p, c.getClickedFace(), st)) return InteractionResult.FAIL;
        if (kiln) ((KilnBE) l.getBlockEntity(p)).hammer(sp);
        else { l.setBlock(p, s.rotate(l, p, Rotation.CLOCKWISE_90), Block.UPDATE_ALL); l.playSound(null, p, net.minecraft.sounds.SoundEvents.COPPER_PLACE, net.minecraft.sounds.SoundSource.BLOCKS, .7f, 1.3f); }
        return InteractionResult.CONSUME;
    }
    @Override public boolean hurtEnemy(ItemStack s, LivingEntity to, LivingEntity by) { return true; }
    @Override public void postHurtEnemy(ItemStack s, LivingEntity to, LivingEntity by) { s.hurtAndBreak(1, by, EquipmentSlot.MAINHAND); }
    @Override public boolean isValidRepairItem(ItemStack s, ItemStack with) { return with.is(Reg.part("ferrotite_ingot")); }
}
