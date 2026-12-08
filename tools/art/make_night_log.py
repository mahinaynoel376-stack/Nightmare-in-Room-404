# Makes the janitor's night log, lying on the teacher's desk in Room 404 at the start of the game:
#   tiles/classroom/night_log.png   one 32 x 32 tile, drawn over the desk's top tile (the empty right
#                                   half of it: the desk's own books are on the left)
# A thick, grease-stained notebook with a strip of masking tape on the cover (the "NIGHT LOG" label).
# Usage: python make_night_log.py <src/main/resources> <preview.png>
import sys

from PIL import Image

res, preview = sys.argv[1:3]

# One letter per pixel: the notebook, as it lies on the desk (a little turned)
ART = [
    "................................",
    "................................",
    "................................",
    "................................",
    "................................",
    "................................",
    "................................",
    "................................",
    "................................",
    "................................",
    "................................",
    "................................",
    "................................",
    "................................",
    "................................",
    "................................",
    ".................kkkkkkkk.......",
    "................kbgggggggk......",
    "................kbggggsggkp.....",
    "................kbgggggggkp.....",
    "................kbttttttgkp.....",
    "................kbtxtxxtgkp.....",
    "................kbttttttgkp.....",
    "................kbgggggggkp.....",
    "................kbgssgggskp.....",
    "................kbsssggggkp.....",
    "................kbgsgggggkp.....",
    "................kbgggggggkp.....",
    "................kbggggsggkp.....",
    "................kkkkkkkkkkp.....",
    ".................ppppppppppk....",
    "..................kkkkkkkkkk....",
]

COLOURS = {
    "k": (24, 20, 14, 255),      # Outline
    "g": (78, 88, 56, 255),      # The cover: an old olive green
    "s": (52, 56, 36, 255),      # Grease stains on it
    "b": (44, 50, 30, 255),      # The spine
    "t": (214, 196, 146, 255),   # Masking tape
    "x": (40, 34, 26, 255),      # Marker on the tape
    "p": (226, 218, 196, 255),   # The edges of the pages
}

im = Image.new("RGBA", (32, 32))
for y, row in enumerate(ART):
    for x, c in enumerate(row):
        if c in COLOURS:
            im.putpixel((x, y), COLOURS[c])
im.save(f"{res}/tiles/classroom/night_log.png")

# The preview: on the desk, 8 times bigger
desk = Image.open(f"{res}/tiles/classroom/17_teacher_desk_top.png").convert("RGBA")
bottom = Image.open(f"{res}/tiles/classroom/18_teacher_desk_bottom.png").convert("RGBA")
both = Image.new("RGBA", (32, 64), (60, 60, 70, 255))
both.alpha_composite(desk, (0, 0))
both.alpha_composite(bottom, (0, 32))
both.alpha_composite(im, (0, 0))
both.resize((256, 512), Image.NEAREST).save(preview)
