# Makes the ground floor's three clues, the books, lying on the floor (one 32 x 32 tile each):
#   tiles/clues/1F-1.png   the Staff Handbook: a navy hardcover, a white memo sticking out of it
#   tiles/clues/1F-2.png   the attendance register: a maroon ledger with a paper label
#   tiles/clues/1F-3.png   the yearbook: a thick green hardcover with a gold 404 on it
# A clue with a picture in tiles/clues/ is drawn with it (see entity.Clue); the others are paper scraps.
# Usage: python make_clue_books.py <src/main/resources> <preview.png>
import os
import sys

from PIL import Image

res, preview = sys.argv[1:3]

K = (24, 20, 14, 255)          # Outline
PAGES = (226, 218, 196, 255)   # The edges of the pages
PAGES_DARK = (190, 180, 156, 255)
GOLD = (214, 172, 70, 255)
WHITE = (238, 236, 228, 255)

# Tiny digits for the yearbook's 404 (3 x 5 pixels each)
DIGITS = {"4": ["x.x", "x.x", "xxx", "..x", "..x"], "0": ["xxx", "x.x", "x.x", "x.x", "xxx"]}


def box(im, x0, y0, x1, y1, colour):
    for y in range(y0, y1 + 1):
        for x in range(x0, x1 + 1):
            im.putpixel((x, y), colour)


def book(left, top, w, h, thick, cover, dark, spine):
    # A closed hardcover lying flat, seen from above: its cover, the spine down the left, and the
    # edges of its pages showing along the bottom and right (thick = how many rows of pages)
    im = Image.new("RGBA", (32, 32))
    right, bottom = left + w - 1, top + h - 1
    box(im, left + 1, top + 1, right + 1, bottom + thick + 1, K)          # Outline round pages + cover
    box(im, left + 2, bottom + 1, right + 1, bottom + thick, PAGES)       # The pages, below the cover
    box(im, left + 2, bottom + thick, right + 1, bottom + thick, PAGES_DARK)
    box(im, right + 1, top + 2, right + 1, bottom + thick, PAGES)         # ...and down its right side
    box(im, left, top, right, bottom, K)                                  # The cover's outline
    box(im, left + 1, top + 1, right - 1, bottom - 1, cover)
    box(im, left + 1, top + 1, left + 2, bottom - 1, spine)
    box(im, right - 3, bottom - 3, right - 1, bottom - 1, dark)           # A worn corner
    return im


os.makedirs(f"{res}/tiles/clues", exist_ok=True)

# The Staff Handbook: navy, two gold lines for its title, the memo sticking out of the top
handbook = book(7, 10, 17, 12, 2, (40, 56, 104, 255), (28, 38, 74, 255), (20, 28, 58, 255))
box(handbook, 17, 7, 22, 11, K)
box(handbook, 18, 8, 21, 11, WHITE)
box(handbook, 19, 9, 20, 9, K)
box(handbook, 11, 13, 19, 13, GOLD)
box(handbook, 11, 15, 16, 15, GOLD)

# The attendance register: a wide maroon ledger with a paper label on it
register = book(6, 11, 20, 10, 2, (112, 30, 34, 255), (80, 20, 24, 255), (60, 14, 18, 255))
box(register, 11, 13, 20, 18, K)
box(register, 12, 14, 19, 17, PAGES)
box(register, 13, 15, 18, 15, K)
box(register, 13, 16, 16, 16, PAGES_DARK)

# The yearbook: a thick green hardcover, gold lines and a gold 404
yearbook = book(7, 8, 18, 13, 3, (36, 84, 52, 255), (24, 58, 36, 255), (16, 42, 26, 255))
box(yearbook, 11, 10, 21, 10, GOLD)
box(yearbook, 11, 18, 21, 18, GOLD)
for n, digit in enumerate("404"):
    for dy, row in enumerate(DIGITS[digit]):
        for dx, c in enumerate(row):
            if c == "x":
                yearbook.putpixel((11 + n * 4 + dx, 12 + dy), GOLD)

sheet = Image.new("RGBA", (32 * 3 + 16, 32), (60, 50, 44, 255))
for n, (name, im) in enumerate([("1F-1", handbook), ("1F-2", register), ("1F-3", yearbook)]):
    im.save(f"{res}/tiles/clues/{name}.png")
    sheet.alpha_composite(im, (n * 40, 0))
sheet.resize((sheet.width * 8, sheet.height * 8), Image.NEAREST).save(preview)
