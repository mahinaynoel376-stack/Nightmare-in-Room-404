package nightmare404.audio;

import java.awt.GraphicsEnvironment;
import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.SourceDataLine;
import javax.sound.sampled.UnsupportedAudioFileException;

import nightmare404.main.Settings;

// The sound engine under Music and Sound: a small mixer. Every sound playing (a Voice: the music, the
// ambience, footsteps, a punch...) is added together here, a block at a time, and the sum goes out
// through ONE line to the sound card. Doing the mixing ourselves, instead of giving each sound a Clip of
// its own, means:
//   - fades are smooth on every computer: each sample gets the right loudness as it's mixed (a Clip's
//     loudness only changes for what it hasn't handed to the sound card yet, which can be a second away)
//   - only one line is ever opened, which every sound card allows (some allow no more)
//
// Two threads of its own, so the game never waits on sound:
//   "audio"         mixes and plays, block after block. The game's requests (later) are run here,
//                   between blocks, so only this thread ever touches the voices.
//   "audio-loader"  reads the WAV files (src/main/resources/audio, made by tools/audio/make_audio.py),
//                   so a big music file never holds up the mixing. Each file is read once and kept.
//
// With no screen (the checks) there's no sound at all; and with no sound card the game carries on
// silently: sound is never worth crashing over.
final class Audio {
    // On unless there's no screen (the checks), or the game was run with -Dnightmare.mute=true
    static volatile boolean on = !GraphicsEnvironment.isHeadless() && !Boolean.getBoolean("nightmare.mute");

    static final int RATE = 44100;             // The mix: 44.1 kHz, stereo, 16-bit
    static final int BLOCK = 1024;             // Frames mixed at a time (23 ms)
    private static final int BUFFER_BLOCKS = 5;   // The sound card holds 5 blocks (116 ms): what a sound waits

    private static final ConcurrentLinkedQueue<Runnable> jobs = new ConcurrentLinkedQueue<>();
    private static final List<Runnable> everyBlock = new CopyOnWriteArrayList<>();
    private static final Map<String, Pcm> loaded = new ConcurrentHashMap<>();
    private static final Set<String> failed = ConcurrentHashMap.newKeySet();
    private static final ExecutorService LOADER = Executors.newSingleThreadExecutor(job -> daemon(job, "audio-loader"));
    private static final List<Voice> voices = new ArrayList<>();   // (The audio thread only)
    private static Thread mixer;
    private static boolean complained;

    private Audio() { }

    // A sound file, read into memory: 16-bit samples, at its own rate (22.05 or 44.1 kHz), mono or stereo
    static final class Pcm {
        final String name;
        final short[] data;
        final int channels, frames;
        final double rate;

        Pcm(String name, short[] data, int channels, double rate) {
            this.name = name;
            this.data = data;
            this.channels = channels;
            this.rate = rate;
            this.frames = data.length / channels;
        }
    }

    // A sound playing. Its loudness is its level (0-1: where its fade in or out has got to) times its
    // volume (set by whoever started it: the Options' setting, turned down while paused...).
    static final class Voice {
        final Pcm pcm;
        final boolean loop;
        double pos;                            // Where it's got to, in the file's frames
        private final double step;             // How far through the file each mixed frame moves
        private double level, levelTarget, levelStep;
        private double volume, volumeTarget;
        private boolean done;

        Voice(Pcm pcm, double volume, boolean loop, double from) {
            this.pcm = pcm;
            this.loop = loop;
            this.pos = Math.max(0, Math.min(from, pcm.frames - 1));
            this.step = pcm.rate / RATE;
            this.volume = this.volumeTarget = volume;
            this.level = this.levelTarget = 1;
        }

        // Fades from silent up to full over this many seconds
        void fadeIn(double seconds) {
            level = 0;
            fadeTo(1, seconds);
        }

        // Fades back up to full from wherever it's got to (it was fading out)
        void fadeBack(double seconds) {
            fadeTo(1, seconds);
        }

