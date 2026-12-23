package com.vestalihy.client;

import com.vestalihy.block.AimingBlockEntity;
import com.vestalihy.block.ScopeType;
import com.vestalihy.compat.CBCHelper;
import com.vestalihy.compat.SableHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;

import java.util.Map;

/**
 * Отрисовка HUD-текста поверх прицела по координатам из coordinate.txt.
 * Координаты даны в пикселях текстуры 4K (3840x2160); масштабируются под экран:
 * screenX = texX * (guiWidth / texWidth), screenY = texY * (guiHeight / texHeight).
 *
 * Сосна-У (USSR): лампочка готовности, буква снаряда (К/Б/Ф/У), дальномер, «ГОТ», «ОСН».
 * НАТО/Германия/Китай: зелёная линия #2CDC6D, метка снаряда (APDSFS/HEAT/HE/ATGM), дальномер.
 */
public class ScopeHudRenderer {

    // ---------- Координаты Сосна-У (пиксели экрана FullHD: 1920x1080) ----------
    private static final int SOSNAU_READY_X1 = 806, SOSNAU_READY_Y1 = 1007, SOSNAU_READY_X2 = 852, SOSNAU_READY_Y2 = 1011;
    private static final int SOSNAU_AMMO_X1 = 901, SOSNAU_AMMO_Y1 = 956, SOSNAU_AMMO_X2 = 1021, SOSNAU_AMMO_Y2 = 985;
    private static final int SOSNAU_RANGE_X1 = 901, SOSNAU_RANGE_Y1 = 1027, SOSNAU_RANGE_X2 = 1021, SOSNAU_RANGE_Y2 = 1067;
    private static final int SOSNAU_SSUVKL_X1 = 330, SOSNAU_SSUVKL_Y1 = 967, SOSNAU_SSUVKL_X2 = 611, SOSNAU_SSUVKL_Y2 = 1034;
    private static final int SOSNAU_GOT_X1 = 382, SOSNAU_GOT_Y1 = 967, SOSNAU_GOT_X2 = 588, SOSNAU_GOT_Y2 = 1034;
    private static final int SOSNAU_AMMO_X1_T = 707, SOSNAU_AMMO_Y1_T = 967, SOSNAU_AMMO_X2_T = 880, SOSNAU_AMMO_Y2_T = 1034;
    private static final int SOSNAU_RANGE_X1_T = 1003, SOSNAU_RANGE_Y1_T = 966, SOSNAU_RANGE_X2_T = 1191, SOSNAU_RANGE_Y2_T = 1035;
    private static final int SOSNAU_OSN_X1 = 1185, SOSNAU_OSN_Y1 = 967, SOSNAU_OSN_X2 = 1535, SOSNAU_OSN_Y2 = 1033;

    // ---------- Координаты НАТО/Германия/Китай (пиксели FullHD: 1920x1080) ----------
    private static final int NATO_LINE_X1_T = 877, NATO_LINE_Y1_T = 774, NATO_LINE_X2_T = 1042, NATO_LINE_Y2_T = 775;
    private static final int NATO_LINE_X1 = 918, NATO_LINE_Y1 = 650, NATO_LINE_X2 = 1001, NATO_LINE_Y2 = 651;
    private static final int NATO_AMMO_X1 = 938, NATO_AMMO_Y1 = 635, NATO_AMMO_X2 = 981, NATO_AMMO_Y2 = 647;
    private static final int NATO_AMMO_X1_T = 887, NATO_AMMO_Y1_T = 739, NATO_AMMO_X2_T = 1027, NATO_AMMO_Y2_T = 776;
    private static final int NATO_RANGE_X1 = 942, NATO_RANGE_Y1 = 653, NATO_RANGE_X2 = 977, NATO_RANGE_Y2 = 665;
    private static final int NATO_RANGE_X1_T = 912, NATO_RANGE_Y1_T = 780, NATO_RANGE_X2_T = 1003, NATO_RANGE_Y2_T = 807;

    private static final int RED = 0xFFFF0000;
    private static final int GREEN_LINE = 0xFF2CDC6D;
    private static final int WHITE = 0xFFFFFFFF;
    private static final int BLACK = 0xFF000000;
    private static final int GREEN_LAMP = 0xFF00FF00;
    private static final int DARK_LAMP = 0xFF000000;

