/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.simibubi.create.content.equipment.wrench.WrenchItem
 *  net.minecraft.core.Direction
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraft.sounds.SoundEvents
 *  net.minecraft.sounds.SoundSource
 *  net.minecraft.util.Mth
 *  net.minecraft.world.InteractionHand
 *  net.minecraft.world.InteractionResult
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.item.Item
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.level.ItemLike
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.phys.Vec3
 */
package com.vestalihy.entity;

import com.simibubi.create.content.equipment.wrench.WrenchItem;
import com.vestalihy.block.AimingBlockEntity;
import com.vestalihy.block.CommanderScopeBlockEntity;
import com.vestalihy.compat.SableHelper;
import com.vestalihy.entity.MalytkaEntity;
import com.vestalihy.entity.TubusEntity;
import com.vestalihy.registry.ModEntities;
import com.vestalihy.registry.ModItems;
import com.vestalihy.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;

public class MalytkaLauncherEntity
extends TubusEntity {
    public MalytkaLauncherEntity(EntityType<? extends MalytkaLauncherEntity> type, Level level) {
        super(type, level);
    }

    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (stack.is((Item)ModItems.MALYTKA_ITEM.get()) && this.isEmpty()) {
            if (!this.level().isClientSide) {
                this.setEmpty(false);
                this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.ARMOR_EQUIP_IRON, SoundSource.BLOCKS, 1.0f, 1.0f);
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
            }
            return InteractionResult.sidedSuccess((boolean)this.level().isClientSide);
        }
        if (!stack.isEmpty() && stack.getItem() instanceof WrenchItem) {
            if (!this.level().isClientSide) {
                ItemStack dropStack = new ItemStack(this.isEmpty() ? (ItemLike)ModItems.LAUNCH_MALYTKA_ITEM.get() : (ItemLike)ModItems.MALYTKA_RELOD_ITEM.get());
                this.spawnAtLocation(dropStack);
                this.discard();
            }
            return InteractionResult.sidedSuccess((boolean)this.level().isClientSide);
        }
        return super.interact(player, hand);
    }

    @Override
    public boolean launch() {
        if (this.isEmpty()) {
            return false;
        }
        this.setEmpty(true);
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(), (SoundEvent)ModSounds.FIRE_PTUR.get(), SoundSource.BLOCKS, 1.5f, 1.2f);
        if (!this.level().isClientSide) {
            MalytkaEntity ptur = new MalytkaEntity((EntityType<? extends MalytkaEntity>)((EntityType)ModEntities.MALYTKA.get()), this.level());
            // Спавн в видимых мировых координатах по откалиброванным углам трубы
            // (см. комментарий в TubusEntity.launch).
            SableHelper.LaunchSpawn spawn = SableHelper.worldLaunchSpawn(this.level(), this.position(), this.getRenderYaw(), this.getCalibPitch(), 0.8, 0.2);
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

