package nightmare404.main;

import java.awt.Dimension;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;

import nightmare404.audio.Music;
import nightmare404.ui.LoadScreen;
import nightmare404.ui.MainMenu;
import nightmare404.ui.RecordsViewer;

// Opens the window on the main menu, and swaps between the menu and the game in it:
//   Start Game  a new game (dropping any game in progress)
//   Continue    back to the game in progress, just as it was left (the pause menu's Main Menu comes
//               back here); or, with no game in progress, the newest saved game (see SaveGame)
//   Load Game   the save slots: pick one to load (see LoadScreen)
//   Journal     the game in progress with its journal open; closing the journal comes back here. With no
//               game in progress, just the records (every creature, clue and ending: see RecordsViewer)
//   Options     handled by the menu itself (see Settings)
//   Quit        closes the game
// After the ending, Enter comes back to the menu with nothing left to continue.
public class Main {
    // Developing? true = no enemies: every monster starts beaten and every floor's key is in your
    // pocket, so you can walk the whole school freely. Set back to false for the real game.
    // (Or leave it false and run with the VM argument -Dnightmare.noEnemies=true.)
    public static final boolean NO_ENEMIES = false;

    private static JFrame window;
    private static MainMenu menu;
    private static GamePanel game;          // The game in progress (null before Start Game, and after the ending)

	public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::openWindow);   // Swing's windows are made on its own thread
    }

    private static void openWindow() {
        window = new JFrame("Nightmare in Room 404");
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        window.setResizable(false);

        menu = new MainMenu(Main::startGame, Main::continueGame, Main::loadGame, Main::openJournal, Main::quit);
        menu.setPreferredSize(new Dimension(32 * 25, 32 * 19));   // The game's screen: 25 x 19 tiles of 32 px (see GamePanel)
        menu.setGameInProgress(SaveGame.anyExists());   // (A saved game can be continued)
        window.setContentPane(menu);

        // Pack causes the window to be sized to fit the preferred size of the menu (the same as the game's)
        window.pack();
        window.setLocationRelativeTo(null); // Center the window
        window.setVisible(true);
        menu.requestFocusInWindow();
        Music.menu();                       // Sanctuary in the Shadows (see audio.Music)
    }

    private static void startGame() {
        if (game != null) game.stop();
        game = new GamePanel();
        if (NO_ENEMIES || Boolean.getBoolean("nightmare.noEnemies")) game.peaceful();
        game.onMenu = Main::showMenu;
        show(game);
        game.startGameThread();             // Start the game loop thread
    }

    private static void continueGame() {
        if (game == null) {                 // No game in progress: the newest saved one
            if (SaveGame.anyExists()) loadSlot(SaveGame.newest());
            return;
        }
        show(game);
        game.resume();
    }

    private static void loadGame() {
        show(new LoadScreen(Main::loadSlot, Main::showMenu));
    }

    // Loads the game saved in this slot, in place of any game in progress
    private static void loadSlot(int slot) {
        GamePanel loaded = SaveGame.load(slot);
        if (loaded == null) return;
        if (game != null) game.stop();
        game = loaded;
        game.onMenu = Main::showMenu;
        show(game);
        game.startGameThread();
    }

    private static void openJournal() {
        if (game == null) {                 // No game in progress: just the records
            show(new RecordsViewer(Main::showMenu));
            return;
        }
        game.openJournalFromMenu();
        continueGame();
    }

    // Esc in the game, or Enter after the ending (when the game is over and is dropped)
    private static void showMenu() {
        if (game != null && game.ended) {
            game.stop();
            game = null;
        }
        menu.setGameInProgress(game != null || SaveGame.anyExists());
        show(menu);
        Music.menu();
    }

    private static void show(JComponent screen) {
        window.setContentPane(screen);
        window.revalidate();
        window.repaint();
        screen.requestFocusInWindow();
    }

    private static void quit() {
        window.dispose();
        System.exit(0);
    }
}
