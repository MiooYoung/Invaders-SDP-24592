"""Generate the original "Chinese can fly" team theme (KAN-38).

Writes res/audio/bgm/music_chinese_can_fly.wav: a seamless 16-bar loop in the
G major pentatonic scale (G A B D E) at 140 BPM, 44.1 kHz 16-bit stereo, which
matches AudioMixer.FORMAT. The piece is composed for this project; no
third-party audio is used.

Voices: a 25% pulse lead with vibrato and a 3/8 echo, a plucked pentatonic
arpeggio panned left/right, a triangle bass and noise/sine drums. Echo tails
wrap around the end of the buffer so the loop has no click or gap.

Usage (from the repository root, standard library only):
    python scripts/generate_team_theme.py
"""

import math
import random
import struct
import wave
from pathlib import Path

RATE = 44100
BPM = 140
EIGHTH = 60.0 / BPM / 2
BARS = 16
TOTAL = int(round(BARS * 8 * EIGHTH * RATE))
OUTPUT = Path(__file__).resolve().parent.parent / "res" / "audio" / "bgm" / "music_chinese_can_fly.wav"

# MIDI note numbers.
G3, A3, B3, C4, D4, E4 = 55, 57, 59, 60, 62, 64
G4, A4, B4, D5, E5, G5, A5, B5 = 67, 69, 71, 74, 76, 79, 81, 83
REST = None

# (note, length in eighths); every bar sums to 8.
MELODY = [
    # A: the call
    (D5, 2), (E5, 1), (D5, 1), (B4, 2), (A4, 2),
    (G4, 2), (A4, 1), (B4, 1), (D5, 4),
    (E5, 2), (G5, 1), (E5, 1), (D5, 2), (B4, 2),
    (A4, 2), (B4, 1), (A4, 1), (G4, 4),
    (B4, 1), (D5, 1), (E5, 2), (G5, 2), (E5, 2),
    (D5, 1), (E5, 1), (D5, 1), (B4, 1), (A4, 4),
    (G4, 1), (A4, 1), (B4, 1), (D5, 1), (E5, 2), (D5, 1), (B4, 1),
    (A4, 2), (B4, 2), (G4, 4),
    # B: take-off
    (G5, 2), (A5, 1), (G5, 1), (E5, 2), (D5, 2),
    (E5, 2), (G5, 2), (A5, 4),
    (B5, 2), (A5, 1), (G5, 1), (E5, 2), (G5, 2),
    (A5, 6), (G5, 2),
    (E5, 1), (G5, 1), (A5, 2), (G5, 1), (E5, 1), (D5, 2),
    (B4, 1), (D5, 1), (E5, 2), (D5, 4),
    (G4, 1), (A4, 1), (B4, 1), (D5, 1), (E5, 1), (G5, 1), (A5, 1), (B5, 1),
    (G5, 6), (REST, 2),
]

# Chord per bar: bass root and pentatonic arpeggio tones.
CHORDS = [
    (G3, [G4, B4, D5, B4]), (E4 - 12, [E4, G4, B4, G4]), (C4 - 12, [E4, G4, A4, G4]), (D4 - 12, [D4, A4, D5, A4]),
    (G3, [G4, B4, D5, B4]), (E4 - 12, [E4, G4, B4, G4]), (C4 - 12, [E4, G4, A4, G4]), (D4 - 12, [D4, A4, D5, A4]),
    (C4 - 12, [E4, G4, A4, E5]), (D4 - 12, [D4, A4, D5, E5]), (E4 - 12, [E4, B4, D5, E5]), (D4 - 12, [D4, A4, D5, A4]),
    (C4 - 12, [E4, G4, A4, E5]), (G3, [G4, B4, D5, G5]), (E4 - 12, [E4, B4, D5, E5]), (G3, [G4, B4, D5, G5]),
]


def freq(note):
    return 440.0 * 2 ** ((note - 69) / 12)


def envelope(t, length, attack=0.005, release=0.04):
    if t < attack:
        return t / attack
    if t > length - release:
        return max(0.0, (length - t) / release)
    return 1.0


