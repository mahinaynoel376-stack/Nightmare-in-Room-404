package nightmare404.story;

import java.util.ArrayList;
import java.util.HashSet;

import nightmare404.audio.Sound;
import nightmare404.entity.Clue;
import nightmare404.main.Records;
import nightmare404.entity.FirstBlob;
import nightmare404.entity.Loot;
import nightmare404.main.Settings;
import nightmare404.entity.SleepingBoss;
import nightmare404.entity.Monster;
import nightmare404.entity.Player;
import nightmare404.entity.SubjectZero;
import nightmare404.entity.Whisperer;
import nightmare404.main.GamePanel;
import nightmare404.world.Floor;
import nightmare404.world.Room;

// Decides WHEN the story happens: GamePanel (and LastStand, outside) tells it what the player just did
// (walked somewhere new, touched a boss, won a battle, picked up a clue, felled a tree...) and it opens
// the right conversation in the dialogue box. What's said is in Story.
//
// It remembers what's already been shown (seen), so a scene plays once. Giving up after a lost battle
// never undoes that: a page picked up again shows one line instead of the whole page.
public class Director {
    private GamePanel gp;
    private HashSet<String> seen = new HashSet<String>();
    private Room entered;               // The room the player was in last frame (to notice walking into one)

    // What some of the actions below need, kept until the conversation is over (see dialogueDone)
    private String noticeText;          // "notice": the note to show...
    private int noticeTicks;            // ...and for how long
    private Monster fighting;           // "fight": the monster whose battle starts
    private SleepingBoss waking;        // "podBursts", "boulderWakes": the boss that wakes up
    private Whisperer whisperer;        // "whispererSolid"
    private Room opening;               // "officeOpens": the Principal's office
    private boolean remembered;         // "gateOpens", "theEnd": every clue was found

    public Director(GamePanel gp) {
        this.gp = gp;
    }

    // True if this scene has played: "intro", "floor3", "outside", "clue:4F-1"...
    public boolean seen(String scene) {
        return seen.contains(scene);
    }

    // True the first time it's asked about a scene, false every time after that
    private boolean firstTime(String scene) {
        if (seen.contains(scene)) return false;
        seen.add(scene);
        return true;
    }

    // Every scene played so far (for the saved game: see main.SaveGame)
    public ArrayList<String> scenes() {
        return new ArrayList<String>(seen);
    }

    // A scene played in a saved game: it won't play again
    public void remember(String scene) {
        seen.add(scene);
    }

    // ---------------------------------------------------------------- conversations

    // Opens a conversation in the dialogue box. When it's over, the action named `after` happens (see
    // dialogueDone); null for nothing. With nothing to show, the action happens straight away.
    private void play(Line[] lines, String after) {
        boolean opened = gp.dialogue.open(lines, after);
        if (!opened && after != null) dialogueDone(after);
    }

    // A conversation, then a note at the bottom of the screen for `ticks` frames
    private void playThenNotice(Line[] lines, String text, int ticks) {
        if (lines.length == 0) {
            gp.showNotice(text, ticks);      // Nothing to read first: the note straight away
            return;
        }
        noticeText = text;
        noticeTicks = ticks;
        play(lines, "notice");
    }

