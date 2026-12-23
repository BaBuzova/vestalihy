package com.vestalihy.mixin;

import com.mojang.logging.LogUtils;
import com.vestalihy.client.AimingHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={MouseHandler.class})
public class MixinMouseHandler {
    @Inject(method={"turnPlayer"}, at={@At(value="HEAD")}, cancellable=true)
    private void vestalihy$onTurnPlayer(CallbackInfo callbackInfo) {
    }

    @Inject(method={"turnPlayer"}, at={@At(value="TAIL")})
    private void vestalihy$onTurnPlayerTail(CallbackInfo callbackInfo) {
        if (AimingHandler.isAiming()) {
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft.player != null) {
                if (AimingHandler.getActivePeriscope() != null) {
                    AimingHandler.clampRotation(minecraft.player);
                } else if (AimingHandler.isCommanderScope()) {
                    AimingHandler.clampCommanderPitch(minecraft.player);
                }
            }
        }
    }

    @Inject(method={"onScroll"}, at={@At(value="HEAD")}, cancellable=true)
    private void vestalihy$onScroll(long l, double d, double d2, CallbackInfo callbackInfo) {
        Minecraft minecraft = Minecraft.getInstance();
        if (AimingHandler.isAiming() && minecraft.screen == null) {
            AimingHandler.handleMouseScrollDirect(d2);
            callbackInfo.cancel();
        }
    }
}
