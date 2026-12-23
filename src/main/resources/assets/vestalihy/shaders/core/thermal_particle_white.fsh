#version 150
uniform sampler2D Sampler0;
uniform vec4 ColorModulator;

in vec2 texCoord0;
in vec4 vertexColor;
out vec4 fragColor;

void main() {
    vec4 sprite = texture(Sampler0, texCoord0);
    if (sprite.a < 0.10) discard;

    // Unlike the old unconditional vec3(1), neutral smoke must not be hot.
    // Flame chroma is tested here while the actual source texture still exists,
    // NOT on the already-grayscale output of the full-screen thermal pass.
    vec3 pigment = sprite.rgb * vertexColor.rgb;
    float luma = dot(pigment, vec3(0.2126, 0.7152, 0.0722));
    float warmFire = smoothstep(0.16, 0.47, pigment.r - pigment.b)
                   * smoothstep(0.04, 0.22, pigment.g - pigment.b)
                   * smoothstep(0.22, 0.46, pigment.r);
    float soulFire = smoothstep(0.16, 0.42, pigment.b - pigment.r)
                   * smoothstep(0.04, 0.22, pigment.g - pigment.r)
                   * smoothstep(0.24, 0.48, pigment.b);
    float flame = max(warmFire, soulFire);
    float cold = 0.15 + 0.31 * clamp(luma, 0.0, 1.0);
    float intensity = mix(cold, 0.88 + 0.10 * luma, flame);
    fragColor = vec4(vec3(intensity), sprite.a * vertexColor.a * ColorModulator.a);
}
