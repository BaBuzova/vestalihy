#version 150

in vec3 Position;
in vec2 UV0;

uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
uniform vec3 ChunkOffset;

out vec2 texCoord0;
out vec3 CelkaV256HeatPos;
out float CelkaVertexHeat;

uniform float CelkaV256ThermalVision;
uniform float CelkaHeatEngineCount;
uniform vec4 CelkaV256HeatEngine0;
uniform vec4 CelkaV256HeatEngine1;
uniform vec4 CelkaV256HeatEngine2;
uniform vec4 CelkaV256HeatEngine3;
uniform vec4 CelkaV256HeatEngine4;
uniform vec4 CelkaV256HeatEngine5;
uniform vec4 CelkaV256HeatEngine6;
uniform vec4 CelkaV256HeatEngine7;
uniform vec4 CelkaV256HeatEngine8;
uniform vec4 CelkaV256HeatEngine9;
uniform vec4 CelkaV256HeatEngine10;
uniform vec4 CelkaV256HeatEngine11;
uniform vec4 CelkaV256HeatEngine12;
uniform vec4 CelkaV256HeatEngine13;
uniform vec4 CelkaV256HeatEngine14;
uniform vec4 CelkaV256HeatEngine15;
uniform vec4 CelkaV256HeatEngine16;
uniform vec4 CelkaV256HeatEngine17;
uniform vec4 CelkaV256HeatEngine18;
uniform vec4 CelkaV256HeatEngine19;
uniform vec4 CelkaV256HeatEngine20;
uniform vec4 CelkaV256HeatEngine21;
uniform vec4 CelkaV256HeatEngine22;
uniform vec4 CelkaV256HeatEngine23;
uniform vec4 CelkaV256HeatEngine24;
uniform vec4 CelkaV256HeatEngine25;
uniform vec4 CelkaV256HeatEngine26;
uniform vec4 CelkaV256HeatEngine27;
uniform vec4 CelkaV256HeatEngine28;
uniform vec4 CelkaV256HeatEngine29;
uniform vec4 CelkaV256HeatEngine30;
uniform vec4 CelkaV256HeatEngine31;
uniform vec4 CelkaV256HeatEngine32;
uniform vec4 CelkaV256HeatEngine33;
uniform vec4 CelkaV256HeatEngine34;
uniform vec4 CelkaV256HeatEngine35;
uniform vec4 CelkaV256HeatEngine36;
uniform vec4 CelkaV256HeatEngine37;
uniform vec4 CelkaV256HeatEngine38;
uniform vec4 CelkaV256HeatEngine39;
uniform vec4 CelkaV256HeatEngine40;
uniform vec4 CelkaV256HeatEngine41;
uniform vec4 CelkaV256HeatEngine42;
uniform vec4 CelkaV256HeatEngine43;
uniform vec4 CelkaV256HeatEngine44;
uniform vec4 CelkaV256HeatEngine45;
uniform vec4 CelkaV256HeatEngine46;
uniform vec4 CelkaV256HeatEngine47;
uniform vec4 CelkaV256HeatEngine48;
uniform vec4 CelkaV256HeatEngine49;
uniform vec4 CelkaV256HeatEngine50;
uniform vec4 CelkaV256HeatEngine51;
uniform vec4 CelkaV256HeatEngine52;
uniform vec4 CelkaV256HeatEngine53;
uniform vec4 CelkaV256HeatEngine54;
uniform vec4 CelkaV256HeatEngine55;
uniform vec4 CelkaV256HeatEngine56;
uniform vec4 CelkaV256HeatEngine57;
uniform vec4 CelkaV256HeatEngine58;
uniform vec4 CelkaV256HeatEngine59;
uniform vec4 CelkaV256HeatEngine60;
uniform vec4 CelkaV256HeatEngine61;
uniform vec4 CelkaV256HeatEngine62;
uniform vec4 CelkaV256HeatEngine63;
uniform vec4 CelkaV256HeatEngine64;
uniform vec4 CelkaV256HeatEngine65;
uniform vec4 CelkaV256HeatEngine66;
uniform vec4 CelkaV256HeatEngine67;
uniform vec4 CelkaV256HeatEngine68;
uniform vec4 CelkaV256HeatEngine69;
uniform vec4 CelkaV256HeatEngine70;
uniform vec4 CelkaV256HeatEngine71;
uniform vec4 CelkaV256HeatEngine72;
uniform vec4 CelkaV256HeatEngine73;
uniform vec4 CelkaV256HeatEngine74;
uniform vec4 CelkaV256HeatEngine75;
uniform vec4 CelkaV256HeatEngine76;
uniform vec4 CelkaV256HeatEngine77;
uniform vec4 CelkaV256HeatEngine78;
uniform vec4 CelkaV256HeatEngine79;
uniform vec4 CelkaV256HeatEngine80;
uniform vec4 CelkaV256HeatEngine81;
uniform vec4 CelkaV256HeatEngine82;
uniform vec4 CelkaV256HeatEngine83;
uniform vec4 CelkaV256HeatEngine84;
uniform vec4 CelkaV256HeatEngine85;
uniform vec4 CelkaV256HeatEngine86;
uniform vec4 CelkaV256HeatEngine87;
uniform vec4 CelkaV256HeatEngine88;
uniform vec4 CelkaV256HeatEngine89;
uniform vec4 CelkaV256HeatEngine90;
uniform vec4 CelkaV256HeatEngine91;
uniform vec4 CelkaV256HeatEngine92;
uniform vec4 CelkaV256HeatEngine93;
uniform vec4 CelkaV256HeatEngine94;
uniform vec4 CelkaV256HeatEngine95;

