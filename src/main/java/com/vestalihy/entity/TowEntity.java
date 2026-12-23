/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.world.damagesource.DamageSource
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.level.Explosion
 *  net.minecraft.world.level.Explosion$BlockInteraction
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.phys.Vec3
 *  rbasamoyai.createbigcannons.CreateBigCannons
 *  rbasamoyai.createbigcannons.munitions.autocannon.flak.FlakExplosion
 *  rbasamoyai.createbigcannons.munitions.fragment_burst.CBCProjectileBurst
 */
package com.vestalihy.entity;

import com.vestalihy.entity.PturEntity;
import com.vestalihy.registry.ModEntities;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import rbasamoyai.createbigcannons.CreateBigCannons;
import rbasamoyai.createbigcannons.munitions.autocannon.flak.FlakExplosion;
import rbasamoyai.createbigcannons.munitions.fragment_burst.CBCProjectileBurst;

public class TowEntity
extends PturEntity {
    public TowEntity(EntityType<? extends TowEntity> type, Level level) {
        super(type, level);
    }

    @Override
    protected double getMaxSpeed() {
        return 4.0;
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
    protected void detonate(Vec3 hitPos) {
        if (!this.level().isClientSide) {
            Vec3 oldDelta = this.getDeltaMovement().normalize().scale(this.getMaxSpeed());
            FlakExplosion explosion = null;
            try {
                explosion = (FlakExplosion)FlakExplosion.class.getConstructor(Level.class, Entity.class, DamageSource.class, Double.TYPE, Double.TYPE, Double.TYPE, Float.TYPE, Float.TYPE, Explosion.BlockInteraction.class).newInstance(new Object[]{this.level(), this, null, hitPos.x, hitPos.y, hitPos.z, Float.valueOf(2.5f), Float.valueOf(2.5f), Explosion.BlockInteraction.DESTROY});
            }
            catch (Exception e) {
                explosion = new FlakExplosion(this.level(), (Entity)this, null, hitPos.x, hitPos.y, hitPos.z, 2.5f, 2.5f, Explosion.BlockInteraction.DESTROY);
            }
            CreateBigCannons.handleCustomExplosion(this.level(), explosion);
            CBCProjectileBurst.spawnConeBurst((Level)this.level(), (EntityType)((EntityType)ModEntities.PTUR_JET.get()), (Vec3)hitPos, (Vec3)oldDelta, (int)30, (double)0.01);
            this.discard();
        }
    }
}

