package com.daworld.starwrought.machine;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;

public class HatchBlock extends Block implements EntityBlock {
    public static final EnumProperty<Port> PORT = EnumProperty.create("port", Port.class);
    public HatchBlock(Properties p) { super(p); registerDefaultState(defaultBlockState().setValue(PORT, Port.ANY)); }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(PORT); }
    @Override public BlockEntity newBlockEntity(BlockPos p, BlockState s) { return new HatchBE(p, s); }
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level l, BlockState s, BlockEntityType<T> t) { return l.isClientSide ? null : (lv, p, st, be) -> { if (be instanceof HatchBE h) h.serverTick(); }; }
    @Override protected InteractionResult useWithoutItem(BlockState s, Level l, BlockPos p, Player pl, BlockHitResult hit) {
        if (l.isClientSide) return InteractionResult.SUCCESS;
        if (pl.isSecondaryUseActive() && l.getBlockEntity(p) instanceof HatchBE h) {                  // sneak-click: next setting
            h.setPort(h.port().next(false)); pl.displayClientMessage(Component.translatable("starwrought.port.set", h.port().label()), true); return InteractionResult.CONSUME;
        }
        if (l.getBlockEntity(p) instanceof HatchBE h && h.machine() != null && pl instanceof ServerPlayer sp) { sp.openMenu(h.machine(), h.machine().getBlockPos()); return InteractionResult.CONSUME; }
        return InteractionResult.PASS;
    }
}
