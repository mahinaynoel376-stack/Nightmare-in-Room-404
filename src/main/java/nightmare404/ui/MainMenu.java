package nightmare404.ui;

import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import javax.swing.*;

import nightmare404.audio.Sound;
import nightmare404.main.Main;
import nightmare404.main.SaveGame;
import nightmare404.main.Settings;

/** Landscape main menu: bloody 404 door wrapped in NO ENTRY tape. Pure Java2D, no image files.
 *  Start Game first asks for the difficulty (Normal or Hard: see Settings.hard).
 *  It's drawn on a 1280 x 720 stage, scaled to fit the window. In the game's 800 x 608 window the
 *  stage is wider than the window is tall, so the hallway carries on above and below it.
 *  Continue is greyed out until there's a game to go back to (see Main). */
public class MainMenu extends JPanel implements ActionListener, KeyListener, MouseListener, MouseMotionListener {
    private static final int STAGE_W = 1280;
    private static final int STAGE_H = 720;
    private static final Color BLOOD = new Color(156, 15, 23);
    private static final Color TAPE = new Color(242, 194, 0);
    private static final Color INK = new Color(207, 216, 210);
    private static final Color DIM = new Color(111, 127, 120);
    private static final Color GREYED = new Color(61, 74, 69);
    private static final String[] ITEMS = {"Start Game", "Continue", "Load Game", "Journal", "Options", "Quit"};
    private static final String[] HINTS = {"Wake up in Room 404", "Return to where you left off", "Pick one of your saves",
            "Your clues, and every creature and ending", "Turn timer, lights, music and sounds", "Close the game"};
    private static final int START = 0;
    private static final int CONTINUE = 1;
    private static final int LOAD = 2;
    private static final int JOURNAL = 3;
    private static final int OPTIONS = 4;
    private static final int QUIT = 5;

    private boolean inProgress;            // There's a game to continue
    private boolean options;               // The Options list is showing instead of the main one
    private boolean picking;               // The difficulty list is showing (after Start Game)
    private int hover = -1;
    private int sel = 0;
    private int flicker = 0;
    private float drip = 0f;               // 0..1, blood runs down once
    private final Rectangle[] hit = new Rectangle[ITEMS.length];   // Each line's box, on the stage
    private double scale = 1;  // How the stage was fitted into the window when last drawn
    private double offX;
    private double offY;
    private final Timer timer;

    public MainMenu() {
        setPreferredSize(new Dimension(STAGE_W, STAGE_H));
        setBackground(Color.BLACK);
        setFocusable(true);
        addMouseMotionListener(this);
        addMouseListener(this);
        addKeyListener(this);
        timer = new Timer(40, this);       // The animation: actionPerformed runs 25 times a second
    }

    // The animation only runs while the menu is on screen (see Main.show)
    public void startAnimation() {
        timer.start();
    }

    public void stopAnimation() {
        timer.stop();
    }

    // One step of the animation: the blood runs down, and now and then the light flickers
    public void actionPerformed(ActionEvent e) {
        drip = Math.min(1f, drip + 0.004f);
        if (Settings.flicker && Math.random() < 0.015) {
            flicker = 6;
        } else {
            flicker = Math.max(0, flicker - 1);
        }
        repaint();
    }

    // ---------------------------------------------------------------- keys and mouse

    public void keyPressed(KeyEvent e) {
        int k = e.getKeyCode();
        if (k == KeyEvent.VK_W || k == KeyEvent.VK_UP) move(-1);
        if (k == KeyEvent.VK_S || k == KeyEvent.VK_DOWN) move(1);
        if (k == KeyEvent.VK_ENTER || k == KeyEvent.VK_SPACE || k == KeyEvent.VK_E) choose(sel);
        if (k == KeyEvent.VK_ESCAPE && options) showOptions(false);
        if (k == KeyEvent.VK_ESCAPE && picking) showPicking(false);
    }