    // A conversation is over (the dialogue box tells us): what happens next
    public void dialogueDone(String action) {
        if (action.equals("notice")) {
            gp.showNotice(noticeText, noticeTicks);
        } else if (action.equals("fight")) {
            gp.beginBattle(fighting);
        } else if (action.equals("dropBlob")) {
            Sound.play("jump_scare");
            gp.world.firstFight.drop(gp.kai);   // It drops on him; landing starts its battle
        } else if (action.equals("podBursts")) {
            Sound.play("glass");                // The pod bursts: its glass shatters
            waking.wake();
        } else if (action.equals("boulderWakes")) {
            Sound.play("crumble", 0.6);         // The boulder stirs: stone cracking, bits falling off
            waking.wake();
        } else if (action.equals("whispererSolid")) {
            Sound.play("voice_choir");
            whisperer.solidify();
        } else if (action.equals("officeOpens")) {
            gp.kai.addKey(opening.lockedWith);
            gp.showNotice("The office door clicks open.");
            Sound.play("door");
        } else if (action.equals("stopWatching")) {
            gp.stopWatching();
        } else if (action.equals("gateOpens")) {
            Sound.play("door_big");             // The south gate swings open
            gp.dawn.begin(remembered);
            gp.showNotice(Story.gateOpen(remembered), 300);
        } else if (action.equals("theEnd")) {
            gp.end(remembered);
        } else if (action.equals("journal")) {
            gp.journal.open();                  // Back to the journal after reading a clue again
        } else {
            System.err.println("Unknown action after a conversation: " + action);
        }
    }

    // ---------------------------------------------------------------- what the player did

    // Every frame the world runs: the opening scene, and arriving somewhere for the first time
    public void update() {
        if (firstTime("intro")) {
            seen.add("floor4");
            entered = gp.currentRoom;
            play(Story.INTRO, null);
            return;
        }
        Room room = gp.currentRoom;
        boolean walkedIn = room != entered;
        entered = room;
        if (room.outdoors) {
            if (firstTime("outside")) {
                play(Story.OUTSIDE, null);
                return;
            }
            SubjectZero zero = gp.world.finalBoss;   // Walking right past it while it sleeps: a hint, once
            if (zero != null && zero.asleep() && near(zero, 3 * 32) && firstTime("breathing")) {
                gp.showNotice(Story.BREATHING, 240);
                Sound.play("voice_demon");       // Something breathing, under the heap
            }
        } else {
            inside(room, walkedIn);
        }
    }

    // Inside the building: the first time on a floor, in one of its rooms, in its boss's room; and the
    // first fight, the first time the player steps out of Room 404 into the hallway.
    // (Each piece is added to the same conversation.)
    private void inside(Room room, boolean walkedIn) {
        Floor f = room.floor;
        if (firstTime("floor" + f.number)) play(Story.arrive(f.number), null);
        if (!walkedIn) return;
        boolean hallway = f.indexOf(room) >= 0;          // A hallway screen or a stairwell
        if (!hallway && firstTime("room" + f.number)) play(Story.firstRoom(f.number), null);
        if (f.boss != null && room == f.boss.room && !f.boss.defeated && firstTime("bossRoom" + f.number)) {
            play(Story.bossRoom(f.number), null);
        }
        FirstBlob first = gp.world.firstFight;
        if (hallway && first != null && !first.defeated && first.room.floor == f) {
            if (firstTime("firstFight")) play(Story.FIRST_FIGHT, "dropBlob");
            else play(Story.FIRST_FIGHT_AGAIN, "dropBlob");
        }
    }

    // The player walked into a monster. A floor's boss says something first (once for each number of
    // clues found, so it reacts to what the player knows); then the battle starts.
    public void beforeBattle(Monster m) {
        fighting = m;
        if (m == gp.world.firstFight) {          // The blob has landed on him: the controls, the first time
            if (firstTime("firstFightLanded")) play(Story.FIRST_FIGHT_LANDED, "fight");
            else dialogueDone("fight");
            return;
        }
        if (m instanceof SleepingBoss && ((SleepingBoss) m).asleep()) {
            wakeUp((SleepingBoss) m);            // Still asleep: no battle yet
            return;
        }
        if (m instanceof Whisperer && ((Whisperer) m).intangible()) {
            atTheWhisperer((Whisperer) m);       // Still intangible: no battle yet
            return;
        }
        if (m.boss && m == m.room.floor.boss) {
            Floor f = m.room.floor;
            int found = 0;
            if (f.quest != null) found = f.quest.found(gp.kai.clues);
            if (firstTime("boss" + f.number + ":" + found)) play(Story.bossBefore(f.number, found), "fight");
            else dialogueDone("fight");
        } else {
            String name = m.enemy.name;       // Some monsters get a few words the first time they're met
            if (firstTime("meet:" + name)) play(Story.meeting(name), "fight");
            else dialogueDone("fight");
        }
    }

