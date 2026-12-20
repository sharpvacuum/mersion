#!/usr/bin/env python3
"""The models of the fourth and fifth phases.

Both are the mesh of gen_model.py with parts taken away and parts added, so this script imports that
one for the tree and the UV layout, lays its own boxes out in the part of the atlas the base model
leaves empty, paints them, recolours the rest and writes GoddessPhaseLayers.java.

    python3 tools/gen_phases.py             # regenerate Java + textures
    python3 tools/gen_phases.py --preview   # also render previews to build/preview/

Requires numpy and Pillow. Run gen_model.py first if the base model changed.
"""
import math
import os
import sys
import zlib

import numpy as np
from PIL import Image

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import gen_model as gm  # noqa: E402

S = gm.S
JAVA_OUT = os.path.join(gm.ROOT, 'src/main/java/com/dentomas/deathgoddess/client/model/GoddessPhaseLayers.java')

VOID = np.array([0.012, 0.008, 0.022])
BONE = np.array([0.88, 0.84, 0.76])
IRIS = np.array([0.93, 0.07, 0.13])
RIM = np.array([0.22, 0.02, 0.05])

# The base atlas is empty right of x = 160 below y = 168, and everywhere below y = 236.
FREE = [(161, 169, 95, 66), (1, 237, 254, 19)]


def rng_for(name):
    return np.random.default_rng(zlib.crc32(name.encode()))


# ---------------------------------------------------------------- parts
class Layout:
    def __init__(self):
        self.region = 0
        self.x = self.y = self.shelf = 0
        self.slots = {}

    def take(self, key, w, h):
        """A w x h rectangle of model units, the same one every time the same key asks."""
        if key in self.slots:
            return self.slots[key]
        w, h = int(math.ceil(w)) + 1, int(math.ceil(h)) + 1
        while True:
            rx, ry, rw, rh = FREE[self.region]
            if self.x + w > rw:
                self.x, self.y, self.shelf = 0, self.y + self.shelf, 0
            if self.y + h <= rh:
                break
            self.region += 1
            self.x = self.y = self.shelf = 0
        self.slots[key] = (rx + self.x, ry + self.y)
        self.x += w
        self.shelf = max(self.shelf, h)
        return self.slots[key]


LAYOUT = Layout()
ADDED = {4: [], 5: []}      # parts each phase adds, in order
EMPTIED = {4: [], 5: []}    # names of base parts each phase strips of their boxes
PAINT = []                  # (box, painter name) for everything that needs art of its own
COUNTS = {}


def add(phase, name, parent, pivot=(0, 0, 0), rot=(0, 0, 0)):
    p = gm.Part(name, gm.PARTS[parent], pivot, rot, final=True)
    gm.PARTS[name] = p
    p.phase = phase
    ADDED[phase].append(p)
    return p


def plane(p, w, h, art, key=None, uv=None, z=0.0):
    """A flat box centred on the pivot. Either reuses base art (uv) or gets a slot and a painter."""
    b = gm.Box(p, -w / 2, -h / 2, z, w, h, 0, None, 0.0, False, key or p.name, {})
    if uv is None:
        b.uv = LAYOUT.take(key or p.name, 2 * w, h)
        PAINT.append((b, art))
    else:
        b.uv = uv
    p.boxes.append(b)
    return b


def hung(p, x, w, h, art, key=None, uv=None):
    """A flat box hanging down from the pivot."""
    b = gm.Box(p, x, 0, 0, w, h, 0, None, 0.0, False, key or p.name, {})
    if uv is None:
        b.uv = LAYOUT.take(key or p.name, 2 * w, h)
        PAINT.append((b, art))
    else:
        b.uv = uv
    p.boxes.append(b)
    return b


# Eyes of the void: (x, y, class, tilt). The face is x -3..3, y -7..0 in head space, at z = -3.
EYE_CLASSES = {'big': (3.0, 2.0, 1.0), 'mid': (2.0, 1.5, 0.75), 'small': (1.5, 1.0, 0.5)}
FACE_EYES = [(-1.3, -4.6, 'big', 8), (1.4, -3.0, 'big', -12), (1.5, -5.6, 'mid', 14), (-1.6, -2.4, 'mid', -6),
             (0.2, -0.9, 'mid', 4), (-0.4, -6.2, 'mid', -16), (-2.2, -6.3, 'small', 20), (2.3, -1.1, 'small', -24),
             (-2.2, -0.8, 'small', 10), (2.2, -4.5, 'small', 30)]
