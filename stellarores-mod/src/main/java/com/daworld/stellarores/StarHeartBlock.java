package com.daworld.stellarores;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;

import java.util.ArrayList;
import java.util.List;

/** The glowing middle of a fallen star. Its light climbs out of the crater, so it is easy to find at night. */
public class StarHeartBlock extends Block implements net.minecraft.world.level.block.EntityBlock {
    private static final ResourceLocation STARDUST = ResourceLocation.parse("starwrought:stardust");
    public StarHeartBlock(Properties p) { super(p); }
    /** only there so the beam above it can be drawn */
    public static class Beam extends net.minecraft.world.level.block.entity.BlockEntity { public Beam(BlockPos p, BlockState s) { super(Reg.BEAM.get(), p, s); } }
    @Override public net.minecraft.world.level.block.entity.BlockEntity newBlockEntity(BlockPos p, BlockState s) { return new Beam(p, s); }
    /** the metals come from its loot table; Stardust only where Starwrought is there */
    @Override protected List<ItemStack> getDrops(BlockState s, LootParams.Builder b) {
        List<ItemStack> l = new ArrayList<>(super.getDrops(s, b));
        if (!l.isEmpty() && !l.get(0).is(asItem())) BuiltInRegistries.ITEM.getOptional(STARDUST).ifPresent(i -> l.add(new ItemStack(i, 4 + b.getLevel().random.nextInt(5))));
        return l;
    }
    @Override public void animateTick(BlockState s, Level l, BlockPos p, RandomSource r) {
        for (int k = 0; k < 3; k++) l.addAlwaysVisibleParticle(ParticleTypes.END_ROD, true, p.getX() + r.nextDouble(), p.getY() + 1 + r.nextDouble() * 12, p.getZ() + r.nextDouble(), 0, .06 + r.nextDouble() * .08, 0);
    }
}
