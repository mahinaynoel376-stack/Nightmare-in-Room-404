package nightmare404.main;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Properties;

import nightmare404.entity.Monster;
import nightmare404.entity.Player;
import nightmare404.entity.SleepingBoss;
import nightmare404.entity.SubjectZero;
import nightmare404.entity.TreeMonster;
import nightmare404.entity.Whisperer;
import nightmare404.world.Floor;
import nightmare404.world.Room;

// The saved games: three SLOTS, each its own file (save1.properties, save2.properties, save3.properties
// in Settings.dataFolder). The pause menu's Save writes one; the main menu's Load Game reads one back
// (and Continue, with no game in progress, reads the newest).
//
// A save is a plain text file of "key=value" lines (Java's Properties), holding what changes as you play:
//   the difficulty; where Kai is (the floor, the room, x and y); his health, kits, items and stamina;
//   his keys and clues; the scenes already seen (so they don't play again); and for every monster in the
//   school, in the order World made them, whether it's beaten, whether its loot was picked up, and
//   whether it's awake (the bosses that sleep until the clues are found, and Subject Zero).
// Lists are written on one line with "|" between the items; the monsters as one 0/1 character each.
// Everything else (the maps, the monsters' places) is the same every game, so it's built again by new
// GamePanel() and then set from the file.
// It also keeps a few things just for the slot boxes (see summary): when it was saved, where, the
// health and how many clues were found.
public final class SaveGame {
    public static final int SLOTS = 3;

    private SaveGame() { }

    public static File file(int slot) {
        return new File(Settings.dataFolder, "save" + slot + ".properties");
    }

    public static boolean exists(int slot) {
        useOldSave();
        return file(slot).isFile();
    }

    // True if any slot has a save in it
    public static boolean anyExists() {
        for (int slot = 1; slot <= SLOTS; slot++) {
            if (exists(slot)) return true;
        }
        return false;
    }

    // The slot saved to most recently (0 if they're all empty). It goes by "savedMillis", the time of the
    // save in milliseconds, so two saves in the same second still come in the right order.
    public static int newest() {
        int newest = 0;
        long newestTime = -1;
        for (int slot = 1; slot <= SLOTS; slot++) {
            Properties p = read(slot);
            if (p == null) continue;
            long time = 0;
            try {
                time = Long.parseLong(p.getProperty("savedMillis", "0"));
            } catch (NumberFormatException e) {
                // (A save without it: counts as the oldest)
            }
            if (time > newestTime) {
                newest = slot;
                newestTime = time;
            }
        }
        return newest;
    }

    public static boolean delete(int slot) {
        return file(slot).delete();
    }

    // Before there were slots there was one save, save.properties: it becomes slot 1 (if that's free)
    private static void useOldSave() {
        File old = new File(Settings.dataFolder, "save.properties");
        if (old.isFile() && !file(1).isFile()) old.renameTo(file(1));
    }

    // What the slot's box shows: {where, the rest, when}, or null if the slot is empty. For example:
    //   "Floor 3: Library (West)", "Hard   HP 57   Clues 4 of 10", "Saved 2026-11-29 12:40"
    public static String[] summary(int slot) {
        Properties p = read(slot);
        if (p == null) return null;
        String difficulty = Boolean.parseBoolean(p.getProperty("hard", "false")) ? "Hard" : "Normal";
        String details = difficulty + "   HP " + p.getProperty("health", "?")
                + "   Clues " + p.getProperty("cluesFound", "?") + " of " + p.getProperty("cluesInAll", "?");
        String when = p.getProperty("savedAt", "").replace('T', ' ');
        if (when.length() > 16) when = when.substring(0, 16);            // (Down to the minute)
        return new String[] {p.getProperty("place", "?"), details, "Saved " + when};
    }

