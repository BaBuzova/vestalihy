/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.simibubi.create.content.equipment.wrench.WrenchItem
 *  net.minecraft.core.Direction
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.network.syncher.EntityDataAccessor
 *  net.minecraft.network.syncher.EntityDataSerializer
 *  net.minecraft.network.syncher.EntityDataSerializers
 *  net.minecraft.network.syncher.SynchedEntityData
 *  net.minecraft.network.syncher.SynchedEntityData$Builder
 *  net.minecraft.world.InteractionHand
 *  net.minecraft.world.InteractionResult
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EntityDimensions
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.Pose
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.level.ItemLike
 *  net.minecraft.world.level.Level
 */
package com.vestalihy.entity;

import com.simibubi.create.content.equipment.wrench.WrenchItem;
import com.vestalihy.client.AimingHandler;
import com.vestalihy.registry.ModItems;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import com.vestalihy.compat.SableHelper;
import net.minecraft.world.level.block.state.BlockState;

public class PeriscopeEntity
extends SableAttachedEntity
implements CalibratableEntity {
    private static final EntityDimensions PERISCOPE_DIMS = EntityDimensions.scalable((float)0.5f, (float)0.5f);
    /** Хитбокс смещён чуть назад от направления взгляда (модель и точка камеры не двигаются). */
    private static final double HITBOX_BACK_OFFSET = 0.15625;
    /** Сплющивание хитбокса с передней и задней грани по оси взгляда (с каждой стороны). */
    private static final double HITBOX_FLATTEN = 0.15;
    /** Дополнительный сдвиг назад: доля от ГЛУБИНЫ самого хитбокса по оси взгляда
     *  (0.65 = сдвинуть ещё на 0.65 глубины хитбокса за заднюю грань). */
    private static final double HITBOX_BACK_EXTRA_RATIO = 0.65;
    private static final EntityDataAccessor<Boolean> IS_ARC = SynchedEntityData.defineId(PeriscopeEntity.class, (EntityDataSerializer)EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Direction> FACING = SynchedEntityData.defineId(PeriscopeEntity.class, (EntityDataSerializer)EntityDataSerializers.DIRECTION);
    /** Калибровка позиции/поворота: NaN у yaw означает «не калиброван» (рендер по FACING). */
    private static final EntityDataAccessor<Float> CALIB_YAW = SynchedEntityData.defineId(PeriscopeEntity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> CALIB_PITCH = SynchedEntityData.defineId(PeriscopeEntity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> CALIB_ROLL = SynchedEntityData.defineId(PeriscopeEntity.class, (EntityDataSerializer)EntityDataSerializers.FLOAT);

    public PeriscopeEntity(EntityType<? extends PeriscopeEntity> type, Level level) {
        super(type, level);
        // Поле dimensions у простой энтити заполняется из EntityType (0.35x0.8) и
        // само не обновляется — применяем переопределённые габариты 0.5x0.5
        // (красный контур по модели перискоба), иначе хитбокс навсегда от типа.
        this.refreshDimensions();
    }

    @Override
    public void tick() {
        super.tick();
    }

    public boolean isArc() {
        return (Boolean)this.entityData.get(IS_ARC);
    }

    public void setArc(boolean arc) {
        this.entityData.set(IS_ARC, arc);
    }

    public Direction getFacing() {
        return (Direction)this.entityData.get(FACING);
    }

    public void setFacing(Direction facing) {
        this.entityData.set(FACING, facing);
        // При установке из предмета/схемы — yaw калибровки ещё не задан пользователем.
        if (Float.isNaN((Float)this.entityData.get(CALIB_YAW))) {
            this.entityData.set(CALIB_YAW, facing.toYRot());
        }
    }

    /** Yaw для рендера: калиброванный, иначе — из FACING (старое поведение). */
    @Override
    public float getRenderYaw() {
        float calib = (Float)this.entityData.get(CALIB_YAW);
        if (Float.isNaN(calib)) {
            return this.getFacing().toYRot();
        }
        return calib;
    }

    @Override
    public float getCalibPitch() {
        return (Float)this.entityData.get(CALIB_PITCH);
    }

    @Override
    public float getCalibRoll() {
        return (Float)this.entityData.get(CALIB_ROLL);
    }

    /**
     * Серверная калибровка поворота: ставит РЕАЛЬНЫЕ углы энтити (setRot — yRot/xRot
     * синхронизируются сервером: энтити перископа тоже вращается) + синхедату для рендера.
     * Позиция энтити НЕ трогается — сдвиг XYZ калибровки идёт в мировых осях отдельно.
     */
    @Override
    public void applyCalibration(float yaw, float pitch, float roll) {
        float wy = net.minecraft.util.Mth.wrapDegrees(yaw);
        float wp = net.minecraft.util.Mth.clamp(net.minecraft.util.Mth.wrapDegrees(pitch), -180.0f, 180.0f);
        float wr = net.minecraft.util.Mth.wrapDegrees(roll);
        this.entityData.set(CALIB_YAW, wy);
        this.entityData.set(CALIB_PITCH, wp);
        this.entityData.set(CALIB_ROLL, wr);
        this.setRot(wy, wp);
    }

    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(IS_ARC, true);
        builder.define(FACING, Direction.NORTH);
        builder.define(CALIB_YAW, Float.NaN);
        builder.define(CALIB_PITCH, 0.0f);
        builder.define(CALIB_ROLL, 0.0f);
    }

    protected void readAdditionalSaveData(CompoundTag tag) {
        this.setArc(tag.getBoolean("IsArc"));
        if (tag.contains("Facing")) {
            this.setFacing(Direction.byName((String)tag.getString("Facing")));
        }
        if (tag.contains("CalibYaw")) {
            this.entityData.set(CALIB_YAW, tag.getFloat("CalibYaw"));
            this.entityData.set(CALIB_PITCH, tag.getFloat("CalibPitch"));
            this.entityData.set(CALIB_ROLL, tag.getFloat("CalibRoll"));
        }
    }

    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putBoolean("IsArc", this.isArc());
        tag.putString("Facing", this.getFacing().getName());
        float calibYaw = (Float)this.entityData.get(CALIB_YAW);
        if (!Float.isNaN(calibYaw)) {
            tag.putFloat("CalibYaw", calibYaw);
            tag.putFloat("CalibPitch", (Float)this.entityData.get(CALIB_PITCH));
            tag.putFloat("CalibRoll", (Float)this.entityData.get(CALIB_ROLL));
        }
    }

    public EntityDimensions getDimensions(Pose pose) {
        return PERISCOPE_DIMS;
    }

    @Override
    protected net.minecraft.world.phys.AABB makeBoundingBox() {
        net.minecraft.world.phys.AABB box = super.makeBoundingBox();
        Direction facing = this.getFacing();
        // Сплющивание с передней и задней грани по оси взгляда.
        if (facing.getAxis() == Direction.Axis.X) {
            box = new net.minecraft.world.phys.AABB(box.minX + HITBOX_FLATTEN, box.minY, box.minZ,
                    box.maxX - HITBOX_FLATTEN, box.maxY, box.maxZ);
        } else if (facing.getAxis() == Direction.Axis.Z) {
            box = new net.minecraft.world.phys.AABB(box.minX, box.minY, box.minZ + HITBOX_FLATTEN,
                    box.maxX, box.maxY, box.maxZ - HITBOX_FLATTEN);
        }
        // Сдвиг хитбокса назад, против направления взгляда перископа:
        // фиксированный отступ + 0.65 глубины самого хитбокса по оси взгляда.
        double depth;
        if (facing.getAxis() == Direction.Axis.X) {
            depth = box.maxX - box.minX;
        } else {
            depth = box.maxZ - box.minZ;
        }
        double backOffset = HITBOX_BACK_OFFSET + HITBOX_BACK_EXTRA_RATIO * depth;
        return box.move(
                facing.getOpposite().getNormal().getX() * backOffset,
                facing.getOpposite().getNormal().getY() * backOffset,
                facing.getOpposite().getNormal().getZ() * backOffset);
    }

    public boolean isPickable() {
        return this.isAlive();
    }

    public InteractionResult interact(Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!stack.isEmpty() && stack.getItem() instanceof WrenchItem) {
            if (!this.level().isClientSide) {
                ItemStack dropStack = new ItemStack(this.isArc() ? (ItemLike)ModItems.PERISCOPE_ARC.get() : (ItemLike)ModItems.PERISCOPE_SOLO.get());
                this.spawnAtLocation(dropStack);
                this.discard();
            }
            return InteractionResult.sidedSuccess((boolean)this.level().isClientSide);
        }
        if (this.level().isClientSide) {
            AimingHandler.startAimingPeriscope(this);
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.CONSUME;
    }
}

