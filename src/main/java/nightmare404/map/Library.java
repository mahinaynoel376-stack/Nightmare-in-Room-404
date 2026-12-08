package nightmare404.map;

import java.util.HashMap;

import nightmare404.tile.MapBuilder;
import nightmare404.tile.TileMap;
import nightmare404.tile.TileSet;

// The library on Floor 3: one big room, three screens wide. The screens are joined (walk off the
// side of one into the next), but the camera doesn't scroll: each screen is shown on its own,
// like a classroom. The only way in or out is the big double door on the middle screen.
//
// Each screen is written as a CHARACTER MAP: 18 strings of 25 characters, one character per tile.
// The legend below (and the LEGEND map) says which tile each character means; MapBuilder.paint reads it.
// What's underneath each character (brick wall or wooden floor) depends only on its row,
// and the stone wall strips around the room are added by code, like the classrooms have.
public class Library {
    // Which part of the library
    public static final int PART_WEST = 0;
    public static final int PART_ENTRANCE = 1;
    public static final int PART_EAST = 2;

    private static final int TOP_WALL_ROW = 2;
    private static final int BOTTOM_WALL_ROW = 16;
    private static final int DOOR_COL = 10, DOOR_ROW = 15;   // The big door (4 x 2) in the bottom wall

    // LEGEND
    //   ' ' void (outside the room)    '.' wooden floor    'w' brick wall    '_' wall base
    //   'B' bookshelf   'W' window   'L' wall lamp   'X' locked bloody door
    //   'S' 'H' 'h'  blood writing: together they spell "SHHHHH"
    //   'q' 'Q'  QUIET sign (left and right half)
    //   '<' '>'  cobweb (top-left / top-right corner)   'm' claw marks   '!' bloody handprint
    //   'c' chair   't' table   'C' computer desk   'k' counter   'f' front desk   'K' card catalog
    //   'x' boxes   'n' broken bench   's' pile of books   'e' glowing eyes (watching from the dark)
    //   on the floor, walkable:  'p' papers   'o' open book   'b' scattered books
    //                            '*' blood   '%' blood drips   '~' crack

    // West: the stacks. Rows of bookshelves with narrow aisles between them.
    private static final String[] WEST = {
        "                         ",
        "                         ",
        "                         ",
        "   <wBBBwLwBBBwLwBBBwLwBB",
        "   wwBBBwWwBBBwWwBBBwWwBB",
        "   ______________________",
        "   ......................",
        "   .BBBBBB..BBBBBB..BBB..",
        "   .......s......o.......",
        "   .BBBBBB..BBBBBB..BBB..",
        "   e.......*.............",
        "   .BBBBBB..BBBBBB..BBB..",
        "   ....b.......~.........",
        "   .BBBBBB..BBnBBB..BBB..",
        "   .........p....s.......",
        "   ...%..................",
        "   ......................",
        "                         ",
    };

    // Middle: the entrance. Reading tables on the left, the librarian's desk on the right,
    // and the QUIET sign above a message written in blood.
    private static final String[] ENTRANCE = {
        "                         ",
        "                         ",
        "                         ",
        "BBBwLwBBBwwqQwwwBBBwLwBBB",
        "BBBwWwBBBwwSHhwwBBBwWwBBB",
        "_________________________",
        ".........................",
        "......o..................",
        "..ctc..ctc.....*......s..",
        ".........................",
        ".........................",
        "..ctc..ctc.......c..KK...",
        "...............Ckfk......",
        "...b...............p...xx",
        "......%..................",
        ".........................",
        ".........................",
        "                         ",
    };

    // East: the archive. Card catalogues, storage boxes, a reading corner, and something in the corner.
    private static final String[] EAST = {
        "                         ",
        "                         ",
        "                         ",
        "wwBBBwLwBBBwwmwBBBwLw>   ",
        "wwBBBwWwBBBw!wwBBBwWww   ",
        "______________________   ",
        "......................   ",
        ".KK..xx...............   ",
        "........ctc....BBBBB..   ",
        ".n....................   ",
        "........ctc....BBBBB..   ",
        "...p..................   ",
        ".....................e   ",
        "..%.....s......BBBBB..   ",
        "...........*..........   ",
        "......b...............   ",
        "......................   ",
        "                         ",
    };

