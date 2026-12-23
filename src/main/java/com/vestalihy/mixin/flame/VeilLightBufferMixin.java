package com.vestalihy.mixin.flame;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(value=foundry.veil.api.client.render.light.renderer.LightRenderer.class,remap=false)
public class VeilLightBufferMixin {
 @Inject(method="render",at=@At("HEAD"),cancellable=true)
 private void vestalihy$prepare(CallbackInfoReturnable<Boolean> ci){if(!com.vestalihy.flame.VeilLightBuffers.begin())ci.setReturnValue(false);}
 @Inject(method="render",at=@At("RETURN"))
 private void vestalihy$finish(CallbackInfoReturnable<Boolean> ci){com.vestalihy.flame.VeilLightBuffers.end();}
}
