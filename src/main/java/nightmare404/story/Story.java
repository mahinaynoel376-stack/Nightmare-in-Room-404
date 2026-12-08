package nightmare404.story;

import static nightmare404.story.Line.*;

import java.util.List;

// Everything the characters say, and every page the player reads, in one place: to change the story,
// change this file. WHEN each piece is shown is decided by Director; WHERE the clues lie, by Quests.
//
// The story so far (the monsters' incident reports in the battles tell the rest):
//   Kai stayed late in Room 404 and fell asleep. Anyone still in the school after midnight gets
//   forgotten: their names fade off every register, and nobody remembers them. The monsters are what
//   the forgotten became. The janitor knew. He wrote down everything he learned about the building at
//   night in his night log, left it on the teacher's desk in Room 404, and went down the west stairs to
//   find out what was doing it. He never came back up. His log is Kai's guide: each floor has a page.
//   Under it all is Project REMEMBER, an experiment in the labs, and its first subject, Subject Zero,
//   who broke out of pod 2 and went to ground in the quadrangle, under the trees.
//
// Rules for writing here:
//   - Keep each line short (it has to fit the box: about 3 lines of 80 letters), and keep scenes short.
//   - Kai is scared and quiet. No jokes, no shouting, no *actions in stars*.
//   - Kai only talks about places he has seen. What's ahead, he only knows from the night log.
public class Story {

    // ---------------------------------------------------------------- the start, in Room 404

    // Right after waking up at his desk. The night log is on the teacher's desk (see NightLog)
    public static final List<Line> INTRO = List.of(
            narrate("Room 404. Dark. The desks are empty, and the light from the hallway flickers under the door."),
            kai("I fell asleep."),
            kai("Everyone's gone."),
            narrate("On the teacher's desk: a thick, grease-stained notebook. On the cover, in marker: NIGHT LOG."),
            tip("W A S D to walk, Shift to run (only for a few seconds: then you're out of breath and have to walk). "
                    + "E, Space or Enter to read on. J opens your journal."));

    // Picking the night log up from the teacher's desk
    public static final List<Line> NIGHT_LOG = List.of(
            paper("Night log, inside cover", "If you're reading this, you stayed too late. Don't panic. Everything "
                    + "I've learned about this building at night is in here. Do what it says and you might get out."),
            paper("Night log, last entry", "Names fade off paper in this building after midnight. I tore out the two "
                    + "pages with names on them and hid them in 402 and 403. I'm going down the west stairs tonight "
                    + "to see what's doing it."),
            think("He knew this could happen to someone."),
            kai("Okay. I do what the log says."),
            tip("The night log is your guide: the note in the corner shows what it says to do next. It sends you "
                    + "to clues in the side rooms. Find all ten to remember everyone."));

    // ---------------------------------------------------------------- what to do next (see Objectives)
    // Shown on the note in the corner (ui.QuestTracker), one at a time, in the order of each floor.
    // Inside the building they're what the night log says.

    public static final String NEXT_LOG = "Take the notebook from the teacher's desk.";
    public static final String NEXT_HALLWAY = "Log: get out of Room 404, into the hallway.";
    public static final String NEXT_4_PAGES = "Log: find the two pages hidden in Rooms 402 and 403.";
    public static final String NEXT_4_RECITE = "Log: read the pages to the boulder on the West Stairs.";
    public static final String NEXT_4_BRUTE = "The boulder is awake: beat the Brute.";
    public static final String NEXT_4_DOWN = "Log: take the West Stairs down.";
    public static final String NEXT_3_CARDS = "Log: find the three checkout cards in the library.";
    public static final String NEXT_3_READ = "Log: read the names to the Whisperer, at the library's east end.";
    public static final String NEXT_3_BEAT = "She's solid now: beat the Whisperer.";
    public static final String NEXT_3_DOWN = "The haze is gone: take the East Stairs down.";
    public static final String NEXT_2 = "Log: take the West Stairs down. (Optional: the lab report pages, and the "
            + "locked Containment Lab.)";
    public static final String NEXT_2_KEYCARD = "Your keycard opens the Containment Lab. (Or just take the West "
            + "Stairs down.)";
    public static final String NEXT_2_PICK_UP = "Pick up what Subject X left behind.";
    public static final String NEXT_2_DOWN = "Log: take the West Stairs down.";
    public static final String NEXT_1_BOOKS = "Log: find the three books (Faculty Room, Records Room).";
    public static final String NEXT_1_OFFICE = "Log: show the Principal what you've learned. Try his office door.";
    public static final String NEXT_1_BEAT = "Beat the Principal.";
    public static final String NEXT_1_KEY = "Pick up the Master Key in the Principal's office.";
    public static final String NEXT_1_OUT = "Go out the front doors.";
    public static final String NEXT_ZERO = "Beat Subject Zero.";
    public static final String NEXT_GATE = "Walk out the south gate.";

