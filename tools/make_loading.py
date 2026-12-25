"""Event Horizon loading screen: the background scene and the characters on the feature cards.

sky_loading.png  1920x1080: dusk sky, the spawn island, Nyx and Orion hovering on their jets, the Hollow Merchant
                 stepping out of his void, a soft dark centre for the logo and bar
cards.png        the Vault / Hollow Merchant / Event Horizon Menu cards (GUI 600x84): only the faces are redrawn here,
                 the frames and words are kept
"""
import math, os, random, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from PIL import Image, ImageDraw, ImageFilter
import r3d, cast3d, anim3d as A

NEXT = os.environ.get("DW_LOOK") == "next"      # for the pack without the server: our black hole in deep space, from make_brand.py
OUT = os.path.join("next-pack", "config", "fancymenu", "assets", "eventhorizon") if NEXT else A.OUT
W, H = 1920, 1080

# ---------- sky ----------
random.seed(4)
bg = Image.new("RGBA", (W, H)); px = bg.load()
top, mid, low = (10, 12, 34), (52, 40, 92), (214, 120, 92)
for y in range(H):
    t = y / H
    c = [int(top[i] + (mid[i] - top[i]) * (t / 0.55)) for i in range(3)] if t < 0.55 else \
        [int(mid[i] + (low[i] - mid[i]) * ((t - 0.55) / 0.45)) for i in range(3)]
    for x in range(W): px[x, y] = tuple(c) + (255,)
d = ImageDraw.Draw(bg, "RGBA")
for _ in range(520):
    x, y = random.randrange(W), random.randrange(int(H * 0.65)); s = random.choice((2, 2, 2, 4))
    d.rectangle([x, y, x + s - 1, y + s - 1], fill=(255, 255, 255, random.randrange(80, 230)))
for _ in range(5):                                       # a few bright four-point stars
    x, y = random.randrange(60, W - 60), random.randrange(40, int(H * 0.45))
    A.sparkle(bg, x, y, random.choice((6, 8, 10)), (235, 230, 255))
neb = Image.new("RGBA", (W, H), (0, 0, 0, 0)); nd = ImageDraw.Draw(neb)   # a faint violet nebula
for _ in range(60):
    x, y, r = random.gauss(560, 260), random.gauss(240, 90), random.randrange(40, 130)
    nd.ellipse([x - r, y - r * 0.6, x + r, y + r * 0.6], fill=(120, 70, 190, 10))
bg.alpha_composite(neb.filter(ImageFilter.GaussianBlur(30)))
if NEXT: bg = Image.open(OUT + "/space.png").convert("RGBA")

def clouds(img, n, ylo, yhi, alpha):
    if NEXT: return
    d = ImageDraw.Draw(img, "RGBA")
    for _ in range(n):
        cy = random.randrange(ylo, yhi); cx, cw, ch = random.randrange(-200, W), random.randrange(10, 34) * 12, 24
        shade = 0.7 + 0.3 * (cy - ylo) / max(1, yhi - ylo)
        col = tuple(int(c * shade) for c in (250, 196, 178))
        d.rectangle([cx, cy, cx + cw, cy + ch], fill=col + (alpha,))
        d.rectangle([cx, cy + ch, cx + cw, cy + ch + 6], fill=tuple(int(v * 0.8) for v in col) + (alpha,))
clouds(bg, 26, int(H * 0.70), int(H * 0.86), 210)

# ---------- the island, bottom right ----------
still = Image.open(OUT + "/domes.apng").convert("RGBA"); glow = Image.open(OUT + "/domes_glow.png").convert("RGBA")
pad = (glow.width - still.width) // 2
k = 1180 / still.width
isl = still.resize((1180, round(still.height * k)), Image.NEAREST)
gl = glow.resize((round(glow.width * k), round(glow.height * k)))
IX, IY = 980, 470
bg.alpha_composite(gl, (IX - round(pad * k), IY - round(pad * k))); bg.alpha_composite(isl, (IX, IY))
clouds(bg, 22, int(H * 0.86), H, 235)

