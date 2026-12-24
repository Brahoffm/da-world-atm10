package com.daworld.starwrought.machine;

import com.daworld.starwrought.Reg;
import com.daworld.starwrought.recipe.RollRecipe;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Biodome: up to four kinds of seeds or saplings, all harvested every cycle. The seeds stay planted. */
public class DomeBE extends MultiBE {
    static final String[] WALL = {"PGGGP", "G   G", "G   G", "G   G", "PGGGP"};
    static final String[][] SHAPE = {
            {"FCNCF", "CSSSC", "LSSSL", "CSSSC", "FCLCF"}, WALL, WALL,
            {"X   X", " GGG ", " GGG ", " GGG ", "X   X"}, {"     ", "     ", "  L  ", "     ", "     "}};
    public DomeBE(BlockPos p, BlockState s) { super(Reg.DOME_BE.get(), p, s, 4, 9, 60_000, 1_200); }
    @Override protected String[][] shape() { return SHAPE; }
    @Override protected MachineRelic relic() { return MachineRelic.DOME; }
    @Override protected boolean accepts(int slot, ItemStack s) {
        if (recipe(RollRecipe.Kind.GROWING, s).isEmpty()) return false;
        for (int i = 0; i < ins; i++) if (i != slot && in(i).is(s.getItem())) return false;                 // one bed for each plant
        return true;
    }
    @Override protected Status check() {
        for (int i = 0; i < ins; i++) if (recipe(RollRecipe.Kind.GROWING, in(i)).isPresent()) return freeSlot() ? Status.WORKING : Status.FULL;
        return Status.IDLE;
    }
    @Override protected int time() { int t = 0; for (int i = 0; i < ins; i++) t = Math.max(t, recipe(RollRecipe.Kind.GROWING, in(i)).map(RollRecipe::time).orElse(0)); return t == 0 ? 200 : t; }
    @Override protected int power() { return 40; }
    @Override protected void finish() {
        for (int i = 0; i < ins; i++) recipe(RollRecipe.Kind.GROWING, in(i)).ifPresent(r -> { for (RollRecipe.Drop d : r.real()) if (level.random.nextFloat() < d.chance()) give(d); });
    }
    /** what to show growing in a bed */
    public Block plant(int i) { return recipe(RollRecipe.Kind.GROWING, in(i)).flatMap(RollRecipe::plant).flatMap(BuiltInRegistries.BLOCK::getOptional).orElse(Blocks.AIR); }
    @Override public void clientTick() {
        if (!getBlockState().getValue(MachineBlock.LIT) || level.random.nextInt(8) != 0) return;
        BlockPos c = worldPosition.relative(front().getOpposite(), 2).above(); var r = level.random;
        level.addParticle(ParticleTypes.HAPPY_VILLAGER, c.getX() - 1 + r.nextFloat() * 3, c.getY() + r.nextFloat() * 1.5, c.getZ() - 1 + r.nextFloat() * 3, 0, 0, 0);
    }
}
