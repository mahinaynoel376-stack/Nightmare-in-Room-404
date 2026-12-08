package nightmare404.battle;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RadialGradientPaint;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import java.awt.geom.CubicCurve2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.Random;

import javax.swing.JPanel;
import javax.swing.Timer;

import nightmare404.audio.Music;
import nightmare404.audio.Sound;
import nightmare404.main.GamePanel;
import nightmare404.main.Settings;
import nightmare404.ui.HealthBar;

// The word battle's screen: spell words from a 4 x 4 grid of letters to hurt the monster, while it
// hurts you back. The game shows it in its window when the player touches a monster (see
// GamePanel.openBattle), and it calls game.battleOver(...) when the fight is over.
// The rules' numbers (damage, items, the turn timer) are in BattleScreen.
public class BattlePanel extends JPanel implements ActionListener, KeyListener, MouseListener, MouseMotionListener {
    // ---- Sizes and places on the screen ----
    static final int W = 800, H = 600, TOP_H = 58, STAGE_BOTTOM = 290, FLOOR_TOP = 244;
    static final int TILE = 50, GAP = 4, GRID_X = 296, GRID_Y = 306;
    static final int HERO_X = 150, ENEMY_X = 650, FLOOR_Y = 276;
    static final Rectangle SCRAMBLE_BTN = new Rectangle(40, 540, 190, 46);
    static final Rectangle SHUFFLE_BTN = new Rectangle(235, 540, 56, 46);   // The small button between SCRAMBLE and ATTACK
    static final Rectangle ATTACK_BTN = new Rectangle(300, 534, 200, 56);
    static final Rectangle MENU_BTN = new Rectangle(570, 540, 190, 46);
    static final Rectangle KIT_BOX = new Rectangle(18, 304, 250, 64);
    static final Rectangle RESUME_BTN = new Rectangle(300, 262, 200, 44);
    static final Rectangle RESTART_BTN = new Rectangle(300, 318, 200, 44);
    static final Rectangle RETRY_BTN = new Rectangle(300, 306, 200, 46);
    static final Rectangle GIVEUP_BTN = new Rectangle(300, 362, 200, 46);
    static final Rectangle CONTINUE_BTN = new Rectangle(300, 318, 200, 46);
    static final int BAR_SCALE = 3;   // The health bars' pixel art, drawn 3 times its size

    // ---- Colours and fonts ----
    static final Color INK = new Color(34, 26, 20);
    static final Color PALE = new Color(206, 200, 184);
    static final Color BLOOD = new Color(170, 18, 22);
    static final Color CHALK = new Color(214, 220, 208);
    static final String MONO = Font.MONOSPACED;
    static final String SERIF = Font.SERIF;

    static final String[] ITEM_NAMES = { "Old Textbook", "Red Pen", "Hall Pass" };

    // ---- What the battle is doing ----
    // Most of the time it's the player's turn. After an attack, things happen one after another
    // (the letters fly, the monster winds up, it hits...): the battle is in one of these phases for
    // phaseTicks frames, and then phaseOver() moves it on to the next one.
    static final int PLAYER_TURN = 0;       // Waiting for the player
    static final int INTRO = 1;             // The fight has just begun
    static final int LETTERS_FLYING = 2;    // The player's word flies at the monster
    static final int ENEMY_WAITS = 3;       // A short pause before the monster's attack
    static final int ENEMY_LUNGES = 4;      // The monster winds up and lunges
    static final int ENEMY_RECOVERS = 5;    // The monster's attack has landed
    static final int FOE_FALLING = 6;       // The monster collapses...
    static final int FOE_GONE = 7;          // ...and is gone
    static final int HERO_FALLING = 8;      // The player has lost
    int phase = PLAYER_TURN;
    int phaseTicks;

    GamePanel game;            // The game to go back to (null in a preview)
    EnemyDef enemy;
    int startHp;               // The player's health and kits when the fight began (Try Again puts them back)
    int startKits;
    HashSet<String> dict = BattleScreen.dictionary();
    Random rng = new Random();
    Random fx = new Random();  // Random numbers for the looks only
    LetterTile[] grid = new LetterTile[16];
    ArrayList<Integer> word = new ArrayList<Integer>();   // The tiles of the word being spelled, in order
    Fighter hero = new Fighter();
    Fighter foe = new Fighter();
    int kits;
    Items items;
    int[] startItems;          // Item counts when the fight began (Try Again puts them back)
    int pensActive;            // Red Pens used this turn, waiting to take effect
    int passesActive;          // Hall Passes used this turn

    // The attack on its way: what it will do when the letters land
    ArrayList<Integer> usedTiles = new ArrayList<Integer>();
    int attackLength;
    int attackDamage;
    int attackHeal;
    Attack nextAttack;         // The monster's attack on its way

    String banner = "";
    int bannerLife;
    int bannerMax = 1;
    ArrayList<FloatText> floats = new ArrayList<FloatText>();
    ArrayList<FlyTile> flying = new ArrayList<FlyTile>();
    double flyT = -1;          // How far the flying letters have got: 0 to 1 (-1 = none flying)
    boolean menuOpen;
    boolean lost;
    boolean won;
    boolean finished;
    int turnTicks;             // How long the player's turn lasts (see BattleScreen.turnSeconds)...
    int turnLeft;              // ...and how much of it is left
    int enemyTurns;            // How many turns the monster has taken (for the checks)
    Point mouse = new Point(-1, -1);
    long ticks;                // Frames since the battle began
    Timer timer;

    // Atmosphere
    double light = 1;          // The flickering ceiling light: 1 = on, less = dimmed
    int flickerTicks;
    double[][] dust = new double[34][];   // Each speck: x, y, size, speed, phase


    public BattlePanel(GamePanel game, EnemyDef enemy, int heroHp, int kits, Items items) {
        this.game = game;
        this.enemy = enemy;
        this.turnTicks = BattleScreen.turnSeconds(enemy) * BattleScreen.TICKS_PER_SECOND;
        this.startHp = Math.max(1, Math.min(BattleScreen.HERO_MAX_HP, heroHp));
        this.startKits = Math.max(0, kits);
        if (items == null) items = new Items();
        this.items = items;
        startItems = new int[] { items.textbooks, items.redPens, items.hallPasses };
        setPreferredSize(new Dimension(W, H));
        setBackground(Color.BLACK);
        setFocusable(true);
        for (int i = 0; i < dust.length; i++) {
            double x = fx.nextInt(W);
            double y = TOP_H + fx.nextInt(STAGE_BOTTOM - TOP_H);
            double size = 1.5 + fx.nextDouble() * 2;
            double speed = 0.05 + fx.nextDouble() * 0.15;
            double wobble = fx.nextDouble() * 6;
            dust[i] = new double[] { x, y, size, speed, wobble };
        }
        addKeyListener(this);
        addMouseListener(this);
        addMouseMotionListener(this);
        timer = new Timer(16, this);
        resetFight();
    }

    // Starts the battle's clock. Call it once the panel is in the window.
    public void start() {
        timer.start();
        requestFocusInWindow();
    }

    // The timer: one frame
    public void actionPerformed(ActionEvent e) {
        tick();
        repaint();
    }

    void resetFight() {
        phase = PLAYER_TURN;
        flying.clear();
        flyT = -1;
        floats.clear();
        bannerLife = 0;
        menuOpen = false;
        lost = false;
        won = false;
        hero.max = BattleScreen.HERO_MAX_HP;
        hero.reset(startHp);
        foe.max = enemy.maxHp;
        foe.reset(enemy.maxHp);
        kits = startKits;
        items.textbooks = startItems[0];
        items.redPens = startItems[1];
        items.hallPasses = startItems[2];
        pensActive = 0;
        passesActive = 0;
        turnLeft = turnTicks;
        word.clear();
        for (int i = 0; i < 16; i++) newTile(i);
        fixVowels(allIndices());
        showBanner("The " + enemy.name + " won't let you leave.", 110);
        Sound.voice(enemy.name);       // Each monster has a voice of its own (see audio.Sound)
        if (BattleScreen.usingFallbackWords) showBanner("words.txt not found - using a small word list", 160);
        setPhase(INTRO, 50);
    }

    void finish() {
        if (finished) return;
        finished = true;
        timer.stop();
        Music.heartbeat(false);
        int heroHp = 0;
        if (won) heroHp = hero.hp;
        if (game != null) game.battleOver(won, heroHp, kits);
    }

    // ---------------------------------------------------------------- timing

    void setPhase(int newPhase, int ticks) {
        phase = newPhase;
        phaseTicks = ticks;
    }

    // Something is happening (an attack, the monster's turn...): the player has to wait
    boolean busy() {
        return phase != PLAYER_TURN;
    }

    boolean canAct() {
        return !busy() && !menuOpen && !lost && !won;
    }

