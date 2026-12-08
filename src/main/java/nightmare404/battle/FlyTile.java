package nightmare404.battle;

// A letter of the word flying at the monster after an attack
public class FlyTile {
    String label;
    int kind;
    int seed;
    double x;
    double y;
    double size;

    FlyTile(String label, int kind, int seed, double x, double y, double size) {
        this.label = label;
        this.kind = kind;
        this.seed = seed;
        this.x = x;
        this.y = y;
        this.size = size;
    }
}
