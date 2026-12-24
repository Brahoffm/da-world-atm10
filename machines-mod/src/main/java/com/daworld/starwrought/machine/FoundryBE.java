package com.daworld.starwrought.machine;

import com.daworld.starwrought.Reg;
import com.daworld.starwrought.recipe.MakeRecipe;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.state.BlockState;

/** Star Foundry: everything a furnace and an Alloy Fuser can do, in bulk. Each cycle makes up to 8 alloys and then smelts up to 16 from every slot. */
public class FoundryBE extends MultiBE {
    static final String[][] SHAPE = {
            {"FCNCF", "CVCVC", "CCVCC", "CVCVC", "FCCCF"}, {"FCGCF", "C...C", "G...G", "C...C", "FCGCF"}, {"F   F", " ... ", " ... ", " ... ", "F   F"},
            {"V   V", " ... ", " ... ", " ... ", "V   V"}, {"     ", "     ", "     ", "     ", "V    "}};
    public static final int ALLOYS = 8, SMELTS = 16, SAME = 3;
    public FoundryBE(BlockPos p, BlockState s) { super(Reg.FOUNDRY_BE.get(), p, s, 9, 12, 2_000_000, 40_000); }
    @Override protected String[][] shape() { return SHAPE; }
    @Override protected MachineRelic relic() { return MachineRelic.FOUNDRY; }
    ItemStack smelt(ItemStack s) {
        if (s.isEmpty() || level == null) return ItemStack.EMPTY;
        SingleRecipeInput in = new SingleRecipeInput(s);
        return level.getRecipeManager().getRecipeFor(RecipeType.SMELTING, in, level).map(r -> r.value().assemble(in, level.registryAccess())).orElse(ItemStack.EMPTY);
    }
    @Override protected boolean accepts(int slot, ItemStack s) { return Fusing.slots(this, slot, s) < SAME && (Fusing.used(this, s) || !smelt(s).isEmpty()); }
    @Override protected Status check() {
        if (Fusing.find(this, true) != null) return Status.WORKING;
        boolean any = Fusing.find(this, false) != null;
        for (int k = 0; k < ins; k++) { ItemStack out = smelt(in(k)); if (out.isEmpty()) continue; if (fits(out)) return Status.WORKING; any = true; }
        return any ? Status.FULL : Status.IDLE;
    }
    @Override protected int time() { return 100; }
    @Override protected int power() { return 1_500; }
    @Override public boolean takesFortune() { return false; }
    @Override protected void finish() {
        for (int n = 0; n < ALLOYS; n++) { MakeRecipe r = Fusing.find(this, true); if (r == null || !Fusing.make(this, r)) break; }
        for (int k = 0; k < ins; k++) {
            ItemStack out = smelt(in(k));
            for (int n = 0; n < SMELTS && !out.isEmpty() && !in(k).isEmpty() && fits(out); n++) { items.extractItem(k, 1, false); put(out.copy(), 0, outs); }
        }
    }
    @Override public void clientTick() {
        if (!getBlockState().getValue(MachineBlock.LIT) || level.random.nextInt(3) != 0) return;
        var r = level.random; BlockPos c = worldPosition.relative(front().getOpposite(), r.nextBoolean() ? 0 : 4).relative(front().getClockWise(), r.nextBoolean() ? 2 : -2);
        level.addParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, c.getX() + .5, c.getY() + 4.2, c.getZ() + .5, 0, .05, 0);
        if (r.nextInt(3) == 0) level.addParticle(ParticleTypes.LAVA, c.getX() + .5, c.getY() + 4.1, c.getZ() + .5, 0, 0, 0);
    }
}
