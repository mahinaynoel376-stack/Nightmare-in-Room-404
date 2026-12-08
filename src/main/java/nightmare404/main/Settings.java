package nightmare404.main;

import java.awt.GraphicsEnvironment;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

import nightmare404.battle.Attack;
import nightmare404.battle.EnemyDef;

// The choices on the main menu (see MainMenu). They last until the game is closed.
public final class Settings {
    // Where the game keeps its files (the saved game, see SaveGame, and the records, see Records): a
    // ".nightmare404" folder in the player's home folder (on Windows, Users/<name>/.nightmare404).
    // Not next to the game itself: a JAR can't be written into, and an installed EXE's folder usually
    // can't either, but everyone can write in their own home folder, so it works the same in Eclipse,
    // from the JAR and from the EXE. The checks run with no screen, and they get a folder of their own
    // in the temporary folder, so they never touch the player's real save or records.
    public static File dataFolder = GraphicsEnvironment.isHeadless()
            ? new File(System.getProperty("java.io.tmpdir"), "nightmare404-checks")
            : new File(System.getProperty("user.home"), ".nightmare404");
    // The difficulty, chosen after Start Game:
    //   Normal  the floors as they are. Outside, the monsters are slower, there are fewer of them, and a
    //           finishing word is often an EXPLODING word (see battle.LastStand).
    //   Hard    every monster has more health and hits harder (tougher()), every word battle's turn timer
    //           is shorter (see BattleScreen.turnSeconds), focus outside runs out sooner, and outside is
    //           the full fight, with only a small chance of exploding words.
    public static volatile boolean hard = false;

    public static final double HARD_HEALTH = 1.3;      // Hard: monsters have 30% more health...
    public static final double HARD_DAMAGE = 1.25;     // ...and hit 25% harder
    public static final double HARD_TIMER = 0.8;       // Hard: turn timers are 20% shorter
    public static final double DROP_CHANCE = 0.75;     // An ordinary monster beaten drops a random item 75% of the time...
    public static final double HARD_DROP_CHANCE = 0.50; // ...and 50% of the time on Hard

    // How likely a beaten ordinary monster is to drop an item, on this difficulty
    public static double dropChance() {
        if (hard) return HARD_DROP_CHANCE;
        return DROP_CHANCE;
    }

    // The monster as it is on this difficulty: unchanged on Normal; on Hard, more health and harder hits
    public static EnemyDef tougher(EnemyDef enemy) {
        if (!hard) return enemy;
        Attack[] attacks = new Attack[enemy.attacks.length];
        for (int i = 0; i < attacks.length; i++) {
            Attack a = enemy.attacks[i];
            int damage = (int) Math.round(a.damage * HARD_DAMAGE);
            attacks[i] = new Attack(a.name, damage, a.scratch, a.heal, a.weight, a.desc);
        }
        int health = (int) Math.round(enemy.maxHp * HARD_HEALTH);
        return new EnemyDef(enemy.name, enemy.sprite, health, enemy.room, enemy.notes, attacks, enemy.backdrop);
    }

    // The word battle's turn timer: a clock on each of the player's turns (see BattleScreen)
    public static volatile boolean turnTimer = true;

    // Flickering lights: the hallways' ceiling lights (see Lighting), the word battle's tube light,
    // and the main menu's. Off for anyone who finds flashing uncomfortable.
    public static volatile boolean flicker = true;

    // How loud the music and the sounds are, in percent (see audio.Music and audio.Sound). Options steps
    // each one down a quarter at a time, then back up to full from Off.
    public static volatile int musicVolume = 100;
    public static volatile int soundVolume = 100;

    // The next step down for a volume: 100, 75, 50, 25, Off, then 100 again
    public static int nextVolume(int percent) {
        return percent <= 0 ? 100 : Math.max(0, percent - 25);
    }

    // A volume as the Options show it: "75%", or "Off"
    public static String volumeText(int percent) {
        return percent <= 0 ? "Off" : percent + "%";
    }

    private Settings() { }
}
