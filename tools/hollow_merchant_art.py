"""Draws the Hollow Merchant concept art for review.

Outputs (in previews/hollow/):
  hollow_merchant.png  - the 64x64 villager texture (profession layer, same layout as the other outfits)
  merchant_front.png   - front / back / side view built from that texture, scaled up
  items/*.png          - 16x16 item icons, plus scaled-up copies for the review page
"""
import os, random, sys
# Needs: pip install pillow
from PIL import Image, ImageDraw

random.seed(9)
HERE = os.path.dirname(os.path.abspath(__file__))
OUT = os.path.join(HERE, "previews", "hollow")
os.makedirs(os.path.join(OUT, "items"), exist_ok=True)

# ---------------- palette ----------------
VOID   = (8, 6, 14, 255)       # inside the hood: no face, just dark
CLOAK  = (38, 30, 52, 255)     # deep violet-black cloth
CLOAK2 = (56, 44, 76, 255)     # lighter fold
ROBE   = (70, 40, 98, 255)     # purple under-robe
GOLD   = (201, 160, 72, 255)
GOLDD  = (140, 104, 40, 255)
EYE    = (176, 120, 255, 255)  # faint violet glow
EYE2   = (236, 214, 255, 255)
TATTER = (0, 0, 0, 0)

def shade(c, k): return tuple(max(0, min(255, int(v * k))) for v in c[:3]) + (255,)
def jitter(c, a=6):
    r = random.randint(-a, a); return tuple(max(0, min(255, v + r)) for v in c[:3]) + (255,)

def box_faces(u, v, w, h, d):
    return {"top": (u + d, v, w, d), "bottom": (u + d + w, v, w, d), "right": (u, v + d, d, h),
            "front": (u + d, v + d, w, h), "left": (u + d + w, v + d, d, h), "back": (u + d + w + d, v + d, w, h)}

def paint(img, faces, fn):
    px = img.load()
    for name, (x0, y0, w, h) in faces.items():
        for i in range(w):
            for j in range(h):
                c = fn(name, i, j, w, h)
                if c: px[x0 + i, y0 + j] = c

# villager texture boxes (u, v, w, h, d)
HEAD, NOSE, HAT = (0, 0, 8, 10, 8), (24, 0, 2, 4, 2), (32, 0, 8, 10, 8)
BODY, ROBE_B = (16, 20, 8, 12, 6), (0, 38, 8, 20, 6)
ARM_SIDE, ARM_MID, LEG = (44, 22, 4, 8, 4), (40, 38, 8, 4, 4), (0, 22, 4, 12, 4)

tex = Image.new("RGBA", (64, 64), (0, 0, 0, 0))

def head(f, i, j, w, h):
    if f == "front":
        if (i, j) in ((2, 4), (5, 4)): return EYE2           # glowing eyes
        if (i, j) in ((2, 5), (5, 5)): return EYE
        return VOID
    if f == "top": return CLOAK
    return shade(VOID, 1.4)
paint(tex, box_faces(*HEAD), head)
paint(tex, box_faces(*NOSE), lambda f, i, j, w, h: VOID)         # hide the villager nose

def hood(f, i, j, w, h):            # hat layer = the hood, open at the front
    if f == "front":
        if 1 <= i <= 6 and 2 <= j <= 9: return None          # opening shows the void face
        return GOLD if (j == 1 or (i in (0, 7) and j > 1)) and (i + j) % 1 == 0 and j < 10 and (j == 1 or i in (0, 7)) else jitter(CLOAK)
    if f == "top":
        return jitter(CLOAK2) if (i + j) % 3 else jitter(CLOAK)
    if f in ("left", "right", "back"):
        if j == h - 1 and random.random() < 0.35: return None    # ragged hem
        return jitter(CLOAK if j % 4 else CLOAK2)
    return jitter(CLOAK)
paint(tex, box_faces(*HAT), hood)

def body(f, i, j, w, h):
    if f == "front":
        if i in (3, 4): return GOLD if j % 3 == 0 else ROBE      # clasped front seam
        return jitter(ROBE)
    return jitter(ROBE)
paint(tex, box_faces(*BODY), body)

