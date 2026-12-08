# Makes the game's music and sounds (src/main/resources/audio/) from the soundtrack folder on Google Drive
# (Env music, background effects, Monstersound effects, Player sounds, Typing battle sounds). Download the
# folder, then run, from the project folder:
#     python tools/audio/make_audio.py <the downloaded folder>
# Needs ffmpeg (on the PATH) and numpy.
#
# Java can only play WAV files by itself (not MP3), so everything becomes 16-bit WAV:
#   music/      the soundtrack, each cut to a loop that joins up without a seam. 22 kHz stereo: the tracks
#               have nothing above 11 kHz (it measures 50 to 96 dB below the rest), so 22 kHz sounds the
#               same as 44.1 kHz at half the size.
#   ambience/   quiet loops under the music (a clock in the classrooms, the labs' hum, the night outside).
#               22 kHz, mono except the night outside.
#   sfx/        short sounds, trimmed to the part that's needed, mono. 44.1 kHz for the crisp ones (keys,
#               clacks, doors, hits); 22 kHz for the rest (voices, rumbles), which have nothing up there.
# Every sound is set to a level here (see LEVEL below), so the game plays them all at the same volume.
import os
import subprocess
import sys
import wave

import numpy as np

OUT = 'src/main/resources/audio/'
MUSIC_RATE = 22050
SFX_RATE = 44100


# ---------------------------------------------------------------- reading and writing

def find(folder, key):
    """The file in the folder (or its subfolders) whose name contains key"""
    for root, _, files in os.walk(folder):
        for f in sorted(files):
            if key.lower() in f.lower():
                return os.path.join(root, f)
    sys.exit('Not found in ' + folder + ': ' + key)


def load(path, rate, channels):
    """The sound as floats (-1..1), shape (samples, channels)"""
    raw = subprocess.run(['ffmpeg', '-v', 'error', '-i', path, '-ac', str(channels), '-ar', str(rate),
                          '-f', 'f32le', '-'], capture_output=True, check=True).stdout
    return np.frombuffer(raw, dtype=np.float32).reshape(-1, channels).astype(np.float64)


def write(name, x, rate):
    os.makedirs(os.path.dirname(OUT + name), exist_ok=True)
    pcm = np.clip(np.round(x * 32767), -32768, 32767).astype('<i2')
    with wave.open(OUT + name, 'wb') as w:
        w.setnchannels(x.shape[1])
        w.setsampwidth(2)
        w.setframerate(rate)
        w.writeframes(pcm.tobytes())
    print(f'{name:34s} {len(x) / rate:6.2f} s  {os.path.getsize(OUT + name) / 1e6:5.2f} MB')


# ---------------------------------------------------------------- level

