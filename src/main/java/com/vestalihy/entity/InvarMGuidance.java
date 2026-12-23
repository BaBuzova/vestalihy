package com.vestalihy.entity;

import com.vestalihy.block.AimingBlock;
import com.vestalihy.block.AimingBlockEntity;
import com.vestalihy.block.CommanderScopeBlock;
import com.vestalihy.block.CommanderScopeBlockEntity;
import com.vestalihy.block.OpticsModuleBlockEntity;
import com.vestalihy.compat.SableHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;
import javax.annotation.Nullable;

/**
 * Хелпер наведения 9М119М1: ТОЧНЫЙ порт прицельной логики ПТУР 9М120 «Атака»
 * (PturEntity), у которого наведение проверено в игре:
 *  - «глаз» — оптический модуль привязанного прицела (getOpticsModulePos),
 *  - для AimingBlock — yaw/pitch прицела, записанные клиентом (OpticsRotationPacket),
 *  - Sable-сублевелы — пересчёт позиции и направления,
 *  - руление — к точке на линии визирования на 15 блоков впереди снаряда.
 * Отличие от «Атаки»: не требуем регистрации активной ракеты у прицела —
 * привязка идёт через Фотоприёмник (BlockPos в фьюзе).
 */
public final class InvarMGuidance {

    private InvarMGuidance() {}

    /** Результат разбора привязанного прицела: мировая позиция «глаза», линия визирования
     *  и источник данных (для диагностики: optics/aiming/aiming+mount/commander). */
    public record ScopeEye(Vec3 camPos, Vec3 look, String source) {}

