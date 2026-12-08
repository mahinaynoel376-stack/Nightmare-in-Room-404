package nightmare404.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import nightmare404.main.SaveGame;

// The pause menu (Esc, out of battle): the game stops, and a small list sits over it.
//   Resume     back to the game (Esc does the same)
//   Save       shows the save slots' boxes (see SaveSlots): pick one to save into. A slot that already
//              has a save asks first, in a box over the slots ("Overwrite Slot 2?"): E saves over it,
//              Esc keeps the old save. Esc on the slots goes back to the list.
//   Main Menu  back to the main menu, with this game waiting there under Continue
// W / S choose, E, Space or Enter picks. What happens is up to GamePanel (see updatePause and
// pausePick); this keeps track of the choices and draws them.
public class PauseMenu {
    public static final int RESUME = 0;
    public static final int SAVE = 1;
    public static final int MAIN_MENU = 2;
    private static final String[] ITEMS = {"Resume", "Save", "Main Menu"};

    private static final Font TITLE = new Font(Font.SERIF, Font.BOLD, 34);
    private static final Font ITEM = new Font(Font.MONOSPACED, Font.PLAIN, 24);
    private static final Font SMALL = new Font(Font.SANS_SERIF, Font.PLAIN, 13);
    private static final Color BOX = new Color(8, 6, 6, 235);
    private static final Color BLOOD = new Color(156, 15, 23);
    private static final Color PALE = new Color(206, 200, 184);
    private static final Color DIM = new Color(130, 124, 112);
    private static final Color GOLD = new Color(232, 184, 70);

    private boolean open;
    private int selected;
    private boolean choosingSlot;           // The save slots are showing (after Save)
    private int slot = 1;                   // The chosen slot (1 to SaveGame.SLOTS)
    private boolean askingToOverwrite;      // The chosen slot has a save: picking it again saves over it
    private String message = "";            // "Saved to slot 2.", or why it couldn't be

    public boolean isOpen() {
        return open;
    }

    public void open() {
        open = true;
        selected = RESUME;
        choosingSlot = false;
        askingToOverwrite = false;
        message = "";
    }

    public void close() {
        open = false;
    }

    // W or S: the line, or the slot, above or below
    public void move(int step) {
        if (choosingSlot) {
            slot = slot + step;
            if (slot < 1) slot = SaveGame.SLOTS;
            if (slot > SaveGame.SLOTS) slot = 1;
            askingToOverwrite = false;
        } else {
            selected = selected + step;
            if (selected < 0) selected = ITEMS.length - 1;
            if (selected >= ITEMS.length) selected = 0;
        }
        message = "";
    }

    public int selected() {
        return selected;
    }

    // ---- The save slots

    public void showSlots() {
        choosingSlot = true;
        askingToOverwrite = false;
        message = "";
    }

    // Back from the slots to the list
    public void hideSlots() {
        choosingSlot = false;
        askingToOverwrite = false;
    }

    public boolean choosingSlot() {
        return choosingSlot;
    }

    public int slot() {
        return slot;
    }

    public boolean askingToOverwrite() {
        return askingToOverwrite;
    }

    // The chosen slot has a save in it: ask before saving over it (a box over the slots, see draw)
    public void askToOverwrite() {
        askingToOverwrite = true;
        message = "Slot " + slot + " has a save in it. Press E again to save over it.";
    }

    // "No" to saving over it: the old save stays, and the slots are still showing
    public void cancelOverwrite() {
        askingToOverwrite = false;
        message = "Slot " + slot + " was kept as it was.";
    }

    public void say(String text) {
        message = text;
    }

    public void draw(Graphics2D g2d, int width, int height) {
        if (!open) return;
        Graphics2D g = (Graphics2D) g2d.create();
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setColor(new Color(0, 0, 0, 160));               // The game, darkened behind it
        g.fillRect(0, 0, width, height);

        int w = choosingSlot ? 520 : 320;
        int h = choosingSlot ? 110 + SaveSlots.HEIGHT : 250;
        int x = (width - w) / 2;
        int y = (height - h) / 2 - 20;
        g.setColor(BOX);
        g.fillRect(x, y, w, h);
        g.setColor(BLOOD);
        g.setStroke(new BasicStroke(2));
        g.drawRect(x, y, w, h);

        g.setFont(TITLE);
        g.setColor(PALE);
        centred(g, choosingSlot ? "Save" : "Paused", x, w, y + 46);

        if (choosingSlot) {
            SaveSlots.draw(g, x + 20, y + 64, w - 40, slot);
        } else {
            g.setFont(ITEM);
            for (int i = 0; i < ITEMS.length; i++) {
                int iy = y + 105 + i * 40;
                boolean on = i == selected;
                if (on) {
                    g.setColor(BLOOD);
                    g.fillRect(x + 60, iy - 9, 20, 5);
                }
                g.setColor(on ? Color.WHITE : DIM);
                g.drawString(ITEMS[i], x + (on ? 92 : 84), iy);
            }
        }

        if (choosingSlot && askingToOverwrite) {
            drawOverwriteBox(g, x, y, w, h);
            g.dispose();
            return;
        }

        g.setFont(SMALL);
        if (!message.isEmpty()) {
            g.setColor(GOLD);
            centred(g, message, x, w, y + h - 32);
        }
        g.setColor(DIM);
        centred(g, choosingSlot ? "W / S  choose a slot     E  save     Esc  back"
                : "W / S  choose     E  pick     Esc  resume", x, w, y + h - 12);
        g.dispose();
    }

    // "Overwrite Slot 2?": a box over the slots, saying what's in the slot now and that it'll be replaced
    private void drawOverwriteBox(Graphics2D g, int x, int y, int w, int h) {
        g.setColor(new Color(0, 0, 0, 150));                // The slots, darkened behind it
        g.fillRect(x + 2, y + 2, w - 3, h - 3);
        int bw = w - 80;
        int bh = 150;
        int bx = x + 40;
        int by = y + (h - bh) / 2;
        g.setColor(BOX);
        g.fillRect(bx, by, bw, bh);
        g.setColor(BLOOD);
        g.setStroke(new BasicStroke(3));
        g.drawRect(bx, by, bw, bh);

        g.setFont(new Font(Font.SERIF, Font.BOLD, 24));
        g.setColor(Color.WHITE);
        centred(g, "Overwrite Slot " + slot + "?", bx, bw, by + 38);

        String[] summary = SaveGame.summary(slot);
        g.setFont(SMALL);
        g.setColor(PALE);
        if (summary != null) {
            centred(g, "Saved there now: " + summary[0], bx, bw, by + 66);
            g.setColor(DIM);
            centred(g, summary[1] + "     " + summary[2], bx, bw, by + 84);
        }
        g.setColor(GOLD);
        centred(g, "The old save will be replaced by this game.", bx, bw, by + 108);
        g.setColor(PALE);
        centred(g, "E  yes, overwrite it          Esc  no, keep it", bx, bw, by + 134);
    }

    private static void centred(Graphics2D g, String text, int x, int w, int y) {
        FontMetrics fm = g.getFontMetrics();
        g.drawString(text, x + (w - fm.stringWidth(text)) / 2, y);
    }
}