    // The current phase is over: on to the next one
    void phaseOver() {
        switch (phase) {
            case INTRO:
                phase = PLAYER_TURN;
                break;
            case LETTERS_FLYING:
                phase = PLAYER_TURN;
                impact();             // (Starts the monster's turn, or its end)
                break;
            case ENEMY_WAITS:
                for (int i = 0; i < 16; i++) {
                    if (grid[i].scratched > 0) grid[i].scratched--;
                }
                showBanner("The " + enemy.name + " uses " + nextAttack.name + "!", 80);
                Sound.voice(enemy.name);
                foe.lunge = 18;
                foe.attackPose = 40;
                setPhase(ENEMY_LUNGES, 18);
                break;
            case ENEMY_LUNGES:
                enemyHits(nextAttack);
                setPhase(ENEMY_RECOVERS, 40);
                break;
            case ENEMY_RECOVERS:
                phase = PLAYER_TURN;
                if (hero.hp <= 0) heroDefeated();
                else turnLeft = turnTicks;     // The player's turn again: a fresh clock
                break;
            case FOE_FALLING:
                showBanner("The " + enemy.name + " collapses into the dark...", 120);
                // Won: a dark orchestral sting; a floor's boss gets the longer one
                if (BattleScreen.BOSSES.contains(enemy.name)) Sound.play("win_boss");
                else Sound.play("win");
                setPhase(FOE_GONE, 120);
                break;
            case FOE_GONE:
                phase = PLAYER_TURN;
                won = true;
                break;
            case HERO_FALLING:
                phase = PLAYER_TURN;
                lost = true;
                break;
        }
    }

    void showBanner(String text, int life) {
        banner = text;
        bannerLife = life;
        bannerMax = life;
    }

    void addFloat(double x, double y, String text, Color c) {
        floats.add(new FloatText(x, y, text, c));
    }

    void hurt(Fighter f, int damage) {
        f.hp = Math.max(0, f.hp - damage);
        f.shake = 26;
        f.flash = 14;
    }

    void heal(Fighter f, int amount, double x, double y) {
        int h = Math.min(amount, f.max - f.hp);
        if (h <= 0) return;
        f.hp += h;
        addFloat(x, y, "+" + h, new Color(130, 210, 120));
    }

    void tick() {
        ticks++;
        if (menuOpen) return;
        if (phase != PLAYER_TURN) {
            phaseTicks--;
            if (phaseTicks <= 0) phaseOver();
        }
        if (Settings.turnTimer && canAct()) {        // The player's clock runs on their turn
            turnLeft--;
            if (turnLeft <= 0) timeUp();
        }
        // The clock ticks through the last five seconds of the turn
        int second = BattleScreen.TICKS_PER_SECOND;
        if (Settings.turnTimer && canAct() && turnLeft <= 5 * second && turnLeft % second == 0) {
            Sound.play("tick");
        }
        boolean lowHealth = !won && !lost && hero.hp > 0 && hero.hp * 4 <= hero.max;
        Music.heartbeat(lowHealth);                  // Low on health: a heartbeat
        animate(hero);
        animate(foe);
        for (int i = 0; i < 16; i++) {
            grid[i].drop = Math.max(0, grid[i].drop - 0.07);
            if (grid[i].sparkle > 0) grid[i].sparkle--;
        }
        if (flyT >= 0 && flyT < 1) flyT = Math.min(1, flyT + 1 / 30.0);
        if (bannerLife > 0) bannerLife--;
        for (int i = floats.size() - 1; i >= 0; i--) {     // (Backwards, so removing one doesn't skip the next)
            FloatText f = floats.get(i);
            f.y -= 0.7;
            f.life--;
            if (f.life <= 0) floats.remove(i);
        }
        // The ceiling light flickers: it dims every few frames for a while, then comes back
        if (!Settings.flicker) {
            light = 1;
        } else if (flickerTicks > 0) {
            flickerTicks--;
            if (flickerTicks % 5 == 0) {
                if (fx.nextBoolean()) light = 0.45 + fx.nextDouble() * 0.3;
                else light = 1;
            }
            if (flickerTicks == 0) light = 1;
        } else if (fx.nextInt(480) == 0) {
            flickerTicks = 20 + fx.nextInt(40);
        }
        for (int i = 0; i < dust.length; i++) {
            double[] d = dust[i];
            d[0] += Math.sin(ticks / 70.0 + d[4]) * 0.25;
            d[1] += d[3];
            if (d[1] > STAGE_BOTTOM) {
                d[1] = TOP_H;
                d[0] = fx.nextInt(W);
            }
        }
    }

    // One frame of a fighter's animations
    void animate(Fighter f) {
        if (f.shake > 0) f.shake--;
        if (f.lunge > 0) f.lunge--;
        if (f.flash > 0) f.flash--;
        if (f.attackPose > 0) f.attackPose--;
        f.enter = Math.max(0, f.enter - 1 / 40.0);
        if (f.dying) f.fade = Math.min(1, f.fade + 1 / 50.0);
        double rate = Math.max(0.3, f.max / 110.0);
        if (f.shown > f.hp) f.shown = Math.max(f.hp, f.shown - rate * 2);
        else f.shown = Math.min(f.hp, f.shown + rate);
    }

    // ---------------------------------------------------------------- letter grid

    ArrayList<Integer> allIndices() {
        ArrayList<Integer> all = new ArrayList<Integer>();
        for (int i = 0; i < 16; i++) all.add(i);
        return all;
    }

    void newTile(int i) {
        String bag = BattleScreen.LETTER_BAG;
        char c = bag.charAt(rng.nextInt(bag.length()));
        // Keep hard letters rare: at most one of q, z, x and j on the board
        if ("qzxj".indexOf(c) >= 0) {
            for (int j = 0; j < 16; j++) {
                LetterTile t = grid[j];
                if (t != null && j != i && "qzxj".indexOf(t.ch) >= 0) {
                    c = "etaoinsr".charAt(rng.nextInt(8));
                    break;
                }
            }
        }
        grid[i] = new LetterTile(c, fx.nextInt());
    }

    // Makes sure the board has at least 5 vowels, changing only the given (new) tiles
    void fixVowels(ArrayList<Integer> candidates) {
        ArrayList<Integer> c = new ArrayList<Integer>(candidates);
        Collections.shuffle(c, rng);
        int vowels = 0;
        for (int i = 0; i < 16; i++) {
            if (BattleScreen.isVowel(grid[i].ch)) vowels++;
        }
        for (int k = 0; k < c.size(); k++) {
            if (vowels >= 5) break;
            LetterTile t = grid[c.get(k)];
            if (!BattleScreen.isVowel(t.ch) && t.kind == LetterTile.NORMAL && t.scratched == 0) {
                t.ch = "aaeeeiioou".charAt(rng.nextInt(10));
                vowels++;
            }
        }
    }

    Rectangle tileRect(int i) {
        return new Rectangle(GRID_X + (i % 4) * (TILE + GAP), GRID_Y + (i / 4) * (TILE + GAP), TILE, TILE);
    }

    double wordTileSize() {
        return Math.min(46, 560.0 / Math.max(1, word.size()) - 4);
    }

    // Where the word's pos-th letter is shown, above the letters
    Rectangle2D wordTileRect(int pos) {
        double s = wordTileSize();
        double spacing = s + 4;
        double total = word.size() * spacing - 4;
        return new Rectangle2D.Double(400 - total / 2 + pos * spacing, 92, s, s);
    }

    void select(int i) {
        LetterTile t = grid[i];
        if (t.selected || t.scratched > 0 || word.size() >= 16) return;
        t.selected = true;
        word.add(i);
        Sound.play("key");
    }

    // Takes the letter at position pos back out of the word
    void unselect(int pos) {
        int i = word.get(pos);
        word.remove(pos);
        grid[i].selected = false;
        Sound.play("key", 0.6);
    }

    void clearWord() {
        for (int k = 0; k < word.size(); k++) grid[word.get(k)].selected = false;
        word.clear();
    }

    String currentWord() {
        String w = "";
        for (int k = 0; k < word.size(); k++) w += grid[word.get(k)].letters();
        return w;
    }

    boolean wordValid() {
        String w = currentWord();
        return w.length() >= 3 && dict.contains(w);
    }

    // How much damage the current word does, in HP
    int damage() {
        double sum = 0;
        boolean gold = false;
        boolean crystal = false;
        for (int k = 0; k < word.size(); k++) {
            LetterTile t = grid[word.get(k)];
            sum += BattleScreen.letterValue(t.ch);
            if (t.kind == LetterTile.GOLD) gold = true;
            if (t.kind == LetterTile.CRYSTAL) crystal = true;
        }
        // Longer words do much more damage
        int length = currentWord().length();
        double times;
        if (length <= 3) times = 1.0;
        else if (length == 4) times = 1.25;
        else if (length == 5) times = 1.6;
        else if (length == 6) times = 2.0;
        else if (length == 7) times = 2.5;
        else if (length == 8) times = 3.0;
        else times = 3.5;
        double d = sum * times * BattleScreen.DAMAGE_PER_LETTER;
        if (crystal) d *= 2;
        else if (gold) d *= 1.5;
        d *= 1 + boostNow();     // Red Pens used this turn
        return Math.max(1, (int) Math.round(d));
    }

    // ---------------------------------------------------------------- player actions

