package nightmare404.ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.ArrayDeque;
import java.util.ArrayList;

import nightmare404.audio.Sound;
import nightmare404.main.GamePanel;
import nightmare404.story.Line;
import nightmare404.battle.Sprites;

// The dialogue box: a box just above the bottom bar that shows a conversation one Line at a time.
// While it's open the world waits (see GamePanel.update).
//
// A conversation is a QUEUE of lines: the box shows the line at the front, and pressing E, Space or
// Enter takes it off (dequeues it) and shows the next. The text types itself out; pressing while it's
// still typing shows the whole line at once. When the queue is empty the box closes and tells the
// Director what was to happen next (for example: a boss's last word, then its battle starts).
public class DialogueBox {
    private GamePanel gp;

    public DialogueBox(GamePanel gp) {
        this.gp = gp;
    }

    // ============================================================================ DATA STRUCTURE: QUEUE
    // A conversation is a queue of lines: open() adds them to the back, and each key press takes
    // the front one off (next(): queue.poll()) and shows the next. First in, first out.

    private ArrayDeque<Line> queue = new ArrayDeque<Line>();   // The lines still to show
    private Line current;           // The line on show (taken off the front), or null when the box is closed

    // What to do when the conversation is over: the names of the Director's actions ("fight",
    // "notice"...), in order. (Two conversations opened one after the other become one, with both actions.)
    private ArrayList<String> actions = new ArrayList<String>();

    // Starts a conversation (or adds its lines to the one on show). `after` is the name of what the
    // Director does when it's over, or null for nothing. Returns false if there was nothing to show:
    // then the caller has to do `after` itself, straight away.
    public boolean open(Line[] lines, String after) {
        for (int i = 0; i < lines.length; i++) log.add(lines[i]);
        if (autoSkip || lines.length == 0) return false;
        for (int i = 0; i < lines.length; i++) queue.add(lines[i]);
        if (after != null) actions.add(after);
        if (current == null) {
            next();
            wait = PRESS_DELAY;
        }
        return true;
    }

    public boolean isOpen() {
        return current != null;
    }

    // One frame: type out more of the line, and act on a key press (pressed = E/Space/Enter went down
    // since the last frame)
    public void update(boolean pressed) {
        if (current == null) return;
        ticks++;
        if (wait > 0) {
            wait--;
            pressed = false;
        }
        int length = current.text.length();
        if (shown < length) {
            int before = (int) shown;
            if (pressed) shown = length;
            else shown = Math.min(length, shown + CHARS_PER_TICK);
            // A typewriter clacks as the words come out (Sound.type keeps it to a dozen a second)
            if (!pressed && (int) shown > before && current.text.charAt(before) != ' ') Sound.type();
            return;
        }
        if (!pressed) return;
        next();
        if (current == null) {
            // The conversation is over: the Director does what was to happen next. (A new list first,
            // because an action may open another conversation, with its own action.)
            ArrayList<String> done = actions;
            actions = new ArrayList<String>();
            for (int i = 0; i < done.size(); i++) gp.director.dialogueDone(done.get(i));
        }
    }

    private void next() {
        current = queue.poll();
        shown = 0;
    }

    // ============================================================================ (end of the queue)

    private static final double CHARS_PER_TICK = 1.5;   // Typing speed: 90 letters a second
    private static final int PRESS_DELAY = 10;          // Ticks before a new conversation takes a key press
    private static final int X = 16, W = 768, H = 132;  // The box (its y is just above the bottom bar)
    private static final int PORTRAIT = 100;            // The face beside the text

    private static final Color RED_PEN = new Color(150, 28, 24);   // Tips are written in red pen
    private static final Font TEXT = new Font(Font.SERIF, Font.PLAIN, 18);
    private static final Font THOUGHT = new Font(Font.SERIF, Font.ITALIC, 18);
    private static final Font NAME = new Font(Font.SERIF, Font.BOLD, 15);
    private static final Font PROMPT = new Font(Font.SANS_SERIF, Font.BOLD, 12);

    private double shown;           // How many of its letters have been typed out so far
    private int wait;               // Ticks left before a key press counts
    private long ticks;             // For the blinking arrow

    // With no screen (the checks and debug tools run headless) nobody can press a key, so every
    // conversation is skipped at once: its lines are still logged, and its action still happens.
    public boolean autoSkip = GraphicsEnvironment.isHeadless();
    private ArrayList<Line> log = new ArrayList<Line>();   // Every line ever opened, oldest first (for the checks)

    // How many lines have been opened so far (for the checks)
    public int linesSaid() {
        return log.size();
    }

    // True if any line ever opened contains this text (for the checks)
    public boolean said(String text) {
        for (int i = 0; i < log.size(); i++) {
            if (log.get(i).text.contains(text)) return true;
        }
        return false;
    }

    // ------------------------------------------------------------------------------------ drawing