    private ScopeHudRenderer() {}

    public static void render(GuiGraphics graphics, ScopeType scopeType, boolean thermal, int zoomIndex,
                              CannonsState cannonsState, int rangeMeters) {
        Minecraft mc = Minecraft.getInstance();
        Font font = mc.font;
        if (font == null) return;
        int guiWidth = graphics.guiWidth();
        int guiHeight = graphics.guiHeight();
        float sx = guiWidth / 1920.0f;
        float sy = guiHeight / 1080.0f;

        if (scopeType == ScopeType.USSR) {
            renderSosnau(graphics, font, thermal, zoomIndex, cannonsState, rangeMeters, sx, sy);
        } else if (scopeType == ScopeType.COMMANDER) {
            renderSosnau(graphics, font, true, zoomIndex, cannonsState, rangeMeters, sx, sy);
        } else if (scopeType == ScopeType.NATO || scopeType == ScopeType.GERMANY || scopeType == ScopeType.CHINA) {
            renderNato(graphics, font, thermal, zoomIndex, cannonsState, rangeMeters, sx, sy);
        }
    }

    // ================= Сосна-У / Командирский =================
    private static void renderSosnau(GuiGraphics graphics, Font font, boolean thermal, int zoomIndex,
                                     CannonsState state, int rangeMeters, float sx, float sy) {
        if (thermal) {
            if (zoomIndex == 1) {
                // На 1-м зуме в тепловизоре отрисовывается ССУ ВКЛ
                drawScaledIn(graphics, font, "ССУ ВКЛ", SOSNAU_SSUVKL_X1, SOSNAU_SSUVKL_Y1, SOSNAU_SSUVKL_X2, SOSNAU_SSUVKL_Y2, sx, sy, WHITE, false);
            } else {
                // На 2-м и 3-м зумах в тепловизоре:
                if (state.ready) {
                    drawScaledIn(graphics, font, "ГОТ", SOSNAU_GOT_X1, SOSNAU_GOT_Y1, SOSNAU_GOT_X2, SOSNAU_GOT_Y2, sx, sy, WHITE, false);
                }
                if (!state.ammoLetter.isEmpty()) {
                    drawScaledLeftIn(graphics, font, state.ammoLetter, SOSNAU_AMMO_X1_T, SOSNAU_AMMO_Y1_T, SOSNAU_AMMO_X2_T, SOSNAU_AMMO_Y2_T, sx, sy, WHITE);
                }
                drawScaledIn(graphics, font, formatRange(rangeMeters), SOSNAU_RANGE_X1_T, SOSNAU_RANGE_Y1_T, SOSNAU_RANGE_X2_T, SOSNAU_RANGE_Y2_T, sx, sy, WHITE, false);
                drawScaledIn(graphics, font, "ОСН", SOSNAU_OSN_X1, SOSNAU_OSN_Y1, SOSNAU_OSN_X2, SOSNAU_OSN_Y2, sx, sy, WHITE, false);
            }
        } else {
            // Оптика:
            int lampColor = state.ready ? GREEN_LAMP : DARK_LAMP;
            drawRect(graphics, SOSNAU_READY_X1, SOSNAU_READY_Y1, SOSNAU_READY_X2, SOSNAU_READY_Y2, sx, sy, lampColor);

            // В оптической версии Сосна-У буква и дальномер КРАСНЫЕ (0xFFFF0000)
            if (!state.ammoLetter.isEmpty()) {
                drawScaledIn(graphics, font, state.ammoLetter, SOSNAU_AMMO_X1, SOSNAU_AMMO_Y1,
                        SOSNAU_AMMO_X2, SOSNAU_AMMO_Y2, sx, sy, RED, false);
            }
            drawScaledIn(graphics, font, formatRange(rangeMeters), SOSNAU_RANGE_X1, SOSNAU_RANGE_Y1, SOSNAU_RANGE_X2, SOSNAU_RANGE_Y2, sx, sy, RED, false);
        }
    }

