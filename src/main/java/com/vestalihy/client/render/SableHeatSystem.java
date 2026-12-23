package com.vestalihy.client.render;

import dev.ryanhcode.sable.api.sublevel.SubLevelContainer;
import dev.ryanhcode.sable.companion.math.Pose3dc;
import dev.ryanhcode.sable.sublevel.ClientSubLevel;
import dev.ryanhcode.sable.sublevel.SubLevel;
import dev.ryanhcode.sable.sublevel.plot.PlotChunkHolder;
import dev.ryanhcode.sable.sublevel.render.vanilla.VanillaChunkedSubLevelRenderData;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import org.joml.Matrix4f;
import org.joml.Quaterniondc;
import org.joml.Quaternionf;
import org.joml.Vector3d;
import org.joml.Vector3dc;
import org.joml.Vector3f;
import org.slf4j.Logger;

/**
 * Тепло двигателей Sable для тепловизора. Двигатели (кинетика Create: TFMG,
 * propulsion, simulated — всё, что крутится и похоже на двигатель) греются
 * с инерцией при работе и остывают после остановки. Симуляции диффузии нет:
 * рендер получает до 4 точек двигателей униформами (координаты рендер-пространства
 * саблевела + уровень 0..1) и рисует плавное per-pixel затухание от них —
 * «двигатель белый горячий, корма тёплая, нос холодный».
 */
@EventBusSubscriber(modid = "vestalihy", value = Dist.CLIENT)
public final class SableHeatSystem {
    /** Все горячие двигатели всех отрисованных танков — без конкурса за слоты
     *  (точки дальше 100 блоков от камеры отсекаются: радиус градиента всего 8). */
    public static final int MAX_ENGINES = 96;
    /** Нагрев ~10 с (0.015/тик: 95% за 200 тиков), остывание ~20 с (95% за 400 тиков). */
    private static final float WARM_RATE = 0.015F;
    private static final float COOL_RATE = 0.0075F;
    /** Сколько тиков держать двигатель, чей BE кратковременно пропал из чанка
     *  (мигающая станция): 40 тиков = 2 секунды. */
    private static final int ENGINE_GRACE_TICKS = 40;
    private static final Map<SubLevel, Map<BlockPos, EngineState>> ENGINES = new IdentityHashMap<>();
    private static final float[] BOUND = new float[MAX_ENGINES * 4];
    private static float boundCount;
    private static String lastScanLog = "";
    private static String lastBindLog = "";
    /** dataOrigin рендер-данных (Vector3d origin) — та же точка отсчёта, из которой
     *  Sable строит CHUNK_OFFSET секций; читается рефлексией (геттера нет). */
    private static final java.lang.reflect.Field VANILLA_ORIGIN = findField(
            dev.ryanhcode.sable.sublevel.render.vanilla.VanillaChunkedSubLevelRenderData.class, "origin");

    private static java.lang.reflect.Field findField(Class<?> cls, String name) {
        if (cls == null) return null;
        try {
            java.lang.reflect.Field field = cls.getDeclaredField(name);
            field.setAccessible(true);
            return field;
        } catch (Throwable t) {
            return null;
        }
    }

    private static final class EngineState {
        final BlockPos pos;
        String id = "?";
        float speed;
        boolean running;
        float level;
        /** Сколько тиков подряд BE не находился в скане (грейс до удаления). */
        int missingTicks;