    public void draw(Graphics2D g2d, int screenWidth, int bottomBarTop) {
        if (current == null) return;
        Graphics2D g = (Graphics2D) g2d.create();
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int y = bottomBarTop - H - 10;
        int style = current.style;

        // The box: a torn sheet of old paper (see OldPaper), with a strip of tape on it
        OldPaper.draw(g, X, y, W, H, 404, 6, 38, 24);
        OldPaper.tape(g, X + W - 150, y - 6, 64, -4);

        // Who's speaking (or what the paper is), on a torn strip of darker paper over the top-left corner
        String name = null;
        if (style == Line.SPEECH || style == Line.PAPER) name = current.speaker;
        if (style == Line.TIP) name = "HOW TO PLAY";
        if (name != null) {
            g.setFont(NAME);
            FontMetrics nm = g.getFontMetrics();
            String label = name;
            if (style == Line.SPEECH) label = name.toUpperCase();
            int tabW = nm.stringWidth(label) + 24;
            OldPaper.label(g, X + 12, y - 24, tabW, 28, label.length());
            if (style == Line.TIP) g.setColor(RED_PEN);
            else g.setColor(OldPaper.INK);
            g.drawString(label, X + 24, y - 5);
        }

        // The face, if the speaker has one: in a frame of darker paper
        int textX = X + 44;
        BufferedImage face = null;
        if (style == Line.SPEECH && current.portrait != null) face = portrait(current.portrait);
        if (face != null) {
            int px = X + 18;
            int py = y + (H - PORTRAIT) / 2;
            g.setColor(OldPaper.LABEL);
            g.fillRect(px, py, PORTRAIT, PORTRAIT);
            drawFitted(g, face, px + 4, py + 4, PORTRAIT - 8);
            g.setColor(OldPaper.INK);
            g.drawRect(px, py, PORTRAIT, PORTRAIT);
            textX = px + PORTRAIT + 18;
        }

        // The text, wrapped to the box, typed out so far
        if (style == Line.THOUGHT) g.setFont(THOUGHT);
        else g.setFont(TEXT);
        if (style == Line.TIP) g.setColor(RED_PEN);   // (Tips in red pen)
        else g.setColor(OldPaper.INK);
        FontMetrics fm = g.getFontMetrics();
        String text = current.text;
        int visible = (int) shown;                    // How many letters to show
        if (style == Line.THOUGHT) {                  // Thoughts are in brackets
            text = "(" + text + ")";
            visible++;
        }
        if (shown >= current.text.length()) visible = text.length();
        int lineY = y + 34;
        ArrayList<String> lines = wrap(text, fm, X + W - 24 - textX);
        for (int i = 0; i < lines.size(); i++) {
            if (visible <= 0) break;
            String line = lines.get(i);
            g.drawString(line.substring(0, Math.min(line.length(), visible)), textX, lineY);
            visible -= line.length() + 1;
            lineY += 24;
        }

        // A blinking arrow once the whole line is out: press to go on
        if (shown >= current.text.length() && (ticks / 20) % 2 == 0) {
            g.setColor(OldPaper.INK);
            int ax = X + W - 26;
            int ay = y + H - 22;
            g.fillPolygon(new int[] {ax, ax + 12, ax + 6}, new int[] {ay, ay, ay + 8}, 3);
            g.setFont(PROMPT);
            g.drawString("E", ax - 14, ay + 9);
        }
        g.dispose();
    }

    // The speaker's face: their battle sprite, or for Kai the head of the walking sprite
    private static BufferedImage portrait(String key) {
        BufferedImage img = Sprites.get(key, false);
        if (img != null && key.equals(Line.KAI_FACE)) img = img.getSubimage(0, 0, img.getWidth(), img.getHeight() / 2);
        return img;
    }

    // Draws the image as big as fits in a size x size square, centred, pixel for pixel if it's small
    private static void drawFitted(Graphics2D g, BufferedImage img, int x, int y, int size) {
        double fit = Math.min((double) size / img.getWidth(), (double) size / img.getHeight());
        int w = (int) Math.round(img.getWidth() * fit);
        int h = (int) Math.round(img.getHeight() * fit);
        Graphics2D g2 = (Graphics2D) g.create();
        if (img.getHeight() <= 128) {     // Pixel art: keep its pixels sharp
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        } else {
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        }
        g2.drawImage(img, x + (size - w) / 2, y + (size - h) / 2, w, h, null);
        g2.dispose();
    }

    // Splits text into lines no wider than width pixels, breaking between words (and at each \n)
    public static ArrayList<String> wrap(String text, FontMetrics fm, int width) {
        ArrayList<String> lines = new ArrayList<String>();
        String[] paragraphs = text.split("\n");
        for (int p = 0; p < paragraphs.length; p++) {
            String line = "";
            String[] words = paragraphs[p].split(" ");
            for (int i = 0; i < words.length; i++) {
                String longer = words[i];
                if (!line.isEmpty()) longer = line + " " + words[i];
                if (fm.stringWidth(longer) > width && !line.isEmpty()) {
                    lines.add(line);
                    line = words[i];
                } else {
                    line = longer;
                }
            }
            lines.add(line);
        }
        return lines;
    }
}
