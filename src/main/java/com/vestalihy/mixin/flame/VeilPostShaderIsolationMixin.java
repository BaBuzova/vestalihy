package com.vestalihy.mixin.flame;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import foundry.veil.api.client.render.shader.processor.ShaderPreProcessor;
/** Screen-space passes must never write Veil terrain albedo/normal attachments. */
@Mixin(targets="foundry.veil.impl.client.render.dynamicbuffer.DynamicBufferProcessor",remap=false)
public class VeilPostShaderIsolationMixin {
 @Inject(method="modify",at=@At("HEAD"),cancellable=true)
 private void vestalihy$screenPass(ShaderPreProcessor.Context context,@Coerce Object tree,CallbackInfo ci){
  if(context instanceof ShaderPreProcessor.MinecraftContext mc){String name=mc.shaderInstance();if(name.equals("vestalihy:world_explosion") || name.equals("vestalihy:light_buffers") || name.equals("vestalihy:exhaust_smoke"))ci.cancel();}
 }
}
