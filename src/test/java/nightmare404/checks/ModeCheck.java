package nightmare404.checks;

import java.util.ArrayList;
import java.util.List;

import nightmare404.battle.BattleScreen;
import nightmare404.battle.LastStand;
import nightmare404.entity.Hunter;
import nightmare404.entity.Monster;
import nightmare404.entity.Player;
import nightmare404.entity.Sapling;
import nightmare404.entity.SubjectZero;
import nightmare404.entity.TreeMonster;
import nightmare404.main.GamePanel;
import nightmare404.main.Settings;
import nightmare404.world.Encounters;
import nightmare404.world.Floor;
import nightmare404.world.Room;

// The two difficulties (chosen after Start Game, see Settings.hard) and the exploding words:
//   Normal  the floors as they are; outside, fewer trees come alive, everything outside moves slower,
//           and a finishing word is often an exploding one
//   Hard    every monster has more health and hits harder, the word battles' turn timers are shorter,
//           focus runs out sooner, and outside is the full fight, with few exploding words
// An exploding word fells its monster and hits every other monster close by: damage, thrown back, reeling.
public class ModeCheck {
    static GamePanel gp; static Player p; static LastStand stand; static int fails = 0;

    static void check(String what, boolean ok) { System.out.println((ok ? "  ok   " : "  FAIL ") + what); if (!ok) fails++; }
    static void put(Room room, int col, int row) { gp.currentRoom = room; p.x = col * 32; p.y = row * 32; p.update(); }

    public static void main(String[] a) {
        System.out.println("1. Normal and Hard: the floors");
        Settings.hard = false;
        GamePanel normal = new GamePanel();
        Settings.hard = true;
        GamePanel hard = new GamePanel();
        Settings.hard = false;
        Monster brute = normal.world.floor4.boss, hardBrute = hard.world.floor4.boss;
        check("Normal leaves the monsters as they are; on Hard they have 30% more health (the Brute: "
                + brute.enemy.maxHp() + " -> " + hardBrute.enemy.maxHp() + ")",
                hardBrute.enemy.maxHp() == Math.round(brute.enemy.maxHp() * Settings.HARD_HEALTH));
        int hit = brute.enemy.attacks().get(0).damage(), hardHit = hardBrute.enemy.attacks().get(0).damage();
        check("...and hit 25% harder (" + hit + " -> " + hardHit + ")", hardHit == Math.round(hit * Settings.HARD_DAMAGE));
        int normalTime = BattleScreen.turnSeconds(brute.enemy);
        Settings.hard = true;
        int hardTime = BattleScreen.turnSeconds(hardBrute.enemy);
        Settings.hard = false;
        check("the word battle's turn timer is shorter on Hard (the Brute: " + normalTime + " s -> " + hardTime + " s)",
                hardTime < normalTime);
        check("running is " + Player.SPRINT_SPEED + " px a frame on both (faster than walking, " + Player.WALK_SPEED + ")",
                Player.SPRINT_SPEED > Player.WALK_SPEED);

        System.out.println("2. Normal and Hard: the quadrangle");
        check("Normal: " + normal.world.trees().size() + " trees come alive; Hard: " + hard.world.trees().size(),
                normal.world.trees().size() == Encounters.NORMAL_TREES && hard.world.trees().size() == 6);
        Settings.hard = true;
        double hardZero = SubjectZero.speed(hard.kai);
        int hardFocus = LastStand.focusMax();
        Settings.hard = false;
        check("Subject Zero is slower on Normal (" + SubjectZero.speed(normal.kai) + " px a frame, " + hardZero + " on Hard)",
                SubjectZero.speed(normal.kai) < hardZero);
        check("trees and saplings hunt at " + TreeMonster.NORMAL_HUNT_SPEED + " px a frame on Normal, "
                + TreeMonster.HUNT_SPEED + " on Hard", TreeMonster.NORMAL_HUNT_SPEED < TreeMonster.HUNT_SPEED
                && Sapling.NORMAL_HUNT_SPEED < Sapling.HUNT_SPEED);
        check("saplings come " + LastStand.NORMAL_SAPLINGS + " at a time on Normal, " + LastStand.SAPLINGS_PER_WAVE + " on Hard",
                LastStand.NORMAL_SAPLINGS < LastStand.SAPLINGS_PER_WAVE);
        check("focus lasts " + LastStand.focusMax() + " frames on Normal, " + hardFocus + " on Hard", hardFocus < LastStand.focusMax());
        check("exploding words: likely on Normal (" + normal.lastStand.explodeChance + "), rare on Hard ("
                + hard.lastStand.explodeChance + ")", normal.lastStand.explodeChance > hard.lastStand.explodeChance
                && hard.lastStand.explodeChance > 0);

        System.out.println("3. A tree hunting on Normal moves slower than on Hard");
        double normalStep = huntingStep(normal);
        Settings.hard = true;
        double hardStep = huntingStep(hard);
        Settings.hard = false;
        check("a hunting tree covers " + (int) normalStep + " px in 30 frames on Normal, " + (int) hardStep + " on Hard",
                normalStep > 0 && normalStep < hardStep);

        System.out.println("4. Exploding words");
        gp = new GamePanel(); p = gp.kai; stand = gp.lastStand;
        stand.explodeChance = 0;
        Hunter aim = goOutside();
        boolean any = false;
        for (int i = 0; i < 12 && !aim.defeated; i++) {
            freezeAll();
            any |= stand.exploding(aim);
            strike(aim);
        }
        check("with no chance of them, a tree is felled with no exploding word (felled: " + aim.defeated
                + ", " + stand.healthOf(aim) + " HP left, word " + stand.wordOf(aim) + ", in sight: " + stand.foesInView().contains(aim) + ")", aim.defeated && !any);
        stand.explodeChance = 1;
        List<Hunter> trees = new ArrayList<>();
        for (int i = 0; i < 1200 && trees.size() < 2; i++) { gp.update(); trees = hunting(); }
        check("two more trees are hunting (" + trees.size() + ")", trees.size() >= 2);
        aim = trees.get(0);
        Hunter near = trees.get(1);
        boolean early = false;
        for (int i = 0; i < 12 && !stand.exploding(aim) && !aim.defeated; i++) {
            freezeAll();
            early |= stand.healthOf(aim) > stand.wordOf(aim).length() * LastStand.DAMAGE_PER_LETTER && stand.exploding(aim);
            strike(aim);
        }
        check("a word that would finish the tree off is an exploding word (\"" + stand.wordOf(aim) + "\", "
                + stand.healthOf(aim) + " HP left), and only then", stand.exploding(aim) && !early);
        freezeAll();
        inSight(aim);
        near.x = aim.x + 40;                               // Another tree right beside it
        near.y = aim.y;
        near.stunned = 0;
        int nearHp = stand.healthOf(near);
        int ax = aim.centreX(), ay = aim.centreY();
        double before = Math.hypot(near.centreX() - ax, near.centreY() - ay);
        strikeHere(aim);
        double after = Math.hypot(near.centreX() - ax, near.centreY() - ay);
        check("it fells the tree and goes off", aim.defeated);
        check("the tree beside it takes " + LastStand.BLAST_DAMAGE + " damage (" + nearHp + " -> " + stand.healthOf(near) + ")",
                near.defeated || stand.healthOf(near) == nearHp - LastStand.BLAST_DAMAGE);
        check("...is thrown back from the blast (" + (int) before + " -> " + (int) after + " px away)", after > before);
        check("...and reels for a moment (" + near.stunned + " frames)", near.stunned > LastStand.BLAST_STUN / 2);

        System.out.println(fails == 0 ? "ALL PASSED" : fails + " FAILED");
        System.exit(fails == 0 ? 0 : 1);
    }

