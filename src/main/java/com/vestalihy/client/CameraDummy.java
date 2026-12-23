/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.network.protocol.Packet
 *  net.minecraft.network.protocol.game.ClientGamePacketListener
 *  net.minecraft.network.syncher.SynchedEntityData$Builder
 *  net.minecraft.server.level.ServerEntity
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.level.Level
 */
package com.vestalihy.client;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public class CameraDummy
extends Entity {
    public CameraDummy(Level level) {
        super(EntityType.MARKER, level);
        this.noPhysics = true;
    }

    public boolean isPassenger() {
        return false;
    }

    public boolean startRiding(Entity vehicle, boolean force) {
        return false;
    }

    public boolean isNoGravity() {
        return true;
    }

    public boolean isInvisible() {
        return true;
    }

    public boolean shouldRender(double x, double y, double z) {
        return false;
    }

    public boolean shouldRenderAtSqrDistance(double distance) {
        return false;
    }

    public boolean isSpectator() {
        return true;
    }

    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    protected void readAdditionalSaveData(CompoundTag tag) {
    }

    protected void addAdditionalSaveData(CompoundTag tag) {
    }

    public Packet<ClientGamePacketListener> getAddEntityPacket(ServerEntity serverEntity) {
        return null;
    }

    public void tick() {
    }
}

