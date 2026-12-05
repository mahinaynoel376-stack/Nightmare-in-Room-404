# Audio script

`make_audio.py` made every music loop and sound in `src/main/resources/audio/`, from the soundtrack folder on Google Drive (its five folders: *Env music*, *background effects*, *Monstersound effects*, *Player sounds*, *Typing battle sounds*). It's kept so the sounds can be remade or changed. **The game never runs it.** It only plays the finished WAV files.

## What you need

- Python 3, and numpy: `pip install numpy`
- ffmpeg, on the PATH (it reads the MP3s)

## Running it

Download the Drive folder (as a zip, then extract it), and run from the **project folder**:

```
python tools/audio/make_audio.py "C:\Users\<you>\Downloads\soundtrack"
```

It finds each file by part of its name, in any of the folders, and **overwrites** `src/main/resources/audio/`. It prints each file it makes, its length and size, and for each loop how well its ends meet (`match`: near 1 means the loop's end and start were nearly the same music; ambient tracks join well with a lower number too, because they're crossfaded).

## What it does

Java can only play WAV files by itself, so everything becomes a 16-bit WAV:

| Folder | What | Format |
|---|---|---|
| `music/` | the six tracks, each cut to a loop (Suspenseful Solitude gives two: its first half for the library, its second for outside) | 22 kHz stereo |
| `ambience/` | quiet loops under the music: the classroom clock, the labs' hum, the Containment Lab's circuits, the haze's breathing, the night outside, a heartbeat | 22 kHz, mono (stereo for the night) |
| `sfx/` | short sounds, trimmed: doors, hits, footsteps, the monsters' voices, typewriter keys, errors | mono; 44.1 kHz for the crisp ones, 22 kHz for the rest |

- **22 kHz is enough for the music.** A 22 kHz file can hold sound up to 11 kHz, and these tracks have almost nothing above that (it measures 50 to 96 dB quieter than the rest), so they sound the same as at 44.1 kHz, at half the size. The script measures every sound effect the same way and keeps 44.1 kHz only for those with real sound up there (keys, clacks, doors, hits).
- **The loops join without a seam.** Each loop is cut a whole number of bars long where the track has a beat (Creeping Dread repeats every 7.76 s, Sanctuary in the Shadows every 23.28 s, Nightmare Descent swells every 11.66 s). The script nudges the length by up to 0.15 s to where the end matches the start best, then fades the music just past the end into the start: when the loop goes round, it carries on.
- **Every sound is set to its level here** (the last number in each line of `MUSIC`, `AMBIENCE` and `SFX`, in dB), so the game plays them all at the same volume. To make a sound louder or quieter, change its number and run the script again.
- **Footsteps and typewriter keys** are picked out of longer recordings: the four clearest single steps (or clacks) in each.

To use a different part of a track, or another file, change its line in `MUSIC`, `AMBIENCE` or `SFX`: the file (part of its name), where to start, how long, and how loud. Which sound plays when is decided in the game's code: `audio/Music.java` (the music and the loops) and wherever `Sound.play` is called.

## Sounds made from scratch

`make_extra_sfx.py` makes two sounds that aren't in the soundtrack folder, out of simple waves and noise
(no files needed, just numpy), at the same loudness as the rest:

| Sound | What | Played |
|---|---|---|
| `sfx/crumble.wav` | a deep rumble, heavy thuds, and rocks clattering down | the Brute crumbling when it's beaten; quieter, when the boulder wakes |
| `sfx/glass.wav` | a sharp crack, then glass shards tinkling down | Test Subject X's pod bursting |

```
python tools/audio/make_extra_sfx.py
```

## Victory stings (from a sound library)

`make_victory_sfx.py` takes two jingles from the **Horror Sound Effects Library** by Little Robot Sound Factory
(https://opengameart.org/content/horror-sound-effects-library, **CC-BY 3.0**: the game credits them in
`src/main/resources/CREDITS.txt`, which goes into the JAR). Download its zip, then:

```
python tools/audio/make_victory_sfx.py "C:\Users\<you>\Downloads\Horror Sound Library.zip"
```

| Sound | From | Played |
|---|---|---|
| `sfx/win.wav` | `Jingle_Achievement_00`: one dark, heavy orchestral swell (3 s) | after beating an ordinary monster (word battle and typing race) |
| `sfx/win_boss.wav` | `Jingle_Win_00`: four heavy beats and a long tail (6.5 s) | after beating a floor's boss (the Brute, the Whisperer, Test Subject X, the Principal) |
