package com.vestalihy.compat.synaxis;

import com.vestalihy.block.OpticsModuleBlockEntity;
import java.util.ArrayList;
import java.util.List;
import java.util.WeakHashMap;

/** Список активных оптических модулей (без зависимостей от Synaxis). */
public final class OpticsModuleBusState {
    private static final WeakHashMap<OpticsModuleBlockEntity, Boolean> MODULES = new WeakHashMap<>();

    private OpticsModuleBusState() {
    }

    public static void add(OpticsModuleBlockEntity module) {
        if (module == null) return;
        synchronized (MODULES) {
            MODULES.put(module, Boolean.TRUE);
        }
    }

    public static void remove(OpticsModuleBlockEntity module) {
        if (module == null) return;
        synchronized (MODULES) {
            MODULES.remove(module);
        }
    }

    /** Снимок под блокировкой: WeakHashMap может измениться во время итерации (ConcurrentModificationException). */
    public static List<OpticsModuleBlockEntity> modules() {
        synchronized (MODULES) {
            return new ArrayList<>(MODULES.keySet());
        }
    }
}
