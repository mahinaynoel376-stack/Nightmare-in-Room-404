package nightmare404.map;

import java.util.ArrayList;
import java.util.Random;

import nightmare404.tile.MapBuilder;
import nightmare404.tile.TileMap;
import nightmare404.tile.TileSet;

// The hallway on each floor: an open corridor running along the bottom of the rooms
// (the classrooms on Floor 4, the library on Floor 3, the labs on Floor 2).
// Every hallway screen (and the hallway part of the stairs screens) uses the same rows:
//
//   rows 0-2    void (above the building)
//   row  3      top edge of the classrooms' front wall
//   rows 4-5    the front wall (windows on row 5)
//   row  6      bottom of the wall, with the classroom doors
//   rows 7-11   the corridor the player walks along
//   row  12     the railing at the edge of the corridor (solid)
//   rows 13-17  the floor below, seen over the railing (darkened, can't be reached)
//
// The screens in front of the rooms are narrower than a room (17 columns instead of 25), so the
// walk along the hallway is shorter. The rooms behind keep their full size. Columns, left to right:
//
//   |.DD..W..W..W..DD.|     | = half of the pillar between two rooms (cols 0 and 16)
//    0 2     8     13 16    doors at cols 2-3 and 13-14, windows (or a plaque) in between
//
// Every room-front screen has some clutter scattered along its corridor (see scatter), in the
// style of its floor: broken chairs and desks by the classrooms, books by the library, glass and
// slime by the labs.
public class Hallway {
    static final int CAP_ROW = 3;
    static final int WINDOW_ROW = 5;
    static final int BASE_ROW = 6;
    static final int CORRIDOR_TOP = 7;
    static final int CORRIDOR_BOTTOM = 11;
    static final int RAIL_ROW = 12;
    static final int BELOW_CAP_ROW = 13;
    static final int BELOW_BASE_ROW = 16;
    static final int BELOW_FLOOR_ROW = 17;

    // How many columns wide a room-front screen is, and its last column
    public static final int WIDTH = 17;
    private static final int LAST = WIDTH - 1;

    // The left column of each 2-tile door: where it is in the room's bottom wall (the same in every
    // classroom, lab and office), and where it's drawn on the narrower hallway screen.
    // The first door of one list matches the first of the other, and so on (see Player.goThroughDoor).
    public static final int[] ROOM_DOOR_COLS = {5, 18};
    public static final int[] HALL_DOOR_COLS = {2, 13};

    // What's scattered along each floor's corridor (see scatter): things on the floor you can walk
    // over, then bigger things that block (left against the walls)
    private static final int[] CLASSROOM_LITTER = {TileSet.CRACK, TileSet.BLOOD_SPLAT, TileSet.BROKEN_GLASS, TileSet.SCATTERED_BOOKS};
    private static final int[] CLASSROOM_JUNK = {TileSet.CHAIR_FALLEN, TileSet.CHAIR_BROKEN_1, TileSet.CHAIR_BROKEN_2, TileSet.DESK_BROKEN_1, TileSet.DESK_BROKEN_2};
    private static final int[] LIBRARY_LITTER = {TileSet.SCATTERED_BOOKS, TileSet.OPEN_BOOK, TileSet.CRACK};
    private static final int[] LIBRARY_JUNK = {TileSet.BOOK_STACK, TileSet.CHAIR_FALLEN};
    private static final int[] LAB_LITTER = {TileSet.BROKEN_GLASS, TileSet.SLIME, TileSet.CRACK};
    private static final int[] LAB_JUNK = {TileSet.RUBBLE, TileSet.CHAIR_FALLEN, TileSet.DESK_BROKEN_2};
    private static final int[] OFFICE_LITTER = {TileSet.CRACK, TileSet.BROKEN_GLASS, TileSet.BLOOD_SPLAT};
    private static final int[] OFFICE_JUNK = {TileSet.CHAIR_FALLEN, TileSet.CHAIR_BROKEN_2, TileSet.RUBBLE};

    // Where a screen sits in its floor's row of three room fronts (between the two stairwells).
    // It decides where the pillars go: ONE pillar between two rooms, standing right on the seam
    // between their screens (see seamPillars). Next to a stairwell there's no pillar, because the
    // stairwell's own wall already stands there.
    // Where a hallway screen is along the hallway
    public static final int FIRST_SCREEN = 0;
    public static final int MIDDLE_SCREEN = 1;
    public static final int LAST_SCREEN = 2;

