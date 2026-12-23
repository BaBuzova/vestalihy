package com.vestalihy.block;

import net.minecraft.resources.ResourceLocation;

/**
 * Типы прицелов и их текстуры.
 * 4K разрешающая способность (3840x2160).
 * Чёткое разделение:
 * - Vignette (фон/маска/виньетка): рисуется во весь экран.
 * - Reticle (прицельная сетка): накладывается поверх виньетки, изменяется/масштабируется при зуме.
 */
public enum ScopeType {
    USSR("vignette_sosnau", "optics_sosnau_reticley", "optics_sosnau_night_reticle",
            "termal_sosnau_v1_overlay", "termal_sosnau_v2-3_overlay",
            "termal_setka_v1", "termal_setka_v2_tv", "termal_setka_v3_tv", 1920, 1080),
    COMMANDER("termal_sosnau_v1_overlay", "termal_setka_v1", null,
            "termal_sosnau_v1_overlay", "termal_sosnau_v2-3_overlay",
            "termal_setka_v1", "termal_setka_v2_tv", "termal_setka_v3_tv", 1920, 1080),
    GERMANY("vignette_default", "optics_ge_reticle", null,
            "nato_overlay_tv", "nato_overlay_tv",
            "termal_ge_tv", "termal_ge_tv", "termal_ge_tv", 1920, 1080),
    CHINA("vignette_default", "optics_china_reticle", null,
            "china_overlay_tv", "china_overlay_tv",
            "termal_china_tv", "termal_china_tv", "termal_china_tv", 1920, 1080),
    NATO("vignette_default", "optics_nato_reticle", null,
            "nato_overlay_tv", "nato_overlay_tv",
            "termal_nato_v1_tv", "termal_nato_v2_tv", "termal_nato_v2_tv", 1920, 1080),
    BTR("vignette_btr", "btr_reticle", null,
            "vignette_btr", "vignette_btr",
            null, null, null, 1920, 1080),
    PERISCOPE("periscope", null, null,
            "periscope", "periscope",
            null, null, null, 1280, 720);

    private final String opticsVignette;
    private final String opticsReticle;
    private final String opticsReticleNight;
    private final String thermalVignetteLvl1;
    private final String thermalVignetteLvl2;
    private final String thermalReticleLvl1;
    private final String thermalReticleLvl2;
    private final String thermalReticleLvl3;
    private final int textureWidth;
    private final int textureHeight;

    ScopeType(String opticsVignette, String opticsReticle, String opticsReticleNight,
              String thermalVignetteLvl1, String thermalVignetteLvl2,
              String thermalReticleLvl1, String thermalReticleLvl2, String thermalReticleLvl3,
              int textureWidth, int textureHeight) {
        this.opticsVignette = opticsVignette;
        this.opticsReticle = opticsReticle;
        this.opticsReticleNight = opticsReticleNight;
        this.thermalVignetteLvl1 = thermalVignetteLvl1;
        this.thermalVignetteLvl2 = thermalVignetteLvl2;
        this.thermalReticleLvl1 = thermalReticleLvl1;
        this.thermalReticleLvl2 = thermalReticleLvl2;
        this.thermalReticleLvl3 = thermalReticleLvl3;
        this.textureWidth = textureWidth;
        this.textureHeight = textureHeight;
    }

    public int getTextureWidth() {
        return textureWidth;
    }

    public int getTextureHeight() {
        return textureHeight;
    }

    /**
     * Фоновое изображение / виньетка (рисуется во весь экран).
     */
    public ResourceLocation getVignetteTexture(boolean thermal, int zoomIndex) {
        String name;
        if (thermal || this == COMMANDER) {
            name = zoomIndex >= 2 ? thermalVignetteLvl2 : thermalVignetteLvl1;
        } else {
            name = opticsVignette;
        }
        if (name == null) {
            return null;
        }
        return ResourceLocation.fromNamespaceAndPath("vestalihy", "textures/gui/" + name + ".png");
    }

    /**
     * Прицельная сетка, накладываемая поверх виньетки.
     */
    public ResourceLocation getReticleTexture(boolean thermal, int zoomIndex, boolean night) {
        String name;
        if (thermal || this == COMMANDER) {
            name = switch (zoomIndex) {
                case 3 -> thermalReticleLvl3;
                case 2 -> thermalReticleLvl2;
                default -> thermalReticleLvl1;
            };
        } else {
            name = (night && opticsReticleNight != null) ? opticsReticleNight : opticsReticle;
        }
        if (name == null) {
            return null;
        }
        return ResourceLocation.fromNamespaceAndPath("vestalihy", "textures/gui/" + name + ".png");
    }

    /**
     * Масштаб оптической сетки:
     * - БТР: всегда 100% размер (сетка не уменьшается).
     * - Базовый FOV (zoomIndex == 1): уменьшена вдвое (1.0 / 2.0 = 0.5f).
     * - Зум 1 раз и более (zoomIndex >= 2): 100% размер (1.0f).
     */
    public float getOpticsReticleScale(int zoomIndex) {
        if (this == BTR || zoomIndex >= 2) {
            return 1.0f;
        }
        return 1.0f / 2.0f;
    }

    public String getSerializedName() {
        return this.name().toLowerCase();
    }
}

