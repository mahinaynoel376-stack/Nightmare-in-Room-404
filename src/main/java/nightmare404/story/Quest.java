package nightmare404.story;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import nightmare404.entity.Clue;
import nightmare404.world.Floor;

// A floor's quest: find the clues in its side rooms. Every clue gives some supplies (clues don't
// change the boss's health: every boss fights at full health). On Floors 4, 3 and 1 the clues are needed: the Brute sleeps as a
// boulder on the stairs down until Kai reads it the janitor's pages (see SleepingBoss), the Whisperer
// can't be touched until Kai brings her the three checkout cards (see Whisperer), and the Principal
// won't see Kai until he's found the floor's three books (see Director.doorLocked). On Floor 2 they're
// not: it's the one floor where everything is optional.
//
// Story-wise, each boss is someone the school forgot, and the clues are pieces of who they were:
// remembering them is how they're reached.
public class Quest {
    public final Floor floor;
    public final String title;          // "The Janitor's Logbook"
    public final String things;         // What the clues are, for the tracker: "Pages"
    public final List<Clue> clues = new ArrayList<>();

    public Quest(Floor floor, String title, String things) {
        this.floor = floor;
        this.title = title;
        this.things = things;
    }

    // How many of this floor's clues are among the ones the player has found
    public int found(Set<String> playerClues) {
        int n = 0;
        for (Clue c : clues) {
            if (playerClues.contains(c.id)) n++;
        }
        return n;
    }

    public boolean complete(Set<String> playerClues) {
        return found(playerClues) == clues.size();
    }
}