    // The pillar between two rooms is split across the seam between their hallway screens: its left
    // strip is the right half of the left screen's last column, its right strip the left half of the
    // right screen's first column. The camera scrolls across the seam, so the halves show as one pillar.
    private static void seamPillars(MapBuilder b, int pos) {
        if (pos != FIRST_SCREEN) b.wallVLeft(TileMap.LAYER_OBJECTS, 0, CAP_ROW, BASE_ROW);     // Right half of the pillar on the left seam
        if (pos != LAST_SCREEN) b.wallVRight(TileMap.LAYER_WALLS_V, LAST, CAP_ROW, BASE_ROW);  // Left half of the pillar on the right seam
    }

    // The hallway screen in front of one classroom (Floor 4).
    // Its doors copy the classroom's bottom wall: same order, broken in the same places.
    public static TileMap outside(TileSet tiles, int ts, TileMap classroom, int pos, int[] windowCols, int[] curtainCols) {
        MapBuilder b = corridorScreen(false);
        seamPillars(b, pos);
        copyDoors(b, tiles, classroom);
        windows(b, windowCols, curtainCols, false);
        scatter(b, 400 + pos, CLASSROOM_LITTER, CLASSROOM_JUNK);
        return b.build(tiles, ts);
    }

    // The hallway screen in front of a one-screen room with a name plaque (the labs and the offices):
    // pillars between rooms, the room's doors, two windows, and the plaque in the middle of the wall.
    // ground: true on the ground floor, where the corridor looks out on grass instead of the floor below.
    private static MapBuilder namedRoomFront(TileSet tiles, TileMap room, int pos, int sign, boolean ground) {
        MapBuilder b = corridorScreen(ground);
        seamPillars(b, pos);
        copyDoors(b, tiles, room);
        windows(b, new int[] {5, 11}, new int[] {}, ground);
        for (int i = 0; i < TileSet.SIGN_WIDTH; i++) {
            b.set(TileMap.LAYER_OBJECTS, 7 + i, CAP_ROW + 1, sign + i);   // Plaque above the middle of the wall
        }
        return b;
    }

    // The hallway screen in front of one office (Floor 1, the ground floor)
    public static TileMap officeFront(TileSet tiles, int ts, TileMap office, int part, int pos) {
        MapBuilder b = namedRoomFront(tiles, office, pos, Office.sign(part), true);
        if (part == Office.PART_FACULTY) {
            b.set(TileMap.LAYER_OBJECTS, 7, 9, TileSet.BLOOD_SPLAT);
        } else if (part == Office.PART_PRINCIPAL) {
            b.set(TileMap.LAYER_OBJECTS, 12, WINDOW_ROW, TileSet.FIRE_ALARM);
            mainEntrance(b);                                      // The middle of the building
        } else if (part == Office.PART_RECORDS) {
            b.set(TileMap.LAYER_OBJECTS, 2, WINDOW_ROW, TileSet.SCRATCHES);       // Claw marks over the broken door
            b.set(TileMap.LAYER_OBJECTS, 10, 10, TileSet.CRACK);
        }
        scatter(b, 100 + part, OFFICE_LITTER, OFFICE_JUNK);
        return b.build(tiles, ts);
    }

    // The school's main entrance, in the corridor's low front wall: a doorway 4 tiles wide between
    // two support pillars, with a stone path leading out across the grass. It's a
    // door (TileSet.doorSize knows it), linked to the quadrangle by Floor.addOutside.
    public static final int ENTRANCE_COL = 6;   // Its left column: columns 6-9, the middle of the screen
    private static void mainEntrance(MapBuilder b) {
        for (int i = 0; i < TileSet.MAIN_ENTRANCE_WIDTH; i++) {
            int col = ENTRANCE_COL + i;
            b.set(TileMap.LAYER_WALLS_H, col, RAIL_ROW, TileMap.EMPTY);              // Open up the low wall here
            b.set(TileMap.LAYER_OBJECTS, col, RAIL_ROW, TileSet.MAIN_ENTRANCE_FIRST + i);
            for (int row = BELOW_CAP_ROW; row <= BELOW_FLOOR_ROW; row++) {
                b.set(TileMap.LAYER_FLOOR, col, row, (col * 3 + row) % 4 == 0 ? TileSet.G_FLOOR_2 : TileSet.G_FLOOR_1);   // The path outside
            }
        }
        for (int col : new int[] {ENTRANCE_COL - 1, ENTRANCE_COL + TileSet.MAIN_ENTRANCE_WIDTH}) {
            b.set(TileMap.LAYER_OBJECTS, col, RAIL_ROW, TileSet.PILLAR_TOP);
            b.set(TileMap.LAYER_OBJECTS, col, RAIL_ROW + 1, TileSet.PILLAR_BOTTOM);
        }
    }

