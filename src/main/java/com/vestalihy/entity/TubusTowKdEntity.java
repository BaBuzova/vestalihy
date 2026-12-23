/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraft.sounds.SoundSource
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.level.Level
 */
package com.vestalihy.entity;

import com.vestalihy.config.VestalihyConfig;
import com.vestalihy.entity.TubusTowEntity;
import com.vestalihy.registry.ModSounds;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public class TubusTowKdEntity
extends TubusTowEntity {
    private int reloadTimer = 0;

    public TubusTowKdEntity(EntityType<? extends TubusTowKdEntity> type, Level level) {
        super((EntityType<? extends TubusTowEntity>)type, level);
    }

    public void tick() {
        super.tick();
        if (!this.level().isClientSide) {
            if (this.isEmpty()) {
                ++this.reloadTimer;
                int cooldownTicks = (Integer)VestalihyConfig.TUBUS_TOW_KD_COOLDOWN_SECONDS.get() * 20;
                if (this.reloadTimer >= cooldownTicks) {
                    this.setEmpty(false);
                    this.reloadTimer = 0;
                    this.level().playSound(null, this.getX(), this.getY(), this.getZ(), (SoundEvent)ModSounds.ATGM_RELOAD.get(), SoundSource.BLOCKS, 1.0f, 1.0f);
                }
            } else {
                this.reloadTimer = 0;
            }
        }
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.reloadTimer = tag.getInt("ReloadTimer");
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("ReloadTimer", this.reloadTimer);
    }
}

