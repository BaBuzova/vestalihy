package com.vestalihy.compat;

import com.vestalihy.entity.SableAttachedEntity;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.api.sublevel.SubLevelContainer;
import dev.ryanhcode.sable.companion.math.JOMLConversion;
import dev.ryanhcode.sable.companion.math.Pose3d;
import dev.ryanhcode.sable.companion.math.Pose3dc;
import dev.ryanhcode.sable.sublevel.ClientSubLevel;
import dev.ryanhcode.sable.sublevel.SubLevel;
import dev.ryanhcode.sable.sublevel.plot.LevelPlot;
import dev.ryanhcode.sable.sublevel.plot.PlotChunkHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.core.Vec3i;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3dc;
import java.util.UUID;

public class SableHelper {

    public static SubLevel getSubLevelById(Level level, UUID subLevelId) {
        if (!isAvailable() || level == null || subLevelId == null) return null;
        try {
            SubLevelContainer container = SubLevelContainer.getContainer(level);
            if (container != null) {
                for (SubLevel candidate : container.getAllSubLevels()) {
                    if (candidate != null && subLevelId.equals(candidate.getUniqueId())) {
                        return candidate;
                    }
                }
            }
        } catch (Throwable ignored) {}
        return null;
    }

    private static SubLevel getSubLevelForEntity(Level level, Entity entity) {
        if (!isAvailable() || level == null || entity == null) return null;
        try {
            SubLevel containing = Sable.HELPER.getContaining(entity);
            if (containing != null) return containing;
        } catch (Throwable ignored) {}
        try {
            SubLevel vehicle = Sable.HELPER.getVehicleSubLevel(entity);
            if (vehicle != null) return vehicle;
        } catch (Throwable ignored) {}
        if (entity instanceof SableAttachedEntity attached && attached.getSableSubLevelId() != null) {
            try {
                SubLevelContainer container = SubLevelContainer.getContainer(level);
                if (container != null) {
                    for (SubLevel candidate : container.getAllSubLevels()) {
                        if (candidate != null && attached.getSableSubLevelId().equals(candidate.getUniqueId())) {
                            return candidate;
                        }
                    }
                }
            } catch (Throwable ignored) {}
        }
        return null;
    }

