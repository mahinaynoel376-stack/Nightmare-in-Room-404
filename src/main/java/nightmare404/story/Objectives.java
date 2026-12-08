package nightmare404.story;

import nightmare404.entity.FirstBlob;
import nightmare404.entity.Monster;
import nightmare404.entity.Player;
import nightmare404.entity.SleepingBoss;
import nightmare404.entity.SubjectZero;
import nightmare404.entity.Whisperer;
import nightmare404.main.GamePanel;
import nightmare404.world.Floor;
import nightmare404.world.Room;
import nightmare404.world.World;

// What the player should do next, for the note in the corner (see ui.QuestTracker). It's worked out
// from how things are right now (who's beaten, what's found, what's in Kai's pocket), floor by floor,
// in the order the floor has to be done. The words are in Story.
public final class Objectives {
    private Objectives() { }

    public static String next(GamePanel gp) {
        Room room = gp.currentRoom;
        if (room.outdoors) return outside(gp);
        Floor f = room.floor;
        Player kai = gp.kai;
        Monster boss = f.boss;
        boolean bossBeaten = boss == null || boss.defeated;
        boolean allClues = f.quest == null || f.quest.complete(kai.clues);
        switch (f.number) {
            case 4 -> {
                if (gp.world.nightLog != null && !gp.director.seen("nightLog")) return Story.NEXT_LOG;
                FirstBlob blob = gp.world.firstFight;
                if (blob != null && !blob.defeated) return Story.NEXT_HALLWAY;
                if (bossBeaten) return Story.NEXT_4_DOWN;
                if (!allClues) return Story.NEXT_4_PAGES;
                if (boss instanceof SleepingBoss brute && brute.asleep()) return Story.NEXT_4_RECITE;
                return Story.NEXT_4_BRUTE;
            }
            case 3 -> {
                if (bossBeaten) return Story.NEXT_3_DOWN;
                if (!allClues) return Story.NEXT_3_CARDS;
                if (boss instanceof Whisperer whisperer && whisperer.intangible()) return Story.NEXT_3_READ;
                return Story.NEXT_3_BEAT;
            }
            case 2 -> {                                     // (Nothing here has to be done: the way down is open)
                if (boss != null && boss.defeated && !boss.lootTaken) return Story.NEXT_2_PICK_UP;
                if (kai.keys.contains(SubjectZero.CALMING_ITEM) || bossBeaten) return Story.NEXT_2_DOWN;
                Room containment = f.find("Containment Lab");
                if (containment != null && kai.keys.contains(containment.lockedWith)) return Story.NEXT_2_KEYCARD;
                return Story.NEXT_2;
            }
            case 1 -> {
                if (bossBeaten) return kai.keys.contains(f.exitKey) ? Story.NEXT_1_OUT : Story.NEXT_1_KEY;
                if (!allClues) return Story.NEXT_1_BOOKS;
                Room office = f.find("Principal's Office");
                if (office != null && !kai.keys.contains(office.lockedWith)) return Story.NEXT_1_OFFICE;
                return Story.NEXT_1_BEAT;
            }
            default -> {
                return "";
            }
        }
    }

    // In the quadrangle: the trees, then Subject Zero, then out through the south gate
    private static String outside(GamePanel gp) {
        World w = gp.world;
        SubjectZero zero = w.finalBoss;
        if (gp.dawn.on() || zero == null || zero.defeated) return Story.NEXT_GATE;
        if (w.treesLeft() > 0) return Story.nextTrees(w.treesLeft());
        return Story.NEXT_ZERO;
    }
}
