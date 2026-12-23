package com.vestalihy.compat;

import dev.ryanhcode.sable.api.sublevel.SubLevelContainer;
import dev.ryanhcode.sable.sublevel.SubLevel;
import dev.ryanhcode.sable.sublevel.plot.LevelPlot;
import dev.ryanhcode.sable.sublevel.plot.PlotChunkHolder;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.Vec3;

public class CBCHelper {
    private static final String CANNON_MOUNT_BE_CLASS =
            "rbasamoyai.createbigcannons.cannon_control.cannon_mount.CannonMountBlockEntity";
    private static final String COMPACT_CANNON_MOUNT_BE_CLASS =
            "com.cubester.cbc_compact_mount.content.CompactCannonMountBlockEntity";
    private static final String FIXED_CANNON_MOUNT_BE_CLASS =
            "rbasamoyai.createbigcannons.cannon_control.fixed_cannon_mount.FixedCannonMountBlockEntity";
    private static final String MW_COMPACT_CANNON_MOUNT_BE_CLASS =
            "riftyboi.cbcmodernwarfare.cannon_control.compact_mount.CompactCannonMountBlockEntity";

    private static Class<?> cannonMountClass;
    private static Class<?> compactCannonMountClass;
    private static Class<?> mwCompactCannonMountClass;
    private static Class<?> fixedCannonMountClass;
    private static Method isRunningMethod;
    private static Method getYawOffsetMethod;
    private static Method getPitchOffsetMethod;
    private static Method compactIsRunningMethod;
    private static Method compactGetPitchOffsetMethod;
    private static Method compactGetContraptionDirectionMethod;
    private static Method mwCompactIsRunningMethod;
    private static Method mwCompactGetPitchOffsetMethod;
    private static Method mwCompactGetContraptionDirectionMethod;
    private static Method fixedGetContraptionMethod;
    private static Method viewYRotMethod;
    private static Method viewXRotMethod;
    private static Method getInitialOrientationMethod;
    private static boolean initialized = false;
    private static boolean available = false;

    private static void init() {
        if (initialized) return;
        initialized = true;
        try {
            cannonMountClass = Class.forName(CANNON_MOUNT_BE_CLASS);
            isRunningMethod = cannonMountClass.getMethod("isRunning");
            getYawOffsetMethod = cannonMountClass.getMethod("getYawOffset", Float.TYPE);
            getPitchOffsetMethod = cannonMountClass.getMethod("getPitchOffset", Float.TYPE);
            available = true;
        } catch (Exception ignored) {}
        try {
            compactCannonMountClass = Class.forName(COMPACT_CANNON_MOUNT_BE_CLASS);
            compactIsRunningMethod = compactCannonMountClass.getMethod("isRunning");
            compactGetPitchOffsetMethod = compactCannonMountClass.getMethod("getPitchOffset", Float.TYPE);
            compactGetContraptionDirectionMethod = compactCannonMountClass.getMethod("getContraptionDirection");
            available = true;
        } catch (Exception ignored) {}
        try {
            fixedCannonMountClass = Class.forName(FIXED_CANNON_MOUNT_BE_CLASS);
            fixedGetContraptionMethod = fixedCannonMountClass.getMethod("getContraption");
            available = true;
        } catch (Exception ignored) {}
        try {
            // CBC:MW использует свой компактный маунт (другой package).
            mwCompactCannonMountClass = Class.forName(MW_COMPACT_CANNON_MOUNT_BE_CLASS);
            mwCompactIsRunningMethod = mwCompactCannonMountClass.getMethod("isRunning");
            mwCompactGetPitchOffsetMethod = mwCompactCannonMountClass.getMethod("getPitchOffset", Float.TYPE);
            mwCompactGetContraptionDirectionMethod = mwCompactCannonMountClass.getMethod("getContraptionDirection");
            available = true;
        } catch (Exception ignored) {}
    }

    public static boolean isAvailable() { init(); return available; }

    public static boolean isCannonMount(BlockEntity be) {
        init();
        if (be == null) return false;
        return (cannonMountClass != null && cannonMountClass.isInstance(be))
                || (compactCannonMountClass != null && compactCannonMountClass.isInstance(be))
                || (mwCompactCannonMountClass != null && mwCompactCannonMountClass.isInstance(be))
                || (fixedCannonMountClass != null && fixedCannonMountClass.isInstance(be));
    }

    public static boolean isCompactCannonMount(BlockEntity be) {
        init();
        return be != null && ((compactCannonMountClass != null && compactCannonMountClass.isInstance(be))
                || (mwCompactCannonMountClass != null && mwCompactCannonMountClass.isInstance(be)));
    }

