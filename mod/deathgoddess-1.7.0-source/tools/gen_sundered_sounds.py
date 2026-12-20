#!/usr/bin/env python3
"""Synthesises the sounds of 1.8.0: the fifth phase, her last end, and the music under the epilogue.

    python3 tools/gen_sundered_sounds.py

Like the stand-ins of tools/gen_sounds.py these are made from nothing but arithmetic, so that the mod
never ships a sound it has no right to. Replace any of them with a recording through
tools/import_sounds.py. Requires numpy, scipy and ffmpeg (with libvorbis). Output is deterministic.
"""
import os
import subprocess
import tempfile

import numpy as np
from scipy.io import wavfile

from gen_sounds import (SR, TAU, bell, bp, choir, fade, hp, lp, mix, noise, phase_of, reverb, saw, swell, tt)

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(ROOT, 'src/main/resources/assets/deathgoddess/sounds')


def boom(d, start, end, decay, rng=None):
    t = tt(d)
    return np.sin(phase_of(np.interp(t, [0, d * 0.3, d], [start, (start + end) / 2, end]))) * np.exp(-t * decay)


def crackle(d, rng, count, lo=900, hi=7000, length=0.008, lean=1.0):
    """Dry little breaks scattered through `d` seconds; `lean` above 1 crowds them towards the start."""
    n = int(SR * d)
    out = np.zeros(n)
    for _ in range(count):
        i = int(rng.random() ** lean * (n - int(SR * length) - 1))
        click = noise(length, rng) * np.exp(-tt(length) * (3.5 / length))
        out[i:i + len(click)] += click * rng.uniform(0.3, 1.0)
    return bp(out, lo, hi)


def finger_snap():
    """Her fingers. The slide of skin, the snap itself - dry, close, very sharp - and then how far it carries."""
    rng = np.random.default_rng(801)
    d = 2.6
    at = 0.11
    slide = bp(noise(at, rng), 2500, 9000) * np.linspace(0, 1, int(SR * at)) ** 3 * 0.12
    # The snap: a click a few milliseconds long, and the hollow of the palm ringing after it.
    click = hp(noise(0.004, rng), 1800) * np.exp(-tt(0.004) * 900) * 2.6
    t = tt(0.09)
    palm = (np.sin(TAU * 1850 * t) + 0.7 * np.sin(TAU * 2740 * t + 1.0) + 0.4 * np.sin(TAU * 3900 * t + 2.0)) * np.exp(-t * 85)
    body = bp(noise(0.05, rng), 900, 4200) * np.exp(-tt(0.05) * 120) * 1.2
    snap = mix(0.1, (0, click), (0.0006, palm * 0.9), (0.0004, body))
    dry = mix(d, (0, slide), (at, snap))
    # What answers it: the whole stage, from underneath.
    under = boom(1.9, 62, 30, 2.4) * 0.9
    hush = bp(noise(1.6, rng), 200, 1800) * np.exp(-tt(1.6) * 3.2) * 0.25
    wet = mix(d, (at + 0.012, under), (at + 0.012, hush))
    return fade(reverb(dry, rng, 2.4, 0.5, 5200, 3.2)[:int(SR * d)] + wet, 0.001, 0.5)


def sky_tear():
    """The sky coming apart along a seam: cloth, then stone, then thunder from the other side."""
    rng = np.random.default_rng(802)
    d = 5.0
    n = int(SR * d)
    t = tt(d)
    grow = np.linspace(0, 1, n)
    rip = crackle(d, rng, 900, 500, 6500, 0.012, 0.6) * (0.3 + grow ** 1.5)
    cloth = bp(noise(d, rng), 700, 5000) * swell(n, 0.55, 2.2) * (0.6 + 0.4 * np.sin(TAU * 13 * t) ** 2) * 0.6
    groan = saw(phase_of(np.interp(t, [0, 2.6, d], [38, 52, 31]))) * swell(n, 0.5, 1.4)
    groan = lp(groan, 260) * 0.9
    crack = hp(noise(0.25, rng), 600) * np.exp(-tt(0.25) * 16) * 2.0
    thunder = boom(2.3, 70, 26, 1.6) * 1.6 + bp(noise(2.3, rng), 60, 900) * np.exp(-tt(2.3) * 1.9) * 0.9
    voices = choir(np.full(n, 98.0), d, rng) * grow ** 2 * 0.1
    return reverb(fade(mix(d, (0, rip), (0, cloth), (0, groan), (0, voices), (2.6, crack), (2.62, thunder)), 0.05, 0.6),
                  rng, 3.0, 0.5)