# Fifth phase: the hood is gone and the dark looks out of the sides and the top of her head as well.
SIDE_EYES = [(-1, -4.8, -0.8, 'big'), (-1, -2.2, 1.2, 'mid'), (-1, -1.2, -1.6, 'small'),
             (1, -4.4, 0.6, 'big'), (1, -2.0, -1.2, 'mid'), (1, -5.9, -1.8, 'small')]
ORBIT_EYES = 8
ORBIT_RADIUS = 25.0
# Art of the halo eyes that the orbiting ones borrow: (eye uv, pupil uv), all 7x5 with 2x2 pupils.
HALO_ART = [((109, 121), (127, 128)), ((124, 121), (132, 128)), ((139, 121), (137, 128))]


def eye(phase, name, pupil, parent, pivot, rot, cls, variant):
    w, h, pw = EYE_CLASSES[cls]
    e = add(phase, name, parent, pivot, rot)
    plane(e, w, h, 'eye', key=f'void_eye_{cls}_{variant}')
    pu = add(phase, pupil, name, (0, 0, -0.07))
    plane(pu, pw, pw, 'pupil', key=f'void_pupil_{cls}_{variant}')
    return e


def build():
    gm.build()
    gm.pack()
    assert gm.PARTS['head'].boxes[0].uv == (71, 95), 'the base atlas moved; check FREE before going on'

    # ---- fourth phase: the veil is off
    EMPTIED[4] += ['veil_front', 'veil_front2', 'veil_chain']
    for i, (x, y, cls, tilt) in enumerate(FACE_EYES):
        eye(4, f'void_eye_{i}', f'void_pupil_{i}', 'head', (x, y, -3.1 - 0.012 * i), (0, 0, tilt), cls, i % 2)
    COUNTS['VOID_EYES'] = len(FACE_EYES)
    # What is left of the veil, at her temples.
    for side, sign in (('r', -1), ('l', 1)):
        t = add(4, f'veil_torn_{side}', 'head', (sign * 3.3, -6.9, -3.8), (-6, 0, -sign * 7))
        hung(t, -1.5, 3, 9, 'torn', key=f'veil_torn_{side}')
    # The dark runs out of her face and down her front.
    tears = add(4, 'void_tears', 'head', (0, -0.6, -3.35), (2, 0, 0))
    hung(tears, -3, 6, 10, 'tears')
    # The veil she tore off, in her upper right hand until it comes apart. It borrows the art of the veil itself.
    held = add(4, 'veil_held', 'hand_top_r', (0, 1.6, 0), (0, 0, 0))
    hung(held, -4, 8, 18, None, uv=gm.PARTS['veil_front'].boxes[0].uv)

    # ---- fifth phase
    for i, (sign, y, z, cls) in enumerate(SIDE_EYES):
        eye(5, f'side_eye_{i}', f'side_pupil_{i}', 'head', (sign * 3.14, y, z), (0, -sign * 90, 0), cls, i % 2)
    COUNTS['SIDE_EYES'] = len(SIDE_EYES)
    # One great eye, upright, where her heart would be.
    chest = add(5, 'chest_eye', 'chest', (0, -6.6, -2.95))
    plane(chest, 4, 6, 'eye_upright')
    plane(add(5, 'chest_pupil', 'chest_eye', (0, 0, -0.07)), 1.5, 3, 'pupil_upright')
    # A wheel of eyes that goes round her, and the rim it runs on.
    orbit = add(5, 'orbit', 'all', (0, -46, 0))
    for i in range(ORBIT_EYES):
        angle = 2 * math.pi * i / ORBIT_EYES
        art, pupil_art = HALO_ART[i % len(HALO_ART)]
        e = add(5, f'orbit_eye_{i}', 'orbit', (-ORBIT_RADIUS * math.sin(angle), (i % 2) * 5.0 - 2.5,
                                              -ORBIT_RADIUS * math.cos(angle)), (0, math.degrees(angle), 0))
        plane(e, 7, 5, None, uv=art)
        plane(add(5, f'orbit_pupil_{i}', f'orbit_eye_{i}', (0, 0, -0.14)), 2, 2, None, uv=pupil_art)
    COUNTS['ORBIT_EYES'] = ORBIT_EYES
    wheel = add(5, 'wheel', 'all', (0, -24, 0), (90, 0, 0))
    plane(wheel, 66, 66, None, uv=gm.PARTS['mandorla'].boxes[0].uv)


# ---------------------------------------------------------------- painting
def almond(w, h, upright=False):
    """Coverage and edge distance of an almond that fills a w x h canvas."""
    yy, xx = np.mgrid[0:h, 0:w]
    nx = (xx + 0.5) / w * 2 - 1
    ny = (yy + 0.5) / h * 2 - 1
    if upright:
        nx, ny = ny, nx
    lid = np.clip(1 - nx * nx, 0, 1) ** 0.75
    return lid - np.abs(ny), nx, ny


