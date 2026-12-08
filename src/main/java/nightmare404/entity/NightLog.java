package nightmare404.entity;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.io.InputStream;

import javax.imageio.ImageIO;

import nightmare404.world.Room;

// The janitor's night log, lying on the teacher's desk in Room 404 when the game starts. It's the
// player's guide: it says what to do on every floor (see story.Story).
//
// The desk is solid, so Kai can't walk over it like a clue: standing right next to the desk picks it
// up (see GamePanel.update). Whether it's been picked up is the Director's "nightLog" scene, so it's
// kept in the saved game with the other scenes.
// The picture is made by tools/art/make_night_log.py.
public class NightLog {
    public final Room room;
    public final int x, y;              // The top-left of the desk tile it lies on, in pixels
    private final int ts;
    private BufferedImage picture;

    public NightLog(Room room, int col, int row, int ts) {
        this.room = room;
        this.x = col * ts;
        this.y = row * ts;
        this.ts = ts;
        try (InputStream in = NightLog.class.getResourceAsStream("/tiles/classroom/night_log.png")) {
            if (in != null) picture = ImageIO.read(in);
        } catch (Exception e) {
            picture = null;             // (No picture: it's drawn as a plain rectangle)
        }
    }

    // Where standing picks it up: the desk's tile, and a little way round it
    public Rectangle area() {
        return new Rectangle(x - 10, y - 10, ts + 20, ts * 2 + 20);
    }

    // On the desk, with a faint glow that comes and goes so the player notices it
    public void draw(Graphics2D g, long ticks) {
        float pulse = (float) (0.5 + 0.5 * Math.sin(ticks / 16.0));
        g.setColor(new Color(255, 236, 170, (int) (25 + 50 * pulse)));
        g.fillOval(x + 12, y + 12, 20, 22);
        if (picture != null) {
            g.drawImage(picture, x, y, ts, ts, null);
        } else {
            g.setColor(new Color(78, 88, 56));
            g.fillRect(x + 17, y + 17, 9, 13);
        }
    }
}
