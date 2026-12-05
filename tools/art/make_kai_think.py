# Kai's attack pose: two fingers pressed to his temple, thinking hard (the words are his weapon).
# Made from his own walking sprites (characters/player/*.png), so he looks the same: the arm that hangs
# by his side is painted out and drawn again bent up to his head, in his jacket's and hand's colours.
#   down_think_1.png   facing you: his hand coming up
#   down_think_2.png   facing you: two fingers at his temple, eyes narrowed, a spark by his fingertips
#   right_think_1.png  side on (facing right, at the monster in the typing race): hand coming up
#   right_think_2.png  side on: two fingers at his temple, a spark
# All 32 x 64, like the walking sprites, in src/main/resources/characters/player.
# Usage: python tools/art/make_kai_think.py [preview.png]   (from the project folder)
import sys

from PIL import Image, ImageDraw

PLAYER = 'src/main/resources/characters/player/'
OUTLINE = (28, 29, 37, 255)
SLEEVE = (122, 126, 136, 255)
SLEEVE_DARK = (88, 92, 104, 255)
SLEEVE_LIGHT = (150, 154, 164, 255)
SKIN = (246, 210, 192, 255)
SKIN_DARK = (224, 168, 152, 255)
EYE_LINE = (8, 8, 12, 255)
SPARK = (255, 236, 140, 255)
SPARK_EDGE = (190, 230, 255, 255)


def outline(im, colour=OUTLINE):
    # A 1-pixel dark line round everything drawn on `im` (the art's style), on the see-through side
    out = im.copy()
    src, px = im.load(), out.load()
    for y in range(im.height):
        for x in range(im.width):
            if src[x, y][3]:
                continue
            for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                nx, ny = x + dx, y + dy
                if 0 <= nx < im.width and 0 <= ny < im.height and src[nx, ny][3]:
                    px[x, y] = colour
                    break
    return out


# An arm on its own layer: a sleeve from the shoulder to the elbow to the wrist, then the hand, with two
# fingers pointing up from it (or, if fingers_up is False, a fist half closed)
def arm(points, hand, fingers_up):
    layer = Image.new('RGBA', (32, 64))
    d = ImageDraw.Draw(layer)
    d.line(points, fill=SLEEVE, width=4, joint='curve')
    d.line([(p[0] - 1, p[1]) for p in points], fill=SLEEVE_LIGHT, width=1)    # Light along one side
    hx, hy = hand
    d.rectangle((hx - 1, hy - 1, hx + 2, hy + 2), fill=SKIN)                  # The hand
    d.line((hx - 1, hy + 2, hx + 2, hy + 2), fill=SKIN_DARK)
    if fingers_up:                                                          # Two fingers, side by side
        d.line((hx - 1, hy - 4, hx - 1, hy - 1), fill=SKIN)
        d.line((hx + 1, hy - 4, hx + 1, hy - 1), fill=SKIN)
        d.point((hx, hy - 2), fill=SKIN_DARK)
    return outline(layer)


def spark(d, x, y):
    # A little star of light: the idea arriving
    d.line((x - 2, y, x + 2, y), fill=SPARK_EDGE)
    d.line((x, y - 2, x, y + 2), fill=SPARK_EDGE)
    d.point((x, y), fill=SPARK)
    d.point((x - 1, y), fill=SPARK); d.point((x + 1, y), fill=SPARK)
    d.point((x, y - 1), fill=SPARK); d.point((x, y + 1), fill=SPARK)


# ---------------------------------------------------------------- facing you (down_idle)

def front(step):
    im = Image.open(PLAYER + 'down_idle.png').convert('RGBA')
    px = im.load()
    # Paint out his left arm (on the right of the picture): the jacket's side becomes its edge
    for y in range(25, 45):
        for x in range(21, 32):
            px[x, y] = (0, 0, 0, 0)
        px[20, y] = OUTLINE
        if px[19, y][3] == 0:
            px[19, y] = SLEEVE_DARK
    if step == 2:                                   # Eyes narrowed in thought: the eyes become dark lines
        for x in list(range(11, 14)) + list(range(19, 22)):
            px[x, 16] = EYE_LINE
            px[x, 17] = SKIN
    if step == 1:
        layer = arm([(21, 26), (27, 33), (26, 26)], (25, 23), False)        # Elbow out, hand coming up
    else:
        layer = arm([(21, 26), (28, 29), (27, 20)], (26, 16), True)         # Fingers to his temple
    im.alpha_composite(layer)
    if step == 2:
        spark(ImageDraw.Draw(im), 29, 9)
    return im


# ---------------------------------------------------------------- side on, facing right (right_idle)

def side(step):
    im = Image.open(PLAYER + 'right_idle.png').convert('RGBA')
    px = im.load()
    # Paint out the arm hanging at his side: jacket (grey) over it, and the hand gone
    for y in range(26, 46):
        for x in range(9, 18):
            if px[x, y][3] and px[x, y][:3] in ((122, 126, 136), (88, 92, 104), (246, 210, 192), (224, 168, 152)):
                px[x, y] = SLEEVE_DARK if x < 11 else SLEEVE
    if step == 1:
        layer = arm([(12, 27), (18, 34), (17, 27)], (17, 25), False)        # Elbow down, hand coming up
    else:
        layer = arm([(12, 27), (19, 31), (16, 21)], (15, 17), True)         # Fingers to his temple, behind his eye
    im.alpha_composite(layer)
    if step == 2:
        spark(ImageDraw.Draw(im), 19, 8)
    return im


frames = {'down_think_1': front(1), 'down_think_2': front(2), 'right_think_1': side(1), 'right_think_2': side(2)}
for name, im in frames.items():
    im.save(PLAYER + name + '.png')
print('Saved', ', '.join(frames), 'to', PLAYER)

if len(sys.argv) > 1:                               # Preview: the idle sprites, then the four frames, 6x
    order = [Image.open(PLAYER + 'down_idle.png').convert('RGBA'), frames['down_think_1'], frames['down_think_2'],
             Image.open(PLAYER + 'right_idle.png').convert('RGBA'), frames['right_think_1'], frames['right_think_2']]
    sheet = Image.new('RGBA', (36 * len(order), 64), (52, 56, 64, 255))
    for i, im in enumerate(order):
        sheet.alpha_composite(im, (36 * i, 0))
    sheet.resize((sheet.width * 6, sheet.height * 6), Image.NEAREST).save(sys.argv[1])
    print('Preview:', sys.argv[1])