def robe(f, i, j, w, h):            # outer cloak, tattered at the bottom
    if j >= h - 3:
        if random.random() < 0.45: return None
    if f == "front":
        if i in (3, 4): return jitter(ROBE)                       # cloak opens to show the robe
        if i in (2, 5): return GOLD if j < h - 3 else GOLDD       # gold trim down the opening
        return jitter(CLOAK if (i + j // 3) % 2 else CLOAK2)
    if f == "back" and 7 <= j <= 12 and 2 <= i <= 5:             # sigil stitched on the back
        if (i, j) in ((2, 9), (5, 9), (3, 7), (4, 7), (3, 12), (4, 12)): return GOLD
        if (i, j) in ((3, 9), (4, 9), (3, 10), (4, 10)): return EYE
    return jitter(CLOAK if (i + j // 3) % 2 else CLOAK2)
paint(tex, box_faces(*ROBE_B), robe)

def arms(f, i, j, w, h):
    return GOLD if j == 0 else jitter(CLOAK2 if (i + j) % 2 else CLOAK)
paint(tex, box_faces(*ARM_SIDE), arms)
paint(tex, box_faces(*ARM_MID), arms)
paint(tex, box_faces(*LEG), lambda f, i, j, w, h: jitter(shade(CLOAK, 0.8)))
tex.save(os.path.join(OUT, "hollow_merchant.png"))

# ---------------- front / back / side preview ----------------
def crop(box): return tex.crop(box)
def compose(view):
    S = 12
    canvas = Image.new("RGBA", (12, 36), (0, 0, 0, 0))
    if view == "front":
        hd = Image.alpha_composite(crop((8, 8, 16, 18)), crop((40, 8, 48, 18)))
        rb = crop((6, 44, 14, 64)); arm = crop((44, 42, 52, 46))
    elif view == "back":
        hd = Image.alpha_composite(crop((24, 8, 32, 18)), crop((56, 8, 64, 18)))
        rb = crop((20, 44, 28, 64)); arm = None
    else:
        hd = Image.alpha_composite(crop((0, 8, 8, 18)), crop((32, 8, 40, 18)))
        rb = crop((0, 44, 6, 64)); arm = crop((44, 26, 48, 34))
    w = hd.width
    canvas.paste(hd, ((12 - w) // 2, 0), hd)
    canvas.paste(rb, ((12 - rb.width) // 2, 10), rb)
    if arm is not None:
        y = 14
        canvas.paste(arm, ((12 - arm.width) // 2, y), arm)
    return canvas.resize((12 * S, 36 * S), Image.NEAREST)

sheet = Image.new("RGBA", (3 * 170 + 20, 36 * 12 + 50), (24, 20, 32, 255))
dr = ImageDraw.Draw(sheet)
for n, v in enumerate(("front", "side", "back")):
    im = compose(v); x = 20 + n * 170
    glow = Image.new("RGBA", im.size, (120, 80, 200, 0))
    sheet.paste(im, (x, 30), im)
    dr.text((x + 50, 8), v, fill=(220, 210, 240, 255))
sheet.save(os.path.join(OUT, "merchant_front.png"))

# ---------------- item icons (16x16) ----------------
def icon(name, pixels, palette):
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0)); px = im.load()
    for y, row in enumerate(pixels):
        for x, ch in enumerate(row):
            if ch in palette: px[x, y] = palette[ch]
    im.save(os.path.join(OUT, "items", name + ".png"))
    im.resize((96, 96), Image.NEAREST).save(os.path.join(OUT, "items", name + "_big.png"))

P = {"k": (10, 8, 16, 255), "c": CLOAK, "C": CLOAK2, "r": ROBE, "g": GOLD, "d": GOLDD,
     "e": EYE, "E": EYE2, "s": (150, 150, 165, 255), "S": (205, 205, 220, 255), "w": (110, 80, 50, 255)}

icon("hollow_sigil", [          # coin with an empty eye
"................",
".....dddddd.....",
"...ddggggggdd...",
"..dggddddddggd..",
"..dgd......dgd..",
".dgd..kkkk..dgd.",
".dgd.kkeekk.dgd.",
".dgd.kEeeEk.dgd.",
".dgd.kkeekk.dgd.",
".dgd..kkkk..dgd.",
"..dgd......dgd..",
"..dggddddddggd..",
"...ddggggggdd...",
".....dddddd.....",
"................",
"................"], P)

icon("hollow_mark", [           # torn violet card stamped with the sigil
"................",
"..cccccccccccc..",
"..cCCCCCCCCCCc..",
"..cC..gggg..Cc..",
"..cC.g....g.Cc..",
"..cC.g.ee.g.Cc..",
"..cC.g.ee.g.Cc..",
"..cC.g....g.Cc..",
"..cC..gggg..Cc..",
"..cC........Cc..",
"..cC.dddddd.Cc..",
"..cC........Cc..",
"..cC.dddd...Cc..",
"..cCCCCCCCCCCc..",
"..c.cc.ccc.c.c..",
"................"], P)

icon("veil_of_the_hollow", [    # the hood, worn as a cosmetic
"................",
"......cccc......",
"....ccCCCCcc....",
"...cCCccccCCc...",
"..cCckkkkkkcCc..",
"..cCkkkkkkkkCc..",
"..cgkkEkkEkkgc..",
"..cgkkekkekkgc..",
"..cgkkkkkkkkgc..",
"..cgkkkkkkkkgc..",
"..cCgkkkkkkgCc..",
"...cCgggggggc...",
"...cCCCCCCCCc...",
"....c.cc.cc.....",
"................",
"................"], P)

icon("emptiness_blade", [       # the unique sword
"..............E.",
".............Eek",
"............Eek.",
"...........Eek..",
"..........Eek...",
".........Eek....",
"........Eek.....",
".......Eek......",
"..g...Eek.......",
"...g.Eek........",
"....gek.........",
".....dg.........",
"....dkwg........",
"...d.w..g.......",
"..g.....g.......",
"................"], P)

icon("rift_pearl", [            # Gateways boss-fight pearl
"................",
"................",
".....cccccc.....",
"....cCrrrrCc....",
"...cCrkkkkrCc...",
"...crkkeekkrc...",
"..cCrkeEEekrCc..",
"..cCrkeEEekrCc..",
"...crkkeekkrc...",
"...cCrkkkkrCc...",
"....cCrrrrCc....",
".....cccccc.....",
"................",
"......g..g......",
".....g....g.....",
"................"], P)

icon("hourglass_of_the_unmade", [   # the big reward (Time in a Bottle, renamed)
"................",
"...dggggggggd...",
"....dddddddd....",
".....kEEEEk.....",
".....keEEek.....",
"......keek......",
".......ek.......",
".......ke.......",
"......k..k......",
".....k.ee.k.....",
".....keEEek.....",
"....kEEEEEEk....",
"....dddddddd....",
"...dggggggggd...",
"................",
"................"], P)
print("done:", sorted(os.listdir(os.path.join(OUT, "items"))))
