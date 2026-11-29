package nightmare404.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;

import nightmare404.main.SaveGame;

// The save slots' boxes, one under the other: each says what's saved in it (where, the difficulty,
// health and clues, and when), or "Empty". The pause menu's Save and the main menu's Load Game both
// draw them (see PauseMenu and LoadScreen).
public final class SaveSlots {
    public static final int BOX_H = 72, GAP = 12;
    public static final int HEIGHT = SaveGame.SLOTS * BOX_H + (SaveGame.SLOTS - 1) * GAP;   // All of them

    private static final Font LABEL = new Font(Font.MONOSPACED, Font.BOLD, 13);
    private static final Font PLACE = new Font(Font.SERIF, Font.BOLD, 17);
    private static final Font DETAILS = new Font(Font.SANS_SERIF, Font.PLAIN, 12);
    private static final Color BOX = new Color(24, 20, 18);
    private static final Color CHOSEN = new Color(46, 26, 24);
    private static final Color EDGE = new Color(80, 70, 62);
    private static final Color BLOOD = new Color(156, 15, 23);
    private static final Color PALE = new Color(206, 200, 184);
    private static final Color DIM = new Color(130, 124, 112);

    private SaveSlots() { }

    // Draws the boxes w pixels wide, the first one's top-left at (x, y). selected: the chosen slot (1 to SLOTS).
    public static void draw(Graphics2D g, int x, int y, int w, int selected) {
        for (int slot = 1; slot <= SaveGame.SLOTS; slot++) {
            int by = y + (slot - 1) * (BOX_H + GAP);
            boolean on = slot == selected;
            g.setColor(on ? CHOSEN : BOX);
            g.fillRect(x, by, w, BOX_H);
            g.setColor(on ? BLOOD : EDGE);
            g.setStroke(new BasicStroke(on ? 3 : 1));
            g.drawRect(x, by, w, BOX_H);

            g.setFont(LABEL);
            g.setColor(on ? PALE : DIM);
            g.drawString("SLOT " + slot, x + 14, by + 22);
            String[] summary = SaveGame.summary(slot);
            if (summary == null) {
                g.setFont(PLACE);
                g.setColor(DIM);
                g.drawString("Empty", x + 100, by + 42);
                continue;
            }
            g.setFont(PLACE);
            g.setColor(on ? Color.WHITE : PALE);
            g.drawString(summary[0], x + 100, by + 28);
            g.setFont(DETAILS);
            g.setColor(on ? PALE : DIM);
            g.drawString(summary[1], x + 100, by + 48);
            FontMetrics fm = g.getFontMetrics();
            g.drawString(summary[2], x + w - 14 - fm.stringWidth(summary[2]), by + 64);
        }
    }
}