def totem_burn():
    """A totem taking fire: the flare, the crackle, and its one bright note going flat and out."""
    rng = np.random.default_rng(803)
    d = 2.4
    n = int(SR * d)
    t = tt(d)
    flare = bp(noise(d, rng), 300, 3800) * swell(n, 0.1, 1.5) * 0.9
    fire = crackle(d, rng, 260, 1200, 8000, 0.006, 1.4) * 0.9
    glide = np.interp(t, [0, 0.4, d], [1.0, 0.97, 0.62])
    note = sum(a * np.sin(phase_of(f * glide) + p) for f, a, p in ((1046.5, 1.0, 0.0), (1568.0, 0.5, 1.0), (2093.0, 0.3, 2.0)))
    note *= np.exp(-t * 2.2) * (0.75 + 0.25 * np.sin(TAU * 9 * t)) * 0.35
    return reverb(fade(flare + fire + note, 0.004, 0.4), rng, 1.4, 0.35)


def heartbeat(rng, deep=1.0, dull=False):
    """One lub-dub."""
    lub = boom(0.22, 78 * deep, 42 * deep, 16) * 1.0
    dub = boom(0.2, 96 * deep, 50 * deep, 20) * 0.7
    beat = mix(0.6, (0, lub), (0.17, dub))
    if dull:
        # Through stone: lower, and with something in it that grinds.
        beat = lp(beat, 140) * 1.5 + bp(noise(0.6, rng), 120, 600) * np.exp(-tt(0.6) * 9) * 0.25
    return beat


def heart_stone():
    """A heart, beating fast; fire in it; and then the long sound of it going to stone, and beating on in there."""
    rng = np.random.default_rng(804)
    d = 7.8
    layers = []
    # Quick while it is flesh; the fire reaches it at 0.7 s and it falters.
    for at in (0.0, 0.6, 1.2, 1.85, 2.65):
        layers.append((at, heartbeat(rng) * (1.0 if at < 1.5 else 0.75)))
    n = int(SR * 2.6)
    burn = bp(noise(2.6, rng), 350, 4200) * swell(n, 0.35, 1.6) * 0.5 + crackle(2.6, rng, 340, 1400, 8500, 0.006) * 0.7
    layers.append((0.6, burn))
    # Hardening: grinding, and the dry ticks of something cracking as it sets.
    m = int(SR * 2.6)
    tg = tt(2.6)
    grind = lp(saw(phase_of(np.interp(tg, [0, 2.6], [64, 30])) + 6 * np.sin(TAU * 7 * tg)), 420) * swell(m, 0.4, 1.3) * 0.55
    grit = bp(noise(2.6, rng), 180, 1500) * swell(m, 0.5, 1.2) * (0.5 + 0.5 * np.sin(TAU * 17 * tg) ** 2) * 0.4
    ticks = crackle(2.6, rng, 70, 1800, 7000, 0.01, 0.8) * 0.8
    layers.append((2.2, grind + grit + ticks))
    layers.append((4.55, hp(noise(0.18, rng), 900) * np.exp(-tt(0.18) * 22) * 1.1))
    # And slow, once it is stone.
    for at in (4.75, 6.4):
        layers.append((at, heartbeat(rng, 0.8, True)))
    return reverb(fade(mix(d, *layers), 0.01, 0.6), rng, 2.0, 0.3)


def sky_hands():
    """Two things the size of the field coming down through the cloud."""
    rng = np.random.default_rng(805)
    d = 3.8
    n = int(SR * d)
    t = tt(d)
    air = bp(noise(d, rng), 120, 1600) * swell(n, 0.6, 1.6) * (0.7 + 0.3 * np.sin(TAU * 2.2 * t))
    fall = lp(saw(phase_of(np.interp(t, [0, d], [92, 36]))), 300) * swell(n, 0.5, 1.2) * 0.8
    voices = sum(choir(np.full(n, f), d, rng) for f in (73.4, 110.0, 146.8)) * swell(n, 0.55, 1.5) * 0.09
    return reverb(fade(air + fall + voices, 0.2, 0.8), rng, 2.6, 0.5)


