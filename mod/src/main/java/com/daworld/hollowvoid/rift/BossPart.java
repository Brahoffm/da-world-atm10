package com.daworld.hollowvoid.rift;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.entity.PartEntity;

/** A hit box along a boss's body (a tentacle's segments): hits on it hurt the boss. Moved by the boss every tick. */
public class BossPart extends PartEntity<RiftBoss> {
    private final EntityDimensions size;

    public BossPart(RiftBoss parent, float width, float height) {
        super(parent);
        size = EntityDimensions.scalable(width, height);
        refreshDimensions();
    }

    /** put its centre at `c`, remembering where it was for the client's smoothing */
    public void place(Vec3 c) {
        xo = xOld = getX(); yo = yOld = getY(); zo = zOld = getZ();
        setPos(c.x, c.y - size.height() / 2, c.z);
    }

    @Override protected void defineSynchedData(SynchedEntityData.Builder b) {}
    @Override protected void readAdditionalSaveData(CompoundTag t) {}
    @Override protected void addAdditionalSaveData(CompoundTag t) {}
    @Override public boolean isPickable() { return getParent().isAlive() && getParent().partsActive(); }
    @Override public ItemStack getPickResult() { return getParent().getPickResult(); }
    @Override public boolean hurt(DamageSource source, float amount) {
        return !isInvulnerableTo(source) && getParent().hurtFromPart(source, amount);
    }
    @Override public boolean is(Entity e) { return this == e || getParent() == e; }
    @Override public Packet<ClientGamePacketListener> getAddEntityPacket(ServerEntity e) { throw new UnsupportedOperationException(); }
    @Override public EntityDimensions getDimensions(Pose pose) { return size; }
    @Override public boolean shouldBeSaved() { return false; }
}
