package com.vestalihy.mixin;

import com.vestalihy.client.AimingHandler;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.renderer.LightTexture;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Тепловизор: в тепловом режиме лайтмап затемняется (×0.15) — весь мир
 * (включая Sodium-терраин, который семплирует эту же текстуру) становится
 * тёмным и в пост-шейдере выглядит серым; яркие пиксели (песок, шерсть)
 * больше не светятся — их яркость обнуляется затемнением.
 *
 * НЕ затемняются зарезервированные ячейки (обе ориентации осей): в них
 * форсируются сущности (block 15 + sky 15 через MixinEntityRenderer) и
 * «горячие» частицы (FULL_BRIGHT) — они остаются яркими и светятся белым.
 */
@Mixin(value = {LightTexture.class})
public abstract class MixinLightTexture {

    @Shadow
    @Final
    private NativeImage lightPixels;

    @Inject(method = {"updateLightTexture(F)V"},
            at = {@At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/texture/DynamicTexture;upload()V")})
    private void vestalihy$thermalDarkenLightmap(CallbackInfo callbackInfo) {
        if (!AimingHandler.isThermalVisionActive()) {
            return;
        }
        for (int x = 0; x < 16; ++x) {
            for (int y = 0; y < 16; ++y) {
                // Зарезервированные ячейки сущностей/горячих частиц — не затемнять.
                if (x == 15 && (y == 15 || y == 0)) {
                    continue;
                }
                int px = this.lightPixels.getPixelRGBA(x, y);
                int a = (px >>> 24) & 0xFF;
                int r = (int) ((px & 0xFF) * 0.15f);
                int g = (int) ((px >> 8 & 0xFF) * 0.15f);
                int b = (int) ((px >> 16 & 0xFF) * 0.15f);
                this.lightPixels.setPixelRGBA(x, y, (a << 24) | (b << 16) | (g << 8) | r);
            }
        }
    }
}