        // Fades out over this many seconds, then stops
        void fadeOut(double seconds) {
            fadeTo(0, seconds);
        }

        private void fadeTo(double target, double seconds) {
            levelTarget = target;
            levelStep = Math.abs(target - level) / Math.max(1, seconds * RATE);
        }

        boolean fadingOut() {
            return levelTarget == 0;
        }

        void volume(double v) {
            volumeTarget = v;
        }

        void stop() {
            done = true;
        }

        boolean playing() {
            return !done && !fadingOut();
        }

        // Adds this voice's next frames into the mix (stereo: left, right, left, right...)
        private void mixInto(float[] mix, int frames) {
            short[] d = pcm.data;
            int n = pcm.frames;
            double v0 = volume, v1 = volume + (volumeTarget - volume) * 0.25;   // Volume changes glide
            volume = v1;
            for (int i = 0; i < frames; i++) {
                if (level != levelTarget) {
                    level = level < levelTarget ? Math.min(levelTarget, level + levelStep) : Math.max(levelTarget, level - levelStep);
                }
                double gain = level * (v0 + (v1 - v0) * i / frames);
                int k = (int) pos;
                double frac = pos - k;
                int k2 = k + 1 < n ? k + 1 : loop ? 0 : k;   // (Looping: the end runs straight into the start)
                double left, right;
                if (pcm.channels == 1) {
                    left = right = d[k] + (d[k2] - d[k]) * frac;
                } else {
                    left = d[2 * k] + (d[2 * k2] - d[2 * k]) * frac;
                    right = d[2 * k + 1] + (d[2 * k2 + 1] - d[2 * k + 1]) * frac;
                }
                mix[2 * i] += (float) (left * gain);
                mix[2 * i + 1] += (float) (right * gain);
                pos += step;
                if (pos >= n) {
                    if (!loop) {
                        done = true;
                        return;
                    }
                    pos -= n;
                }
            }
            if (levelTarget == 0 && level == 0) done = true;   // Faded right out
        }
    }

    // Runs the job on the audio thread, between two blocks. (Does nothing while sound is off.)
    static void later(Runnable job) {
        if (!on) return;
        startMixer();
        jobs.add(job);
    }

    // Runs the job on the audio thread before every block (Channel follows the volume this way)
    static void every(Runnable job) {
        everyBlock.add(job);
    }

    // (Audio thread) The sound audio/<name>.wav, given to then once it's read: straight away if it's been
    // read before, a moment later if not. If it can't be read, then is never called.
    static void whenLoaded(String name, Consumer<Pcm> then) {
        Pcm pcm = loaded.get(name);
        if (pcm != null) {
            then.accept(pcm);
            return;
        }
        if (failed.contains(name)) return;
        LOADER.execute(() -> {
            Pcm read = loaded.computeIfAbsent(name, Audio::read);
            if (read == null) {
                failed.add(name);
                return;
            }
            jobs.add(() -> then.accept(read));
        });
    }

    // (Audio thread) Starts the sound playing
    static Voice start(Pcm pcm, double volume, boolean loop, double from) {
        Voice v = new Voice(pcm, volume, loop, from);
        voices.add(v);
        return v;
    }

    // (Audio thread) The voices playing this sound now (not fading out)
    static List<Voice> playing(Pcm pcm) {
        List<Voice> list = new ArrayList<>();
        for (Voice v : voices) if (v.pcm == pcm && v.playing()) list.add(v);
        return list;
    }

    // (Audio thread) A voice of this sound that's fading out, or null
    static Voice fadingOut(Pcm pcm) {
        for (Voice v : voices) if (v.pcm == pcm && !v.done && v.fadingOut()) return v;
        return null;
    }

    // The Options' Music and Sounds settings (0-100%) as volumes. Squared, because the ear hears loudness
    // on a curve: 50% sounds about half as loud this way (-12 dB), where a straight 0.5 would barely
    // sound quieter.
    static double music() {
        return curve(Settings.musicVolume);
    }

