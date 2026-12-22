"""The Vault's two bankers: void astronauts. Draws their 64x64 villager profession textures and a preview sheet.

  personal_banker.png - Nyx, the Personal Banker: midnight-blue suit, gold trim, cyan panel lights
  faction_banker.png  - Orion, the Faction Banker: heavy gunmetal suit, brass plates, amber lights, a red hazard stripe
Both wear helmets whose visor shows only the void (stars and a faint nebula): the bank keeps your items in the void.
Outputs go to previews/bankers/ (textures, plus a front/side/back sheet built on the vanilla villager model layout).
"""
import os, random, sys
sys.path.insert(0, os.path.expanduser(r"~/AppData/Local/Temp/claude/s/079786613245/scratchpad/pylib"))
from PIL import Image, ImageDraw, ImageFilter

OUT = "previews/bankers"; os.makedirs(OUT, exist_ok=True)
SP = os.path.expanduser(r"~/AppData/Local/Temp/claude/s/079786613245/scratchpad/tex")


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


HEAD, NOSE, HAT = (0, 0, 8, 10, 8), (24, 0, 2, 4, 2), (32, 0, 8, 10, 8)
BODY, ROBE_B = (16, 20, 8, 12, 6), (0, 38, 8, 20, 6)
ARM_SIDE, ARM_MID, LEG = (44, 22, 4, 8, 4), (40, 38, 8, 4, 4), (0, 22, 4, 12, 4)

VOID = (6, 4, 14, 255)
STARS = [(255, 255, 255, 255), (200, 220, 255, 255), (190, 150, 255, 255)]


def shade(c, k): return tuple(max(0, min(255, int(v * k))) for v in c[:3]) + (255,)


def make(name, style, suit, suit2, trim, trim_d, light, light2, accent, seed=1):
    """style 'explorer' (Nyx): sleek suit, big round visor, constellation hem, key emblem.
       style 'hardsuit' (Orion): armoured plates, narrow slit visor, crest, hazard belt, shield emblem."""
    random.seed(seed)
    tex = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
    X = style == "explorer"

    def jit(c, a=5):
        r = random.randint(-a, a); return tuple(max(0, min(255, v + r)) for v in c[:3]) + (255,)

    def void_px(i, j):                                    # the visor: deep void, stars, a nebula tint (blue for Nyx, red-violet for Orion)
        r = random.random()
        if r < 0.10: return random.choice(STARS)
        if r < 0.32: return ((24, 30, 70, 255) if X else (58, 16, 40, 255)) if (i + j) % 2 else (14, 10, 34, 255)
        return VOID

    paint(tex, box_faces(*HEAD), lambda f, i, j, w, h: void_px(i, j) if f == "front" else shade(suit, 0.6))
    paint(tex, box_faces(*NOSE), lambda f, i, j, w, h: void_px(i, j))

    def helmet(f, i, j, w, h):
        if f == "front":
            if X:                                             # big rounded visor
                if 1 <= i <= 6 and 1 <= j <= 8 and not ((i in (1, 6)) and (j in (1, 8))): return None
                if j == 0 or j == 9 or i in (0, 7) or (i in (1, 6) and j in (1, 8)): return trim if (i + j) % 2 else trim_d
                return jit(suit)
            if 1 <= i <= 6 and 4 <= j <= 5: return None       # narrow slit visor
            if j in (3, 6) and 1 <= i <= 6: return trim
            if (i, j) in ((1, 1), (6, 1), (1, 8), (6, 8)): return trim_d                # rivets
            if j >= 7 and 2 <= i <= 5: return jit(suit2) if (i + j) % 2 else shade(suit2, 0.8)   # breather grille
            return jit(suit)
        if f == "top":
            if not X and 3 <= i <= 4: return accent if j % 2 else trim                  # crest down the middle
            if X and (i, j) in ((3, 3), (4, 3), (3, 4), (4, 4)): return light           # beacon light
            return jit(suit if (i + j) % 4 else suit2)
        if f in ("left", "right"):
            if X:
                if 3 <= i <= 4 and 3 <= j <= 5: return trim                         # ear ports with a light
                if (i, j) == (3, 4): return light
                if i == 6 and 1 <= j <= 4: return trim_d                            # little antenna base
                return jit(suit if j < 9 else suit2)
            if 2 <= i <= 5 and 2 <= j <= 6: return jit(trim_d) if (i + j) % 2 else jit(trim)   # armour cheek plates
            return jit(suit)
        if f == "back":
            if X and 2 <= i <= 5 and 3 <= j <= 6: return jit(suit2)
            if not X and j in (2, 5, 8): return trim_d
            return jit(suit)
        return jit(suit2)
    paint(tex, box_faces(*HAT), helmet)
    paint(tex, box_faces(*BODY), lambda f, i, j, w, h: jit(suit))

    def robe(f, i, j, w, h):
        if j >= 18: return jit(trim_d) if (not X and f == "front" and j == 18) else jit(shade(suit2, 0.8))   # boots (brass toe caps on Orion)
        if f == "front":
            if X:
                if j in (3, 4) and i in (3, 4) or (j == 5 and i == 4) or (j == 6 and i in (4, 5)): return trim   # gold key emblem
                if j == 3 and i in (2, 5): return trim
                if j == 9: return trim if i not in (3, 4) else light                 # belt with a glowing buckle
                if j >= 11 and random.random() < 0.10: return random.choice([trim, light, STARS[0]])   # constellation hem
                if i in (0, 7): return jit(suit2)
                return jit(suit)
            if j <= 7 and 1 <= i <= 6:                                               # chest plate with a shield emblem
                if j == 0 or i in (1, 6): return trim_d
                if (2 <= i <= 5 and 2 <= j <= 4) or (3 <= i <= 4 and j == 5): return accent if (i + j) % 2 else shade(accent, 0.8)
                return jit(trim)
            if j in (9, 10): return (40, 40, 40, 255) if (i + j) % 2 else (230, 190, 40, 255)   # hazard-striped belt
            if (i, j) in ((1, 12), (6, 12), (1, 15), (6, 15)): return trim_d                    # bolts on the leg plates
            return jit(suit)
        if f == "back":
            if 1 <= i <= 6 and 1 <= j <= 11:
                if X:                                                               # slim jet pack
                    if i in (2, 5) and 2 <= j <= 10: return jit(suit2)
                    if j == 11 and i in (2, 5): return light
                    if i in (1, 6) or j in (1,): return trim_d
                    return jit(shade(suit, 0.75))
                if i in (1, 6) or j in (1, 11): return trim_d                       # heavy life-support box
                if j == 6 and 2 <= i <= 5: return light if i % 2 else light2
                return jit(shade(suit, 0.7))
            return jit(suit)
        if f in ("left", "right"):
            if j in ((9,) if X else (9, 10)): return trim
            if not X and 1 <= j <= 6 and 1 <= i <= 4: return jit(trim_d)
            return jit(suit2 if i in (0, 5) else suit)
        return jit(suit)
    paint(tex, box_faces(*ROBE_B), robe)

    def arms(f, i, j, w, h):
        if not X and j <= 1: return trim if j == 0 else trim_d                      # big shoulder plates
        if X and j == 2: return light                                               # glowing sleeve stripe
        if j >= h - 2: return jit(shade(suit2, 0.7))
        if j == h - 3: return trim
        return jit(suit)
    paint(tex, box_faces(*ARM_SIDE), arms)

    def arms_mid(f, i, j, w, h):
        if f == "front" and i in (0, 1, 6, 7): return jit(shade(suit2, 0.7))        # gloved hands
        if f == "front" and not X and i in (3, 4): return trim_d
        return jit(suit) if j else trim
    paint(tex, box_faces(*ARM_MID), arms_mid)
    paint(tex, box_faces(*LEG), lambda f, i, j, w, h: jit(shade(suit2, 0.8)))
    tex.save(os.path.join(OUT, name + ".png"))
    return tex


