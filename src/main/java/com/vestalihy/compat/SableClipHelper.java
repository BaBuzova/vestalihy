package com.vestalihy.compat;

import dev.ryanhcode.sable.api.sublevel.SubLevelContainer;
import dev.ryanhcode.sable.companion.math.JOMLConversion;
import dev.ryanhcode.sable.companion.math.Pose3d;
import dev.ryanhcode.sable.mixinterface.clip_overwrite.ClipContextExtension;
import dev.ryanhcode.sable.sublevel.SubLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3d;
import org.joml.Vector3dc;
import org.slf4j.Logger;

/**
 * Многорамочный клип для снарядов, живущих в мировых координатах (струя ПТУР).
 *
 * Штатный Sable-оврайт BlockGetter.clip возвращает попадания по блокам сублевела в
 * ЛОКАЛЬНЫХ координатах корабля, а при пересечении лучом границы сублевела строит
 * гибридный (from в одном фрейме, to в другом) луч — из-за этого струя уводилась
 * в сторону мирового origin. Здесь луч клипится отдельно по базовому миру и отдельно
 * по каждому саблевелу (оба конца луча полностью преобразуются в локальный фрейм),
 * попадание сублевела переводится обратно в мир, победитель — по мировой дистанции.
 *
 * Лазейка мимо Sable-оврайта: sable$setDoNotProject(true) на ClipContext
 * (интерфейс навешен миксином на сам ClipContext) -> чистый ванильный клип.
 * Вызывается только при наличии Sable (SableHelper.isAvailable()).
 *
 * Параметр trace включает подробные логи диагностики направления струи (временно).
 */
public final class SableClipHelper {
    private SableClipHelper() {}

    // ---------- Определение ДЗ (используется клипом и ракетой) ----------

