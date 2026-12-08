package nightmare404.entity;

import nightmare404.battle.EnemyDef;
import nightmare404.world.Room;

// A monster that HUNTS: it comes straight for the player wherever they are in its room, sliding along
// anything in its way and stepping round it if it's stuck. The quadrangle's monsters are hunters: the
// trees (TreeMonster), Subject Zero and its saplings. They're fought out on the map (see
// battle.LastStand), so a hunter can also be STUNNED for a moment: when it grabs the player it reels
// back, and when a strike hits it, it flinches.
public class Hunter extends Monster {
    private static final int STUCK_LIMIT = 20;      // Ticks without moving before it steps round what's in the way
    private static final int SIDESTEP = 36;         // ...for this many ticks

    public int stunned;                             // Ticks left standing still (reeling or flinching)
    private int stuck;
    private int sidestep;
    private int sideX;
    private int sideY;

    protected Hunter(EnemyDef enemy, Room room, boolean boss, int ts, int height, int[][] routeTiles) {
        super(enemy, room, boss, ts, height, routeTiles);
    }

    // Forgets how it was getting round things, and stops reeling (when it's put back in its place)
    protected void resetHunt() {
        stuck = 0;
        sidestep = 0;
        stunned = 0;
    }

    // True while it's after the player (awake, not beaten): it can be struck, and it can grab them.
    // Each kind of hunter (TreeMonster, Sapling, SubjectZero) gives its own answer.
    public boolean hunting() {
        return false;
    }

    // One step towards the player, `speed` pixels: along whichever way is further first, then the other;
    // if both are blocked for a while, step sideways round the obstacle for a bit
    protected void hunt(Player player, int speed) {
        chasing = true;
        if (stunned > 0) {
            stunned--;
            return;
        }
        int oldX = x;
        int oldY = y;
        for (int moves = 0; moves < speed; moves++) {
            if (sidestep > 0) {
                if (!tryStep(sideX, sideY)) {       // Blocked that way too: turn
                    sideX = -sideX;
                    sideY = -sideY;
                }
                continue;
            }
            int dx = Integer.signum(player.x - x);
            int dy = Integer.signum(player.y - y);
            boolean acrossFirst = Math.abs(player.x - x) >= Math.abs(player.y - y);
            boolean moved;                      // The longer way first; if that's blocked, the other
            if (acrossFirst) {
                moved = tryStep(dx, 0);
                if (!moved) moved = tryStep(0, dy);
            } else {
                moved = tryStep(0, dy);
                if (!moved) moved = tryStep(dx, 0);
            }
            if (!moved) break;
        }
        if (sidestep > 0) {
            sidestep--;
        } else if (x == oldX && y == oldY) {
            stuck++;
            if (stuck > STUCK_LIMIT) {        // Step round: at right angles to the way it's trying to go
                boolean acrossFirst = Math.abs(player.x - x) >= Math.abs(player.y - y);
                int way = (phase + stuck) % 2 == 0 ? 1 : -1;
                sideX = acrossFirst ? 0 : way;
                sideY = acrossFirst ? way : 0;
                sidestep = SIDESTEP;
                stuck = 0;
            }
        } else {
            stuck = 0;
        }
    }

    // Knocked dx, dy pixels (by an exploding word: see battle.LastStand), stopping at anything in the way
    public void shove(int dx, int dy) {
        for (int i = 0; i < Math.abs(dx); i++) {
            if (!tryStep(Integer.signum(dx), 0)) break;
        }
        for (int i = 0; i < Math.abs(dy); i++) {
            if (!tryStep(0, Integer.signum(dy))) break;
        }
    }

    // Its middle, in pixels: where strikes fly to
    public int centreX() {
        return x + 16;
    }

    public int centreY() {
        return y + 32 - drawnHeight() / 2;
    }
}
