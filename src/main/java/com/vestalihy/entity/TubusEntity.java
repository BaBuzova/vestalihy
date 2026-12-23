/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.simibubi.create.content.equipment.wrench.WrenchItem
 *  javax.annotation.Nullable
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.Direction
 *  net.minecraft.core.component.DataComponents
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.network.chat.Component
 *  net.minecraft.network.syncher.EntityDataAccessor
 *  net.minecraft.network.syncher.EntityDataSerializer
 *  net.minecraft.network.syncher.EntityDataSerializers
 *  net.minecraft.network.syncher.SynchedEntityData
 *  net.minecraft.network.syncher.SynchedEntityData$Builder
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraft.sounds.SoundSource
 *  net.minecraft.util.Mth
 *  net.minecraft.world.InteractionHand
 *  net.minecraft.world.InteractionResult
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EntityDimensions
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.Pose
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.item.component.CustomData
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.block.state.BlockState
 *  net.minecraft.world.phys.Vec3
 */
package com.vestalihy.entity;

import com.simibubi.create.content.equipment.wrench.WrenchItem;
import com.vestalihy.block.AimingBlock;
import com.vestalihy.block.AimingBlockEntity;
import com.vestalihy.block.CommanderScopeBlock;
import com.vestalihy.block.CommanderScopeBlockEntity;
import com.vestalihy.compat.SableHelper;
import com.vestalihy.entity.PturEntity;
import com.vestalihy.item.OpticsConnectorItem;
import com.vestalihy.registry.ModEntities;
import com.vestalihy.registry.ModSounds;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class TubusEntity
extends SableAttachedEntity
implements CalibratableEntity {
    private static final EntityDimensions TUBUS_DIMS = EntityDimensions.scalable((float)0.55f, (float)0.55f);
    private static final EntityDataAccessor<Boolean> IS_EMPTY = SynchedEntityData.defineId(TubusEntity.class, (EntityDataSerializer)EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Direction> FACING = SynchedEntityData.defineId(TubusEntity.class, (EntityDataSerializer)EntityDataSerializers.DIRECTION);
    /** Калибровка позиции/поворота: NaN у yaw означает «не калиброван» (рендер по FACING). */
    private static final EntityDataAccessor<Float> CALIB_YAW = SynchedEntityData.defineId(TubusEntity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> CALIB_PITCH = SynchedEntityData.defineId(TubusEntity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> CALIB_ROLL = SynchedEntityData.defineId(TubusEntity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    @Nullable
    private BlockPos commanderScopePos = null;

    public TubusEntity(EntityType<? extends TubusEntity> type, Level level) {
        super(type, level);
    }

    @Override
    public void tick() {
        super.tick();
    }

    public boolean isEmpty() {
        return (Boolean)this.entityData.get(IS_EMPTY);
    }

    public void setEmpty(boolean empty) {
        this.entityData.set(IS_EMPTY, empty);
    }

    public Direction getFacing() {
        return (Direction)this.entityData.get(FACING);
    }

    public void setFacing(Direction facing) {
        this.entityData.set(FACING, facing);
        // При установке из предмета/sхемы — yaw калибровки ещё не задан пользователем.
        if (Float.isNaN((Float)this.entityData.get(CALIB_YAW))) {
            this.entityData.set(CALIB_YAW, facing.toYRot());
        }
    }

    /** Yaw для рендера: калиброванный, иначе — из FACING (старое поведение). */
    public float getRenderYaw() {
        float calib = (Float)this.entityData.get(CALIB_YAW);
        if (Float.isNaN(calib)) {
            return this.getFacing().toYRot();
        }
        return calib;
    }

    public float getCalibPitch() {
        return (Float)this.entityData.get(CALIB_PITCH);
    }

    public float getCalibRoll() {
        return (Float)this.entityData.get(CALIB_ROLL);
    }

    /**
     * Серверная калибровка поворота: ставит РЕАЛЬНЫЕ углы энтити (setRot — yRot/xRot
     * синхронизируются сервером, хитбокс/взаимодействие идут по энтити) + синхедату
     * для рендера (yaw/pitch/roll в одном фрейме с FACING).
     */
    public void applyCalibration(float yaw, float pitch, float roll) {
        float wy = Mth.wrapDegrees(yaw);
        float wp = Mth.clamp(Mth.wrapDegrees(pitch), -180.0f, 180.0f);
        float wr = Mth.wrapDegrees(roll);
        this.entityData.set(CALIB_YAW, wy);
        this.entityData.set(CALIB_PITCH, wp);
        this.entityData.set(CALIB_ROLL, wr);
        this.setRot(wy, wp);
    }

    @Nullable
    public BlockPos getCommanderScopePos() {
        return this.commanderScopePos;
    }

    public void setCommanderScopePos(@Nullable BlockPos pos) {
        this.commanderScopePos = pos;
    }

    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(IS_EMPTY, false);
        builder.define(FACING, Direction.NORTH);
        builder.define(CALIB_YAW, Float.NaN);
        builder.define(CALIB_PITCH, 0.0f);
        builder.define(CALIB_ROLL, 0.0f);
    }

    protected void readAdditionalSaveData(CompoundTag tag) {
        this.setEmpty(tag.getBoolean("IsEmpty"));
        if (tag.contains("Facing")) {
            this.setFacing(Direction.byName((String)tag.getString("Facing")));
        }
        if (tag.contains("CalibYaw")) {
            this.entityData.set(CALIB_YAW, tag.getFloat("CalibYaw"));
            this.entityData.set(CALIB_PITCH, tag.getFloat("CalibPitch"));
            this.entityData.set(CALIB_ROLL, tag.getFloat("CalibRoll"));
        }
        if (tag.contains("scope_rel_x")) {
            BlockPos entityPos = this.blockPosition();
            this.commanderScopePos = new BlockPos(entityPos.getX() + tag.getInt("scope_rel_x"), entityPos.getY() + tag.getInt("scope_rel_y"), entityPos.getZ() + tag.getInt("scope_rel_z"));
        } else {
            this.commanderScopePos = tag.contains("scope_x") ? new BlockPos(tag.getInt("scope_x"), tag.getInt("scope_y"), tag.getInt("scope_z")) : null;
        }
    }

    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putBoolean("IsEmpty", this.isEmpty());
        tag.putString("Facing", this.getFacing().getName());
        float calibYaw = (Float)this.entityData.get(CALIB_YAW);
        if (!Float.isNaN(calibYaw)) {
            tag.putFloat("CalibYaw", calibYaw);
            tag.putFloat("CalibPitch", (Float)this.entityData.get(CALIB_PITCH));
            tag.putFloat("CalibRoll", (Float)this.entityData.get(CALIB_ROLL));
        }
        if (this.commanderScopePos != null) {
            BlockPos entityPos = this.blockPosition();
            tag.putInt("scope_rel_x", this.commanderScopePos.getX() - entityPos.getX());
            tag.putInt("scope_rel_y", this.commanderScopePos.getY() - entityPos.getY());
            tag.putInt("scope_rel_z", this.commanderScopePos.getZ() - entityPos.getZ());
        }
    }

    public EntityDimensions getDimensions(Pose pose) {
        return TUBUS_DIMS;
    }

    private static boolean isCreateWrench(ItemStack stack) {
        return !stack.isEmpty() && stack.getItem() instanceof WrenchItem;
    }

    public boolean isPickable() {
        return this.isAlive();
    }

    public InteractionResult interact(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (TubusEntity.isCreateWrench(stack)) {
            if (!this.level().isClientSide) {
                this.discard();
            }
            return InteractionResult.sidedSuccess((boolean)this.level().isClientSide);
        }
        if (stack.getItem() instanceof OpticsConnectorItem) {
            CompoundTag tag;
            // Двусторонняя привязка: запоминаем эту пусковую в коннекторе, чтобы её
            // можно было привязать к прицелу, кликнутому ПОСЛЕ неё.
            OpticsConnectorItem.rememberLauncher(stack, this.getUUID());
            CustomData customData = (CustomData)stack.get(DataComponents.CUSTOM_DATA);
            if (customData != null && (tag = customData.copyTag()).contains("commander_scope_x")) {
                BlockState scopeState;
                BlockPos scopePos = new BlockPos(tag.getInt("commander_scope_x"), tag.getInt("commander_scope_y"), tag.getInt("commander_scope_z"));
                BlockState blockState = scopeState = SableHelper.isAvailable() ? SableHelper.getBlockStateSafely(this.level(), scopePos) : this.level().getBlockState(scopePos);
                if (scopeState.getBlock() instanceof CommanderScopeBlock || scopeState.getBlock() instanceof AimingBlock) {
                    if (!this.level().isClientSide) {
                        this.setCommanderScopePos(scopePos);
                        String name = scopeState.getBlock() instanceof CommanderScopeBlock ? "\u043a\u043e\u043c\u0430\u043d\u0434\u0438\u0440\u0441\u043a\u043e\u043c\u0443 \u043f\u0440\u0438\u0446\u0435\u043b\u0443" : "\u043f\u0440\u0438\u0446\u0435\u043b\u0443";
                        player.displayClientMessage((Component)Component.literal((String)("\u00a7a\u0422\u041f\u041a \u043f\u0440\u0438\u0432\u044f\u0437\u0430\u043d \u043a " + name + "!")), true);
                    }
                    return InteractionResult.sidedSuccess((boolean)this.level().isClientSide);
                }
                if (!this.level().isClientSide) {
                    player.displayClientMessage((Component)Component.literal((String)"\u00a7c\u041f\u0440\u0438\u0446\u0435\u043b \u043d\u0435 \u043d\u0430\u0439\u0434\u0435\u043d \u043d\u0430 \u043f\u0440\u0438\u0432\u044f\u0437\u0430\u043d\u043d\u043e\u0439 \u043f\u043e\u0437\u0438\u0446\u0438\u0438!"), true);
                }
                return InteractionResult.FAIL;
            }
            if (!this.level().isClientSide) {
                player.displayClientMessage((Component)Component.literal((String)"§eТПК запомнен — теперь ПКМ по прицелу, чтобы привязать его"), true);
            }
            return InteractionResult.FAIL;
        }
        return InteractionResult.PASS;
    }

    public boolean launch() {
        if (this.isEmpty()) {
            return false;
        }
        this.setEmpty(true);
        this.level().playSound(null, this.getX(), this.getY(), this.getZ(), (SoundEvent)ModSounds.FIRE_PTUR.get(), SoundSource.BLOCKS, 1.5f, 1.2f);
        if (!this.level().isClientSide) {
            PturEntity ptur = new PturEntity((EntityType<? extends PturEntity>)((EntityType)ModEntities.PTUR.get()), this.level());
            // ТПК на Sable-корабле живёт в координатах плота: спавним ракету сразу в
            // видимых мировых координатах (позиция+направление+yaw через позу сублевела),
            // иначе клиент рендерит её через позу корабля (модель вбок) и теряет за плотом.
            // Направление берём из калибровки (как рендерится труба), а не из FACING.
            SableHelper.LaunchSpawn spawn = SableHelper.worldLaunchSpawn(this.level(), this.position(), this.getRenderYaw(), this.getCalibPitch(), 0.8, 0.3);
            ptur.moveTo(spawn.pos().x, spawn.pos().y, spawn.pos().z, spawn.yaw(), 0.0f);
            Vec3 initialVel = spawn.dir().scale(0.8);
            ptur.setDeltaMovement(initialVel);
            ptur.setCommanderScopePos(this.commanderScopePos);
            if (this.commanderScopePos != null) {
                BlockEntity scopeBe = SableHelper.isAvailable() 
                    ? SableHelper.getBlockEntitySafely(this.level(), this.commanderScopePos) 
                    : this.level().getBlockEntity(this.commanderScopePos);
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