    void attack() {
        if (canAct() && !word.isEmpty() && !wordValid()) Sound.play("wrong");   // Not a word
        if (!canAct() || !wordValid()) return;
        Sound.play("whoosh");                // The letters fly at the monster
        attackDamage = damage();
        pensActive = 0;                      // The Red Pen boost is spent on this attack
        int greens = 0;
        for (int k = 0; k < word.size(); k++) {
            if (grid[word.get(k)].kind == LetterTile.GREEN) greens++;
        }
        attackHeal = greens * BattleScreen.HEAL_TILE_HP;
        attackLength = currentWord().length();
        flying.clear();
        for (int p = 0; p < word.size(); p++) {
            Rectangle2D r = wordTileRect(p);
            LetterTile t = grid[word.get(p)];
            flying.add(new FlyTile(t.label(), t.kind, t.seed, r.getX(), r.getY(), r.getWidth()));
        }
        usedTiles = new ArrayList<Integer>(word);
        word.clear();
        hero.lunge = 18;
        hero.attackPose = 40;
        flyT = 0;
        setPhase(LETTERS_FLYING, 32);
    }

    // The letters hit the monster
    void impact() {
        flying.clear();
        flyT = -1;
        hurt(foe, attackDamage);
        if (attackLength >= 6) Sound.play("impact_big");   // A long word lands harder
        else Sound.play("punch");
        addFloat(ENEMY_X - 20, 150, "-" + attackDamage, new Color(235, 50, 40));
        if (attackHeal > 0) heal(hero, attackHeal, HERO_X - 20, 140);
        for (int k = 0; k < usedTiles.size(); k++) newTile(usedTiles.get(k));
        // A long word leaves a bonus tile in one of the new letters
        int bonus = usedTiles.get(rng.nextInt(usedTiles.size()));
        int kind = LetterTile.NORMAL;
        if (attackLength >= 7) kind = LetterTile.CRYSTAL;
        else if (attackLength == 6) kind = LetterTile.GOLD;
        else if (attackLength == 5) kind = LetterTile.GREEN;
        if (kind != LetterTile.NORMAL) {
            grid[bonus].kind = kind;
            grid[bonus].sparkle = 60;
        }
        fixVowels(usedTiles);
        if (foe.hp <= 0) enemyDefeated();
        else enemyTurn();
    }

    // Moves the letters into a new order (same letters: it doesn't cost the turn)
    void shuffle() {
        if (!canAct()) return;
        ArrayList<Integer> spots = new ArrayList<Integer>();
        for (int i = 0; i < 16; i++) {
            if (!grid[i].selected) spots.add(i);   // Letters already in your word stay in it
        }
        if (spots.size() < 2) return;
        ArrayList<LetterTile> tiles = new ArrayList<LetterTile>();
        for (int k = 0; k < spots.size(); k++) tiles.add(grid[spots.get(k)]);
        ArrayList<LetterTile> before = new ArrayList<LetterTile>(tiles);
        int tries = 0;
        while (tries < 5 && tiles.equals(before)) {     // (Shuffled into the same order: again)
            Collections.shuffle(tiles, fx);
            tries++;
        }
        for (int k = 0; k < spots.size(); k++) {
            grid[spots.get(k)] = tiles.get(k);
            tiles.get(k).drop = 0.5;   // A little drop-in animation
        }
        Sound.type();
    }

    // New letters for all of them, but it costs the turn
    void scramble() {
        if (!canAct()) return;
        clearWord();
        ArrayList<Integer> changed = new ArrayList<Integer>();
        for (int i = 0; i < 16; i++) {
            if (grid[i].scratched > 0) continue;
            int kind = grid[i].kind;
            newTile(i);
            grid[i].kind = kind;
            changed.add(i);
        }
        fixVowels(changed);
        Sound.play("whoosh");
        showBanner("Your letters shift and rearrange...", 60);
        enemyTurn();
    }

    // The player's time ran out: the word they were spelling is dropped, and the monster attacks
    void timeUp() {
        clearWord();
        Sound.play("times_up");
        showBanner("Too slow! The " + enemy.name + " doesn't wait.", 60);
        addFloat(HERO_X - 45, 120, "Time's up!", new Color(235, 170, 60));
        enemyTurn();
    }

    void useKit() {
        if (!canAct()) return;
        if (kits == 0) {
            showBanner("No first aid kits left.", 70);
            return;
        }
        if (hero.hp == hero.max) {
            showBanner("You're not hurt.", 70);
            return;
        }
        kits--;
        heal(hero, BattleScreen.KIT_HEAL, HERO_X - 20, 140);
        showBanner(BattleScreen.HERO_NAME + " patches up with a first aid kit.", 70);
    }

    // ---------------------------------------------------------------- enemy

    // Picks one of the monster's attacks at random; one with a bigger weight is picked more often
    Attack pickAttack() {
        int total = 0;
        for (int i = 0; i < enemy.attacks.length; i++) total += enemy.attacks[i].weight;
        int roll = rng.nextInt(Math.max(1, total));
        for (int i = 0; i < enemy.attacks.length; i++) {
            roll -= enemy.attacks[i].weight;
            if (roll < 0) return enemy.attacks[i];
        }
        return enemy.attacks[0];
    }

    void enemyTurn() {
        enemyTurns++;
        nextAttack = pickAttack();
        setPhase(ENEMY_WAITS, 28);
    }

    int enemyDamage(Attack a) {
        return Math.max(0, a.damage);
    }

    void enemyHits(Attack a) {
        int dodge = dodgeNow();            // Hall Passes used this turn
        int damage = enemyDamage(a);
        passesActive = 0;                  // They're spent on this attack
        if (rng.nextInt(100) < dodge) {
            addFloat(HERO_X - 50, 140, "Dodged!", PALE);
            Sound.play("whoosh");
            return;
        }
        if (damage > 0) {
            hurt(hero, damage);
            Sound.play("impact");
            Sound.play("grunt");
            addFloat(HERO_X - 20, 140, "-" + damage, new Color(235, 50, 40));
        }
        if (a.scratch > 0) {               // Scratches out some of the letters for 2 turns
            ArrayList<Integer> c = new ArrayList<Integer>();
            for (int i = 0; i < 16; i++) {
                if (grid[i].scratched == 0) c.add(i);
            }
            Collections.shuffle(c, rng);
            for (int j = 0; j < Math.min(a.scratch, c.size()); j++) grid[c.get(j)].scratched = 2;
        }
        if (a.heal > 0) heal(foe, a.heal, ENEMY_X - 20, 150);
    }

    void enemyDefeated() {
        foe.dying = true;
        // It collapses. The Brute, made of stone, crumbles to pieces.
        if (enemy.name.equals("Brute")) Sound.play("crumble");
        else Sound.play("thump");
        setPhase(FOE_FALLING, 20);
    }

    void heroDefeated() {
        hero.dying = true;
        Sound.play("slowdown");
        showBanner("Everything goes dark...", 120);
        setPhase(HERO_FALLING, 80);
    }

    // ---------------------------------------------------------------- input

    public void keyPressed(KeyEvent e) {
        int code = e.getKeyCode();
        if (menuOpen) {
            if (code == KeyEvent.VK_ESCAPE) menuOpen = false;
            return;
        }
        if (won) {
            if (code == KeyEvent.VK_ENTER) finish();
            return;
        }
        if (lost) {
            if (code == KeyEvent.VK_ENTER) resetFight();
            return;
        }
        if (code == KeyEvent.VK_ESCAPE) {
            if (!word.isEmpty()) clearWord();
            else menuOpen = true;
            return;
        }
        if (!canAct()) return;
        if (code == KeyEvent.VK_ENTER) {
            attack();
        } else if (code == KeyEvent.VK_SPACE) {
            shuffle();
        } else if (code == KeyEvent.VK_BACK_SPACE) {
            if (!word.isEmpty()) unselect(word.size() - 1);
        } else {
            typeLetter(Character.toLowerCase(e.getKeyChar()));
        }
    }

    // A letter typed: picks the first free tile with that letter
    void typeLetter(char c) {
        if (c < 'a' || c > 'z') return;
        if (c == 'u' && !word.isEmpty() && grid[word.get(word.size() - 1)].ch == 'q') return;   // "Qu" already has the u
        for (int i = 0; i < 16; i++) {
            if (grid[i].ch == c && !grid[i].selected && grid[i].scratched == 0) {
                select(i);
                return;
            }
        }
    }

    public void keyReleased(KeyEvent e) {
    }

    public void keyTyped(KeyEvent e) {
    }

    public void mouseMoved(MouseEvent e) {
        mouse = e.getPoint();
    }

    public void mouseDragged(MouseEvent e) {
    }

    public void mouseExited(MouseEvent e) {
        mouse = new Point(-1, -1);
    }

    public void mouseEntered(MouseEvent e) {
    }

    public void mouseClicked(MouseEvent e) {
    }

    public void mouseReleased(MouseEvent e) {
    }

