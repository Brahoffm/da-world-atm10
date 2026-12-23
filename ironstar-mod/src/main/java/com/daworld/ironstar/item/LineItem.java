package com.daworld.ironstar.item;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.BlockSnapshot;
import net.neoforged.neoforge.event.EventHooks;

/** Fired at a cliff or a ceiling up to 32 blocks away, the line catches there and unrolls down to the ground, one item a block. Used on a hanging line it makes that longer. */
public class LineItem extends BlockItem {
    public static final int RANGE = 32, LONGEST = 32;
    public LineItem(Block b, Properties p) { super(b, p); }

    @Override public InteractionResult useOn(UseOnContext c) {
        if (c.getLevel().getBlockState(c.getClickedPos()).is(getBlock())) {
            if (c.getPlayer() instanceof ServerPlayer p) { BlockPos q = c.getClickedPos(); while (c.getLevel().getBlockState(q).is(getBlock())) q = q.below(); unroll(p, c.getItemInHand(), q, 1); }
            return InteractionResult.sidedSuccess(c.getLevel().isClientSide);
        }
        return super.useOn(c);
    }
    @Override public InteractionResultHolder<ItemStack> use(Level l, Player p, InteractionHand h) {
        ItemStack s = p.getItemInHand(h); Vec3 eye = p.getEyePosition(), to = eye.add(p.getLookAngle().scale(RANGE));
        BlockHitResult hit = l.clip(new ClipContext(eye, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
        if (hit.getType() != HitResult.Type.BLOCK || hit.getDirection() == Direction.UP) return InteractionResultHolder.pass(s);
        if (p instanceof ServerPlayer sp) { l.playSound(null, p.blockPosition(), SoundEvents.CROSSBOW_SHOOT, SoundSource.PLAYERS, .8f, .8f); unroll(sp, s, hit.getBlockPos().relative(hit.getDirection()), LONGEST); p.getCooldowns().addCooldown(this, 10); }
        return InteractionResultHolder.sidedSuccess(s, l.isClientSide);
    }
    /** hangs line from here down until it meets something, runs out, or isn't allowed */
    int unroll(ServerPlayer p, ItemStack s, BlockPos at, int most) {
        Level l = p.level(); int n = 0;
        for (; n < most && !s.isEmpty(); n++, at = at.below()) {
            var line = getBlock().defaultBlockState();
            if (!l.isInWorldBounds(at) || !l.getBlockState(at).canBeReplaced() || !l.getFluidState(at).isEmpty() || !line.canSurvive(l, at) || !l.mayInteract(p, at) || !p.mayUseItemAt(at, Direction.UP, s)) break;
            BlockSnapshot was = BlockSnapshot.create(l.dimension(), l, at); l.setBlock(at, line, Block.UPDATE_ALL);
            if (EventHooks.onBlockPlace(p, was, Direction.UP)) { was.restore(Block.UPDATE_ALL); break; }
            s.consume(1, p);
        }
        return n;
    }
}
