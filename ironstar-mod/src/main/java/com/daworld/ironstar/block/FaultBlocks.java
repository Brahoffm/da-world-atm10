package com.daworld.ironstar.block;

import com.daworld.ironstar.Reg7;
import com.daworld.ironstar.machine.FaultBE;
import com.daworld.ironstar.machine.GiantBE;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;

import java.util.Locale;

/** The pieces of a Faultbreaker that somebody can use. */
public final class FaultBlocks {
    /** its add-ons, each with the stage it needs */
    public enum Shed implements StringRepresentable { WATER(1), SAND(1), BOILER(2), QUAKE(3), SURGE(3), HUSK(4), LIGHT(4); public final int stage; Shed(int stage) { this.stage = stage; } @Override public String getSerializedName() { return name().toLowerCase(Locale.ROOT); } }
    /** four liquids out, water in, and power and goods either way */
    public enum Port implements StringRepresentable { OIL, GAS, BRINE, LIGHT, WATER, CARGO, POWER; @Override public String getSerializedName() { return name().toLowerCase(Locale.ROOT); } }
    public static class PortBlock extends GiantBlocks.Panel {
        public static final EnumProperty<Port> KIND = EnumProperty.create("kind", Port.class);
        public PortBlock(Properties p) { super(p); registerDefaultState(defaultBlockState().setValue(KIND, Port.OIL)); }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { super.createBlockStateDefinition(b); b.add(KIND); }
        /** by hand: a bucket or tank is filled here (or emptied, at the water port), and the cargo port takes whatever it can use */
        @Override protected ItemInteractionResult useItemOn(ItemStack st, BlockState s, Level l, BlockPos p, Player pl, InteractionHand h, BlockHitResult hit) {
            if (st.isEmpty()) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION; Port k = s.getValue(KIND); boolean tank = k.ordinal() <= Port.WATER.ordinal() && net.neoforged.neoforge.fluids.FluidUtil.getFluidHandler(st.copyWithCount(1)).isPresent();
            if (!tank && k != Port.CARGO) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION; if (l.isClientSide) return ItemInteractionResult.SUCCESS; FaultBE b = FaultBE.at(l, p); if (b == null) return ItemInteractionResult.CONSUME;
            if (tank) { b.dip((net.minecraft.server.level.ServerPlayer) pl, k, h); return ItemInteractionResult.CONSUME; }
            ItemStack left = b.goods.insertItem(0, st, false); if (left.getCount() == st.getCount()) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION; if (!pl.hasInfiniteMaterials()) pl.setItemInHand(h, left); l.playSound(null, p, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, .6f, 1); return ItemInteractionResult.CONSUME;
        }
    }
    public static class Socket extends GiantBlocks.Console {
        public static final EnumProperty<Shed> ROOM = EnumProperty.create("room", Shed.class);
        public Socket(Properties p) { super(p); registerDefaultState(defaultBlockState().setValue(ROOM, Shed.WATER).setValue(LEVEL, 0)); }
        @Override protected int room(BlockState s) { return s.getValue(ROOM).ordinal(); }
        @Override protected GiantBE giant(Level l, BlockPos p) { return FaultBE.at(l, p); }
        @Override protected Item supply(int r) { return Reg7.SUPPLY.get(Shed.values()[r]).get(); }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { super.createBlockStateDefinition(b); b.add(ROOM); }
    }
}