    public static String nextTrees(int left) {
        return "Log: keep moving. Fell the Hollow Oaks: " + left + " left.";
    }

    // ---------------------------------------------------------------- the first fight, in the hallway

    // Stepping out of Room 404 into the hallway for the first time: something drops on Kai, and his
    // first battle starts (an easy one, with the controls explained: see Director)
    public static final List<Line> FIRST_FIGHT = List.of(
            narrate("The hallway is wrong. Lockers hang open. Water drips from somewhere above."),
            narrate("Something cold drips onto your shoulder. You look up."));

    // Lost that first fight and came back out: it's still there, on the floor where it landed
    public static final List<Line> FIRST_FIGHT_AGAIN = List.of(
            narrate("The blob is still there in the hallway, waiting for you."));

    // The blob has dropped on him (see FirstBlob): the first time, how to fight
    public static final List<Line> FIRST_FIGHT_LANDED = List.of(
            narrate("A blob of black goo splats onto the floor beside you, and lunges."),
            tip("A fight! Spell words with the letters on the grid: click them, or type them. ENTER (or ATTACK) "
                    + "strikes. Longer words hit much harder."),
            tip("Each turn has a clock: when it runs out, you lose your word and the monster gets its turn. SCRAMBLE swaps your letters "
                    + "but costs your turn; shuffling and using your items are free."));

    // After winning it, with the night log
    public static final List<Line> AFTER_FIRST_FIGHT = List.of(
            kai("It came apart when I spelled at it. Words hurt them."),
            kai("402 and 403. The log says the pages are there."));

    // ...and without it (he walked out and left it on the desk)
    public static final List<Line> AFTER_FIRST_FIGHT_NO_LOG = List.of(
            kai("It came apart when I spelled at it. Words hurt them."),
            kai("That notebook on the teacher's desk. I should go back for it."));

    // ---------------------------------------------------------------- arriving on a floor (the first time)
    // Each floor opens with the night log's page for it: what the janitor knew about it

    public static List<Line> arrive(int floor) {
        return switch (floor) {
            case 3 -> List.of(
                    paper("Night log, 3F", "The library. The old librarian never left. She reads names out loud so "
                            + "they won't fade. Find the three checkout cards with names on them and read them to "
                            + "her. Keep your voice down in there."),
                    narrate("From inside the library, a whisper."));
            case 2 -> List.of(
                    paper("Night log, 2F", "The labs. They kept two kids in the Containment Lab. One got out. You "
                            + "don't have to go in. The reports in Chemistry and Biology say what happened, if you "
                            + "want to know."),
                    narrate("A trail of slime leads away down the hall."));
            case 1 -> List.of(
                    paper("Night log, 1F", "The Principal signs the order every night. He won't open his door to a "
                            + "student who doesn't know what he's done. Find his handbook, the register and the "
                            + "yearbook. He keeps the front door key on him."),
                    kai("The front doors are right there."));
            default -> List.of();
        };
    }

    // Walking into one of the floor's rooms for the first time (not the hallway)
    public static List<Line> firstRoom(int floor) {
        return switch (floor) {
            case 3 -> List.of(
                    narrate("Rows of shelves vanish into the dark. Somewhere, a page turns."));
            default -> List.of();
        };
    }

