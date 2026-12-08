package nightmare404.battle;

import java.awt.Color;

// A number or a word that floats up and fades away ("-12", "Dodged!")
public class FloatText {
    double x;
    double y;
    String text;
    Color color;
    int life = 70;       // Frames left

    FloatText(double x, double y, String text, Color color) {
        this.x = x;
        this.y = y;
        this.text = text;
        this.color = color;
    }
}