# ---------- the cast, rendered in 3D at 1920x1080 ----------
cam = r3d.Cam(W, H, f=900, D=700)
SCB = 4.2
def jets_still(who, m, pos, power, seed, model, secs=0.8):
    rnd = random.Random(seed); puffs = []
    for i in range(int(secs * 15)):
        A.exhaust(puffs, who, m, pos, (0, 0, 0), power, rnd, model); puffs = A.step(puffs, 1 / 15)
    for q in puffs: q.size *= SCB / A.SC
    return puffs
layer = Image.new("RGBA", (W, H), (0, 0, 0, 0)); jglow = Image.new("RGBA", (W, H), (0, 0, 0, 0))
saved = A.CAM; A.CAM = cam
for who, model, pos, yaw, head, seed in (("nyx", A.NYX, (330, -300, 60), -0.45, (-0.3, 0.1), 2), ("ori", A.ORI, (610, -270, 120), -0.5, (0.2, 0.05), 3)):
    m = r3d.rot(-0.12, yaw, 0.05)
    ps = jets_still(who, m, list(pos), 1.6, seed, model)
    for q in ps: q.p = [pos[i] + (q.p[i] - pos[i]) * SCB / A.SC for i in range(3)]
    A.draw_puffs(layer, jglow, ps)
    cast3d.put(layer, cam, model, pos, m, SCB, t=.15, turn=A.pose(head, (0.15, 0.05)))
# the Merchant, bottom left, half out of his void
mpos = (-640, 60, 40)
sx, sy, _ = cam.proj((mpos[0], mpos[1] + 10 * SCB, mpos[2] + 40))
pim = A.portal(1.0, 1.3, 3.0)
pim = pim.resize((pim.width * 2, pim.height * 2), Image.NEAREST)
layer.alpha_composite(pim, (int(sx - pim.width / 2), int(sy - pim.height / 2)))
mer = Image.new("RGBA", (W, H), (0, 0, 0, 0))
cast3d.put(mer, cam, A.MER, mpos, r3d.rot(0, -0.35, 0.03), SCB * 1.1, t=.15, turn=A.pose((-0.2, 0.05)))
A.aura(layer, mer, (150, 92, 230), 1.0); layer.alpha_composite(mer)
A.CAM = saved
bg.alpha_composite(jglow.filter(ImageFilter.GaussianBlur(10))); bg.alpha_composite(layer)

# ---------- soft dark centre so the logo, bar and cards read ----------
v = Image.new("L", (W, H), 0); vd = ImageDraw.Draw(v)
vd.ellipse([W / 2 - 700, H / 2 - 420, W / 2 + 700, H / 2 + 460], fill=120)
bg.alpha_composite(Image.merge("RGBA", (Image.new("L", (W, H), 6), Image.new("L", (W, H), 4), Image.new("L", (W, H), 16), v.filter(ImageFilter.GaussianBlur(120)))))
bg.convert("RGB").save(OUT + "/sky_loading.png")

# ---------- cards: the faces (texture 3x the GUI size, 1800x252) ----------
cards = Image.open(OUT + "/cards.png").convert("RGBA"); fill = cards.getpixel((560, 200))
for x0, x1, heads in ((9, 166, ((A.NYX, -0.3, 34), (A.ORI, 0.3, 98))), (621, 740, ((A.MER, 0.25, 57),))):
    ImageDraw.Draw(cards).rectangle([x0, 30, x1, 240], fill=fill)
    for actor, yaw, cx in heads:                              # head and shoulders, cut off softly at the chest
        im, (ax, ay) = actor.sprite(r3d.rot(0, yaw, 0), 5.6 if len(heads) > 1 else 6, t=.15)
        half = 38 if len(heads) > 1 else 52; up, dn = (84, 62) if len(heads) > 1 else (98, 68)
        im = im.crop((round(ax) - half, round(ay) - up, round(ax) + half, round(ay) + dn))
        fade = Image.linear_gradient("L").resize((im.width, 24)).transpose(Image.Transpose.FLIP_TOP_BOTTOM)
        al = im.split()[3]; low = al.crop((0, im.height - 24, im.width, im.height)); al.paste(Image.composite(low, Image.new("L", low.size, 0), fade), (0, im.height - 24)); im.putalpha(al)
        cards.alpha_composite(im, (x0 + cx - half + (5 if len(heads) > 1 else 0), 140 - up + 10))
cards.save(OUT + "/cards.png"); print("ok")