    // Walking into the boss's room for the first time, while it's still there
    public static List<Line> bossRoom(int floor) {
        return switch (floor) {
            case 4 -> List.of(
                    narrate("The west stairs. Something huge is wedged in the stairwell, between the rails."),
                    narrate("For a moment, it seems to breathe."));
            case 3 -> List.of(
                    narrate("The whispering comes from the back of the library."),
                    kai("Names. It's saying names."));
            case 2 -> List.of(
                    narrate("Rows of pods. Pod 2 has been smashed open from the inside."),
                    narrate("Something's floating in the middle pod, curled up."));
            default -> List.of();
        };
    }

    // Floor 2: the Containment Lab is locked (its keycard is on the Lab Assistant). The first time the
    // player tries its door:
    public static List<Line> doorLocked(String room) {
        if (room.equals("Principal's Office")) return PRINCIPAL_WONT_SEE_YOU;
        if (!room.equals("Containment Lab")) return List.of();
        return List.of(
                narrate("The Containment Lab's door won't open. A keycard reader beside it blinks red: LAB STAFF ONLY."),
                kai("Someone on the lab staff will have a card."),
                tip("You don't have to go in: the stairs down are open. But whatever's inside might help you later."));
    }

    // Floor 1: the Principal's office is locked until Kai has found the floor's three books (see
    // Director.doorLocked). The first time he tries the door, the intercom:
    public static final List<Line> PRINCIPAL_WONT_SEE_YOU = List.of(
            narrate("The Principal's door is locked. Beside it, an old intercom crackles."),
            say("Principal", "principal", "I do not see students without an appointment. And I do not see "
                    + "students who don't know what they're talking about."),
            think("The log said: his handbook, the register and the yearbook. Then he'll open the door."),
            tip("Find the three books on this floor (the Faculty Room and the Records Room), then come back to his door."));

    // Every time, after that
    public static String officeNotice(int found, int total) {
        return "The Principal will not see you. Books found: " + found + " of " + total + ".";
    }

    // With all three books: Kai tells him what he's learned, and the door opens
    public static final List<Line> RECITAL = List.of(
            kai("I have your handbook. Rule 12, and the memo tucked inside: strike them from the register."),
            kai("I have the register. Every name struck through. Mine's at the bottom, fading."),
            kai("And the yearbook. You scratched out their faces."),
            say("Principal", "principal", "...Those books are school property."),
            narrate("The intercom clicks off. The office door unlocks."));

    // Picking up what an ordinary monster dropped: what it was, then what Kai makes of it
    public static List<Line> found(String monster, String found) {
        if (!monster.equals("Lab Assistant")) return List.of(narrate(found));
        return List.of(
                narrate(found),
                kai("A keycard. CONTAINMENT."),
                think("The log said I don't have to go in."));
    }

    // Test Subject X, still sealed in the middle pod (see SleepingBoss). Walking up to it wakes it:
    public static final List<Line> POD = List.of(
            narrate("In the middle pod, something floats, curled up in green liquid. A label on the glass: SUBJECT X."),
            narrate("Its eyes open. The glass cracks."));

    // Walking up to the pod again, after losing to it (the scene above plays once)
    public static final List<Line> POD_AGAIN = List.of(
            narrate("The glass cracks again. Subject X is coming out."));

    // Floor 4's way down is blocked by a boulder: the Brute, asleep (see SleepingBoss). The first time the player
    // walks up to it without both of the janitor's missing pages:
    public static final List<Line> BOULDER = List.of(
            narrate("A boulder fills the stairwell, wedged between the rails. A ring of keys sticks out of the rock."),
            kai("Those are his keys."),
            kai("It won't budge."),
            tip("Find the janitor's two missing pages on this floor, then come back and read them to the boulder."));

    // Every time, after that
    public static String boulderNotice(int found, int total) {
        return "The boulder won't budge. Logbook pages found: " + found + " of " + total + ".";
    }

    // With both pages: Kai reads the janitor's pages out to the boulder, and it starts to wake
    public static final List<Line> RECITE = List.of(
            kai("These are yours. Let me read you your own words."),
            kai("\"Oct 3. Kids keep staying late in 404. In the morning, nobody remembers their names.\""),
            kai("\"Oct 9. I'm staying up here tonight to see who's doing it. My keys are on my belt.\""),
            narrate("The boulder shudders. Its cracks glow orange, and something inside the rock groans awake."));

