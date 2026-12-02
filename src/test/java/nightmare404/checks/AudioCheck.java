package nightmare404.checks;

import java.io.BufferedInputStream;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.sound.sampled.AudioFileFormat;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;

import nightmare404.audio.Music;
import nightmare404.audio.Sound;
import nightmare404.battle.BattleScreen.EnemyDef;
import nightmare404.battle.FourthFloorEnemies;
import nightmare404.battle.LaboratoryEnemies;
import nightmare404.battle.LibraryEnemies;
import nightmare404.battle.LobbyEnemies;
import nightmare404.battle.QuadrangleEnemies;
import nightmare404.main.GamePanel;
import nightmare404.main.Settings;
import nightmare404.world.Floor;
import nightmare404.world.Room;

// The music and the sounds (see audio.Music and audio.Sound):
//   every loop and sound the game asks for has its WAV file, and Java can read it
//   the right music and ambience play in each part of the school, from waking up to the ending
//   every monster has a voice of its own
//   the Options' volumes step down 100, 75, 50, 25, Off, and back up
// (The checks run with no screen, so no sound actually plays: Music and Sound quietly do nothing.)
public class AudioCheck {
    static int fails = 0;

    static void check(String what, boolean ok) { System.out.println((ok ? "  ok   " : "  FAIL ") + what); if (!ok) fails++; }