    public static boolean isMwCannonMount(BlockEntity be) {
        init();
        return be != null && mwCompactCannonMountClass != null && mwCompactCannonMountClass.isInstance(be);
    }

    /** Класс компактного маунта, к которому относится блок (cubester или CBC:MW). */
    private static Class<?> compactClassFor(BlockEntity be) {
        init();
        if (mwCompactCannonMountClass != null && mwCompactCannonMountClass.isInstance(be)) {
            return mwCompactCannonMountClass;
        }
        return compactCannonMountClass;
    }

    public static Entity getCompactContraption(BlockEntity be) {
        init();
        Class<?> mountClass = compactClassFor(be);
        if (be == null || mountClass == null) return null;
        try {
            Method m = mountClass.getMethod("getContraption");
            return (Entity) m.invoke(be);
        } catch (Exception e) { return null; }
    }

    public static boolean isRunning(BlockEntity be) {
        init();
        if (be == null) return false;
        if (cannonMountClass != null && cannonMountClass.isInstance(be)) {
            try { return (Boolean) isRunningMethod.invoke(be); } catch (Exception e) { return false; }
        }
        if (compactCannonMountClass != null && compactCannonMountClass.isInstance(be)) {
            try { return (Boolean) compactIsRunningMethod.invoke(be); } catch (Exception e) { return false; }
        }
        if (mwCompactCannonMountClass != null && mwCompactCannonMountClass.isInstance(be)) {
            try { return (Boolean) mwCompactIsRunningMethod.invoke(be); } catch (Exception e) { return false; }
        }
        if (fixedCannonMountClass != null && fixedCannonMountClass.isInstance(be)) {
            // У FixedCannonMount нет isRunning(): mountedContraption != null и живой == работает.
            Object entity = getMountedContraptionEntity(be);
            return entity instanceof Entity entity2 && entity2.isAlive();
        }
        return false;
    }

    /**
     * Возвращает энтити PitchOrientedContraptionEntity, смонтированный на маунте.
     * Поддерживает обычный CannonMount, CompactCannonMount и FixedCannonMount.
     */
    private static Object getMountedContraptionEntity(BlockEntity mountBe) {
        init();
        if (mountBe == null) return null;
        try {
            if (fixedCannonMountClass != null && fixedCannonMountClass.isInstance(mountBe)) {
                return fixedGetContraptionMethod != null ? fixedGetContraptionMethod.invoke(mountBe) : null;
            }
            Class<?> mountClass = isCompactCannonMount(mountBe) ? compactClassFor(mountBe) : cannonMountClass;
            if (mountClass == null) return null;
            Method m = mountClass.getMethod("getContraption");
            return m.invoke(mountBe);
        } catch (Exception e) {
            return null;
        }
    }

    /** Контрапция маунта (AbstractMountedCannonContraption), если она есть. */
    public static Object getMountedCannonContraption(BlockEntity mountBe) {
        init();
        Object entity = getMountedContraptionEntity(mountBe);
        if (entity == null) return null;
        try {
            return pitchOrientedContraptionEntityClass().getMethod("getContraption").invoke(entity);
        } catch (Exception e) {
            return null;
        }
    }

    /** Ориентация ствола контрапции (initialOrientation) — источник规则 +180 как в CBC. */
    public static Direction getCannonInitialOrientation(BlockEntity mountBe) {
        init();
        return getInitialOrientation(getMountedContraptionEntity(mountBe));
    }

    /** Ленивый рефлект-хелпер: getViewYRot(partialTicks) контрапции (Create, OrientedContraptionEntity). */
    private static Float getViewYRot(Object contraptionEntity, float partialTicks) {
        try {
            if (viewYRotMethod == null) {
                viewYRotMethod = pitchOrientedContraptionEntityClass().getMethod("getViewYRot", Float.TYPE);
            }
            return (Float) viewYRotMethod.invoke(contraptionEntity, partialTicks);
        } catch (Throwable t) {
            return null;
        }
    }

    /** Ленивый рефлект-хелпер: getViewXRot(partialTicks) контрапции. */
    private static Float getViewXRot(Object contraptionEntity, float partialTicks) {
        try {
            if (viewXRotMethod == null) {
                viewXRotMethod = pitchOrientedContraptionEntityClass().getMethod("getViewXRot", Float.TYPE);
            }
            return (Float) viewXRotMethod.invoke(contraptionEntity, partialTicks);
        } catch (Throwable t) {
            return null;
        }
    }

