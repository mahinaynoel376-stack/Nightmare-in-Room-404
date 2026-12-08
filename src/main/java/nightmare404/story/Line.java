package nightmare404.story;

// One box of text in the dialogue box (see nightmare404.ui.DialogueBox), and how it's shown (its style):
//   SPEECH     someone talking: their name over the box and their face beside the text
//   THOUGHT    Kai thinking: in italics, no face
//   PAPER      something written down (a logbook page, a memo): on lined paper, with its title
//   NARRATION  what happens: plain text, no name
//   TIP        how to play: in red pen, so it's clear it isn't the story talking
// portrait is a sprite name for battle.Sprites ("principal", or a full path like
// "/characters/player/down_idle"), or null for none.
public class Line {
    public static final int SPEECH = 0;
    public static final int THOUGHT = 1;
    public static final int PAPER = 2;
    public static final int NARRATION = 3;
    public static final int TIP = 4;

    public static final String KAI = "Kai";
    public static final String KAI_FACE = "/characters/player/down_idle";

    public int style;
    public String speaker;
    public String portrait;
    public String text;

    public Line(int style, String speaker, String portrait, String text) {
        this.style = style;
        this.speaker = speaker;
        this.portrait = portrait;
        this.text = text;
    }

    // Shortcuts for making each kind of line (Story uses them for every line)

    public static Line kai(String text) {
        return new Line(SPEECH, KAI, KAI_FACE, text);
    }

    public static Line say(String speaker, String portrait, String text) {
        return new Line(SPEECH, speaker, portrait, text);
    }

    public static Line think(String text) {
        return new Line(THOUGHT, KAI, null, text);
    }

    public static Line paper(String title, String text) {
        return new Line(PAPER, title, null, text);
    }

    public static Line narrate(String text) {
        return new Line(NARRATION, null, null, text);
    }

    public static Line tip(String text) {
        return new Line(TIP, "How to play", null, text);
    }
}
