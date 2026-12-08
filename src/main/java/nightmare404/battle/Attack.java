package nightmare404.battle;

// One of a monster's attacks: its name, how much it hurts, how many of the player's letters it scratches
// out, how much it heals the monster, how often it's picked (weight: higher = more often), and the text
// shown when the mouse is over it.
public class Attack {
    public String name;
    public int damage;
    public int scratch;
    public int heal;
    public int weight;
    public String desc;

    public Attack(String name, int damage, int scratch, int heal, int weight, String desc) {
        this.name = name;
        this.damage = damage;
        this.scratch = scratch;
        this.heal = heal;
        this.weight = weight;
        this.desc = desc;
    }
}
