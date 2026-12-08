# Nightmare in Room 404 — Development log

A running record of how the game is being made: what was built, what went wrong, and why each decision was taken. It's the raw material for a full "making of" documentary once the game is finished, so **add an entry every time you work on the game**, even a short one.

Template for new entries:

```
## YYYY-MM-DD — Title
**Goal:** what you set out to do
**What happened:** what was built or changed (files)
**Problems:** what went wrong, what the cause turned out to be, how it was fixed
**Decisions:** choices made and why (and alternatives you rejected)
**Open issues:** anything left for later
```

---

## Where the project started

- **Language and tools:** Java (Swing), developed in Eclipse and VS Code; pixel art in Aseprite.
- **Screen:** 25 × 19 tiles of 32 px (800 × 608). The width is 800 because 800 ÷ 32 = 25 exactly; the height is 608 rather than the "standard" 600 because 600 ÷ 32 = 18.75 isn't a whole number of tiles.
- **Player:** sprites are 32 × 64 (1 tile wide, 2 tall), with 12 frames (up/down/left/right × idle/walk1/walk2). Speed is 3 px per frame at 60 FPS. The hitbox is a 16 × 16 box at the feet so the player fits through 1-tile aisles.
- **World:** a grid of rooms identified by `(mapX, mapY)`, with one hand-placed classroom (Room 404) and open "plain rooms" everywhere else.

---

## 2026-10-29 — Startup error hunt

**Goal:** find out why the game reported an error.
**What happened:** the code compiled cleanly. Running it without the `res` folder on the classpath crashed with `IllegalArgumentException: input == null!` from `ImageIO.read`: `getResource(...)` returns `null` when an image can't be found.
**Decisions:** confirmed that `res` is registered as a source folder in Eclipse, so the images do load there. Image loading was later changed to check for `null` and report the missing file by name.

## 2026-10-29 — The down-walk animation, part 1: a frame that wasn't

**Goal:** fix the down-walk animation, which seemed to "flip" on `down_walk2`.
**Problems:** a pixel comparison showed `down_walk2.png` was almost a copy of `down_walk1.png` shifted 3 px left: the same leg forward, in a different place. In game, the character slid sideways and repeated one stride.
**What happened:** `down_walk2` was rebuilt from `down_walk1` with the legs (rows 45–63) mirrored around the shirt's centre line, so the other leg steps forward and the head and coat stay put.

## 2026-10-29 — Re-exported sprites

**What happened:** 5 sprites came back from Aseprite with "(1)" in their names (`down_walk1 (1).png` and others), so the game couldn't find them. They were renamed back. The new `down_walk1` had been moved 3 px to line up with `down_idle`, so `down_walk2` was rebuilt again from it.
**Lesson:** when re-exporting, overwrite the existing file instead of saving a copy.

## 2026-10-29 — The down-walk animation, part 2: the head flip

**Goal:** the head and hair still flipped left/right while walking down. Fix it **in code**, without touching the PNGs.
**Problems:** the checklist covered draw-time flipping, the files loaded, the frame sequence and the draw position. None of them had a bug. The cause was the art: `down_idle.png` has a different head (the fringe parts on the opposite side), and the walk cycle `walk1 → idle → walk2 → idle` showed it every other frame.
**What happened:** each direction got its own walk cycle. Down uses `walk1, walk1, walk2, walk2`, skipping the idle frame while keeping the same pace. `WalkStripDebug` was added: it renders the 4 down frames through the real draw code and checks the head is identical (241 differing pixels before, 0 after).
**Open issues:** standing still still shows `down_idle`'s different head. The proper fix is to redraw that head to match the walk frames.

## 2026-10-29 — Room 404 from Aseprite tiles

**Goal:** replace the code-drawn classroom with a layout made from a new 36-tile set (`res/tiles/Classroom2`) and the provided `ClassroomMap` design.
**What happened:** the classroom became 4 layers (floor, vertical walls, horizontal walls, objects) plus a hand-written SOLID grid, loaded from the classpath. Both bottom doors led out at first; then the broken door was made solid on request.
**Decisions:** the layout's 25 × 18 map fits the 25 × 19 screen, leaving a 32 px strip at the bottom. Making the empty space above and below equal (79 px vs 64 px, caused by a 15 px margin in the top wall art) was considered and left as is.

## 2026-10-29 — Floor 4 and the linked list

**Goal:** add two more classrooms, a hallway based on the mockups, stairs at both ends (the east one destroyed), and connect everything with a **linked list**.
**What happened:**
- **Rooms 402 and 403:** 403 faces left (mirrored furniture made in code), and 402 has a different desk layout and different broken doors. All classrooms share one "shell" and differ only in their furniture grid.
- **Hallway:** 3 screens built from the tile set, following the mockups: front wall with doors and windows, pillars between rooms, a corridor, a railing, and the floor below shown darkened.
- **Stairs:** 6 new tiles (landing, step, rail, broken step, hole, rubble) drawn in the same palette. The west stairwell works (no function yet); the east one is caved in.
- **Linked list:** each screen is a `Room` node with `left`, `right` and `door` links; `Floor` is a doubly linked list (`head`, `tail`, `append`); `World` builds it. The game tracks `currentRoom` instead of `mapX`/`mapY`.
- **Collision** is now computed from the tiles instead of hand-written SOLID grids. Room 404's computed collision matched the old grid exactly.
**Problems:** the doors painted on the floor below the railing were being counted as real doors. Fixed: a door only counts if the player can stand on it.
**Decisions:** custom nodes instead of `java.util.LinkedList`, because the game needs each room to know its neighbours directly. Floors will be linked the same way through the stairs (a multilevel linked list).
**Docs:** `docs/hallway-guide.md` explains every step for beginners.

## 2026-10-29 — Fixed screens or a following camera?

**Question:** is it OK that the camera doesn't follow the player?
**Decision:** keep fixed screens for rooms. They're each composed as one screen, they hide what's ahead (good for horror), and they're simpler. But the hallway is one long corridor, so give it a camera that follows the player.
**What happened:** `GamePanel.cameraX()` centres the player but never scrolls toward a `null` link, so classrooms never scroll and the hallway stops at the building's ends. The neighbouring room is drawn through the `left`/`right` link. Crossing between hallway nodes shifts `x` by one screen width, so nothing jumps; tests showed at most 3 px of movement per frame. Collision at a seam checks the neighbour's tiles.

## 2026-10-29 — Health bar moves to a bottom UI bar

**Goal:** remove the health bar floating over the player's head and put it in a UI bar at the bottom of the screen. It's temporary because the UI design isn't settled; the bar can be at most one 32 px tile tall.
**What happened:**
- `Player.draw()` no longer draws the bar; it only draws the sprite.
- New class `BottomUI` draws a dark strip across the bottom row with an "HP" label, a 160 px bar and the value as text (for example "75 / 100"). It's drawn last in `GamePanel.paintComponent()`, after the camera shift is undone, so it stays fixed on screen and nothing covers it.
- `WalkStripDebug` no longer leaves 12 px above the sprite for the old bar.
**Decisions:**
- **Why the bottom row is free:** every map is 18 rows tall, but the screen is 19 rows (608 px). Row 18 (y 576–607) was the "leftover" black strip noticed earlier, and it's exactly the 32 px the UI is allowed. The odd screen height turned out to be useful.
- **Why a separate class:** the UI will grow (items, stamina, messages...). Giving it its own class now keeps `GamePanel` and `Player` from filling up with drawing code.
**Checks:** a rendered screen with health set to 75 shows the bar three-quarters full; the walk-animation and Floor 4 walking tests still pass.
**Open issues:** the room name ("Room 404 | Floor 4") is still a debug label at the top of the screen. It could move into the bottom bar when the UI is designed.

## 2026-10-29 — Stairs: one way in

**Goal:** the stairs should only be enterable from one end, not from the sides.
**What happened:**
- **Choosing the entrance:** the landing (top) touches the back wall, and its left and right are the "sides". So the one open end is the bottom of the two flights. Up one flight, across the landing, down the other: a switchback staircase.
- **Edge walls:** new in `MapBuilder.edgeWall(col, row0, row1)` and `TileMap.collides()`. It's a 4 px invisible wall on the line between two columns. `staircase()` puts one along each outer side, from the landing to the bottom step. The rail between the flights was already solid, so it blocks the middle.
**Problems:** ordinary tile collision can't express "walkable, but not from this direction". A cell is either solid or not, and making the stair cells solid would stop the player walking on them at all. Blocking the *edges* between cells solves it without changing the tiles.
**Checks:** 11 tests on both stairwells. Both sides of the landing and the flights block (from outside and from the landing). Both flights can be climbed from the bottom and walked back down. The ruined east stairs are closed at the sides too. The full Floor 4 walk test still passes.
**Open issues:** the side walls are invisible. If players find that confusing, a visible balustrade tile along the sides would show why they can't step on.

## 2026-10-29 — Is the tile drawing optimized? (No, so now it is)

