package nightmare404.map;

import java.util.HashMap;

import nightmare404.tile.TileMap;
import nightmare404.tile.TileSet;

// The three labs on Floor 2. Each one is a single screen with the same shape as a classroom
// (side walls at columns 2 and 22, doors in the bottom wall at columns 5-6 and 18-19), so the
// hallway lines up with them exactly like it does on Floor 4. Written as character maps, like the library.
//
// The rooms tell a story without any text: in the Containment Lab one pod has been smashed from
// the inside, and a trail of slime and footprints leads out of the door towards the east stairs.
public class Lab {
    // Which lab
    public static final int PART_CHEMISTRY = 0;
    public static final int PART_BIOLOGY = 1;
    public static final int PART_CONTAINMENT = 2;


    // LEGEND
    //   ' ' void   '.' lab floor   'w' tiled wall   '_' wall base
    //   doors (bottom wall):  'D' 'd' steel lab door (left, right half)   'Z' 'z' sealed with caution tape
    //   on the wall:  'W' window  'L' lamp  'F' broken fluorescent light  'A' hazard triangle  'Y' hazard sign
    //                 'P' periodic table  'V' vent (something's eyes behind it)  'M' cracked monitor
    //                 '/' cracked wall  'X' locked bloody door  '!' handprint  'c' claw marks  '<' '>' cobwebs
    //   shelves:      '1' '2' '3' specimen shelves   '4' smashed specimen shelf   'R' reagent shelf
    //   furniture:    'm' 'u' 'n' lab bench (microscope, burner, sink - together one 3-tile bench)
    //                 'S' skeleton  'h' stool  'H' knocked-over stool  't' table  'x' boxes
    //                 'O' containment pod  'Q' the smashed pod (3 x 3 tiles, as big as Subject X's: see smashedPod)  'e' glowing eyes
    //   on the floor, walkable:  'g' slime  'G' toxic puddle  'f' bloody footprints  'i' broken glass
    //                            'r' dangling wires  '*' blood  '~' crack

    // Chemistry: three rows of lab benches with stools, reagent shelves, the periodic table.
    // Its right-hand door has been sealed.
    private static final String[] CHEMISTRY = {
        "                         ",
        "                         ",
        "                         ",
        "   wwLwwFwwwwwwwwLwww>   ",
        "   wwWwwwwwPwwAwwWwwYw   ",
        "   ___________________   ",
        "   ...................   ",
        "   .R.........r.....R.   ",
        "   ..mun..mun..mun....   ",
        "   ..h.h..H.h..h.h....   ",
        "   ......G.....~......   ",
        "   ..mun..mun..mun....   ",
        "   ..h.H..h.h..h.h....   ",
        "   ..i.........g...*..   ",
        "   R.................R   ",
        "   ...................   ",
        "   ..Dd...........Zz..   ",
        "                         ",
    };

    // Biology: specimen shelves along the wall and in the room, dissection tables, the skeleton.
    private static final String[] BIOLOGY = {
        "                         ",
        "                         ",
        "                         ",
        "   <w123wLw213wLw321ww   ",
        "   ww312wWw132wWw213!w   ",
        "   ___________________   ",
        "   ...................   ",
        "   ..S........231.312.   ",
        "   ......f............   ",
        "   ..t.t.t............   ",
        "   ..h.h.H....312.123.   ",
        "   .........g.........   ",
        "   ..t.t.t............   ",
        "   ..h.H.h....123.413.   ",
        "   ....*.....f.......i   ",
        "   ...................   ",
        "   ..Dd...........Dd..   ",
        "                         ",
    };

    // Containment: two rows of pods. One is smashed; follow the trail it left.
    private static final String[] CONTAINMENT = {
        "                         ",
        "                         ",
        "                         ",
        "   wFwwYwwFwwwAwwFw/w>   ",
        "   wMwwMww/wVwwMwwMw/w   ",
        "   ___________________   ",
        "   ....r.........r....   ",
        "   ..O.O.O.Q.O.O.O....   ",
        "   ........ig.........   ",
        "   .........gg........   ",
        "   ..O.O.O....g.O.O...   ",
        "   ............g......   ",
        "   .....x......fG.....   ",
        "   ..t.H.........f...e   ",
        "   ...............f...   ",
        "   ..*................   ",
        "   ..Zz...........Dd..   ",
        "                         ",
    };

    private static final HashMap<Character, Integer> LEGEND = legend();

