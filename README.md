# Nightmare in Room 404

A top-down 2D horror game made with Java Swing. You start in Room 404, on the top floor of a school that's gone very wrong. From there you work your way down through the library and the labs, past the ground floor's offices, and out to the quadrangle, where the trees tear themselves out of the ground and something sleeps by the south gate.

Each floor's boss holds the key to the way down. Clues hidden in the side rooms tell you who the bosses used to be, and come with supplies. Ordinary monsters often drop a random item when beaten (75% of the time on Normal, 50% on Hard). Find all 10 clues for the good ending. Outside, there's no battle screen: you fight on the map, typing the words over the monsters' heads.

The game opens on the main menu: **Start Game**, **Continue** (back to the game you left), **Load Game**, **Journal**, **Options** (the battles' turn timer, flickering lights, and how loud the music and sounds are) and **Quit**. Choose with `W` / `S` or the mouse, and `Enter`.

**Difficulty:** Start Game asks for **Normal** (the quadrangle is slower, with fewer monsters and more exploding words) or **Hard** (tougher monsters and shorter timers everywhere, and the full fight outside).

**Controls:** `W` `A` `S` `D` to walk, `Shift` to run. Walk into a door or onto the stairs to use them. `E`, `Space` or `Enter` to read on; `J` for the journal (`Esc` closes it). `Esc` pauses: *Resume*, *Save* or *Main Menu*. In the journal, `A` / `D` turn the page.

**Outside:** `Space` to focus (time slows), then type a monster's word to strike it; `Space` again to move. `1`-`4` use a First Aid Kit, Old Textbook, Red Pen or Hall Pass; `Backspace` drops a word.

**Saving:** *Save* on the pause menu shows three save slots; pick one to save into (a slot that already has a save asks before it's saved over). *Load Game* on the main menu loads any of them (and `X` deletes one), and *Continue* loads the newest, even after the game was closed. They're `save1.properties` to `save3.properties` in a `.nightmare404` folder in your home folder (`C:\Users\<you>` on Windows).

**The journal:** besides this game's clues, it has a photo card of every monster, a page for each place (4F, 3F, 2F, 1F, Outside): its picture once you've met it, a silhouette and "???" until then. The last page keeps every clue you've ever found and every ending you've reached. Those pages are kept in `.nightmare404\records.properties` and never reset. All of this works the same from Eclipse and from the JAR.

**Music and sound:** every part of the school has its own music. *Sanctuary in the Shadows* plays on the main menu, and again at dawn and at the ending. *Eerie Silence* plays when you wake and on Floor 4, *Suspenseful Solitude* in the library, *Purgatory* on the labs' and offices' floors, *Creeping Dread* in the word battles and *Nightmare Descent* for the bosses and Subject Zero. Outside, the fight plays to the second half of *Suspenseful Solitude*. Under the music there's a clock ticking in the classrooms, the labs humming, the haze breathing on the stairs and the night outside. Every monster has a voice of its own, footsteps change with the floor, doors creak, the dialogue types out like a typewriter, and Kai's heart pounds when he's low on health. Options sets the music and the sounds from 100% down to Off.

## Running the game

You need **Java 21 or newer**.

- **In Eclipse:** open `src/main/java/nightmare404/main/Main.java`, then right-click → *Run As → Java Application*.
- **As a standalone file:** double-click `build-jar.bat`. It builds `dist/NightmareInRoom404.jar`, which you can double-click, or run with:
  ```
  java -jar dist/NightmareInRoom404.jar
  ```

## What's where

```
src/main/java/nightmare404/   the game's code
    main/     Main (the window and which screen it shows), GamePanel (the game loop, the camera, the keys),
              Settings, SaveGame, Records
    audio/    Music (which music and background loop play when), Sound (the sound effects),
              Channel (a music track that fades in and out), Audio (opens the sound files as Clips)
    entity/   Player, Monster, Loot, Clue, and the hunters outside: Hunter, TreeMonster, SubjectZero, Sapling
    ui/       MainMenu, LoadScreen, PauseMenu, HealthBar, BottomUI, DialogueBox, QuestTracker, Journal,
              EndingScreen, Lighting
    story/    Story (every line of text), Director (when it's shown), Quest and Quests (the clues)
    battle/   BattleScreen and BattlePanel (the word battles), LastStand (the fight on the map outside),
              the monsters' stats (*Enemies) and the battle backgrounds (*Backdrop)
    tile/     the tile engine: TileSet, TileMap, MapBuilder, Staircase
    map/      the map designs: Classroom, Hallway, Stairs, Library, Lab, Office, Ground, Quadrangle
    world/    World, Floor, Room: how the places link together; Encounters: where the monsters are
src/main/resources/           the sprites, the tiles, the health bars' art (ui/), and the music and sounds (audio/)
build-jar.bat                 builds dist/NightmareInRoom404.jar
```

The code is written with what an introductory Java course teaches: classes and inheritance, arrays, `ArrayList`, `HashMap` and `HashSet`, `if`/`else`, loops and the classic `switch`. The game loop is a Swing `Timer`, the keys come through a `KeyListener`, and the sound uses Java's own `Clip`.
