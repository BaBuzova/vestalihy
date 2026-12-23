package com.vestalihy.client.ballistics;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ShellConfigManager {
    public static void init() {
        // Динамический менеджер не требует кэширования
    }

    public static void reload() {
        // Динамический менеджер не требует кэширования
    }

    /**
     * Динамически вычисляет физический профиль снаряда при КАЖДОМ замере.
     * Никакого сохраняемого кэша или устаревших конфигураций.
     */
    public static ShellBallistics getBallistics(String shellId) {
        if (shellId == null || shellId.isEmpty()) {
            return new ShellBallistics("default", 9.0, 0.05, 0.010, false);
        }

        String lowerId = shellId.toLowerCase();

        // Динамическое определение по типу снаряда
        if (containsAny(lowerId, "atgm", "ptur", "missile", "rocket")) {
            return new ShellBallistics(shellId, 0.0, 0.0, 0.0, true);
        }
        // Бронебойные оперённые подкалиберные (APFSDS)
        if (containsAny(lowerId, "apfsds")) {
            return new ShellBallistics(shellId, 8.2, 0.065, 0.010, false);
        }
        // Бронебойные и подкалиберные (AP, APDS, Solid, Baguette, etc.)
        if (containsAny(lowerId, "ap_shot", "solid_shot", "ap_shell", "sap_shell", "apds", ":ap", "armor_percing", "baguette")) {
            return new ShellBallistics(shellId, 8.2, 0.065, 0.010, false);
        }
        // Кумулятивные (HEAT)
        if (containsAny(lowerId, "heat", "cumulative", "kumul")) {
            return new ShellBallistics(shellId, 8.2, 0.065, 0.010, false);
        }
        // Фугасные и осколочные (HE, Frag, Shrapnel)
        if (containsAny(lowerId, "he", "high_explosive", "fugas", "frag", "shrapnel")) {
            return new ShellBallistics(shellId, 8.2, 0.065, 0.010, false);
        }

        return new ShellBallistics(shellId, 8.2, 0.065, 0.010, false);
    }

    private static boolean containsAny(String s, String... keys) {
        for (String k : keys) {
            if (s.contains(k)) return true;
        }
        return false;
    }
}