    // Writes the game into this slot (1 to SLOTS). Returns true if it worked.
    public static boolean save(GamePanel gp, int slot) {
        Properties p = new Properties();
        Player kai = gp.kai;
        p.setProperty("hard", String.valueOf(Settings.hard));
        p.setProperty("floor", String.valueOf(gp.currentRoom.floor.number));
        p.setProperty("room", gp.currentRoom.name);
        p.setProperty("x", String.valueOf(kai.x));
        p.setProperty("y", String.valueOf(kai.y));
        p.setProperty("health", String.valueOf(kai.health));
        p.setProperty("kits", String.valueOf(kai.kits));
        p.setProperty("textbooks", String.valueOf(kai.items.textbooks));
        p.setProperty("redPens", String.valueOf(kai.items.redPens));
        p.setProperty("hallPasses", String.valueOf(kai.items.hallPasses));
        p.setProperty("stamina", String.valueOf(kai.stamina));
        p.setProperty("keys", String.join("|", kai.keys));
        p.setProperty("clues", String.join("|", kai.clues));
        p.setProperty("scenes", String.join("|", gp.director.scenes()));
        StringBuilder beaten = new StringBuilder(), looted = new StringBuilder(), awake = new StringBuilder();
        for (Monster m : gp.world.monsters) {
            beaten.append(m.defeated ? '1' : '0');
            looted.append(m.lootTaken ? '1' : '0');
            awake.append(awake(m) ? '1' : '0');
        }
        p.setProperty("beaten", beaten.toString());
        p.setProperty("looted", looted.toString());
        p.setProperty("awake", awake.toString());
        p.setProperty("firstFight", String.valueOf(gp.world.firstFight != null && gp.world.firstFight.defeated));
        // Just for the slot's box
        p.setProperty("savedAt", LocalDateTime.now().withNano(0).toString());
        p.setProperty("savedMillis", String.valueOf(System.currentTimeMillis()));
        p.setProperty("place", (gp.currentRoom.outdoors ? "Outside" : "Floor " + gp.currentRoom.floor.number)
                + ": " + gp.currentRoom.name);
        p.setProperty("cluesFound", String.valueOf(gp.director.cluesFound()));
        p.setProperty("cluesInAll", String.valueOf(gp.director.cluesInAll()));

        Settings.dataFolder.mkdirs();
        try (OutputStream out = new FileOutputStream(file(slot))) {
            p.store(out, "Nightmare in Room 404: saved game, slot " + slot);
            return true;
        } catch (IOException e) {
            System.err.println("Could not save the game: " + e.getMessage());
            return false;
        }
    }

    // A new game, as this slot's save left it (null if the slot is empty, or it can't be read)
    public static GamePanel load(int slot) {
        Properties p = read(slot);
        if (p == null) return null;
        Settings.hard = Boolean.parseBoolean(p.getProperty("hard", "false"));   // Before the world is built
        GamePanel gp = new GamePanel();
        gp.wakeUp.skip();                                 // (Kai woke up long ago)

        Player kai = gp.kai;
        kai.health = number(p, "health", kai.health);
        kai.kits = number(p, "kits", kai.kits);
        kai.items.textbooks = number(p, "textbooks", kai.items.textbooks);
        kai.items.redPens = number(p, "redPens", kai.items.redPens);
        kai.items.hallPasses = number(p, "hallPasses", kai.items.hallPasses);
        kai.stamina = number(p, "stamina", kai.stamina);
        kai.keys.clear();
        kai.keys.addAll(list(p, "keys"));
        kai.clues.clear();
        kai.clues.addAll(list(p, "clues"));
        for (String scene : list(p, "scenes")) gp.director.remember(scene);

        String beaten = p.getProperty("beaten", ""), looted = p.getProperty("looted", ""), awake = p.getProperty("awake", "");
        for (int i = 0; i < gp.world.monsters.size(); i++) {
            Monster m = gp.world.monsters.get(i);
            if (i < looted.length() && looted.charAt(i) == '1') m.lootTaken = true;
            if (i < awake.length() && awake.charAt(i) == '1') wake(m);
            if (i < beaten.length() && beaten.charAt(i) == '1') {
                if (m instanceof TreeMonster tree) tree.felledEarlier();   // (Leaves its stump)
                m.defeated = true;
            }
        }
        if (gp.world.firstFight != null) gp.world.firstFight.defeated = Boolean.parseBoolean(p.getProperty("firstFight", "false"));

        // Where Kai was: that room, at that spot (the start, if the room can't be found)
        Room room = null;
        int floorNumber = number(p, "floor", 4);
        for (Floor f = gp.world.top; f != null; f = f.below) {
            if (f.number == floorNumber) room = f.find(p.getProperty("room", ""));
        }
        if (room != null) {
            kai.x = number(p, "x", kai.x);
            kai.y = number(p, "y", kai.y);
        } else {
            room = gp.world.start;
        }
        gp.startAt(room);
        return gp;
    }

    // The slot's file, read (null if the slot is empty, or it can't be read)
    private static Properties read(int slot) {
        if (!exists(slot)) return null;
        Properties p = new Properties();
        try (InputStream in = new FileInputStream(file(slot))) {
            p.load(in);
            return p;
        } catch (IOException e) {
            System.err.println("Could not read the saved game in slot " + slot + ": " + e.getMessage());
            return null;
        }
    }

    // True if this monster has been woken up (only some monsters sleep)
    private static boolean awake(Monster m) {
        if (m instanceof SleepingBoss b) return !b.asleep();
        if (m instanceof Whisperer w) return !w.intangible();
        if (m instanceof SubjectZero z) return z.awake();
        return false;
    }

    private static void wake(Monster m) {
        if (m instanceof SleepingBoss b) b.wake();
        if (m instanceof Whisperer w) w.solidify();
        if (m instanceof SubjectZero z) z.wake();
    }

    private static int number(Properties p, String key, int otherwise) {
        try {
            return Integer.parseInt(p.getProperty(key, String.valueOf(otherwise)));
        } catch (NumberFormatException e) {
            return otherwise;
        }
    }

    private static List<String> list(Properties p, String key) {
        String line = p.getProperty(key, "");
        if (line.isEmpty()) return List.of();
        return Arrays.asList(line.split("\\|"));
    }
}
