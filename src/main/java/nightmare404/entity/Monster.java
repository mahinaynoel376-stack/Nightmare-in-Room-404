package nightmare404.entity;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.ArrayDeque;

import nightmare404.battle.EnemyDef;
import nightmare404.main.Settings;
import nightmare404.world.Room;
import nightmare404.battle.Sprites;

// A monster walking around a room. Touching it starts its battle (see GamePanel.update).
//
// A regular monster PATROLS: it walks its route (an aisle, a row of the room) back and forth. If the
// player comes within NOTICE_RANGE, and it can SEE them (nothing solid in between: walls, shelves and
// desks hide the player), it CHASES them, sliding along whatever's in its way, and stepping sideways
// round a desk it's stuck against. If it loses sight of them, it goes to where it last saw them, then
// follows their BREADCRUMBS (where they've just walked, see Player.crumbs) round corners, for up to
// SEARCH_TICKS. With no breadcrumb in sight, or out of time, or stuck for good, it gives up. Then it
// walks back the way it came and carries on its round. Running gets the player away.
// A BOSS stands guard on its spot and doesn't move. Its reach is 2 tiles wide, so standing in a
// 2-tile gap (like the Brute in the middle of the stairs) nobody gets past without a fight.
// When it's beaten it may drop LOOT on that spot (a key, or something of its own, and supplies).
//
// The monsters have no walking frames (only the standing sprite from their battle), so they bob a little.
// (The quadrangle's trees are monsters too, with their own rules: see TreeMonster.)
public class Monster {

    // ============================================================================ DATA STRUCTURE: STACK
    // While a monster chases Kai, it pushes every step it takes onto its trail. When it gives up,
    // it pops them off to walk back to its patrol route, the last step first. Last in, first out.

    private final ArrayDeque<Point> trail = new ArrayDeque<>();   // Where it's been while chasing

    // Chasing: push the spot it just stepped from (the oldest is dropped past MAX_TRAIL steps)
    private void rememberStep(int fromX, int fromY) {
        trail.push(new Point(fromX, fromY));
        if (trail.size() > MAX_TRAIL) trail.removeLast();
    }

    // Given up: pop the last spot and step back onto it
    private void retraceStep() {
        Point back = trail.pop();
        x = back.x;
        y = back.y;
        syncHitbox();
    }

    // ============================================================================ (end of the stack)
    public static final int PATROL_SPEED = 2;           // Pixels per tick (the player walks at 3, sprints at 4)
    public static final int CHASE_SPEED = 3;
    public static final int NOTICE_RANGE = 4 * 32;      // Notices the player within 4 tiles...
    public static final int GIVE_UP_RANGE = 7 * 32;     // ...and loses sight of them 7 tiles away
    private static final int GIVE_UP_STUCK = 45;        // ...or when it's been stuck this many ticks
    private static final int MAX_TRAIL = 900;           // How far back (in ticks) it remembers its way home
    private static final int SEARCH_TICKS = 180;        // Out of sight: how long it follows the player's breadcrumbs (3 s)
    private static final int SIDESTEP_AFTER = 8;        // Stuck chasing this many ticks: it steps sideways...
    private static final int SIDESTEP = 16;             // ...for this many, to get round what's in its way
    protected static final int HEIGHT = 52;   // Drawn size in the world, in pixels
    protected static final int BOSS_HEIGHT = 72;

    public final EnemyDef enemy;
    public final Room room;
    public final boolean boss;
    public boolean defeated;
    public boolean chasing;
    public Loot loot;           // What it drops when it's beaten (bosses), or null
    public boolean lootTaken;

    // Like the player: (x, y) is the top-left of the tile its feet are on, and the hitbox is a
    // 16 x 16 box at its feet
    public int x;
    public int y;
    public final Rectangle solidArea = new Rectangle(0, 0, 16, 16);

