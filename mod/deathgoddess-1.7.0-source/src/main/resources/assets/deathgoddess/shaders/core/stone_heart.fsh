#version 150

// A heart, drawn the way the game draws hearts: in large square pixels, with a dark outline and one
// light on it. Burn (0..1) is how far fire has eaten into it from one side; what the fire has passed
// is charred, and the rest hardens after it as Stone (0..1) rises, until the whole of it is grey
// rock, cracked, with red veins that light and dim with Veins (0..1). Beat swells it. Alpha fades it.

uniform float Time;
uniform float Burn;
uniform float Stone;
uniform float Veins;
uniform float Beat;
uniform float Alpha;

in vec2 texCoord0;

out vec4 fragColor;

const float GRID = 46.0;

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
    for (int i = 0; i < 4; i++) {
        value += weight * noise(p);
        p = p * 2.07 + vec2(13.0, 7.0);
        weight *= 0.5;
    }
    return value;
}

float dot2(vec2 v) {
    return dot(v, v);
}

// Distance to a heart with its point at the origin and its lobes at y = 1; negative inside.
float heart(vec2 p) {
    p.x = abs(p.x);
    if (p.y + p.x > 1.0) {
        return sqrt(dot2(p - vec2(0.25, 0.75))) - sqrt(2.0) / 4.0;
    }
    return sqrt(min(dot2(p - vec2(0.0, 1.0)), dot2(p - 0.5 * max(p.x + p.y, 0.0)))) * sign(p.x - p.y);
}

void main() {
    // Snapped to the grid: every pixel of the heart is one colour.
    vec2 cell = (floor(texCoord0 * GRID) + 0.5) / GRID;
    vec2 p = (cell - 0.5) * 2.0;
    p.y = -p.y;
    p /= 0.78 * (1.0 + 0.07 * Beat);
    p.y += 0.56;
    float d = heart(p);
    float px = 2.0 / (GRID * 0.78);

    // Where the fire is: it comes in from the upper right, along a ragged front.
    float ragged = fbm(p * 5.0 + vec2(0.0, Time * 0.4));
    float along = (p.x * 0.8 + (p.y - 0.5) * 0.6) * 0.5 + 0.5;
    float front = Burn * 1.5 - 0.25;
    float reached = front - (1.0 - along) - (ragged - 0.5) * 0.5;
    float burnt = smoothstep(0.0, 0.08, reached);
    float edge = (1.0 - smoothstep(0.0, 0.12, abs(reached))) * step(0.01, Burn) * (1.0 - Stone);

    // The fire takes some of it for good: the burnt side crumbles at the rim, so the stone heart is not quite whole.
    float crumbled = burnt * smoothstep(-0.09, -0.01, d + (fbm(p * 9.0) - 0.5) * 0.14) * smoothstep(0.3, 0.9, Burn);
    float bite = burnt * step(0.74, fbm(p * 7.0 + 3.0)) * smoothstep(0.35, 0.8, Burn);
    float inside = step(d, 0.0) * (1.0 - crumbled) * (1.0 - bite);
    float outline = step(d, px * 1.1) * (1.0 - inside) * (1.0 - step(0.5, crumbled + bite) * step(d, 0.0));

    // ---- flesh: the red of the game's own hearts, darker below, one light upper left
    vec3 flesh = mix(vec3(0.62, 0.03, 0.05), vec3(0.96, 0.10, 0.10), smoothstep(0.1, 1.1, p.y + p.x * -0.25));
    float shine = 1.0 - smoothstep(0.0, 0.17, length(p - vec2(-0.27, 0.86)));
    flesh = mix(flesh, vec3(1.0, 0.72, 0.70), shine);
    flesh *= 1.0 - 0.35 * smoothstep(-0.16, 0.0, d);

    // ---- char: black, with embers still alive in it for a while
    float ember = step(0.8, noise(p * 22.0 + vec2(0.0, -Time * 1.6))) * (1.0 - Stone);
    vec3 charred = mix(vec3(0.05, 0.03, 0.03), vec3(1.0, 0.42, 0.08), ember * 0.85);

    // ---- stone: grey rock, mottled, bevelled by the same light, cracked from the burnt side
    float mottle = fbm(p * 6.0 + 20.0);
    vec3 rock = mix(vec3(0.30, 0.30, 0.32), vec3(0.58, 0.57, 0.58), mottle);
    rock *= 0.72 + 0.4 * smoothstep(0.2, 1.2, p.y - p.x * 0.3);
    rock *= 1.0 - 0.4 * smoothstep(-0.14, 0.0, d);
    rock = mix(rock, vec3(0.80, 0.80, 0.82), shine * 0.6);
    float crack = 1.0 - smoothstep(0.0, 0.022, abs(fbm(p * 3.2 + 40.0) - 0.5));
    crack *= smoothstep(0.25, 1.0, Stone);
    rock = mix(rock, vec3(0.09, 0.08, 0.09), crack * 0.85);
    // The veins: what is left alive in it, running in the cracks and branching off them.
    float vein = 1.0 - smoothstep(0.0, 0.03, abs(fbm(p * 3.2 + 40.0) - 0.5));
    vein = max(vein, (1.0 - smoothstep(0.0, 0.02, abs(fbm(p * 6.5 + 9.0) - 0.5))) * 0.8);
    vein *= 1.0 - smoothstep(-0.16, -0.02, d);
    vec3 blood = mix(vec3(0.42, 0.0, 0.02), vec3(1.0, 0.16, 0.10), Veins);
    rock = mix(rock, blood, vein * smoothstep(0.55, 1.0, Stone) * (0.35 + 0.65 * Veins));

    // The hardening follows the fire across, a little behind it.
    float hard = smoothstep(0.0, 0.25, Stone * 1.6 - (1.0 - along) * 0.6 - (mottle - 0.5) * 0.3);
    vec3 soft = mix(flesh, charred, burnt);
    vec3 color = mix(soft, rock, hard);
    // The front itself: white-hot at the line, orange behind it.
    color = mix(color, vec3(1.0, 0.55, 0.12), edge * 0.9 * (1.0 - hard));
    color = mix(color, vec3(1.0, 0.95, 0.7), edge * edge * edge * (1.0 - hard));

    vec3 rim = mix(vec3(0.10, 0.0, 0.01), vec3(0.04, 0.04, 0.05), hard);
    vec4 result = vec4(color, inside);
    result = mix(result, vec4(rim, 1.0), outline);

    // A red light behind it while the veins are lit, and the glare of the fire while it burns.
    float halo = exp(-max(d, 0.0) * 5.0) * (1.0 - step(d, px * 1.1));
    vec3 behind = vec3(0.9, 0.05, 0.05) * Veins * smoothstep(0.6, 1.0, Stone) * 0.6;
    behind += vec3(1.0, 0.35, 0.08) * Burn * (1.0 - Burn) * 2.2 * (1.0 - Stone);
    result.rgb = mix(behind, result.rgb, result.a);
    result.a = max(result.a, halo * clamp(length(behind), 0.0, 1.0) * 0.75);

    fragColor = vec4(result.rgb, result.a * Alpha);
}
