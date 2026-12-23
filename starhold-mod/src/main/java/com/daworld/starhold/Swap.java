package com.daworld.starhold;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** A dock or belt of another step held against a placed one takes its place. Settings, links and goods stay, and the old one comes back. */
public final class Swap {
    /** true while a block goes only to make room for its successor, so it must not drop or unlink anything */
    public static boolean now;
    public static void with(Level l, BlockPos p, Block to, Player who, ItemStack held) {
        BlockState was = l.getBlockState(p); var be = l.getBlockEntity(p); if (be == null) return; var kept = be.saveWithoutMetadata(l.registryAccess()); ItemStack old = new ItemStack(was.getBlock());
        now = true; try { l.setBlock(p, to.withPropertiesOf(was), Block.UPDATE_ALL); } finally { now = false; }
        var n = l.getBlockEntity(p); if (n != null) { n.loadWithComponents(kept, l.registryAccess()); n.setChanged(); l.sendBlockUpdated(p, l.getBlockState(p), l.getBlockState(p), Block.UPDATE_CLIENTS); }
        l.playSound(null, p, SoundEvents.SMITHING_TABLE_USE, SoundSource.BLOCKS, .7f, 1.2f); if (who != null && !who.hasInfiniteMaterials()) { held.shrink(1); net.neoforged.neoforge.items.ItemHandlerHelper.giveItemToPlayer(who, old); }
    }
}
