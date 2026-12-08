package nightmare404.map;

import java.util.HashMap;

import nightmare404.tile.TileMap;
import nightmare404.tile.TileSet;

// The three rooms on the ground floor (Floor 1): the school's offices. Each is a single screen in
// the classroom shape (see SingleRoom), drawn from a character map in the ground floor's stone palette.
// Besides the ground sheet's own furniture they use the building's standard chairs and teacher's desk,
// which have see-through backgrounds and so fit on any floor.
public class Office {
    // Which room
    public static final int PART_FACULTY = 0;
    public static final int PART_PRINCIPAL = 1;
    public static final int PART_RECORDS = 2;

    // LEGEND
    //   ' ' void   '.' stone floor   'w' wall   '_' wall base
    //   doors (bottom wall):  'D' 'd' door (left, right half)   'Z' 'z' broken door
    //   on the wall:  'W' window  'L' lamp  'X' locked bloody door  'A' fire alarm bell
    //                 '<' '>' cobwebs  '!' handprint  'm' claw marks
    //   furniture:    'K' cabinet  'k' reception counter (repeats sideways)  'b' bench  't' table  'x' boxes
    //                 'c' chair (facing right)  'C' chair (facing left)  'n' broken chair
    //                 'T' 'Y' desk (top, bottom)  'H' 'J' desk chair (top, bottom)   'e' glowing eyes
    //   on the floor, walkable:  '*' blood  '~' crack

    // Faculty Room: the teachers' desks pushed together in threes, cupboards along the wall
    private static final String[] FACULTY = {
        "                         ",
        "                         ",
        "                         ",
        "   <wKKwLwwKKwwLwwKKww   ",
        "   wwKKwWwwKKwAWwwKKw!   ",
        "   ___________________   ",
        "   ...................   ",
        "   ...................   ",
        "   ..ctC...ctC...ctC..   ",
        "   ..ctC...ctC...ctC..   ",
        "   ......*............   ",
        "   ..ctC...ntC...ct...   ",
        "   ..ctC...ctC...ctC..   ",
        "   ...................   ",
        "   x...........~.....x   ",
        "   ...................   ",
        "   ..Dd...........Zz..   ",
        "                         ",
    };

    // Principal's Office: a waiting area by the doors, the reception counter across the room
    // (with a gap to walk through), and the principal's desk behind it. A locked door leads further in.
    private static final String[] PRINCIPAL = {
        "                         ",
        "                         ",
        "                         ",
        "   wwLwwKKwwwwwKKwwLww   ",
        "   wwWwwKKwwwwwKKwwWwA   ",
        "   ___________________   ",
        "   ...................   ",
        "   .K.........cTH.....   ",
        "   .K.........cYJ.....   ",
        "   ...................   ",
        "   kkkkkk...kkkkkkkkkk   ",
        "   ...................   ",
        "   ..bb....*......bb..   ",
        "   ...................   ",
        "   ..bb.....~.....bb..   ",
        "   ...................   ",
        "   ..Dd...........Dd..   ",
        "                         ",
    };

    // Records Room: rows of filing cabinets, boxes of files, and something in the corner
    private static final String[] RECORDS = {
        "                         ",
        "                         ",
        "                         ",
        "   wwKKKwLwKKKwLwKKKw>   ",
        "   wwKKKwWwKKKwWwKKKmw   ",
        "   ___________________   ",
        "   ...................   ",
        "   .KKKKK..KKKKK..KKK.   ",
        "   ........x..........   ",
        "   .KKKKK..KKKKK..KKK.   ",
        "   ...*..............e   ",
        "   .KKKKK..KKxKK..KKK.   ",
        "   ........~..........   ",
        "   ..t.......xx.......   ",
        "   ...................   ",
        "   ...................   ",
        "   ..Zz...........Dd..   ",
        "                         ",
    };

    private static final HashMap<Character, Integer> LEGEND = legend();

    private static HashMap<Character, Integer> legend() {
        HashMap<Character, Integer> legend = new HashMap<Character, Integer>();
        legend.put('.', TileMap.EMPTY);
        legend.put('w', TileMap.EMPTY);
        legend.put('_', TileMap.EMPTY);
        legend.put('D', TileSet.DOOR_LEFT);
        legend.put('d', TileSet.DOOR_RIGHT);
        legend.put('Z', TileSet.DOOR_BROKEN_LEFT);
        legend.put('z', TileSet.DOOR_BROKEN_RIGHT);
        legend.put('W', TileSet.WINDOW);
        legend.put('L', TileSet.G_LAMP);
        legend.put('X', TileSet.G_DOOR_BLOODY);
        legend.put('A', TileSet.FIRE_ALARM);
        legend.put('<', TileSet.COBWEB_LEFT);
        legend.put('>', TileSet.COBWEB_RIGHT);
        legend.put('!', TileSet.HANDPRINT);
        legend.put('m', TileSet.SCRATCHES);
        legend.put('K', TileSet.CABINET);
        legend.put('k', TileSet.COUNTER_DESK);
        legend.put('b', TileSet.BENCH);
        legend.put('t', TileSet.G_TABLE);
        legend.put('x', TileSet.G_BOXES);
        legend.put('c', TileSet.CHAIR);
        legend.put('C', TileSet.CHAIR_L);
        legend.put('n', TileSet.CHAIR_BROKEN_1);
        legend.put('T', TileSet.TEACHER_DESK_TOP);
        legend.put('Y', TileSet.TEACHER_DESK_BOTTOM);
        legend.put('H', TileSet.TEACHER_CHAIR_TOP);
        legend.put('J', TileSet.TEACHER_CHAIR_BOTTOM);
        legend.put('e', TileSet.GLOWING_EYES);
        legend.put('*', TileSet.BLOOD_SPLAT);
        legend.put('~', TileSet.CRACK);
        return legend;
    }

    public static TileMap build(TileSet tiles, int ts, int part) {
        String[] map = RECORDS;
        if (part == PART_FACULTY) map = FACULTY;
        if (part == PART_PRINCIPAL) map = PRINCIPAL;
        return SingleRoom.build(tiles, ts, map, LEGEND, floorTiles());
    }

    // The name plaque for the hallway wall in front of each room (3 tiles: this ID and the next two)
    public static int sign(int part) {
        if (part == PART_FACULTY) return TileSet.SIGN_FACULTY;
        if (part == PART_PRINCIPAL) return TileSet.SIGN_PRINCIPAL;
        return TileSet.SIGN_RECORDS;
    }

    // The tile under every cell of the map (see underlay)
    private static int[][] floorTiles() {
        int[][] floor = new int[TileMap.ROWS][TileMap.COLS];
        for (int row = 0; row < TileMap.ROWS; row++) {
            for (int col = 0; col < TileMap.COLS; col++) {
                floor[row][col] = underlay(col, row);
            }
        }
        return floor;
    }

    // Brick wall on rows 3-4, the wall base on row 5, stone floor below (two tiles mixed)
    private static int underlay(int col, int row) {
        if (row <= 4) return TileSet.G_WALL;
        if (row == 5) return TileSet.G_WALL_BASE;
        return (col * 7 + row * 3) % 5 == 0 ? TileSet.G_FLOOR_2 : TileSet.G_FLOOR_1;
    }
}
