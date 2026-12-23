/*
 * Decompiled with CFR 0.152.
 *
 * Could not load the following classes:
 *  net.neoforged.neoforge.common.ModConfigSpec
 *  net.neoforged.neoforge.common.ModConfigSpec$Builder
 *  net.neoforged.neoforge.common.ModConfigSpec$IntValue
 */
package com.vestalihy.config;

import net.neoforged.neoforge.common.ModConfigSpec;

public class VestalihyConfig {
    public static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.IntValue TUBUS_KD_COOLDOWN_SECONDS;
    public static final ModConfigSpec.IntValue TUBUS_TOW_KD_COOLDOWN_SECONDS;
    /** Тепловизор включён/выключен целиком: false — ни у кого теплак не работает. */
    public static final ModConfigSpec.BooleanValue THERMAL_VISION_ENABLED;

    static {
        BUILDER.push("cooldowns");
        TUBUS_KD_COOLDOWN_SECONDS = BUILDER.comment("Cooldown for Tubus KD in seconds").defineInRange("tubusKdCooldownSeconds", 180, 1, 36000);
        TUBUS_TOW_KD_COOLDOWN_SECONDS = BUILDER.comment("Cooldown for Tubus TOW KD in seconds").defineInRange("tubusTowKdCooldownSeconds", 180, 1, 36000);
        BUILDER.pop();
        BUILDER.push("thermal");
        THERMAL_VISION_ENABLED = BUILDER.comment("Whether thermal vision can be used at all (false = no player can enable it)").define("thermalVisionEnabled", true);
        BUILDER.pop();
        SPEC = BUILDER.build();
    }

    /** Разрешён ли тепловизор конфигом (safe-гейт: до загрузки конфига — true). */
    public static boolean isThermalVisionAllowed() {
        return THERMAL_VISION_ENABLED == null || THERMAL_VISION_ENABLED.getAsBoolean();
    }
}
