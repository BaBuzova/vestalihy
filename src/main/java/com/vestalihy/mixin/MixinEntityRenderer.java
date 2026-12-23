/*
 * Decompiled with CFR 0.152.
 *
 * Could not load the following classes:
 *  net.minecraft.client.renderer.entity.EntityRenderer
 *  net.minecraft.core.BlockPos
 *  net.minecraft.world.entity.Entity
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package com.vestalihy.mixin;

import com.vestalihy.client.AimingHandler;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={EntityRenderer.class})
public abstract class MixinEntityRenderer<T extends Entity> {
    @Inject(method={"getBlockLightLevel"}, at={@At(value="HEAD")}, cancellable=true)
    protected void onGetBlockLightLevel(T t, BlockPos blockPos, CallbackInfoReturnable<Integer> callbackInfoReturnable) {
        // Тепловизор: ВСЕ сущности (мобы, ракеты, предметы) — в зарезервированную
        // яркую ячейку лайтмапа (15,15), которая не затемняется MixinLightTexture.
        if (AimingHandler.isThermalVisionActive()) {
            callbackInfoReturnable.setReturnValue(15);
        }
    }

    @Inject(method={"getSkyLightLevel"}, at={@At(value="HEAD")}, cancellable=true)
    protected void onGetSkyLightLevel(T t, BlockPos blockPos, CallbackInfoReturnable<Integer> callbackInfoReturnable) {
        // sky тоже 15 — ячейка (15,15) гарантированно.
        if (AimingHandler.isThermalVisionActive()) {
            callbackInfoReturnable.setReturnValue(15);
        }
    }
}
