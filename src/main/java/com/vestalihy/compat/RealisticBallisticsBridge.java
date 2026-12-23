package com.vestalihy.compat;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import net.minecraft.world.phys.Vec3;

/** Мост к cbc-realistic-ballistics: конфиг заменяет gravity/drag из CBC JSON. */
public final class RealisticBallisticsBridge {
    private static final String CONFIG_CLASS = "dev.cbcrealisticballistics.BallisticsConfig";

    private RealisticBallisticsBridge() {
    }

    public static boolean isActive() {
        try {
            Class.forName(CONFIG_CLASS);
            return bool("ENABLED");
        } catch (Throwable t) {
            return false;
        }
    }

    public static double gravityBpt2() {
        try {
            return number("GRAVITY_METRES_PER_SECOND_SQUARED") / 400.0;
        } catch (Throwable t) {
            return 0.0245166;
        }
    }

    public static Vec3 windBpt() {
        try {
            if (!bool("ENABLE_WIND")) return Vec3.ZERO;
            double speed = number("WIND_SPEED_METRES_PER_SECOND") / 20.0;
            double rad = Math.toRadians(number("WIND_DIRECTION_DEGREES"));
            return new Vec3(Math.sin(rad) * speed, 0.0, Math.cos(rad) * speed);
        } catch (Throwable t) {
            return Vec3.ZERO;
        }
    }

    public static boolean affectsBigCannons() {
        try {
            return bool("AFFECT_BIG_CANNONS");
        } catch (Throwable t) {
            return true;
        }
    }

    private static Object value(String fieldName) throws Exception {
        Class<?> cls = Class.forName(CONFIG_CLASS);
        Field field = cls.getField(fieldName);
        Object spec = field.get(null);
        Method get = spec.getClass().getMethod("get");
        return get.invoke(spec);
    }

    private static double number(String fieldName) throws Exception {
        Object value = value(fieldName);
        return value instanceof Number n ? n.doubleValue() : 0.0;
    }

    private static boolean bool(String fieldName) throws Exception {
        Object value = value(fieldName);
        return value instanceof Boolean b ? b.booleanValue() : false;
    }
}
