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
//              has a save asks first: pick it again to save over it. Esc goes back to the list.
//   Main Menu  back to the main menu, with this game waiting there under Continue
// W / S choose, E, Space or Enter picks. What happens is up to GamePanel (see updatePause and
// pausePick); this keeps track of the choices and draws them.
public class PauseMenu {
    public static final int RESUME = 0, SAVE = 1, MAIN_MENU = 2;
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
            slot = Math.floorMod(slot - 1 + step, SaveGame.SLOTS) + 1;
            askingToOverwrite = false;
        } else {
            selected = Math.floorMod(selected + step, ITEMS.length);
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

    // The chosen slot has a save in it: ask before saving over it
    public void askToOverwrite() {
        askingToOverwrite = true;
        message = "Slot " + slot + " has a save in it. Pick it again to save over it.";
    }

    public void say(String text) {
        message = text;
    }

    public String message() {
        return message;
    }

    public void draw(Graphics2D g2d, int width, int height) {
        if (!open) return;
        Graphics2D g = (Graphics2D) g2d.create();
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setColor(new Color(0, 0, 0, 160));               // The game, darkened behind it
        g.fillRect(0, 0, width, height);

        int w = choosingSlot ? 520 : 320;
        int h = choosingSlot ? 110 + SaveSlots.HEIGHT : 250;
        int x = (width - w) / 2, y = (height - h) / 2 - 20;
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

    private static void centred(Graphics2D g, String text, int x, int w, int y) {
        FontMetrics fm = g.getFontMetrics();
        g.drawString(text, x + (w - fm.stringWidth(text)) / 2, y);
    }
}