    /** Ленивый рефлект-хелпер: getInitialOrientation() контрапции. */
    private static Direction getInitialOrientation(Object contraptionEntity) {
        try {
            if (getInitialOrientationMethod == null) {
                getInitialOrientationMethod = pitchOrientedContraptionEntityClass().getMethod("getInitialOrientation");
            }
            return (Direction) getInitialOrientationMethod.invoke(contraptionEntity);
        } catch (Throwable t) {
            return null;
        }
    }

    private static Class<?> pitchOrientedContraptionEntityClass() throws ClassNotFoundException {
        if (pitchOrientedContraptionEntityClass == null) {
            pitchOrientedContraptionEntityClass = Class.forName("rbasamoyai.createbigcannons.cannon_control.contraption.PitchOrientedContraptionEntity");
        }
        return pitchOrientedContraptionEntityClass;
    }

    public static float getYawOffset(BlockEntity be, float partialTicks) {
        init();
        if (be == null) return 0.0f;
        if (cannonMountClass != null && cannonMountClass.isInstance(be)) {
            try { return (Float) getYawOffsetMethod.invoke(be, partialTicks); } catch (Exception e) { return 0.0f; }
        }
        if (isCompactCannonMount(be)) {
            try {
                Entity contraption = getCompactContraption(be);
                if (contraption != null) return contraption.getViewYRot(partialTicks);
                Direction dir = isMwCannonMount(be)
                        ? (Direction) mwCompactGetContraptionDirectionMethod.invoke(be)
                        : (Direction) compactGetContraptionDirectionMethod.invoke(be);
                if (dir != null) return dir.toYRot();
            } catch (Exception ignored) {}
        }
        if (fixedCannonMountClass != null && fixedCannonMountClass.isInstance(be)) {
            // getViewYRot() у Create возвращает ОТРИЦАТЕЛЬНЫЙ внутренний yaw контрапции,
            // и внутренний yaw фиксированного маунта калибруется CBC от противоположной
            // стороны ствола (у обычного маунта cannonYaw = прямой toYRot ствола, у
            // фиксированного — зеркальный). Мировому toYRot ствола соответствует
            // -getViewYRot + 180; иначе камера на фиксированном маунте развёрнута на 180
            // для стволов N/S (E/W компенсируются сами).
            Object entity = getMountedContraptionEntity(be);
            Float view = entity != null ? getViewYRot(entity, partialTicks) : null;
            if (view != null) {
                return -view + 180.0f;
            }
        }
        return 0.0f;
    }

    public static float getPitchOffset(BlockEntity be, float partialTicks) {
        init();
        if (be == null) return 0.0f;
        if (cannonMountClass != null && cannonMountClass.isInstance(be)) {
            try { return (Float) getPitchOffsetMethod.invoke(be, partialTicks); } catch (Exception e) { return 0.0f; }
        }
        if (isCompactCannonMount(be)) {
            try {
                Method m = isMwCannonMount(be) ? mwCompactGetPitchOffsetMethod : compactGetPitchOffsetMethod;
                return (Float) m.invoke(be, partialTicks);
            } catch (Exception e) { return 0.0f; }
        }
        if (fixedCannonMountClass != null && fixedCannonMountClass.isInstance(be)) {
            // Та же семантика, что getPitchOffset обычного маунта: entity.pitch * sgn * downSgn,
            // где sgn считается из initialOrientation так же, как в CBC (applyRotation обоих маунтов).
            Object entity = getMountedContraptionEntity(be);
            Float pitch = entity != null ? getViewXRot(entity, partialTicks) : null;
            Direction dir = entity != null ? getInitialOrientation(entity) : null;
            if (pitch != null && dir != null) {
                boolean flag = dir.getAxisDirection() == Direction.AxisDirection.POSITIVE == (dir.getAxis() == Direction.Axis.X);
                float sgn = flag ? 1.0f : -1.0f;
                float downSgn = dir == Direction.DOWN ? -1.0f : 1.0f;
                return pitch * sgn * downSgn;
            }
            return 0.0f;
        }
        return 0.0f;
    }

