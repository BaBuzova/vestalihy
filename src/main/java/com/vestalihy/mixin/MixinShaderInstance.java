/*
 * Decompiled with CFR 0.152.
 *
 * Could not load the following classes:
 *  com.mojang.blaze3d.shaders.Uniform
 *  net.minecraft.client.renderer.ShaderInstance
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.vestalihy.mixin;

import com.mojang.blaze3d.shaders.Uniform;
import com.vestalihy.client.AimingHandler;
import com.vestalihy.client.render.SableHeatSystem;
import com.vestalihy.client.render.SableThermalRenderTrigger;
import net.minecraft.client.renderer.ShaderInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={ShaderInstance.class})
public abstract class MixinShaderInstance {
    private static final java.util.Map<String, String> VESTALIHY$LAST_HEAT_LOG = new java.util.HashMap<>();

    @Inject(method={"apply"}, at={@At(value="HEAD")})
    private void onApplyHead(CallbackInfo callbackInfo) {
        ShaderInstance shaderInstance = (ShaderInstance)((Object)this);
        Uniform vision = shaderInstance.getUniform("VestalihyThermalVision");
        if (vision == null) vision = shaderInstance.getUniform("CelkaV256ThermalVision");
        Uniform darken = shaderInstance.getUniform("VestalihyThermalDarken");
        if (darken == null) darken = shaderInstance.getUniform("CelkaV256ThermalDarken");
        String name = shaderInstance.getName();
        boolean isPositionTex = name.equals("position_tex");
        boolean isEntityOrParticle = name.startsWith("entity_")
                || name.startsWith("rendertype_entity_")
                || name.equals("particle");
        // Шейдерный проход факелов ПТУР (world_explosion) тоже белеется в тепловизоре.
        boolean flames = name.endsWith("world_explosion");
        boolean thermal = AimingHandler.isThermalVisionActive();
        boolean sable = SableThermalRenderTrigger.isRenderingSableSubLevel;
        if (vision != null) {
            // Сущности и частицы белеются от самого тепловизора (в любом фрейме),
            // геометрия чанков — только для Sable-сублевелов (как раньше).
            // position_tex (солнце/луна) белеется только пока рисуется небо —
            // GUI использует тот же шейдер и белеть не должен.
            boolean bl = thermal && ((isEntityOrParticle || sable || flames)
                    || (isPositionTex && SableThermalRenderTrigger.isRenderingSkyBodies));
            vision.set(bl ? 1.0f : 0.0f);
        }
        if (darken != null) {
            // Мировая геометрия чанков (не сублевелы, не сущности) затемняется,
            // чтобы яркие на солнце блоки не светились в тепловизоре.
            boolean bl = thermal && !isEntityOrParticle && !sable && !isPositionTex;
            darken.set(bl ? 1.0f : 0.0f);
        }
        // Сентинел — HeatEngine0: он используется в GLSL, поэтому имеет локацию.
        // (VestalihyHeatCount больше в шейдере не используется и вырезается
        // компилятором — getUniform для него возвращает null.)
        // Шейдер Sable может использовать либо наши имена, либо унаследованные
        // от Celka (сейчас в ассетах именно они) — поддерживаем оба.
        String enginePrefix = "VestalihyHeatEngine";
        Uniform engine0 = shaderInstance.getUniform(enginePrefix + "0");
        if (engine0 == null) {
            enginePrefix = "CelkaV256HeatEngine";
            engine0 = shaderInstance.getUniform(enginePrefix + "0");
        }
        if (engine0 != null) {
            boolean heatOn = thermal && (sable || name.endsWith("sable_thermal_white"));
            if (heatOn) {
                Uniform count = shaderInstance.getUniform("CelkaHeatEngineCount");
                if (count == null) count = shaderInstance.getUniform("VestalihyHeatCount");
                float[] engine = new float[4];
                int active = 0;
                for (int i = 0; i < SableHeatSystem.MAX_ENGINES; i++) {
                    Uniform engineUniform = shaderInstance.getUniform(enginePrefix + i);
                    if (engineUniform == null) continue;
                    SableHeatSystem.copyBoundEngine(i, engine);
                    if (engine[3] > 0.02F) active++;
                    engineUniform.set(engine[0], engine[1], engine[2], engine[3]);
                }
                if (count != null) count.set((float)active);
            }
            String state = heatOn ? String.valueOf(SableHeatSystem.boundCount()) : "off";
            if (!state.equals(VESTALIHY$LAST_HEAT_LOG.get(name))) {
                VESTALIHY$LAST_HEAT_LOG.put(name, state);
            }
        }
    }
}