    /**
     * Разбор привязанного прицела: определяет «глаз» (оптика/сам прицел), мировую позицию
     * и линию визирования — та же цепочка, что у PturEntity.
     *
     * @return null — прицел не распознан или блок недоступен.
     */
    @Nullable
    public static ScopeEye resolveScopeEye(Level level, BlockPos scopePos) {
        if (level == null || scopePos == null) {
            return null;
        }
        BlockState scopeState = SableHelper.isAvailable()
                ? SableHelper.getBlockStateSafely(level, scopePos)
                : level.getBlockState(scopePos);
        BlockEntity scopeBe = SableHelper.isAvailable()
                ? SableHelper.getBlockEntitySafely(level, scopePos)
                : level.getBlockEntity(scopePos);
        if (scopeState == null) {
            return null;
        }
        boolean isCommanderScope = scopeState.getBlock() instanceof CommanderScopeBlock;
        BlockPos opticsPos = null;
        if (isCommanderScope && scopeBe instanceof CommanderScopeBlockEntity commanderScope) {
            opticsPos = commanderScope.getOpticsModulePos();
        } else if (scopeState.getBlock() instanceof AimingBlock && scopeBe instanceof AimingBlockEntity) {
            opticsPos = ((AimingBlockEntity) scopeBe).getOpticsModulePos();
        } else if (scopeBe instanceof OpticsModuleBlockEntity) {
            // Фотоприёмник привязан напрямую к оптическому модулю — он и есть «глаз».
        } else {
            return null;
        }

        BlockPos eyeBlockPos = opticsPos != null ? opticsPos : scopePos;
        BlockEntity eyeBe = SableHelper.isAvailable()
                ? SableHelper.getBlockEntitySafely(level, eyeBlockPos)
                : level.getBlockEntity(eyeBlockPos);

        Vec3 camPos = Vec3.atCenterOf((Vec3i) eyeBlockPos);
        float totalYaw = 0.0f;
        float totalPitch = 0.0f;
        BlockPos cannonMountPos = null;
        String source;

        if (eyeBe instanceof OpticsModuleBlockEntity optics) {
            BlockState opticsState = SableHelper.isAvailable()
                    ? SableHelper.getBlockStateSafely(level, eyeBlockPos)
                    : level.getBlockState(eyeBlockPos);
            Direction optFacing = opticsState != null && opticsState.hasProperty(BlockStateProperties.HORIZONTAL_FACING)
                    ? opticsState.getValue(BlockStateProperties.HORIZONTAL_FACING)
                    : Direction.NORTH;
            camPos = camPos.add(optics.getOffsetX(), optics.getOffsetY(), optics.getOffsetZ());
            camPos = camPos.add(Vec3.atLowerCornerOf(optFacing.getNormal()).scale(0.5));
            totalYaw = optics.getYaw();
            totalPitch = optics.getPitch();
            if (scopeBe instanceof AimingBlockEntity aiming) {
                cannonMountPos = aiming.getCannonMountPos();
            }
            source = "optics@" + eyeBlockPos.toShortString();
        } else if (eyeBe instanceof AimingBlockEntity aiming) {
            BlockState aimingState = SableHelper.isAvailable()
                    ? SableHelper.getBlockStateSafely(level, eyeBlockPos)
                    : level.getBlockState(eyeBlockPos);
            Direction scopeFacing = aimingState != null && aimingState.hasProperty(BlockStateProperties.HORIZONTAL_FACING)
                    ? aimingState.getValue(BlockStateProperties.HORIZONTAL_FACING)
                    : Direction.NORTH;
            camPos = camPos.add(Vec3.atLowerCornerOf(scopeFacing.getNormal()).scale(0.5));
            totalYaw = aiming.getYaw();
            totalPitch = aiming.getPitch();
            cannonMountPos = aiming.getCannonMountPos();
            source = "aiming@" + eyeBlockPos.toShortString();
        } else if (eyeBe instanceof CommanderScopeBlockEntity scope) {
            BlockState commState = SableHelper.isAvailable()
                    ? SableHelper.getBlockStateSafely(level, eyeBlockPos)
                    : level.getBlockState(eyeBlockPos);
            Direction scopeFacing = commState != null && commState.hasProperty(BlockStateProperties.HORIZONTAL_FACING)
                    ? commState.getValue(BlockStateProperties.HORIZONTAL_FACING)
                    : Direction.NORTH;
            camPos = camPos.add(Vec3.atLowerCornerOf(scopeFacing.getNormal()).scale(0.5));
            totalYaw = scope.getYaw();
            totalPitch = scope.getPitch();
            source = "commander@" + eyeBlockPos.toShortString();
        } else {
            return null;
        }

        // Углы прицела пишутся клиентом через OpticsRotationPacket. Для работающей
        // пушки камера использует rotationYXZ(-resolveCannonYaw, -pitch) без +PI,
        // т.е. смотрит на calculateLookVector(yaw + 180, pitch): компенсируем.
        if (cannonMountPos != null && !isCommanderScope) {
            BlockEntity mountBe = SableHelper.isAvailable()
                    ? SableHelper.getBlockEntitySafely(level, cannonMountPos)
                    : level.getBlockEntity(cannonMountPos);
            if (mountBe != null && com.vestalihy.compat.CBCHelper.isCannonMount(mountBe)
                    && com.vestalihy.compat.CBCHelper.isRunning(mountBe)) {
                totalYaw = Mth.wrapDegrees(totalYaw + 180.0f);
            }
        }
        Vec3 localLook = calculateLookVector(totalYaw, totalPitch);
        if (isCommanderScope) {
            camPos = camPos.add(localLook.scale(0.65));
        }

        if (SableHelper.isAvailable()) {
            Object scopeSubLevel = SableHelper.getSubLevelManagingPos(level, eyeBlockPos);
            if (scopeSubLevel != null) {
                camPos = SableHelper.sublevelToWorld(scopeSubLevel, camPos);
                // Командирский прицел хранит МИРОВОЙ yaw игрока — позу применять повторно нельзя.
                if (!isCommanderScope) {
                    localLook = SableHelper.transformDirection(scopeSubLevel, localLook);
                }
            }
        }
        return new ScopeEye(camPos, localLook, source);
    }

