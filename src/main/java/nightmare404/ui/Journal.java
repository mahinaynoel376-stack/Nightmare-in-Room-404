package nightmare404.ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.ArrayList;

import nightmare404.entity.Clue;
import nightmare404.entity.SubjectZero;
import nightmare404.main.GamePanel;
import nightmare404.main.Records;
import nightmare404.story.Director;
import nightmare404.story.Quest;
import nightmare404.story.Story;
import nightmare404.world.Floor;
import nightmare404.world.World;

// The journal (J), its pages turned with A / D:
//   This game         every floor's quest, the clues found so far (and "???" for the rest), and the
//                     quadrangle once the player has been out there. W / S choose a clue, E reads it again.
//   4F 3F 2F 1F Outside   a photo card of every monster in that place: its picture if it's been met
//                     (in any game), a silhouette and "???" if not (see Bestiary)
//   Clues & endings   every clue ever found, and every ending ever reached
// All but the first are the records (see main.Records): kept on the computer, so they never reset.
// They're drawn by drawRecords, which the main menu's journal uses too (see RecordsViewer).
// While it's open the world waits.
public class Journal {
    public static final String[] PAGES = {"This game", "4F", "3F", "2F", "1F", "Outside", "Clues & endings"};
    public static final int CLUES_AND_ENDINGS = PAGES.length - 1;
    private static final Font TITLE = new Font(Font.SERIF, Font.BOLD, 30);
    private static final Font HEADING = new Font(Font.SERIF, Font.BOLD, 17);
    private static final Font ENTRY = new Font(Font.SERIF, Font.PLAIN, 16);
    private static final Font SMALL = new Font(Font.SANS_SERIF, Font.PLAIN, 12);
    private static final Color PAPER = new Color(226, 218, 196);
    private static final Color PAPER_LINE = new Color(150, 170, 210);
    private static final Color INK = new Color(34, 26, 20);
    private static final Color FADED = new Color(120, 110, 96);
    private static final Color BLOOD = new Color(150, 20, 20);

    private final GamePanel gp;
    private boolean open;
    private int selected;      // Which of the found clues is chosen
    private int page;          // Which page is showing (see PAGES)

    public Journal(GamePanel gp) {
        this.gp = gp;
    }

    public boolean isOpen() {
        return open;
    }

    public void open() {
        open = true;
        selected = Math.max(0, Math.min(selected, found().size() - 1));
    }

    public void close() {
        open = false;
    }

    // A or D: the page before or after
    public void turn(int step) {
        page = page + step;
        if (page < 0) page = PAGES.length - 1;          // (Round from the first page to the last, and back)
        if (page >= PAGES.length) page = 0;
    }

    public int page() {
        return page;
    }

    public void move(int step) {
        int n = found().size();
        if (n > 0) {
            selected = selected + step;
            if (selected < 0) selected = n - 1;
            if (selected >= n) selected = 0;
        }
    }

    // The clue chosen to read again, or null if none has been found
    public Clue chosen() {
        ArrayList<Clue> found = found();
        return found.isEmpty() ? null : found.get(Math.min(selected, found.size() - 1));
    }

    // The clues found so far, in the order the journal lists them
    private ArrayList<Clue> found() {
        ArrayList<Clue> found = new ArrayList<>();
        for (Floor f = gp.world.top; f != null; f = f.below) {
            if (f.quest == null) continue;
            for (Clue c : f.quest.clues) {
                if (gp.kai.clues.contains(c.id)) found.add(c);
            }
        }
        return found;
    }