    public static boolean setMountPitch(BlockEntity be, float pitch) {
        init();
        if (be == null || !isCannonMount(be)) return false;
        try {
            if (fixedCannonMountClass != null && fixedCannonMountClass.isInstance(be)) {
                // Наклон фиксированного маунта живёт в scroll-поведении pitchSlot (-45..45 градусов);
                // setValue сам клампит в лимиты и синхронизирует (setChanged + sendData).
                Field f = fixedCannonMountClass.getDeclaredField("pitchSlot");
                f.setAccessible(true);
                Object slot = f.get(be);
                if (slot == null) return false;
                Method setValue = slot.getClass().getMethod("setValue", Integer.TYPE);
                setValue.invoke(slot, Math.round(pitch));
                return true;
            }
            if (cannonMountClass != null && cannonMountClass.isInstance(be)) {
                Method m = cannonMountClass.getMethod("setPitch", Float.TYPE);
                m.invoke(be, pitch);
                Method applyRot = cannonMountClass.getMethod("applyRotation");
                applyRot.invoke(be);
                return true;
            }
            if (isCompactCannonMount(be)) {
                Class<?> mountClass = compactClassFor(be);
                Field f = mountClass.getDeclaredField("cannonPitch");
                f.setAccessible(true);
                f.setFloat(be, pitch);
                Method applyRot = mountClass.getMethod("applyRotation");
                applyRot.invoke(be);
                return true;
            }
        } catch (Throwable t) {
        }
        return false;
    }

    public static boolean adjustMountPitch(Level level, BlockPos pos, float deltaPitch) {
        if (level == null || pos == null) return false;
        BlockEntity be = SableHelper.getBlockEntitySafely(level, pos);
        if (be == null || !isCannonMount(be)) return false;
        float currentPitch = getPitchOffset(be, 1.0f);
        float newPitch = currentPitch + deltaPitch;
        return setMountPitch(be, newPitch);
    }

    public static boolean isActiveCannonMount(Level level, BlockPos pos) {
        if (level == null) return false;
        BlockEntity be = level.getBlockEntity(pos);
        return isCannonMount(be) && isRunning(be);
    }

    private static Class<?> pitchOrientedContraptionEntityClass;
    private static Class<?> abstractMountedCannonContraptionClass;
    private static Method getContraptionMethod;

    /**
     * Возвращает registry id загруженного в казёнку блока снаряда (например "createbigcannons:ap_shot").
     * Ищем в контрапции маунта блок с непустым cannonBehavior().block().
     */
    public static String getLoadedShellBlockId(BlockEntity mountBe) {
        init();
        if (mountBe == null || !isCannonMount(mountBe) || !isRunning(mountBe)) return null;
        try {
            if (pitchOrientedContraptionEntityClass == null) {
                pitchOrientedContraptionEntityClass = Class.forName("rbasamoyai.createbigcannons.cannon_control.contraption.PitchOrientedContraptionEntity");
            }
            if (abstractMountedCannonContraptionClass == null) {
                abstractMountedCannonContraptionClass = Class.forName("rbasamoyai.createbigcannons.cannon_control.contraption.AbstractMountedCannonContraption");
            }
            if (getContraptionMethod == null) {
                getContraptionMethod = pitchOrientedContraptionEntityClass.getMethod("getContraption");
            }
            // 1. Получаем PitchOrientedContraptionEntity маунта (обычный, компактный или фиксированный).
            Object contraption = getMountedContraptionEntity(mountBe);
            if (contraption == null) return null;
            Object cannonContraption = getContraptionMethod.invoke(contraption);
            if (cannonContraption == null || !abstractMountedCannonContraptionClass.isInstance(cannonContraption)) return null;

            // 2. presentBlockEntities — карта BlockPos -> BlockEntity (доступна клиенту).
            java.util.Map<BlockPos, BlockEntity> present = null;
            try {
                Field f = abstractMountedCannonContraptionClass.getField("presentBlockEntities");
                present = (java.util.Map<BlockPos, BlockEntity>) f.get(cannonContraption);
            } catch (Exception ignored) {}
            if (present == null) {
                try {
                    Method m = abstractMountedCannonContraptionClass.getMethod("getPresentBlockEntities");
                    present = (java.util.Map<BlockPos, BlockEntity>) m.invoke(cannonContraption);
                } catch (Exception ignored) {}
            }
            if (present == null) return null;

            // 3. Ищем казённый блок с непустым behaviour.
            Class<?> bigCannonBlockEntityClass = Class.forName("rbasamoyai.createbigcannons.cannons.big_cannons.IBigCannonBlockEntity");
            Class<?> bigCannonBehaviorClass = Class.forName("rbasamoyai.createbigcannons.cannons.big_cannons.BigCannonBehavior");
            for (BlockEntity be : present.values()) {
                if (be == null || !bigCannonBlockEntityClass.isInstance(be)) continue;
                try {
                    Method cannonBehaviorMethod = bigCannonBlockEntityClass.getMethod("cannonBehavior");
                    Object behavior = cannonBehaviorMethod.invoke(be);
                    if (behavior == null || !bigCannonBehaviorClass.isInstance(behavior)) continue;
                    Method blockMethod = bigCannonBehaviorClass.getMethod("block");
                    Object info = blockMethod.invoke(behavior);
                    if (info == null) continue;
                    // StructureBlockInfo: метод state()
                    Method stateMethod = info.getClass().getMethod("state");
                    Object blockState = stateMethod.invoke(info);
                    if (blockState == null) continue;
                    Object block = blockState.getClass().getMethod("getBlock").invoke(blockState);
                    if (block == null) continue;
                    if (block instanceof net.minecraft.world.level.block.Block b) {
                        ResourceLocation id = BuiltInRegistries.BLOCK.getKey(b);
                        if (id != null && !"air".equals(id.getPath())) {
                            if (isPropellantPath(id.getPath().toLowerCase())) {
                                continue;
                            }
                            return id.toString();
                        }
                    }
                } catch (Exception ignored) {}
            }
        } catch (Throwable t) {
            return null;
        }
        return null;
    }