    private final Point[] route;            // Patrol waypoints, in pixels; the first is where it starts
    private int target;                     // The waypoint it's walking to
    private int stuck;
    private int lastSeenX;       // Where it's heading: where it last saw the player, or a breadcrumb of theirs
    private int lastSeenY;
    private int searching;                  // Ticks since it last saw the player (while chasing)
    private int sidestep;     // Stepping round something: ticks left, and which way
    private int sideX;
    private int sideY;
    protected final BufferedImage image;    // The battle sprite, scaled once to its size in the world
    protected final int phase;              // So the monsters don't all bob in step

    // routeTiles: {col, row} pairs, the first being where it starts. One pair = it stands still.
    public Monster(EnemyDef enemy, Room room, boolean boss, int ts, int[][] routeTiles) {
        this(enemy, room, boss, ts, boss ? BOSS_HEIGHT : HEIGHT, routeTiles);
    }

    // The same, drawn `height` pixels tall in the world (for monsters of another size, like the trees)
    protected Monster(EnemyDef enemy, Room room, boolean boss, int ts, int height, int[][] routeTiles) {
        this.enemy = Settings.tougher(enemy);   // Tougher on Hard (see Settings)
        this.room = room;
        this.boss = boss;
        route = new Point[routeTiles.length];
        for (int i = 0; i < routeTiles.length; i++) {
            route[i] = new Point(routeTiles[i][0] * ts, routeTiles[i][1] * ts);
        }
        image = scaled(Sprites.get(enemy.sprite, true), height);
        phase = Math.abs(enemy.name.hashCode() + routeTiles[0][0] * 7) % 60;
        reset();
    }

    // Moves it (and its route) dx pixels sideways: to stand between two tiles, like the Brute
    // in the middle of the 2-tile-wide stairs
    public Monster nudge(int dx) {
        for (Point p : route) p.x += dx;
        reset();
        return this;
    }

    // How tall it's drawn in the world, in pixels
    public int drawnHeight() {
        return image.getHeight();
    }

    // The player has just walked into this monster's room. Most monsters don't care (they're on
    // their rounds already); the quadrangle's trees start counting down to waking up.
    public void playerArrived(Player player) {
    }

    // Back to its starting spot, not chasing anyone (after it beats the player, for example)
    public void reset() {
        x = route[0].x;
        y = route[0].y;
        target = route.length > 1 ? 1 : 0;
        chasing = false;
        trail.clear();
        stuck = 0;
        searching = 0;
        sidestep = 0;
        syncHitbox();
    }

    // One step. player: null if the player isn't on this monster's screen (it's a neighbouring
    // hallway screen, in view): then it just walks its round (or back to it).
    public void update(Player player) {
        if (defeated || boss || route.length < 2) return;   // Bosses stand guard
        int dist = player == null ? Integer.MAX_VALUE
                : (int) Math.hypot(player.solidArea.getCenterX() - solidArea.getCenterX(),
                                   player.solidArea.getCenterY() - solidArea.getCenterY());
        boolean sees = dist <= GIVE_UP_RANGE && canSee(player);
        if (sees) {
            lastSeenX = player.x;
            lastSeenY = player.y;
            searching = 0;
        }
        if (!chasing && sees && dist < NOTICE_RANGE) {
            chasing = true;
            stuck = 0;
        } else if (chasing && stuck > GIVE_UP_STUCK) {
            chasing = false;                        // Stuck for good: it gives up
        } else if (chasing && !sees) {
            // Out of sight: it follows the player's breadcrumbs, for a while
            searching++;
            if (player == null || searching > SEARCH_TICKS) {
                chasing = false;
            } else if (x == lastSeenX && y == lastSeenY && !followTrail(player)) {
                chasing = false;                    // Where it was heading, and no breadcrumb in sight: it gives up
            }
        }
        if (!chasing) sidestep = 0;

        if (chasing) {
            int oldX = x;
            int oldY = y;
            if (sidestep > 0) {                     // Stepping round something in its way
                sidestep--;
                for (int i = 0; i < CHASE_SPEED; i++) {
                    if (!tryStep(sideX, sideY)) {
                        sideX = -sideX;             // That way's blocked too: the other way next time
                        sideY = -sideY;
                        sidestep = 0;
                        break;
                    }
                }
            } else {
                chaseStep(lastSeenX, lastSeenY, CHASE_SPEED);   // At the player, or where it's heading
            }
            if (x == oldX && y == oldY) {
                stuck++;
                if (stuck % SIDESTEP_AFTER == 0) startSidestep();
            } else {
                stuck = 0;
                rememberStep(oldX, oldY);
            }
        } else if (!trail.isEmpty()) {
            retraceStep();                          // Retrace its steps back to its route
        } else {
            Point goal = route[target];
            if (x == goal.x && y == goal.y) {
                target = (target + 1) % route.length;
                return;
            }
            int oldX = x;
            int oldY = y;
            stepTowards(goal.x, goal.y, PATROL_SPEED);
            if (x == oldX && y == oldY) target = (target + 1) % route.length;   // Something's in the way: turn round
        }
    }