        EngineState(BlockPos pos) {
            this.pos = pos.immutable();
        }
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        Level level = mc.level;
        if (level == null) {
            if (!ENGINES.isEmpty()) {
                ENGINES.clear();
                boundCount = 0;
            }
            return;
        }
        // Тепловая инерция: тянем уровень к цели каждый тик, скан — раз в секунду.
        for (Map<BlockPos, EngineState> engines : ENGINES.values())
            for (EngineState e : engines.values())
                e.level += ((e.running ? 1.0F : 0.0F) - e.level) * (e.running ? WARM_RATE : COOL_RATE);
        if (level.getGameTime() % 20 != 0) return;
        SubLevelContainer container = SubLevelContainer.getContainer(level);
        if (container == null) return;
        Set<SubLevel> seenSubLevels = Collections.newSetFromMap(new IdentityHashMap<>());
        StringBuilder scan = new StringBuilder("scan:");
        for (SubLevel subLevel : container.getAllSubLevels()) {
            if (!(subLevel instanceof ClientSubLevel clientSubLevel)) continue;
            if (clientSubLevel.getLevel() == null || clientSubLevel.getPlot() == null) continue;
            seenSubLevels.add(subLevel);
            Map<BlockPos, EngineState> engines = ENGINES.computeIfAbsent(subLevel, k -> new HashMap<>());
            Set<BlockPos> seenPos = new HashSet<>();
            int blockEntities = 0;
            int chunksScanned = 0;
            for (PlotChunkHolder holder : clientSubLevel.getPlot().getLoadedChunks()) {
                LevelChunk chunk = holder.getChunk();
                if (chunk == null) continue;
                chunksScanned++;
                for (Map.Entry<BlockPos, BlockEntity> entry : chunk.getBlockEntities().entrySet()) {
                    blockEntities++;
                    BlockEntity be = entry.getValue();
                    if (!isEngineBlock(be)) continue;
                    float speed = kineticSpeed(be);
                    BlockPos pos = entry.getKey().immutable();
                    seenPos.add(pos);
                    EngineState state = engines.computeIfAbsent(pos, EngineState::new);
                    state.running = isRunning(be);
                    state.speed = speed;
                    state.missingTicks = 0;
                    state.id = BuiltInRegistries.BLOCK.getKey(be.getBlockState().getBlock()).toString();
                }
            }
            // Кратковременно пропавший BE (мигающий двигатель) держится пару секунд
            // с последним состоянием — сброс накопленного уровня на флапе недопустим.
            // Чанки разгружены (chunksScanned == 0) — двигатели сохраняем как есть:
            // танк рендерится и двигатель крутится, а чистить можно только когда
            // чанки реально сканировались (иначе тепло теряется навсегда).
            if (chunksScanned > 0) {
                for (EngineState e : engines.values())
                    if (!seenPos.contains(e.pos)) e.missingTicks += 20;
                engines.values().removeIf(e -> e.missingTicks > ENGINE_GRACE_TICKS);
            }
            scan.append(" [").append(Integer.toHexString(System.identityHashCode(subLevel)))
                    .append(" be=").append(blockEntities)
                    .append(" engines=").append(engines.size());
            for (EngineState e : engines.values())
                scan.append(" {").append(blockName(e)).append('@').append(e.pos.toShortString())
                        .append(" v=").append(String.format(Locale.ROOT, "%.1f", e.speed))
                        .append(" lvl=").append(String.format(Locale.ROOT, "%.2f", e.level)).append('}');
            scan.append(']');
        }
        ENGINES.keySet().retainAll(seenSubLevels);
        String summary = scan.toString();
        if (!summary.equals(lastScanLog)) {
            lastScanLog = summary;
        }
    }

    private static String blockName(EngineState e) {
        return e.id == null ? "?" : e.id;
    }

    /** Кэш рефлексивных методов по классу+имени (getSpeed/getPower и т.п.) —
     *  slim-зависимость Create не тянет ponder-классы в компиляцию. */
    private static final Map<String, java.lang.reflect.Method> REFLECT_METHODS = new HashMap<>();
    /** Сентинел «метода нет» (любой существующий метод гарантированно не equals). */
    private static final java.lang.reflect.Method NO_SPEED_METHOD;

    static {
        java.lang.reflect.Method m = null;
        try {
            m = java.lang.Object.class.getMethod("hashCode");
        } catch (ReflectiveOperationException ignored) {
        }
        NO_SPEED_METHOD = m;
    }

    private static java.lang.reflect.Method cachedMethod(Class<?> cls, String name) {
        String key = cls.getName() + "#" + name;
        java.lang.reflect.Method method = REFLECT_METHODS.get(key);
        if (method == null) {
            try {
                method = cls.getMethod(name);
            } catch (ReflectiveOperationException e) {
                method = NO_SPEED_METHOD;
            }
            REFLECT_METHODS.put(key, method);
        }
        return method;
    }

    private static boolean methodExists(java.lang.reflect.Method method) {
        return method != NO_SPEED_METHOD;
    }

    private static float invokeFloat(Object target, java.lang.reflect.Method method) {
        try {
            Object result = method.invoke(target);
            return result instanceof Number number ? number.floatValue() : 0.0F;
        } catch (Throwable t) {
            return 0.0F;
        }
    }

    private static float kineticSpeed(BlockEntity be) {
        return invokeFloat(be, cachedMethod(be.getClass(), "getSpeed"));
    }

