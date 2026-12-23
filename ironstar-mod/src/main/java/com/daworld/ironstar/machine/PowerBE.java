package com.daworld.ironstar.machine;

import com.daworld.ironstar.Reg;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/** The four powered machines: one block each, all the same inside but for their recipes. */
public class PowerBE extends HeatBE {
    public enum Model {
        CRUSHER(40, 1, 3, 0, Making.Kind.CRUSHER, Making.Kind.GRINDER), MILL(30, 3, 1, 8000, Making.Kind.WIRE), PRESS(50, 4, 1, 8000, Making.Kind.PRESS), WASHER(30, 1, 4, 8000, Making.Kind.WASHER), COMPRESSOR(80, 3, 1, 8000, Making.Kind.COMPRESSOR);
        final int watts, ins, outs, tank; final Making.Kind[] kinds;
        Model(int watts, int ins, int outs, int tank, Making.Kind... kinds) { this.watts = watts; this.ins = ins; this.outs = outs; this.tank = tank; this.kinds = kinds; }
    }
    public final Model model;
    private PowerBE(BlockPos p, BlockState s, Model m) { super(Reg.POWER_BE.get(), p, s, m.watts, m.ins, m.outs, m.tank, m == Model.COMPRESSOR ? 2 : 1, m.kinds); model = m; }
    public PowerBE(BlockPos p, BlockState s) { this(p, s, s.is(Reg.POWERED_CRUSHER.get()) ? Model.CRUSHER : s.is(Reg.WIRE_MILL.get()) ? Model.MILL : s.is(Reg.PRESS.get()) ? Model.PRESS : s.is(Reg.COMPRESSOR.get()) ? Model.COMPRESSOR : Model.WASHER); }

    @Override protected boolean fuels(ItemStack st) { return getBlockState().is(Reg.WASHER.get()) ? st.is(Reg.FILTER.get()) : super.fuels(st); }
    /** the washer needs a filter that isn't clogged; each batch clogs it a little */
    @Override protected boolean ready() { if (model != Model.WASHER || clean()) return true; rest(Status.NO_FILTER); return false; }
    private boolean clean() { ItemStack f = items.getStackInSlot(ins); return f.is(Reg.FILTER.get()) && f.getDamageValue() < f.getMaxDamage() - 1; }
    @Override protected void finish(Job j) { super.finish(j); if (model == Model.WASHER) { ItemStack f = items.getStackInSlot(ins).copy(); f.setDamageValue(f.getDamageValue() + 1); items.setStackInSlot(ins, f); } }
}
