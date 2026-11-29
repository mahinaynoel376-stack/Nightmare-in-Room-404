package nightmare404.entity;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;

import nightmare404.battle.BattleScreen;
import nightmare404.battle.BattleScreen.EnemyDef;
import nightmare404.world.Room;

// A boss that sleeps until something wakes it (see Encounters):
//   the Brute, asleep as a boulder in the middle of Floor 4's West Stairs ("_boulder" pictures), and
//   Test Subject X, still sealed in the last pod in the Containment Lab ("_pod" pictures).
//
//   ASLEEP  It's in the way: the player can't walk through it. When the player walks up to it, the
//           Director decides what happens. The Brute only wakes once Kai has found both of the
//           janitor's pages and reads them out to it (needsClues); Test Subject X wakes as soon as
//           anyone comes near its pod.
//   WAKING  A short animation, in pictures made for it: it shakes and cracks, then
//           - the Brute: the boulder falls apart into rubble, and the rubble slowly pulls itself back
//             together into the Brute (the four "_rise_" pictures, played slowly), and it stands up.
//           - Test Subject X: the pod's glass shatters ("_split" picture), and it comes out.
//   AWAKE   The boss as it always looks: walking into it starts its battle, like any boss.
//
// Giving up after losing to it puts it back to sleep (Player.respawn calls reset()).
// Its pictures are made by tools/art/make_golem_boulder.py and tools/art/make_specimen_pod.py.
public class SleepingBoss extends Monster {
    private static final int CRACKING = 35;     // Ticks 1-34: it shakes, cracking
    private static final int SPLITTING = 60;    // The pod: ticks 35-59 split open; 60-90 it comes out
    private static final int RISE_FRAME = 30;   // The Brute: each rise picture stays on for half a second
    private static final int COMING_OUT = 30;   // The last bit: the boss itself, with a little hop

    public final boolean needsClues;            // True: it only wakes once the floor's clues are all found
    private final BufferedImage asleepPicture, crackedPicture, splitPicture;
    private final BufferedImage[] risePictures; // The Brute only: rubble -> crouching (null for the pod)
    private final int splitEnds;                // The tick it stops splitting open / rising and comes out
    private final int wakeTicks;                // How long waking up takes, in ticks
    private final Color bits, darkBits;         // What flies out as it splits: stone, or glass
    private boolean asleep = true;
    private int waking;                         // Ticks into waking up (0 = not waking)
    private boolean touchedBefore;              // The player was up against it last time we looked

    // The boss standing at (col, row). look: which pictures it sleeps in ("_boulder" or "_pod": its
    // sprite's name + look, + look + "_cracked", + look + "_split").
    public SleepingBoss(EnemyDef enemy, Room room, int ts, int col, int row, String look, boolean needsClues) {
        super(enemy, room, true, ts, new int[] {col, row});
        this.needsClues = needsClues;
        asleepPicture = picture(enemy, look);
        crackedPicture = picture(enemy, look + "_cracked");
        splitPicture = picture(enemy, look + "_split");
        if (look.equals("_boulder")) {
            risePictures = new BufferedImage[4];
            for (int i = 0; i < 4; i++) {
                risePictures[i] = sameSize(enemy, "_rise_" + (i + 1));
            }
            splitEnds = CRACKING + 4 * RISE_FRAME;
        } else {
            risePictures = null;
            splitEnds = SPLITTING;
        }
        wakeTicks = splitEnds + COMING_OUT;
        if (look.equals("_pod")) {
            bits = new Color(150, 236, 204);    // Glass
            darkBits = new Color(58, 190, 148);  // ...and the green liquid
        } else {
            bits = new Color(188, 179, 158);    // Stone
            darkBits = new Color(69, 67, 66);
        }
    }

    private static BufferedImage picture(EnemyDef enemy, String pose) {
        return scaled(BattleScreen.Sprites.get(enemy.sprite() + pose, true), BOSS_HEIGHT);
    }