    // The hallway screen in front of one lab (Floor 2): like a classroom's, plus a name plaque
    // in the middle of the wall and some signs of what happened.
    public static TileMap labFront(TileSet tiles, int ts, TileMap lab, int part, int pos) {
        MapBuilder b = namedRoomFront(tiles, lab, pos, Lab.sign(part), false);
        if (part == Lab.PART_CHEMISTRY) {
            b.set(TileMap.LAYER_OBJECTS, 13, WINDOW_ROW, TileSet.HAZARD_DECAL);  // Warning sign over the sealed door
            b.set(TileMap.LAYER_OBJECTS, 7, 9, TileSet.TOXIC_PUDDLE);
        } else if (part == Lab.PART_BIOLOGY) {
            b.set(TileMap.LAYER_OBJECTS, 12, WINDOW_ROW, TileSet.HANDPRINT);
            b.set(TileMap.LAYER_OBJECTS, 9, 10, TileSet.FOOTPRINTS);
        } else if (part == Lab.PART_CONTAINMENT) {
            b.set(TileMap.LAYER_OBJECTS, 2, WINDOW_ROW, TileSet.HAZARD_DECAL);   // Warning sign over the sealed door
            // The trail from the smashed pod carries on out of the door and along the corridor,
            // towards the collapsed east stairs
            int[][] trail = {{13, 7}, {14, 8}, {15, 9}, {16, 10}};
            for (int i = 0; i < trail.length; i++) {
                b.set(TileMap.LAYER_OBJECTS, trail[i][0], trail[i][1], i % 2 == 0 ? TileSet.FOOTPRINTS : TileSet.SLIME);
            }
        }
        scatter(b, 200 + part, LAB_LITTER, LAB_JUNK);
        return b.build(tiles, ts);
    }

    // Copies a room's doors (from its bottom wall) onto this hallway's wall, in the same order.
    // A working door also needs walkable floor under it, because the wall base is solid.
    private static void copyDoors(MapBuilder b, TileSet tiles, TileMap room) {
        for (int d = 0; d < ROOM_DOOR_COLS.length; d++) {
            for (int half = 0; half < 2; half++) {
                int id = room.tileAt(TileMap.LAYER_OBJECTS, ROOM_DOOR_COLS[d] + half, Classroom.DOOR_ROW);
                if (id == TileMap.EMPTY) continue;
                int col = HALL_DOOR_COLS[d] + half;
                b.set(TileMap.LAYER_OBJECTS, col, BASE_ROW, id);
                if (!tiles.isSolid(id)) {
                    b.set(TileMap.LAYER_FLOOR, col, BASE_ROW, TileSet.FLOOR);
                }
            }
        }
    }

    // The hallway screen in front of one third of the library (Floor 3).
    // The library is one long room, so there are no pillars between its screens (and its two ends
    // meet the stairwells, whose walls are already there). The only way in is the big double door
    // on the middle screen.
    public static TileMap libraryFront(TileSet tiles, int ts, int part) {
        MapBuilder b = corridorScreen(false);
        if (part == Library.PART_WEST) {
            windows(b, new int[] {2, 6, 10, 14}, new int[] {}, false);
            b.set(TileMap.LAYER_OBJECTS, 0, CAP_ROW + 1, TileSet.COBWEB_LEFT);
            b.set(TileMap.LAYER_OBJECTS, 5, CAP_ROW + 1, TileSet.SCRATCHES);        // Claw marks on the wall...
            b.set(TileMap.LAYER_OBJECTS, 10, 9, TileSet.BLOOD_SPLAT);               // ...and blood on the floor
        } else if (part == Library.PART_ENTRANCE) {
            b.bigDoor(6, WINDOW_ROW, TileSet.FLOOR);                        // The only way into the library
            b.set(TileMap.LAYER_OBJECTS, 7, CAP_ROW + 1, TileSet.LIBRARY_PLAQUE_L);
            b.set(TileMap.LAYER_OBJECTS, 8, CAP_ROW + 1, TileSet.LIBRARY_PLAQUE_R);
            windows(b, new int[] {3, 13}, new int[] {}, false);
            b.set(TileMap.LAYER_OBJECTS, 11, WINDOW_ROW, TileSet.HANDPRINT);        // A bloody handprint beside the door
            b.set(TileMap.LAYER_OBJECTS, 4, 10, TileSet.CRACK);
        } else if (part == Library.PART_EAST) {
            windows(b, new int[] {2, 6, 10, 14}, new int[] {}, false);
            b.set(TileMap.LAYER_OBJECTS, LAST, CAP_ROW + 1, TileSet.COBWEB_RIGHT);
            b.set(TileMap.LAYER_OBJECTS, 6, 8, TileSet.BLOOD_DRIPS);
        }
        scatter(b, 300 + part, LIBRARY_LITTER, LIBRARY_JUNK);
        return b.build(tiles, ts);
    }