    public static boolean isAvailable() {
        try {
            Class.forName("dev.ryanhcode.sable.Sable");
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }

    /**
     * Отвязывает энтити от трекинга Sable-сублевела (duck-интерфейс EntityMovementExtension).
     *
     * Наши ракеты (ПТУР «Атака»/TOW/Малютка/струя) всегда живут в МИРОВЫХ координатах.
     * Если ракета заспавнилась внутри конструкции, Sable берёт её в трекинг и дальше
     * рендерит/кикает её в локальном фрейме корабля — визуально ракету «разворачивает
     * на север» и она исчезает. Отвязка делает её чисто мировым энтити на обеих сторонах.
     */
    public static void detachEntityFromSubLevel(Entity entity) {
        if (!isAvailable() || entity == null) return;
        try {
            if (entity instanceof dev.ryanhcode.sable.mixinterface.entity.entity_sublevel_collision.EntityMovementExtension ext) {
                if (ext.sable$getTrackingSubLevel() != null) {
                    ext.sable$setTrackingSubLevel(null);
                }
            }
        } catch (Throwable ignored) {}
    }

    /** Результат расчёта пуска: мировая позиция спавна, мировое направление и yaw. */
    public record LaunchSpawn(Vec3 pos, Vec3 dir, float yaw) {}

    /**
     * Полный перенос точки пуска в ВИДИМЫЕ мировые координаты конструкции.
     *
     * Пусковая труба (энтити на корабле) живёт в координатах плота (~20M), а видимое
     * положение корабля — через позу сублевела (поворот+перенос). Если ракету спавнить
     * в координатах плота, клиент рендерит её через позу корабля: модель повёрнута на
     * угол корпуса, а при вылете за границы плота энтити отвязывается и «исчезает».
     * Спавн в видимых координатах делает ракету обычным мировым энтити — как пуск с земли.
     *
     * @param launcherPos позиция трубы (координаты плота)
     * @param facing локальный facing трубы
     * @param along смещение спавна вперёд по facing (локальное, вращается с кораблём)
     * @param up вертикальное смещение спавна
     */
    public static LaunchSpawn worldLaunchSpawn(Level level, Vec3 launcherPos, net.minecraft.core.Direction facing, double along, double up) {
        return worldLaunchSpawn(level, launcherPos,
                new Vec3(facing.getNormal().getX(), facing.getNormal().getY(), facing.getNormal().getZ()), along, up);
    }

    /**
     * Пуск по откалиброванным углам энтити (MC yaw/pitch), а не по неоткалиброванному
     * блочному FACING: визуально направленная труба иначе стреляет в сторону.
     */
    public static LaunchSpawn worldLaunchSpawn(Level level, Vec3 launcherPos, double yawDeg, double pitchDeg, double along, double up) {
        double yawRad = Math.toRadians(yawDeg);
        double pitchRad = Math.toRadians(pitchDeg);
        double cosPitch = Math.cos(pitchRad);
        Vec3 localDir = new Vec3(-Math.sin(yawRad) * cosPitch, -Math.sin(pitchRad), Math.cos(yawRad) * cosPitch);
        return worldLaunchSpawn(level, launcherPos, localDir, along, up);
    }

    private static LaunchSpawn worldLaunchSpawn(Level level, Vec3 launcherPos, Vec3 localDir, double along, double up) {
        Vec3 horizDir = new Vec3(localDir.x, 0.0, localDir.z);
        if (horizDir.lengthSqr() > 1.0E-6) {
            horizDir = horizDir.normalize();
        }
        Vec3 localSpawn = new Vec3(launcherPos.x + horizDir.x * along, launcherPos.y + up, launcherPos.z + horizDir.z * along);
        Vec3 dir = localDir;
        Vec3 spawn = localSpawn;
        if (isAvailable() && level != null) {
            try {
                Object subLevel = getSubLevelManagingPos(level, launcherPos);
                if (subLevel != null) {
                    spawn = sublevelToWorld(subLevel, localSpawn);
                    Vec3 d = transformDirection(subLevel, localDir);
                    if (d.lengthSqr() > 1.0E-6) {
                        dir = d.normalize();
                    }
                }
            } catch (Throwable ignored) {}
        }
        float yaw = net.minecraft.util.Mth.wrapDegrees((float) Math.toDegrees(Math.atan2(-dir.x, dir.z)));
        return new LaunchSpawn(spawn, dir, yaw);
    }

    public static Object getSubLevelManagingPos(Level level, BlockPos pos) {
        if (!isAvailable() || level == null || pos == null) return null;
        SubLevel containing = Sable.HELPER.getContaining(level, (Vec3i) pos);
        if (containing != null) return containing;
        try {
            SubLevelContainer container = SubLevelContainer.getContainer(level);
            if (container != null) {
                LevelPlot plot = container.getPlot(new ChunkPos(pos));
                if (plot != null) return plot.getSubLevel();
            }
        } catch (Throwable ignored) {}
        return null;
    }

    /** UUID саблевеля, в котором лежит позиция (null — основной мир). */
    public static java.util.UUID getSubLevelIdManagingPos(Level level, BlockPos pos) {
        Object subLevel = getSubLevelManagingPos(level, pos);
        return subLevel instanceof SubLevel sl ? sl.getUniqueId() : null;
    }

    public static Object getSubLevelManagingPos(Level level, Vec3 pos) {
        if (!isAvailable() || pos == null) return null;
        SubLevel containing = Sable.HELPER.getContaining(level,
                (Vector3dc) JOMLConversion.toJOML((Position) pos));
        if (containing != null) return containing;
        return getSubLevelManagingPos(level, BlockPos.containing((Position) pos));
    }

    public static Pose3dc getPose(SubLevel subLevel, float partialTicks) {
        if (subLevel instanceof ClientSubLevel clientSubLevel) {
            return clientSubLevel.renderPose(partialTicks);
        }
        return subLevel.logicalPose();
    }

    public static Vec3 sublevelToWorld(Object subLevelObj, Vec3 sublevelPos) {
        if (!(subLevelObj instanceof SubLevel subLevel)) return sublevelPos;
        Pose3d pose = subLevel.logicalPose();
        return pose.transformPosition(sublevelPos);
    }

    public static Vec3 sublevelToWorld(Level level, UUID subLevelId, Vec3 sublevelPos) {
        SubLevel subLevel = getSubLevelById(level, subLevelId);
        return subLevel == null ? sublevelPos : subLevel.logicalPose().transformPosition(sublevelPos);
    }

    public static Vec3 sublevelToWorld(Object subLevelObj, Vec3 sublevelPos, float partialTicks) {
        if (!(subLevelObj instanceof SubLevel subLevel)) return sublevelPos;
        Pose3dc pose = getPose(subLevel, partialTicks);
        return pose.transformPosition(sublevelPos);
    }

    /** Мировая точка -> локальные координаты корабля (для захвата цели ПЗРК «Верба»). */
    public static Vec3 worldToSublevel(Object subLevelObj, Vec3 worldPos) {
        if (!(subLevelObj instanceof SubLevel subLevel)) return worldPos;
        try {
            return JOMLConversion.toMojang(subLevel.logicalPose().transformPositionInverse(JOMLConversion.toJOML(worldPos)));
        } catch (Throwable ignored) {
            return worldPos;
        }
    }

    public static Vec3 getEyePosInWorld(Entity entity, float partialTicks) {
        if (isAvailable()) return Sable.HELPER.getEyePositionInterpolated(entity, partialTicks);
        return entity.getEyePosition(partialTicks);
    }

    public static Vec3 transformDirection(Object subLevelObj, Vec3 localDir) {
        if (!(subLevelObj instanceof SubLevel subLevel)) return localDir;
        return subLevel.logicalPose().transformNormal(localDir);
    }

    public static Vec3 transformDirection(Level level, UUID subLevelId, Vec3 localDir) {
        SubLevel subLevel = getSubLevelById(level, subLevelId);
        return subLevel == null ? localDir : subLevel.logicalPose().transformNormal(localDir);
    }

    public static Vec3 transformDirection(Object subLevelObj, Vec3 localDir, float partialTicks) {
        if (!(subLevelObj instanceof SubLevel subLevel)) return localDir;
        return getPose(subLevel, partialTicks).transformNormal(localDir);
    }

    public static float[] getWorldRotations(Object subLevelObj, float localYaw, float localPitch) {
        if (!(subLevelObj instanceof SubLevel)) return new float[]{localYaw, localPitch, 0.0f};
        double radYaw = Math.toRadians(localYaw + 90.0f);
        double radPitch = Math.toRadians(-localPitch);
        double lx = Math.cos(radPitch) * Math.cos(radYaw);
        double ly = Math.sin(radPitch);
        double lz = Math.cos(radPitch) * Math.sin(radYaw);
        Vec3 worldLook = transformDirection(subLevelObj, new Vec3(lx, ly, lz));
        float worldYaw = (float) Math.toDegrees(Math.atan2(worldLook.z, worldLook.x)) - 90.0f;
        float worldPitch = (float) Math.toDegrees(Math.asin(Math.max(-1.0, Math.min(1.0, -worldLook.y))));
        double upLx = Math.sin(radPitch) * Math.cos(radYaw);
        double upLy = Math.cos(radPitch);
        double upLz = Math.sin(radPitch) * Math.sin(radYaw);
        Vec3 worldUp = transformDirection(subLevelObj, new Vec3(-upLx, upLy, -upLz));
        Vec3 wl = worldLook.normalize();
        Vec3 projUp = worldUp.subtract(wl.scale(worldUp.dot(wl))).normalize();
        Vec3 refUp = new Vec3(0.0, 1.0, 0.0);
        Vec3 projRef = refUp.subtract(wl.scale(refUp.dot(wl))).normalize();
        Vec3 cross = projRef.cross(projUp);
        float worldRoll = (float) Math.toDegrees(Math.atan2(cross.dot(wl), projUp.dot(projRef)));
        return new float[]{worldYaw, worldPitch, worldRoll};
    }

    public static float[] getWorldRotations(Object subLevelObj, float localYaw, float localPitch, float partialTicks) {
        if (!(subLevelObj instanceof SubLevel)) return new float[]{localYaw, localPitch, 0.0f};
        double radYaw = Math.toRadians(localYaw + 90.0f);
        double radPitch = Math.toRadians(-localPitch);
        double lx = Math.cos(radPitch) * Math.cos(radYaw);
        double ly = Math.sin(radPitch);
        double lz = Math.cos(radPitch) * Math.sin(radYaw);
        Vec3 worldLook = transformDirection(subLevelObj, new Vec3(lx, ly, lz), partialTicks);
        float worldYaw = (float) Math.toDegrees(Math.atan2(worldLook.z, worldLook.x)) - 90.0f;
        float worldPitch = (float) Math.toDegrees(Math.asin(Math.max(-1.0, Math.min(1.0, -worldLook.y))));
        double upLx = Math.sin(radPitch) * Math.cos(radYaw);
        double upLy = Math.cos(radPitch);
        double upLz = Math.sin(radPitch) * Math.sin(radYaw);
        Vec3 worldUp = transformDirection(subLevelObj, new Vec3(-upLx, upLy, -upLz), partialTicks);
        Vec3 wl = worldLook.normalize();
        Vec3 projUp = worldUp.subtract(wl.scale(worldUp.dot(wl))).normalize();
        Vec3 refUp = new Vec3(0.0, 1.0, 0.0);
        Vec3 projRef = refUp.subtract(wl.scale(refUp.dot(wl))).normalize();
        Vec3 cross = projRef.cross(projUp);
        float worldRoll = (float) Math.toDegrees(Math.atan2(cross.dot(wl), projUp.dot(projRef)));
        return new float[]{worldYaw, worldPitch, worldRoll};
    }

    public static BlockEntity getBlockEntitySafely(Level level, BlockPos pos) {
        if (level == null || pos == null) return null;
        BlockEntity be = level.getBlockEntity(pos);
        if (be == null && isAvailable()) {
            try {
                Object manager = getSubLevelManagingPos(level, pos);
                if (manager instanceof SubLevel subLevel) {
                    if (subLevel.getPlot() != null) {
                        be = subLevel.getPlot().getEmbeddedLevelAccessor().getBlockEntity(pos);
                        if (be != null) return be;
                    }
                    Level subLevelLevel = subLevel.getLevel();
                    if (subLevelLevel != null) {
                        be = subLevelLevel.getBlockEntity(pos);
                        if (be != null) return be;
                    }
                }
                SubLevelContainer container = SubLevelContainer.getContainer(level);
                if (container != null) {
                    for (SubLevel subLevel : container.getAllSubLevels()) {
                        if (subLevel == null) continue;
                        Level subLevelLevel = subLevel.getLevel();
                        if (subLevelLevel != null && subLevelLevel.hasChunk(pos.getX() >> 4, pos.getZ() >> 4)) {
                            be = subLevelLevel.getBlockEntity(pos);
                            if (be != null) return be;
                        }
                        LevelPlot plot = subLevel.getPlot();
                        if (plot == null) continue;
                        for (PlotChunkHolder holder : plot.getLoadedChunks()) {
                            LevelChunk chunk;
                            if (holder == null || (chunk = holder.getChunk()) == null) continue;
                            if (chunk.getPos().x != pos.getX() >> 4
                                    || chunk.getPos().z != pos.getZ() >> 4) continue;
                            be = chunk.getBlockEntity(pos);
                            if (be != null) return be;
                        }
                    }
                }
            } catch (Throwable ignored) {}
        }
        return be;
    }

    /** Resolves a block entity in the explicitly selected Sable construction, falling back to general search if needed. */
    public static BlockEntity getBlockEntitySafely(Level level, UUID subLevelId, BlockPos pos) {
        if (level == null || pos == null) return null;
        if (subLevelId != null) {
            SubLevel subLevel = getSubLevelById(level, subLevelId);
            if (subLevel != null && subLevel.getPlot() != null) {
                BlockEntity be = subLevel.getPlot().getEmbeddedLevelAccessor().getBlockEntity(pos);
                if (be != null) return be;
            }
        }
        return getBlockEntitySafely(level, pos);
    }

    /** Resolves a target strictly inside the same Sable construction as contextPos. */
    public static BlockEntity getBlockEntitySafely(Level level, BlockPos contextPos, BlockPos targetPos) {
        if (level == null || targetPos == null) return null;
        if (isAvailable() && contextPos != null) {
            Object manager = getSubLevelManagingPos(level, contextPos);
            if (manager instanceof SubLevel subLevel && subLevel.getPlot() != null) {
                return subLevel.getPlot().getEmbeddedLevelAccessor().getBlockEntity(targetPos);
            }
        }
        return level.getBlockEntity(targetPos);
    }

    /** Resolves a target inside the Sable construction currently carrying contextEntity. */
    public static BlockEntity getBlockEntitySafely(Level level, Entity contextEntity, BlockPos targetPos) {
        if (level == null || targetPos == null) return null;
        if (isAvailable() && contextEntity != null) {
            try {
                SubLevel subLevel = getSubLevelForEntity(level, contextEntity);
                if (subLevel != null && subLevel.getPlot() != null) {
                    return subLevel.getPlot().getEmbeddedLevelAccessor().getBlockEntity(targetPos);
                }
            } catch (Throwable ignored) {}
        }
        return getBlockEntitySafely(level, targetPos);
    }

    public static BlockState getBlockStateSafely(Level level, BlockPos pos) {
        if (level == null || pos == null) return Blocks.AIR.defaultBlockState();
        BlockState state = level.getBlockState(pos);
        if (state.isAir() && isAvailable()) {
            try {
                SubLevelContainer container = SubLevelContainer.getContainer(level);
                if (container != null) {
                    for (SubLevel subLevel : container.getAllSubLevels()) {
                        LevelPlot plot;
                        if (subLevel == null || (plot = subLevel.getPlot()) == null) continue;
                        for (PlotChunkHolder holder : plot.getLoadedChunks()) {
                            LevelChunk chunk;
                            if (holder == null || (chunk = holder.getChunk()) == null) continue;
                            if (chunk.getPos().x != pos.getX() >> 4
                                    || chunk.getPos().z != pos.getZ() >> 4) continue;
                            return chunk.getBlockState(pos);
                        }
                    }
                }
            } catch (Throwable ignored) {}
        }
        return state;
    }

    /** Resolves a block state in the explicitly selected Sable construction, falling back to general search if needed. */
    public static BlockState getBlockStateSafely(Level level, UUID subLevelId, BlockPos pos) {
        if (level == null || pos == null) return Blocks.AIR.defaultBlockState();
        if (subLevelId != null) {
            SubLevel subLevel = getSubLevelById(level, subLevelId);
            if (subLevel != null && subLevel.getPlot() != null) {
                BlockState state = subLevel.getPlot().getEmbeddedLevelAccessor().getBlockState(pos);
                if (state != null && !state.isAir()) return state;
            }
        }
        return getBlockStateSafely(level, pos);
    }

    /** Resolves a target strictly inside the same Sable construction as contextPos. */
    public static BlockState getBlockStateSafely(Level level, BlockPos contextPos, BlockPos targetPos) {
        if (level == null || targetPos == null) return Blocks.AIR.defaultBlockState();
        if (isAvailable() && contextPos != null) {
            Object manager = getSubLevelManagingPos(level, contextPos);
            if (manager instanceof SubLevel subLevel && subLevel.getPlot() != null) {
                return subLevel.getPlot().getEmbeddedLevelAccessor().getBlockState(targetPos);
            }
        }
        return level.getBlockState(targetPos);
    }

    /** Resolves a target inside the Sable construction currently carrying contextEntity. */
    public static BlockState getBlockStateSafely(Level level, Entity contextEntity, BlockPos targetPos) {
        if (level == null || targetPos == null) return Blocks.AIR.defaultBlockState();
        if (isAvailable() && contextEntity != null) {
            try {
                SubLevel subLevel = getSubLevelForEntity(level, contextEntity);
                if (subLevel != null && subLevel.getPlot() != null) {
                    return subLevel.getPlot().getEmbeddedLevelAccessor().getBlockState(targetPos);
                }
            } catch (Throwable ignored) {}
        }
        return getBlockStateSafely(level, targetPos);
    }

    public static UUID getSubLevelId(Level level, BlockPos pos) {
        Object manager = getSubLevelManagingPos(level, pos);
        return manager instanceof SubLevel subLevel ? subLevel.getUniqueId() : null;
    }

    public static UUID getSubLevelId(Level level, Entity entity) {
        SubLevel subLevel = getSubLevelForEntity(level, entity);
        return subLevel == null ? null : subLevel.getUniqueId();
    }

    public static UUID getContainingSubLevelId(Entity entity) {
        if (!isAvailable() || entity == null) return null;
        try {
            SubLevel subLevel = Sable.HELPER.getContaining(entity);
            return subLevel != null ? subLevel.getUniqueId() : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    /** Сублевел, которому принадлежит энтити (трекинг/транспорт), либо null. */
    public static Object getContainingSubLevel(Entity entity) {
        if (!isAvailable() || entity == null) return null;
        return getSubLevelForEntity(entity.level(), entity);
    }

    /** Поиск энтити по UUID в уровнях сублевелов (Sable может держать их отдельными уровнями). */
    public static Entity findEntityByUuidInSubLevels(Level level, java.util.UUID uuid) {
        if (!isAvailable() || level == null || uuid == null) return null;
        try {
            SubLevelContainer container = SubLevelContainer.getContainer(level);
            if (container == null) return null;
            for (SubLevel subLevel : container.getAllSubLevels()) {
                if (subLevel == null) continue;
                Level subLevelLevel = subLevel.getLevel();
                if (!(subLevelLevel instanceof net.minecraft.server.level.ServerLevel serverLevel)) continue;
                for (Entity e : serverLevel.getAllEntities()) {
                    if (e.isAlive() && e.getUUID().equals(uuid)) return e;
                }
            }
        } catch (Throwable ignored) {}
        return null;
    }

    public static boolean belongsToSameSubLevel(Level level, BlockPos first, BlockPos second) {
        UUID firstId = getSubLevelId(level, first);
        UUID secondId = getSubLevelId(level, second);
        return firstId == null ? secondId == null : firstId.equals(secondId);
    }

    public static boolean isSeatedOnSable(Entity entity) {
        if (!isAvailable() || entity == null) return false;
        try {
            return Sable.HELPER.getVehicleSubLevel(entity) != null;
        } catch (Throwable t) {
            return false;
        }
    }

    public static com.vestalihy.block.OpticsModuleBlockEntity findNearestOpticsModule(Level level, BlockPos contextPos, double maxWorldDistance) {
        if (level == null || contextPos == null) return null;
        Object contextSubLevel = getSubLevelManagingPos(level, contextPos);
        Vec3 contextWorldPos = sublevelToWorld(contextSubLevel != null ? contextSubLevel : level, Vec3.atCenterOf(contextPos));

        final com.vestalihy.block.OpticsModuleBlockEntity[] nearest = new com.vestalihy.block.OpticsModuleBlockEntity[1];
        final double[] minDistanceSqr = new double[]{maxWorldDistance * maxWorldDistance};

        java.util.function.Consumer<BlockEntity> checker = be -> {
            if (be instanceof com.vestalihy.block.OpticsModuleBlockEntity optics) {
                Object opticsSubLevel = getSubLevelManagingPos(level, optics.getBlockPos());
                Vec3 opticsWorldPos = sublevelToWorld(opticsSubLevel != null ? opticsSubLevel : level, Vec3.atCenterOf(optics.getBlockPos()));
                double distSqr = contextWorldPos.distanceToSqr(opticsWorldPos);
                if (distSqr <= minDistanceSqr[0]) {
                    nearest[0] = optics;
                    minDistanceSqr[0] = distSqr;
                }
            }
        };

        if (isAvailable()) {
            try {
                SubLevelContainer container = SubLevelContainer.getContainer(level);
                if (container != null) {
                    for (SubLevel subLevel : container.getAllSubLevels()) {
                        LevelPlot plot;
                        if (subLevel == null || (plot = subLevel.getPlot()) == null) continue;
                        for (PlotChunkHolder holder : plot.getLoadedChunks()) {
                            LevelChunk chunk;
                            if (holder == null || (chunk = holder.getChunk()) == null) continue;
                            for (BlockEntity be : chunk.getBlockEntities().values()) {
                                checker.accept(be);
                            }
                        }
                    }
                }
            } catch (Throwable ignored) {}
        }

        int chunkRadius = (int) Math.ceil(maxWorldDistance / 16.0) + 1;
        int centerChunkX = contextPos.getX() >> 4;
        int centerChunkZ = contextPos.getZ() >> 4;
        for (int cx = centerChunkX - chunkRadius; cx <= centerChunkX + chunkRadius; cx++) {
            for (int cz = centerChunkZ - chunkRadius; cz <= centerChunkZ + chunkRadius; cz++) {
                if (level.hasChunk(cx, cz)) {
                    LevelChunk chunk = level.getChunk(cx, cz);
                    for (BlockEntity be : chunk.getBlockEntities().values()) {
                        checker.accept(be);
                    }
                }
            }
        }

        return nearest[0];
    }

    public static BlockEntity findNearestCommanderScope(Level level, BlockPos contextPos, double maxWorldDistance) {
        if (level == null || contextPos == null) return null;
        Object contextSubLevel = getSubLevelManagingPos(level, contextPos);
        Vec3 contextWorldPos = sublevelToWorld(contextSubLevel != null ? contextSubLevel : level, Vec3.atCenterOf(contextPos));

        final BlockEntity[] nearest = new BlockEntity[1];
        final double[] minDistanceSqr = new double[]{maxWorldDistance * maxWorldDistance};

        java.util.function.Consumer<BlockEntity> checker = be -> {
            if (be instanceof com.vestalihy.block.CommanderScopeBlockEntity || be instanceof com.vestalihy.block.AimingBlockEntity) {
                Object scopeSubLevel = getSubLevelManagingPos(level, be.getBlockPos());
                Vec3 scopeWorldPos = sublevelToWorld(scopeSubLevel != null ? scopeSubLevel : level, Vec3.atCenterOf(be.getBlockPos()));
                double distSqr = contextWorldPos.distanceToSqr(scopeWorldPos);
                if (distSqr <= minDistanceSqr[0]) {
                    nearest[0] = be;
                    minDistanceSqr[0] = distSqr;
                }
            }
        };

        if (isAvailable()) {
            try {
                SubLevelContainer container = SubLevelContainer.getContainer(level);
                if (container != null) {
                    for (SubLevel subLevel : container.getAllSubLevels()) {
                        LevelPlot plot;
                        if (subLevel == null || (plot = subLevel.getPlot()) == null) continue;
                        for (PlotChunkHolder holder : plot.getLoadedChunks()) {
                            LevelChunk chunk;
                            if (holder == null || (chunk = holder.getChunk()) == null) continue;
                            for (BlockEntity be : chunk.getBlockEntities().values()) {
                                checker.accept(be);
                            }
                        }
                    }
                }
            } catch (Throwable ignored) {}
        }

        int chunkRadius = (int) Math.ceil(maxWorldDistance / 16.0) + 1;
        int centerChunkX = contextPos.getX() >> 4;
        int centerChunkZ = contextPos.getZ() >> 4;
        for (int cx = centerChunkX - chunkRadius; cx <= centerChunkX + chunkRadius; cx++) {
            for (int cz = centerChunkZ - chunkRadius; cz <= centerChunkZ + chunkRadius; cz++) {
                if (level.hasChunk(cx, cz)) {
                    LevelChunk chunk = level.getChunk(cx, cz);
                    for (BlockEntity be : chunk.getBlockEntities().values()) {
                        checker.accept(be);
                    }
                }
            }
        }

        return nearest[0];
    }
}
