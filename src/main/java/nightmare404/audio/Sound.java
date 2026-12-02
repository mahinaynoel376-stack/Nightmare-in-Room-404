package nightmare404.audio;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;

import nightmare404.world.Room;

// The game's sound effects: doors, footsteps, hits, the monsters' voices, the typewriter in the dialogue
// box. Sound.play("punch") plays audio/sfx/punch.wav, and returns straight away (the audio thread does the
// work: see Audio). The same sound can play over itself, up to COPIES at once.
//
// The sounds were picked from the soundtrack folder (tools/audio/make_audio.py says which file each one
// comes from). Each monster has a voice of its own, heard when its battle starts and when it attacks.
public final class Sound {
    private static final int COPIES = 4;       // At most this many of one sound at once

    // The monsters' voices: the sound each one makes
    private static final Map<String, String> VOICES = Map.ofEntries(
            // Floor 4
            Map.entry("Ceiling Blob", "voice_slime"),
            Map.entry("Desk Mimic", "voice_crack"),        // Old wood, splitting
            Map.entry("Chalk Wraith", "voice_ghost"),
            Map.entry("Crawler", "voice_roar"),
            Map.entry("Hall Monitor", "voice_rasp"),
            Map.entry("Brute", "growl_deep"),
            // Floor 3
            Map.entry("Undead Scholar", "voice_sickly"),
            Map.entry("Librarian", "voice_wail"),
            Map.entry("Bookworm", "voice_slime"),
            Map.entry("Paper Golem", "voice_crack"),
            Map.entry("Whisperer", "voice_choir"),
            // Floor 2
            Map.entry("Anatomy Model", "voice_bone"),
            Map.entry("Flask Slime", "voice_slime"),
            Map.entry("Specimen 7", "voice_sniff"),
            Map.entry("Lab Assistant", "voice_rasp"),
            Map.entry("Test Subject X", "voice_beast"),
            // Floor 1
            Map.entry("Leftovers", "voice_slime"),
            Map.entry("Substitute", "voice_wail"),
            Map.entry("Shadow Stalker", "voice_stinger"),
            Map.entry("The Mascot", "voice_wooo"),         // A cartoon ghost's "wooo": it's the mascot
            Map.entry("Principal", "voice_demon"),
            // Outside
            Map.entry("Hollow Oak", "voice_crack"),
            Map.entry("Subject Zero", "growl_deep"),
            Map.entry("Sapling", "voice_roar"));

    private static final Random random = new Random();
    private static int lastStep, lastType;     // (The audio thread only)
    private static long lastTypeAt;

    private Sound() { }

    // Plays the sound (audio/sfx/<name>.wav)
    public static void play(String name) {
        play(name, 1, false);
    }

    // Plays the sound a little quieter or louder (volume: 1 = as it is)
    public static void play(String name, double volume) {
        play(name, volume, false);
    }

    // Plays the sound, unless it's already playing. For a sound asked for every frame while something
    // lasts (standing at a locked door, say): it plays once, not sixty times a second.
    public static void once(String name) {
        play(name, 1, true);
    }

    private static void play(String name, double volume, boolean onlyIfQuiet) {
        if (!Audio.on || name == null) return;
        Audio.later(() -> start(name, volume, onlyIfQuiet));
    }

    // (Audio thread) Starts the sound; if COPIES of it are playing already, the oldest stops for it
    private static void start(String name, double volume, boolean onlyIfQuiet) {
        double v = volume * Audio.sounds();
        if (v <= 0) return;
        Audio.whenLoaded("sfx/" + name, pcm -> {
            List<Audio.Voice> playing = Audio.playing(pcm);
            if (onlyIfQuiet && !playing.isEmpty()) return;
            if (playing.size() >= COPIES) playing.get(0).stop();
            Audio.start(pcm, v, false, 0);
        });
    }

    // A monster's voice: when its battle starts, and when it attacks (not over itself)
    public static void voice(String monster) {
        once(VOICES.getOrDefault(monster, "voice_roar"));
    }

    // Whether this monster has a voice picked for it (for the checks)
    public static boolean hasVoice(String monster) {
        return VOICES.containsKey(monster);
    }

    // Every sound the game uses (for the checks: each must have its file)
    public static List<String> all() {
        List<String> names = new ArrayList<>(List.of("door", "door_big", "door_locked", "clue", "jump_scare",
                "growl_deep", "thump", "slowdown", "wind", "punch", "impact", "impact_big", "whoosh", "grunt",
                "tick", "key", "wrong", "buzz", "times_up", "no_focus", "far_knocks", "far_knocks2", "far_moans",
                "far_door"));
        for (String v : VOICES.values()) if (!names.contains(v)) names.add(v);
        for (int i = 1; i <= 4; i++) {
            names.add("step_hall" + i);
            names.add("step_room" + i);
            names.add("step_out" + i);
            names.add("type" + i);
        }
        return names;
    }

    // A footstep (see Player): the sound depends on where Kai is. Outside on the paving, in a hallway
    // (an echo), or in a room. One of four steps at random, never the same one twice running.
    public static void step(Room room) {
        if (!Audio.on) return;
        String surface = room.outdoors ? "step_out" : room.floor.indexOf(room) >= 0 ? "step_hall" : "step_room";
        Audio.later(() -> {
            lastStep = another(lastStep);
            start(surface + lastStep, 1, false);
        });
    }

    // A typewriter's key, for text being typed out (see DialogueBox). At most 12 a second: any more and
    // it'd be a buzz.
    public static void type() {
        if (!Audio.on) return;
        Audio.later(() -> {
            long now = System.nanoTime();
            if (now - lastTypeAt < 80_000_000L) return;
            lastTypeAt = now;
            lastType = another(lastType);
            start("type" + lastType, 1, false);
        });
    }

    // One of 1-4 at random, but not the last one
    private static int another(int last) {
        int n = 1 + random.nextInt(3);
        return n >= last ? n + 1 : n;
    }
}