    // The player walked up to a sleeping boss (see SleepingBoss). Test Subject X bursts out of its pod
    // as soon as anyone comes near. The Brute, a boulder on the stairs, won't budge without both of the
    // janitor's missing pages; with both, Kai reads the logbook out to it, and it wakes. (Then walking
    // into it starts its battle, like any boss.)
    private void wakeUp(SleepingBoss boss) {
        waking = boss;
        if (!boss.needsClues) {
            if (firstTime("pod")) play(Story.POD, "podBursts");   // (The whole scene once)
            else play(Story.POD_AGAIN, "podBursts");
            return;
        }
        Quest q = boss.room.floor.quest;
        String notice = Story.boulderNotice(q.found(gp.kai.clues), q.clues.size());
        if (q.complete(gp.kai.clues)) {
            play(Story.RECITE, "boulderWakes");
        } else if (firstTime("boulder")) {
            playThenNotice(Story.BOULDER, notice, 240);
        } else {
            gp.showNotice(notice, 240);
        }
    }

    // The player walked up to the Whisperer while she's intangible (see Whisperer). Without the three
    // checkout cards she just keeps whispering blanks; with all three, Kai reads her the names, and she
    // turns solid (then walking into her starts her battle).
    private void atTheWhisperer(Whisperer w) {
        whisperer = w;
        Quest q = w.room.floor.quest;
        String notice = Story.whispererNotice(q.found(gp.kai.clues), q.clues.size());
        if (q.complete(gp.kai.clues)) {
            play(Story.NAMES, "whispererSolid");
        } else if (firstTime("whisperer")) {
            playThenNotice(Story.MUMBLING, notice, 240);
        } else {
            gp.showNotice(notice, 240);
        }
    }

    // The player walked up to the haze over Floor 3's way down (see Haze): it calls them back to the library
    public void hazeCalls(Floor f) {
        Sound.once("voice_ghost");
        String notice = Story.hazeNotice(f.quest.found(gp.kai.clues), f.quest.clues.size());
        if (firstTime("haze")) playThenNotice(Story.HAZE, notice, 240);
        else gp.showNotice(notice, 240);
    }

    // After a battle the player won (the monster is already marked defeated)
    public void afterWin(Monster m) {
        if (m == gp.world.firstFight) {
            String drop = randomDrop(m);       // (If he left the night log on the desk, he goes back for it)
            Line[] lines = Story.AFTER_FIRST_FIGHT_NO_LOG;
            if (seen("nightLog")) lines = Story.AFTER_FIRST_FIGHT;
            if (drop.isEmpty()) play(lines, null);
            else playThenNotice(lines, drop, 180);
        } else if (m.boss) {
            String notice = "The " + m.enemy.name + " falls. Something glints where it stood...";
            if (m.loot == null) notice = "The way down is clear.";      // (The Brute drops nothing)
            playThenNotice(Story.bossDown(m.room.floor.number), notice, GamePanel.NOTICE_TICKS);
        } else if (m.loot != null) {             // A monster carrying something (the Lab Assistant's keycard)
            gp.showNotice("The " + m.enemy.name + " falls. Something glints where it stood...");
        } else {
            String drop = randomDrop(m);         // An ordinary monster: it may drop an item
            if (!drop.isEmpty()) gp.showNotice(drop, 180);
        }
    }

