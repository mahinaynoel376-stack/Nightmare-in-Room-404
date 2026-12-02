# Nightmare in Room 404

A top-down 2D horror game made with Java Swing. You start in Room 404, on the top floor of a school that's gone very wrong. From there you work your way down through the library and the labs, past the ground floor's offices, and out to the quadrangle, where the trees tear themselves out of the ground and something sleeps by the south gate.

Each floor's boss holds the key to the way down. Clues hidden in the side rooms tell you who the bosses used to be, and come with supplies. Ordinary monsters often drop a random item when beaten (75% of the time on Normal, 50% on Hard). Find all 8 for the good ending. Outside, there's no battle screen: you fight on the map, typing the words over the monsters' heads.

![The quadrangle](docs/images/quadrangle/quad_ingame_bus.png)

The game opens on the main menu: **Start Game**, **Continue** (back to the game you left), **Journal**, **Options** (the battles' turn timer, flickering lights, and how loud the music and sounds are) and **Quit**. Choose with `W` / `S` or the mouse, and `Enter`.

**Difficulty:** Start Game asks for **Normal** (the quadrangle is slower, with fewer monsters and more exploding words) or **Hard** (tougher monsters and shorter timers everywhere, and the full fight outside).

**Controls:** `W` `A` `S` `D` to walk, `Shift` to run. Walk into a door or onto the stairs to use them. `E`, `Space` or `Enter` to read on; `J` for the journal (`Esc` closes it). `Esc` pauses: *Resume*, *Save* or *Main Menu*. In the journal, `A` / `D` turn the page.

**Saving:** *Save* on the pause menu shows three save slots; pick one to save into (a slot that already has a save asks before it's saved over). *Load Game* on the main menu loads any of them (and `X` deletes one), and *Continue* loads the newest, even after the game was closed. They're `save1.properties` to `save3.properties` in a `.nightmare404` folder in your home folder (`C:\Users\<you>` on Windows).

**The journal:** besides this game's clues, it has a photo card of every monster, a page for each place (4F, 3F, 2F, 1F, Outside): its picture once you've met it, a silhouette and "???" until then. The last page keeps every clue you've ever found and every ending you've reached. Those pages are kept in `.nightmare404\records.properties` and never reset. All of this works the same from Eclipse, the JAR and the EXE.
Outside: `Space` to focus (time slows), then type a monster's word to strike it; `Space` again to move. `1`-`4` use a First Aid Kit, Old Textbook, Red Pen or Hall Pass; `Backspace` drops a word.

**Music and sound:** every part of the school has its own music. *Sanctuary in the Shadows* plays on the main menu, and again at dawn and at the ending. *Eerie Silence* plays when you wake and on Floor 4, *Suspenseful Solitude* in the library, *Purgatory* on the labs' and offices' floors, *Creeping Dread* in the word battles and *Nightmare Descent* for the bosses and Subject Zero. Outside, the fight plays to the second half of *Suspenseful Solitude*. Under the music there's a clock ticking in the classrooms, the labs humming, the haze breathing on the stairs and the night outside. Every monster has a voice of its own, footsteps change with the floor, doors creak, the dialogue types out like a typewriter, and Kai's heart pounds when he's low on health. Options sets the music and the sounds from 100% down to Off.

## Running the game

You need **Java 21 or newer**.

- **In Eclipse:** open `src/main/java/nightmare404/main/Main.java`, then right-click → *Run As → Java Application*.
- **As a standalone file:** double-click `build-jar.bat`. It builds `dist/NightmareInRoom404.jar`, which you can double-click, or run with:
  ```
  java -jar dist/NightmareInRoom404.jar
  ```

## Sharing the game

Double-click `build-exe.bat`. After a minute it makes **`dist/NightmareInRoom404-windows.zip`** (about 60 MB, most of it the music). The zip contains the game and a small copy of Java, so **the people you send it to don't need to install anything**.

Upload the zip to Google Drive (share it as *Anyone with the link*) or attach it to a GitHub Release, then send the link. To play:

1. Download the zip, right-click it → **Extract All**. Running the game from inside the zip won't work.
2. Open the `NightmareInRoom404` folder and double-click **`NightmareInRoom404.exe`**.
3. If Windows says *"Windows protected your PC"*, click **More info → Run anyway**. Windows shows this for any program that isn't digitally signed.

Keep the `.exe` inside its folder: it needs the `app` and `runtime` folders next to it. The zip only works on Windows. Anyone on a Mac needs the JAR and Java 21 instead.

## Checking nothing broke

Double-click `run-checks.bat`. It plays through every floor without opening a window and prints `ok` or `FAIL` for each test: 14 checks, 686 tests in all. Run it after changing the code or a map.

## What's where

```
src/main/java/nightmare404/   the game's code
    main/     Main, GamePanel, Settings: the window and the main menu, the game loop, the camera, the keys
    audio/    Music (which music and background loop play when), Sound (the sound effects), and the mixer under them
    entity/   Player, Monster, Loot, Clue, and the hunters outside: TreeMonster, SubjectZero, Sapling
    ui/       MainMenu, HealthBar, BottomUI, DialogueBox, QuestTracker, Journal, EndingScreen, Lighting
    story/    Story (every line of text), Director (when it's shown), Quest and Quests (the clues)
    battle/   the word battles, the typing race, and LastStand (the fight on the map outside)
    tile/     the tile engine: TileSet, TileMap, MapBuilder, Staircase
    map/      the map designs: Classroom, Hallway, Stairs, Library, Lab, Office, Ground, Quadrangle
    world/    World, Floor, Room: how the places link together; Encounters: where the monsters are
src/main/resources/           the sprites, the tiles, the health bars' art (ui/), and the music and sounds (audio/)
src/test/java/nightmare404/   checks/ (run by run-checks.bat) and debug/ (tools that save pictures)
docs/                         the devlog and the step-by-step guides
tools/art/                    the Python scripts that made the tiles
tools/audio/                  the Python script that made the music loops and sounds from the soundtrack folder
```

The [project structure guide](docs/project-structure-guide.md) explains each part.

## The guides

Written step by step, for a beginner, in the order the game was built:

1. [Floor 4 and the hallway](docs/hallway-guide.md): the classrooms, the hallway, and the world as a linked list
2. [Floor 3 and the library](docs/floor3-library-guide.md): working stairs, and a three-screen room behind a big double door
3. [Floor 2 and the labs](docs/floor2-lab-guide.md)
4. [Floor 1, the ground floor](docs/floor1-ground-guide.md): the offices, the grass and the exits
5. [The view over the railing](docs/railing-view-guide.md): showing the real floor below
6. [The quadrangle](docs/quadrangle-guide.md): one big map, a 2D camera, and three strongholds for the last stand
7. [The project structure](docs/project-structure-guide.md): how the project is organised, and why

The [devlog](docs/devlog.md) records every session: what was built, what went wrong and why each decision was made.
