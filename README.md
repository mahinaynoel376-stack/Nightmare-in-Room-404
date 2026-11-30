# Nightmare in Room 404

A top-down 2D horror game made with Java Swing. You start as Kai in Room 404, on the top floor of a school that's gone very wrong. From there you work your way down through the library and the labs, past the ground floor's offices, and out to the quadrangle, where the trees tear themselves out of the ground and something sleeps by the south gate.

Each floor has clues hidden in its side rooms that tell you who the bosses used to be, come with supplies, and weaken the bosses you face. Some bosses block the way down until you uncover their floor's clues, while Floor 2's locked Containment Lab holds an optional boss whose drop calms the final fight. Ordinary monsters often drop a random item when beaten (75% of the time on Normal, 50% on Hard). Find all **10 clues** for the good ending (**REMEMBERED**); miss any and you get **FORGOTTEN**. Outside, there's no battle screen: you fight on the map, typing the words over the monsters' heads.

![The quadrangle](docs/images/quadrangle/quad_ingame_bus.png)

The game opens on the main menu: **Start Game**, **Continue** (back to the game you left, or your newest save), **Load Game**, **Journal**, **Options** (the battles' turn timer, and flickering lights) and **Quit**. Choose with `W` / `S` (or arrow keys / mouse) and `Enter`.

**Difficulty:** Start Game asks for **Normal** (slower outside, fewer awakened trees and more exploding words) or **Hard** (tougher monsters and shorter timers everywhere, and the full fight outside).

**Controls:** `W` `A` `S` `D` to walk, `Shift` to run (drains stamina, which refills when walking or standing still). Walk into a door or onto the stairs to use them. `E`, `Space` or `Enter` to read on; `J` for the journal (`A` / `D` turn pages, `W` / `S` and `E` re-read a found clue, `J` or `Esc` closes it). `Esc` pauses: *Resume*, *Save* or *Main Menu*.

**Outside:** `Space` to focus (time slows), then type a monster's word to strike it; `Space` (or `Esc`) again to move. `1`–`4` use a First Aid Kit, Old Textbook, Red Pen or Hall Pass; `Backspace` drops a word.

**Saving:** *Save* on the pause menu shows three save slots; pick one to save into (a slot that already has a save asks before it's saved over). *Load Game* on the main menu loads any of them (and `X` or `Delete` deletes one), and *Continue* loads the newest, even after the game was closed. They're `save1.properties` to `save3.properties` in a `.nightmare404` folder in your home folder (`C:\Users\<you>\.nightmare404` on Windows).

**The journal:** besides this game's clues, it has a photo card of every monster across 5 pages (`4F`, `3F`, `2F`, `1F`, `Outside`): its picture once you've met it, a silhouette and "???" until then. The last page keeps every clue you've ever found and every ending you've reached. Those records are kept in `.nightmare404\records.properties` and never reset. All of this works the same from Eclipse, the JAR and the EXE.

## Running the game

You need **Java 21 or newer**.

- **In Eclipse:** open `src/main/java/nightmare404/main/Main.java`, then right-click → *Run As → Java Application*.
- **As a standalone file:** double-click `build-jar.bat`. It builds `dist/NightmareInRoom404.jar`, which you can double-click, or run with:
  ```
  java -jar dist/NightmareInRoom404.jar
  ```

## Sharing the game

- **Portable zip (no setup needed):** double-click `build-exe.bat`. After a minute it makes **`dist/NightmareInRoom404-windows.zip`** (about 27 MB). The zip contains the game and a small copy of Java, so **the people you send it to don't need to install anything**.
  1. Download the zip, right-click it → **Extract All**. Running the game from inside the zip won't work.
  2. Open the `NightmareInRoom404` folder and double-click **`NightmareInRoom404.exe`**.
  3. If Windows says *"Windows protected your PC"*, click **More info → Run anyway**. Windows shows this for any program that isn't digitally signed.
  Keep the `.exe` inside its folder: it needs the `app` and `runtime` folders next to it.
- **Single-file Windows installer:** double-click `build-installer.bat` to build **`dist/NightmareInRoom404-1.0.exe`** (about 25 MB, with a Start Menu entry, desktop shortcut and uninstaller). Requires the WiX Toolset (`dotnet tool install --global wix`).

Both Windows builds only work on Windows. Anyone on a Mac or Linux needs the JAR and Java 21 instead.

## Checking nothing broke

Double-click `run-checks.bat`. It plays through every floor without opening a window and prints `ok` or `FAIL` for each test: **13 checks, 664 tests in all**. Run it after changing the code or a map.

## What's where

```
src/main/java/nightmare404/   the game's code
    main/     Main, GamePanel, Settings, SaveGame, Records: window, loop, camera, keys, saves and persistent records
    entity/   Player, Monster, FirstBlob, SleepingBoss, Whisperer, Haze, Hunter (TreeMonster, SubjectZero, Sapling), Loot, Clue
    ui/       MainMenu, PauseMenu, LoadScreen, SaveSlots, HealthBar, BottomUI, LocationSign, SideExits, DialogueBox,
              QuestTracker, Journal, Bestiary, RecordsViewer, WakeUp, Dawn, EndingScreen, Lighting
    story/    Story (every line of text), Director (when it's shown), Line, Quest and Quests (the 10 clues)
    battle/   BattleScreen (word battles), LastStand (the fight on the map outside), TypingBattle, *Enemies and *Backdrop
    tile/     the tile engine: TileSet, TileMap, MapBuilder, Staircase
    map/      the map designs: Classroom, Hallway, Stairs, Library, Lab, Office, Ground, Quadrangle, SingleRoom
    world/    World, Floor, Room: how the places link together; Encounters: where the monsters are
src/main/resources/           player sprites, battle sprites & word lists, tiles, and UI health bars
src/test/java/nightmare404/   checks/ (run by run-checks.bat) and debug/ (tools that save previews and measure performance)
docs/                         the devlog, step-by-step guides, screenshots, and game-script.txt
tools/art/                    the Python scripts that made the tiles and sprites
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
