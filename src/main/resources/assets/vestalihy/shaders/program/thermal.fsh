#version 150

uniform sampler2D DiffuseSampler;
uniform vec2 InSize;
uniform float Time;

in vec2 texCoord;

out vec4 fragColor;

void main() {
    vec2 uv = texCoord;
    vec4 sceneColor = texture(DiffuseSampler, uv);

    // Arcon-style high-contrast White-Hot mapping.
    float lum = dot(sceneColor.rgb, vec3(0.299, 0.587, 0.114));
    float thermalContrast = smoothstep(0.04, 0.65, lum);
    float glow = max(0.0, lum - 0.70) * 2.5;
    vec3 thermalColor = vec3(thermalContrast * 2.5 + glow);

    // Microbolometer grain and non-uniformity correction stripes.
    float grain = fract(sin(dot(uv * 1200.0 + Time * 22.0, vec2(127.1, 311.7))) * 43758.5453);
    thermalColor += (grain - 0.5) * 0.07;
    thermalColor += sin(uv.y * 550.0) * 0.025;
    thermalColor += sin(uv.x * 480.0) * 0.012;

    // Slowly moving NUC refresh line.
    float sweepPos = fract(Time * 0.04);
    float sweepLine = smoothstep(sweepPos - 0.005, sweepPos, uv.y)
                    - smoothstep(sweepPos, sweepPos + 0.005, uv.y);
    thermalColor += sweepLine * 0.08;

    // Sensor scanlines and square optical vignette.
    thermalColor -= sin(uv.y * 600.0) * 0.04;
    vec2 vignetteUv = abs(uv - 0.5) * 2.0;
    float vignette = 1.0 - pow(max(vignetteUv.x, vignetteUv.y), 3.0) * 0.6;
    thermalColor *= vignette;

    fragColor = vec4(clamp(thermalColor, 0.0, 1.0), sceneColor.a);
}