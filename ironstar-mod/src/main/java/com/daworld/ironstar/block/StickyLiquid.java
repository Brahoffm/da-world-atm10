package com.daworld.ironstar.block;

import com.daworld.ironstar.Reg;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.phys.Vec3;

/** a liquid that does something to whoever walks into it */
public class StickyLiquid extends LiquidBlock {
    /** HOLD slows, STING is acid (Rig Boots keep it off), CHILL freezes, BURN is hotter than lava, MELT goes through fire resistance too. None of them touches blocks */
    public enum Touch { NONE, HOLD, STING, CHILL, BURN, MELT }
    private final Touch touch;
    public StickyLiquid(FlowingFluid f, Properties p, Touch t) { super(f, p); touch = t; }
    @Override protected void entityInside(BlockState s, Level l, BlockPos p, Entity e) {
        switch (touch) {
            case HOLD -> { if (!(e instanceof ItemEntity)) e.makeStuckInBlock(s, new Vec3(.45, .6, .45)); }
            case STING -> { if (e instanceof LivingEntity v && !v.getItemBySlot(EquipmentSlot.FEET).is(com.daworld.ironstar.Reg4.BITE_PROOF)) v.hurt(l.damageSources().cactus(), 2); }
            case CHILL -> { if (e instanceof LivingEntity v && !v.getType().is(net.minecraft.tags.EntityTypeTags.FREEZE_IMMUNE_ENTITY_TYPES) && !(v instanceof net.minecraft.world.entity.player.Player p2 && com.daworld.ironstar.item.Suits.sealed(p2))) { e.makeStuckInBlock(s, new Vec3(.7, .8, .7)); if (v.canFreeze()) { v.setTicksFrozen(Math.min(300, v.getTicksFrozen() + 8)); v.hurt(l.damageSources().freeze(), 3); } } e.clearFire(); }
            case BURN -> { if (!e.fireImmune() && !(e instanceof net.minecraft.world.entity.player.Player p4 && com.daworld.ironstar.item.Suits.ember(p4))) { e.igniteForSeconds(18); if (e.hurt(l.damageSources().lava(), 6)) e.playSound(SoundEvents.GENERIC_BURN, .4f, 2 + l.random.nextFloat() * .4f); } }
            case MELT -> { if (!e.fireImmune() && !(e instanceof LivingEntity v && (v.getItemBySlot(EquipmentSlot.CHEST).is(com.daworld.ironstar.Reg3.HEATPROOF) || v instanceof net.minecraft.world.entity.player.Player p3 && com.daworld.ironstar.item.Suits.ember(p3)))) { e.igniteForSeconds(24); if (e.hurt(com.daworld.ironstar.Reg3.coremelt(l), 10)) e.playSound(SoundEvents.GENERIC_BURN, .6f, 1.4f); } }
            default -> { }
        }
    }
    // left in the open Coremelt cools to Tarfire, and Tarfire to a crust; over Cinder Brick or Corestone both stay hot
    @Override protected boolean isRandomlyTicking(BlockState s) { return touch.ordinal() >= Touch.BURN.ordinal() && s.getFluidState().isSource() || super.isRandomlyTicking(s); }
    @Override protected void randomTick(BlockState s, net.minecraft.server.level.ServerLevel l, BlockPos p, net.minecraft.util.RandomSource r) { super.randomTick(s, l, p, r); if (touch.ordinal() >= Touch.BURN.ordinal() && s.getFluidState().isSource() && r.nextInt(6) == 0) cool(l, p); }
    public boolean cool(Level l, BlockPos p) {
        BlockPos q = p.below(); while (l.getBlockState(q).getBlock() instanceof StickyLiquid b && b.touch.ordinal() >= Touch.BURN.ordinal()) q = q.below(); if (l.getBlockState(q).is(com.daworld.ironstar.Reg3.KEEPS_HOT)) return false;
        l.setBlock(p, (this == com.daworld.ironstar.Reg6.SUNMELT.block().get() ? com.daworld.ironstar.Reg3.COREMELT.block().get() : touch == Touch.MELT ? Reg.TARFIRE.block().get() : Reg.CINDER_CRUST.get()).defaultBlockState(), UPDATE_ALL); l.playSound(null, p, SoundEvents.LAVA_EXTINGUISH, net.minecraft.sounds.SoundSource.BLOCKS, .4f, .8f); return true;
    }
    /** an ordinary bucket melts in Coremelt */
    @Override public net.minecraft.world.item.ItemStack pickupBlock(net.minecraft.world.entity.player.Player pl, net.minecraft.world.level.LevelAccessor l, BlockPos p, BlockState s) {
        if (touch != Touch.MELT) return super.pickupBlock(pl, l, p, s);
        if (pl != null && !l.isClientSide()) { for (var h : net.minecraft.world.InteractionHand.values()) if (pl.getItemInHand(h).is(net.minecraft.world.item.Items.BUCKET)) { pl.getItemInHand(h).consume(1, pl); pl.displayClientMessage(net.minecraft.network.chat.Component.translatable("ironstar.bucket.melted"), true); break; } l.playSound(null, p, SoundEvents.LAVA_EXTINGUISH, net.minecraft.sounds.SoundSource.PLAYERS, .8f, .7f); }
        return net.minecraft.world.item.ItemStack.EMPTY;
    }
    @Override public void animateTick(BlockState s, Level l, BlockPos p, net.minecraft.util.RandomSource r) {
        if (touch.ordinal() < Touch.BURN.ordinal() || !l.getBlockState(p.above()).isAir()) return;
        if (r.nextInt(40) == 0) { l.addParticle(net.minecraft.core.particles.ParticleTypes.LAVA, p.getX() + r.nextDouble(), p.getY() + 1, p.getZ() + r.nextDouble(), 0, 0, 0); l.playLocalSound(p.getX(), p.getY(), p.getZ(), SoundEvents.LAVA_POP, net.minecraft.sounds.SoundSource.BLOCKS, .3f, .7f, false); }
    }
}
