package nightmare404.checks;

import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.HashSet;
import java.util.Set;

import nightmare404.battle.BattleScreen.BattleResult;
import nightmare404.battle.BattleScreen.EnemyDef;
import nightmare404.entity.Clue;
import nightmare404.entity.Monster;
import nightmare404.entity.Player;
import nightmare404.entity.TreeMonster;
import nightmare404.main.GamePanel;
import nightmare404.main.Records;
import nightmare404.main.SaveGame;
import nightmare404.main.Settings;
import nightmare404.story.Story;
import nightmare404.ui.Bestiary;
import nightmare404.ui.Journal;
import nightmare404.ui.LoadScreen;
import nightmare404.ui.PauseMenu;
import nightmare404.ui.RecordsViewer;
import nightmare404.world.Room;

// The pause menu, the save slots, loading, and the records:
//   the pause menu stops the world; its Save shows the slots, saves into the chosen one, and asks before
//   saving over a save; Main Menu and Resume;
//   a saved game comes back as it was (the difficulty, the room and spot, health, items, keys, clues,
//   the scenes seen, every monster beaten or awake, the trees felled), with no opening scene;
//   the slots' boxes say what's in them; the newest is the one Continue loads; Load Game loads and
//   deletes (asking first); the old single save becomes slot 1; no saving in the last moments;
//   the records keep every creature met and beaten, every clue and every ending, in a file, so they're
//   still there when the game is closed and opened again; and the journal's pages: a photo card for
//   every monster, place by place, a silhouette until it's met.
// Everything is written to a folder of its own in the temporary folder, never the player's real one.
public class SaveCheck {
    static int fails = 0;

    static void check(String what, boolean ok) { System.out.println((ok ? "  ok   " : "  FAIL ") + what); if (!ok) fails++; }

    static void clearSaves() {
        for (int slot = 1; slot <= SaveGame.SLOTS; slot++) SaveGame.delete(slot);
        new File(Settings.dataFolder, "save.properties").delete();
    }