    // Out through the main entrance with every key, and wait for a tree to hunt; returns it
    static Hunter goOutside() {
        for (Monster m : gp.world.monsters) if (!m.room.outdoors) m.defeated = true;
        for (Floor f = gp.world.top; f != null; f = f.below) if (f.boss != null && f.boss.loot != null) { f.boss.lootTaken = true; p.keys.add(f.boss.loot.key()); }
        for (Floor f = gp.world.top; f != null; f = f.below) if (f.quest != null) for (var c : f.quest.clues) p.clues.add(c.id);
        Room hall = gp.world.floor1.find("Hallway (Principal's Office)");
        put(hall, 7, 10);
        gp.downPressed = true;
        for (int i = 0; i < 120 && !gp.currentRoom.outdoors; i++) gp.update();
        gp.downPressed = false;
        put(gp.world.quadrangle, 20, 14);                  // Out from behind the Book Barricade, onto open ground
        Hunter first = null;
        for (int i = 0; i < 900 && first == null; i++) {
            gp.update();
            for (Hunter h : hunting()) first = h;
        }
        return first;
    }

    // The trees hunting the player, in sight
    static List<Hunter> hunting() {
        List<Hunter> list = new ArrayList<>();
        for (TreeMonster t : gp.world.trees()) if (t.hunting() && stand.foesInView().contains(t)) list.add(t);
        return list;
    }

    // A Hall Pass: everything outside stands still while the test types
    static void freezeAll() {
        while (stand.frozen()) gp.update();
        p.items.hallPasses = Math.max(p.items.hallPasses, 1);
        stand.useItem(4);
        p.health = p.maxHealth;
    }

    // How far a hunting tree moves in 30 frames, in this game
    static double huntingStep(GamePanel game) {
        gp = game; p = gp.kai; stand = gp.lastStand;
        Hunter tree = goOutside();
        put(gp.world.quadrangle, 24, 12);                  // Somewhere open, away from it
        tree.stunned = 0;
        double before = Math.hypot(tree.centreX() - p.solidArea.getCenterX(), tree.centreY() - p.solidArea.getCenterY());
        for (int i = 0; i < 30; i++) gp.update();
        double after = Math.hypot(tree.centreX() - p.solidArea.getCenterX(), tree.centreY() - p.solidArea.getCenterY());
        return before - after;
    }

    // Stands the monster in plain sight, two and a half tiles to the player's right (nothing in between
    // can stop a strike that close), so the test's strikes land wherever the fight has got to
    static void inSight(Hunter h) {
        h.x = p.x + 80;
        h.y = p.y;
    }

    // Types the monster's word and waits for the strike to land
    static void strike(Hunter h) {
        inSight(h);
        strikeHere(h);
    }

    static void strikeHere(Hunter h) {
        while (stand.focus() < LastStand.FOCUS_MIN + 40) gp.update();
        if (!stand.focused()) stand.toggleFocus();
        String word = stand.wordOf(h);
        if (word == null) return;
        for (char c : word.toCharArray()) stand.type(c);
        stand.toggleFocus();
        for (int i = 0; i < 300 && stand.strikesInFlight() > 0; i++) gp.update();
    }
}
