package com.vestalihy.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.vestalihy.client.AimingHandler;
import com.vestalihy.client.render.SableHeatSystem;
import com.vestalihy.client.render.SableThermalRenderTrigger;
import dev.ryanhcode.sable.sublevel.ClientSubLevel;
import dev.ryanhcode.sable.sublevel.render.dispatcher.FancySubLevelRenderDispatcher;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = {FancySubLevelRenderDispatcher.class}, remap = false)
public abstract class MixinFancySubLevelRenderDispatcher {
    private static boolean vestalihy$loggedPath;

    @Inject(method = "renderSectionLayer", at = @At("HEAD"))
    private void onRenderSectionLayerHead(Iterable<ClientSubLevel> sublevels, RenderType renderType, ShaderInstance shader,
                                          double cameraX, double cameraY, double cameraZ,
                                          Matrix4f modelView, Matrix4f projection, float partialTicks, CallbackInfo ci) {
        if (AimingHandler.isThermalVisionActive()) {
            SableThermalRenderTrigger.isRenderingSableSubLevel = true;
            if (!vestalihy$loggedPath) {
                vestalihy$loggedPath = true;
            }
        }
    }
}