    /**
     * Возвращает registry id загруженного пропелланта (картридж/порох) в казёнке,
     * либо null, если гильзы нет. Обход зеркалит getLoadedShellBlockId.
     */
    public static String getLoadedPropellantBlockId(BlockEntity mountBe) {
        init();
        if (mountBe == null || !isCannonMount(mountBe) || !isRunning(mountBe)) return null;
        try {
            if (pitchOrientedContraptionEntityClass == null) {
                pitchOrientedContraptionEntityClass = Class.forName("rbasamoyai.createbigcannons.cannon_control.contraption.PitchOrientedContraptionEntity");
            }
            if (abstractMountedCannonContraptionClass == null) {
                abstractMountedCannonContraptionClass = Class.forName("rbasamoyai.createbigcannons.cannon_control.contraption.AbstractMountedCannonContraption");
            }
            if (getContraptionMethod == null) {
                getContraptionMethod = pitchOrientedContraptionEntityClass.getMethod("getContraption");
            }
            Object contraption = null;
            try {
                Class<?> mountClass = isCompactCannonMount(mountBe) ? compactClassFor(mountBe) : cannonMountClass;
                Method m = mountClass.getMethod("getContraption");
                contraption = m.invoke(mountBe);
            } catch (Exception ignored) {}
            if (contraption == null) return null;
            Object cannonContraption = getContraptionMethod.invoke(contraption);
            if (cannonContraption == null || !abstractMountedCannonContraptionClass.isInstance(cannonContraption)) return null;

            java.util.Map<BlockPos, BlockEntity> present = null;
            try {
                Field f = abstractMountedCannonContraptionClass.getField("presentBlockEntities");
                present = (java.util.Map<BlockPos, BlockEntity>) f.get(cannonContraption);
            } catch (Exception ignored) {}
            if (present == null) {
                try {
                    Method m = abstractMountedCannonContraptionClass.getMethod("getPresentBlockEntities");
                    present = (java.util.Map<BlockPos, BlockEntity>) m.invoke(cannonContraption);
                } catch (Exception ignored) {}
            }
            if (present == null) return null;

            Class<?> bigCannonBlockEntityClass = Class.forName("rbasamoyai.createbigcannons.cannons.big_cannons.IBigCannonBlockEntity");
            Class<?> bigCannonBehaviorClass = Class.forName("rbasamoyai.createbigcannons.cannons.big_cannons.BigCannonBehavior");
            for (BlockEntity be : present.values()) {
                if (be == null || !bigCannonBlockEntityClass.isInstance(be)) continue;
                try {
                    Method cannonBehaviorMethod = bigCannonBlockEntityClass.getMethod("cannonBehavior");
                    Object behavior = cannonBehaviorMethod.invoke(be);
                    if (behavior == null || !bigCannonBehaviorClass.isInstance(behavior)) continue;
                    Method blockMethod = bigCannonBehaviorClass.getMethod("block");
                    Object info = blockMethod.invoke(behavior);
                    if (info == null) continue;
                    Method stateMethod = info.getClass().getMethod("state");
                    Object blockState = stateMethod.invoke(info);
                    if (blockState == null) continue;
                    Object block = blockState.getClass().getMethod("getBlock").invoke(blockState);
                    if (block == null) continue;
                    if (block instanceof net.minecraft.world.level.block.Block b) {
                        ResourceLocation id = BuiltInRegistries.BLOCK.getKey(b);
                        if (id != null && !"air".equals(id.getPath()) && isPropellantPath(id.getPath().toLowerCase())) {
                            return id.toString();
                        }
                    }
                } catch (Exception ignored) {}
            }
        } catch (Throwable t) {
            return null;
        }
        return null;
    }

