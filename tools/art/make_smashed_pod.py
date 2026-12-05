# The smashed containment pod in the Containment Lab: the pod Subject Zero broke out of. It's Test
# Subject X's own pod (battle/LabExperiment_pod.png), the same size, with its glass smashed out and the
# tank empty: jagged shards round the frame, the last of the green liquid at the bottom, leaking out.
#   tiles/lab/pod_smashed_0..8.png   3 x 3 tiles in reading order (96 x 96 in all), the pod standing on
#                                    the bottom row, drawn as big as Test Subject X's pod is in the game
#                                    (its 60-pixel picture blown up to 72, see SleepingBoss/Monster.BOSS_HEIGHT)
# Usage: python tools/art/make_smashed_pod.py [preview.png]   (from the project folder)
import sys

from PIL import Image

BATTLE = 'src/main/resources/battle/'
LAB = 'src/main/resources/tiles/lab/'
BOSS_HEIGHT = 72                         # How tall the boss pictures are drawn in the world

pod = Image.open(BATTLE + 'LabExperiment_pod.png').convert('RGBA')   # 71 x 60
W, H = pod.size
GLASS_X0, GLASS_X1, GLASS_Y0, GLASS_Y1 = 17, 53, 9, 49               # The tank, inside its cap and base
EDGE = (34, 120, 96, 255)               # The glass's edge
GLASS = (58, 190, 148, 255)             # Glass (and the liquid behind it)
GLINT = (205, 255, 236, 255)
EMPTY = (14, 30, 28, 255)               # Inside the empty tank
EMPTY_LIGHT = (22, 44, 40, 255)
LIQUID = (58, 190, 148, 255)
LIQUID_LIGHT = (98, 215, 170, 255)

smashed = pod.copy()
p = smashed.load()
for y in range(GLASS_Y0, GLASS_Y1 + 1):
    for x in range(W):
        if x < GLASS_X0 or x > GLASS_X1:
            p[x, y] = (0, 0, 0, 0)       # (X's tentacles reach out past the glass: there's nobody in this one)
            continue
        top_shard = 2 + (x * 7) % 6      # Jagged glass left round the frame
        side_shard = 1 + (y * 5) % 4
        if x in (GLASS_X0, GLASS_X1):
            p[x, y] = EDGE
        elif y - GLASS_Y0 < top_shard or x - GLASS_X0 < side_shard or GLASS_X1 - x < side_shard:
            p[x, y] = GLASS
        elif GLASS_Y1 - y < 3:
            p[x, y] = LIQUID_LIGHT if GLASS_Y1 - y == 2 else LIQUID   # What's left of the liquid
        else:
            p[x, y] = EMPTY_LIGHT if (x + y) % 9 == 0 else EMPTY
for x, y in ((21, 13), (27, 12), (45, 14), (19, 24), (51, 30), (20, 40)):
    p[x, y] = GLINT
for x in (26, 27, 41):                   # Liquid leaking out through the base
    for y in range(GLASS_Y1 + 1, H):
        if p[x, y][3]:
            p[x, y] = LIQUID

# As big as Test Subject X's pod in the game, standing on the bottom of a 3 x 3 tile square
zoom = BOSS_HEIGHT / H
w, h = round(W * zoom), round(H * zoom)
big = smashed.resize((w, h), Image.NEAREST)
square = Image.new('RGBA', (96, 96))
square.alpha_composite(big, ((96 - w) // 2, 96 - h))
for i in range(9):
    c, r = i % 3, i // 3
    square.crop((c * 32, r * 32, c * 32 + 32, r * 32 + 32)).save(f'{LAB}pod_smashed_{i}.png')
print('Saved pod_smashed_0..8.png to', LAB)

if len(sys.argv) > 1:                    # Preview: the smashed pod beside Test Subject X's, 4x
    sheet = Image.new('RGBA', (200, 96), (40, 44, 44, 255))
    sheet.alpha_composite(square, (0, 0))
    sheet.alpha_composite(pod.resize((w, h), Image.NEAREST), (100 + (96 - w) // 2, 96 - h))
    sheet.resize((800, 384), Image.NEAREST).save(sys.argv[1])
    print('Preview:', sys.argv[1])
