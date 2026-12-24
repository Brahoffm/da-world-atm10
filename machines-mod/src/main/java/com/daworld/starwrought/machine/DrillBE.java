package com.daworld.starwrought.machine;

import com.daworld.starwrought.Reg;
import com.daworld.starwrought.recipe.RollRecipe;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;
import java.util.Optional;

/** Meteor Drill: draws ores out of the ground without breaking a block. An ore in its focus slot comes up four times as often, and isn't used up. */
public class DrillBE extends MultiBE {
    static final String[][] SHAPE = {
            {"FNF", "C.C", "FCF"}, {"P P", " . ", "P P"}, {"P P", " . ", "P P"},
            {"FLF", "LCL", "FLF"}, {"   ", " V ", "   "}, {"   ", " X ", "   "}};
    public static final int FOCUS = 4;
    public DrillBE(BlockPos p, BlockState s) { super(Reg.DRILL_BE.get(), p, s, 1, 12, 100_000, 2_000); }
    @Override protected String[][] shape() { return SHAPE; }
    @Override protected MachineRelic relic() { return MachineRelic.DRILL; }

    /** this dimension's recipe, or the one for everywhere else */
    public Optional<RollRecipe> ground() {
        return here(RollRecipe.Kind.DRILLING);
    }
    @Override protected boolean accepts(int slot, ItemStack s) { return recipes(RollRecipe.Kind.DRILLING).stream().anyMatch(r -> r.real().stream().anyMatch(d -> s.is(d.get().get()))); }
    @Override protected Status check() { return ground().isEmpty() ? Status.IDLE : freeSlot() ? Status.WORKING : Status.FULL; }
    @Override protected int time() { return ground().map(RollRecipe::time).orElse(100); }
    @Override protected int power() { return 100; }
    @Override protected void finish() { ground().ifPresent(r -> { RollRecipe.Drop d = pick(r.real()); if (d != null) give(d); }); }

    private float weight(RollRecipe.Drop d) { return d.chance() * (in(0).is(d.get().get()) ? FOCUS : 1); }
    RollRecipe.Drop pick(List<RollRecipe.Drop> drops) {
        float all = 0; for (RollRecipe.Drop d : drops) all += weight(d);
        float at = level.random.nextFloat() * all;
        for (RollRecipe.Drop d : drops) { at -= weight(d); if (at < 0) return d; }
        return drops.isEmpty() ? null : drops.get(drops.size() - 1);
    }
    @Override public void clientTick() {
        if (!getBlockState().getValue(MachineBlock.LIT) || level.random.nextInt(2) != 0) return;
        BlockPos c = worldPosition.relative(front().getOpposite());
        BlockState under = level.getBlockState(c.below()); if (under.isAir()) under = Blocks.STONE.defaultBlockState();
        var r = level.random;
        level.addParticle(new BlockParticleOption(ParticleTypes.BLOCK, under), c.getX() + 0.2 + r.nextFloat() * 0.6, c.getY() + 0.1, c.getZ() + 0.2 + r.nextFloat() * 0.6, 0, 0.15, 0);
        if (r.nextInt(6) == 0) level.addParticle(ParticleTypes.WAX_ON, c.getX() + r.nextFloat(), c.getY() + 0.3, c.getZ() + r.nextFloat(), 0, 2, 0);
    }
}
