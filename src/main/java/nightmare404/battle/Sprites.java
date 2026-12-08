package nightmare404.battle;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.net.URL;
import java.util.HashMap;

import javax.imageio.ImageIO;

// Loads the game's pictures (.png files in src/main/resources), once each, and keeps them.
// A name starting with / is a full path in src/main/resources (without the .png); any other name is a
// monster's or Kai's picture in /battle.
public class Sprites {
    // Every picture loaded so far. A picture that couldn't be found is kept as null, so it isn't looked for again.
    private static HashMap<String, BufferedImage> pictures = new HashMap<String, BufferedImage>();

    // required = false for the optional poses (name_attack, name_hurt...), so a missing one isn't reported
    public static BufferedImage get(String name, boolean required) {
        if (pictures.containsKey(name)) return pictures.get(name);
        BufferedImage picture = null;
        String path = name + ".png";
        if (!path.startsWith("/")) path = "/battle/" + path;
        URL url = Sprites.class.getResource(path);
        if (url == null) {
            if (required) System.err.println("Could not find sprite " + path);
        } else {
            try {
                picture = ImageIO.read(url);
            } catch (Exception e) {
                System.err.println("Could not load sprite " + path + ": " + e.getMessage());
            }
        }
        pictures.put(name, picture);
        return picture;
    }

    // Draws the picture standing on (x, feetY), fitted into a box maxH tall and 1.3 times as wide
    public static void drawFit(Graphics2D g, BufferedImage img, double x, double feetY, double maxH) {
        double fit = Math.min(maxH / img.getHeight(), maxH * 1.3 / img.getWidth());
        double w = img.getWidth() * fit;
        double h = img.getHeight() * fit;
        Graphics2D g2 = (Graphics2D) g.create();
        if (img.getHeight() <= 128) {
            // Pixel art: keep its pixels sharp
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        } else {
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        }
        g2.drawImage(img, (int) Math.round(x - w / 2), (int) Math.round(feetY - h), (int) Math.round(w), (int) Math.round(h), null);
        g2.dispose();
    }
}
