package nightmare404.map;

import java.awt.Point;
import java.awt.Rectangle;

import nightmare404.tile.MapBuilder;
import nightmare404.tile.Staircase;
import nightmare404.tile.TileMap;
import nightmare404.tile.TileSet;

// The stairwells at the two ends of each floor's hallway. Each one is a single screen, as wide as
// the hallway screens in front of the rooms (Hallway.WIDTH = 17 columns). The hallway comes in from
// one side (with its railing and the floor below), then opens into a walled stairwell. The stairwell
// rises higher than the hallway (its back wall starts at row 1, not 3), which leaves floor behind
// the staircase, so the staircase stands in the room as a box:
//
//   rows 1-4    the stairwell's back wall
//   rows 5-15   its floor (the corridor runs through rows 7-11)
//   row  6      the staircase's back balustrade
//   rows 7-8    the landings
//   rows 9-13   two flights of steps, 2 tiles wide each, with a divider between them
//
// West stairs, columns:  0 void | 1 outer wall | 2-12 stairwell (staircase 4-10) | 13 pillar | 14-16 hallway
// East stairs: the mirror image (hallway 0-2, pillar 3, stairwell 4-14 with the staircase at 6-12, outer wall 15).
// The staircase is 7 columns: a balustrade, the down flight (2), a divider, the up flight (2), a balustrade.
//
// The LEFT flight goes down a floor and the RIGHT flight goes up (see Staircase), at both ends.
// Each flight is one of:
//   OPEN       it works
//   BLOCKED    there's no floor that way (nothing above the top floor, no basement): rubble on its bottom step
//   COLLAPSED  it has caved in: holes and broken steps, so it can't be climbed
// One flight joins two floors, so a flight that has collapsed is collapsed from both ends.
// World decides which flights work (the way down alternates between the two ends of the building).
public class Stairs {
    // Which end of the hallway the stairs are at
    public static final int WEST_SIDE = 0;
    public static final int EAST_SIDE = 1;
    // What a flight of stairs is like
    public static final int FLIGHT_OPEN = 0;        // It can be used
    public static final int FLIGHT_BLOCKED = 1;     // Something's in the way
    public static final int FLIGHT_COLLAPSED = 2;   // It's fallen in

    private static final int LAST = Hallway.WIDTH - 1;   // The last column (16)
    private static final int BOTTOM_WALL_ROW = 16;
    private static final int LANDING_TOP = 7;
    private static final int TOWER_CAP = 1;              // Top edge of the stairwell's back wall (the hallway's is row 3)
    private static final int FLIGHT_TOP = 9;
    private static final int FLIGHT_BOTTOM = 13;

    // A stairwell on an upper floor (the floor below is seen over the hallway's railing).
    // wallSign: tile IDs of a sign to hang on the back wall above the stairs, left to right (NO_SIGN for none).
    // The "..." means you can pass any number of them, or none.
    public static final int[] NO_SIGN = {};   // (No sign on the wall)

    public static TileMap build(TileSet tiles, int ts, int side, int down, int up, int[] wallSign) {
        return builder(ts, side, down, up, false, wallSign).build(tiles, ts);
    }

    // A ground-floor stairwell: no basement (the down flight is BLOCKED), the hallway's open side
    // looks out on grass, and there's a boarded-up exit in the middle of the stairwell's bottom wall,
    // right below the staircase (column 7 on the west, 9 on the east).
    // On the east side, a trail of footprints and slime leads from the stairs to the exit: whatever
    // escaped upstairs came down here and tried to get out.
    public static TileMap ground(TileSet tiles, int ts, int side, int up) {
        MapBuilder b = builder(ts, side, FLIGHT_BLOCKED, up, true, NO_SIGN);
        Ground.grassWhereVoid(b, Hallway.CAP_ROW + 1, new Rectangle());   // Nothing inside the building is void
        Ground.boardedExit(b, exitMiddle(side), BOTTOM_WALL_ROW);
        if (side == EAST_SIDE) {
            int[][] trail = {{7, 14}, {8, 14}, {8, 15}, {9, 15}};
            for (int i = 0; i < trail.length; i++) {
                b.set(TileMap.LAYER_OBJECTS, trail[i][0], trail[i][1], i % 2 == 0 ? TileSet.FOOTPRINTS : TileSet.SLIME);
            }
        }
        return b.build(tiles, ts);
    }

    // The column a west-side column ends up in: the same on the west, mirrored on the east
    private static int mirror(int side, int westCol) {
        return side == WEST_SIDE ? westCol : LAST - westCol;
    }

    // The middle of the stairwell (and of its staircase): column 7 on the west, 9 on the east
    public static int exitMiddle(int side) {
        return mirror(side, 7);
    }

    // The down flight's left column: 5 on the west (staircase 4-10), 7 on the east (staircase 6-12)
    private static int staircaseLeft(int side) {
        return side == WEST_SIDE ? 5 : LAST - 9;
    }

