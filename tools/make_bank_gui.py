"""Window art for the Vault (font glyphs in dwquests:hollow_gui):
  \\uE104 bank_menu.png  176x222  the Vault menu, the withdraw view and permissions (6-row KubeJS window, no player slots)
  \\uE105 bank_3.png     176x168  a 3-row chest: personal tabs and the deposit box
  \\uE106 bank_5.png     176x204  a 5-row chest: faction tabs
Slot frames sit exactly where vanilla draws the slots. Also writes previews/bank/art.png.
"""
import math, os, random, sys
sys.path.insert(0, os.path.expanduser(r"~/AppData/Local/Temp/claude/s/079786613245/scratchpad/pylib"))
from PIL import Image, ImageDraw

STEEL, STEEL3, RIVET = (30, 32, 40), (62, 66, 78), (120, 124, 136)
GOLD, GOLD_D = (214, 168, 70), (140, 100, 36)
OUT = "da-world-atm10/player-pack/installer/kubejs/assets/dwquests/textures/font"


def base(h):
    random.seed(4)
    bg = Image.new("RGBA", (176, h)); d = ImageDraw.Draw(bg)
    for y in range(h):
        for x in range(176):
            n = random.randint(-4, 4) + (3 if (y // 2) % 7 == 0 else 0)
            bg.putpixel((x, y), tuple(max(0, min(255, c + n)) for c in STEEL) + (255,))
    d.rectangle([0, 0, 175, h - 1], outline=(8, 8, 12)); d.rectangle([1, 1, 174, h - 2], outline=GOLD_D)
    d.rectangle([2, 2, 173, h - 3], outline=GOLD); d.rectangle([3, 3, 172, h - 4], outline=(12, 12, 16))
    for cx, cy in ((7, 7), (168, 7), (7, h - 8), (168, h - 8)):
        d.ellipse([cx - 2, cy - 2, cx + 2, cy + 2], fill=RIVET, outline=(16, 16, 20)); d.point((cx - 1, cy - 1), fill=(200, 204, 214))
    return bg, d


def slot(d, x, y):                                       # (x, y) = where the item is drawn
    d.rectangle([x - 1, y - 1, x + 16, y + 16], fill=(14, 15, 19))
    d.line([x - 1, y + 16, x + 16, y + 16], fill=STEEL3); d.line([x + 16, y - 1, x + 16, y + 16], fill=STEEL3)


def wheel(d, cx, cy, r):
    d.ellipse([cx - r, cy - r, cx + r, cy + r], outline=GOLD)
    d.ellipse([cx - r + 3, cy - r + 3, cx + r - 3, cy + r - 3], outline=GOLD_D)
    for i in range(4):
        a = math.radians(i * 45)
        d.line([cx + (r - 3) * math.cos(a), cy + (r - 3) * math.sin(a), cx - (r - 3) * math.cos(a), cy - (r - 3) * math.sin(a)], fill=GOLD_D)
    d.ellipse([cx - 3, cy - 3, cx + 3, cy + 3], fill=GOLD)


def chest(rows):
    h = 114 + rows * 18
    bg, d = base(h)
    for r in range(rows):
        for c in range(9): slot(d, 8 + c * 18, 18 + r * 18)
    iy = rows * 18 + 32
    d.line([8, 18 + rows * 18, 167, 18 + rows * 18], fill=GOLD_D)
    for r in range(3):
        for c in range(9): slot(d, 8 + c * 18, iy + r * 18)
    for c in range(9): slot(d, 8 + c * 18, iy + 58)
    return bg


def menu():
    bg, d = base(222)
    for r in range(6):
        for c in range(9): slot(d, 8 + c * 18, 18 + r * 18)
    d.line([8, 36, 167, 36], fill=GOLD_D)
    d.rectangle([8, 130, 167, 213], fill=(20, 21, 27), outline=GOLD_D)   # lower panel: the vault door emblem
    wheel(d, 88, 168, 30)
    for i in range(12):
        a = math.radians(i * 30)
        x, y = 88 + 36 * math.cos(a), 168 + 36 * math.sin(a)
        if 132 < y < 211: d.ellipse([x - 2, y - 2, x + 2, y + 2], fill=RIVET)
    return bg


os.makedirs(OUT, exist_ok=True); os.makedirs("previews/bank", exist_ok=True)
arts = {"bank_menu.png": menu(), "bank_3.png": chest(3), "bank_5.png": chest(5)}
for n, im in arts.items(): im.save(os.path.join(OUT, n))
sheet = Image.new("RGBA", (176 * 3 + 40, 222 + 20), (60, 60, 70, 255))
for i, im in enumerate(arts.values()): sheet.alpha_composite(im, (10 + i * 186, 10))
sheet.resize((sheet.width * 2, sheet.height * 2), Image.NEAREST).save("previews/bank/art.png")
print({n: im.size for n, im in arts.items()})