    /**
     * CBC:MW хранит снаряд средней/ротационной пушки как ItemStack в казёнке,
     * а не блоком в BigCannonBehavior. Возвращает [registryId предмета, готовность].
     */
    private static Object[] readMwAmmo(BlockEntity mountBe) {
        init();
        if (mountBe == null || !isRunning(mountBe)) return new Object[]{null, Boolean.FALSE};
        try {
            Object contraption = getMountedContraptionEntity(mountBe);
            if (contraption == null) return new Object[]{null, Boolean.FALSE};
            if (pitchOrientedContraptionEntityClass == null) {
                pitchOrientedContraptionEntityClass = Class.forName("rbasamoyai.createbigcannons.cannon_control.contraption.PitchOrientedContraptionEntity");
            }
            if (getContraptionMethod == null) {
                getContraptionMethod = pitchOrientedContraptionEntityClass.getMethod("getContraption");
            }
            Object cannonContraption = getContraptionMethod.invoke(contraption);
            if (cannonContraption == null) return new Object[]{null, Boolean.FALSE};
            if (abstractMountedCannonContraptionClass == null) {
                abstractMountedCannonContraptionClass = Class.forName("rbasamoyai.createbigcannons.cannon_control.contraption.AbstractMountedCannonContraption");
            }
            java.util.Map<BlockPos, BlockEntity> present = null;
            try {
                Field f = abstractMountedCannonContraptionClass.getField("presentBlockEntities");
                present = (java.util.Map<BlockPos, BlockEntity>) f.get(cannonContraption);
            } catch (Exception ignored) {}
            if (present == null) {
                try {
                    Method m = abstractMountedCannonContraptionClass.getMethod("getPresentBlockEntities");
                    present = (java.util.Map<BlockPos, BlockEntity>) m.invoke(cannonContraption);
                } catch (Exception ignored) {}
            }
            if (present == null) return new Object[]{null, Boolean.FALSE};

            // Средняя пушка: ItemStack лежит в inputBuffer казёнки.
            Class<?> breechClass = Class.forName("riftyboi.cbcmodernwarfare.cannons.medium_cannon.breech.MediumcannonBreechBlockEntity");
            Method getInput = breechClass.getMethod("getInputBuffer");
            Method canFire = breechClass.getMethod("canFire");
            for (BlockEntity be : present.values()) {
                if (be == null || !breechClass.isInstance(be)) continue;
                net.minecraft.world.item.ItemStack stack = (net.minecraft.world.item.ItemStack) getInput.invoke(be);
                if (stack == null || stack.isEmpty()) continue;
                ResourceLocation id = projectileId(stack);
                if (id == null || isSpentAmmoId(id.toString())) continue;
                boolean ready = ((Boolean) canFire.invoke(be)).booleanValue();
                return new Object[]{id.toString(), Boolean.valueOf(ready)};
            }

            // Ротационные и прочие item-cannon: ItemCannonBehavior.getItem().
            Class<?> iCannon = Class.forName("rbasamoyai.createbigcannons.cannons.ICannonBlockEntity");
            Class<?> itemBehavior = Class.forName("rbasamoyai.createbigcannons.cannons.ItemCannonBehavior");
            Method behaviorMethod = iCannon.getMethod("cannonBehavior");
            Method getItem = itemBehavior.getMethod("getItem");
            for (BlockEntity be : present.values()) {
                if (be == null || !iCannon.isInstance(be)) continue;
                Object behavior = behaviorMethod.invoke(be);
                if (behavior == null || !itemBehavior.isInstance(behavior)) continue;
                net.minecraft.world.item.ItemStack stack = (net.minecraft.world.item.ItemStack) getItem.invoke(behavior);
                if (stack == null || stack.isEmpty()) continue;
                ResourceLocation id = projectileId(stack);
                if (id == null || isSpentAmmoId(id.toString())) continue;
                boolean ready = true;
                try {
                    Method cf = be.getClass().getMethod("canFire");
                    ready = ((Boolean) cf.invoke(be)).booleanValue();
                } catch (Exception ignored) {}
                return new Object[]{id.toString(), Boolean.valueOf(ready)};
            }
        } catch (Throwable t) {
        }
        return new Object[]{null, Boolean.FALSE};
    }

