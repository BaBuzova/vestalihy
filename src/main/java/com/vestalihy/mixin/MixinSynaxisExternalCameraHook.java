/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Pseudo
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package com.vestalihy.mixin;

import com.vestalihy.client.AimingHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets={"com.verr1.synaxis.foundation.camera.client.ExternalCameraHook"}, remap=false)
public class MixinSynaxisExternalCameraHook {
    @Inject(method={"disableSynaxisCameraTransform"}, at={@At(value="HEAD")}, cancellable=true, remap=false, require=0, expect=0)
    private static void vestalihy$onDisableTransform(CallbackInfoReturnable<Boolean> callbackInfoReturnable) {
        if (AimingHandler.isAiming()) {
            callbackInfoReturnable.setReturnValue(true);
        }
    }
}

