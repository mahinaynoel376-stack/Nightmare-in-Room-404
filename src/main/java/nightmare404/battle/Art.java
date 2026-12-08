package nightmare404.battle;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.Paint;
import java.awt.Shape;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.QuadCurve2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;

// Small drawings for the battle screen and the game's bottom bar: the first aid kit, the locker items,
// and the attack icons on the incident report
public class Art {
    static final Color OUT = new Color(20, 14, 12);   // The outline colour

    // A copy of g moved to (x, y), with a round 2-pixel pen
    static Graphics2D at(Graphics2D g, double x, double y) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.translate(x, y);
        g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        return g2;
    }

    // Fills a shape, then outlines it
    static void shape(Graphics2D g, Shape s, Paint fill) {
        g.setPaint(fill);
        g.fill(s);
        g.setColor(OUT);
        g.draw(s);
    }

    public static void firstAid(Graphics2D g, double cx, double cy, boolean full) {
        Graphics2D g2 = at(g, cx, cy);
        g2.setColor(OUT);
        g2.draw(new Arc2D.Double(-9, -24, 18, 14, 0, 180, Arc2D.OPEN));
        Color box = new Color(90, 88, 84);
        if (full) box = new Color(206, 200, 184);
        shape(g2, new RoundRectangle2D.Double(-22, -16, 44, 32, 6, 6), new GradientPaint(0, -16, box, 0, 16, box.darker()));
        if (full) g2.setColor(new Color(176, 20, 22));
        else g2.setColor(new Color(70, 40, 40));
        g2.fill(new Rectangle2D.Double(-4, -10, 8, 20));
        g2.fill(new Rectangle2D.Double(-10, -4, 20, 8));
        g2.setColor(new Color(110, 76, 40, 70));
        g2.fill(new Ellipse2D.Double(8, 4, 10, 7));
        g2.dispose();
    }

    // which: 0 = Old Textbook, 1 = Red Pen, 2 = Hall Pass
    public static void item(Graphics2D g, int which, double cx, double cy) {
        Graphics2D g2 = at(g, cx, cy);
        if (which == 0) {
            g2.rotate(Math.toRadians(-8));
            shape(g2, new Rectangle2D.Double(-18, -24, 40, 50), new Color(214, 204, 172));
            shape(g2, new Rectangle2D.Double(-22, -26, 38, 50), new GradientPaint(-22, 0, new Color(40, 66, 48), 16, 0, new Color(26, 44, 32)));
            g2.setColor(new Color(16, 28, 20));
            g2.fill(new Rectangle2D.Double(-22, -26, 7, 50));
            g2.setColor(new Color(170, 150, 90));
            g2.fill(new Rectangle2D.Double(-10, -14, 20, 4));
            g2.fill(new Rectangle2D.Double(-8, -6, 16, 2));
            g2.setColor(new Color(110, 60, 30, 90));
            g2.fill(new Ellipse2D.Double(0, 6, 12, 10));
        } else if (which == 1) {
            g2.rotate(Math.toRadians(-45));
            shape(g2, new RoundRectangle2D.Double(-24, -5, 40, 10, 4, 4), new Color(176, 22, 26));
            shape(g2, new RoundRectangle2D.Double(10, -6, 16, 12, 4, 4), new Color(120, 12, 16));
            shape(g2, new Rectangle2D.Double(12, -9, 12, 3), new Color(160, 160, 166));
            Path2D tip = new Path2D.Double();
            tip.moveTo(-24, -5);
            tip.lineTo(-34, 0);
            tip.lineTo(-24, 5);
            tip.closePath();
            shape(g2, tip, new Color(206, 196, 170));
            g2.setColor(new Color(176, 22, 26));
            g2.fill(new Ellipse2D.Double(-36, -1.5, 3, 3));
        } else {
            g2.setColor(new Color(170, 160, 130));
            g2.draw(new QuadCurve2D.Double(-6, -16, 0, -34, 6, -16));
            shape(g2, new RoundRectangle2D.Double(-26, -16, 52, 30, 6, 6), new GradientPaint(0, -16, new Color(140, 102, 64), 0, 14, new Color(92, 64, 38)));
            g2.setColor(new Color(10, 8, 8));
            g2.fill(new Ellipse2D.Double(-3, -13, 6, 6));
            g2.setFont(new Font(Font.MONOSPACED, Font.BOLD, 13));
            g2.setColor(new Color(36, 24, 14));
            g2.drawString("PASS", -16, 9);
        }
        g2.dispose();
    }

    // A scratch for attacks that scratch out letters, a cross for healing, claw marks for the rest
    static void attackIcon(Graphics2D g, int x, int y, Attack a) {
        Graphics2D g2 = at(g, x, y);
        shape(g2, new Rectangle2D.Double(0, 0, 22, 22), new Color(34, 26, 22));
        g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        if (a.scratch > 0) {
            g2.setColor(new Color(210, 204, 190));
            Path2D p = new Path2D.Double();
            p.moveTo(4, 8);
            p.lineTo(8, 16);
            p.lineTo(12, 6);
            p.lineTo(16, 16);
            p.lineTo(19, 8);
            g2.draw(p);
        } else if (a.heal > 0) {
            g2.setColor(new Color(120, 190, 100));
            g2.draw(new Line2D.Double(11, 5, 11, 17));
            g2.draw(new Line2D.Double(5, 11, 17, 11));
        } else {
            g2.setColor(new Color(200, 30, 30));
            for (int i = 0; i < 3; i++) {
                g2.draw(new Line2D.Double(5 + i * 5, 18, 9 + i * 5, 4));
            }
        }
        g2.dispose();
    }
}
