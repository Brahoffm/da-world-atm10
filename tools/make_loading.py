"""Da World loading screen v1.5: a fuller scene and three feature cards.

sky_loading.png  1920x1080 background: dusk sky, the v3 spawn island, Nyx and Orion hovering on their
                 jets, the Hollow Merchant stepping out of his void, a soft dark centre for the logo and bar
cards.png        the Vault / Hollow Merchant / Da World Menu cards, shown under the tip (GUI 600x84)
tip.png          a new tip line
Also patches daworld_loading.txt (adds the cards element) and writes previews/dwmenu/loading_v15.png.
"""
import os
import contextlib, io, json, math, random, re, sys, uuid
sys.path.insert(0, os.path.expanduser(r"~/AppData/Local/Temp/claude/s/079786613245/scratchpad/pylib")); sys.path.insert(0, ".")
from PIL import Image, ImageDraw, ImageFilter
with contextlib.redirect_stdout(io.StringIO()):
    import dw_menu_mock as M
import r3d, anim3d as A

ROOT = "menus_out/config/fancymenu"; OUT = ROOT + "/assets/daworld"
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

def clouds(img, n, ylo, yhi, alpha):
    d = ImageDraw.Draw(img, "RGBA")
    for _ in range(n):
        cy = random.randrange(ylo, yhi); cx, cw, ch = random.randrange(-200, W), random.randrange(10, 34) * 12, 24
        shade = 0.7 + 0.3 * (cy - ylo) / max(1, yhi - ylo)
        col = tuple(int(c * shade) for c in (250, 196, 178))
        d.rectangle([cx, cy, cx + cw, cy + ch], fill=col + (alpha,))
        d.rectangle([cx, cy + ch, cx + cw, cy + ch + 6], fill=tuple(int(v * 0.8) for v in col) + (alpha,))
clouds(bg, 26, int(H * 0.70), int(H * 0.86), 210)

# ---------- the island, bottom right ----------
still, glow, pad = A.make_domes()
k = 1180 / still.width
isl = still.resize((1180, round(still.height * k)), Image.NEAREST)
gl = glow.resize((round(glow.width * k), round(glow.height * k)))
IX, IY = 980, 470
bg.alpha_composite(gl, (IX - round(pad * k), IY - round(pad * k))); bg.alpha_composite(isl, (IX, IY))
clouds(bg, 22, int(H * 0.86), H, 235)

# ---------- the cast, rendered in 3D at 1920x1080 ----------
cam = r3d.Cam(W, H, f=900, D=700)
SCB = 4.2
def jets_still(who, m, pos, power, secs=0.8, seed=1):
    rnd = random.Random(seed); puffs = []
    for i in range(int(secs * 15)):
        A.exhaust(puffs, who, m, pos, (0, 0, 0), power, rnd); puffs = A.step(puffs, 1 / 15)
    for q in puffs: q.size *= SCB / A.SC
    return puffs
layer = Image.new("RGBA", (W, H), (0, 0, 0, 0)); jglow = Image.new("RGBA", (W, H), (0, 0, 0, 0))
cast, puffs = [], []
for who, model, pos, yaw, head, seed in (("nyx", A.NYX, (330, -300, 60), -0.45, (-0.5, 0.1), 2), ("ori", A.ORI, (600, -270, 120), -0.85, (0.35, 0.05), 3)):
    m = r3d.rot(-0.12, yaw, 0.05)
    p2 = [pos[0], pos[1], pos[2]]
    ps = jets_still(who, m, p2, 1.6, seed=seed)
    for q in ps: q.p = [p2[i] + (q.p[i] - p2[i]) * SCB / A.SC for i in range(3)]
    puffs += ps
    cast += r3d.place(model.pose(head_yaw=head[0], head_pitch=head[1], legs=(0.3, 0.1)), pos, m, SCB)
saved = A.CAM; A.CAM = cam
A.draw_puffs(layer, jglow, puffs, glow_only=True)
r3d.draw(layer, cam, cast, sprites=A.sprites(puffs))
# the Merchant, bottom left, half out of his void
mpos = (-640, 70, 40)
sx, sy, _ = cam.proj((mpos[0], mpos[1] + 10 * SCB, mpos[2] + 40))
pim = A.NS["portal"](1.0, 1.3, 3.0)
pim = pim.resize((pim.width * 2, pim.height * 2), Image.NEAREST)
layer.alpha_composite(pim, (int(sx - pim.width / 2), int(sy - pim.height / 2)))
mer = Image.new("RGBA", (W, H), (0, 0, 0, 0))
r3d.draw(mer, cam, r3d.place(A.MER.pose(head_yaw=0.4, head_pitch=0.1, legs=(0.1, -0.05)), mpos, r3d.rot(0, 0.35, 0.06), SCB * 1.15))
A.aura(layer, mer, (150, 92, 230), 1.0); layer.alpha_composite(mer)
A.CAM = saved
bg.alpha_composite(jglow.filter(ImageFilter.GaussianBlur(10))); bg.alpha_composite(layer)

# ---------- soft dark centre so the logo, bar and cards read ----------
v = Image.new("L", (W, H), 0); vd = ImageDraw.Draw(v)
vd.ellipse([W / 2 - 700, H / 2 - 420, W / 2 + 700, H / 2 + 460], fill=120)
bg.alpha_composite(Image.merge("RGBA", (Image.new("L", (W, H), 6), Image.new("L", (W, H), 4), Image.new("L", (W, H), 16), v.filter(ImageFilter.GaussianBlur(120)))))
bg.convert("RGB").save(OUT + "/sky_loading.png")

