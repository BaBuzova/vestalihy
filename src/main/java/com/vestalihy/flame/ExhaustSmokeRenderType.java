package com.vestalihy.flame;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.renderer.texture.TextureManager;

/** Continuous soft smoke density instead of magnified sixteen-pixel silhouettes. */
public final class ExhaustSmokeRenderType {
    public static final ParticleRenderType INSTANCE=new ParticleRenderType(){
        @Override public BufferBuilder begin(Tesselator tessellator,TextureManager textures){
            RenderSystem.depthMask(false);RenderSystem.enableBlend();RenderSystem.defaultBlendFunc();
            RenderSystem.setShader(FlameShaders::getExhaustSmokeShader);
            return tessellator.begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.PARTICLE);
        }
        @Override public String toString(){return "VESTALIHY_EXHAUST_SMOKE";}
    };
    private ExhaustSmokeRenderType(){}
}