    // ================= НАТО / Германия / Китай =================
    private static void renderNato(GuiGraphics graphics, Font font, boolean thermal, int zoomIndex,
                                   CannonsState state, int rangeMeters, float sx, float sy) {
        float hudScale = (zoomIndex >= 2) ? 1.5f : 1.0f;
        int[] lineBox = thermal ?
                scaleBounds(NATO_LINE_X1_T, NATO_LINE_Y1_T, NATO_LINE_X2_T, NATO_LINE_Y2_T, hudScale) :
                scaleBounds(NATO_LINE_X1, NATO_LINE_Y1, NATO_LINE_X2, NATO_LINE_Y2, hudScale);

        int[] ammoBox = thermal ?
                scaleBounds(NATO_AMMO_X1_T, NATO_AMMO_Y1_T, NATO_AMMO_X2_T, NATO_AMMO_Y2_T, hudScale) :
                scaleBounds(NATO_AMMO_X1, NATO_AMMO_Y1, NATO_AMMO_X2, NATO_AMMO_Y2, hudScale);

        int[] rangeBox = thermal ?
                scaleBounds(NATO_RANGE_X1_T, NATO_RANGE_Y1_T, NATO_RANGE_X2_T, NATO_RANGE_Y2_T, hudScale) :
                scaleBounds(NATO_RANGE_X1, NATO_RANGE_Y1, NATO_RANGE_X2, NATO_RANGE_Y2, hudScale);

        // Зелёная разделительная линия #2CDC6D
        drawLine(graphics, lineBox[0], lineBox[1], lineBox[2], lineBox[3], sx, sy, GREEN_LINE);

        String label = state.natoLabel;
        if (label != null && !label.isEmpty()) {
            drawScaledIn(graphics, font, label, ammoBox[0], ammoBox[1], ammoBox[2], ammoBox[3], sx, sy, GREEN_LINE, false);
        }

        // Дальномер — 4 цифры
        drawScaledIn(graphics, font, formatRange(rangeMeters), rangeBox[0], rangeBox[1], rangeBox[2], rangeBox[3], sx, sy, GREEN_LINE, false);
    }

    private static int[] scaleBounds(int x1, int y1, int x2, int y2, float scale) {
        if (scale == 1.0f) {
            return new int[]{x1, y1, x2, y2};
        }
        float cx = 960.0f;
        float cy = 540.0f;
        int sx1 = Math.round(cx + (x1 - cx) * scale);
        int sy1 = Math.round(cy + (y1 - cy) * scale);
        int sx2 = Math.round(cx + (x2 - cx) * scale);
        int sy2 = Math.round(cy + (y2 - cy) * scale);
        return new int[]{sx1, sy1, sx2, sy2};
    }

    // ================= Утилиты =================
    private static String formatRange(int meters) {
        int clamped = Math.max(0, Math.min(9999, meters));
        return String.format("%04d", clamped);
    }

    private static void drawScaledIn(GuiGraphics graphics, Font font, String text,
                                     int x1, int y1, int x2, int y2,
                                     float sx, float sy, int color, boolean outline) {
        int screenX1 = Math.round(x1 * sx);
        int screenY1 = Math.round(y1 * sy);
        int screenX2 = Math.round(x2 * sx);
        int screenY2 = Math.round(y2 * sy);
        int targetW = screenX2 - screenX1;
        int targetH = screenY2 - screenY1;
        if (targetW <= 0 || targetH <= 0) return;

        int fontW = font.width(text);
        int fontH = font.lineHeight;
        if (fontW <= 0 || fontH <= 0) return;

        float scaleX = targetW / (float) fontW;
        float scaleY = targetH / (float) fontH;
        float scale = Math.min(scaleX, scaleY);

        float drawW = fontW * scale;
        float drawH = fontH * scale;
        float offsetX = screenX1 + (targetW - drawW) / 2.0f;
        float offsetY = screenY1 + (targetH - drawH) / 2.0f;

        graphics.pose().pushPose();
        graphics.pose().translate(offsetX, offsetY, 0.0f);
        graphics.pose().scale(scale, scale, 1.0f);

        if (outline) {
            float stroke = 1.0f / Math.max(1.0f, scale);
            graphics.drawString(font, text, -stroke, 0, BLACK, false);
            graphics.drawString(font, text, stroke, 0, BLACK, false);
            graphics.drawString(font, text, 0, -stroke, BLACK, false);
            graphics.drawString(font, text, 0, stroke, BLACK, false);
        }
        graphics.drawString(font, text, 0, 0, color, false);
        graphics.pose().popPose();
    }

