/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.Direction
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraft.sounds.SoundSource
 *  net.minecraft.util.Mth
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.phys.Vec3
 */
package com.vestalihy.entity;

import com.vestalihy.block.AimingBlockEntity;
import com.vestalihy.block.CommanderScopeBlockEntity;
import com.vestalihy.compat.SableHelper;
import com.vestalihy.entity.TowEntity;
import com.vestalihy.entity.TubusEntity;
import com.vestalihy.registry.ModEntities;
import com.vestalihy.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;

public class TubusTowEntity
extends TubusEntity {
    public TubusTowEntity(EntityType<? extends TubusTowEntity> type, Level level) {
        super(type, level);
    }

    @Override
    public boolean launch() {
        if (this.isEmpty()) {
            return false;
        }
        this.setEmpty(true);
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(), (SoundEvent)ModSounds.FIRE_PTUR.get(), SoundSource.BLOCKS, 1.5f, 1.2f);
        if (!this.level().isClientSide) {
            TowEntity ptur = new TowEntity((EntityType<? extends TowEntity>)((EntityType)ModEntities.TOW.get()), this.level());
            // Спавн в видимых мировых координатах по откалиброванным углам трубы
            // (см. комментарий в TubusEntity.launch).
            SableHelper.LaunchSpawn spawn = SableHelper.worldLaunchSpawn(this.level(), this.position(), this.getRenderYaw(), this.getCalibPitch(), 0.8, 0.3);
            ptur.moveTo(spawn.pos().x, spawn.pos().y, spawn.pos().z, spawn.yaw(), 0.0f);
            Vec3 initialVel = spawn.dir().scale(0.8);
            ptur.setDeltaMovement(initialVel);
            BlockPos scopePos = this.getCommanderScopePos();
            ptur.setCommanderScopePos(scopePos);
            if (scopePos != null) {
                BlockEntity scopeBe = SableHelper.isAvailable() 
                    ? SableHelper.getBlockEntitySafely(this.level(), scopePos) 
                    : this.level().getBlockEntity(scopePos);
                if (scopeBe instanceof AimingBlockEntity aiming) {
                    aiming.setActiveMissileUUID(ptur.getUUID());
                } else if (scopeBe instanceof CommanderScopeBlockEntity scope) {
                    scope.setActiveMissileUUID(ptur.getUUID());
                }
            }
            this.level().addFreshEntity((Entity)ptur);
        }
        return true;
    }
}