def hand_slam():
    """A palm ten blocks across on the ground."""
    rng = np.random.default_rng(806)
    d = 1.7
    thud = boom(1.3, 84, 27, 3.2) * 1.7
    slap = bp(noise(0.09, rng), 300, 3500) * np.exp(-tt(0.09) * 40) * 1.6
    crack = hp(noise(0.03, rng), 2000) * np.exp(-tt(0.03) * 140) * 1.2
    debris = crackle(1.2, rng, 120, 500, 5000, 0.012, 2.0) * 0.7
    dust = bp(noise(1.4, rng), 150, 1200) * np.exp(-tt(1.4) * 3.5) * 0.5
    return reverb(fade(mix(d, (0, thud), (0, slap), (0, crack), (0.03, debris), (0.02, dust)), 0.001, 0.4), rng, 1.6, 0.35)


def giant_rise():
    """Her, the size of the sky, standing up out of nothing."""
    rng = np.random.default_rng(807)
    d = 4.6
    n = int(SR * d)
    t = tt(d)
    grow = np.linspace(0, 1, n)
    rise = np.interp(t, [0, d], [0.7, 1.0])
    voices = sum(choir(f * rise, d, rng) for f in (55.0, 82.4, 110.0, 130.8, 164.8)) * grow ** 1.4 * 0.11
    under = np.sin(phase_of(np.interp(t, [0, d], [30, 44]))) * grow * 0.8
    stone = lp(saw(phase_of(np.interp(t, [0, d], [41, 58])) + 5 * np.sin(TAU * 5 * t)), 320) * swell(n, 0.7, 1.4) * 0.45
    toll = bell(55, 2.6, rng, decay=1.3) * 0.9
    return reverb(fade(mix(d, (0, voices), (0, under), (0, stone), (2.3, toll)), 0.3, 0.9), rng, 3.0, 0.55)


def shard_tear():
    """A piece of the sky breaking loose in her hand."""
    rng = np.random.default_rng(808)
    d = 3.2
    n = int(SR * d)
    t = tt(d)
    snap = hp(noise(0.2, rng), 500) * np.exp(-tt(0.2) * 20) * 2.2
    rend = crackle(d, rng, 500, 400, 6000, 0.014, 1.5) * 0.9
    groan = lp(saw(phase_of(np.interp(t, [0, 1.2, d], [58, 44, 36])) + 8 * np.sin(TAU * 6 * t)), 380) * swell(n, 0.25, 1.2) * 0.8
    fall = bp(noise(d, rng), 200, 2200) * swell(n, 0.2, 1.3) * 0.45
    return reverb(fade(mix(d, (0.05, snap), (0, rend), (0, groan), (0, fall)), 0.01, 0.8), rng, 2.6, 0.5)


def shard_impact():
    """The sky hitting the ground."""
    rng = np.random.default_rng(809)
    d = 5.0
    hit = boom(3.6, 96, 22, 1.5) * 2.0
    second = boom(2.4, 54, 24, 2.0) * 1.0
    crack = hp(noise(0.12, rng), 900) * np.exp(-tt(0.12) * 34) * 2.0
    roar = bp(noise(4.4, rng), 60, 1400) * np.exp(-tt(4.4) * 1.3) * 1.1
    debris = crackle(3.2, rng, 520, 400, 6000, 0.014, 1.8) * 0.8
    toll = bell(41.2, 4.0, rng, decay=0.9) * 0.7
    return reverb(fade(mix(d, (0, hit), (0.09, second), (0, crack), (0, roar), (0.05, debris), (0.02, toll)), 0.001, 1.2),
                  rng, 3.2, 0.5)


