package nightmare404.audio;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Random;
import javax.sound.sampled.Clip;

import nightmare404.world.Room;

// The game's sound effects: doors, footsteps, hits, the monsters' voices, the typewriter in the dialogue
// box. Sound.play("punch") plays audio/sfx/punch.wav (see Audio for how the files are loaded). Playing a
// sound that's still playing starts it again from the beginning.
//
// Each monster has a voice of its own, heard when its battle starts and when it attacks.
public class Sound {
    // The monsters' voices: the sound each one makes
    private static final HashMap<String, String> VOICES = voices();

    private static HashMap<String, String> voices() {
        HashMap<String, String> v = new HashMap<String, String>();
        // Floor 4
        v.put("Ceiling Blob", "voice_slime");
        v.put("Desk Mimic", "voice_crack");          // Old wood, splitting
        v.put("Chalk Wraith", "voice_ghost");
        v.put("Crawler", "voice_roar");
        v.put("Hall Monitor", "voice_rasp");
        v.put("Brute", "growl_deep");
        // Floor 3
        v.put("Undead Scholar", "voice_sickly");
        v.put("Librarian", "voice_wail");
        v.put("Bookworm", "voice_slime");
        v.put("Paper Golem", "voice_crack");
        v.put("Whisperer", "voice_choir");
        // Floor 2
        v.put("Anatomy Model", "voice_bone");
        v.put("Flask Slime", "voice_slime");
        v.put("Specimen 7", "voice_sniff");
        v.put("Lab Assistant", "voice_rasp");
        v.put("Test Subject X", "voice_beast");
        // Floor 1
        v.put("Leftovers", "voice_slime");
        v.put("Substitute", "voice_wail");
        v.put("Shadow Stalker", "voice_stinger");
        v.put("The Mascot", "voice_wooo");           // A cartoon ghost's "wooo": it's the mascot
        v.put("Principal", "voice_demon");
        // Outside
        v.put("Hollow Oak", "voice_crack");
        v.put("Subject Zero", "growl_deep");
        v.put("Sapling", "voice_roar");
        return v;
    }

    private static final Random random = new Random();
    private static int lastStep, lastType;     // The footstep and the typewriter key played last (1-4)
    private static long lastTypeAt;            // When the last typewriter key played (System.nanoTime)

    // Plays the sound (audio/sfx/<name>.wav)
    public static void play(String name) {
        play(name, 1);
    }

    // Plays the sound a little quieter or louder (volume: 1 = as it is)
    public static void play(String name, double volume) {
        if (name == null) return;
        Clip clip = Audio.clip("sfx/" + name);
        if (clip == null) return;
        clip.stop();
        clip.setFramePosition(0);              // (From the beginning)
        Audio.setVolume(clip, volume * Audio.sounds());
        clip.start();
    }

    // Plays the sound, unless it's already playing. For a sound asked for every frame while something
    // lasts (standing at a locked door, say): it plays once, not sixty times a second.
    public static void once(String name) {
        Clip clip = Audio.clip("sfx/" + name);
        if (clip == null || clip.isRunning()) return;
        play(name);
    }

    // A monster's voice: when its battle starts, and when it attacks (not over itself)
    public static void voice(String monster) {
        String name = VOICES.get(monster);
        if (name == null) name = "voice_roar";
        once(name);
    }

    // Whether this monster has a voice picked for it (for the checks)
    public static boolean hasVoice(String monster) {
        return VOICES.containsKey(monster);
    }

    // Every sound the game uses (for the checks: each must have its file)
    public static ArrayList<String> all() {
        String[] fixed = {"door", "door_big", "door_locked", "clue", "jump_scare", "growl_deep", "thump",
                "slowdown", "wind", "punch", "impact", "impact_big", "whoosh", "grunt", "tick", "key", "wrong",
                "buzz", "times_up", "no_focus", "far_knocks", "far_knocks2", "far_moans", "far_door"};
        ArrayList<String> names = new ArrayList<String>();
        for (String name : fixed) names.add(name);
        for (String v : VOICES.values()) {
            if (!names.contains(v)) names.add(v);
        }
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
        String surface = "step_room";
        if (room.outdoors) {
            surface = "step_out";
        } else if (room.floor.indexOf(room) >= 0) {
            surface = "step_hall";
        }
        lastStep = another(lastStep);
        play(surface + lastStep);
    }

    // A typewriter's key, for text being typed out (see DialogueBox). At most 12 a second: any more and
    // it'd be a buzz.
    public static void type() {
        long now = System.nanoTime();
        if (now - lastTypeAt < 80000000L) return;
        lastTypeAt = now;
        lastType = another(lastType);
        play("type" + lastType);
    }

    // One of 1-4 at random, but not the last one
    private static int another(int last) {
        int n = 1 + random.nextInt(3);
        if (n >= last) n = n + 1;
        return n;
    }
}
