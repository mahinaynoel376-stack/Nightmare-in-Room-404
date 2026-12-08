package nightmare404.battle;

import nightmare404.entity.Hunter;

// A strike in flight on the quadrangle (see LastStand): the word, flying at its target
public class Strike {
    double x;
    double y;
    double travelled;
    Hunter target;
    int damage;
    String word;
    String note;
    boolean explodes;       // An exploding word (it blows up when it fells its monster)

    Strike(double x, double y, Hunter target, int damage, String word, String note, boolean explodes) {
        this.x = x;
        this.y = y;
        this.target = target;
        this.damage = damage;
        this.word = word;
        this.note = note;
        this.explodes = explodes;
    }
}
