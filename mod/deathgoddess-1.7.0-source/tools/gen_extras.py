#!/usr/bin/env python3
"""Paints the small textures of the third phase's great attacks: the hand of the dead and the meteor.

    python3 tools/gen_extras.py

The Goddess herself is tools/gen_model.py. Requires numpy and Pillow. Output is deterministic.
"""
import os

import numpy as np
from PIL import Image

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(ROOT, 'src/main/resources/assets/deathgoddess/textures/entity')


def save(rgba, name):
    Image.fromarray(np.clip(rgba * 255 + 0.5, 0, 255).astype(np.uint8), 'RGBA').save(os.path.join(OUT, name))


def grain(rng, h, w, octaves=3):
    """Blocky value noise, 0..1: coarse blotches with finer ones on top."""
    total = np.zeros((h, w))
    weight = 0.0
    for octave in range(octaves):
        cell = max(1, 8 >> octave)
        coarse = rng.random((h // cell + 1, w // cell + 1))
        total += np.kron(coarse, np.ones((cell, cell)))[:h, :w] * 0.5 ** octave
        weight += 0.5 ** octave
    return total / weight


def cracks(rng, size, count, length):
    """A mask of wandering one-pixel lines."""
    mask = np.zeros((size, size))
    for _ in range(count):
        y, x = rng.integers(0, size, 2).astype(float)
        angle = rng.random() * np.pi * 2
        for _ in range(length):
            mask[int(y) % size, int(x) % size] = 1.0
            angle += (rng.random() - 0.5) * 1.2
            y += np.sin(angle)
            x += np.cos(angle)
    return mask


def dead_hand():
    """Layout (32x32): forearm box at 0,0; palm at 12,0; finger at 0,16; fingertip at 4,16; thumb at 8,16."""
    rng = np.random.default_rng(1401)
    noise = grain(rng, 32, 32)
    bone = np.array([0.62, 0.60, 0.52])
    rot = np.array([0.24, 0.26, 0.22])
    rgb = bone[None, None, :] * (0.55 + 0.45 * noise[..., None]) + rot[None, None, :] * (1 - noise[..., None]) * 0.5
    # Sinew: dark streaks running the length of the arm.
    streaks = rng.random(32) < 0.3
    rgb[:, streaks] *= 0.72
    # The forearm's sides run from the wrist (v=3) down to the ground (v=16); it comes up bloody.
    fade = np.clip((np.arange(32) - 8) / 8.0, 0, 1)[:, None, None]
    blood = np.array([0.36, 0.03, 0.06])
    rgb[:16, :12] = rgb[:16, :12] * (1 - 0.8 * fade[:16]) + blood * 0.8 * fade[:16]
    # Claws.
    rgb[16:23, 4:8] *= 0.35
    rgb[16:23, 8:12] *= 0.55
    save(np.dstack([rgb, np.ones((32, 32))]), 'dead_hand.png')


def meteor():
    rng = np.random.default_rng(1402)
    noise = grain(rng, 64, 64, 4)
    rock = np.array([0.13, 0.10, 0.11])
    rgb = rock[None, None, :] * (0.45 + 1.1 * noise[..., None])
    veins = cracks(rng, 64, 22, 26)
    # The stone is split through and lit from inside; the colour texture only darkens around the seams.
    near = np.clip(veins + np.roll(veins, 1, 0) + np.roll(veins, -1, 0) + np.roll(veins, 1, 1) + np.roll(veins, -1, 1), 0, 1)
    rgb *= (1 - 0.5 * near[..., None])
    rgb = rgb * (1 - veins[..., None]) + np.array([0.9, 0.16, 0.12]) * veins[..., None]
    save(np.dstack([rgb, np.ones((64, 64))]), 'meteor.png')

    heat = np.array([1.0, 0.22, 0.16])[None, None, :] * veins[..., None]
    heat += np.array([0.5, 0.04, 0.05])[None, None, :] * (near - veins)[..., None] * 0.7
    save(np.dstack([heat, np.ones((64, 64))]), 'meteor_glow.png')


if __name__ == '__main__':
    dead_hand()
    meteor()
    print('dead_hand.png, meteor.png, meteor_glow.png')
