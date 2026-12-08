package nightmare404.audio;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.sound.sampled.Clip;
import javax.swing.Timer;

// One loop playing at a time, like a radio station: the music is one channel, the ambience (the clock, the
// labs' hum, the night outside) another, the heartbeat a third (see Music). Asking for another loop fades
// the old one out as the new one fades in, over FADE_TICKS, so the music never cuts.
//
// A loop that's faded out remembers where it was (a stopped Clip keeps its place), and picks up from
// there if it's asked for again: back from a battle, the floor's music carries on where it left off.
//
// Each channel has a Swing Timer of its own that moves the fades on, 60 times a second, wherever the
// game is (the menu, the school or a battle).
public class Channel implements ActionListener {
    private static final int FADE_TICKS = 90;       // A loop fades in, or out, over 90 ticks (1.5 seconds)

    private String folder;                          // music/ or ambience/
    private boolean isMusic;                        // Follows the Options' Music volume (if not, Sounds)
    private String wanted;                          // The loop asked for (null: silence)
    private Clip playing;                           // The loop playing (or fading in)...
    private double level;                           // ...and how far it's faded in (0 to 1)
    private Clip fading;                            // The loop before it, fading out...
    private double fadingLevel;                     // ...and how loud it still is (1 down to 0)
    private double duck = 1;                        // Turned down (the pause menu or the journal is open)

    Channel(String folder, boolean isMusic) {
        this.folder = folder;
        this.isMusic = isMusic;
        if (Audio.on) {
            Timer timer = new Timer(16, this);
            timer.start();
        }
    }

    // Plays this loop (by name, e.g. "menu"), or null for silence. Asking again for what's already
    // playing does nothing, so it's fine to ask every frame.
    void play(String name) {
        if (name == null && wanted == null) return;
        if (name != null && name.equals(wanted)) return;
        wanted = name;
        Clip next = null;
        if (name != null) next = Audio.clip(folder + name);
        if (next != null && next == fading) {      // Still fading out from a moment ago: it comes back
            Clip old = playing;
            double oldLevel = level;
            playing = fading;
            level = fadingLevel;
            fading = old;                          // (And the one that was fading in fades out instead)
            fadingLevel = oldLevel;
            return;
        }
        if (fading != null) fading.stop();         // (Only one loop fades out at a time)
        fading = playing;
        fadingLevel = level;
        playing = next;
        level = 0;
        if (playing != null) {
            Audio.setVolume(playing, 0);
            playing.loop(Clip.LOOP_CONTINUOUSLY);  // Starts from wherever it was left
        }
    }

    void duck(double amount) {
        duck = amount;
    }

    // The timer: one step of the fades, and the volume follows the Options
    public void actionPerformed(ActionEvent e) {
        double volume = Audio.sounds();
        if (isMusic) volume = Audio.music();
        volume = volume * duck;
        double step = 1.0 / FADE_TICKS;
        if (playing != null) {
            level = Math.min(1, level + step);
            Audio.setVolume(playing, level * volume);
        }
        if (fading != null) {
            fadingLevel = fadingLevel - step;
            if (fadingLevel <= 0) {
                fading.stop();
                fading = null;
            } else {
                Audio.setVolume(fading, fadingLevel * volume);
            }
        }
    }
}
