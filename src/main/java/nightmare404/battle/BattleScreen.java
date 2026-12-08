package nightmare404.battle;

import java.io.InputStream;
import java.util.HashSet;
import java.util.Scanner;

import nightmare404.main.Settings;

// The word battle's rules: the numbers that decide how a fight goes, the dictionary of words the
// player can spell, and how much each letter is worth. The battle screen itself is BattlePanel; each
// monster is an EnemyDef in one of the *Enemies files (FourthFloorEnemies, LibraryEnemies,
// LaboratoryEnemies, LobbyEnemies), and each background is a Backdrop (ClassroomBackdrop, LabBackdrop...).
// The game opens a battle (GamePanel.openBattle) when the player touches a monster (see Monster).
public class BattleScreen {

    // ---- The player ----
    static final String HERO_NAME = "Kai";
    static final String HERO_SPRITE = "/characters/player/down_idle";       // The game's own player sprite
    static final String HERO_THINK_1 = "/characters/player/down_think_1";   // Attacking: hand coming up...
    static final String HERO_THINK_2 = "/characters/player/down_think_2";   // ...two fingers to his temple
    public static final int HERO_MAX_HP = 100;

    // ---- The floor bosses ----
    static final HashSet<String> BOSSES = new HashSet<String>();
    static {
        BOSSES.add("Brute");
        BOSSES.add("Whisperer");
        BOSSES.add("Test Subject X");
        BOSSES.add("Principal");
    }

    // ---- First aid kits (the healing item, bottom left) ----
    public static final int START_KITS = 3;
    public static final int KIT_HEAL = 30;

    // ---- Player damage ----
    static final double DAMAGE_PER_LETTER = 2.5;
    static final int HEAL_TILE_HP = 10;

    // ---- Items in the lockers (bottom left) ----
    // The player clicks an item during their turn to use one up (it doesn't cost the turn).
    // Using the same item more than once in a turn stacks, up to the MAX.
    static final int TEXTBOOK_DAMAGE = 18;        // Old Textbook: thrown at the monster, 18 damage straight away
    static final double RED_PEN_PER_USE = 0.25;   // Red Pen: the player's next attack does 25% more damage
    static final double RED_PEN_MAX = 1.00;       //   ...stacking up to +100% (double damage)
    static final int HALL_PASS_PER_USE = 50;      // Hall Pass: 50% chance to dodge the next enemy attack
    static final int HALL_PASS_MAX = 100;         //   ...stacking up to 100% (a sure dodge)

    // ---- The turn timer ----
    // The player has a limited time to make their move. When it runs out, the word they were spelling
    // is dropped and the monster takes its turn. Weak monsters give plenty of time, strong ones very
    // little: it goes by the monster's health, TURN_MOST seconds for 80 HP or less (the 4th floor's),
    // a second less for every 4 HP more, and never less than TURN_LEAST (the Principal).
    // The clock only runs on the player's turn (not while the monster attacks, nor with the menu open);
    // Shuffle and the items are free, so they don't stop it.
    // (It can be turned off on the main menu's Options: Settings.turnTimer.)
    static final int TURN_MOST = 45;
    static final int TURN_LEAST = 15;
    static final int TICKS_PER_SECOND = 62;      // The battle's clock ticks every 16 ms

    // The floor bosses were cut to 75% of their health (they were too tanky), but their clock still
    // goes by the old health, so it's as short as before: Brute 30s, Whisperer 25s, Subject X 23s,
    // the Principal 15s
    static final double BOSS_HEALTH = 0.75;

    // On Hard it's 20% shorter (Settings.HARD_TIMER), worked out from the monster's Normal health, so its
    // extra health on Hard doesn't cut the clock a second time.
    public static int turnSeconds(EnemyDef enemy) {
        int health = enemy.maxHp;
        if (Settings.hard) health = (int) Math.round(health / Settings.HARD_HEALTH);
        if (BOSSES.contains(enemy.name)) health = (int) Math.round(health / BOSS_HEALTH);   // (Their old health)
        int seconds = TURN_MOST - (health - 80) / 4;
        if (seconds > TURN_MOST) seconds = TURN_MOST;
        if (seconds < TURN_LEAST) seconds = TURN_LEAST;
        if (Settings.hard) seconds = (int) Math.round(seconds * Settings.HARD_TIMER);
        return seconds;
    }

    // =====================================================================================
    //  The dictionary and the letters
    // =====================================================================================

    static HashSet<String> dictionary;       // Every word the player can spell (read once, then kept)
    static boolean usingFallbackWords;       // words.txt couldn't be read: the small list below is used