    // A picture drawn on a bigger canvas than the boss's own picture (like the Brute's rise pictures):
    // blown up by the same amount as the boss's picture, so the boss stays the same size
    private BufferedImage sameSize(EnemyDef enemy, String pose) {
        BufferedImage src = BattleScreen.Sprites.get(enemy.sprite() + pose, true);
        BufferedImage own = BattleScreen.Sprites.get(enemy.sprite(), true);
        if (src == null || own == null) return scaled(src, BOSS_HEIGHT);
        double zoom = BOSS_HEIGHT / (double) own.getHeight();
        int w = (int) Math.round(src.getWidth() * zoom), h = (int) Math.round(src.getHeight() * zoom);
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = out.createGraphics();
        g.drawImage(src, 0, 0, w, h, null);   // Default drawing keeps the pixels sharp
        g.dispose();
        return out;
    }

    public boolean asleep() {
        return asleep;
    }

    public boolean waking() {
        return waking > 0;
    }

    // Something has woken it: it starts to come out
    public void wake() {
        if (asleep) {
            asleep = false;
            waking = 1;
        }
    }

    // Back on its spot, and (unless it's been beaten) back to sleep
    @Override
    public void reset() {
        super.reset();
        if (!defeated) {
            asleep = true;
            waking = 0;
        }
        touchedBefore = false;
    }

    // It never moves; waking up just takes time
    @Override
    public void update(Player player) {
        if (waking > 0) {
            waking++;
            if (waking > wakeTicks) waking = 0;     // Awake: from now on it's the boss as it always is
        }
    }

    // Asleep, walking up to it counts once (until the player steps away from it again). While it's
    // waking up it can't grab anyone. Awake, it's like any boss: touching it starts the battle.
    @Override
    public boolean touches(Player player) {
        if (waking > 0) return false;
        boolean touching = super.touches(player);
        boolean walkedUp = touching && !touchedBefore;
        touchedBefore = touching;
        if (asleep) return walkedUp;
        return touching;
    }

    // Asleep (and while it wakes) it's in the way: the player can't walk through it
    @Override
    public boolean blocks(Rectangle box) {
        return !defeated && (asleep || waking > 0) && body().intersects(box);
    }

    @Override
    public void draw(Graphics2D g, long ticks) {
        if (defeated || (!asleep && waking == 0)) {
            super.draw(g, ticks);                     // The boss (or, once beaten, what it dropped)
            return;
        }
        int cx = x + 16, feet = y + 32;
        g.setColor(new Color(0, 0, 0, 90));
        g.fillOval(cx - 30, feet - 6, 60, 9);

        BufferedImage picture = asleepPicture;
        int dx = 0, dy = 0;
        if (asleep) {
            if ((ticks + phase) % 240 < 20) dy = -1;  // Every few seconds it seems to breathe
        } else if (waking < CRACKING) {
            picture = crackedPicture;                 // Shaking, harder and harder
            int shake = 1 + waking / 12;
            dx = (waking / 2) % 2 == 0 ? shake : -shake;
        } else if (waking < splitEnds) {
            if (risePictures == null) {
                picture = splitPicture;               // The pod, shattered
            } else {
                picture = risePictures[(waking - CRACKING) / RISE_FRAME];   // Rubble, slowly pulling together
            }
        } else {
            picture = image;                          // Out, with a little hop
            double t = (waking - splitEnds) / (double) COMING_OUT;
            dy = -(int) Math.round(Math.sin(Math.PI * t) * 6);
        }
        g.drawImage(picture, cx - picture.getWidth() / 2 + dx, feet - picture.getHeight() + dy, null);

        if (waking >= CRACKING) drawBits(g, cx, feet, waking - CRACKING);
    }

    // Bits of the boulder (or the pod's glass) flying out as it splits, and falling back down
    private void drawBits(Graphics2D g, int cx, int feet, int t) {
        for (int i = 0; i < 12; i++) {
            double angle = Math.PI * (0.1 + 0.8 * ((i * 37) % 100) / 100.0);
            double speed = 1.8 + (i % 4) * 0.6;
            double vx = Math.cos(angle) * speed * (i % 2 == 0 ? 1 : -1);
            double vy = -Math.sin(angle) * speed;
            int px = (int) (cx + vx * t);
            int py = (int) (feet - 24 + vy * t + 0.15 * t * t);
            if (py > feet) continue;                  // Landed
            g.setColor(i % 3 == 0 ? darkBits : bits);
            g.fillRect(px, py, 3, 3);
        }
    }
}