    public static boolean isKontaktBlock(net.minecraft.world.level.block.state.BlockState state) {
        if (state.getBlock().getClass().getName().equals("com.dokto.create_armored_constructs.block.Kontakt1PlatformBlock")) {
            return true;
        }
        try {
            net.minecraft.resources.ResourceLocation id = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(state.getBlock());
            return id != null && id.getPath().contains("kontakt");
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static boolean isEraBlock(net.minecraft.world.level.block.state.BlockState state) {
        String cn = state.getBlock().getClass().getName();
        if (cn.equals("riftyboi.cbcmodernwarfare.content.reactive.ERABlock")
                || cn.equals("riftyboi.cbcmodernwarfare.content.reactive.ERASlabBlock")
                || cn.equals("riftyboi.cbcmodernwarfare.content.reactive.ERAStairBlock")
                || cn.equals("riftyboi.cbcmodernwarfare.content.reactive.ERAVerticalSlabBlock")) {
            return true;
        }
        try {
            net.minecraft.resources.ResourceLocation id = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(state.getBlock());
            String path = id == null ? "" : id.getPath();
            return path.contains("era_block") || path.contains("_era") || path.contains("reactive");
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** Есть ли в блоке Kontakt-1 хотя бы один активный (заряженный) слот. */
    public static boolean hasActiveKontaktSlot(net.minecraft.world.level.block.state.BlockState state) {
        try {
            java.lang.reflect.Field slotsField = state.getBlock().getClass().getField("SLOTS");
            net.minecraft.world.level.block.state.properties.BooleanProperty[] slots =
                    (net.minecraft.world.level.block.state.properties.BooleanProperty[]) slotsField.get(null);
            for (net.minecraft.world.level.block.state.properties.BooleanProperty slot : slots) {
                if (state.getValue(slot)) {
                    return true;
                }
            }
        } catch (Throwable ignored) {}
        return false;
    }

    /** Потребляет один слот Kontakt-1 (реакция ДЗ без подрыва платформы). */
    public static void consumeKontaktSlot(Level level, BlockPos pos, net.minecraft.world.level.block.state.BlockState state) {
        try {
            Class<?> handlerClass = Class.forName("com.dokto.create_armored_constructs.KontaktExplosionHandler");
            java.lang.reflect.Method consumeMethod = handlerClass.getDeclaredMethod("consumeOneSlot", Level.class, BlockPos.class, net.minecraft.world.level.block.state.BlockState.class);
            consumeMethod.setAccessible(true);
            consumeMethod.invoke(null, level, pos, state);
        } catch (Throwable ignored) {}
    }

    /** Подрывает блок ДЗ (CBCMW ERA): блок снимается, взрыв с KEEP — соседние блоки ДЗ не сносит. */
    public static void detonateEraBlock(Level level, BlockPos pos, net.minecraft.world.level.block.state.BlockState state, Vec3 fxPos) {
        try {
            level.removeBlock(pos, false);
            rbasamoyai.createbigcannons.munitions.autocannon.flak.FlakExplosion explosion =
                    new rbasamoyai.createbigcannons.munitions.autocannon.flak.FlakExplosion(level, null, null, fxPos.x, fxPos.y, fxPos.z, 2.0f, 2.0f, net.minecraft.world.level.Explosion.BlockInteraction.KEEP);
            rbasamoyai.createbigcannons.CreateBigCannons.handleCustomExplosion(level, explosion);
            net.minecraft.world.level.block.SoundType soundType = state.getSoundType();
            level.playSound(null, fxPos.x, fxPos.y, fxPos.z, soundType.getBreakSound(), net.minecraft.sounds.SoundSource.NEUTRAL, soundType.getVolume() * 0.25f, soundType.getPitch());
        } catch (Throwable ignored) {}
    }

    /** Где физически лежит блок попадания: уровень плота + локальный pos (мир — если блок мировой). */
    public record BlockRef(Level level, BlockPos localPos, BlockPos worldPos) {}

    /** Итог многорамочного клипа: мировое попадание + ссылка на реальное место блока + UUID субуровня (если попали в корабль). */
    public record ClipResult(BlockHitResult hit, BlockRef ref, @javax.annotation.Nullable java.util.UUID subLevelId) {}

    public static BlockHitResult multiFrameClip(Level level, Vec3 start, Vec3 end, boolean trace) {
        return multiFrameClipDetailed(level, start, end, trace).hit();
    }

    public static ClipResult multiFrameClipDetailed(Level level, Vec3 start, Vec3 end, boolean trace) {
        // 1. Базовый мир: ванильный клип.
        BlockHitResult best = doVanillaClip(level, start, end);
        double bestDist = best.getType() == HitResult.Type.MISS ? Double.MAX_VALUE : best.getLocation().distanceTo(start);
        BlockRef bestRef = null;
        java.util.UUID bestSubLevelId = null;
        if (trace) {
        }
        // 2. Саблевелы: селекция как в Sable-оврайте клипа — по физическим AABB
        // (Sable.HELPER.getAllIntersecting), а не по SubLevelContainer.getAllSubLevels
        // (последний не видит часть плотов, из-за чего ракета пролетала куб насквозь).
        try {
            Iterable<SubLevel> subLevels = dev.ryanhcode.sable.Sable.HELPER.getAllIntersecting(level, new dev.ryanhcode.sable.companion.math.BoundingBox3d(start, end));
            int idx = 0;
            for (SubLevel subLevel : subLevels) {
                int subIdx = idx++;
                if (subLevel == null || subLevel.isRemoved()) continue;
                Pose3d pose = subLevel.logicalPose();
                if (pose == null) continue;
                Vector3d localStart = pose.transformPositionInverse(JOMLConversion.toJOML(start));
                Vector3d localEnd = pose.transformPositionInverse(JOMLConversion.toJOML(end));
                if (trace) {
                }
                BlockHitResult subHit = doVanillaClip(subLevel.getLevel(), JOMLConversion.toMojang((Vector3dc)localStart), JOMLConversion.toMojang((Vector3dc)localEnd));
                if (subHit.getType() == HitResult.Type.MISS) {
                    if (trace) {
                    }
                    continue;
                }
                // Попадание должно лежать внутри локального сегмента (клип может вернуть hit за end).
                double segLen = localStart.distance(localEnd);
                double hitAlong = subHit.getLocation().distanceTo(JOMLConversion.toMojang((Vector3dc)localStart));
                boolean inSeg = hitAlong <= segLen + 0.01;
                if (trace) {
                }
                if (!inSeg) continue;
                Vector3d worldHitJoml = pose.transformPosition(JOMLConversion.toJOML(subHit.getLocation()));
                Vec3 worldHit = JOMLConversion.toMojang((Vector3dc)worldHitJoml);
                double dist = worldHit.distanceTo(start);
                boolean accepted = dist < bestDist;
                if (trace) {
                }
                if (!accepted) continue;
                bestDist = dist;
                Vec3 ray = end.subtract(start).normalize();
                BlockPos worldPos = BlockPos.containing(worldHit.subtract(ray.scale(0.05)));
                best = new BlockHitResult(worldHit, subHit.getDirection(), worldPos, false);
                // Реальное место блока: уровень плота + локальный pos (блоки саблевела
                // физически лежат в плоту, а не в мире на мировых координатах).
                bestRef = new BlockRef(subLevel.getLevel(), subHit.getBlockPos().immutable(), worldPos);
                bestSubLevelId = subLevel.getUniqueId();
            }
        } catch (Throwable t) {
        }
        if (trace) {
        }
        return new ClipResult(best, bestRef, bestSubLevelId);
    }

    private static String describe(BlockHitResult hit) {
        if (hit == null || hit.getType() == HitResult.Type.MISS) {
            return "MISS";
        }
        return "hit loc=" + hit.getLocation() + " pos=" + hit.getBlockPos() + " face=" + hit.getDirection();
    }

    private static String distStr(BlockHitResult hit, Vec3 from) {
        return hit.getType() == HitResult.Type.MISS ? "-1" : String.valueOf(hit.getLocation().distanceTo(from));
    }

    /** Ванильный клип данного уровня/саблевела: doNotProject отключает Sable-оврайт. */
    private static BlockHitResult doVanillaClip(Level level, Vec3 from, Vec3 to) {
        ClipContext ctx = new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, net.minecraft.world.phys.shapes.CollisionContext.empty());
        try {
            ((ClipContextExtension)ctx).sable$setDoNotProject(true);
        } catch (Throwable t) {
            // Без Sable-миксина каст невозможен — но метод и вызывается только при наличии Sable.
        }
        return level.clip(ctx);
    }
}
