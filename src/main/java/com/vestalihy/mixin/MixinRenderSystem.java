package com.vestalihy.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import com.vestalihy.client.AimingHandler;
import com.vestalihy.client.render.ThermalShaders;
import java.util.function.Supplier;
import net.minecraft.client.renderer.ShaderInstance;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Тепловизор: подменяем шейдеры сущностей и частиц на выделенные «белые»
 * в момент, когда RenderType/пайплайн частиц запрашивает их у RenderSystem.
 * Работает и с Sodium (терраин Sodium этот путь не проходит — мир остаётся
 * тёмным от затемнённого лайтмапа).
 */
@Mixin(value = {RenderSystem.class})
public abstract class MixinRenderSystem {

    @Inject(method = {"setShader(Ljava/util/function/Supplier;)V"}, at = {@At(value = "HEAD")}, cancellable = true)
    private static void vestalihy$thermalShaderSwap(Supplier<ShaderInstance> supplier, CallbackInfo callbackInfo) {
        if (!AimingHandler.isThermalVisionActive()) {
            return;
        }
        ShaderInstance current;
        try {
            current = supplier.get();
        } catch (Throwable ignored) {
            return;
        }
        if (current == null) {
            return;
        }
        ShaderInstance white = ThermalShaders.whiteFor(current.getName());
        if (white != null && white != current) {
            callbackInfo.cancel();
            RenderSystem.setShader(() -> white);
        }
    }
}
