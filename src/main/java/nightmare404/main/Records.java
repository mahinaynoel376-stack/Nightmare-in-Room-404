package nightmare404.main;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Properties;

// The records: everything the player has met, found and reached in every game ever played on this
// computer, from the first to now. They're shown on the journal's Creatures and Clues & Endings pages.
//   creatures  every monster met (in a battle, or hunting them outside), and how many times beaten
//   clues      every clue ever picked up
//   endings    every ending reached, how many times, and the day it was first reached
// They're kept in records.properties in Settings.dataFolder (a plain text file of "key=value" lines),
// written again after every change, so quitting the game, or starting a new one, never loses them.
public class Records {
    private static Properties data;     // Read from the file the first time it's needed


    private static File file() {
        return new File(Settings.dataFolder, "records.properties");
    }

    // The records, read from the file the first time (empty if there's no file yet)
    private static Properties data() {
        if (data == null) {
            data = new Properties();
            File f = file();
            if (f.isFile()) {
                try {
                    FileInputStream in = new FileInputStream(f);
                    data.load(in);
                    in.close();
                } catch (IOException e) {
                    System.err.println("Could not read the records: " + e.getMessage());
                }
            }
        }
        return data;
    }

    private static void write() {
        Settings.dataFolder.mkdirs();
        try {
            FileOutputStream out = new FileOutputStream(file());
            data().store(out, "Nightmare in Room 404: what you've met, found and reached");
            out.close();
        } catch (IOException e) {
            System.err.println("Could not save the records: " + e.getMessage());
        }
    }

    // A list kept as one line, its items joined with "|" (the order is the order they happened in)
    private static ArrayList<String> list(String key) {
        String line = data().getProperty(key, "");
        if (line.isEmpty()) return new ArrayList<>();
        ArrayList<String> list = new ArrayList<String>();
        for (String part : line.split("\\|")) list.add(part);
        return list;
    }

    private static void addToList(String key, String item) {
        ArrayList<String> items = list(key);
        if (items.contains(item)) return;
        items.add(item);
        data().setProperty(key, String.join("|", items));
    }

    private static int number(String key) {
        try {
            return Integer.parseInt(data().getProperty(key, "0"));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    // ------------------------------------------------------------------------ writing them down

    // The player has met this monster (its battle started, or it came after them outside)
    public static void met(String name) {
        if (list("creatures").contains(name)) return;
        addToList("creatures", name);
        write();
    }

    // The player has beaten this monster (once more)
    public static void beaten(String name) {
        addToList("creatures", name);
        data().setProperty("beaten." + name, String.valueOf(number("beaten." + name) + 1));
        write();
    }

    // The player has picked up this clue. total: how many clues there are in all.
    public static void clue(String id, String title, int total) {
        if (list("clues").contains(id)) return;
        addToList("clues", id);
        data().setProperty("clue." + id, title);
        data().setProperty("clues.total", String.valueOf(total));
        write();
    }

    // The player has reached this ending (its title: REMEMBERED or FORGOTTEN)
    public static void ending(String title) {
        addToList("endings", title);
        data().setProperty("ending." + title, String.valueOf(number("ending." + title) + 1));
        if (data().getProperty("ending." + title + ".first") == null) {
            data().setProperty("ending." + title + ".first", LocalDate.now().toString());
        }
        write();
    }

    // ------------------------------------------------------------------------ reading them

    // Every monster met, the first one first
    public static ArrayList<String> creatures() {
        return list("creatures");
    }

    public static int timesBeaten(String name) {
        return number("beaten." + name);
    }

    // The titles of every clue found, the first one first
    public static ArrayList<String> clueTitles() {
        ArrayList<String> titles = new ArrayList<>();
        for (String id : list("clues")) titles.add(data().getProperty("clue." + id, id));
        return titles;
    }

    public static int cluesFound() {
        return list("clues").size();
    }

    // How many clues there are in all (0 if none has been found yet)
    public static int cluesInAll() {
        return number("clues.total");
    }

    public static int timesReached(String ending) {
        return number("ending." + ending);
    }

    // The day this ending was first reached ("2026-11-29"), or null if it hasn't been
    public static String firstReached(String ending) {
        return data().getProperty("ending." + ending + ".first");
    }

    // Forgets everything and deletes the file (for the checks)
    public static void forget() {
        data = new Properties();
        file().delete();
    }

    // Reads the file again (for the checks: as if the game had been closed and opened again)
    public static void reload() {
        data = null;
    }
}
