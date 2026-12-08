package nightmare404.map;

import java.awt.Point;
import java.util.ArrayList;
import java.util.HashMap;

import nightmare404.tile.MapBuilder;
import nightmare404.tile.TileMap;
import nightmare404.tile.TileSet;

// The quadrangle: the school's courtyard, reached through the main entrance in the middle of the ground floor.
// It's one big map, 50 x 36 tiles (the area of 2 x 2 rooms), and the camera follows the player around it.
//
// It's built for a LAST STAND: attackers break in through three locked gates in the perimeter fence,
// and three STRONGHOLDS give the player better odds:
//   1. The Wrecked Bus      - high ground. Its roof is reached only by the ladder at the back.
//   2. The Book Barricade   - a wall of library books and desks facing the south gate, with two narrow gaps.
//   3. The Cage             - the fenced basketball court: one way in, and the fence stops attackers
//                             but not bullets (see TileSet.isShootThrough).
// Its six trees aren't trees. A moment after the player comes outside they tear themselves out of the
// ground and come after them (see trees(), and TreeMonster), and when they're all down, Subject Zero
// wakes by the south gate (ZERO_COL, ZERO_ROW). They're fought on the map (see battle.LastStand): the
// strongholds matter, because strikes fly over the cover right beside you but walls and the bus stop them.
// SPAWN_GATES are where Subject Zero's saplings come in.
//
// Written as TWO character maps of the same size: GROUND (what's underfoot) and THINGS (what stands
// on it). The bus, the court's fence and the doorways are placed in code, because they're more than
// one tile or need invisible walls.
public class Quadrangle {
    public static final int WIDTH = 50;
    public static final int HEIGHT = 36;

    public static final int DOOR_COL = 23;       // The main entrance (4 wide), in the middle
    public static final int DOOR_ROW = 3;
    public static final int ZERO_COL = 24;      // Where Subject Zero sleeps: on the path up from the south gate
    public static final int ZERO_ROW = 28;
    public static final int WALKWAY_ROW = 4;                    // The walkway along the building, just outside
    private static final int BUS_COL = 8;         // Top-left of the bus
    private static final int BUS_ROW = 27;
    private static final int CAGE_LEFT = 31;
    private static final int CAGE_TOP = 21;
    private static final int CAGE_RIGHT = 46;
    private static final int CAGE_BOTTOM = 33;
    private static final int CAGE_GATE_COL = 38;                // The 2-tile gap in the court's fence (the middle of its top)

    // The locked gates in the perimeter fence (top tile of each 2-tile gate): where attackers break in
    public static final Point[] SPAWN_GATES = {new Point(0, 17), new Point(WIDTH - 1, 10), new Point(24, HEIGHT - 1)};

    // What's underfoot: '.' grass  ',' paving  ':' asphalt  'w' wall  '_' wall base  ' ' void
    private static final String[] GROUND = {
        "                                                  ",
        "wwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwww",
        "wwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwwww",
        "_______________________,,,,_______________________",
        ".,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,.",
        ".....,,................,,,,................,,.....",
        ".....,,................,,,,................,,.....",
        ".....,,................,,,,................,,.....",
        ".....,,................,,,,................,,.....",
        ".....,,................,,,,................,,.....",
        ".....,,................,,,,.........,,,,,,,,,,,,,.",
        ".....,,................,,,,.........,,,,,,,,,,,,,.",
        ".....,,................,,,,.........,,............",
        ".....,,............,,,,,,,,,,,,,,,,,,,,,..........",
        ".....,,............,,,,,,,,,,,,,,,,,,,,,..........",
        ".....,,............,,,,,,,,,,,,.......,,..........",
        ".....,,............,,,,,,,,,,,,.......,,..........",
        ".,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,.......,,..........",
        ".,,,,,,,,,,,,,,,,,,,,,,,,,,,,,,.......,,..........",
        "...................,,,,,,,,,,,,.......,,..........",
        "...................,,,,,,,,,,,,.......,,..........",
        "...................,,,,,,,,,,,,.......,,..........",
        "........................,,......::::::::::::::....",
        "........................,,......::::::::::::::....",
        "...::::::::::::::::::...,,......::::::::::::::....",
        "...::::::::::::::::::...,,......::::::::::::::....",
        "...::::::::::::::::::...,,......::::::::::::::....",
        "...::::::::::::::::::...,,......::::::::::::::....",
        "...::::::::::::::::::...,,......::::::::::::::....",
        "...::::::::::::::::::...,,......::::::::::::::....",
        "...::::::::::::::::::...,,......::::::::::::::....",
        "...::::::::::::::::::...,,......::::::::::::::....",
        "...::::::::::::::::::...,,......::::::::::::::....",
        "...::::::::::::::::::...,,........................",
        "........................,,........................",
        "..................................................",
    };