SUITS = {
    "personal_banker": dict(style="explorer", suit=(28, 34, 74, 255), suit2=(16, 20, 46, 255), trim=(232, 190, 80, 255), trim_d=(160, 120, 44, 255),
                            light=(90, 230, 255, 255), light2=(40, 140, 200, 255), accent=(90, 230, 255, 255), seed=3),
    "faction_banker": dict(style="hardsuit", suit=(78, 82, 92, 255), suit2=(46, 48, 56, 255), trim=(200, 150, 80, 255), trim_d=(132, 92, 46, 255),
                           light=(255, 176, 60, 255), light2=(200, 90, 30, 255), accent=(190, 40, 46, 255), seed=5),
}
TEX = {n: make(n, **kw) for n, kw in SUITS.items()}

# ---------- preview sheet: front / side / back of each, on the vanilla villager layout ----------
base = Image.open(os.path.join(OUT, "base_villager.png")).convert("RGBA")
ptype = Image.open(os.path.join(OUT, "base_plains.png")).convert("RGBA")


def full(t):
    im = base.copy(); im.alpha_composite(ptype); im.alpha_composite(t); return im


def view(t, v, S=12):
    def c(b): return t.crop(b)
    canvas = Image.new("RGBA", (12, 36), (0, 0, 0, 0))
    if v == "front":
        hd = Image.alpha_composite(c((8, 8, 16, 18)), c((40, 8, 48, 18))); rb = c((6, 44, 14, 64)); arm = c((44, 42, 52, 46))
        nose = c((26, 2, 28, 6))
    elif v == "back":
        hd = Image.alpha_composite(c((24, 8, 32, 18)), c((56, 8, 64, 18))); rb = c((20, 44, 28, 64)); arm = None; nose = None
    else:
        hd = Image.alpha_composite(c((0, 8, 8, 18)), c((32, 8, 40, 18))); rb = c((0, 44, 6, 64)); arm = c((44, 26, 48, 34)); nose = None
    canvas.paste(hd, ((12 - hd.width) // 2, 0), hd)
    canvas.paste(rb, ((12 - rb.width) // 2, 10), rb)
    if arm is not None: canvas.paste(arm, ((12 - arm.width) // 2, 14), arm)
    if nose is not None: canvas.paste(nose, (5, 6), nose)
    return canvas.resize((12 * S, 36 * S), Image.NEAREST)


W = 2 * (3 * 170) + 80
sheet = Image.new("RGBA", (W, 36 * 12 + 120), (14, 12, 26, 255))
random.seed(2); d = ImageDraw.Draw(sheet)
for _ in range(260): d.point((random.randrange(W), random.randrange(sheet.height)), fill=random.choice(STARS))
x = 30
for n, label in (("personal_banker", "Nyx - Personal Banker"), ("faction_banker", "Orion - Faction Banker")):
    t = full(TEX[n])
    for v in ("front", "side", "back"):
        im = view(t, v)
        glow = Image.new("RGBA", sheet.size, (0, 0, 0, 0)); glow.paste((150, 100, 255, 90), (x, 70), im.split()[3])
        sheet.alpha_composite(glow.filter(ImageFilter.GaussianBlur(10)))
        sheet.alpha_composite(im, (x, 70)); x += 170
    x += 20
sheet.save(os.path.join(OUT, "bankers_sheet.png"))
print("ok", sheet.size)