def beam_open():
    """The eye looking down: a note that climbs until it is a light."""
    rng = np.random.default_rng(810)
    d = 1.8
    n = int(SR * d)
    t = tt(d)
    climb = np.interp(t, [0, 1.3, d], [180, 900, 880])
    tone = (np.sin(phase_of(climb)) + 0.5 * np.sin(phase_of(climb * 1.5) + 1.0) + 0.3 * np.sin(phase_of(climb * 2.01)))
    tone *= swell(n, 0.72, 2.0) * 0.4
    hiss = bp(noise(d, rng), 2500, 9000) * swell(n, 0.75, 3.0) * 0.5
    strike = mix(0.9, (0, bell(880, 0.9, rng, decay=4.0) * 0.5), (0, boom(0.7, 110, 55, 5) * 0.8))
    return reverb(fade(mix(d, (0, tone), (0, hiss), (1.3, strike)), 0.02, 0.3), rng, 1.6, 0.4)


def beam_hum():
    """The gaze, resting on the ground: a low note with a glare on top of it."""
    rng = np.random.default_rng(811)
    d = 1.9
    n = int(SR * d)
    t = tt(d)
    low = lp(saw(phase_of(np.full(n, 82.4)) + 0.6 * np.sin(TAU * 5.5 * t)), 500) * 0.7
    fifth = np.sin(TAU * 123.5 * t) * 0.3 + np.sin(TAU * 247 * t + 0.4) * 0.15
    glare = bp(noise(d, rng), 3000, 8000) * (0.5 + 0.5 * np.sin(TAU * 31 * t)) * 0.12
    spit = crackle(d, rng, 60, 2000, 9000, 0.005) * 0.3
    return fade((low + fifth + glare + spit) * swell(n, 0.5, 0.5), 0.3, 0.5)


def last_light():
    """Her end. A cry that does not finish; then every voice she ever took, rising, and a silence with one bell in it."""
    rng = np.random.default_rng(812)
    d = 16.5
    n = int(SR * d)
    t = tt(d)
    # The blow, and what it lets out of her.
    cry_d = 2.4
    tc = tt(cry_d)
    cry = sum(choir(np.interp(tc, [0, 0.3, cry_d], [f * 1.1, f, f * 0.5]), cry_d, rng) for f in (392.0, 466.2, 587.3))
    cry = cry * np.exp(-tc * 1.4) * 0.3
    hit = boom(1.6, 80, 30, 2.6) * 1.4
    # Threads letting go, one after another.
    snaps = []
    for at in (4.6, 5.2, 5.6, 6.0, 6.4, 9.6):
        ts = tt(0.5)
        twang = np.sin(phase_of(np.interp(ts, [0, 0.5], [880, 420]))) * np.exp(-ts * 9) * 0.35
        tick = hp(noise(0.02, rng), 2500) * np.exp(-tt(0.02) * 200) * 0.5
        snaps.append((at, mix(0.5, (0, twang), (0, tick))))
    # The voices: a low open chord that opens upward, into the major, as the light takes her.
    rise = np.linspace(0, 1, n)
    dark = sum(choir(np.full(n, f), d, rng) for f in (65.4, 98.0, 130.8, 155.6)) * swell(n, 0.45, 1.3) * 0.085
    bright = sum(choir(np.full(n, f), d, rng) for f in (130.8, 196.0, 261.6, 329.6, 392.0, 523.3))
    bright *= np.clip((rise - 0.5) / 0.35, 0, 1) ** 2 * np.clip((1.0 - rise) / 0.1, 0, 1) * 0.075
    shimmer = bp(noise(d, rng), 3000, 9000) * np.clip((rise - 0.58) / 0.3, 0, 1) ** 2 * np.clip((0.96 - rise) / 0.05, 0, 1) * 0.12
    under = np.sin(phase_of(np.interp(t, [0, d], [36, 49]))) * swell(n, 0.8, 1.2) * 0.5
    bells = [(at, bell(f, 3.5, rng, decay=1.1) * 0.5) for at, f in ((10.0, 261.6), (11.6, 329.6), (13.0, 392.0), (14.4, 523.3))]
    end = bell(1046.5, 1.6, rng, decay=2.2) * 0.35
    out = mix(d, (0, hit), (0.02, cry), (0, dark), (0, bright), (0, shimmer), (0, under), (15.5, end), *bells, *snaps)
    return reverb(fade(out, 0.001, 0.4), rng, 3.2, 0.45)[:int(SR * (d + 2.5))]


