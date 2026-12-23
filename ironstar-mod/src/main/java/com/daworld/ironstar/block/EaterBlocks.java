package com.daworld.ironstar.block;

import com.daworld.ironstar.Reg6;
import com.daworld.ironstar.machine.EaterBE;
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

/** The pieces of a Worldeater that somebody can use. */
public final class EaterBlocks {
    /** its add-ons, each with the stage it needs */
    public enum Deck implements StringRepresentable { AIR(1), COOLER(2), SORTER(3), CRUSHER(3), TEETH(3), RELAY(3), LENS(4); public final int stage; Deck(int stage) { this.stage = stage; } @Override public String getSerializedName() { return name().toLowerCase(Locale.ROOT); } }
    /** what it dug comes out at ORE, everything it needs goes in at PARTS */
    public enum Port implements StringRepresentable { ORE, PARTS, POWER; @Override public String getSerializedName() { return name().toLowerCase(Locale.ROOT); } }
    public static class PortBlock extends GiantBlocks.Panel {
        public static final EnumProperty<Port> KIND = EnumProperty.create("kind", Port.class);
        public PortBlock(Properties p) { super(p); registerDefaultState(defaultBlockState().setValue(KIND, Port.ORE)); }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { super.createBlockStateDefinition(b); b.add(KIND); }
        /** by hand: the parts port takes whatever it can use. With an empty hand it is the window */
        @Override protected ItemInteractionResult useItemOn(ItemStack st, BlockState s, Level l, BlockPos p, Player pl, InteractionHand h, BlockHitResult hit) {
            if (st.isEmpty() || s.getValue(KIND) != Port.PARTS) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION; if (l.isClientSide) return ItemInteractionResult.SUCCESS; EaterBE b = EaterBE.at(l, p); if (b == null) return ItemInteractionResult.CONSUME;
            ItemStack left = b.goods.insertItem(0, st, false); if (left.getCount() == st.getCount()) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION; if (!pl.hasInfiniteMaterials()) pl.setItemInHand(h, left); l.playSound(null, p, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, .6f, 1); return ItemInteractionResult.CONSUME;
        }
    }
    public static class Socket extends GiantBlocks.Console {
        public static final EnumProperty<Deck> ROOM = EnumProperty.create("room", Deck.class);
        public Socket(Properties p) { super(p); registerDefaultState(defaultBlockState().setValue(ROOM, Deck.AIR).setValue(LEVEL, 0)); }
        @Override protected int room(BlockState s) { return s.getValue(ROOM).ordinal(); }
        @Override protected GiantBE giant(Level l, BlockPos p) { return EaterBE.at(l, p); }
        @Override protected Item supply(int r) { return Reg6.SUPPLY.get(Deck.values()[r]).get(); }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { super.createBlockStateDefinition(b); b.add(ROOM); }
    }
}