    // What stands on it (see LEGEND); '.' means nothing
    private static final String[] THINGS = {
        "..................................................",
        ".......L............L........L............L.......",
        "..W...W...W.....W................W.....W...W...W..",
        "..................................................",
        "|................................................|",
        "|.h+...h+............h+....h+............h+..h+..|",
        "|....................................T+.....f....|",
        "|...Q..Q.............................++...Q..Q...|",
        "|...q..q.................K.c.....k........q..q...|",
        "|........................D...*.b.K.........f.....|",
        "|........................Kk.KDk.Kk...............g",
        "|.T+..............................Q.....f........g",
        "|.++..............Q...............q..f...........|",
        "|...........o+....q..............................|",
        "|.............................f...s..............|",
        "|..................nB.~......Bn...............T+.|",
        "|..................+....A..f..+...............++.|",
        "g.......................a.........o+.............|",
        "g.....~.....................................o+...|",
        "|.............*.....B....f...B.....n.............|",
        "|..................................+.............|",
        "|.......o+........Q..............................|",
        "|.................q.....s.....Q..................|",
        "|....................h+...h+..q..................|",
        "|...........................................~....|",
        "|....................Q...f.......................|",
        "|...x............xx..q......T+...................|",
        "|T+...................n.....++..........*........|",
        "|++...................+.f........................|",
        "|................................................|",
        "|...............~.......s........................|",
        "|...../../*./../../......f.......................|",
        "|...t./../../../../t.T+..........................|",
        "|...../../../../../..++..........................|",
        "|................................................|",
        "|----------------------PGJP----------------------|",
    };

    // LEGEND for THINGS
    //   on the building:  'W' window  'L' lamp
    //   cover:            'x' crates  't' picnic table  'B' park bench
    //   bigger things:    'T' tree (2 x 2)  'h' bush (2 x 1)  'o' rocks (2 x 1)  'n' trash can (1 x 2):
    //                     the letter is their top-left tile, '+' marks the rest (see props)
    //   the barricade:    'K' 'k' piles of books  'D' broken desk  'c' fallen chair  'b' scattered books
    //   the fence:        '|' fence (side)  '-' fence (bottom)  'g' locked side gate (2 tall: see fences())
    //                     the main gate (the south gate): 'P' brick pillar  'G' 'J' its left and right leaves
    //   tall things:      'A' 'a' flagpole (top, bottom)  'Q' 'q' lamppost (top, bottom)
    //   on the ground:    '/' parking line  'f' footprints  's' slime  '*' blood  '~' crack
    private static final HashMap<Character, Integer> LEGEND = legend();

    private static HashMap<Character, Integer> legend() {
        HashMap<Character, Integer> legend = new HashMap<Character, Integer>();
        legend.put('.', TileMap.EMPTY);
        legend.put('W', TileSet.WINDOW);
        legend.put('L', TileSet.Q_LAMP);
        legend.put('x', TileSet.Q_BOXES);
        legend.put('t', TileSet.Q_TABLE);
        legend.put('B', TileSet.PARK_BENCH);
        legend.put('T', TileMap.EMPTY);
        legend.put('h', TileMap.EMPTY);
        legend.put('o', TileMap.EMPTY);
        legend.put('n', TileMap.EMPTY);
        legend.put('+', TileMap.EMPTY);
        legend.put('K', TileSet.BOOK_BARRICADE_1);
        legend.put('k', TileSet.BOOK_BARRICADE_2);
        legend.put('D', TileSet.DESK_BROKEN_1);
        legend.put('c', TileSet.CHAIR_FALLEN);
        legend.put('b', TileSet.SCATTERED_BOOKS);
        legend.put('|', TileSet.FENCE_V);
        legend.put('-', TileSet.FENCE_H);
        legend.put('g', TileSet.GATE_V);
        legend.put('G', TileSet.GATE_L);
        legend.put('J', TileSet.GATE_R);
        legend.put('P', TileSet.GATE_PILLAR);
        legend.put('A', TileSet.FLAGPOLE_TOP);
        legend.put('a', TileSet.FLAGPOLE_BOTTOM);
        legend.put('Q', TileSet.LAMPPOST_TOP);
        legend.put('q', TileSet.LAMPPOST_BOTTOM);
        legend.put('/', TileSet.PAINT_LINE);
        legend.put('f', TileSet.FOOTPRINTS);
        legend.put('s', TileSet.SLIME);
        legend.put('*', TileSet.BLOOD_SPLAT);
        legend.put('~', TileSet.CRACK);
        return legend;
    }

    // Things bigger than one tile. In THINGS each one is written as its top-left letter, with '+' on
    // the rest of the cells it covers; props() then fills in its tiles, in reading order from the first.