    // Floor 3's way down (the east stairs) is lost in a haze until the Whisperer is beaten (see Haze).
    // The first time the player walks up to it:
    public static final List<Line> HAZE = List.of(
            narrate("A thick grey haze hangs over the stairs down. It's freezing, and it pushes you back."),
            narrate("From back in the library: whispering."),
            kai("It wants me to go back to the library."));

    // Every time, after that
    public static String hazeNotice(int found, int total) {
        return "The haze won't let you through. Back in the library, something keeps whispering. "
                + "Checkout cards found: " + found + " of " + total + ".";
    }

    // The Whisperer, still intangible (see Whisperer), the first time the player walks up to her
    public static final List<Line> MUMBLING = List.of(
            narrate("The Whisperer drifts between the last shelves, barely there. Your hand passes right through her."),
            say("Whisperer", "whisperer", "...______, Oct 2... ______, Oct 5... don't let them go... ______..."),
            kai("She's reading names, but they're all blacked out."),
            think("The librarian. The log said she reads them so they won't fade."),
            tip("Find the three checkout cards in the library. Their names will fill in her blanks."));

    // Every time, after that
    public static String whispererNotice(int found, int total) {
        return "She keeps whispering names you can't make out. Checkout cards found: " + found + " of " + total + ".";
    }

    // With all three cards: Kai reads the names out to her, and she turns solid
    public static final List<Line> NAMES = List.of(
            kai("I found the cards. I'll read every name with you."),
            narrate("Kai reads the names out, one by one. The whispering falters, then stops."),
            narrate("The Whisperer turns to face you, and for the first time, she looks solid."));

    // Trying the floor's way out without its key, the first time (then the locked note shows)
    public static List<Line> lockedOut(int floor) {
        return switch (floor) {
            case 1 -> List.of(
                    narrate("The front doors are locked."),
                    think("The log said the Principal keeps the front door key on him."));
            default -> List.of();
        };
    }

    // The first fight with one of these monsters: a few words first (keyed by the monster's name)
    public static List<Line> meeting(String monster) {
        return switch (monster) {
            case "Hall Monitor" -> List.of(
                    narrate("Its arm keeps unfolding, much longer than an arm should."));
            case "Librarian" -> List.of(
                    narrate("She raises one bony finger to her lips."),
                    kai("..Sorry."));
            case "Specimen 7" -> List.of(
                    narrate("A frog the size of a dog. The tag on its toe says 7."));
            case "The Mascot" -> List.of(
                    narrate("The mascot waves at you. The suit's head hangs empty."));
            default -> List.of();
        };
    }

    // ---------------------------------------------------------------- the clues (placed by Quests)

    public static final List<Line> LOGBOOK_OCT_3 = List.of(
            paper("Janitor's logbook, Oct 3", "Kids keep staying late in 404. I send them home at ten. In the "
                    + "morning their desks are empty, and nobody remembers their names. Not even their teachers."),
            kai("Kids staying late in 404. That's my classroom."),
            kai("Nobody remembers their names. Not even the teachers."));
    public static final List<Line> LOGBOOK_OCT_9 = List.of(
            paper("Janitor's logbook, Oct 9", "The attendance sheets are going blank: names fading right off the "
                    + "paper. I'm staying up here tonight to see who's doing it. My keys are on my belt."),
            kai("He stayed up here to catch whoever was doing it."),
            kai("He wrote that he was going down the west stairs. If he never came back up.."));

    public static final List<Line> CARD_ROOM_404 = List.of(
            paper("Checkout card: A History of Room 404", "Borrowed by: ______, Oct 2. ______, Oct 5. ______, Oct 8. "
                    + "Every name rubbed out. In the margin, someone has pencilled them back in, tiny and faint."),
            kai("Somebody wrote the names back in. So they wouldn't disappear."));
    public static final List<Line> CARD_NIGHT_CLASS = List.of(
            paper("Checkout card: Night Class", "Borrowed by: ______. Returned: never. On the back, the same "
                    + "pencilled names, over and over, as if someone kept saying them so they wouldn't be lost."),
            narrate("You read the names under your breath."),
            kai("Now I'll remember them too."));

