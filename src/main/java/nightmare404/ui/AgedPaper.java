package nightmare404.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.AffineTransform;
import java.awt.geom.Ellipse2D;
import java.awt.geom.GeneralPath;
import java.awt.geom.Line2D;
import java.awt.image.BufferedImage;
import java.util.Random;

// A sheet of old, abused notebook paper, drawn once into a picture (the dialogue box and the quest note
// in the corner, see DialogueBox and QuestTracker, draw that picture every frame). What makes it look old:
//   a yellowed, uneven colour, darker toward the edges
//   a torn left edge (ripped out of a spiral notebook), ragged sides, a bite out of the bottom
//   water stains and a coffee ring, brown specks (foxing)
//   creases where it was folded
//   scratches and scuffs
//   faded ruled lines and margin, and a strip of old yellowed tape
// The same seed always gives the same sheet, so the paper never changes from one run to the next.
public class AgedPaper {
    public static final Color INK = new Color(40, 30, 22);           // Dark brown-black, like old pen
    public static final Color LABEL = new Color(200, 172, 122);      // Darker paper, behind a portrait
    public static final int PAD = 10;   // Room round the sheet in the picture, for its shadow and the tape
    public static final int FOLD = 14;  // The folded-down bottom-right corner

    // The picture of a sheet w x h, (PAD, PAD) in from its top-left. Ruled lines start ruleTop pixels
    // down the sheet, ruleGap apart. It has a red margin, a strip of tape in the middle, and a folded corner.
    public static BufferedImage render(int w, int h, int ruleTop, int ruleGap, long seed) {
        return render(w, h, ruleTop, ruleGap, 22, w / 2, true, seed);
    }

