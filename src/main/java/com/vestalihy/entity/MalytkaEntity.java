/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.logging.LogUtils
 *  net.minecraft.core.BlockPos
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.util.Mth
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.block.entity.BlockEntity
 *  net.minecraft.world.phys.Vec3
 *  org.slf4j.Logger
 */
package com.vestalihy.entity;

import com.mojang.logging.LogUtils;
import com.vestalihy.block.AimingBlockEntity;
import com.vestalihy.block.CommanderScopeBlockEntity;
import com.vestalihy.entity.PturEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;

public class MalytkaEntity
extends PturEntity {
    private boolean steerLeft = false;
    private boolean steerRight = false;
    private boolean steerUp = false;
    private boolean steerDown = false;

    public MalytkaEntity(EntityType<? extends MalytkaEntity> type, Level level) {
        super(type, level);
    }

    public void setInputState(boolean left, boolean right, boolean up, boolean down) {
        this.steerLeft = left;
        this.steerRight = right;
        this.steerUp = up;
        this.steerDown = down;
    }

    public boolean isGuidedBy(Player player) {
        BlockPos scopePos = this.getCommanderScopePos();
        if (scopePos == null) {
            return false;
        }
        BlockEntity be = this.level().getBlockEntity(scopePos);
        if (be instanceof AimingBlockEntity aiming) {
            ServerPlayer operator = aiming.getOperator(this.level());
            java.util.List<java.util.UUID> ids = aiming.getActiveMissileUUIDs();
            return operator != null && operator.getUUID().equals(player.getUUID())
                    && (ids.isEmpty() || ids.contains(this.getUUID()));
        }
        if (be instanceof CommanderScopeBlockEntity scope) {
            ServerPlayer operator = scope.getOperator(this.level());
            java.util.List<java.util.UUID> ids = scope.getActiveMissileUUIDs();
            return operator != null && operator.getUUID().equals(player.getUUID())
                    && (ids.isEmpty() || ids.contains(this.getUUID()));
        }
        return false;
    }

    @Override
    protected boolean shouldRoll() {
        return false;
    }

    @Override
    protected boolean isNineMOneTwoZero() {
        return false;
    }

    @Override
    protected void guideMissile() {
        double maxSpeed;
        Vec3 pturPos = this.position();
        Vec3 pturVel = this.getDeltaMovement();
        double speed = pturVel.length();
        if (speed < (maxSpeed = 5.0)) {
            speed = Math.min(maxSpeed, speed + 0.24);
        }
        float yaw = this.getYRot();
        float pitch = this.getXRot();
        float turnSpeed = 1.5f;
        if (this.steerLeft) {
            yaw -= turnSpeed;
        }
        if (this.steerRight) {
            yaw += turnSpeed;
        }
        if (this.steerUp) {
            pitch -= turnSpeed;
        }
        if (this.steerDown) {
            pitch += turnSpeed;
        }
        yaw = Mth.wrapDegrees((float)yaw);
        pitch = Mth.wrapDegrees((float)pitch);
        this.setYRot(yaw);
        this.setXRot(pitch);
        float f = pitch * ((float)Math.PI / 180);
        float f1 = -yaw * ((float)Math.PI / 180);
        float f2 = Mth.cos((float)f1);
        float f3 = Mth.sin((float)f1);
        float f4 = Mth.cos((float)f);
        float f5 = Mth.sin((float)f);
        Vec3 newDir = new Vec3((double)(f3 * f4), (double)(-f5), (double)(f2 * f4));
        this.setDeltaMovement(newDir.scale(speed));
        this.steerLeft = false;
        this.steerRight = false;
        this.steerUp = false;
        this.steerDown = false;
    }
}