    public void keyReleased(KeyEvent e) {
    }

    public void keyTyped(KeyEvent e) {
    }

    public void mouseMoved(MouseEvent e) {
        hover = lineAt(e.getPoint());
        if (hover >= 0 && enabled(hover)) sel = hover;
    }

    public void mousePressed(MouseEvent e) {
        requestFocusInWindow();
        int line = lineAt(e.getPoint());
        if (line >= 0) choose(line);
    }

    public void mouseDragged(MouseEvent e) {
    }

    public void mouseClicked(MouseEvent e) {
    }

    public void mouseReleased(MouseEvent e) {
    }

    public void mouseEntered(MouseEvent e) {
    }

    public void mouseExited(MouseEvent e) {
    }

    /** Whether there's a game to continue (in progress, or saved), so Continue can be chosen. Called each time
     *  the menu is shown; Continue starts out chosen if there is one, Start Game if not. */
    public void setGameInProgress(boolean inProgress) {
        this.inProgress = inProgress;
        options = false;
        picking = false;
        hover = -1;
        sel = inProgress ? CONTINUE : START;
    }

    // ---------------------------------------------------------------- choosing

    private String[] lines() {
        if (picking) return new String[] {"Normal", "Hard", "Back"};
        if (!options) return ITEMS;
        return new String[] {"Turn timer: " + (Settings.turnTimer ? "On" : "Off"),
                "Flicker: " + (Settings.flicker ? "On" : "Off"),
                "Music: " + Settings.volumeText(Settings.musicVolume),
                "Sounds: " + Settings.volumeText(Settings.soundVolume), "Back"};
    }

    private String hint(int i) {
        if (picking) {
            if (i == 0) return "Slower outside, fewer monsters, more explosions";
            if (i == 1) return "Tougher monsters, shorter timers, full fight";
            return "Back to the menu";
        }
        if (!options) {
            if (enabled(i)) return HINTS[i];
            if (i == LOAD) return "No saves yet";
            return "Start a game first";
        }
        if (i == 0) return "A clock on each of your turns in the word battles";
        if (i == 1) return "Flickering lights in the hallways and the battles";
        if (i == 2) return "How loud the music is";
        if (i == 3) return "How loud the sounds are: footsteps, doors, monsters";
        return "Back to the menu";
    }

    private boolean enabled(int i) {
        if (options || picking) return true;
        if (i == CONTINUE) return inProgress;
        if (i == LOAD) return SaveGame.anyExists();
        return true;                                    // (The journal's records are always there)
    }

    // W / S: the next line up or down, skipping any that are greyed out
    private void move(int step) {
        int n = lines().length;
        for (int k = 0; k < n; k++) {
            sel = sel + step;                           // (Round from the top to the bottom, and back)
            if (sel < 0) sel = n - 1;
            if (sel >= n) sel = 0;
            if (enabled(sel)) {
                Sound.play("key");
                return;
            }
        }
    }

    private void choose(int i) {
        if (!enabled(i)) return;
        sel = i;
        Sound.play("tick");
        if (picking) {
            if (i == 0 || i == 1) {
                Settings.hard = i == 1;
                picking = false;
                Main.startGame();
            } else {
                showPicking(false);
            }
            return;
        }
        if (options) {
            if (i == 0) {
                Settings.turnTimer = !Settings.turnTimer;
            } else if (i == 1) {
                Settings.flicker = !Settings.flicker;
            } else if (i == 2) {          // (Heard at once: the menu's music plays)
                Settings.musicVolume = Settings.nextVolume(Settings.musicVolume);
            } else if (i == 3) {
                Settings.soundVolume = Settings.nextVolume(Settings.soundVolume);
            } else {
                showOptions(false);
            }
            return;
        }
        if (i == START) showPicking(true);
        if (i == CONTINUE) Main.continueGame();
        if (i == LOAD) Main.loadGame();
        if (i == JOURNAL) Main.openJournal();
        if (i == OPTIONS) showOptions(true);
        if (i == QUIT) Main.quit();
    }

