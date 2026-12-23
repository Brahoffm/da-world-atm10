package com.daworld.ironstar.item;

import com.daworld.ironstar.world.Deposits;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ChunkPos;
import net.neoforged.neoforge.capabilities.Capabilities;

/** The Pressure Gauge: on a machine or tank it reads what is inside; on the ground, how full the deposits below still are. */
public class GaugeItem extends Item {
    public GaugeItem(Properties p) { super(p); }
    @Override public InteractionResult useOn(UseOnContext c) {
        if (!(c.getPlayer() instanceof ServerPlayer p)) return InteractionResult.sidedSuccess(c.getLevel().isClientSide);
        var l = p.serverLevel(); var at = c.getClickedPos(); var f = l.getCapability(Capabilities.FluidHandler.BLOCK, at, c.getClickedFace()); var e = l.getCapability(Capabilities.EnergyStorage.BLOCK, at, c.getClickedFace()); boolean any = false;
        if (l.getBlockState(at).getBlock() instanceof com.daworld.ironstar.block.DuctBlock) return InteractionResult.CONSUME;
        if (f != null) for (int k = 0; k < f.getTanks(); k++) { any = true; var s = f.getFluidInTank(k); if (!s.isEmpty()) p.sendSystemMessage(Component.translatable("ironstar.gauge.tank", s.getHoverName(), String.format("%,d", s.getAmount()), String.format("%,d", f.getTankCapacity(k)))); }
        if (e != null) { any = true; p.sendSystemMessage(Component.translatable("ironstar.energy", String.format("%,d", e.getEnergyStored()), String.format("%,d", e.getMaxEnergyStored())).withColor(0xF2A33A)); }
        if (any) return InteractionResult.CONSUME;
        ChunkPos ch = new ChunkPos(at); boolean found = false;
        for (ResourceLocation id : new ResourceLocation[]{Deposits.SHALLOW_OIL, Deposits.GAS, Deposits.PRESSIUM}) { int was = Deposits.amount(l, ch, id); if (was > 0) { found = true; int now = Deposits.left(l, ch, id); p.sendSystemMessage(Component.translatable("ironstar.gauge.deposit", Component.translatable("ironstar.deposit." + id.getPath()), String.format("%,d", now), 100L * now / was)); } }
        if (!found) p.displayClientMessage(Component.translatable("ironstar.gauge.none"), true);
        return InteractionResult.CONSUME;
    }
}
