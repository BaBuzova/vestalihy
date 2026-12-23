#version 150

uniform sampler2D Sampler0;
uniform vec4 ColorModulator;

in vec4 vertexColor;
in vec2 texCoord0;

out vec4 fragColor;

void main() {
    vec4 tex = texture(Sampler0, texCoord0);
    if (tex.a < 0.1) discard;

    // Identical cold-surface mapping to the existing Sable thermal shader.
    // Distinct from hot living entities, and independent of in-game lightmap.
    // Sable uses the block texture itself, not dark lighting/AO encoded in
    // the vertex RGB. Applying that multiplier would recreate the bug.
    float luma = dot(tex.rgb, vec3(0.2126, 0.7152, 0.0722));
    float base = luma * 0.5 + 0.55;
    float cold = base * 0.44;
    // The technical BER buffer adapter encodes per-object heat in green,
    // with (red=1, blue=0) as a marker.  No per-pixel heat lookup or GL state.
    float marked = step(0.98, vertexColor.r) * (1.0 - step(0.02, vertexColor.b));
    float heat = marked * vertexColor.g;
    float temperature = mix(cold, min(1.0, base * 1.42), heat);
    fragColor = vec4(vec3(clamp(temperature, 0.0, 1.0)),
                     tex.a * vertexColor.a * ColorModulator.a);
}