    public static void main(String[] a) throws Exception {
        System.out.println("1. Every sound has its file");
        List<String> files = new ArrayList<>();
        for (String t : Music.tracks()) files.add("music/" + t);
        for (String t : Music.ambiences()) files.add("ambience/" + t);
        for (String s : Sound.all()) files.add("sfx/" + s);
        List<String> missing = new ArrayList<>(), unreadable = new ArrayList<>();
        double musicSeconds = 0;
        for (String f : files) {
            InputStream in = AudioCheck.class.getResourceAsStream("/audio/" + f + ".wav");
            if (in == null) { missing.add(f); continue; }
            try (InputStream file = new BufferedInputStream(in)) {
                AudioFileFormat ff = AudioSystem.getAudioFileFormat(file);
                AudioFormat af = ff.getFormat();
                boolean pcm16 = ff.getType() == AudioFileFormat.Type.WAVE && af.getSampleSizeInBits() == 16
                        && af.getEncoding() == AudioFormat.Encoding.PCM_SIGNED;
                if (!pcm16) unreadable.add(f);
                if (f.startsWith("music/")) musicSeconds += ff.getFrameLength() / af.getFrameRate();
            } catch (Exception e) {
                unreadable.add(f + " (" + e.getMessage() + ")");
            }
        }
        check(files.size() + " sounds asked for (" + Music.tracks().size() + " music loops, " + Music.ambiences().size()
                + " ambience loops, " + Sound.all().size() + " sounds), none missing " + missing, missing.isEmpty());
        check("every one is a 16-bit WAV that Java can read " + unreadable, unreadable.isEmpty());
        check("the music loops last " + Math.round(musicSeconds) + " s in all (each about 45-70 s)",
                musicSeconds > 6 * 45 && musicSeconds < 7 * 75);

        System.out.println("2. The music for each part of the game");
        Settings.hard = false;
        GamePanel gp = new GamePanel();
        gp.wakeUp.start();                   // (With no screen it's skipped: play it)
        check("Kai waking up at his desk: Eerie Silence, and the classroom clock ticking",
                gp.wakeUp.playing() && is(gp, "eerie", "wakeup"));
        gp.wakeUp.skip();
        check("Room 404, awake: Eerie Silence, and the clock in the classroom", is(gp, "eerie", "clock"));
        gp.currentRoom = find(gp.world.floor4, "Hallway (Room 404)");
        check("Floor 4's hallway: Eerie Silence, nothing under it", is(gp, "eerie", null));
        gp.currentRoom = find(gp.world.floor3, "Hallway (Library Entrance)");
        check("Floor 3: Suspenseful Solitude", is(gp, "solitude", null));
        gp.currentRoom = find(gp.world.floor3, "Library (West)");
        check("the library: Suspenseful Solitude", is(gp, "solitude", null));
        Room hazy = gp.world.floor3.downStairs();
        gp.currentRoom = hazy;
        check("Floor 3's way down, while the haze is there: the haze breathing",
                hazy.haze != null && hazy.haze.active() && is(gp, "solitude", "haze"));
        gp.currentRoom = find(gp.world.floor2, "Chemistry Lab");
        check("Floor 2's labs: Purgatory, and the labs' hum", is(gp, "purgatory", "hum"));
        gp.currentRoom = find(gp.world.floor2, "Containment Lab");
        check("the Containment Lab: its circuits humming", is(gp, "purgatory", "circuits"));
        gp.currentRoom = find(gp.world.floor2, "Hallway (Containment Lab)");
        check("...but not in the hallway outside it", is(gp, "purgatory", null));
        gp.currentRoom = find(gp.world.floor1, "Faculty Room");
        check("Floor 1: Purgatory", is(gp, "purgatory", null));
        gp.currentRoom = gp.world.quadrangle;
        check("outside, among the trees: Suspenseful Solitude's second half, and the night",
                is(gp, "outside", "night"));
        gp.world.finalBoss.wake();
        check("Subject Zero awake: Nightmare Descent", is(gp, "descent", "night"));
        gp.world.finalBoss.defeated = true;
        check("Subject Zero beaten: Sanctuary in the Shadows (the menu's music) for the way out", is(gp, "menu", "night"));
        gp.end(false);
        check("the ending: Sanctuary in the Shadows, nothing under it", is(gp, "menu", null));

        System.out.println("3. Every monster has a voice");
        List<String> voiceless = new ArrayList<>();
        int monsters = 0;
        for (Class<?> c : List.of(FourthFloorEnemies.class, LibraryEnemies.class, LaboratoryEnemies.class,
                LobbyEnemies.class, QuadrangleEnemies.class)) {
            for (Field f : c.getFields()) {
                if (!Modifier.isStatic(f.getModifiers()) || f.getType() != EnemyDef.class) continue;
                String name = ((EnemyDef) f.get(null)).name();
                monsters++;
                if (!Sound.hasVoice(name)) voiceless.add(name);
            }
        }
        check(monsters + " monsters, each with its own voice " + voiceless, monsters > 20 && voiceless.isEmpty());

        System.out.println("4. The volumes in Options");
        List<String> steps = new ArrayList<>();
        int v = 100;
        for (int i = 0; i < 6; i++) {
            steps.add(Settings.volumeText(v));
            v = Settings.nextVolume(v);
        }
        check("Music and Sounds step " + steps, steps.equals(List.of("100%", "75%", "50%", "25%", "Off", "100%")));
        check("both start at full", Settings.musicVolume == 100 && Settings.soundVolume == 100);

        System.out.println(fails == 0 ? "ALL PASSED" : fails + " FAILED");
        System.exit(fails == 0 ? 0 : 1);
    }

    // The music and the ambience are the ones expected here
    static boolean is(GamePanel gp, String track, String ambience) {
        String t = Music.track(gp), am = Music.ambience(gp);
        boolean ok = track.equals(t) && (ambience == null ? am == null : ambience.equals(am));
        if (!ok) System.out.println("         (" + gp.currentRoom.name + ": " + t + ", " + am + ")");
        return ok;
    }

    // The room with this name on the floor: a hallway screen, or one behind it (the library's three screens too)
    static Room find(Floor floor, String name) {
        Set<Room> seen = new HashSet<>();
        ArrayDeque<Room> todo = new ArrayDeque<>();
        todo.add(floor.head);
        while (!todo.isEmpty()) {
            Room r = todo.poll();
            if (!seen.add(r)) continue;
            if (r.name.equals(name)) return r;
            if (r.left != null) todo.add(r.left);
            if (r.right != null) todo.add(r.right);
            todo.addAll(r.linkedRooms());
        }
        throw new IllegalStateException("No room called " + name + " on floor " + floor.number);
    }
}
