#!/usr/bin/env python3
"""Turns a folder of recorded takes into the sounds the game loads.

    python3 tools/import_sounds.py path/to/takes

A take is matched to a sound by its file name: either the plain name (sweep.wav, knell.mp3) or the
name ElevenLabs gives a download, which is cut from the start of the prompt, so a prompt that begins
with the heading from SOUNDS.md comes down as "###_`goddesssweep.og_#1-1795347370980.wav". Two takes
that both read "requiem" are told apart by length: the shorter one is the charge.

Each take is mixed to mono (the game only places mono sounds in the world), has the silence trimmed
off both ends, is cut short where the game plays it many times over, is levelled, and is written as
Ogg Vorbis over the file of the same name. What is done to each sound is the table below; SOUNDS.md
says why.

Requires numpy and ffmpeg with libvorbis.
"""
import os
import re
import subprocess
import sys

import numpy as np

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(ROOT, 'src/main/resources/assets/deathgoddess/sounds/goddess')
RATE = 44100

# max:    longest it may be, in seconds; anything after that is faded away
# fade:   length of the fade out (default 0.06, or 0.2 where "max" cut it short)
# fade_in: length of the fade in (default 0.004)
# attack: start where the take first comes within this many dB of its peak, instead of where it
#         first makes any sound at all; for takes with a long quiet run-up to the part that matters
SOUNDS = {
    'ambient1': {},
    'ambient2': {},
    'ambient3': {},
    'blade_wave': {'max': 1.5},           # Curtain Call plays it four times in three seconds
    'cast_blade': {},
    'cast_sigil': {},
    'curtain_call': {},
    'danse': {},
    'death': {},
    'eye_cast': {'max': 1.3},             # up to eight overlap
    'eye_hit': {},
    'final_act': {},
    'fissure_crack': {},
    'gaze_charge': {'max': 2.0},          # the release starts on that tick
    'gaze_release': {},
    'glide': {'max': 2.0, 'fade_in': 0.15, 'fade': 0.35},   # repeats every 1.7 s; the fades overlap
    'hand_grab': {'max': 0.6},            # every hand that has hold of somebody, every 0.6 s
    'hands_rise': {},
    'hurt1': {},
    'hurt2': {},
    'knell': {},
    'lance_fire': {'max': 1.1, 'attack': -20},   # the lance is gone in a third of a second
    'lance_form': {'max': 1.5},           # ten of them stack
    'meteor_fall': {'max': 1.7},          # the stone lands on that tick; around ten overlap
    'meteor_impact': {'max': 2.0, 'fade': 0.4},  # up to five within 0.6 s
    'phase': {},
    'rain_fall': {'max': 1.2, 'fade': 0.4},      # five a second
    'reap': {},
    'requiem_charge': {'max': 2.5},       # the seal strikes on that tick
    'requiem_release': {},
    'sigil_erupt1': {},
    'sigil_erupt2': {},
    'sky_part': {},
    'spawn': {},
    'strings': {},
    'sweep': {},
    'thread_yank': {},
    'threads_descend': {},
    'veil_step': {'max': 1.8},            # plays twice, 0.7 s apart
    'warning': {},
    'watched': {},
    'wither': {},
}

PEAK = -1.0          # dBFS ceiling of every file
BODY = -20.0         # level the sounding part of a take is brought up towards
MAX_LIFT = 6.0       # most a take is pushed into the limiter to get there
DENSE = -14.0        # a take that is all body and no spike is held down to this


def db(value):
    return 20.0 * np.log10(max(float(value), 1e-9))


def rms(samples):
    return float(np.sqrt(np.mean(samples ** 2))) if len(samples) else 0.0


def decode(path):
    raw = subprocess.run(['ffmpeg', '-v', 'error', '-i', path, '-ac', '2', '-ar', str(RATE), '-f', 'f32le', '-'],
                         capture_output=True, check=True).stdout
    return np.frombuffer(raw, dtype=np.float32).reshape(-1, 2).astype(np.float64)


def to_mono(stereo):
    """The plain mix, unless the two sides cancel each other; then the louder side on its own."""
    mid = stereo.mean(axis=1)
    sides = [stereo[:, 0], stereo[:, 1]]
    louder = max(sides, key=rms)
    if db(rms(mid)) < db(rms(louder)) - 2.5:
        return louder, 'L' if louder is sides[0] else 'R'
    return mid, 'mix'


