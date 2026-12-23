#version 150

uniform sampler2D Sampler0;
uniform float CelkaV256ThermalVision;
in vec2 texCoord0;
in vec3 CelkaV256HeatPos;
in float CelkaVertexHeat;
out vec4 fragColor;

uniform vec4 CelkaFireUvRect0;
uniform vec4 CelkaFireUvRect1;
uniform vec4 CelkaFireUvRect2;
uniform vec4 CelkaFireUvRect3;
uniform vec4 CelkaFireUvRect4;
uniform vec4 CelkaFireUvRect5;

bool celkaInsideFireRect(vec2 uv, vec4 rect) {
    return rect.z > rect.x && uv.x >= rect.x && uv.x <= rect.z
            && uv.y >= rect.y && uv.y <= rect.w;
}

bool celkaVanillaFireSprite(vec2 uv) {
    return celkaInsideFireRect(uv, CelkaFireUvRect0)
        || celkaInsideFireRect(uv, CelkaFireUvRect1)
        || celkaInsideFireRect(uv, CelkaFireUvRect2)
        || celkaInsideFireRect(uv, CelkaFireUvRect3)
        || celkaInsideFireRect(uv, CelkaFireUvRect4)
        || celkaInsideFireRect(uv, CelkaFireUvRect5);
}


void main() {
    // Preserve the source material's coverage. Without this sample, fully
    // transparent texels in cutout/translucent Sable meshes become opaque
    // white quads and can cover a large part of the scene.
    vec4 tex = texture(Sampler0, texCoord0);
    if (tex.a <= 0.001) {
        discard;
    }
    float luma = dot(tex.rgb, vec3(0.2126, 0.7152, 0.0722));
    vec3 thermal = vec3(luma) * 0.5 + vec3(0.55);
    // Per-vertex thermal field interpolated across the block's triangles.
    float heat = clamp(CelkaVertexHeat, 0.0, 1.0);
    // A real thermal camera does not make cold camouflage white merely because
    // it has a bright diffuse albedo. Keep it distinctly below the hot channel.
    float vision = clamp(CelkaV256ThermalVision, 0.0, 1.0);
    thermal *= mix(1.0, mix(0.44, 1.42, heat), vision);
    // Native vanilla fire sprites on a Sable contraption represent actual
    // burning surfaces, never a cold dark texture. Preserve alpha/cutout.
    if (celkaVanillaFireSprite(texCoord0)) {
        float hotFire = min(1.0, 0.86 + 0.14 * luma);
        thermal = mix(thermal, vec3(hotFire), vision);
    }
    fragColor = vec4(clamp(thermal, 0.0, 1.0), tex.a);
}