    /**
     * Захват наведения: прицел ведёт ВСЕ выпущенные им ракеты, пока они живы.
     * UID добавляются в список и сохраняются в NBT прицела.
     */
    public static void claimActiveMissile(Level level, BlockPos scopePos, java.util.UUID missileId) {
        BlockEntity be = SableHelper.isAvailable()
                ? SableHelper.getBlockEntitySafely(level, scopePos)
                : level.getBlockEntity(scopePos);
        if (be instanceof AimingBlockEntity aiming) {
            aiming.setActiveMissileUUID(missileId);
        } else if (be instanceof CommanderScopeBlockEntity scope) {
            scope.setActiveMissileUUID(missileId);
        }
    }

    /** Активная (ведомая) ракета прицела; null — прицел не ведёт никого. */
    @Nullable
    public static java.util.UUID getActiveMissile(Level level, BlockPos scopePos) {
        BlockEntity be = SableHelper.isAvailable()
                ? SableHelper.getBlockEntitySafely(level, scopePos)
                : level.getBlockEntity(scopePos);
        if (be instanceof AimingBlockEntity aiming) {
            return aiming.getActiveMissileUUID();
        }
        if (be instanceof CommanderScopeBlockEntity scope) {
            return scope.getActiveMissileUUID();
        }
        return null;
    }

    /** Ведётся ли этот снаряд прицелом (пустой список — считается ведомым до первого захвата). */
    public static boolean isActiveMissile(Level level, BlockPos scopePos, java.util.UUID missileId) {
        BlockEntity be = SableHelper.isAvailable()
                ? SableHelper.getBlockEntitySafely(level, scopePos)
                : level.getBlockEntity(scopePos);
        java.util.List<java.util.UUID> ids = null;
        if (be instanceof AimingBlockEntity aiming) {
            ids = aiming.getActiveMissileUUIDs();
        } else if (be instanceof CommanderScopeBlockEntity scope) {
            ids = scope.getActiveMissileUUIDs();
        }
        return ids == null || ids.isEmpty() || ids.contains(missileId);
    }

    /**
     * Корректировка направления полёта к линии визирования прицела — та же математика,
     * что у ПТУР 9М120 «Атака»: цель — точка на линии визирования на 15 блоков дальше
     * проекции снаряда.
     *
     * @return скорректированное направление; null — прицел недоступен.
     */
    @Nullable
    public static Vec3 steerToScopeLine(Level level, BlockPos scopePos, Vec3 projectilePos, Vec3 currentDir, double steerFactor) {
        ScopeEye eye = resolveScopeEye(level, scopePos);
        if (eye == null) {
            return null;
        }
        Vec3 camPos = eye.camPos();
        Vec3 camDir = eye.look();
        double distanceAlongLine = projectilePos.subtract(camPos).dot(camDir);
        if (distanceAlongLine <= 0.0) {
            // Снаряд позади плоскости прицела — не разворачиваем его назад.
            return null;
        }
        Vec3 targetAhead = camPos.add(camDir.scale(distanceAlongLine + 15.0));
        Vec3 desiredDir = targetAhead.subtract(projectilePos).normalize();
        if (currentDir.lengthSqr() < 1.0E-6) {
            return desiredDir;
        }
        return currentDir.normalize().scale(1.0 - steerFactor).add(desiredDir.scale(steerFactor)).normalize();
    }

    /** Вектор взгляда из yaw/pitch (та же конвенция, что в PturEntity.calculateLookVector). */
    public static Vec3 calculateLookVector(float yaw, float pitch) {
        float f = pitch * ((float) Math.PI / 180.0f);
        float f1 = -yaw * ((float) Math.PI / 180.0f);
        float f2 = Mth.cos(f1);
        float f3 = Mth.sin(f1);
        float f4 = Mth.cos(f);
        float f5 = Mth.sin(f);
        return new Vec3(f3 * f4, -f5, f2 * f4);
    }
}
