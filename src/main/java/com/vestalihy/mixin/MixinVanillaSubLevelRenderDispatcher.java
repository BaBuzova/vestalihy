/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  dev.ryanhcode.sable.sublevel.render.dispatcher.VanillaSubLevelRenderDispatcher
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.vestalihy.mixin;

import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.logging.LogUtils;
import com.mojang.blaze3d.systems.RenderSystem;
import com.vestalihy.client.AimingHandler;
import com.vestalihy.client.render.SableHeatSystem;
import com.vestalihy.client.render.SableThermalRenderTrigger;
import com.vestalihy.client.render.SableThermalShader;
import dev.ryanhcode.sable.sublevel.ClientSubLevel;
import dev.ryanhcode.sable.sublevel.render.dispatcher.VanillaSubLevelRenderDispatcher;
import dev.ryanhcode.sable.sublevel.render.vanilla.VanillaChunkedSubLevelRenderData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.RenderType;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.slf4j.Logger;

@Mixin(value={VanillaSubLevelRenderDispatcher.class})
public abstract class MixinVanillaSubLevelRenderDispatcher {
    private static boolean vestalihy$loggedDirectThermalDraw;
    private static boolean vestalihy$loggedHeatPath;

    /**
     * Do not depend on Sodium/Sable's active shader. During thermal rendering,
     * bind Vestalihy's own shader immediately around the actual Sable VBO draw.
     * Its fragment stage is an unconditional vec4(1), so lighting, textures and
     * other shader preprocessors cannot reduce the result.
     */
    @Redirect(
            method = "renderSectionLayer",
            at = @At(
                    value = "INVOKE",
                    target = "Ldev/ryanhcode/sable/sublevel/render/vanilla/VanillaChunkedSubLevelRenderData;renderChunkedSubLevel(Lnet/minecraft/client/renderer/RenderType;Lnet/minecraft/client/renderer/ShaderInstance;Lorg/joml/Matrix4f;DDD)V"
            ),
            remap = false
    )
    private void vestalihy$renderThermalWhite(VanillaChunkedSubLevelRenderData data,
                                               RenderType renderType,
                                               ShaderInstance originalShader,
                                               Matrix4f modelView,
                                               double cameraX,
                                               double cameraY,
                                               double cameraZ) {
        ShaderInstance whiteShader = SableThermalShader.get();
        if (!AimingHandler.isThermalVisionActive() || whiteShader == null) {
            data.renderChunkedSubLevel(renderType, originalShader, modelView, cameraX, cameraY, cameraZ);
            return;
        }

        if (!vestalihy$loggedDirectThermalDraw) {
            vestalihy$loggedDirectThermalDraw = true;
        }

        Minecraft minecraft = Minecraft.getInstance();
        whiteShader.setDefaultUniforms(VertexFormat.Mode.QUADS, modelView,
                RenderSystem.getProjectionMatrix(),
                minecraft.getWindow());
        whiteShader.apply();
        try {
            data.renderChunkedSubLevel(renderType, whiteShader, modelView, cameraX, cameraY, cameraZ);
        } finally {
            // ShaderInstance.apply() owns a global program cache. Clear our
            // shader first so restoration cannot be skipped by that cache,
            // then restore the exact shader supplied by Sable.
            whiteShader.clear();
            originalShader.apply();
            VanillaSubLevelRenderDispatcher.setupDynamicEffects(originalShader, true, true);
        }
    }

    @Inject(method={"renderSectionLayer"}, at={@At(value="HEAD")}, remap=false)
    private void onRenderSectionLayerHead(Iterable<ClientSubLevel> sublevels, RenderType renderType, ShaderInstance shader,
                                          double cameraX, double cameraY, double cameraZ,
                                          Matrix4f modelView, Matrix4f projection, float partialTicks, CallbackInfo callbackInfo) {
        if (AimingHandler.isThermalVisionActive()) {
            SableThermalRenderTrigger.isRenderingSableSubLevel = true;
            if (!vestalihy$loggedHeatPath) {
                vestalihy$loggedHeatPath = true;
            }
            // Бинд точек двигателей этого кадра — до отрисовки секций.
            SableHeatSystem.bindFor(sublevels, modelView, cameraX, cameraY, cameraZ);
        }
    }

    @Inject(method={"renderSectionLayer"}, at={@At(value="RETURN")}, remap=false)
    private void onRenderSectionLayerReturn(CallbackInfo callbackInfo) {
        SableThermalRenderTrigger.isRenderingSableSubLevel = false;
    }

    @Inject(method={"renderAfterSections"}, at={@At(value="HEAD")}, remap=false)
    private void onRenderAfterSectionsHead(CallbackInfo callbackInfo) {
        if (AimingHandler.isThermalVisionActive()) {
            SableThermalRenderTrigger.isRenderingSableSubLevel = true;
        }
    }

    @Inject(method={"renderAfterSections"}, at={@At(value="RETURN")}, remap=false)
    private void onRenderAfterSectionsReturn(CallbackInfo callbackInfo) {
        SableThermalRenderTrigger.isRenderingSableSubLevel = false;
    }

    @Inject(method={"renderBlockEntities"}, at={@At(value="HEAD")}, remap=false)
    private void onRenderBlockEntitiesHead(CallbackInfo callbackInfo) {
        if (AimingHandler.isThermalVisionActive()) {
            SableThermalRenderTrigger.isRenderingSableSubLevel = true;
        }
    }

    @Inject(method={"renderBlockEntities"}, at={@At(value="RETURN")}, remap=false)
    private void onRenderBlockEntitiesReturn(CallbackInfo callbackInfo) {
        SableThermalRenderTrigger.isRenderingSableSubLevel = false;
    }
}

