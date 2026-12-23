#version 150

uniform sampler2D Sampler0;

uniform vec4 ColorModulator;

in float vertexDistance;
in vec4 vertexColor;
in vec4 lightMapColor;
in vec4 overlayColor;
in vec2 texCoord0;

out vec4 fragColor;

void main() {
    vec4 color = texture(Sampler0, texCoord0);
    if (color.a < 0.1) {
        discard;
    }
    // Тепловизор: ч/б яркость текстуры, растянутая в «горячую» зону —
    // тот же способ, что у Sable: детали видны, цвет не просвечивает.
    // Лайтмап (lightMapColor) и направление света игнорируются.
    float luma = dot(color.rgb, vec3(0.2126, 0.7152, 0.0722));
    vec3 thermal = vec3(luma) * 0.5 + vec3(0.55);
    // The CELKA flag renderer tags cloth vertices with alpha=0.625. Treat
    // this as a *material* marker (not transparency), using the same cold
    // baseline as regular Sable blocks. Living entities keep their original
    // white-hot path, textures and overlay entirely unchanged.
    float flagCloth = 1.0 - step(0.015, abs(vertexColor.a - 0.625));
    // Preserve pattern-layer dye contrast. Vanilla banner atlases encode the
    // pattern shape in alpha and its dye in the vertex RGB, not texture RGB.
    // CELKA's precomposed flag uses vertex RGB=white and already bakes dyes in.
    vec3 clothPigment = clamp(color.rgb * vertexColor.rgb, 0.0, 1.0);
    float clothLuma = dot(clothPigment, vec3(0.2126, 0.7152, 0.0722));
    float coldCloth = (clothLuma * 0.5 + 0.55) * 0.44;
    thermal = mix(thermal, vec3(coldCloth), flagCloth);

    // Standard humanoid armor has a distinct thermal response: warmer than
    // the surrounding environment but visibly cooler than exposed skin.
    // The 206/255 tag is written only by CelkaArmorThermalMixin when thermal
    // vision is active. It is NOT an opacity value.
    float armorMaterial = 1.0 - step(0.012, abs(vertexColor.a - (206.0 / 255.0)));
    float armorLuma = dot(clamp(color.rgb * vertexColor.rgb, 0.0, 1.0),
            vec3(0.2126, 0.7152, 0.0722));
    // Retain texture and dye details; a dark armor texture is no longer black.
    // Armor output: ~0.08...0.12; original living-entity output: ~0.55...1.0.
    // Darker than the previous tuning so armor is clearly separated from body heat.
    float armorTemperature = 0.08 + armorLuma * 0.04;
    thermal = mix(thermal, vec3(armorTemperature), armorMaterial);

    // Only modded technical BlockEntityRenderer geometry is tagged 128/255.
    // Use the EXACT cold thermal coefficient used by Sable geometry:
    // (texture luminance * 0.5 + 0.55) * 0.44.  This keeps machinery visible
    // even when its decorative albedo is dark, without marking it hot.
    // Independent of normal scene lighting or the lightmap's reserved cells.
    float technicalCold = 1.0 - step(0.014, abs(vertexColor.a - (128.0 / 255.0)));
    float technicalLuma = dot(color.rgb,
            vec3(0.2126, 0.7152, 0.0722));
    float technicalBase = technicalLuma * 0.5 + 0.55;
    float coldTechnical = technicalBase * 0.44;
    float technicalHeat = clamp(vertexColor.g, 0.0, 1.0);
    float technicalTemperature = mix(coldTechnical,
            min(1.0, technicalBase * 1.42), technicalHeat);
    thermal = mix(thermal, vec3(technicalTemperature), technicalCold);

    float marker = max(max(flagCloth, technicalCold), armorMaterial);
    float alpha = color.a * mix(vertexColor.a, 1.0, marker);
    fragColor = vec4(clamp(thermal, 0.0, 1.0), alpha * ColorModulator.a);
}
