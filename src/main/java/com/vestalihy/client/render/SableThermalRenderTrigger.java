/*
 * Decompiled with CFR 0.152.
 */
package com.vestalihy.client.render;

public class SableThermalRenderTrigger {
    public static boolean isRenderingSableSubLevel = false;
    /** Идёт отрисовка неба (солнце/луна) — position_tex белеется только здесь,
     *  чтобы не задевать GUI, который использует тот же шейдер. */
    public static boolean isRenderingSkyBodies = false;
}

