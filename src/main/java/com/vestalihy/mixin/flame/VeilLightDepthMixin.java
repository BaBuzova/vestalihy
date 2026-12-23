package com.vestalihy.mixin.flame;
import foundry.veil.api.client.render.shader.texture.FramebufferSource;
import foundry.veil.api.client.render.shader.texture.ShaderTextureSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(value=FramebufferSource.class,remap=false)
public class VeilLightDepthMixin {
 @Inject(method="getId",at=@At("HEAD"),cancellable=true)
 private void vestalihy$geometryDepth(ShaderTextureSource.Context context,CallbackInfoReturnable<Integer> ci){
  var source=(FramebufferSource)(Object)this;
  int texture=com.vestalihy.flame.VeilLightBuffers.depthTexture();
  if(texture!=0 && source.depth() && source.name().toString().equals("minecraft:main"))ci.setReturnValue(texture);
 }
}