    private static MapBuilder builder(int ts, int side, int down, int up, boolean ground, int[] wallSign) {
        boolean west = side == WEST_SIDE;
        int outerWall = mirror(side, 1);     // The end of the building
        int innerWall = mirror(side, 13);    // Where the hallway meets the stairwell
        int leftWall = Math.min(outerWall, innerWall);
        int rightWall = Math.max(outerWall, innerWall);
        // The columns of the hallway part, of the inside of the building, and of the wall's face:
        // all to the right of the stairwell on the west side, to its left on the east side
        int hall0 = 0;
        int hall1 = innerWall - 1;
        int inside0 = 0;
        int inside1 = outerWall - 1;
        int face0 = 0;
        int face1 = innerWall;
        if (west) {
            hall0 = innerWall + 1;
            hall1 = LAST;
            inside0 = outerWall + 1;
            inside1 = LAST;
            face0 = innerWall;
            face1 = LAST;
        }

        MapBuilder b = new MapBuilder(Hallway.WIDTH, TileMap.ROWS);
        b.fill(TileMap.LAYER_FLOOR, 0, 0, LAST, TileMap.ROWS - 1, TileSet.VOID);

        // The hallway part keeps the hallway's wall (rows 3-6); the stairwell's back wall is higher
        // (rows 1-4), with floor in front of it (rows 5-6). The corridor runs through both.
        int well0 = leftWall + 1;     // The stairwell's own columns
        int well1 = rightWall - 1;
        Hallway.wallFace(b, Hallway.CAP_ROW, face0, face1);
        Hallway.wallFace(b, TOWER_CAP, well0, well1);
        b.fill(TileMap.LAYER_FLOOR, well0, TOWER_CAP + 4, well1, Hallway.CORRIDOR_TOP - 1, TileSet.FLOOR);
        Hallway.corridor(b, inside0, inside1);
        Hallway.railing(b, hall0, hall1);
        if (!ground) Hallway.floorBelow(b, hall0, hall1);   // On the ground floor there's grass there instead
        // Where the hallway meets the stairwell: a pillar, carried up to the stairwell's higher wall
        b.pillar(innerWall, Hallway.CAP_ROW, Hallway.BASE_ROW);
        if (west) {
            b.wallVLeft(TileMap.LAYER_OBJECTS, innerWall, TOWER_CAP + 1, Hallway.CAP_ROW - 1);
            b.set(TileMap.LAYER_WALLS_H, innerWall, TOWER_CAP, TileSet.WALL_CORNER_RIGHT);
        } else {
            b.wallVRight(TileMap.LAYER_WALLS_V, innerWall, TOWER_CAP + 1, Hallway.CAP_ROW - 1);
            b.set(TileMap.LAYER_WALLS_H, innerWall, TOWER_CAP, TileSet.WALL_CORNER_LEFT);
        }
        // The stairwell's inner wall, below the corridor
        if (west) {
            b.wallVLeft(TileMap.LAYER_WALLS_V, innerWall, Hallway.RAIL_ROW, BOTTOM_WALL_ROW);
        } else {
            b.wallVRight(TileMap.LAYER_WALLS_V, innerWall, Hallway.RAIL_ROW, BOTTOM_WALL_ROW);
        }

        stairwellWalls(b, leftWall, rightWall, west);
        b.set(TileMap.LAYER_OBJECTS, mirror(side, 3), TOWER_CAP + 2, TileSet.WINDOW);
        b.set(TileMap.LAYER_OBJECTS, mirror(side, 11), TOWER_CAP + 2, TileSet.WINDOW_CURTAIN);

        int left = staircaseLeft(side);
        staircase(b, left);

        // Where the stairs take you: the half of the landing above each flight. A flight that
        // doesn't work has no zone (null), so it can never take you anywhere.
        Rectangle downZone = down == FLIGHT_OPEN ? new Rectangle(left * ts, LANDING_TOP * ts, 2 * ts, 2 * ts) : null;
        Rectangle upZone = up == FLIGHT_OPEN ? new Rectangle((left + 3) * ts, LANDING_TOP * ts, 2 * ts, 2 * ts) : null;
        b.staircase(new Staircase(downZone, upZone, foot(left, ts), foot(left + 3, ts)));

        flight(b, left, down);
        flight(b, left + 3, up);
        if (down != FLIGHT_OPEN && up != FLIGHT_OPEN) {
            debris(b, left);   // Neither flight works: the whole stairwell is a ruin
        }
        for (int i = 0; i < wallSign.length; i++) {
            b.set(TileMap.LAYER_OBJECTS, left + 1 + i, TOWER_CAP + 1, wallSign[i]);   // Centred above the staircase
        }
        return b;
    }

    // Where the player stands (x, y in pixels) at the bottom of the flight starting at column col:
    // centred on its 2 columns, on the floor row just below the last step
    private static Point foot(int col, int ts) {
        return new Point((col + 1) * ts - ts / 2, (FLIGHT_BOTTOM + 1) * ts);
    }

