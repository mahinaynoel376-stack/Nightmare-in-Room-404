package nightmare404.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.ArrayList;

import nightmare404.entity.Clue;
import nightmare404.entity.SubjectZero;
import nightmare404.main.GamePanel;
import nightmare404.story.Objectives;
import nightmare404.story.Quest;
import nightmare404.world.Floor;
import nightmare404.world.World;

// The objective, as a note taped up in the top-right corner: a scrap of old, scratched, stained paper (see
// AgedPaper), a little crooked, written in faded pen. On it, top to bottom:
//   the floor's quest, underlined
//   NEXT: what to do now, in red pen (see story.Objectives). When it changes, it's highlighted for a
//         moment, as if someone ran a marker over it, so a new step isn't missed.
//   the floor's clues, ticked off as they're found. One not found yet says which room it's in.
//   how many clues Kai has found in the whole school (all of them is the good ending)
// Outside, the checklist is the trees, Subject Zero, and the south gate instead.
public class QuestTracker {
    private static final Font TITLE = new Font(Font.SERIF, Font.BOLD, 14);
    private static final Font HAND = new Font(Font.SERIF, Font.ITALIC, 13);
    private static final Font LABEL = new Font(Font.SANS_SERIF, Font.BOLD, 10);
    private static final Font SMALL = new Font(Font.SANS_SERIF, Font.PLAIN, 10);
    private static final Color INK = new Color(40, 46, 84);         // Blue pen, faded with age
    private static final Color RED_PEN = new Color(156, 30, 28);    // Red pen, a little browned
    private static final Color FADED = new Color(92, 78, 62);       // Not found yet
    private static final Color MARKER = new Color(250, 226, 80);    // The highlighter, over a new step

    private static final int WIDTH = 240;
    private static final int LINE = 17;                             // Line spacing
    private static final int TOP = 44;                              // Where the first line is
    private static final int TEXT_X = 28;                           // Where the writing starts (right of the margin)
    private static final int HIGHLIGHT = 120;                       // Frames a new step stays highlighted (2 s)

    private final GamePanel gp;
    private String shownNext = "";                                  // The step on the note
    private long nextSince;                                         // When it changed (gp.ticks)
    private BufferedImage paper;                                    // The sheet, drawn once (see AgedPaper)
    private int paperHeight;                                        // ...for a note this tall

    public QuestTracker(GamePanel gp) {
        this.gp = gp;
    }

