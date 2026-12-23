package com.daworld.ironstar.machine;

import com.daworld.ironstar.Reg;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.Level;
import com.daworld.ironstar.block.KilnShell;
import com.daworld.ironstar.block.KilnBlock;
import com.daworld.ironstar.block.HeatBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.util.BlockSnapshot;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.ArrayList;
import java.util.List;

/**
 * The first multiblock: 3x3x3 of Bog Bricks with a hollow middle and an open top, and this block in the middle of the front, at the bottom.
 * It joins metals into alloys and cooks liquids; with no recipe of its own in it, it smelts all its slots at once like blast furnaces.
 */
public class KilnBE extends HeatBE {
    private boolean whole; private long looked = -100;
    public KilnBE(BlockPos p, BlockState s) { super(Reg.KILN_BE.get(), p, s, 0, 3, 2, 8000, 2, Making.Kind.KILN); }

    /** a cell, whether it has to be a wall or empty, and what stands there in a finished kiln */
    public record Spot(BlockPos at, boolean wall, BlockState shell) { }
    public static List<Spot> spots(BlockPos front, Direction facing) {
        List<Spot> out = new ArrayList<>(); BlockState s = Reg.KILN_SHELL.get().defaultBlockState().setValue(HeatBlock.FACING, facing);
        for (int n = 0; n < 27; n++) if (n != 1) out.add(new Spot(KilnShell.cell(front, facing, n), n != 13 && n != KilnShell.CHIMNEY, s.setValue(KilnShell.PART, n)));
        return out;
    }
    public List<Spot> spots() { return spots(worldPosition, getBlockState().getValue(HeatBlock.FACING)); }
    private boolean good(Spot s) { BlockState b = level.getBlockState(s.at); return b == s.shell || (s.wall ? b.is(Reg.Tags.KILN_WALLS) : b.isAir()); }
    public List<Spot> wrong() { return spots().stream().filter(s -> !good(s)).toList(); }
    /** checks the walls, and gives the kiln its shape or takes it away again */
    public boolean look() {
        whole = spots().stream().allMatch(this::good); looked = level.getGameTime(); BlockState s = getBlockState();
        if (whole) {
            for (Spot q : spots()) if (level.getBlockState(q.at) != q.shell) level.setBlock(q.at, q.shell, Block.UPDATE_ALL);
            if (!s.getValue(KilnBlock.BUILT)) level.setBlock(worldPosition, s.setValue(KilnBlock.BUILT, true), Block.UPDATE_ALL);
        } else if (s.getValue(KilnBlock.BUILT)) open(level, worldPosition, s.getValue(HeatBlock.FACING));
        return whole;
    }
    private static boolean opening;
    /** a part of a finished kiln is gone: what is left becomes bricks again */
    public static void open(Level l, BlockPos front, Direction facing) {
        if (l.isClientSide || opening) return; opening = true;
        try {
            for (Spot q : spots(front, facing)) if (l.isLoaded(q.at) && l.getBlockState(q.at) == q.shell) l.setBlock(q.at, (q.wall ? Reg.STONE.get("bog_bricks").get() : Blocks.AIR).defaultBlockState(), Block.UPDATE_ALL);
            BlockState s = l.getBlockState(front); if (s.is(Reg.KILN.get()) && s.getValue(KilnBlock.BUILT) && s.getValue(HeatBlock.FACING) == facing) l.setBlock(front, s.setValue(KilnBlock.BUILT, false), Block.UPDATE_ALL);
            if (l.getBlockEntity(front) instanceof KilnBE k) k.whole = false;
        } finally { opening = false; }
    }
    @Override protected boolean built() { return level.getGameTime() - looked >= 20 || level.getGameTime() < looked ? look() : whole; }

    @Override protected Job find() {
        Job j = super.find(); if (j != null) return j;
        List<ItemStack> gives = new ArrayList<>(); int[] take = new int[ins]; int time = 0; String key = "";
        for (int k = 0; k < ins; k++) {
            ItemStack s = items.getStackInSlot(k); if (s.isEmpty()) continue;
            var h = level.getRecipeManager().getRecipeFor(RecipeType.BLASTING, new SingleRecipeInput(s), level); if (h.isEmpty()) return null;
            gives.add(h.get().value().assemble(new SingleRecipeInput(s), level.registryAccess())); take[k] = 1; time = Math.max(time, h.get().value().getCookingTime()); key += h.get().id() + ";";
        }
        return gives.isEmpty() ? null : gives.size() > outs && gives.stream().map(ItemStack::getItem).distinct().count() > outs ? null : new Job(key, take, List.of(), gives, ItemStack.EMPTY, 0, FluidStack.EMPTY, time);
    }

    /** a Rig Hammer: says what is missing and marks it with sparks; sneaking puts the walls up from the player's own blocks */
    public void hammer(ServerPlayer p) {
        if (p.isSecondaryUseActive()) for (Spot s : wrong()) if (s.wall && level.getBlockState(s.at).canBeReplaced() && !build(p, s.at)) break;
        List<Spot> bad = wrong();
        if (bad.isEmpty()) { look(); p.displayClientMessage(Component.translatable("ironstar.kiln.done").withColor(0x7CE08A), true); level.playSound(null, worldPosition, net.minecraft.sounds.SoundEvents.ANVIL_USE, net.minecraft.sounds.SoundSource.BLOCKS, .6f, 1.2f); return; }
        long walls = bad.stream().filter(Spot::wall).count();
        p.displayClientMessage(walls > 0 ? Component.translatable("ironstar.kiln.walls", walls) : Component.translatable("ironstar.kiln.hollow"), true);
        for (Spot s : bad) ((ServerLevel) level).sendParticles(p, s.wall ? ParticleTypes.FLAME : ParticleTypes.SMOKE, true, s.at.getX() + .5, s.at.getY() + .5, s.at.getZ() + .5, 8, .2, .2, .2, .005);
    }
    private boolean build(ServerPlayer p, BlockPos at) {
        var inv = p.getInventory();
        for (int k = 0; k < inv.getContainerSize(); k++) {
            ItemStack s = inv.getItem(k); if (!(s.getItem() instanceof BlockItem b) || !b.getBlock().defaultBlockState().is(Reg.Tags.KILN_WALLS)) continue;
            if (!level.mayInteract(p, at) || !level.isUnobstructed(b.getBlock().defaultBlockState(), at, net.minecraft.world.phys.shapes.CollisionContext.empty())) return true;      // skip a cell someone stands in
            BlockSnapshot was = BlockSnapshot.create(level.dimension(), level, at); level.setBlock(at, b.getBlock().defaultBlockState(), Block.UPDATE_ALL);
            if (EventHooks.onBlockPlace(p, was, Direction.UP)) { was.restore(net.minecraft.world.level.block.Block.UPDATE_ALL); return false; }
            if (!p.hasInfiniteMaterials()) s.shrink(1);
            return true;
        }
        return false;
    }
}