    public static void main(String[] a) throws IOException {
        Settings.dataFolder = new File(System.getProperty("java.io.tmpdir"), "nightmare404-savecheck");
        Settings.dataFolder.mkdirs();
        clearSaves();
        Records.forget();
        Settings.hard = false;

        System.out.println("1. The pause menu, and saving into a slot");
        GamePanel gp = new GamePanel();
        gp.battleStarter = m -> { };
        Player kai = gp.kai;
        gp.update();
        gp.pauseMenu.open();
        int x0 = kai.x, y0 = kai.y;
        gp.downPressed = true;
        for (int i = 0; i < 40; i++) gp.update();
        gp.downPressed = false;
        check("while it's open the world waits: holding S doesn't move Kai", kai.x == x0 && kai.y == y0 && gp.pauseMenu.isOpen());
        gp.pauseMenu.close();
        gp.pauseMenu.open();
        check("it opens on Resume", gp.pauseMenu.selected() == PauseMenu.RESUME);
        gp.pauseMenu.move(1);
        gp.pausePick();
        check("Save shows the " + SaveGame.SLOTS + " save slots", gp.pauseMenu.choosingSlot() && gp.pauseMenu.slot() == 1);
        gp.pausePick();
        check("picking an empty slot saves into it, and says so", SaveGame.exists(1) && !gp.pauseMenu.choosingSlot()
                && gp.pauseMenu.message().equals("Saved to slot 1."));
        long first = SaveGame.file(1).lastModified();
        gp.pausePick();
        gp.pausePick();
        check("picking slot 1 again, now it has a save, asks first", gp.pauseMenu.askingToOverwrite()
                && gp.pauseMenu.message().contains("again"));
        gp.pauseMenu.move(1);
        check("moving to another slot stops asking", gp.pauseMenu.slot() == 2 && !gp.pauseMenu.askingToOverwrite());
        gp.pauseMenu.move(-1);
        gp.pausePick();
        gp.pauseMenu.cancelOverwrite();
        check("saying no (Esc) keeps the old save and stays on the slots", gp.pauseMenu.choosingSlot()
                && !gp.pauseMenu.askingToOverwrite() && SaveGame.file(1).lastModified() == first);
        gp.pausePick();
        gp.pausePick();
        check("...and picking it again saves over it", SaveGame.exists(1) && gp.pauseMenu.message().equals("Saved over slot 1.")
                && SaveGame.file(1).lastModified() >= first);
        gp.pausePick();
        boolean[] toMenu = {false};
        gp.onMenu = () -> toMenu[0] = true;
        gp.update();   // (nothing queued: stays on the slots)
        check("with nothing pressed it stays on the slots", gp.pauseMenu.choosingSlot());
        gp.pauseMenu.hideSlots();
        gp.pauseMenu.move(1);
        gp.pausePick();
        check("Main Menu closes it and goes to the main menu", !gp.pauseMenu.isOpen());
        gp.pauseMenu.open();
        gp.pausePick();
        check("Resume closes it, and the game carries on", !gp.pauseMenu.isOpen());

        System.out.println("2. A saved game comes back as it was");
        Settings.hard = true;
        gp = new GamePanel();
        gp.battleStarter = m -> { };
        kai = gp.kai;
        gp.update();
        Room room = gp.world.floor3.find("Library (West)");
        gp.currentRoom = room;
        kai.x = 10 * 32;
        kai.y = 12 * 32;
        kai.health = 57;
        kai.kits = 5;
        kai.items.textbooks = 2;
        kai.items.redPens = 0;
        kai.items.hallPasses = 3;
        kai.keys.add("Test Key");
        Clue clue = gp.world.floor4.quest.clues.get(0);
        kai.clues.add(clue.id);
        gp.director.remember("floor3");
        Monster looted = gp.world.floor4.boss;
        gp.world.monsters.get(2).defeated = true;
        looted.defeated = true;
        looted.lootTaken = true;
        gp.world.trees().get(0).defeated = true;
        check("(saving into slot 2, on Hard)", SaveGame.save(gp, 2));
        String[] box = SaveGame.summary(2);
        check("slot 2's box: \"" + box[0] + "\", \"" + box[1] + "\", \"" + box[2] + "\"", box[0].equals("Floor 3: Library (West)")
                && box[1].startsWith("Hard") && box[1].contains("HP 57") && box[1].contains("Clues 1 of") && box[2].startsWith("Saved 20"));
        check("an empty slot's box is empty", SaveGame.summary(3) == null);
        check("slot 2 is the newest save (the one Continue loads)", SaveGame.newest() == 2);

        Settings.hard = false;                             // (As if the game had been closed: Normal again)
        GamePanel loaded = SaveGame.load(2);
        Player k = loaded.kai;
        check("the difficulty comes back (Hard, and its tougher monsters)", Settings.hard
                && loaded.world.floor4.boss.enemy.maxHp() == gp.world.floor4.boss.enemy.maxHp());
        check("Kai is in the room he was in (" + loaded.currentRoom.name + "), on the same spot",
                loaded.currentRoom.name.equals("Library (West)") && loaded.currentRoom.floor.number == 3
                && k.x == 10 * 32 && k.y == 12 * 32);
        check("health, kits and items as they were (57 HP, 5 kits, 2 / 0 / 3)", k.health == 57 && k.kits == 5
                && k.items.textbooks == 2 && k.items.redPens == 0 && k.items.hallPasses == 3);
        check("his keys and clues as they were", k.keys.contains("Test Key") && k.clues.contains(clue.id) && k.clues.size() == 1);
        check("the scenes already seen don't play again", loaded.director.seen("floor3") && loaded.director.seen("intro"));
        check("no opening scene: Kai woke up long ago", !loaded.wakeUp.playing());
        check("the monsters beaten stay beaten, the loot picked up stays picked up",
                loaded.world.monsters.get(2).defeated && loaded.world.floor4.boss.defeated && loaded.world.floor4.boss.lootTaken
                && !loaded.world.monsters.get(3).defeated);
        check("a felled tree stays felled", loaded.world.trees().get(0).defeated);
        check("going down there brings Kai back to where the game was loaded", k.checkpointRoom == loaded.currentRoom
                && k.checkpointX == k.x && k.checkpointY == k.y);
        int lx = k.x;
        loaded.rightPressed = true;
        for (int i = 0; i < 30; i++) loaded.update();
        loaded.rightPressed = false;
        check("and it plays on from there (D walks right: " + lx + " -> " + k.x + ")", k.x > lx);
        check("slot 1 still has its own save (Normal, Room 404)", SaveGame.summary(1)[0].equals("Floor 4: Room 404")
                && SaveGame.summary(1)[1].startsWith("Normal"));
        Settings.hard = false;

        System.out.println("3. Load Game, deleting, and the old save");
        int[] picked = {0};
        boolean[] backed = {false};
        LoadScreen screen = new LoadScreen(slot -> picked[0] = slot, () -> backed[0] = true);
        check("Load Game starts on the newest save (slot 2)", screen.slot() == 2);
        screen.key(KeyEvent.VK_S);
        screen.key(KeyEvent.VK_E);
        check("an empty slot doesn't load (it says it's empty)", picked[0] == 0 && screen.message().contains("empty"));
        screen.key(KeyEvent.VK_W);
        screen.key(KeyEvent.VK_ENTER);
        check("Enter on slot 2 loads it", picked[0] == 2);
        screen.key(KeyEvent.VK_X);
        check("X asks before deleting", SaveGame.exists(2) && screen.message().contains("again"));
        screen.key(KeyEvent.VK_X);
        check("X again deletes it", !SaveGame.exists(2) && SaveGame.exists(1) && SaveGame.newest() == 1);
        screen.key(KeyEvent.VK_ESCAPE);
        check("Esc goes back to the menu", backed[0]);
        Files.copy(SaveGame.file(1).toPath(), new File(Settings.dataFolder, "save.properties").toPath());
        SaveGame.delete(1);
        check("a save from before the slots (save.properties) becomes slot 1", SaveGame.exists(1)
                && !new File(Settings.dataFolder, "save.properties").exists());

        gp = new GamePanel();
        gp.update();
        check("normally it can be saved", gp.whyNoSave() == null);
        gp.world.finalBoss.defeated = true;
        gp.pauseMenu.open();
        gp.pauseMenu.move(1);
        gp.pausePick();
        check("with Subject Zero beaten (the sun coming up), Save says why not, and shows no slots",
                gp.pauseMenu.message().startsWith("Not now") && !gp.pauseMenu.choosingSlot());

        System.out.println("4. The records: kept for good");
        Records.forget();
        gp = new GamePanel();
        gp.battleStarter = m -> { };
        gp.update();
        Monster mimic = gp.world.floor4.find("Room 402").monsters.get(0);
        gp.startBattle(mimic);
        check("a monster met (its battle starts) goes in the records: " + mimic.enemy.name(),
                Records.creatures().contains(mimic.enemy.name()) && Records.timesBeaten(mimic.enemy.name()) == 0);
        gp.endBattle(mimic, new BattleResult(true, 90, 3));
        check("...and beaten, counted", Records.timesBeaten(mimic.enemy.name()) == 1);
        Clue page = gp.world.floor4.quest.clues.get(0);
        gp.director.clueFound(page);
        check("a clue found: \"" + page.title + "\"", Records.clueTitles().contains(page.title) && Records.cluesFound() == 1
                && Records.cluesInAll() == gp.director.cluesInAll());
        gp.end(false);
        check("an ending reached: " + Story.endingTitle(false), Records.timesReached(Story.endingTitle(false)) == 1
                && Records.firstReached(Story.endingTitle(false)) != null && Records.timesReached(Story.endingTitle(true)) == 0);
        Records.reload();                                  // As if the game had been closed and opened again
        check("closed and opened again, it's all still there (read back from the file)",
                Records.creatures().contains(mimic.enemy.name()) && Records.timesBeaten(mimic.enemy.name()) == 1
                && Records.cluesFound() == 1 && Records.timesReached(Story.endingTitle(false)) == 1);
        GamePanel next = new GamePanel();
        next.battleStarter = m -> { };
        next.update();
        Monster again = next.world.floor4.find("Room 402").monsters.get(0);
        next.startBattle(again);
        next.endBattle(again, new BattleResult(true, 90, 3));
        check("a new game doesn't reset them: beating it again counts 2", Records.timesBeaten(again.enemy.name()) == 2
                && Records.creatures().size() == 1);

        System.out.println("5. The journal's photo cards");
        Set<String> carded = new HashSet<>();
        for (EnemyDef e : Bestiary.all()) carded.add(e.name());
        boolean everyone = carded.contains(next.world.firstFight.enemy.name());
        for (Monster m : next.world.monsters) everyone &= carded.contains(m.enemy.name());
        check("every monster in the school has a card (" + carded.size() + " of them, in "
                + Bestiary.PLACES.length + " places)", everyone && carded.contains("Sapling"));
        boolean floors = true;
        for (Monster m : next.world.monsters) {
            int place = m.room.outdoors ? 4 : 4 - m.room.floor.number;
            boolean here = false;
            for (EnemyDef e : Bestiary.monsters(place)) here |= e.name().equals(m.enemy.name());
            floors &= here;
        }
        check("...each on its own place's page (the Floor 4 monsters on 4F, the trees Outside...)", floors);
        check("met (a card with its picture): " + mimic.enemy.name() + "; not met (a silhouette and ???): the Brute",
                Bestiary.met(mimic.enemy) && !Bestiary.met(next.world.floor4.boss.enemy));
        next.journal.open();
        check("the journal opens on this game's page", next.journal.page() == 0);
        next.journal.turn(1);
        check("D turns to the Floor 4 cards", next.journal.page() == 1 && Journal.PAGES[1].equals("4F"));
        for (int i = 0; i < 5; i++) next.journal.turn(1);
        check("...on through 3F, 2F, 1F and Outside to the clues and endings", next.journal.page() == Journal.CLUES_AND_ENDINGS);
        next.journal.turn(1);
        check("...then round to this game again", next.journal.page() == 0);
        boolean drew = true;
        try {
            BufferedImage img = new BufferedImage(800, 608, BufferedImage.TYPE_INT_RGB);
            for (int p = 0; p < Journal.PAGES.length; p++) {
                Graphics2D g = img.createGraphics();
                next.journal.draw(g);
                g.dispose();
                next.journal.turn(1);
            }
            RecordsViewer viewer = new RecordsViewer(() -> { });
            viewer.setSize(800, 608);
            for (int p = 0; p < Journal.PAGES.length - 1; p++) {
                Graphics2D g = img.createGraphics();
                viewer.paint(g);
                g.dispose();
                viewer.turn(1);
            }
            LoadScreen load = new LoadScreen(s -> { }, () -> { });
            load.setSize(800, 608);
            Graphics2D g = img.createGraphics();
            load.paint(g);
            gp.pauseMenu.hideSlots();
            gp.pauseMenu.showSlots();
            gp.pauseMenu.draw(g, 800, 608);
            g.dispose();
        } catch (RuntimeException e) {
            drew = false;
            e.printStackTrace();
        }
        check("every page draws, and so do the main menu's journal, Load Game and the slots", drew);

        clearSaves();
        Records.forget();
        System.out.println(fails == 0 ? "ALL PASSED" : fails + " FAILED");
        System.exit(fails == 0 ? 0 : 1);
    }
}
