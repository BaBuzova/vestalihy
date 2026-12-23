package com.vestalihy.client.render;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import org.slf4j.Logger;

/**
 * Выделенные «белые» шейдеры тепловизора: подменяются через MixinRenderSystem
 * для шейдеров сущностей и частиц, когда тепловизор активен.
 * Игнорируют лайтмап мира (он затемнён MixinLightTexture) — объект «горячий»
 * независимо от освещения.
 */
public final class ThermalShaders {
    private static ShaderInstance entityWhite;
    private static ShaderInstance particleWhite;

    private ThermalShaders() {
    }

    public static void register(RegisterShadersEvent event) throws IOException {
        event.registerShader(
                new ShaderInstance(
                        event.getResourceProvider(),
                        ResourceLocation.fromNamespaceAndPath("vestalihy", "thermal_entity_white"),
                        DefaultVertexFormat.NEW_ENTITY
                ),
                loaded -> {
                    entityWhite = loaded;
                }
        );
        event.registerShader(
                new ShaderInstance(
                        event.getResourceProvider(),
                        ResourceLocation.fromNamespaceAndPath("vestalihy", "thermal_particle_white"),
                        DefaultVertexFormat.PARTICLE
                ),
                loaded -> {
                    particleWhite = loaded;
                }
        );
    }

    /**
     * Белый шейдер для подмены по имени ванильного шейдера; null — подмена не нужна.
     */
    public static ShaderInstance whiteFor(String name) {
        if (name == null) {
            return null;
        }
        if (name.startsWith("rendertype_entity_") || name.startsWith("entity_")) {
            return entityWhite;
        }
        if (name.equals("particle")) {
            return particleWhite;
        }
        return null;
    }
}
