# The victory sounds after a battle, taken from the "Horror Sound Effects Library" by Little Robot Sound
# Factory (CC-BY 3.0: the game must credit them, see src/main/resources/CREDITS.txt):
#   https://opengameart.org/content/horror-sound-effects-library   (download "Horror Sound Library.zip")
#   sfx/win.wav        Jingle_Achievement_00: one dark, heavy orchestral swell (3 s), after an ordinary monster
#   sfx/win_boss.wav   Jingle_Win_00: four heavy beats and a long tail (7 s), after a floor's boss
# The library's WAVs are 48 kHz, 24-bit stereo. These are turned into what the game mixes (44.1 kHz,
# 16-bit stereo: see audio/Audio.java) and set to the same loudness as the other sounds (the same measure
# as make_audio.py's level()).
# Usage: python tools/audio/make_victory_sfx.py "path/to/Horror Sound Library.zip"   (from the project folder)
import io
import sys
import wave
import zipfile

import numpy as np

OUT = 'src/main/resources/audio/sfx/'
RATE = 44100
PICKS = [('win', 'Jingle_Achievement_00.wav', -19), ('win_boss', 'Jingle_Win_00.wav', -19)]


def read(data):
    # A 16- or 24-bit WAV, as floats from -1 to 1, one column per channel
    w = wave.open(io.BytesIO(data))
    rate, ch, width, n = w.getframerate(), w.getnchannels(), w.getsampwidth(), w.getnframes()
    raw = np.frombuffer(w.readframes(n), dtype=np.uint8)
    if width == 3:
        b = raw.reshape(-1, 3).astype(np.int32)
        v = b[:, 0] | (b[:, 1] << 8) | (b[:, 2] << 16)
        v = np.where(v >= 1 << 23, v - (1 << 24), v) / float(1 << 23)
    else:
        v = np.frombuffer(raw.tobytes(), dtype=np.int16) / 32768.0
    return v.reshape(-1, ch), rate


def resample(x, rate):
    # To RATE, by drawing straight lines between the samples (fine for going from 48 to 44.1 kHz)
    if rate == RATE:
        return x
    old = np.arange(len(x)) / rate
    new = np.arange(int(len(x) * RATE / rate)) / RATE
    return np.stack([np.interp(new, old, x[:, c]) for c in range(x.shape[1])], axis=1)


def loudness(x):
    # How loud the sound is where it's sounding: the RMS of its louder half (50 ms slices), in dB
    mono = x.mean(axis=1)
    n = RATE // 20
    slices = sorted(np.mean(mono[i:i + n] ** 2) for i in range(0, len(mono) - n + 1, n))
    slices = slices[len(slices) // 2:]
    return 10 * np.log10(np.mean(slices) + 1e-12)


def write(name, x, target):
    gain = 10 ** ((target - loudness(x)) / 20)
    peak = np.max(np.abs(x)) * gain
    if peak > 10 ** (-1 / 20):                       # Never past -1 dB
        gain *= 10 ** (-1 / 20) / peak
    x = x * gain
    end = len(x)                                     # Trim the silence at the end
    while end > RATE and np.max(np.abs(x[end - 1000:end])) < 0.001:
        end -= 1000
    x = x[:end]
    x[-1000:] *= np.linspace(1, 0, 1000)[:, None]
    data = (np.clip(x, -1, 1) * 32767).astype('<i2')
    with wave.open(OUT + name + '.wav', 'wb') as w:
        w.setnchannels(x.shape[1])
        w.setsampwidth(2)
        w.setframerate(RATE)
        w.writeframes(data.tobytes())
    print(f'{name}.wav: {len(x) / RATE:.1f} s, {x.shape[1]} channels, peak {np.max(np.abs(x)):.2f}')


def main(zip_path):
    z = zipfile.ZipFile(zip_path)
    for name, file, target in PICKS:
        x, rate = read(z.read('Horror Sound Library/Wav/' + file))
        write(name, resample(x, rate), target)


if __name__ == '__main__':
    if len(sys.argv) < 2:
        sys.exit('Usage: python tools/audio/make_victory_sfx.py "path/to/Horror Sound Library.zip"')
    main(sys.argv[1])
