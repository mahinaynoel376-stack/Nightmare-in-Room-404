package nightmare404.ui;

import java.awt.FontMetrics;
import java.util.ArrayList;

// Breaks text into lines that fit a width, for the dialogue box, the notices, the quest tracker and
// the battle screen's notes. "\n" in the text always starts a new line.
public class TextWrap {
    // The lines of `text`, none wider than `width` pixels in this font (a single word that's too long
    // gets a line of its own)
    public static ArrayList<String> wrap(String text, FontMetrics fm, int width) {
        ArrayList<String> lines = new ArrayList<String>();
        String[] paragraphs = text.split("\n");
        for (int p = 0; p < paragraphs.length; p++) {
            String line = "";
            String[] words = paragraphs[p].split(" ");
            for (int i = 0; i < words.length; i++) {
                String longer = words[i];
                if (!line.isEmpty()) longer = line + " " + words[i];
                if (fm.stringWidth(longer) > width && !line.isEmpty()) {
                    lines.add(line);            // Full: the word starts the next line
                    line = words[i];
                } else {
                    line = longer;
                }
            }
            lines.add(line);
        }
        return lines;
    }
}
