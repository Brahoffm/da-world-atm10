package com.daworld.ironstar.machine;

import com.daworld.ironstar.Reg;
import com.daworld.ironstar.block.WinchBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/** The Electric Winch. Players move themselves, so their own game does the pulling; the server takes the power. */
public class WinchBE extends BlockEntity {
    public static final int WATTS = 40; private boolean told; private int length, look;
    public final Cell cell = new Cell(20_000, 1_000, 0, this::setChanged);
    public WinchBE(BlockPos p, BlockState s) { super(Reg.WINCH_BE.get(), p, s); }
    public boolean powered() { return level.isClientSide ? told : cell.getEnergyStored() >= WATTS; }
    public void tick() {
        if (!level.isClientSide && told != powered()) { told = powered(); level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS); }
        if (look-- <= 0) { look = 10; length = 0; while (length < WinchBlock.LONG && level.getBlockState(worldPosition.below(length + 1)).is(Reg.LINE.get())) length++; }
        if (length == 0 || !powered()) return;
        for (Player p : level.getEntitiesOfClass(Player.class, new AABB(worldPosition).inflate(-.1, 0, -.1).setMinY(worldPosition.getY() - length).setMaxY(worldPosition.getY()))) {
            var v = p.getDeltaMovement(); if (!p.onClimbable() || p.isSpectator()) continue;
            if (level.isClientSide) { if (p.isLocalPlayer() && v.y > .05 && p.getBoundingBox().maxY < worldPosition.getY() - .1) p.setDeltaMovement(v.x, .75, v.z); }
            else if (p.getY() > p.yo + .2 || p.getKnownMovement().y > .2) { cell.use(WATTS); setChanged(); p.resetFallDistance(); }
        }
    }
    @Override protected void saveAdditional(CompoundTag t, HolderLookup.Provider r) { super.saveAdditional(t, r); t.putInt("energy", cell.getEnergyStored()); }
    @Override protected void loadAdditional(CompoundTag t, HolderLookup.Provider r) { super.loadAdditional(t, r); cell.set(t.getInt("energy")); told = cell.getEnergyStored() >= WATTS; }
    @Override public CompoundTag getUpdateTag(HolderLookup.Provider r) { return saveWithoutMetadata(r); }
    @Override public Packet<ClientGamePacketListener> getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
}
