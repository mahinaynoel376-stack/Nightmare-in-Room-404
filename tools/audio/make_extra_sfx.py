# Two sound effects made from scratch (they aren't in the soundtrack folder that make_audio.py cuts
# the others from). Each is built from simple waves and noise, then set to the same loudness as the
# other sounds (the same measure as make_audio.py's level()).
#   (The victory sounds come from a horror sound library instead: see make_victory_sfx.py)
#   sfx/crumble.wav   the Brute (the stone golem) crumbling: a deep rumble, heavy thuds, rocks clattering down
#   sfx/glass.wav     Test Subject X's pod bursting: a sharp crack, then glass shards tinkling to the floor
# All mono, 16-bit, 44.1 kHz, in src/main/resources/audio/sfx.
# Usage: python tools/audio/make_extra_sfx.py   (from the project folder; needs numpy)
import wave

import numpy as np

RATE = 44100
OUT = 'src/main/resources/audio/sfx/'
rng = np.random.default_rng(404)


def silence(seconds):
    return np.zeros(int(seconds * RATE))


def times(seconds):
    return np.arange(int(seconds * RATE)) / RATE


def lowpass(x, cutoff):
    # A simple one-pole low-pass filter: keeps what's below `cutoff` Hz, softens what's above
    a = np.exp(-2 * np.pi * cutoff / RATE)
    out = np.empty_like(x)
    acc = 0.0
    for i in range(len(x)):
        acc = (1 - a) * x[i] + a * acc
        out[i] = acc
    return out


def highpass(x, cutoff):
    return x - lowpass(x, cutoff)


def add(into, sound, at):
    # Mixes `sound` into `into`, starting `at` seconds in (cut off at the end)
    start = int(at * RATE)
    end = min(len(into), start + len(sound))
    into[start:end] += sound[:end - start]


def bell(freq, seconds, decay):
    # A bell-like note: a few partials (not quite in tune with each other, like a real bell), dying away
    t = times(seconds)
    tone = (np.sin(2 * np.pi * freq * t) + 0.5 * np.sin(2 * np.pi * freq * 2.0 * t)
            + 0.25 * np.sin(2 * np.pi * freq * 2.76 * t) + 0.12 * np.sin(2 * np.pi * freq * 5.4 * t))
    attack = np.minimum(1, t / 0.004)
    release = np.minimum(1, (seconds - t) / 0.3)      # (Faded to nothing at its end, so it doesn't click)
    return tone * attack * release * np.exp(-t / decay)


def loudness(x):
    # How loud the sound is where it's sounding: the RMS of its louder half (50 ms slices), in dB
    n = RATE // 20
    slices = sorted(np.mean(x[i:i + n] ** 2) for i in range(0, len(x) - n + 1, n))
    slices = slices[len(slices) // 2:]
    return 10 * np.log10(np.mean(slices) + 1e-12)


def write(name, x, target):
    # Set to the target loudness (never letting a peak past -1 dB), faded at the very end, and saved
    gain = 10 ** ((target - loudness(x)) / 20)
    peak = np.max(np.abs(x)) * gain
    if peak > 10 ** (-1 / 20):
        gain *= 10 ** (-1 / 20) / peak
    x = x * gain
    x[-2000:] *= np.linspace(1, 0, 2000)
    data = (np.clip(x, -1, 1) * 32767).astype(np.int16)
    with wave.open(OUT + name + '.wav', 'wb') as w:
        w.setnchannels(1)
        w.setsampwidth(2)
        w.setframerate(RATE)
        w.writeframes(data.tobytes())
    print(f'{name}.wav: {len(x) / RATE:.1f} s, peak {np.max(np.abs(x)):.2f}')


# ---------------------------------------------------------------- crumble: the stone golem falling apart

crumble = silence(2.6)
t = times(2.6)
rumble = lowpass(np.cumsum(rng.normal(0, 1, len(t))) * 0.02, 120)   # Brown noise, kept low: the ground shaking
rumble -= lowpass(rumble, 15)                                       # (No slow drift)
crumble += rumble / (np.max(np.abs(rumble)) + 1e-9) * np.exp(-t / 0.9) * 0.9
for at, freq in ((0.0, 62), (0.18, 48), (0.55, 55), (1.1, 44)):    # Heavy thuds: big pieces landing
    tt = times(0.5)
    add(crumble, np.sin(2 * np.pi * freq * tt * (1 - 0.3 * tt)) * np.exp(-tt / 0.12) * 1.0, at)
for _ in range(140):                                                 # Rocks clattering down, fewer and fewer
    at = rng.exponential(0.45)
    if at > 2.3:
        continue
    tt = times(0.06)
    freq = rng.uniform(350, 1800)
    clack = np.sin(2 * np.pi * freq * tt) * rng.normal(0, 1, len(tt)) * np.exp(-tt / rng.uniform(0.006, 0.02))
    add(crumble, clack * rng.uniform(0.15, 0.55) * np.exp(-at / 1.2), at)
write('crumble', crumble, -20)

# ---------------------------------------------------------------- glass: the pod bursting

glass = silence(1.8)
tt = times(0.09)
crack = highpass(rng.normal(0, 1, len(tt)), 2500) * np.exp(-tt / 0.018)    # The crack: a sharp, bright burst
add(glass, crack * 1.4, 0.0)
tt = times(0.25)
add(glass, lowpass(rng.normal(0, 1, len(tt)), 900) * np.exp(-tt / 0.05) * 0.8, 0.0)   # ...with some body
for _ in range(90):                                                   # Shards: little high pings, falling
    at = 0.03 + rng.exponential(0.32)
    if at > 1.6:
        continue
    tt = times(0.25)
    freq = rng.uniform(2600, 7500)
    ping = (np.sin(2 * np.pi * freq * tt) + 0.4 * np.sin(2 * np.pi * freq * 1.6 * tt)) * np.exp(-tt / rng.uniform(0.02, 0.09))
    add(glass, ping * rng.uniform(0.1, 0.45) * np.exp(-at / 0.9), at)
tt = times(0.7)
add(glass, highpass(rng.normal(0, 1, len(tt)), 4000) * np.exp(-tt / 0.25) * 0.12, 0.05)   # A hiss of fine glass
write('glass', glass, -22)
