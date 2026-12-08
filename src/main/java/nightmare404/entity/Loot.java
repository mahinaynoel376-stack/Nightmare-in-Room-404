package nightmare404.entity;

// What a boss drops where it falls (see Encounters): the key to its floor's way out, and some
// supplies for the battles ahead. found is what the player reads when they pick it up.
public class Loot {
    // What it looks like lying on the floor (see Monster.drawLoot)
    public static final int LOOK_KEY = 0;
    public static final int LOOK_CARDS = 1;
    public static final int LOOK_TENTACLE = 2;

    public String key;
    public String found;
    public int kits;
    public int textbooks;
    public int redPens;
    public int hallPasses;
    public int look;

    public Loot(String key, String found, int kits, int textbooks, int redPens, int hallPasses, int look) {
        this.key = key;
        this.found = found;
        this.kits = kits;
        this.textbooks = textbooks;
        this.redPens = redPens;
        this.hallPasses = hallPasses;
        this.look = look;
    }

    // Most drops look like a key
    public Loot(String key, String found, int kits, int textbooks, int redPens, int hallPasses) {
        this(key, found, kits, textbooks, redPens, hallPasses, LOOK_KEY);
    }

    // "+1 First Aid Kit, +1 Red Pen": the supplies, for the message
    public String supplies() {
        String s = "";
        s = add(s, kits, "First Aid Kit");
        s = add(s, textbooks, "Old Textbook");
        s = add(s, redPens, "Red Pen");
        s = add(s, hallPasses, "Hall Pass");
        return s;
    }

    // Adds "+n what" to the list (with an s if there's more than one)
    private static String add(String s, int n, String what) {
        if (n <= 0) return s;
        if (!s.isEmpty()) s += ", ";
        s += "+" + n + " " + what;
        if (n > 1) s += "s";
        return s;
    }
}