def paint_eye(w, h, rng, upright=False):
    img = np.zeros((h, w, 4))
    inside, nx, ny = almond(w, h, upright)
    edge = 2.4 / min(w, h)
    for y in range(h):
        for x in range(w):
            d = inside[y, x]
            if d < 0:
                continue
            if d < edge:
                col = RIM
            else:
                # Bone, yellowing toward the corners, with the odd burst vessel.
                col = BONE * (1.0 - 0.28 * abs(nx[y, x]) ** 1.5) * (0.92 + 0.08 * rng.random())
                if rng.random() < 0.07:
                    col = col * 0.55 + IRIS * 0.45
            img[y, x] = (*col, 1)
    return img


def paint_pupil(w, h, rng, upright=False):
    img = np.zeros((h, w, 4))
    yy, xx = np.mgrid[0:h, 0:w]
    nx = (xx + 0.5) / w * 2 - 1
    ny = (yy + 0.5) / h * 2 - 1
    r = np.sqrt(nx * nx + ny * ny)
    slit = np.abs(nx) < (0.34 if w > 2 else 0.0)
    for y in range(h):
        for x in range(w):
            if r[y, x] > 1.05 and min(w, h) > 2:
                continue
            col = IRIS * (1.0 - 0.45 * r[y, x] ** 2)
            if slit[y, x] and abs(ny[y, x]) < 0.8:
                col = VOID
            img[y, x] = (*col, 1)
    return img


def paint_torn(w, h, rng, source):
    """The top of the veil's own cloth, bitten off below and along the inner edge."""
    img = source[:h, :w].copy()
    for x in range(w):
        cut = int(h * (0.55 + 0.45 * rng.random()))
        img[cut:, x, 3] = 0
    for y in range(h):
        bite = int(rng.random() * 3 * y / h)
        if bite:
            img[y, w - bite:, 3] = 0
    return img


def paint_tears(w, h, rng):
    img = np.zeros((h, w, 4))
    for x in range(w):
        centre = 1 - abs((x + 0.5) / w * 2 - 1)
        if rng.random() > 0.35 + 0.5 * centre:
            continue
        length = int(h * (0.15 + 0.85 * rng.random()) * (0.4 + 0.6 * centre))
        img[:length, x] = (*VOID, 1)
        if length > 3 and rng.random() < 0.4:
            img[length - 1, x] = (*(IRIS * 0.5), 1)
    return img


