package nightmare404.tile;

// A VIEW is an area of a map that shows part of another map: the floor below, seen over the
// hallway's railing. Rows row0..row1 (columns col0..col1) show the other map's rows from
// sourceRow0 down, in the same columns. A view is only scenery: always solid, never a door.
public class View {
    public int col0;
    public int row0;
    public int col1;
    public int row1;
    public int sourceRow0;

    public View(int col0, int row0, int col1, int row1, int sourceRow0) {
        this.col0 = col0;
        this.row0 = row0;
        this.col1 = col1;
        this.row1 = row1;
        this.sourceRow0 = sourceRow0;
    }

    public boolean contains(int col, int row) {
        return col >= col0 && col <= col1 && row >= row0 && row <= row1;
    }
}
