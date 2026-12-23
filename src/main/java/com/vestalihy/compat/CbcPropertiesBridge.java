package com.vestalihy.compat;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import rbasamoyai.createbigcannons.munitions.config.MunitionPropertiesHandler;
import rbasamoyai.createbigcannons.munitions.config.PropertiesTypeHandler;
import rbasamoyai.createbigcannons.munitions.config.components.BallisticPropertiesComponent;
import rbasamoyai.createbigcannons.munitions.big_cannon.ProjectileBlock;

/** Читает реальные gravity/drag снаряда из реестра CBC/MW (без публичного API). */
public final class CbcPropertiesBridge {
    private CbcPropertiesBridge() {
    }

    public static EntityType<?> entityTypeForBlockId(String id) {
        if (id == null || id.isEmpty()) return null;
        try {
            ResourceLocation rl = ResourceLocation.parse(id);
            Block block = BuiltInRegistries.BLOCK.get(rl);
            if (block instanceof ProjectileBlock projectileBlock) {
                return projectileBlock.getAssociatedEntityType();
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    public static EntityType<?> entityTypeForItemId(String id) {
        if (id == null || id.isEmpty()) return null;
        try {
            ResourceLocation rl = ResourceLocation.parse(id);
            Item item = BuiltInRegistries.ITEM.get(rl);
            if (item == null || item == net.minecraft.world.item.Items.AIR) return null;
            ItemStack stack = new ItemStack(item);
            for (Class<?> iface : allInterfaces(item.getClass())) {
                String name = iface.getName();
                if (name.equals("rbasamoyai.createbigcannons.munitions.autocannon.AutocannonAmmoItem")
                        || name.equals("riftyboi.cbcmodernwarfare.munitions.medium_cannon.MediumcannonAmmoItem")
                        || name.equals("com.dsvv.cbcat.cannon.heavy_autocannon.munitions.HeavyAutocannonAmmoItem")) {
                    Method method = iface.getMethod("getEntityType", ItemStack.class);
                    Object result = method.invoke(iface, stack);
                    if (result instanceof EntityType<?> type) return type;
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    /** Стартовая скорость автопушки/тяжёлой автопушки с учётом прироста от стволов. */
    public static Double autocannonMuzzleVelocityBpt(BlockEntity mountBe, String shellId) {
        if (mountBe == null) return null;
        Object contraption = CBCHelper.getMountedCannonContraption(mountBe);
        if (contraption == null) return null;
        try {
            Class<?> cls = contraption.getClass();
            while (cls != null) {
                for (Field field : cls.getDeclaredFields()) {
                    Object material;
                    try {
                        field.setAccessible(true);
                        material = field.get(contraption);
                    } catch (Throwable t) {
                        continue;
                    }
                    if (material == null) continue;
                    for (Method propsMethod : material.getClass().getMethods()) {
                        if (!propsMethod.getName().equals("properties") || propsMethod.getParameterCount() != 0) continue;
                        Object properties = propsMethod.invoke(material);
                        if (properties == null) continue;
                        Double base = findDouble(properties, "baseSpeed");
                        if (base == null) continue;
                        Double increase = findDouble(properties, "speedIncreasePerBarrel");
                        Double maxIncreases = findDouble(properties, "maxSpeedIncreases");
                        int barrels = CBCHelper.getCannonBarrelLength(mountBe);
                        int effective = (int) Math.min(barrels, maxIncreases == null ? 0 : maxIncreases);
                        double speed = base + (increase == null ? 0.0 : increase * Math.max(0, effective));
                        if (isStrongHeavyAmmo(shellId)) speed *= 1.5;
                        return speed;
                    }
                }
                cls = cls.getSuperclass();
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static Double findDouble(Object target, String name) {
        for (Method m : target.getClass().getMethods()) {
            if (m.getName().equals(name) && m.getParameterCount() == 0) {
                try {
                    Object value = m.invoke(target);
                    if (value instanceof Number number) return number.doubleValue();
                } catch (Throwable ignored) {
                }
            }
        }
        return null;
    }

    private static boolean isStrongHeavyAmmo(String shellId) {
        if (shellId == null) return false;
        try {
            Item item = BuiltInRegistries.ITEM.get(ResourceLocation.parse(shellId));
            for (Class<?> iface : allInterfaces(item.getClass())) {
                if (iface.getName().equals("com.dsvv.cbcat.cannon.heavy_autocannon.munitions.HeavyAutocannonAmmoItem")) {
                    Method strong = iface.getMethod("isStrong", ItemStack.class);
                    Object value = strong.invoke(iface, new ItemStack(item));
                    return value instanceof Boolean b && b.booleanValue();
                }
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    private static java.util.Set<Class<?>> allInterfaces(Class<?> cls) {
        java.util.Set<Class<?>> result = new java.util.LinkedHashSet<>();
        Class<?> current = cls;
        while (current != null) {
            collectInterfaces(current, result);
            current = current.getSuperclass();
        }
        return result;
    }

    private static void collectInterfaces(Class<?> cls, java.util.Set<Class<?>> result) {
        for (Class<?> iface : cls.getInterfaces()) {
            if (result.add(iface)) collectInterfaces(iface, result);
        }
    }

    public static BallisticPropertiesComponent ballisticsFor(EntityType<?> type) {
        if (type == null) return null;
        try {
            Field f = MunitionPropertiesHandler.class.getDeclaredField("PROJECTILES");
            f.setAccessible(true);
            Map<EntityType<?>, PropertiesTypeHandler<EntityType<?>, ?>> handlers =
                    (Map<EntityType<?>, PropertiesTypeHandler<EntityType<?>, ?>>) f.get(null);
            Object handler = handlers.get(type);
            if (handler == null) return null;
            Object properties = invokeOneArg(handler, "getPropertiesOf", type);
            if (properties == null) return null;
            for (Method m : properties.getClass().getMethods()) {
                if (m.getName().equals("ballistics") && m.getParameterCount() == 0) {
                    Object value = m.invoke(properties);
                    return value instanceof BallisticPropertiesComponent component ? component : null;
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static Object invokeOneArg(Object target, String name, Object arg) {
        for (Method m : target.getClass().getMethods()) {
            if (m.getName().equals(name) && m.getParameterCount() == 1) {
                try {
                    return m.invoke(target, arg);
                } catch (Throwable ignored) {
                }
            }
        }
        return null;
    }
}
