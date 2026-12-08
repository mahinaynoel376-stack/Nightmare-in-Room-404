package nightmare404.battle;

// A monster: what it's called, its sprite (name.png, plus name_attack.png and name_hurt.png),
// its health, the sign shown at the top of the battle, a note for the incident report, its attacks,
// and the background it's fought in. The monsters themselves are in the *Enemies files.
public class EnemyDef {
    public String name;
    public String sprite;
    public int maxHp;
    public String room;
    public String notes;
    public Attack[] attacks;
    public Backdrop backdrop;   // (null for the quadrangle's monsters: they're fought outside)

    public EnemyDef(String name, String sprite, int maxHp, String room, String notes, Attack[] attacks, Backdrop backdrop) {
        this.name = name;
        this.sprite = sprite;
        this.maxHp = maxHp;
        this.room = room;
        this.notes = notes;
        this.attacks = attacks;
        this.backdrop = backdrop;
    }
}