    public void mousePressed(MouseEvent e) {
        requestFocusInWindow();
        Point p = e.getPoint();
        if (won) {
            if (CONTINUE_BTN.contains(p)) finish();
            return;
        }
        if (lost) {
            if (RETRY_BTN.contains(p)) resetFight();
            else if (GIVEUP_BTN.contains(p)) finish();
            return;
        }
        if (menuOpen) {
            if (RESUME_BTN.contains(p)) menuOpen = false;
            else if (RESTART_BTN.contains(p)) resetFight();
            return;
        }
        if (MENU_BTN.contains(p)) {
            menuOpen = true;
            return;
        }
        if (!canAct()) return;
        for (int i = 0; i < 3; i++) {
            if (itemRect(i).contains(p)) {
                useItem(i);
                return;
            }
        }
        for (int i = 0; i < 16; i++) {
            if (tileRect(i).contains(p)) {
                if (grid[i].selected) unselect(word.indexOf(i));
                else select(i);
                return;
            }
        }
        for (int pos = 0; pos < word.size(); pos++) {
            if (wordTileRect(pos).contains(p)) {
                unselect(pos);
                return;
            }
        }
        if (ATTACK_BTN.contains(p)) attack();
        else if (SCRAMBLE_BTN.contains(p)) scramble();
        else if (SHUFFLE_BTN.contains(p)) shuffle();
        else if (KIT_BOX.contains(p)) useKit();
    }

    // ---------------------------------------------------------------- items

    int itemCount(int i) {
        if (i == 0) return items.textbooks;
        if (i == 1) return items.redPens;
        return items.hallPasses;
    }

    static long percent(double fraction) {
        return Math.round(fraction * 100);
    }

    // How strong the items used this turn are (more uses = stronger, up to the MAX in BattleScreen)
    double boostNow() {
        return Math.min(BattleScreen.RED_PEN_MAX, pensActive * BattleScreen.RED_PEN_PER_USE);
    }

    int dodgeNow() {
        return Math.min(BattleScreen.HALL_PASS_MAX, passesActive * BattleScreen.HALL_PASS_PER_USE);
    }

    // Clicking a locker item uses one up. The textbook is thrown straight away; the pen takes effect on
    // the player's next attack, the pass on the monster's.
    void useItem(int i) {
        if (itemCount(i) <= 0) {
            showBanner("You don't have a " + ITEM_NAMES[i] + ".", 70);
            return;
        }
        boolean maxed = false;
        if (i == 1) maxed = boostNow() >= BattleScreen.RED_PEN_MAX;
        if (i == 2) maxed = dodgeNow() >= BattleScreen.HALL_PASS_MAX;
        if (maxed) {
            showBanner("Using another won't help any more this turn.", 70);
            return;
        }
        if (i == 0) {
            throwTextbook();
        } else if (i == 1) {
            items.redPens--;
            pensActive++;
            showBanner("Red Pen ready: your next attack does +" + percent(boostNow()) + "% damage.", 100);
        } else {
            items.hallPasses--;
            passesActive++;
            showBanner("Hall Pass ready: " + dodgeNow() + "% chance to dodge the next attack.", 100);
        }
    }

    // The Old Textbook: thrown at the monster, for TEXTBOOK_DAMAGE straight away
    void throwTextbook() {
        items.textbooks--;
        hero.lunge = 18;
        hero.attackPose = 30;
        hurt(foe, BattleScreen.TEXTBOOK_DAMAGE);
        Sound.play("punch");
        addFloat(ENEMY_X - 20, 150, "-" + BattleScreen.TEXTBOOK_DAMAGE, new Color(235, 50, 40));
        showBanner(BattleScreen.HERO_NAME + " hurls the textbook at the " + enemy.name + "!", 90);
        if (foe.hp <= 0) enemyDefeated();
    }

    String itemTooltip(int i) {
        String effect;
        if (i == 0) {
            effect = "Click to throw one at the monster: " + BattleScreen.TEXTBOOK_DAMAGE + " damage, straight away.";
        } else if (i == 1) {
            effect = "Click to use one: your next attack does " + percent(BattleScreen.RED_PEN_PER_USE)
                    + "% more damage (stacks up to +" + percent(BattleScreen.RED_PEN_MAX) + "%).";
        } else {
            effect = "Click to use one: " + BattleScreen.HALL_PASS_PER_USE + "% chance to dodge the next enemy attack (stacks up to "
                    + BattleScreen.HALL_PASS_MAX + "%).";
        }
        String active = "";
        if (i == 1 && pensActive > 0) active = " Active now: +" + percent(boostNow()) + "%.";
        if (i == 2 && passesActive > 0) active = " Active now: " + dodgeNow() + "% dodge.";
        String noneLeft = "";
        if (itemCount(i) == 0) noneLeft = "None left. ";
        return noneLeft + effect + active + " Doesn't cost your turn.";
    }

    Rectangle itemRect(int i) {
        return new Rectangle(20 + i * 84, 378, 78, 142);
    }

    Rectangle attackRect(int i) {
        return new Rectangle(556, 332 + i * 26, 222, 26);
    }

