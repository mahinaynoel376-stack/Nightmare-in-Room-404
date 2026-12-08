package nightmare404.battle;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;

// The room behind a fight (the top part of the battle screen). Each monster says which one it's
// fought in (EnemyDef.backdrop). Each kind of room is a class that extends this one and draws itself in
// draw(), the same way each kind of monster extends Monster.
// draw() is called every frame, clipped to the stage, so it can animate using battle.ticks (frames since
// the battle began) and battle.light (the flickering ceiling light, 0-1).
public class Backdrop {
    // The battle screen's sizes (the same as BattlePanel's)
    static final int W = BattlePanel.W;
    static final int TOP_H = BattlePanel.TOP_H;
    static final int STAGE_BOTTOM = BattlePanel.STAGE_BOTTOM;
    static final int FLOOR_TOP = BattlePanel.FLOOR_TOP;
    static final String MONO = Font.MONOSPACED;
    static final String SERIF = Font.SERIF;
    static final Color CHALK = BattlePanel.CHALK;

    public void draw(Graphics2D g, BattlePanel battle) {
        // An empty room: each backdrop draws its own
    }

    static Ellipse2D el(double x, double y, double w, double h) {
        return new Ellipse2D.Double(x, y, w, h);
    }

    // Perspective: where a line from the vanishing point (vpx, vpy) to xBottom on the stage's bottom edge is at height y
    static double px(double vpx, double vpy, double xBottom, double y) {
        return vpx + (xBottom - vpx) * (y - vpy) / (STAGE_BOTTOM - vpy);
    }

    // Chalk writing on a board, tilted by deg degrees
    static void chalk(Graphics2D g, String text, double x, double y, double deg, int size, int alpha) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.rotate(Math.toRadians(deg), x, y);
        g2.setFont(new Font(MONO, Font.BOLD, size));
        g2.setColor(new Color(214, 220, 208, alpha));
        g2.drawString(text, (float) x, (float) y);
        g2.dispose();
    }
}