**Goal:** check whether building and drawing the tiles is efficient, then make it faster in a way that stays easy to understand.
**Measured first:**
- Startup: loading all tiles took 237 ms and building all 8 maps took 33 ms (both once, both fine).
- Every frame: 2.55 ms in a classroom and 3.14 ms in the scrolling hallway, out of a 16.7 ms budget. Fine for now, but wasteful: about 600–700 tiles were redrawn one by one every frame (up to ~1,300 while scrolling), even though the maps never change. Also, a new `Font` object was made every frame.
**What happened:**
- `TileMap.draw()` now draws the whole map **once** into an image (the cache, created the first time a room is shown) and copies that image every frame after.
- The cached image is a **compatible image** (in the screen's own pixel format, opaque), so Java can copy it without converting pixels.
- `clearCache()` was added for the day a map changes during play.
- The room-name font in `GamePanel` is now a constant.
**Decisions:**
- **Planned and dropped:** converting all 57 tile images to the screen format. With the cache, each tile is only drawn once per room, so it would add code without a noticeable gain. Simpler code wins.
- **Cost:** about 1.8 MB of memory per room visited (~15 MB for all 8).
**Results:** 2.55 → **0.41 ms** per frame in a classroom, 3.14 → **0.46 ms** in the hallway (about 6–7× faster), and all 8 rooms pixel-identical to before. All earlier tests still pass. Explained step by step in `hallway-guide.md`, Step 13.

## 2026-10-29 — First playable build: a walking-game JAR

**Goal:** package the game as it is (walk around Floor 4) into a JAR that runs on its own.
**What happened:**
- New script `build-jar.bat` (double-click it). It compiles `src` for **Java 21**, copies `res` in next to the compiled classes, and packs everything into `dist\Nightmareon404.jar` with `Nightmareon404.Main` as the entry point.
- The JAR is about 70 KB.
**Decisions:**
- **Java 21, not 25:** the PC has Java 25, but the Eclipse project targets 21. Building with `--release 21` means the JAR runs on Java 21 *or newer*, so it works for more people.
- **Resources inside the JAR:** the game loads images with `getResourceAsStream("/tiles/...")`, which reads from the classpath. Putting the contents of `res` at the root of the JAR keeps those same paths working, with no code changes. This is the payoff from loading resources this way since the start.
**Checks:** ran the game's own code with **only the JAR** on the classpath (no `res`, no `bin`): every tile, the player sprites and all 8 rooms loaded (`WalkStripDebug` passed, `MapPreviewDebug` rendered all 8 rooms). The manifest names the right main class; the class files are Java 21 (version 65).
**Open issues:**
- Anyone running it needs Java 21 or newer installed. Bundling Java itself (with `jpackage`) would make a real installer later.
- The old unused images in `res/tiles/` are also packed (only a few KB).

## 2026-11-01 — Floor 3, working stairs and the library

**Goal:** a new floor below Floor 4, reached by the west (left wing) stairs. On it, a library that takes up three rooms' width, connected inside but shown screen by screen, with a single way in: a big double door from the hallway. Use a new tile sheet, and make it fit the existing floor.
**What happened:**
- **The sheet (8 × 5 tiles):** library furniture, a bookshelf, a computer, a card catalogue, a hanging lamp, and horror decals (blood, cobwebs, cracks, a handprint, glowing eyes, scratches, "SHHHHH" in blood across three tiles). 31 tiles were cut out into `res/tiles/Library/`.
- **Drawn new:** a big double door (4 × 2 tiles, stone frame like the wall strips, bloody claw marks), a complete QUIET sign, and a LIBRARY plaque, using a hand-typed 5 × 7 pixel font.
- **Floor 3:** same 5-screen hallway layout as Floor 4 (so the stairwells stack), with the library's front wall: pillars only at its ends, and the big door and plaque on the middle screen.
- **The library:** 3 screens written as **character maps** (one character per tile, with a legend) instead of number grids. Its screens are their own small linked list (`addLeftOf` / `addRightOf`), and only the middle one has a door link. A new `Room.fixedScreen` flag stops the camera scrolling there.
- **Working stairs:** `Staircase` stores two zones on the landing and two arrival points. Left flight = down, right flight = up; you arrive at the foot of the flight that leads back. `Floor.connectStairs(floor4, floor3)` links the floors. Flights to floors that don't exist yet are blocked with rubble.
**Problems:**
- **The QUIET signs on the sheet were cut off** by overlapping tiles (one missing its top half, one its bottom). A new complete sign was drawn instead.
- **The palettes:** the sheet's walls and floor turned out to be the same drawings as the Classroom2 tiles, recoloured warm brown. Rather than recolouring, the library keeps its warm interior (the furniture has that floor drawn in) inside the building's grey stone frame, and the hallway stays cool. The two only meet through the door, which cuts to a new screen.
- **Bug: you couldn't leave a library screen.** Keeping the player fully on screen after arriving ran every frame, so the player could never reach the edge. Fixed by doing it only on the frame you arrive. The new tests found it.
**Decisions:**
- **Character maps for the library:** with IDs up to 99, number grids became unreadable. Characters let you see the room in the code, and the loader rejects wrong row lengths or unknown characters with a clear message.
- **Refactored the hallway** into a shared `corridorScreen()`, and checked that every Floor 4 screen stayed pixel-identical (only the intended rubble changed).
- `Floor.addClassroom` was renamed `addRoomBehind`, because it's now used for the library too.
**Checks:** a new simulated play-through of the stairs (both ways, blocked flights), the hallway, the big door, all library screen changes, walls and every link. All passed, along with every earlier test. The guide is `docs/floor3-library-guide.md`.
**Open issues:** the glowing eyes and the locked staff door are just decoration for now. Floor 2 would unblock Floor 3's down flight.

## 2026-11-01 — Floor 2: the labs

**Goal:** a laboratory-themed Floor 2 built from a new lab tile sheet, with only 3 rooms, fitting the building's theme and look.
**What happened:**
- **Reading the sheet:** like the library sheet, the floor and brick are the Classroom2 drawings recoloured, this time cool teal and grey-green, close to the building's own palette. Every horror decal was pixel-identical to the library's, so those tiles are reused.
- **Tiles (`res/tiles/Lab/`, 51):** 33 cut out. *(Corrected on 2026-11-02: this entry first said 4 of them were "recoloured from the library's warm background"; a bug in my comparison code caused that. They already had the lab's background, and the recolour step changed nothing. See the Floor 1 entry.)* 1 hazard sign cut out to a transparent decal for the hallway. 17 drawn: a steel lab door, a sealed one (caution tape), a smashed pod, CHEMISTRY/BIOLOGY/CONTAINMENT plaques, and a crooked LABORATORY sign (drawn straight, then sheared). The sheet's own LABORATORY signs were cut off, like the QUIET signs before.
- **The labs:** Chemistry (benches, stools, reagent shelves, periodic table, one door sealed), Biology (specimen jars, skeleton, dissection tables), Containment (rows of pods). Each is one screen shaped like a classroom.
- **Storytelling:** in Containment one pod is smashed from the inside; glass, slime and bloody footprints lead out of the door, and the trail continues along the hallway towards the collapsed east stairs.
- **Floor 3's stairs now go both ways**; `connectStairs(floor3, floor2)`.
**Refactors:**
- `Library`'s character-map reader moved into `MapBuilder.paint(map, legend, underlay)`, so the labs share it. The legend is now a `Map`, and the underlay an interface (`Lab::underlay`). The library is pixel-identical after the move.
- `TileSet.doorSize(id)`: the one place that knows every kind of door. Adding the lab door was one word.
- The hallway copies doors from any room's finished map (`TileMap.tileAt`) instead of a classroom's number grid.
**Problems:**
- **Bug:** every lab's right-hand door was one column too far left (17–18 instead of 18–19), so the hallway got half a door. On the Containment hallway that meant no working door, and walking out of the lab crashed the game. Fixed the maps.
- **Safety net:** `Floor.addRoomBehind` now refuses to link two rooms by a door unless both maps really have one, so this kind of mistake stops the game at start-up with a clear message.
**Checks:** a 38-check Floor 2 play-through (stairs, hallway, all 6 door positions from both sides, solid furniture, walkable trail, links) passes, plus the safety check and every earlier test. Floors 4 and 3 are pixel-identical apart from the intended rubble removal. The guide is `docs/floor2-lab-guide.md`.
**Open issues:** hazards are decoration only (no damage yet); the sealed doors have no way to open; Floor 1 doesn't exist.

## 2026-11-02 — Floor 1: the ground floor, and a correction

**Goal:** the ground floor, built the same way as the others (3 rooms, from a new sheet), with grass outside, walls still along the bottom, two pillars at each end supporting the building beside two exits, one of them blocked. The quadrangle comes next, so prepare for it.
**What happened:**
- **The sheet:** the same template in a neutral stone-grey palette. New pieces: a cracked support pillar, a reception counter, a cream cabinet, a bench and a fire-alarm bell.
- **Tiles (`res/tiles/Ground/`, 31):** 13 cut; the pillar made 2 tiles tall (cap and base kept, shaft repeated) with a transparent background; night grass (3 tiles, drawn); open and boarded-up exits; FACULTY/PRINCIPAL/RECORDS plaques in wood and brass.
- **Rooms:** Faculty Room (desks in threes), Principal's Office (waiting area, reception counter with one gap, the principal's desk, a locked door), Records Room (rows of filing cabinets). They mix the ground sheet's furniture with the building's standard chairs and desk.
- **Outdoors:** beyond the corridor's low wall there's grass instead of the floor below. The stairwells keep their walls, with an exit in each bottom wall between two pillars. The west exit is boarded up; the east exit is open.
- **Story:** footprints and slime lead from the collapsed east stairs to the open exit. Whatever escaped from Containment went outside.
- **Ready for the quadrangle:** the open exit is a door (`TileSet.doorSize` knows `EXIT_L`); `World.groundExit` remembers its screen. Attaching the quadrangle is one `addRoomBehind` call.
**Decisions:**
- **Which exit is open:** the request said both "the left one is blocked" and "the usable one is on the left". I chose west blocked and east open: it reverses the upper floors ("this time"), makes the player cross the whole ground floor, and matches where the creature's trail goes. Swapping is two words in `World.java`.
- **Shared code, third time:** the one-screen room builder moved from `Lab` into `SingleRoom`, now used by the labs and the offices. The stairwell builders now return an unfinished `MapBuilder`, so the ground-floor versions can add grass and exits before building.
**Problems:**
- **A bug in my checking code, which changed the Floor 2 story.** Pillow's `getbbox()` on images with transparency only looks at the alpha channel, so a tile comparison called two clearly different floor tiles "identical". Rechecking byte by byte: the six see-through decals really are identical across all sheets, but the lamp, table, boxes and bloody door are not. So the Floor 2 entry's "4 recoloured from the library's background" was wrong: those lab tiles already had the lab's background, and the recolour step changed nothing (the files are byte-identical to the lab sheet). **The game was never affected; only the explanation was wrong.** The Floor 2 guide and a `TileSet` comment were corrected.
- **Two test mistakes (not game bugs):** a Floor 2 test still expected Floor 2 to be the bottom floor, and a Floor 1 test placed the player on a bench.
**Checks:** a 34-check Floor 1 play-through, including attaching a stand-in outdoor screen to the exit and walking out and back. All earlier tests pass, and all 24 screens of Floors 4–2 are pixel-identical apart from the intended rubble removal. The guide is `docs/floor1-ground-guide.md`.

## 2026-11-02 — The view over the railing shows the real floor below

**Goal:** make the darkened strip below each hallway's railing (the "hollow view", a teaser of the floor below) accurate. It was a generic picture: classroom doors, pillars between rooms and the same windows on every floor.
**What happened:**
- **The pattern:** every floor's hallway has the same 5 screens in the same order, and the strip (rows 13–17) lines up with the floor below's wall and first corridor row (rows 3–7). So the real picture can be copied, 10 rows lower.
- **`TileMap.View`** (a Java `record`): a rectangle of one map that shows rows of another. Views are **scenery**: always solid and never doors, because the rows copied from below include working doors that must not become a way through.
- **`TileMap.showFloorBelow(below)`** copies every layer (floor, walls, objects) into the views, then clears the cached picture.
- **`World.showFloorsBelow()`** runs after every floor exists. It walks the floor list from the top and, for each floor, walks its hallway list **side by side** with the hallway list of the floor below.
**Results:** Floor 4 now shows the library's big door and LIBRARY plaque (and no pillars in the middle), Floor 3 shows the lab doors, plaques, hazard signs and the start of the creature's trail, and Floor 2 shows the office doors, plaques and fire alarm. The ground floor still shows grass.
**Checks:** a new test compares every view cell with the screen below, tile for tile in every layer (15 screens, 1,215 cells), and checks views are solid with no doors in them. Only the strips changed; everything else is pixel-identical; all earlier tests pass. Explained in `docs/railing-view-guide.md`.

## 2026-11-03 — The quadrangle: the last stand's arena

**Goal:** the courtyard outside the ground floor's exit: the area of 2 × 2 rooms, a camera centred on the player, built from a new sheet (or new tiles that fit), with **3 strategic locations** for a rapid-fire last stand.
**What happened:**
- **Maps of any size:** until now every map was one screen and `ROWS`/`COLS` were used everywhere. `MapBuilder(cols, rows)` and per-map `cols`/`rows` in `TileMap` lifted that. Every existing screen is pixel-identical afterwards.
- **A 2D camera:** `cameraY()` joins `cameraX()`; both centre on the player and clamp to the map's edges. One-screen maps never scroll vertically (they're exactly as tall as the view above the UI bar), so nothing else changed.
- **The map (50 × 36):** two character maps, `GROUND` (grass, paving, asphalt, the building's face) and `THINGS`, laid out by a small script so every row is exactly 50 characters. There's a central plaza with a flagpole, benches and lampposts, a car park, a basketball court, tree-lined paths, a fence all round with three locked gates, and the creature's trail from the doorway to the south gate.
- **Tiles (46):** cut from the sheet; the padlock painted out of the fence by copying the bars 8 px over (they repeat every 8 px); the fence turned 90° for the sides. Drawn: a wrecked school bus (7 × 3, with a walkable roof and a ladder), book barricades, hoops, a flagpole, lampposts, parking lines.
- **The three strongholds:** **the Wrecked Bus** (high ground; the only way onto the roof is the ladder, using invisible walls, including a new horizontal `edgeWallH`); **the Book Barricade** (a U of library books and desks facing the south gate, with two one-tile gaps); **the Cage** (the fenced court: one gate, and the fence stops attackers but not bullets).
- **Prepared for the fighting:** `TileSet.isShootThrough(id)` (fences, gates, benches and tables are solid but don't stop bullets); `Quadrangle.STRONGHOLDS` (name, area, why it helps) and `Quadrangle.SPAWN_GATES`.
**Decisions:**
- **One big map, not four linked screens:** the request was a single area with a centred camera, and the engine's existing left/right links can't express up/down neighbours. Generalising the map size was simpler and helps any future big area.
- **The ground floor now uses the sheet's grass:** walking out of the building should land you on the same ground. Only the grass on Floor 1 changed.
**Problems:** a test showed a lamppost standing directly in front of one of the barricade's gaps, which would have blocked shots through it, so it was moved. Two Floor 1 checks written when the exit led nowhere were updated.
**Checks:** a 39-check quadrangle play-through (entering and leaving, the camera centring and clamping, every way onto the bus roof, the barricade's gaps, the cage's gate, the perimeter, the spawn gates, the data). All earlier tests pass. The guide is `docs/quadrangle-guide.md`. (This entry first said 50 checks by mistake; corrected on 2026-11-03.)
**Open issues:** the last-stand gameplay itself: shooting, enemies, waves from `SPAWN_GATES`, and using `STRONGHOLDS`.

---

## 2026-11-03 — Cleanup: the standard Java project layout

**Goal:** delete the files and pictures nothing uses, and organise the project the way Java projects usually are.
**What happened:**
- **Deleted 16 unused files:**
  - the 12 old tile images from before the classroom set (`res/tiles/*.png` and `res/tiles/Classroom/`)
  - 4 doc screenshots that no guide showed
- **The Maven folder layout** (the standard one, even for projects that don't use Maven):
  - the game's code in `src/main/java`
  - its images in `src/main/resources`
  - the checks and debug tools in `src/test/java`
  - Eclipse's `.classpath` and `build-jar.bat` follow the new folders.
- **Packages:**
  - lowercase, under one root, `nightmare404`: `main`, `entity`, `ui`, `tile`, `map`, `world`
  - the old `tile` package is split into `tile` (the engine: `TileSet`, `TileMap`, `MapBuilder`, `Staircase`) and `map` (the map designs)
  - two `GamePanel` fields (`flor` and `tiles`) became `public`, since classes in other packages now read them
- **Resource folders are lowercase** too: `Classroom2` → `classroom`, `Stairs` → `stairs`, and so on.
- **The checks are saved in the project.** The play-through checks only existed in a temporary folder.
  - Nine are now in `src/test/java/nightmare404/checks`, and `run-checks.bat` runs them all.
  - `CameraCheck` and `DoorSafetyCheck` were made pass/fail.
  - `WorldWalkCheck` lost its first part, which compared against a file from the very first version that no longer exists.
  - `EndWallCheck` was dropped: `WorldWalkCheck` already tests both end walls.
  - `PerfCheck` only prints timings, so it became the debug tool `PerfDebug`.
- **The art scripts are saved** in `tools/art/`, with a README: the 5 tile scripts and the quadrangle layout script. Rerunning them reproduces all 177 tiles they made, pixel for pixel.
- **Git:** a `.gitignore` was added, and git no longer tracks the build output (`bin/`, `build/`, `dist/`).
- **Docs:**
  - the images are grouped into one folder per guide
  - every link in the guides points at the new paths
  - new: `README.md` and `docs/project-structure-guide.md`

| Before | After |
|---|---|
| `src/Nightmareon404/Main.java`, `GamePanel.java` | `src/main/java/nightmare404/main/` |
| `src/Nightmareon404/Player.java` | `src/main/java/nightmare404/entity/` |
| `src/Nightmareon404/BottomUI.java` | `src/main/java/nightmare404/ui/` |
| `src/Nightmareon404/MapPreviewDebug.java`, `WalkStripDebug.java` | `src/test/java/nightmare404/debug/` |
| `src/tile/` `TileSet`, `TileMap`, `MapBuilder`, `Staircase` | `src/main/java/nightmare404/tile/` |
| `src/tile/` `Classroom`, `Hallway`, `Stairs`, `Library`, `Lab`, `Office`, `Ground`, `Quadrangle`, `SingleRoom` | `src/main/java/nightmare404/map/` |
| `src/world/` | `src/main/java/nightmare404/world/` |
| `res/Characters/Player/` | `src/main/resources/characters/player/` |
| `res/tiles/Classroom2/`, `Stairs/`, `Library/`, `Lab/`, `Ground/`, `Quad/` | `src/main/resources/tiles/classroom/`, `stairs/`, `library/`, `lab/`, `ground/`, `quad/` |
| `docs/images/*.png` | `docs/images/<guide>/*.png` |
| `dist/Nightmareon404.jar` | `dist/NightmareInRoom404.jar` |
| module `GameProd` | module `nightmareinroom` |

**Decisions:**
- **Maven's folders, without Maven:** this is the layout most Java projects use. Keeping the Eclipse project and the `.bat` scripts means there's nothing new to install, and building is still a double-click.
- **The root package `nightmare404`,** instead of the reverse-domain style (`io.github.<name>.nightmare404`), which would make every import long.
- **The module is called `nightmareinroom`, not `nightmare404`,** because Java warns about module names that end in digits. The packages keep `nightmare404`.
- **Build output isn't committed.** Anyone can rebuild it from the source. The JAR should be shared through a GitHub Release.
- **Past devlog entries keep the old paths,** because they describe what was true at the time. The guides were updated, because people use them as references.
**Problems:**
- VS Code kept showing old errors in `GamePanel.java` (it expected the package `main.java.nightmare404.main`) until its Java workspace refreshed. It still remembered `src` as the source folder.
- A correction: `QuadCheck` has 39 checks, not 50 as the quadrangle entry first said.
**Checks:**
- `run-checks.bat`: 9 checks with 198 tests, all passing. A deliberately failing check was counted and made the script fail.
- All 33 maps and the walk strip, rendered with only the new JAR on the classpath, are pixel-identical to before the move.
- The JAR opens the game window with no errors. It holds 213 tile images, the 12 sprites, and no test code.
- Every link in the docs resolves.
**Open issues:** commit the cleanup (see the open issues below).

---

## 2026-11-03 — A build groupmates can just double-click

**Goal:** share the game with groupmates without making them install or set up anything.
**What happened:** the new `build-exe.bat` builds the JAR, then uses `jpackage` (part of the JDK) to wrap it with a cut-down Java runtime and a `NightmareInRoom404.exe` launcher. It zips the result into `dist/NightmareInRoom404-windows.zip`: 25 MB zipped, 76 MB unzipped. To play: extract it, then double-click the `.exe`. The README explains how to share it.
**Decisions:**
- **A ready-to-run folder (`--type app-image`), not an installer:** jpackage's `exe`/`msi` installers need the WiX Toolset, and a folder in a zip is easier to hand out.
- **Only the parts of Java the game uses** (`--add-modules java.desktop`), which keeps the download small.
- **Shared by link** (Google Drive or a GitHub Release) instead of committed, like the JAR.
**Problems:**
- In a quick test, the launched `.exe` seemed to show no window. The launcher actually starts a second process that owns the window, and the test was watching the first one. A debug copy built with `--win-console` showed the game was fine.
- `build-exe.bat` calls `build-jar.bat` by its full path (`%~dp0`). Some terminals don't search the current folder for programs.
**Checks:** the zip was extracted into an empty folder, with Java removed from `PATH` and no `JAVA_HOME`. `NightmareInRoom404.exe` opened the "Nightmare in Room 404" window and kept running.
**Open issues:**
- It's Windows-only. Mac users still need the JAR and Java 21.
- The `.exe` isn't digitally signed, so Windows SmartScreen asks "More info → Run anyway" the first time.
- It has no custom icon yet: jpackage's `--icon` takes an `.ico` file.

---

## 2026-11-10 — A shorter walk: faster steps, a sprint key, narrower hallways

**Goal:** a groupmate found the walking area too big.
**What changed:**
- **Speed:** walking went from 3 to 4 px per frame, and holding **Shift** sprints at 6 px (`Player.WALK_SPEED` / `SPRINT_SPEED`). The walk animation speeds up to match, so the feet don't slide. Swing key strokes include the modifiers held at the time ("pressed W" doesn't fire while Shift is down), so WASD is bound both with and without Shift.
- **Pillars:** each hallway screen used to draw its own pillars at columns 2 and 22, so every seam had two pillars 4 tiles apart. Now there's one pillar per seam, split in half across it (`Hallway.seamPillars`), and none next to the stairwells, which have their own wall.
- **Narrower hallway screens:** the three room-front screens on each floor are 17 columns instead of 25, so a floor is 101 tiles long instead of 125 (about 19% shorter). The rooms behind keep their size. Because the doors are no longer in the same columns on both sides, going through a door now matches doors **by order** (left door to left door) instead of by nearest column, and `Floor.addRoomBehind` checks both sides have the same number of working doors. The camera now draws neighbours on both sides, since a 544 px screen is narrower than the 800 px view.
- **Checks:** `StairsEntryCheck` held Up for a fixed 200 ticks, which at a different speed walks down a floor and straight back up; it now stops when the floor changes. The other checks use the new door columns (`Hallway.HALL_DOOR_COLS` / `ROOM_DOOR_COLS`) and measure positions by screen widths instead of `800`.

---

## 2026-11-12 — New player sprites

**What changed:** the main character has new art: a grey jacket over a white shirt, black trousers and messy black hair. Still 32 × 64, the same 12 frames, so they're straight replacements for the files in `src/main/resources/characters/player/`.
- The new `down_idle` has the same head as the walk frames, so Down uses the normal walk cycle again (`walk1 → idle → walk2 → idle`) instead of holding each stride for two steps.
- The walk frames bob the body 1 px lower than the idle frame. `WalkStripDebug` compared heads pixel for pixel and reported that as a change, so it now allows up to 2 px of up-and-down bob.

---

## 2026-11-12 — Narrower stairwells, and the broken stairs alternate

**What changed:**
- **Stairwells the same width as the hallway:** the West and East Stairs screens were still 25 columns, so the two ends of each floor looked stretched next to the 17-column room fronts. They're now 17 columns too, so a floor is 85 tiles long (it was 125 before the hallways were shortened). Both ends come from one builder, `Stairs.build(..., Side, Flight down, Flight up)`; the east stairwell is the west one mirrored.
- **The broken stairs alternate:** before, the west stairs worked on every floor and the east ones were always destroyed, so you could go straight down without crossing a floor. Now the way down switches ends on each floor: Floor 4 west, Floor 3 east, Floor 2 west, then Floor 1 east to the exit. A flight joins two floors, so each middle stairwell has one working flight and one that has caved in (holes and broken steps). The east stairwells on Floors 4 and 1 work in neither direction, so they're the full ruin with rubble everywhere.
- **Code:** each flight is `OPEN`, `BLOCKED` (no floor that way) or `COLLAPSED`. A flight that doesn't work has no zone in its `Staircase` (null), so it can't take you anywhere. `Floor.stairs` is replaced by `Floor.upStairs()` / `downStairs()`, which find the right stairwell along the hallway list, and `Floor.connectStairs` refuses at start-up to link two floors whose flights aren't at the same end of the building. The LABORATORY sign moved to Floor 2's east stairs, where you now arrive.
- **Checks:** the stair checks now test the alternation (collapsed flights block, working ones lead to the right stairwell) and read the arrival spots from each `Staircase` instead of hard-coding pixels. A scripted play-through using only key presses gets from Room 404 to the quadrangle in about 43 s of walking.

---

## 2026-11-12 — A staircase with guard rails and depth

**Goal:** the stairs were a flat block (a light landing, two striped flights and a thin rail), with nothing showing that one flight goes down and the other goes up.
**What changed:**
- **One detailed picture:** the staircase is now drawn as a single 7 × 7-tile picture by `tools/art/make_stair_tiles.py` and cut into tiles in reading order (`TileSet.STAIRCASE_FIRST`, like the bus): a balustrade, the down flight, a divider, the up flight, a balustrade.
- **Guard rails:** each balustrade is a stone wall with an iron handrail on top: a thin baluster at every step, a thicker post at every block, and a heavy newel post at the bottom end, with the wall's front face showing below it. They're solid, so they also replace the invisible side walls the stairs used before. The staircase grew from 5 to 7 columns, but the flights are in the same columns as before, so walking on them hasn't changed.
- **Depth:** the down flight is a pit: its inner walls widen and everything in it darkens as it goes down, and the back wall carries on below floor level to a dark lower landing. The up flight shows the risers facing you and its steps get lighter as they climb to a raised, lit landing. The balustrades cast shadows onto the flights.
- **Collapsed flights:** the cracks (`STAIR_STEP_BROKEN`) and holes (`STAIR_HOLE`) are now see-through overlays on the objects layer, so they sit on top of the new steps instead of replacing them. The old landing, step and rail tiles aren't used any more; the script still makes them, pixel for pixel the same.

---

## 2026-11-12 — The staircase as a box, and a main entrance in the middle

**What changed:**
- **The staircase is a complete box:** the stairwells now rise two rows higher than the hallway (their back wall starts at row 1), which leaves floor between the back wall and the staircase. A back balustrade closes the staircase at the top. It runs left to right, so its railing shows its posts from the side, and corner posts join it to the side balustrades. A stone threshold along the bottom finishes the frame without blocking the way onto the flights. The staircase picture is now 7 × 8 tiles. You can walk round behind it, but not onto it from there.
- **A main entrance in the middle:** the way out of the building used to be the exit at the east end. Now both side exits are boarded up, and the main entrance is in the middle of the ground floor: a doorway 4 tiles wide (twice a side exit) in the corridor's low front wall, in front of the Principal's Office, with pillars either side and a stone path across the grass. In the quadrangle it comes out in the middle of the building's face, with a paved path down to the plaza; the old side doorway there is boarded up too. The book barricade now stands just in front of the main entrance. The art comes from a new script, `tools/art/make_entrance_tiles.py`.
- **Doors are linked one by one:** that middle hallway screen now has two kinds of doors: the office's (in its back wall) and the main entrance (in its front wall). So each screen now knows, for each of its doors, which room it leads to and which door you come out of (`Room.doorLeadsTo` / `doorArrivesAt`). `Floor.addRoomBehind` links the doors in a hallway's back wall; the new `Floor.addOutside` links the ones in its front wall. `Room.door` is still the room behind a hallway screen.
- **Checks:** `Floor1Check` and `QuadCheck` test the boarded-up side exits and the way in and out through the main entrance; `StairsEntryCheck` tests the floor behind the staircase. The key-only play-through now takes about 37 s from Room 404 to the quadrangle.

---

## 2026-11-12 — No more locked bloody doors; side gates at both ends

**What changed:**
- **The locked bloody doors are gone:** the four decorative doors that led nowhere (in the Chemistry Lab, the Library entrance, the Principal's Office and on the quadrangle's face) are now plain wall. Their tiles and legend letters still exist, so one can be put back by writing an `X` in a map.
- **Side gates at both ends:** on the quadrangle's face, the boarded-up side doorway moved from beside the main entrance (columns 36-37) out to the east end (43-44), and a matching one was added at the west end (5-6), so the face is symmetrical: a boarded side exit at each end, the main entrance in the middle, just like inside. Each has a paved path to the nearest gate path, framed by lampposts; the creature's trail now starts at the east one. Made with `tools/art/make_quad_maps.py`, so the arrays still match the script.

---

## 2026-11-12 — New hand-drawn props

**What changed:** seven new drawings, kept in `docs/images/props` and cut into tiles by `tools/art/make_prop_tiles.py` (into `tiles/props`):
- **Windows:** the plain window and the one with red curtains are now the windows of every room in the building: the classrooms, labs, library, offices, hallways (and the floor below seen over the railing), stairwells and the quadrangle's face, so they all match. They're drawn a little wider than a tile, so to keep each one whole in a single tile the script takes out a few columns where nothing changes (plain glass, plain curtain). (A first try made them 2 tiles wide, but the classrooms place their windows by tile number, so they showed half a window.) The area windows (`LAB_WINDOW`, `LIB_WINDOW`, `G_WINDOW`, `Q_WINDOW`) are no longer used.
- **Trees:** the small round trees (36 of them, which looked like bushes) are now 13 big 2 x 2 trees, round the edges and on the lawns. Their leafy top can be walked past behind; the trunk blocks.
- **New things in the quadrangle:** 8 bushes either side of each doorway and of the path south (they block walking but not shots), 4 mossy rocks as cover on the lawns, and 4 overgrown trash cans by the benches, the car park and the court.
- **The bus:** the new bus replaces the wrecked one. It's drawn the size of a bush, so it's scaled up 3 times to be bus-sized (its pixels are bigger than everything else's; a full-size redraw, 160 x 96, would look crisper). It's 5 x 3 tiles: the roof is the first 4 columns, the ladder (column 2) is still the only way up, and the lower front (column 4) is solid.
- **Layout:** big things in the quadrangle's THINGS map are written as their top-left letter with `+` on the rest of their tiles (`Quadrangle.PROPS` fills them in); `make_quad_maps.py` checks each one is on grass and overlaps nothing. The facade's windows and lamps are now placed symmetrically around the main entrance. The old tree and bus tiles are no longer used (their IDs are kept so nothing after them moves).

---

## 2026-11-14 — Updated player sprite sheet

**What changed:** all 12 player frames now come from the new sprite sheet (rows: down, right, left, up; in each row the middle frame is the standing pose and the outer two are the steps). The front and back walks are new: the arms swing and the body sways a pixel or two sideways with each step. The side views are the same as the previous sheet's.
- `WalkStripDebug` now allows that sideways sway as well as the up-and-down bob, so it only reports a head that's actually drawn differently. It does report one: in `down_walk2` and `up_walk2` the hair strands are drawn differently from the other frames (they look mirrored), so the hair detail changes slightly every other step. Left as drawn for now.

---

## 2026-11-15 — Monsters and word battles

**What changed:** the battle screens from the `Battle_Screens` folder are in the game. Touching a monster opens its word battle in the game's window; winning removes it for good.
- **The battle code** (`nightmare404.battle`): the 12 battle screens were the same engine 12 times, with different monsters and backgrounds. So the engine is in one class, `BattleScreen` (the original code, with its inner `GamePanel` renamed `BattlePanel` so it isn't confused with the game's), the monsters are in four files by area (`FourthFloorEnemies`, `LibraryEnemies`, `LaboratoryEnemies`, `LobbyEnemies`) and the six backgrounds are `Backdrop` classes holding the original `drawRoom` code. The changes to the original code: files load from `src/main/resources/battle` (so they're found inside the JAR), each `EnemyDef` names its background, the room signs name the game's rooms, the hero is the game's own player sprite, and `fight(...)` opens one battle in an existing window. `BattleScreen.main` still runs a fight on its own.
- **Where the monsters are** (`nightmare404.world.Encounters`): Room 404 is safe; every other room has 2 or 3 monsters (23 in all), and each floor has a boss: the Brute at Floor 4's West Stairs, the Whisperer in Library (East), Test Subject X in the Containment Lab and the Principal in his office. Each floor's way down (on Floor 1, the main entrance) stays sealed until its boss is beaten.
- **How they move** (`nightmare404.entity.Monster`): each walks a straight patrol along an aisle; within 3 tiles it chases you (slower than you walk), gives up 6 tiles away and walks back the way it came. Bosses stand guard. They have no walking frames, so they bob.
- **Winning and losing:** health, first aid kits and locker items carry from battle to battle (you start with 3 kits and one of each item). Giving up after losing wakes you where you came onto the floor, with full health; that room's monsters go back to their posts.
- **Checks:** `EncounterCheck` tests the placements, patrols, chasing, touching, the sealed exits, winning and losing, and that every battle's sprites, words and screen load. The other checks start with `gp.peaceful()` (every monster beaten), since they only test walking. `BattleScreensDebug` saves a picture of every battle screen; `MapPreviewDebug` now draws the monsters too.

## 2026-11-15 — The quadrangle from Floor 1, bosses that guard, and keys

**Goal:** four things: show the quadrangle below Floor 1's railing, put the Brute where nobody can get past, make giving up undo only what happened on the floor, and give the bosses a reward that opens the next floor.
**What happened:**
- **The quadrangle from Floor 1** (`TileMap.showOutside`, `World.showOutside`, `Hallway.corridorScreen`): the upper floors already show the floor below over the railing. Floor 1's hallway now shows the strip of the quadrangle in front of the building (its walkway, bushes, trees and lamps), shifted so the entrance path lines up under the main entrance. `ViewCheck` compares those cells with the quadrangle map.
- **The Brute on the stairs** (`Encounters`, `Monster.nudge`, `Monster.reach`): it stands in the middle of Floor 4's way down, between the two columns of the flight, and a boss's reach is 2 tiles wide, so climbing at either edge still runs into it. The other bosses stay in their lairs (the Whisperer at the far end of the library, Test Subject X among the pods, the Principal behind his counter); the keys below make each of them a fight you can't skip.
- **Loot and keys** (`Loot`, `Floor.exitKey`/`lockedNote`/`locked`): a beaten boss leaves a glinting key where it stood; standing on it picks it up with some supplies. The Brute drops the janitor's West Stairwell Key (+1 kit, +1 Red Pen); the Whisperer, the East Stairwell Key in a hollowed-out book (+1 kit, +1 Textbook, +1 Hall Pass); Test Subject X, a Security Keycard that overrides the lab lockdown on the west stairwell (+2 kits, +1 Red Pen, +1 Hall Pass); the Principal, the school's Master Key to the front doors (+2 kits, one of each item). Without the key, the way down (or out) shows a note saying what's missing. The bottom bar now shows every item and, in gold, the floor's key once you have it. Notices can run onto two lines.
- **Giving up** (`Player.setCheckpoint`/`respawn`): arriving on a floor takes a snapshot: health, kits, items, keys, and which monsters on the floor were already beaten. Giving up restores exactly that, and the monsters beaten on this floor since come back (a boss with its key). Other floors aren't touched.
**Decisions:** giving up restores kits, items and keys too, not only health; otherwise you could use up kits, give up and keep the boss's loot, or lose a key you'd need. Loot is picked up after the 1-second pause that follows a battle, so the key is seen glinting first.
**Checks:** `EncounterCheck` now climbs the stairs at the middle and both edges of the flight into the Brute, picks up its key, goes down, gives up on Floor 3 with 80 HP (and gets 80 back, not 100), and tries every locked way out with and without its key.

## 2026-11-15 — Side exits in the middle of the stairwells, not outside

**What changed:** the boarded-up side exits (with their two pillars) now sit in the middle of each Floor 1 stairwell's bottom wall, right below the staircase (`Ground.boardedExit`, `Stairs.exitMiddle`: column 7 west, 9 east). A stairwell is 11 tiles wide, an odd number, so a 2-tile doorway could never be exactly centred: the boarded doorway is now 3 tiles wide, with a new middle tile (`EXIT_BLOCKED_M`, ID 313, drawn by `tools/art/make_ground_tiles.py` with the same planks). The east stairwell's footprint trail now leads to it, and the rubble that would have sat in front of it moved aside.
The quadrangle's building face lost its two side exits and their pillars, so they're gone from the view over Floor 1's railing too. The paths that led from them stay, as garden paths off the walkway, and the gaps in the wall got a window each (columns 6 and 43, keeping the windows symmetric). `Floor1Check` and `QuadCheck` check the new layout.

## 2026-11-16 — Hallway monsters, clutter, flickering lights, dimmer rooms

**What changed:**
- **Monsters in the hallways** (`Encounters.hallway`): 8 hallway screens have one monster walking up and down the middle of the corridor (rows 9-10), 2 a floor: a Crawler and the Hall Monitor on Floor 4, an Undead and a Bookworm by the library, a Flask Slime and Specimen 7 by the labs, a Shadow Stalker and the Substitute by the offices. The hallway outside Room 404, the library's entrance and the main entrance stay safe. Their battles' signs say "4F HALLWAY" and so on. Because the hallway screens are narrower than the view, the monsters on the screens beside you are in sight, so they keep walking their rounds (`Monster.update(null)`); only the ones on your screen can notice you, and the ones you leave behind stop chasing.
- **Clutter** (`Hallway.scatter`): every room-front screen has 3 things on the floor you can walk over and 2 that block, in its floor's style: broken chairs and desks by the classrooms, books by the library, glass, slime and rubble by the labs, chairs and rubble by the offices. The blocking ones stay against the walls (rows 7 and 11), never in front of a door or the main entrance, so the middle of the corridor is always clear. Places are random but seeded, so they're the same every game.
- **Light** (`ui.Lighting`, drawn by `GamePanel` over the world and under the text and bottom bar): the hallways and stairwells are slightly dark, and about every 5 seconds their lights stutter off and on for a moment (about 3% of the time in all). The rooms behind the doors are dimmer, darkest at the edges of the view and a little lighter around the player. The quadrangle is unchanged. The numbers are at the top of `Lighting`.
**Checks:** `EncounterCheck` now expects one monster on 8 hallway screens (not outside Room 404 or at the two entrances) with "nF HALLWAY" signs. `Floor1Check`'s low-wall test moved to column 15, where clutter never goes.

## 2026-11-19 — The quadrangle's trees come alive, and a typing race

**Goal:** make the quadrangle's trees its enemies. A short while after the player comes outside they pop out of the ground and chase them, and they're beaten with a fast typing challenge instead of the word grid. Fewer trees if there were too many.
**What happened:**
- **Fewer trees:** 13 → 6, spread round the edges and lawns, none right by the main entrance (`Quadrangle.THINGS`, and `make_quad_maps.py` to match). `Quadrangle.trees()` lists them.
- **The trees** (`entity.TreeMonster`, a kind of `Monster`): asleep, a tree is just the map's own tree tiles. When the player comes outside (`Monster.playerArrived`) each one counts down: 1.5 s, plus a little more for each tile further away, so they wake one after another (the nearest after about 2.5 s). Popping out takes a second: the tree's tiles leave the map (`TileMap.setTile`, which redraws only that cell of the cached picture) and the monster shivers, opens red eyes, tears its roots up out of the ground in a spray of dirt and rises up on them, leaving torn earth. Then it hunts the player across the whole quadrangle at 3 px a frame (the player walks at 4), sliding along obstacles and stepping round them when stuck. Leaving and coming back puts every tree still standing back to sleep in its place. A beaten one leaves a stump; giving up brings back the ones beaten since Floor 1 began.
- **The Hollow Oak** (`battle.QuadrangleEnemies`, sprites by `tools/art/make_treant.py` from the tree tiles: eyes, a jagged mouth, branch arms, root legs; standing, attacking and hurt poses). Lore: the groundskeeper planted a tree for every student who never went home.
- **The typing race** (`battle.TypingBattle`): a word and a timer. Type it in time to hit the tree (2.5 per letter, ×1.5 if quick, +10% per word in a streak, up to +50%); run out of time and it hits you; a wrong key costs a quarter of a second and the streak. As the tree weakens, words get longer and the timer shorter. Keys 1-4 use a First Aid Kit, Old Textbook (halves the next hit), Red Pen (doubles the next word) or Hall Pass (skips a word). Losing offers Try Again (Enter) or Give Up (Esc), like the word battle. The rules (`Duel`) are separate from the drawing, so the checks play whole fights. Its background is the quadrangle at night (`QuadrangleBackdrop`). The words are in `battle/typing_words.txt`. `GamePanel.openBattle` sends the trees to it and everyone else to the word battle.
**Checks:** `EncounterCheck` sections 8-9: the 6 trees sleep, wake one after another, pop out (tiles off the map, torn ground), hunt and catch the player; winning, leaving and coming back, giving up; and the typing race's rules (damage, quick bonus, mistakes, time-outs, every item, winning, losing, Try Again). `BattleScreensDebug` saves the typing screen too.

## 2026-11-19 — A turn timer in the word battle

**What changed:** the player's turn in the word battle now has a time limit (`BattleScreen.TURN_TIMER`, `turnSeconds`). When it runs out, the word being spelled is dropped ("Too slow!") and the monster takes its turn; then the player gets a fresh clock. It goes by the monster's health: 45 seconds for 80 HP or less (the 4th floor's beginners), 5 seconds less for every 5 HP more, never under 15. So: Crawler, Desk Mimic, Hall Monitor, Flask Slime 45 s; Chalk Wraith, Undead Scholar, Bookworm, Anatomy Model, Lab Assistant 40 s; the Brute and the other 90 HP monsters 35 s; Substitute, Shadow Stalker 30 s; Whisperer, Test Subject X 25 s; the Principal 15 s. The clock only runs on the player's turn (not during attacks or with the menu open); Shuffle and items are free and don't stop it. It's drawn as a burning fuse with a clock on the floor between the fighters, just above the letters: green, amber, then red and flashing for the last 5 seconds.
**Decisions:** health was used as the measure of strength because it already rises floor by floor and boss by boss, so there's no new number to keep in step in 21 monster definitions. The hallway copies of the monsters get the same time as the originals. The quadrangle's typing race has its own per-word timer and is unchanged.
**Checks:** `EncounterCheck` section 11 prints every monster's time, checks a stronger monster never gives more time than a weaker one, and idles through fights (`BattleScreen.enemyTurnsWhileIdle`) to check the Desk Mimic waits its 45 seconds and the Principal attacks every 15.

## 2026-11-23 — A story, quests, a dialogue box, and the fight outside on the map

**Goal:** give the player a reason to go into the side rooms instead of running straight to each floor's boss, tell a story, and show it in a dialogue box. In the quadrangle, keep the trees that wake up and hunt you, but make the fight more engaging than one battle screen after another, and add the final boss: the monster that escaped from Floor 2's labs, asleep and easy to miss, waking only when every tree is down.
**What happened:**
- **The story** (`story/Story.java`, every line in one file): Flor stayed late in Room 404 and fell asleep. Anyone still in the school after midnight gets forgotten: their names fade off every register. The monsters are what the forgotten became, and each boss was someone. It builds on the battles' incident reports (the janitor's logbook, "never marked absent", the groundskeeper's trees).
- **The dialogue box** (`ui/DialogueBox`): a box above the bottom bar. Five kinds of line (`story/Line`): someone speaking (name and face), Flor thinking (italics), something written (lined paper), narration, and how-to-play tips (gold). The text types itself out; E, Space or Enter shows the whole line, then goes on. The world waits while it's open. A conversation is a **queue** of lines (`ArrayDeque`).
- **When things are said** (`story/Director`): the intro in Room 404, the first time on each floor and outside, before each floor's boss (what Flor says depends on how many of that floor's clues were found), picking up a boss's key, the trees falling, Subject Zero waking, and the ending. Each scene plays once.
- **The quests** (`story/Quest`, `story/Quests`, `entity/Clue`): two clues per floor in the side rooms (the janitor's logbook pages, library checkout cards, Project REMEMBER lab reports, a staff memo and the Room 404 register). Walking over one picks it up: the player reads it, gets a supply, and the floor's boss starts its battle 20% weaker per clue (`BattleScreen.fight` takes the foe's starting health; Try Again keeps it). A tracker in the top right shows the quest, and **J** opens a journal to read the clues again.
- **The fight outside, on the map** (`battle/LastStand`): the trees still wake one after another and hunt the player (unchanged, see 2026-11-19), but they no longer open the typing race. Each hunting monster shows a **word** over its head. **Space** focuses: the world slows to 30%, the player stands still, and the keyboard types. Typing a word (its first letter picks the monster) sends it flying as a **strike**: 3.5 damage a letter, +10% for every word in a row without a mistake. Focus lasts 5 seconds, comes back while you move, and each word gives some back, so it's a rhythm of running and striking. Strikes fly in straight lines: walls, the bus and trees stop them, fences, benches and bushes don't (`TileMap.stopsShots`), and the tile right beside you is cleared, so you can strike out from behind the barricade, the bus or the court's fence. A monster that reaches you hits you, knocks you back, breaks your focus and reels for a moment. Keys **1-4** use a First Aid Kit, an Old Textbook (halves the next hit), a Red Pen (doubles the next strike) or a Hall Pass (everything stands still for 3 seconds). Each tree felled leaves its stump, gives back 10 HP and saves progress.
- **Subject Zero** (`entity/SubjectZero`, art by `tools/art/make_quest_art.py` from Test Subject X's sprites): the subject that broke out of pod 2, asleep at the end of the slime trail by the south gate as a heap of dead leaves; walking right past it only gets a notice that something is breathing. When the last tree falls it wakes and walks after you. Its words are longer; every few seconds the ground cracks round you and roots burst up (get out of the way: stop focusing and run); hurt to two thirds and to one third, it calls two **saplings** through the gates. Beating it ends the game: **REMEMBERED** if all 8 clues were found, **FORGOTTEN** if not. Enter starts again.
- **Code:** the trees' chasing moved, unchanged, from `TreeMonster` into a new `Hunter` class that `SubjectZero` and `Sapling` share. Going outside through the main entrance moves the checkpoint there; going down outside brings you back to it with at least 50 HP and the trees felled so far still down.
**Decisions:**
- **Clues make the boss weaker; they don't unlock it.** Nothing is locked behind them, so a skilled player can still run straight to the boss.
- **Clues are undone by giving up, like keys**, so a clue's supply can't be kept after a lost battle. Pages already read show one line when picked up again.
- **Focus instead of typing all the time:** W, A, S and D are letters too, so the keyboard either walks or types. Focus makes that a choice, and slowing the world while you type keeps it fair.
- **The typing race isn't deleted.** It's no longer opened by the game (the trees are fought on the map), but its rules and word list are reused, and `EncounterCheck` still tests them.
- **No screen, no waiting:** with no display (the checks), the dialogue box closes as soon as it opens (`DialogueBox.autoSkip`) and logs its lines.
**Problems:**
- The fight's lists (strikes, words, roots) are changed by the game loop while Swing draws them on another thread, which could crash a frame mid-draw. `LastStand`'s public methods are synchronized. A first key test in a real window found it.
- The focus meter covered the room's name; it moved right and its hint got shorter.
**Checks:** the new `QuestCheck` (69 tests): the dialogue box, every clue's place, clues weakening the Brute (90, 72, 54), giving up putting a clue back, the Brute's lines, the journal; outside: focusing (the world slows, the player stands still), words with different first letters, a wrong key, a strike landing for exactly its damage, the bus stopping a strike and the cover beside you not, every item, being hit, felling trees, Subject Zero asleep then awake, its roots hitting and missing, the saplings, and both endings. `EncounterCheck` section 8 now expects trees to hit the player on the map, not open a battle, and going down outside to keep the felled trees down. All 11 checks pass (542 tests). The keys were also tried in a real window with the built JAR.
**Open issues:** the shooting-and-waves last stand from the quadrangle's first design still isn't there; the strongholds now matter as cover for strikes, and the gates for the saplings.

---

## 2026-11-25 — A main menu, and pixel-art health bars

**Goal:** open the game on a proper main menu instead of dropping straight into Room 404, and replace every health bar (the player's and the monsters', everywhere they appear) with new pixel-art bars.
**What happened:**
- **The main menu** (`ui/MainMenu`): the menu design (an HTML mock-up and its Java2D port): a dark hallway of lockers, the title, and on the right the door of Room 404 with a bloody "404" that drips once, three bands of NO ENTRY tape and a swinging sign. All drawn in code, no images. It's laid out on a 1280 × 720 stage and scaled to the window; in the game's 800 × 608 window the hallway carries on above and below, so there are no black bars, and the keys sit at the bottom of the window. `W` / `S` (or the arrows, or the mouse) choose, `Enter`, `Space` or `E` picks; the chosen line says what it does underneath.
- **What each line does** (`main/Main` now opens the window on the menu and swaps the menu and the game in it): *Start Game* makes a new `GamePanel`. *Continue* goes back to the game in progress, exactly as it was left; *Journal* opens that game's journal, and closing it comes back to the menu. Both are greyed out (and skipped by `W` / `S`) until a game has been started. *Options* swaps the list for two switches, *Quit* closes the game.
- **Esc in the game** opens the menu, unless it has something else to do (closing the journal, or stopping focus outside). The game loop keeps running but skips its updates while the menu is up (`GamePanel.paused`), and `resume()` lets go of every key, since presses and releases while the menu was showing never reached the game.
- **After the ending**, Enter now goes back to the menu (with nothing to continue) instead of starting again by itself.
- **Options** (`main/Settings`): *Turn timer* and *Flicker*. `BattleScreen` already had both as switches in the code (`TURN_TIMER`, `LIGHT_FLICKER`, "false turns it off"); they're now the settings the menu changes. Flicker also covers the hallways' lights (`Lighting`) and the menu's own.
- **The health bars** (`ui/HealthBar`, art in `src/main/resources/ui/`): 7 frames each, `hp_lead_1-7.png` for the player (a heart that drains) and `hp_enemy_1-7.png` for the monsters (a skull that fades). Frame 1 is full and frame 7 empty, each in between one segment less, so any health left shows at least one segment. `HealthBar` crops the frames to the bar (64 × 32 with space round it), scales them by whole numbers with no smoothing, and picks the frame. Used in all four places a bar was drawn: the bottom bar (the player's, ×2), the word battle and the typing race (both fighters, ×3, with the numbers beside them), and over the monsters outside (×1, under each word, see-through until you focus).
**Problems:**
- The menu's Java port compared the mouse's place in the window with the menu lines' boxes on the 1280 × 720 stage, so clicking only worked in a 1280 × 720 window. The mouse is now turned into a place on the stage first.
- The port also drew the vignette over the title and the menu, so once the tape's clip was fixed (see the next problem) the words nearly vanished into the dark. The HTML design draws the words above the vignette and the flicker below it; the Java now does the same.
- Each tape band set a clip to cut its text to the tape, then `setClip(null)`, which also threw away the clip Swing paints with. Putting the old clip back *before* undoing the rotation put it back rotated, which cut off the other two bands and the sign. The transform is undone first now.
- The typing race slides its bars with `shown += (hp - shown) * 0.15`, which never quite gets there: 80 HP stayed at 80.000002, which rounds up to 81 and could show one segment too many. The bar snaps to the real value once it's within 0.05, and the numbers show the real health, not the sliding one.
- The word battle's pale "damage trail" behind its bar had nothing to draw on in the new art, so `Fighter.trail` went. The bar still slides down a segment at a time, and the player's low-health warning became a red glow behind the heart bar that beats with the screen's pulse.
**Decisions:**
- **Continue resumes the game in this session; it isn't a save.** "Return to your last floor" across restarts needs a save file (which floor, health, supplies, keys, clues, the monsters beaten). The checkpoint `Player.respawn` uses already holds most of it, so that's the place to start.
- **Journal from the menu opens the real journal in the game** rather than a copy drawn on the menu, so *read again* still works.
- **Options are the two switches that already existed**, rather than new settings with nothing behind them.
- **The menu stays at the game's size** (800 × 608). Making the window 1280 × 720 for the menu and changing it for the game would jump, and the game's screen is built on its tile grid.
**Checks:** all 11 checks pass (542 tests), unchanged. The menu, the bars at full and low health, and the fight outside were drawn to pictures and looked at. The whole menu loop was also played with simulated key presses in a real window: Start Game, the opening scene, Esc, Continue (and walking still works), Journal, Esc back to the menu.
**Open issues:** a save file, so *Continue* survives closing the game. The menu's fonts are Java's built-in Serif and Monospaced; the HTML design used Permanent Marker and Special Elite, which could be bundled in `src/main/resources` and loaded with `Font.createFont`.

---

## 2026-11-26 — Flor's new lines from the script

**What changed:** the dialogue written in `docs/game-script.txt` is in the game (`story.Story`, triggered by `story.Director`):
- **The first fight:** the first time Flor steps out of Room 404 into the hallway, she takes in the state of the place, a crawler drops from the ceiling, two tips explain the word battle, and the fight starts (`FourthFloorEnemies.FIRST_CRAWLER`: 40 HP, one weak attack). Winning: "Wow, that was insane.. At least I can somewhat fend them off.." and she decides to look for the logbook's missing pages. Lost and given up: it's still waiting the next time she comes out. It's `World.firstFight`, kept out of the room's monster list, so it's never drawn on its rounds and stays beaten once beaten. `peaceful()` (and `NO_ENEMIES`) skip it.
- **Flor's reactions** after every clue page; walking into the library and the labs for the first time; walking into the West Stairs, the back of the library and the Containment Lab while their bosses are there; trying the locked front doors (`Director.lockedOut`, which also shows the locked note); and a few words before the first fight with the Hall Monitor, the Librarian, Specimen 7 and the Mascot (`Story.meeting`).
- **The bosses:** a line right after each one falls (`Story.bossDown`), and more when its key is picked up.
- **Outside:** Flor's lines on stepping out, after the first tree and halfway through them, facing Subject Zero, when it first calls its saplings, and the first time the ground cracks.
- **The endings** each close on Flor, and the first time she wakes up after giving up she says so (`Director.wokeUp`).
The script's typos were tidied in the game ("At least", "what's", a closing `*`), and its stage directions became narration.
**Checks:** `QuestCheck` section 2b plays the first fight (losing it, then winning it), and the other sections check each new scene appears; `EncounterCheck` marks the first fight done, since it isn't about the story.

## 2026-11-27 — Floor 4's quest: read the logbook to the boulder

**What changed:** the Brute now sleeps as a boulder in the middle of the West Stairs (`entity.Golem`, a kind of `Monster`). The boulder blocks the stairs (`Monster.blocks`, checked in `Player.blocked`), so Floor 4's quest is no longer optional: walking up to it without both of the janitor's missing pages, Flor finds it won't budge, with a tip to find them (later, a notice counts the pages found). With both, she recites the logbook to it (`Story.RECITE`), and it wakes in a 1.5-second animation: it shakes as its cracks glow and its eyes open, splits open, and the golem stands up out of it with a hop. Then walking into it starts the battle as before, with Flor recognising the janitor. Giving up after losing to it turns it back into a boulder (and, as always, takes back the pages found since the floor began).
**Art:** `tools/art/make_golem_boulder.py` draws `brute3_boulder`, `brute3_boulder_cracked` and `brute3_boulder_split` in the Brute's own palette and canvas; the animation ends on its usual `brute3`.
**Note:** with both pages always found before the fight, the Brute always starts at 60% health (the clue weakening still applies).
**Checks:** `EncounterCheck` section 5 (blocked at the middle and both edges without the pages, woken with them, back to a boulder after giving up) and `QuestCheck` sections 4-5.

## 2026-11-27 — No key from the Brute; Floor 3's quest: the haze and the Whisperer's names

**Floor 4:** the Brute drops nothing now. Beating it clears the way down (`Floor.openWhenBossBeaten`, set by `Encounters.bossInTheWay`), with a few words from Flor: the rubble rolls aside, "The stairs down are clear", and "Down we go".
**Floor 3:**
- **The haze** (`entity.Haze`, on the East Stairs room): grey clouds drift over the east stairs, the way down, while the Whisperer is there. The player can't step onto them; walking up to it, whispering from the library calls Flor back (then a notice counts the checkout cards found). It clears the moment she's beaten.
- **The Whisperer** (`entity.Whisperer`): the head librarian, still reading out the forgotten students' names, but they're blacked out. Until Flor has all three checkout cards she's intangible: a see-through, shimmering sprite (`whisperer_intangible.png`, made by `tools/art/make_whisperer_intangible.py`) floating at the end of the library, with blanked-out names drifting up from her. The player walks straight through her. With all three cards, Flor reads her the names, she turns solid over a second (the see-through picture fades into the solid one), and walking into her starts the fight.
- **A third checkout card**, "The Last Bell", in Library (Entrance) by the far shelves: "I KEEP READING THEM SO THEY STAY". 9 clues in all now.
- Beaten, she drops **the three checkout cards with every name filled in** (with the same supplies as before) instead of a key.
- Giving up after losing to her makes her intangible again and brings the haze back (and, as always, the cards found since the floor began).
**Other:** a boss's weakening from clues now stops at 40% (`Quest.MOST_WEAKENING`), so three cards weaken the Whisperer as much as two pages weaken the Brute. The intro's tip, the main menu and the ending no longer say "8 clues".
**Checks:** `EncounterCheck` sections 5-7 and `QuestCheck` sections 3 and 5b.

## 2026-11-27 — Floor 2's optional quest: the Containment Lab, the pod, and a tentacle

**What changed:**
- **The drops look like what they are** (`Loot.Look`, drawn in `Monster.drawLoot`): the Whisperer leaves three fanned checkout cards with the names written in, instead of a key; Test Subject X leaves a curled, twitching tentacle. Keys still look like keys.
- **No stair lock on Floor 2:** its way down is open from the start. Test Subject X is now optional (`Encounters.optionalBoss`).
- **The Containment Lab is locked** (`Room.lockedWith`, checked in `Player`): the first time, Flor reads the keycard reader and a tip says it's optional, but might help later. The keycard is on the **Lab Assistant** in the Chemistry Lab: beaten, it drops it, and Flor wonders whether to open that door.
- **Test Subject X is still sealed in the last whole pod**, in the middle of the lab. `Golem` became `SleepingBoss`, used by both the Brute (a boulder, wakes for the pages) and Test Subject X (a pod, wakes when walked up to). The pod blocks the way; walking up to it, it opens its mouth, the glass cracks, shatters, and it bursts out (new frames from `tools/art/make_specimen_pod.py`, on its own sprite and canvas, in the lab pod tile's colours). Then its battle.
- **It drops Subject X's tentacle**, tagged SUBJECT X. SIBLING: SUBJECT ZERO. With it, **Subject Zero is calmer**: it hunts at half speed (1 px a frame instead of 2: `SubjectZero.CALM_SPEED`) and its roots come 1.7 times less often (every 340 frames instead of 200: `LastStand.CALM_ROOTS`), and when it wakes Flor holds the tentacle up to it. Without it (Test Subject X left alone), the last fight is the full, harder one.
**Checks:** `EncounterCheck` section 7 (Floor 2's open stairs, the locked lab, the keycard, the pod, the tentacle) and `QuestCheck` section 11 (Subject Zero with and without the tentacle).

## 2026-11-27 — Floor 1's quest: the strict Principal

**What changed:** the Principal doesn't see students who haven't done their homework. His office is locked (`Room.opensWhenQuestDone`): the first time Flor tries the door, the intercom crackles ("I do not see students without an appointment"), Flor: "..Did he just call me dumb?", and a tip to find the floor's three books; after that, a notice counts them. The quest "Permanent Record" is now three books: the **Staff Handbook** in the Faculty Room (Rule 12, with the old staff memo tucked inside), the **Attendance Register** in the Records Room (unchanged), and a new **Yearbook** in the Records Room, every face in Room 404's photo scratched out and Flor's own half rubbed away. With all three, Flor recites what she's learned at his door ("Is that smart enough for you?"), the intercom goes silent, the door clicks open ("...Sit. Down."), and she's given her "appointment" (the room's key, `Director.doorLocked`). The fight and the Master Key are as before, with a new line from him first. 10 clues in all now. `peaceful()` (and `NO_ENEMIES`) also opens the locked rooms.
**Note:** all three books are needed, so (with the 40% cap) the Principal always starts at 60% health, like the Brute and the Whisperer.
**Checks:** `EncounterCheck` section 7 (the door without the books, then with them) and `QuestCheck` (10 clues, the yearbook).

## 2026-11-27 — Tougher bosses, a throwing textbook, a more dangerous Subject Zero

**Bosses:** more health. The Brute 90 → 140, the Whisperer 100 → 160, Test Subject X 100 → 170, the Principal 120 → 200, Subject Zero 160 → 240. (With all their clues found, the first three that need them start at 60%: 84, 96 and 120.)
**The turn timer** goes by health, so its slope is gentler now: a second less for every 4 HP over 80 (it was one per HP), so the bosses don't all drop to the 15-second minimum. Bosses: Brute 30 s, Whisperer 25 s, Test Subject X 23 s, Principal 15 s. The ordinary monsters get a little more time than before (42-45 s).
**The Old Textbook is an attack now:** in the word battle it's thrown at the monster for 18 damage straight away (it doesn't cost the turn); outside it's thrown like a strike at the nearest monster in sight ("BOOK", 30 damage); in the typing race, 15. It no longer blocks hits.
**Subject Zero is more threatening:** it hunts at 2.5 px a frame (was 2; with Subject X's tentacle, 1.5), its roots come every 170 frames (was 200; with the tentacle, 289), hit for 15 (was 12) and crack the ground in more places, it calls 3 saplings a wave (was 2), and its grabs hit for 20 and 15 (were 16 and 12).
**Checks:** the numbers in `QuestCheck` and `EncounterCheck` follow.

## 2026-11-27 — Monsters that can't see through walls, and the Ceiling Blob

**Sight and chasing** (`Monster.canSee`, `Monster.chaseStep`): a monster only notices the player if nothing solid stands between them (walls, shelves, desks, lab benches: any solid tile on the line between them, checked every 8 px). While chasing, it heads for where it last saw the player; if it gets there and can't see them, it gives up and goes back to its round. Chasing slides along obstacles (the longer way first, the other way if that's blocked) instead of stopping dead against them. Patrols are unchanged. The quadrangle's hunters still always know where the player is (they're the roots).
**The first fight** has its own monster now, the **Ceiling Blob** (`FourthFloorEnemies.CEILING_BLOB`, pictures by `tools/art/make_ceiling_blob.py`: an inky purple blob with three pale eyes, standing, lunging and squashed). It's `entity.FirstBlob`: after Flor's lines, something drips on her, and you see it drop, on a strand of goo from the ceiling, its shadow growing, landing beside her with a splat and a squash (`DROP_TICKS`, 0.6 s, while the world waits), then the controls are explained and the fight starts. Lost, it's back up there next time.
**Checks:** `EncounterCheck` 3b (a Bookworm doesn't see the player behind a row of shelves 2 tiles away, but does in the open aisle); `QuestCheck` 2b (the drop, then the fight).

## 2026-11-28 — The objective bar as a note, with a clue counter

**Goal:** count the clues in the objective bar, and make it look like a note instead of a dark box.
**What happened:** `ui/QuestTracker` now draws a scrap of lined paper taped up in the top-right corner, a little crooked: cream paper with a shadow, blue ruled lines, a red margin, a folded-down corner and a strip of tape. The quest title is written at the top and underlined. Below it is a checklist of the floor's clues, "???" until found, then the clue's name with a red tick. If the floor's boss is still standing, a red line says how much weaker it will be ("Brute: 20% weaker"). The new last line is "Clues found: 3 / 10", counting every clue in the school (`Director.cluesFound()` / `cluesInAll()`). Outside, the checklist is "Fell the trees: 2 of 6", then "Beat Subject Zero".
**Decisions:** the ink is the same blue pen as the name on the student ID card, so the HUD reads as Flor's own notes. Each line on the note is a small `Row` (text, plus a checkbox that's either unticked, ticked or absent). The note grows with the number of lines, so floors with 2 or 3 clues both fit.
**Checks:** all 11 pass. Screenshots rendered for Floor 4 (0 and 1 clues), Floor 3 and the quadrangle.

## 2026-11-28 — Waking up at the desk, and walking out at dawn

**Goal:** an opening scene where the game starts in the dark and Flor gradually wakes up at her desk; and an ending that doesn't stop dead when Subject Zero falls. Good ending: the sun comes up and everything brightens. Bad ending: a red dawn, and Flor feels dizzy walking to the exit.
**What happened:**
- **The opening** (`ui/WakeUp`): black, with "...tick." fading in and out twice. Her eyes open a crack and shut again (black eyelids closing from the top and bottom, with soft edges), then open properly on Room 404, still dark, lightening as her eyes get used to it. Flor is asleep at her desk (row 11, column 12, right below where the game starts), breathing, with z's drifting up. She stirs, sits up with her eyes shut, opens them, looks back over her shoulder, stands, steps into the aisle and turns round. Then `Story.INTRO` plays as before. It lasts about 12 seconds, and E, Enter or Space skips it (but not in the first half second, in case the Enter from the menu is still held). The room name, quest note and bottom bar are hidden until it's over.
- **New sprites** (`tools/art/make_desk_wakeup.py`): 6 frames of 64 × 64 covering her chair, her desk and the row above them: asleep ×2 (breathing), stirring, sitting up with eyes shut, eyes open, and looking back. They're built from her own walking sprites (head, jacket, trousers, and the back of her head for when her face is in her arms), so she matches when she gets up. Standing up uses her normal walking frames.
- **The ending** (`ui/Dawn`): when Subject Zero falls, a few lines play (`Story.ending`). Then the padlock drops and the south gate's two fence tiles are cleared, and the player walks there themselves.
  - Good: over 15 seconds the light goes grey, then gold, brightest from the south, with five slow rays of sunlight. Halfway, a line about the courtyard in the light.
  - Bad: a red wash, a red glow from the south, and the edges of the screen throbbing dark red. The view tilts and sways: the world is drawn rotated by up to 1.4°, a little enlarged so the corners stay covered. A faint second Flor drifts beside her. She's dizzy (`Player.dizzy`): speed 3 instead of 4, no running, and each step sways sideways. Halfway: "Why does it feel like I'm leaving someone behind.."
  - Walking into the gate fades the screen (to morning light, or to dark red). Then the last words play (`Story.departure`), then the ending screen as before. The quest note adds "Walk out the south gate".
- The ending's lines are split into three parts (`ending`, `dawnThought`, `departure`). Every line the user wrote is kept; a few were added for the gate and the walk.
**Problems:** the first version of the eyelids left a thin band of light in the middle even when "shut", because the two soft edges met at the middle. Fixed by letting each lid's solid black reach the middle when closed. The first sleeping frame used her side-on head turned face-down, which left a strip of face showing; it now uses the back of her head, with her face hidden in her arms.
**Decisions:** the dawn is walked, not watched, so the player sees it happen around them. Space doesn't start focusing during the walk: there's nothing left to fight, and the hidden focus bar would have frozen her in place. Both scenes are skipped without a screen, so the checks run as before; the screenshot tools call `wakeUp.start()`.
**Checks:** `QuestCheck` now walks out through the gate for both endings, checking that the gate opens, the sun comes up, the gold line plays on the way, and dizzy Flor walks 3 px a frame. New checks: the opening plays before anything is said, ends with Flor in the aisle and the story starting, and E skips it. All 11 checks pass.

## 2026-11-28 — A limit on running

**Goal:** stop the player sprinting everywhere.
**What happened:** `Player` has stamina (360). Running uses 2 a frame, so 3 seconds from full. Walking gets back 1 a frame, and standing still 2. Run it all the way out and she's out of breath: Shift does nothing until stamina is back to half (1.5 seconds standing still, 3 walking). Holding Shift while standing still uses nothing. Giving up after a lost fight puts it back to full. A thin bar over her head shows it whenever it isn't full: blue, or red while she's out of breath. The controls tip in the intro now says running only lasts a few seconds.
**Decisions:** the bar is over her head rather than on the ID card. The card has no room left under the health bar, and the bar is only there when it matters, right where the player is looking. Out of breath, she can't run again until half full (not the moment stamina starts coming back), so running out has a real cost.
**Checks:** `QuestCheck` checks running speed and that it uses stamina; that she's out of breath after 3 seconds and can only walk, even holding Shift; and that she gets her breath back standing still. All 11 checks pass.

## 2026-11-28 — Kai, a slower walk, Subject Zero's entrance, and the quadrangle's fences and court

**Goal:** six adjustments: the opening can't be skipped; the camera centres on Subject Zero when it appears (with entrance sprites); the player walks slower; the main character is renamed Kai; the main gate and the fences look better (the side fences no longer lying flat); and a better basketball court.
**What happened:**
- **The opening** (`ui/WakeUp`) can't be skipped any more, and the "E skip" hint is gone.
- **Subject Zero's entrance:** when the last tree falls, the camera slides over to Subject Zero (`GamePanel.watch`, eased over 3/4 of a second) and the world waits. The heap shakes, then three new frames (`tools/art/make_zero_rising.py`): it swells and an eye opens, its crown and eyes push up out of the leaves, and it's nearly up with the heap falling away. Then it stands, its lines play with the camera still on it, and the camera slides back to Kai. The HUD is hidden meanwhile. Its resting spot moved from the bottom row (23, 34) to the path up from the gate (24, 28): the camera can't go past the map's edge, so at the bottom it could never be centred. Now it's in the middle of the screen, with the gate in view below it.
- **Speed:** walking 4 → 3 px a frame, running 6 → 5, dizzy (the bad ending) 3 → 2. The walk animation was slowed to match (8 frames a step walking, 5 running), so the feet don't slide.
- **Kai:** every "Flor" in the code, the text and the game script is now "Kai" (the `flor` variable too, now `kai`). The few game lines that called the main character "her" now say "his" ("*grips his pen*", "*catching his breath*", "*under his breath*"), and so do the comments and check names. The Whisperer, the Librarian and the Lunch Lady are still "she".
- **Fences** (`tools/art/make_fences_court.py`): chain-link with posts, rails and a see-through mesh, so the ground shows through (the old ones had grass painted in). The side fences are now an upright line of rail and posts seen from above, instead of the front of the fence turned on its side. Corner posts join them. The side gates are 2 tiles with one padlock (`GATE_V`, `GATE_V_2`), instead of the same tile twice.
- **The main gate:** brick pillars with stone caps either side of two arched iron leaves, chained together with a big padlock (`P G J P` in the map). After Subject Zero it swings open (`GATE_OPEN_L/R`: the leaves' edges by the pillars, the chain and the open padlock on the ground) instead of just vanishing.
- **The basketball court:** 154 painted tiles (faded green, dark red keys, worn white lines, three-point arcs, centre circle, cracks, weeds, a flat old basketball). The hoops are now at the two ends of the court's long side, half way down, instead of the middle of the top and bottom fences. Each is 2 × 2: the padded base and pole (solid), a backboard, and the ring with what's left of its net (up in the air, so you walk past underneath). The court's gate moved from the top-left corner to the middle of its top, with a path paved to it from the plaza.
**Problems:** a check for striking Subject Zero placed the player six tiles north of wherever it had got to, which is now behind the Book Barricade. It now stands the player south of it.
**Decisions:** `make_quad_tiles.py` no longer saves the fence or hoop tiles, so running it again can't undo the new ones. The old `GATE_H`, `HOOP_N` and `HOOP_S` IDs are kept (unused) so the IDs after them don't move. Monster speeds weren't changed: the Hollow Oaks hunt at 3, the same as walking now, so getting away from them takes running.
**Checks:** the opening can't be skipped; the last tree sends the camera to Subject Zero, it rises and wakes, and the camera comes back; the court's gate and the hoops (base solid, ring walkable); and the main gate's leaves count as its spawn gate. All 11 checks pass.

## 2026-11-28 — The location as a brass plaque

**Goal:** make the location indicator (plain white "Room 404  |  Floor 4" at the top left) fit the game's look.
**What happened:** `ui/LocationSign` draws it as an old brass door plaque. The room's name is engraved in capitals (dark letters with a light line under them, so they look cut in), with "FLOOR 4" (or "OUTSIDE") smaller underneath. It has a bevelled edge, an engraved border, a screw at each end, a little green tarnish and a shadow, and it's as wide as the name needs. Walking into another room, the new plaque slides down from above the screen and settles in about a third of a second.
**Decisions:** brass, like a sign on a classroom door, so it sits alongside the paper quest note and the ID card as something from the school itself. It's hidden at the same times as the rest of the on-screen info (the opening, Subject Zero's entrance, walking out the gate).
**Checks:** all 11 pass. Screenshots taken in Room 404, a stairwell, the long "Hallway (Principal's Office)" and the quadrangle.

## 2026-11-29 — Normal and Hard, exploding words, and a slower run

**Goal:** running 20% slower; two difficulties: Normal (the game as it is, but the quadrangle easier, with exploding words) and Hard (tougher monsters and shorter timers everywhere, the full quadrangle, few exploding words).
**What happened:**
- **Running:** `Player.SPRINT_SPEED` 5 -> 4 px a frame. The run animation's frames last 6 ticks instead of 5, so a step still covers 24 px and the feet don't slide.
- **Choosing:** Start Game on the main menu now asks DIFFICULTY: Normal, Hard or Back (`MainMenu`). The choice is `Settings.hard`, kept with the other menu choices.
- **Hard, everywhere:** every monster is made tougher where it's created (`Monster`'s constructor calls `Settings.tougher`): 30% more health, attacks 25% harder. Every word battle's turn timer is 20% shorter (`BattleScreen.turnSeconds`, worked out from the monster's Normal health so its extra health doesn't cut it twice: the Brute 30 s -> 24 s). Outside, focus lasts 4 seconds instead of 5.
- **Normal, outside:** 4 of the 6 trees come alive (`Encounters.NORMAL_TREES`; the other 2 are just trees), the trees and saplings hunt at 2 px a frame instead of 3, Subject Zero at 60% of its speed, and it calls 2 saplings a wave instead of 3.
- **Exploding words** (`LastStand.giveWord`, `blast`): when a monster gets a new word that would finish it off (its damage is at least the health it'll have left once the strikes already flying at it land), there's a chance it's an exploding word: 35% on Normal, 10% on Hard. It's drawn with a flickering orange glow over the word, and its strike flies orange. When it fells its monster it goes off: every other monster within 90 px takes 10 damage, is thrown 40 px back from the blast and reels for 1.5 seconds. An orange ring spreads out from it.
- **Code:** `Hunter.shove` moves a monster a few pixels, stopping at anything in the way (used by the blast). The fight's numbers are at the top of `LastStand`; the difficulty's are in `Settings`.
**Decisions:** one flag (`Settings.hard`) and plain `if`s where a number differs, rather than a separate settings object per difficulty: there are only a handful of numbers. Toughening happens once, when a monster is made, so the word battles, the boss weakening and the fight outside all see the same tougher monster.
**Problems:** the first Hard timer took the monster's extra health into account as well as the 20% cut (the Brute dropped from 30 s to 16 s); it now starts from the Normal health. Two `QuestCheck` tests assumed the trees and Subject Zero were as fast as on Hard (a tree felled by a thrown textbook gave back health before another one hit; Subject Zero, slower, was still by the flagpole, which stops strikes). They now measure health just before the hit and fight Subject Zero on open grass.
**Checks:** the new `ModeCheck`: Hard's health, damage and timer; the quadrangle's trees, speeds, saplings, focus and explosion chances on each difficulty; a tree moving slower on Normal; and exploding words (none with no chance; only on a finishing word; the blast's damage, push and reeling). The checks run on Normal unless they choose otherwise. All 12 pass (618 tests). The difficulty menu was tried in a real window.

## 2026-11-29 — A pause menu, saving, and records that never reset

**Goal:** a pause menu out of battle (Resume, Save, Main Menu) that really saves; and a part of the journal that logs every creature, clue and ending the player has ever met, found or reached, from the first game to now, never reset by quitting.
**What happened:**
- **The pause menu** (`ui/PauseMenu`, `GamePanel.updatePause` / `pausePick`): Esc out of battle now pauses instead of jumping to the main menu. The world stops and a small box offers Resume (or Esc), Save, and Main Menu (the game waits there under Continue, as Esc used to do). W / S choose, E / Space / Enter pick.
- **Saving** (`main/SaveGame`): Save writes `save.properties`, a plain text file of `key=value` lines (Java's `Properties`): the difficulty; the floor, room and spot; health, kits, items, stamina; keys and clues; the scenes already seen; and for every monster, in the order `World` made them, beaten / loot picked up / awake (the sleeping bosses, the Whisperer, Subject Zero) as one `0`/`1` each. Loading builds a new `GamePanel` (the maps and monsters are the same every game) and sets all that back: felled trees go back to stumps (`TreeMonster.felledEarlier`), the opening scene is skipped (`WakeUp.skip`), and the checkpoint is where the game was loaded. Continue on the main menu loads it when there's no game in progress, so it works after the game was closed. Saving isn't allowed in the last moments (Subject Zero rising, or beaten and the sun coming up: `GamePanel.whyNoSave`).
- **The records** (`main/Records`): `records.properties` keeps every creature met (its battle started, or it came hunting outside) and how many times it's been beaten, every clue found, and every ending reached (how often, and the day it was first reached). It's written after every change and only ever added to, so quitting, starting a new game or loading a save never resets it.
- **The journal** (`ui/Journal`): three pages, turned with A / D: *This game* (as before), *Creatures* and *Clues & endings* (the records). The main menu's Journal shows the records even with no game in progress (`ui/RecordsViewer`).
- **Where the files go** (`Settings.dataFolder`): a `.nightmare404` folder in the player's home folder (`C:\Users\<name>\.nightmare404`). Not next to the game: a JAR can't be written into and an installed EXE's folder usually can't either, but the home folder always can, so saving works the same in Eclipse, from the JAR and from the EXE. With no screen (the checks) it's a folder in the temporary folder instead, so the checks never touch a player's real save or records.
**Decisions:** `Properties` text files rather than Java's object serialization: easy to read and to debug, and they don't break when a class changes. Only what changes as you play is saved; everything else is rebuilt.
**Problems:** a first real-window key test pressed and let go of S within 20 ms, faster than a frame, so the pause menu never saw it; the test now holds keys like a person does.
**Checks:** the new `SaveCheck`: the pause menu (the world waits; Save writes the file; Main Menu and Resume), a saved game coming back as it was (on Hard, in Library (West): room, spot, health, items, keys, clues, scenes, monsters, a felled tree, no opening scene, the checkpoint, and walking on from there), no saving in the last moments, and the records (a creature met and beaten, a clue, an ending, all still there read back from the file, and not reset by a new game), and every journal page drawing. All 13 checks pass (649 tests). The pause menu, saving and the journal's pages were tried in a real window.

## 2026-11-29 — Save slots, and photo cards in the journal

**Goal:** save slots to save into and load from; and the journal's creatures as photo cards of every monster, sorted by floor, with a "?" and a silhouette for the ones not met yet.
**What happened:**
- **Save slots** (`main/SaveGame`): three slots, `save1.properties` to `save3.properties`. Each also keeps what its box shows: where (`Floor 3: Library (West)`), the difficulty, health, clues found, and when it was saved (`SaveGame.summary`). The old single `save.properties` becomes slot 1 the first time it's looked for.
- **The boxes** (`ui/SaveSlots`) are drawn by both screens that use them:
  - the pause menu's **Save** (`ui/PauseMenu`, `GamePanel.pausePick`) shows the slots; pick one to save into. A slot that already has a save asks first ("pick it again to save over it"); moving to another slot stops asking. Esc goes back to the list.
  - the main menu's new **Load Game** (`ui/LoadScreen`): W / S choose, E loads, X deletes (twice: the first time it asks), Esc goes back. It starts on the newest save, and *Continue* (with no game in progress) loads the newest. Load Game is greyed out until there's a save.
- **Photo cards** (`ui/Bestiary`): the journal's Creatures page became one page per place: 4F, 3F, 2F, 1F and Outside, each with a card for every monster there (in the order they're met, the boss last), pinned in like a polaroid with a strip of tape, a little crooked. A monster met in any game shows its battle picture, its name and how many times it's been beaten; one not met yet is a dark silhouette of its picture with a big "?", named "???". The lists come from the monsters' files, one per place (`FourthFloorEnemies`, `LibraryEnemies`, `LaboratoryEnemies`, `LobbyEnemies`, `QuadrangleEnemies`), plus the saplings; the silhouettes are made once from the pictures and kept. The journal's pages are now This game, 4F, 3F, 2F, 1F, Outside, Clues & endings (A / D), and the main menu's journal shows all but the first.
**Checks:** `SaveCheck` now tests the slots: saving into an empty one, asking before saving over one, moving away to stop asking; each box's summary; the newest; Load Game loading, refusing an empty slot, deleting (after asking) and going back; the old save becoming slot 1. And the cards: every monster in the school has one, on its own place's page, met or not; the pages turn in order; every page, Load Game and the slots draw. All 13 checks pass (666 tests). Saving into slots, overwriting, Esc on the slots and turning to the card pages were also tried with real key presses in a window.

## 2026-12-02 — Music and sound

**Goal:** music and sounds all through the game, from the soundtrack folder on Google Drive: six music tracks (*Env music*), and folders of background effects, monster sounds, player sounds and typing-battle sounds. Track 5, *Sanctuary in the Shadows*, as the main menu's music.
**What happened:**
- **The sounds** (`tools/audio/make_audio.py`, `src/main/resources/audio/`): Java can only play WAV files by itself, so a Python script (ffmpeg and numpy) turns the MP3s and WAVs into 16-bit WAVs: the six tracks cut to loops of 46 to 70 seconds, seven quiet background loops, and 54 short sounds (doors, hits, the monsters' voices, single footsteps and typewriter keys picked out of longer recordings). Each loop is cut a whole number of bars long and the music just past its end is faded into its start, so it goes round without a seam. Every sound is set to its level in the script, so the game plays them all at the same volume. 41 MB in all.
- **Which music, where** (`audio/Music`): worked out fresh every frame from where Kai is and what's happening, so a loaded game or Continue always gets the right music. The menu, the dawn and the ending: *Sanctuary in the Shadows* (it's dark and steady, the calmest of the six at that loudness; it bookends the game). Waking up and Floor 4: *Eerie Silence*, the quietest. The library: *Suspenseful Solitude*'s first half. The labs and the offices: *Purgatory*. The word battles and the typing race: *Creeping Dread*, the one with a steady beat. The bosses and Subject Zero: *Nightmare Descent*, which swells every 12 seconds. Outside: *Suspenseful Solitude*'s second half, which has a pulse. Under the music, the ambience: the classroom clock in Floor 4's classrooms (and a louder one while Kai wakes at his desk), the labs' hum, the Containment Lab's circuits, the haze breathing on Floor 3's stairs, the night outside. Kai's heartbeat when he's at a quarter of his health or less. Now and then a far-off knock, moan or door in the halls, or a gust of wind outside. The music is turned down while the game is paused or the journal is open, and picks up where it left off after a battle.
- **The sounds, where** (`audio/Sound`): every monster has a voice, heard when its battle starts and when it attacks (the Ceiling Blob's slime, the Brute's growl, the Whisperer's choir, the Mascot's cartoon "wooo"). Footsteps on each stride, echoing in the halls, softer in the rooms, on paving outside. Doors creak (the library's double door and the main entrance heavier), locked ones rattle. The dialogue types out with a typewriter's keys. In the word battle: a key for each letter, a whoosh and a punch for a word (a heavier hit for 6 letters or more), a buzzer for a word that isn't one, the clock ticking through the last five seconds of a turn, an impact and a grunt when Kai is hit. Outside: time slowing as Kai focuses, the words flying, the trees splitting, the saplings snapping, the ground cracking before Subject Zero's roots. The story: a jump scare as the Ceiling Blob drops, a clue's eerie tone, Subject Zero's growl as it rises, the south gate opening at dawn.
- **Options:** *Music* and *Sounds*, each 100%, 75%, 50%, 25% or Off (`Settings.musicVolume`, `soundVolume`).
**Decisions:**
- **22 kHz for the music.** The tracks have almost nothing above 11 kHz (50 to 96 dB quieter than the rest), so 22 kHz sounds the same as 44.1 kHz at half the size. The script measures every sound effect too, and keeps 44.1 kHz only for the crisp ones.
- **A mixer of our own** (`audio/Audio`). The first version gave every sound its own `Clip`. A recording of its output showed the problem: the battle music came in late and at full volume, because a Clip's volume only changes for the sound it hasn't yet handed to the sound card, which can be a second ahead. And some sound cards (Linux, with no sound server) allow only one sound open at a time. Now the game adds the sounds together itself, sample by sample (fades included), and sends the sum out through one line with a 0.1 s buffer. The mixing has a thread of its own and the files are read on another, so the game never waits for sound, and a big music file never holds up the mixing.
- **No sound with no screen**, so the checks run silently. If there's no sound card, the game carries on without it.
**Problems:** the first loops were measured for clicks and level jumps at the seam. The only big jumps were where the music itself starts a section (Sanctuary in the Shadows starts each 23-second section with a hit), so they were kept.
**Checks:** the new `AudioCheck`: every loop and sound the game asks for has its file, a 16-bit WAV Java can read; the right music and loop from waking up, through each floor, the library, the haze, the labs and the Containment Lab, outside, Subject Zero awake and beaten, to the ending; a voice for every monster; the volume steps. All 14 checks pass (686 tests). The music, crossfades, sounds and volume were played through a virtual sound card and recorded. The real game was played the same way from the main menu into a new game, and so was the JAR.

## 2026-12-05 — Breadcrumbs, truer dialogue, a "NEXT" step on the note, new sounds and the smashed pod

**Goal:** (1) the user asked whether the monsters use breadcrumb tracking: they didn't. A monster remembered one point, where it last saw Kai, and gave up the moment it got there. (2) Make the dialogue match what the game actually does. (3) Redesign the objective note so it says what to do next. Then, added mid-way: a sound for winning a battle, the golem (the Brute) crumbling, and Test Subject X's pod glass breaking; and the other, smashed containment pod made the same size as X's.
**What happened:**
- **Breadcrumbs** (`Player.crumbs`, `Monster.update`): Kai leaves one every 16 px he walks (the last 40, forgotten when he changes room or wakes up after a loss). A chasing monster that loses sight of him goes to where it last saw him, then to the newest breadcrumb it can see from there, round corners, for up to 3 seconds (`SEARCH_TICKS`). With no breadcrumb in sight it gives up and walks home as before. Breadcrumbs in a doorway are skipped (monsters can't step into one). A monster stuck against a desk or shelf now steps sideways for a moment (`startSidestep`), like the quadrangle's trees do, instead of pushing until it gives up. `canSee` now also takes a point.
- **Dialogue** (`Story`): about 25 lines fixed against the code:
  - The intro no longer says clues take 20% off a boss: they don't any more. It now says you need them to get past the boss on most floors, and that there are ten.
  - The register said "F L O R".
  - The pods: most are whole.
  - The Floor 3 east stairs are next to the library, not "the OTHER end".
  - Kai doesn't know the Chemistry Lab yet when he tries the Containment door.
  - Floor 4 has no "janitor's keys" mechanic.
  - The Principal's office is right behind the front doors.
  - The quadrangle: Subject Zero's heap is on the path, and the trees haven't moved yet when the scene plays.
  - "Catch your breath" was mixed up with focus.
  - The retry line for the first blob (it waits on the floor, not on the ceiling).
  - The turn-clock tip.
  - The heal message only counts HP actually got back.
  - The awakening and the tentacle scene only mention "pod 2" and "the first one" if Kai read those Floor 2 pages.
  - The pod scene plays once (then one line on retries).
  - Test Subject X's before-fight line: it's already out of its pod.
  - Stale comments in `Encounters` too, and the game script is re-synced.
- **The note** (`ui/QuestTracker`, new `story/Objectives`): under the title, a red-pen "NEXT" step worked out from the game's state, floor by floor. For example: get out of Room 404; find the two pages (Rooms 402 and 403); read them to the boulder on the West Stairs; beat the Brute; take the West Stairs. Outside: fell the Oaks (N left), beat Subject Zero, walk out the south gate. When the step changes it's highlighted yellow for two seconds, like a marker pen. An unfound clue now says where it is ("??? — Room 402"). The note is a little wider (240 px).
- **Sounds** (`tools/audio/make_extra_sfx.py`, made from scratch with numpy since they aren't in the soundtrack folder): `win` (a rising bell chime over a warm swell) when any battle is won; `crumble` (rumble, thuds, falling rocks) when the Brute is beaten, and quieter when the boulder wakes; `glass` (a crack, then tinkling shards) when Test Subject X's pod bursts, in place of the old thump.
- **The smashed pod** (`tools/art/make_smashed_pod.py`): it was one small tile while Test Subject X's pod is drawn about 3 × 2¼ tiles. It's now X's own pod, the same size, emptied and smashed (jagged glass, the last of the liquid leaking out), as 3 × 3 tiles where the 'Q' was. Only its bottom row is solid.
**Problems:** a check for winning a battle (63 HP, 2 kits) failed now and then. A beaten monster can drop a random First Aid Kit (about 1 time in 5), so the check now allows for it.
**Decisions:** the breadcrumbs go no further than the room, so monsters still never chase from room to room. The objective text lives in `Story` with the rest. The battle incident-report signatures (most say "last entry") were left alone for now.
**Checks:** EncounterCheck 3c: round two corners out of sight, the Bookworm follows the trail and catches Kai. With the trail wiped it gives up where it last saw him, and the breadcrumbs reset in another room. QuestCheck: the next steps on Floor 4 and outside. All 14 checks pass.

## 2026-12-05 — Monsters notice Kai sooner, and Kai attacks by thinking

**Goal:** make the monsters' pick-up radius a bit bigger, and give Kai an attack animation: two fingers to his head, thinking.
**What happened:**
- `Monster.NOTICE_RANGE` 3 → 4 tiles (still only if it can see him), and `GIVE_UP_RANGE` 6 → 7 tiles, so there's still room between noticing him and losing sight.
- **The pose** (`tools/art/make_kai_think.py`): four frames from his own walking sprites. His hanging arm is painted out and drawn bent up: first his hand coming up, then two fingers at his temple with a small spark of light. Front on (`down_think_1/2`, with his eyes narrowed) and side on (`right_think_1/2`).
  - Word battle: while he attacks (`attackPose`), the hand comes up for the first 8 frames, then the fingers go to his temple (a thrown textbook goes straight to the second frame). Before, the battle looked for a `down_idle_attack.png` that didn't exist, so he never moved.
  - Typing race: hand up at the first letter, fingers to his temple for the rest of the word.
  - Outside: while focusing (typing words at the trees), he holds the pose on the map.
**Checks:** EncounterCheck: a Bookworm notices Kai 3.5 tiles away in the open, but not 4.5. All 14 checks pass. Screenshots taken of the pose in a word battle, a typing race and outside.

## 2026-12-05 — A better victory sound

**Goal:** the made-up chime after a battle sounded goofy and boring; find a fitting one online.
**What happened:** searched OpenGameArt and Freesound for a dark victory sting. The best fit is the **Horror Sound Effects Library** by Little Robot Sound Factory (OpenGameArt, CC-BY 3.0): its jingles were made for horror games. Two of them are used, converted by `tools/audio/make_victory_sfx.py` (48 kHz 24-bit → 44.1 kHz 16-bit stereo, at the game's loudness):
- `win.wav` ← `Jingle_Achievement_00`: one dark, heavy orchestral swell (3 s), after an ordinary monster (word battle and typing race).
- `win_boss.wav` ← `Jingle_Win_00`: four heavy beats and a long tail (6.5 s), after a floor's boss (`BattleScreen.BOSSES`).
The synthesised chime is gone from `make_extra_sfx.py` (it still makes the crumble and glass sounds).
**Decisions:** CC-BY means the game must credit the author. `src/main/resources/CREDITS.txt` does, and it ships inside the JAR. It links the OpenGameArt page rather than the author's old website, which a comment on that page says has been taken over. The `Jingle_Lose_00` from the same library could replace the defeat sound later.
**Checks:** all 14 pass.

## 2026-12-08 — Simplifying the code

**Goal:** make the code readable for someone who has done an introductory Java course, delete what the game doesn't use, and keep every feature.
**What happened:** the code was rewritten in small steps, each checked and committed on its own:
- **Plain classes only.** Records became classes with public fields; enums became `int` constants (`Line.SPEECH`, `Loot.LOOK_KEY`...); the interfaces `Backdrop` and the map underlays became a base class and plain arrays; every nested and anonymous class moved into its own file (`BattlePanel`, `Sprites`, `Items`, `Strike`, `Eruption`...). `Hunter` is an ordinary class.
- **No callbacks.** The dialogue box remembers what to do next by name ("fight", "dropBlob"...) and asks the `Director`. The menus call `Main.startGame()`, `Main.loadSlot(n)` and so on directly. A battle calls `GamePanel.battleOver(...)` when it ends.
- **One thread.** The game loop is a Swing `Timer` with the same 60-updates-a-second catch-up as before. Keys come through a `KeyListener` setting booleans. All the `synchronized`, `volatile` and concurrent queues are gone.
- **Sound with `Clip`.** Our own mixer (two threads) was replaced by Java's `Clip`; a `Channel` fades music with its own Swing `Timer`.
- **Style pass.** No lambdas, method references, streams, `Optional`, arrow switches, `instanceof` patterns, `List.of`, varargs, try-with-resources, bit tricks or chained assignments. One statement per line and one variable per declaration. The three word-wrap copies became `ui/TextWrap`.
- **Deleted:** `TypingBattle` (never opened in real play) and its backdrop, `BattleScreen`'s test harness, the no-enemies cheat, the old-save migration, `module-info.java`, `build-exe.bat`, `build-installer.bat`, `tools/`, the checks (`src/test`, `run-checks.bat`) with every method only they used, and 44 pictures nothing draws (40 tiles plus the Hollow Oak's battle poses and Kai's side-thinking frames).
- **Docs** moved out of the repository into a zip.
**Problems:** a Clip can't change volume as smoothly as the mixer did, so fades move in 90 small steps. Swapping a loop that comes back mid-fade had to keep the old track's level, or it jumped.
**Decisions:** the checks were kept as a safety net until the very end (all 676 passed after every step) and then deleted, as asked. The four `DATA STRUCTURE:` sections (linked list, stack, queue, 2D array) stayed. Tile IDs didn't move: a deleted tile leaves its number without a picture, so maps and saves still work. The game was played through under a virtual screen (menu, walking, first fight, journal, saving, pause → main menu → Load Game).
**Open issues:** sound couldn't be heard on the test machine: listen once to the music, fades and effects.

## Open issues and ideas

- ~~Redraw `down_idle`'s head to match the walk frames~~ (done: the new sprites, 2026-11-12; Down walks `walk1 → idle → walk2 → idle` again).
- ~~Make the west stairs work~~ (done: Floor 3, 2026-11-01). ~~Floor 2~~ (done: the labs, 2026-11-01). ~~Floor 1~~ (done: the ground floor, 2026-11-02). ~~The quadrangle~~ (done: 2026-11-03). Next: the last-stand gameplay.
- Hazard tiles (toxic puddles, slime) that drain health, the first real use of the HP bar.
- A way to open the sealed lab doors (the Security Keycard could open them too?).
- ~~Old unused images in `res/tiles/` (outside `Classroom2` and `Stairs`) can be deleted.~~ (done: the cleanup, 2026-11-03)
- Design the real bottom UI (art, layout, what it shows). `BottomUI` is a placeholder, apart from the health bar (done: the pixel-art bars, 2026-11-25).
- ~~Nothing changes `health` yet~~ (done: battles, 2026-11-15).
- Most of the project, including the 2026-11-03 cleanup, isn't committed to git yet; commit it so the history is safe.
- `EncounterCheck` fails about one run in four on "won: health and first aid kits carry over": winning a battle can drop a random item, and when it's a First Aid Kit the player has 3 kits, not 2. (It did this before the music; the check could take the drop into account.)
