/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.VertexBuffer
 *  net.minecraft.client.renderer.LevelRenderer
 *  net.minecraft.client.renderer.ShaderInstance
 *  org.joml.Matrix4f
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Redirect
 */
package com.vestalihy.mixin;

import com.mojang.blaze3d.vertex.VertexBuffer;
import com.vestalihy.client.AimingHandler;
import com.vestalihy.client.render.SableThermalRenderTrigger;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.ShaderInstance;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={LevelRenderer.class})
public abstract class MixinLevelRenderer {
    @Redirect(method={"renderSky"}, at=@At(value="INVOKE", target="Lcom/mojang/blaze3d/vertex/VertexBuffer;drawWithShader(Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;Lnet/minecraft/client/renderer/ShaderInstance;)V"))
    private void onDrawSkyBuffers(VertexBuffer vertexBuffer, Matrix4f matrix4f, Matrix4f matrix4f2, ShaderInstance shaderInstance) {
        if (!AimingHandler.isThermalVisionActive()) {
            vertexBuffer.drawWithShader(matrix4f, matrix4f2, shaderInstance);
        }
    }

    @Inject(method={"renderSky"}, at=@At(value="HEAD"))
    private void onRenderSkyHead(CallbackInfo callbackInfo) {
        // Побелка position_tex (солнце/луна) активна только внутри renderSky —
        // GUI использует тот же шейдер и должен оставаться обычным.
        if (AimingHandler.isThermalVisionActive()) {
            SableThermalRenderTrigger.isRenderingSkyBodies = true;
        }
    }

    @Inject(method={"renderSky"}, at=@At(value="RETURN"))
    private void onRenderSkyReturn(CallbackInfo callbackInfo) {
        SableThermalRenderTrigger.isRenderingSkyBodies = false;
    }
}

