package nightmare404.ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import nightmare404.world.Room;

// Arrows at the sides of a room that goes on past the edge of the screen: the library's three screens
// (West, Entrance, East), where walking off the side takes you to the next one. New players easily
// miss that the library carries on to the left and right, so each open side gets a gently pulsing
// arrow with the name of the part it leads to. (Hallways scroll as you walk, so they don't need any.)
public final class SideExits {
    private static final Font LABEL = new Font(Font.SANS_SERIF, Font.BOLD, 12);
    private static final Color SHADE = new Color(8, 6, 6, 170);

    private SideExits() { }

    // Draws the arrows for this room. width, height: the play area (the screen above the bottom bar).
    public static void draw(Graphics2D g2d, Room room, long ticks, int width, int height) {
        if (room.outdoors || room.floor == null) return;
        if (room.floor.indexOf(room) >= 0) return;       // A hallway screen or a stairwell
        if (room.left == null && room.right == null) return;

        Graphics2D g = (Graphics2D) g2d.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        double wave = Math.sin(ticks * 0.08);
        int alpha = 160 + (int) Math.round(wave * 70);        // Pulsing: 90 to 230
        int nudge = (int) Math.round((wave + 1) * 2);          // Nudging towards the edge: 0 to 4 pixels
        int y = height / 2 + 40;                               // A little below the middle: on the floor
        if (room.left != null) drawArrow(g, 4 - nudge, y, true, shortName(room.left), alpha);
        if (room.right != null) drawArrow(g, width - 4 + nudge, y, false, shortName(room.right), alpha);
        g.dispose();
    }

    // One arrow, pointing at the edge at x: a dark tab with a gold triangle and the place's name under it
    private static void drawArrow(Graphics2D g, int x, int y, boolean left, String label, int alpha) {
        g.setFont(LABEL);
        FontMetrics fm = g.getFontMetrics();
        int boxW = Math.max(40, fm.stringWidth(label) + 14);
        int boxH = 54;
        int boxX = left ? x : x - boxW;
        g.setColor(SHADE);
        g.fillRoundRect(boxX, y - boxH / 2, boxW, boxH, 10, 10);

        Color gold = new Color(232, 184, 70, alpha);
        g.setColor(gold);
        int middle = boxX + boxW / 2;
        int tip = left ? middle - 10 : middle + 10;            // The triangle points out of the room
        int back = left ? middle + 8 : middle - 8;
        int[] xs = {tip, back, back};
        int[] ys = {y - 12, y - 23, y - 1};
        g.fillPolygon(xs, ys, 3);
        g.drawString(label, middle - fm.stringWidth(label) / 2, y + 18);
    }

    // "Library (West)" -> "West": the part in brackets, or the whole name if there's none
    private static String shortName(Room room) {
        String name = room.name;
        int open = name.indexOf('(');
        int close = name.indexOf(')');
        if (open >= 0 && close > open) return name.substring(open + 1, close);
        return name;
    }
}
