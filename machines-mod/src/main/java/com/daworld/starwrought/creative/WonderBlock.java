package com.daworld.starwrought.creative;

import com.daworld.starwrought.Reg;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/** The four blocks made from a whole Cosmic Black Hole each. */
public final class WonderBlock extends Block implements EntityBlock {
    public enum Kind { CELL, DRUM, CRATE, RUNE }
    public final Kind kind;
    public WonderBlock(Properties p, Kind kind) { super(p); this.kind = kind; }
    @Override public BlockEntity newBlockEntity(BlockPos p, BlockState s) { return new WonderBE(p, s); }
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level l, BlockState s, BlockEntityType<T> t) { return l.isClientSide ? null : (lv, p, st, be) -> { if (be instanceof WonderBE w) w.serverTick(); }; }
    static void say(Player p, String key, Object... a) { p.displayClientMessage(Component.translatable("starwrought.wonder." + key, a).withStyle(ChatFormatting.LIGHT_PURPLE), true); }

    @Override protected ItemInteractionResult useItemOn(ItemStack st, BlockState s, Level l, BlockPos p, Player pl, InteractionHand h, BlockHitResult hit) {
        if (st.isEmpty() || !(l.getBlockEntity(p) instanceof WonderBE w)) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        switch (kind) {
            case CELL -> {
                var e = st.getCapability(Capabilities.EnergyStorage.ITEM); if (e == null || !e.canReceive() || st.getItem() instanceof net.minecraft.world.item.BlockItem) return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;      // a cable or an energy cube in the hand is placed
                if (!l.isClientSide) { for (int k = 0; k < 10_000 && e.receiveEnergy(Integer.MAX_VALUE, false) > 0; k++); say(pl, "charged"); }
            }
            case DRUM -> {
                FluidStack f = FluidUtil.getFluidContained(st).orElse(FluidStack.EMPTY);
                if (!f.isEmpty()) { if (!l.isClientSide) { w.fluid(f); say(pl, "holds", f.getHoverName()); } }
                else if (w.fluid().isEmpty() || FluidUtil.getFluidHandler(st.copyWithCount(1)).isEmpty()) return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
                else if (!l.isClientSide) FluidUtil.interactWithFluidHandler(pl, h, w.liquid);
            }
            case CRATE -> { if (!w.item().isEmpty() && st.getItem() instanceof net.minecraft.world.item.BlockItem) return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION; if (!l.isClientSide) { String no = WonderBE.cant(st); if (no != null) say(pl, no); else { w.item(st); say(pl, "holds", st.getHoverName()); } } }
            default -> { return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION; }
        }
        return ItemInteractionResult.sidedSuccess(l.isClientSide);
    }
    @Override protected InteractionResult useWithoutItem(BlockState s, Level l, BlockPos p, Player pl, BlockHitResult hit) {
        if (!(l.getBlockEntity(p) instanceof WonderBE w)) return InteractionResult.PASS;
        if (!l.isClientSide) switch (kind) {
            case CELL -> say(pl, "cell");
            case DRUM -> { if (pl.isSecondaryUseActive()) w.fluid(FluidStack.EMPTY); if (w.fluid().isEmpty()) say(pl, "drum"); else say(pl, "holds", w.fluid().getHoverName()); }
            case CRATE -> {
                if (pl.isSecondaryUseActive()) w.item(ItemStack.EMPTY); if (w.item().isEmpty()) { say(pl, "crate"); break; }
                ItemStack out = w.take(w.item().getMaxStackSize(), false); if (out.isEmpty()) say(pl, "crate.wait"); else ItemHandlerHelper.giveItemToPlayer(pl, out);
            }
            case RUNE -> say(pl, "rune", w.near(), WonderBE.REACH);
        }
        return InteractionResult.sidedSuccess(l.isClientSide);
    }
}