    private static HashMap<Character, Integer> legend() {
        HashMap<Character, Integer> legend = new HashMap<Character, Integer>();
        legend.put('.', TileMap.EMPTY);
        legend.put('w', TileMap.EMPTY);
        legend.put('_', TileMap.EMPTY);
        legend.put('D', TileSet.LAB_DOOR_L);
        legend.put('d', TileSet.LAB_DOOR_R);
        legend.put('Z', TileSet.LAB_DOOR_SEALED_L);
        legend.put('z', TileSet.LAB_DOOR_SEALED_R);
        legend.put('W', TileSet.WINDOW);
        legend.put('L', TileSet.LAB_LAMP);
        legend.put('F', TileSet.BROKEN_LIGHT);
        legend.put('A', TileSet.HAZARD_TRIANGLE);
        legend.put('Y', TileSet.HAZARD_SIGN);
        legend.put('P', TileSet.PERIODIC_TABLE);
        legend.put('V', TileSet.VENT_EYES);
        legend.put('M', TileSet.CRACKED_MONITOR);
        legend.put('/', TileSet.CRACKED_WALL);
        legend.put('X', TileSet.LAB_DOOR_BLOODY);
        legend.put('!', TileSet.HANDPRINT);
        legend.put('c', TileSet.SCRATCHES);
        legend.put('<', TileSet.COBWEB_LEFT);
        legend.put('>', TileSet.COBWEB_RIGHT);
        legend.put('1', TileSet.SPECIMEN_SHELF_1);
        legend.put('2', TileSet.SPECIMEN_SHELF_2);
        legend.put('3', TileSet.SPECIMEN_SHELF_3);
        legend.put('4', TileSet.SPECIMEN_SHELF_BROKEN);
        legend.put('R', TileSet.REAGENT_SHELF);
        legend.put('m', TileSet.BENCH_MICROSCOPE);
        legend.put('u', TileSet.BENCH_BURNER);
        legend.put('n', TileSet.BENCH_SINK);
        legend.put('S', TileSet.SKELETON);
        legend.put('h', TileSet.STOOL);
        legend.put('H', TileSet.STOOL_FALLEN);
        legend.put('t', TileSet.LAB_TABLE);
        legend.put('x', TileSet.LAB_BOXES);
        legend.put('O', TileSet.CONTAINMENT_POD);
        legend.put('Q', TileSet.POD_BROKEN);
        legend.put('e', TileSet.GLOWING_EYES);
        legend.put('g', TileSet.SLIME);
        legend.put('G', TileSet.TOXIC_PUDDLE);
        legend.put('f', TileSet.FOOTPRINTS);
        legend.put('i', TileSet.BROKEN_GLASS);
        legend.put('r', TileSet.DANGLING_WIRES);
        legend.put('*', TileSet.BLOOD_SPLAT);
        legend.put('~', TileSet.CRACK);
        return legend;
    }

    public static TileMap build(TileSet tiles, int ts, int part) {
        TileMap map = SingleRoom.build(tiles, ts, mapFor(part), LEGEND, floorTiles());
        if (part == PART_CONTAINMENT) smashedPod(map, CONTAINMENT);
        return map;
    }

    // The smashed pod (marked 'Q'): Subject Zero's. It's as big as Test Subject X's pod, so it's 3 x 3
    // tiles, standing with the middle of its bottom row on the 'Q'.
    private static void smashedPod(TileMap map, String[] rows) {
        for (int row = 0; row < rows.length; row++) {
            int col = rows[row].indexOf('Q');
            if (col < 0) continue;
            int size = TileSet.POD_SMASHED_SIZE;
            for (int r = 0; r < size; r++) {
                for (int c = 0; c < size; c++) {
                    map.setTile(TileMap.LAYER_OBJECTS, col - 1 + c, row - size + 1 + r, TileSet.POD_SMASHED_FIRST + r * size + c);
                }
            }
        }
    }

    // The name plaque for the hallway wall in front of each lab (3 tiles: this ID and the next two)
    public static int sign(int part) {
        if (part == PART_CHEMISTRY) return TileSet.SIGN_CHEMISTRY;
        if (part == PART_BIOLOGY) return TileSet.SIGN_BIOLOGY;
        return TileSet.SIGN_CONTAINMENT;
    }

    private static String[] mapFor(int part) {
        if (part == PART_CHEMISTRY) return CHEMISTRY;
        if (part == PART_BIOLOGY) return BIOLOGY;
        return CONTAINMENT;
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

    // Tiled wall on rows 3-4, the wall base on row 5, lab floor below (two tiles mixed, like the library)
    private static int underlay(int col, int row) {
        if (row <= 4) return TileSet.LAB_WALL;
        if (row == 5) return TileSet.LAB_WALL_BASE;
        return (col * 7 + row * 3) % 5 == 0 ? TileSet.LAB_FLOOR_2 : TileSet.LAB_FLOOR_1;
    }
}
