#version 150

// The sky of her fifth phase. A lid of turning cloud over the arena (Storm), torn open along one
// long wound (Open), and behind the wound an eye the size of the field: lids of its own (Lid),
// an iris that turns to follow (Look, in iris radii), a pupil that narrows to a slit or opens
// round (Dilate), and a glare that pours out of it when it is the one attacking (Glow).
// Drawn on one flat sheet, 520 blocks across, hung above the arena; x runs along the wound.

uniform float Time;
uniform float Storm;
uniform float Open;
uniform float Lid;
uniform vec2 Look;
uniform float Dilate;
uniform float Glow;
uniform float Weep;

in vec2 texCoord0;

out vec4 fragColor;

const float SHEET = 520.0;
// Half the length and half the width of the wound, fully open.
const float LONG = 74.0;
const float WIDE = 31.0;
const float BALL = 40.0;
const float IRIS = 17.5;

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

// Thin bright lines where the noise crosses its middle: veins, cracks, lightning.
float veins(vec2 p, float width) {
    float n = fbm(p);
    return 1.0 - smoothstep(0.0, width, abs(n - 0.5));
}

void main() {
    vec2 p = (texCoord0 - 0.5) * SHEET;
    float r = length(p);

    // ---- the lid of cloud, turning about the wound
    float spin = Time * 0.07 + 60.0 / (r + 40.0) * (0.4 + 0.6 * Open);
    float s = sin(spin);
    float c = cos(spin);
    vec2 q = vec2(c * p.x - s * p.y, s * p.x + c * p.y);
    float billow = fbm(q / 40.0 + vec2(Time * 0.02, 0.0));
    float wisp = fbm(q / 12.0 - vec2(0.0, Time * 0.05));
    float density = clamp(billow * 0.8 + wisp * 0.4, 0.0, 1.0);
    vec3 cloud = mix(vec3(0.020, 0.012, 0.024), vec3(0.15, 0.07, 0.10), smoothstep(0.25, 0.75, density));

    // ---- the wound: a lens with pointed ends and a torn, shifting lip
    float along = p.x / (LONG * max(Open, 0.001));
    float lens = 1.0 - along * along;
    float ragged = (fbm(p / 9.0 + vec2(0.0, Time * 0.06)) - 0.5) * 9.0 + (fbm(p / 3.0) - 0.5) * 3.0;
    float lip = WIDE * Open * max(lens, 0.0) + ragged * Open * step(abs(along), 1.0);
    // Blocks outside the lip (negative inside).
    float outside = abs(p.y) - lip;
    float torn = (1.0 - smoothstep(-1.5, 1.5, outside)) * step(0.002, Open) * step(abs(along), 1.0);

    // Light from behind catches the underside of the cloud along the lip, and cracks run out from its ends.
    float spill = Open * exp(-max(outside, 0.0) / 9.0);
    cloud += vec3(0.85, 0.06, 0.09) * spill * (0.3 + 0.7 * wisp);
    cloud += vec3(0.20, 0.012, 0.03) * Open * exp(-max(outside, 0.0) / 55.0);
    float cracks = veins(p / 26.0 + vec2(3.0, Time * 0.01), 0.018) * exp(-max(outside, 0.0) / 46.0) * Open;
    cloud += vec3(1.0, 0.16, 0.14) * cracks * (0.6 + 0.4 * sin(Time * 3.0 + r * 0.1));
    cloud += vec3(1.0, 0.5, 0.35) * Glow * exp(-max(outside, 0.0) / 30.0) * 0.35;

    // ---- what is behind it
    // A dark that is not empty: slow red depths, far away.
    float depth = fbm(p / 30.0 + vec2(Time * 0.015, -Time * 0.01));
    vec3 beyond = mix(vec3(0.03, 0.0, 0.012), vec3(0.34, 0.012, 0.035), depth * depth * 1.6);

    // The eyeball, lit from the front: a pale thing shot with blood, darker towards its rim.
    float ball = 1.0 - smoothstep(BALL - 2.0, BALL, r);
    float round = sqrt(max(1.0 - (r / BALL) * (r / BALL), 0.0));
    vec3 white = mix(vec3(0.34, 0.05, 0.06), vec3(0.83, 0.76, 0.66), round * round);
    float blood = veins(p / 15.0 + 7.0, 0.035) + 0.6 * veins(p / 6.0 + 2.0, 0.03);
    white = mix(white, vec3(0.55, 0.02, 0.04), clamp(blood, 0.0, 1.0) * (0.35 + 0.65 * smoothstep(8.0, BALL, r)));

    // The iris turns towards whatever it is looking at; the further it turns the more it is foreshortened.
    vec2 look = Look * (BALL - IRIS) * 0.62;
    vec2 e = p - look;
    e.x /= sqrt(max(1.0 - dot(Look, Look) * 0.3, 0.3));
    float er = length(e);
    float angle = atan(e.y, e.x);
    float fibres = fbm(vec2(angle * 7.0, er * 0.22 - Time * 0.05));
    float fine = fbm(vec2(angle * 23.0, er * 0.5));
    float ring = er / IRIS;
    vec3 iris = mix(vec3(1.0, 0.62, 0.20), vec3(0.62, 0.03, 0.05), smoothstep(0.18, 0.75, ring + (fibres - 0.5) * 0.35));
    iris = mix(iris, vec3(0.16, 0.0, 0.02), smoothstep(0.78, 1.0, ring));
    iris *= 0.72 + 0.5 * fine;
    iris += vec3(1.0, 0.55, 0.25) * Glow * (1.0 - ring) * 0.8;
    float inIris = 1.0 - smoothstep(IRIS - 1.2, IRIS, er);

    // The pupil: a slit at rest, round when it has seen something.
    float tall = IRIS * mix(0.74, 0.5, Dilate);
    float broad = IRIS * mix(0.085, 0.46, Dilate) * (1.0 + 0.06 * sin(Time * 1.7));
    float slit = (e.x / broad) * (e.x / broad) + pow(abs(e.y) / tall, mix(2.6, 2.0, Dilate));
    float pupil = 1.0 - smoothstep(0.82, 1.0, slit);
    float rim = (1.0 - smoothstep(1.0, 1.6, slit)) * (1.0 - pupil);
    iris = mix(iris, vec3(1.0, 0.78, 0.42), rim * 0.55);
    vec3 eye = mix(white, iris, inIris);
    eye = mix(eye, vec3(0.008, 0.0, 0.004), pupil * inIris);
    // When it weeps the pupil is not dark: there is a light at the bottom of it.
    eye += vec3(1.0, 0.86, 0.7) * Weep * pupil * inIris * (0.6 + 0.4 * sin(Time * 9.0));
    // One wet light on it, up and to the side.
    float wet = 1.0 - smoothstep(0.0, 5.5, length(p - look * 0.6 - vec2(-9.0, -8.0)));
    eye += vec3(1.0, 0.95, 0.9) * wet * wet * 0.55;

    // Its own lids: dark flesh closing from both sides of the wound, with a lit, wet edge.
    float lids = Lid * (WIDE - 3.0) * max(1.0 - (p.x / (LONG * 0.86)) * (p.x / (LONG * 0.86)), 0.0);
    float shut = smoothstep(lids - 1.6, lids + 0.4, abs(p.y));
    vec3 flesh = mix(vec3(0.20, 0.016, 0.035), vec3(0.055, 0.0, 0.014), fbm(p / 7.0 + 11.0));
    flesh += vec3(0.5, 0.03, 0.05) * veins(p / 11.0 + 5.0, 0.03) * 0.5;
    flesh += vec3(0.9, 0.18, 0.16) * (1.0 - smoothstep(0.0, 2.2, abs(abs(p.y) - lids))) * 0.55 * step(0.02, Lid);
    vec3 looking = mix(beyond, eye, ball);
    // The lid throws a shadow on the ball under it.
    looking *= 0.5 + 0.5 * smoothstep(0.0, 9.0, lids - abs(p.y));
    vec3 inside = mix(looking, flesh, shut);
    inside += vec3(1.0, 0.45, 0.3) * Glow * 0.18;

    vec3 color = mix(cloud, inside, torn);
    float cover = mix(0.88 + 0.12 * density, 1.0, torn);
    float reach = 1.0 - smoothstep(175.0, 252.0, r);
    fragColor = vec4(color, cover * Storm * reach);
}