    private static void drawScaledLeftIn(GuiGraphics graphics, Font font, String text,
                                         int x1, int y1, int x2, int y2,
                                         float sx, float sy, int color) {
        int screenX1 = Math.round(x1 * sx);
        int screenY1 = Math.round(y1 * sy);
        int screenX2 = Math.round(x2 * sx);
        int screenY2 = Math.round(y2 * sy);
        int targetW = screenX2 - screenX1;
        int targetH = screenY2 - screenY1;
        if (targetW <= 0 || targetH <= 0) return;

        int fontW = font.width(text);
        int fontH = font.lineHeight;
        if (fontW <= 0 || fontH <= 0) return;

        float scale = targetH / (float) fontH;
        float offsetY = screenY1 + (targetH - fontH * scale) / 2.0f;

        graphics.pose().pushPose();
        graphics.pose().translate(screenX1, offsetY, 0.0f);
        graphics.pose().scale(scale, scale, 1.0f);
        graphics.drawString(font, text, 0, 0, color, false);
        graphics.pose().popPose();
    }

    private static void drawRect(GuiGraphics graphics, int x1, int y1, int x2, int y2,
                                 float sx, float sy, int color) {
        int sx1 = Math.round(x1 * sx);
        int sy1 = Math.round(y1 * sy);
        int sx2 = Math.round(x2 * sx);
        int sy2 = Math.round(y2 * sy);
        graphics.fill(sx1, sy1, sx2, sy2, color);
    }

    // Горизонтальная линия толщиной 1px.
    private static void drawLine(GuiGraphics graphics, int x1, int y1, int x2, int y2,
                                 float sx, float sy, int color) {
        int sx1 = Math.round(x1 * sx);
        int sy1 = Math.round(y1 * sy);
        int sx2 = Math.round(x2 * sx);
        int sy2 = Math.round(y2 * sy);
        int top = Math.min(sy1, sy2);
        graphics.fill(sx1, top, sx2, top + 1, color);
    }

    // ================= Состояние пушки (снаряд в казёнке) =================
    public static class CannonsState {
        public boolean ready;
        public String ammoLetter = "";
        public String natoLabel = "";
        private static int rackLogCount;

        public static CannonsState read(Level level, BlockPos cannonMountPos, BlockPos scopePos) {
            CannonsState state = new CannonsState();
            if (level == null) return state;
            try {
                // Тип из фильтра подключённого Ammo Rack (если есть и не пуст).
                String rackAmmoId = null;
                BlockEntity scopeBe = scopePos == null ? null : SableHelper.getBlockEntitySafely(level, scopePos);
                if (scopeBe instanceof AimingBlockEntity aimingBE && aimingBE.getAmmoRackPos() != null) {
                    java.util.UUID subLevelId = aimingBE.getAmmoRackSubLevelId();
                    BlockEntity rack = subLevelId != null
                            ? SableHelper.getBlockEntitySafely(level, subLevelId, aimingBE.getAmmoRackPos())
                            : SableHelper.getBlockEntitySafely(level, aimingBE.getAmmoRackPos());
                    rackAmmoId = CBCHelper.getAmmoRackFilterId(rack);
                    if (rackLogCount++ < 8) {
                        System.out.println("[RACK] scope=" + scopePos + " rack=" + aimingBE.getAmmoRackPos()
                                + " be=" + (rack != null) + " filter=" + rackAmmoId);
                    }
                }
                boolean rackHasAmmo = rackAmmoId != null && !rackAmmoId.isEmpty();

                // Нет подключённого rack или фильтр пуст — тип берём из казёнки, как раньше.
                BlockEntity be = cannonMountPos == null ? null : SableHelper.getBlockEntitySafely(level, cannonMountPos);
                boolean mountReady = be != null && CBCHelper.isCannonMount(be) && CBCHelper.isRunning(be);
                String chamberId = null;
                if (mountReady) {
                    String blockId = CBCHelper.getLoadedShellBlockId(be);
                    String mwAmmoId = CBCHelper.getLoadedMwAmmoItemId(be);
                    chamberId = (blockId != null && !blockId.isEmpty()) ? blockId : mwAmmoId;
                }
                String ammoId = rackHasAmmo ? rackAmmoId : chamberId;
                if (ammoId == null || ammoId.isEmpty()) return state;

                state.ammoLetter = classifyLetter(ammoId);
                state.natoLabel = classifyNato(ammoId);
                state.ready = mountReady
                        && (CBCHelper.isMwCannonReady(be) || CBCHelper.getLoadedPropellantBlockId(be) != null);
            } catch (Throwable ignored) {
            }
            return state;
        }