    // Where it was heading, and the player's not in sight: picks the newest of their breadcrumbs it can
    // see from here (newer than the one it's on) and heads there. False if there isn't one.
    private boolean followTrail(Player player) {
        int on = player.crumbs.indexOf(new Point(lastSeenX, lastSeenY));   // -1: it's not on a breadcrumb
        for (int i = player.crumbs.size() - 1; i > on; i--) {
            Point crumb = player.crumbs.get(i);
            Rectangle there = new Rectangle(crumb.x + 8, crumb.y + 16, 16, 16);   // A hitbox standing on it
            if (room.map.doorTouching(there) != null) continue;               // (It can't step into a doorway)
            if (canSee(there.getCenterX(), there.getCenterY())) {
                lastSeenX = crumb.x;
                lastSeenY = crumb.y;
                return true;
            }
        }
        return false;
    }

    // Stuck: steps sideways for a moment, across the way it's trying to go (towards the side the
    // player is on), to get round a desk or a shelf instead of pushing into it
    private void startSidestep() {
        int dx = lastSeenX - x;
        int dy = lastSeenY - y;
        if (Math.abs(dx) >= Math.abs(dy)) {         // Trying to go across: step up or down
            sideX = 0;
            sideY = dy >= 0 ? 1 : -1;
        } else {                                    // Trying to go up or down: step left or right
            sideX = dx >= 0 ? 1 : -1;
            sideY = 0;
        }
        sidestep = SIDESTEP;
    }

    // True if it's close enough to the player to grab them
    public boolean touches(Player player) {
        return !defeated && reach().intersects(player.solidArea);
    }

    // True if it's been beaten, its loot is still lying there, and the player is standing on it
    public boolean lootUnder(Player player) {
        return defeated && loot != null && !lootTaken && reach().intersects(player.solidArea);
    }

    // The area it grabs from: its hitbox, a little bigger; for a boss, 2 tiles wide
    private Rectangle reach() {
        Rectangle reach = body();
        reach.grow(4, 4);
        return reach;
    }

    // The space it takes up: its hitbox, or for a boss, the 2 tiles it stands across
    protected Rectangle body() {
        return boss ? new Rectangle(x + 16 - 32, y + 8, 64, 24) : new Rectangle(solidArea);
    }

    // True if it stands in the way of this box, so the player can't walk there. Monsters don't
    // (walking into one starts its battle), except a sleeping boss: see SleepingBoss.
    public boolean blocks(Rectangle box) {
        return false;
    }

    // True if nothing solid stands between this monster and the player: it looks along the line between
    // them, a few pixels at a time, for a solid tile (a wall, a shelf, a desk...)
    public boolean canSee(Player player) {
        return canSee(player.solidArea.getCenterX(), player.solidArea.getCenterY());
    }

    // The same, for a point (x1, y1) in the room: nothing solid between it and this monster
    public boolean canSee(double x1, double y1) {
        double x0 = solidArea.getCenterX();
        double y0 = solidArea.getCenterY();
        int steps = (int) (Math.hypot(x1 - x0, y1 - y0) / 8);
        for (int i = 1; i < steps; i++) {
            double t = i / (double) steps;
            int col = (int) ((x0 + (x1 - x0) * t) / 32);
            int row = (int) ((y0 + (y1 - y0) * t) / 32);
            if (col < 0 || row < 0 || col >= room.map.cols || row >= room.map.rows) return false;
            if (room.map.isSolid(col, row)) return false;
        }
        return true;
    }