    public static final List<Line> CARD_LAST_BELL = List.of(
            paper("Checkout card: The Last Bell", "Borrowed by: ______, ______ and ______, the night of the last bell. "
                    + "Returned: never. In the margin, in shaky pencil: I KEEP READING THEM SO THEY STAY."),
            kai("The librarian wrote this. She's been reading their names out loud this whole time."));

    public static final List<Line> REPORT_PAGE_1 = List.of(
            paper("Project REMEMBER, page 1", "What the school forgets, we keep. Two volunteers, both students "
                    + "who stayed late. Subject X: calm. Subject Zero, the first: restless, and growing."),
            kai("Two volunteers. Students who stayed late."),
            kai("Like me."));
    public static final List<Line> REPORT_PAGE_40 = List.of(
            paper("Project REMEMBER, day 40", "Subject Zero broke the glass of pod 2 and walked out. Its tracks "
                    + "go down the stairs and out into the quadrangle, to the trees. X keeps asking us its name."),
            kai("It got out. It's somewhere outside."),
            kai("\"X keeps asking us its name.\""));

    public static final List<Line> STAFF_HANDBOOK = List.of(
            paper("Staff Handbook, Rule 12", "No student is to remain in the building after midnight. Students who do "
                    + "will be dealt with by the Principal, personally."),
            paper("Memo to all staff (tucked inside)", "Students still in the building after midnight are to be struck "
                    + "from the register. Do not discuss them. Do not look for them. Do not remember them. - The Principal"),
            kai("\"Do not remember them.\" He ordered it."),
            kai("They didn't just forget those students. They made themselves forget."));
    public static final List<Line> REGISTER = List.of(
            paper("Register, Room 404", "Every name on the list has been struck through. At the bottom, in fresh "
                    + "ink: K A I. As you watch, the I fades away."),
            kai("That's me."),
            kai("I'm next."));

    public static final List<Line> YEARBOOK = List.of(
            paper("Yearbook: Room 404", "Every face in the class photo has been scratched out with a pen. One page is "
                    + "half torn out. On it: a photo of you, half rubbed away. KAI, CLASS OF ____."),
            kai("Half of me is already gone."));

    // Picking a clue up again (after giving up undid finding it): no need to read it all again
    public static List<Line> clueAgain(String title) {
        return List.of(narrate("You pick up the " + title.toLowerCase() + " again."));
    }

    // ---------------------------------------------------------------- the bosses

    // Before the fight. What the player says depends on how many of the floor's clues they found.
    public static List<Line> bossBefore(int floor, int found) {
        return switch (floor) {
            case 4 -> List.of(                   // (Its battle only comes after both pages are read to it)
                    kai("It's you. You came down here to stop it."),
                    narrate("The Brute stops. For a moment it seems to listen."));
            case 3 -> List.of(                   // (Her battle only comes after the cards' names are read to her)
                    kai("I know their names now, too. You can let them rest."),
                    narrate("The Whisperer shrieks, and every shelf in the library rattles."));
            case 2 -> switch (found) {
                case 0 -> List.of(narrate("Test Subject X drags itself out of the broken glass."));
                case 1 -> List.of(narrate("Test Subject X. A scrap of a student ID is still stuck to what's left of its sleeve."));
                default -> List.of(kai("They called you X because they forgot your name. I'm sorry."),
                        narrate("Subject X hesitates. Its mouth closes, just for a moment."));
            };
            case 1 -> List.of(                   // (He only sees him once he's found all three books)
                    say("Principal", "principal", "Put my books on the desk. Then sit down, and we'll finish your record."),
                    kai("No. These books are the only thing that remembers them."),
                    say("Principal", "principal", "Then I'll strike you out myself."),
                    narrate("The Principal's pen snaps in half."));
            default -> List.of();
        };
    }