def active_rms(samples):
    """Level of the part of the take that is actually sounding."""
    win = RATE // 20
    env = np.array([rms(samples[i:i + win]) for i in range(0, max(1, len(samples) - win + 1), win)])
    return rms(env[env > env.max() * 10 ** (-30 / 20)])


def shape(samples, options):
    peak = np.abs(samples).max()
    if peak <= 0:
        raise ValueError('silent take')
    start_at = 10 ** (options.get('attack', -40) / 20) * peak
    loud = np.nonzero(np.abs(samples) > start_at)[0]
    lead_in = int((0.05 if 'attack' in options else 0.005) * RATE)
    start = max(0, loud[0] - lead_in)
    audible = np.nonzero(np.abs(samples) > 10 ** (-50 / 20) * peak)[0]
    end = min(len(samples), audible[-1] + int(0.05 * RATE))
    samples = samples[start:end].copy()

    cut = 'max' in options and len(samples) > options['max'] * RATE
    if cut:
        samples = samples[:int(options['max'] * RATE)]
    fade_in = int(options.get('fade_in', 0.02 if 'attack' in options else 0.004) * RATE)
    fade_out = int(min(options.get('fade', 0.2 if cut else 0.06), len(samples) / RATE / 3) * RATE)
    samples[:fade_in] *= np.linspace(0.0, 1.0, fade_in)
    samples[len(samples) - fade_out:] *= np.linspace(1.0, 0.0, fade_out)
    return samples


def level(samples):
    """Gain in dB: peak to the ceiling, then a little more for takes that are one spike and a whisper,
    and a little less for takes with no spike at all, which would otherwise drown the rest."""
    gain = PEAK - db(np.abs(samples).max())
    body = db(active_rms(samples)) + gain
    return gain + float(np.clip(BODY - body, 0.0, MAX_LIFT)) + min(0.0, DENSE - body)


def encode(samples, gain, path):
    limiter = 'volume=%.2fdB,alimiter=limit=%.4f:attack=2:release=40:level=false' % (gain, 10 ** (PEAK / 20))
    subprocess.run(['ffmpeg', '-v', 'error', '-y', '-f', 'f32le', '-ar', str(RATE), '-ac', '1', '-i', '-',
                    '-af', limiter, '-map_metadata', '-1', '-c:a', 'libvorbis', '-q:a', '5', path],
                   input=samples.astype(np.float32).tobytes(), check=True)


def key_of(filename):
    stem = os.path.splitext(os.path.basename(filename))[0].lower()
    match = re.search(r'goddess[^a-z0-9]*([a-z0-9_.]+?)_#', stem)
    key = match.group(1) if match else stem
    return re.sub(r'\.o?g?g?$', '', key).rstrip('_.')


def assign(takes):
    """take path -> sound name."""
    by_key = {}
    for path in takes:
        by_key.setdefault(key_of(path), []).append(path)
    result, unmatched = {}, []
    for key, paths in by_key.items():
        names = [key] if key in SOUNDS else [name for name in SOUNDS if name.startswith(key)]
        paths.sort(key=lambda p: len(decode(p)))
        for path, name in zip(paths, names):
            result[path] = name
        unmatched += paths[len(names):]
    return result, unmatched


def main():
    if len(sys.argv) != 2 or not os.path.isdir(sys.argv[1]):
        sys.exit(__doc__)
    folder = sys.argv[1]
    takes = sorted(os.path.join(folder, f) for f in os.listdir(folder)
                   if f.lower().endswith(('.wav', '.mp3', '.ogg', '.flac', '.m4a')))
    assigned, unmatched = assign(takes)
    for path, name in sorted(assigned.items(), key=lambda item: item[1]):
        stereo = decode(path)
        mono, side = to_mono(stereo)
        shaped = shape(mono, SOUNDS[name])
        gain = level(shaped)
        encode(shaped, gain, os.path.join(OUT, name + '.ogg'))
        print('%-16s %5.2f s -> %5.2f s  %+5.1f dB  %-3s  %s' % (
            name, len(mono) / RATE, len(shaped) / RATE, gain, side, os.path.basename(path)))
    for path in unmatched:
        print('no sound matches %s' % os.path.basename(path))
    missing = [name for name in SOUNDS if name not in assigned.values() and not name[-1] in '23']
    if missing:
        print('no take for: %s' % ', '.join(missing))


if __name__ == '__main__':
    main()