    // Where the trees are (the top-left of each 2 x 2 tree), in reading order. Every one of them is a
    // monster waiting to wake up (see Encounters and TreeMonster).
    public static ArrayList<Point> trees() {
        ArrayList<Point> trees = new ArrayList<>();
        for (int row = 0; row < HEIGHT; row++) {
            for (int col = 0; col < WIDTH; col++) {
                if (THINGS[row].charAt(col) == 'T') trees.add(new Point(col, row));
            }
        }
        return trees;
    }

    public static TileMap build(TileSet tiles, int ts) {
        MapBuilder b = new MapBuilder(WIDTH, HEIGHT);
        b.paint(THINGS, LEGEND, floorTiles());
        props(b);
        b.wallH(0, 0, WIDTH - 1);              // Stone edge along the top of the building's face
        doorway(b);
        bus(b, BUS_COL, BUS_ROW);
        cage(b);
        fences(b);
        return b.build(tiles, ts);
    }

    // The tile under every cell of the map (see underlay)
    private static int[][] floorTiles() {
        int[][] floor = new int[HEIGHT][WIDTH];
        for (int row = 0; row < HEIGHT; row++) {
            for (int col = 0; col < WIDTH; col++) {
                floor[row][col] = ground(col, row);
            }
        }
        return floor;
    }

    // What's under each tile comes from the GROUND map
    private static int ground(int col, int row) {
        char ch = GROUND[row].charAt(col);
        if (ch == '.') return Ground.grass(col, row);
        if (ch == ',') return TileSet.PAVING;
        if (ch == ':') {                                    // Asphalt, a little patchy
            if ((col * 7 + row * 3) % 5 == 0) return TileSet.Q_ASPHALT_2;
            return TileSet.Q_ASPHALT_1;
        }
        if (ch == 'w') return TileSet.Q_WALL;
        if (ch == '_') return TileSet.Q_WALL_BASE;
        if (ch == ' ') return TileSet.VOID;
        throw new IllegalArgumentException("Unknown ground character '" + ch + "' at column " + col + ", row " + row);
    }

    // The way back into the building: the main entrance, the same 4-wide doorway as on the other side,
    // between two pillars. It's a door (TileSet.doorSize knows it), so going through it follows the
    // door link back. It's the only opening in this face of the building: the boarded-up side exits
    // are inside the stairwells, round the ends of the building, out of sight from here.
    private static void doorway(MapBuilder b) {
        for (int i = 0; i < TileSet.MAIN_ENTRANCE_WIDTH; i++) {
            b.set(TileMap.LAYER_OBJECTS, DOOR_COL + i, DOOR_ROW, TileSet.MAIN_ENTRANCE_FIRST + i);
        }
        pillar(b, DOOR_COL - 1);
        pillar(b, DOOR_COL + TileSet.MAIN_ENTRANCE_WIDTH);
    }

    // A support pillar (2 tiles tall) in column col, standing on the building's face
    private static void pillar(MapBuilder b, int col) {
        b.set(TileMap.LAYER_OBJECTS, col, DOOR_ROW, TileSet.PILLAR_TOP);
        b.set(TileMap.LAYER_OBJECTS, col, DOOR_ROW + 1, TileSet.PILLAR_BOTTOM);
    }

    // Fills in the bigger things wherever THINGS has their letter: a tree is 2 x 2 tiles, a bush and
    // rocks 2 x 1, a trash can 1 x 2
    private static void props(MapBuilder b) {
        for (int row = 0; row < HEIGHT; row++) {
            for (int col = 0; col < WIDTH; col++) {
                char c = THINGS[row].charAt(col);
                if (c == 'T') prop(b, col, row, TileSet.TREE_FIRST, 2, 2);
                if (c == 'h') prop(b, col, row, TileSet.BUSH_FIRST, 2, 1);
                if (c == 'o') prop(b, col, row, TileSet.ROCKS_FIRST, 2, 1);
                if (c == 'n') prop(b, col, row, TileSet.TRASH_CAN_FIRST, 1, 2);
            }
        }
    }

    // A thing width x height tiles with its top-left at (col, row): its tiles are first, first + 1...
    private static void prop(MapBuilder b, int col, int row, int first, int width, int height) {
        for (int r = 0; r < height; r++) {
            for (int c = 0; c < width; c++) {
                b.set(TileMap.LAYER_OBJECTS, col + c, row + r, first + r * width + c);
            }
        }
    }

