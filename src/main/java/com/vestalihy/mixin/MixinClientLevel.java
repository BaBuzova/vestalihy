/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.multiplayer.ClientLevel
 *  net.minecraft.world.phys.Vec3
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package com.vestalihy.mixin;

import com.vestalihy.client.AimingHandler;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={ClientLevel.class})
public abstract class MixinClientLevel {
    @Inject(method={"getSkyColor"}, at={@At(value="HEAD")}, cancellable=true)
    private void onGetSkyColor(Vec3 vec3, float f, CallbackInfoReturnable<Vec3> callbackInfoReturnable) {
        if (AimingHandler.isThermalVisionActive()) {
            callbackInfoReturnable.setReturnValue(Vec3.ZERO);
        }
    }

    @Inject(method={"getStarBrightness"}, at={@At(value="HEAD")}, cancellable=true)
    private void onGetStarBrightness(float f, CallbackInfoReturnable<Float> callbackInfoReturnable) {
        if (AimingHandler.isThermalVisionActive()) {
            callbackInfoReturnable.setReturnValue(Float.valueOf(0.0f));
        }
    }
}

