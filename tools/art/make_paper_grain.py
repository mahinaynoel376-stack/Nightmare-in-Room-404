# Makes the grain of the old paper the notes and pages are written on (see ui.OldPaper):
#   ui/paper_grain.png   128 x 128, and it tiles without seams: aged paper, blotchy, with fibres
# Usage: python make_paper_grain.py <src/main/resources> <preview.png>
import random
import sys

from PIL import Image, ImageDraw, ImageFilter

res, preview = sys.argv[1:3]
N = 128
BASE = (224, 204, 158)
rng = random.Random(404)

# Blotches and fibres on a 3 x 3 block of the tile, blurred, then the middle cut out: whatever runs
# off one edge comes back on the other, so it tiles without seams
noise = Image.new("RGB", (N, N), BASE)
px = noise.load()
for y in range(N):
    for x in range(N):
        v = rng.randint(-9, 9)
        px[x, y] = (BASE[0] + v, BASE[1] + v, BASE[2] + v - 2)
d = ImageDraw.Draw(noise)
for _ in range(10):                      # Darker blotches, where the paper has aged unevenly
    cx, cy, r = rng.randint(0, N), rng.randint(0, N), rng.randint(10, 26)
    d.ellipse((cx - r, cy - r, cx + r, cy + r), fill=(206, 182, 134))
big = Image.new("RGB", (N * 3, N * 3))
for i in range(3):
    for j in range(3):
        big.paste(noise, (i * N, j * N))
big = big.filter(ImageFilter.GaussianBlur(6))
d = ImageDraw.Draw(big)
for _ in range(220):                     # Fibres: short faint strokes, after the blur so they stay sharp
    x, y = rng.randint(0, N * 3), rng.randint(0, N * 3)
    length = rng.randint(3, 9)
    dx = rng.choice((-1, 0, 1))
    shade = rng.randint(176, 200)
    d.line((x, y, x + length, y + dx * rng.randint(0, 3)), fill=(shade, shade - 18, shade - 52))
for _ in range(120):
    x, y = rng.randint(0, N * 3), rng.randint(0, N * 3)
    d.point((x, y), fill=(240, 226, 186))
tile = big.crop((N, N, 2 * N, 2 * N))
tile.save(f"{res}/ui/paper_grain.png")

sheet = Image.new("RGB", (N * 2, N * 2))
for i in range(2):
    for j in range(2):
        sheet.paste(tile, (i * N, j * N))
sheet.resize((N * 4, N * 4), Image.NEAREST).save(preview)
