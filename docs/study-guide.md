# Nightmare in Room 404: Study Guide

Everything you need to explain the game: a study plan, the story, every number in the gameplay, and where each part lives in the code. All numbers here were taken from the code itself (December 2026).

**Contents**
1. [The study plan](#1-the-study-plan)
2. [The story](#2-the-story)
3. [The player](#3-the-player)
4. [Items](#4-items)
5. [The word battle (inside the school)](#5-the-word-battle-inside-the-school)
6. [Every enemy, floor by floor](#6-every-enemy-floor-by-floor)
7. [The last stand (outside)](#7-the-last-stand-outside)
8. [Monsters on the map](#8-monsters-on-the-map)
9. [Normal vs. Hard](#9-normal-vs-hard)
10. [Losing, checkpoints and saving](#10-losing-checkpoints-and-saving)
11. [Where everything is in the code](#11-where-everything-is-in-the-code)
12. [Practice questions](#12-practice-questions)

---

## 1. The study plan

Nine sessions of about 1–2 hours each. For every part, learn **what it does**, **how it connects** to the rest, and **why** it was made that way. You don't need to memorise code. Tick each box when you can explain it out loud without looking.

| # | Session | Read in this guide | Open in the code | You're done when you can... |
|---|---|---|---|---|
| 1 | The story | Section 2 | `story/Story.java` (skim) | Tell the whole story in 2 minutes, and explain both endings |
| 2 | The big picture | Section 11 | `main/Main.java`, `main/GamePanel.java` | Explain what happens when you press Play, and what the game loop does |
| 3 | The world | Section 11 | `world/Room.java`, `world/Floor.java`, `world/World.java` | Draw the linked list of rooms and floors on paper |
| 4 | Maps and tiles | Section 11 | `tile/TileMap.java`, `tile/MapBuilder.java`, one file in `map/` | Explain map layers, collision, edge walls and the tile cache |
| 5 | The player and monsters | Sections 3, 8 | `entity/Player.java`, `entity/Monster.java` | Explain running and stamina, and how a monster notices and chases you |
| 6 | The word battle | Sections 4, 5 | `battle/BattleScreen.java`, `battle/BattlePanel.java` (rules only, skip drawing) | Work out the damage of any word, and explain the turn timer |
| 7 | Enemies and difficulty | Sections 6, 9 | `battle/*Enemies.java`, `main/Settings.java` | Name every floor's monsters and boss, and explain what Hard changes |
| 8 | The last stand | Section 7 | `battle/LastStand.java`, `entity/SubjectZero.java` | Explain focus, strikes, exploding words and Subject Zero's attacks |
| 9 | Quests, saving, audio, then practice | Section 10 | `story/Quests.java`, `story/Director.java`, `main/SaveGame.java`, `audio/Music.java` | Explain saving and losing, then answer all of Section 12 |

**Tips**
- Run the game while you study and match what you see to the code (walk through a door, then find where that happens).
- `docs/devlog.md` explains *why* things were done. Those are the questions people ask most.
- Skip the drawing code (`fillRect`, `drawString` and so on). Knowing "this method draws the backdrop" is enough.

---

## 2. The story

### The premise
**Kai** stays late in **Room 404** and falls asleep at his desk. In this school, anyone still inside after midnight gets **forgotten**: their names fade off every register, and nobody remembers them, not even their teachers. **The monsters are what the forgotten students became.**

The school **janitor** knew. He wrote everything he learned about the building at night in his **night log**, left it on the teacher's desk in Room 404, and went down the west stairs to find out what was causing it. He never came back. His log is Kai's guide: it has one page for each floor.

Behind it all is **Project REMEMBER**, an experiment in the labs that used two students who stayed late as test subjects. The first, **Subject Zero**, broke out of its pod and hid in the quadrangle, under the trees.

The **Principal** is the one who ordered it: his memo tells staff to strike late students from the register and "do not remember them."

### Floor by floor

| Where | What happens | Quest (clues) | Boss | How you get past |
|---|---|---|---|---|
| **Room 404** | Kai wakes up and finds the night log on the teacher's desk | — | — | — |
| **Floor 4: classrooms** | Stepping into the hallway, a **Ceiling Blob** drops on Kai: the first fight, with the controls explained | *The Janitor's Logbook*: 2 torn pages (Room 402, Room 403) | **The Brute**, asleep as a boulder blocking the West Stairs, with the janitor's keys stuck in it | Read both pages to the boulder. It wakes as the Brute; beat it and the stairs clear. **The Brute is the janitor** ("It's you. You came down here to stop it.") |
| **Floor 3: library** | The old librarian never left. She whispers names so they won't fade | *Overdue*: 3 checkout cards (1 in Library Entrance, 2 in Library West) | **The Whisperer**, at the far end of Library East. She's see-through until you have the cards | Read the cards' names to her, she turns solid, beat her. The haze over the East Stairs clears |
| **Floor 2: labs** | A slime trail leads away. Two students were kept in the Containment Lab | *Project REMEMBER*: 2 lab report pages (Chemistry Lab, Biology Lab) | **Test Subject X** in a pod in the locked Containment Lab. **Optional** | The Lab Assistant drops the keycard. Beat Subject X and it leaves its **tentacle**, tagged "SIBLING: SUBJECT ZERO". The stairs down are open anyway |
| **Floor 1: offices** | The front doors are right there, but locked | *Permanent Record*: 3 books (Staff Handbook in the Faculty Room; register and yearbook in the Records Room) | **The Principal**, behind his counter. His office stays locked until you have all 3 books | Kai recites what the books prove, the door opens, beat him, take the **Master Key** |
| **The quadrangle** | Every gate is chained. The trees come alive | — | **Subject Zero** (final boss), sleeping under a heap of leaves by the south gate | Fell every tree, then Subject Zero rises. Beat it and the south gate opens |

### What the clues reveal
- **Logbook pages:** kids who stayed late in 404 vanished and nobody remembered them; the janitor stayed up to catch whoever was doing it.
- **Checkout cards:** names rubbed out, but someone (the librarian) kept pencilling them back in: "I KEEP READING THEM SO THEY STAY."
- **Lab reports:** two volunteers, both students who stayed late. Subject Zero broke out of pod 2 on day 40 and went to the trees. "X keeps asking us its name."
- **Staff Handbook:** Rule 12, and the Principal's memo ordering staff to forget late students.
- **Register:** every name struck out. At the bottom, in fresh ink, K A I, and the I is fading.
- **Yearbook:** every face scratched out, and a half rubbed away photo of Kai.

### The tentacle (optional)
If Kai carries **Subject X's tentacle** into the final fight, Subject Zero recognises its brother: it moves slower, and its root attacks come less often (see Section 7).

### The two endings
The ending depends on the **10 clues** (2 + 3 + 2 + 3).

| Ending | When | What happens |
|---|---|---|
| **REMEMBERED** (good) | You found all 10 clues | Subject Zero falls apart into pages of the register, with every name still there. Kai walks out at sunrise. On Monday the register for Room 404 is full again, Kai's name too. He keeps the janitor's log so someone remembers him |
| **FORGOTTEN** (bad) | You missed any clue | The sky at dawn is red. Kai stumbles home and sleeps all day. On Monday his seat in Room 404 is gone and nobody remembers who sat there. "Did I forget someone?" |

Note that the Floor 2 clues are optional for getting through the game, but you need them for the good ending.

**The theme in one sentence:** being forgotten is the real horror, and remembering people (reading their names, keeping their records) is how Kai fights it.

---

## 3. The player

| Stat | Value | Notes |
|---|---|---|
| Health | 100 | Shown on the bottom bar |
| Starting items | 3 First Aid Kits, 1 Old Textbook, 1 Red Pen, 1 Hall Pass | |
| Walk speed | 3 px per frame | The game runs at about 60 frames a second |
| Run speed (Shift) | 5 px per frame | |
| Stamina | 360 | Running uses 2 per frame, so a full bar is **3 seconds** of running |
| Stamina back | 1 per frame walking, 2 standing still | Empty to full: 6 s walking, 3 s standing |
| Low health | At 25% health or less you hear a heartbeat; at 30% or less the battle health bar glows red | |

**Controls:** W A S D walk, Shift run, E / Space / Enter read on, J journal, Esc pause.

---

## 4. Items

You start with one of each (and 3 kits). More come from clues, bosses and random drops.

| Item | In the word battle | Outside (keys 1–4) |
|---|---|---|
| **First Aid Kit** | Heals 30 HP. Doesn't cost your turn | Key 1: heals |
| **Old Textbook** | Thrown: 18 damage straight away | Key 2: thrown at the nearest monster, 30 damage |
| **Red Pen** | Next attack +25% damage. Stacks up to +100% (4 pens = double damage) | Key 3: doubles the next strike |
| **Hall Pass** | 50% chance to dodge the next enemy attack. Stacks up to 100% (2 passes = sure dodge) | Key 4: everything freezes for 3 seconds |

Using an item in the word battle is **free**: it doesn't use up your turn.

### Where items come from

**Random drops:** an ordinary monster you beat drops one random item **75% of the time on Normal** (50% on Hard). Each of the 4 items is equally likely (25% each). Bosses don't give random drops; they have their own loot.

**Clues** (each comes with one item):

| Clue | Where | Item |
|---|---|---|
| Logbook page (Oct 3) | Room 402 | +1 First Aid Kit |
| Logbook page (Oct 9) | Room 403 | +1 Red Pen |
| Checkout card: A History of Room 404 | Library (West) | +1 Old Textbook |
| Checkout card: Night Class | Library (West) | +1 First Aid Kit |
| Checkout card: The Last Bell | Library (Entrance) | +1 Red Pen |
| Lab report, page 1 | Chemistry Lab | +1 Hall Pass |
| Lab report, day 40 | Biology Lab | +1 First Aid Kit |
| Staff Handbook | Faculty Room | +1 Red Pen |
| Attendance register | Records Room | +1 First Aid Kit |
| Yearbook | Records Room | +1 Old Textbook |

**Boss and special loot:**

| Who | Drops |
|---|---|
| The Brute | Nothing (beating it clears the stairs) |
| The Whisperer | The three checkout cards (names filled in) + 1 kit, 1 textbook, 1 hall pass |
| Lab Assistant | The Containment Keycard |
| Test Subject X | Its tentacle + 2 kits, 1 red pen, 1 hall pass |
| The Principal | The Master Key + 2 kits, 1 textbook, 1 red pen, 1 hall pass |

---

## 5. The word battle (inside the school)

Touching a monster inside the school opens the word battle (`BattleScreen`).

### How a turn works
1. You get a **4 × 4 grid of letters**. Spell a word by clicking letters or typing them. Words need **at least 3 letters** and must be in the dictionary.
2. **Enter / ATTACK** hits the monster. The used letters are replaced with new ones.
3. Then the monster attacks, and it's your turn again.

Other actions:
- **Shuffle:** rearranges your letters. Free.
- **Scramble:** gives you all new letters, but **costs your turn**.
- **Items** and **First Aid Kits:** free.
- The board always keeps **at least 5 vowels**. A Q comes as a "Qu" tile.

### Damage formula

> **damage = (sum of letter values) × length bonus × 2.5**, then × bonus tile, then × Red Pen. Rounded, and at least 1.

**Letter values** (rare letters are worth more):

| Value | Letters |
|---|---|
| 1 | a e i o u n r t l s (every letter not listed below) |
| 1.25 | d g |
| 1.5 | b c m p |
| 1.75 | f h v w y |
| 2 | k |
| 2.75 | j x |
| 3 | q z |

**Length bonus** (longer words hit much harder):

| Letters | 3 | 4 | 5 | 6 | 7 | 8 | 9+ |
|---|---|---|---|---|---|---|---|
| × | 1.0 | 1.25 | 1.6 | 2.0 | 2.5 | 3.0 | 3.5 |

**Examples**
- **CAT** = (1.5 + 1 + 1) × 1.0 × 2.5 = 8.75 → **9 damage**
- **HOUSE** = (1.75 + 1 + 1 + 1 + 1) × 1.6 × 2.5 = 23 → **23 damage**
- **MONSTER** = (1.5 + 6 × 1) × 2.5 × 2.5 = 46.9 → **47 damage**

So one 7-letter word does about five times the damage of a 3-letter word.

### Bonus tiles
Spelling a long word turns one of its replaced letters into a bonus tile:

| Word length | Bonus tile | Effect when you use it in a word |
|---|---|---|
| 5 letters | **Green** | Heals you 10 HP (per green tile in the word) |
| 6 letters | **Gold** | × 1.5 damage |
| 7+ letters | **Crystal** | × 2 damage (doesn't stack with Gold; Crystal wins) |

### The turn timer
Each of your turns has a clock. When it runs out, your word is dropped and the monster attacks. It only runs on your turn. It can be turned off in Options.

> **seconds = 45 − (monster's health − 80) ÷ 4**, never more than 45, never less than 15.

Weak monsters give you a lot of time; strong ones very little. The bosses had their health cut to 75% because they were too tough, but their clock still uses their old health, so it stays short. Every monster's time is in the table in Section 6.

### The monster's turn
Each monster has a list of attacks, each with a **weight**. The chance of an attack = its weight ÷ the total weight. An attack can:
- **Deal damage** to you
- **Scratch out** some of your letters: they can't be used for **2 turns**
- **Heal** the monster

A Hall Pass can make you dodge the whole attack.

### Winning and losing
- **Win:** the monster is gone for good, you keep your health and items, and it may drop an item.
- **Lose:** choose **Try Again** or **Give Up** (see Section 10).

---

## 6. Every enemy, floor by floor

**How to read these tables:** HP is health. Damage is per hit. "Scratch" is how many of your letters it scratches out for 2 turns. Chance is how often the monster picks that attack. Timer is your seconds per turn. Hard numbers are in Section 9.

### Floor 4: the classrooms (classroom backdrop)

| Monster | Where | HP | Timer | Attacks (chance) |
|---|---|---|---|---|
| **Ceiling Blob** (first fight) | Hallway outside 404 | 40 | 45 s | Goo Splat: 5 dmg (100%) |
| **Desk Mimic** | Room 402 | 80 | 45 s | Pencil Bite: 9 dmg (60%) · Homework Spit: 8 dmg + scratch 2 (40%) |
| **Chalk Wraith** | Room 402 | 85 | 44 s | Screech: 8 dmg (50%) · Erase: 4 dmg + scratch 2 (30%) · Dust Cloud: heals 6 (20%) |
| **Crawler** | Room 403 (×2), Hallway 402 | 75 | 45 s | Slime Splat: 7 dmg (50%) · Healing Ooze: heals 8 (50%) |
| **Hall Monitor** | Room 403, Hallway 403 | 80 | 45 s | Long Reach: 9 dmg (60%) · Write-Up: 6 dmg + scratch 3 (40%) |
| **BOSS: The Brute** | West Stairs | 105 | 30 s | Rock Throw: 13 dmg (33%) · Rocky Regeneration: heals 10 (33%) · Earthquake Stomp: 8 dmg + scratch 3 (33%) |

### Floor 3: the library (library backdrop)

| Monster | Where | HP | Timer | Attacks (chance) |
|---|---|---|---|---|
| **Undead Scholar** | Library Entrance, Hallway (Library West) | 85 | 44 s | Page Whack: 9 dmg (64%) · Book Bash: 6 dmg + scratch 2 (36%) |
| **Librarian** | Library Entrance | 90 | 43 s | SHHHH!: 10 dmg (63%) · Overdue Notice: 6 dmg + scratch 2 (38%) |
| **Bookworm** | Library West (×2), Hallway (Library East) | 85 | 44 s | Page Bite: 10 dmg (60%) · Ink Smear: 5 dmg + scratch 2 (40%) |
| **Paper Golem** | Library West | 90 | 43 s | Hardcover Punch: 11 dmg (60%) · Paper Cuts: 8 dmg (40%) |
| **BOSS: The Whisperer** | Library East | 120 | 25 s | Echoing Scream: 15 dmg (43%) · Soul Feast: heals 9 (29%) · Cursed Murmur: 5 dmg + scratch 2 (29%) |

### Floor 2: the labs (lab backdrop)

| Monster | Where | HP | Timer | Attacks (chance) |
|---|---|---|---|---|
| **Flask Slime** | Chemistry Lab, Hallway (Chemistry) | 80 | 45 s | Acid Spit: 10 dmg (60%) · Ooze Over: 3 dmg + scratch 3 (40%) |
| **Lab Assistant** (has the keycard) | Chemistry Lab | 85 | 44 s | Acid Spit: 9 dmg (60%) · Ooze Over: 3 dmg + scratch 2 (40%) |
| **Specimen 7** | Biology Lab, Hallway (Biology) | 90 | 43 s | Tongue Snap: 9 dmg (67%) · Body Slam: 4 dmg + scratch 2 (33%) |
| **Anatomy Model** | Biology Lab | 85 | 44 s | Pointer Jab: 11 dmg (60%) · Bone Rattle: 6 dmg + scratch 2 (40%) |
| **BOSS: Test Subject X** (optional) | Containment Lab | 128 | 23 s | Mutant Claw: 15 dmg (30%) · Bio-Reconstruction: heals 9 (30%) · Tentacle Whip: 8 dmg + scratch 2 (39%) |

### Floor 1: the offices (staff room, records room and office backdrops)

| Monster | Where | HP | Timer | Attacks (chance) |
|---|---|---|---|---|
| **Leftovers** | Faculty Room | 90 | 43 s | Mold Bite: 13 dmg (55%) · Spore Puff: 6 dmg + scratch 2 (27%) · Reheat: heals 10 (18%) |
| **Substitute** | Faculty Room, Hallway (Records Room) | 95 | 42 s | Roll Call: 14 dmg (60%) · Pop Quiz: 5 dmg + scratch 3 (40%) |
| **Shadow Stalker** | Records Room (×2), Hallway (Faculty Room) | 95 | 42 s | Shadow Swipe: 10 dmg (47%) · Shadow Strike: 8 dmg (53%) |
| **The Mascot** | Records Room | 90 | 43 s | Big Hug: 11 dmg (75%) · Team Spirit: heals 10 (25%) |
| **BOSS: The Principal** | Principal's Office | 150 | 15 s | Paddle: 15 dmg (58%) · Detention: 8 dmg + scratch 4 (25%) · Expel: 20 dmg (8%) · Coffee Break: heals 15 (8%) |

### Outside: the quadrangle (fought on the map, see Section 7)

Outside, a monster's damage is what you take when it **grabs** you. The attack is picked by chance the same way.

| Monster | HP | Grab damage (chance) |
|---|---|---|
| **Hollow Oak** (tree) | 60 | Root Snare: 9 (38%) · Branch Lash: 12 (31%) · Leaf Storm: 6 (23%) · Drink Deep: 0 (8%) |
| **Sapling** | 1 (one word kills it) | Switch: 6 (100%) |
| **FINAL BOSS: Subject Zero** | 240 | Crushing Grip: 20 (60%) · Many Mouths: 15 (40%) |

### Patterns worth pointing out
- **Difficulty rises floor by floor:** ordinary monsters go from 75–85 HP on Floor 4 to 90–95 HP on Floor 1, and their best hits from 9 to 14.
- **Bosses grow too:** Brute 105 → Whisperer 120 → Subject X 128 → Principal 150 → Subject Zero 240. Their timers shrink: 30 → 25 → 23 → 15 seconds.
- **Every boss can heal itself**, so you have to keep up the damage.
- **Each monster type has a style:** hitters (Paper Golem, Shadow Stalker), scratchers (Hall Monitor, Flask Slime) and healers (Crawler, Mascot).
- **The Principal's Expel (20 damage)** is rare (8%) but the biggest single hit inside the school.

---

## 7. The last stand (outside)

Once Kai unlocks the front doors with the Master Key, he's in the quadrangle. There's no battle screen here: everything is fought on the map (`LastStand`).

### How it works
1. The trees wake up one after another (the nearest after about 2.5 seconds) and hunt Kai.
2. Each monster has a **word over its head**.
3. Press **Space to focus**: the world slows to **30% speed**, Kai stands still, and you can type.
4. Type a monster's word (its first letter picks the target) and a **strike** flies at it.
5. Press Space again to move. Focus runs out, so the rhythm is: run somewhere safe, focus, strike, run again.

### Focus meter

| | Normal | Hard |
|---|---|---|
| Full meter | 5 seconds | 4 seconds |
| Needed to start focusing | 1 second's worth | same |
| Refills (while not focusing) | empty to full in about 7 s | same |
| Each word typed | gives some focus back | same |
| Each wrong key | costs some focus, and breaks your streak | same |

### Strike damage

> **damage = letters × 3.5 × streak bonus** (× 2 with a Red Pen)

- **Streak:** +10% for each word in a row with no mistake, up to +50% (5 words).
- Example: **OAK** = 3 × 3.5 = 10.5 → **11 damage**. A Hollow Oak (60 HP) takes about 6 short words, fewer as its words get longer.
- **Words get longer as a monster weakens.** Trees: 3–5 letters at first, up to 5–8. Subject Zero: 5–7 letters at first, up to 7–11. Saplings: always 3–4.
- **What blocks strikes:** walls, the bus and trees. **What doesn't:** fences, benches and bushes, and anything right next to you. So hiding behind the bus or a fence matters.

### Exploding words
A word that would **finish off** its monster is sometimes an **exploding word** (shown in orange): **35% of the time on Normal, 10% on Hard.** When it kills the monster, every other monster within 90 px takes **10 damage**, gets thrown back, and reels for 1.5 seconds.

### Getting hit
- A monster that reaches you grabs you: damage (from the table in Section 6), you're knocked back, and your focus breaks.
- You can't be hit again for just over a second, and the monster stands reeling for a moment.
- **Each tree you fell gives back 10 HP.**

### Subject Zero (final boss)
It wakes when the last tree falls.
- **Roots:** every few seconds the ground cracks around Kai (a warning of about 1.25 seconds), then roots burst up for **15 damage**. Get out of the way. As it weakens, the roots come up to 40% more often, with more cracks around you.
- **Saplings:** when it drops to **two thirds** health and again at **one third**, it calls saplings through the gates: **2 at a time on Normal, 3 on Hard**.
- **With Subject X's tentacle:** it moves at 1.5 instead of 2.5 px per frame, and its roots come 1.7 times less often.

### Speeds outside

| Monster | Normal | Hard |
|---|---|---|
| Hollow Oak | 2 px/frame | 3 px/frame |
| Sapling | 2 | 3 |
| Subject Zero | 1.5 (60% of 2.5) | 2.5 |
| Subject Zero with the tentacle | 1.5 or slower | 1.5 |
| *Kai (for comparison)* | *walk 3, run 5* | *same* |

### Why on the map?
If asked: "We first made a typing race on its own screen, then moved the fight onto the map so the quadrangle's layout matters." (The old typing race was deleted when the code was simplified.)

---

## 8. Monsters on the map

How the monsters inside the school move (`Monster.java`):

| Behaviour | Value |
|---|---|
| Patrol | Walks back and forth along a set path at 2 px per frame |
| Notices you | Within 4 tiles, **only if nothing solid is between you** (walls, shelves, desks, benches) |
| Chase speed | 3 px per frame (the same as your walk, so you can only escape by running) |
| Gives up | When you're 7 tiles away, or it's stuck for a while |
| Lost sight of you | Follows your trail for 3 seconds, then goes back to its route |
| Stuck on something | Steps sideways to get around it |

**Where the monsters are:** every room has 2–3 monsters, and most hallway screens have 1 patrolling the corridor. **Safe spots:** Room 404, the hallway outside it, the library entrance hallway, the main entrance and the stairwells. Every monster starts at least 4 tiles from a door, so walking into a room is never an instant fight.

---

## 9. Normal vs. Hard

Chosen after pressing Start Game.

| | Normal | Hard |
|---|---|---|
| Monster health | as listed | **+30%** |
| Monster damage | as listed | **+25%** |
| Turn timer | as listed | **20% shorter** |
| Random item drop | 75% | 50% |
| Trees outside | 4 | all 6 |
| Tree and sapling speed | 2 | 3 |
| Subject Zero speed | 60% (1.5) | full (2.5) |
| Saplings per wave | 2 | 3 |
| Exploding word chance | 35% | 10% |
| Focus meter | 5 s | 4 s |

### Hard numbers

| Monster | HP (Normal → Hard) | Timer (Normal → Hard) |
|---|---|---|
| Ceiling Blob | 40 → 52 | 45 → 36 s |
| Crawler | 75 → 98 | 45 → 36 s |
| Desk Mimic, Hall Monitor, Flask Slime | 80 → 104 | 45 → 36 s |
| Chalk Wraith, Undead, Bookworm, Anatomy Model, Lab Assistant | 85 → 111 | 44 → 35 s |
| Librarian, Paper Golem, Specimen 7, Leftovers, Mascot | 90 → 117 | 43 → 34 s |
| Substitute, Shadow Stalker | 95 → 124 | 42 → 34 s |
| The Brute | 105 → 137 | 30 → 24 s |
| The Whisperer | 120 → 156 | 25 → 20 s |
| Test Subject X | 128 → 166 | 23 → 18 s |
| The Principal | 150 → 195 | 15 → 12 s |
| Hollow Oak | 60 → 78 | — |
| Subject Zero | 240 → 312 | — |

**Damage on Hard** (× 1.25, rounded): 3 → 4, 4 → 5, 5 → 6, 6 → 8, 7 → 9, 8 → 10, 9 → 11, 10 → 13, 11 → 14, 12 → 15, 13 → 16, 14 → 18, 15 → 19, 20 → 25.

---

## 10. Losing, checkpoints and saving

### Losing a battle inside
- **Try Again:** the same fight starts over.
- **Give Up:** you wake up where you arrived on the current floor (your **checkpoint**). Your health, kits and items go back to what they were then, and monsters on this floor that you beat since come back. The first Ceiling Blob stays beaten.

### Losing outside
You wake up at the main entrance with **at least 50 HP**. Trees you've felled stay felled (each one felled saves your progress).

### Saving
- **Esc** pauses: Resume, Save, Main Menu.
- **3 save slots.** Saving over a used slot asks first.
- You can't save in the last moments (Subject Zero rising, or after it's beaten).
- Save files are plain text (`key=value`) in a `.nightmare404` folder in the player's home folder. **Why there:** the folder the game's JAR is in often can't be written to. **Why text files:** easy to read and debug, and they don't break when a class changes.
- **Records** (the journal's creature cards, clues and endings) are kept in their own file and are never reset, not even by a new game.

---

## 11. Where everything is in the code

92 Java files, about 16,900 lines (13,400 without blank lines and comments), in 9 packages under `src/main/java/nightmare404/`. Every class is in its own file.

| Package | Lines | What it does | Key files |
|---|---|---|---|
| `main` | 1,399 | Starts the game, runs the game loop, settings, saving | `Main` (the window, and which screen it shows), `GamePanel` (the loop: update then draw about 60 times a second), `Settings`, `SaveGame`, `Records` |
| `world` | 788 | The school as a **linked list** | `Room` (links: left, right, door), `Floor` (doubly linked list of rooms), `World` (builds it all), `Encounters` (where monsters stand) |
| `map` | 1,727 | The layout of each place | `Classroom`, `Hallway`, `Library`, `Lab`, `Office`, `Ground`, `Quadrangle`, `Stairs` |
| `tile` | 1,136 | Drawing maps and collision | `TileMap` (layers, collision, the cached image), `TileSet` (every tile picture), `MapBuilder` (edge walls) |
| `entity` | 2,254 | Everything that moves | `Player`, `Monster`, `Hunter`, `TreeMonster`, `SubjectZero`, `Sapling`, `SleepingBoss`, `Whisperer`, `Clue` |
| `battle` | 4,867 | The fights | `BattleScreen` (starts a word battle), `BattlePanel` (the word battle itself), `LastStand` (outside), `*Enemies` (monster stats), `*Backdrop` (backgrounds drawn in code) |
| `story` | 1,258 | Story and quests | `Story` (every line of text), `Quests` (where clues are), `Director` (when scenes play) |
| `ui` | 3,057 | Screens and menus | `MainMenu`, `LoadScreen`, `PauseMenu`, `DialogueBox`, `Journal`, `Bestiary`, `HealthBar`, `QuestTracker`, `EndingScreen`, `TextWrap` |
| `audio` | 407 | Music and sound | `Music` (which track plays where), `Sound` (effects), `Channel` (one music track that fades in and out), `Audio` (opens the sound files) |

### How the code is written
The code only uses what an introductory Java course teaches:
- **Classes and objects**, `extends` and overriding (for example `Monster` → `Hunter` → `TreeMonster`, and `Backdrop` → `LabBackdrop`).
- **Arrays, `ArrayList`, `HashMap` and `HashSet`**, `if`/`else`, loops, the classic `switch` (`case ...: break;`), `static final` constants, and plain `try`/`catch`.
- Kinds of things are `int` constants (for example `Line.SPEECH`, `Loot.LOOK_KEY`), not enums.
- No lambdas, streams, records, threads or inner classes. Everything runs on Swing's own thread.

**The game loop:** `GamePanel` is a `javax.swing.Timer` that fires every 16 ms. Each time, it works out how many 1/60-second steps have passed (`System.nanoTime()`), runs `update()` that many times, then calls `repaint()`. So the game keeps 60 updates a second even if the timer is late.

**The keys:** `GamePanel` is a `KeyListener`. `keyPressed` and `keyReleased` set `boolean`s (up, down, run...). A key that should act once per press (E, Space, Esc) only counts again after it's let go, so holding it down does nothing more. Typed letters go into an `ArrayList<Character>` that `update()` reads.

**The sound:** each music track and sound effect is a Java `Clip`, opened the first time it's needed and kept in a `HashMap`. A `Channel` fades music in and out by changing the Clip's volume a little on each tick of its own Swing `Timer`. If a Clip can't be opened (no sound card), the game carries on silently.

**The four data structures** (marked `DATA STRUCTURE:` in the code):
| Structure | Where | What it's for |
|---|---|---|
| Linked list | `Room`, `Floor` | The rooms of a floor, and the floors through the stairs |
| Stack | `Monster` (its trail) | Retracing its steps back to its route after a chase |
| Queue | `DialogueBox` | The lines of a conversation, shown one after another |
| 2D array | `TileMap` | The tiles of a map, by layer, column and row |

### Big design decisions (likely questions)
- **Linked list instead of a grid:** each room knows its neighbours directly; floors link through the stairs.
- **Fixed screens in rooms, following camera in hallways:** rooms hide what's ahead (good for horror); the long hallway needs to scroll.
- **Tile cache:** each map is drawn once into an image, which made frames 6–7× faster.
- **Edge walls:** thin invisible walls so the stairs can only be entered from one end.
- **Line of sight:** monsters can't see through walls, so sneaking works.
- **Swing Timer instead of a thread:** everything (updating, drawing, keys, battles) runs on one thread, so nothing can change in the middle of being drawn.
- **Java's built-in `Clip` for sound:** simple to read. (An earlier version mixed the sounds itself, which was faster to change volume but much harder to follow.)
- **Text save files in the home folder:** writable everywhere, easy to debug.

---

## 12. Practice questions

Answer out loud without looking. The answers are in the sections above.

**Story**
1. Why do the monsters exist?
2. Who is the Brute, and how do you wake it?
3. Why can't you hit the Whisperer at first?
4. What does the tentacle do, and is Subject X required?
5. What decides which ending you get?
6. What did the Principal do?

**Gameplay**
7. How much damage does "HOUSE" do? What about "QUIZ"?
8. What do green, gold and crystal tiles do, and how do you get them?
9. How long is your turn against the Principal, and why so short?
10. What does a Hall Pass do in battle? Outside?
11. What's the chance an ordinary monster drops an item on Normal?
12. What changes on Hard?
13. What is an exploding word?
14. How do you avoid Subject Zero's roots?
15. What happens when you give up a battle?

**Code**
16. Where is the game loop?
17. How are rooms connected?
18. Where are a monster's stats written?
19. Why is the hallway camera different from the classrooms'?
20. Where are save files kept, and why there?

*(Answer to 7: HOUSE = 23. QUIZ uses 3 tiles: Qu, I, Z. Their values are 3 + 1 + 3 = 7, and the word counts as 4 letters long, so 7 × 1.25 × 2.5 = 21.9 → 22 damage.)*