    public static HashSet<String> dictionary() {
        if (dictionary != null) return dictionary;
        HashSet<String> words = new HashSet<String>();
        InputStream in = BattleScreen.class.getResourceAsStream("/battle/words.txt");
        if (in == null) {
            System.err.println("Could not find /battle/words.txt");
        } else {
            Scanner file = new Scanner(in, "UTF-8");
            while (file.hasNextLine()) {
                String w = file.nextLine().trim().toLowerCase();
                if (w.length() >= 3 && onlyLetters(w)) words.add(w);
            }
            file.close();
        }
        usingFallbackWords = words.size() < 1000;
        if (usingFallbackWords) {
            String[] spare = FALLBACK_WORDS.split(" ");
            for (int i = 0; i < spare.length; i++) words.add(spare[i]);
        }
        dictionary = words;
        return words;
    }

    // True if the word is only the letters a to z
    static boolean onlyLetters(String w) {
        for (int i = 0; i < w.length(); i++) {
            char c = w.charAt(i);
            if (c < 'a' || c > 'z') return false;
        }
        return true;
    }

    // A backup list, in case words.txt is missing
    static final String FALLBACK_WORDS = "and ant ape arm art ash bad bag bat bed bee big bit box boy bug bus cab can cap car cat cow cry cup cut "
            + "day den dig dog dot dry ear eat egg elf end eye fan far fat fig fin fit fly fog fox fun fur gas gem get gum gun hat hen hit hog "
            + "hop hot hug ice ink jam jar jet job jog joy key kid kit lab lap leg let lid lip log lot mad man map mat men mix mob mop mud mug "
            + "nap net new nod nut oak oar odd oil old one orb owl pan pat pen pet pie pig pin pit pot rag ram ran rat raw red rib rid rim rip rot "
            + "row rub rug run sad sat saw sea set sip sit six sky sob son sun tag tan tap tar tea ten tie tin tip toe ton top toy tub tug two "
            + "van wax web wet wig win wit yak yam yes zip zoo bark bear bell bird boat bone book cake coin cold door dust fire fish frog game "
            + "gate gold hand hero home iron king lamp leaf lion moon nest note rain ring road rock rose salt sand seed ship snow star stone "
            + "tale tree wand wind wing wolf word worm bread brain chest crown dream earth ghost giant grass heart horse light magic night "
            + "ocean paper plant queen quest river robot sword table tiger tower water witch dragon forest letter master monster planet "
            + "silver spider wizard";

    // The bag new letters are drawn from, with common letters in it more often ('q' becomes a "Qu" tile)
    static final String LETTER_BAG = "eeeeeeeeeeeeaaaaaaaaaiiiiiiiioooooooonnnnnnrrrrrrttttttllllssssssuuuuddddgggbbccmmppffhhvvwwyykjxqz";

    // How much a letter is worth: rare letters do more damage
    static double letterValue(char c) {
        switch (c) {
            case 'd':
            case 'g':
                return 1.25;
            case 'b':
            case 'c':
            case 'm':
            case 'p':
                return 1.5;
            case 'f':
            case 'h':
            case 'v':
            case 'w':
            case 'y':
                return 1.75;
            case 'k':
                return 2.0;
            case 'j':
            case 'x':
                return 2.75;
            case 'q':
            case 'z':
                return 3.0;
            default:
                return 1.0;
        }
    }

    static boolean isVowel(char c) {
        return "aeiou".indexOf(c) >= 0;
    }

    // =====================================================================================
    //  For the checks
    // =====================================================================================

    // A picture of a fight against this enemy, frames frames in, without opening a window
    public static java.awt.image.BufferedImage preview(EnemyDef enemy, int frames) {
        BattlePanel battle = new BattlePanel(null, enemy, HERO_MAX_HP, START_KITS, new Items(1, 1, 1));
        battle.setSize(BattlePanel.W, BattlePanel.H);
        for (int i = 0; i < frames; i++) battle.tick();
        java.awt.image.BufferedImage image = new java.awt.image.BufferedImage(BattlePanel.W, BattlePanel.H, java.awt.image.BufferedImage.TYPE_INT_RGB);
        java.awt.Graphics2D g = image.createGraphics();
        battle.paint(g);
        g.dispose();
        return image;
    }

    // A fight where the player does nothing for `seconds` seconds. Returns how many turns the monster
    // took meanwhile (it gets one every time the player's time runs out).
    public static int enemyTurnsWhileIdle(EnemyDef enemy, double seconds) {
        BattlePanel battle = new BattlePanel(null, enemy, HERO_MAX_HP, START_KITS, new Items());
        for (int i = 0; i < seconds * TICKS_PER_SECOND; i++) battle.tick();
        return battle.enemyTurns;
    }
}
