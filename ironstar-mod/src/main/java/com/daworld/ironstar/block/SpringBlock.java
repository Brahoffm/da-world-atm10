package com.daworld.ironstar.block;

import com.daworld.ironstar.Reg;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;

import java.util.ArrayList;
import java.util.List;

/** Lies under every Seep pool and slowly fills it up again, one bucket at a time. Now and then salt or fungus grows back on the shore. */
public class SpringBlock extends Block {
    static final int REACH = 4;
    public SpringBlock(Properties p) { super(p); }
    static boolean seep(FluidState f) { return Reg.SEEP.still().get().isSame(f.getType()); }

    @Override protected void randomTick(BlockState s, ServerLevel l, BlockPos p, RandomSource r) { if (r.nextInt(3) == 0) refill(l, p, r); if (r.nextInt(12) == 0) grow(l, p, r); }

    /** the cell over the spring first, then any cell of the pool that has only running Seep in it. It never spreads past where Seep already runs */
    public static boolean refill(ServerLevel l, BlockPos spring, RandomSource r) {
        BlockPos top = spring.above(); BlockState src = Reg.SEEP.block().get().defaultBlockState();
        if (!l.getFluidState(top).isSource() && (l.getBlockState(top).isAir() || seep(l.getFluidState(top)))) { l.setBlockAndUpdate(top, src); return true; }
        List<BlockPos> open = new ArrayList<>();
        for (BlockPos q : BlockPos.betweenClosed(top.offset(-REACH, 0, -REACH), top.offset(REACH, 0, REACH))) {
            FluidState f = l.getFluidState(q);
            if (seep(f) && !f.isSource() && l.getBlockState(q).is(Reg.SEEP.block().get()) && l.getBlockState(q.below()).isFaceSturdy(l, q.below(), Direction.UP) && beside(l, q)) open.add(q.immutable());
        }
        if (open.isEmpty()) return false;
        l.setBlockAndUpdate(open.get(r.nextInt(open.size())), src); return true;
    }
    private static boolean beside(ServerLevel l, BlockPos q) { for (Direction d : Direction.Plane.HORIZONTAL) { FluidState f = l.getFluidState(q.relative(d)); if (seep(f) && f.isSource()) return true; } return false; }

    public static void grow(ServerLevel l, BlockPos spring, RandomSource r) {
        int have = 0; for (BlockPos q : BlockPos.betweenClosed(spring.offset(-6, 1, -6), spring.offset(6, 4, 6))) if (l.getBlockState(q).getBlock() instanceof GrowthBlock) have++;
        if (have >= 8) return;
        for (int i = 0; i < 12; i++) {
            BlockPos q = spring.offset(r.nextInt(11) - 5, 2, r.nextInt(11) - 5); BlockState g = (r.nextInt(3) == 0 ? Reg.BOGLIGHT : Reg.BOGSALT_CLUSTER).get().defaultBlockState();
            if (l.getBlockState(q).isAir() && l.getBlockState(q.below()).is(Reg.Tags.POOL_GROUND) && g.canSurvive(l, q)) { l.setBlockAndUpdate(q, g); return; }
        }
    }
}
