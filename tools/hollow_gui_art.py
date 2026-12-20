"""Pixel-art window backgrounds for the Hollow Merchant (drawn through a font glyph over the chest GUI).

Writes hollow_gui/main.png (176x222, the 6-row chest) and hollow_gui/small.png (176x168, the 3-row chest).
Slot interiors that show an item are left transparent so the item and the hover highlight show through.
"""
import math, os, random, sys
# Needs: pip install pillow
from PIL import Image, ImageDraw

HERE = os.path.dirname(os.path.abspath(__file__))
OUT = os.path.join(HERE, "hollow_gui")
os.makedirs(OUT, exist_ok=True)

VOID, VOID2, DEEP, PURP, VIOL, GLOW = (14, 9, 22), (20, 13, 31), (36, 22, 54), (74, 42, 110), (150, 92, 230), (205, 160, 255)
GOLD, GOLD_D, GOLD_L = (214, 168, 70), (140, 100, 36), (250, 215, 120)

# tiny 3x5 pixel font for labels
F = {
 'A': "010101111101101", 'B': "110101110101110", 'C': "011100100100011", 'D': "110101101101110", 'E': "111100110100111",
 'G': "011100101101011", 'H': "101101111101101", 'I': "111010010010111", 'K': "101101110101101", 'L': "100100100100111",
 'M': "101111111101101", 'N': "110101101101101", 'O': "010101101101010", 'R': "110101110101101", 'S': "011100010001110",
 'T': "111010010010010", 'U': "101101101101111", 'W': "101101111111101", 'Y': "101101010010010", 'F': "111100110100100",
 'P': "110101110100100", 'V': "101101101101010", ' ': "000000000000000", '.': "000000000000010",
}


