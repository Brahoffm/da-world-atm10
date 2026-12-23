package com.daworld.ironstar.item;

import com.daworld.ironstar.Reg3;
import com.daworld.ironstar.block.DuctBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.BlockSnapshot;
import net.neoforged.neoforge.event.EventHooks;

import java.util.ArrayList;
import java.util.List;

/** The Pipe Gun: click where the line starts, then where it ends, and it lays the first pipe or wire you carry between the two, one straight run after the other. */
public class PipeGunItem extends Item {
    public static final int LONG = 96;
    public PipeGunItem(Properties p) { super(p); }
    private static int slot(Inventory v) { if (duct(v.offhand.get(0))) return Inventory.SLOT_OFFHAND; for (int k = 0; k < Inventory.INVENTORY_SIZE; k++) if (duct(v.getItem(k))) return k; return -1; }
    private static boolean duct(ItemStack s) { return s.getItem() instanceof BlockItem b && b.getBlock() instanceof DuctBlock; }
    /** from one to the other: the longest way first, up and down last */
    public static List<BlockPos> way(BlockPos a, BlockPos b) {
        List<BlockPos> l = new ArrayList<>(List.of(a)); boolean x = Math.abs(b.getX() - a.getX()) >= Math.abs(b.getZ() - a.getZ()); BlockPos.MutableBlockPos p = a.mutable();
        for (Direction.Axis k : new Direction.Axis[]{x ? Direction.Axis.X : Direction.Axis.Z, x ? Direction.Axis.Z : Direction.Axis.X, Direction.Axis.Y}) while (p.get(k) != b.get(k)) { p.move(Direction.get(p.get(k) < b.get(k) ? Direction.AxisDirection.POSITIVE : Direction.AxisDirection.NEGATIVE, k)); l.add(p.immutable()); } return l;
    }
    @Override public InteractionResult onItemUseFirst(ItemStack st, UseOnContext c) {
        Level l = c.getLevel(); if (!(c.getPlayer() instanceof ServerPlayer p)) return InteractionResult.sidedSuccess(l.isClientSide); BlockPos at = l.getBlockState(c.getClickedPos()).canBeReplaced() ? c.getClickedPos() : c.getClickedPos().relative(c.getClickedFace()); BlockPos from = st.get(Reg3.START.get());
        if (p.isSecondaryUseActive() && from != null) { st.remove(Reg3.START.get()); say(p, "ironstar.gun.off"); return InteractionResult.CONSUME; }
        if (from == null || from.distManhattan(at) > LONG) { st.set(Reg3.START.get(), at); say(p, from == null ? "ironstar.gun.start" : "ironstar.gun.far"); p.serverLevel().sendParticles(p, ParticleTypes.HAPPY_VILLAGER, true, at.getX() + .5, at.getY() + .5, at.getZ() + .5, 8, .2, .2, .2, 0); return InteractionResult.CONSUME; }
        int laid = 0, k = slot(p.getInventory()); if (k < 0) { say(p, "ironstar.gun.none"); return InteractionResult.CONSUME; } Block kind = ((BlockItem) p.getInventory().getItem(k).getItem()).getBlock(); st.remove(Reg3.START.get());
        for (BlockPos q : way(from, at)) {
            BlockState was = l.getBlockState(q); if (was.getBlock() instanceof DuctBlock) continue; int s = -1; for (int i = 0; i < Inventory.INVENTORY_SIZE; i++) if (p.getInventory().getItem(i).is(kind.asItem())) { s = i; break; } if (s < 0 && p.getInventory().offhand.get(0).is(kind.asItem())) s = Inventory.SLOT_OFFHAND;
            if (s < 0) { say(p, "ironstar.gun.out"); break; } if (!was.canBeReplaced() || !l.mayInteract(p, q) || !l.isInWorldBounds(q)) { say(p, "ironstar.gun.blocked"); break; }
            BlockSnapshot snap = BlockSnapshot.create(l.dimension(), l, q); BlockState put = kind.getStateForPlacement(new BlockPlaceContext(p, InteractionHand.MAIN_HAND, p.getInventory().getItem(s), new BlockHitResult(Vec3.atCenterOf(q), Direction.UP, q, false))); l.setBlock(q, put, Block.UPDATE_ALL);
            if (EventHooks.onBlockPlace(p, snap, Direction.UP)) { snap.restore(Block.UPDATE_ALL); break; } if (!p.hasInfiniteMaterials()) p.getInventory().getItem(s).shrink(1); laid++;
        }
        if (laid > 0) { l.playSound(null, at, SoundEvents.PISTON_EXTEND, SoundSource.PLAYERS, .7f, 1.4f); st.hurtAndBreak(1, p, net.minecraft.world.entity.LivingEntity.getSlotForHand(c.getHand())); } return InteractionResult.CONSUME;
    }
    private static void say(ServerPlayer p, String k) { p.displayClientMessage(Component.translatable(k), true); }
    @Override public boolean isFoil(ItemStack s) { return s.has(Reg3.START.get()); }
}