    // Clutter left behind when everyone fled, scattered along the corridor: 3 things lying on the
    // floor that you can walk over (litter), and 2 bigger ones that block (junk), pushed against the
    // walls: on the corridor's top row (7) or its bottom row (11). The middle rows (8-10) stay clear,
    // so the way along is never blocked, and neither are the monsters' patrols (on rows 9-10).
    // Nothing lands on a cell that already has something, next to another piece, in front of a door
    // or just above the main entrance. The places are random but always the same for the same seed.
    private static void scatter(MapBuilder b, long seed, int[] litter, int[] junk) {
        Random random = new Random(seed);
        ArrayList<int[]> placed = new ArrayList<>();
        place(b, random, placed, litter, 3, false);
        place(b, random, placed, junk, 2, true);
    }

    private static void place(MapBuilder b, Random random, ArrayList<int[]> placed, int[] choices, int count, boolean blocks) {
        for (int tries = 0; count > 0 && tries < 500; tries++) {
            int col = 1 + random.nextInt(WIDTH - 2);
            int row;
            if (blocks) {                       // Against the top or the bottom wall
                if (random.nextBoolean()) {
                    row = CORRIDOR_TOP;
                } else {
                    row = CORRIDOR_BOTTOM;
                }
            } else {                            // Anywhere along the corridor
                row = CORRIDOR_TOP + random.nextInt(CORRIDOR_BOTTOM - CORRIDOR_TOP + 1);
            }
            if (b.get(TileMap.LAYER_OBJECTS, col, row) != TileMap.EMPTY || nextTo(placed, col, row)) continue;
            if (blocks && (col < 2 || col > LAST - 2 || inFrontOfOpening(b, col, row))) continue;
            b.set(TileMap.LAYER_OBJECTS, col, row, choices[random.nextInt(choices.length)]);
            placed.add(new int[] {col, row});
            count--;
        }
    }

    // True if (col, row) touches (or is) a cell already used
    private static boolean nextTo(ArrayList<int[]> placed, int col, int row) {
        for (int[] p : placed) {
            if (Math.abs(p[0] - col) <= 1 && Math.abs(p[1] - row) <= 1) return true;
        }
        return false;
    }

    // True if something stands in the wall right beside (col, row): a door (on the top row) or the
    // main entrance and its pillars (on the bottom row). Junk there would be in the way.
    private static boolean inFrontOfOpening(MapBuilder b, int col, int row) {
        int wallRow = row == CORRIDOR_TOP ? BASE_ROW : RAIL_ROW;
        for (int c = col - 1; c <= col + 1; c++) {
            if (b.get(TileMap.LAYER_OBJECTS, c, wallRow) != TileMap.EMPTY) return true;
        }
        return false;
    }