def text(d, x, y, s, col):
    for ch in s:
        g = F.get(ch, F[' '])
        for i, bit in enumerate(g):
            if bit == '1': d.point((x + i % 3, y + i // 3), fill=col)
        x += 4


def text_w(s): return len(s) * 4 - 1


def slot_xy(c, r, top=17): return 7 + c * 18, top + r * 18


def base(w, h, seed):
    random.seed(seed)
    img = Image.new("RGBA", (w, h), VOID + (255,))
    d = ImageDraw.Draw(img)
    for y in range(h):                       # faint vertical gradient toward the centre
        for x in range(w):
            t = 1 - min(1, math.hypot((x - w / 2) / (w / 2), (y - h / 2) / (h / 1.6)))
            c = tuple(int(VOID[i] + (VOID2[i] - VOID[i]) * t) for i in range(3))
            img.putpixel((x, y), c + (255,))
    for _ in range(w * h // 90):            # motes of light in the dark
        x, y = random.randrange(4, w - 4), random.randrange(4, h - 4)
        img.putpixel((x, y), (PURP if random.random() < 0.8 else VIOL) + (255,))
    # outer frame: gold trim like his hood, dark inner line
    d.rectangle([0, 0, w - 1, h - 1], outline=GOLD_D)
    d.rectangle([1, 1, w - 2, h - 2], outline=GOLD)
    d.rectangle([2, 2, w - 3, h - 3], outline=GOLD_D)
    d.rectangle([3, 3, w - 4, h - 4], outline=(6, 3, 10))
    for cx, cy in ((2, 2), (w - 3, 2), (2, h - 3), (w - 3, h - 3)):   # corner sigils
        diamond(d, cx, cy, 3, GOLD, VIOL)
    return img, d


def diamond(d, cx, cy, r, edge, core):
    for dy in range(-r, r + 1):
        span = r - abs(dy)
        for dx in range(-span, span + 1):
            d.point((cx + dx, cy + dy), fill=edge if abs(dx) + abs(dy) >= r - 1 else core)


def slot(img, d, c, r, top=17, style="plain"):
    x, y = slot_xy(c, r, top)
    frame = {"plain": (PURP, DEEP), "gold": (GOLD, GOLD_D), "green": ((90, 200, 90), (30, 80, 30)), "red": ((220, 70, 70), (90, 20, 20))}[style]
    d.rectangle([x, y, x + 17, y + 17], fill=(8, 4, 13))
    d.rectangle([x, y, x + 17, y + 17], outline=frame[1])
    for px, py in ((x, y), (x + 17, y), (x, y + 17), (x + 17, y + 17)):
        d.point((px, py), fill=frame[0])
    d.line([x + 1, y, x + 3, y], fill=frame[0]); d.line([x, y + 1, x, y + 3], fill=frame[0])
    d.line([x + 14, y + 17, x + 16, y + 17], fill=frame[0]); d.line([x + 17, y + 14, x + 17, y + 16], fill=frame[0])
    d.rectangle([x + 1, y + 1, x + 16, y + 16], fill=(0, 0, 0, 0))   # the item shows through here


def hood(d, cx, top, scale=2):
    """His hooded face: gold-trimmed hood, a void inside, two violet eyes."""
    w, h = 12 * scale, 13 * scale
    x0 = cx - w // 2
    d.rectangle([x0, top, x0 + w - 1, top + h - 1], fill=(30, 22, 44))
    d.rectangle([x0 + scale, top + scale, x0 + w - 1 - scale, top + h - 1], fill=GOLD)
    d.rectangle([x0 + 2 * scale, top + 2 * scale, x0 + w - 1 - 2 * scale, top + h - 1], fill=(4, 2, 8))
    for ex in (x0 + 3 * scale, x0 + w - 5 * scale):
        d.rectangle([ex, top + 5 * scale, ex + 2 * scale - 1, top + 6 * scale - 1], fill=(240, 220, 255))
        d.rectangle([ex, top + 6 * scale, ex + 2 * scale - 1, top + 7 * scale - 1], fill=VIOL)
    d.rectangle([x0 - 2 * scale, top + h, x0 + w + 2 * scale - 1, top + h + 2 * scale], fill=(30, 22, 44))
    d.rectangle([cx - scale, top + h, cx + scale - 1, top + h + 2 * scale], fill=PURP)


# ---------------- main window (6 rows) ----------------
img, d = base(176, 222, 3)
# request: an ornate sigil-diamond around the centre slot
rx, ry = slot_xy(4, 2)
cx, cy = rx + 8, ry + 8
for rr, col in ((22, GOLD_D), (21, GOLD), (20, GOLD_D)):
    pts = [(cx, cy - rr), (cx + rr, cy), (cx, cy + rr), (cx - rr, cy)]
    d.polygon(pts, outline=col)
for rr in range(19, 11, -1):
    t = (19 - rr) / 8
    col = tuple(int(VOID2[i] + (DEEP[i] - VOID2[i]) * t) for i in range(3))
    d.polygon([(cx, cy - rr), (cx + rr, cy), (cx, cy + rr), (cx - rr, cy)], outline=col)
for a in range(0, 360, 45):                 # rays
    x2, y2 = cx + int(27 * math.cos(math.radians(a))), cy + int(27 * math.sin(math.radians(a)))
    x1, y1 = cx + int(24 * math.cos(math.radians(a))), cy + int(24 * math.sin(math.radians(a)))
    d.line([x1, y1, x2, y2], fill=PURP)
slot(img, d, 4, 2, style="gold")
# sigil counter top centre
slot(img, d, 4, 0, style="gold")
sx, sy = slot_xy(4, 0)
text(d, sx - 4 - text_w("SIGILS"), sy + 7, "SIGILS", GOLD)
diamond(d, sx + 22, sy + 9, 2, GOLD, VIOL)
# whispers and the eye, flanking the request
for c, label in ((1, "LORE"), (7, "VISITS")):
    slot(img, d, c, 2)
    x, y = slot_xy(c, 2)
    text(d, x + 9 - text_w(label) // 2, y + 20, label, VIOL)
# wares shelf
wy = slot_xy(0, 4)[1]
d.line([10, wy - 4, 165, wy - 4], fill=GOLD_D)
text(d, 12, wy + 25, "WARES", GOLD_L)
for c in (1, 2, 3, 5, 6, 7): slot(img, d, c, 4)
diamond(d, slot_xy(4, 4)[0] + 8, wy + 8, 6, GOLD, VIOL)
d.line([10, wy + 21, 165, wy + 21], fill=GOLD_D)
# leave button
slot(img, d, 8, 5, style="red")
lx, ly = slot_xy(8, 5)
text(d, lx - 3 - text_w("LEAVE"), ly + 7, "LEAVE", (220, 110, 110))
# lower panel (where the player's inventory would be): his face and a line of lore
d.rectangle([7, 127, 168, 214], fill=(10, 6, 16))
d.rectangle([7, 127, 168, 214], outline=GOLD_D)
d.line([8, 128, 167, 128], fill=GOLD)
hood(d, 88, 134, scale=3)
text(d, 88 - text_w("NOTHING WAS EVER MADE") // 2, 202, "NOTHING WAS EVER MADE", PURP)
for x in (24, 152):
    for k in range(5): diamond(d, x, 150 + k * 11, 3 if k % 2 == 0 else 2, GOLD_D if k % 2 else GOLD, VIOL)
img.save(os.path.join(OUT, "main.png"))
MAIN_SLOTS = [(4, 0), (4, 2), (1, 2), (7, 2), (1, 4), (2, 4), (3, 4), (5, 4), (6, 4), (7, 4), (8, 5)]

# ---------------- small window (3 rows): tree choice and confirm share it ----------------
def small(name, slots, labels=(), seed=5):
    im, dd = base(176, 168, seed)
    dd.rectangle([7, 73, 168, 160], fill=(10, 6, 16)); dd.rectangle([7, 73, 168, 160], outline=GOLD_D); dd.line([8, 74, 167, 74], fill=GOLD)
    hood(dd, 88, 80, scale=3)
    for (c, r, style) in slots: slot(im, dd, c, r, style=style)
    for (x, y, s, col) in labels: text(dd, max(6, min(x - text_w(s) // 2, 169 - text_w(s))), y, s, col)
    for x in (24, 152):
        for k in range(4): diamond(dd, x, 92 + k * 14, 3, GOLD if k % 2 == 0 else GOLD_D, VIOL)
    im.save(os.path.join(OUT, name + ".png"))
    return im


TREES = ["COMBAT", "MINING", "MOVEMENT", "ENERGY", "FARMING"]
small("tree", [(c, 1, "gold") for c in range(0, 9, 2)],
      [(slot_xy(c, 1)[0] + 9, slot_xy(c, 1)[1] - 7, t, VIOL) for c, t in zip(range(0, 9, 2), TREES)])
small("confirm", [(4, 1, "gold"), (2, 1, "green"), (6, 1, "red")],
      [(slot_xy(2, 1)[0] + 9, slot_xy(2, 1)[1] - 7, "ACCEPT", (120, 220, 120)), (slot_xy(6, 1)[0] + 9, slot_xy(6, 1)[1] - 7, "REFUSE", (230, 110, 110))])
print("ok", MAIN_SLOTS)
