/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  foundry.veil.api.client.render.VeilRenderSystem
 *  foundry.veil.api.client.render.VeilRenderer
 *  foundry.veil.api.client.render.post.PostPipeline
 *  foundry.veil.api.client.render.post.PostProcessingManager
 *  foundry.veil.api.client.render.shader.processor.ShaderPreProcessor
 *  foundry.veil.api.client.render.shader.uniform.ShaderUniformAccess
 *  foundry.veil.platform.VeilEventPlatform
 *  net.minecraft.resources.ResourceLocation
 *  net.neoforged.fml.ModList
 */
package com.vestalihy.client.render;

import com.vestalihy.client.render.VestalihyThermalPreProcessor;
import foundry.veil.api.client.render.VeilRenderSystem;
import foundry.veil.api.client.render.VeilRenderer;
import foundry.veil.api.client.render.post.PostPipeline;
import foundry.veil.api.client.render.post.PostProcessingManager;
import foundry.veil.api.client.render.shader.processor.ShaderPreProcessor;
import foundry.veil.api.client.render.shader.uniform.ShaderUniformAccess;
import foundry.veil.platform.VeilEventPlatform;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.ModList;

public class VeilCompat {
    private static Boolean veilAvailable = null;
    private static Boolean sodiumAvailable = null;
    private static Boolean irisAvailable = null;

    public static boolean isVeilAvailable() {
        if (veilAvailable == null) {
            try {
                veilAvailable = ModList.get().isLoaded("veil");
            }
            catch (Throwable throwable) {
                veilAvailable = false;
            }
        }
        return veilAvailable;
    }

    public static boolean isSodiumAvailable() {
        if (sodiumAvailable == null) {
            try {
                ModList modList = ModList.get();
                sodiumAvailable = modList.isLoaded("sodium") || modList.isLoaded("embeddium");
            }
            catch (Throwable throwable) {
                sodiumAvailable = false;
            }
        }
        return sodiumAvailable;
    }

    public static boolean isIrisAvailable() {
        if (irisAvailable == null) {
            try {
                ModList modList = ModList.get();
                irisAvailable = modList.isLoaded("iris") || modList.isLoaded("oculus");
            }
            catch (Throwable throwable) {
                irisAvailable = false;
            }
        }
        return irisAvailable;
    }

    public static boolean isIrisShaderActive() {
        if (VeilCompat.isIrisAvailable()) {
            try {
                Class<?> clazz = Class.forName("net.irisshaders.iris.api.IrisApi");
                Object object = clazz.getMethod("getInstance", new Class[0]).invoke(null, new Object[0]);
                return (Boolean)clazz.getMethod("isShaderPackInUse", new Class[0]).invoke(object, new Object[0]);
            }
            catch (Throwable throwable) {
                // empty catch block
            }
        }
        return false;
    }

    public static boolean shouldBypassVanillaShader() {
        return VeilCompat.isSodiumAvailable() || VeilCompat.isIrisAvailable() || VeilCompat.isVeilAvailable();
    }

    public static void enableThermalPipeline() {
        if (VeilCompat.isVeilAvailable()) {
            try {
                PostProcessingManager postProcessingManager;
                VeilRenderer veilRenderer = VeilRenderSystem.renderer();
                if (veilRenderer != null && (postProcessingManager = veilRenderer.getPostProcessingManager()) != null) {
                    postProcessingManager.add(ResourceLocation.fromNamespaceAndPath((String)"vestalihy", (String)"thermal"));
                }
            }
            catch (Throwable throwable) {
                // empty catch block
            }
        }
    }

    public static void disableThermalPipeline() {
        if (VeilCompat.isVeilAvailable()) {
            try {
                PostProcessingManager postProcessingManager;
                VeilRenderer veilRenderer = VeilRenderSystem.renderer();
                if (veilRenderer != null && (postProcessingManager = veilRenderer.getPostProcessingManager()) != null) {
                    postProcessingManager.remove(ResourceLocation.fromNamespaceAndPath((String)"vestalihy", (String)"thermal"));
                }
            }
            catch (Throwable throwable) {
                // empty catch block
            }
        }
    }

    public static void updateThermalUniforms(float f, float f2, float f3) {
        if (VeilCompat.isVeilAvailable()) {
            try {
                PostPipeline postPipeline;
                ResourceLocation resourceLocation;
                PostProcessingManager postProcessingManager;
                VeilRenderer veilRenderer = VeilRenderSystem.renderer();
                if (veilRenderer != null && (postProcessingManager = veilRenderer.getPostProcessingManager()) != null && postProcessingManager.isActive(resourceLocation = ResourceLocation.fromNamespaceAndPath((String)"vestalihy", (String)"thermal")) && (postPipeline = postProcessingManager.getPipeline(resourceLocation)) != null) {
                    ShaderUniformAccess shaderUniformAccess;
                    ShaderUniformAccess shaderUniformAccess2 = postPipeline.getUniformSafe((CharSequence)"Time");
                    if (shaderUniformAccess2 != null && shaderUniformAccess2.isValid()) {
                        shaderUniformAccess2.setFloat(f);
                    }
                    if ((shaderUniformAccess = postPipeline.getUniformSafe((CharSequence)"InSize")) != null && shaderUniformAccess.isValid()) {
                        shaderUniformAccess.setVector(f2, f3);
                    }
                }
            }
            catch (Throwable throwable) {
                // empty catch block
            }
        }
    }

    public static void registerPreprocessors() {
        if (VeilCompat.isVeilAvailable()) {
            try {
                VeilEventPlatform.INSTANCE.onVeilAddShaderProcessors((resourceProvider, registry) -> registry.addPreprocessor((ShaderPreProcessor)new VestalihyThermalPreProcessor(), false));
            }
            catch (Throwable throwable) {
                // empty catch block
            }
        }
    }
}