    // Right after beating the boss (before its loot is picked up)
    public static List<Line> bossDown(int floor) {
        return switch (floor) {
            case 4 -> List.of(                   // (It drops nothing: beating it clears the way)
                    narrate("The rock crumbles. The keys fall loose and the stairs are clear."),
                    kai("Thank you."));
            case 3 -> List.of(
                    narrate("The library goes quiet. A different kind of quiet."),
                    narrate("Out at the east stairs, the haze over the stairs thins and drifts away."));
            case 2 -> List.of(narrate("Subject X sinks down into the broken glass, and goes still."));
            case 1 -> List.of(narrate("His pen rolls off the desk and stops."),
                    narrate("The register falls open on the floor. Every struck-out name is still there, under the ink."));
            default -> List.of();
        };
    }

    // Picking up what the boss dropped: what it was (the loot's own text), then what Kai makes of it.
    // readDay40: he's read Project REMEMBER's day 40 page (Subject Zero got out of pod 2)
    public static List<Line> bossAfter(int floor, String found, boolean readDay40) {
        if (floor == 2) {
            List<Line> lines = new java.util.ArrayList<>(List.of(
                    narrate(found),
                    kai("Subject Zero is X's brother.")));
            if (readDay40) lines.add(think("And it's somewhere outside."));
            lines.add(think("If any part of it still remembers him, this might calm it down."));
            return lines;
        }
        List<Line> after = switch (floor) {
            case 3 -> List.of(
                    think("She was holding on to their names. I'll hold on to them now."));
            default -> List.of(
                    think("The front door key. The log was right."));
        };
        List<Line> lines = new java.util.ArrayList<>();
        lines.add(narrate(found));
        lines.addAll(after);
        return lines;
    }

    // ---------------------------------------------------------------- the quadrangle

    public static final List<Line> OUTSIDE = List.of(
            narrate("Cold air. Every gate in the fence is chained."),
            paper("Night log, back page", "I never made it out to the quad. From the windows, the trees move when "
                    + "nobody's looking. If you get out there, keep moving."),
            narrate("The ground shudders. Out on the grass, the trees begin to move."),
            tip("SPACE to focus: time slows, and you can type. Type the word over a tree to strike it. "
                    + "SPACE again to move. Focus runs out, so pick your moments."),
            tip("Walls, the bus and trees stop your strikes; fences, benches and bushes don't. "
                    + "Keys 1-4 use a First Aid Kit, an Old Textbook, a Red Pen or a Hall Pass."));

    // The first tree felled, and half of them
    public static final List<Line> FIRST_TREE = List.of(
            kai("One down. They're slow. But there are a lot of them."));
    public static final List<Line> HALF_THE_TREES = List.of(
            narrate("Every root you cut runs the same way: down the path, toward the south gate."));

    // Subject Zero, hurt, calls up its saplings for the first time; the ground cracks for the first time
    public static final List<Line> FIRST_SAPLINGS = List.of(
            kai("It's calling more of them in through the gates."));
    public static final List<Line> FIRST_ROOTS = List.of(
            narrate("The ground cracks open under your feet."),
            kai("Move."));

    // Notices
    public static final String BREATHING = "Under a heap of leaves on the path, something is breathing.";
    public static final String OUT_OF_FOCUS = "Your focus is gone. Give it a moment to come back.";
    public static final String SAPLINGS = "Subject Zero calls up its saplings through the gates!";

    // healed: the HP actually got back (none at full health)
    public static String treeFelled(int healed, int left) {
        return "The Hollow Oak falls." + (healed > 0 ? " You catch your breath: +" + healed + " HP." : "") + "\n"
                + (left == 1 ? "1 tree left." : left + " trees left.");
    }

