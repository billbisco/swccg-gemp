"""Synthesise the campaign ending sound effects. No samples."""
import math
import os
import struct
import wave

ROOT = os.path.join(os.path.dirname(__file__), "..", "src", "gemp-swccg-async", "src", "main", "web", "audio", "sabacc", "campaign")
RATE = 22050


def write_wav(path, samples):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with wave.open(path, "w") as out:
        out.setnchannels(1)
        out.setsampwidth(2)
        out.setframerate(RATE)
        frames = b"".join(struct.pack("<h", max(-32767, min(32767, int(s * 32767)))) for s in samples)
        out.writeframes(frames)


def env(i, n, attack=0.02, release=0.2):
    t = i / RATE
    dur = n / RATE
    a = min(1.0, t / attack) if attack else 1.0
    r = min(1.0, (dur - t) / release) if release else 1.0
    return max(0.0, min(a, r))


def caught():
    n = int(RATE * 1.15)
    samples = []
    for i in range(n):
        t = i / RATE
        # Loud brass-like sting: stacked sines, fast attack.
        tone = (
            0.55 * math.sin(2 * math.pi * 196 * t)
            + 0.35 * math.sin(2 * math.pi * 247 * t)
            + 0.22 * math.sin(2 * math.pi * 392 * t)
        )
        noise = 0.08 * math.sin(2 * math.pi * 80 * t) * math.sin(2 * math.pi * 17 * t)
        samples.append((tone + noise) * env(i, n, 0.01, 0.35) * 0.95)
    return samples


def boom():
    n = int(RATE * 0.85)
    samples = []
    for i in range(n):
        t = i / RATE
        freq = 72 * math.exp(-2.4 * t)
        body = math.sin(2 * math.pi * freq * t)
        click = math.sin(2 * math.pi * 180 * t) * math.exp(-28 * t)
        samples.append((0.9 * body + 0.25 * click) * env(i, n, 0.004, 0.28))
    return samples


def lobot():
    n = int(RATE * 0.7)
    samples = []
    for i in range(n):
        t = i / RATE
        # Dry two-note comic blip, deliberately unlike the boom.
        freq = 620 if t < 0.18 else 410
        tone = 0.28 * math.sin(2 * math.pi * freq * t)
        samples.append(tone * env(i, n, 0.01, 0.18))
    return samples


def cheer():
    n = int(RATE * 1.4)
    samples = []
    for i in range(n):
        t = i / RATE
        noise = math.sin(2 * math.pi * (420 + 40 * math.sin(2 * math.pi * 3 * t)) * t)
        noise += 0.6 * math.sin(2 * math.pi * (510 + 30 * math.sin(2 * math.pi * 5 * t)) * t)
        noise += 0.35 * math.sin(2 * math.pi * 90 * t)
        swell = min(1.0, t / 0.18) * max(0.0, 1.0 - max(0.0, t - 0.9) / 0.5)
        samples.append(0.22 * noise * swell)
    return samples


def main():
    write_wav(os.path.join(ROOT, "caught.wav"), caught())
    write_wav(os.path.join(ROOT, "boom.wav"), boom())
    write_wav(os.path.join(ROOT, "lobot.wav"), lobot())
    write_wav(os.path.join(ROOT, "cheer.wav"), cheer())
    print(ROOT)


if __name__ == "__main__":
    main()
