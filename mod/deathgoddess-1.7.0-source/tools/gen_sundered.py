#!/usr/bin/env python3
"""Paints the textures of 1.8.0: the two hands out of the sky, the piece of sky, the gaze, the stone heart.

    python3 tools/gen_sundered.py

Requires numpy and pillow. Output is deterministic. None of these textures is laid out box by box:
they are seamless fields of porcelain, flesh and cloud, so every face of every box is the same
material wherever its corner of the sheet happens to fall.
"""
import os

import numpy as np
from PIL import Image

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
TEXTURES = os.path.join(ROOT, 'src/main/resources/assets/deathgoddess/textures')


def lattice(size, cells, rng):
    """Value noise that tiles: `cells` lattice points across `size` pixels."""
    grid = rng.random((cells, cells))
    at = np.arange(size) * cells / size
    i = at.astype(int) % cells
    f = at - np.floor(at)
    f = f * f * (3 - 2 * f)
    j = (i + 1) % cells
    top = grid[i][:, i] * (1 - f)[None, :] + grid[i][:, j] * f[None, :]
    bottom = grid[j][:, i] * (1 - f)[None, :] + grid[j][:, j] * f[None, :]
    return top * (1 - f)[:, None] + bottom * f[:, None]


def fbm(size, cells, rng, octaves=4):
    out = np.zeros((size, size))
    weight = 0.5
    total = 0.0
    for _ in range(octaves):
        out += weight * lattice(size, min(cells, size), rng)
        total += weight
        weight *= 0.5
        cells *= 2
    return out / total


def lines(field, width):
    """Thin lines where the field crosses its middle: cracks, veins."""
    return np.clip(1 - np.abs(field - 0.5) / width, 0, 1)


def save(name, rgb, alpha=None):
    rgb = np.clip(rgb, 0, 1)
    if alpha is None:
        alpha = np.ones(rgb.shape[:2])
    data = np.dstack([rgb, np.clip(alpha, 0, 1)])
    path = os.path.join(TEXTURES, name)
    os.makedirs(os.path.dirname(path), exist_ok=True)
    Image.fromarray((data * 255 + 0.5).astype(np.uint8), 'RGBA').save(path)
    print(name)


def colour(*rgb):
    return np.array(rgb, dtype=float)[None, None, :]


def hands():
    size = 64
    rng = np.random.default_rng(901)
    mottle = fbm(size, 4, rng)[..., None]
    grain = fbm(size, 16, rng, 2)[..., None]
    cracks = lines(fbm(size, 5, rng, 3), 0.035)[..., None]
    fine = lines(fbm(size, 11, rng, 2), 0.03)[..., None]
    # The hand of life: old porcelain, warm where it is thin, crazed all over; gold shows through the cracks.
    life = colour(0.80, 0.74, 0.62) * (0.72 + 0.4 * mottle) * (0.9 + 0.2 * grain)
    life = life * (1 - 0.75 * cracks) * (1 - 0.3 * fine)
    save('entity/sky_hand_life.png', life)
    save('entity/sky_hand_life_glow.png', colour(1.0, 0.74, 0.30) * (cracks ** 1.5) + colour(0.9, 0.5, 0.2) * fine * 0.25)
    # The hand of death: black, wet, and veined with red that is brighter the nearer it is to the surface.
    rng = np.random.default_rng(902)
    mottle = fbm(size, 4, rng)[..., None]
    veins = lines(fbm(size, 5, rng, 3), 0.045)[..., None]
    fine = lines(fbm(size, 12, rng, 2), 0.035)[..., None]
    death = colour(0.085, 0.06, 0.08) * (0.6 + 0.9 * mottle) + colour(0.16, 0.01, 0.03) * grain * 0.5
    death = death * (1 - 0.5 * veins) + colour(0.30, 0.0, 0.03) * veins * 0.5
    save('entity/sky_hand_death.png', death)
    save('entity/sky_hand_death_glow.png', colour(0.95, 0.06, 0.10) * (veins ** 1.4) + colour(0.6, 0.02, 0.05) * fine * 0.35)


def shard():
    size = 128
    rng = np.random.default_rng(903)
    billow = fbm(size, 4, rng)[..., None]
    wisp = fbm(size, 12, rng, 3)[..., None]
    # The same slate and dried blood as the lid of cloud it was torn out of (see shaders/core/sky_eye.fsh).
    density = np.clip(billow * 0.8 + wisp * 0.4, 0, 1)
    cloud = colour(0.045, 0.03, 0.05) * (1 - density) + colour(0.30, 0.15, 0.19) * density
    seams = lines(fbm(size, 6, rng, 3), 0.03)[..., None]
    cloud = cloud * (1 - 0.6 * seams)
    save('entity/sky_shard.png', cloud)
    # What it was torn from still shows in it: light along every seam, and a glow in the thin places.
    thin = np.clip((0.42 - density) / 0.25, 0, 1)
    save('entity/sky_shard_glow.png', colour(1.0, 0.16, 0.14) * seams ** 1.3 + colour(0.7, 0.05, 0.07) * thin * 0.55)


def beam():
    width, height = 32, 64
    rng = np.random.default_rng(904)
    # Streaks running the length of it, of every brightness; both edges of the sheet meet themselves.
    column = fbm(64, 8, rng, 3)[0, :width * 2:2]
    column = (column - column.min()) / (column.max() - column.min())
    run = fbm(64, 4, rng, 3)[:height, :width]
    streak = np.clip(column[None, :] * 1.3 - 0.25, 0, 1) * (0.55 + 0.45 * run)
    sparks = (rng.random((height, width)) > 0.965) * 0.6
    alpha = np.clip(0.3 + 0.7 * streak + sparks, 0, 1)
    rgb = np.ones((height, width, 3)) * (0.75 + 0.25 * streak[..., None])
    save('entity/eye_beam.png', rgb, alpha)


def heart():
    # The heart of the health bar, nine pixels square, turned to stone; twice: veins dim, veins lit.
    shape = [
        '.OO...OO.',
        'OabO.OabO',
        'OcbbObbbO',
        'ObbvbbbdO',
        '.ObbvbdO.',
        '..OvbdO..',
        '...OdO...',
        '....O....',
        '.........',
    ]
    stone = {'a': (0.80, 0.80, 0.82), 'b': (0.52, 0.52, 0.54), 'c': (0.66, 0.66, 0.68), 'd': (0.33, 0.33, 0.36),
             'O': (0.07, 0.06, 0.08)}
    frames = []
    for vein in ((0.42, 0.05, 0.07), (1.0, 0.16, 0.12)):
        frame = np.zeros((9, 9, 4))
        for y, row in enumerate(shape):
            for x, key in enumerate(row):
                if key == '.':
                    continue
                frame[y, x, :3] = vein if key == 'v' else stone[key]
                frame[y, x, 3] = 1.0
        frames.append(frame)
    data = np.concatenate(frames, axis=1)
    save('gui/stone_heart.png', data[..., :3], data[..., 3])


if __name__ == '__main__':
    hands()
    shard()
    beam()
    heart()