    public void draw(Graphics2D g2d) {
        String title;
        // The lines of the checklist: their text, and whether their box is ticked
        ArrayList<String> rows = new ArrayList<String>();
        ArrayList<Boolean> ticked = new ArrayList<Boolean>();
        World world = gp.world;
        if (gp.currentRoom.outdoors) {
            SubjectZero zero = world.finalBoss;
            title = "The Quadrangle";
            int trees = world.trees().size();
            int left = world.treesLeft();
            rows.add("Fell the trees: " + (trees - left) + " of " + trees);
            ticked.add(left == 0);
            if (left == 0) {
                rows.add("Beat Subject Zero");
                ticked.add(zero != null && zero.defeated);
            }
            if (gp.dawn.on()) {
                rows.add("Walk out the south gate");
                ticked.add(false);
            }
        } else {
            Floor floor = gp.currentRoom.floor;
            Quest quest = floor.quest;
            if (quest == null) return;
            title = quest.title;
            for (int i = 0; i < quest.clues.size(); i++) {
                Clue c = quest.clues.get(i);
                boolean found = gp.kai.clues.contains(c.id);
                // Not found yet: where to look. The logbook pages say what they are, because finding
                // them is the floor's whole job.
                if (found) rows.add(c.title);
                else if (floor.number == 4) rows.add("Logbook page — " + c.room.name);
                else rows.add("???  — " + c.room.name);
                ticked.add(found);
            }
        }
        String total = "Clues found: " + gp.director.cluesFound() + " / " + gp.director.cluesInAll();

        // What to do next, wrapped to fit beside its label. A new step: remember when, to highlight it.
        String next = Objectives.next(gp);
        if (!next.equals(shownNext)) {
            shownNext = next;
            nextSince = gp.ticks;
        }
        FontMetrics labelFm = g2d.getFontMetrics(LABEL);
        int labelW = labelFm.stringWidth("NEXT ") + 2;
        ArrayList<String> nextLines = new ArrayList<String>();
        if (!next.isEmpty()) nextLines = TextWrap.wrap(next, g2d.getFontMetrics(HAND), WIDTH - TEXT_X - labelW - 10);

        int lines = nextLines.size() + rows.size();
        int h = TOP + lines * LINE + 30;
        int x = gp.screenWidth - WIDTH - 16;
        int y = 10;
        Graphics2D g = (Graphics2D) g2d.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.rotate(Math.toRadians(1.5), x + WIDTH / 2.0, y + h / 2.0);     // Taped up a little crooked

        // The paper: old, torn, stained and scratched, with its corner folded down, taped up (see
        // AgedPaper). It's drawn again only when the note gets taller or shorter.
        if (paper == null || paperHeight != h) {
            paper = AgedPaper.render(WIDTH, h, TOP + 4, LINE, 404L);
            paperHeight = h;
        }
        g.drawImage(paper, x - AgedPaper.PAD, y - AgedPaper.PAD, null);

        // The quest, underlined
        g.setFont(TITLE);
        g.setColor(INK);
        g.drawString(title, x + TEXT_X, y + 20);
        g.setStroke(new BasicStroke(1.2f));
        g.drawLine(x + TEXT_X, y + 23, x + TEXT_X + g.getFontMetrics().stringWidth(title), y + 23);

        // NEXT: the step, in red pen; a new one highlighted for a moment, fading
        int ly = y + TOP + 1;
        if (!nextLines.isEmpty()) {
            long age = gp.ticks - nextSince;
            if (age < HIGHLIGHT) {
                int alpha = (int) (170 * (1 - age / (double) HIGHLIGHT));
                g.setColor(new Color(MARKER.getRed(), MARKER.getGreen(), MARKER.getBlue(), alpha));
                g.fillRect(x + TEXT_X - 3, ly - 12, WIDTH - TEXT_X - 6, nextLines.size() * LINE);
            }
            g.setFont(LABEL);
            g.setColor(RED_PEN);
            g.drawString("NEXT", x + TEXT_X, ly - 1);
            g.setFont(HAND);
            for (int i = 0; i < nextLines.size(); i++) {
                g.drawString(nextLines.get(i), x + TEXT_X + labelW, ly);
                ly += LINE;
            }
        }

        // The checklist, each line written a little off the straight, as by hand
        g.setFont(HAND);
        for (int i = 0; i < rows.size(); i++) {
            Graphics2D rg = (Graphics2D) g.create();
            rg.rotate(((i * 7 + 3) % 5 - 2) * 0.004, x + TEXT_X, ly);
            int tx = x + TEXT_X;
            rg.setColor(INK);
            rg.drawRect(tx, ly - 10, 9, 9);
            if (ticked.get(i)) {                                     // A red tick, gone over twice
                rg.setColor(RED_PEN);
                rg.setStroke(new BasicStroke(2f));
                rg.drawLine(tx + 1, ly - 5, tx + 4, ly - 1);
                rg.drawLine(tx + 4, ly - 1, tx + 11, ly - 12);
                rg.setStroke(new BasicStroke(0.8f));
                rg.drawLine(tx + 2, ly - 4, tx + 5, ly - 1);
                rg.drawLine(tx + 5, ly - 1, tx + 12, ly - 11);
            }
            tx += 15;
            if (ticked.get(i)) rg.setColor(INK);
            else rg.setColor(FADED);
            rg.drawString(rows.get(i), tx, ly);
            rg.dispose();
            ly += LINE;
        }

        // The total, and where the journal is
        g.setColor(INK);
        g.drawString(total, x + TEXT_X, ly + 2);
        g.setFont(SMALL);
        g.setColor(FADED);
        g.drawString("J  journal", x + WIDTH - 62, y + h - 6);
        g.dispose();
    }
}