def paint_void(w, h, rng):
    """Her face: a dark with depth in it, and further eyes too far in to be more than a glint."""
    img = np.zeros((h, w, 4))
    img[..., :3] = VOID
    img[..., 3] = 1
    for _ in range(max(3, w * h // 40)):
        x, y = rng.integers(0, w), rng.integers(0, h)
        img[y, x, :3] = VOID + np.array([0.10, 0.02, 0.12]) * rng.random()
    for _ in range(4):
        x, y = rng.integers(1, w - 2), rng.integers(1, h - 1)
        img[y, x, :3] = img[y, x + 1, :3] = IRIS * 0.45
    return img


def rect_of(b):
    """Pixel rectangle of the north face of a flat box."""
    u, v = b.uv
    w, h, d = b.size
    return int((u + d) * S), int((v + d) * S), int(round(w * S)), int(round(h * S))


def recolour(atlas, drain, tint, dark):
    """Takes the warmth out of the cloth and leaves the pure red of her wounds alone."""
    out = atlas.copy()
    rgb = out[..., :3]
    lum = rgb @ np.array([0.3, 0.55, 0.15])
    glowing = (np.abs(rgb - gm.EMIT).sum(axis=-1) < 0.06)
    drained = rgb * (1 - drain) + lum[..., None] * drain
    drained = drained * np.array(tint) * dark
    rgb[~glowing] = drained[~glowing]
    return out


def tear_hood(atlas, rng, whole):
    """Opens the front of the hood over her face; in the fifth phase there is no hood left at all."""
    shell = gm.PARTS['head'].boxes[2]
    faces = gm.face_rects(shell)
    for name, (u, v, w, h) in faces.items():
        x0, y0, pw, ph = int(u * S), int(v * S), int(w * S), int(h * S)
        if whole:
            atlas[y0:y0 + ph, x0:x0 + pw, 3] = 0
        elif name == 'north':
            for x in range(pw):
                keep = int(S * (0.9 + 1.3 * rng.random()))      # a ragged fringe is left along the brow
                side = min(x, pw - 1 - x)
                if side < S * (0.5 + 0.7 * rng.random()):
                    keep = int(ph * (0.35 + 0.5 * rng.random()))  # and longer rags down both cheeks
                atlas[y0 + keep:y0 + ph, x0 + x, 3] = 0
    if whole:
        cap = gm.PARTS['head'].boxes[1]
        for u, v, w, h in gm.face_rects(cap).values():
            atlas[int(v * S):int((v + h) * S), int(u * S):int((u + w) * S), 3] = 0


def paint_phase(base, base_glow, phase):
    rng = rng_for(f'phase{phase}')
    if phase == 4:
        atlas = recolour(base, 0.35, (0.92, 0.86, 1.0), 0.9)
    else:
        atlas = recolour(base, 0.8, (0.9, 0.86, 0.98), 0.62)
    glow = base_glow.copy()
    tear_hood(atlas, rng, phase == 5)
    # The face itself: every side of her head that shows.
    head = gm.PARTS['head'].boxes[0]
    for name, (u, v, w, h) in gm.face_rects(head).items():
        if name == 'north' or phase == 5:
            x0, y0, pw, ph = int(u * S), int(v * S), int(w * S), int(h * S)
            atlas[y0:y0 + ph, x0:x0 + pw] = paint_void(pw, ph, rng_for(f'void_{name}'))
    done = set()
    for b, art in PAINT:
        if b.uvkey in done:
            continue
        done.add(b.uvkey)
        x, y, w, h = rect_of(b)
        r = rng_for(b.uvkey)
        if art == 'eye':
            img = paint_eye(w, h, r)
        elif art == 'eye_upright':
            img = paint_eye(w, h, r, upright=True)
        elif art == 'pupil':
            img = paint_pupil(w, h, r)
        elif art == 'pupil_upright':
            img = paint_pupil(w, h, r, upright=True)
        elif art == 'torn':
            sx, sy, _, _ = rect_of(gm.PARTS['veil_front'].boxes[0])
            off = 0 if b.uvkey.endswith('_r') else 5 * S
            img = paint_torn(w, h, r, atlas[sy:sy + h, sx + off:sx + off + w])
        elif art == 'tears':
            img = paint_tears(w, h, r)
        else:
            raise ValueError(art)
        # A flat box shows its south face from both sides, so that is painted too, mirrored to read the same.
        atlas[y:y + h, x:x + w] = img
        atlas[y:y + h, x + w:x + 2 * w] = img[:, ::-1]
        # Irises burn; the whites only catch a little of it, enough to find her face in the dark.
        lit = None
        if art.startswith('pupil'):
            lit = img
        elif art.startswith('eye'):
            lit = img.copy()
            lit[..., :3] *= 0.3
        if lit is not None:
            glow[y:y + h, x:x + w] = lit
            glow[y:y + h, x + w:x + 2 * w] = lit[:, ::-1]
    if phase == 5:
        lit = glow[..., 3] > 0
        glow[..., :3][lit] = np.clip(glow[..., :3][lit] * 1.0 + np.array([0.0, 0.12, 0.10]), 0, 1)
    return atlas, glow


def load(name):
    return np.asarray(Image.open(os.path.join(gm.TEX_DIR, name)).convert('RGBA'), dtype=float) / 255


def save(arr, name):
    Image.fromarray((np.clip(arr, 0, 1) * 255 + 0.5).astype(np.uint8), 'RGBA').save(os.path.join(gm.TEX_DIR, name))


# ---------------------------------------------------------------- java
def jf(v):
    return gm.jf(v)


def chain(p):
    names = []
    while p is not None:
        names.append(p.name)
        p = p.parent
    return 'root' + ''.join(f'.getChild("{n}")' for n in reversed(names))


def pose_of(p):
    if any(p.rot):
        return 'PartPose.offsetAndRotation(' + ', '.join(jf(v) for v in p.pivot) + ', ' + \
               ', '.join(jf(math.radians(v)) for v in p.rot) + ')'
    return 'PartPose.offset(' + ', '.join(jf(v) for v in p.pivot) + ')'


def cubes_of(boxes):
    out = 'CubeListBuilder.create()'
    for b in boxes:
        out += f'\n                .texOffs({b.uv[0]}, {b.uv[1]}).addBox(' + ', '.join(jf(v) for v in (*b.o, *b.size))
        out += f', new CubeDeformation({jf(b.grow)}))' if b.grow else ')'
    return out


def method(name, phase):
    lines = [f'    private static void {name}(PartDefinition root) {{']
    for n in EMPTIED[phase]:
        p = gm.PARTS[n]
        lines.append(f'        {chain(p.parent)}.addOrReplaceChild("{n}", CubeListBuilder.create(),\n'
                     f'                {pose_of(p)});')
    if phase == 5:
        # Her head without its hood and cap: only the dark is left.
        head = gm.PARTS['head']
        lines.append(f'        {chain(head.parent)}.addOrReplaceChild("head", {cubes_of(head.boxes[:1])},\n'
                     f'                {pose_of(head)});')
    for p in ADDED[phase]:
        lines.append(f'        {chain(p.parent)}.addOrReplaceChild("{p.name}", {cubes_of(p.boxes)},\n'
                     f'                {pose_of(p)});')
    lines.append('    }')
    return '\n'.join(lines)


def write_java():
    consts = '\n'.join(f'    public static final int {k} = {v};' for k, v in COUNTS.items())
    sizes = lambda rows: ', '.join(jf(EYE_CLASSES[r[2] if len(r) == 4 and isinstance(r[2], str) else r[3]][0]) for r in rows)
    src = f'''// GENERATED by tools/gen_phases.py -- edit the generator, not this file.
package com.dentomas.deathgoddess.client.model;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/**
 * The meshes of the fourth and fifth phases: the mesh of {{@link GoddessModelLayer}} with the veil
 * taken away and everything that was behind it added.
 */
public final class GoddessPhaseLayers {{
{consts}
    /** Width in model pixels of each eye in her face and in the sides of her head, to keep its pupil inside the lids. */
    public static final float[] VOID_EYE_WIDTH = {{{sizes(FACE_EYES)}}};
    public static final float[] SIDE_EYE_WIDTH = {{{sizes(SIDE_EYES)}}};

    private GoddessPhaseLayers() {{
    }}

    /** Fourth phase. */
    public static LayerDefinition createUnveiled() {{
        MeshDefinition mesh = GoddessModelLayer.createMesh();
        unveil(mesh.getRoot());
        return LayerDefinition.create(mesh, {gm.TEX_W}, {gm.TEX_H});
    }}

    /** Fifth phase: everything the fourth has, and more. */
    public static LayerDefinition createEternal() {{
        MeshDefinition mesh = GoddessModelLayer.createMesh();
        unveil(mesh.getRoot());
        ascend(mesh.getRoot());
        return LayerDefinition.create(mesh, {gm.TEX_W}, {gm.TEX_H});
    }}

{method('unveil', 4)}

{method('ascend', 5)}
}}
'''
    with open(JAVA_OUT, 'w') as f:
        f.write(src)


# ---------------------------------------------------------------- preview
def preview(textures):
    out = os.path.join(gm.ROOT, 'build/preview')
    os.makedirs(out, exist_ok=True)
    order = list(gm.ORDER)
    saved = {n: gm.PARTS[n].boxes for n in EMPTIED[4] + ['head']}
    for phase in (4, 5):
        atlas, glow = textures[phase]
        gm.ORDER[:] = order + ADDED[4] + (ADDED[5] if phase == 5 else [])
        for n in EMPTIED[4]:
            gm.PARTS[n].boxes = []
        gm.PARTS['head'].boxes = saved['head'][:1] if phase == 5 else saved['head']
        shots = [gm.render(atlas, yaw, None, final=True, glow=glow) for yaw in (0, 35, 90)]
        shots.append(gm.render(atlas, 0, None, final=True, glow=glow, scale=42, center_y=-34))
        shots.append(gm.render(atlas, 40, None, final=True, glow=glow, scale=42, center_y=-34))
        sheet = Image.new('RGB', (sum(s.width for s in shots), shots[0].height))
        x = 0
        for s in shots:
            sheet.paste(s, (x, 0))
            x += s.width
        sheet.save(os.path.join(out, f'phase_{phase}.png'))
    gm.ORDER[:] = order
    for n, boxes in saved.items():
        gm.PARTS[n].boxes = boxes
    print('previews in', out)


def main():
    build()
    base, base_glow = load('goddess_of_death_final.png'), load('goddess_of_death_final_glow.png')
    textures = {}
    for phase, name in ((4, 'unveiled'), (5, 'eternal')):
        atlas, glow = paint_phase(base, base_glow, phase)
        save(atlas, f'goddess_of_death_{name}.png')
        save(glow, f'goddess_of_death_{name}_glow.png')
        textures[phase] = (atlas, glow)
    write_java()
    print(f'{len(ADDED[4])} parts added for the fourth phase, {len(ADDED[5])} more for the fifth')
    if '--preview' in sys.argv:
        preview(textures)


if __name__ == '__main__':
    main()
