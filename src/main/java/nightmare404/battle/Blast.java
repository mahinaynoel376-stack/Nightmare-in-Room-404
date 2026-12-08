package nightmare404.battle;

// An exploding word going off on the quadrangle, for the drawing (see LastStand)
public class Blast {
    int x;
    int y;
    long born;      // The frame it went off

    Blast(int x, int y, long born) {
        this.x = x;
        this.y = y;
        this.born = born;
    }
}
