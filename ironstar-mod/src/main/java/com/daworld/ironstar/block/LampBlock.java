package com.daworld.ironstar.block;

import com.daworld.ironstar.Reg4;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;

import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/** The Gloam Lamp: sheds darkness, or a violet light, or nothing. The darkness is only in the eyes of those near by: it changes no light level. */
public class LampBlock extends Block implements EntityBlock {
    public enum Mode implements StringRepresentable { DARK, OFF, LIGHT; @Override public String getSerializedName() { return name().toLowerCase(Locale.ROOT); } }
    public static final EnumProperty<Mode> MODE = EnumProperty.create("mode", Mode.class); public static final double REACH = 12;
    public static final Set<BlockPos> NEAR = ConcurrentHashMap.newKeySet();
    public LampBlock(Properties p) { super(p); registerDefaultState(defaultBlockState().setValue(MODE, Mode.DARK)); }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(MODE); }
    /** 0 outside, 1 within four blocks of a dark lamp */
    public static float gloom(Level l, double x, double y, double z) { float g = 0; for (BlockPos p : NEAR) { double d = Math.sqrt(p.distToCenterSqr(x, y, z)); if (d < REACH && l.getBlockState(p).getBlock() instanceof LampBlock && l.getBlockState(p).getValue(MODE) == Mode.DARK) g = Math.max(g, (float) Math.min(1, (REACH - d) / (REACH - 4))); } return g; }
    @Override protected InteractionResult useWithoutItem(BlockState s, Level l, BlockPos p, Player pl, BlockHitResult hit) {
        if (l.isClientSide) return InteractionResult.SUCCESS; Mode m = Mode.values()[(s.getValue(MODE).ordinal() + 1) % 3]; l.setBlock(p, s.setValue(MODE, m), UPDATE_ALL); l.playSound(null, p, SoundEvents.COPPER_BULB_TURN_ON, SoundSource.BLOCKS, 1, m == Mode.DARK ? .5f : m == Mode.OFF ? .8f : 1.3f); pl.displayClientMessage(Component.translatable("ironstar.lamp." + m.getSerializedName()), true); return InteractionResult.CONSUME;
    }
    @Override public void animateTick(BlockState s, Level l, BlockPos p, RandomSource r) { if (s.getValue(MODE) == Mode.DARK) for (int k = 0; k < 2; k++) l.addParticle(ParticleTypes.SQUID_INK, p.getX() + r.nextDouble(), p.getY() + r.nextDouble(), p.getZ() + r.nextDouble(), (r.nextDouble() - .5) * .05, .02, (r.nextDouble() - .5) * .05); }
    @Override public BlockEntity newBlockEntity(BlockPos p, BlockState s) { return new Here(p, s); }
    public static class Here extends BlockEntity {
        public Here(BlockPos p, BlockState s) { super(Reg4.LAMP_BE.get(), p, s); }
        @Override public void onLoad() { super.onLoad(); if (level.isClientSide) NEAR.add(worldPosition); }
        @Override public void setRemoved() { super.setRemoved(); if (level != null && level.isClientSide) NEAR.remove(worldPosition); }
    }
}