uniform vec4 CelkaHeatOcclusion0;
uniform vec4 CelkaHeatOcclusion1;
uniform vec4 CelkaHeatOcclusion2;
uniform vec4 CelkaHeatOcclusion3;
uniform vec4 CelkaHeatOcclusion4;
uniform vec4 CelkaHeatOcclusion5;
uniform vec4 CelkaHeatOcclusion6;
uniform vec4 CelkaHeatOcclusion7;
uniform vec4 CelkaHeatOcclusion8;
uniform vec4 CelkaHeatOcclusion9;
uniform vec4 CelkaHeatOcclusion10;
uniform vec4 CelkaHeatOcclusion11;
uniform vec4 CelkaHeatOcclusion12;
uniform vec4 CelkaHeatOcclusion13;
uniform vec4 CelkaHeatOcclusion14;
uniform vec4 CelkaHeatOcclusion15;
uniform vec4 CelkaHeatOcclusion16;
uniform vec4 CelkaHeatOcclusion17;
uniform vec4 CelkaHeatOcclusion18;
uniform vec4 CelkaHeatOcclusion19;
uniform vec4 CelkaHeatOcclusion20;
uniform vec4 CelkaHeatOcclusion21;
uniform vec4 CelkaHeatOcclusion22;
uniform vec4 CelkaHeatOcclusion23;


float celkaShielding(float exposure, vec3 toSurface) {
    // CPU has already averaged six fixed-world shielding rays per heat source.
    // Stable under camera yaw/pitch and O(1) per illuminated vertex.
    return mix(0.46, 1.0, clamp(exposure, 0.0, 1.0));
}


