package nightmare404.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.TexturePaint;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.Random;

import javax.imageio.ImageIO;

// A sheet of old paper: what the janitor's notes, the pages Kai finds (see DialogueBox) and the note
// in the corner (see QuestTracker) are written on. Aged yellow, grainy, with torn edges that go darker
// where the paper has been handled, a few stains and a coffee ring, and the bottom-right corner
// folded over.
//
// The torn edge comes from a seed: the same seed gives the same edge every frame, so it doesn't
// flicker. The grain is a picture that tiles (made by tools/art/make_paper_grain.py).
public final class OldPaper {
    public static final Color INK = new Color(40, 30, 22);           // Dark brown-black, like old pen
    public static final Color LABEL = new Color(200, 172, 122);      // A darker strip of paper, for a title tab
    private static final Color PAPER = new Color(222, 202, 156);     // (If the grain picture is missing)
    private static final Color EDGE = new Color(96, 70, 40);
    private static final Color BURN = new Color(110, 76, 36, 60);    // The darker band along the edges
    private static final Color STAIN = new Color(140, 100, 50, 26);
    private static final Color RING = new Color(130, 92, 50, 70);    // A coffee ring
    private static final Color RULE = new Color(150, 128, 96, 60);   // Faint ruled lines
    private static final Color TAPE = new Color(236, 226, 190, 150);
    private static final int FOLD = 14;                              // The folded corner

    private static BufferedImage grain;
    private static boolean loaded;

    private OldPaper() { }

    // The sheet, filling (x, y, w, h). rough: how deep the tears go (in pixels). ruled: faint lines,
    // starting firstRule pixels down, every gap pixels.
    public static void draw(Graphics2D g2d, int x, int y, int w, int h, long seed, int rough,
                            int firstRule, int gap) {
        Graphics2D g = (Graphics2D) g2d.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Polygon sheet = torn(x, y, w, h, seed, rough);

        g.setColor(new Color(0, 0, 0, 110));                         // Its shadow
        g.translate(4, 4);
        g.fillPolygon(sheet);
        g.translate(-4, -4);

        BufferedImage texture = grain();                             // The paper
        if (texture != null) {
            g.setPaint(new TexturePaint(texture, new Rectangle(x, y, texture.getWidth(), texture.getHeight())));
        } else {
            g.setColor(PAPER);
        }
        g.fillPolygon(sheet);

        Graphics2D inside = (Graphics2D) g.create();                 // Everything on it stays on it
        inside.clip(sheet);
        Random rng = new Random(seed);
        inside.setColor(STAIN);                                      // Stains
        for (int i = 0; i < 3; i++) {
            int sw = 40 + rng.nextInt(60), sh = 14 + rng.nextInt(20);
            inside.fillOval(x + rng.nextInt(Math.max(1, w - sw)), y + rng.nextInt(Math.max(1, h - sh)), sw, sh);
        }
        if (gap > 0) {                                               // Ruled lines
            inside.setColor(RULE);
            for (int ly = y + firstRule; ly < y + h - 4; ly += gap) inside.drawLine(x + 4, ly, x + w - 4, ly);
        }
        int ring = Math.min(34, h / 3);                              // A coffee ring, low on the right
        int rx = x + w - ring - 30 - rng.nextInt(Math.max(1, w / 3)), ry = y + h - ring - 12;
        inside.setColor(RING);
        inside.setStroke(new BasicStroke(2f));
        inside.drawOval(rx, ry, ring, ring);
        inside.setStroke(new BasicStroke(1f));
        inside.drawOval(rx + 2, ry + 1, ring - 3, ring - 2);
        inside.setColor(BURN);                                       // Darker where it's been handled
        inside.setStroke(new BasicStroke(10f));
        inside.drawPolygon(sheet);
        inside.dispose();

        g.setColor(EDGE);
        g.setStroke(new BasicStroke(1.2f));
        g.drawPolygon(sheet);

        int fx = x + w, fy = y + h;                                  // The folded corner
        g.setColor(new Color(186, 160, 112));
        g.fillPolygon(new int[] {fx - FOLD, fx - FOLD, fx}, new int[] {fy, fy - FOLD, fy - FOLD}, 3);
        g.setColor(EDGE);
        g.drawPolygon(new int[] {fx - FOLD, fx - FOLD, fx}, new int[] {fy, fy - FOLD, fy - FOLD}, 3);
        g.dispose();
    }

    // A strip of tape across the top edge, at (x, y), a little crooked
    public static void tape(Graphics2D g2d, int x, int y, int w, double degrees) {
        Graphics2D g = (Graphics2D) g2d.create();
        g.rotate(Math.toRadians(degrees), x + w / 2.0, y + 6);
        g.setColor(TAPE);
        g.fillRect(x, y, w, 12);
        g.setColor(new Color(170, 150, 110, 120));
        g.drawLine(x, y, x, y + 12);
        g.drawLine(x + w, y, x + w, y + 12);
        g.dispose();
    }

    // A title tab: a smaller torn strip of darker paper, at (x, y)
    public static void label(Graphics2D g2d, int x, int y, int w, int h, long seed) {
        Graphics2D g = (Graphics2D) g2d.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Polygon strip = torn(x, y, w, h, seed, 2);
        g.setColor(new Color(0, 0, 0, 90));
        g.translate(2, 2);
        g.fillPolygon(strip);
        g.translate(-2, -2);
        g.setColor(LABEL);
        g.fillPolygon(strip);
        g.setColor(EDGE);
        g.drawPolygon(strip);
        g.dispose();
    }

    // The outline of a sheet with torn edges: points every few pixels round the rectangle, each
    // pushed in by up to rough pixels (the top and bottom tear more than the sides). The corner
    // at the bottom right is cut off for the fold.
    private static Polygon torn(int x, int y, int w, int h, long seed, int rough) {
        Random rng = new Random(seed);
        Polygon p = new Polygon();
        int step = 7;
        for (int px = x; px < x + w; px += step) p.addPoint(px, y + rng.nextInt(rough + 1));          // Top
        for (int py = y; py < y + h - FOLD; py += step) p.addPoint(x + w - rng.nextInt(rough / 2 + 1), py);   // Right
        p.addPoint(x + w, y + h - FOLD);                                                              // The fold
        p.addPoint(x + w - FOLD, y + h);
        for (int px = x + w - FOLD; px > x; px -= step) p.addPoint(px, y + h - rng.nextInt(rough + 1));   // Bottom
        for (int py = y + h; py > y; py -= step) p.addPoint(x + rng.nextInt(rough / 2 + 1), py);      // Left
        return p;
    }

    private static BufferedImage grain() {
        if (!loaded) {
            loaded = true;
            try (InputStream in = OldPaper.class.getResourceAsStream("/ui/paper_grain.png")) {
                if (in != null) grain = ImageIO.read(in);
            } catch (Exception e) {
                grain = null;
            }
        }
        return grain;
    }
}