    public void draw(Graphics2D g2d) {
        if (!open) return;
        Graphics2D g = (Graphics2D) g2d.create();
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setColor(new Color(0, 0, 0, 170));
        g.fillRect(0, 0, gp.screenWidth, gp.screenHeight);
        int x = 90, y = 30, w = gp.screenWidth - 180, h = gp.screenHeight - 60;
        drawPaper(g, x, y, w, h, page, 0);
        if (page > 0) {                                     // The records
            drawRecords(g, page, x, y, w, h);
            g.setFont(SMALL);
            g.setColor(FADED);
            g.drawString("A / D  turn the page     J or Esc  close", x + 60, y + h - 14);
            g.dispose();
            return;
        }
        Director director = gp.director;
        g.setFont(SMALL);
        g.setColor(FADED);
        String count = "Clues found: " + director.cluesFound() + " of " + director.cluesInAll();
        g.drawString(count, x + w - 20 - g.getFontMetrics().stringWidth(count), y + 44);

        Clue chosen = chosen();
        int ly = y + 92;
        World world = gp.world;
        for (Floor f = world.top; f != null; f = f.below) {
            Quest q = f.quest;
            if (q == null) continue;
            boolean reached = director.seen("floor" + f.number);
            g.setFont(HEADING);
            g.setColor(reached ? INK : FADED);
            String heading = "Floor " + f.number + ":  " + (reached ? q.title : "???");
            if (reached) heading += "   " + q.found(gp.kai.clues) + "/" + q.clues.size();
            g.drawString(heading, x + 60, ly);
            ly += 22;
            g.setFont(ENTRY);
            for (Clue c : q.clues) {
                boolean has = gp.kai.clues.contains(c.id);
                if (has && c == chosen) {
                    g.setColor(BLOOD);
                    g.drawString(">", x + 62, ly);
                }
                g.setColor(has ? INK : FADED);
                g.drawString(has ? c.title + "  (" + c.room.name + ")" : "???", x + 80, ly);
                ly += 22;
            }
        }
        if (director.seen("outside")) {
            g.setFont(HEADING);
            g.setColor(INK);
            g.drawString("Outside:  The Quadrangle", x + 60, ly);
            ly += 22;
            g.setFont(ENTRY);
            SubjectZero zero = world.finalBoss;
            String status = "Trees still standing: " + world.treesLeft() + " of " + world.trees().size();
            if (zero != null && zero.defeated) {
                status = "Subject Zero is gone.";
            } else if (zero != null && zero.awake()) {
                status = "Every tree is down. Subject Zero is awake.";
            }
            g.drawString(status, x + 80, ly);
        }

        g.setFont(SMALL);
        g.setColor(FADED);
        g.drawString(chosen == null ? "A / D  turn the page     J or Esc  close"
                : "W / S  choose     E  read again     A / D  turn the page     J or Esc  close", x + 60, y + h - 14);
        g.dispose();
    }

    // The journal's paper: a sheet of lined school paper with a red margin, "Journal" at the top, and the
    // pages' names along under it (the one showing in ink). firstPage: 1 if there's no game to show (the
    // main menu's journal), so "This game" isn't there at all.
    static void drawPaper(Graphics2D g, int x, int y, int w, int h, int page, int firstPage) {
        g.setColor(PAPER);
        g.fillRect(x, y, w, h);
        g.setColor(PAPER_LINE);
        for (int ly = y + 70; ly < y + h - 10; ly += 22) g.drawLine(x, ly + 5, x + w, ly + 5);
        g.setColor(new Color(190, 60, 60));
        g.drawLine(x + 44, y, x + 44, y + h);
        g.setColor(INK);
        g.drawRect(x, y, w, h);
        g.setFont(TITLE);
        g.drawString("Journal", x + 60, y + 46);
        g.setFont(SMALL);
        int tx = x + 60;
        for (int i = firstPage; i < PAGES.length; i++) {
            boolean on = i == page;
            g.setColor(on ? INK : FADED);
            String name = PAGES[i];
            g.drawString(name, tx, y + 68);
            if (on) g.drawLine(tx, y + 71, tx + g.getFontMetrics().stringWidth(name), y + 71);
            tx += g.getFontMetrics().stringWidth(name) + 24;
        }
    }

    // The records' pages, from every game ever played on this computer (see main.Records): pages 1 to 5,
    // the photo cards of each place's monsters (see Bestiary); the last, the clues and endings.
    // x, y, w, h: the paper.
    public static void drawRecords(Graphics2D g, int page, int x, int y, int w, int h) {
        int top = y + 114, column = (w - 90) / 2;
        if (page < CLUES_AND_ENDINGS) {
            Bestiary.drawPage(g, page - 1, x, y, w, h);
        } else {
            ArrayList<String> clues = Records.clueTitles();
            int inAll = Records.cluesInAll();
            g.setFont(HEADING);
            g.setColor(INK);
            g.drawString("Every clue you've found: " + clues.size() + (inAll > 0 ? " of " + inAll : ""), x + 60, y + 92);
            g.setFont(ENTRY);
            int ly = top;
            if (clues.isEmpty()) {
                g.setColor(FADED);
                g.drawString("None yet. Look in the side rooms.", x + 80, ly);
                ly += 22;
            }
            for (int i = 0; i < clues.size(); i++) {          // Two to a line
                g.setColor(INK);
                g.drawString(clues.get(i), x + 80 + (i % 2) * column, ly);
                if (i % 2 == 1 || i == clues.size() - 1) ly += 22;
            }
            ly += 22;
            g.setFont(HEADING);
            g.setColor(INK);
            g.drawString("Every ending you've reached", x + 60, ly);
            ly += 22;
            g.setFont(ENTRY);
            for (boolean remembered : new boolean[] {true, false}) {
                String title = Story.endingTitle(remembered);
                int times = Records.timesReached(title);
                g.setColor(times > 0 ? INK : FADED);
                String line = "???";                    // (Not reached yet)
                if (times > 0) {
                    String howOften = times + " times";
                    if (times == 1) howOften = "once";
                    line = title + "  (" + howOften + ", first on " + Records.firstReached(title) + ")";
                }
                g.drawString(line, x + 80, ly);
                ly += 22;
            }
        }
    }
}
