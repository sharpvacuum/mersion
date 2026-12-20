#version 150

#moj_import <fog.glsl>

uniform sampler2D Sampler0;

uniform vec4 ColorModulator;
uniform float FogStart;
uniform float FogEnd;
uniform vec4 FogColor;

// Below the line (height 0) there is nothing of her; she is whole FadeRange blocks above it, or
// below it instead when FadeRange is negative. Rough breaks the line up, in blocks. Edge is the
// colour she burns just above it and how strongly. Veil is how much of her there is at all.
uniform float FadeRange;
uniform float Rough;
uniform vec4 Edge;
uniform float Veil;
uniform float Emissive;

in float vertexDistance;
in vec4 vertexColor;
in vec4 lightMapColor;
in vec4 overlayColor;
in vec2 texCoord0;
in float height;

out vec4 fragColor;

float hash(vec2 p) {
    return fract(sin(dot(p, vec2(127.1, 311.7))) * 43758.5453123);
}

void main() {
    vec4 color = texture(Sampler0, texCoord0);
    if (color.a < 0.1) {
        discard;
    }
    color *= vertexColor * ColorModulator;
    color.rgb = mix(mix(overlayColor.rgb, color.rgb, overlayColor.a), color.rgb, Emissive);
    color *= lightMapColor;

    // Broken up texel by texel, so that the line eats into her like fire into paper.
    float grain = hash(floor(texCoord0 * 512.0)) - 0.5;
    float above = (height + grain * Rough) / FadeRange;
    float whole = smoothstep(0.0, 1.0, clamp(above, 0.0, 1.0));
    float burning = Edge.a * (1.0 - smoothstep(0.0, 0.55, above));
    color.rgb = mix(color.rgb, Edge.rgb, burning);
    color.a *= whole * Veil;
    if (color.a < 0.012) {
        discard;
    }
    if (Emissive > 0.5) {
        // Added to what is behind it, so what there is less of has to be darker itself.
        fragColor = vec4(color.rgb * whole * Veil, color.a) * linear_fog_fade(vertexDistance, FogStart, FogEnd);
    } else {
        fragColor = linear_fog(color, vertexDistance, FogStart, FogEnd, FogColor);
    }
}
