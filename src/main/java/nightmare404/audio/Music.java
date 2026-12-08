package nightmare404.audio;

import java.util.ArrayList;
import java.util.Random;

import nightmare404.entity.SubjectZero;
import nightmare404.main.GamePanel;
import nightmare404.world.Room;

// Which music plays when, and the loops under it. Three channels (see Channel), each playing one loop at
// a time and fading from one to the next:
//   music      the soundtrack (audio/music)
//   ambience   a quiet loop for the place (audio/ambience): a clock ticking in Floor 4's classrooms, the
//              labs humming, the haze breathing on Floor 3's stairs, the night outside
//   heartbeat  Kai's heart, when he's low on health (in a battle, or outside)
//
// The music follows where Kai is and what's happening, worked out fresh every frame (track), so a loaded
// game or Continue always gets the right music without anything having to remember it:
//
//   The main menu, the dawn, the ending      Sanctuary in the Shadows   (menu)
//   Waking up; Floor 4, the classrooms       Eerie Silence              (eerie)
//   Floor 3, the library                     Suspenseful Solitude       (solitude)
//   Floors 2 and 1, the labs and the offices Purgatory                  (purgatory)
//   A word battle, or the typing race        Creeping Dread             (dread)
//   A floor's boss; Subject Zero             Nightmare Descent          (descent)
//   Outside, the fight among the trees       Suspenseful Solitude, its second half (outside)
//
// Now and then a far-off noise sounds in the halls (knocking, moaning, a door), and the wind gusts outside.
public class Music {
    private static final Channel MUSIC = new Channel("music/", true);
    private static final Channel AMBIENCE = new Channel("ambience/", false);
    private static final Channel HEART = new Channel("ambience/", false);

    private static final String[] FAR_OFF = {"far_knocks", "far_knocks2", "far_moans", "far_door"};
    private static final Random random = new Random();
    private static int quiet = 60 * 30;       // Frames until the next far-off noise

    // The main menu (and the load screen and the records, which are reached from it)
    public static void menu() {
        MUSIC.play("menu");
        AMBIENCE.play(null);
        HEART.play(null);
        MUSIC.duck(1);
    }

    // A battle starts: a boss has music of its own
    public static void battle(boolean boss) {
        MUSIC.play(boss ? "descent" : "dread");
        AMBIENCE.play(null);
        MUSIC.duck(1);
    }

    // In a battle, every frame: Kai's heart pounds when his health is low
    public static void heartbeat(boolean on) {
        HEART.play(on ? "heartbeat" : null);
    }

    // Every frame the game runs (not in a battle): the music and the loops for where Kai is, and what's happening
    public static void update(GamePanel gp) {
        MUSIC.play(track(gp));
        AMBIENCE.play(ambience(gp));
        boolean outside = gp.currentRoom.outdoors;
        heartbeat(outside && !gp.ended && gp.kai.health > 0 && gp.kai.health * 4 <= gp.kai.maxHealth);
        // Turned down while the game is paused, or the journal's open
        double duck = 1;
        if (gp.journal.isOpen() || gp.pauseMenu.isOpen()) duck = 0.4;
        MUSIC.duck(duck);
        AMBIENCE.duck(duck);
        farOff(gp);
    }

    // The music for this moment (the name of its file in audio/music)
    public static String track(GamePanel gp) {
        Room room = gp.currentRoom;
        SubjectZero zero = gp.world.finalBoss;
        if (gp.ended || gp.dawn.on()) return "menu";   // It's over: sanctuary
        if (zero != null && zero.defeated) return "menu";
        if (room.outdoors) {
            if (zero != null && (zero.rising() || zero.awake())) return "descent";
            return "outside";
        }
        if (gp.wakeUp.playing()) return "eerie";
        if (room.floor.number == 4) return "eerie";
        if (room.floor.number == 3) return "solitude";
        return "purgatory";
    }

    // The loop under the music here (the name of its file in audio/ambience), or null for none
    public static String ambience(GamePanel gp) {
        Room room = gp.currentRoom;
        if (gp.ended) return null;
        if (gp.wakeUp.playing()) return "wakeup";             // The classroom clock, Kai at his desk
        if (room.outdoors) {
            if (gp.dawn.on()) return null;
            return "night";
        }
        if (room.haze != null && room.haze.active()) return "haze";
        if (room.floor.indexOf(room) >= 0) return null;       // A hallway or a stairwell: just the music
        if (room.floor.number == 4) return "clock";           // The classrooms
        if (room.floor.number == 2) {                         // The labs
            if (room.name.contains("Containment")) return "circuits";
            return "hum";
        }
        return null;
    }

    // Now and then, a noise somewhere else in the building (every 40 to 90 seconds in the halls), or a
    // gust of wind outside (every 25 to 50 seconds). Not while someone's talking.
    private static void farOff(GamePanel gp) {
        if (gp.dialogue.isOpen() || gp.wakeUp.playing() || gp.journal.isOpen() || gp.pauseMenu.isOpen()) return;
        quiet--;
        if (quiet > 0) return;
        Room room = gp.currentRoom;
        if (room.outdoors) {
            if (!gp.dawn.on()) Sound.play("wind");
            quiet = 60 * (25 + random.nextInt(26));
        } else {
            Sound.play(FAR_OFF[random.nextInt(FAR_OFF.length)]);
            quiet = 60 * (40 + random.nextInt(51));
        }
    }

    // Every loop the game uses (for the checks: each must have its file)
    public static String[] tracks() {
        String[] names = {"menu", "eerie", "solitude", "purgatory", "dread", "descent", "outside"};
        return names;
    }

    public static String[] ambiences() {
        String[] names = {"wakeup", "clock", "hum", "circuits", "haze", "night", "heartbeat"};
        return names;
    }
}
