package nightmare404.battle;

// The player or the monster in a battle: health, and the counters for their animations
public class Fighter {
    int hp;
    int max;
    double shown;        // The health bar slides down to hp
    int shake;           // Frames left shaking (just hit)
    int lunge;           // Frames left lunging forward (attacking)
    int flash;           // Frames left blinking (just hit)
    int attackPose;      // Frames left showing the attack sprite
    double enter;        // Sliding in at the start: 1 = off screen, 0 = in place
    double fade;         // Fading out when beaten: 0 = solid, 1 = gone
    boolean dying;

    void reset(int hp) {
        this.hp = hp;
        shown = hp;
        shake = 0;
        lunge = 0;
        flash = 0;
        attackPose = 0;
        enter = 1;
        fade = 0;
        dying = false;
    }
}
