package nightmare404.audio;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.DoubleSupplier;

// One loop playing at a time, like a radio station: the music is one channel, the ambience (the clock, the
// labs' hum, the night outside) another, the heartbeat a third (see Music). Asking for another loop fades
// the old one out as the new one fades in, over FADE seconds, so the music never cuts.
//
// A loop that's faded out remembers where it was, and picks up from there if it's asked for again: back
// from a battle, the floor's music carries on where it left off.
final class Channel {
    private static final double FADE = 1.5;   // Seconds for a loop to fade in, or out

    private final String folder;              // music/ or ambience/
    private final DoubleSupplier volume;      // The Options setting this channel follows (Music, or Sounds)
    private volatile String wanted;           // The loop asked for (null: silence). Set from any thread.
    private volatile double duck = 1;         // Turned down (the pause menu or the journal is open)

    // The rest is only touched on the audio thread
    private String playingName;
    private Audio.Voice playing;
    private final Map<String, Double> leftOff = new HashMap<>();   // Where each loop was when it faded out

    Channel(String folder, DoubleSupplier volume) {
        this.folder = folder;
        this.volume = volume;
        Audio.every(this::follow);
    }

    // Plays this loop (by name, e.g. "menu"), or null for silence. Asking again for what's already playing
    // does nothing, so it's fine to ask every frame.
    void play(String name) {
        if (Objects.equals(name, wanted)) return;
        wanted = name;
        Audio.later(this::change);
    }

    void duck(double amount) {
        duck = amount;
    }

    private double target() {
        return volume.getAsDouble() * duck;
    }

    // (Audio thread) Swaps the loop that's playing for the one wanted. The new one is read from its file
    // first if it hasn't been yet (the old one plays on meanwhile), then the two cross over.
    private void change() {
        String name = wanted;
        if (Objects.equals(name, playingName)) return;
        playingName = name;
        if (name == null) {
            fadeOut();
            return;
        }
        Audio.whenLoaded(folder + name, pcm -> {
            if (!Objects.equals(name, playingName) || playing != null && playing.pcm == pcm) return;
            fadeOut();
            Audio.Voice back = Audio.fadingOut(pcm);    // Still fading out from a moment ago: it comes back
            if (back != null) {
                playing = back;
                playing.fadeBack(FADE);
            } else {
                playing = Audio.start(pcm, target(), true, leftOff.getOrDefault(name, 0.0));
                playing.fadeIn(FADE);
            }
        });
    }

    private void fadeOut() {
        if (playing == null) return;
        leftOff.put(playing.pcm.name.substring(folder.length()), playing.pos);
        playing.fadeOut(FADE);
        playing = null;
    }

    // (Audio thread, every block) Follows the Options' volume, and the ducking
    private void follow() {
        if (playing != null) playing.volume(target());
    }
}