def add(buffer, start, samples, pan):
    """Mixes mono samples into the stereo buffer, wrapping past the loop end."""
    left = math.cos(pan * math.pi / 2)
    right = math.sin(pan * math.pi / 2)
    for i, value in enumerate(samples):
        index = (start + i) % TOTAL
        buffer[2 * index] += value * left
        buffer[2 * index + 1] += value * right


def lead_note(note, seconds):
    f = freq(note)
    n = int(seconds * RATE)
    out = []
    phase = 0.0
    for i in range(n):
        t = i / RATE
        vibrato = 1 + (0.006 * math.sin(2 * math.pi * 5.5 * t) if t > 0.12 else 0)
        phase = (phase + f * vibrato / RATE) % 1.0
        square = 1.0 if phase < 0.25 else -1.0
        out.append(0.16 * square * envelope(t, seconds, release=0.05) * (1 - 0.25 * min(1, t / 0.6)))
    return out


def pluck(note, seconds):
    f = freq(note)
    n = int(seconds * RATE)
    return [0.09 * math.exp(-t * 7) * (math.sin(2 * math.pi * f * t) + 0.35 * math.sin(4 * math.pi * f * t))
            * envelope(t, seconds, attack=0.002, release=0.02)
            for t in (i / RATE for i in range(n))]


def bass(note, seconds):
    f = freq(note)
    n = int(seconds * RATE)
    out = []
    for i in range(n):
        t = i / RATE
        phase = (f * t) % 1.0
        triangle = 4 * abs(phase - 0.5) - 1
        out.append(0.24 * triangle * envelope(t, seconds, release=0.03))
    return out


def kick():
    n = int(0.14 * RATE)
    out, phase = [], 0.0
    for i in range(n):
        t = i / RATE
        phase += (55 + 110 * math.exp(-t * 35)) / RATE
        out.append(0.5 * math.sin(2 * math.pi * phase) * math.exp(-t * 22))
    return out


def noise(seconds, decay, level, rng, bright):
    out, previous = [], 0.0
    for i in range(int(seconds * RATE)):
        value = rng.uniform(-1, 1)
        sample = value - previous if bright else value
        previous = value
        out.append(level * sample * math.exp(-(i / RATE) * decay))
    return out


def render():
    rng = random.Random(38)
    buffer = [0.0] * (TOTAL * 2)
    step = int(round(EIGHTH * RATE))

    position = 0
    for note, length in MELODY:
        seconds = length * EIGHTH
        if note is not None:
            tone = lead_note(note, seconds * 0.95)
            add(buffer, position, tone, 0.5)
            add(buffer, position + 3 * step, [s * 0.3 for s in tone], 0.85)  # 3/8 echo
        position += int(round(seconds * RATE))

    for bar, (root, arpeggio) in enumerate(CHORDS):
        bar_start = bar * 8 * step
        for eighth in range(8):
            start = bar_start + eighth * step
            add(buffer, start, bass(root + (12 if eighth % 2 else 0), EIGHTH * 0.9), 0.5)
            add(buffer, start, pluck(arpeggio[eighth % 4] + 12, EIGHTH * 1.8), 0.2 if eighth % 2 else 0.8)
            if eighth in (0, 4):
                add(buffer, start, kick(), 0.5)
            if eighth in (2, 6):
                add(buffer, start, noise(0.12, 28, 0.22, rng, bright=False), 0.5)
            add(buffer, start + step // 2, noise(0.03, 120, 0.08, rng, bright=True), 0.65)
        if bar % 4 == 3:  # crash-like accent leading into the next phrase
            add(buffer, bar_start + 7 * step, noise(0.4, 6, 0.1, rng, bright=True), 0.5)

    peak = max(abs(v) for v in buffer)
    scale = 0.85 / peak
    OUTPUT.parent.mkdir(parents=True, exist_ok=True)
    with wave.open(str(OUTPUT), "wb") as out:
        out.setnchannels(2)
        out.setsampwidth(2)
        out.setframerate(RATE)
        out.writeframes(b"".join(struct.pack("<h", int(v * scale * 32767)) for v in buffer))
    print(f"Wrote {OUTPUT} ({TOTAL / RATE:.1f} s)")


if __name__ == "__main__":
    render()