void main() {
    vec4 celkaView = ModelViewMat * vec4(Position + ChunkOffset, 1.0);
    gl_Position = ProjMat * celkaView;
    texCoord0 = UV0;
    // Истинная видовая позиция вершины (относительно камеры): ModelViewMat
    // уже включает и поворот саблевела, и камеру — независимо от внутренних
    // координат плота/секций Sable.
    CelkaV256HeatPos = celkaView.xyz;
    // Thermal field varies smoothly over block faces. Evaluating it once per
    // vertex rather than once per pixel avoids zoom-related fragment overload.
    // The vast majority of Sable VBO vertices are drawn with zero active heat
    // sources. Skip packing 96 uniforms and their 24 occlusion vectors entirely
    // in that case; active heat follows the exact previous algorithm.
    float heat = 0.0;
    if (CelkaHeatEngineCount > 0.0) {
    vec4 engines[96];
    engines[0] = CelkaV256HeatEngine0;
    engines[1] = CelkaV256HeatEngine1;
    engines[2] = CelkaV256HeatEngine2;
    engines[3] = CelkaV256HeatEngine3;
    engines[4] = CelkaV256HeatEngine4;
    engines[5] = CelkaV256HeatEngine5;
    engines[6] = CelkaV256HeatEngine6;
    engines[7] = CelkaV256HeatEngine7;
    engines[8] = CelkaV256HeatEngine8;
    engines[9] = CelkaV256HeatEngine9;
    engines[10] = CelkaV256HeatEngine10;
    engines[11] = CelkaV256HeatEngine11;
    engines[12] = CelkaV256HeatEngine12;
    engines[13] = CelkaV256HeatEngine13;
    engines[14] = CelkaV256HeatEngine14;
    engines[15] = CelkaV256HeatEngine15;
    engines[16] = CelkaV256HeatEngine16;
    engines[17] = CelkaV256HeatEngine17;
    engines[18] = CelkaV256HeatEngine18;
    engines[19] = CelkaV256HeatEngine19;
    engines[20] = CelkaV256HeatEngine20;
    engines[21] = CelkaV256HeatEngine21;
    engines[22] = CelkaV256HeatEngine22;
    engines[23] = CelkaV256HeatEngine23;
    engines[24] = CelkaV256HeatEngine24;
    engines[25] = CelkaV256HeatEngine25;
    engines[26] = CelkaV256HeatEngine26;
    engines[27] = CelkaV256HeatEngine27;
    engines[28] = CelkaV256HeatEngine28;
    engines[29] = CelkaV256HeatEngine29;
    engines[30] = CelkaV256HeatEngine30;
    engines[31] = CelkaV256HeatEngine31;
    engines[32] = CelkaV256HeatEngine32;
    engines[33] = CelkaV256HeatEngine33;
    engines[34] = CelkaV256HeatEngine34;
    engines[35] = CelkaV256HeatEngine35;
    engines[36] = CelkaV256HeatEngine36;
    engines[37] = CelkaV256HeatEngine37;
    engines[38] = CelkaV256HeatEngine38;
    engines[39] = CelkaV256HeatEngine39;
    engines[40] = CelkaV256HeatEngine40;
    engines[41] = CelkaV256HeatEngine41;
    engines[42] = CelkaV256HeatEngine42;
    engines[43] = CelkaV256HeatEngine43;
    engines[44] = CelkaV256HeatEngine44;
    engines[45] = CelkaV256HeatEngine45;
    engines[46] = CelkaV256HeatEngine46;
    engines[47] = CelkaV256HeatEngine47;
    engines[48] = CelkaV256HeatEngine48;
    engines[49] = CelkaV256HeatEngine49;
    engines[50] = CelkaV256HeatEngine50;
    engines[51] = CelkaV256HeatEngine51;
    engines[52] = CelkaV256HeatEngine52;
    engines[53] = CelkaV256HeatEngine53;
    engines[54] = CelkaV256HeatEngine54;
    engines[55] = CelkaV256HeatEngine55;
    engines[56] = CelkaV256HeatEngine56;
    engines[57] = CelkaV256HeatEngine57;
    engines[58] = CelkaV256HeatEngine58;
    engines[59] = CelkaV256HeatEngine59;
    engines[60] = CelkaV256HeatEngine60;
    engines[61] = CelkaV256HeatEngine61;
    engines[62] = CelkaV256HeatEngine62;
    engines[63] = CelkaV256HeatEngine63;
    engines[64] = CelkaV256HeatEngine64;
    engines[65] = CelkaV256HeatEngine65;
    engines[66] = CelkaV256HeatEngine66;
    engines[67] = CelkaV256HeatEngine67;
    engines[68] = CelkaV256HeatEngine68;
    engines[69] = CelkaV256HeatEngine69;
    engines[70] = CelkaV256HeatEngine70;
    engines[71] = CelkaV256HeatEngine71;
    engines[72] = CelkaV256HeatEngine72;
    engines[73] = CelkaV256HeatEngine73;
    engines[74] = CelkaV256HeatEngine74;
    engines[75] = CelkaV256HeatEngine75;
    engines[76] = CelkaV256HeatEngine76;
    engines[77] = CelkaV256HeatEngine77;
    engines[78] = CelkaV256HeatEngine78;
    engines[79] = CelkaV256HeatEngine79;
    engines[80] = CelkaV256HeatEngine80;
    engines[81] = CelkaV256HeatEngine81;
    engines[82] = CelkaV256HeatEngine82;
    engines[83] = CelkaV256HeatEngine83;
    engines[84] = CelkaV256HeatEngine84;
    engines[85] = CelkaV256HeatEngine85;
    engines[86] = CelkaV256HeatEngine86;
    engines[87] = CelkaV256HeatEngine87;
    engines[88] = CelkaV256HeatEngine88;
    engines[89] = CelkaV256HeatEngine89;
    engines[90] = CelkaV256HeatEngine90;
    engines[91] = CelkaV256HeatEngine91;
    engines[92] = CelkaV256HeatEngine92;
    engines[93] = CelkaV256HeatEngine93;
    engines[94] = CelkaV256HeatEngine94;
    engines[95] = CelkaV256HeatEngine95;
    // Slightly narrower signature: hot engine/exhaust, not an entire white hull.
    // The camera range limit (340 blocks) is independent of this *local* radius.
    const float heatRadius = 8.3;
    vec4 exposed[24];
    exposed[0] = CelkaHeatOcclusion0;
    exposed[1] = CelkaHeatOcclusion1;
    exposed[2] = CelkaHeatOcclusion2;
    exposed[3] = CelkaHeatOcclusion3;
    exposed[4] = CelkaHeatOcclusion4;
    exposed[5] = CelkaHeatOcclusion5;
    exposed[6] = CelkaHeatOcclusion6;
    exposed[7] = CelkaHeatOcclusion7;
    exposed[8] = CelkaHeatOcclusion8;
    exposed[9] = CelkaHeatOcclusion9;
    exposed[10] = CelkaHeatOcclusion10;
    exposed[11] = CelkaHeatOcclusion11;
    exposed[12] = CelkaHeatOcclusion12;
    exposed[13] = CelkaHeatOcclusion13;
    exposed[14] = CelkaHeatOcclusion14;
    exposed[15] = CelkaHeatOcclusion15;
    exposed[16] = CelkaHeatOcclusion16;
    exposed[17] = CelkaHeatOcclusion17;
    exposed[18] = CelkaHeatOcclusion18;
    exposed[19] = CelkaHeatOcclusion19;
    exposed[20] = CelkaHeatOcclusion20;
    exposed[21] = CelkaHeatOcclusion21;
    exposed[22] = CelkaHeatOcclusion22;
    exposed[23] = CelkaHeatOcclusion23;
    for (int i = 0; i < int(CelkaHeatEngineCount); i++) {
        if (engines[i].w <= 0.02) continue;
        vec3 fromSource = CelkaV256HeatPos - engines[i].xyz;
        // Broad phase rejects most distant sources without square roots.
        // Same spherical radius and exactly the same smoothstep curve.
        if (any(greaterThan(abs(fromSource), vec3(heatRadius)))) continue;
        float distanceSquared = dot(fromSource, fromSource);
        if (distanceSquared >= heatRadius * heatRadius) continue;
        float d = sqrt(distanceSquared) / heatRadius;
        float exposedPacked = exposed[i / 4][i % 4];
        float shielding = celkaShielding(exposedPacked, fromSource);
        // Slightly broaden the visible field around nearby engines without
        // changing engine temperature or turning the entire hull fullbright.
        float candidate = engines[i].w * shielding *
                (1.0 - smoothstep(0.0, 1.0, d));
        heat = max(heat, candidate);
    }
    }
    CelkaVertexHeat = heat;
}
