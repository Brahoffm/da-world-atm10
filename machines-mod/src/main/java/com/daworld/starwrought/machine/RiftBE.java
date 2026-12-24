package com.daworld.starwrought.machine;

import com.daworld.starwrought.Reg;
import com.daworld.starwrought.recipe.RollRecipe;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/** Rift Extractor: relics of the Rift's bosses go in, rare materials come out. */
public class RiftBE extends MultiBE {
    static final String[][] SHAPE = {{"CLNLC", "FCCCF", "FCCCF"}, {"X   X", "P...P", "     "}, {"     ", "P...P", "     "}, {"     ", "L...L", "     "}, {"     ", " ... ", "     "}, {"     ", " ... ", "     "}};
    public RiftBE(BlockPos p, BlockState s) { super(Reg.RIFT_BE.get(), p, s, 1, 12, 5_000_000, 100_000); }
    @Override protected String[][] shape() { return SHAPE; }
    @Override protected MachineRelic relic() { return MachineRelic.RIFT; }
    @Override protected boolean accepts(int slot, ItemStack s) { return recipe(RollRecipe.Kind.EXTRACTING, s).isPresent(); }
    @Override protected Status check() { return recipe(RollRecipe.Kind.EXTRACTING, in(0)).isEmpty() ? Status.IDLE : freeSlot() ? Status.WORKING : Status.FULL; }
    @Override protected int time() { return recipe(RollRecipe.Kind.EXTRACTING, in(0)).map(RollRecipe::time).orElse(1200); }
    @Override protected int power() { return 5_000; }
    @Override protected void finish() {
        recipe(RollRecipe.Kind.EXTRACTING, in(0)).ifPresent(r -> {
            items.extractItem(0, 1, false);
            for (int n = 0; n < r.rolls(); n++) for (RollRecipe.Drop d : r.real()) if (level.random.nextFloat() < d.chance()) give(d);
        });
    }
    @Override public void clientTick() {
        if (!getBlockState().getValue(MachineBlock.LIT)) return;
        var r = level.random; BlockPos c = worldPosition.relative(front().getOpposite()); double a = r.nextDouble() * Math.PI * 2, q = 1 + r.nextDouble() * .8; var side = front().getClockWise();
        level.addParticle(ParticleTypes.PORTAL, c.getX() + .5 + side.getStepX() * Math.cos(a) * q, c.getY() + 3 + Math.sin(a) * q, c.getZ() + .5 + side.getStepZ() * Math.cos(a) * q, front().getStepX() * 1.5, 0, front().getStepZ() * 1.5);
    }
}
