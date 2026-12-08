package nightmare404.ui;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.HashMap;

import nightmare404.battle.EnemyDef;
import nightmare404.battle.FourthFloorEnemies;
import nightmare404.battle.LaboratoryEnemies;
import nightmare404.battle.LibraryEnemies;
import nightmare404.battle.LobbyEnemies;
import nightmare404.battle.QuadrangleEnemies;
import nightmare404.main.Records;
import nightmare404.battle.Sprites;

// The journal's photo cards: every monster in the school, one page for each place (Floor 4, 3, 2, 1
// and Outside), each as a photo pinned in the journal like a polaroid. A monster the player has met
// (in any game: see main.Records) shows its picture, its name, and how many times it's been beaten.
// One they haven't is a dark silhouette with a "?", and its name is "???".
//
// The lists come from the monsters' files, one per place (FourthFloorEnemies, LibraryEnemies...),
// in the order they're met, the boss last. A new monster goes in its place's list here too.
public class Bestiary {
    public static final String[] PLACES = {"Floor 4: the classrooms", "Floor 3: the library",
            "Floor 2: the labs", "Floor 1: the offices", "Outside: the quadrangle"};

    private static final int CARD_W = 160;
    private static final int CARD_H = 196;
    private static final int PHOTO_W = 140;
    private static final int PHOTO_H = 122;
    private static final int GAP_X = 30;
    private static final int GAP_Y = 18;
    private static final int COLUMNS = 3;
    private static final Font HEADING = new Font(Font.SERIF, Font.BOLD, 17);
    private static final Font NAME = new Font(Font.SERIF, Font.BOLD, 14);
    private static final Font STATUS = new Font(Font.SERIF, Font.ITALIC, 12);
    private static final Font SMALL = new Font(Font.SANS_SERIF, Font.PLAIN, 12);
    private static final Font QUESTION = new Font(Font.SERIF, Font.BOLD, 64);
    private static final Color INK = new Color(34, 26, 20);
    private static final Color FADED = new Color(120, 110, 96);
    private static final Color CARD = new Color(244, 240, 230);
    private static final Color PHOTO_MET = new Color(46, 40, 36);
    private static final Color PHOTO_UNMET = new Color(104, 98, 90);
    private static final Color SHADOW = new Color(14, 12, 10);
    private static final Color TAPE = new Color(222, 214, 170, 190);

    private static final HashMap<String, BufferedImage> silhouettes = new HashMap<>();   // Made once per picture

    // The monsters of place number `place` (0: Floor 4 ... 4: Outside)
    public static ArrayList<EnemyDef> monsters(int place) {
        EnemyDef[] list;
        if (place == 0) {
            list = new EnemyDef[] {FourthFloorEnemies.CEILING_BLOB, FourthFloorEnemies.DESK_MIMIC,
                    FourthFloorEnemies.CHALK_WRAITH, FourthFloorEnemies.CRAWLER, FourthFloorEnemies.HALL_MONITOR,
                    FourthFloorEnemies.BRUTE};
        } else if (place == 1) {
            list = new EnemyDef[] {LibraryEnemies.LIBRARIAN, LibraryEnemies.UNDEAD, LibraryEnemies.BOOKWORM,
                    LibraryEnemies.PAPERGOLEM, LibraryEnemies.WHISPERER};
        } else if (place == 2) {
            list = new EnemyDef[] {LaboratoryEnemies.FLASKSLIME, LaboratoryEnemies.LABASSISTANT,
                    LaboratoryEnemies.SPECIMEN7, LaboratoryEnemies.ANATOMYMODEL, LaboratoryEnemies.TESTSUBJECTX};
        } else if (place == 3) {
            list = new EnemyDef[] {LobbyEnemies.SUBSTITUTE, LobbyEnemies.LEFTOVERS, LobbyEnemies.SHADOWSTALKER,
                    LobbyEnemies.MASCOT, LobbyEnemies.PRINCIPAL};
        } else {
            list = new EnemyDef[] {QuadrangleEnemies.HOLLOW_OAK, QuadrangleEnemies.SAPLING,
                    QuadrangleEnemies.SUBJECT_ZERO};
        }
        ArrayList<EnemyDef> monsters = new ArrayList<EnemyDef>();
        for (EnemyDef enemy : list) monsters.add(enemy);
        return monsters;
    }

    // Every monster, every place
    public static ArrayList<EnemyDef> all() {
        ArrayList<EnemyDef> all = new ArrayList<>();
        for (int place = 0; place < PLACES.length; place++) all.addAll(monsters(place));
        return all;
    }

    // True if the player has met this monster, in any game
    public static boolean met(EnemyDef enemy) {
        return Records.creatures().contains(enemy.name);
    }

