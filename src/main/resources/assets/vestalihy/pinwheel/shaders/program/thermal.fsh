#version 150

uniform sampler2D DiffuseSampler;
uniform vec2 InSize;

in vec2 texCoord;

out vec4 fragColor;

uniform float Time;

float rand(vec2 co) {
    return fract(sin(dot(co + Time, vec2(12.9898, 78.233))) * 43758.5453);
}

void main() {
    // Лёгкая пикселизация 1.1 — едва заметная, картинка почти нативная.
    float pixelScale = 1.1;
    vec2 pixCoord = floor(texCoord * (InSize / pixelScale)) / (InSize / pixelScale);

    // Blur: усредняем 3x3 соседних пикселей вокруг пиксельной координаты
    vec2 texelSize = pixelScale / InSize;
    vec3 blurred = vec3(0.0);
    for (float x = -1.0; x <= 1.0; x++) {
        for (float y = -1.0; y <= 1.0; y++) {
            blurred += texture(DiffuseSampler, pixCoord + vec2(x, y) * texelSize).rgb;
        }
    }
    blurred /= 9.0;

    // Calculate basic luminance
    float luma = dot(blurred, vec3(0.2126, 0.7152, 0.0722));

    // Серый фон: лайтмап мира затемнён (MixinLightTexture ×0.15), мир не
    // добирается до порога «горячего» — серый держим видимым.
    float backgroundLuma = pow(luma, 0.6) * 0.5;
    vec3 baseColor = vec3(backgroundLuma);

    // «Горячие» объекты: сущности/персонажи — через зарезервированную яркую
    // ячейку лайтмапа (block 15 + sky 15), частицы выхлопа — FULL_BRIGHT туда же,
    // Sable — через выделенный шейдер (ч/б детали). Остальное — серый фон.
    // Горячие пиксели показываем цветом кадра (Sable — ч/б детали, сущности — белый).
    float heat = smoothstep(0.55, 0.75, luma);

    // Combine base and heat (hot objects show their bright frame color)
    vec3 finalColor = mix(baseColor, blurred, heat);

    // Add light dynamic noise (animated film grain)
    float noise = (rand(pixCoord) - 0.5) * 0.03;
    finalColor += noise;

    // Scanlines effect (old TV)
    float scanline = sin(texCoord.y * InSize.y * 1.5) * 0.1 + 0.9;
    finalColor *= scanline;

    // Vignette for more "optics" feel
    float dist = distance(texCoord, vec2(0.5));
    finalColor *= smoothstep(0.8, 0.4, dist);

    fragColor = vec4(finalColor, 1.0);
}