    // Makes the flight starting at column col match its state
    private static void flight(MapBuilder b, int col, int state) {
        if (state == FLIGHT_OPEN) {
            // (Nothing to do)
        } else if (state == FLIGHT_BLOCKED) {
            // Rubble across the bottom step: the only way onto a flight, so it can't be used
            b.set(TileMap.LAYER_OBJECTS, col, FLIGHT_BOTTOM, TileSet.RUBBLE);
            b.set(TileMap.LAYER_OBJECTS, col + 1, FLIGHT_BOTTOM, TileSet.RUBBLE);
        } else if (state == FLIGHT_COLLAPSED) {
            // Caved in: holes right across it, broken steps, and rubble on the bottom step.
            // The holes and cracks are see-through overlays, drawn over the staircase's own steps.
            b.set(TileMap.LAYER_OBJECTS, col + 1, FLIGHT_TOP, TileSet.STAIR_STEP_BROKEN);
            b.set(TileMap.LAYER_OBJECTS, col, 10, TileSet.STAIR_HOLE);
            b.set(TileMap.LAYER_OBJECTS, col + 1, 10, TileSet.STAIR_STEP_BROKEN);
            b.set(TileMap.LAYER_OBJECTS, col, 11, TileSet.STAIR_HOLE);
            b.set(TileMap.LAYER_OBJECTS, col + 1, 11, TileSet.STAIR_HOLE);
            b.set(TileMap.LAYER_OBJECTS, col + 1, 12, TileSet.STAIR_HOLE);
            b.set(TileMap.LAYER_OBJECTS, col, FLIGHT_BOTTOM, TileSet.STAIR_STEP_BROKEN);
            b.set(TileMap.LAYER_OBJECTS, col + 1, FLIGHT_BOTTOM, TileSet.RUBBLE);
        }
    }

    // Rubble scattered over the landing, the steps and the stairwell floor (rubble is solid).
    // Positions are relative to the staircase, and keep a way clear around it (to the ground floor's exit).
    private static void debris(MapBuilder b, int left) {
        int[][] rubble = {{1, 7}, {3, 8}, {0, 9}, {4, 13}, {-2, 10}, {6, 12}, {6, 9}, {-3, 15}, {5, 15}};
        for (int[] cell : rubble) {
            b.set(TileMap.LAYER_OBJECTS, left + cell[0], cell[1], TileSet.RUBBLE);
        }
    }

    // Floor below the corridor, the bottom wall and the outer side wall of a stairwell
    // that spans columns leftWall to rightWall (both are wall columns).
    // outerWallOnLeft: true if the end of the building is on the left (west stairs), false if on the right
    private static void stairwellWalls(MapBuilder b, int leftWall, int rightWall, boolean outerWallOnLeft) {
        b.fill(TileMap.LAYER_FLOOR, leftWall + 1, Hallway.RAIL_ROW, rightWall - 1, BOTTOM_WALL_ROW, TileSet.FLOOR);
        b.wallH(BOTTOM_WALL_ROW, leftWall + 1, rightWall - 1);
        b.set(TileMap.LAYER_WALLS_H, leftWall, BOTTOM_WALL_ROW, TileSet.WALL_CORNER_LEFT);
        b.set(TileMap.LAYER_WALLS_H, rightWall, BOTTOM_WALL_ROW, TileSet.WALL_CORNER_RIGHT);

        // The outer wall at the end of the building, from the top edge down to the bottom wall
        if (outerWallOnLeft) {
            b.set(TileMap.LAYER_WALLS_H, leftWall, TOWER_CAP, TileSet.WALL_CORNER_LEFT);
            b.wallVRight(TileMap.LAYER_WALLS_V, leftWall, TOWER_CAP + 1, BOTTOM_WALL_ROW);
        } else {
            b.set(TileMap.LAYER_WALLS_H, rightWall, TOWER_CAP, TileSet.WALL_CORNER_RIGHT);
            b.wallVLeft(TileMap.LAYER_WALLS_V, rightWall, TOWER_CAP + 1, BOTTOM_WALL_ROW);
        }
    }

    // The staircase: one 7 x 8 picture (TileSet.STAIRCASE_FIRST), a box from the column left of the
    // down flight to the column right of the up flight: its back balustrade (row 6), the landings
    // (rows 7-8) and the flights (rows 9-13):
    //
    //   [               back balustrade                                 ]
    //   [balustrade][down flight: a pit][divider][up flight: rising][balustrade]
    //
    // The balustrades and the divider are solid, so the stairs can only be entered from one end:
    // the bottom of the flights. left = the down flight's left column
    private static void staircase(MapBuilder b, int left) {
        for (int row = 0; row < TileSet.STAIRCASE_HEIGHT; row++) {
            for (int col = 0; col < TileSet.STAIRCASE_WIDTH; col++) {
                b.set(TileMap.LAYER_FLOOR, left - 1 + col, LANDING_TOP - 1 + row, TileSet.STAIRCASE_FIRST + row * TileSet.STAIRCASE_WIDTH + col);
            }
        }
    }
}
