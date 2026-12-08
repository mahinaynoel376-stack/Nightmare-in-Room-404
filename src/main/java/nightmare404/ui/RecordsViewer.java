package nightmare404.ui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import javax.swing.JPanel;

import nightmare404.main.Main;

// The main menu's Journal when there's no game to look at: just the records (the monsters' photo cards,
// place by place, and the clues and endings, from every game ever played: see main.Records), on the
// journal's paper.
// A / D turn the page; J, Esc or Enter go back to the menu.
public class RecordsViewer extends JPanel implements KeyListener {
    private int page = 1;                   // As in Journal: 1 to 5 the places' cards, then the clues and endings

    public RecordsViewer() {
        setPreferredSize(new Dimension(800, 608));
        setBackground(Color.BLACK);
        setFocusable(true);
        addKeyListener(this);
    }

    public void keyPressed(KeyEvent e) {
        int k = e.getKeyCode();
        if (k == KeyEvent.VK_A || k == KeyEvent.VK_LEFT) turn(-1);
        if (k == KeyEvent.VK_D || k == KeyEvent.VK_RIGHT) turn(1);
        if (k == KeyEvent.VK_ESCAPE || k == KeyEvent.VK_J || k == KeyEvent.VK_ENTER) Main.showMenu();
    }

    public void keyReleased(KeyEvent e) {
    }

    public void keyTyped(KeyEvent e) {
    }

    // The page before or after (there's no "This game" page here: it goes round 1 to the last)
    public void turn(int step) {
        int pages = Journal.PAGES.length - 1;
        page = page + step;
        if (page < 1) page = pages;             // (Round from the last page to the first, and back)
        if (page > pages) page = 1;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int x = 90;
        int y = 30;
        int w = getWidth() - 180;
        int h = getHeight() - 60;
        Journal.drawPaper(g, x, y, w, h, page, 1);
        Journal.drawRecords(g, page, x, y, w, h);
        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        g.setColor(new Color(120, 110, 96));
        g.drawString("A / D  turn the page     Esc  back to the menu", x + 60, y + h - 14);
        g.dispose();
    }
}