    // An ordinary monster was beaten: most of the time (75% on Normal, 50% on Hard, see Settings) it
    // drops one random item, which goes straight into the player's supplies. Returns what to tell the
    // player ("The Bookworm dropped: +1 Red Pen"), or "" if it dropped nothing.
    public String randomDrop(Monster m) {
        if (Math.random() >= Settings.dropChance()) return "";
        Loot item;
        int pick = (int) (Math.random() * 4);
        if (pick == 0) item = new Loot("", "", 1, 0, 0, 0);        // First Aid Kit
        else if (pick == 1) item = new Loot("", "", 0, 1, 0, 0);   // Old Textbook
        else if (pick == 2) item = new Loot("", "", 0, 0, 1, 0);   // Red Pen
        else item = new Loot("", "", 0, 0, 0, 1);                  // Hall Pass
        gp.kai.addSupplies(item);
        return "The " + m.enemy.name + " dropped: " + item.supplies();
    }

    // The player tried a locked door. The Containment Lab needs its keycard (see Encounters): the first
    // time, a few words, and the locked note every time. The Principal's office opens once the floor's
    // three books are found: without them he won't see Kai; with them, he recites what he's learned,
    // and the door opens (he's given the "key", his appointment).
    public void doorLocked(Room room) {
        Sound.once("door_locked");               // (Once: this is asked every frame Kai stands at the door)
        String notice = room.lockedNote;
        if (room.opensWhenQuestDone) {
            Quest q = room.floor.quest;
            if (q.complete(gp.kai.clues)) {
                opening = room;
                play(Story.RECITAL, "officeOpens");
                return;
            }
            notice = Story.officeNotice(q.found(gp.kai.clues), q.clues.size());
        }
        if (firstTime("door:" + room.name)) playThenNotice(Story.doorLocked(room.name), notice, GamePanel.NOTICE_TICKS);
        else gp.showNotice(notice);
    }

    // The player tried the floor's way out (or down) without its key. The first time, Kai may say
    // something about it; the locked note shows every time.
    public void lockedOut(Floor f) {
        Sound.once("door_locked");
        if (firstTime("locked" + f.number)) playThenNotice(Story.lockedOut(f.number), f.lockedNote, GamePanel.NOTICE_TICKS);
        else gp.showNotice(f.lockedNote);
    }

    // Trying to go back inside once the fight in the quadrangle has started
    public void noWayBack() {
        Sound.once("door_locked");
        if (firstTime("noWayBack")) playThenNotice(Story.NO_WAY_BACK, Story.NO_WAY_BACK_NOTE, GamePanel.NOTICE_TICKS);
        else gp.showNotice(Story.NO_WAY_BACK_NOTE);
    }

    // The player lost a battle and gave up (or went down outside): the first time, a few words
    public void wokeUp(boolean outside) {
        String notice = Story.WAKE_INSIDE;
        if (outside) notice = Story.WAKE_OUTSIDE;
        if (firstTime("woke")) playThenNotice(Story.FIRST_WAKE, notice, GamePanel.NOTICE_TICKS);
        else gp.showNotice(notice);
    }

    // Outside, a Hollow Oak was felled (see LastStand). When the last one goes, Subject Zero wakes.
    // drop: what the tree dropped ("" if nothing, see randomDrop)
    public void treeFelled(int heal, int left, String drop) {
        if (left > 0) {
            int trees = gp.world.trees().size();
            Line[] words = Story.NOTHING;
            if (left == trees - 1 && firstTime("firstTree")) words = Story.FIRST_TREE;
            else if (left == trees / 2 && firstTime("halfTrees")) words = Story.HALF_THE_TREES;
            String notice = Story.treeFelled(heal, left);
            if (!drop.isEmpty()) notice += "\n" + drop;
            playThenNotice(words, notice, 240);
            return;
        }
        SubjectZero zero = gp.world.finalBoss;
        if (drop.isEmpty()) gp.showNotice(drop, 0);
        else gp.showNotice(drop, 180);
        gp.watch(zero.centreX(), zero.centreY() - 30);   // The camera goes over to it...
        Sound.play("thump");
        Sound.play("growl_deep");
        zero.rise();                                      // ...and it rises (then zeroRose)
    }