    // One place's page of cards, on the journal's paper (x, y, w, h: the paper)
    public static void drawPage(Graphics2D g2d, int place, int x, int y, int w, int h) {
        Graphics2D g = (Graphics2D) g2d.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        ArrayList<EnemyDef> monsters = monsters(place);
        int met = 0;
        for (EnemyDef e : monsters) if (met(e)) met++;
        g.setFont(HEADING);
        g.setColor(INK);
        g.drawString(PLACES[place], x + 60, y + 94);
        g.setFont(SMALL);
        g.setColor(FADED);
        String count = met + " of " + monsters.size() + " met";
        g.drawString(count, x + w - 20 - g.getFontMetrics().stringWidth(count), y + 94);

        int left = x + 60 + (w - 80 - (COLUMNS * CARD_W + (COLUMNS - 1) * GAP_X)) / 2;
        int top = y + 106;
        for (int i = 0; i < monsters.size(); i++) {
            int cx = left + (i % COLUMNS) * (CARD_W + GAP_X);
            int cy = top + (i / COLUMNS) * (CARD_H + GAP_Y);
            drawCard(g, monsters.get(i), cx, cy, i % 2 == 0 ? -1.5 : 1.2);
        }
        g.dispose();
    }

    // One photo card with its top-left at (x, y), tilted a little (degrees), as if pinned in by hand
    private static void drawCard(Graphics2D g2d, EnemyDef enemy, int x, int y, double tilt) {
        Graphics2D g = (Graphics2D) g2d.create();
        g.rotate(Math.toRadians(tilt), x + CARD_W / 2.0, y + CARD_H / 2.0);
        boolean met = met(enemy);
        g.setColor(new Color(0, 0, 0, 60));                 // Its shadow
        g.fillRect(x + 3, y + 4, CARD_W, CARD_H);
        g.setColor(CARD);
        g.fillRect(x, y, CARD_W, CARD_H);
        g.setColor(new Color(200, 192, 176));
        g.drawRect(x, y, CARD_W, CARD_H);

        int px = x + (CARD_W - PHOTO_W) / 2;   // The photo
        int py = y + 10;
        g.setColor(met ? PHOTO_MET : PHOTO_UNMET);
        g.fillRect(px, py, PHOTO_W, PHOTO_H);
        BufferedImage picture = Sprites.get(enemy.sprite, false);
        if (picture != null) drawFitted(g, met ? picture : silhouette(enemy.sprite, picture), px + 8, py + 8, PHOTO_W - 16, PHOTO_H - 12);
        if (!met) {                                         // A big question mark over the shape
            g.setFont(QUESTION);
            g.setColor(new Color(236, 230, 216, 220));
            FontMetrics fm = g.getFontMetrics();
            g.drawString("?", px + (PHOTO_W - fm.stringWidth("?")) / 2, py + PHOTO_H / 2 + 22);
        }
        g.setColor(new Color(0, 0, 0, 90));
        g.setStroke(new BasicStroke(1));
        g.drawRect(px, py, PHOTO_W, PHOTO_H);

        g.setColor(TAPE);                                   // A strip of tape across the top
        g.fillRect(x + CARD_W / 2 - 22, y - 7, 44, 14);

        g.setFont(NAME);                                    // The name, and what's happened
        g.setColor(met ? INK : FADED);
        centred(g, met ? enemy.name : "???", x, y + PHOTO_H + 34);
        g.setFont(STATUS);
        int beaten = Records.timesBeaten(enemy.name);
        String status = "Beaten " + beaten + " times";
        if (!met) {
            status = "Not met yet";
        } else if (beaten == 0) {
            status = "Met";
        } else if (beaten == 1) {
            status = "Beaten once";
        }
        centred(g, status, x, y + PHOTO_H + 54);
        g.dispose();
    }

    // The picture's shape, filled in dark: everything that isn't see-through, in one colour
    private static BufferedImage silhouette(String key, BufferedImage picture) {
        BufferedImage shape = silhouettes.get(key);
        if (shape != null) return shape;
        shape = new BufferedImage(picture.getWidth(), picture.getHeight(), BufferedImage.TYPE_INT_ARGB);
        for (int py = 0; py < picture.getHeight(); py++) {
            for (int px = 0; px < picture.getWidth(); px++) {
                // Each pixel: the shadow's colour, as see-through as the picture is there
                int alpha = new Color(picture.getRGB(px, py), true).getAlpha();
                Color dark = new Color(SHADOW.getRed(), SHADOW.getGreen(), SHADOW.getBlue(), alpha);
                shape.setRGB(px, py, dark.getRGB());
            }
        }
        silhouettes.put(key, shape);
        return shape;
    }

    // Draws the picture as big as fits in the box, centred and standing on its bottom, pixel for pixel
    // if it's small (most of the battle sprites), smoothly if it's big (the Hall Monitor's)
    private static void drawFitted(Graphics2D g, BufferedImage img, int x, int y, int w, int h) {
        double fit = Math.min((double) w / img.getWidth(), (double) h / img.getHeight());
        int dw = (int) Math.round(img.getWidth() * fit);
        int dh = (int) Math.round(img.getHeight() * fit);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setComposite(AlphaComposite.SrcOver);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, img.getHeight() <= 128
                ? RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR : RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g2.drawImage(img, x + (w - dw) / 2, y + h - dh, dw, dh, null);
        g2.dispose();
    }

    private static void centred(Graphics2D g, String text, int x, int y) {
        FontMetrics fm = g.getFontMetrics();
        g.drawString(text, x + (CARD_W - fm.stringWidth(text)) / 2, y);
    }
}