    /**
     * Работает ли двигатель (тепло набирается только в работе):
     *  1) кинетика Create (дизели CDG, электромотор createaddition) — getSpeed();
     *  2) тягачи Create Propulsion (не кинетические) — getPower();
     *  3) остальное без признаков работы (simulated:swivel_bearing) — горячим всегда.
     */
    private static boolean isRunning(BlockEntity be) {
        java.lang.reflect.Method speed = cachedMethod(be.getClass(), "getSpeed");
        if (methodExists(speed)) {
            return Math.abs(invokeFloat(be, speed)) > 0.1F;
        }
        java.lang.reflect.Method power = cachedMethod(be.getClass(), "getPower");
        if (methodExists(power)) {
            return Math.abs(invokeFloat(be, power)) > 0.01F;
        }
        return true;
    }

    /** Кинетический блок-двигатель: tfmg по namespace/классу либо «двигательный» путь.
     *  Явно покрыты теплом: тягачи Create Propulsion (thruster), поворотный узел
     *  simulated:swivel_bearing, электромотор createaddition, дизели CDG. */
    private static boolean isEngineBlock(BlockEntity be) {
        ResourceLocation id = BuiltInRegistries.BLOCK.getKey(be.getBlockState().getBlock());
        String ns = id.getNamespace();
        String path = id.getPath();
        String cls = be.getClass().getName().toLowerCase(Locale.ROOT);
        boolean tfmg = ns.contains("tfmg") || cls.contains("tfmg");
        boolean named = ns.contains("propulsion") || ns.contains("simulated")
                || ns.equals("createaddition") || ns.equals("createdieselgenerators")
                || path.contains("engine") || path.contains("motor") || path.contains("thruster")
                || path.contains("bearing") || path.contains("propulsion")
                || path.contains("simulated") || path.contains("diesel")
                || cls.contains("propulsion") || cls.contains("simulated");
        return tfmg || named;
    }