    // When the last tree falls (Subject Zero has risen out of its heap)
    // calmed: the player has Subject X's tentacle (see SubjectZero.CALMING_ITEM)
    // readPage1, readDay40: he's read Project REMEMBER's page 1 (Subject Zero, the first) and day 40 (pod 2)
    public static List<Line> awakening(boolean rememberedEveryone, boolean calmed, boolean readPage1, boolean readDay40) {
        List<Line> lines = new java.util.ArrayList<>(List.of(
                narrate("The last tree falls. Every root in the quadrangle goes still."),
                narrate("On the path to the south gate, the heap of dead leaves sits up. Every root you cut leads back to it."),
                say("Subject Zero", "subject_zero", "...my... name... what was... my name...")));
        if (readDay40) lines.add(kai("Subject Zero. The one that broke out of pod 2."));
        lines.add(readPage1 ? kai("The first one. Nobody remembers it. Not even you.")
                : kai("Nobody remembers it. Not even you."));
        if (rememberedEveryone) lines.add(kai("I remember all of them. I'll remember you."));
        lines.add(kai("I'm not staying here. I'm walking out."));
        if (calmed) {
            lines.add(kai("I've got something of your brother's."));
            lines.add(narrate("Kai holds up Subject X's tentacle. Subject Zero freezes, and the roots under your "
                    + "feet loosen their grip."));
            lines.add(narrate("It still comes for you. But slower now, as if some part of it is trying to remember."));
        }
        lines.add(tip("Subject Zero's words are longer. When the ground cracks around you, get out of the way: "
                + "SPACE to stop focusing, then run."));
        return lines;
    }

    // ---------------------------------------------------------------- the end

    // After Subject Zero. Finding every clue is the good ending. It comes in three parts: these words
    // as it falls; then the south gate opens and the player walks out as the sun comes up (a thought on
    // the way, dawnThought); then, through the gate, the last words (departure) and the ending screen.
    public static List<Line> ending(boolean remembered) {
        if (remembered) {
            return List.of(
                    narrate("Subject Zero comes apart into roots, dead leaves and old paper: pages from the register, "
                            + "and every name on them is still there."),
                    narrate("Somewhere a padlock drops. The chain on the south gate falls away, and over the wall "
                            + "the sky is turning grey."),
                    think("I can go home."));
        }
        return List.of(
                narrate("Subject Zero comes apart into roots and dead leaves. The chain on the south gate falls away."),
                narrate("Dawn comes, but the sky over the wall is red. Your head is pounding, and the ground "
                        + "won't keep still."),
                think("Just get to the gate."));
    }

    // The notice as the south gate opens
    public static String gateOpen(boolean remembered) {
        return remembered ? "The south gate is open. Walk out into the morning."
                : "The south gate is open. Your head is spinning.. get to the gate.";
    }

    // Halfway to the gate, as the sun comes up
    public static List<Line> dawnThought(boolean remembered) {
        if (remembered) {
            return List.of(narrate("The sky over the south gate turns gold. The stumps, the dead leaves, the broken "
                    + "fence: in the light, it's just a courtyard again."));
        }
        return List.of(think("It feels like I'm leaving someone behind."));
    }

    // Out through the south gate: the last words before the ending screen
    public static List<Line> departure(boolean remembered) {
        if (remembered) {
            return List.of(
                    narrate("You walk out through the south gate as the sun comes up. The night log is still in your bag."),
                    narrate("On Monday the register for Room 404 is full. Every name is back. Yours too."),
                    think("I'll keep his log. Someone should remember him."));
        }
        return List.of(
                narrate("You stumble out through the south gate. You don't remember the walk home. "
                        + "You sleep through the whole day."),
                narrate("On Monday, your seat in Room 404 is gone. Nobody can remember who used to sit there."),
                kai("Did I forget someone?"),
                narrate("You stare at the empty desk in Room 404 for a long time."));
    }

    // The ending screen's big word, and the line under it
    public static String endingTitle(boolean remembered) {
        return remembered ? "REMEMBERED" : "FORGOTTEN";
    }

    public static String endingHint(boolean remembered) {
        return remembered ? "You found every clue, and nobody was forgotten."
                : "Find every clue to remember everyone.";
    }

    // Waking up after losing, the first time (the notice below shows every time)
    public static final List<Line> FIRST_WAKE = List.of(
            kai("..Still here. Again."));

    // Waking up after losing
    public static final String WAKE_INSIDE = "You wake up with a gasp, back where you were last safe...";
    public static final String WAKE_OUTSIDE = "You wake up with a gasp by the main entrance...";
}