    // Chasing: moves up to `speed` pixels towards (tx, ty), one pixel at a time. It goes the longer way
    // first (across or down); if that's blocked it tries the other way, so it slides along whatever's in
    // its way instead of stopping dead against it.
    private void chaseStep(int tx, int ty, int speed) {
        for (int i = 0; i < speed; i++) {
            int dx = Integer.signum(tx - x);
            int dy = Integer.signum(ty - y);
            if (dx == 0 && dy == 0) return;
            boolean acrossFirst = Math.abs(tx - x) >= Math.abs(ty - y);
            boolean moved;                      // The longer way first; if that's blocked, the other
            if (acrossFirst) {
                moved = tryStep(dx, 0);
                if (!moved) moved = tryStep(0, dy);
            } else {
                moved = tryStep(0, dy);
                if (!moved) moved = tryStep(dx, 0);
            }
            if (!moved) return;
        }
    }

    // One pixel, if nothing's in the way (Hunter uses it too)
    protected boolean tryStep(int dx, int dy) {
        if (dx == 0 && dy == 0) return false;
        x += dx;
        y += dy;
        syncHitbox();
        if (blocked()) {
            x -= dx;
            y -= dy;
            syncHitbox();
            return false;
        }
        return true;
    }

    // Moves up to `speed` pixels towards (tx, ty), across first, then down; one pixel at a time so it
    // stops flush against walls and furniture, like the player
    private void stepTowards(int tx, int ty, int speed) {
        int moves = speed;
        while (moves > 0 && x != tx) {
            int dx = Integer.signum(tx - x);
            x += dx;
            syncHitbox();
            if (blocked()) {
                x -= dx;
                syncHitbox();
                break;
            }
            moves--;
        }
        while (moves > 0 && y != ty) {
            int dy = Integer.signum(ty - y);
            y += dy;
            syncHitbox();
            if (blocked()) {
                y -= dy;
                syncHitbox();
                break;
            }
            moves--;
        }
    }

    // Walls and furniture block it, it never steps into a doorway, and it stays on its own screen
    protected boolean blocked() {
        return room.map.collides(solidArea) || room.map.doorTouching(solidArea) != null
                || x < 0 || x > room.map.widthPx() - 32;
    }

    protected void syncHitbox() {
        solidArea.x = x + 8;
        solidArea.y = y + 16;
    }

    // Draws it standing on its feet tile, with a shadow; a red "!" over its head while it's chasing
    public void draw(Graphics2D g, long ticks) {
        if (defeated) {
            if (loot != null && !lootTaken) drawLoot(g, ticks);
            return;
        }
        int cx = x + 16;
        int feet = y + 32;
        int lift = (int) Math.round(Math.abs(Math.sin((ticks + phase) / 10.0)) * (boss ? 2 : 3));
        g.setColor(new Color(0, 0, 0, 90));
        g.fillOval(cx - image.getWidth() * 2 / 5, feet - 5, image.getWidth() * 4 / 5, 8);
        g.drawImage(image, cx - image.getWidth() / 2, feet - image.getHeight() - lift, null);
        if (chasing) {
            g.setFont(new Font("Arial", Font.BOLD, 18));
            g.setColor(new Color(200, 20, 20));
            g.drawString("!", cx - 3, feet - image.getHeight() - lift - 4);
        }
    }

    // The dropped loot, glowing where the monster fell: usually a key, but the Whisperer drops three
    // checkout cards and Test Subject X one of its tentacles (see Loot.Look)
    private void drawLoot(Graphics2D g, long ticks) {
        int cx = x + 16;
        int cy = y + 22;
        float pulse = (float) (0.5 + 0.5 * Math.sin(ticks / 12.0));
        g.setColor(new Color(255, 214, 120, (int) (60 + 70 * pulse)));
        g.fillOval(cx - 16, cy - 10, 32, 20);
        Graphics2D k = (Graphics2D) g.create();
        k.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        k.translate(cx, cy - Math.round(2 * pulse));
        if (loot.look == Loot.LOOK_CARDS) {
            drawCards(k);
        } else if (loot.look == Loot.LOOK_TENTACLE) {
            drawTentacle(k, ticks);
        } else {
            drawKey(k);
        }
        k.dispose();
    }