        private static String classifyLetter(String id) {
            String i = id.toLowerCase();
            // ATGM проверяется ПЕРВЫМ: в "invar_m_shell" слово "shell" содержит "he",
            // иначе классифицировалось бы как фугас (Ф).
            if (containsAny(i, "atgm", "ptur", "missile", "rocket", "invar_m")) {
                return "У";
            }
            if (i.contains("heat") || i.contains("heap") || i.contains("cumulative") || i.contains("kumul")) {
                return "К";
            }
            if (containsAny(i, "apfsds", "apds", ":ap", "armor_percing", "armor_perc", "ap_shell")) {
                return "Б";
            }
            // Картечь и шрапнель тоже относятся к фугасной категории «Ф».
            if (i.contains("he") || i.contains("high_explosive") || i.contains("fugas") || i.contains("frag")
                    || i.contains("canister") || i.contains("grapeshot") || i.contains("shrapnel")) {
                return "Ф";
            }
            if (i.contains("smoke")) {
                return "Ф";
            }
            return "Б";
        }

        private static String classifyNato(String id) {
            String i = id.toLowerCase();
            // ATGM первым — по той же причине: "shell" содержит "he" (см. classifyLetter).
            if (containsAny(i, "atgm", "ptur", "missile", "rocket", "invar_m")) {
                return "ATGM";
            }
            if (i.contains("heat") || i.contains("heap") || i.contains("cumulative") || i.contains("kumul")) {
                return "HEAT";
            }
            if (containsAny(i, "apfsds", "apds", ":ap", "armor_percing", "armor_perc", "ap_shell")) {
                return "APDSFS";
            }
            if (i.contains("canister") || i.contains("grapeshot")) {
                return "CAN";
            }
            if (i.contains("shrapnel")) {
                return "SHRAP";
            }
            if (i.contains("he") || i.contains("high_explosive") || i.contains("frag")) {
                return "HE";
            }
            if (i.contains("smoke")) {
                return "SMOKE";
            }
            return "APDSFS";
        }

        private static boolean containsAny(String s, String... keys) {
            for (String key : keys) {
                if (s.contains(key)) return true;
            }
            return false;
        }
    }

    public record TargetMeasurement(int rangeMeters, double horizontalDistance, double heightDiff, double lateralAngleDeg,
                                    @javax.annotation.Nullable BlockPos targetPos) {}

    public static int measureDistance(Level level, float partialTicks) {
        return measureTarget(level, partialTicks).rangeMeters();
    }

