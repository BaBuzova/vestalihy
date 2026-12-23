package com.vestalihy.client.render;

import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

/**
 * Гео-модели «Вербы» для GeckoLib (только летящая ракета; предметы в инвентаре/руках
 * рендерятся обычными Java-моделями, как у Тубусов).
 * Путь: assets/vestalihy/geo/item/verba_rocket.geo.json (Blockbench, Bedrock 1.12.0).
 */
public final class VerbaModels {
    /** Ракета 9М340 — текстура textures/entity/verba_rocket.png. */
    public static final GeoModel<com.vestalihy.entity.VerbaRocketEntity> VERBA_ROCKET = new RocketModel();

    private static ResourceLocation rl(String path) {
        return ResourceLocation.fromNamespaceAndPath("vestalihy", path);
    }

    public static final class RocketModel extends GeoModel<com.vestalihy.entity.VerbaRocketEntity> {
        @Override
        public ResourceLocation getModelResource(com.vestalihy.entity.VerbaRocketEntity animatable) {
            return rl("geo/item/verba_rocket.geo.json");
        }

        @Override
        public ResourceLocation getTextureResource(com.vestalihy.entity.VerbaRocketEntity animatable) {
            return rl("textures/entity/verba_rocket.png");
        }

        @Override
        public ResourceLocation getAnimationResource(com.vestalihy.entity.VerbaRocketEntity animatable) {
            return rl("animations/item/verba_rocket.animation.json");
        }
    }

    private VerbaModels() {}
}