    // Stronghold 1: the wrecked school bus, 5 x 3 tiles with its top-left at (col, row).
    // Its roof (rows 0-1 of its first 4 columns) can be walked on. Its front (column 4) is lower and
    // solid, and so is its side (row 2), except the ladder in column 2. Invisible walls run along the
    // back and the far side of the roof. So the ONLY way onto the roof is up the ladder: a single
    // choke point.
    private static void bus(MapBuilder b, int col, int row) {
        for (int r = 0; r < TileSet.BUS_HEIGHT; r++) {
            for (int c = 0; c < TileSet.BUS_WIDTH; c++) {
                b.set(TileMap.LAYER_OBJECTS, col + c, row + r, TileSet.BUS_FIRST + r * TileSet.BUS_WIDTH + c);
            }
        }
        b.edgeWall(col, row, row + 1);                          // Back of the roof
        b.edgeWallH(row, col, col + TileSet.BUS_ROOF_WIDTH - 1);        // Far side of the roof
    }

    // Stronghold 3: the fenced basketball court. A fence all the way round with corner posts and one
    // 2-tile gap in the middle of its top; inside, the court painted on the asphalt, and a hoop at each
    // end of its long side (east and west), half way down.
    private static void cage(MapBuilder b) {
        for (int col = CAGE_LEFT; col <= CAGE_RIGHT; col++) {
            b.set(TileMap.LAYER_OBJECTS, col, CAGE_TOP, TileSet.FENCE_H);
            b.set(TileMap.LAYER_OBJECTS, col, CAGE_BOTTOM, TileSet.FENCE_H);
        }
        for (int row = CAGE_TOP; row <= CAGE_BOTTOM; row++) {
            b.set(TileMap.LAYER_OBJECTS, CAGE_LEFT, row, TileSet.FENCE_V);
            b.set(TileMap.LAYER_OBJECTS, CAGE_RIGHT, row, TileSet.FENCE_V);
        }
        b.set(TileMap.LAYER_OBJECTS, CAGE_LEFT, CAGE_TOP, TileSet.FENCE_CORNER_TL);
        b.set(TileMap.LAYER_OBJECTS, CAGE_RIGHT, CAGE_TOP, TileSet.FENCE_CORNER_TR);
        b.set(TileMap.LAYER_OBJECTS, CAGE_LEFT, CAGE_BOTTOM, TileSet.FENCE_CORNER_BL);
        b.set(TileMap.LAYER_OBJECTS, CAGE_RIGHT, CAGE_BOTTOM, TileSet.FENCE_CORNER_BR);
        b.set(TileMap.LAYER_OBJECTS, CAGE_GATE_COL, CAGE_TOP, TileMap.EMPTY);
        b.set(TileMap.LAYER_OBJECTS, CAGE_GATE_COL + 1, CAGE_TOP, TileMap.EMPTY);
        // The court: COURT_WIDTH x COURT_HEIGHT tiles, filling the inside of the fence
        for (int r = 0; r < TileSet.COURT_HEIGHT; r++) {
            for (int c = 0; c < TileSet.COURT_WIDTH; c++) {
                b.set(TileMap.LAYER_FLOOR, CAGE_LEFT + 1 + c, CAGE_TOP + 1 + r, TileSet.COURT_FIRST + r * TileSet.COURT_WIDTH + c);
            }
        }
        // The hoops: each one's pole just inside the fence, its ring out over the court, half way down
        int ring = CAGE_TOP + 1 + TileSet.COURT_HEIGHT / 2 - 1;     // The row the rings are in (up in the air)
        int west = CAGE_LEFT + 1;
        int east = CAGE_RIGHT - 1;
        b.set(TileMap.LAYER_OBJECTS, west, ring, TileSet.HOOP_W_POLE);
        b.set(TileMap.LAYER_OBJECTS, west + 1, ring, TileSet.HOOP_W_RING);
        b.set(TileMap.LAYER_OBJECTS, west, ring + 1, TileSet.HOOP_W_BASE);
        b.set(TileMap.LAYER_OBJECTS, east - 1, ring, TileSet.HOOP_E_RING);
        b.set(TileMap.LAYER_OBJECTS, east, ring, TileSet.HOOP_E_POLE);
        b.set(TileMap.LAYER_OBJECTS, east, ring + 1, TileSet.HOOP_E_BASE);
    }

    // The fence round the quadrangle: corner posts at the bottom, and the bottom half of each 2-tile
    // side gate (the map marks both its tiles 'g'; the top one stays GATE_V)
    private static void fences(MapBuilder b) {
        b.set(TileMap.LAYER_OBJECTS, 0, HEIGHT - 1, TileSet.FENCE_CORNER_BL);
        b.set(TileMap.LAYER_OBJECTS, WIDTH - 1, HEIGHT - 1, TileSet.FENCE_CORNER_BR);
        for (Point gate : SPAWN_GATES) {
            if (gate.x == 0 || gate.x == WIDTH - 1) b.set(TileMap.LAYER_OBJECTS, gate.x, gate.y + 1, TileSet.GATE_V_2);
        }
    }
}