def pad(freqs, d, rng):
    """A chord of soft voices: each note a few detuned sines with slow, separate breathing."""
    n = int(SR * d)
    t = tt(d)
    out = np.zeros(n)
    for f in freqs:
        for detune in (-0.35, 0.0, 0.3):
            ph = rng.uniform(0, TAU)
            breath = 0.75 + 0.25 * np.sin(TAU * rng.uniform(0.05, 0.13) * t + rng.uniform(0, TAU))
            hz = f * 2 ** (detune / 100)
            out += (np.sin(TAU * hz * t + ph) + 0.28 * np.sin(TAU * hz * 2 * t + ph * 1.7)
                    + 0.1 * np.sin(TAU * hz * 3 * t + ph * 0.6)) * breath
    return out / (3 * len(freqs))


def epilogue():
    """What plays under the last words: slow chords that never quite resolve, and a bell a long way off."""
    rng = np.random.default_rng(813)
    bar = 9.6
    # A minor, F, C, E minor; then D minor, A minor, F, and an E left open, with no third to say which way it falls.
    chords = [
        (110.0, 164.8, 220.0, 261.6, 329.6), (87.3, 130.8, 174.6, 220.0, 349.2),
        (65.4, 130.8, 196.0, 261.6, 329.6), (82.4, 123.5, 164.8, 246.9, 392.0),
        (73.4, 146.8, 220.0, 293.7, 349.2), (110.0, 164.8, 220.0, 261.6, 440.0),
        (87.3, 130.8, 174.6, 261.6, 349.2), (82.4, 123.5, 164.8, 246.9, 329.6),
    ]
    order = chords + chords[:4]
    d = bar * len(order) + 6.0
    out = np.zeros(int(SR * d))
    overlap = 3.2
    for i, chord in enumerate(order):
        length = bar + overlap
        n = int(SR * length)
        env = np.minimum(np.linspace(0, length / overlap, n), 1.0) * np.minimum(np.linspace(length / overlap, 0, n), 1.0)
        env = env * env * (3 - 2 * env)
        sig = pad(chord, length, rng) * env
        at = int(SR * bar * i)
        out[at:at + n] += sig[:len(out) - at]
    out = lp(out, 2400)
    t = tt(d)
    air = bp(noise(d, rng), 400, 2600) * (0.5 + 0.5 * np.sin(TAU * 0.07 * t)) * 0.012
    # The bell: the top of each chord, once, somewhere in its bar, and again an octave down at the turn of the phrase.
    notes = []
    for i, chord in enumerate(order):
        notes.append((bar * i + 2.4 + rng.uniform(0, 3.0), bell(chord[-1] * 2, 6.0, rng, decay=0.9) * 0.05))
        if i % 4 == 3:
            notes.append((bar * i + 7.0, bell(chord[0] * 2, 7.0, rng, decay=0.7) * 0.06))
    out = out * 0.5 + air + mix(d, *notes)
    out = reverb(out, rng, 4.0, 0.4, 2600, 1.6)[:int(SR * d)]
    return fade(out, 4.0, 8.0)


SOUNDS = {
    'goddess/finger_snap': finger_snap, 'goddess/sky_tear': sky_tear, 'goddess/totem_burn': totem_burn,
    'goddess/heart_stone': heart_stone, 'goddess/sky_hands': sky_hands, 'goddess/hand_slam': hand_slam,
    'goddess/giant_rise': giant_rise, 'goddess/shard_tear': shard_tear, 'goddess/shard_impact': shard_impact,
    'goddess/beam_open': beam_open, 'goddess/beam_hum': beam_hum, 'goddess/last_light': last_light,
    'music/epilogue': epilogue,
}


def main():
    with tempfile.TemporaryDirectory() as tmp:
        for name, make in SOUNDS.items():
            x = make()
            x = x / (np.max(np.abs(x)) + 1e-9) * 0.89
            wav = os.path.join(tmp, os.path.basename(name) + '.wav')
            wavfile.write(wav, SR, (x * 32767).astype(np.int16))
            path = os.path.join(OUT, name + '.ogg')
            os.makedirs(os.path.dirname(path), exist_ok=True)
            subprocess.run(['ffmpeg', '-v', 'error', '-y', '-i', wav, '-ac', '1', '-c:a', 'libvorbis', '-q:a', '4',
                            '-map_metadata', '-1', '-bitexact', path], check=True)
            print(f'{name}: {len(x) / SR:.2f}s')


if __name__ == '__main__':
    main()
