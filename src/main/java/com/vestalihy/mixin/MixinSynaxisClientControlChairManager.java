/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Pseudo
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package com.vestalihy.mixin;

import com.vestalihy.client.AimingHandler;
import com.vestalihy.client.Keybinds;
import java.lang.reflect.Constructor;
import java.lang.reflect.Executable;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets={"com.verr1.synaxis.foundation.input.ClientControlChairManager"}, remap=false)
public class MixinSynaxisClientControlChairManager {
    @Inject(method={"isViewLockActive"}, at={@At(value="HEAD")}, cancellable=true, remap=false, require=0, expect=0)
    private static void vestalihy$onIsViewLockActive(CallbackInfoReturnable<Boolean> callbackInfoReturnable) {
        if (AimingHandler.isAiming() && AimingHandler.isCommanderScope()) {
            callbackInfoReturnable.setReturnValue(false);
        }
    }

    @Inject(method={"shouldCancelMouseTurn"}, at={@At(value="HEAD")}, cancellable=true, remap=false, require=0, expect=0)
    private static void vestalihy$onShouldCancelMouseTurn(CallbackInfoReturnable<Boolean> callbackInfoReturnable) {
        if (AimingHandler.isAiming() && AimingHandler.isCommanderScope()) {
            callbackInfoReturnable.setReturnValue(false);
        }
    }

    @Inject(method={"shouldOverrideMountedCamera"}, at={@At(value="HEAD")}, cancellable=true, remap=false, require=0, expect=0)
    private static void vestalihy$onShouldOverrideMountedCamera(CallbackInfoReturnable<Boolean> callbackInfoReturnable) {
        if (AimingHandler.isAiming()) {
            callbackInfoReturnable.setReturnValue(false);
        }
    }

    @Inject(method={"shouldOwnCameraRotation"}, at={@At(value="HEAD")}, cancellable=true, remap=false, require=0, expect=0)
    private static void vestalihy$onShouldOwnCameraRotation(CallbackInfoReturnable<Boolean> callbackInfoReturnable) {
        if (AimingHandler.isAiming()) {
            callbackInfoReturnable.setReturnValue(false);
        }
    }

    @Inject(method={"shouldCaptureLook"}, at={@At(value="HEAD")}, cancellable=true, remap=false, require=0, expect=0)
    private static void vestalihy$onShouldCaptureLook(CallbackInfoReturnable<Boolean> callbackInfoReturnable) {
        if (AimingHandler.isAiming()) {
            callbackInfoReturnable.setReturnValue(false);
        }
    }

    @Inject(method={"isReservedKey"}, at={@At(value="HEAD")}, cancellable=true, remap=false, require=0, expect=0)
    private static void vestalihy$onIsReservedKey(int n, int n2, CallbackInfoReturnable<Boolean> callbackInfoReturnable) {
        if (AimingHandler.isAiming()) {
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft.options.keyShift.matches(n, n2)) {
                callbackInfoReturnable.setReturnValue(true);
                return;
            }
            if (Keybinds.THERMAL_VISION_KEY.matches(n, n2)) {
                callbackInfoReturnable.setReturnValue(true);
                return;
            }
            if (Keybinds.LAUNCH_PTUR_KEY.matches(n, n2)) {
                callbackInfoReturnable.setReturnValue(true);
                return;
            }
            if (Keybinds.RANGE_FINDER_KEY.matches(n, n2)) {
                callbackInfoReturnable.setReturnValue(true);
                return;
            }
            if (Keybinds.CYCLE_OPTICS_KEY.matches(n, n2)) {
                callbackInfoReturnable.setReturnValue(true);
                return;
            }
            if (Keybinds.RETICLE_COLOR_KEY.matches(n, n2)) {
                callbackInfoReturnable.setReturnValue(true);
                return;
            }
            if (Keybinds.CONTROL_UP.matches(n, n2) || Keybinds.CONTROL_DOWN.matches(n, n2) || Keybinds.CONTROL_LEFT.matches(n, n2) || Keybinds.CONTROL_RIGHT.matches(n, n2)) {
                callbackInfoReturnable.setReturnValue(true);
                return;
            }
        }
    }
}

