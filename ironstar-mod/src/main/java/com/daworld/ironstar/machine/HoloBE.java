package com.daworld.ironstar.machine;

import com.daworld.ironstar.Reg3;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/** The Hologram Projector: shows a rig or works at full size behind itself, before anything is spent on it. The controller goes right behind the projector. */
public class HoloBE extends SmallBE {
    public int pick;
    public HoloBE(BlockPos p, BlockState s) { super(Reg3.HOLO_BE.get(), p, s); }
    public Plan plan() { return Plan.all().get(Math.floorMod(pick, Plan.all().size())); }
    public BlockPos front() { return worldPosition.relative(facing().getOpposite()); }
    @Override public boolean click(Player p, ItemStack held) {
        if (level.isClientSide) return true; pick = Math.floorMod(pick + (p.isSecondaryUseActive() ? -1 : 1), Plan.all().size()); lit(true); sync(); int[] s = plan().size(); int bad = WorksBE.blocked(level, front(), facing(), plan()).size();
        p.displayClientMessage(Component.translatable("ironstar.holo", Component.translatable(plan() instanceof Rig ? "ironstar.rig." + plan().id() : "block.ironstar." + plan().id()), s[0], s[1], s[2]).append(bad == 0 ? Component.empty() : Component.translatable("ironstar.holo.blocked", bad).withColor(0xFF7460)), true); return true;
    }
    @Override protected void saveAdditional(CompoundTag t, HolderLookup.Provider r) { super.saveAdditional(t, r); t.putInt("pick", pick); }
    @Override protected void loadAdditional(CompoundTag t, HolderLookup.Provider r) { super.loadAdditional(t, r); pick = t.getInt("pick"); }
}
