package com.vestalihy.flame;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import java.io.IOException;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;

@EventBusSubscriber(modid = "vestalihy", bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class FlameShaders {
    private static ShaderInstance worldExplosionShader;
    public static ShaderInstance getWorldExplosionShader(){return worldExplosionShader;}
    private static ShaderInstance lightBufferShader;
    public static ShaderInstance getLightBufferShader(){return lightBufferShader;}
    private static ShaderInstance exhaustSmokeShader;
    public static ShaderInstance getExhaustSmokeShader(){return exhaustSmokeShader;}

    @SubscribeEvent
    public static void registerShaders(RegisterShadersEvent event) throws IOException {
        event.registerShader(new ShaderInstance(event.getResourceProvider(), "vestalihy:world_explosion",DefaultVertexFormat.POSITION_TEX),shader->worldExplosionShader=shader);
        event.registerShader(new ShaderInstance(event.getResourceProvider(), "vestalihy:light_buffers", DefaultVertexFormat.POSITION_TEX), shader -> lightBufferShader=shader);
        event.registerShader(new ShaderInstance(event.getResourceProvider(), "vestalihy:exhaust_smoke", DefaultVertexFormat.PARTICLE),shader->exhaustSmokeShader=shader);
    }
}