    static double sounds() {
        return curve(Settings.soundVolume);
    }

    private static double curve(int percent) {
        double v = Math.max(0, Math.min(100, percent)) / 100.0;
        return v * v;
    }

    // ---------------------------------------------------------------- the mixer

    private static synchronized void startMixer() {
        if (mixer != null) return;
        mixer = daemon(Audio::mix, "audio");
        mixer.setPriority(Thread.MAX_PRIORITY);   // (A late block is a crackle)
        mixer.start();
    }

    private static void mix() {
        SourceDataLine line;
        AudioFormat format = new AudioFormat(RATE, 16, 2, true, false);
        try {
            line = AudioSystem.getSourceDataLine(format);
            try {
                line.open(format, BLOCK * 4 * BUFFER_BLOCKS);
            } catch (IllegalArgumentException | LineUnavailableException e) {
                line.open(format);              // (The sound card's own buffer size, then)
            }
            line.start();
        } catch (IllegalArgumentException | LineUnavailableException | SecurityException e) {
            complain("No sound: " + e.getMessage());
            on = false;
            jobs.clear();
            return;
        }
        float[] mix = new float[BLOCK * 2];
        ByteBuffer out = ByteBuffer.allocate(BLOCK * 4).order(ByteOrder.LITTLE_ENDIAN);
        while (true) {
            for (Runnable job; (job = jobs.poll()) != null; ) safely(job);
            for (Runnable job : everyBlock) safely(job);
            java.util.Arrays.fill(mix, 0);
            for (Iterator<Voice> it = voices.iterator(); it.hasNext(); ) {
                Voice v = it.next();
                v.mixInto(mix, BLOCK);
                if (v.done) it.remove();
            }
            out.clear();
            for (float s : mix) out.putShort((short) Math.max(-32768, Math.min(32767, Math.round(s))));
            line.write(out.array(), 0, out.capacity());   // Waits for room: this is what paces the loop
        }
    }

    private static void safely(Runnable job) {
        try {
            job.run();
        } catch (RuntimeException e) {
            complain("Sound problem: " + e);
        }
    }

    // ---------------------------------------------------------------- reading the files

    // (Loader thread) audio/<name>.wav as 16-bit samples, or null if it can't be read
    private static Pcm read(String name) {
        InputStream file = Audio.class.getResourceAsStream("/audio/" + name + ".wav");
        if (file == null) {
            complain("Missing sound: audio/" + name + ".wav");
            return null;
        }
        try (AudioInputStream stream = AudioSystem.getAudioInputStream(new BufferedInputStream(file))) {
            AudioFormat f = stream.getFormat();
            AudioInputStream pcm = stream;
            if (f.getEncoding() != AudioFormat.Encoding.PCM_SIGNED || f.getSampleSizeInBits() != 16 || f.isBigEndian()) {
                pcm = AudioSystem.getAudioInputStream(   // Some other WAV: turned into 16-bit samples first
                        new AudioFormat(f.getSampleRate(), 16, f.getChannels(), true, false), stream);
            }
            byte[] bytes = pcm.readAllBytes();
            short[] data = new short[bytes.length / 2];
            ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN).asShortBuffer().get(data);
            return new Pcm(name, data, f.getChannels(), f.getSampleRate());
        } catch (UnsupportedAudioFileException | IOException | IllegalArgumentException e) {
            complain("Can't read audio/" + name + ".wav: " + e.getMessage());
            return null;
        }
    }

    private static Thread daemon(Runnable job, String name) {
        Thread t = new Thread(job, name);
        t.setDaemon(true);                     // (It doesn't keep the game open once the window's closed)
        return t;
    }

    private static synchronized void complain(String message) {
        if (complained) return;
        complained = true;
        System.err.println(message + " (the game carries on without it)");
    }
}
