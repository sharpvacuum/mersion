#version 150

// The sky over the Goddess while it falls: a lid of turning cloud that closes over the arena
// (Storm, 0..1) and is then torn open above her (Open, 0..1), showing what is behind it.
// Drawn on one flat sheet, 520 blocks across, hung above the arena.

uniform float Time;
uniform float Storm;
uniform float Open;

in vec2 texCoord0;

out vec4 fragColor;

const float SHEET = 520.0;
const float GAP = 30.0;

float hash(vec2 p) {
    return fract(sin(dot(p, vec2(127.1, 311.7))) * 43758.5453123);
}

float noise(vec2 p) {
    vec2 i = floor(p);
    vec2 f = fract(p);
    f = f * f * (3.0 - 2.0 * f);
    return mix(mix(hash(i), hash(i + vec2(1.0, 0.0)), f.x),
               mix(hash(i + vec2(0.0, 1.0)), hash(i + vec2(1.0, 1.0)), f.x), f.y);
}

float fbm(vec2 p) {
    float value = 0.0;
    float weight = 0.5;
    for (int i = 0; i < 5; i++) {
        value += weight * noise(p);
        p = p * 2.03 + vec2(17.0, 9.0);
        weight *= 0.5;
    }
    return value;
}

void main() {
    // Blocks from the point above her.
    vec2 p = (texCoord0 - 0.5) * SHEET;
    float r = length(p);

    // The whole lid turns about that point, faster the nearer to it, and faster again once it is torn.
    float spin = Time * 0.10 + 70.0 / (r + 30.0) * (0.5 + Open);
    float s = sin(spin);
    float c = cos(spin);
    vec2 q = vec2(c * p.x - s * p.y, s * p.x + c * p.y);

    float billow = fbm(q / 38.0 + vec2(Time * 0.02, 0.0));
    float wisp = fbm(q / 11.0 - vec2(0.0, Time * 0.05));
    float density = clamp(billow * 0.8 + wisp * 0.4, 0.0, 1.0);

    // The gap has a ragged, shifting lip rather than a rim.
    float lip = Open * GAP * (0.75 + 0.5 * fbm(q / 13.0 + 3.0));
    float gap = (1.0 - smoothstep(lip - 6.0, lip + 2.0, r)) * step(0.001, Open);

    // Slate and dried blood, with the billows picked out so that the turning can be read.
    vec3 cloud = mix(vec3(0.022, 0.014, 0.022), vec3(0.17, 0.085, 0.10), smoothstep(0.25, 0.75, density));
    // Light from behind catches the underside of the cloud at the lip and dies away quickly.
    float spill = Open * exp(-max(r - lip, 0.0) / 11.0);
    cloud += vec3(0.80, 0.07, 0.09) * spill * (0.25 + 0.75 * wisp);
    cloud += vec3(0.16, 0.012, 0.02) * Open * exp(-max(r - lip, 0.0) / 60.0);

    // What is behind: the colour of a wound, brightest straight overhead, with rays turning in it.
    float rays = fbm(vec2(atan(p.y, p.x) * 3.0, Time * 0.35));
    float depth = pow(clamp(1.0 - r / max(lip, 1.0), 0.0, 1.0), 1.4);
    vec3 beyond = mix(vec3(0.50, 0.015, 0.04), vec3(1.0, 0.42, 0.28), depth * (0.55 + 0.45 * rays));

    vec3 color = mix(cloud, beyond, gap);
    // Thin places let a little of the real sky through; the gap does not.
    float cover = mix(0.86 + 0.14 * density, 0.95, gap);
    // The lid thins out to nothing well before the edge of the sheet.
    float reach = 1.0 - smoothstep(170.0, 250.0, r);
    fragColor = vec4(color, cover * Storm * reach);
}
