package com.vestalihy.client.render;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import org.slf4j.Logger;

/** Dedicated shader used only while drawing Sable chunk geometry in thermal mode. */
public final class SableThermalShader {
    private static ShaderInstance shader;

    private SableThermalShader() {
    }

    public static void register(RegisterShadersEvent event) throws IOException {
        event.registerShader(
                new ShaderInstance(
                        event.getResourceProvider(),
                        ResourceLocation.fromNamespaceAndPath("vestalihy", "sable_thermal_white"),
                        DefaultVertexFormat.BLOCK
                ),
                loaded -> {
                    shader = loaded;
                }
        );
    }

    public static ShaderInstance get() {
        return shader;
    }
}