    // ---------------------------------------------------------------- drawing

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);

        drawRoom(g);
        drawFighter(g, hero, true);
        drawFighter(g, foe, false);
        drawAtmosphere(g);
        drawTurnTimer(g);
        drawTopBar(g);
        drawWord(g);
        drawBanner(g);
        drawFloats(g);
        drawBottom(g);
        drawGrid(g);
        drawButtons(g);
        drawTooltip(g);
        if (won) drawWon(g);
        if (lost) drawLost(g);
        if (menuOpen) drawMenu(g);
        g.dispose();
    }

    static Ellipse2D el(double x, double y, double w, double h) {
        return new Ellipse2D.Double(x, y, w, h);
    }

    // A copy of g that draws with this much opacity (0 = invisible, 1 = solid)
    static Graphics2D faded(Graphics2D g, double opacity) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, (float) opacity));
        return g2;
    }

    // The room behind the fight: drawn by the monster's Backdrop (ClassroomBackdrop, LabBackdrop...)
    void drawRoom(Graphics2D g) {
        if (enemy.backdrop == null) return;
        Shape oldClip = g.getClip();
        g.clipRect(0, TOP_H, W, STAGE_BOTTOM - TOP_H);
        enemy.backdrop.draw(g, this);
        g.setClip(oldClip);
    }

    // Light, darkness, vignette, dust, the flickering tube, and a red pulse when the player is nearly dead
    void drawAtmosphere(Graphics2D g) {
        Shape oldClip = g.getClip();
        g.clipRect(0, TOP_H, W, STAGE_BOTTOM - TOP_H);
        int stageH = STAGE_BOTTOM - TOP_H;
        g.setPaint(new RadialGradientPaint(new Point2D.Double(400, 70), 320f, new float[] { 0f, 1f },
                new Color[] { new Color(200, 235, 205, (int) (44 * light)), new Color(200, 235, 205, 0) }));
        g.fillRect(0, TOP_H, W, stageH);
        int dark = (int) ((1 - light) * 150);
        if (dark > 0) {
            g.setColor(new Color(0, 0, 0, dark));
            g.fillRect(0, TOP_H, W, stageH);
        }
        g.setPaint(new RadialGradientPaint(new Point2D.Double(400, 180), 470f, new float[] { 0.4f, 1f },
                new Color[] { new Color(0, 0, 0, 0), new Color(0, 0, 0, 215) }));
        g.fillRect(0, TOP_H, W, stageH);
        for (int i = 0; i < dust.length; i++) {
            double[] d = dust[i];
            g.setColor(new Color(200, 210, 190, (int) (35 + 30 * Math.sin(ticks / 30.0 + d[4]))));
            g.fill(el(d[0], d[1], d[2], d[2]));
        }
        // The fluorescent light fixture
        g.setColor(new Color(30, 30, 28));
        g.setStroke(new BasicStroke(1.5f));
        g.drawLine(352, TOP_H, 352, 64);
        g.drawLine(448, TOP_H, 448, 64);
        g.setColor(new Color(42, 44, 42));
        g.fillRect(330, 63, 140, 7);
        int tube = (int) (90 + 150 * light);
        g.setColor(new Color(Math.min(255, tube - 10), Math.min(255, tube + 5), Math.min(255, tube - 10)));
        g.fillRect(336, 69, 128, 3);
        if (hero.hp > 0 && hero.hp <= hero.max * 0.3) {
            double beat = Math.pow(Math.max(0, Math.sin(ticks / 9.0)), 4);
            g.setPaint(new RadialGradientPaint(new Point2D.Double(400, 175), 470f, new float[] { 0.45f, 1f },
                    new Color[] { new Color(140, 0, 0, 0), new Color(140, 0, 0, (int) (40 + 110 * beat)) }));
            g.fillRect(0, TOP_H, W, stageH);
        }
        g.setClip(oldClip);
    }

    // The turn timer, on the floor between the fighters just above the letters: a fuse that burns
    // down, green, then amber, then red and flashing for the last 5 seconds. Only on the player's turn.
    void drawTurnTimer(Graphics2D g) {
        if (!Settings.turnTimer || won || lost || busy()) return;
        double left = Math.max(0, (double) turnLeft / turnTicks);
        int second = BattleScreen.TICKS_PER_SECOND;
        int secs = (turnLeft + second - 1) / second;
        boolean hurry = secs <= 5;
        int bw = 250;
        int bx = 400 - bw / 2 + 10;
        int by = STAGE_BOTTOM - 22;
        int bh = 10;
        g.setColor(new Color(0, 0, 0, 175));
        g.fillRoundRect(bx - 34, by - 9, bw + 86, 28, 12, 12);
        // A little clock face
        double cx = bx - 18;
        double cy = by + 5;
        if (hurry) g.setColor(new Color(220, 60, 50));
        else g.setColor(PALE);
        g.setStroke(new BasicStroke(2f));
        g.draw(el(cx - 8, cy - 8, 16, 16));
        double a = -Math.PI / 2 + 2 * Math.PI * (1 - left);
        g.draw(new Line2D.Double(cx, cy, cx + Math.cos(a) * 6, cy + Math.sin(a) * 6));
        g.setStroke(new BasicStroke(1f));
        // The fuse
        g.setColor(new Color(40, 34, 30));
        g.fillRect(bx, by, bw, bh);
        Color c;
        if (left > 0.5) c = new Color(110, 190, 90);
        else if (left > 0.25) c = new Color(226, 170, 60);
        else c = new Color(216, 52, 42);
        if (hurry && (ticks / 8) % 2 == 0) c = new Color(255, 120, 100);
        int w = (int) Math.round(bw * left);
        g.setColor(c);
        g.fillRect(bx, by, w, bh);
        g.setColor(new Color(255, 255, 255, 45));
        g.fillRect(bx, by, w, bh / 3);
        if (w > 0) {                                     // The spark at the burning end
            g.setColor(new Color(255, 230, 150, 120 + (int) (100 * Math.abs(Math.sin(ticks / 4.0)))));
            g.fill(el(bx + w - 4, by - 2, 8, bh + 4));
        }
        if (hurry) {
            g.setFont(new Font(MONO, Font.BOLD, 17));
            shadowText(g, secs + "s", bx + bw + 10, by + 10, new Color(255, 110, 90));
        } else {
            g.setFont(new Font(MONO, Font.BOLD, 15));
            shadowText(g, secs + "s", bx + bw + 10, by + 10, PALE);
        }
    }

    void drawFighter(Graphics2D g, Fighter f, boolean isHero) {
        if (f.fade >= 1) return;
        double x = ENEMY_X;
        if (isHero) x = HERO_X;
        double y = FLOOR_Y;
        // Sliding in at the start: the player from the left, the monster from the right
        double e = f.enter * f.enter * (3 - 2 * f.enter);
        double dx = e * 380;
        if (isHero) dx = -e * 320;
        if (f.lunge > 0) {
            double t = Math.sin(Math.PI * f.lunge / 18.0) * 40;
            if (isHero) dx += t;
            else dx -= t;
        }
        if (f.shake > 0) {
            if ((f.shake / 2) % 2 == 0) dx += 6;
            else dx -= 6;
        }
        Graphics2D g2 = faded(g, 1 - f.fade);
        g2.setColor(new Color(0, 0, 0, 120));
        g2.fill(el(x + dx - 55, y - 8, 110, 16));
        boolean blink = f.flash > 0 && (f.flash / 3) % 2 == 1;
        if (!blink) {
            // Pick the pose: name_attack.png while attacking, name_hurt.png while hit, otherwise name.png
            String key = enemy.sprite;
            if (isHero) key = BattleScreen.HERO_SPRITE;
            BufferedImage img = null;
            if (isHero && f.attackPose > 0) {
                // Kai attacks by thinking: his hand comes up (the first 8 frames of a word attack),
                // then two fingers to his temple
                if (f.attackPose > 32) img = Sprites.get(BattleScreen.HERO_THINK_1, false);
                else img = Sprites.get(BattleScreen.HERO_THINK_2, false);
            } else if (f.attackPose > 0) {
                img = Sprites.get(key + "_attack", false);
            } else if (f.shake > 0) {
                img = Sprites.get(key + "_hurt", false);
            }
            if (img == null) img = Sprites.get(key, true);
            if (img != null) {
                int height = 170;
                if (isHero) height = 150;
                Sprites.drawFit(g2, img, x + dx, y, height);
            } else {
                // The sprite is missing: a dark box with a "?"
                g2.setColor(new Color(50, 50, 52));
                g2.fillRect((int) (x + dx) - 50, (int) y - 120, 100, 120);
                g2.setColor(new Color(150, 20, 20));
                g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 60));
                g2.drawString("?", (int) (x + dx) - 17, (int) y - 38);
            }
        }
        g2.dispose();
    }

    void drawTopBar(Graphics2D g) {
        g.setPaint(new GradientPaint(0, 0, new Color(26, 26, 24), 0, TOP_H, new Color(10, 10, 10)));
        g.fillRect(0, 0, W, TOP_H);
        g.setColor(new Color(70, 18, 18));
        g.fillRect(0, TOP_H - 2, W, 2);
        g.setColor(new Color(70, 68, 64));
        int[] boltsX = { 6, 284, 511, 790 };
        for (int i = 0; i < boltsX.length; i++) {
            g.fill(el(boltsX[i], 8, 5, 5));
            g.fill(el(boltsX[i], 44, 5, 5));
        }

        g.setFont(new Font(MONO, Font.BOLD, 16));
        shadowText(g, BattleScreen.HERO_NAME.toUpperCase(), 18, 20, PALE);
        healthBar(g, 18, 24, hero, true);

        String name = enemy.name.toUpperCase();
        g.setFont(new Font(MONO, Font.BOLD, 16));
        shadowText(g, name, 782 - g.getFontMetrics().stringWidth(name), 20, PALE);
        healthBar(g, 782 - HealthBar.width(HealthBar.Style.ENEMY, BAR_SCALE), 24, foe, false);

        // The door sign of the room the fight is in
        if (!enemy.room.isBlank()) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.rotate(Math.toRadians(-2.5), 400, 29);
            g2.setPaint(new GradientPaint(0, 9, new Color(150, 128, 82), 0, 49, new Color(92, 76, 44)));
            g2.fillRoundRect(306, 9, 188, 40, 6, 6);
            g2.setColor(new Color(40, 32, 18));
            g2.setStroke(new BasicStroke(2));
            g2.drawRoundRect(306, 9, 188, 40, 6, 6);
            g2.setColor(new Color(60, 48, 26));
            g2.fill(el(312, 26, 5, 5));
            g2.fill(el(483, 26, 5, 5));
            g2.setFont(new Font(SERIF, Font.BOLD, 21));
            String room = enemy.room;
            int roomX = 400 - g2.getFontMetrics().stringWidth(room) / 2;
            g2.setColor(new Color(190, 170, 120, 120));
            g2.drawString(room, roomX + 1, 37);
            g2.setColor(new Color(34, 26, 14));
            g2.drawString(room, roomX, 36);
            g2.setColor(new Color(40, 30, 16, 150));
            g2.setStroke(new BasicStroke(1));
            g2.drawLine(452, 9, 446, 24);
            g2.drawLine(446, 24, 452, 32);
            g2.dispose();
        }
    }

    // A fighter's health bar (see HealthBar), with the numbers beside it. It empties a segment at a
    // time as `shown` slides down to the new health. Nearly dead, the player's bar throbs red.
    void healthBar(Graphics2D g, int x, int y, Fighter f, boolean isHero) {
        HealthBar.Style style = HealthBar.Style.ENEMY;
        if (isHero) style = HealthBar.Style.LEAD;
        if (isHero && f.hp > 0 && f.hp <= f.max * 0.3) {
            // A red glow behind the bar that beats like a heart
            double beat = Math.pow(Math.max(0, Math.sin(ticks / 9.0)), 4);
            int w = HealthBar.width(style, BAR_SCALE);
            int h = HealthBar.height(style, BAR_SCALE);
            for (int i = 3; i >= 1; i--) {
                g.setColor(new Color(220, 24, 24, (int) ((14 + 46 * beat) / i)));
                g.fillRoundRect(x - 2 - 3 * i, y - 1 - 3 * i, w + 4 + 6 * i, h + 2 + 6 * i, 8 + 4 * i, 8 + 4 * i);
            }
        }
        HealthBar.drawWithNumbers(g, style, f.shown, (int) Math.ceil(f.shown), f.max, x, y, BAR_SCALE, !isHero);
    }

    // The word being spelled, above the letters (or, after an attack, its letters flying at the monster)
    void drawWord(Graphics2D g) {
        if (flyT >= 0) {
            double t = flyT * flyT;
            for (int i = 0; i < flying.size(); i++) {
                FlyTile f = flying.get(i);
                double s = f.size * (1 - 0.6 * t);
                double x = f.x + (ENEMY_X - s / 2 - f.x) * t;
                double y = f.y + (150 - f.y) * t - Math.sin(Math.PI * flyT) * 50;
                double opacity = 1 - Math.max(0, (flyT - 0.75) / 0.25);   // Fades out over the last quarter
                Graphics2D g2 = faded(g, Math.max(0, opacity));
                drawTile(g2, x, y, s, f.label, f.kind, 0, false, 0, f.seed);
                g2.dispose();
            }
            return;
        }
        if (word.isEmpty()) {
            if (canAct()) {
                g.setFont(new Font(MONO, Font.BOLD, 14));
                g.setColor(new Color(214, 220, 208, 120));
                String hint = "click letters or type to spell a word";
                g.drawString(hint, 400 - g.getFontMetrics().stringWidth(hint) / 2, 128);
            }
            return;
        }
        for (int p = 0; p < word.size(); p++) {
            Rectangle2D r = wordTileRect(p);
            LetterTile t = grid[word.get(p)];
            drawTile(g, r.getX(), r.getY(), r.getWidth(), t.label(), t.kind, 0, r.contains(mouse), 0, t.seed);
        }
        if (currentWord().length() < 3) return;
        g.setFont(new Font(MONO, Font.BOLD, 15));
        String s = "not a word";
        Color c = new Color(200, 100, 90);
        if (wordValid()) {
            s = "DAMAGE: " + damage();
            c = CHALK;
        }
        shadowText(g, s, 400 - g.getFontMetrics().stringWidth(s) / 2, 160, c);
    }

    void drawBanner(Graphics2D g) {
        if (bannerLife <= 0 || banner.isEmpty()) return;
        double fadeIn = (bannerMax - bannerLife + 1) / 8.0;
        double fadeOut = bannerLife / 15.0;
        Graphics2D g2 = faded(g, Math.min(1, Math.min(fadeOut, fadeIn)));
        if (bannerMax - bannerLife < 12) g2.translate(fx.nextInt(5) - 2, fx.nextInt(3) - 1);   // A jolt when it appears
        g2.setFont(new Font(MONO, Font.BOLD, 17));
        int w = g2.getFontMetrics().stringWidth(banner) + 40;
        Rectangle2D box = new Rectangle2D.Double(400 - w / 2.0, 192, w, 36);
        g2.setColor(new Color(8, 6, 6, 225));
        g2.fill(box);
        g2.setColor(new Color(130, 18, 18));
        g2.setStroke(new BasicStroke(2));
        g2.draw(box);
        shadowText(g2, banner, 400 - (w - 40) / 2, 216, PALE);
        g2.dispose();
    }

    void drawFloats(Graphics2D g) {
        g.setFont(new Font(MONO, Font.BOLD, 28));
        for (int i = 0; i < floats.size(); i++) {
            FloatText f = floats.get(i);
            Graphics2D g2 = faded(g, Math.min(1, f.life / 20.0));
            shadowText(g2, f.text, (int) f.x, (int) f.y, f.color);
            g2.dispose();
        }
    }

    void drawBottom(Graphics2D g) {
        // A grimy tiled wall
        g.setColor(new Color(24, 28, 26));
        g.fillRect(0, STAGE_BOTTOM, W, H - STAGE_BOTTOM);
        Random r = new Random(13);
        for (int y = STAGE_BOTTOM; y < H; y += 24) {
            for (int x = 0; x < W; x += 24) {
                if (r.nextInt(7) == 0) {
                    g.setColor(new Color(16, 18, 17));
                    g.fillRect(x, y, 24, 24);
                }
            }
        }
        g.setColor(new Color(12, 14, 13));
        for (int y = STAGE_BOTTOM; y < H; y += 24) g.drawLine(0, y, W, y);
        for (int x = 0; x < W; x += 24) g.drawLine(x, STAGE_BOTTOM, x, H);
        g.setPaint(new GradientPaint(0, STAGE_BOTTOM, new Color(0, 0, 0, 40), 0, H, new Color(20, 8, 4, 150)));
        g.fillRect(0, STAGE_BOTTOM, W, H - STAGE_BOTTOM);
        g.setColor(new Color(64, 40, 28));
        g.fillRect(0, STAGE_BOTTOM, W, 4);

        drawSupplies(g);

        // Centre: a chalkboard frame for the letters
        g.setColor(new Color(52, 38, 28));
        g.fillRect(284, 296, 232, 232);
        g.setColor(new Color(20, 14, 10));
        g.setStroke(new BasicStroke(2));
        g.drawRect(284, 296, 232, 232);
        g.setPaint(new GradientPaint(0, 302, new Color(28, 40, 35), 0, 522, new Color(17, 25, 22)));
        g.fillRect(290, 302, 220, 220);

        drawIncidentReport(g);
    }

    // Left: the first aid kits and the locker items
    void drawSupplies(Graphics2D g) {
        metalPanel(g, 8, 296, 270, 232);
        boolean kitHover = KIT_BOX.contains(mouse) && canAct() && kits > 0;
        if (kitHover) g.setColor(new Color(110, 24, 24, 120));
        else g.setColor(new Color(0, 0, 0, 110));
        g.fillRect(KIT_BOX.x, KIT_BOX.y, KIT_BOX.width, KIT_BOX.height);
        Art.firstAid(g, 50, 336, kits > 0);
        g.setFont(new Font(MONO, Font.BOLD, 20));
        shadowText(g, "x" + kits, 80, 344, PALE);
        g.setFont(new Font(MONO, Font.BOLD, 13));
        shadowText(g, "First Aid Kit", 128, 331, new Color(214, 70, 60));
        g.setFont(new Font(MONO, Font.PLAIN, 11));
        shadowText(g, "click to heal " + BattleScreen.KIT_HEAL + " HP", 128, 349, new Color(180, 174, 160));
        for (int i = 0; i < 3; i++) {
            Rectangle cub = itemRect(i);
            boolean hover = cub.contains(mouse);
            g.setColor(new Color(10, 12, 12));
            g.fillRect(cub.x, cub.y, cub.width, cub.height);
            if (hover) g.setColor(new Color(150, 30, 30));
            else g.setColor(new Color(70, 72, 70));
            g.setStroke(new BasicStroke(2));
            g.drawRect(cub.x, cub.y, cub.width, cub.height);
            String active = null;
            if (i == 1 && pensActive > 0) active = "+" + percent(boostNow()) + "%";
            if (i == 2 && passesActive > 0) active = dodgeNow() + "%";
            if (active != null) {   // Used this turn: a glowing outline and its current strength
                g.setColor(new Color(230, 40, 40, (int) (150 + 100 * Math.sin(ticks / 6.0))));
                g.setStroke(new BasicStroke(3));
                g.drawRect(cub.x - 2, cub.y - 2, cub.width + 4, cub.height + 4);
                g.setFont(new Font(MONO, Font.BOLD, 13));
                shadowText(g, active, cub.x + 5, cub.y + 24, new Color(240, 70, 60));
            }
            g.setColor(new Color(50, 52, 50));
            for (int v = 0; v < 4; v++) g.fillRect(cub.x + 16, cub.y + 8 + v * 5, cub.width - 32, 2);   // Locker vents
            int count = itemCount(i);
            Graphics2D gi;
            if (count == 0) gi = faded(g, 0.22);    // Not found yet: faded
            else gi = (Graphics2D) g.create();
            Art.item(gi, i, cub.x + cub.width / 2.0, cub.y + 62);
            gi.dispose();
            if (count > 0) {
                g.setFont(new Font(MONO, Font.BOLD, 14));
                String n = "x" + count;
                shadowText(g, n, cub.x + cub.width - 6 - g.getFontMetrics().stringWidth(n), cub.y + 24, PALE);
            }
            g.setFont(new Font(MONO, Font.BOLD, 12));
            Color nameColor = PALE;
            if (count == 0) nameColor = new Color(96, 94, 90);
            String[] parts = ITEM_NAMES[i].split(" ");
            for (int l = 0; l < parts.length; l++) {
                int nameX = cub.x + cub.width / 2 - g.getFontMetrics().stringWidth(parts[l]) / 2;
                shadowText(g, parts[l], nameX, cub.y + 108 + l * 14, nameColor);
            }
        }
    }

    // Right: the monster's incident report on lined school paper (its attacks, and a note about it)
    void drawIncidentReport(Graphics2D g) {
        metalPanel(g, 522, 296, 270, 232);
        g.setPaint(new GradientPaint(0, 306, new Color(200, 188, 152), 0, 518, new Color(160, 146, 110)));
        g.fillRect(532, 306, 250, 212);
        g.setColor(new Color(90, 110, 140, 60));
        g.setStroke(new BasicStroke(1));
        for (int y = 338; y < 518; y += 16) g.drawLine(532, y, 782, y);
        g.setColor(new Color(170, 40, 40, 70));
        g.drawLine(556, 306, 556, 518);
        Random sr = new Random(enemy.name.hashCode());
        for (int i = 0; i < 4; i++) {   // Stains
            g.setColor(new Color(90, 60, 30, 30 + sr.nextInt(30)));
            g.fill(el(540 + sr.nextInt(210), 320 + sr.nextInt(170), 20 + sr.nextInt(30), 14 + sr.nextInt(20)));
        }
        g.setColor(new Color(150, 150, 156));   // A paper clip
        g.setStroke(new BasicStroke(2.2f));
        g.draw(new RoundRectangle2D.Double(546, 300, 12, 30, 10, 10));
        g.draw(new RoundRectangle2D.Double(549, 304, 7, 22, 7, 7));
        g.setFont(new Font(MONO, Font.BOLD, 13));
        g.setColor(INK);
        g.drawString("INCIDENT REPORT", 566, 326);
        Graphics2D st = (Graphics2D) g.create();   // A "DANGER" stamp
        st.rotate(Math.toRadians(-8), 740, 322);
        st.setColor(new Color(160, 20, 20, 170));
        st.setStroke(new BasicStroke(2));
        st.drawRect(712, 310, 58, 18);
        st.setFont(new Font(MONO, Font.BOLD, 12));
        st.drawString("DANGER", 719, 324);
        st.dispose();
        for (int i = 0; i < enemy.attacks.length; i++) {
            Attack a = enemy.attacks[i];
            Rectangle ar = attackRect(i);
            Art.attackIcon(g, 562, ar.y + 2, a);
            g.setFont(new Font(MONO, Font.BOLD, 14));
            if (ar.contains(mouse)) g.setColor(BLOOD);
            else g.setColor(INK);
            g.drawString(a.name, 592, ar.y + 18);
        }
        int notesY = attackRect(enemy.attacks.length).y + 8;
        g.setFont(new Font(SERIF, Font.ITALIC, 12));
        g.setColor(new Color(64, 46, 36));
        int ly = notesY + 10;
        String[] paragraphs = enemy.notes.split("\n");
        for (int p = 0; p < paragraphs.length; p++) {
            ArrayList<String> lines = wrap(g.getFontMetrics(), paragraphs[p], 214);
            for (int l = 0; l < lines.size(); l++) {
                if (ly > 514) break;
                g.drawString(lines.get(l), 562, ly);
                ly += 14;
            }
        }
    }

    void metalPanel(Graphics2D g, int x, int y, int w, int h) {
        g.setPaint(new GradientPaint(x, y, new Color(74, 76, 74), x, y + h, new Color(40, 40, 40)));
        g.fillRect(x, y, w, h);
        g.setColor(new Color(16, 16, 16));
        g.fillRect(x + 6, y + 6, w - 12, h - 12);
        g.setColor(new Color(110, 60, 34, 120));   // Rust
        Random r = new Random(x * 31 + y);
        for (int i = 0; i < 6; i++) {
            int rustX = x + r.nextInt(w - 10);
            int rustY = y + h - 6;
            if (r.nextBoolean()) rustY = y;
            g.fill(el(rustX, rustY + r.nextInt(3), 8 + r.nextInt(14), 4));
        }
        g.setColor(new Color(110, 110, 106));   // Screws in the corners
        g.fill(el(x + 2, y + 2, 4, 4));
        g.fill(el(x + w - 6, y + 2, 4, 4));
        g.fill(el(x + 2, y + h - 6, 4, 4));
        g.fill(el(x + w - 6, y + h - 6, 4, 4));
        g.setColor(new Color(10, 10, 10));
        g.setStroke(new BasicStroke(1.5f));
        g.drawRect(x, y, w, h);
    }

    void drawGrid(Graphics2D g) {
        for (int i = 0; i < 16; i++) {
            Rectangle r = tileRect(i);
            LetterTile t = grid[i];
            g.setColor(new Color(10, 14, 12));
            g.fillRect(r.x, r.y, r.width, r.height);
            if (t.selected) continue;
            Graphics2D g2 = faded(g, 1 - t.drop);
            g2.clipRect(GRID_X - 4, GRID_Y - 4, 4 * (TILE + GAP) + 4, 4 * (TILE + GAP) + 4);
            boolean hover = r.contains(mouse) && canAct() && t.scratched == 0;
            drawTile(g2, r.x, r.y - t.drop * 40, TILE, t.label(), t.kind, t.scratched, hover, t.sparkle, t.seed);
            g2.dispose();
        }
    }

    // A letter tile: an old, stained paper card
    void drawTile(Graphics2D g, double x, double y, double s, String label, int kind, int scratched, boolean hover, int sparkle, int seed) {
        Rectangle2D r = new Rectangle2D.Double(x, y, s, s);
        Color top;
        Color bottom;
        if (scratched > 0) {
            top = new Color(150, 140, 116);
            bottom = new Color(108, 98, 80);
        } else if (kind == LetterTile.GREEN) {
            top = new Color(190, 212, 166);
            bottom = new Color(124, 158, 106);
        } else if (kind == LetterTile.GOLD) {
            top = new Color(232, 198, 118);
            bottom = new Color(184, 138, 56);
        } else if (kind == LetterTile.CRYSTAL) {
            top = new Color(192, 210, 224);
            bottom = new Color(124, 150, 176);
        } else {
            top = new Color(224, 214, 182);
            bottom = new Color(182, 166, 128);
        }
        if (sparkle > 0) {
            double glow = s * 0.2 + (60 - sparkle) * 0.3;
            g.setColor(new Color(240, 220, 170, Math.min(160, sparkle * 3)));
            g.fill(new Rectangle2D.Double(x - glow / 2, y - glow / 2, s + glow, s + glow));
        }
        g.setColor(new Color(0, 0, 0, 140));
        g.fill(new Rectangle2D.Double(x + 2, y + 3, s, s));
        g.setPaint(new GradientPaint((float) x, (float) y, top, (float) x, (float) (y + s), bottom));
        g.fill(r);
        Random sr = new Random(seed);   // Stains and a folded corner, different on every card
        for (int i = 0; i < 2; i++) {
            double d = s * (0.12 + sr.nextDouble() * 0.2);
            g.setColor(new Color(110, 76, 40, 30 + sr.nextInt(40)));
            g.fill(el(x + sr.nextDouble() * (s - d), y + sr.nextDouble() * (s - d), d, d * 0.8));
        }
        if (sr.nextInt(3) == 0) {
            double c = s * 0.2;
            Path2D fold = new Path2D.Double();
            fold.moveTo(x + s - c, y);
            fold.lineTo(x + s, y + c);
            fold.lineTo(x + s - c, y + c);
            fold.closePath();
            g.setColor(new Color(150, 136, 104));
            g.fill(fold);
            g.setColor(new Color(10, 14, 12));
            Path2D gone = new Path2D.Double();
            gone.moveTo(x + s - c, y);
            gone.lineTo(x + s, y);
            gone.lineTo(x + s, y + c);
            gone.closePath();
            g.fill(gone);
        }
        if (hover) {
            g.setColor(new Color(200, 30, 30));
            g.setStroke(new BasicStroke(3));
        } else {
            g.setColor(new Color(70, 56, 40));
            g.setStroke(new BasicStroke(1.5f));
        }
        g.draw(r);

        double fontSize = s * 0.64;
        if (label.length() > 1) fontSize = s * 0.5;   // "Qu" is smaller
        g.setFont(new Font(SERIF, Font.BOLD, (int) fontSize));
        FontMetrics fm = g.getFontMetrics();
        if (scratched > 0) g.setColor(new Color(60, 54, 46));
        else g.setColor(INK);
        g.drawString(label, (float) (x + (s - fm.stringWidth(label)) / 2), (float) (y + s / 2 + fm.getAscent() * 0.36));

        if (scratched > 0) {   // Scribbled out in black, with a red turns-left counter
            g.setColor(new Color(16, 12, 10, 220));
            g.setStroke(new BasicStroke((float) (s * 0.06), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            Path2D scribble = new Path2D.Double();
            scribble.moveTo(x + s * 0.15, y + s * 0.35);
            for (int i = 0; i < 5; i++) {
                double down = 0.3;
                if (i % 2 == 0) down = 0.68;
                scribble.lineTo(x + s * (0.25 + i * 0.13), y + s * down);
            }
            g.draw(scribble);
            g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, (int) (s * 0.3)));
            g.setColor(new Color(200, 20, 20));
            g.drawString(String.valueOf(scratched), (float) (x + s * 0.74), (float) (y + s * 0.95));
        } else if (kind != LetterTile.NORMAL) {   // A bonus tile's mark in the corner: a cross or a diamond
            double gx = x + s * 0.82;
            double gy = y + s * 0.18;
            double gs = s * 0.1;
            g.setStroke(new BasicStroke(1));
            if (kind == LetterTile.GREEN) {
                g.setColor(new Color(30, 110, 40));
                g.fill(new Rectangle2D.Double(gx - gs, gy - gs * 0.35, gs * 2, gs * 0.7));
                g.fill(new Rectangle2D.Double(gx - gs * 0.35, gy - gs, gs * 0.7, gs * 2));
            } else {
                Path2D d = new Path2D.Double();
                d.moveTo(gx, gy - gs);
                d.lineTo(gx + gs, gy);
                d.lineTo(gx, gy + gs);
                d.lineTo(gx - gs, gy);
                d.closePath();
                if (kind == LetterTile.GOLD) g.setColor(new Color(150, 90, 10));
                else g.setColor(new Color(40, 80, 150));
                g.fill(d);
            }
        }
    }

    // The SHUFFLE button: two crossing arrows
    void drawShuffleButton(Graphics2D g, boolean act) {
        Rectangle r = SHUFFLE_BTN;
        button(g, r, "", new Color(78, 80, 78), new Color(38, 40, 40), PALE, 20, act && r.contains(mouse), !act);
        Graphics2D g2 = (Graphics2D) g.create();
        if (act) g2.setColor(PALE);
        else g2.setColor(new Color(110, 106, 100));
        g2.setStroke(new BasicStroke(2.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        double x0 = r.x + 12;
        double x1 = r.x + r.width - 16;
        double y0 = r.y + 15;
        double y1 = r.y + r.height - 15;
        double mid = (x0 + x1) / 2;
        g2.draw(new CubicCurve2D.Double(x0, y0, mid, y0, mid, y1, x1, y1));
        g2.draw(new CubicCurve2D.Double(x0, y1, mid, y1, mid, y0, x1, y0));
        arrowHead(g2, x1, y0);
        arrowHead(g2, x1, y1);
        g2.dispose();
    }

    void arrowHead(Graphics2D g, double x, double y) {
        Path2D head = new Path2D.Double();
        head.moveTo(x + 5, y);
        head.lineTo(x - 2, y - 5);
        head.lineTo(x - 2, y + 5);
        head.closePath();
        g.fill(head);
    }

    void drawButtons(Graphics2D g) {
        boolean act = canAct();
        Color metalTop = new Color(78, 80, 78);
        Color metalBottom = new Color(38, 40, 40);
        button(g, SCRAMBLE_BTN, "SCRAMBLE", metalTop, metalBottom, PALE, 20, act && SCRAMBLE_BTN.contains(mouse), !act);
        boolean valid = act && wordValid();
        if (valid) {   // A word is ready: ATTACK glows red
            g.setColor(new Color(200, 20, 20, (int) (60 + 50 * Math.sin(ticks / 8.0))));
            g.fill(new Rectangle2D.Double(ATTACK_BTN.x - 6, ATTACK_BTN.y - 6, ATTACK_BTN.width + 12, ATTACK_BTN.height + 12));
            button(g, ATTACK_BTN, "ATTACK", new Color(176, 26, 24), new Color(92, 8, 10), Color.WHITE, 26, ATTACK_BTN.contains(mouse), false);
        } else {
            button(g, ATTACK_BTN, "ATTACK", new Color(58, 56, 54), new Color(32, 30, 28), new Color(110, 106, 100), 26, false, false);
        }
        button(g, MENU_BTN, "MENU", metalTop, metalBottom, PALE, 20, MENU_BTN.contains(mouse), false);
        drawShuffleButton(g, act);
    }

    void button(Graphics2D g, Rectangle r, String text, Color top, Color bottom, Color textColor, int size, boolean hover, boolean dim) {
        g.setColor(new Color(0, 0, 0, 150));
        g.fillRect(r.x + 3, r.y + 4, r.width, r.height);
        Color topColor = top;
        if (hover) topColor = top.brighter();
        g.setPaint(new GradientPaint(0, r.y, topColor, 0, r.y + r.height, bottom));
        g.fillRect(r.x, r.y, r.width, r.height);
        g.setColor(new Color(255, 255, 255, 30));
        g.fillRect(r.x + 2, r.y + 2, r.width - 4, 3);
        g.setColor(new Color(12, 10, 10));
        g.setStroke(new BasicStroke(3));
        g.drawRect(r.x, r.y, r.width, r.height);
        g.setColor(new Color(130, 126, 120));   // Rivets in the corners
        g.fill(el(r.x + 5, r.y + 5, 4, 4));
        g.fill(el(r.x + r.width - 9, r.y + 5, 4, 4));
        g.fill(el(r.x + 5, r.y + r.height - 9, 4, 4));
        g.fill(el(r.x + r.width - 9, r.y + r.height - 9, 4, 4));
        g.setFont(new Font(MONO, Font.BOLD, size));
        FontMetrics fm = g.getFontMetrics();
        shadowText(g, text, r.x + (r.width - fm.stringWidth(text)) / 2, r.y + (r.height + fm.getAscent()) / 2 - 4, textColor);
        if (dim) {
            g.setColor(new Color(0, 0, 0, 120));
            g.fillRect(r.x, r.y, r.width, r.height);
        }
    }

    // A note about what's under the mouse (an item, an attack, a button)
    void drawTooltip(Graphics2D g) {
        if (menuOpen || lost || won) return;
        String title = null;
        String body = null;
        for (int i = 0; i < 3; i++) {
            if (itemRect(i).contains(mouse)) {
                title = ITEM_NAMES[i];
                if (itemCount(i) > 0) title += " x" + itemCount(i);
                body = itemTooltip(i);
            }
        }
        for (int i = 0; i < enemy.attacks.length; i++) {
            if (attackRect(i).contains(mouse)) {
                Attack a = enemy.attacks[i];
                title = a.name;
                body = a.desc;
                if (a.damage > 0) body += " Deals " + enemyDamage(a) + " damage.";
                if (a.scratch > 0) body += " Scratches out " + a.scratch + " of your letters for 2 turns.";
                if (a.heal > 0) body += " Heals itself " + a.heal + " HP.";
            }
        }
        if (KIT_BOX.contains(mouse)) {
            title = "First Aid Kit";
            body = "Restores " + BattleScreen.KIT_HEAL + " HP. Using one does not cost your turn.";
        }
        if (SCRAMBLE_BTN.contains(mouse)) {
            title = "Scramble";
            body = "Swap all your letters for new ones. Costs your turn: the enemy attacks.";
        }
        if (SHUFFLE_BTN.contains(mouse)) {
            title = "Shuffle";
            body = "Move your letters into a new order to help you spot words. Same letters, and it doesn't cost your turn. (Space bar)";
        }
        if (title == null) return;
        g.setFont(new Font(SERIF, Font.PLAIN, 13));
        ArrayList<String> lines = wrap(g.getFontMetrics(), body, 210);
        int w = 230;
        int h = 32 + lines.size() * 16;
        int x = Math.min(mouse.x + 14, W - w - 6);
        int y = Math.max(TOP_H + 4, mouse.y - h - 10);
        g.setColor(new Color(0, 0, 0, 120));
        g.fillRect(x + 3, y + 3, w, h);
        g.setColor(new Color(214, 204, 174));
        g.fillRect(x, y, w, h);
        g.setColor(new Color(60, 44, 30));
        g.setStroke(new BasicStroke(1.5f));
        g.drawRect(x, y, w, h);
        g.setFont(new Font(MONO, Font.BOLD, 13));
        g.setColor(BLOOD);
        g.drawString(title, x + 10, y + 19);
        g.setFont(new Font(SERIF, Font.PLAIN, 13));
        g.setColor(INK);
        for (int i = 0; i < lines.size(); i++) g.drawString(lines.get(i), x + 10, y + 36 + i * 16);
    }

    // A paper card over the darkened screen (the pause menu, and the won and lost screens)
    void overlay(Graphics2D g, int x, int y, int w, int h, String title, Color titleColor) {
        g.setColor(new Color(0, 0, 0, 180));
        g.fillRect(0, 0, W, H);
        g.setPaint(new GradientPaint(0, y, new Color(206, 194, 160), 0, y + h, new Color(156, 142, 108)));
        g.fillRect(x, y, w, h);
        Random r = new Random(title.hashCode());
        for (int i = 0; i < 5; i++) {
            g.setColor(new Color(90, 60, 30, 25 + r.nextInt(30)));
            g.fill(el(x + r.nextInt(w - 40), y + r.nextInt(h - 30), 24 + r.nextInt(40), 16 + r.nextInt(24)));
        }
        g.setColor(new Color(30, 22, 16));
        g.setStroke(new BasicStroke(3));
        g.drawRect(x, y, w, h);
        g.setFont(new Font(SERIF, Font.BOLD, 30));
        g.setColor(titleColor);
        g.drawString(title, 400 - g.getFontMetrics().stringWidth(title) / 2, y + 46);
    }

    void subtitle(Graphics2D g, String s, int y) {
        g.setFont(new Font(SERIF, Font.ITALIC, 15));
        g.setColor(INK);
        g.drawString(s, 400 - g.getFontMetrics().stringWidth(s) / 2, y);
    }

    void darkButton(Graphics2D g, Rectangle r, String text, boolean red) {
        if (red) button(g, r, text, new Color(160, 24, 22), new Color(84, 8, 10), Color.WHITE, 19, r.contains(mouse), false);
        else button(g, r, text, new Color(78, 80, 78), new Color(38, 40, 40), PALE, 19, r.contains(mouse), false);
    }

    void drawMenu(Graphics2D g) {
        overlay(g, 250, 190, 300, 196, "PAUSED", INK);
        darkButton(g, RESUME_BTN, "RESUME", true);
        darkButton(g, RESTART_BTN, "RESTART FIGHT", false);
    }

    void drawLost(Graphics2D g) {
        overlay(g, 180, 200, 440, 226, "YOU DIDN'T MAKE IT", BLOOD);
        subtitle(g, "The " + enemy.name + " dragged you into the dark...", 284);
        darkButton(g, RETRY_BTN, "TRY AGAIN", true);
        darkButton(g, GIVEUP_BTN, "GIVE UP", false);
    }

    void drawWon(Graphics2D g) {
        overlay(g, 230, 210, 340, 178, "YOU SURVIVED", INK);
        subtitle(g, "The " + enemy.name + " is gone... for now.", 290);
        darkButton(g, CONTINUE_BTN, "CONTINUE", true);
    }

    // Text with a dark shadow under it, so it can be read on any background
    static void shadowText(Graphics2D g, String s, int x, int y, Color c) {
        g.setColor(new Color(0, 0, 0, 190));
        g.drawString(s, x + 1, y + 2);
        g.setColor(c);
        g.drawString(s, x, y);
    }

    // Splits text into lines no wider than width
    static ArrayList<String> wrap(FontMetrics fm, String text, int width) {
        ArrayList<String> lines = new ArrayList<String>();
        String line = "";
        String[] words = text.split(" ");
        for (int i = 0; i < words.length; i++) {
            String longer = words[i];
            if (!line.isEmpty()) longer = line + " " + words[i];
            if (fm.stringWidth(longer) > width && !line.isEmpty()) {
                lines.add(line);
                line = words[i];
            } else {
                line = longer;
            }
        }
        if (!line.isEmpty()) lines.add(line);
        return lines;
    }
}