    /** Дальномер: замер 3D дистанции и перепада высот по взгляду мировой камеры. */
    public static TargetMeasurement measureTarget(Level level, float partialTicks) {
        Minecraft mc = Minecraft.getInstance();
        if (level == null || mc.player == null) return new TargetMeasurement(9999, 9999.0, 0.0, 0.0, null);
        try {
            Vec3 worldEye = null;
            Vec3 worldLook = null;

            if (AimingHandler.isAiming()) {
                worldEye = AimingHandler.getAbsoluteWorldCameraPosition(partialTicks);
                org.joml.Quaternionf rot = AimingHandler.getAbsoluteWorldCameraRotation(partialTicks);
                if (rot != null) {
                    org.joml.Vector3f fwd = new org.joml.Vector3f(0.0f, 0.0f, -1.0f).rotate(rot);
                    worldLook = new Vec3((double) fwd.x(), (double) fwd.y(), (double) fwd.z());
                }
            }

            if (worldEye == null) {
                Vec3 playerEye = mc.player.getEyePosition(partialTicks);
                Object subLevel = SableHelper.getSubLevelManagingPos(level, BlockPos.containing(playerEye));
                if (subLevel != null) {
                    worldEye = SableHelper.sublevelToWorld(subLevel, playerEye, partialTicks);
                } else {
                    worldEye = playerEye;
                }
            }

            if (worldLook == null) {
                worldLook = mc.player.getViewVector(partialTicks);
            }

            worldLook = worldLook.normalize();
            Vec3 rayStart = worldEye.add(worldLook.scale(0.5));
            Vec3 rayEnd = worldEye.add(worldLook.scale(10000.0));

            double minDistance = Double.MAX_VALUE;
            Vec3 bestHitPos = null;

            // 1. Проверка ванильных блоков мира
            try {
                net.minecraft.world.phys.BlockHitResult worldHit = level.clip(
                        new net.minecraft.world.level.ClipContext(
                                rayStart,
                                rayEnd,
                                net.minecraft.world.level.ClipContext.Block.COLLIDER,
                                net.minecraft.world.level.ClipContext.Fluid.NONE,
                                mc.player
                        )
                );
                if (worldHit != null && worldHit.getType() != net.minecraft.world.phys.HitResult.Type.MISS) {
                    Vec3 hitLoc = worldHit.getLocation();
                    double dist = hitLoc.distanceTo(worldEye);
                    if (dist < minDistance) {
                        minDistance = dist;
                        bestHitPos = hitLoc;
                    }
                }
            } catch (Throwable ignored) {}

            // Определяем текущий субуровень игрока/прицела
            Object currentSubLevel = null;
            if (SableHelper.isAvailable() && AimingHandler.isAiming()) {
                BlockPos scopePos = AimingHandler.getOpticsModulePos() != null ? AimingHandler.getOpticsModulePos() : AimingHandler.getAimingBlockPos();
                if (scopePos != null) {
                    currentSubLevel = SableHelper.getSubLevelManagingPos(level, scopePos);
                }
            }

            // 2. Проверка всех активных субуровней Sable (танки, корабли, постройки)
            if (SableHelper.isAvailable()) {
                try {
                    dev.ryanhcode.sable.api.sublevel.SubLevelContainer container = dev.ryanhcode.sable.api.sublevel.SubLevelContainer.getContainer(level);
                    if (container != null) {
                        for (dev.ryanhcode.sable.sublevel.SubLevel subLevel : container.getAllSubLevels()) {
                            if (subLevel == null || subLevel.isRemoved()) continue;
                            boolean isOwnVehicle = (currentSubLevel != null && currentSubLevel.equals(subLevel));

                            dev.ryanhcode.sable.companion.math.Pose3dc pose = SableHelper.getPose(subLevel, partialTicks);
                            if (pose == null) continue;

                            dev.ryanhcode.sable.companion.math.BoundingBox3dc box = subLevel.boundingBox();
                            net.minecraft.world.phys.AABB worldAabb = box != null ? box.toMojang() : null;

                            // Быстрая отсечка
                            if (worldAabb != null) {
                                java.util.Optional<Vec3> aabbHit = worldAabb.clip(rayStart, rayEnd);
                                if (aabbHit.isEmpty() && !worldAabb.contains(worldEye)) {
                                    continue;
                                }
                            }

                            Vec3 localStart = pose.transformPositionInverse(rayStart);
                            Vec3 localEnd = pose.transformPositionInverse(rayEnd);

                            dev.ryanhcode.sable.sublevel.plot.LevelPlot plot = subLevel.getPlot();
                            boolean foundBlockHit = false;
                            if (plot != null) {
                                for (dev.ryanhcode.sable.sublevel.plot.PlotChunkHolder holder : plot.getLoadedChunks()) {
                                    if (holder == null) continue;
                                    net.minecraft.world.level.chunk.LevelChunk chunk = holder.getChunk();
                                    if (chunk == null) continue;

                                    net.minecraft.world.level.chunk.LevelChunkSection[] sections = chunk.getSections();
                                    for (int sIdx = 0; sIdx < sections.length; sIdx++) {
                                        net.minecraft.world.level.chunk.LevelChunkSection section = sections[sIdx];
                                        if (section == null || section.hasOnlyAir()) continue;

                                        int sectionBottomY = chunk.getSectionYFromSectionIndex(sIdx) << 4;
                                        int chunkBlockX = chunk.getPos().getMinBlockX();
                                        int chunkBlockZ = chunk.getPos().getMinBlockZ();

                                        for (int lx = 0; lx < 16; lx++) {
                                            for (int lz = 0; lz < 16; lz++) {
                                                for (int ly = 0; ly < 16; ly++) {
                                                    net.minecraft.world.level.block.state.BlockState state = section.getBlockState(lx, ly, lz);
                                                    if (state.isAir()) continue;

                                                    BlockPos bPos = new BlockPos(chunkBlockX + lx, sectionBottomY + ly, chunkBlockZ + lz);
                                                    net.minecraft.world.phys.shapes.VoxelShape shape = state.getCollisionShape(chunk, bPos);
                                                    if (shape.isEmpty()) shape = state.getShape(chunk, bPos);
                                                    if (shape.isEmpty()) continue;

                                                    for (net.minecraft.world.phys.AABB bAabb : shape.toAabbs()) {
                                                        net.minecraft.world.phys.AABB movedAabb = bAabb.move(bPos);
                                                        java.util.Optional<Vec3> hit = movedAabb.clip(localStart, localEnd);
                                                        if (hit.isPresent()) {
                                                            Vec3 hitWorld = pose.transformPosition(hit.get());
                                                            double dist = hitWorld.distanceTo(worldEye);
                                                            if (hitWorld.subtract(worldEye).dot(worldLook) > 0.1) {
                                                                if (!isOwnVehicle || dist >= 2.5) {
                                                                    if (dist < minDistance) {
                                                                        minDistance = dist;
                                                                        bestHitPos = hitWorld;
                                                                        foundBlockHit = true;
                                                                    }
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // Запасной фоллбек по AABB субуровня
                            if (!foundBlockHit && worldAabb != null) {
                                java.util.Optional<Vec3> aabbHit = worldAabb.clip(rayStart, rayEnd);
                                if (aabbHit.isPresent()) {
                                    Vec3 hitLoc = aabbHit.get();
                                    double dist = hitLoc.distanceTo(worldEye);
                                    if (dist < minDistance && (!isOwnVehicle || dist >= 2.5)) {
                                        minDistance = dist;
                                        bestHitPos = hitLoc;
                                    }
                                }
                            }
                        }
                    }
                } catch (Throwable t) {
                }
            }

            // 3. Проверка сущностей (игроки, мобы, транспорт)
            try {
                net.minecraft.world.phys.AABB checkAabb = new net.minecraft.world.phys.AABB(worldEye, rayEnd).inflate(2.0);
                for (net.minecraft.world.entity.Entity entity : level.getEntities(mc.player, checkAabb, e -> e.isPickable() && !e.isSpectator())) {
                    java.util.Optional<Vec3> entityHit = entity.getBoundingBox().clip(rayStart, rayEnd);
                    if (entityHit.isPresent()) {
                        Vec3 hitLoc = entityHit.get();
                        double dist = hitLoc.distanceTo(worldEye);
                        if (dist > 0.5 && dist < minDistance) {
                            minDistance = dist;
                            bestHitPos = hitLoc;
                        }
                    }
                }
            } catch (Throwable ignored) {}

            if (minDistance < 9999.5 && bestHitPos != null) {
                double dx = bestHitPos.x - worldEye.x;
                double dz = bestHitPos.z - worldEye.z;
                double dy = bestHitPos.y - worldEye.y;
                double horizDist = Math.sqrt(dx * dx + dz * dz);
                int range = Math.min(9999, Math.max(0, (int) Math.round(minDistance)));

                double lookYaw = Math.toDegrees(Math.atan2(-worldLook.x, worldLook.z));
                double hitYaw = Math.toDegrees(Math.atan2(-dx, dz));
                double lateralAngleDeg = net.minecraft.util.Mth.wrapDegrees(hitYaw - lookYaw);

                return new TargetMeasurement(range, horizDist, dy, lateralAngleDeg,
                        bestHitPos == null ? null : BlockPos.containing(bestHitPos));
            }
            return new TargetMeasurement(9999, 9999.0, 0.0, 0.0, null);
        } catch (Throwable t) {
            return new TargetMeasurement(9999, 9999.0, 0.0, 0.0, null);
        }
    }
}