    // Subject Zero has risen (GamePanel tells us): its words, with the camera still on it, then the
    // camera goes back to the player and the fight starts
    public void zeroRose() {
        boolean calmed = gp.kai.keys.contains(SubjectZero.CALMING_ITEM);
        boolean readPage1 = gp.kai.clues.contains("2F-1");
        boolean readDay40 = gp.kai.clues.contains("2F-2");
        play(Story.awakening(allCluesFound(), calmed, readPage1, readDay40), "stopWatching");
    }

    // Hurt, Subject Zero calls up its saplings (see LastStand); Kai has something to say the first time
    public void saplingsCalled() {
        Sound.play("voice_roar");
        if (firstTime("saplings")) playThenNotice(Story.FIRST_SAPLINGS, Story.SAPLINGS, 180);
        else gp.showNotice(Story.SAPLINGS, 180);
    }

    // Subject Zero's roots crack the ground around the player for the first time
    public void groundCracks() {
        if (firstTime("roots")) play(Story.FIRST_ROOTS, null);
    }

    // Subject Zero is down: a few words, then the south gate opens and the sun comes up, and the
    // player walks out (see Dawn)
    public void zeroBeaten() {
        remembered = allCluesFound();
        play(Story.ending(remembered), "gateOpens");
    }

    // On the way to the gate: a thought, as the sun comes up
    public void dawnThought(boolean remembered) {
        play(Story.dawnThought(remembered), null);
    }

    // Out through the south gate: the last words, then the ending screen
    public void walkedOut(boolean remembered) {
        this.remembered = remembered;
        play(Story.departure(remembered), "theEnd");
    }

    // The player walked over a clue: read it, and take what's with it
    public void clueFound(Clue clue) {
        Sound.play("clue");
        Player p = gp.kai;
        p.addClue(clue.id);
        Records.clue(clue.id, clue.title, cluesInAll());   // (Kept for good, in the journal's records)
        p.addSupplies(clue.supplies);
        Line[] lines = Story.clueAgain(clue.title);
        if (firstTime("clue:" + clue.id)) lines = clue.pages;
        Quest q = clue.room.floor.quest;
        String notice = q.things + " found: " + q.found(p.clues) + " of " + q.clues.size() + ".";
        String supplies = clue.supplies.supplies();
        if (!supplies.isEmpty()) notice += "\nFound with it: " + supplies;
        playThenNotice(lines, notice, 300);
    }

    // The player picked up the janitor's night log from the teacher's desk in Room 404 (see NightLog)
    public void nightLogFound() {
        seen.add("nightLog");
        Sound.play("clue");
        play(Story.NIGHT_LOG, null);
    }

    // The player picked up what a boss dropped
    public void lootTaken(Monster m) {
        Sound.play("clue");
        String notice = "Found: " + m.loot.key;
        String supplies = m.loot.supplies();
        if (!supplies.isEmpty()) notice += "\n" + supplies;
        Line[] lines;
        if (m.boss) lines = Story.bossAfter(m.room.floor.number, m.loot.found, gp.kai.clues.contains("2F-2"));
        else lines = Story.found(m.enemy.name, m.loot.found);
        playThenNotice(lines, notice, 300);
    }

    // Reading a clue again from the journal (then back to the journal)
    public void reread(Clue clue) {
        play(clue.pages, "journal");
    }

    public int cluesFound() {
        int n = 0;
        ArrayList<Clue> all = Quests.all(gp.world);
        for (int i = 0; i < all.size(); i++) {
            if (gp.kai.clues.contains(all.get(i).id)) n++;
        }
        return n;
    }

    public int cluesInAll() {
        return Quests.all(gp.world).size();
    }

    public boolean allCluesFound() {
        return cluesFound() == cluesInAll();
    }

    private boolean near(Monster m, int distance) {
        double dx = gp.kai.solidArea.getCenterX() - m.solidArea.getCenterX();
        double dy = gp.kai.solidArea.getCenterY() - m.solidArea.getCenterY();
        return Math.sqrt(dx * dx + dy * dy) < distance;
    }
}