# ---------- cards (texture 3x the GUI size: 1800x252 for 600x84) ----------
K = 3; CW, CH, GAP = 192, 84, 12
cards = Image.new("RGBA", (600 * K, 84 * K), (0, 0, 0, 0)); cd = ImageDraw.Draw(cards, "RGBA")
def head_icon(model, yaw, size):
    im = Image.new("RGBA", (size * 2, size * 2), (0, 0, 0, 0)); c = r3d.Cam(size * 2, size * 2, f=900, D=700)
    q = [x for x in r3d.place(model.pose(), (0, 0, 0), r3d.rot(0.15, yaw), 1) if True]
    hq = r3d.place(model.head + model.hat + model.nose, (0, 4.5, 0), r3d.rot(0.15, yaw), size / 13)
    r3d.draw(im, c, hq); return im.crop(im.getbbox())
info = [("The Vault", ((A.NYX, -0.35), (A.ORI, 0.35)), (110, 225, 255), ["Nyx and Orion keep your", "items safe in the void.", "Find them at spawn."]),
        ("Hollow Merchant", ((A.MER, 0.3),), (200, 150, 255), ["Rare wares, every other", "day. Type /hollow to", "find him."]),
        ("Da World Menu", None, (250, 200, 90), ["Press  ;  in game for", "everything Da World", "in one place."])]
for i, (title, heads, col, lines) in enumerate(info):
    x0 = (i * (CW + GAP)) * K; x1 = x0 + CW * K - 1; y1 = CH * K - 1
    cd.rectangle([x0, 0, x1, y1], fill=(10, 10, 26, 215))
    cd.rectangle([x0, 0, x1, y1], outline=col + (255,), width=K)
    cd.rectangle([x0 + K, K, x1 - K, K * 3], fill=col + (90,))
    ix = x0 + 8 * K
    if heads:
        for j, (mdl, yaw) in enumerate(heads):
            ic = head_icon(mdl, yaw, 40 * K // 2); cards.alpha_composite(ic, (ix + j * 20 * K, 22 * K))
    else:
        lg = Image.open(OUT + "/logo_small.png").convert("RGBA"); lg = lg.crop(lg.getbbox()); lg = lg.resize((34 * K, round(lg.height * 34 * K / lg.width)), Image.NEAREST)
        cards.alpha_composite(lg, (ix - 2 * K, 30 * K))
    tx = x0 + (58 if heads and len(heads) > 1 else 46) * K
    M.text(cards, tx, 9 * K, title, col, k=3)
    for j, ln in enumerate(lines): M.text(cards, tx, (29 + j * 16) * K, ln, (215, 212, 235), k=2)
cards.save(OUT + "/cards.png")

tip = Image.new("RGBA", (1920, 120), (0, 0, 0, 0))
M.ctext(tip, 960, 10, "Tip:  start a faction with  /ftbteams party create <name>  and share a vault with Orion.", (205, 195, 235))
tip = tip.crop(tip.getbbox()); tip.save(OUT + "/tip.png")

# ---------- layout: cards under the tip ----------
L = open(ROOT + "/customization/daworld_loading.txt", encoding="utf-8").read()
blocks = L.split("\nelement {")
L = re.sub(r"(source = \[source:local\]/config/fancymenu/assets/daworld/tip.png.*?\n  x = )-?\d+(\n  y = )\d+(\n  width = )\d+(\n  height = )\d+",
           lambda m_: "%s%d%s60%s%d%s%d" % (m_.group(1), -(tip.width // 4), m_.group(2), m_.group(3), tip.width // 2, m_.group(4), tip.height // 2), L, flags=re.S)
if "cards.png" not in L:
    i0 = L.index("element {\n  source = [source:local]/config/fancymenu/assets/daworld/tip.png")
    i1 = L.index("\n}\n", i0) + 3
    blk = L[i0:i1].replace("tip.png", "cards.png")
    def nid(m_): return m_.group(1) + str(uuid.uuid4()) + "-1766200000000"
    blk = re.sub(r"(instance_identifier = )\S+", nid, blk)
    rid = str(uuid.uuid4()) + "-1766200000000"
    blk = re.sub(r"element_loading_requirement_container_identifier = \S+", "element_loading_requirement_container_identifier = " + rid, blk)
    blk = re.sub(r"\[loading_requirement_container_meta:[^\]]+\]", "[loading_requirement_container_meta:%s]" % rid, blk)
    blk = re.sub(r"\n  x = -?\d+\n  y = -?\d+\n  width = \d+\n  height = \d+", "\n  x = -300\n  y = 96\n  width = 600\n  height = 84", blk)
    L = L[:i1] + "\n" + blk + L[i1:]
open(ROOT + "/customization/daworld_loading.txt", "w", encoding="utf-8").write(L)

# ---------- preview at GUI scale 2 ----------
pv = Image.open(OUT + "/sky_loading.png").convert("RGBA")
def put(name, x, y, w, h):
    im = Image.open(OUT + "/" + name).convert("RGBA").resize((w * 2, h * 2), Image.NEAREST); pv.alpha_composite(im, (W // 2 + x * 2, H // 2 + y * 2))
put("logo.png", -138, -131, 276, 111); put("bar_frame.png", -253, 17, 506, 18)
bar = Image.open(OUT + "/bar.png").convert("RGBA"); bar = bar.resize((620, 24), Image.NEAREST); pv.alpha_composite(bar, (W // 2 - 500, H // 2 + 40))
put("tip.png", -(tip.width // 4), 60, tip.width // 2, tip.height // 2); put("cards.png", -300, 96, 600, 84)
pv.convert("RGB").save("previews/dwmenu/loading_v15.png"); print("ok", cards.size, tip.size)
