package nightmare404.battle;

// One letter on the battle's 4 x 4 grid
public class LetterTile {
    // What kind of tile it is. Bonus tiles are made by spelling long words:
    // GREEN heals, GOLD does x1.5 damage, CRYSTAL x2 damage.
    public static final int NORMAL = 0;
    public static final int GREEN = 1;
    public static final int GOLD = 2;
    public static final int CRYSTAL = 3;

    char ch;                 // The letter ('q' is shown as "Qu")
    int kind = NORMAL;
    int scratched;           // Turns left scratched out by the monster (0 = usable)
    boolean selected;        // In the word being spelled
    double drop = 1;         // The drop-in animation: 1 = just appeared, 0 = in place
    int sparkle;             // Frames left of the sparkle when it became a bonus tile
    int seed;                // So every card has its own stains

    LetterTile(char ch, int seed) {
        this.ch = ch;
        this.seed = seed;
    }

    // The letter as shown on the tile
    String label() {
        if (ch == 'q') return "Qu";
        return String.valueOf(Character.toUpperCase(ch));
    }

    // The letters it adds to a word
    String letters() {
        if (ch == 'q') return "qu";
        return String.valueOf(ch);
    }
}