    // The same, with a choice of: where the red margin is (marginX pixels in; negative for none), where the
    // tape is (tapeX pixels in; negative for none), and whether the bottom-right corner is folded down.
    // A ruleTop below the sheet gives a sheet with no ruled lines (a scrap, or a label).
    public static BufferedImage render(int w, int h, int ruleTop, int ruleGap, int marginX, int tapeX,
                                       boolean fold, long seed) {
        BufferedImage img = new BufferedImage(w + 2 * PAD, h + 2 * PAD, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Random r = new Random(seed);
        GeneralPath sheet = outline(w, h, fold, r);

        // The shadow under it
        g.translate(4, 4);
        g.setColor(new Color(0, 0, 0, 120));
        g.fill(sheet);
        g.translate(-4, -4);

        // The paper: yellowed, a little lighter in the middle than at the corners
        g.setPaint(new GradientPaint(PAD, PAD, new Color(226, 208, 160), PAD + w, PAD + h, new Color(204, 182, 132)));
        g.fill(sheet);

        Shape clip = g.getClip();
        g.clip(sheet);     // Everything below stays on the paper

        // Darker toward the edges, as if it was handled there
        float radius = Math.max(w, h) * 0.78f;
        float[] stops = {0f, 0.55f, 1f};
        Color[] colors = {new Color(120, 84, 40, 0), new Color(120, 84, 40, 0), new Color(110, 72, 30, 130)};
        g.setPaint(new RadialGradientPaint(PAD + w / 2f, PAD + h / 2f, radius, stops, colors));
        g.fillRect(0, 0, img.getWidth(), img.getHeight());

        stains(g, w, h, r);
        foxing(g, w, h, r);
        ruling(g, w, h, ruleTop, ruleGap, marginX, r);
        creases(g, w, h, r);
        scratches(g, w, h, r);

        g.setClip(clip);

        // The edge, and the folded corner
        g.setStroke(new BasicStroke(1f));
        g.setColor(new Color(100, 80, 54, 210));
        g.draw(sheet);
        if (fold) flap(g, w, h);
        if (tapeX >= 0) tape(g, tapeX);
        g.dispose();
        return img;
    }

    // The sheet's outline: a torn left edge, ragged sides, a bite out of the bottom, the corner cut off
    private static GeneralPath outline(int w, int h, boolean fold, Random r) {
        int cut = 0;
        if (fold) cut = FOLD;
        GeneralPath p = new GeneralPath();
        p.moveTo(PAD + tooth(r, 0), PAD);
        for (double x = 7; x < w; x += 7) {                                // Top
            p.lineTo(PAD + x, PAD + jitter(r, 1.0));
        }
        p.lineTo(PAD + w, PAD);
        for (double y = 9; y < h - cut; y += 9) {                          // Right
            p.lineTo(PAD + w + jitter(r, 1.3), PAD + y);
        }
        p.lineTo(PAD + w, PAD + h - cut);
        if (fold) p.lineTo(PAD + w - FOLD, PAD + h);                       // The cut corner
        else p.lineTo(PAD + w, PAD + h);
        double bite = 40 + r.nextInt(Math.max(1, w - 120));                // Bottom, with a bite out of it
        for (double x = w - cut - 6; x > 0; x -= 6) {
            double dip = 0;
            if (Math.abs(x - bite) < 6) dip = -5;
            p.lineTo(PAD + x, PAD + h + jitter(r, 1.5) + dip);
        }
        p.lineTo(PAD, PAD + h);
        for (double y = h - 5; y > 0; y -= 5) {                            // Left: torn teeth
            p.lineTo(PAD + tooth(r, (int) y), PAD + y);
        }
        p.closePath();
        return p;
    }

    // A random amount between -amount and +amount
    private static double jitter(Random r, double amount) {
        return (r.nextDouble() * 2 - 1) * amount;
    }

    // Ripped out of a spiral notebook: every other point is pulled in, a little more or less each time
    private static double tooth(Random r, int row) {
        if (row % 2 == 0) return r.nextDouble() * 1.2;
        return 1.8 + r.nextDouble() * 1.8;
    }

    // Two water stains with a darker rim, and a coffee ring
    private static void stains(Graphics2D g, int w, int h, Random r) {
        for (int i = 0; i < 2; i++) {
            double rw = 18 + r.nextInt(16);
            double rh = 12 + r.nextInt(14);
            double cx = PAD + 20 + r.nextInt(Math.max(1, w - 40));
            double cy = PAD + 20 + r.nextInt(Math.max(1, h - 40));
            Ellipse2D.Double blot = new Ellipse2D.Double(cx - rw, cy - rh, rw * 2, rh * 2);
            g.setColor(new Color(160, 122, 60, 30));
            g.fill(blot);
            g.setStroke(new BasicStroke(1.6f));
            g.setColor(new Color(140, 100, 40, 60));
            g.draw(blot);
        }
        double cx = PAD + w * 0.72;
        double cy = PAD + h * 0.8;
        double cr = 15;
        g.setStroke(new BasicStroke(2.6f));
        g.setColor(new Color(110, 70, 30, 70));
        g.draw(new Ellipse2D.Double(cx - cr, cy - cr, cr * 2, cr * 2));
        g.setStroke(new BasicStroke(1f));
        g.setColor(new Color(110, 70, 30, 40));
        g.draw(new Ellipse2D.Double(cx - cr + 3, cy - cr + 2, cr * 2 - 5, cr * 2 - 4));
    }

    // Little brown specks
    private static void foxing(Graphics2D g, int w, int h, Random r) {
        int n = Math.max(34, w * h / 900);
        for (int i = 0; i < n; i++) {
            double s = 0.6 + r.nextDouble() * 1.2;
            g.setColor(new Color(120, 80, 30, 45 + r.nextInt(70)));
            g.fill(new Ellipse2D.Double(PAD + r.nextInt(w), PAD + r.nextInt(h), s * 2, s * 2));
        }
    }

    // Faded ruled lines and a faded red margin
    private static void ruling(Graphics2D g, int w, int h, int ruleTop, int ruleGap, int marginX, Random r) {
        g.setStroke(new BasicStroke(1f));
        for (int ly = PAD + ruleTop; ly < PAD + h - 6; ly += ruleGap) {
            g.setColor(new Color(120, 140, 160, 90 + r.nextInt(50)));
            g.drawLine(PAD + 4, ly, PAD + w - 4, ly);
        }
        if (marginX >= 0) {
            g.setColor(new Color(170, 80, 76, 140));
            g.drawLine(PAD + marginX, PAD + 2, PAD + marginX, PAD + h - 2);
        }
    }

    // Where it was folded: a dark line with a pale one beside it
    private static void creases(Graphics2D g, int w, int h, Random r) {
        g.setStroke(new BasicStroke(1f));
        boolean wide = w > 2 * h;                  // A wide sheet was folded in thirds, a narrow one in half
        double vx;
        if (wide) vx = PAD + w * 0.33;
        else vx = PAD + w * (0.5 + r.nextDouble() * 0.1);
        double vx2 = PAD + w * 0.67;
        double hy = PAD + h * (0.55 + r.nextDouble() * 0.12);
        for (int side = 0; side < 2; side++) {
            if (side == 0) g.setColor(new Color(80, 60, 34, 55));
            else g.setColor(new Color(255, 250, 232, 80));
            g.draw(new Line2D.Double(vx + side, PAD, vx + side + jitter(r, 2), PAD + h));
            if (wide) g.draw(new Line2D.Double(vx2 + side, PAD, vx2 + side + jitter(r, 2), PAD + h));
            else g.draw(new Line2D.Double(PAD, hy + side, PAD + w, hy + side + jitter(r, 2)));
        }
    }

    // Scratches (dark ones, where the paper has been gouged, and pale ones, where it's been scuffed)
    private static void scratches(Graphics2D g, int w, int h, Random r) {
        g.setStroke(new BasicStroke(0.8f));
        int dark = Math.max(18, w * h / 2200);
        for (int i = 0; i < dark; i++) {
            double x = PAD + r.nextInt(w);
            double y = PAD + r.nextInt(h);
            double len = 10 + r.nextInt(26);
            double a;                              // The angle: mostly across, some steeply down
            if (r.nextBoolean()) a = jitter(r, 0.5);
            else a = 1.1 + jitter(r, 0.4);
            g.setColor(new Color(70, 50, 30, 30 + r.nextInt(30)));
            g.draw(new Line2D.Double(x, y, x + Math.cos(a) * len, y + Math.sin(a) * len));
        }
        int pale = Math.max(12, w * h / 3200);
        for (int i = 0; i < pale; i++) {
            double x = PAD + r.nextInt(w);
            double y = PAD + r.nextInt(h);
            double len = 8 + r.nextInt(22);
            double a = jitter(r, 0.7);
            g.setColor(new Color(252, 246, 226, 80 + r.nextInt(50)));
            g.draw(new Line2D.Double(x, y, x + Math.cos(a) * len, y + Math.sin(a) * len));
        }
        for (int i = 0; i < 3; i++) {              // Wide pale scuffs
            AffineTransform keep = g.getTransform();
            g.rotate(jitter(r, 0.6), PAD + r.nextInt(w), PAD + r.nextInt(h));
            g.setColor(new Color(255, 250, 235, 34));
            g.fill(new Ellipse2D.Double(PAD + r.nextInt(w) - 20, PAD + r.nextInt(h), 46, 4));
            g.setTransform(keep);
        }
    }

    // The folded-down corner, bottom right
    private static void flap(Graphics2D g, int w, int h) {
        GeneralPath tri = new GeneralPath();
        tri.moveTo(PAD + w, PAD + h - FOLD);
        tri.lineTo(PAD + w - FOLD, PAD + h);
        tri.lineTo(PAD + w - FOLD, PAD + h - FOLD);
        tri.closePath();
        g.setColor(new Color(190, 168, 120));
        g.fill(tri);
        g.setColor(new Color(100, 80, 54, 210));
        g.draw(tri);
    }

    // A strip of old, yellowed tape, a little crooked, its ends torn
    private static void tape(Graphics2D g, int tapeX) {
        AffineTransform keep = g.getTransform();
        g.rotate(Math.toRadians(-3), PAD + tapeX, PAD);
        int tw = 52;
        int th = 13;
        int tx = PAD + tapeX - tw / 2;
        int ty = PAD - 6;
        GeneralPath p = new GeneralPath();
        p.moveTo(tx, ty);
        p.lineTo(tx + tw, ty);
        for (int i = 0; i <= 4; i++) {             // The torn right end: every other point sticks out
            int out = 0;
            if (i % 2 != 0) out = 3;
            p.lineTo(tx + tw + out, ty + i * th / 4.0);
        }
        p.lineTo(tx, ty + th);
        for (int i = 4; i >= 0; i--) {             // ...and the torn left end
            int out = 0;
            if (i % 2 != 0) out = -3;
            p.lineTo(tx + out, ty + i * th / 4.0);
        }
        p.closePath();
        g.setColor(new Color(210, 192, 128, 160));
        g.fill(p);
        g.setColor(new Color(150, 128, 70, 120));
        g.draw(p);
        g.setColor(new Color(255, 248, 210, 60)); // The shine along it
        g.drawLine(tx + 3, ty + 3, tx + tw - 3, ty + 3);
        g.setTransform(keep);
    }
}
