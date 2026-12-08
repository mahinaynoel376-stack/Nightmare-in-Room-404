package nightmare404.audio;

import java.awt.GraphicsEnvironment;
import java.io.BufferedInputStream;
import java.io.InputStream;
import java.util.HashMap;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;

import nightmare404.main.Settings;

// Loads the game's sound files into Java's built-in Clips, and sets how loud they are. Music, the
// ambience and the sound effects all come from here (see Music, Channel and Sound).
//
// Each file (src/main/resources/audio/<name>.wav) is opened into a Clip the first time it's needed, and
// the Clip is kept in a HashMap to be played again. A Clip that's stopped remembers where it was, so a
// loop picks up where it left off when it's started again.
//
// With no screen (the checks) there's no sound at all; and with no sound card the game carries on
// silently: sound is never worth crashing over.
public class Audio {
    // On unless there's no screen (the checks), or the game was run with -Dnightmare.mute=true
    static boolean on = !GraphicsEnvironment.isHeadless() && !Boolean.getBoolean("nightmare.mute");

    private static HashMap<String, Clip> clips = new HashMap<String, Clip>();
    private static boolean complained;

    // The Clip for audio/<name>.wav, or null if there's no sound (or it can't be opened)
    static Clip clip(String name) {
        if (!on) return null;
        if (clips.containsKey(name)) return clips.get(name);   // (null if it couldn't be opened before)
        Clip clip = null;
        try {
            InputStream file = Audio.class.getResourceAsStream("/audio/" + name + ".wav");
            if (file == null) {
                complain("Missing sound: audio/" + name + ".wav");
            } else {
                AudioInputStream stream = AudioSystem.getAudioInputStream(new BufferedInputStream(file));
                clip = AudioSystem.getClip();
                clip.open(stream);
                stream.close();
            }
        } catch (Exception e) {             // No sound card, too many sounds open, a broken file...
            complain("No sound for audio/" + name + ".wav: " + e.getMessage());
            clip = null;
        }
        clips.put(name, clip);
        return clip;
    }

    // Sets how loud the Clip plays: 1 is as loud as the file, 0 is silent
    static void setVolume(Clip clip, double volume) {
        if (clip == null || !clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) return;
        FloatControl gain = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
        // The control is in decibels: 1 is 0 dB, 0.5 is -6 dB, and so on down to the quietest it goes
        float db = gain.getMinimum();
        if (volume > 0) db = (float) (20 * Math.log10(volume));
        if (db < gain.getMinimum()) db = gain.getMinimum();
        if (db > gain.getMaximum()) db = gain.getMaximum();
        gain.setValue(db);
    }

    // The Options' Music and Sounds settings (0-100%) as volumes. Squared, because the ear hears loudness
    // on a curve: 50% sounds about half as loud this way, where a straight 0.5 would barely sound quieter.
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

    // Says once (not for every sound) that there's no sound
    private static void complain(String message) {
        if (complained) return;
        complained = true;
        System.err.println(message + " (the game carries on without it)");
    }
}