    // Three checkout cards fanned out, every name on them written in
    private static void drawCards(Graphics2D g) {
        for (int i = -1; i <= 1; i++) {
            Graphics2D card = (Graphics2D) g.create();
            card.rotate(Math.toRadians(i * 24));
            card.setColor(new Color(60, 50, 40));
            card.fillRect(-6, -15, 12, 17);                    // Its edge
            card.setColor(new Color(226, 218, 196));
            card.fillRect(-5, -14, 10, 15);                    // The card
            card.setColor(new Color(150, 30, 30));
            card.fillRect(-5, -14, 10, 2);                     // The red band along the top
            card.setColor(new Color(40, 40, 90));
            for (int line = 0; line < 3; line++) {
                card.fillRect(-4, -10 + line * 3, 8, 1);       // The names, in blue pen
            }
            card.dispose();
        }
    }

    // A tentacle, curled up on the floor, its tip still twitching
    private static void drawTentacle(Graphics2D g, long ticks) {
        int twitch = (int) Math.round(Math.sin(ticks / 5.0) * 2);
        int[] xs = {-13, -7, 0, 6, 8, 5, 1 + twitch};
        int[] ys = {5, 7, 5, 1, -5, -9, -7};
        g.setStroke(new BasicStroke(7, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(new Color(80, 46, 40));
        g.drawPolyline(xs, ys, xs.length);                     // Its dark edge...
        g.setStroke(new BasicStroke(4, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(new Color(226, 192, 160));
        g.drawPolyline(xs, ys, xs.length);                     // ...and its pale skin
        g.setColor(new Color(200, 110, 110));
        for (int i = 1; i < xs.length - 1; i++) {
            g.fillOval(xs[i] - 1, ys[i], 2, 2);                // Suckers
        }
    }

    // A key
    private static void drawKey(Graphics2D k) {
        k.rotate(Math.toRadians(-20));
        k.setColor(new Color(60, 40, 10));
        k.fillOval(-11, -6, 12, 12);                       // The bow (the ring)
        k.fillRect(-1, -2, 14, 4);                         // The shaft
        k.fillRect(8, 2, 3, 5);   // The teeth
        k.fillRect(12, 2, 2, 4);
        k.setColor(new Color(232, 184, 70));
        k.fillOval(-10, -5, 10, 10);
        k.fillRect(0, -1, 12, 2);
        k.fillRect(9, 1, 2, 4);
        k.fillRect(12, 1, 1, 3);
        k.setColor(new Color(60, 40, 10));
        k.fillOval(-7, -2, 4, 4);                          // The hole in the bow
    }

    // The sprite scaled to `height` pixels tall (no wider than 1.3 times that), pixel for pixel for
    // small sprites and smoothly for big ones (the Hall Monitor's picture is 1200 x 960)
    protected static BufferedImage scaled(BufferedImage src, int height) {
        if (src == null) {
            BufferedImage missing = new BufferedImage(32, height, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = missing.createGraphics();
            g.setColor(new Color(60, 60, 64));
            g.fillRect(0, 0, 32, height);
            g.dispose();
            return missing;
        }
        while (src.getHeight() > height * 4) {   // A big picture: halve it a few times first, so it stays smooth
            BufferedImage half = new BufferedImage(src.getWidth() / 2, src.getHeight() / 2, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = half.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.drawImage(src, 0, 0, half.getWidth(), half.getHeight(), null);
            g.dispose();
            src = half;
        }
        double fit = Math.min((double) height / src.getHeight(), height * 1.3 / src.getWidth());
        int w = Math.max(1, (int) Math.round(src.getWidth() * fit));
        int h = Math.max(1, (int) Math.round(src.getHeight() * fit));
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = out.createGraphics();
        g.setComposite(AlphaComposite.Src);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, src.getHeight() <= 128
                ? RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR : RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.drawImage(src, 0, 0, w, h, null);
        g.dispose();
        return out;
    }
}