    public static TileMap build(TileSet tiles, int ts, int part) {
        String[] map = EAST;
        if (part == PART_WEST) map = WEST;
        if (part == PART_ENTRANCE) map = ENTRANCE;
        MapBuilder b = new MapBuilder();
        b.fill(TileMap.LAYER_FLOOR, 0, 0, 24, 17, TileSet.VOID);
        b.paint(map, LEGEND, floorTiles());
        frame(b, part);
        if (part == PART_ENTRANCE) {
            b.bigDoor(DOOR_COL, DOOR_ROW, TileSet.LIB_FLOOR_1);
        }
        return b.build(tiles, ts);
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

    // What's under every character: brick wall on rows 3-4, the wall base on row 5, wooden floor below.
    // The floor mixes its two tiles in a scattered pattern, so it doesn't look like a grid.
    private static int underlay(int col, int row) {
        if (row <= 4) return TileSet.LIB_WALL;
        if (row == 5) return TileSet.LIB_WALL_BASE;
        return (col * 7 + row * 3) % 5 == 0 ? TileSet.LIB_FLOOR_2 : TileSet.LIB_FLOOR_1;
    }

    // The legend: which tile goes on top of each character (EMPTY = nothing on top).
    // legend.put(character, tile) pairs a character with a tile ID.
    private static final HashMap<Character, Integer> LEGEND = legend();

    private static HashMap<Character, Integer> legend() {
        HashMap<Character, Integer> legend = new HashMap<Character, Integer>();
        legend.put('.', TileMap.EMPTY);
        legend.put('w', TileMap.EMPTY);
        legend.put('_', TileMap.EMPTY);
        legend.put('B', TileSet.BOOKSHELF);
        legend.put('W', TileSet.WINDOW);
        legend.put('L', TileSet.WALL_LAMP);
        legend.put('X', TileSet.LIB_DOOR_BLOODY);
        legend.put('S', TileSet.BLOOD_WRITING_1);
        legend.put('H', TileSet.BLOOD_WRITING_2);
        legend.put('h', TileSet.BLOOD_WRITING_3);
        legend.put('q', TileSet.QUIET_SIGN_L);
        legend.put('Q', TileSet.QUIET_SIGN_R);
        legend.put('<', TileSet.COBWEB_LEFT);
        legend.put('>', TileSet.COBWEB_RIGHT);
        legend.put('m', TileSet.SCRATCHES);
        legend.put('!', TileSet.HANDPRINT);
        legend.put('c', TileSet.LIB_CHAIR);
        legend.put('t', TileSet.LIB_TABLE);
        legend.put('C', TileSet.COMPUTER_DESK);
        legend.put('k', TileSet.COUNTER);
        legend.put('f', TileSet.FRONT_DESK);
        legend.put('K', TileSet.CARD_CATALOG);
        legend.put('x', TileSet.LIB_BOXES);
        legend.put('n', TileSet.BROKEN_BENCH);
        legend.put('s', TileSet.BOOK_STACK);
        legend.put('e', TileSet.GLOWING_EYES);
        legend.put('p', TileSet.PAPERS);
        legend.put('o', TileSet.OPEN_BOOK);
        legend.put('b', TileSet.SCATTERED_BOOKS);
        legend.put('*', TileSet.BLOOD_SPLAT);
        legend.put('%', TileSet.BLOOD_DRIPS);
        legend.put('~', TileSet.CRACK);
        return legend;
    }

    // The stone frame every room in the building has: a top wall, a bottom wall, and side walls
    // at the library's two ends. Between the three screens there's no wall: it's one room.
    private static void frame(MapBuilder b, int part) {
        int first = part == PART_WEST ? 3 : 0;     // First and last columns inside the room
        int last = part == PART_EAST ? 21 : 24;
        b.wallH(TOP_WALL_ROW, first, last);
        b.wallH(BOTTOM_WALL_ROW, first, last);
        if (part == PART_WEST) {
            b.set(TileMap.LAYER_WALLS_H, 2, TOP_WALL_ROW, TileSet.WALL_CORNER_LEFT);
            b.set(TileMap.LAYER_WALLS_H, 2, BOTTOM_WALL_ROW, TileSet.WALL_CORNER_LEFT);
            b.wallVRight(TileMap.LAYER_WALLS_V, 2, TOP_WALL_ROW + 1, BOTTOM_WALL_ROW);
        }
        if (part == PART_EAST) {
            b.set(TileMap.LAYER_WALLS_H, 22, TOP_WALL_ROW, TileSet.WALL_CORNER_RIGHT);
            b.set(TileMap.LAYER_WALLS_H, 22, BOTTOM_WALL_ROW, TileSet.WALL_CORNER_RIGHT);
            b.wallVLeft(TileMap.LAYER_WALLS_V, 22, TOP_WALL_ROW + 1, BOTTOM_WALL_ROW);
        }
    }
}
