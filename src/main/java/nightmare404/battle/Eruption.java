package nightmare404.battle;

// Roots about to burst out of the ground on the quadrangle (warn counting down),
// or bursting (burst counting down). See LastStand.
public class Eruption {
    int x;
    int y;
    int warn = LastStand.ROOT_WARN;
    int burst;

    Eruption(int x, int y) {
        this.x = x;
        this.y = y;
    }
}