    private void showPicking(boolean show) {
        picking = show;
        hover = -1;
        sel = START;
        if (show && Settings.hard) sel = 1;           // (The difficulty chosen last time)
        if (show && !Settings.hard) sel = 0;
    }

    private void showOptions(boolean show) {
        options = show;
        hover = -1;
        sel = show ? 0 : OPTIONS;
    }

    // Which line is under the mouse (-1 for none). The lines' boxes are on the stage, so the mouse's
    // place in the window is turned into a place on the stage first.
    private int lineAt(Point p) {
        double sx = (p.x - offX) / scale;
        double sy = (p.y - offY) / scale;
        for (int i = 0; i < lines().length; i++) if (hit[i] != null && hit[i].contains(sx, sy)) return i;
        return -1;
    }

    // ---------------------------------------------------------------- drawing

    @Override protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        scale = Math.min(getWidth() / (double) STAGE_W, getHeight() / (double) STAGE_H);   // scale to any window
        offX = (getWidth() - STAGE_W * scale) / 2;
        offY = (getHeight() - STAGE_H * scale) / 2;
        g.translate(offX, offY);
        g.scale(scale, scale);
        // All of the window, on the stage: more than 1280 x 720 if the window's a different shape
        Rectangle view = new Rectangle((int) Math.floor(-offX / scale), (int) Math.floor(-offY / scale),
                (int) Math.ceil(getWidth() / scale) + 2, (int) Math.ceil(getHeight() / scale) + 2);
        // The same layers as the HTML design: the hallway and the door, the flicker, the vignette,
        // and the words on top, so the dark never swallows them
        drawHallway(g, view);
        drawDoor(g);
        if (flicker > 0) {
            g.setColor(new Color(0, 0, 0, 120));
            g.fill(view);
        }
        g.setPaint(new RadialGradientPaint(new Point2D.Float(900, 360), 760, new float[]{0.35f, 1f},
                new Color[]{new Color(0, 0, 0, 0), new Color(0, 0, 0, 225)}));
        g.fill(view);
        drawTitle(g);
        drawMenu(g);
        drawFooter(g, view);
        g.dispose();
    }

    private void drawHallway(Graphics2D g, Rectangle view) {
        int top = view.y;
        int bottom = view.y + view.height;
        int left = view.x;
        int right = view.x + view.width;
        g.setPaint(new GradientPaint(0, 0, new Color(10, 18, 16), 1280, 0, new Color(15, 26, 23)));
        g.fill(view);
        g.setColor(new Color(26, 40, 36));
        int firstX = 0;                                  // The lockers, every 66 px, starting left of the window
        while (firstX > left) firstX -= 66;
        for (int x = firstX; x < right; x += 66) g.fillRect(x, top, 62, 560 - top);
        g.setColor(new Color(0, 0, 0, 150));
        int firstY = 0;                                  // Their shelves, every 140 px
        while (firstY > top) firstY -= 140;
        for (int y = firstY; y < 560; y += 140) {
            if (y > top) g.fillRect(left, y, view.width, 4);
        }
        g.setPaint(new GradientPaint(0, 560, new Color(13, 21, 19), 0, Math.max(720, bottom), new Color(3, 5, 5)));
        g.fillRect(left, 560, view.width, bottom - 560);                          // floor
        g.setColor(new Color(0, 0, 0));
        g.fillRect(left, 558, view.width, 3);
        // the pale light on the wall behind the door
        g.setPaint(new RadialGradientPaint(new Point2D.Float(922, 396), 480, new float[]{0f, 1f},
                new Color[]{new Color(120, 150, 130, 64), new Color(120, 150, 130, 0)}));
        g.fill(view);
    }

    private void drawTitle(Graphics2D g) {
        g.setFont(new Font("Serif", Font.ITALIC, 22));
        g.setColor(DIM);
        g.drawString("Top floor. Locked from the outside.", 80, 90);
        g.setFont(new Font("Serif", Font.BOLD, 64));
        g.setColor(Color.BLACK);
        g.drawString("Nightmare in", 84, 168);
        g.setColor(new Color(230, 236, 231));
        g.drawString("Nightmare in", 80, 164);
        g.setFont(new Font("Serif", Font.BOLD, 92));
        g.setColor(Color.BLACK);
        g.drawString("Room 404", 83, 262);
        g.setColor(BLOOD);
        g.drawString("Room 404", 80, 259);
    }

    private void drawMenu(Graphics2D g) {
        String[] lines = lines();
        for (int i = 0; i < hit.length; i++) hit[i] = null;
        if (options || picking) {
            g.setFont(new Font("Monospaced", Font.BOLD, 20));
            g.setColor(TAPE);
            g.drawString(picking ? "DIFFICULTY" : "OPTIONS", 80, 310);
        }
        for (int i = 0; i < lines.length; i++) {
            int y = 352 + i * 56;
            boolean on = i == sel && enabled(i);
            hit[i] = new Rectangle(50, y - 34, 470, 54);
            if (on) {
                g.setColor(BLOOD);
                g.fillRect(56, y - 14, 26, 5);
            }
            g.setFont(new Font("Monospaced", Font.PLAIN, 32));
            if (on) {
                g.setColor(Color.WHITE);
            } else if (enabled(i)) {
                g.setColor(INK);
            } else {
                g.setColor(GREYED);
            }
            g.drawString(lines[i], on ? 96 : 80, y);
            if (i == sel) {                                     // what the chosen line does, under it
                g.setFont(new Font("Monospaced", Font.PLAIN, 17));
                g.setColor(DIM);
                g.drawString(hint(i), on ? 98 : 82, y + 22);
            }
        }
    }

    // The keys, along the bottom of the window
    private void drawFooter(Graphics2D g, Rectangle view) {
        int bottom = view.y + view.height;
        g.setFont(new Font("Monospaced", Font.PLAIN, 20));
        int x = 80;
        int y = bottom - 74;
        String[][] keys = {{"W", "A", "S", "D", "walk"}, {"Shift", "run"}, {"J", "journal"}, {"Esc", "menu"}};
        FontMetrics fm = g.getFontMetrics();
        for (String[] group : keys) {
            for (int i = 0; i < group.length - 1; i++) {        // each key in a little box
                int w = fm.stringWidth(group[i]) + 14;
                g.setColor(new Color(58, 73, 68));
                g.setStroke(new BasicStroke(1.6f));
                g.drawRoundRect(x, y - 19, w, 26, 6, 6);
                g.setColor(INK);
                g.drawString(group[i], x + 7, y);
                x += w + 5;
            }
            g.setColor(DIM);
            g.drawString(group[group.length - 1], x + 4, y);
            x += fm.stringWidth(group[group.length - 1]) + 30;
        }
        g.drawString("Find every clue for the good ending.", 80, y + 34);
    }

    private void drawDoor(Graphics2D g) {
        int x = 800;
        int y = 60;
        int w = 300;
        int h = 600;
        AffineTransform old = g.getTransform();                                              // red glow beneath:
        g.translate(x + w / 2.0, y + h + 4);   // a circle, squashed
        g.scale(1, 0.17);
        g.setPaint(new RadialGradientPaint(new Point2D.Float(0, 0), 250, new float[]{0f, 1f},
                new Color[]{new Color(200, 40, 40, 80), new Color(200, 40, 40, 0)}));
        g.fill(new Ellipse2D.Float(-250, -250, 500, 500));
        g.setTransform(old);
        g.setPaint(new Color(0, 0, 0, 140));   // shadow
        g.fillOval(x - 60, y + h - 20, w + 120, 50);
        g.setColor(new Color(10, 15, 13));   // frame
        g.fillRect(x - 14, y - 14, w + 28, h + 14);
        g.setPaint(new GradientPaint(x, 0, new Color(43, 58, 51), x + w, 0, new Color(16, 24, 20)));
        g.fillRect(x, y, w, h);
        g.setColor(new Color(10, 17, 14));
        g.setStroke(new BasicStroke(5));
        g.drawRect(x + 36, y + 40, w - 72, 190);
        g.drawRect(x + 36, y + 270, w - 72, 290);
        g.setColor(new Color(207, 216, 210));   // plate
        g.fillRoundRect(x + 95, y + 56, 110, 26, 4, 4);
        g.setColor(new Color(26, 26, 26));
        g.setFont(new Font("Monospaced", Font.BOLD, 16));
        g.drawString("ROOM 404", x + 112, y + 75);
        // blood 404
        g.setFont(new Font("Serif", Font.BOLD, 150));
        FontMetrics fm = g.getFontMetrics();
        int tx = x + (w - fm.stringWidth("404")) / 2;
        int ty = y + 215;
        g.setColor(new Color(92, 7, 12));
        g.drawString("404", tx + 3, ty + 3);
        g.setColor(BLOOD);
        g.drawString("404", tx, ty);
        int[][] d = {{62, 150}, {118, 80}, {166, 190}, {218, 110}};         // x offset, length
        for (int[] r : d) g.fill(new RoundRectangle2D.Float(x + r[0], ty - 8, 9, r[1] * drip, 9, 9));
        g.setColor(new Color(150, 156, 140));   // knob
        g.fillOval(x + w - 56, y + 300, 22, 22);
        // tape bands (rotated around door centre)
        drawTape(g, x + w / 2, y + 250, -24, "NO ENTRY   DO NOT CROSS   NO ENTRY   DO NOT CROSS   ");
        drawTape(g, x + w / 2, y + 400, 21, "DO NOT CROSS   NO ENTRY   DO NOT CROSS   NO ENTRY   ");
        drawTape(g, x + w / 2, y + 320, -3, "NO ENTRY   NO ENTRY   NO ENTRY   NO ENTRY   NO ENTRY   ");
        drawSign(g, x + 190, y + 360);
    }

    private void drawTape(Graphics2D g, int cx, int cy, double deg, String txt) {
        AffineTransform old = g.getTransform();
        Shape oldClip = g.getClip();
        g.translate(cx, cy);
        g.rotate(Math.toRadians(deg));
        g.setColor(new Color(0, 0, 0, 120));
        g.fillRect(-300, 6, 600, 44);
        g.setColor(TAPE);
        g.fillRect(-300, -2, 600, 44);
        g.setColor(new Color(22, 19, 10));
        g.setFont(new Font("Monospaced", Font.BOLD, 24));
        g.clipRect(-300, -2, 600, 44);
        g.drawString(txt + txt, -290, 30);
        g.setTransform(old);   // (the clip is put back in the space it was taken in)
        g.setClip(oldClip);
    }

    private void drawSign(Graphics2D g, int x, int y) {
        AffineTransform old = g.getTransform();
        g.rotate(Math.sin(System.currentTimeMillis() / 800.0) * 0.08, x + 45, y);   // swings
        g.setColor(new Color(34, 34, 34));
        g.setStroke(new BasicStroke(3));
        g.drawLine(x + 45, y, x + 45, y + 16);
        g.setColor(TAPE);
        g.fillRoundRect(x, y + 16, 90, 100, 8, 8);
        g.setColor(BLOOD);
        g.setStroke(new BasicStroke(8));
        g.drawOval(x + 20, y + 30, 50, 50);
        g.drawLine(x + 28, y + 38, x + 62, y + 72);
        g.setColor(new Color(22, 19, 10));
        g.setFont(new Font("Monospaced", Font.BOLD, 14));
        g.drawString("NO ENTRY", x + 10, y + 106);
        g.setTransform(old);
    }
}
