#version 150

// Mir vokrug Bori v okne (OKNO-BORI p. 26-30): bloki kak u igry (rendertype_cutout), no svet svoj:
// formula karty sveta igry (LightTexture.updateLightTexture) s yarkostyu "Yarko" i podsvetkoy Lift,
// chtoby nochyu i v peshchere Borya i vse vokrug byli razlichimy (p. 30).

in vec3 Position;
in vec4 Color;
in vec2 UV0;
in ivec2 UV2;
in vec3 Normal;

uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
uniform vec3 ChunkOffset;

uniform float SkyFactor;
uniform vec3 SkyTint;
uniform float Gamma;
uniform float Lift;

out vec3 worldPos;
out vec4 vertexColor;
out vec2 texCoord0;

float bright(float level) {
    float f = level / 15.0;
    return f / (4.0 - 3.0 * f);
}

vec3 lightColor(vec2 uv) {
    // U igry svet beretsya iz karty 16 x 16 po uv / 256 s razmytiem: uroven = uv / 16 - 0.5.
    float blockLevel = clamp(uv.x / 16.0 - 0.5, 0.0, 15.0);
    float skyLevel = clamp(uv.y / 16.0 - 0.5, 0.0, 15.0);
    float s = bright(skyLevel) * SkyFactor;
    float b = bright(blockLevel) * 1.5;
    vec3 c = vec3(b, b * ((b * 0.6 + 0.4) * 0.6 + 0.4), b * (b * b * 0.6 + 0.4));
    c += SkyTint * s;
    c = mix(c, vec3(0.75), 0.04);
    c = clamp(c, 0.0, 1.0);
    vec3 g = vec3(1.0) - pow(vec3(1.0) - c, vec3(4.0));
    c = mix(c, g, Gamma);
    c = mix(c, vec3(0.75), 0.04);
    c = clamp(c, 0.0, 1.0);
    return c + (vec3(1.0) - c) * Lift;
}

void main() {
    vec3 pos = Position + ChunkOffset;
    gl_Position = ProjMat * ModelViewMat * vec4(pos, 1.0);

    worldPos = pos;
    vertexColor = Color * vec4(lightColor(vec2(UV2)), 1.0);
    texCoord0 = UV0;
}