    /** ID реального снаряда внутри патрона (картридж сам по себе тип не несёт). */
    private static ResourceLocation projectileId(net.minecraft.world.item.ItemStack stack) {
        try {
            Method method = stack.getItem().getClass().getMethod("getProjectileStack", net.minecraft.world.item.ItemStack.class);
            Object result = method.invoke(null, stack);
            if (result instanceof net.minecraft.world.item.ItemStack projectile && !projectile.isEmpty()) {
                ResourceLocation id = BuiltInRegistries.ITEM.getKey(projectile.getItem());
                if (id != null) return id;
            }
        } catch (Throwable ignored) {
        }
        return BuiltInRegistries.ITEM.getKey(stack.getItem());
    }

    /** ID предмета в фильтре Ammo Rack / Steel Ammo Rack (CBC Military Supplement). */
    public static String getAmmoRackFilterId(BlockEntity rack) {
        if (rack == null) return null;
        try {
            if (!rack.getClass().getName().contains("AmmoRackBlockEntity")) return null;
            Object behaviour = rack.getClass().getMethod("getFilter").invoke(rack);
            if (behaviour == null) return null;
            Object filter = behaviour.getClass().getMethod("getFilter").invoke(behaviour);
            net.minecraft.world.item.ItemStack stack = filter instanceof net.minecraft.world.item.ItemStack item && !item.isEmpty()
                    ? item : null;
            if (stack == null) {
                Object current = rack.getClass().getMethod("getItem").invoke(rack);
                if (!(current instanceof net.minecraft.world.item.ItemStack item) || item.isEmpty()) return null;
                stack = item;
            }
            ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
            return id == null ? null : id.toString();
        } catch (Throwable t) {
            return null;
        }
    }

    /** ID предмета в казёнке пушки CBC:MW (например cbcmodernwarfare:ap_mediumshell). */
    public static String getLoadedMwAmmoItemId(BlockEntity mountBe) {
        return (String) readMwAmmo(mountBe)[0];
    }

    /** Готова ли пушка CBC:MW (снаряд в казёнке и затвор закрыт). */
    public static boolean isMwCannonReady(BlockEntity mountBe) {
        return ((Boolean) readMwAmmo(mountBe)[1]).booleanValue();
    }

    /** Пустая/стреляная гильза — это НЕ снаряд, в HUD её показывать нельзя. */
    private static boolean isSpentAmmoId(String id) {
        if (id == null) return true;
        String p = id.toLowerCase();
        return p.contains("empty_mediumcannon_cartridge") || p.contains("spent") || p.contains("empty_cartridge");
    }

    private static boolean isPropellantPath(String path) {
        return path.contains("cartridge") || path.contains("powder") || path.contains("charge") || path.contains("propellant");
    }

    public static float getLoadedCannonPropellantPower(BlockEntity mountBe) {
        init();
        if (mountBe == null || !isCannonMount(mountBe) || !isRunning(mountBe)) return 2.0f;
        try {
            if (pitchOrientedContraptionEntityClass == null) {
                pitchOrientedContraptionEntityClass = Class.forName("rbasamoyai.createbigcannons.cannon_control.contraption.PitchOrientedContraptionEntity");
            }
            if (abstractMountedCannonContraptionClass == null) {
                abstractMountedCannonContraptionClass = Class.forName("rbasamoyai.createbigcannons.cannon_control.contraption.AbstractMountedCannonContraption");
            }
            if (getContraptionMethod == null) {
                getContraptionMethod = pitchOrientedContraptionEntityClass.getMethod("getContraption");
            }
            Object contraption = getMountedContraptionEntity(mountBe);
            if (contraption == null) return 2.0f;
            Object cannonContraption = getContraptionMethod.invoke(contraption);
            if (cannonContraption == null || !abstractMountedCannonContraptionClass.isInstance(cannonContraption)) return 2.0f;

            java.util.Map<BlockPos, BlockEntity> present = null;
            try {
                Field f = abstractMountedCannonContraptionClass.getField("presentBlockEntities");
                present = (java.util.Map<BlockPos, BlockEntity>) f.get(cannonContraption);
            } catch (Exception ignored) {}
            if (present == null) {
                try {
                    Method m = abstractMountedCannonContraptionClass.getMethod("getPresentBlockEntities");
                    present = (java.util.Map<BlockPos, BlockEntity>) m.invoke(cannonContraption);
                } catch (Exception ignored) {}
            }
            if (present == null) return 2.0f;

            float totalPower = 0.0f;
            for (BlockEntity be : present.values()) {
                if (be == null) continue;
                String className = be.getClass().getSimpleName();
                if (className.contains("BigCartridge")) {
                    try {
                        Method getPowerMethod = be.getClass().getMethod("getPower");
                        Object p = getPowerMethod.invoke(be);
                        if (p instanceof Integer powerInt) {
                            totalPower += powerInt.floatValue();
                        }
                    } catch (Exception ignored) {}
                } else if (className.contains("PowderCharge")) {
                    totalPower += 1.0f;
                }
            }
            return totalPower > 0.0f ? totalPower : 2.0f;
        } catch (Throwable t) {
            return 2.0f;
        }
    }