    /** Биндит горячие двигатели ВСЕХ отрисовываемых саблевелов (до MAX_ENGINES
     *  точек). Пространство видовое — танки делят слоты без конфликтов. Для
     *  каждого саблевела реплицируем математику renderChunkedSubLevel:
     *  Position+ChunkOffset = block − dataOrigin + fogRot,
     *  fogRot = rot⁻¹(renderPos' − cam), renderPos' = posePos − rot*(rotPoint − dataOrigin),
     *  ModelViewMat = modelView * rot(поза) — uniform попадает ровно в то же
     *  пространство, что и varying VestalihyHeatPos.
     *  Кластеризация: в радиусе 3 блоков остаётся одна точка на танк (свечение
     *  соседних валов и так сливается). При переполнении приоритет у ближних
     *  к камере — они занимают больше экрана. */
    public static void bindFor(Iterable<? extends SubLevel> sublevels, Matrix4f modelView, double camX, double camY, double camZ) {
        boundCount = 0;
        // Сброс тепла по умолчанию: если бинд не случится (двигатель убрали/остыл),
        // в шейдер уйдут нули. Иначе остаётся «замороженное» пятно в видовых
        // координатах прошлого кадра, которое ездит по танку вместе с камерой.
        for (int i = 0; i < MAX_ENGINES; i++) BOUND[i * 4 + 3] = 0.0F;
        StringBuilder bind = new StringBuilder("bind:");
        List<float[]> candidates = new ArrayList<>();
        int clusteredAway = 0, culledFar = 0;
        for (SubLevel subLevel : sublevels) {
            if (!(subLevel instanceof ClientSubLevel clientSubLevel)) continue;
            Map<BlockPos, EngineState> engines = ENGINES.get(subLevel);
            if (engines == null || engines.isEmpty()) continue;
            if (!(clientSubLevel.getRenderData() instanceof VanillaChunkedSubLevelRenderData vanillaData) || VANILLA_ORIGIN == null) continue;
            Vector3dc dataOrigin;
            try {
                dataOrigin = (Vector3dc) VANILLA_ORIGIN.get(vanillaData);
            } catch (Throwable t) {
                continue;
            }
            Pose3dc pose = clientSubLevel.renderPose();
            Quaterniondc rot = pose.orientation();
            Vector3d centerOfRotation = new Vector3d(pose.rotationPoint().x() - dataOrigin.x(),
                    pose.rotationPoint().y() - dataOrigin.y(), pose.rotationPoint().z() - dataOrigin.z());
            rot.transform(centerOfRotation);
            Vector3d renderPos = new Vector3d(pose.position().x(), pose.position().y(), pose.position().z()).sub(centerOfRotation);
            Vector3d fogOffset = new Vector3d(renderPos.x() - camX, renderPos.y() - camY, renderPos.z() - camZ);
            Vector3d fogOffsetRot = rot.transformInverse(fogOffset, new Vector3d());
            Matrix4f fullModelView = new Matrix4f(modelView).rotate(new Quaternionf(rot));
            // Кластеризация внутри одного танка: точка занимает слот только если
            // в радиусе 3 блоков ещё нет точки этого же танка — свечение соседних
            // валов и так сливается в одно пятно.
            List<Vector3f> keptViews = new ArrayList<>();
            List<Float> keptLevels = new ArrayList<>();
            int hot = 0, clustered = 0, far = 0;
            for (EngineState e : engines.values()) {
                if (e.level < 0.02F) continue;
                hot++;
                Vector3f view = new Vector3f(
                        (float) (e.pos.getX() + 0.5 - dataOrigin.x() + fogOffsetRot.x()),
                        (float) (e.pos.getY() + 0.5 - dataOrigin.y() + fogOffsetRot.y()),
                        (float) (e.pos.getZ() + 0.5 - dataOrigin.z() + fogOffsetRot.z()));
                fullModelView.transformPosition(view);
                // Дальние двигатели не биндим: радиус градиента 8 блоков, а слоты —
                // общий ресурс на всю сцену.
                if (view.length() > 100.0F) {
                    far++;
                    continue;
                }
                boolean near = false;
                for (Vector3f kept : keptViews) {
                    if (kept.distance(view) < 3.0F) {
                        near = true;
                        break;
                    }
                }
                if (near) {
                    clustered++;
                    continue;
                }
                keptViews.add(view);
                keptLevels.add(e.level);
            }
            clusteredAway += clustered;
            culledFar += far;
            bind.append('[').append(Integer.toHexString(System.identityHashCode(subLevel)))
                    .append(':').append(keptViews.size()).append('/').append(hot).append(']');
            for (int i = 0; i < keptViews.size(); i++) {
                Vector3f kept = keptViews.get(i);
                candidates.add(new float[]{kept.x, kept.y, kept.z, keptLevels.get(i)});
            }
        }
        // Приоритет видимого: при переполнении первыми биндятся ближайшие к камере —
        // они занимают больше экрана; дальние теряют слоты последними.
        if (candidates.size() > MAX_ENGINES) {
            candidates.sort(Comparator.comparingDouble(c -> (double) (c[0] * c[0] + c[1] * c[1] + c[2] * c[2])));
            bind.append(" clipped ").append(MAX_ENGINES).append('/').append(candidates.size());
        }
        for (int i = 0; i < MAX_ENGINES && i < candidates.size(); i++) {
            float[] candidate = candidates.get(i);
            BOUND[i * 4] = candidate[0];
            BOUND[i * 4 + 1] = candidate[1];
            BOUND[i * 4 + 2] = candidate[2];
            BOUND[i * 4 + 3] = candidate[3];
        }
        boundCount = Math.min(candidates.size(), MAX_ENGINES);
        bind.append(" total=").append(candidates.size()).append(" bound=").append((int) boundCount)
                .append(" clustered=").append(clusteredAway).append(" far=").append(culledFar);
        logBind(bind.toString());
    }

    private static void setBound(int slot, EngineState e, double x, double y, double z) {
        BOUND[slot * 4] = (float) x;
        BOUND[slot * 4 + 1] = (float) y;
        BOUND[slot * 4 + 2] = (float) z;
        BOUND[slot * 4 + 3] = e.level;
    }

    private static String vec(Vector3dc v) {
        return "(" + fmt(v.x()) + ',' + fmt(v.y()) + ',' + fmt(v.z()) + ")";
    }

    private static String fmt(double v) {
        return String.format(Locale.ROOT, "%.1f", v);
    }

    private static void logBind(String message) {
        if (!message.equals(lastBindLog)) {
            lastBindLog = message;
        }
    }

    public static float boundCount() {
        return boundCount;
    }

    /** Заполняет out xyzw: точка двигателя в рендер-пространстве + уровень 0..1. */
    public static void copyBoundEngine(int index, float[] out) {
        System.arraycopy(BOUND, index * 4, out, 0, 4);
    }

    private SableHeatSystem() {
    }
}