    // Everything every hallway screen has: the front wall, the corridor, the low wall, and what's
    // seen beyond it: the floor below (with its own doors; its real pillars come in with the view,
    // see floorBelow) on the upper floors, or grass on the ground floor. Each kind of hallway screen
    // then adds its own doors, windows and pillars on top.
    private static MapBuilder corridorScreen(boolean ground) {
        MapBuilder b = new MapBuilder(WIDTH, TileMap.ROWS);
        b.fill(TileMap.LAYER_FLOOR, 0, 0, LAST, TileMap.ROWS - 1, TileSet.VOID);

        wallFace(b, CAP_ROW, 0, LAST);
        corridor(b, 0, LAST);
        railing(b, 0, LAST);
        if (ground) {
            // Over the low wall: the quadrangle outside. Like the floor below on the upper floors, it's
            // a VIEW (World.showOutside copies the quadrangle's own tiles in, from its walkway down),
            // darkened, with plain grass standing in until then.
            outsideGrass(b, 0, LAST);
            b.shade(0, BELOW_CAP_ROW, LAST, BELOW_FLOOR_ROW);
            b.view(0, BELOW_CAP_ROW, LAST, BELOW_FLOOR_ROW, Quadrangle.WALKWAY_ROW);
            return b;
        }
        floorBelow(b, 0, LAST);

        // The floor below has its own (unreachable) doors
        for (int col : HALL_DOOR_COLS) {
            b.set(TileMap.LAYER_OBJECTS, col, BELOW_BASE_ROW, TileSet.DOOR_LEFT);
            b.set(TileMap.LAYER_OBJECTS, col + 1, BELOW_BASE_ROW, TileSet.DOOR_RIGHT);
        }
        return b;
    }

    // Ground floor: grass beyond the corridor's low wall, darker just below it where its shadow falls.
    // The low wall stays, so the player can't step out onto the grass from the corridor.
    static void outsideGrass(MapBuilder b, int col0, int col1) {
        for (int col = col0; col <= col1; col++) {
            b.set(TileMap.LAYER_FLOOR, col, BELOW_CAP_ROW, TileSet.GRASS_EDGE);
            for (int row = BELOW_CAP_ROW + 1; row <= BELOW_FLOOR_ROW; row++) {
                b.set(TileMap.LAYER_FLOOR, col, row, Ground.grass(col, row));
            }
        }
    }

    // Windows on the front wall, and (except on the ground floor) the same windows on the floor below
    private static void windows(MapBuilder b, int[] windowCols, int[] curtainCols, boolean ground) {
        for (int col : windowCols) {
            b.set(TileMap.LAYER_OBJECTS, col, WINDOW_ROW, TileSet.WINDOW);
            if (!ground) b.set(TileMap.LAYER_OBJECTS, col, BELOW_CAP_ROW + 2, TileSet.WINDOW);
        }
        for (int col : curtainCols) {
            b.set(TileMap.LAYER_OBJECTS, col, WINDOW_ROW, TileSet.WINDOW_CURTAIN);
            if (!ground) b.set(TileMap.LAYER_OBJECTS, col, BELOW_CAP_ROW + 2, TileSet.WINDOW_CURTAIN);
        }
    }

    // A wall seen from the front: a top edge strip, two rows of wall and a base row
    static void wallFace(MapBuilder b, int capRow, int col0, int col1) {
        b.fill(TileMap.LAYER_FLOOR, col0, capRow, col1, capRow, TileSet.VOID);
        b.wallH(capRow, col0, col1);
        b.fill(TileMap.LAYER_FLOOR, col0, capRow + 1, col1, capRow + 2, TileSet.WALL);
        b.fill(TileMap.LAYER_FLOOR, col0, capRow + 3, col1, capRow + 3, TileSet.WALL_BASE);
    }

    // The walkable corridor floor
    static void corridor(MapBuilder b, int col0, int col1) {
        b.fill(TileMap.LAYER_FLOOR, col0, CORRIDOR_TOP, col1, CORRIDOR_BOTTOM, TileSet.FLOOR);
    }

    // The low wall along the open side of the corridor
    static void railing(MapBuilder b, int col0, int col1) {
        b.fill(TileMap.LAYER_FLOOR, col0, RAIL_ROW, col1, RAIL_ROW, TileSet.FLOOR);
        b.wallH(RAIL_ROW, col0, col1);
    }

    // The floor below, seen over the railing, darkened. Rows 13-17 here line up with rows 3-7 of the
    // screen directly underneath (its wall, doors and the edge of its corridor), so they're a VIEW
    // of those rows: World.showFloorsBelow copies the real tiles in once every floor exists.
    // Until then (or if there's nothing below yet) a plain wall and corridor stand in.
    static void floorBelow(MapBuilder b, int col0, int col1) {
        wallFace(b, BELOW_CAP_ROW, col0, col1);
        b.fill(TileMap.LAYER_FLOOR, col0, BELOW_FLOOR_ROW, col1, BELOW_FLOOR_ROW, TileSet.FLOOR);
        b.shade(col0, BELOW_CAP_ROW, col1, BELOW_FLOOR_ROW);
        b.view(col0, BELOW_CAP_ROW, col1, BELOW_FLOOR_ROW, CAP_ROW);
    }
}
