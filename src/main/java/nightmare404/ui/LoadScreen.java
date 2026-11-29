package nightmare404.ui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.function.IntConsumer;
import javax.swing.JPanel;

import nightmare404.main.SaveGame;

// The main menu's Load Game: the save slots' boxes (see SaveSlots). W / S choose a slot, E or Enter
// loads it, X (or Delete) deletes it (press it twice: the first time it asks), Esc goes back.
public class LoadScreen extends JPanel {
    private static final Color BLOOD = new Color(156, 15, 23);
    private static final Color PALE = new Color(206, 200, 184);
    private static final Color DIM = new Color(130, 124, 112);
    private static final Color GOLD = new Color(232, 184, 70);

    private final IntConsumer load;         // Loads the slot it's given (see Main)
    private final Runnable back;
    private int slot;
    private boolean askingToDelete;         // X once: X again deletes
    private String message = "";

    public LoadScreen(IntConsumer load, Runnable back) {
        this.load = load;
        this.back = back;
        slot = Math.max(1, SaveGame.newest());   // Start on the newest save
        setPreferredSize(new Dimension(800, 608));
        setBackground(Color.BLACK);
        setFocusable(true);
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                key(e.getKeyCode());
                repaint();
            }
        });
    }

    // What a key does here (the checks call it too)
    public void key(int k) {
        if (k == KeyEvent.VK_W || k == KeyEvent.VK_UP || k == KeyEvent.VK_S || k == KeyEvent.VK_DOWN) {
            int step = k == KeyEvent.VK_W || k == KeyEvent.VK_UP ? -1 : 1;
            slot = Math.floorMod(slot - 1 + step, SaveGame.SLOTS) + 1;
            askingToDelete = false;
            message = "";
        } else if (k == KeyEvent.VK_E || k == KeyEvent.VK_ENTER || k == KeyEvent.VK_SPACE) {
            if (SaveGame.exists(slot)) load.accept(slot);
            else message = "Slot " + slot + " is empty.";
        } else if (k == KeyEvent.VK_X || k == KeyEvent.VK_DELETE) {
            if (!SaveGame.exists(slot)) {
                message = "Slot " + slot + " is empty.";
            } else if (!askingToDelete) {
                askingToDelete = true;
                message = "Delete the save in slot " + slot + "? Press X again.";
            } else {
                SaveGame.delete(slot);
                askingToDelete = false;
                message = "Slot " + slot + " deleted.";
            }
        } else if (k == KeyEvent.VK_ESCAPE) {
            back.run();
        }
    }

    public int slot() {
        return slot;
    }

    public String message() {
        return message;
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int w = 560, x = (getWidth() - w) / 2, y = 150;
        g.setFont(new Font(Font.SERIF, Font.BOLD, 40));
        g.setColor(PALE);
        centred(g, "Load Game", y - 40);
        g.setColor(BLOOD);
        g.fillRect(getWidth() / 2 - 40, y - 26, 80, 4);
        SaveSlots.draw(g, x, y, w, slot);
        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        if (!message.isEmpty()) {
            g.setColor(GOLD);
            centred(g, message, y + SaveSlots.HEIGHT + 40);
        }
        g.setColor(DIM);
        centred(g, "W / S  choose     E  load     X  delete     Esc  back", y + SaveSlots.HEIGHT + 70);
        g.dispose();
    }

    private void centred(Graphics2D g, String text, int y) {
        FontMetrics fm = g.getFontMetrics();
        g.drawString(text, (getWidth() - fm.stringWidth(text)) / 2, y);
    }
}
