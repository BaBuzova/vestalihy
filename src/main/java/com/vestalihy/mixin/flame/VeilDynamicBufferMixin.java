package com.vestalihy.mixin.flame;
import foundry.veil.api.client.render.dynamicbuffer.DynamicBufferType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(value=foundry.veil.impl.client.render.dynamicbuffer.DynamicBufferManager.class,remap=false)
public class VeilDynamicBufferMixin {
 @Inject(method="getBufferTexture",at=@At("HEAD"),cancellable=true)
 private void vestalihy$actualBuffer(DynamicBufferType type,CallbackInfoReturnable<Integer> ci){int texture=com.vestalihy.flame.VeilLightBuffers.texture(type);if(texture!=0)ci.setReturnValue(texture);}
}