    public static int getCannonBarrelLength(BlockEntity mountBe) {
        init();
        if (mountBe == null || !isCannonMount(mountBe) || !isRunning(mountBe)) return 0;
        try {
            if (pitchOrientedContraptionEntityClass == null) {
                pitchOrientedContraptionEntityClass = Class.forName("rbasamoyai.createbigcannons.cannon_control.contraption.PitchOrientedContraptionEntity");
            }
            if (abstractMountedCannonContraptionClass == null) {
                abstractMountedCannonContraptionClass = Class.forName("rbasamoyai.createbigcannons.cannon_control.contraption.AbstractMountedCannonContraption");
            }
            if (getContraptionMethod == null) {
                getContraptionMethod = pitchOrientedContraptionEntityClass.getMethod("getContraption");
            }
            Object contraption = getMountedContraptionEntity(mountBe);
            if (contraption == null) return 0;
            Object cannonContraption = getContraptionMethod.invoke(contraption);
            if (cannonContraption == null || !abstractMountedCannonContraptionClass.isInstance(cannonContraption)) return 0;

            Field f = abstractMountedCannonContraptionClass.getField("frontExtensionLength");
            return f.getInt(cannonContraption);
        } catch (Throwable t) {
            return 0;
        }
    }

    public static BlockPos findNearbyCannonMount(Level level, BlockPos pos) {
        init();
        if (level == null || pos == null) return null;
        Object sightSubLevel = SableHelper.getSubLevelManagingPos(level, pos);
        Vec3 sightWorldPos = sightSubLevel != null
                ? SableHelper.sublevelToWorld(sightSubLevel, Vec3.atCenterOf((Vec3i) pos))
                : Vec3.atCenterOf((Vec3i) pos);
        BlockPos bestMountPos = null;
        double bestDistSq = Double.MAX_VALUE;
        if (SableHelper.isAvailable()) {
            try {
                SubLevelContainer container = SubLevelContainer.getContainer(level);
                if (container != null) {
                    for (SubLevel subLevel : container.getAllSubLevels()) {
                        LevelPlot plot;
                        if (subLevel == null || (plot = subLevel.getPlot()) == null) continue;
                        for (PlotChunkHolder holder : plot.getLoadedChunks()) {
                            LevelChunk chunk;
                            if (holder == null || (chunk = holder.getChunk()) == null) continue;
                            for (BlockEntity be : new ArrayList<>(chunk.getBlockEntities().values())) {
                                if (be == null || !isCannonMount(be) || !isRunning(be)) continue;
                                BlockPos mPos = be.getBlockPos();
                                Vec3 mWorldPos = SableHelper.sublevelToWorld(subLevel, Vec3.atCenterOf((Vec3i) mPos));
                                double distSq = sightWorldPos.distanceToSqr(mWorldPos);
                                if (distSq < bestDistSq && distSq <= 25.0) {
                                    bestDistSq = distSq;
                                    bestMountPos = mPos;
                                }
                            }
                        }
                    }
                }
            } catch (Throwable ignored) {}
        }
        BlockPos worldPosAnchor = BlockPos.containing(sightWorldPos.x, sightWorldPos.y, sightWorldPos.z);
        int searchRadius = 5;
        for (int x = -searchRadius; x <= searchRadius; ++x) {
            for (int y = -searchRadius; y <= searchRadius; ++y) {
                for (int z = -searchRadius; z <= searchRadius; ++z) {
                    BlockPos currentPos = worldPosAnchor.offset(x, y, z);
                    if (SableHelper.getSubLevelManagingPos(level, currentPos) != null) continue;
                    if (!isActiveCannonMount(level, currentPos)) continue;
                    double distSq = sightWorldPos.distanceToSqr(Vec3.atCenterOf((Vec3i) currentPos));
                    if (distSq < bestDistSq && distSq <= 25.0) {
                        bestDistSq = distSq;
                        bestMountPos = currentPos;
                    }
                }
            }
        }
        return bestDistSq <= 25.0 ? bestMountPos : null;
    }
}