def loudness(x, rate):
    """How loud the sound is where it's sounding: the RMS of its louder half (50 ms slices), in dB"""
    mono = x.mean(axis=1)
    n = max(1, rate // 20)
    slices = [np.mean(mono[i:i + n] ** 2) for i in range(0, len(mono) - n + 1, n)] or [np.mean(mono ** 2)]
    slices = sorted(slices)[len(slices) // 2:]
    return 10 * np.log10(np.mean(slices) + 1e-12)


def level(x, rate, target):
    """Turned up or down to the target loudness, but never so far that a peak goes over -1 dB"""
    gain = 10 ** ((target - loudness(x, rate)) / 20)
    peak = np.max(np.abs(x)) * gain
    if peak > 10 ** (-1 / 20):
        gain *= 10 ** (-1 / 20) / peak
    return x * gain


# ---------------------------------------------------------------- cutting

def fade(x, rate, fade_in, fade_out):
    x = x.copy()
    i, o = int(fade_in * rate), int(fade_out * rate)
    if i > 0:
        x[:i] *= np.linspace(0, 1, i)[:, None]
    if o > 0:
        x[-o:] *= np.linspace(1, 0, o)[:, None] ** 2
    return x


def cut(x, rate, start, length, fade_out=0.05):
    """A piece of the sound: from start, length seconds, faded out at the end (and a 5 ms fade in)"""
    a = int(start * rate)
    piece = x[a:a + int(length * rate)]
    return fade(piece, rate, 0.005, min(fade_out, len(piece) / rate / 2))


def loop(x, rate, start, length, xfade):
    """A loop: the music from start, about length seconds long. The length is nudged (up to 0.15 s)
    to where the music just after the loop's end lines up best with its start, and that music is
    faded into the start, so when the loop goes round it carries on without a seam."""
    s, n, search = int(start * rate), int(xfade * rate), int(0.15 * rate)
    nominal = int(length * rate)
    head = x[s:s + n].mean(axis=1)
    region = x[s + nominal - search:s + nominal + search + n].mean(axis=1)
    # Cross-correlation of the head with every place in the region (by FFT), normalised by energy
    size = 1 << int(np.ceil(np.log2(len(region) + n)))
    corr = np.fft.irfft(np.fft.rfft(region, size) * np.conj(np.fft.rfft(head, size)), size)[:2 * search + 1]
    energy = np.sqrt(np.convolve(region ** 2, np.ones(n), 'valid')[:2 * search + 1] * np.sum(head ** 2)) + 1e-12
    score = corr / energy
    best = int(np.argmax(score))
    length_samples = nominal - search + best
    body = x[s:s + length_samples].copy()
    tail = x[s + length_samples:s + length_samples + n]
    t = np.linspace(0, 1, n)[:, None]
    if score[best] > 0.5:                # Alike: a straight crossfade
        body[:n] = body[:n] * t + tail * (1 - t)
    else:                                # Different: equal power, so it doesn't dip in the middle
        body[:n] = body[:n] * np.sin(t * np.pi / 2) + tail * np.cos(t * np.pi / 2)
    print(f'  loop from {start} s: {length_samples / rate:.3f} s (asked {length}), match {score[best]:.2f}')
    return body


def hits(x, rate, count, length, skip=0.0):
    """The count clearest single hits in the sound (footsteps, key clacks), each length seconds,
    starting just before it"""
    mono = np.abs(x.mean(axis=1))
    hop = rate // 200                                   # 5 ms
    env = np.array([mono[i:i + hop].max() for i in range(0, len(mono) - hop, hop)])
    gap = int(length * rate / hop)
    found = []
    for k in np.argsort(-env):
        if k * hop < skip * rate or k * hop + length * rate > len(x):
            continue
        if all(abs(k - f) > gap for f in found):
            found.append(k)
        if len(found) == count:
            break
    return [cut(x, rate, max(0, k * hop / rate - 0.01), length, length * 0.6) for k in sorted(found)]


# ---------------------------------------------------------------- what's made

# Music: name, the track (part of its file name), where the loop starts, its length, the crossfade, level.
# The lengths are whole bars where the track has a beat: Creeping Dread repeats every 7.76 s, Sanctuary in
# the Shadows every 23.28 s, Nightmare Descent swells every 11.66 s, Suspenseful Solitude pulses every 3.08 s.
MUSIC = [
    ('menu',      'Track5_',  0.0, 3 * 23.28, 2.0, -20),   # The main menu (and the dawn and the ending)
    ('eerie',     'Track1_',  5.0, 50.0,      4.0, -22),   # Waking up; Floor 4
    ('solitude',  'Track6',   0.0, 16 * 3.08, 2.0, -21),   # Floor 3, the library
    ('purgatory', 'Track3_',  2.0, 50.0,      4.0, -21),   # Floors 2 and 1
    ('dread',     'Track4_',  0.0, 6 * 7.76,  1.5, -20),   # The word battles and the typing race
    ('descent',   'Track2_',  0.0, 4 * 11.66, 2.0, -19),   # The floor bosses and Subject Zero
    ('outside',   'Track6',  60.0, 15 * 3.08, 2.0, -20),   # The quadrangle (Suspenseful Solitude's second half)
]

# Ambience loops: name, file, start, length, crossfade, level, channels
AMBIENCE = [
    ('clock',     'cinematic-horror-clock', 0.0, 16.0, 0.5,  -32, 1),   # Floor 4's classrooms
    ('wakeup',    'dramatic-clock-ticking', 0.5, 8.0,  0.3,  -30, 1),   # Kai wakes at his desk
    ('hum',       'industrial-hum',         0.5, 7.0,  1.0,  -33, 1),   # The labs
    ('circuits',  'circuits-hum',           0.3, 3.5,  0.5,  -32, 1),   # The Containment Lab
    ('night',     'night-soundscape',       0.5, 6.0,  1.0,  -31, 2),   # Outside
    ('haze',      'ghost-breath',           0.0, 22.0, 2.0,  -30, 1),   # The haze on Floor 3's stairs
    ('heartbeat', 'heartbeat-slow',         0.2, 5.0,  0.15, -21, 1),   # Low on health (four beats)
]

# Sounds: name, file, start, length, level. (One-off hits, voices, doors...)
SFX = [
    # Doors and places
    ('door',          'creepy-creaking-door',        0.0, 2.0, -22),
    ('door_big',      'large-door-horror-creaking',  0.0, 2.0, -21),
    ('door_locked',   'creaking-old-iron-door',      0.0, 2.0, -22),
    # The story
    ('clue',          'eerie-resonant-tone',         0.0, 3.1, -21),
    ('jump_scare',    'jump-scare',                  0.0, 4.5, -13),
    ('growl_deep',    'deep-guttural-growl',         0.0, 5.0, -16),
    ('thump',         'huge-thump',                  0.0, 5.5, -16),
    ('slowdown',      'slowdown-fx',                 0.0, 3.0, -19),
    ('wind',          'creepy-wind-gust',            0.0, 9.0, -25),
    # Monsters' voices (see Sound.voice)
    ('voice_slime',   'wet-and-slimy',               0.0, 3.2, -19),
    ('voice_beast',   'beast-sniffing-and-growling', 0.5, 4.0, -18),
    ('voice_sniff',   'sniffing-out-prey',          24.0, 4.0, -19),
    ('voice_ghost',   'f2_fans-ghost',               0.0, 3.0, -21),
    ('voice_wail',    'u_xg7ssi08yr-ghost',          1.0, 4.0, -20),
    ('voice_choir',   'haunting-ghost-choir',        0.0, 5.0, -20),
    ('voice_wooo',    'cartoon-ghost-wooo',          0.0, 3.0, -21),
    ('voice_rasp',    'distorted-breathing',         0.0, 3.0, -21),
    ('voice_sickly',  'sickly-breathing',            1.5, 3.0, -20),
    ('voice_demon',   'alex_jauk-demonic-breathing', 0.5, 4.0, -20),
    ('voice_crack',   'cracking-sound',              0.0, 4.0, -19),
    ('voice_bone',    'bone-crack',                  0.0, 1.1, -18),
    ('voice_roar',    'small-monster-roar',          0.0, 3.5, -18),
    ('voice_stinger', 'breath-stinger',              0.0, 5.0, -19),
    # Fighting
    ('punch',         'hard-punch',                  0.0, 1.2, -16),
    ('impact',        'hard-heavy-impact',           0.0, 2.5, -17),
    ('impact_big',    'heavy-impact-loud',           0.0, 3.0, -15),
    ('whoosh',        'near-miss',                   0.0, 1.0, -22),
    ('grunt',         'grunt-1',                     0.4, 0.9, -20),
    ('tick',          'slow-cinematic-clock',        0.0, 0.5, -22),
    ('key',           'keyboard5',                   0.0, 0.25, -25),
    ('wrong',         'incorrect-answer',            0.0, 1.2, -22),
    ('buzz',          'low-ui-error-buzz',           0.0, 0.45, -23),
    ('times_up',      'error-notification',          0.2, 1.4, -21),
    ('no_focus',      'rikk_nextsoft-error',         0.0, 1.0, -23),
    # Distant noises, now and then, in the halls (see Sound.update)
    ('far_knocks',    'knocks-and-bangs',            1.5, 2.6, -28),
    ('far_knocks2',   'knocks-and-bangs',           10.75, 2.6, -28),
    ('far_moans',     'clicking-and-moans',         22.5, 5.5, -29),
    ('far_door',      'noisy-basement-door',         0.0, 5.0, -29),
]



def high_end(x, rate):
    """How much of the sound is above 11 kHz, in dB below the whole"""
    mono = x.mean(axis=1)
    power = np.abs(np.fft.rfft(mono)) ** 2
    above = power[np.fft.rfftfreq(len(mono), 1 / rate) >= 11000].sum()
    return 10 * np.log10(above / power.sum() + 1e-12)


def main(folder):
    for name, key, start, length, xfade, target in MUSIC:
        x = load(find(folder, key), MUSIC_RATE, 2)
        write('music/' + name + '.wav', level(loop(x, MUSIC_RATE, start, length, xfade), MUSIC_RATE, target), MUSIC_RATE)
    for name, key, start, length, xfade, target, channels in AMBIENCE:
        x = load(find(folder, key), MUSIC_RATE, channels)
        write('ambience/' + name + '.wav', level(loop(x, MUSIC_RATE, start, length, xfade), MUSIC_RATE, target), MUSIC_RATE)
    for name, key, start, length, target in SFX:
        rate = SFX_RATE
        piece = cut(load(find(folder, key), rate, 1), rate, start, length, min(0.4, length / 3))
        if high_end(piece, rate) < -45:   # Nothing up there to keep: half the size
            rate = MUSIC_RATE
            piece = cut(load(find(folder, key), rate, 1), rate, start, length, min(0.4, length / 3))
        write('sfx/' + name + '.wav', level(piece, rate, target), rate)
    # Footsteps: single steps picked out of three recordings, four of each (one is picked at random per step)
    for name, key, target in [('step_hall', 'footsteps-in-small-hall', -27), ('step_room', 'footsteps-in-empty-room', -27),
                              ('step_out', 'foot-steps-77348', -28)]:
        x = load(find(folder, key), SFX_RATE, 1)
        for i, step in enumerate(hits(x, SFX_RATE, 4, 0.28, skip=0.3)):
            write(f'sfx/{name}{i + 1}.wav', level(step, SFX_RATE, target), SFX_RATE)
    # Typewriter clacks for the dialogue box (and the menus)
    x = load(find(folder, 'typewriter'), SFX_RATE, 1)
    for i, clack in enumerate(hits(x, SFX_RATE, 4, 0.12, skip=1.0)):
        write(f'sfx/type{i + 1}.wav', level(clack, SFX_RATE, -26), SFX_RATE)


if __name__ == '__main__':
    if len(sys.argv) != 2:
        sys.exit('Usage: python tools/audio/make_audio.py <the soundtrack folder>')
    main(sys.argv[1])
