package nightmare404.battle;

// The items the player has found in the lockers (used during a battle, see BattlePanel.useItem)
public class Items {
    public int textbooks;
    public int redPens;
    public int hallPasses;

    public Items() {
    }

    public Items(int textbooks, int redPens, int hallPasses) {
        this.textbooks = textbooks;
        this.redPens = redPens;
        this.hallPasses = hallPasses;
    }
}
